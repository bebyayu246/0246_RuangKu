package com.example.ruangku.navigation

sealed class Screen(val route: String) {

    // =========================
    // Authentication
    // =========================

    data object Login : Screen("login")

    data object Register : Screen("register")

    // =========================
    // User
    // =========================

    data object Dashboard : Screen("dashboard")

    data object Building : Screen("building")

    data object Room : Screen("room")

    data object RoomDetail : Screen("room_detail/{roomId}") {

        fun createRoute(roomId: Int): String {
            return "room_detail/$roomId"
        }
    }

    data object Schedule : Screen("schedule")

    data object Booking : Screen("booking")

    data object BookingHistory : Screen("booking_history")

    data object Notification : Screen("notification")

    data object Profile : Screen("profile")

    // =========================
    // Admin
    // =========================

    data object AdminDashboard : Screen("admin_dashboard")

    data object AdminBuilding : Screen("admin_building")

    data object AdminFacility : Screen("admin_facility")

    data object AdminRoom : Screen("admin_room")

    data object AdminSchedule : Screen("admin_schedule")

    data object AdminBooking : Screen("admin_booking")
}