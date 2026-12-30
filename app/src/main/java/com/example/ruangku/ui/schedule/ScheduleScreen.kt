package com.example.ruangku.ui.schedule

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.MeetingRoom
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ruangku.ui.components.RuangKuDatePickerDialog
import com.example.ruangku.ui.theme.AvailableGreen
import com.example.ruangku.ui.theme.CrimsonRed
import com.example.ruangku.ui.theme.DarkText
import com.example.ruangku.ui.theme.GrayText
import com.example.ruangku.ui.theme.WarmCream
import com.example.ruangku.ui.theme.White
import com.example.ruangku.utils.ValidationUtils
import com.example.ruangku.viewmodel.ScheduleUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleScreen(
    uiState: ScheduleUiState,
    initialRoomId: Int = 0,
    onBackClick: () -> Unit,
    onRetryClick: () -> Unit,
    onCheckAvailability: (Int, String) -> Unit
) {
    var selectedRoomId by remember(initialRoomId) { mutableIntStateOf(initialRoomId) }
    var selectedDate by remember { mutableStateOf(ValidationUtils.getJakartaTodayString()) }
    var roomExpanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    LaunchedEffect(selectedRoomId, selectedDate) {
        if (selectedRoomId > 0 && selectedDate.isNotBlank()) {
            onCheckAvailability(selectedRoomId, selectedDate)
        }
    }

    val filteredSchedules = if (selectedRoomId > 0) {
        uiState.schedules.filter { it.roomId == selectedRoomId }
    } else {
        uiState.schedules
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
                        text = "Jadwal & Ketersediaan",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )
                    Text(
                        text = "Cek jadwal penggunaan ruangan Fapertek",
                        fontSize = 12.sp,
                        color = GrayText
                    )
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Filter Ruangan & Tanggal
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ExposedDropdownMenuBox(
                        expanded = roomExpanded,
                        onExpandedChange = { roomExpanded = !roomExpanded }
                    ) {
                        val selectedRoomName = if (selectedRoomId <= 0) {
                            "Semua Ruangan"
                        } else {
                            val r = uiState.rooms.find { it.id == selectedRoomId }
                            if (r != null) {
                                val gedung = r.building?.namaGedung
                                if (!gedung.isNullOrBlank()) "${r.namaRuangan} ($gedung)" else r.namaRuangan
                            } else {
                                "Ruangan #$selectedRoomId"
                            }
                        }

                        OutlinedTextField(
                            value = selectedRoomName,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Filter Ruangan") },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = roomExpanded)
                            },
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )

                        ExposedDropdownMenu(
                            expanded = roomExpanded,
                            onDismissRequest = { roomExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Semua Ruangan") },
                                onClick = {
                                    selectedRoomId = 0
                                    roomExpanded = false
                                }
                            )
                            uiState.rooms.forEach { room ->
                                val gedung = room.building?.namaGedung
                                val label = if (!gedung.isNullOrBlank()) {
                                    "${room.namaRuangan} ($gedung)"
                                } else {
                                    room.namaRuangan
                                }
                                DropdownMenuItem(
                                    text = { Text(label) },
                                    onClick = {
                                        selectedRoomId = room.id
                                        roomExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    if (selectedRoomId > 0) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = selectedDate,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Cek Ketersediaan Tanggal") },
                                leadingIcon = {
                                    Icon(
                                        Icons.Outlined.CalendarMonth,
                                        contentDescription = null,
                                        tint = CrimsonRed
                                    )
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clickable { showDatePicker = true }
                            )
                        }
                    }
                }
            }

            // Ringkasan Ketersediaan Ruangan pada Tanggal Dipilih
            if (selectedRoomId > 0) {
                if (uiState.isCheckingAvailability) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            color = CrimsonRed,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text("Memeriksa ketersediaan...", color = GrayText, fontSize = 13.sp)
                    }
                } else {
                    uiState.availability?.let { avail ->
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
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.EventAvailable,
                                        contentDescription = null,
                                        tint = if (avail.statusRuangan == "tersedia") AvailableGreen else CrimsonRed
                                    )
                                    Text(
                                        text = "Ketersediaan ${avail.namaRuangan} (${avail.tanggal})",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = DarkText
                                    )
                                }

                                Text(
                                    text = if (avail.statusRuangan != "tersedia") {
                                        "Status ruangan: Tidak tersedia"
                                    } else if (avail.schedules.isEmpty() && avail.bookedSlots.isEmpty()) {
                                        "Ruangan kosong sepanjang jam peminjaman (07:00 - 19:00)"
                                    } else {
                                        "Terdapat ${avail.schedules.size} jadwal kegiatan dan ${avail.bookedSlots.size} peminjaman disetujui pada tanggal ini."
                                    },
                                    fontSize = 13.sp,
                                    color = GrayText
                                )

                                avail.bookedSlots.forEach { slot ->
                                    Text(
                                        text = "• Terpakai (Peminjaman): ${slot.jamMulai.take(5)} - ${slot.jamSelesai.take(5)}",
                                        fontSize = 12.sp,
                                        color = CrimsonRed
                                    )
                                }
                            }
                        }
                    }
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

                uiState.errorMessage != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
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

                filteredSchedules.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Belum ada jadwal ruangan", color = GrayText, fontSize = 15.sp)
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filteredSchedules, key = { it.id }) { schedule ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = White),
                                elevation = CardDefaults.cardElevation(2.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = schedule.namaKegiatan,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DarkText
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            Icons.Outlined.MeetingRoom,
                                            contentDescription = null,
                                            tint = CrimsonRed,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = schedule.room?.namaRuangan ?: "Ruangan #${schedule.roomId}",
                                            fontSize = 13.sp,
                                            color = DarkText
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            Icons.Outlined.AccessTime,
                                            contentDescription = null,
                                            tint = GrayText,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "${schedule.tanggal} • ${schedule.jamMulai.take(5)} - ${schedule.jamSelesai.take(5)} WIB",
                                            fontSize = 13.sp,
                                            color = GrayText
                                        )
                                    }
                                    if (!schedule.keterangan.isNullOrBlank()) {
                                        Text(
                                            text = schedule.keterangan,
                                            fontSize = 12.sp,
                                            color = GrayText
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

    if (showDatePicker) {
        RuangKuDatePickerDialog(
            initialDate = selectedDate,
            allowPastDates = false,
            restrictToCurrentYear = true,
            onDateSelected = { selectedDate = it },
            onDismiss = { showDatePicker = false }
        )
    }
}
