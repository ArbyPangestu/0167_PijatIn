package com.example.pijatin.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pijatin.R
import com.example.pijatin.modeldata.DataJadwal
import com.example.pijatin.modeldata.DataTerapis
import com.example.pijatin.modeldata.JadwalRequest
import com.example.pijatin.modeldata.JamSesi
import com.example.pijatin.modeldata.StatusTerapis
import com.example.pijatin.repositori.RepositoryJadwal
import com.example.pijatin.repositori.RepositoryTerapis
import kotlinx.coroutines.launch

// Tambah jadwal: pilih terapis aktif, tanggal, dan jam sesi (REQ-27, REQ-28)
class EntryJadwalViewModel(
    private val repositoryJadwal: RepositoryJadwal,
    private val repositoryTerapis: RepositoryTerapis
) : ViewModel() {

    var uiStateJadwal by mutableStateOf(UIStateJadwal())
        private set

    var statusSimpan: StatusSimpan by mutableStateOf(StatusSimpan.Idle)
        private set

    // Pilihan terapis hanya yang berstatus aktif (REQ-25)
    var daftarTerapis by mutableStateOf(listOf<DataTerapis>())
        private set

    init {
        viewModelScope.launch {
            daftarTerapis = ambilTerapisAktif(repositoryTerapis)
        }
    }

    fun updateUiState(detailJadwal: DetailJadwal) {
        uiStateJadwal = detailJadwal.toUiStateJadwal()
        if (statusSimpan is StatusSimpan.Error) statusSimpan = StatusSimpan.Idle
    }

    // Jadwal yang sudah lewat atau bentrok ditolak server dengan pesan penjelasan
    suspend fun saveJadwal(): Boolean {
        if (!uiStateJadwal.isEntryValid) return false
        statusSimpan = StatusSimpan.Loading
        statusSimpan = jalankanAksi { repositoryJadwal.postDataJadwal(uiStateJadwal.detailJadwal.toJadwalRequest()) }
        return statusSimpan is StatusSimpan.Success
    }
}

// Mengambil terapis aktif untuk pilihan form jadwal; gagal berarti daftar kosong
suspend fun ambilTerapisAktif(repositoryTerapis: RepositoryTerapis): List<DataTerapis> = try {
    repositoryTerapis.getDataTerapis(cari = "", gender = null, status = StatusTerapis.AKTIF)
} catch (e: Exception) {
    listOf()
}

// State form jadwal, dipakai halaman tambah dan edit
data class UIStateJadwal(
    val detailJadwal: DetailJadwal = DetailJadwal(),
    val isEntryValid: Boolean = false
)

// Isi form jadwal
data class DetailJadwal(
    val id: Int = 0,
    val therapistId: Int = 0,
    val tanggal: String = "",
    val jam: String = ""
)

// Terapis, tanggal, dan jam wajib dipilih; jam harus salah satu jam sesi
fun DetailJadwal.toUiStateJadwal(): UIStateJadwal = UIStateJadwal(
    detailJadwal = this,
    isEntryValid = therapistId > 0 &&
            cekPilihan(tanggal, R.string.label_tanggal) == null &&
            jam in JamSesi.pilihanJam
)

fun DetailJadwal.toJadwalRequest(): JadwalRequest = JadwalRequest(
    therapistId = therapistId,
    tanggal = tanggal,
    jam = jam
)

fun DataJadwal.toDetailJadwal(): DetailJadwal = DetailJadwal(
    id = id,
    therapistId = therapistId,
    tanggal = tanggal,
    jam = jam
)
