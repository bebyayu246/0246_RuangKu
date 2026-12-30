package com.example.ruangku.network

import com.example.ruangku.data.model.BaseActionResponse
import com.example.ruangku.data.model.DeviceTokenRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.HTTP
import retrofit2.http.Header
import retrofit2.http.POST

interface DeviceApi {

    @POST("api/devices")
    suspend fun registerDevice(
        @Header("Authorization") token: String,
        @Body request: DeviceTokenRequest
    ): Response<BaseActionResponse>

    @HTTP(method = "DELETE", path = "api/devices", hasBody = true)
    suspend fun unregisterDevice(
        @Header("Authorization") token: String,
        @Body request: DeviceTokenRequest
    ): Response<BaseActionResponse>
}
