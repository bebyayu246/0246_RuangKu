package com.example.ruangku.data.model

import androidx.compose.ui.graphics.Color
import com.example.ruangku.ui.theme.AvailableGreen
import com.example.ruangku.ui.theme.CrimsonRed
import com.example.ruangku.ui.theme.PendingYellow
import com.example.ruangku.ui.theme.UnavailableGray
import com.google.gson.annotations.SerializedName

data class BookingUserSummary(
    @SerializedName("id")
    val id: Int,

    @SerializedName("nama")
    val nama: String,

    @SerializedName("email")
    val email: String? = null
)

data class BookingData(
    @SerializedName("id")
    val id: Int,

    @SerializedName("user_id")
    val userId: Int,

    @SerializedName("room_id")
    val roomId: Int,

    @SerializedName("tanggal_peminjaman")
    val tanggalPeminjaman: String,

    @SerializedName("jam_mulai")
    val jamMulai: String,

    @SerializedName("jam_selesai")
    val jamSelesai: String,

    @SerializedName("tujuan")
    val tujuan: String,

    @SerializedName("status")
    val status: String,

    @SerializedName("reviewed_by")
    val reviewedBy: Int? = null,

    @SerializedName("catatan_admin")
    val catatanAdmin: String? = null,

    @SerializedName("createdAt")
    val createdAt: String? = null,

    @SerializedName("user")
    val user: BookingUserSummary? = null,

    @SerializedName("room")
    val room: RoomData? = null,

    @SerializedName("reviewer")
    val reviewer: BookingUserSummary? = null
)

data class BookingListResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String,

    @SerializedName("data")
    val data: List<BookingData>? = null
)

data class BookingDetailResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String,

    @SerializedName("data")
    val data: BookingData? = null
)

data class BookingRequest(
    @SerializedName("room_id")
    val roomId: Int,

    @SerializedName("tanggal_peminjaman")
    val tanggalPeminjaman: String,

    @SerializedName("jam_mulai")
    val jamMulai: String,

    @SerializedName("jam_selesai")
    val jamSelesai: String,

    @SerializedName("tujuan")
    val tujuan: String
)

data class ReviewBookingRequest(
    @SerializedName("status")
    val status: String,

    @SerializedName("catatan_admin")
    val catatanAdmin: String? = null
)

fun bookingStatusLabel(status: String): String {
    return when (status.lowercase()) {
        "pending" -> "Menunggu persetujuan"
        "approved" -> "Disetujui"
        "rejected" -> "Ditolak"
        "cancelled" -> "Dibatalkan"
        "cancellation_requested" -> "Menunggu persetujuan pembatalan"
        else -> status
    }
}

fun bookingStatusColor(status: String): Color {
    return when (status.lowercase()) {
        "pending" -> PendingYellow
        "approved" -> AvailableGreen
        "rejected" -> CrimsonRed
        "cancelled" -> UnavailableGray
        "cancellation_requested" -> Color(0xFFE67E22)
        else -> UnavailableGray
    }
}
