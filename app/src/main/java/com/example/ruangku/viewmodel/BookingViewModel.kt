package com.example.ruangku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ruangku.data.model.BookingData
import com.example.ruangku.data.model.BookingRequest
import com.example.ruangku.data.model.RoomAvailabilityData
import com.example.ruangku.data.model.RoomData
import com.example.ruangku.data.repository.BookingRepository
import com.example.ruangku.utils.ValidationUtils
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

data class BookingUiState(
    val isLoading: Boolean = false,
    val isRoomsLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isCheckingAvailability: Boolean = false,
    val myBookings: List<BookingData> = emptyList(),
    val allBookings: List<BookingData> = emptyList(),
    val rooms: List<RoomData> = emptyList(),
    val roomsError: String? = null,
    val availability: RoomAvailabilityData? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class BookingViewModel(
    private val repository: BookingRepository
) : ViewModel() {

    var uiState by mutableStateOf(BookingUiState())
        private set

    fun loadRooms() {
        viewModelScope.launch {
            uiState = uiState.copy(isRoomsLoading = true, roomsError = null)
            try {
                val response = repository.getAllRooms()
                val body = response.body()
                if (response.isSuccessful && body?.success == true) {
                    uiState = uiState.copy(
                        isRoomsLoading = false,
                        rooms = body.data.orEmpty(),
                        roomsError = null
                    )
                } else {
                    uiState = uiState.copy(
                        isRoomsLoading = false,
                        roomsError = body?.message ?: "Gagal mengambil daftar ruangan"
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                uiState = uiState.copy(
                    isRoomsLoading = false,
                    roomsError = "Tidak dapat terhubung ke server."
                )
            }
        }
    }

    fun checkAvailability(
        roomId: Int,
        tanggal: String,
        jamMulai: String,
        jamSelesai: String
    ) {
        if (roomId <= 0 || tanggal.isBlank() || jamMulai.isBlank() || jamSelesai.isBlank()) {
            uiState = uiState.copy(availability = null)
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isCheckingAvailability = true)
            try {
                val response = repository.checkAvailability(roomId, tanggal, jamMulai, jamSelesai)
                val body = response.body()
                uiState = uiState.copy(
                    isCheckingAvailability = false,
                    availability = if (response.isSuccessful && body?.success == true) body.data else null
                )
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                uiState = uiState.copy(isCheckingAvailability = false, availability = null)
            }
        }
    }

    fun loadMyBookings() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            try {
                val response = repository.getMyBookings()
                val body = response.body()
                if (response.isSuccessful && body?.success == true) {
                    uiState = uiState.copy(
                        isLoading = false,
                        myBookings = body.data.orEmpty(),
                        errorMessage = null
                    )
                } else {
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = body?.message ?: ValidationUtils.parseServerError(
                            response.errorBody()?.string(),
                            "Gagal mengambil riwayat peminjaman"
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

    fun loadAllBookings() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            try {
                val response = repository.getAllBookings()
                val body = response.body()
                if (response.isSuccessful && body?.success == true) {
                    uiState = uiState.copy(
                        isLoading = false,
                        allBookings = body.data.orEmpty(),
                        errorMessage = null
                    )
                } else {
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = body?.message ?: ValidationUtils.parseServerError(
                            response.errorBody()?.string(),
                            "Gagal mengambil daftar peminjaman"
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

    fun createBooking(
        roomId: Int,
        tanggal: String,
        jamMulai: String,
        jamSelesai: String,
        tujuan: String,
        onSuccess: () -> Unit
    ) {
        if (uiState.isSaving) return
        val error = validateBookingForm(roomId, tanggal, jamMulai, jamSelesai, tujuan)
        if (error != null) {
            uiState = uiState.copy(errorMessage = error)
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isSaving = true, errorMessage = null, successMessage = null)
            try {
                val response = repository.createBooking(
                    BookingRequest(
                        roomId = roomId,
                        tanggalPeminjaman = tanggal,
                        jamMulai = jamMulai,
                        jamSelesai = jamSelesai,
                        tujuan = ValidationUtils.normalizeSpaces(tujuan)
                    )
                )
                val body = response.body()
                if (response.isSuccessful && body?.success == true) {
                    uiState = uiState.copy(isSaving = false, successMessage = body.message)
                    loadMyBookings()
                    onSuccess()
                } else {
                    uiState = uiState.copy(
                        isSaving = false,
                        errorMessage = body?.message ?: ValidationUtils.parseServerError(
                            response.errorBody()?.string(),
                            "Gagal mengajukan peminjaman"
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

    fun updateBooking(
        bookingId: Int,
        roomId: Int,
        tanggal: String,
        jamMulai: String,
        jamSelesai: String,
        tujuan: String,
        onSuccess: () -> Unit
    ) {
        if (uiState.isSaving) return
        val error = validateBookingForm(roomId, tanggal, jamMulai, jamSelesai, tujuan)
        if (error != null) {
            uiState = uiState.copy(errorMessage = error)
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isSaving = true, errorMessage = null, successMessage = null)
            try {
                val response = repository.updateBooking(
                    id = bookingId,
                    request = BookingRequest(
                        roomId = roomId,
                        tanggalPeminjaman = tanggal,
                        jamMulai = jamMulai,
                        jamSelesai = jamSelesai,
                        tujuan = ValidationUtils.normalizeSpaces(tujuan)
                    )
                )
                val body = response.body()
                if (response.isSuccessful && body?.success == true) {
                    uiState = uiState.copy(isSaving = false, successMessage = body.message)
                    loadMyBookings()
                    onSuccess()
                } else {
                    uiState = uiState.copy(
                        isSaving = false,
                        errorMessage = body?.message ?: ValidationUtils.parseServerError(
                            response.errorBody()?.string(),
                            "Gagal memperbarui peminjaman"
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

    fun cancelBooking(bookingId: Int) {
        if (uiState.isSaving) return
        viewModelScope.launch {
            uiState = uiState.copy(isSaving = true, errorMessage = null, successMessage = null)
            try {
                val response = repository.cancelBooking(bookingId)
                val body = response.body()
                if (response.isSuccessful && body?.success == true) {
                    uiState = uiState.copy(isSaving = false, successMessage = body.message)
                    loadMyBookings()
                } else {
                    uiState = uiState.copy(
                        isSaving = false,
                        errorMessage = body?.message ?: ValidationUtils.parseServerError(
                            response.errorBody()?.string(),
                            "Gagal membatalkan peminjaman"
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

    fun reviewBooking(
        bookingId: Int,
        status: String,
        catatanAdmin: String?
    ) {
        if (uiState.isSaving) return
        viewModelScope.launch {
            uiState = uiState.copy(isSaving = true, errorMessage = null, successMessage = null)
            try {
                val response = repository.reviewBooking(bookingId, status, catatanAdmin)
                val body = response.body()
                if (response.isSuccessful && body?.success == true) {
                    uiState = uiState.copy(isSaving = false, successMessage = body.message)
                    loadAllBookings()
                } else {
                    uiState = uiState.copy(
                        isSaving = false,
                        errorMessage = body?.message ?: ValidationUtils.parseServerError(
                            response.errorBody()?.string(),
                            "Gagal memproses peminjaman"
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

    private fun validateBookingForm(
        roomId: Int,
        tanggal: String,
        jamMulai: String,
        jamSelesai: String,
        tujuan: String
    ): String? {
        if (roomId <= 0) return "Silakan pilih ruangan terlebih dahulu"
        ValidationUtils.validateBookingDate(tanggal)?.let { return it }
        ValidationUtils.validateBookingTimeRange(tanggal, jamMulai, jamSelesai)?.let { return it }
        ValidationUtils.validatePurpose(tujuan)?.let { return it }
        return null
    }

    fun clearMessage() {
        uiState = uiState.copy(errorMessage = null, successMessage = null)
    }

    fun clearAvailability() {
        uiState = uiState.copy(availability = null)
    }

    fun resetState() {
        uiState = BookingUiState()
    }

    companion object {
        fun provideFactory(repository: BookingRepository): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return BookingViewModel(repository) as T
                }
            }
        }
    }
}
