package com.example.ruangku.network

import com.example.ruangku.data.model.BaseActionResponse
import com.example.ruangku.data.model.NotificationDetailResponse
import com.example.ruangku.data.model.NotificationListResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PUT
import retrofit2.http.Path

interface NotificationApi {

    @GET("api/notifications")
    suspend fun getMyNotifications(
        @Header("Authorization") token: String
    ): Response<NotificationListResponse>

    @PUT("api/notifications/{id}/read")
    suspend fun markAsRead(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Response<NotificationDetailResponse>

    @PUT("api/notifications/read-all")
    suspend fun markAllAsRead(
        @Header("Authorization") token: String
    ): Response<BaseActionResponse>
}
