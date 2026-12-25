package com.example.ruangku.navigation

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.ruangku.ui.auth.LoginScreen
import com.example.ruangku.ui.auth.RegisterScreen
import com.example.ruangku.viewmodel.AuthViewModel

@Composable
fun NavGraph(
    navController: NavHostController
) {

    // ViewModel untuk autentikasi
    val authViewModel: AuthViewModel = viewModel()

    // Context untuk menampilkan Toast
    val context = LocalContext.current

    // Status sesi login
    val sessionReady = authViewModel.sessionReady

    // Menampilkan pesan error dari ViewModel
    LaunchedEffect(authViewModel.errorMessage) {

        authViewModel.errorMessage?.let { message ->

            Toast.makeText(
                context,
                message,
                Toast.LENGTH_LONG
            ).show()

            authViewModel.clearMessage()
        }
    }

    // Menampilkan loading ketika proses autentikasi
    if (authViewModel.isLoading) {

        AlertDialog(
            onDismissRequest = { },

            confirmButton = { },

            title = {
                Text("Mohon Tunggu")
            },

            text = {
                CircularProgressIndicator()
            }
        )
    }

    // Menunggu proses pengecekan token
    if (sessionReady == null) {

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {

            CircularProgressIndicator()
        }

    } else {

        // Menentukan halaman awal berdasarkan token
        NavHost(
            navController = navController,

            startDestination = if (sessionReady) {
                Screen.Dashboard.route
            } else {
                Screen.Login.route
            }
        ) {

            // =========================
            // HALAMAN LOGIN
            // =========================

            composable(Screen.Login.route) {

                LoginScreen(

                    onLoginClick = { email, password ->

                        authViewModel.login(
                            email = email,
                            password = password
                        ) {

                            navController.navigate(
                                Screen.Dashboard.route
                            ) {

                                popUpTo(navController.graph.id) {
                                    inclusive = true
                                }

                                launchSingleTop = true
                            }
                        }
                    },

                    onRegisterClick = {

                        authViewModel.clearMessage()

                        navController.navigate(
                            Screen.Register.route
                        ) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            // =========================
            // HALAMAN REGISTER
            // =========================

            composable(Screen.Register.route) {

                RegisterScreen(

                    onRegisterClick = {
                            nama,
                            email,
                            password ->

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

                                navController.navigate(
                                    Screen.Login.route
                                ) {

                                    popUpTo(
                                        navController.graph.id
                                    ) {
                                        inclusive = true
                                    }

                                    launchSingleTop = true
                                }
                            }
                        }
                    },

                    onLoginClick = {

                        authViewModel.clearMessage()

                        if (!navController.popBackStack()) {

                            navController.navigate(
                                Screen.Login.route
                            ) {

                                popUpTo(
                                    navController.graph.id
                                ) {
                                    inclusive = true
                                }

                                launchSingleTop = true
                            }
                        }
                    }
                )
            }

            // =========================
            // HALAMAN DASHBOARD SEMENTARA
            // =========================

            composable(Screen.Dashboard.route) {

                Column(
                    modifier = Modifier.fillMaxSize(),

                    horizontalAlignment =
                        Alignment.CenterHorizontally,

                    verticalArrangement =
                        Arrangement.Center
                ) {

                    Text(
                        text = "Selamat Datang di RuangKu",

                        style =
                            MaterialTheme.typography
                                .headlineSmall
                    )

                    Button(
                        onClick = {

                            // Menghapus token terlebih dahulu
                            authViewModel.logout {

                                Toast.makeText(
                                    context,
                                    "Berhasil keluar",
                                    Toast.LENGTH_SHORT
                                ).show()

                                navController.navigate(
                                    Screen.Login.route
                                ) {

                                    popUpTo(
                                        navController.graph.id
                                    ) {
                                        inclusive = true
                                    }

                                    launchSingleTop = true
                                }
                            }
                        }
                    ) {

                        Text("Keluar")
                    }
                }
            }
        }
    }
}