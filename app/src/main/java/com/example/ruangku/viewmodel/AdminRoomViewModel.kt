package com.example.ruangku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ruangku.data.local.TokenManager
import com.example.ruangku.data.model.FacilityData
import com.example.ruangku.data.model.RoomData
import com.example.ruangku.data.model.UpdateRoomFacilitiesRequest
import com.example.ruangku.network.AdminRoomApi
import com.example.ruangku.network.AdminRoomRequest
import com.example.ruangku.network.FacilityApi
import com.example.ruangku.utils.ValidationUtils
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class AdminRoomUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val daftarRuangan: List<RoomData> = emptyList(),
    val daftarFasilitas: List<FacilityData> = emptyList(),
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class AdminRoomViewModel(
    private val api: AdminRoomApi,
    private val facilityApi: FacilityApi,
    private val tokenManager: TokenManager
) : ViewModel() {

    var uiState by mutableStateOf(AdminRoomUiState())
        private set

    fun loadRooms() {
        viewModelScope.launch {
            uiState = uiState.copy(
                isLoading = true,
                errorMessage = null
            )

            try {
                val roomsResponse = api.getAllRooms()
                val roomsBody = roomsResponse.body()

                val facilities = try {
                    val facResponse = facilityApi.getAllFacilities()
                    if (facResponse.isSuccessful && facResponse.body()?.success == true) {
                        facResponse.body()?.data.orEmpty()
                    } else {
                        uiState.daftarFasilitas
                    }
                } catch (_: Exception) {
                    uiState.daftarFasilitas
                }

                if (roomsResponse.isSuccessful && roomsBody?.success == true) {
                    uiState = uiState.copy(
                        isLoading = false,
                        daftarRuangan = roomsBody.data.orEmpty(),
                        daftarFasilitas = facilities,
                        errorMessage = null
                    )
                } else {
                    uiState = uiState.copy(
                        isLoading = false,
                        daftarFasilitas = facilities,
                        errorMessage = roomsBody?.message
                            ?: "Gagal mengambil data ruangan (${roomsResponse.code()})"
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = "Tidak dapat terhubung ke server."
                )
            }
        }
    }

    private suspend fun getAuthorization(): String {
        val token = tokenManager.getToken.first()

        if (token.isNullOrBlank()) {
            throw IllegalStateException(
                "Sesi login tidak ditemukan. Silakan login kembali."
            )
        }

        return "Bearer $token"
    }

    fun createRoom(
        buildingId: Int,
        namaRuangan: String,
        kapasitasText: String,
        lokasi: String,
        deskripsi: String,
        status: String,
        facilityIds: List<Int>
    ) {
        if (!validate(buildingId, namaRuangan, kapasitasText, lokasi, deskripsi)) {
            return
        }
        if (uiState.isSaving) return

        val kapasitas = kapasitasText.trim().toInt()

        viewModelScope.launch {
            uiState = uiState.copy(
                isSaving = true,
                errorMessage = null,
                successMessage = null
            )

            try {
                val auth = getAuthorization()
                val response = api.createRoom(
                    token = auth,
                    request = AdminRoomRequest(
                        buildingId = buildingId,
                        namaRuangan = ValidationUtils.normalizeSpaces(namaRuangan),
                        kapasitas = kapasitas,
                        lokasi = lokasi.trim(),
                        deskripsi = deskripsi.trim(),
                        status = status
                    )
                )
                val body = response.body()

                if (response.isSuccessful && body?.success == true) {
                    val createdId = body.data?.id
                    if (createdId != null && facilityIds.isNotEmpty()) {
                        val facResp = facilityApi.updateRoomFacilities(
                            token = auth,
                            roomId = createdId,
                            request = UpdateRoomFacilitiesRequest(facilityIds = facilityIds)
                        )
                        if (!facResp.isSuccessful) {
                            uiState = uiState.copy(
                                isSaving = false,
                                errorMessage = ValidationUtils.parseServerError(
                                    facResp.errorBody()?.string(),
                                    "Ruangan dibuat, tetapi gagal menyimpan fasilitas"
                                )
                            )
                            loadRooms()
                            return@launch
                        }
                    }

                    uiState = uiState.copy(
                        isSaving = false,
                        successMessage = body.message
                    )
                    loadRooms()
                } else {
                    uiState = uiState.copy(
                        isSaving = false,
                        errorMessage = body?.message ?: ValidationUtils.parseServerError(
                            response.errorBody()?.string(),
                            "Gagal menambahkan ruangan (${response.code()})"
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                uiState = uiState.copy(
                    isSaving = false,
                    errorMessage = "Tidak dapat terhubung ke server."
                )
            }
        }
    }

    fun updateRoom(
        id: Int,
        buildingId: Int,
        namaRuangan: String,
        kapasitasText: String,
        lokasi: String,
        deskripsi: String,
        status: String,
        facilityIds: List<Int>
    ) {
        if (!validate(buildingId, namaRuangan, kapasitasText, lokasi, deskripsi)) {
            return
        }
        if (uiState.isSaving) return

        val kapasitas = kapasitasText.trim().toInt()

        viewModelScope.launch {
            uiState = uiState.copy(
                isSaving = true,
                errorMessage = null,
                successMessage = null
            )

            try {
                val auth = getAuthorization()
                val response = api.updateRoom(
                    token = auth,
                    id = id,
                    request = AdminRoomRequest(
                        buildingId = buildingId,
                        namaRuangan = ValidationUtils.normalizeSpaces(namaRuangan),
                        kapasitas = kapasitas,
                        lokasi = lokasi.trim(),
                        deskripsi = deskripsi.trim(),
                        status = status
                    )
                )
                val body = response.body()

                if (response.isSuccessful && body?.success == true) {
                    val facResp = facilityApi.updateRoomFacilities(
                        token = auth,
                        roomId = id,
                        request = UpdateRoomFacilitiesRequest(facilityIds = facilityIds)
                    )
                    if (!facResp.isSuccessful) {
                        uiState = uiState.copy(
                            isSaving = false,
                            errorMessage = ValidationUtils.parseServerError(
                                facResp.errorBody()?.string(),
                                "Data ruangan diperbarui, tetapi gagal memperbarui fasilitas"
                            )
                        )
                        loadRooms()
                        return@launch
                    }

                    uiState = uiState.copy(
                        isSaving = false,
                        successMessage = body.message
                    )
                    loadRooms()
                } else {
                    uiState = uiState.copy(
                        isSaving = false,
                        errorMessage = body?.message ?: ValidationUtils.parseServerError(
                            response.errorBody()?.string(),
                            "Gagal memperbarui ruangan (${response.code()})"
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                uiState = uiState.copy(
                    isSaving = false,
                    errorMessage = "Tidak dapat terhubung ke server."
                )
            }
        }
    }

    fun deleteRoom(id: Int) {
        if (uiState.isSaving) return

        viewModelScope.launch {
            uiState = uiState.copy(
                isSaving = true,
                errorMessage = null,
                successMessage = null
            )

            try {
                val response = api.deleteRoom(
                    token = getAuthorization(),
                    id = id
                )
                val body = response.body()

                if (response.isSuccessful && body?.success == true) {
                    uiState = uiState.copy(
                        isSaving = false,
                        successMessage = body.message
                    )
                    loadRooms()
                } else {
                    uiState = uiState.copy(
                        isSaving = false,
                        errorMessage = body?.message ?: ValidationUtils.parseServerError(
                            response.errorBody()?.string(),
                            "Gagal menghapus ruangan (${response.code()})"
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                uiState = uiState.copy(
                    isSaving = false,
                    errorMessage = "Tidak dapat terhubung ke server."
                )
            }
        }
    }

    private fun validate(
        buildingId: Int,
        namaRuangan: String,
        kapasitasText: String,
        lokasi: String,
        deskripsi: String
    ): Boolean {
        val capacityError = ValidationUtils.validateRoomCapacity(kapasitasText)
        val message = when {
            buildingId <= 0 -> "Gedung wajib dipilih"
            namaRuangan.isBlank() -> "Nama ruangan wajib diisi"
            capacityError != null -> capacityError
            lokasi.isBlank() -> "Lokasi lantai wajib dipilih"
            deskripsi.isBlank() -> "Deskripsi wajib diisi"
            else -> null
        }

        if (message != null) {
            uiState = uiState.copy(errorMessage = message)
            return false
        }

        return true
    }

    fun clearMessage() {
        uiState = uiState.copy(
            successMessage = null,
            errorMessage = null
        )
    }

    companion object {
        fun provideFactory(
            api: AdminRoomApi,
            facilityApi: FacilityApi,
            tokenManager: TokenManager
        ): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(
                    modelClass: Class<T>
                ): T {
                    return AdminRoomViewModel(
                        api,
                        facilityApi,
                        tokenManager
                    ) as T
                }
            }
        }
    }
}
