package com.example.ruangku.ui.booking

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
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
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ruangku.data.model.BookingData
import com.example.ruangku.ui.components.RuangKuDatePickerDialog
import com.example.ruangku.ui.components.RuangKuTimePickerDialog
import com.example.ruangku.ui.theme.AvailableGreen
import com.example.ruangku.ui.theme.CrimsonRed
import com.example.ruangku.ui.theme.DarkText
import com.example.ruangku.ui.theme.GrayText
import com.example.ruangku.ui.theme.WarmCream
import com.example.ruangku.ui.theme.White
import com.example.ruangku.utils.RuangKuValidationConfig
import com.example.ruangku.utils.ValidationUtils
import com.example.ruangku.viewmodel.BookingUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingScreen(
    uiState: BookingUiState,
    editingBooking: BookingData? = null,
    initialRoomId: Int = 0,
    onBackClick: () -> Unit,
    onRetryRoomsClick: () -> Unit,
    onCheckAvailability: (Int, String, String, String) -> Unit,
    onSubmitBooking: (Int, String, String, String, String) -> Unit,
    onUpdateBooking: (Int, Int, String, String, String, String) -> Unit,
    onMessageShown: () -> Unit
) {
    val context = LocalContext.current
    val isEditMode = editingBooking != null

    var selectedRoomId by remember(editingBooking, initialRoomId) {
        mutableIntStateOf(editingBooking?.roomId ?: initialRoomId)
    }
    var tanggal by remember(editingBooking) {
        mutableStateOf(
            editingBooking?.tanggalPeminjaman ?: ValidationUtils.getJakartaTodayString()
        )
    }
    var jamMulai by remember(editingBooking) {
        mutableStateOf(editingBooking?.jamMulai?.take(5) ?: "")
    }
    var jamSelesai by remember(editingBooking) {
        mutableStateOf(editingBooking?.jamSelesai?.take(5) ?: "")
    }
    var tujuan by remember(editingBooking) {
        mutableStateOf(editingBooking?.tujuan ?: "")
    }

    var roomExpanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showStartTimePicker by remember { mutableStateOf(false) }
    var showEndTimePicker by remember { mutableStateOf(false) }

    var roomError by remember { mutableStateOf<String?>(null) }
    var dateError by remember { mutableStateOf<String?>(null) }
    var timeError by remember { mutableStateOf<String?>(null) }
    var purposeError by remember { mutableStateOf<String?>(null) }

    val selectableRooms = remember(uiState.rooms, editingBooking) {
        uiState.rooms.filter {
            it.status == "tersedia" || it.id == editingBooking?.roomId
        }
    }

    LaunchedEffect(selectedRoomId, tanggal, jamMulai, jamSelesai) {
        if (selectedRoomId > 0 && tanggal.isNotBlank() && jamMulai.isNotBlank() && jamSelesai.isNotBlank()) {
            onCheckAvailability(selectedRoomId, tanggal, jamMulai, jamSelesai)
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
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
                        text = if (isEditMode) "Edit Peminjaman" else "Ajukan Peminjaman",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )
                    Text(
                        text = "Jam peminjaman ${
                            String.format("%02d:00", RuangKuValidationConfig.CAMPUS_OPEN_HOUR)
                        } - ${
                            String.format("%02d:00", RuangKuValidationConfig.CAMPUS_CLOSE_HOUR)
                        } WIB (lewat 19:00 lapor satpam)",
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
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = White),
                elevation = CardDefaults.cardElevation(3.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // PILIH RUANGAN (EXPOSED DROPDOWN)
                    when {
                        uiState.isRoomsLoading -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CircularProgressIndicator(
                                    color = CrimsonRed,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text("Memuat daftar ruangan...", color = GrayText, fontSize = 13.sp)
                            }
                        }

                        uiState.roomsError != null -> {
                            Column {
                                Text(uiState.roomsError, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
                                TextButton(onClick = onRetryRoomsClick) {
                                    Text("Muat Ulang Ruangan", color = CrimsonRed)
                                }
                            }
                        }

                        selectableRooms.isEmpty() -> {
                            Text(
                                text = "Belum ada ruangan yang tersedia",
                                color = GrayText,
                                fontSize = 14.sp
                            )
                        }

                        else -> {
                            val selectedRoom = selectableRooms.find { it.id == selectedRoomId }
                            val roomDisplay = if (selectedRoom != null) {
                                val gedung = selectedRoom.building?.namaGedung
                                if (!gedung.isNullOrBlank()) {
                                    "${selectedRoom.namaRuangan} - $gedung"
                                } else {
                                    selectedRoom.namaRuangan
                                }
                            } else {
                                ""
                            }

                            ExposedDropdownMenuBox(
                                expanded = roomExpanded,
                                onExpandedChange = { roomExpanded = !roomExpanded }
                            ) {
                                OutlinedTextField(
                                    value = roomDisplay,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Pilih Ruangan") },
                                    placeholder = { Text("Pilih ruangan yang akan dipinjam") },
                                    trailingIcon = {
                                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = roomExpanded)
                                    },
                                    isError = roomError != null,
                                    supportingText = {
                                        roomError?.let { Text(it) }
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
                                    selectableRooms.forEach { room ->
                                        val gedung = room.building?.namaGedung
                                        val label = if (!gedung.isNullOrBlank()) {
                                            "${room.namaRuangan} ($gedung • Kap. ${room.kapasitas})"
                                        } else {
                                            "${room.namaRuangan} (Kap. ${room.kapasitas})"
                                        }
                                        DropdownMenuItem(
                                            text = { Text(label) },
                                            onClick = {
                                                selectedRoomId = room.id
                                                roomError = null
                                                roomExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // TANGGAL PEMINJAMAN (TAHUN BERJALAN DINAMIS)
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = tanggal,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Tanggal Peminjaman") },
                            leadingIcon = {
                                Icon(
                                    Icons.Outlined.CalendarMonth,
                                    contentDescription = null,
                                    tint = CrimsonRed
                                )
                            },
                            isError = dateError != null,
                            supportingText = {
                                dateError?.let { Text(it) }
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

                    // JAM MULAI & JAM SELESAI (24 JAM)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            OutlinedTextField(
                                value = jamMulai,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Jam Mulai") },
                                placeholder = { Text("08:00") },
                                leadingIcon = {
                                    Icon(
                                        Icons.Outlined.AccessTime,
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
                                    .clickable { showStartTimePicker = true }
                            )
                        }

                        Box(modifier = Modifier.weight(1f)) {
                            OutlinedTextField(
                                value = jamSelesai,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Jam Selesai") },
                                placeholder = { Text("10:00") },
                                leadingIcon = {
                                    Icon(
                                        Icons.Outlined.AccessTime,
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
                                    .clickable { showEndTimePicker = true }
                            )
                        }
                    }

                    timeError?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp
                        )
                    }

                    // STATUS KETERSEDIAAN REAL-TIME
                    if (selectedRoomId > 0 && jamMulai.isNotBlank() && jamSelesai.isNotBlank()) {
                        uiState.availability?.let { avail ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        color = if (avail.available) {
                                            AvailableGreen.copy(alpha = 0.12f)
                                        } else {
                                            CrimsonRed.copy(alpha = 0.12f)
                                        },
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (avail.available) {
                                        Icons.Outlined.CheckCircle
                                    } else {
                                        Icons.Outlined.ErrorOutline
                                    },
                                    contentDescription = null,
                                    tint = if (avail.available) AvailableGreen else CrimsonRed,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (avail.available) {
                                        "Ruangan tersedia pada waktu tersebut"
                                    } else {
                                        avail.reason ?: "Ruangan sudah digunakan pada waktu tersebut"
                                    },
                                    color = if (avail.available) AvailableGreen else CrimsonRed,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    // TUJUAN PEMINJAMAN
                    OutlinedTextField(
                        value = tujuan,
                        onValueChange = {
                            tujuan = it
                            purposeError = null
                        },
                        label = { Text("Tujuan Peminjaman") },
                        placeholder = { Text("Contoh: Rapat organisasi mahasiswa") },
                        minLines = 2,
                        maxLines = 4,
                        isError = purposeError != null,
                        supportingText = {
                            purposeError?.let { Text(it) }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }

            Button(
                enabled = !uiState.isSaving,
                onClick = {
                    roomError = if (selectedRoomId <= 0) "Silakan pilih ruangan terlebih dahulu" else null
                    dateError = ValidationUtils.validateBookingDate(tanggal)
                    timeError = ValidationUtils.validateBookingTimeRange(tanggal, jamMulai, jamSelesai)
                    purposeError = ValidationUtils.validatePurpose(tujuan)

                    if (roomError == null && dateError == null && timeError == null && purposeError == null) {
                        if (isEditMode && editingBooking != null) {
                            onUpdateBooking(
                                editingBooking.id,
                                selectedRoomId,
                                tanggal,
                                jamMulai,
                                jamSelesai,
                                tujuan
                            )
                        } else {
                            onSubmitBooking(
                                selectedRoomId,
                                tanggal,
                                jamMulai,
                                jamSelesai,
                                tujuan
                            )
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CrimsonRed,
                    contentColor = White
                )
            ) {
                if (uiState.isSaving) {
                    CircularProgressIndicator(
                        color = White,
                        modifier = Modifier.size(22.dp)
                    )
                } else {
                    Text(
                        text = if (isEditMode) "Perbarui Peminjaman" else "Ajukan Peminjaman",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }

    if (showDatePicker) {
        RuangKuDatePickerDialog(
            initialDate = tanggal,
            allowPastDates = false,
            restrictToCurrentYear = true,
            onDateSelected = {
                tanggal = it
                dateError = ValidationUtils.validateBookingDate(it)
                if (jamMulai.isNotBlank() && jamSelesai.isNotBlank()) {
                    timeError = ValidationUtils.validateBookingTimeRange(it, jamMulai, jamSelesai)
                }
            },
            onDismiss = { showDatePicker = false }
        )
    }

    if (showStartTimePicker) {
        RuangKuTimePickerDialog(
            initialTime = jamMulai,
            defaultHour = 8,
            onTimeSelected = {
                jamMulai = it
                if (jamSelesai.isNotBlank()) {
                    timeError = ValidationUtils.validateBookingTimeRange(tanggal, it, jamSelesai)
                } else {
                    timeError = null
                }
            },
            onDismiss = { showStartTimePicker = false }
        )
    }

    if (showEndTimePicker) {
        RuangKuTimePickerDialog(
            initialTime = jamSelesai,
            defaultHour = 10,
            onTimeSelected = {
                jamSelesai = it
                timeError = ValidationUtils.validateBookingTimeRange(tanggal, jamMulai, it)
            },
            onDismiss = { showEndTimePicker = false }
        )
    }
}
