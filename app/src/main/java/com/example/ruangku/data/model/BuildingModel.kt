
package com.example.ruangku.data.model

import com.google.gson.annotations.SerializedName

data class BuildingData(
    @SerializedName("id")
    val id: Int,

    @SerializedName("nama_gedung")
    val namaGedung: String,

    @SerializedName("deskripsi")
    val deskripsi: String?,

    @SerializedName("lokasi")
    val lokasi: String?
)

data class BuildingRequest(
    @SerializedName("nama_gedung")
    val namaGedung: String,

    @SerializedName("deskripsi")
    val deskripsi: String?,

    @SerializedName("lokasi")
    val lokasi: String?
)

data class BuildingResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String,

    @SerializedName("data")
    val data: List<BuildingData>
)

data class BuildingDetailResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String,

    @SerializedName("data")
    val data: BuildingData?
)

data class BuildingActionResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String,

    @SerializedName("data")
    val data: BuildingData?
)
