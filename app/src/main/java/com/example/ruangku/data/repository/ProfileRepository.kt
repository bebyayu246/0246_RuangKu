package com.example.ruangku.data.repository

import com.example.ruangku.data.local.TokenManager
import com.example.ruangku.data.model.BaseActionResponse
import com.example.ruangku.data.model.ChangePasswordRequest
import com.example.ruangku.data.model.ProfileResponse
import com.example.ruangku.data.model.UpdateProfileRequest
import com.example.ruangku.data.model.UserListResponse
import com.example.ruangku.network.ProfileApi
import kotlinx.coroutines.flow.first
import retrofit2.Response

class ProfileRepository(
    private val api: ProfileApi,
    private val tokenManager: TokenManager
) {
    private suspend fun getAuthHeader(): String {
        val token = tokenManager.getToken.first()
            ?: throw IllegalStateException("Sesi login tidak ditemukan. Silakan login kembali.")
        return "Bearer $token"
    }

    suspend fun getProfile(): Response<ProfileResponse> {
        return api.getProfile(getAuthHeader())
    }

    suspend fun updateName(nama: String): Response<ProfileResponse> {
        return api.updateProfile(
            getAuthHeader(),
            UpdateProfileRequest(nama = nama)
        )
    }

    suspend fun changePassword(
        oldPassword: String,
        newPassword: String
    ): Response<BaseActionResponse> {
        return api.changePassword(
            getAuthHeader(),
            ChangePasswordRequest(
                passwordLama = oldPassword,
                passwordBaru = newPassword
            )
        )
    }

    suspend fun getAllUsers(): Response<UserListResponse> {
        return api.getAllUsers(getAuthHeader())
    }
}
