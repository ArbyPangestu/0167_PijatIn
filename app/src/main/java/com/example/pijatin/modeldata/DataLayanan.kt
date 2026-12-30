package com.example.pijatin.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Data layanan pijat, sesuai tabel services di backend
@Serializable
data class DataLayanan(
    val id: Int = 0,                    // 0 = data baru (tidak ikut dikirim)
    @SerialName("nama_layanan")
    val namaLayanan: String,
    val deskripsi: String,
    @SerialName("durasi_menit")
    val durasiMenit: Int,
    val tarif: Int
)
