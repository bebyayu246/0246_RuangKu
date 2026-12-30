package com.example.ruangku.data.repository

import com.example.ruangku.data.local.TokenManager
import com.example.ruangku.data.model.LoginRequest
import com.example.ruangku.data.model.LoginResponse
import com.example.ruangku.data.model.LogoutRequest
import com.example.ruangku.data.model.RefreshTokenRequest
import com.example.ruangku.data.model.RegisterRequest
import com.example.ruangku.data.model.RegisterResponse
import com.example.ruangku.data.remote.ApiConfig
import com.example.ruangku.data.remote.AuthApi
import kotlinx.coroutines.flow.first
import retrofit2.Response

class AuthRepository(
    private val tokenManager: TokenManager
) {

    private val authApi: AuthApi =
        ApiConfig.retrofit.create(AuthApi::class.java)

    suspend fun register(
        nama: String,
        email: String,
        password: String
    ): Response<RegisterResponse> {
        return authApi.register(
            RegisterRequest(
                nama = nama,
                email = email,
                password = password
            )
        )
    }

    suspend fun login(
        email: String,
        password: String
    ): Response<LoginResponse> {
        return authApi.login(
            LoginRequest(
                email = email,
                password = password
            )
        )
    }

    suspend fun refreshToken(refreshToken: String): Response<LoginResponse> {
        return authApi.refreshToken(RefreshTokenRequest(refreshToken))
    }

    suspend fun logoutApi(refreshToken: String?) {
        try {
            authApi.logout(LogoutRequest(refreshToken))
        } catch (_: Exception) {
            // Tetap lanjutkan penghapusan token lokal
        }
    }

    suspend fun saveTokens(accessToken: String, refreshToken: String?) {
        tokenManager.saveToken(accessToken)
        if (!refreshToken.isNullOrBlank()) {
            tokenManager.saveRefreshToken(refreshToken)
        }
    }

    suspend fun getToken(): String? {
        return tokenManager.getToken.first()
    }

    suspend fun getRefreshToken(): String? {
        return tokenManager.getRefreshToken.first()
    }

    suspend fun clearToken() {
        tokenManager.clearToken()
    }
}
