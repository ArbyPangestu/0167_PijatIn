package com.example.pijatin.viewmodel

import com.example.pijatin.modeldata.AlamatRequest
import com.example.pijatin.modeldata.DataDiriRequest
import com.example.pijatin.modeldata.DataPengguna

// State form data diri, dipakai Form Pemesanan, Profil, Ubah Alamat, dan Ubah Pengguna (Admin)
data class UIStateDataDiri(
    val detailDataDiri: DetailDataDiri = DetailDataDiri(),
    val isEntryValid: Boolean = false,
    val galatNama: PesanValidasi? = null,
    val galatWhatsapp: PesanValidasi? = null,
    val galatAlamat: PesanValidasi? = null,
    val galatLinkMaps: PesanValidasi? = null
)

// Isi form data diri
data class DetailDataDiri(
    val nama: String = "",
    val noWhatsapp: String = "",
    val alamat: String = "",
    val linkMaps: String = ""
)

// Aturan data diri:
// wajibLengkap = true  -> nama, nomor WhatsApp, dan alamat wajib (Pemesanan dan Profil, REQ-39, REQ-59)
// wajibLengkap = false -> hanya nama wajib, isian lain dicek jika diisi (Ubah Pengguna oleh Admin)
// hanyaAlamat  = true  -> hanya alamat dan tautan Google Maps (Ubah Alamat Pesanan, REQ-44)
fun DetailDataDiri.toUiStateDataDiri(wajibLengkap: Boolean = true, hanyaAlamat: Boolean = false): UIStateDataDiri {
    val salahNama = if (hanyaAlamat) null else cekNama(nama)
    val salahWhatsapp = when {
        hanyaAlamat -> null
        wajibLengkap -> cekWhatsapp(noWhatsapp)
        else -> galatJikaDiisi(noWhatsapp, ::cekWhatsapp)
    }
    val salahAlamat = if (wajibLengkap || hanyaAlamat) cekAlamat(alamat) else galatJikaDiisi(alamat, ::cekAlamat)
    val salahLinkMaps = cekLinkMaps(linkMaps)

    return UIStateDataDiri(
        detailDataDiri = this,
        isEntryValid = salahNama == null && salahWhatsapp == null && salahAlamat == null && salahLinkMaps == null,
        // Pesan hanya tampil setelah kolom diisi, kolom kosong cukup menonaktifkan tombol
        galatNama = if (nama.isBlank()) null else salahNama,
        galatWhatsapp = if (noWhatsapp.isBlank()) null else salahWhatsapp,
        galatAlamat = if (alamat.isBlank()) null else salahAlamat,
        galatLinkMaps = salahLinkMaps
    )
}

// Konversi isi form menjadi data API, isian opsional yang kosong dikirim null
fun DetailDataDiri.toDataDiriRequest(): DataDiriRequest = DataDiriRequest(
    nama = nama.rapikan(),
    noWhatsapp = noWhatsapp.trim().ifBlank { null },
    alamat = alamat.rapikan().ifBlank { null },
    linkMaps = linkMaps.trim().ifBlank { null }
)

fun DetailDataDiri.toAlamatRequest(): AlamatRequest = AlamatRequest(
    alamat = alamat.rapikan(),
    linkMaps = linkMaps.trim().ifBlank { null }
)

// Konversi data akun menjadi isi form (pengisian otomatis, REQ-38)
fun DataPengguna.toDetailDataDiri(): DetailDataDiri = DetailDataDiri(
    nama = nama ?: "",
    noWhatsapp = noWhatsapp ?: "",
    alamat = alamat ?: "",
    linkMaps = linkMaps ?: ""
)
