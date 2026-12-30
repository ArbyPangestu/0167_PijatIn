package com.example.pijatin.viewmodel

import androidx.annotation.StringRes
import com.example.pijatin.R
import java.net.URI

// Pesan validasi: teks pesan, label kolom, angka batas, dan satuan (semua dari strings.xml)
data class PesanValidasi(
    @StringRes val pesanRes: Int,
    @StringRes val labelRes: Int? = null,
    val angka: List<Int> = listOf(),
    @StringRes val satuanRes: Int? = null
)

// Batas input, harus sama dengan validasi backend
object BatasInput {
    const val EMAIL_MAKS = 100
    const val PASSWORD_MIN = 8
    const val PASSWORD_MAKS = 64
    const val NAMA_MIN = 3
    const val NAMA_MAKS = 100
    const val WHATSAPP_MIN = 10
    const val WHATSAPP_MAKS = 15
    const val ALAMAT_MIN = 10
    const val ALAMAT_MAKS = 500
    const val LINK_MAPS_MAKS = 255
    const val DESKRIPSI_MIN = 10
    const val DESKRIPSI_MAKS = 500
    const val DURASI_MIN = 1
    const val DURASI_MAKS = 90
    const val TARIF_MIN = 1
    const val TARIF_MAKS = 10_000_000
    const val KATA_CARI_MAKS = 100
}

// Pola teks yang diizinkan, sama dengan backend
private val POLA_EMAIL = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]{2,}$")
private val POLA_HURUF_SPASI = Regex("^[A-Za-z ]+$")
private val POLA_ADA_HURUF = Regex("[A-Za-z]")
private val POLA_ADA_ANGKA = Regex("[0-9]")
private val POLA_ADA_SPASI = Regex("\\s")
private val POLA_ANGKA = Regex("^[0-9]+$")
private val POLA_AWALAN_WHATSAPP = Regex("^(08|62)[0-9]+$")
private val POLA_ALAMAT = Regex("^[A-Za-z0-9 .,/\\-\\r\\n]+$")
private val POLA_SPASI_GANDA = Regex(" {2,}")

// Host tautan Google Maps yang diterima, dua host pertama tidak wajib berpath /maps
private val HOST_MAPS_TANPA_PATH = listOf("maps.app.goo.gl", "maps.google.com")
private val HOST_MAPS = HOST_MAPS_TANPA_PATH + listOf("goo.gl", "google.com", "www.google.com", "google.co.id", "www.google.co.id")
private val PROTOKOL_MAPS = listOf("http", "https")
private const val PATH_MAPS = "/maps"

// Merapikan teks seperti backend: buang spasi di awal/akhir dan spasi ganda
fun String.rapikan(): String = trim().replace(POLA_SPASI_GANDA, " ")

// Aturan untuk kolom opsional: kosong berarti valid, jika diisi baru diperiksa
fun galatJikaDiisi(nilai: String, cek: (String) -> PesanValidasi?): PesanValidasi? =
    if (nilai.isBlank()) null else cek(nilai)

// Pesan ditampilkan setelah kolom diisi atau pernah disentuh, agar form baru tidak langsung merah
// tetapi kolom wajib yang dikosongkan kembali tetap diberi pesan "wajib diisi" (REQ-2)
fun PesanValidasi?.tampilJika(nilai: String, disentuh: Boolean): PesanValidasi? =
    if (disentuh || nilai.isNotBlank()) this else null

// Email wajib, maksimal 100 karakter, format valid
fun cekEmail(email: String): PesanValidasi? {
    val teks = email.rapikan()
    return when {
        teks.isEmpty() -> PesanValidasi(R.string.val_wajib_diisi, R.string.label_email)
        teks.length > BatasInput.EMAIL_MAKS ->
            PesanValidasi(R.string.val_maksimal, R.string.label_email, listOf(BatasInput.EMAIL_MAKS))
        !POLA_EMAIL.matches(teks) -> PesanValidasi(R.string.val_email_format)
        else -> null
    }
}

// Password 8-64 karakter, tanpa spasi, berisi huruf dan angka
fun cekPassword(password: String): PesanValidasi? = when {
    password.isEmpty() -> PesanValidasi(R.string.val_wajib_diisi, R.string.label_password)
    POLA_ADA_SPASI.containsMatchIn(password) -> PesanValidasi(R.string.val_password_spasi)
    password.length < BatasInput.PASSWORD_MIN ->
        PesanValidasi(R.string.val_password_minimal, angka = listOf(BatasInput.PASSWORD_MIN))
    password.length > BatasInput.PASSWORD_MAKS ->
        PesanValidasi(R.string.val_maksimal, R.string.label_password, listOf(BatasInput.PASSWORD_MAKS))
    !POLA_ADA_HURUF.containsMatchIn(password) || !POLA_ADA_ANGKA.containsMatchIn(password) ->
        PesanValidasi(R.string.val_password_huruf_angka)
    else -> null
}

