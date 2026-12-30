package com.example.ruangku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ruangku.data.model.FacilityData
import com.example.ruangku.data.repository.FacilityRepository
import com.example.ruangku.utils.ValidationUtils
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

data class AdminFacilityUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val facilities: List<FacilityData> = emptyList(),
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class AdminFacilityViewModel(
    private val repository: FacilityRepository
) : ViewModel() {

    var uiState by mutableStateOf(AdminFacilityUiState())
        private set

    fun loadFacilities() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            try {
                val response = repository.getAllFacilities()
                val body = response.body()
                if (response.isSuccessful && body?.success == true) {
                    uiState = uiState.copy(
                        isLoading = false,
                        facilities = body.data.orEmpty()
                    )
                } else {
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = body?.message ?: "Gagal mengambil data fasilitas"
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

    fun createFacility(nama: String, deskripsi: String) {
        if (uiState.isSaving) return
        val cleanName = ValidationUtils.normalizeSpaces(nama)
        if (cleanName.isBlank()) {
            uiState = uiState.copy(errorMessage = "Nama fasilitas wajib diisi")
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isSaving = true, errorMessage = null, successMessage = null)
            try {
                val response = repository.createFacility(
                    cleanName,
                    deskripsi.trim().ifBlank { null }
                )
                val body = response.body()
                if (response.isSuccessful && body?.success == true) {
                    uiState = uiState.copy(
                        isSaving = false,
                        successMessage = body.message
                    )
                    loadFacilities()
                } else {
                    uiState = uiState.copy(
                        isSaving = false,
                        errorMessage = body?.message ?: ValidationUtils.parseServerError(
                            response.errorBody()?.string(),
                            "Gagal menambahkan fasilitas"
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

    fun updateFacility(id: Int, nama: String, deskripsi: String) {
        if (uiState.isSaving) return
        val cleanName = ValidationUtils.normalizeSpaces(nama)
        if (cleanName.isBlank()) {
            uiState = uiState.copy(errorMessage = "Nama fasilitas wajib diisi")
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isSaving = true, errorMessage = null, successMessage = null)
            try {
                val response = repository.updateFacility(
                    id,
                    cleanName,
                    deskripsi.trim().ifBlank { null }
                )
                val body = response.body()
                if (response.isSuccessful && body?.success == true) {
                    uiState = uiState.copy(
                        isSaving = false,
                        successMessage = body.message
                    )
                    loadFacilities()
                } else {
                    uiState = uiState.copy(
                        isSaving = false,
                        errorMessage = body?.message ?: ValidationUtils.parseServerError(
                            response.errorBody()?.string(),
                            "Gagal memperbarui fasilitas"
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

    fun deleteFacility(id: Int) {
        if (uiState.isSaving) return
        viewModelScope.launch {
            uiState = uiState.copy(isSaving = true, errorMessage = null, successMessage = null)
            try {
                val response = repository.deleteFacility(id)
                val body = response.body()
                if (response.isSuccessful && body?.success == true) {
                    uiState = uiState.copy(
                        isSaving = false,
                        successMessage = body.message
                    )
                    loadFacilities()
                } else {
                    uiState = uiState.copy(
                        isSaving = false,
                        errorMessage = body?.message ?: ValidationUtils.parseServerError(
                            response.errorBody()?.string(),
                            "Gagal menghapus fasilitas"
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

    fun clearMessage() {
        uiState = uiState.copy(errorMessage = null, successMessage = null)
    }

    companion object {
        fun provideFactory(repository: FacilityRepository): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return AdminFacilityViewModel(repository) as T
                }
            }
        }
    }
}
