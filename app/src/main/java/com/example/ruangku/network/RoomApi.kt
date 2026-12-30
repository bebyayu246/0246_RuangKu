package com.example.ruangku.network

import com.example.ruangku.data.model.RoomAvailabilityResponse
import com.example.ruangku.data.model.RoomDetailResponse
import com.example.ruangku.data.model.RoomResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface RoomApi {

    // =========================
    // MENGAMBIL SEMUA RUANGAN
    // =========================

    @GET("api/rooms")
    suspend fun getAllRooms():

            Response<RoomResponse>

    // =========================
    // MENGAMBIL DETAIL RUANGAN
    // =========================

    @GET("api/rooms/{id}")
    suspend fun getRoomById(

        @Path("id")
        id: Int

    ): Response<RoomDetailResponse>

    // =========================
    // MENGAMBIL RUANGAN
    // BERDASARKAN GEDUNG
    // =========================

    @GET("api/rooms/building/{buildingId}")
    suspend fun getRoomsByBuilding(

        @Path("buildingId")
        buildingId: Int

    ): Response<RoomResponse>

    @GET("api/rooms/{id}/availability")
    suspend fun getRoomAvailability(
        @Path("id") id: Int,
        @Query("tanggal") tanggal: String,
        @Query("jam_mulai") jamMulai: String? = null,
        @Query("jam_selesai") jamSelesai: String? = null
    ): Response<RoomAvailabilityResponse>
}