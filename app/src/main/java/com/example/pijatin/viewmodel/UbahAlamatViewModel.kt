package com.example.pijatin.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pijatin.repositori.RepositoryPesanan
import com.example.pijatin.uicontroller.route.DestinasiUbahAlamat
import kotlinx.coroutines.launch

// Ubah alamat dan tautan Google Maps pesanan menunggu (REQ-44)
class UbahAlamatViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryPesanan: RepositoryPesanan
) : ViewModel() {

    private val idPesanan: Int = checkNotNull(savedStateHandle[DestinasiUbahAlamat.itemIdArg])

    var uiStateDataDiri by mutableStateOf(UIStateDataDiri())
        private set

    var statusSimpan: StatusSimpan by mutableStateOf(StatusSimpan.Idle)
        private set

    // Mengisi form dengan alamat lama
    init {
        viewModelScope.launch {
            try {
                val pesanan = repositoryPesanan.getSatuPesanan(idPesanan)
                updateUiState(DetailDataDiri(alamat = pesanan.alamat, linkMaps = pesanan.linkMaps ?: ""))
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun updateUiState(detailDataDiri: DetailDataDiri) {
        uiStateDataDiri = detailDataDiri.toUiStateDataDiri(hanyaAlamat = true)
        if (statusSimpan is StatusSimpan.Error) statusSimpan = StatusSimpan.Idle
    }

    // Menyimpan perubahan, mengembalikan true jika berhasil
    suspend fun simpanAlamat(): Boolean {
        if (!uiStateDataDiri.isEntryValid) return false
        statusSimpan = StatusSimpan.Loading
        statusSimpan = jalankanAksi {
            repositoryPesanan.editAlamatPesanan(idPesanan, uiStateDataDiri.detailDataDiri.toAlamatRequest())
        }
        return statusSimpan is StatusSimpan.Success
    }
}
