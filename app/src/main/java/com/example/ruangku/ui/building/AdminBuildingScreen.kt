package com.example.ruangku.ui.building

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ruangku.data.model.BuildingData
import com.example.ruangku.ui.components.SearchBarField
import com.example.ruangku.ui.theme.CrimsonRed
import com.example.ruangku.ui.theme.DarkText
import com.example.ruangku.ui.theme.GrayText
import com.example.ruangku.ui.theme.SoftBlush
import com.example.ruangku.ui.theme.WarmCream
import com.example.ruangku.viewmodel.BuildingUiState

@Composable
fun AdminBuildingScreen(
    uiState: BuildingUiState,
    onBackClick: () -> Unit,
    onRetryClick: () -> Unit,
    onAddClick: (String, String) -> Unit,
    onEditClick: (Int, String, String) -> Unit,
    onDeleteClick: (Int) -> Unit,
    onMessageShown: () -> Unit
) {

    var showForm by remember { mutableStateOf(false) }
    var selectedBuilding by remember {
        mutableStateOf<BuildingData?>(null)
    }
    var deleteBuilding by remember {
        mutableStateOf<BuildingData?>(null)
    }

    var nama by remember { mutableStateOf("") }
    var deskripsi by remember { mutableStateOf("") }
    var searchQuery by remember { mutableStateOf("") }

    val filteredGedung = remember(uiState.daftarGedung, searchQuery) {
        if (searchQuery.isBlank()) {
            uiState.daftarGedung
        } else {
            val q = searchQuery.trim().lowercase()
            uiState.daftarGedung.filter {
                it.namaGedung.lowercase().contains(q) ||
                    it.deskripsi.orEmpty().lowercase().contains(q)
            }
        }
    }

    LaunchedEffect(uiState.successMessage) {
        if (uiState.successMessage != null) {
            showForm = false
            selectedBuilding = null
            nama = ""
            deskripsi = ""
            onMessageShown()
        }
    }

    Scaffold(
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
                        "Kelola Data Gedung",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )
                    Text(
                        "Administrasi gedung Fapertek",
                        fontSize = 12.sp,
                        color = GrayText
                    )
                }

                Icon(
                    Icons.Default.Apartment,
                    contentDescription = null,
                    tint = CrimsonRed,
                    modifier = Modifier.size(30.dp)
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    selectedBuilding = null
                    nama = ""
                    deskripsi = ""
                    showForm = true
                },
                containerColor = CrimsonRed,
                contentColor = Color.White
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "Tambah gedung"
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
                "Daftar Gedung",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = DarkText
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                "Tambahkan atau kelola informasi gedung RuangKu.",
                color = GrayText,
                fontSize = 13.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            SearchBarField(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "Cari nama gedung..."
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (uiState.errorMessage != null) {
                Text(
                    text = uiState.errorMessage,
                    color = Color.Red,
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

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

            } else if (filteredGedung.isEmpty()) {

                Text(
                    if (searchQuery.isNotBlank()) "Gedung tidak ditemukan." else "Belum ada data gedung.",
                    color = GrayText
                )

            } else {

                LazyColumn(
                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    items(
                        items = filteredGedung,
                        key = { it.id }
                    ) { gedung ->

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
                                    gedung.namaGedung,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkText
                                )

                                Spacer(
                                    modifier = Modifier.height(5.dp)
                                )

                                Text(
                                    gedung.deskripsi
                                        ?.takeIf { it.isNotBlank() }
                                        ?: "Tidak ada deskripsi",
                                    color = GrayText,
                                    fontSize = 13.sp
                                )

                                Spacer(
                                    modifier = Modifier.height(12.dp)
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement =
                                        Arrangement.End
                                ) {

                                    TextButton(
                                        onClick = {
                                            selectedBuilding = gedung
                                            nama = gedung.namaGedung
                                            deskripsi =
                                                gedung.deskripsi.orEmpty()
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
                                            deleteBuilding = gedung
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

    // Dialog tambah dan edit gedung
    if (showForm) {

        AlertDialog(
            onDismissRequest = {
                if (!uiState.isSaving) {
                    showForm = false
                }
            },
            title = {
                Text(
                    if (selectedBuilding == null) {
                        "Tambah Gedung"
                    } else {
                        "Edit Gedung"
                    }
                )
            },
            text = {
                Column {

                    OutlinedTextField(
                        value = nama,
                        onValueChange = { nama = it },
                        label = { Text("Nama Gedung") },
                        singleLine = true,
                        isError = nama.isBlank(),
                        supportingText = {
                            if (nama.isBlank()) {
                                Text("Nama gedung wajib diisi")
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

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

                    if (uiState.isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.padding(
                                top = 12.dp
                            ),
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
                Button(
                    enabled = !uiState.isSaving &&
                            nama.isNotBlank() &&
                            deskripsi.isNotBlank(),
                    onClick = {
                        val building = selectedBuilding

                        if (building == null) {
                            onAddClick(
                                nama.trim(),
                                deskripsi.trim()
                            )
                        } else {
                            onEditClick(
                                building.id,
                                nama.trim(),
                                deskripsi.trim()
                            )
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrimsonRed
                    )
                ) {
                    Text(
                        if (selectedBuilding == null) {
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
                    }
                ) {
                    Text("Batal")
                }
            }
        )
    }

    // Dialog konfirmasi hapus gedung
    deleteBuilding?.let { gedung ->

        AlertDialog(
            onDismissRequest = {
                deleteBuilding = null
            },
            title = {
                Text("Hapus Gedung?")
            },
            text = {
                Text(
                    "Apakah kamu yakin ingin menghapus ${gedung.namaGedung}?"
                )
            },
            confirmButton = {
                TextButton(
                    enabled = !uiState.isSaving,
                    onClick = {
                        onDeleteClick(gedung.id)
                        deleteBuilding = null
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
                    onClick = {
                        deleteBuilding = null
                    }
                ) {
                    Text("Batal")
                }
            }
        )
    }
}