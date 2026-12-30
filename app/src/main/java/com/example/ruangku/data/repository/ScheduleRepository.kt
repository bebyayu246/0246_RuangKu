package com.example.ruangku.data.repository

import com.example.ruangku.data.local.TokenManager
import com.example.ruangku.data.model.BaseActionResponse
import com.example.ruangku.data.model.RoomAvailabilityResponse
import com.example.ruangku.data.model.RoomResponse
import com.example.ruangku.data.model.ScheduleDetailResponse
import com.example.ruangku.data.model.ScheduleListResponse
import com.example.ruangku.data.model.ScheduleRequest
import com.example.ruangku.network.RoomApi
import com.example.ruangku.network.ScheduleApi
import kotlinx.coroutines.flow.first
import retrofit2.Response

class ScheduleRepository(
    private val scheduleApi: ScheduleApi,
    private val roomApi: RoomApi,
    private val tokenManager: TokenManager
) {
    private suspend fun getAuthHeader(): String {
        val token = tokenManager.getToken.first()
            ?: throw IllegalStateException("Sesi login tidak ditemukan. Silakan login kembali.")
        return "Bearer $token"
    }

    suspend fun getAllRooms(): Response<RoomResponse> = roomApi.getAllRooms()

    suspend fun getAllSchedules(): Response<ScheduleListResponse> = scheduleApi.getAllSchedules()

    suspend fun getSchedulesByRoom(roomId: Int): Response<ScheduleListResponse> =
        scheduleApi.getSchedulesByRoom(roomId)

    suspend fun getRoomAvailability(
        roomId: Int,
        tanggal: String,
        jamMulai: String? = null,
        jamSelesai: String? = null
    ): Response<RoomAvailabilityResponse> {
        return roomApi.getRoomAvailability(roomId, tanggal, jamMulai, jamSelesai)
    }

    suspend fun createSchedule(request: ScheduleRequest): Response<ScheduleDetailResponse> {
        return scheduleApi.createSchedule(getAuthHeader(), request)
    }

    suspend fun updateSchedule(id: Int, request: ScheduleRequest): Response<ScheduleDetailResponse> {
        return scheduleApi.updateSchedule(getAuthHeader(), id, request)
    }

    suspend fun deleteSchedule(id: Int): Response<BaseActionResponse> {
        return scheduleApi.deleteSchedule(getAuthHeader(), id)
    }
}
