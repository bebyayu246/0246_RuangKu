package com.example.ruangku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ruangku.data.model.RoomData
import com.example.ruangku.data.repository.RoomRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.io.IOException

// =========================
// UI STATE RUANGAN
// =========================

data class RoomUiState(

    val isLoading: Boolean = false,

    val daftarRuangan: List<RoomData> = emptyList(),

    val errorMessage: String? = null,

    val isDetailLoading: Boolean = false,

    val selectedRoom: RoomData? = null,

    val detailErrorMessage: String? = null
)

// =========================
// VIEWMODEL RUANGAN
// =========================

class RoomViewModel(

    private val repository: RoomRepository

) : ViewModel() {

    var uiState by mutableStateOf(RoomUiState())

        private set

    private var loadJob: Job? = null
    private var detailJob: Job? = null

    fun loadRoomDetail(roomId: Int) {
        detailJob?.cancel()
        uiState = uiState.copy(
            isDetailLoading = true,
            detailErrorMessage = null
        )
        detailJob = viewModelScope.launch {
            try {
                val response = repository.getRoomById(roomId)
                val body = response.body()
                if (response.isSuccessful && body?.success == true && body.data != null) {
                    uiState = uiState.copy(
                        isDetailLoading = false,
                        selectedRoom = body.data,
                        detailErrorMessage = null
                    )
                } else {
                    uiState = uiState.copy(
                        isDetailLoading = false,
                        detailErrorMessage = body?.message ?: "Gagal mengambil detail ruangan"
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: IOException) {
                uiState = uiState.copy(
                    isDetailLoading = false,
                    detailErrorMessage = "Tidak dapat terhubung ke server."
                )
            } catch (e: Exception) {
                uiState = uiState.copy(
                    isDetailLoading = false,
                    detailErrorMessage = e.message ?: "Terjadi kesalahan saat mengambil detail ruangan"
                )
            }
        }
    }

    // =========================
    // MENGAMBIL RUANGAN
    // BERDASARKAN ID GEDUNG
    // =========================

    fun loadRoomsByBuilding(

        buildingId: Int
    ) {

        loadJob?.cancel()

        uiState = RoomUiState(

            isLoading = true
        )

        loadJob = viewModelScope.launch {

            try {

                val response =

                    repository.getRoomsByBuilding(

                        buildingId = buildingId
                    )

                val body = response.body()

                if (response.isSuccessful) {

                    if (body?.success == true) {

                        uiState = RoomUiState(

                            daftarRuangan =

                                body.data ?: emptyList()
                        )

                    } else {

                        uiState = RoomUiState(

                            errorMessage =

                                body?.message

                                    ?: "Gagal mengambil data ruangan"
                        )
                    }

                } else {

                    uiState = RoomUiState(

                        errorMessage = when (

                            response.code()

                        ) {

                            404 ->

                                "Gedung tidak ditemukan"

                            500 ->

                                "Terjadi kesalahan pada server"

                            else ->

                                "Gagal mengambil data ruangan (${response.code()})"
                        }
                    )
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: IOException) {

                uiState = RoomUiState(

                    errorMessage =

                        "Tidak dapat terhubung ke server. Periksa koneksi dan pastikan backend berjalan."
                )

            } catch (e: Exception) {

                uiState = RoomUiState(

                    errorMessage =

                        e.message

                            ?: "Terjadi kesalahan saat mengambil data ruangan"
                )
            }
        }
    }

    // =========================
    // FACTORY VIEWMODEL
    // =========================

    companion object {

        fun provideFactory(

            repository: RoomRepository

        ): ViewModelProvider.Factory =

            object : ViewModelProvider.Factory {

                @Suppress("UNCHECKED_CAST")

                override fun <T : ViewModel> create(

                    modelClass: Class<T>

                ): T {

                    require(

                        modelClass.isAssignableFrom(

                            RoomViewModel::class.java
                        )
                    )

                    return RoomViewModel(

                        repository = repository

                    ) as T
                }
            }
    }
}