package com.example.ruangku.ui.booking

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.MeetingRoom
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.example.ruangku.data.local.LocalReportStorage
import com.example.ruangku.data.model.BookingData
import com.example.ruangku.data.model.bookingStatusColor
import com.example.ruangku.data.model.bookingStatusLabel
import com.example.ruangku.ui.components.SearchBarField
import com.example.ruangku.ui.theme.CrimsonRed
import com.example.ruangku.ui.theme.DarkText
import com.example.ruangku.ui.theme.GrayText
import com.example.ruangku.ui.theme.WarmCream
import com.example.ruangku.ui.theme.White
import com.example.ruangku.viewmodel.BookingUiState

@Composable
fun BookingHistoryScreen(
    uiState: BookingUiState,
    onBackClick: () -> Unit,
    onRetryClick: () -> Unit,
    onEditClick: (BookingData) -> Unit,
    onCancelConfirm: (Int) -> Unit,
    onMessageShown: () -> Unit
) {
    val context = LocalContext.current
    var bookingToCancel by remember { mutableStateOf<BookingData?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var savedFilePreview by remember { mutableStateOf<String?>(null) }

    val filteredBookings = remember(uiState.myBookings, searchQuery) {
        if (searchQuery.isBlank()) {
            uiState.myBookings
        } else {
            val q = searchQuery.trim().lowercase()
            uiState.myBookings.filter { b ->
                b.room?.namaRuangan.orEmpty().lowercase().contains(q) ||
                    b.tujuan.lowercase().contains(q) ||
                    b.tanggalPeminjaman.lowercase().contains(q)
            }
        }
    }

    LaunchedEffect(uiState.successMessage) {
        uiState.successMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            onMessageShown()
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            onMessageShown()
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        containerColor = WarmCream,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(White)
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Kembali",
                        tint = CrimsonRed
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Riwayat Peminjaman",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )
                    Text(
                        text = "Daftar pengajuan & status peminjaman Anda",
                        fontSize = 12.sp,
                        color = GrayText
                    )
                }

                IconButton(
                    onClick = {
                        val file = LocalReportStorage.saveBookingSummary(context, uiState.myBookings)
                        Toast.makeText(
                            context,
                            "Disimpan ke ${file.name}",
                            Toast.LENGTH_SHORT
                        ).show()
                        savedFilePreview = LocalReportStorage.readBookingSummary(context)
                    }
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Save,
                        contentDescription = "Simpan & Baca File Lokal",
                        tint = CrimsonRed
                    )
                }

                Icon(
                    imageVector = Icons.Outlined.History,
                    contentDescription = null,
                    tint = CrimsonRed,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            when {
                uiState.isLoading -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(color = CrimsonRed)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Memuat riwayat peminjaman...", color = GrayText)
                    }
                }

                uiState.errorMessage != null && uiState.myBookings.isEmpty() -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(uiState.errorMessage, color = GrayText, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = onRetryClick,
                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed)
                        ) {
                            Text("Coba Lagi")
                        }
                    }
                }

                uiState.myBookings.isEmpty() -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.History,
                            contentDescription = null,
                            tint = CrimsonRed,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Belum ada riwayat peminjaman",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkText
                        )
                    }
                }

                else -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        SearchBarField(
                            query = searchQuery,
                            onQueryChange = { searchQuery = it },
                            placeholder = "Cari ruangan, tujuan, atau tanggal..."
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        if (filteredBookings.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Peminjaman tidak ditemukan", color = GrayText)
                            }
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                items(filteredBookings, key = { it.id }) { booking ->
                            val statusColor = bookingStatusColor(booking.status)
                            val statusText = bookingStatusLabel(booking.status)

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = White),
                                elevation = CardDefaults.cardElevation(2.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.MeetingRoom,
                                                contentDescription = null,
                                                tint = CrimsonRed,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Text(
                                                text = booking.room?.namaRuangan
                                                    ?: "Ruangan #${booking.roomId}",
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = DarkText
                                            )
                                        }

                                        Box(
                                            modifier = Modifier
                                                .background(
                                                    color = statusColor.copy(alpha = 0.14f),
                                                    shape = RoundedCornerShape(8.dp)
                                                )
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = statusText,
                                                color = statusColor,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.AccessTime,
                                            contentDescription = null,
                                            tint = GrayText,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "${booking.tanggalPeminjaman} • ${booking.jamMulai.take(5)} - ${booking.jamSelesai.take(5)} WIB",
                                            fontSize = 13.sp,
                                            color = GrayText
                                        )
                                    }

                                    Text(
                                        text = "Tujuan: ${booking.tujuan}",
                                        fontSize = 13.sp,
                                        color = DarkText
                                    )

                                    if (!booking.catatanAdmin.isNullOrBlank()) {
                                        Text(
                                            text = "Catatan Admin: ${booking.catatanAdmin}",
                                            fontSize = 12.sp,
                                            color = CrimsonRed
                                        )
                                    }

                                    if (booking.status == "pending" || booking.status == "approved") {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                                        ) {
                                            if (booking.status == "pending") {
                                                OutlinedButton(
                                                    enabled = !uiState.isSaving,
                                                    onClick = { onEditClick(booking) },
                                                    shape = RoundedCornerShape(10.dp)
                                                ) {
                                                    Icon(
                                                        Icons.Outlined.Edit,
                                                        contentDescription = null,
                                                        tint = CrimsonRed,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Spacer(modifier = Modifier.size(4.dp))
                                                    Text("Edit", color = CrimsonRed, fontSize = 12.sp)
                                                }
                                            }

                                            TextButton(
                                                enabled = !uiState.isSaving,
                                                onClick = { bookingToCancel = booking }
                                            ) {
                                                Icon(
                                                    Icons.Outlined.Cancel,
                                                    contentDescription = null,
                                                    tint = CrimsonRed,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.size(4.dp))
                                                Text(
                                                    text = if (booking.status == "pending") {
                                                        "Batalkan"
                                                    } else {
                                                        "Ajukan Pembatalan"
                                                    },
                                                    color = CrimsonRed,
                                                    fontSize = 12.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                        }
                    }
                }
            }
        }
    }

    savedFilePreview?.let { content ->
        AlertDialog(
            onDismissRequest = { savedFilePreview = null },
            containerColor = White,
            icon = {
                Icon(
                    imageVector = Icons.Outlined.Description,
                    contentDescription = null,
                    tint = CrimsonRed
                )
            },
            title = {
                Text("File Lokal Tersimpan", fontWeight = FontWeight.Bold)
            },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(text = content, fontSize = 12.sp, color = DarkText)
                }
            },
            confirmButton = {
                TextButton(onClick = { savedFilePreview = null }) {
                    Text("Tutup", color = CrimsonRed)
                }
            }
        )
    }

    bookingToCancel?.let { booking ->
        val isPending = booking.status == "pending"
        AlertDialog(
            onDismissRequest = { bookingToCancel = null },
            containerColor = White,
            title = {
                Text(
                    text = if (isPending) "Batalkan Peminjaman?" else "Ajukan Pembatalan?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = if (isPending) {
                        "Apakah Anda yakin ingin membatalkan peminjaman ini?"
                    } else {
                        "Peminjaman ini sudah disetujui. Permintaan pembatalan akan dikirim ke Admin untuk diproses. Lanjutkan?"
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCancelConfirm(booking.id)
                        bookingToCancel = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed)
                ) {
                    Text("Ya, Lanjutkan")
                }
            },
            dismissButton = {
                TextButton(onClick = { bookingToCancel = null }) {
                    Text("Batal", color = GrayText)
                }
            }
        )
    }
}
