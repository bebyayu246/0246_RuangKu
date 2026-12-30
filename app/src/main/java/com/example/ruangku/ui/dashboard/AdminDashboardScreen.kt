package com.example.ruangku.ui.dashboard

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val AdminRed = Color(0xFF9E1B32)
private val AdminCream = Color(0xFFFFF8F0)
private val AdminSoftRed = Color(0xFFFCEAEC)
private val AdminDark = Color(0xFF292929)
private val AdminGray = Color(0xFF777777)

private data class AdminMenu(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val route: String
)

@Composable
fun AdminDashboardScreen(
    onMenuClick: (String) -> Unit,
    onLogout: () -> Unit
) {
    var showLogoutDialog by remember { mutableStateOf(false) }

    val menuList = listOf(
        AdminMenu(
            title = "Data Gedung",
            description = "Kelola data gedung",
            icon = Icons.Default.Apartment,
            route = "gedung"
        ),
        AdminMenu(
            title = "Data Ruangan",
            description = "Kelola ruangan Fapertek",
            icon = Icons.Default.MeetingRoom,
            route = "ruangan"
        ),
        AdminMenu(
            title = "Fasilitas",
            description = "Kelola fasilitas ruangan",
            icon = Icons.Default.MoreHoriz,
            route = "fasilitas"
        ),
        AdminMenu(
            title = "Jadwal",
            description = "Kelola jadwal ruangan",
            icon = Icons.Default.CalendarMonth,
            route = "jadwal"
        ),
        AdminMenu(
            title = "Peminjaman",
            description = "Kelola permintaan peminjaman",
            icon = Icons.Default.EventAvailable,
            route = "peminjaman"
        ),
        AdminMenu(
            title = "Data Pengguna",
            description = "Lihat data pengguna",
            icon = Icons.Default.People,
            route = "pengguna"
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AdminCream)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(AdminRed)
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "RuangKu",
                    color = Color.White,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Panel Administrator",
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 13.sp
                )
            }

            Icon(
                imageVector = Icons.Default.Apartment,
                contentDescription = "Admin",
                tint = Color.White,
                modifier = Modifier.size(38.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "Selamat Datang, Admin!",
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = AdminDark
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Kelola informasi gedung, ruangan, jadwal, dan peminjaman Fapertek.",
                fontSize = 13.sp,
                color = AdminGray,
                lineHeight = 19.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Informasi Admin
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = AdminSoftRed
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.People,
                        contentDescription = null,
                        tint = AdminRed,
                        modifier = Modifier.size(32.dp)
                    )

                    Column(
                        modifier = Modifier.padding(start = 12.dp)
                    ) {
                        Text(
                            text = "Administrator RuangKu",
                            fontWeight = FontWeight.Bold,
                            color = AdminDark,
                            fontSize = 14.sp
                        )

                        Text(
                            text = "Anda memiliki akses pengelolaan sistem.",
                            color = AdminGray,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "Menu Pengelolaan",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = AdminDark
            )

            Spacer(modifier = Modifier.height(12.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(menuList) { menu ->
                    AdminMenuCard(
                        menu = menu,
                        onClick = {
                            onMenuClick(menu.route)
                        }
                    )
                }
            }

            TextButton(
                onClick = { showLogoutDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Logout,
                    contentDescription = null,
                    tint = AdminRed
                )

                Text(
                    text = "Keluar dari Akun",
                    color = AdminRed,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }
    }

    // Dialog konfirmasi logout
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = {
                showLogoutDialog = false
            },
            title = {
                Text(
                    text = "Konfirmasi Keluar",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text("Apakah Anda yakin ingin keluar dari akun Admin?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    }
                ) {
                    Text(
                        text = "Ya, Keluar",
                        color = AdminRed
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                    }
                ) {
                    Text(
                        text = "Batal",
                        color = AdminGray
                    )
                }
            }
        )
    }
}

@Composable
private fun AdminMenuCard(
    menu: AdminMenu,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 145.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(
                        color = AdminSoftRed,
                        shape = RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = menu.icon,
                    contentDescription = menu.title,
                    tint = AdminRed,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = menu.title,
                fontWeight = FontWeight.Bold,
                color = AdminDark,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = menu.description,
                color = AdminGray,
                fontSize = 11.sp
            )
        }
    }
}
