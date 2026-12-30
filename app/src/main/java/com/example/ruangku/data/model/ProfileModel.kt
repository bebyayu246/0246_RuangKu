package com.example.ruangku.data.model

import com.google.gson.annotations.SerializedName

data class ProfileResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String,

    @SerializedName("data")
    val data: UserData? = null
)

data class UpdateProfileRequest(
    @SerializedName("nama")
    val nama: String
)

data class ChangePasswordRequest(
    @SerializedName("password_lama")
    val passwordLama: String,

    @SerializedName("password_baru")
    val passwordBaru: String
)

data class UserListResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String,

    @SerializedName("data")
    val data: List<UserData>? = null
)
