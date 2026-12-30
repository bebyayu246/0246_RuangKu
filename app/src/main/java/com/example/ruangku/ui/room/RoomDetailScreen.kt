package com.example.ruangku.ui.room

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Chair
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MeetingRoom
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Speaker
import androidx.compose.material.icons.outlined.TableRestaurant
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ruangku.data.model.FacilityData
import com.example.ruangku.data.model.RoomData
import com.example.ruangku.ui.theme.AvailableGreen
import com.example.ruangku.ui.theme.CrimsonRed
import com.example.ruangku.ui.theme.DarkText
import com.example.ruangku.ui.theme.GrayText
import com.example.ruangku.ui.theme.LightGray
import com.example.ruangku.ui.theme.SoftBlush
import com.example.ruangku.ui.theme.UnavailableGray
import com.example.ruangku.ui.theme.WarmCream
import com.example.ruangku.ui.theme.White

@Composable
fun RoomDetailScreen(
    room: RoomData?,
    isLoading: Boolean,
    errorMessage: String?,
    onBackClick: () -> Unit,
    onRetryClick: () -> Unit,
    onViewScheduleClick: (Int) -> Unit,
    onBookRoomClick: (Int) -> Unit
) {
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
                        text = "Detail Ruangan",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )
                    Text(
                        text = "Informasi & fasilitas ruangan",
                        fontSize = 12.sp,
                        color = GrayText
                    )
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when {
                isLoading && room == null -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(color = CrimsonRed)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Memuat detail ruangan...", color = GrayText)
                    }
                }

                room == null && errorMessage != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Gagal memuat detail ruangan",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkText
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(errorMessage, color = GrayText, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = onRetryClick,
                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed)
                        ) {
                            Text("Coba Lagi")
                        }
                    }
                }

                room != null -> {
                    val isAvailable = room.status == "tersedia"
                    val facilities = room.facilities.orEmpty()

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Header Ruangan
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = White),
                            elevation = CardDefaults.cardElevation(3.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .background(SoftBlush, RoundedCornerShape(16.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.MeetingRoom,
                                            contentDescription = null,
                                            tint = CrimsonRed,
                                            modifier = Modifier.size(30.dp)
                                        )
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = room.namaRuangan,
                                            fontSize = 22.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = DarkText
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Box(
                                            modifier = Modifier
                                                .background(
                                                    color = if (isAvailable) {
                                                        AvailableGreen.copy(alpha = 0.14f)
                                                    } else {
                                                        UnavailableGray.copy(alpha = 0.14f)
                                                    },
                                                    shape = RoundedCornerShape(8.dp)
                                                )
                                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = if (isAvailable) "Tersedia" else "Tidak tersedia",
                                                color = if (isAvailable) AvailableGreen else UnavailableGray,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }

                                HorizontalDivider(color = LightGray, thickness = 0.5.dp)

                                DetailInfoRow(
                                    icon = Icons.Outlined.Apartment,
                                    label = "Gedung",
                                    value = room.building?.namaGedung ?: "Gedung #${room.buildingId}"
                                )

                                DetailInfoRow(
                                    icon = Icons.Outlined.LocationOn,
                                    label = "Lokasi",
                                    value = room.lokasi?.takeIf { it.isNotBlank() } ?: "Belum diatur"
                                )

                                DetailInfoRow(
                                    icon = Icons.Outlined.People,
                                    label = "Kapasitas",
                                    value = "${room.kapasitas} orang"
                                )

                                DetailInfoRow(
                                    icon = Icons.Outlined.Description,
                                    label = "Deskripsi",
                                    value = room.deskripsi?.takeIf { it.isNotBlank() }
                                        ?: "Tidak ada deskripsi"
                                )
                            }
                        }

                        // Fasilitas Ruangan
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = White),
                            elevation = CardDefaults.cardElevation(2.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "Fasilitas Ruangan",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkText
                                )

                                if (facilities.isEmpty()) {
                                    Text(
                                        text = "Belum ada fasilitas yang tersedia",
                                        color = GrayText,
                                        fontSize = 14.sp
                                    )
                                } else {
                                    facilities.forEach { facility ->
                                        FacilityItemRow(facility = facility)
                                    }
                                }
                            }
                        }

                        // Tombol Aksi
                        OutlinedButton(
                            onClick = { onViewScheduleClick(room.id) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CalendarMonth,
                                contentDescription = null,
                                tint = CrimsonRed,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(
                                text = "Lihat Jadwal & Ketersediaan",
                                color = CrimsonRed,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Button(
                            enabled = isAvailable,
                            onClick = { onBookRoomClick(room.id) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CrimsonRed,
                                contentColor = White
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.EventAvailable,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(
                                text = if (isAvailable) {
                                    "Ajukan Peminjaman"
                                } else {
                                    "Ruangan Sedang Tidak Tersedia"
                                },
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailInfoRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = CrimsonRed,
            modifier = Modifier.size(20.dp)
        )
        Column {
            Text(text = label, fontSize = 12.sp, color = GrayText)
            Text(
                text = value,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = DarkText
            )
        }
    }
}

@Composable
private fun FacilityItemRow(facility: FacilityData) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(WarmCream, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = facilityIconFor(facility.namaFasilitas),
            contentDescription = null,
            tint = CrimsonRed,
            modifier = Modifier.size(20.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = facility.namaFasilitas,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = DarkText
            )
            if (!facility.deskripsi.isNullOrBlank()) {
                Text(
                    text = facility.deskripsi,
                    fontSize = 12.sp,
                    color = GrayText
                )
            }
        }
    }
}

private fun facilityIconFor(name: String): ImageVector {
    val lower = name.lowercase()
    return when {
        "ac" in lower || "pendingin" in lower -> Icons.Outlined.AcUnit
        "proyektor" in lower || "projector" in lower || "lcd" in lower -> Icons.Outlined.Videocam
        "papan" in lower || "whiteboard" in lower -> Icons.Outlined.EditNote
        "kursi" in lower -> Icons.Outlined.Chair
        "meja" in lower -> Icons.Outlined.TableRestaurant
        "sound" in lower || "speaker" in lower || "audio" in lower -> Icons.Outlined.Speaker
        else -> Icons.Outlined.CheckCircle
    }
}
