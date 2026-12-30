package com.example.pijatin.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Data akun, sesuai tabel users di backend (tanpa password)
@Serializable
data class DataPengguna(
    val id: Int = 0,
    val email: String = "",
    val role: String = "",
    val nama: String? = null,
    @SerialName("no_whatsapp")
    val noWhatsapp: String? = null,
    val alamat: String? = null,
    @SerialName("link_maps")
    val linkMaps: String? = null
)

// Data akun baru yang dibuat Admin
@Serializable
data class TambahPenggunaRequest(
    val email: String,
    val password: String,
    val role: String,
    val nama: String
)

// Data diri yang diubah (profil Pelanggan atau ubah pengguna oleh Admin)
@Serializable
data class DataDiriRequest(
    val nama: String,
    @SerialName("no_whatsapp")
    val noWhatsapp: String? = null,
    val alamat: String? = null,
    @SerialName("link_maps")
    val linkMaps: String? = null
)

// Pilihan peran, nilainya harus sama dengan ENUM di backend
object PeranPengguna {
    const val ADMIN = "admin"
    const val PELANGGAN = "pelanggan"

    val pilihanPeran = listOf(ADMIN, PELANGGAN)
}
