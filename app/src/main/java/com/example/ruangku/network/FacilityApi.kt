package com.example.ruangku.network

import com.example.ruangku.data.model.BaseActionResponse
import com.example.ruangku.data.model.FacilityDetailResponse
import com.example.ruangku.data.model.FacilityListResponse
import com.example.ruangku.data.model.FacilityRequest
import com.example.ruangku.data.model.RoomDetailResponse
import com.example.ruangku.data.model.UpdateRoomFacilitiesRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface FacilityApi {

    @GET("api/facilities")
    suspend fun getAllFacilities(): Response<FacilityListResponse>

    @POST("api/facilities")
    suspend fun createFacility(
        @Header("Authorization") token: String,
        @Body request: FacilityRequest
    ): Response<FacilityDetailResponse>

    @PUT("api/facilities/{id}")
    suspend fun updateFacility(
        @Header("Authorization") token: String,
        @Path("id") id: Int,
        @Body request: FacilityRequest
    ): Response<FacilityDetailResponse>

    @DELETE("api/facilities/{id}")
    suspend fun deleteFacility(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Response<BaseActionResponse>

    @PUT("api/room-facilities/{roomId}")
    suspend fun updateRoomFacilities(
        @Header("Authorization") token: String,
        @Path("roomId") roomId: Int,
        @Body request: UpdateRoomFacilitiesRequest
    ): Response<RoomDetailResponse>
}
