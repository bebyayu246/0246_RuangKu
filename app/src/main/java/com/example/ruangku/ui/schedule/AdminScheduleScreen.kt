package com.example.ruangku.ui.schedule

import android.widget.Toast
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.ruangku.data.model.ScheduleData
import com.example.ruangku.ui.components.RuangKuDatePickerDialog
import com.example.ruangku.ui.components.RuangKuTimePickerDialog
import com.example.ruangku.ui.components.SearchBarField
import com.example.ruangku.ui.theme.CrimsonRed
import com.example.ruangku.ui.theme.DarkText
import com.example.ruangku.ui.theme.GrayText
import com.example.ruangku.ui.theme.WarmCream
import com.example.ruangku.ui.theme.White
import com.example.ruangku.utils.ValidationUtils
import com.example.ruangku.viewmodel.ScheduleUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScheduleScreen(
    uiState: ScheduleUiState,
    onBackClick: () -> Unit,
    onRetryClick: () -> Unit,
    onAddClick: (Int, String, String, String, String, String) -> Unit,
    onEditClick: (Int, Int, String, String, String, String, String) -> Unit,
    onDeleteClick: (Int) -> Unit,
    onMessageShown: () -> Unit
) {
    val context = LocalContext.current

    var showForm by remember { mutableStateOf(false) }
    var editingSchedule by remember { mutableStateOf<ScheduleData?>(null) }
    var deletingSchedule by remember { mutableStateOf<ScheduleData?>(null) }

    var roomId by remember { mutableIntStateOf(0) }
    var namaKegiatan by remember { mutableStateOf("") }
    var tanggal by remember { mutableStateOf(ValidationUtils.getJakartaTodayString()) }
    var jamMulai by remember { mutableStateOf("08:00") }
    var jamSelesai by remember { mutableStateOf("10:00") }
    var keterangan by remember { mutableStateOf("") }

    var roomExpanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showStartTimePicker by remember { mutableStateOf(false) }
    var showEndTimePicker by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredSchedules = remember(uiState.schedules, searchQuery) {
        if (searchQuery.isBlank()) {
            uiState.schedules
        } else {
            val q = searchQuery.trim().lowercase()
            uiState.schedules.filter { s ->
                s.namaKegiatan.lowercase().contains(q) ||
                    s.room?.namaRuangan.orEmpty().lowercase().contains(q) ||
                    s.tanggal.lowercase().contains(q)
            }
        }
    }

    LaunchedEffect(uiState.successMessage) {
        uiState.successMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            showForm = false
            editingSchedule = null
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
                        text = "Kelola Jadwal Ruangan",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )
                    Text(
                        text = "Jadwal kuliah & kegiatan Fapertek",
                        fontSize = 12.sp,
                        color = GrayText
                    )
                }

                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = null,
                    tint = CrimsonRed,
                    modifier = Modifier.size(28.dp)
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    onMessageShown()
                    editingSchedule = null
                    roomId = 0
                    namaKegiatan = ""
                    tanggal = ValidationUtils.getJakartaTodayString()
                    jamMulai = "08:00"
                    jamSelesai = "10:00"
                    keterangan = ""
                    showForm = true
                },
                containerColor = CrimsonRed,
                contentColor = White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah jadwal")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(18.dp)
        ) {
            if (uiState.errorMessage != null && !showForm) {
                Text(uiState.errorMessage, color = Color.Red, fontSize = 13.sp)
                TextButton(onClick = onRetryClick) {
                    Text("Coba Lagi", color = CrimsonRed)
                }
            }

            SearchBarField(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "Cari nama kegiatan, ruangan, atau tanggal..."
            )

            Spacer(modifier = Modifier.height(12.dp))

            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = CrimsonRed)
                    }
                }

                filteredSchedules.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            if (searchQuery.isNotBlank()) "Jadwal tidak ditemukan" else "Belum ada jadwal ruangan",
                            color = GrayText
                        )
                    }
                }

                else -> {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(filteredSchedules, key = { it.id }) { item ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = White),
                                elevation = CardDefaults.cardElevation(2.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = item.namaKegiatan,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DarkText
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Ruangan: ${item.room?.namaRuangan ?: "Ruangan #${item.roomId}"}",
                                        fontSize = 13.sp,
                                        color = GrayText
                                    )
                                    Text(
                                        text = "${item.tanggal} • ${item.jamMulai.take(5)} - ${item.jamSelesai.take(5)} WIB",
                                        fontSize = 13.sp,
                                        color = GrayText
                                    )
                                    if (!item.keterangan.isNullOrBlank()) {
                                        Text(
                                            text = item.keterangan,
                                            fontSize = 12.sp,
                                            color = GrayText
                                        )
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        TextButton(
                                            onClick = {
                                                onMessageShown()
                                                editingSchedule = item
                                                roomId = item.roomId
                                                namaKegiatan = item.namaKegiatan
                                                tanggal = item.tanggal
                                                jamMulai = item.jamMulai.take(5)
                                                jamSelesai = item.jamSelesai.take(5)
                                                keterangan = item.keterangan.orEmpty()
                                                showForm = true
                                            }
                                        ) {
                                            Icon(Icons.Default.Edit, contentDescription = null, tint = CrimsonRed)
                                            Text("Edit", color = CrimsonRed)
                                        }
                                        TextButton(
                                            onClick = {
                                                onMessageShown()
                                                deletingSchedule = item
                                            }
                                        ) {
                                            Icon(Icons.Default.Delete, contentDescription = null, tint = Color.Red)
                                            Text("Hapus", color = Color.Red)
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

    if (showForm) {
        AlertDialog(
            onDismissRequest = {
                if (!uiState.isSaving) {
                    showForm = false
                    onMessageShown()
                }
            },
            containerColor = White,
            title = {
                Text(
                    if (editingSchedule == null) "Tambah Jadwal" else "Edit Jadwal",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ExposedDropdownMenuBox(
                        expanded = roomExpanded,
                        onExpandedChange = { roomExpanded = !roomExpanded }
                    ) {
                        val selectedRoom = uiState.rooms.find { it.id == roomId }
                        OutlinedTextField(
                            value = selectedRoom?.namaRuangan ?: "Pilih Ruangan",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Ruangan") },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = roomExpanded)
                            },
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                        )

                        ExposedDropdownMenu(
                            expanded = roomExpanded,
                            onDismissRequest = { roomExpanded = false }
                        ) {
                            uiState.rooms.forEach { room ->
                                DropdownMenuItem(
                                    text = { Text(room.namaRuangan) },
                                    onClick = {
                                        roomId = room.id
                                        roomExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    val activityError = if (namaKegiatan.isNotEmpty()) {
                        ValidationUtils.validateActivityName(namaKegiatan)
                    } else {
                        "Nama kegiatan wajib diisi"
                    }
                    OutlinedTextField(
                        value = namaKegiatan,
                        onValueChange = { namaKegiatan = it },
                        label = { Text("Nama Kegiatan") },
                        singleLine = true,
                        isError = activityError != null,
                        supportingText = {
                            activityError?.let { Text(it) }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = tanggal,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Tanggal") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clickable { showDatePicker = true }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            OutlinedTextField(
                                value = jamMulai,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Jam Mulai") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clickable { showStartTimePicker = true }
                            )
                        }

                        Box(modifier = Modifier.weight(1f)) {
                            OutlinedTextField(
                                value = jamSelesai,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Jam Selesai") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clickable { showEndTimePicker = true }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = keterangan,
                        onValueChange = { keterangan = it },
                        label = { Text("Keterangan (Opsional)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    uiState.errorMessage?.let {
                        Text(it, color = Color.Red, fontSize = 12.sp)
                    }

                    if (uiState.isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                            color = CrimsonRed
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = !uiState.isSaving &&
                        roomId > 0 &&
                        ValidationUtils.validateActivityName(namaKegiatan) == null,
                    onClick = {
                        val existing = editingSchedule
                        if (existing == null) {
                            onAddClick(roomId, namaKegiatan, tanggal, jamMulai, jamSelesai, keterangan)
                        } else {
                            onEditClick(existing.id, roomId, namaKegiatan, tanggal, jamMulai, jamSelesai, keterangan)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed)
                ) {
                    Text(if (editingSchedule == null) "Simpan" else "Perbarui")
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !uiState.isSaving,
                    onClick = {
                        showForm = false
                        onMessageShown()
                    }
                ) {
                    Text("Batal", color = GrayText)
                }
            }
        )
    }

    if (showDatePicker) {
        RuangKuDatePickerDialog(
            initialDate = tanggal,
            allowPastDates = false,
            restrictToCurrentYear = true,
            onDateSelected = { tanggal = it },
            onDismiss = { showDatePicker = false }
        )
    }

    if (showStartTimePicker) {
        RuangKuTimePickerDialog(
            initialTime = jamMulai,
            defaultHour = 8,
            onTimeSelected = { jamMulai = it },
            onDismiss = { showStartTimePicker = false }
        )
    }

    if (showEndTimePicker) {
        RuangKuTimePickerDialog(
            initialTime = jamSelesai,
            defaultHour = 10,
            onTimeSelected = { jamSelesai = it },
            onDismiss = { showEndTimePicker = false }
        )
    }

    deletingSchedule?.let { item ->
        AlertDialog(
            onDismissRequest = { if (!uiState.isSaving) deletingSchedule = null },
            containerColor = White,
            title = { Text("Hapus Jadwal?") },
            text = { Text("Apakah Anda yakin ingin menghapus jadwal ${item.namaKegiatan}?") },
            confirmButton = {
                TextButton(
                    enabled = !uiState.isSaving,
                    onClick = {
                        onDeleteClick(item.id)
                        deletingSchedule = null
                    }
                ) {
                    Text("Ya, Hapus", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingSchedule = null }) {
                    Text("Batal", color = GrayText)
                }
            }
        )
    }
}
