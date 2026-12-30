package com.example.pijatin.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.pijatin.R
import com.example.pijatin.modeldata.DataLayanan
import com.example.pijatin.repositori.RepositoryLayanan

// Tambah layanan oleh Admin (REQ-12, REQ-13)
class EntryLayananViewModel(private val repositoryLayanan: RepositoryLayanan) : ViewModel() {

    var uiStateLayanan by mutableStateOf(UIStateLayanan())
        private set

    var statusSimpan: StatusSimpan by mutableStateOf(StatusSimpan.Idle)
        private set

    fun updateUiState(detailLayanan: DetailLayanan) {
        uiStateLayanan = detailLayanan.toUiStateLayanan()
        if (statusSimpan is StatusSimpan.Error) statusSimpan = StatusSimpan.Idle
    }

    // Menyimpan layanan baru ke API, mengembalikan true jika berhasil
    suspend fun saveLayanan(): Boolean {
        if (!uiStateLayanan.isEntryValid) return false
        statusSimpan = StatusSimpan.Loading
        statusSimpan = jalankanAksi { repositoryLayanan.postDataLayanan(uiStateLayanan.detailLayanan.toDataLayanan()) }
        return statusSimpan is StatusSimpan.Success
    }
}

// State form layanan, dipakai halaman tambah dan edit
data class UIStateLayanan(
    val detailLayanan: DetailLayanan = DetailLayanan(),
    val isEntryValid: Boolean = false,
    val galatNama: PesanValidasi? = null,
    val galatDeskripsi: PesanValidasi? = null,
    val galatDurasi: PesanValidasi? = null,
    val galatTarif: PesanValidasi? = null
)

// Isi form, durasi dan tarif berupa String karena berasal dari TextField
data class DetailLayanan(
    val id: Int = 0,
    val namaLayanan: String = "",
    val deskripsi: String = "",
    val durasiMenit: String = "",
    val tarif: String = ""
)

// Validasi sama dengan backend: nama huruf 3-100, deskripsi 10-500, durasi 1-90 menit, tarif 1-10.000.000
fun DetailLayanan.toUiStateLayanan(): UIStateLayanan {
    val salahNama = cekNama(namaLayanan, R.string.label_nama_layanan)
    val salahDeskripsi = cekTeks(deskripsi, R.string.label_deskripsi, BatasInput.DESKRIPSI_MIN, BatasInput.DESKRIPSI_MAKS)
    val salahDurasi = cekAngkaBulat(
        durasiMenit, R.string.label_durasi, BatasInput.DURASI_MIN, BatasInput.DURASI_MAKS, R.string.satuan_menit
    )
    val salahTarif = cekAngkaBulat(tarif, R.string.label_tarif, BatasInput.TARIF_MIN, BatasInput.TARIF_MAKS)

    return UIStateLayanan(
        detailLayanan = this,
        isEntryValid = salahNama == null && salahDeskripsi == null && salahDurasi == null && salahTarif == null,
        // Pesan hanya tampil setelah kolom diisi
        galatNama = if (namaLayanan.isBlank()) null else salahNama,
        galatDeskripsi = if (deskripsi.isBlank()) null else salahDeskripsi,
        galatDurasi = if (durasiMenit.isBlank()) null else salahDurasi,
        galatTarif = if (tarif.isBlank()) null else salahTarif
    )
}

// Konversi isi form menjadi data API
fun DetailLayanan.toDataLayanan(): DataLayanan = DataLayanan(
    id = id,
    namaLayanan = namaLayanan.rapikan(),
    deskripsi = deskripsi.rapikan(),
    durasiMenit = durasiMenit.toIntOrNull() ?: 0,
    tarif = tarif.toIntOrNull() ?: 0
)

// Konversi data API menjadi isi form
fun DataLayanan.toDetailLayanan(): DetailLayanan = DetailLayanan(
    id = id,
    namaLayanan = namaLayanan,
    deskripsi = deskripsi,
    durasiMenit = durasiMenit.toString(),
    tarif = tarif.toString()
)
