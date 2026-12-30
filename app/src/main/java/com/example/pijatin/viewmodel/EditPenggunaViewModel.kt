package com.example.pijatin.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pijatin.repositori.RepositoryPengguna
import com.example.pijatin.uicontroller.route.DestinasiEditPengguna
import kotlinx.coroutines.launch

// Ubah nama, nomor WhatsApp, alamat, dan tautan Google Maps akun (REQ-56)
class EditPenggunaViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryPengguna: RepositoryPengguna
) : ViewModel() {

    private val idPengguna: Int = checkNotNull(savedStateHandle[DestinasiEditPengguna.itemIdArg])

    var uiStateDataDiri by mutableStateOf(UIStateDataDiri())
        private set

    var statusSimpan: StatusSimpan by mutableStateOf(StatusSimpan.Idle)
        private set

    // Mengisi form dengan data lama
    init {
        viewModelScope.launch {
            try {
                updateUiState(repositoryPengguna.getSatuPengguna(idPengguna).toDetailDataDiri())
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Nama wajib, data lain diperiksa jika diisi (sama dengan backend)
    fun updateUiState(detailDataDiri: DetailDataDiri) {
        uiStateDataDiri = detailDataDiri.toUiStateDataDiri(wajibLengkap = false)
        if (statusSimpan is StatusSimpan.Error) statusSimpan = StatusSimpan.Idle
    }

    suspend fun editSatuPengguna(): Boolean {
        if (!uiStateDataDiri.isEntryValid) return false
        statusSimpan = StatusSimpan.Loading
        statusSimpan = jalankanAksi {
            repositoryPengguna.editSatuPengguna(idPengguna, uiStateDataDiri.detailDataDiri.toDataDiriRequest())
        }
        return statusSimpan is StatusSimpan.Success
    }
}
