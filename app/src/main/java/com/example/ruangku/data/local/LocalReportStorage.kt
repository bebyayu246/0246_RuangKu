package com.example.ruangku.data.local

import android.content.Context
import com.example.ruangku.data.model.BookingData
import com.example.ruangku.data.model.bookingStatusLabel
import java.io.File

/**
 * Menyimpan dan membaca ringkasan riwayat peminjaman ke file lokal internal aplikasi.
 */
object LocalReportStorage {

    private const val FILE_NAME = "riwayat_peminjaman_ruangku.txt"

    fun saveBookingSummary(context: Context, bookings: List<BookingData>): File {
        val file = File(context.filesDir, FILE_NAME)
        val content = buildString {
            appendLine("=== RINGKASAN PEMINJAMAN RUANGKU ===")
            appendLine("Total data: ${bookings.size}")
            appendLine()
            if (bookings.isEmpty()) {
                appendLine("Belum ada data peminjaman.")
            } else {
                bookings.forEachIndexed { index, b ->
                    val roomName = b.room?.namaRuangan ?: "Ruangan #${b.roomId}"
                    appendLine("${index + 1}. $roomName")
                    appendLine("   Tanggal : ${b.tanggalPeminjaman} (${b.jamMulai.take(5)} - ${b.jamSelesai.take(5)} WIB)")
                    appendLine("   Tujuan  : ${b.tujuan}")
                    appendLine("   Status  : ${bookingStatusLabel(b.status)}")
                    if (!b.catatanAdmin.isNullOrBlank()) {
                        appendLine("   Catatan : ${b.catatanAdmin}")
                    }
                    appendLine()
                }
            }
        }
        file.writeText(content, Charsets.UTF_8)
        return file
    }

    fun readBookingSummary(context: Context): String? {
        val file = File(context.filesDir, FILE_NAME)
        return if (file.exists()) file.readText(Charsets.UTF_8) else null
    }
}
