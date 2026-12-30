package com.example.pijatin.modeldata

import kotlinx.serialization.Serializable

// Data terapis, sesuai tabel therapists di backend
@Serializable
data class DataTerapis(
    val id: Int = 0,                    // 0 = data baru (tidak ikut dikirim)
    val nama: String,
    val gender: String,
    val status: String = StatusTerapis.AKTIF
)

// Pilihan gender, nilainya harus sama dengan ENUM di backend
object GenderTerapis {
    const val LAKI_LAKI = "L"
    const val PEREMPUAN = "P"

    val pilihanGender = listOf(LAKI_LAKI, PEREMPUAN)
}

// Pilihan status terapis, nilainya harus sama dengan ENUM di backend
object StatusTerapis {
    const val AKTIF = "aktif"
    const val NONAKTIF = "nonaktif"

    val pilihanStatus = listOf(AKTIF, NONAKTIF)
}
