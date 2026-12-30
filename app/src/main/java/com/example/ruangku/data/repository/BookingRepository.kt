package com.example.ruangku.data.repository

import com.example.ruangku.data.local.TokenManager
import com.example.ruangku.data.model.BookingDetailResponse
import com.example.ruangku.data.model.BookingListResponse
import com.example.ruangku.data.model.BookingRequest
import com.example.ruangku.data.model.ReviewBookingRequest
import com.example.ruangku.data.model.RoomAvailabilityResponse
import com.example.ruangku.data.model.RoomResponse
import com.example.ruangku.network.BookingApi
import com.example.ruangku.network.RoomApi
import kotlinx.coroutines.flow.first
import retrofit2.Response

class BookingRepository(
    private val bookingApi: BookingApi,
    private val roomApi: RoomApi,
    private val tokenManager: TokenManager
) {
    private suspend fun getAuthHeader(): String {
        val token = tokenManager.getToken.first()
            ?: throw IllegalStateException("Sesi login tidak ditemukan. Silakan login kembali.")
        return "Bearer $token"
    }

    suspend fun getAllRooms(): Response<RoomResponse> = roomApi.getAllRooms()

    suspend fun checkAvailability(
        roomId: Int,
        tanggal: String,
        jamMulai: String,
        jamSelesai: String
    ): Response<RoomAvailabilityResponse> {
        return roomApi.getRoomAvailability(roomId, tanggal, jamMulai, jamSelesai)
    }

    suspend fun getMyBookings(): Response<BookingListResponse> {
        return bookingApi.getMyBookings(getAuthHeader())
    }

    suspend fun getAllBookings(): Response<BookingListResponse> {
        return bookingApi.getAllBookings(getAuthHeader())
    }

    suspend fun createBooking(request: BookingRequest): Response<BookingDetailResponse> {
        return bookingApi.createBooking(getAuthHeader(), request)
    }

    suspend fun updateBooking(id: Int, request: BookingRequest): Response<BookingDetailResponse> {
        return bookingApi.updateBooking(getAuthHeader(), id, request)
    }

    suspend fun cancelBooking(id: Int): Response<BookingDetailResponse> {
        return bookingApi.cancelBooking(getAuthHeader(), id)
    }

    suspend fun reviewBooking(
        id: Int,
        status: String,
        catatanAdmin: String?
    ): Response<BookingDetailResponse> {
        return bookingApi.reviewBooking(
            getAuthHeader(),
            id,
            ReviewBookingRequest(status = status, catatanAdmin = catatanAdmin)
        )
    }
}
