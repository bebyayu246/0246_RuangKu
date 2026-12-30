
package com.example.ruangku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ruangku.data.model.BuildingData
import com.example.ruangku.data.model.BuildingRequest
import com.example.ruangku.data.repository.BuildingRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

data class BuildingUiState(
    val isLoading: Boolean = false,
    val daftarGedung: List<BuildingData> = emptyList(),
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val isSaving: Boolean = false
)

class BuildingViewModel(
    private val repository: BuildingRepository
) : ViewModel() {

    var uiState by mutableStateOf(BuildingUiState())
        private set

    init {
        loadBuildings()
    }

    // Mengambil semua gedung
    fun loadBuildings() {

        if (uiState.isLoading) return

        viewModelScope.launch {

            uiState = uiState.copy(
                isLoading = true,
                errorMessage = null
            )

            try {

                val buildings = repository.getAllBuildings()

                uiState = uiState.copy(
                    isLoading = false,
                    daftarGedung = buildings,
                    errorMessage = null
                )

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = e.message
                        ?: "Gagal mengambil data gedung"
                )
            }
        }
    }

    // Menambahkan gedung
    fun createBuilding(
        namaGedung: String,
        deskripsi: String
    ) {

        if (namaGedung.isBlank()) {
            uiState = uiState.copy(
                errorMessage = "Nama gedung wajib diisi"
            )
            return
        }

        if (uiState.isSaving) return

        viewModelScope.launch {

            uiState = uiState.copy(
                isSaving = true,
                errorMessage = null,
                successMessage = null
            )

            try {

                val message = repository.createBuilding(
                    BuildingRequest(
                        namaGedung = namaGedung.trim(),
                        deskripsi = deskripsi.trim().ifBlank { null },
                        lokasi = null
                    )
                )

                val buildings = repository.getAllBuildings()

                uiState = uiState.copy(
                    isSaving = false,
                    daftarGedung = buildings,
                    successMessage = message
                )

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                uiState = uiState.copy(
                    isSaving = false,
                    errorMessage = e.message
                        ?: "Gagal menambahkan gedung"
                )
            }
        }
    }

    // Mengubah gedung
    fun updateBuilding(
        id: Int,
        namaGedung: String,
        deskripsi: String
    ) {

        if (namaGedung.isBlank()) {
            uiState = uiState.copy(
                errorMessage = "Nama gedung wajib diisi"
            )
            return
        }

        if (uiState.isSaving) return

        viewModelScope.launch {

            uiState = uiState.copy(
                isSaving = true,
                errorMessage = null,
                successMessage = null
            )

            try {

                val message = repository.updateBuilding(
                    id = id,
                    request = BuildingRequest(
                        namaGedung = namaGedung.trim(),
                        deskripsi = deskripsi.trim().ifBlank { null },
                        lokasi = null
                    )
                )

                val buildings = repository.getAllBuildings()

                uiState = uiState.copy(
                    isSaving = false,
                    daftarGedung = buildings,
                    successMessage = message
                )

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                uiState = uiState.copy(
                    isSaving = false,
                    errorMessage = e.message
                        ?: "Gagal mengubah gedung"
                )
            }
        }
    }

    // Menghapus gedung
    fun deleteBuilding(id: Int) {

        if (uiState.isSaving) return

        viewModelScope.launch {

            uiState = uiState.copy(
                isSaving = true,
                errorMessage = null,
                successMessage = null
            )

            try {

                val message = repository.deleteBuilding(id)

                val buildings = repository.getAllBuildings()

                uiState = uiState.copy(
                    isSaving = false,
                    daftarGedung = buildings,
                    successMessage = message
                )

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                uiState = uiState.copy(
                    isSaving = false,
                    errorMessage = e.message
                        ?: "Gagal menghapus gedung"
                )
            }
        }
    }

    fun clearMessage() {
        uiState = uiState.copy(
            errorMessage = null,
            successMessage = null
        )
    }

    companion object {

        fun provideFactory(
            repository: BuildingRepository
        ): ViewModelProvider.Factory {

            return object : ViewModelProvider.Factory {

                override fun <T : ViewModel> create(
                    modelClass: Class<T>
                ): T {

                    if (
                        modelClass.isAssignableFrom(
                            BuildingViewModel::class.java
                        )
                    ) {

                        @Suppress("UNCHECKED_CAST")

                        return BuildingViewModel(
                            repository
                        ) as T
                    }

                    throw IllegalArgumentException(
                        "ViewModel tidak dikenal"
                    )
                }
            }
        }
    }
}
