package com.example.ruangku.utils

import org.json.JSONObject
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

object ValidationUtils {

    private val EMAIL_REGEX =
        Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    private val NAME_ALLOWED_REGEX =
        Regex("^[\\p{L}\\s'-]+$")

    private val DATE_REGEX =
        Regex("^\\d{4}-\\d{2}-\\d{2}$")

    private val TIME_REGEX =
        Regex("^([01]\\d|2[0-3]):[0-5]\\d(:[0-5]\\d)?$")

    fun normalizeSpaces(value: String): String {
        return value.trim().replace(Regex("\\s+"), " ")
    }

    fun validateName(rawName: String): String? {
        val cleaned = normalizeSpaces(rawName)
        if (cleaned.isEmpty()) {
            return "Nama tidak boleh kosong"
        }
        if (cleaned.length > RuangKuValidationConfig.MAX_NAME_LENGTH) {
            return "Nama maksimal ${RuangKuValidationConfig.MAX_NAME_LENGTH} karakter"
        }
        if (!NAME_ALLOWED_REGEX.matches(cleaned)) {
            return "Nama hanya boleh berisi huruf dan tanda yang valid"
        }
        val letterCount = cleaned.count { it.isLetter() }
        if (letterCount < RuangKuValidationConfig.MIN_NAME_LETTERS) {
            return "Nama minimal terdiri dari ${RuangKuValidationConfig.MIN_NAME_LETTERS} huruf"
        }
        return null
    }

    fun validateEmailFormat(rawEmail: String): String? {
        val clean = rawEmail.trim().lowercase(Locale.ROOT)
        if (clean.isEmpty()) {
            return "Email tidak boleh kosong"
        }
        if (!EMAIL_REGEX.matches(clean)) {
            return "Format email tidak valid"
        }
        return null
    }

    fun isValidUmyEmail(email: String): Boolean {
        val clean = email.trim().lowercase(Locale.ROOT)
        if (!EMAIL_REGEX.matches(clean)) return false
        val parts = clean.split("@")
        if (parts.size != 2 || parts[0].isEmpty()) return false
        val domain = parts[1]
        return domain == "umy.ac.id" || domain.endsWith(".umy.ac.id")
    }

    fun validateUmyEmail(rawEmail: String): String? {
        val formatError = validateEmailFormat(rawEmail)
        if (formatError != null) return formatError

        if (!isValidUmyEmail(rawEmail)) {
            return "Email wajib menggunakan domain ${RuangKuValidationConfig.REQUIRED_EMAIL_DOMAIN}"
        }
        return null
    }

    fun validateRoomCapacity(rawCapacity: String): String? {
        val trimmed = rawCapacity.trim()
        if (trimmed.isEmpty()) {
            return "Kapasitas tidak boleh kosong"
        }
        val number = trimmed.toIntOrNull()
            ?: return "Kapasitas harus berupa angka bulat"

        if (number < RuangKuValidationConfig.MIN_ROOM_CAPACITY) {
            return "Kapasitas minimal ${RuangKuValidationConfig.MIN_ROOM_CAPACITY} orang"
        }
        if (number > RuangKuValidationConfig.MAX_ROOM_CAPACITY) {
            return "Kapasitas maksimal ${RuangKuValidationConfig.MAX_ROOM_CAPACITY} orang"
        }
        return null
    }

    fun jakartaCalendar(nowMillis: Long = System.currentTimeMillis()): Calendar {
        return Calendar.getInstance(
            TimeZone.getTimeZone(RuangKuValidationConfig.TIMEZONE_ID)
        ).apply {
            timeInMillis = nowMillis
        }
    }

    fun getJakartaCurrentYear(nowMillis: Long = System.currentTimeMillis()): Int {
        return jakartaCalendar(nowMillis).get(Calendar.YEAR)
    }

