package com.example.ruangku.ui.dashboard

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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ruangku.ui.theme.CrimsonRed
import com.example.ruangku.ui.theme.DarkCrimson
import com.example.ruangku.ui.theme.DarkText
import com.example.ruangku.ui.theme.GrayText
import com.example.ruangku.ui.theme.LightGray
import com.example.ruangku.ui.theme.SoftBlush
import com.example.ruangku.ui.theme.WarmCream
import com.example.ruangku.ui.theme.White

// =========================
// MODEL MENU DASHBOARD
// =========================

private data class MenuItem(

    val title: String,

    val icon: ImageVector
)

// =========================
// DASHBOARD SCREEN
// =========================

@Composable
fun DashboardScreen(

    hasUnreadNotification: Boolean = false,

    onMenuClick: (String) -> Unit,

    onGedungClick: (String) -> Unit,

    onLogout: () -> Unit
) {

    var selectedMenu by rememberSaveable {

        mutableStateOf("Beranda")
    }

    var showProfileDialog by rememberSaveable {

        mutableStateOf(false)
    }

    var showLogoutDialog by rememberSaveable {

        mutableStateOf(false)
    }

    val daftarMenu = listOf(

        MenuItem(

            title = "Ruangan",

            icon = Icons.Outlined.Apartment
        ),

        MenuItem(

            title = "Jadwal",

            icon = Icons.Outlined.CalendarMonth
        ),

        MenuItem(

            title = "Peminjaman",

            icon = Icons.Outlined.Assignment
        ),

        MenuItem(

            title = "Riwayat",

            icon = Icons.Outlined.History
        )
    )

    val daftarGedung = listOf(

        "Gedung F1",

        "Gedung F2",

        "Gedung F3",

        "Gedung G1",

        "Gedung G2",

        "Gedung G3"
    )

    Box(

        modifier = Modifier

            .fillMaxSize()

            .background(White)

            .statusBarsPadding()
    ) {

        Scaffold(

            modifier = Modifier.fillMaxSize(),

            containerColor = WarmCream,

            bottomBar = {

                DashboardBottomBar(

                    selectedMenu = selectedMenu,

                    onMenuClick = { menu ->

                        selectedMenu = menu

                        when (menu) {

                            "Beranda" -> {

                                selectedMenu = "Beranda"
                            }

                            "Profil" -> {

                                onMenuClick("Profil")
                            }

                            else -> {

                                onMenuClick(menu)
                            }
                        }
                    }
                )
            }
        ) { innerPadding ->

            LazyColumn(

                modifier = Modifier

                    .fillMaxSize()

                    .padding(innerPadding),

                contentPadding = PaddingValues(

                    bottom = 20.dp
                ),

                verticalArrangement =

                    Arrangement.spacedBy(20.dp)
            ) {

                // =========================
                // HEADER
                // =========================

                item {

                    DashboardHeader(

                        hasUnreadNotification = hasUnreadNotification,

                        onNotificationClick = {

                            onMenuClick("Notifikasi")
                        },

                        onProfileClick = {

                            onMenuClick("Profil")
                        }
                    )
                }

                // =========================
                // SELAMAT DATANG
                // =========================

                item {

                    Column(

                        modifier = Modifier.padding(

                            horizontal = 20.dp
                        ),

                        verticalArrangement =

                            Arrangement.spacedBy(6.dp)
                    ) {

                        Text(

                            text = "Selamat Datang",

                            style =

                                MaterialTheme.typography

                                    .headlineMedium,

                            color = DarkText
                        )

                        Text(

                            text = "Temukan ruangan dan ajukan peminjaman dengan mudah.",

                            style =

                                MaterialTheme.typography

                                    .bodyMedium,

                            color = GrayText
                        )
                    }
                }

                // =========================
                // BANNER INFORMASI
                // =========================

                item {

                    BannerInformasi(

                        modifier = Modifier.padding(

                            horizontal = 20.dp
                        ),

                        onClick = {

                            onMenuClick("Ruangan")
                        }
                    )
                }

                // =========================
                // MENU UTAMA
                // =========================

                item {

                    Column(

                        modifier = Modifier.padding(

                            horizontal = 20.dp
                        ),

                        verticalArrangement =

                            Arrangement.spacedBy(12.dp)
                    ) {

                        Text(

                            text = "Menu Utama",

                            style =

                                MaterialTheme.typography

                                    .titleLarge,

                            color = DarkText
                        )

                        Row(

                            modifier = Modifier.fillMaxWidth(),

                            horizontalArrangement =

                                Arrangement.spacedBy(10.dp)
                        ) {

                            daftarMenu.forEach { menu ->

                                Box(

                                    modifier = Modifier.weight(1f)
                                ) {

                                    DashboardMenuCard(

                                        menu = menu,

                                        onClick = {

                                            onMenuClick(

                                                menu.title
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // =========================
                // JUDUL GEDUNG
                // =========================

                item {

                    Row(

                        modifier = Modifier

                            .fillMaxWidth()

                            .padding(

                                horizontal = 20.dp
                            ),

                        verticalAlignment =

                            Alignment.CenterVertically
                    ) {

                        Column(

                            modifier = Modifier.weight(1f),

                            verticalArrangement =

                                Arrangement.spacedBy(4.dp)
                        ) {

                            Text(

                                text = "Gedung Fapertek",

                                style =

                                    MaterialTheme.typography

                                        .titleLarge,

                                color = DarkText
                            )

                            Text(

                                text = "Pilih gedung untuk melihat ruangan",

                                style =

                                    MaterialTheme.typography

                                        .bodySmall,

                                color = GrayText
                            )
                        }

                        TextButton(

                            onClick = {

                                onMenuClick("Ruangan")
                            }
                        ) {

                            Text(

                                text = "Lihat Semua",

                                color = CrimsonRed,

                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                // =========================
                // DAFTAR GEDUNG
                // =========================

                items(daftarGedung) { gedung ->

                    GedungCard(

                        namaGedung = gedung,

                        modifier = Modifier.padding(

                            horizontal = 20.dp
                        ),

                        onClick = {

                            onGedungClick(gedung)
                        }
                    )
                }
            }
        }
    }

    // =========================
    // DIALOG PROFIL
    // =========================

    if (showProfileDialog) {

        AlertDialog(

            onDismissRequest = {

                showProfileDialog = false

                selectedMenu = "Beranda"
            },

            containerColor = White,

            icon = {

                Box(

                    modifier = Modifier

                        .size(64.dp)

                        .background(

                            color = SoftBlush,

                            shape = CircleShape
                        ),

                    contentAlignment = Alignment.Center
                ) {

                    Icon(

                        imageVector =

                            Icons.Outlined.PersonOutline,

                        contentDescription = "Profil",

                        modifier = Modifier.size(34.dp),

                        tint = CrimsonRed
                    )
                }
            },

            title = {

                Text(

                    text = "Profil Pengguna",

                    color = DarkText,

                    fontWeight = FontWeight.Bold
                )
            },

            text = {

                Text(

                    text = "Selamat datang di RuangKu, aplikasi informasi dan peminjaman ruangan Fapertek UMY.",

                    color = GrayText
                )
            },

            confirmButton = {

                TextButton(

                    onClick = {

                        showProfileDialog = false

                        showLogoutDialog = true
                    }
                ) {

                    Icon(

                        imageVector = Icons.Outlined.Logout,

                        contentDescription = null,

                        tint = CrimsonRed,

                        modifier = Modifier.size(20.dp)
                    )

                    Text(

                        text = " Keluar",

                        color = CrimsonRed,

                        fontWeight = FontWeight.SemiBold
                    )
                }
            },

            dismissButton = {

                TextButton(

                    onClick = {

                        showProfileDialog = false

                        selectedMenu = "Beranda"
                    }
                ) {

                    Text(

                        text = "Tutup",

                        color = GrayText
                    )
                }
            }
        )
    }

    // =========================
    // KONFIRMASI LOGOUT
    // =========================

    if (showLogoutDialog) {

        AlertDialog(

            onDismissRequest = {

                showLogoutDialog = false

                selectedMenu = "Beranda"
            },

            containerColor = White,

            icon = {

                Icon(

                    imageVector = Icons.Outlined.Logout,

                    contentDescription = "Keluar",

                    tint = CrimsonRed,

                    modifier = Modifier.size(32.dp)
                )
            },

            title = {

                Text(

                    text = "Keluar dari RuangKu?",

                    color = DarkText,

                    fontWeight = FontWeight.Bold
                )
            },

            text = {

                Text(

                    text = "Apakah kamu yakin ingin keluar dari akun ini?",

                    color = GrayText
                )
            },

            confirmButton = {

                Button(

                    onClick = {

                        showLogoutDialog = false

                        onLogout()
                    },

                    colors = ButtonDefaults.buttonColors(

                        containerColor = CrimsonRed,

                        contentColor = White
                    )
                ) {

                    Text("Ya, Keluar")
                }
            },

            dismissButton = {

                TextButton(

                    onClick = {

                        showLogoutDialog = false

                        selectedMenu = "Beranda"
                    }
                ) {

                    Text(

                        text = "Batal",

                        color = GrayText
                    )
                }
            }
        )
    }
}

// =========================
// HEADER DASHBOARD
// =========================

@Composable
private fun DashboardHeader(

    hasUnreadNotification: Boolean = false,

    onNotificationClick: () -> Unit,

    onProfileClick: () -> Unit
) {

    Column(

        modifier = Modifier

            .fillMaxWidth()

            .background(White)
    ) {

        Row(

            modifier = Modifier

                .fillMaxWidth()

                .padding(

                    horizontal = 20.dp,

                    vertical = 14.dp
                ),

            verticalAlignment = Alignment.CenterVertically
        ) {

            // Logo RuangKu
            Box(

                modifier = Modifier

                    .size(50.dp)

                    .background(

                        color = CrimsonRed,

                        shape = RoundedCornerShape(16.dp)
                    ),

                contentAlignment = Alignment.Center
            ) {

                Text(

                    text = "R",

                    color = White,

                    fontSize = 27.sp,

                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.size(12.dp))

            Column(

                modifier = Modifier.weight(1f)
            ) {

                Text(

                    text = "RuangKu",

                    color = DarkCrimson,

                    style =

                        MaterialTheme.typography

                            .headlineSmall
                )

                Text(

                    text = "Fapertek UMY",

                    color = GrayText,

                    style =

                        MaterialTheme.typography

                            .bodySmall
                )
            }

            // Tombol Notifikasi (titik merah hanya muncul jika ada unread)
            IconButton(
                onClick = onNotificationClick
            ) {
                Box {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = "Notifikasi",
                        modifier = Modifier.size(28.dp),
                        tint = CrimsonRed
                    )
                    if (hasUnreadNotification) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .align(Alignment.TopEnd)
                                .background(
                                    color = Color(0xFFD32F2F),
                                    shape = CircleShape
                                )
                        )
                    }
                }
            }

            // Tombol Profil
            IconButton(

                onClick = onProfileClick
            ) {

                Icon(

                    imageVector =

                        Icons.Outlined.PersonOutline,

                    contentDescription = "Profil",

                    modifier = Modifier.size(30.dp),

                    tint = CrimsonRed
                )
            }
        }

        HorizontalDivider(

            thickness = 0.5.dp,

            color = LightGray
        )
    }
}

// =========================
// BANNER INFORMASI
// =========================

@Composable
private fun BannerInformasi(

    modifier: Modifier = Modifier,

    onClick: () -> Unit
) {

    Card(

        modifier = modifier

            .fillMaxWidth()

            .clickable {

                onClick()
            },

        shape = RoundedCornerShape(24.dp),

        colors = CardDefaults.cardColors(

            containerColor = CrimsonRed
        ),

        elevation = CardDefaults.cardElevation(

            defaultElevation = 4.dp
        )
    ) {

        Row(

            modifier = Modifier

                .fillMaxWidth()

                .padding(20.dp),

            verticalAlignment = Alignment.CenterVertically
        ) {

            Column(

                modifier = Modifier.weight(1f),

                verticalArrangement =

                    Arrangement.spacedBy(10.dp)
            ) {

                Text(

                    text = "Butuh Ruangan?",

                    color = White,

                    style =

                        MaterialTheme.typography

                            .headlineSmall
                )

                Text(

                    text = "Cek ruangan dan ajukan peminjaman tanpa perlu datang langsung ke kampus.",

                    color = White,

                    style =

                        MaterialTheme.typography

                            .bodyMedium
                )

                Text(

                    text = "Mudah • Cepat • Praktis",

                    color = White,

                    style =

                        MaterialTheme.typography

                            .labelMedium
                )
            }

            Spacer(modifier = Modifier.size(12.dp))

            Box(

                modifier = Modifier

                    .size(76.dp)

                    .background(

                        color = Color.White.copy(

                            alpha = 0.18f
                        ),

                        shape = CircleShape
                    ),

                contentAlignment = Alignment.Center
            ) {

                Icon(

                    imageVector =

                        Icons.Outlined.Apartment,

                    contentDescription = "Gedung",

                    modifier = Modifier.size(42.dp),

                    tint = White
                )
            }
        }
    }
}

// =========================
// CARD MENU UTAMA
// =========================

@Composable
private fun DashboardMenuCard(

    menu: MenuItem,

    onClick: () -> Unit
) {

    Card(

        modifier = Modifier

            .fillMaxWidth()

            .clickable {

                onClick()
            },

        shape = RoundedCornerShape(18.dp),

        colors = CardDefaults.cardColors(

            containerColor = White
        ),

        elevation = CardDefaults.cardElevation(

            defaultElevation = 2.dp
        )
    ) {

        Column(

            modifier = Modifier

                .fillMaxWidth()

                .padding(

                    vertical = 14.dp,

                    horizontal = 4.dp
                ),

            horizontalAlignment = Alignment.CenterHorizontally,

            verticalArrangement =

                Arrangement.spacedBy(10.dp)
        ) {

            Box(

                modifier = Modifier

                    .size(48.dp)

                    .background(

                        color = SoftBlush,

                        shape = RoundedCornerShape(15.dp)
                    ),

                contentAlignment = Alignment.Center
            ) {

                Icon(

                    imageVector = menu.icon,

                    contentDescription = menu.title,

                    modifier = Modifier.size(25.dp),

                    tint = CrimsonRed
                )
            }

            Text(

                text = menu.title,

                color = DarkText,

                style =

                    MaterialTheme.typography

                        .labelSmall,

                textAlign = TextAlign.Center,

                maxLines = 1
            )
        }
    }
}

// =========================
// CARD GEDUNG
// =========================

@Composable
private fun GedungCard(

    namaGedung: String,

    modifier: Modifier = Modifier,

    onClick: () -> Unit
) {

    val kodeGedung = namaGedung

        .removePrefix("Gedung ")

    Card(

        modifier = modifier

            .fillMaxWidth()

            .clickable {

                onClick()
            },

        shape = RoundedCornerShape(20.dp),

        colors = CardDefaults.cardColors(

            containerColor = White
        ),

        elevation = CardDefaults.cardElevation(

            defaultElevation = 2.dp
        )
    ) {

        Row(

            modifier = Modifier

                .fillMaxWidth()

                .padding(14.dp),

            verticalAlignment = Alignment.CenterVertically
        ) {

            // Kode Gedung
            Box(

                modifier = Modifier

                    .size(56.dp)

                    .background(

                        color = SoftBlush,

                        shape = RoundedCornerShape(16.dp)
                    ),

                contentAlignment = Alignment.Center
            ) {

                Text(

                    text = kodeGedung,

                    color = CrimsonRed,

                    fontSize = 19.sp,

                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.size(16.dp))

            Column(

                modifier = Modifier.weight(1f),

                verticalArrangement =

                    Arrangement.spacedBy(5.dp)
            ) {

                Text(

                    text = namaGedung,

                    color = DarkText,

                    style =

                        MaterialTheme.typography

                            .titleMedium
                )

                Text(

                    text = "Lihat daftar ruangan",

                    color = GrayText,

                    style =

                        MaterialTheme.typography

                            .bodySmall
                )
            }

            Icon(

                imageVector =

                    Icons.Outlined.ChevronRight,

                contentDescription = "Lihat gedung",

                modifier = Modifier.size(25.dp),

                tint = CrimsonRed
            )
        }
    }
}

// =========================
// BOTTOM NAVIGATION
// =========================

@Composable
private fun DashboardBottomBar(

    selectedMenu: String,

    onMenuClick: (String) -> Unit
) {

    val daftarNavigasi = listOf(

        MenuItem(

            title = "Beranda",

            icon = Icons.Outlined.Home
        ),

        MenuItem(

            title = "Ruangan",

            icon = Icons.Outlined.Apartment
        ),

        MenuItem(

            title = "Riwayat",

            icon = Icons.Outlined.History
        ),

        MenuItem(

            title = "Profil",

            icon = Icons.Outlined.PersonOutline
        )
    )

    Column(

        modifier = Modifier.fillMaxWidth()
    ) {

        HorizontalDivider(

            thickness = 0.5.dp,

            color = LightGray
        )

        NavigationBar(

            containerColor = White,

            contentColor = CrimsonRed,

            tonalElevation = 0.dp
        ) {

            daftarNavigasi.forEach { menu ->

                val isSelected =

                    selectedMenu == menu.title

                NavigationBarItem(

                    selected = isSelected,

                    onClick = {

                        onMenuClick(menu.title)
                    },

                    icon = {

                        Icon(

                            imageVector = menu.icon,

                            contentDescription = menu.title
                        )
                    },

                    label = {

                        Text(

                            text = menu.title,

                            style =

                                MaterialTheme.typography

                                    .labelSmall
                        )
                    },

                    colors = NavigationBarItemDefaults.colors(

                        selectedIconColor = CrimsonRed,

                        selectedTextColor = CrimsonRed,

                        indicatorColor = SoftBlush,

                        unselectedIconColor = GrayText,

                        unselectedTextColor = GrayText
                    )
                )
            }
        }
    }
}