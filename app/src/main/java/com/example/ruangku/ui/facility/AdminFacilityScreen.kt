package com.example.ruangku.ui.facility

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ruangku.data.model.FacilityData
import com.example.ruangku.ui.components.SearchBarField
import com.example.ruangku.ui.theme.CrimsonRed
import com.example.ruangku.ui.theme.DarkText
import com.example.ruangku.ui.theme.GrayText
import com.example.ruangku.ui.theme.WarmCream
import com.example.ruangku.ui.theme.White
import com.example.ruangku.viewmodel.AdminFacilityUiState

@Composable
fun AdminFacilityScreen(
    uiState: AdminFacilityUiState,
    onBackClick: () -> Unit,
    onRetryClick: () -> Unit,
    onAddClick: (String, String) -> Unit,
    onEditClick: (Int, String, String) -> Unit,
    onDeleteClick: (Int) -> Unit,
    onMessageShown: () -> Unit
) {
    val context = LocalContext.current

    var showForm by remember { mutableStateOf(false) }
    var editingFacility by remember { mutableStateOf<FacilityData?>(null) }
    var deletingFacility by remember { mutableStateOf<FacilityData?>(null) }
    var nama by remember { mutableStateOf("") }
    var deskripsi by remember { mutableStateOf("") }
    var searchQuery by remember { mutableStateOf("") }

    val filteredFacilities = remember(uiState.facilities, searchQuery) {
        if (searchQuery.isBlank()) {
            uiState.facilities
        } else {
            val q = searchQuery.trim().lowercase()
            uiState.facilities.filter {
                it.namaFasilitas.lowercase().contains(q) ||
                    it.deskripsi.orEmpty().lowercase().contains(q)
            }
        }
    }

    LaunchedEffect(uiState.successMessage) {
        uiState.successMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            showForm = false
            editingFacility = null
            nama = ""
            deskripsi = ""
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
                        text = "Kelola Fasilitas",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )
                    Text(
                        text = "Master fasilitas ruangan Fapertek",
                        fontSize = 12.sp,
                        color = GrayText
                    )
                }

                Icon(
                    imageVector = Icons.Default.Build,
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
                    editingFacility = null
                    nama = ""
                    deskripsi = ""
                    showForm = true
                },
                containerColor = CrimsonRed,
                contentColor = White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah fasilitas")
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
                placeholder = "Cari nama fasilitas..."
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

                filteredFacilities.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            if (searchQuery.isNotBlank()) "Fasilitas tidak ditemukan" else "Belum ada data fasilitas",
                            color = GrayText
                        )
                    }
                }

                else -> {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(filteredFacilities, key = { it.id }) { item ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = White),
                                elevation = CardDefaults.cardElevation(2.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.namaFasilitas,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = DarkText
                                        )
                                        Text(
                                            text = item.deskripsi?.takeIf { it.isNotBlank() }
                                                ?: "Tidak ada deskripsi",
                                            fontSize = 13.sp,
                                            color = GrayText
                                        )
                                    }

                                    IconButton(
                                        onClick = {
                                            onMessageShown()
                                            editingFacility = item
                                            nama = item.namaFasilitas
                                            deskripsi = item.deskripsi.orEmpty()
                                            showForm = true
                                        }
                                    ) {
                                        Icon(
                                            Icons.Default.Edit,
                                            contentDescription = "Edit",
                                            tint = CrimsonRed
                                        )
                                    }

                                    IconButton(
                                        onClick = {
                                            onMessageShown()
                                            deletingFacility = item
                                        }
                                    ) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Hapus",
                                            tint = Color.Red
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
                    if (editingFacility == null) "Tambah Fasilitas" else "Edit Fasilitas",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nama,
                        onValueChange = { nama = it },
                        label = { Text("Nama Fasilitas") },
                        placeholder = { Text("Contoh: Proyektor") },
                        singleLine = true,
                        isError = nama.isBlank(),
                        supportingText = {
                            if (nama.isBlank()) Text("Nama fasilitas wajib diisi")
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = deskripsi,
                        onValueChange = { deskripsi = it },
                        label = { Text("Deskripsi (Opsional)") },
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
                    enabled = !uiState.isSaving && nama.isNotBlank(),
                    onClick = {
                        val existing = editingFacility
                        if (existing == null) {
                            onAddClick(nama, deskripsi)
                        } else {
                            onEditClick(existing.id, nama, deskripsi)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed)
                ) {
                    Text(if (editingFacility == null) "Simpan" else "Perbarui")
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

    deletingFacility?.let { item ->
        AlertDialog(
            onDismissRequest = {
                if (!uiState.isSaving) deletingFacility = null
            },
            containerColor = White,
            title = { Text("Hapus Fasilitas?") },
            text = { Text("Apakah Anda yakin ingin menghapus fasilitas ${item.namaFasilitas}?") },
            confirmButton = {
                TextButton(
                    enabled = !uiState.isSaving,
                    onClick = {
                        onDeleteClick(item.id)
                        deletingFacility = null
                    }
                ) {
                    Text("Ya, Hapus", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingFacility = null }) {
                    Text("Batal", color = GrayText)
                }
            }
        )
    }
}
