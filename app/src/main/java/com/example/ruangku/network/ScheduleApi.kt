package com.example.ruangku.network

import com.example.ruangku.data.model.BaseActionResponse
import com.example.ruangku.data.model.ScheduleDetailResponse
import com.example.ruangku.data.model.ScheduleListResponse
import com.example.ruangku.data.model.ScheduleRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ScheduleApi {

    @GET("api/schedules")
    suspend fun getAllSchedules(): Response<ScheduleListResponse>

    @GET("api/schedules/room/{roomId}")
    suspend fun getSchedulesByRoom(
        @Path("roomId") roomId: Int
    ): Response<ScheduleListResponse>

    @POST("api/schedules")
    suspend fun createSchedule(
        @Header("Authorization") token: String,
        @Body request: ScheduleRequest
    ): Response<ScheduleDetailResponse>

    @PUT("api/schedules/{id}")
    suspend fun updateSchedule(
        @Header("Authorization") token: String,
        @Path("id") id: Int,
        @Body request: ScheduleRequest
    ): Response<ScheduleDetailResponse>

    @DELETE("api/schedules/{id}")
    suspend fun deleteSchedule(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Response<BaseActionResponse>
}
