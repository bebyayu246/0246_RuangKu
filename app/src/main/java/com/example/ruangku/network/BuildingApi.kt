
package com.example.ruangku.network

import com.example.ruangku.data.model.BuildingActionResponse
import com.example.ruangku.data.model.BuildingDetailResponse
import com.example.ruangku.data.model.BuildingRequest
import com.example.ruangku.data.model.BuildingResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface BuildingApi {

    @GET("api/buildings")
    suspend fun getAllBuildings(): Response<BuildingResponse>

    @GET("api/buildings/{id}")
    suspend fun getBuildingById(
        @Path("id") id: Int
    ): Response<BuildingDetailResponse>

    @POST("api/buildings")
    suspend fun createBuilding(
        @Header("Authorization") token: String,
        @Body request: BuildingRequest
    ): Response<BuildingActionResponse>

    @PUT("api/buildings/{id}")
    suspend fun updateBuilding(
        @Header("Authorization") token: String,
        @Path("id") id: Int,
        @Body request: BuildingRequest
    ): Response<BuildingActionResponse>

    @DELETE("api/buildings/{id}")
    suspend fun deleteBuilding(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Response<BuildingActionResponse>
}
