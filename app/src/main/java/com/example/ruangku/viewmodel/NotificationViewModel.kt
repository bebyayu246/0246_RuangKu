package com.example.ruangku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ruangku.data.model.NotificationData
import com.example.ruangku.data.repository.NotificationRepository
import com.example.ruangku.utils.ValidationUtils
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

data class NotificationUiState(
    val isLoading: Boolean = false,
    val isUpdating: Boolean = false,
    val notifications: List<NotificationData> = emptyList(),
    val errorMessage: String? = null
) {
    // Default false; hanya true jika terdapat minimal satu notifikasi belum dibaca
    val hasUnreadNotification: Boolean
        get() = notifications.any { !it.isRead }
}

class NotificationViewModel(
    private val repository: NotificationRepository
) : ViewModel() {

    var uiState by mutableStateOf(NotificationUiState())
        private set

    fun loadNotifications() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            try {
                val response = repository.getMyNotifications()
                val body = response.body()
                if (response.isSuccessful && body?.success == true) {
                    uiState = uiState.copy(
                        isLoading = false,
                        notifications = body.data.orEmpty(),
                        errorMessage = null
                    )
                } else {
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = body?.message ?: ValidationUtils.parseServerError(
                            response.errorBody()?.string(),
                            "Gagal mengambil notifikasi"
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

    fun markAsRead(id: Int) {
        viewModelScope.launch {
            try {
                val response = repository.markAsRead(id)
                if (response.isSuccessful && response.body()?.success == true) {
                    uiState = uiState.copy(
                        notifications = uiState.notifications.map { item ->
                            if (item.id == id) item.copy(isRead = true) else item
                        }
                    )
                }
            } catch (_: Exception) {
                // Abaikan error minor saat menandai dibaca
            }
        }
    }

    fun markAllAsRead() {
        if (uiState.isUpdating) return
        viewModelScope.launch {
            uiState = uiState.copy(isUpdating = true)
            try {
                val response = repository.markAllAsRead()
                if (response.isSuccessful && response.body()?.success == true) {
                    uiState = uiState.copy(
                        isUpdating = false,
                        notifications = uiState.notifications.map { it.copy(isRead = true) }
                    )
                } else {
                    uiState = uiState.copy(isUpdating = false)
                }
            } catch (_: Exception) {
                uiState = uiState.copy(isUpdating = false)
            }
        }
    }

    fun resetState() {
        uiState = NotificationUiState()
    }

    companion object {
        fun provideFactory(repository: NotificationRepository): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return NotificationViewModel(repository) as T
                }
            }
        }
    }
}
