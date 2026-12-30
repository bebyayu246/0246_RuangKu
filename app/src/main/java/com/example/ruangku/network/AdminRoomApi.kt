package com.example.ruangku.network

import com.example.ruangku.data.model.RoomData
import com.example.ruangku.data.model.RoomDetailResponse
import com.example.ruangku.data.model.RoomResponse
import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

data class AdminRoomRequest(
    @SerializedName("building_id")
    val buildingId: Int,

    @SerializedName("nama_ruangan")
    val namaRuangan: String,

    @SerializedName("kapasitas")
    val kapasitas: Int,

    @SerializedName("lokasi")
    val lokasi: String? = null,

    @SerializedName("deskripsi")
    val deskripsi: String,

    @SerializedName("status")
    val status: String
)

data class AdminRoomActionResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String,

    @SerializedName("data")
    val data: RoomData? = null
)

interface AdminRoomApi {

    @GET("api/rooms")
    suspend fun getAllRooms(): Response<RoomResponse>

    @GET("api/rooms/{id}")
    suspend fun getRoomById(
        @Path("id") id: Int
    ): Response<RoomDetailResponse>

    @POST("api/rooms")
    suspend fun createRoom(
        @Header("Authorization") token: String,
        @Body request: AdminRoomRequest
    ): Response<AdminRoomActionResponse>

    @PUT("api/rooms/{id}")
    suspend fun updateRoom(
        @Header("Authorization") token: String,
        @Path("id") id: Int,
        @Body request: AdminRoomRequest
    ): Response<AdminRoomActionResponse>

    @DELETE("api/rooms/{id}")
    suspend fun deleteRoom(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Response<AdminRoomActionResponse>
}