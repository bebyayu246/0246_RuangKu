package com.example.ruangku.data.model

import com.google.gson.annotations.SerializedName

data class FacilityData(
    @SerializedName("id")
    val id: Int,

    @SerializedName("nama_fasilitas")
    val namaFasilitas: String,

    @SerializedName("deskripsi")
    val deskripsi: String? = null
)

data class FacilityListResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String,

    @SerializedName("data")
    val data: List<FacilityData>? = null
)

data class FacilityDetailResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String,

    @SerializedName("data")
    val data: FacilityData? = null
)

data class FacilityRequest(
    @SerializedName("nama_fasilitas")
    val namaFasilitas: String,

    @SerializedName("deskripsi")
    val deskripsi: String? = null
)

data class UpdateRoomFacilitiesRequest(
    @SerializedName("facility_ids")
    val facilityIds: List<Int>
)
