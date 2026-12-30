package com.example.pijatin.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pijatin.repositori.RepositoryTerapis
import com.example.pijatin.uicontroller.route.DestinasiEditTerapis
import kotlinx.coroutines.launch

// Ubah nama, gender, dan status terapis (REQ-22)
class EditTerapisViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryTerapis: RepositoryTerapis
) : ViewModel() {

    var uiStateTerapis by mutableStateOf(UIStateTerapis())
        private set

    var statusSimpan: StatusSimpan by mutableStateOf(StatusSimpan.Idle)
        private set

    private val idTerapis: Int = checkNotNull(savedStateHandle[DestinasiEditTerapis.itemIdArg])

    // Mengisi form dengan data lama
    init {
        viewModelScope.launch {
            try {
                updateUiState(repositoryTerapis.getSatuTerapis(idTerapis).toDetailTerapis())
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun updateUiState(detailTerapis: DetailTerapis) {
        uiStateTerapis = detailTerapis.toUiStateTerapis()
        if (statusSimpan is StatusSimpan.Error) statusSimpan = StatusSimpan.Idle
    }

    suspend fun editSatuTerapis(): Boolean {
        if (!uiStateTerapis.isEntryValid) return false
        statusSimpan = StatusSimpan.Loading
        statusSimpan = jalankanAksi {
            repositoryTerapis.editSatuTerapis(idTerapis, uiStateTerapis.detailTerapis.toDataTerapis())
        }
        return statusSimpan is StatusSimpan.Success
    }
}
