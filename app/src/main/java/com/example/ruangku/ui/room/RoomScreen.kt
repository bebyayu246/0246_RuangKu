package com.example.ruangku.ui.room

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
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ruangku.data.model.RoomData
import com.example.ruangku.ui.theme.CrimsonRed
import com.example.ruangku.ui.theme.DarkText
import com.example.ruangku.ui.theme.GrayText
import com.example.ruangku.ui.theme.SoftBlush
import com.example.ruangku.ui.theme.WarmCream
import com.example.ruangku.viewmodel.RoomUiState

// =========================
// HALAMAN DAFTAR RUANGAN
// =========================

@Composable
fun RoomScreen(

    namaGedung: String,

    uiState: RoomUiState,

    onBackClick: () -> Unit,

    onRetryClick: () -> Unit,

    onRoomClick: (RoomData) -> Unit
) {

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

            verticalAlignment = Alignment.CenterVertically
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

                    text = "Daftar Ruangan",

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

                    imageVector =

                        Icons.Default.MeetingRoom,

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

                text = if (namaGedung.isNotBlank()) {

                    "Gedung $namaGedung"

                } else {

                    "Ruangan Fapertek"
                },

                fontSize = 24.sp,

                fontWeight = FontWeight.Bold,

                color = DarkText
            )

            Spacer(

                modifier = Modifier.size(6.dp)
            )

            Text(

                text =

                    "Pilih ruangan untuk melihat informasi yang tersedia.",

                fontSize = 14.sp,

                lineHeight = 21.sp,

                color = GrayText
            )
        }

        // =========================
        // ISI HALAMAN
        // =========================

        when {

            // =====================
            // KONDISI LOADING
            // =====================

            uiState.isLoading -> {

                Box(

                    modifier = Modifier

                        .fillMaxWidth()

                        .weight(1f),

                    contentAlignment = Alignment.Center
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

                            text = "Memuat data ruangan...",

                            color = GrayText
                        )
                    }
                }
            }

            // =====================
            // KONDISI ERROR
            // =====================

            uiState.errorMessage != null -> {

                Box(

                    modifier = Modifier

                        .fillMaxWidth()

                        .weight(1f)

                        .padding(24.dp),

                    contentAlignment = Alignment.Center
                ) {

                    Column(

                        horizontalAlignment =

                            Alignment.CenterHorizontally
                    ) {

                        Icon(

                            imageVector =

                                Icons.Default.MeetingRoom,

                            contentDescription = null,

                            tint = CrimsonRed,

                            modifier = Modifier.size(56.dp)
                        )

                        Spacer(

                            modifier = Modifier.size(16.dp)
                        )

                        Text(

                            text =

                                "Gagal memuat data ruangan",

                            fontSize = 18.sp,

                            fontWeight = FontWeight.Bold,

                            color = DarkText
                        )

                        Spacer(

                            modifier = Modifier.size(8.dp)
                        )

                        Text(

                            text = uiState.errorMessage,

                            fontSize = 14.sp,

                            lineHeight = 21.sp,

                            color = GrayText
                        )

                        Spacer(

                            modifier = Modifier.size(20.dp)
                        )

                        Button(

                            onClick = onRetryClick,

                            colors = ButtonDefaults.buttonColors(

                                containerColor = CrimsonRed,

                                contentColor = Color.White
                            )
                        ) {

                            Text("Coba Lagi")
                        }
                    }
                }
            }

            // =====================
            // KONDISI DATA KOSONG
            // =====================

            uiState.daftarRuangan.isEmpty() -> {

                Box(

                    modifier = Modifier

                        .fillMaxWidth()

                        .weight(1f)

                        .padding(24.dp),

                    contentAlignment = Alignment.Center
                ) {

                    Column(

                        horizontalAlignment =

                            Alignment.CenterHorizontally
                    ) {

                        Icon(

                            imageVector =

                                Icons.Default.MeetingRoom,

                            contentDescription = null,

                            tint = CrimsonRed,

                            modifier = Modifier.size(56.dp)
                        )

                        Spacer(

                            modifier = Modifier.size(16.dp)
                        )

                        Text(

                            text =

                                "Belum ada data ruangan",

                            fontSize = 18.sp,

                            fontWeight = FontWeight.Bold,

                            color = DarkText
                        )

                        Spacer(

                            modifier = Modifier.size(8.dp)
                        )

                        Text(

                            text =

                                "Ruangan pada gedung ini belum tersedia dalam data.",

                            fontSize = 14.sp,

                            lineHeight = 21.sp,

                            color = GrayText
                        )
                    }
                }
            }

            // =====================
            // KONDISI DATA BERHASIL
            // =====================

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

                        items = uiState.daftarRuangan,

                        key = { ruangan ->

                            ruangan.id
                        }

                    ) { ruangan ->

                        RoomCard(

                            ruangan = ruangan,

                            onClick = {

                                onRoomClick(ruangan)
                            }
                        )
                    }
                }
            }
        }
    }
}

