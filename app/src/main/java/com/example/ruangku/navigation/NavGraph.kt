package com.example.ruangku.navigation

import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.ruangku.data.local.TokenManager
import com.example.ruangku.data.remote.ApiConfig
import com.example.ruangku.data.repository.BookingRepository
import com.example.ruangku.data.repository.BuildingRepository
import com.example.ruangku.data.repository.FacilityRepository
import com.example.ruangku.data.repository.NotificationRepository
import com.example.ruangku.data.repository.ProfileRepository
import com.example.ruangku.data.repository.RoomRepository
import com.example.ruangku.data.repository.ScheduleRepository
import com.example.ruangku.firebase.FcmHelper
import com.example.ruangku.network.AdminRoomApi
import com.example.ruangku.network.BookingApi
import com.example.ruangku.network.BuildingApi
import com.example.ruangku.network.DeviceApi
import com.example.ruangku.network.FacilityApi
import com.example.ruangku.network.NotificationApi
import com.example.ruangku.network.ProfileApi
import com.example.ruangku.network.RoomApi
import com.example.ruangku.network.ScheduleApi
import com.example.ruangku.ui.auth.LoginScreen
import com.example.ruangku.ui.auth.RegisterScreen
import com.example.ruangku.ui.booking.AdminBookingScreen
import com.example.ruangku.ui.booking.BookingHistoryScreen
import com.example.ruangku.ui.booking.BookingScreen
import com.example.ruangku.ui.building.AdminBuildingScreen
import com.example.ruangku.ui.building.BuildingScreen
import com.example.ruangku.ui.dashboard.AdminDashboardScreen
import com.example.ruangku.ui.dashboard.DashboardScreen
import com.example.ruangku.ui.facility.AdminFacilityScreen
import com.example.ruangku.ui.notification.NotificationScreen
import com.example.ruangku.ui.profile.AdminUsersScreen
import com.example.ruangku.ui.profile.ProfileScreen
import com.example.ruangku.ui.room.AdminRoomScreen
import com.example.ruangku.ui.room.RoomDetailScreen
import com.example.ruangku.ui.room.RoomScreen
import com.example.ruangku.ui.schedule.AdminScheduleScreen
import com.example.ruangku.ui.schedule.ScheduleScreen
import com.example.ruangku.ui.theme.CrimsonRed
import com.example.ruangku.viewmodel.AdminFacilityViewModel
import com.example.ruangku.viewmodel.AdminRoomViewModel
import com.example.ruangku.viewmodel.AuthViewModel
import com.example.ruangku.viewmodel.BookingViewModel
import com.example.ruangku.viewmodel.BuildingViewModel
import com.example.ruangku.viewmodel.NotificationViewModel
import com.example.ruangku.viewmodel.ProfileViewModel
import com.example.ruangku.viewmodel.RoomViewModel
import com.example.ruangku.viewmodel.ScheduleViewModel

private const val ROOM_LIST_ROUTE =
    "room_list/{buildingId}?buildingName={buildingName}"

