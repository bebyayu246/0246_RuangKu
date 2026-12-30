package com.example.ruangku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ruangku.data.model.RoomAvailabilityData
import com.example.ruangku.data.model.RoomData
import com.example.ruangku.data.model.ScheduleData
import com.example.ruangku.data.model.ScheduleRequest
import com.example.ruangku.data.repository.ScheduleRepository
import com.example.ruangku.utils.ValidationUtils
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

data class ScheduleUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val schedules: List<ScheduleData> = emptyList(),
    val rooms: List<RoomData> = emptyList(),
    val availability: RoomAvailabilityData? = null,
    val isCheckingAvailability: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class ScheduleViewModel(
    private val repository: ScheduleRepository
) : ViewModel() {

    var uiState by mutableStateOf(ScheduleUiState())
        private set

    fun loadInitial(roomIdFilter: Int? = null) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            try {
                val roomsResp = repository.getAllRooms()
                val rooms = if (roomsResp.isSuccessful && roomsResp.body()?.success == true) {
                    roomsResp.body()?.data.orEmpty()
                } else {
                    uiState.rooms
                }

                val schedResp = if (roomIdFilter != null && roomIdFilter > 0) {
                    repository.getSchedulesByRoom(roomIdFilter)
                } else {
                    repository.getAllSchedules()
                }

                val body = schedResp.body()
                if (schedResp.isSuccessful && body?.success == true) {
                    uiState = uiState.copy(
                        isLoading = false,
                        schedules = body.data.orEmpty(),
                        rooms = rooms,
                        errorMessage = null
                    )
                } else {
                    uiState = uiState.copy(
                        isLoading = false,
                        rooms = rooms,
                        errorMessage = body?.message ?: ValidationUtils.parseServerError(
                            schedResp.errorBody()?.string(),
                            "Gagal mengambil jadwal ruangan"
                        )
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

    fun checkAvailability(roomId: Int, tanggal: String) {
        if (roomId <= 0 || tanggal.isBlank()) {
            uiState = uiState.copy(availability = null)
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isCheckingAvailability = true, errorMessage = null)
            try {
                val response = repository.getRoomAvailability(roomId, tanggal)
                val body = response.body()
                if (response.isSuccessful && body?.success == true) {
                    uiState = uiState.copy(
                        isCheckingAvailability = false,
                        availability = body.data
                    )
                } else {
                    uiState = uiState.copy(
                        isCheckingAvailability = false,
                        availability = null,
                        errorMessage = body?.message ?: ValidationUtils.parseServerError(
                            response.errorBody()?.string(),
                            "Gagal memeriksa ketersediaan ruangan"
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                uiState = uiState.copy(
                    isCheckingAvailability = false,
                    availability = null,
                    errorMessage = "Tidak dapat terhubung ke server."
                )
            }
        }
    }

    fun createSchedule(
        roomId: Int,
        namaKegiatan: String,
        tanggal: String,
        jamMulai: String,
        jamSelesai: String,
        keterangan: String
    ) {
        if (uiState.isSaving) return
        val error = validateScheduleInput(roomId, namaKegiatan, tanggal, jamMulai, jamSelesai)
        if (error != null) {
            uiState = uiState.copy(errorMessage = error)
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isSaving = true, errorMessage = null, successMessage = null)
            try {
                val response = repository.createSchedule(
                    ScheduleRequest(
                        roomId = roomId,
                        namaKegiatan = ValidationUtils.normalizeSpaces(namaKegiatan),
                        tanggal = tanggal,
                        jamMulai = jamMulai,
                        jamSelesai = jamSelesai,
                        keterangan = keterangan.trim().ifBlank { null }
                    )
                )
                val body = response.body()
                if (response.isSuccessful && body?.success == true) {
                    uiState = uiState.copy(isSaving = false, successMessage = body.message)
                    loadInitial()
                } else {
                    uiState = uiState.copy(
                        isSaving = false,
                        errorMessage = body?.message ?: ValidationUtils.parseServerError(
                            response.errorBody()?.string(),
                            "Gagal menambahkan jadwal"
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

    fun updateSchedule(
        id: Int,
        roomId: Int,
        namaKegiatan: String,
        tanggal: String,
        jamMulai: String,
        jamSelesai: String,
        keterangan: String
    ) {
        if (uiState.isSaving) return
        val error = validateScheduleInput(roomId, namaKegiatan, tanggal, jamMulai, jamSelesai)
        if (error != null) {
            uiState = uiState.copy(errorMessage = error)
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isSaving = true, errorMessage = null, successMessage = null)
            try {
                val response = repository.updateSchedule(
                    id = id,
                    request = ScheduleRequest(
                        roomId = roomId,
                        namaKegiatan = ValidationUtils.normalizeSpaces(namaKegiatan),
                        tanggal = tanggal,
                        jamMulai = jamMulai,
                        jamSelesai = jamSelesai,
                        keterangan = keterangan.trim().ifBlank { null }
                    )
                )
                val body = response.body()
                if (response.isSuccessful && body?.success == true) {
                    uiState = uiState.copy(isSaving = false, successMessage = body.message)
                    loadInitial()
                } else {
                    uiState = uiState.copy(
                        isSaving = false,
                        errorMessage = body?.message ?: ValidationUtils.parseServerError(
                            response.errorBody()?.string(),
                            "Gagal memperbarui jadwal"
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

    fun deleteSchedule(id: Int) {
        if (uiState.isSaving) return
        viewModelScope.launch {
            uiState = uiState.copy(isSaving = true, errorMessage = null, successMessage = null)
            try {
                val response = repository.deleteSchedule(id)
                val body = response.body()
                if (response.isSuccessful && body?.success == true) {
                    uiState = uiState.copy(isSaving = false, successMessage = body.message)
                    loadInitial()
                } else {
                    uiState = uiState.copy(
                        isSaving = false,
                        errorMessage = body?.message ?: ValidationUtils.parseServerError(
                            response.errorBody()?.string(),
                            "Gagal menghapus jadwal"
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

    private fun validateScheduleInput(
        roomId: Int,
        namaKegiatan: String,
        tanggal: String,
        jamMulai: String,
        jamSelesai: String
    ): String? {
        if (roomId <= 0) return "Silakan pilih ruangan terlebih dahulu"
        ValidationUtils.validateActivityName(namaKegiatan)?.let { return it }
        if (tanggal.isBlank()) return "Silakan pilih tanggal yang valid"
        val startMin = ValidationUtils.timeToMinutes(jamMulai)
            ?: return "Silakan pilih jam mulai"
        val endMin = ValidationUtils.timeToMinutes(jamSelesai)
            ?: return "Silakan pilih jam selesai"
        if (endMin <= startMin) return "Jam selesai harus lebih besar dari jam mulai"
        return null
    }

    fun clearMessage() {
        uiState = uiState.copy(errorMessage = null, successMessage = null)
    }

    companion object {
        fun provideFactory(repository: ScheduleRepository): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ScheduleViewModel(repository) as T
                }
            }
        }
    }
}
