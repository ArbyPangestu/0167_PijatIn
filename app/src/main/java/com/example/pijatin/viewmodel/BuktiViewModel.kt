package com.example.pijatin.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pijatin.modeldata.DataBukti
import com.example.pijatin.repositori.RepositoryBukti
import com.example.pijatin.uicontroller.route.DestinasiIsiBukti
import kotlinx.coroutines.launch

// Status daftar berkas bukti
sealed interface StatusUiBukti {
    data class Success(val bukti: List<DataBukti> = listOf()) : StatusUiBukti
    object Error : StatusUiBukti
    object Loading : StatusUiBukti
}

// Bukti Tersimpan: membaca penyimpanan lokal tanpa REST API (REQ-64)
class BuktiViewModel(private val repositoryBukti: RepositoryBukti) : ViewModel() {

    var listBukti: StatusUiBukti by mutableStateOf(StatusUiBukti.Loading)
        private set

    init {
        loadBukti()
    }

    fun loadBukti() {
        viewModelScope.launch {
            listBukti = StatusUiBukti.Loading
            listBukti = try {
                StatusUiBukti.Success(repositoryBukti.getDaftarBukti())
            } catch (e: Exception) {
                // Gagal membaca tidak menghentikan aplikasi (REQ-66)
                StatusUiBukti.Error
            }
        }
    }
}

// Status isi satu berkas bukti
sealed interface StatusUiIsiBukti {
    data class Success(val isi: String) : StatusUiIsiBukti
    object Error : StatusUiIsiBukti
    object Loading : StatusUiIsiBukti
}

// Menampilkan isi berkas bukti yang dipilih (REQ-65)
class IsiBuktiViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryBukti: RepositoryBukti
) : ViewModel() {

    // Nama berkas yang dikirim lewat route
    val namaBerkas: String = checkNotNull(savedStateHandle[DestinasiIsiBukti.itemNamaArg])

    var statusIsi: StatusUiIsiBukti by mutableStateOf(StatusUiIsiBukti.Loading)
        private set

    init {
        bacaBukti()
    }

    fun bacaBukti() {
        viewModelScope.launch {
            statusIsi = StatusUiIsiBukti.Loading
            statusIsi = try {
                StatusUiIsiBukti.Success(repositoryBukti.bacaBukti(namaBerkas))
            } catch (e: Exception) {
                StatusUiIsiBukti.Error
            }
        }
    }
}
