package com.example.pijatin.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pijatin.modeldata.DataTerapis
import com.example.pijatin.repositori.RepositoryJadwal
import com.example.pijatin.repositori.RepositoryTerapis
import com.example.pijatin.uicontroller.route.DestinasiEditJadwal
import kotlinx.coroutines.launch

// Ubah jadwal tersedia yang belum pernah dipesan; aturan dicek server (REQ-30)
class EditJadwalViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryJadwal: RepositoryJadwal,
    private val repositoryTerapis: RepositoryTerapis
) : ViewModel() {

    var uiStateJadwal by mutableStateOf(UIStateJadwal())
        private set

    var statusSimpan: StatusSimpan by mutableStateOf(StatusSimpan.Idle)
        private set

    var daftarTerapis by mutableStateOf(listOf<DataTerapis>())
        private set

    private val idJadwal: Int = checkNotNull(savedStateHandle[DestinasiEditJadwal.itemIdArg])

    // Mengisi form dengan data lama dan memuat pilihan terapis aktif
    init {
        viewModelScope.launch {
            daftarTerapis = ambilTerapisAktif(repositoryTerapis)
            try {
                updateUiState(repositoryJadwal.getSatuJadwal(idJadwal).toDetailJadwal())
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun updateUiState(detailJadwal: DetailJadwal) {
        uiStateJadwal = detailJadwal.toUiStateJadwal()
        if (statusSimpan is StatusSimpan.Error) statusSimpan = StatusSimpan.Idle
    }

    suspend fun editSatuJadwal(): Boolean {
        if (!uiStateJadwal.isEntryValid) return false
        statusSimpan = StatusSimpan.Loading
        statusSimpan = jalankanAksi {
            repositoryJadwal.editSatuJadwal(idJadwal, uiStateJadwal.detailJadwal.toJadwalRequest())
        }
        return statusSimpan is StatusSimpan.Success
    }
}