// Nama hanya huruf dan spasi, 3-100 karakter
fun cekNama(nama: String, @StringRes labelRes: Int = R.string.label_nama): PesanValidasi? {
    val teks = nama.rapikan()
    return when {
        teks.isEmpty() -> PesanValidasi(R.string.val_wajib_diisi, labelRes)
        !POLA_HURUF_SPASI.matches(teks) -> PesanValidasi(R.string.val_huruf_spasi, labelRes)
        teks.length !in BatasInput.NAMA_MIN..BatasInput.NAMA_MAKS ->
            PesanValidasi(R.string.val_panjang, labelRes, listOf(BatasInput.NAMA_MIN, BatasInput.NAMA_MAKS))
        else -> null
    }
}

// Nomor WhatsApp hanya angka 10-15 digit, diawali 08 atau 62
fun cekWhatsapp(nomor: String): PesanValidasi? {
    val teks = nomor.trim()
    return when {
        teks.isEmpty() -> PesanValidasi(R.string.val_wajib_diisi, R.string.label_no_whatsapp)
        !POLA_ANGKA.matches(teks) -> PesanValidasi(R.string.val_wa_angka)
        teks.length !in BatasInput.WHATSAPP_MIN..BatasInput.WHATSAPP_MAKS ->
            PesanValidasi(R.string.val_wa_panjang, angka = listOf(BatasInput.WHATSAPP_MIN, BatasInput.WHATSAPP_MAKS))
        !POLA_AWALAN_WHATSAPP.matches(teks) -> PesanValidasi(R.string.val_wa_awalan)
        else -> null
    }
}

// Alamat 10-500 karakter, berisi huruf, angka, spasi, dan tanda . , / -
fun cekAlamat(alamat: String): PesanValidasi? {
    val teks = alamat.rapikan()
    return when {
        teks.isEmpty() -> PesanValidasi(R.string.val_wajib_diisi, R.string.label_alamat)
        teks.length !in BatasInput.ALAMAT_MIN..BatasInput.ALAMAT_MAKS ->
            PesanValidasi(R.string.val_panjang, R.string.label_alamat, listOf(BatasInput.ALAMAT_MIN, BatasInput.ALAMAT_MAKS))
        !POLA_ALAMAT.matches(teks) -> PesanValidasi(R.string.val_alamat_karakter)
        else -> null
    }
}

// Tautan Google Maps opsional, jika diisi harus URL http/https dari Google Maps
fun cekLinkMaps(link: String): PesanValidasi? {
    val teks = link.trim()
    if (teks.isEmpty()) return null
    if (teks.length > BatasInput.LINK_MAPS_MAKS) {
        return PesanValidasi(R.string.val_maksimal, R.string.label_tautan_maps, listOf(BatasInput.LINK_MAPS_MAKS))
    }
    val url = try {
        URI(teks)
    } catch (e: Exception) {
        return PesanValidasi(R.string.val_link_maps)
    }
    val host = url.host?.lowercase() ?: ""
    val protokolValid = url.scheme?.lowercase() in PROTOKOL_MAPS
    val pathValid = host in HOST_MAPS_TANPA_PATH || (url.path ?: "").startsWith(PATH_MAPS)
    return if (protokolValid && host in HOST_MAPS && pathValid) null else PesanValidasi(R.string.val_link_maps)
}

// Teks bebas wajib dengan batas panjang, contoh deskripsi layanan
fun cekTeks(teks: String, @StringRes labelRes: Int, min: Int, maks: Int): PesanValidasi? {
    val isi = teks.rapikan()
    return when {
        isi.isEmpty() -> PesanValidasi(R.string.val_wajib_diisi, labelRes)
        isi.length !in min..maks -> PesanValidasi(R.string.val_panjang, labelRes, listOf(min, maks))
        else -> null
    }
}

// Bilangan bulat wajib dalam rentang tertentu, contoh durasi dan tarif
fun cekAngkaBulat(
    nilai: String,
    @StringRes labelRes: Int,
    min: Int,
    maks: Int,
    @StringRes satuanRes: Int? = null
): PesanValidasi? {
    val teks = nilai.trim()
    val angka = teks.toIntOrNull()
    return when {
        teks.isEmpty() -> PesanValidasi(R.string.val_wajib_diisi, labelRes)
        !POLA_ANGKA.matches(teks) || angka == null -> PesanValidasi(R.string.val_angka_bulat, labelRes)
        angka !in min..maks -> if (satuanRes != null) {
            PesanValidasi(R.string.val_rentang_satuan, labelRes, listOf(min, maks), satuanRes)
        } else {
            PesanValidasi(R.string.val_rentang, labelRes, listOf(min, maks))
        }
        else -> null
    }
}

// Pilihan wajib dipilih, contoh gender, peran, jam, dan terapis
fun cekPilihan(nilai: String, @StringRes labelRes: Int): PesanValidasi? =
    if (nilai.isBlank()) PesanValidasi(R.string.val_wajib_dipilih, labelRes) else null
