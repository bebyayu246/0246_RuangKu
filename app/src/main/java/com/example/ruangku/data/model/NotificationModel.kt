package com.example.ruangku.data.model

import com.google.gson.annotations.SerializedName

data class NotificationData(
    @SerializedName("id")
    val id: Int,

    @SerializedName("user_id")
    val userId: Int,

    @SerializedName("booking_id")
    val bookingId: Int? = null,

    @SerializedName("judul")
    val judul: String,

    @SerializedName("pesan")
    val pesan: String,

    @SerializedName("tipe")
    val tipe: String,

    @SerializedName("is_read")
    val isRead: Boolean = false,

    @SerializedName("createdAt")
    val createdAt: String? = null
)

data class NotificationListResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String,

    @SerializedName("data")
    val data: List<NotificationData>? = null
)

data class NotificationDetailResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String,

    @SerializedName("data")
    val data: NotificationData? = null
)

data class DeviceTokenRequest(
    @SerializedName("token")
    val token: String,

    @SerializedName("platform")
    val platform: String = "android"
)
