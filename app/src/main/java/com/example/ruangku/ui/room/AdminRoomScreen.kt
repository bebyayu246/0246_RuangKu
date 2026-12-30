package com.example.ruangku.ui.room

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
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
import com.example.ruangku.data.model.BuildingData
import com.example.ruangku.data.model.RoomData
import com.example.ruangku.ui.components.SearchBarField
import com.example.ruangku.ui.theme.CrimsonRed
import com.example.ruangku.ui.theme.DarkText
import com.example.ruangku.ui.theme.GrayText
import com.example.ruangku.ui.theme.WarmCream
import com.example.ruangku.utils.ValidationUtils
import com.example.ruangku.viewmodel.AdminRoomUiState

@Composable
fun AdminRoomScreen(
    uiState: AdminRoomUiState,
    daftarGedung: List<BuildingData>,
    onBackClick: () -> Unit,
    onRetryClick: () -> Unit,
    onAddClick: (Int, String, String, String, String, String, List<Int>) -> Unit,
    onEditClick: (Int, Int, String, String, String, String, String, List<Int>) -> Unit,
    onDeleteClick: (Int) -> Unit,
    onMessageShown: () -> Unit
) {

    val context = LocalContext.current
    val floorOptions = listOf("Lantai Dasar", "Lantai 1", "Lantai 2", "Lantai 3")

    var showForm by remember { mutableStateOf(false) }
    var selectedRoom by remember {
        mutableStateOf<RoomData?>(null)
    }
    var deleteRoom by remember {
        mutableStateOf<RoomData?>(null)
    }

    var buildingId by remember { mutableStateOf(0) }
    var nama by remember { mutableStateOf("") }
    var kapasitas by remember { mutableStateOf("") }
    var lokasi by remember { mutableStateOf("") }
    var deskripsi by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("tersedia") }
    var selectedFacilityIds by remember { mutableStateOf<List<Int>>(emptyList()) }

    var buildingExpanded by remember {
        mutableStateOf(false)
    }
    var lokasiExpanded by remember {
        mutableStateOf(false)
    }
    var statusExpanded by remember {
        mutableStateOf(false)
    }
    var searchQuery by remember { mutableStateOf("") }

    val filteredRooms = remember(uiState.daftarRuangan, searchQuery) {
        if (searchQuery.isBlank()) {
            uiState.daftarRuangan
        } else {
            val q = searchQuery.trim().lowercase()
            uiState.daftarRuangan.filter { r ->
                r.namaRuangan.lowercase().contains(q) ||
                    r.lokasi.orEmpty().lowercase().contains(q) ||
                    r.building?.namaGedung.orEmpty().lowercase().contains(q)
            }
        }
    }

    LaunchedEffect(uiState.successMessage) {
        uiState.successMessage?.let { message ->
            Toast.makeText(
                context,
                message,
                Toast.LENGTH_SHORT
            ).show()

            showForm = false
            selectedRoom = null
            nama = ""
            kapasitas = ""
            lokasi = ""
            deskripsi = ""
            buildingId = 0
            status = "tersedia"
            selectedFacilityIds = emptyList()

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
                    .background(Color.White)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Kembali",
                        tint = CrimsonRed
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Kelola Data Ruangan",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )

                    Text(
                        "Administrasi ruangan Fapertek",
                        fontSize = 12.sp,
                        color = GrayText
                    )
                }

                Icon(
                    Icons.Default.MeetingRoom,
                    contentDescription = null,
                    tint = CrimsonRed,
                    modifier = Modifier.size(30.dp)
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    onMessageShown()
                    selectedRoom = null
                    buildingId = 0
                    nama = ""
                    kapasitas = ""
                    lokasi = ""
                    deskripsi = ""
                    status = "tersedia"
                    selectedFacilityIds = emptyList()
                    showForm = true
                },
                containerColor = CrimsonRed,
                contentColor = Color.White
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "Tambah ruangan"
                )
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(18.dp)
        ) {
            Text(
                "Daftar Ruangan",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = DarkText
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                "Tambahkan atau kelola informasi ruangan RuangKu.",
                color = GrayText,
                fontSize = 13.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            SearchBarField(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "Cari nama ruangan, gedung, atau lantai..."
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (uiState.errorMessage != null && !showForm) {
                Text(
                    text = uiState.errorMessage,
                    color = Color.Red,
                    fontSize = 13.sp
                )

                TextButton(onClick = onRetryClick) {
                    Text("Coba Lagi", color = CrimsonRed)
                }
            }

            if (uiState.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(
                        Alignment.CenterHorizontally
                    ),
                    color = CrimsonRed
                )
            } else if (filteredRooms.isEmpty()) {
                Text(
                    if (searchQuery.isNotBlank()) "Ruangan tidak ditemukan." else "Belum ada data ruangan.",
                    color = GrayText
                )
            } else {
                LazyColumn(
                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = filteredRooms,
                        key = { it.id }
                    ) { ruangan ->

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            ),
                            elevation =
                                CardDefaults.cardElevation(3.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text(
                                    ruangan.namaRuangan,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkText
                                )

                                Spacer(
                                    modifier = Modifier.height(5.dp)
                                )

                                Text(
                                    "Gedung: ${
                                        ruangan.building?.namaGedung
                                            ?: daftarGedung.find {
                                                it.id == ruangan.buildingId
                                            }?.namaGedung
                                            ?: "Gedung tidak tersedia"
                                    }",
                                    color = GrayText,
                                    fontSize = 13.sp
                                )

                                Text(
                                    "Kapasitas: ${ruangan.kapasitas} orang",
                                    color = GrayText,
                                    fontSize = 13.sp
                                )

                                Text(
                                    "Lokasi: ${
                                        ruangan.lokasi?.takeIf { it.isNotBlank() }
                                            ?: "Belum diatur"
                                    }",
                                    color = GrayText,
                                    fontSize = 13.sp
                                )

                                Text(
                                    "Fasilitas: ${
                                        ruangan.facilities
                                            ?.takeIf { it.isNotEmpty() }
                                            ?.joinToString(", ") { it.namaFasilitas }
                                            ?: "Belum ada fasilitas"
                                    }",
                                    color = GrayText,
                                    fontSize = 13.sp
                                )

                                Text(
                                    ruangan.deskripsi
                                        ?.takeIf { it.isNotBlank() }
                                        ?: "Tidak ada deskripsi",
                                    color = GrayText,
                                    fontSize = 13.sp
                                )

                                Text(
                                    "Status: ${
                                        if (ruangan.status == "tersedia") {
                                            "Tersedia"
                                        } else {
                                            "Tidak tersedia"
                                        }
                                    }",
                                    color = if (
                                        ruangan.status == "tersedia"
                                    ) {
                                        Color(0xFF388E3C)
                                    } else {
                                        CrimsonRed
                                    },
                                    fontSize = 13.sp
                                )

                                Spacer(
                                    modifier = Modifier.height(8.dp)
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement =
                                        Arrangement.End
                                ) {
                                    TextButton(
                                        onClick = {
                                            onMessageShown()
                                            selectedRoom = ruangan
                                            buildingId = ruangan.buildingId
                                            nama = ruangan.namaRuangan
                                            kapasitas =
                                                ruangan.kapasitas.toString()
                                            lokasi =
                                                ruangan.lokasi.orEmpty()
                                            deskripsi =
                                                ruangan.deskripsi.orEmpty()
                                            status = ruangan.status
                                            selectedFacilityIds =
                                                ruangan.facilities?.map { it.id }.orEmpty()
                                            showForm = true
                                        }
                                    ) {
                                        Icon(
                                            Icons.Default.Edit,
                                            contentDescription = null,
                                            tint = CrimsonRed
                                        )

                                        Text(
                                            "Edit",
                                            color = CrimsonRed
                                        )
                                    }

                                    TextButton(
                                        onClick = {
                                            onMessageShown()
                                            deleteRoom = ruangan
                                        }
                                    ) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = null,
                                            tint = Color.Red
                                        )

                                        Text(
                                            "Hapus",
                                            color = Color.Red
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

    // =========================
    // FORM TAMBAH DAN EDIT
    // =========================

    if (showForm) {
        AlertDialog(
            onDismissRequest = {
                if (!uiState.isSaving) {
                    showForm = false
                    onMessageShown()
                }
            },
            title = {
                Text(
                    if (selectedRoom == null) {
                        "Tambah Ruangan"
                    } else {
                        "Edit Ruangan"
                    }
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(
                        rememberScrollState()
                    )
                ) {
                    // PILIH GEDUNG
                    Text(
                        "Gedung",
                        color = DarkText,
                        fontWeight = FontWeight.Medium
                    )

                    OutlinedButton(
                        onClick = {
                            buildingExpanded = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            daftarGedung.find {
                                it.id == buildingId
                            }?.namaGedung ?: "Pilih Gedung",
                            color = CrimsonRed
                        )
                    }

                    DropdownMenu(
                        expanded = buildingExpanded,
                        onDismissRequest = {
                            buildingExpanded = false
                        }
                    ) {
                        daftarGedung.forEach { gedung ->
                            DropdownMenuItem(
                                text = {
                                    Text(gedung.namaGedung)
                                },
                                onClick = {
                                    buildingId = gedung.id
                                    buildingExpanded = false
                                }
                            )
                        }
                    }

                    if (buildingId <= 0) {
                        Text(
                            "Gedung wajib dipilih",
                            color = Color.Red,
                            fontSize = 12.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // NAMA RUANGAN
                    OutlinedTextField(
                        value = nama,
                        onValueChange = { nama = it },
                        label = { Text("Nama Ruangan") },
                        placeholder = { Text("Contoh: F1.001") },
                        singleLine = true,
                        isError = nama.isBlank(),
                        supportingText = {
                            if (nama.isBlank()) {
                                Text("Nama ruangan wajib diisi")
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // KAPASITAS
                    val capacityError = ValidationUtils.validateRoomCapacity(kapasitas)
                    OutlinedTextField(
                        value = kapasitas,
                        onValueChange = {
                            kapasitas = it
                        },
                        label = { Text("Kapasitas (1 - 300 orang)") },
                        placeholder = { Text("Contoh: 40") },
                        singleLine = true,
                        keyboardOptions =
                            androidx.compose.foundation.text.KeyboardOptions(
                                keyboardType =
                                    androidx.compose.ui.text.input.KeyboardType.Number
                            ),
                        isError = capacityError != null,
                        supportingText = {
                            if (capacityError != null) {
                                Text(capacityError)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // LOKASI (LANTAI)
                    Text(
                        "Lokasi (Lantai)",
                        color = DarkText,
                        fontWeight = FontWeight.Medium
                    )

                    OutlinedButton(
                        onClick = { lokasiExpanded = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = lokasi.ifBlank { "Pilih Lantai" },
                            color = CrimsonRed
                        )
                    }

                    DropdownMenu(
                        expanded = lokasiExpanded,
                        onDismissRequest = { lokasiExpanded = false }
                    ) {
                        floorOptions.forEach { floor ->
                            DropdownMenuItem(
                                text = { Text(floor) },
                                onClick = {
                                    lokasi = floor
                                    lokasiExpanded = false
                                }
                            )
                        }
                    }

                    if (lokasi.isBlank()) {
                        Text(
                            "Lokasi lantai wajib dipilih",
                            color = Color.Red,
                            fontSize = 12.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // DESKRIPSI
                    OutlinedTextField(
                        value = deskripsi,
                        onValueChange = { deskripsi = it },
                        label = { Text("Deskripsi") },
                        isError = deskripsi.isBlank(),
                        supportingText = {
                            if (deskripsi.isBlank()) {
                                Text("Deskripsi wajib diisi")
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // STATUS
                    Text(
                        "Status Ruangan",
                        color = DarkText,
                        fontWeight = FontWeight.Medium
                    )

                    OutlinedButton(
                        onClick = {
                            statusExpanded = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (status == "tersedia") {
                                "Tersedia"
                            } else {
                                "Tidak Tersedia"
                            },
                            color = CrimsonRed
                        )
                    }

                    DropdownMenu(
                        expanded = statusExpanded,
                        onDismissRequest = {
                            statusExpanded = false
                        }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Tersedia") },
                            onClick = {
                                status = "tersedia"
                                statusExpanded = false
                            }
                        )

                        DropdownMenuItem(
                            text = { Text("Tidak Tersedia") },
                            onClick = {
                                status = "tidak_tersedia"
                                statusExpanded = false
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // FASILITAS RUANGAN (CHECKBOX DARI API)
                    Text(
                        "Fasilitas Ruangan",
                        color = DarkText,
                        fontWeight = FontWeight.Medium
                    )

                    if (uiState.daftarFasilitas.isEmpty()) {
                        Text(
                            text = "Belum ada data fasilitas di database",
                            color = GrayText,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    } else {
                        uiState.daftarFasilitas.forEach { facility ->
                            val isChecked = selectedFacilityIds.contains(facility.id)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedFacilityIds = if (isChecked) {
                                            selectedFacilityIds - facility.id
                                        } else {
                                            selectedFacilityIds + facility.id
                                        }
                                    },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = isChecked,
                                    onCheckedChange = { checked ->
                                        selectedFacilityIds = if (checked) {
                                            selectedFacilityIds + facility.id
                                        } else {
                                            selectedFacilityIds - facility.id
                                        }
                                    },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = CrimsonRed
                                    )
                                )
                                Text(
                                    text = facility.namaFasilitas,
                                    color = DarkText,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }

                    if (uiState.isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.padding(top = 12.dp),
                            color = CrimsonRed
                        )
                    }

                    uiState.errorMessage?.let {
                        Text(
                            text = it,
                            color = Color.Red,
                            fontSize = 12.sp
                        )
                    }
                }
            },
            confirmButton = {
                val capacityValid = ValidationUtils.validateRoomCapacity(kapasitas) == null
                Button(
                    enabled = !uiState.isSaving &&
                            buildingId > 0 &&
                            nama.isNotBlank() &&
                            capacityValid &&
                            lokasi.isNotBlank() &&
                            deskripsi.isNotBlank(),
                    onClick = {
                        val ruangan = selectedRoom

                        if (ruangan == null) {
                            onAddClick(
                                buildingId,
                                nama.trim(),
                                kapasitas.trim(),
                                lokasi.trim(),
                                deskripsi.trim(),
                                status,
                                selectedFacilityIds
                            )
                        } else {
                            onEditClick(
                                ruangan.id,
                                buildingId,
                                nama.trim(),
                                kapasitas.trim(),
                                lokasi.trim(),
                                deskripsi.trim(),
                                status,
                                selectedFacilityIds
                            )
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrimsonRed
                    )
                ) {
                    Text(
                        if (selectedRoom == null) {
                            "Simpan"
                        } else {
                            "Perbarui"
                        }
                    )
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
                    Text("Batal")
                }
            }
        )
    }

    // =========================
    // KONFIRMASI HAPUS
    // =========================

    deleteRoom?.let { ruangan ->
        AlertDialog(
            onDismissRequest = {
                if (!uiState.isSaving) {
                    deleteRoom = null
                }
            },
            title = {
                Text("Hapus Ruangan?")
            },
            text = {
                Text(
                    "Apakah kamu yakin ingin menghapus ${ruangan.namaRuangan}?"
                )
            },
            confirmButton = {
                TextButton(
                    enabled = !uiState.isSaving,
                    onClick = {
                        onDeleteClick(ruangan.id)
                        deleteRoom = null
                    }
                ) {
                    Text(
                        "Ya, Hapus",
                        color = Color.Red
                    )
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !uiState.isSaving,
                    onClick = {
                        deleteRoom = null
                    }
                ) {
                    Text("Batal")
                }
            }
        )
    }
}