// =========================
// CARD RUANGAN
// =========================

@Composable
private fun RoomCard(

    ruangan: RoomData,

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

            verticalAlignment = Alignment.CenterVertically
        ) {

            // =====================
            // IKON RUANGAN
            // =====================

            Box(

                modifier = Modifier

                    .size(60.dp)

                    .background(

                        color = SoftBlush,

                        shape = RoundedCornerShape(18.dp)
                    ),

                contentAlignment = Alignment.Center
            ) {

                Icon(

                    imageVector =

                        Icons.Default.MeetingRoom,

                    contentDescription = null,

                    tint = CrimsonRed,

                    modifier = Modifier.size(30.dp)
                )
            }

            Spacer(

                modifier = Modifier.size(16.dp)
            )

            // =====================
            // INFORMASI RUANGAN
            // =====================

            Column(

                modifier = Modifier.weight(1f)
            ) {

                // Nama ruangan

                Text(

                    text = ruangan.namaRuangan,

                    fontSize = 17.sp,

                    fontWeight = FontWeight.Bold,

                    color = DarkText,

                    maxLines = 1,

                    overflow = TextOverflow.Ellipsis
                )

                Spacer(

                    modifier = Modifier.size(5.dp)
                )

                // Deskripsi ruangan

                if (!ruangan.deskripsi.isNullOrBlank()) {

                    Text(

                        text = ruangan.deskripsi,

                        fontSize = 13.sp,

                        lineHeight = 18.sp,

                        color = GrayText,

                        maxLines = 2,

                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(

                        modifier = Modifier.size(6.dp)
                    )
                }

                // Kapasitas ruangan

                Row(

                    verticalAlignment =

                        Alignment.CenterVertically
                ) {

                    Icon(

                        imageVector =

                            Icons.Default.People,

                        contentDescription = null,

                        tint = CrimsonRed,

                        modifier = Modifier.size(15.dp)
                    )

                    Spacer(

                        modifier = Modifier.size(4.dp)
                    )

                    Text(

                        text =

                            "Kapasitas ${ruangan.kapasitas} orang",

                        fontSize = 12.sp,

                        color = GrayText
                    )
                }

                Spacer(

                    modifier = Modifier.size(8.dp)
                )

                // Status ruangan

                RoomStatus(

                    status = ruangan.status
                )
            }

            Spacer(

                modifier = Modifier.size(8.dp)
            )

            // =====================
            // PANAH DETAIL RUANGAN
            // =====================

            Icon(

                imageVector =

                    Icons.Default.ChevronRight,

                contentDescription =

                    "Lihat detail ruangan",

                tint = CrimsonRed,

                modifier = Modifier.size(26.dp)
            )
        }
    }
}

// =========================
// STATUS RUANGAN
// =========================

@Composable
private fun RoomStatus(

    status: String
) {

    val isTersedia =

        status.equals(

            other = "tersedia",

            ignoreCase = true
        )

    val statusColor = if (isTersedia) {

        Color(0xFF2E7D32)

    } else {

        CrimsonRed
    }

    val statusBackground = if (isTersedia) {

        Color(0xFFE8F5E9)

    } else {

        SoftBlush
    }

    val statusText = if (isTersedia) {

        "Tersedia"

    } else if (

        status.equals(

            other = "tidak_tersedia",

            ignoreCase = true
        )

    ) {

        "Tidak tersedia"

    } else {

        "Status belum diketahui"
    }

    Row(

        modifier = Modifier

            .background(

                color = statusBackground,

                shape = RoundedCornerShape(8.dp)
            )

            .padding(

                horizontal = 10.dp,

                vertical = 5.dp
            ),

        verticalAlignment = Alignment.CenterVertically
    ) {

        Box(

            modifier = Modifier

                .size(7.dp)

                .background(

                    color = statusColor,

                    shape = RoundedCornerShape(50)
                )
        )

        Spacer(

            modifier = Modifier.size(6.dp)
        )

        Text(

            text = statusText,

            fontSize = 11.sp,

            fontWeight = FontWeight.Medium,

            color = statusColor
        )
    }
}