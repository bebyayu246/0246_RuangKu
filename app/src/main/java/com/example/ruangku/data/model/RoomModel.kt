package com.example.ruangku.data.model

import com.google.gson.annotations.SerializedName

// =========================
// DATA RUANGAN
// =========================

data class RoomData(

    @SerializedName("id")
    val id: Int,

    @SerializedName("building_id")
    val buildingId: Int,

    @SerializedName("nama_ruangan")
    val namaRuangan: String,

    @SerializedName("kapasitas")
    val kapasitas: Int,

    @SerializedName("lokasi")
    val lokasi: String? = null,

    @SerializedName("deskripsi")
    val deskripsi: String? = null,

    @SerializedName("status")
    val status: String,

    @SerializedName("building")
    val building: RoomBuildingData? = null,

    @SerializedName("facilities")
    val facilities: List<FacilityData>? = null
)

// =========================
// DATA GEDUNG DI DALAM RUANGAN
// =========================

data class RoomBuildingData(

    @SerializedName("id")
    val id: Int,

    @SerializedName("nama_gedung")
    val namaGedung: String
)

// =========================
// RESPONSE DAFTAR RUANGAN
// =========================

data class RoomResponse(

    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String,

    @SerializedName("data")
    val data: List<RoomData>? = null
)

// =========================
// RESPONSE DETAIL RUANGAN
// =========================

data class RoomDetailResponse(

    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String,

    @SerializedName("data")
    val data: RoomData? = null
)