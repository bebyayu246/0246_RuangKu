package com.example.ruangku.viewmodel

import android.app.Application
import android.util.Base64
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ruangku.data.model.LoginData
import com.example.ruangku.data.repository.AuthRepository
import com.example.ruangku.data.local.TokenManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import org.json.JSONObject

class AuthViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val tokenManager = TokenManager(application)

    private val repository = AuthRepository(tokenManager)

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var successMessage by mutableStateOf<String?>(null)
        private set

    var sessionReady by mutableStateOf<Boolean?>(null)
        private set

    init {
        checkSession()
    }

    private fun checkSession() {
        viewModelScope.launch {
            try {
                val token = repository.getToken()

                val tokenValid = !token.isNullOrBlank() &&
                        isTokenValid(token)

                Log.d(
                    "RUANGKU_AUTH",
                    "Token tersedia: ${!token.isNullOrBlank()}"
                )

                Log.d(
                    "RUANGKU_AUTH",
                    "Token masih valid: $tokenValid"
                )

                sessionReady = tokenValid

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                Log.e(
                    "RUANGKU_AUTH",
                    "Gagal memeriksa session",
                    e
                )

                sessionReady = false
            }
        }
    }

    private fun isTokenValid(token: String): Boolean {
        return try {
            val parts = token.split(".")

            if (parts.size != 3) {
                return false
            }

            val payloadBytes = Base64.decode(
                parts[1],
                Base64.URL_SAFE or
                        Base64.NO_PADDING or
                        Base64.NO_WRAP
            )

            val payload = String(payloadBytes, Charsets.UTF_8)

            val jsonObject = JSONObject(payload)

            val expiredTime = jsonObject.optLong("exp", 0)

            val currentTime = System.currentTimeMillis() / 1000

            expiredTime > currentTime

        } catch (e: Exception) {
            Log.e(
                "RUANGKU_AUTH",
                "Gagal membaca masa berlaku token",
                e
            )

            false
        }
    }

    fun login(
        email: String,
        password: String,
        onSuccess: (LoginData) -> Unit
    ) {
        clearMessage()

        if (email.isBlank() || password.isBlank()) {
            errorMessage = "Email dan kata sandi wajib diisi"
            return
        }

        viewModelScope.launch {
            isLoading = true

            try {
                val response = repository.login(
                    email = email,
                    password = password
                )

                if (response.isSuccessful) {
                    val body = response.body()

                    if (body?.success == true && body.data != null) {

                        val loginData = body.data

                        // Menyimpan token sebelum masuk Dashboard
                        repository.saveToken(loginData.token)

                        // Mengecek apakah token berhasil disimpan
                        Log.d(
                            "RUANGKU_AUTH",
                            "Token berhasil disimpan"
                        )

                        successMessage = body.message

                        onSuccess(loginData)

                    } else {
                        errorMessage =
                            body?.message ?: "Login gagal"
                    }

                } else {
                    errorMessage = when (response.code()) {
                        400 -> "Data login tidak valid"
                        401 -> "Email atau kata sandi salah"
                        404 -> "Akun tidak ditemukan"
                        500 -> "Terjadi kesalahan pada server"
                        else -> "Login gagal"
                    }
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                Log.e(
                    "RUANGKU_AUTH",
                    "Terjadi kesalahan login",
                    e
                )

                errorMessage = e.message
                    ?: "Terjadi kesalahan saat login"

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
        clearMessage()

        if (
            nama.isBlank() ||
            email.isBlank() ||
            password.isBlank()
        ) {
            errorMessage = "Semua data wajib diisi"
            return
        }

        if (password.length < 8) {
            errorMessage =
                "Kata sandi minimal 8 karakter"
            return
        }

        viewModelScope.launch {
            isLoading = true

            try {
                val response = repository.register(
                    nama = nama,
                    email = email,
                    password = password
                )

                if (response.isSuccessful) {
                    val body = response.body()

                    if (body?.success == true) {

                        successMessage = body.message

                        onSuccess()

                    } else {
                        errorMessage =
                            body?.message ?: "Registrasi gagal"
                    }

                } else {
                    errorMessage = when (response.code()) {
                        400 -> "Data registrasi tidak valid"
                        409 -> "Email sudah terdaftar"
                        500 -> "Terjadi kesalahan pada server"
                        else -> "Registrasi gagal"
                    }
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                Log.e(
                    "RUANGKU_AUTH",
                    "Terjadi kesalahan registrasi",
                    e
                )

                errorMessage = e.message
                    ?: "Terjadi kesalahan saat registrasi"

            } finally {
                isLoading = false
            }
        }
    }

    fun logout(
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            isLoading = true

            try {
                repository.clearToken()

                Log.d(
                    "RUANGKU_AUTH",
                    "Token berhasil dihapus"
                )

                clearMessage()

                onSuccess()

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                Log.e(
                    "RUANGKU_AUTH",
                    "Gagal logout",
                    e
                )

                errorMessage = e.message
                    ?: "Gagal logout"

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