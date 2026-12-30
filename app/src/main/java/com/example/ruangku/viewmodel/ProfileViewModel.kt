package com.example.ruangku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ruangku.data.model.UserData
import com.example.ruangku.data.repository.ProfileRepository
import com.example.ruangku.utils.RuangKuValidationConfig
import com.example.ruangku.utils.ValidationUtils
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

data class ProfileUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val profile: UserData? = null,
    val users: List<UserData> = emptyList(),
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class ProfileViewModel(
    private val repository: ProfileRepository
) : ViewModel() {

    var uiState by mutableStateOf(ProfileUiState())
        private set

    fun loadProfile() {
        viewModelScope.launch {
            uiState = uiState.copy(
                isLoading = true,
                errorMessage = null
            )
            try {
                val response = repository.getProfile()
                val body = response.body()
                if (response.isSuccessful && body?.success == true && body.data != null) {
                    uiState = uiState.copy(
                        isLoading = false,
                        profile = body.data,
                        errorMessage = null
                    )
                } else {
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = body?.message ?: ValidationUtils.parseServerError(
                            response.errorBody()?.string(),
                            "Gagal mengambil data profil"
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = "Tidak dapat terhubung ke server."
                )
            }
        }
    }

    fun updateName(rawName: String) {
        if (uiState.isSaving) return

        val nameError = ValidationUtils.validateName(rawName)
        if (nameError != null) {
            uiState = uiState.copy(errorMessage = nameError)
            return
        }

        val cleanName = ValidationUtils.normalizeSpaces(rawName)

        viewModelScope.launch {
            uiState = uiState.copy(
                isSaving = true,
                errorMessage = null,
                successMessage = null
            )
            try {
                val response = repository.updateName(cleanName)
                val body = response.body()
                if (response.isSuccessful && body?.success == true && body.data != null) {
                    uiState = uiState.copy(
                        isSaving = false,
                        profile = body.data,
                        successMessage = body.message
                    )
                } else {
                    uiState = uiState.copy(
                        isSaving = false,
                        errorMessage = body?.message ?: ValidationUtils.parseServerError(
                            response.errorBody()?.string(),
                            "Gagal memperbarui biodata"
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                uiState = uiState.copy(
                    isSaving = false,
                    errorMessage = "Tidak dapat terhubung ke server."
                )
            }
        }
    }

    fun changePassword(
        oldPassword: String,
        newPassword: String,
        confirmPassword: String,
        onPasswordChanged: () -> Unit
    ) {
        if (uiState.isSaving) return

        val validationError = when {
            oldPassword.isBlank() -> "Kata sandi lama wajib diisi"
            newPassword.length < RuangKuValidationConfig.MIN_PASSWORD_LENGTH ->
                "Kata sandi baru minimal ${RuangKuValidationConfig.MIN_PASSWORD_LENGTH} karakter"
            newPassword != confirmPassword -> "Konfirmasi kata sandi tidak sama"
            else -> null
        }

        if (validationError != null) {
            uiState = uiState.copy(errorMessage = validationError)
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(
                isSaving = true,
                errorMessage = null,
                successMessage = null
            )
            try {
                val response = repository.changePassword(oldPassword, newPassword)
                val body = response.body()
                if (response.isSuccessful && body?.success == true) {
                    uiState = uiState.copy(
                        isSaving = false,
                        successMessage = body.message
                    )
                    onPasswordChanged()
                } else {
                    uiState = uiState.copy(
                        isSaving = false,
                        errorMessage = body?.message ?: ValidationUtils.parseServerError(
                            response.errorBody()?.string(),
                            "Gagal mengubah kata sandi"
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                uiState = uiState.copy(
                    isSaving = false,
                    errorMessage = "Tidak dapat terhubung ke server."
                )
            }
        }
    }

    fun loadAllUsers() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            try {
                val response = repository.getAllUsers()
                val body = response.body()
                if (response.isSuccessful && body?.success == true) {
                    uiState = uiState.copy(
                        isLoading = false,
                        users = body.data.orEmpty(),
                        errorMessage = null
                    )
                } else {
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = body?.message ?: ValidationUtils.parseServerError(
                            response.errorBody()?.string(),
                            "Gagal mengambil data pengguna"
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = "Tidak dapat terhubung ke server."
                )
            }
        }
    }

    fun clearMessages() {
        uiState = uiState.copy(errorMessage = null, successMessage = null)
    }

    fun resetState() {
        uiState = ProfileUiState()
    }

    companion object {
        fun provideFactory(repository: ProfileRepository): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ProfileViewModel(repository) as T
                }
            }
        }
    }
}
