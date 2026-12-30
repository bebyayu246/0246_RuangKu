package com.example.ruangku.data.model

import com.google.gson.annotations.SerializedName

data class ScheduleData(
    @SerializedName("id")
    val id: Int,

    @SerializedName("room_id")
    val roomId: Int,

    @SerializedName("nama_kegiatan")
    val namaKegiatan: String,

    @SerializedName("tanggal")
    val tanggal: String,

    @SerializedName("jam_mulai")
    val jamMulai: String,

    @SerializedName("jam_selesai")
    val jamSelesai: String,

    @SerializedName("keterangan")
    val keterangan: String? = null,

    @SerializedName("room")
    val room: RoomData? = null
)

data class ScheduleListResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String,

    @SerializedName("data")
    val data: List<ScheduleData>? = null
)

data class ScheduleDetailResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String,

    @SerializedName("data")
    val data: ScheduleData? = null
)

data class ScheduleRequest(
    @SerializedName("room_id")
    val roomId: Int,

    @SerializedName("nama_kegiatan")
    val namaKegiatan: String,

    @SerializedName("tanggal")
    val tanggal: String,

    @SerializedName("jam_mulai")
    val jamMulai: String,

    @SerializedName("jam_selesai")
    val jamSelesai: String,

    @SerializedName("keterangan")
    val keterangan: String? = null
)

data class BookedSlotData(
    @SerializedName("jam_mulai")
    val jamMulai: String,

    @SerializedName("jam_selesai")
    val jamSelesai: String
)

data class RoomAvailabilityData(
    @SerializedName("room_id")
    val roomId: Int,

    @SerializedName("nama_ruangan")
    val namaRuangan: String,

    @SerializedName("status_ruangan")
    val statusRuangan: String,

    @SerializedName("tanggal")
    val tanggal: String,

    @SerializedName("available")
    val available: Boolean,

    @SerializedName("reason")
    val reason: String? = null,

    @SerializedName("schedules")
    val schedules: List<ScheduleData> = emptyList(),

    @SerializedName("booked_slots")
    val bookedSlots: List<BookedSlotData> = emptyList()
)

data class RoomAvailabilityResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String,

    @SerializedName("data")
    val data: RoomAvailabilityData? = null
)
