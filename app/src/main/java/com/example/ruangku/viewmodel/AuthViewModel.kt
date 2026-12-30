package com.example.ruangku.viewmodel

import android.app.Application
import android.util.Base64
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ruangku.data.local.TokenManager
import com.example.ruangku.data.model.LoginData
import com.example.ruangku.data.repository.AuthRepository
import com.example.ruangku.utils.RuangKuValidationConfig
import com.example.ruangku.utils.ValidationUtils
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.util.Locale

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

    var currentRole by mutableStateOf<String?>(null)
        private set

    init {
        checkSession()
    }

    private fun checkSession() {
        viewModelScope.launch {
            try {
                val token = repository.getToken()
                if (!token.isNullOrBlank() && isTokenValid(token)) {
                    val role = getRoleFromToken(token)
                    if (role == "admin" || role == "user") {
                        currentRole = role
                        sessionReady = true
                        return@launch
                    }
                }

                // Coba perbarui sesi menggunakan refresh token jika tersedia
                val refreshToken = repository.getRefreshToken()
                if (!refreshToken.isNullOrBlank()) {
                    try {
                        val response = repository.refreshToken(refreshToken)
                        val body = response.body()
                        if (response.isSuccessful && body?.success == true && body.data != null) {
                            val role = body.data.user.role.lowercase(Locale.ROOT)
                            if (role == "admin" || role == "user") {
                                repository.saveTokens(body.data.token, body.data.refreshToken)
                                currentRole = role
                                sessionReady = true
                                return@launch
                            }
                        }
                    } catch (_: Exception) {
                        // Refresh gagal, lanjutkan ke state belum login
                    }
                }

                repository.clearToken()
                currentRole = null
                sessionReady = false
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("RUANGKU_AUTH", "Gagal memeriksa session", e)
                currentRole = null
                sessionReady = false
            }
        }
    }

    private fun getRoleFromToken(token: String): String? {
        return try {
            val parts = token.split(".")
            if (parts.size != 3) return null
            val payloadBytes = Base64.decode(
                parts[1],
                Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP
            )
            val jsonObject = JSONObject(String(payloadBytes, Charsets.UTF_8))
            jsonObject.optString("role")
                .takeIf { it.isNotBlank() }
                ?.lowercase(Locale.ROOT)
        } catch (_: Exception) {
            null
        }
    }

    private fun isTokenValid(token: String): Boolean {
        return try {
            val parts = token.split(".")
            if (parts.size != 3) return false
            val payloadBytes = Base64.decode(
                parts[1],
                Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP
            )
            val jsonObject = JSONObject(String(payloadBytes, Charsets.UTF_8))
            val expiredTime = jsonObject.optLong("exp", 0)
            val currentTime = System.currentTimeMillis() / 1000
            expiredTime > currentTime
        } catch (_: Exception) {
            false
        }
    }

    fun login(
        email: String,
        password: String,
        onSuccess: (LoginData) -> Unit
    ) {
        if (isLoading) return
        clearMessage()

        val cleanEmail = email.trim().lowercase(Locale.ROOT)
        val emailError = ValidationUtils.validateEmailFormat(cleanEmail)
        if (emailError != null) {
            errorMessage = emailError
            return
        }

        if (password.isBlank()) {
            errorMessage = "Kata sandi wajib diisi"
            return
        }

        viewModelScope.launch {
            isLoading = true
            try {
                val response = repository.login(
                    email = cleanEmail,
                    password = password
                )

                if (response.isSuccessful) {
                    val body = response.body()
                    if (body?.success == true && body.data != null) {
                        val loginData = body.data
                        val role = loginData.user.role.lowercase(Locale.ROOT)

                        if (role != "admin" && role != "user") {
                            errorMessage = "Role akun tidak dikenali"
                            return@launch
                        }

                        repository.saveTokens(
                            accessToken = loginData.token,
                            refreshToken = loginData.refreshToken
                        )
                        currentRole = role
                        sessionReady = true
                        successMessage = body.message
                        onSuccess(loginData)
                    } else {
                        errorMessage = body?.message ?: "Login gagal"
                    }
                } else {
                    val fallback = when (response.code()) {
                        400 -> "Data login tidak valid"
                        401 -> "Email atau kata sandi salah"
                        403 -> "Email wajib menggunakan domain ${RuangKuValidationConfig.REQUIRED_EMAIL_DOMAIN}"
                        404 -> "Akun tidak ditemukan"
                        500 -> "Terjadi kesalahan pada server"
                        else -> "Login gagal"
                    }
                    errorMessage = ValidationUtils.parseServerError(
                        response.errorBody()?.string(),
                        fallback
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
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
        if (isLoading) return
        clearMessage()

        val nameError = ValidationUtils.validateName(nama)
        if (nameError != null) {
            errorMessage = nameError
            return
        }

        val cleanEmail = email.trim().lowercase(Locale.ROOT)
        val emailError = ValidationUtils.validateUmyEmail(cleanEmail)
        if (emailError != null) {
            errorMessage = emailError
            return
        }

        if (password.length < RuangKuValidationConfig.MIN_PASSWORD_LENGTH) {
            errorMessage =
                "Kata sandi minimal ${RuangKuValidationConfig.MIN_PASSWORD_LENGTH} karakter"
            return
        }

        val cleanName = ValidationUtils.normalizeSpaces(nama)

        viewModelScope.launch {
            isLoading = true
            try {
                val response = repository.register(
                    nama = cleanName,
                    email = cleanEmail,
                    password = password
                )

                if (response.isSuccessful) {
                    val body = response.body()
                    if (body?.success == true) {
                        successMessage = body.message
                        onSuccess()
                    } else {
                        errorMessage = body?.message ?: "Registrasi gagal"
                    }
                } else {
                    val fallback = when (response.code()) {
                        400 -> "Data registrasi tidak valid"
                        409 -> "Email sudah terdaftar"
                        500 -> "Terjadi kesalahan pada server"
                        else -> "Registrasi gagal"
                    }
                    errorMessage = ValidationUtils.parseServerError(
                        response.errorBody()?.string(),
                        fallback
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                errorMessage = "Tidak dapat terhubung ke server"
            } finally {
                isLoading = false
            }
        }
    }

    fun logout(
        onBeforeClearToken: (suspend (String) -> Unit)? = null,
        onSuccess: () -> Unit
    ) {
        if (isLoading) return
        viewModelScope.launch {
            isLoading = true
            try {
                val accessToken = repository.getToken()
                if (!accessToken.isNullOrBlank() && onBeforeClearToken != null) {
                    try {
                        onBeforeClearToken("Bearer $accessToken")
                    } catch (_: Exception) {
                        // Tetap lanjutkan logout
                    }
                }

                val refreshToken = repository.getRefreshToken()
                repository.logoutApi(refreshToken)
                repository.clearToken()

                currentRole = null
                sessionReady = false
                clearMessage()
                onSuccess()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                errorMessage = "Gagal keluar dari akun"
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
