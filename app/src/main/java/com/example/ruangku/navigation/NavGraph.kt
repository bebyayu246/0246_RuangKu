package com.example.ruangku.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.ruangku.ui.auth.LoginScreen
import com.example.ruangku.ui.auth.RegisterScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ruangku.viewmodel.AuthViewModel

@Composable
fun NavGraph(
    navController: NavHostController
) {
    val authViewModel: AuthViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = Screen.Login.route
    ) {

        // HALAMAN LOGIN
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginClick = { email, password ->

                    authViewModel.login(
                        email = email,
                        password = password
                    ) {
                        navController.navigate(Screen.Dashboard.route) {
                            popUpTo(Screen.Login.route) {
                                inclusive = true
                            }
                        }
                    }
                },
                onRegisterClick = {
                    navController.navigate(Screen.Register.route)
                }
            )
        }

        // HALAMAN REGISTER
        composable(Screen.Register.route) {
            RegisterScreen(
                onRegisterClick = { nama, email, password ->

                    authViewModel.register(
                        nama = nama,
                        email = email,
                        password = password
                    ) {
                        navController.popBackStack()
                    }
                },
                onLoginClick = {
                    navController.popBackStack()
                }
            )
        }

        // HALAMAN DASHBOARD SEMENTARA
        composable(Screen.Dashboard.route) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Selamat Datang di RuangKu",
                    style = MaterialTheme.typography.headlineSmall
                )

                Button(
                    onClick = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.Dashboard.route) {
                                inclusive = true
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
