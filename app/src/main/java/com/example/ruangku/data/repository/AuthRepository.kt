package com.example.ruangku.data.repository

import com.example.ruangku.data.local.TokenManager
import com.example.ruangku.data.model.LoginRequest
import com.example.ruangku.data.model.LoginResponse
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

    // Proses registrasi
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

    // Proses login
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

    // Menyimpan token setelah login berhasil
    suspend fun saveToken(token: String) {
        tokenManager.saveToken(token)
    }

    // Mengambil token yang tersimpan
    suspend fun getToken(): String? {
        return tokenManager.getToken.first()
    }

    // Menghapus token saat logout
    suspend fun clearToken() {
        tokenManager.clearToken()
    }
}