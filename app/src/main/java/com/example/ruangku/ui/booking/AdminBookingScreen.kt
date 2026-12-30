package com.example.ruangku.ui.booking

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ruangku.data.model.BookingData
import com.example.ruangku.data.model.bookingStatusColor
import com.example.ruangku.data.model.bookingStatusLabel
import com.example.ruangku.ui.components.SearchBarField
import com.example.ruangku.ui.theme.AvailableGreen
import com.example.ruangku.ui.theme.CrimsonRed
import com.example.ruangku.ui.theme.DarkText
import com.example.ruangku.ui.theme.GrayText
import com.example.ruangku.ui.theme.SoftBlush
import com.example.ruangku.ui.theme.WarmCream
import com.example.ruangku.ui.theme.White
import com.example.ruangku.viewmodel.BookingUiState

@Composable
fun AdminBookingScreen(
    uiState: BookingUiState,
    onBackClick: () -> Unit,
    onRetryClick: () -> Unit,
    onReviewBooking: (Int, String, String?) -> Unit,
    onMessageShown: () -> Unit
) {
    val context = LocalContext.current

    var selectedFilter by remember { mutableStateOf("all") }
    var searchQuery by remember { mutableStateOf("") }
    var detailBooking by remember { mutableStateOf<BookingData?>(null) }

    var pendingDecision by remember { mutableStateOf<Pair<BookingData, String>?>(null) }
    var rejectReason by remember { mutableStateOf("") }
    var reasonError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(uiState.successMessage) {
        uiState.successMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            detailBooking = null
            pendingDecision = null
            rejectReason = ""
            onMessageShown()
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            onMessageShown()
        }
    }

    val filteredBookings = remember(uiState.allBookings, selectedFilter, searchQuery) {
        val byStatus = when (selectedFilter) {
            "all" -> uiState.allBookings
            else -> uiState.allBookings.filter { it.status == selectedFilter }
        }
        if (searchQuery.isBlank()) {
            byStatus
        } else {
            val q = searchQuery.trim().lowercase()
            byStatus.filter { b ->
                b.user?.nama.orEmpty().lowercase().contains(q) ||
                    b.room?.namaRuangan.orEmpty().lowercase().contains(q) ||
                    b.tujuan.lowercase().contains(q) ||
                    b.tanggalPeminjaman.lowercase().contains(q)
            }
        }
    }

    val filters = listOf(
        "all" to "Semua",
        "pending" to "Menunggu",
        "approved" to "Disetujui",
        "rejected" to "Ditolak",
        "cancellation_requested" to "Pembatalan"
    )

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
                    .padding(12.dp),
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
                        text = "Kelola Peminjaman",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )
                    Text(
                        text = "Persetujuan & penolakan peminjaman ruangan",
                        fontSize = 12.sp,
                        color = GrayText
                    )
                }

                Icon(
                    imageVector = Icons.Outlined.EventAvailable,
                    contentDescription = null,
                    tint = CrimsonRed,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SearchBarField(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "Cari peminjam, ruangan, tujuan, atau tanggal..."
            )

            // Filter Status
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filters.forEach { (key, label) ->
                    FilterChip(
                        selected = selectedFilter == key,
                        onClick = { selectedFilter = key },
                        label = { Text(label, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SoftBlush,
                            selectedLabelColor = CrimsonRed
                        )
                    )
                }
            }

            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = CrimsonRed)
                    }
                }

                uiState.errorMessage != null && uiState.allBookings.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(uiState.errorMessage, color = GrayText)
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = onRetryClick,
                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed)
                        ) {
                            Text("Coba Lagi")
                        }
                    }
                }

                filteredBookings.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Belum ada peminjaman", color = GrayText)
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filteredBookings, key = { it.id }) { booking ->
                            val statusColor = bookingStatusColor(booking.status)
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { detailBooking = booking },
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = White),
                                elevation = CardDefaults.cardElevation(2.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = booking.user?.nama ?: "Pengguna #${booking.userId}",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = DarkText
                                        )
                                        Box(
                                            modifier = Modifier
                                                .background(
                                                    color = statusColor.copy(alpha = 0.14f),
                                                    shape = RoundedCornerShape(8.dp)
                                                )
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = bookingStatusLabel(booking.status),
                                                color = statusColor,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }

                                    Text(
                                        text = "Ruangan: ${booking.room?.namaRuangan ?: "Ruangan #${booking.roomId}"}",
                                        fontSize = 13.sp,
                                        color = DarkText
                                    )
                                    Text(
                                        text = "${booking.tanggalPeminjaman} • ${booking.jamMulai.take(5)} - ${booking.jamSelesai.take(5)} WIB",
                                        fontSize = 13.sp,
                                        color = GrayText
                                    )
                                    Text(
                                        text = "Tujuan: ${booking.tujuan}",
                                        fontSize = 13.sp,
                                        color = GrayText
                                    )

                                    if (booking.status == "pending") {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                                        ) {
                                            OutlinedButton(
                                                enabled = !uiState.isSaving,
                                                onClick = {
                                                    rejectReason = ""
                                                    reasonError = null
                                                    pendingDecision = booking to "rejected"
                                                }
                                            ) {
                                                Text("Tolak", color = CrimsonRed, fontSize = 12.sp)
                                            }
                                            Button(
                                                enabled = !uiState.isSaving,
                                                onClick = {
                                                    rejectReason = ""
                                                    reasonError = null
                                                    pendingDecision = booking to "approved"
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = AvailableGreen)
                                            ) {
                                                Text("Setujui", fontSize = 12.sp)
                                            }
                                        }
                                    } else if (booking.status == "cancellation_requested") {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                                        ) {
                                            OutlinedButton(
                                                enabled = !uiState.isSaving,
                                                onClick = {
                                                    rejectReason = ""
                                                    reasonError = null
                                                    pendingDecision = booking to "approved"
                                                }
                                            ) {
                                                Text("Tolak Pembatalan", color = CrimsonRed, fontSize = 12.sp)
                                            }
                                            Button(
                                                enabled = !uiState.isSaving,
                                                onClick = {
                                                    rejectReason = ""
                                                    reasonError = null
                                                    pendingDecision = booking to "cancelled"
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed)
                                            ) {
                                                Text("Setujui Pembatalan", fontSize = 12.sp)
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

    // Detail Dialog
    detailBooking?.let { b ->
        AlertDialog(
            onDismissRequest = { detailBooking = null },
            containerColor = White,
            title = { Text("Detail Peminjaman", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Peminjam: ${b.user?.nama ?: "-"} (${b.user?.email ?: "-"})", fontSize = 13.sp)
                    Text("Ruangan: ${b.room?.namaRuangan ?: "-"}", fontSize = 13.sp)
                    Text("Gedung: ${b.room?.building?.namaGedung ?: "-"}", fontSize = 13.sp)
                    Text("Tanggal: ${b.tanggalPeminjaman}", fontSize = 13.sp)
                    Text("Jam: ${b.jamMulai.take(5)} - ${b.jamSelesai.take(5)} WIB", fontSize = 13.sp)
                    Text("Tujuan: ${b.tujuan}", fontSize = 13.sp)
                    Text("Status: ${bookingStatusLabel(b.status)}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    if (!b.catatanAdmin.isNullOrBlank()) {
                        Text("Catatan Admin: ${b.catatanAdmin}", fontSize = 13.sp, color = CrimsonRed)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { detailBooking = null }) {
                    Text("Tutup", color = CrimsonRed)
                }
            }
        )
    }

    // Konfirmasi Keputusan Admin
    pendingDecision?.let { (booking, targetStatus) ->
        val needsReason =
            (booking.status == "pending" && targetStatus == "rejected") ||
                (booking.status == "cancellation_requested" && targetStatus == "approved")

        val dialogTitle = when {
            booking.status == "pending" && targetStatus == "approved" -> "Setujui peminjaman ini?"
            booking.status == "pending" && targetStatus == "rejected" -> "Tolak peminjaman ini?"
            booking.status == "cancellation_requested" && targetStatus == "cancelled" -> "Setujui pembatalan ini?"
            else -> "Tolak permintaan pembatalan?"
        }

        AlertDialog(
            onDismissRequest = { if (!uiState.isSaving) pendingDecision = null },
            containerColor = White,
            title = { Text(dialogTitle, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "${booking.user?.nama ?: "User"} • ${booking.room?.namaRuangan ?: ""} (${booking.tanggalPeminjaman})",
                        fontSize = 13.sp,
                        color = GrayText
                    )
                    if (needsReason) {
                        OutlinedTextField(
                            value = rejectReason,
                            onValueChange = {
                                rejectReason = it
                                reasonError = null
                            },
                            label = { Text("Alasan Penolakan (Wajib)") },
                            isError = reasonError != null,
                            supportingText = { reasonError?.let { Text(it) } },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = !uiState.isSaving,
                    onClick = {
                        if (needsReason && rejectReason.isBlank()) {
                            reasonError = "Alasan penolakan wajib diisi"
                        } else {
                            onReviewBooking(
                                booking.id,
                                targetStatus,
                                rejectReason.trim().ifBlank { null }
                            )
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (targetStatus == "approved" && booking.status == "pending") {
                            AvailableGreen
                        } else {
                            CrimsonRed
                        }
                    )
                ) {
                    Text("Konfirmasi")
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !uiState.isSaving,
                    onClick = { pendingDecision = null }
                ) {
                    Text("Batal", color = GrayText)
                }
            }
        )
    }
}
