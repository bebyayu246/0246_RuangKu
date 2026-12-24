package com.example.ruangku.data.repository

import com.example.ruangku.data.model.LoginRequest
import com.example.ruangku.data.model.LoginResponse
import com.example.ruangku.data.model.RegisterRequest
import com.example.ruangku.data.model.RegisterResponse
import com.example.ruangku.data.remote.ApiConfig
import com.example.ruangku.data.remote.AuthApi
import retrofit2.Response

class AuthRepository {

    private val authApi: AuthApi =
        ApiConfig.retrofit.create(AuthApi::class.java)