    fun getJakartaTodayString(nowMillis: Long = System.currentTimeMillis()): String {
        val cal = jakartaCalendar(nowMillis)
        return String.format(
            Locale.US,
            "%04d-%02d-%02d",
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun getJakartaMinutesOfDay(nowMillis: Long = System.currentTimeMillis()): Int {
        val cal = jakartaCalendar(nowMillis)
        return cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
    }

    fun timeToMinutes(timeStr: String): Int? {
        if (!TIME_REGEX.matches(timeStr)) return null
        val parts = timeStr.split(":")
        val hour = parts[0].toIntOrNull() ?: return null
        val minute = parts[1].toIntOrNull() ?: return null
        return hour * 60 + minute
    }

    fun formatMinutesToTime(minutes: Int): String {
        val h = minutes / 60
        val m = minutes % 60
        return String.format(Locale.US, "%02d:%02d", h, m)
    }

    fun validateBookingDate(
        dateStr: String,
        nowMillis: Long = System.currentTimeMillis()
    ): String? {
        if (dateStr.isBlank()) {
            return "Silakan pilih tanggal yang valid"
        }
        if (!DATE_REGEX.matches(dateStr)) {
            return "Silakan pilih tanggal yang valid"
        }
        val year = dateStr.substring(0, 4).toIntOrNull()
            ?: return "Silakan pilih tanggal yang valid"

        val currentYear = getJakartaCurrentYear(nowMillis)
        if (year != currentYear) {
            return "Tanggal hanya dapat dipilih pada tahun berjalan"
        }

        val todayStr = getJakartaTodayString(nowMillis)
        if (dateStr < todayStr) {
            return "Tanggal peminjaman tidak boleh berada di masa lalu"
        }
        return null
    }

    fun validateBookingTimeRange(
        dateStr: String,
        startTime: String,
        endTime: String,
        nowMillis: Long = System.currentTimeMillis()
    ): String? {
        if (startTime.isBlank()) {
            return "Silakan pilih jam mulai"
        }
        if (endTime.isBlank()) {
            return "Silakan pilih jam selesai"
        }

        val startMinutes = timeToMinutes(startTime)
            ?: return "Silakan pilih jam mulai"
        val endMinutes = timeToMinutes(endTime)
            ?: return "Silakan pilih jam selesai"

        if (endMinutes <= startMinutes) {
            return "Jam selesai harus lebih besar dari jam mulai"
        }

        val openMinutes = RuangKuValidationConfig.CAMPUS_OPEN_HOUR * 60
        val closeMinutes = RuangKuValidationConfig.CAMPUS_CLOSE_HOUR * 60

        if (startMinutes < openMinutes) {
            return "Jam peminjaman dimulai paling awal pukul 07.00 WIB"
        }

        if (endMinutes > closeMinutes) {
            return "Maksimal peminjaman ruangan hingga pukul 19.00 WIB, lewat dari itu harus melapor ke satpam"
        }

        val todayStr = getJakartaTodayString(nowMillis)
        if (dateStr == todayStr && startMinutes < getJakartaMinutesOfDay(nowMillis)) {
            return "Jam mulai tidak boleh berada di masa lalu"
        }

        return null
    }

    fun validatePurpose(rawPurpose: String): String? {
        val cleaned = normalizeSpaces(rawPurpose)
        if (cleaned.isEmpty()) {
            return "Tujuan peminjaman wajib diisi"
        }
        if (cleaned.count { it.isLetter() } < 2) {
            return "Tujuan peminjaman harus berisi teks yang jelas (minimal 2 huruf)"
        }
        return null
    }

    fun validateActivityName(rawName: String): String? {
        val cleaned = normalizeSpaces(rawName)
        if (cleaned.isEmpty()) {
            return "Nama kegiatan wajib diisi"
        }
        if (cleaned.length > 150) {
            return "Nama kegiatan maksimal 150 karakter"
        }
        if (cleaned.count { it.isLetter() } < 2) {
            return "Nama kegiatan harus berisi huruf yang jelas, tidak boleh hanya angka atau simbol"
        }
        return null
    }

    fun parseServerError(errorBody: String?, fallback: String): String {
        if (errorBody.isNullOrBlank()) return fallback
        return try {
            val message = JSONObject(errorBody).optString("message")
            message.ifBlank { fallback }
        } catch (_: Exception) {
            fallback
        }
    }
}
