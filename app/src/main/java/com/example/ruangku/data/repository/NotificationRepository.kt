package com.example.ruangku.data.repository

import com.example.ruangku.data.local.TokenManager
import com.example.ruangku.data.model.BaseActionResponse
import com.example.ruangku.data.model.NotificationDetailResponse
import com.example.ruangku.data.model.NotificationListResponse
import com.example.ruangku.network.NotificationApi
import kotlinx.coroutines.flow.first
import retrofit2.Response

class NotificationRepository(
    private val api: NotificationApi,
    private val tokenManager: TokenManager
) {
    private suspend fun getAuthHeader(): String {
        val token = tokenManager.getToken.first()
            ?: throw IllegalStateException("Sesi login tidak ditemukan. Silakan login kembali.")
        return "Bearer $token"
    }

    suspend fun getMyNotifications(): Response<NotificationListResponse> {
        return api.getMyNotifications(getAuthHeader())
    }

    suspend fun markAsRead(id: Int): Response<NotificationDetailResponse> {
        return api.markAsRead(getAuthHeader(), id)
    }

    suspend fun markAllAsRead(): Response<BaseActionResponse> {
        return api.markAllAsRead(getAuthHeader())
    }
}
