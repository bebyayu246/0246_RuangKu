package com.example.ruangku.network

import com.example.ruangku.data.model.BaseActionResponse
import com.example.ruangku.data.model.ChangePasswordRequest
import com.example.ruangku.data.model.ProfileResponse
import com.example.ruangku.data.model.UpdateProfileRequest
import com.example.ruangku.data.model.UserListResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PUT

interface ProfileApi {

    @GET("api/profile")
    suspend fun getProfile(
        @Header("Authorization") token: String
    ): Response<ProfileResponse>

    @PUT("api/profile")
    suspend fun updateProfile(
        @Header("Authorization") token: String,
        @Body request: UpdateProfileRequest
    ): Response<ProfileResponse>

    @PUT("api/profile/password")
    suspend fun changePassword(
        @Header("Authorization") token: String,
        @Body request: ChangePasswordRequest
    ): Response<BaseActionResponse>

    @GET("api/profile/users")
    suspend fun getAllUsers(
        @Header("Authorization") token: String
    ): Response<UserListResponse>
}
