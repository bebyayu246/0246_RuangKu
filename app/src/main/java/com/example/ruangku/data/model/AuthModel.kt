package com.example.ruangku.data.model

import com.google.gson.annotations.SerializedName

data class RegisterRequest(
    val nama: String,
    val email: String,
    val password: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class RefreshTokenRequest(
    val refreshToken: String
)

data class LogoutRequest(
    val refreshToken: String? = null
)

data class UserData(
    val id: Int,
    val nama: String,
    val email: String,
    val role: String
)

data class LoginData(
    val token: String,
    @SerializedName("accessToken")
    val accessToken: String? = null,
    @SerializedName("refreshToken")
    val refreshToken: String? = null,
    val user: UserData
)

data class RegisterResponse(
    val success: Boolean,
    val message: String,
    val data: UserData?
)

data class LoginResponse(
    val success: Boolean,
    val message: String,
    val data: LoginData?
)

data class BaseActionResponse(
    val success: Boolean,
    val message: String
)
