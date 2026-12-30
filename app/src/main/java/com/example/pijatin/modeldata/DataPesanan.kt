package com.example.pijatin.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Data pesanan beserta layanan, terapis, jadwal, dan Pelanggan
@Serializable
data class DataPesanan(
    val id: Int = 0,
    @SerialName("user_id")
    val userId: Int = 0,
    @SerialName("service_id")
    val serviceId: Int = 0,
    @SerialName("schedule_id")
    val scheduleId: Int = 0,
    val alamat: String = "",
    @SerialName("link_maps")
    val linkMaps: String? = null,
    val status: String = StatusPesanan.MENUNGGU,
    @SerialName("nama_layanan")
    val namaLayanan: String = "",
    @SerialName("durasi_menit")
    val durasiMenit: Int = 0,
    val tarif: Int = 0,
    @SerialName("nama_terapis")
    val namaTerapis: String = "",
    val gender: String = "",
    val tanggal: String = "",
    val jam: String = "",
    @SerialName("nama_pelanggan")
    val namaPelanggan: String? = null,
    @SerialName("no_whatsapp")
    val noWhatsapp: String? = null,
    val email: String = ""
)

// Data yang dikirim saat membuat pesanan
@Serializable
data class PesananRequest(
    @SerialName("service_id")
    val serviceId: Int,
    @SerialName("schedule_id")
    val scheduleId: Int,
    val nama: String,
    @SerialName("no_whatsapp")
    val noWhatsapp: String,
    val alamat: String,
    @SerialName("link_maps")
    val linkMaps: String? = null
)

// Data yang dikirim saat Pelanggan mengubah alamat pesanan
@Serializable
data class AlamatRequest(
    val alamat: String,
    @SerialName("link_maps")
    val linkMaps: String? = null
)

// Status baru yang dikirim Admin
@Serializable
data class StatusRequest(
    val status: String
)

// Pilihan status pesanan, nilainya harus sama dengan ENUM di backend
object StatusPesanan {
    const val MENUNGGU = "menunggu"
    const val DIKONFIRMASI = "dikonfirmasi"
    const val SELESAI = "selesai"
    const val DIBATALKAN = "dibatalkan"

    val pilihanStatus = listOf(MENUNGGU, DIKONFIRMASI, SELESAI, DIBATALKAN)
}
