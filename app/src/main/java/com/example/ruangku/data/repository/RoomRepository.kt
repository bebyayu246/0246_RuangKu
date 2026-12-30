package com.example.ruangku.data.repository

import com.example.ruangku.network.RoomApi

class RoomRepository(

    private val roomApi: RoomApi
) {

    // =========================
    // MENGAMBIL SEMUA RUANGAN
    // =========================

    suspend fun getAllRooms() =

        roomApi.getAllRooms()

    // =========================
    // MENGAMBIL DETAIL RUANGAN
    // =========================

    suspend fun getRoomById(

        id: Int
    ) = roomApi.getRoomById(id)

    // =========================
    // MENGAMBIL RUANGAN
    // BERDASARKAN GEDUNG
    // =========================

    suspend fun getRoomsByBuilding(

        buildingId: Int
    ) = roomApi.getRoomsByBuilding(buildingId)
}