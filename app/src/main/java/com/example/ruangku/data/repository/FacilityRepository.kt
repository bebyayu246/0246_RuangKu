package com.example.ruangku.data.repository

import com.example.ruangku.data.local.TokenManager
import com.example.ruangku.data.model.BaseActionResponse
import com.example.ruangku.data.model.FacilityDetailResponse
import com.example.ruangku.data.model.FacilityListResponse
import com.example.ruangku.data.model.FacilityRequest
import com.example.ruangku.data.model.RoomDetailResponse
import com.example.ruangku.data.model.UpdateRoomFacilitiesRequest
import com.example.ruangku.network.FacilityApi
import kotlinx.coroutines.flow.first
import retrofit2.Response

class FacilityRepository(
    private val api: FacilityApi,
    private val tokenManager: TokenManager
) {
    private suspend fun getAuthHeader(): String {
        val token = tokenManager.getToken.first()
            ?: throw IllegalStateException("Sesi login tidak ditemukan. Silakan login kembali.")
        return "Bearer $token"
    }

    suspend fun getAllFacilities(): Response<FacilityListResponse> {
        return api.getAllFacilities()
    }

    suspend fun createFacility(nama: String, deskripsi: String?): Response<FacilityDetailResponse> {
        return api.createFacility(
            getAuthHeader(),
            FacilityRequest(namaFasilitas = nama, deskripsi = deskripsi)
        )
    }

    suspend fun updateFacility(
        id: Int,
        nama: String,
        deskripsi: String?
    ): Response<FacilityDetailResponse> {
        return api.updateFacility(
            getAuthHeader(),
            id,
            FacilityRequest(namaFasilitas = nama, deskripsi = deskripsi)
        )
    }

    suspend fun deleteFacility(id: Int): Response<BaseActionResponse> {
        return api.deleteFacility(getAuthHeader(), id)
    }

    suspend fun updateRoomFacilities(
        roomId: Int,
        facilityIds: List<Int>
    ): Response<RoomDetailResponse> {
        return api.updateRoomFacilities(
            getAuthHeader(),
            roomId,
            UpdateRoomFacilitiesRequest(facilityIds = facilityIds)
        )
    }
}
