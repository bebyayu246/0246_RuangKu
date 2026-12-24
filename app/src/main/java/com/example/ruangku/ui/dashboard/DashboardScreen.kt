package com.example.ruangku.ui.dashboard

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MeetingRoom
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ruangku.ui.theme.AvailableGreen
import com.example.ruangku.ui.theme.UnavailableGray

private data class RuanganDashboard(
    val nama: String,
    val gedung: String,
    val lantai: String,
    val kapasitas: String,
    val tersedia: Boolean
)

@Composable
fun DashboardScreen(
    namaPengguna: String = "Pengguna",
    onNotificationClick: () -> Unit = {},
    onRoomClick: (String) -> Unit = {}
) {
    var pencarian by remember { mutableStateOf("") }
    var gedungTerpilih by remember { mutableStateOf("Semua") }

    val daftarGedung = listOf(
        "Semua", "F1", "F2", "F3", "G1", "G2", "G3"
    )

    // Data sementara untuk tampilan Dashboard.
    // Nantinya akan diganti dengan data dari API backend.
    val daftarRuangan = listOf(
        RuanganDashboard("F1.001", "F1", "Lantai 1", "40 orang", true),
        RuanganDashboard("F1.002", "F1", "Lantai 1", "30 orang", false),
        RuanganDashboard("F2.101", "F2", "Lantai 1", "50 orang", true),
        RuanganDashboard("F2.102", "F2", "Lantai 1", "35 orang", true),
        RuanganDashboard("F3.201", "F3", "Lantai 2", "45 orang", false),
        RuanganDashboard("G1.001", "G1", "Lantai 1", "25 orang", true),
        RuanganDashboard("G2.101", "G2", "Lantai 1", "40 orang", true),
        RuanganDashboard("G3.201", "G3", "Lantai 2", "30 orang", false)
    )

    val ruanganTersaring = daftarRuangan.filter { ruangan ->
        (gedungTerpilih == "Semua" ||
                ruangan.gedung == gedungTerpilih) &&
                ruangan.nama.contains(pencarian, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                horizontal = 20.dp,
                vertical = 20.dp
            ),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {

            // HEADER
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "RuangKu",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Text(
                            text = "Fapertek UMY",
                            fontSize = 13.sp,
                            color = Color.Gray
                        )
                    }

                    IconButton(onClick = onNotificationClick) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = "Notifikasi",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }

            // SAPAAN PENGGUNA
            item {
                Column {
                    Text(
                        text = "Halo, $namaPengguna!",
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Spacer(modifier = Modifier.height(5.dp))

                    Text(
                        text = "Temukan ruangan yang sesuai dengan kebutuhanmu.",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                }
            }
            // PENCARIAN
            item {
                OutlinedTextField(
                    value = pencarian,
                    onValueChange = { pencarian = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text("Cari nama ruangan...")
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = "Cari"
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )
            }
            // FILTER GEDUNG
            item {
                Column {
                    Text(
                        text = "Pilih Gedung",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(daftarGedung) { gedung ->
                            FilterChip(
                                selected = gedungTerpilih == gedung,
                                onClick = {
                                    gedungTerpilih = gedung
                                },
                                label = {
                                    Text(gedung)
                                }
                            )
                        }
                    }
                }
            }

            // BANNER INFORMASI
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "Cari Ruangan Lebih Mudah",
                                color = Color.White,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "Periksa ketersediaan ruangan sebelum melakukan peminjaman.",
                                color = Color.White,
                                fontSize = 12.sp
                            )
                        }

                        Icon(
                            imageVector = Icons.Outlined.MeetingRoom,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(42.dp)
                        )
                    }
                }
            }
            // JUDUL DAFTAR RUANGAN
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Daftar Ruangan",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "${ruanganTersaring.size} ruangan",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }
// DAFTAR RUANGAN
            if (ruanganTersaring.isEmpty()) {
                item {
                    Text(
                        text = "Ruangan tidak ditemukan.",
                        color = Color.Gray,
                        modifier = Modifier.padding(vertical = 20.dp)
                    )
                }
            } else {
                items(ruanganTersaring) { ruangan ->

                    Card(
                        onClick = {
                            onRoomClick(ruangan.nama)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 3.dp
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = ruangan.nama,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = if (ruangan.tersedia) {
                                        AvailableGreen.copy(alpha = 0.12f)
                                    } else {
                                        UnavailableGray.copy(alpha = 0.12f)
                                    }
                                ) {
                                    Text(
                                        text = if (ruangan.tersedia) {
                                            "Tersedia"
                                        } else {
                                            "Tidak Tersedia"
                                        },
                                        color = if (ruangan.tersedia) {
                                            AvailableGreen
                                        } else {
                                            UnavailableGray
                                        },
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(
                                            horizontal = 10.dp,
                                            vertical = 6.dp
                                        )
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.LocationOn,
                                    contentDescription = null,
                                    tint = Color.Gray,
                                    modifier = Modifier.size(17.dp)
                                )

                                Text(
                                    text = "${ruangan.gedung} • ${ruangan.lantai}",
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                            }

                            Spacer(modifier = Modifier.height(7.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AccessTime,
                                    contentDescription = null,
                                    tint = Color.Gray,
                                    modifier = Modifier.size(17.dp)
                                )

                                Text(
                                    text = "Kapasitas ${ruangan.kapasitas}",
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                    }
                }
            }
            // FOOTER
            item {
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "RuangKu • Fapertek UMY",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    color = Color.Gray,
                    fontSize = 11.sp
                )
            }
        }
    }
}


