package com.example.ruangku.utils

object RuangKuValidationConfig {
    const val REQUIRED_EMAIL_DOMAIN = "@umy.ac.id"
    const val MIN_NAME_LETTERS = 2
    const val MAX_NAME_LENGTH = 100
    const val MIN_ROOM_CAPACITY = 1
    const val MAX_ROOM_CAPACITY = 300 // Sementara, perlu konfirmasi
    const val CAMPUS_OPEN_HOUR = 7
    const val CAMPUS_CLOSE_HOUR = 19 // Maksimal peminjaman pukul 19.00 WIB
    const val MIN_PASSWORD_LENGTH = 8
    const val TIMEZONE_ID = "Asia/Jakarta"
}
