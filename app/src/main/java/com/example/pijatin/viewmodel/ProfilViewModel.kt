package com.example.pijatin.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pijatin.repositori.RepositoryPengguna
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

// Status pemuatan profil
sealed interface StatusUiProfil {
    data class Success(val email: String) : StatusUiProfil
    object Error : StatusUiProfil
    object Loading : StatusUiProfil
}

// Profil Pelanggan: lihat dan ubah data diri, email dan peran tidak dapat diubah (REQ-59)
class ProfilViewModel(private val repositoryPengguna: RepositoryPengguna) : ViewModel() {

    var statusProfil: StatusUiProfil by mutableStateOf(StatusUiProfil.Loading)
        private set

    var uiStateDataDiri by mutableStateOf(UIStateDataDiri())
        private set

    var statusSimpan: StatusSimpan by mutableStateOf(StatusSimpan.Idle)
        private set

    init {
        loadProfil()
    }

    // Mengambil profil dari API lalu mengisi form
    fun loadProfil() {
        viewModelScope.launch {
            statusProfil = StatusUiProfil.Loading
            statusProfil = try {
                val profil = repositoryPengguna.getProfil()
                updateUiState(profil.toDetailDataDiri())
                StatusUiProfil.Success(email = profil.email)
            } catch (e: IOException) {
                StatusUiProfil.Error
            } catch (e: HttpException) {
                StatusUiProfil.Error
            } catch (e: Exception) {
                StatusUiProfil.Error
            }
        }
    }

    fun updateUiState(detailDataDiri: DetailDataDiri) {
        uiStateDataDiri = detailDataDiri.toUiStateDataDiri(wajibLengkap = true)
        // Pesan berhasil atau gagal sebelumnya dihapus saat isian diubah
        if (statusSimpan !is StatusSimpan.Loading) statusSimpan = StatusSimpan.Idle
    }

    suspend fun simpanProfil() {
        if (!uiStateDataDiri.isEntryValid) return
        statusSimpan = StatusSimpan.Loading
        statusSimpan = jalankanAksi {
            repositoryPengguna.editProfil(uiStateDataDiri.detailDataDiri.toDataDiriRequest())
        }
    }
}
