
package com.example.ruangku.data.repository

import com.example.ruangku.data.local.TokenManager
import com.example.ruangku.data.model.BuildingData
import com.example.ruangku.data.model.BuildingRequest
import com.example.ruangku.network.BuildingApi
import kotlinx.coroutines.flow.first
import java.io.IOException

class BuildingRepository(
    private val buildingApi: BuildingApi,
    private val tokenManager: TokenManager
) {

    // Mengambil token Admin
    private suspend fun getAuthorizationToken(): String {
        val token = tokenManager.getToken.first()

        if (token.isNullOrBlank()) {
            throw IOException("Token login tidak ditemukan. Silakan login kembali.")
        }

        return "Bearer $token"
    }

    // Mengambil semua gedung
    suspend fun getAllBuildings(): List<BuildingData> {

        val response = buildingApi.getAllBuildings()

        if (!response.isSuccessful) {
            throw IOException("Gagal mengambil data gedung (${response.code()})")
        }

        val body = response.body()
            ?: throw IOException("Respons gedung kosong")

        if (!body.success) {
            throw IOException(body.message)
        }

        return body.data
    }

    // Mengambil detail gedung
    suspend fun getBuildingById(id: Int): BuildingData {

        val response = buildingApi.getBuildingById(id)

        if (!response.isSuccessful) {
            throw IOException("Gagal mengambil detail gedung (${response.code()})")
        }

        val body = response.body()
            ?: throw IOException("Respons detail gedung kosong")

        if (!body.success) {
            throw IOException(body.message)
        }

        return body.data
            ?: throw IOException("Data gedung tidak ditemukan")
    }

    // Menambahkan gedung
    suspend fun createBuilding(request: BuildingRequest): String {

        val response = buildingApi.createBuilding(
            token = getAuthorizationToken(),
            request = request
        )

        if (!response.isSuccessful) {
            throw IOException(
                "Gagal menambahkan gedung (${response.code()}): ${response.errorBody()?.string().orEmpty()}"
            )
        }

        val body = response.body()
            ?: throw IOException("Respons server kosong")

        if (!body.success) {
            throw IOException(body.message)
        }

        return body.message
    }

    // Mengubah gedung
    suspend fun updateBuilding(
        id: Int,
        request: BuildingRequest
    ): String {

        val response = buildingApi.updateBuilding(
            token = getAuthorizationToken(),
            id = id,
            request = request
        )

        if (!response.isSuccessful) {
            throw IOException(
                "Gagal mengubah gedung (${response.code()}): ${response.errorBody()?.string().orEmpty()}"
            )
        }

        val body = response.body()
            ?: throw IOException("Respons server kosong")

        if (!body.success) {
            throw IOException(body.message)
        }

        return body.message
    }

    // Menghapus gedung
    suspend fun deleteBuilding(id: Int): String {

        val response = buildingApi.deleteBuilding(
            token = getAuthorizationToken(),
            id = id
        )

        if (!response.isSuccessful) {
            throw IOException(
                "Gagal menghapus gedung (${response.code()}): ${response.errorBody()?.string().orEmpty()}"
            )
        }

        val body = response.body()
            ?: throw IOException("Respons server kosong")

        if (!body.success) {
            throw IOException(body.message)
        }

        return body.message
    }
}
