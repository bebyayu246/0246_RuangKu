package com.example.ruangku.ui.building

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
fun BuildingScreen(

    uiState: BuildingUiState,

    onBackClick: () -> Unit,

    onRetryClick: () -> Unit,

    onBuildingClick: (BuildingData) -> Unit
) {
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
            .statusBarsPadding()
    ) {

        // =========================
        // HEADER
        // =========================

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(
                    horizontal = 16.dp,
                    vertical = 12.dp
                ),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            IconButton(
                onClick = onBackClick
            ) {

                Icon(
                    imageVector =
                        Icons.AutoMirrored.Filled.ArrowBack,

                    contentDescription = "Kembali",

                    tint = CrimsonRed
                )
            }

            Column(
                modifier = Modifier
                    .padding(start = 8.dp)
                    .weight(1f)
            ) {

                Text(
                    text = "Daftar Gedung",

                    fontSize = 22.sp,

                    fontWeight = FontWeight.Bold,

                    color = DarkText
                )

                Text(
                    text = "Fapertek UMY",

                    fontSize = 13.sp,

                    color = GrayText
                )
            }

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        color = SoftBlush,
                        shape = RoundedCornerShape(14.dp)
                    ),

                contentAlignment = Alignment.Center
            ) {

                Icon(
                    imageVector = Icons.Default.Apartment,

                    contentDescription = null,

                    tint = CrimsonRed,

                    modifier = Modifier.size(26.dp)
                )
            }
        }

        // =========================
        // JUDUL DAN DESKRIPSI
        // =========================

        Column(
            modifier = Modifier.padding(
                start = 20.dp,
                end = 20.dp,
                top = 24.dp,
                bottom = 12.dp
            )
        ) {

            Text(
                text = "Gedung Fapertek",

                fontSize = 24.sp,

                fontWeight = FontWeight.Bold,

                color = DarkText
            )

            Spacer(
                modifier = Modifier.size(6.dp)
            )

            Text(
                text =
                    "Pilih gedung untuk melihat daftar ruangan dan informasi yang tersedia.",

                fontSize = 14.sp,

                lineHeight = 21.sp,

                color = GrayText
            )

            Spacer(modifier = Modifier.size(12.dp))

            SearchBarField(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "Cari nama gedung..."
            )
        }

        // =========================
        // ISI HALAMAN
        // =========================

        when {

            uiState.isLoading -> {

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),

                    contentAlignment =
                        Alignment.Center
                ) {

                    Column(
                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        CircularProgressIndicator(
                            color = CrimsonRed
                        )

                        Spacer(
                            modifier = Modifier.size(16.dp)
                        )

                        Text(
                            text =
                                "Memuat data gedung...",

                            color = GrayText
                        )
                    }
                }
            }

            uiState.errorMessage != null -> {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(24.dp),

                    contentAlignment =
                        Alignment.Center
                ) {

                    Column(
                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.Apartment,

                            contentDescription = null,

                            tint = CrimsonRed,

                            modifier = Modifier.size(56.dp)
                        )

                        Spacer(
                            modifier = Modifier.size(16.dp)
                        )

                        Text(
                            text =
                                "Gagal memuat data gedung",

                            fontSize = 18.sp,

                            fontWeight = FontWeight.Bold,

                            color = DarkText
                        )

                        Spacer(
                            modifier = Modifier.size(8.dp)
                        )

                        Text(
                            text = uiState.errorMessage,

                            color = GrayText
                        )

                        Spacer(
                            modifier = Modifier.size(20.dp)
                        )

                        Button(
                            onClick = onRetryClick
                        ) {

                            Text("Coba Lagi")
                        }
                    }
                }
            }

            filteredGedung.isEmpty() -> {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),

                    contentAlignment =
                        Alignment.Center
                ) {

                    Text(
                        text = if (searchQuery.isNotBlank()) "Gedung tidak ditemukan" else "Belum ada data gedung",

                        color = GrayText
                    )
                }
            }

            else -> {

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),

                    contentPadding = PaddingValues(
                        horizontal = 20.dp,
                        vertical = 8.dp
                    ),

                    verticalArrangement =
                        Arrangement.spacedBy(14.dp)
                ) {

                    items(
                        items = filteredGedung,

                        key = { gedung ->
                            gedung.id
                        }
                    ) { gedung ->

                        BuildingCard(
                            gedung = gedung,

                            onClick = {
                                onBuildingClick(gedung)
                            }
                        )
                    }
                }
            }
        }
    }
}

// =========================
// CARD GEDUNG
// =========================

@Composable
private fun BuildingCard(

    gedung: BuildingData,

    onClick: () -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),

        shape = RoundedCornerShape(22.dp),

        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),

        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            // Ikon gedung

            Box(
                modifier = Modifier
                    .size(60.dp)
                    .background(
                        color = SoftBlush,
                        shape = RoundedCornerShape(18.dp)
                    ),

                contentAlignment =
                    Alignment.Center
            ) {

                Icon(
                    imageVector =
                        Icons.Default.Apartment,

                    contentDescription = null,

                    tint = CrimsonRed,

                    modifier = Modifier.size(30.dp)
                )
            }

            Spacer(
                modifier = Modifier.size(16.dp)
            )

            // Informasi gedung

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = gedung.namaGedung,

                    fontSize = 17.sp,

                    fontWeight = FontWeight.Bold,

                    color = DarkText,

                    maxLines = 1,

                    overflow = TextOverflow.Ellipsis
                )

                Spacer(
                    modifier = Modifier.size(5.dp)
                )

                if (!gedung.deskripsi.isNullOrBlank()) {

                    Text(
                        text = gedung.deskripsi,

                        fontSize = 13.sp,

                        color = GrayText,

                        maxLines = 2,

                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(
                modifier = Modifier.size(8.dp)
            )

            // Panah menuju halaman ruangan

            Icon(
                imageVector =
                    Icons.Default.ChevronRight,

                contentDescription =
                    "Lihat ruangan",

                tint = CrimsonRed,

                modifier = Modifier.size(26.dp)
            )
        }
    }
}