package com.example.ruangku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ruangku.data.model.LoginData
import com.example.ruangku.data.repository.AuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {

    private val repository = AuthRepository()

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var successMessage by mutableStateOf<String?>(null)
        private set

    fun login(
        email: String,
        password: String,
        onSuccess: (LoginData) -> Unit
    ) {
        if (email.isBlank() || password.isBlank()) {
            errorMessage = "Email dan kata sandi wajib diisi"
            return
        }

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            successMessage = null

            try {
                val response = repository.login(
                    email = email,
                    password = password
                )

                val body = response.body()
                val loginData = body?.data

                if (
                    response.isSuccessful &&
                    body?.success == true &&
                    loginData != null
                ) {
                    successMessage = body.message
                    onSuccess(loginData)
                } else {
                    errorMessage = when (response.code()) {
                        400 -> "Data tidak valid"
                        401 -> "Email atau kata sandi salah"
                        else -> "Login gagal. Periksa backend."
                    }
                }

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                errorMessage = "Tidak dapat terhubung ke server"
            } finally {
                isLoading = false
            }
        }
    }

    fun register(
        nama: String,
        email: String,
        password: String,
        onSuccess: () -> Unit
    ) {
        if (
            nama.isBlank() ||
            email.isBlank() ||
            password.isBlank()
        ) {
            errorMessage = "Semua data wajib diisi"
            return
        }

        if (password.length < 8) {
            errorMessage = "Kata sandi minimal 8 karakter"
            return
        }

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            successMessage = null

            try {
                val response = repository.register(
                    nama = nama,
                    email = email,
                    password = password
                )

                val body = response.body()

                if (
                    response.isSuccessful &&
                    body?.success == true
                ) {
                    successMessage = body.message
                    onSuccess()
                } else {
                    errorMessage = when (response.code()) {
                        400 -> "Data tidak valid"
                        409 -> "Email sudah terdaftar"
                        else -> "Registrasi gagal"
                    }
                }

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                errorMessage = "Tidak dapat terhubung ke server"
            } finally {
                isLoading = false
            }
        }
    }

    fun clearMessage() {
        errorMessage = null
        successMessage = null
    }
}

