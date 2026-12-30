package com.example.pijatin.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.pijatin.R
import com.example.pijatin.modeldata.DataTerapis
import com.example.pijatin.modeldata.StatusTerapis
import com.example.pijatin.repositori.RepositoryTerapis

// Tambah terapis: nama dan gender, status awal aktif (REQ-19, REQ-20)
class EntryTerapisViewModel(private val repositoryTerapis: RepositoryTerapis) : ViewModel() {

    var uiStateTerapis by mutableStateOf(UIStateTerapis())
        private set

    var statusSimpan: StatusSimpan by mutableStateOf(StatusSimpan.Idle)
        private set

    fun updateUiState(detailTerapis: DetailTerapis) {
        uiStateTerapis = detailTerapis.toUiStateTerapis()
        if (statusSimpan is StatusSimpan.Error) statusSimpan = StatusSimpan.Idle
    }

    suspend fun saveTerapis(): Boolean {
        if (!uiStateTerapis.isEntryValid) return false
        statusSimpan = StatusSimpan.Loading
        statusSimpan = jalankanAksi { repositoryTerapis.postDataTerapis(uiStateTerapis.detailTerapis.toDataTerapis()) }
        return statusSimpan is StatusSimpan.Success
    }
}

// State form terapis, dipakai halaman tambah dan edit
data class UIStateTerapis(
    val detailTerapis: DetailTerapis = DetailTerapis(),
    val isEntryValid: Boolean = false,
    val galatNama: PesanValidasi? = null
)

// Isi form terapis
data class DetailTerapis(
    val id: Int = 0,
    val nama: String = "",
    val gender: String = "",
    val status: String = StatusTerapis.AKTIF
)

// Nama hanya huruf 3-100, gender dan status wajib dipilih
fun DetailTerapis.toUiStateTerapis(): UIStateTerapis {
    val salahNama = cekNama(nama, R.string.label_nama_terapis)
    val valid = salahNama == null &&
            cekPilihan(gender, R.string.label_gender) == null &&
            cekPilihan(status, R.string.label_status) == null
    return UIStateTerapis(
        detailTerapis = this,
        isEntryValid = valid,
        galatNama = if (nama.isBlank()) null else salahNama
    )
}

fun DetailTerapis.toDataTerapis(): DataTerapis = DataTerapis(
    id = id,
    nama = nama.rapikan(),
    gender = gender,
    status = status
)

fun DataTerapis.toDetailTerapis(): DetailTerapis = DetailTerapis(
    id = id,
    nama = nama,
    gender = gender,
    status = status
)
