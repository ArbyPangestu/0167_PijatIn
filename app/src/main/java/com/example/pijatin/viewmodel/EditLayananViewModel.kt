package com.example.pijatin.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pijatin.repositori.RepositoryLayanan
import com.example.pijatin.uicontroller.route.DestinasiEditLayanan
import kotlinx.coroutines.launch

// Ubah layanan oleh Admin; tarif ditolak server jika masih ada pesanan aktif (REQ-15)
class EditLayananViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryLayanan: RepositoryLayanan
) : ViewModel() {

    var uiStateLayanan by mutableStateOf(UIStateLayanan())
        private set

    var statusSimpan: StatusSimpan by mutableStateOf(StatusSimpan.Idle)
        private set

    // Id layanan yang dikirim lewat route
    private val idLayanan: Int = checkNotNull(savedStateHandle[DestinasiEditLayanan.itemIdArg])

    // Mengisi form dengan data lama
    init {
        viewModelScope.launch {
            try {
                updateUiState(repositoryLayanan.getSatuLayanan(idLayanan).toDetailLayanan())
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun updateUiState(detailLayanan: DetailLayanan) {
        uiStateLayanan = detailLayanan.toUiStateLayanan()
        if (statusSimpan is StatusSimpan.Error) statusSimpan = StatusSimpan.Idle
    }

    // Menyimpan perubahan ke API, mengembalikan true jika berhasil
    suspend fun editSatuLayanan(): Boolean {
        if (!uiStateLayanan.isEntryValid) return false
        statusSimpan = StatusSimpan.Loading
        statusSimpan = jalankanAksi {
            repositoryLayanan.editSatuLayanan(idLayanan, uiStateLayanan.detailLayanan.toDataLayanan())
        }
        return statusSimpan is StatusSimpan.Success
    }
}
