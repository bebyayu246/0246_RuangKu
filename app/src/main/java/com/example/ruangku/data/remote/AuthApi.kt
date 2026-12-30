package com.example.ruangku.data.remote

import com.example.ruangku.data.model.BaseActionResponse
import com.example.ruangku.data.model.LoginRequest
import com.example.ruangku.data.model.LoginResponse
import com.example.ruangku.data.model.LogoutRequest
import com.example.ruangku.data.model.RefreshTokenRequest
import com.example.ruangku.data.model.RegisterRequest
import com.example.ruangku.data.model.RegisterResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {

    @POST("api/auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<RegisterResponse>

    @POST("api/auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>

    @POST("api/auth/refresh-token")
    suspend fun refreshToken(
        @Body request: RefreshTokenRequest
    ): Response<LoginResponse>

    @POST("api/auth/logout")
    suspend fun logout(
        @Body request: LogoutRequest
    ): Response<BaseActionResponse>
}
