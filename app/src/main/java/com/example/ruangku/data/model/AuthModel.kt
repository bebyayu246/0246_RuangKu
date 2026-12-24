package com.example.ruangku.data.model

data class RegisterRequest(
    val nama: String,
    val email: String,
    val password: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class UserData(
    val id: Int,
    val nama: String,
    val email: String,
    val role: String
)

data class LoginData(
    val token: String,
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