@Composable
fun NavGraph(
    navController: NavHostController
) {
    val context = LocalContext.current

    val authViewModel: AuthViewModel = viewModel()
    val sessionReady = authViewModel.sessionReady

    val tokenManager = remember { TokenManager(context) }

    val buildingApi = remember { ApiConfig.retrofit.create(BuildingApi::class.java) }
    val adminRoomApi = remember { ApiConfig.retrofit.create(AdminRoomApi::class.java) }
    val roomApi = remember { ApiConfig.retrofit.create(RoomApi::class.java) }
    val facilityApi = remember { ApiConfig.retrofit.create(FacilityApi::class.java) }
    val scheduleApi = remember { ApiConfig.retrofit.create(ScheduleApi::class.java) }
    val bookingApi = remember { ApiConfig.retrofit.create(BookingApi::class.java) }
    val notificationApi = remember { ApiConfig.retrofit.create(NotificationApi::class.java) }
    val profileApi = remember { ApiConfig.retrofit.create(ProfileApi::class.java) }
    val deviceApi = remember { ApiConfig.retrofit.create(DeviceApi::class.java) }

    val buildingViewModel: BuildingViewModel = viewModel(
        factory = BuildingViewModel.provideFactory(
            BuildingRepository(buildingApi, tokenManager)
        )
    )

    val adminRoomViewModel: AdminRoomViewModel = viewModel(
        factory = AdminRoomViewModel.provideFactory(
            adminRoomApi,
            facilityApi,
            tokenManager
        )
    )

    val roomViewModel: RoomViewModel = viewModel(
        factory = RoomViewModel.provideFactory(
            RoomRepository(roomApi)
        )
    )

    val adminFacilityViewModel: AdminFacilityViewModel = viewModel(
        factory = AdminFacilityViewModel.provideFactory(
            FacilityRepository(facilityApi, tokenManager)
        )
    )

    val scheduleViewModel: ScheduleViewModel = viewModel(
        factory = ScheduleViewModel.provideFactory(
            ScheduleRepository(scheduleApi, roomApi, tokenManager)
        )
    )

    val bookingViewModel: BookingViewModel = viewModel(
        factory = BookingViewModel.provideFactory(
            BookingRepository(bookingApi, roomApi, tokenManager)
        )
    )

    val notificationViewModel: NotificationViewModel = viewModel(
        factory = NotificationViewModel.provideFactory(
            NotificationRepository(notificationApi, tokenManager)
        )
    )

    val profileViewModel: ProfileViewModel = viewModel(
        factory = ProfileViewModel.provideFactory(
            ProfileRepository(profileApi, tokenManager)
        )
    )

    // Daftarkan FCM token saat sesi aktif & dengarkan push notification foreground
    LaunchedEffect(sessionReady) {
        if (sessionReady == true) {
            FcmHelper.registerCurrentToken(tokenManager, deviceApi)
            notificationViewModel.loadNotifications()
        }
    }

    LaunchedEffect(Unit) {
        FcmHelper.notificationEvents.collect {
            if (authViewModel.sessionReady == true) {
                notificationViewModel.loadNotifications()
            }
        }
    }

    LaunchedEffect(authViewModel.errorMessage) {
        authViewModel.errorMessage?.let { message ->
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
            authViewModel.clearMessage()
        }
    }

    if (authViewModel.isLoading) {
        AlertDialog(
            onDismissRequest = {},
            confirmButton = {},
            title = { Text("Mohon Tunggu") },
            text = { CircularProgressIndicator(color = CrimsonRed) }
        )
    }

    val performLogout: () -> Unit = {
        authViewModel.logout(
            onBeforeClearToken = { authHeader ->
                FcmHelper.unregisterCurrentToken(authHeader, deviceApi)
            }
        ) {
            notificationViewModel.resetState()
            profileViewModel.resetState()
            bookingViewModel.resetState()
            Toast.makeText(context, "Berhasil keluar", Toast.LENGTH_SHORT).show()
            navController.navigate(Screen.Login.route) {
                popUpTo(navController.graph.id) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    if (sessionReady == null) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            CircularProgressIndicator(color = CrimsonRed)
        }
    } else {
        val startDestination = when {
            sessionReady && authViewModel.currentRole?.lowercase() == "admin" ->
                Screen.AdminDashboard.route
            sessionReady && authViewModel.currentRole?.lowercase() == "user" ->
                Screen.Dashboard.route
            else -> Screen.Login.route
        }

        NavHost(
            navController = navController,
            startDestination = startDestination
        ) {
            // LOGIN
            composable(route = Screen.Login.route) {
                LoginScreen(
                    isLoading = authViewModel.isLoading,
                    onLoginClick = { email, password ->
                        authViewModel.login(email = email, password = password) { loginData ->
                            FcmHelper.registerCurrentToken(tokenManager, deviceApi)
                            notificationViewModel.loadNotifications()

                            val destination = when (loginData.user.role.lowercase()) {
                                "admin" -> Screen.AdminDashboard.route
                                "user" -> Screen.Dashboard.route
                                else -> Screen.Login.route
                            }
                            navController.navigate(destination) {
                                popUpTo(navController.graph.id) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    },
                    onRegisterClick = {
                        authViewModel.clearMessage()
                        navController.navigate(Screen.Register.route) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            // REGISTER
            composable(route = Screen.Register.route) {
                RegisterScreen(
                    isLoading = authViewModel.isLoading,
                    onRegisterClick = { nama, email, password ->
                        authViewModel.register(
                            nama = nama,
                            email = email,
                            password = password
                        ) {
                            Toast.makeText(
                                context,
                                "Registrasi berhasil, silakan login",
                                Toast.LENGTH_SHORT
                            ).show()
                            authViewModel.clearMessage()
                            if (!navController.popBackStack()) {
                                navController.navigate(Screen.Login.route) {
                                    popUpTo(navController.graph.id) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        }
                    },
                    onLoginClick = {
                        authViewModel.clearMessage()
                        if (!navController.popBackStack()) {
                            navController.navigate(Screen.Login.route) {
                                popUpTo(navController.graph.id) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    }
                )
            }

            // DASHBOARD USER
            composable(route = Screen.Dashboard.route) {
                LaunchedEffect(Unit) {
                    notificationViewModel.loadNotifications()
                }
                DashboardScreen(
                    hasUnreadNotification = notificationViewModel.uiState.hasUnreadNotification,
                    onMenuClick = { menu ->
                        when (menu) {
                            "Ruangan" -> navController.navigate(Screen.Building.route)
                            "Jadwal" -> navController.navigate(Screen.Schedule.createRoute(0))
                            "Peminjaman" -> navController.navigate(Screen.Booking.createRoute(0, 0))
                            "Riwayat" -> navController.navigate(Screen.BookingHistory.route)
                            "Notifikasi" -> navController.navigate(Screen.Notification.route)
                            "Profil" -> navController.navigate(Screen.Profile.route)
                        }
                    },
                    onGedungClick = { _ ->
                        navController.navigate(Screen.Building.route)
                    },
                    onLogout = performLogout
                )
            }

            // DASHBOARD ADMIN
            composable(route = Screen.AdminDashboard.route) {
                AdminDashboardScreen(
                    onMenuClick = { menu ->
                        when (menu) {
                            "gedung" -> navController.navigate(Screen.AdminBuilding.route)
                            "ruangan" -> navController.navigate(Screen.AdminRoom.route)
                            "fasilitas" -> navController.navigate(Screen.AdminFacility.route)
                            "jadwal" -> navController.navigate(Screen.AdminSchedule.route)
                            "peminjaman" -> navController.navigate(Screen.AdminBooking.route)
                            "pengguna" -> navController.navigate(Screen.AdminUsers.route)
                        }
                    },
                    onLogout = performLogout
                )
            }

            // DAFTAR GEDUNG USER
            composable(route = Screen.Building.route) {
                LaunchedEffect(Unit) {
                    buildingViewModel.loadBuildings()
                }
                BuildingScreen(
                    uiState = buildingViewModel.uiState,
                    onBackClick = { navController.popBackStack() },
                    onRetryClick = { buildingViewModel.loadBuildings() },
                    onBuildingClick = { gedung ->
                        navController.navigate(
                            "room_list/${gedung.id}?buildingName=${Uri.encode(gedung.namaGedung)}"
                        )
                    }
                )
            }

            // DAFTAR RUANGAN USER
            composable(
                route = ROOM_LIST_ROUTE,
                arguments = listOf(
                    navArgument("buildingId") { type = NavType.IntType },
                    navArgument("buildingName") {
                        type = NavType.StringType
                        defaultValue = ""
                    }
                )
            ) { backStackEntry ->
                val buildingId = backStackEntry.arguments?.getInt("buildingId") ?: -1
                val buildingName = backStackEntry.arguments?.getString("buildingName").orEmpty()

                LaunchedEffect(buildingId) {
                    if (buildingId > 0) {
                        roomViewModel.loadRoomsByBuilding(buildingId)
                    }
                }

                RoomScreen(
                    namaGedung = buildingName,
                    uiState = roomViewModel.uiState,
                    onBackClick = { navController.popBackStack() },
                    onRetryClick = {
                        if (buildingId > 0) roomViewModel.loadRoomsByBuilding(buildingId)
                    },
                    onRoomClick = { ruangan ->
                        navController.navigate(Screen.RoomDetail.createRoute(ruangan.id))
                    }
                )
            }

            // DETAIL RUANGAN USER
            composable(
                route = Screen.RoomDetail.route,
                arguments = listOf(
                    navArgument("roomId") { type = NavType.IntType }
                )
            ) { backStackEntry ->
                val roomId = backStackEntry.arguments?.getInt("roomId") ?: -1

                LaunchedEffect(roomId) {
                    if (roomId > 0) {
                        roomViewModel.loadRoomDetail(roomId)
                    }
                }

                RoomDetailScreen(
                    room = roomViewModel.uiState.selectedRoom,
                    isLoading = roomViewModel.uiState.isDetailLoading,
                    errorMessage = roomViewModel.uiState.detailErrorMessage,
                    onBackClick = { navController.popBackStack() },
                    onRetryClick = { if (roomId > 0) roomViewModel.loadRoomDetail(roomId) },
                    onViewScheduleClick = { id ->
                        navController.navigate(Screen.Schedule.createRoute(id))
                    },
                    onBookRoomClick = { id ->
                        navController.navigate(Screen.Booking.createRoute(roomId = id, bookingId = 0))
                    }
                )
            }

            // JADWAL & KETERSEDIAAN USER
            composable(
                route = Screen.Schedule.route,
                arguments = listOf(
                    navArgument("roomId") {
                        type = NavType.IntType
                        defaultValue = 0
                    }
                )
            ) { backStackEntry ->
                val initialRoomId = backStackEntry.arguments?.getInt("roomId") ?: 0
                LaunchedEffect(initialRoomId) {
                    scheduleViewModel.loadInitial(
                        if (initialRoomId > 0) initialRoomId else null
                    )
                }

                ScheduleScreen(
                    uiState = scheduleViewModel.uiState,
                    initialRoomId = initialRoomId,
                    onBackClick = { navController.popBackStack() },
                    onRetryClick = {
                        scheduleViewModel.loadInitial(
                            if (initialRoomId > 0) initialRoomId else null
                        )
                    },
                    onCheckAvailability = { rId, tanggal ->
                        scheduleViewModel.checkAvailability(rId, tanggal)
                    }
                )
            }

            // PENGAJUAN / EDIT PEMINJAMAN USER
            composable(
                route = Screen.Booking.route,
                arguments = listOf(
                    navArgument("roomId") {
                        type = NavType.IntType
                        defaultValue = 0
                    },
                    navArgument("bookingId") {
                        type = NavType.IntType
                        defaultValue = 0
                    }
                )
            ) { backStackEntry ->
                val initialRoomId = backStackEntry.arguments?.getInt("roomId") ?: 0
                val bookingId = backStackEntry.arguments?.getInt("bookingId") ?: 0
                val editingBooking = if (bookingId > 0) {
                    bookingViewModel.uiState.myBookings.find { it.id == bookingId }
                } else {
                    null
                }

                LaunchedEffect(Unit) {
                    bookingViewModel.clearAvailability()
                    bookingViewModel.loadRooms()
                }

                BookingScreen(
                    uiState = bookingViewModel.uiState,
                    editingBooking = editingBooking,
                    initialRoomId = initialRoomId,
                    onBackClick = { navController.popBackStack() },
                    onRetryRoomsClick = { bookingViewModel.loadRooms() },
                    onCheckAvailability = { rId, tgl, start, end ->
                        bookingViewModel.checkAvailability(rId, tgl, start, end)
                    },
                    onSubmitBooking = { rId, tgl, start, end, tujuan ->
                        bookingViewModel.createBooking(rId, tgl, start, end, tujuan) {
                            Toast.makeText(
                                context,
                                "Pengajuan peminjaman berhasil dikirim",
                                Toast.LENGTH_SHORT
                            ).show()
                            navController.navigate(Screen.BookingHistory.route) {
                                popUpTo(Screen.Booking.route) { inclusive = true }
                            }
                        }
                    },
                    onUpdateBooking = { id, rId, tgl, start, end, tujuan ->
                        bookingViewModel.updateBooking(id, rId, tgl, start, end, tujuan) {
                            Toast.makeText(
                                context,
                                "Peminjaman berhasil diperbarui",
                                Toast.LENGTH_SHORT
                            ).show()
                            navController.popBackStack()
                        }
                    },
                    onMessageShown = { bookingViewModel.clearMessage() }
                )
            }

            // RIWAYAT PEMINJAMAN USER
            composable(route = Screen.BookingHistory.route) {
                LaunchedEffect(Unit) {
                    bookingViewModel.loadMyBookings()
                }

                BookingHistoryScreen(
                    uiState = bookingViewModel.uiState,
                    onBackClick = { navController.popBackStack() },
                    onRetryClick = { bookingViewModel.loadMyBookings() },
                    onEditClick = { booking ->
                        navController.navigate(
                            Screen.Booking.createRoute(
                                roomId = booking.roomId,
                                bookingId = booking.id
                            )
                        )
                    },
                    onCancelConfirm = { id ->
                        bookingViewModel.cancelBooking(id)
                    },
                    onMessageShown = { bookingViewModel.clearMessage() }
                )
            }

            // NOTIFIKASI USER
            composable(route = Screen.Notification.route) {
                LaunchedEffect(Unit) {
                    notificationViewModel.loadNotifications()
                }

                NotificationScreen(
                    uiState = notificationViewModel.uiState,
                    onBackClick = { navController.popBackStack() },
                    onRetryClick = { notificationViewModel.loadNotifications() },
                    onMarkAllReadClick = { notificationViewModel.markAllAsRead() },
                    onNotificationClick = { notif ->
                        if (!notif.isRead) {
                            notificationViewModel.markAsRead(notif.id)
                        }
                        if (notif.bookingId != null) {
                            navController.navigate(Screen.BookingHistory.route)
                        }
                    }
                )
            }

            // PROFIL & EDIT BIODATA USER
            composable(route = Screen.Profile.route) {
                LaunchedEffect(Unit) {
                    profileViewModel.loadProfile()
                }

                ProfileScreen(
                    uiState = profileViewModel.uiState,
                    onBackClick = { navController.popBackStack() },
                    onRetryClick = { profileViewModel.loadProfile() },
                    onUpdateName = { newName ->
                        profileViewModel.updateName(newName)
                    },
                    onChangePassword = { oldPass, newPass, confirmPass ->
                        profileViewModel.changePassword(oldPass, newPass, confirmPass) {
                            performLogout()
                        }
                    },
                    onLogoutClick = performLogout,
                    onMessageShown = { profileViewModel.clearMessages() }
                )
            }

            // ADMIN - KELOLA GEDUNG
            composable(route = Screen.AdminBuilding.route) {
                LaunchedEffect(Unit) {
                    buildingViewModel.loadBuildings()
                }
                AdminBuildingScreen(
                    uiState = buildingViewModel.uiState,
                    onBackClick = { navController.popBackStack() },
                    onRetryClick = { buildingViewModel.loadBuildings() },
                    onAddClick = { nama, deskripsi ->
                        buildingViewModel.createBuilding(nama, deskripsi)
                    },
                    onEditClick = { id, nama, deskripsi ->
                        buildingViewModel.updateBuilding(id, nama, deskripsi)
                    },
                    onDeleteClick = { id ->
                        buildingViewModel.deleteBuilding(id)
                    },
                    onMessageShown = { buildingViewModel.clearMessage() }
                )
            }

            // ADMIN - DATA RUANGAN
            composable(route = Screen.AdminRoom.route) {
                LaunchedEffect(Unit) {
                    adminRoomViewModel.loadRooms()
                    buildingViewModel.loadBuildings()
                }

                AdminRoomScreen(
                    uiState = adminRoomViewModel.uiState,
                    daftarGedung = buildingViewModel.uiState.daftarGedung,
                    onBackClick = { navController.popBackStack() },
                    onRetryClick = {
                        adminRoomViewModel.loadRooms()
                        buildingViewModel.loadBuildings()
                    },
                    onAddClick = { buildingId, nama, kapasitas, lokasi, deskripsi, status, facilityIds ->
                        adminRoomViewModel.createRoom(
                            buildingId = buildingId,
                            namaRuangan = nama,
                            kapasitasText = kapasitas,
                            lokasi = lokasi,
                            deskripsi = deskripsi,
                            status = status,
                            facilityIds = facilityIds
                        )
                    },
                    onEditClick = { id, buildingId, nama, kapasitas, lokasi, deskripsi, status, facilityIds ->
                        adminRoomViewModel.updateRoom(
                            id = id,
                            buildingId = buildingId,
                            namaRuangan = nama,
                            kapasitasText = kapasitas,
                            lokasi = lokasi,
                            deskripsi = deskripsi,
                            status = status,
                            facilityIds = facilityIds
                        )
                    },
                    onDeleteClick = { id -> adminRoomViewModel.deleteRoom(id) },
                    onMessageShown = { adminRoomViewModel.clearMessage() }
                )
            }

            // ADMIN - FASILITAS
            composable(route = Screen.AdminFacility.route) {
                LaunchedEffect(Unit) {
                    adminFacilityViewModel.loadFacilities()
                }

                AdminFacilityScreen(
                    uiState = adminFacilityViewModel.uiState,
                    onBackClick = { navController.popBackStack() },
                    onRetryClick = { adminFacilityViewModel.loadFacilities() },
                    onAddClick = { nama, deskripsi ->
                        adminFacilityViewModel.createFacility(nama, deskripsi)
                    },
                    onEditClick = { id, nama, deskripsi ->
                        adminFacilityViewModel.updateFacility(id, nama, deskripsi)
                    },
                    onDeleteClick = { id ->
                        adminFacilityViewModel.deleteFacility(id)
                    },
                    onMessageShown = { adminFacilityViewModel.clearMessage() }
                )
            }

            // ADMIN - JADWAL
            composable(route = Screen.AdminSchedule.route) {
                LaunchedEffect(Unit) {
                    scheduleViewModel.loadInitial()
                }

                AdminScheduleScreen(
                    uiState = scheduleViewModel.uiState,
                    onBackClick = { navController.popBackStack() },
                    onRetryClick = { scheduleViewModel.loadInitial() },
                    onAddClick = { roomId, namaKegiatan, tanggal, jamMulai, jamSelesai, keterangan ->
                        scheduleViewModel.createSchedule(
                            roomId, namaKegiatan, tanggal, jamMulai, jamSelesai, keterangan
                        )
                    },
                    onEditClick = { id, roomId, namaKegiatan, tanggal, jamMulai, jamSelesai, keterangan ->
                        scheduleViewModel.updateSchedule(
                            id, roomId, namaKegiatan, tanggal, jamMulai, jamSelesai, keterangan
                        )
                    },
                    onDeleteClick = { id ->
                        scheduleViewModel.deleteSchedule(id)
                    },
                    onMessageShown = { scheduleViewModel.clearMessage() }
                )
            }

            // ADMIN - PEMINJAMAN
            composable(route = Screen.AdminBooking.route) {
                LaunchedEffect(Unit) {
                    bookingViewModel.loadAllBookings()
                }

                AdminBookingScreen(
                    uiState = bookingViewModel.uiState,
                    onBackClick = { navController.popBackStack() },
                    onRetryClick = { bookingViewModel.loadAllBookings() },
                    onReviewBooking = { id, status, catatan ->
                        bookingViewModel.reviewBooking(id, status, catatan)
                    },
                    onMessageShown = { bookingViewModel.clearMessage() }
                )
            }

            // ADMIN - DATA PENGGUNA
            composable(route = Screen.AdminUsers.route) {
                LaunchedEffect(Unit) {
                    profileViewModel.loadAllUsers()
                }

                AdminUsersScreen(
                    uiState = profileViewModel.uiState,
                    onBackClick = { navController.popBackStack() },
                    onRetryClick = { profileViewModel.loadAllUsers() }
                )
            }
        }
    }
}
