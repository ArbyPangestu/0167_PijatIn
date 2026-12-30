package com.example.pijatin.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Data jadwal sesi terapis, sesuai tabel schedules di backend
@Serializable
data class DataJadwal(
    val id: Int = 0,
    @SerialName("therapist_id")
    val therapistId: Int = 0,
    @SerialName("nama_terapis")
    val namaTerapis: String = "",
    val gender: String = "",
    val tanggal: String = "",           // format yyyy-MM-dd
    val jam: String = "",               // format HH:mm
    val status: String = StatusJadwal.TERSEDIA
)

// Data jadwal yang dikirim saat tambah dan ubah
@Serializable
data class JadwalRequest(
    @SerialName("therapist_id")
    val therapistId: Int,
    val tanggal: String,
    val jam: String
)

// Pilihan status jadwal, nilainya harus sama dengan ENUM di backend
object StatusJadwal {
    const val TERSEDIA = "tersedia"
    const val DIPESAN = "dipesan"

    val pilihanStatus = listOf(TERSEDIA, DIPESAN)
}

// Pilihan jam sesi, harus sama dengan JAM_SESI di backend
object JamSesi {
    val pilihanJam = listOf("08:00", "10:00", "12:00", "14:00", "16:00", "18:00")
}
