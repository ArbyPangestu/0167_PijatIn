package com.example.pijatin.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.pijatin.modeldata.PeranPengguna
import com.example.pijatin.modeldata.TambahPenggunaRequest
import com.example.pijatin.repositori.RepositoryPengguna

// Tambah akun oleh Admin: email, password, peran, dan nama (REQ-53, REQ-54)
class EntryPenggunaViewModel(private val repositoryPengguna: RepositoryPengguna) : ViewModel() {

    var uiStatePengguna by mutableStateOf(UIStatePengguna())
        private set

    var statusSimpan: StatusSimpan by mutableStateOf(StatusSimpan.Idle)
        private set

    fun updateUiState(detailPengguna: DetailPengguna) {
        uiStatePengguna = detailPengguna.toUiStatePengguna()
        if (statusSimpan is StatusSimpan.Error) statusSimpan = StatusSimpan.Idle
    }

    // Email yang sudah terdaftar ditolak server: "Email sudah terdaftar"
    suspend fun savePengguna(): Boolean {
        if (!uiStatePengguna.isEntryValid) return false
        statusSimpan = StatusSimpan.Loading
        statusSimpan = jalankanAksi {
            repositoryPengguna.postDataPengguna(uiStatePengguna.detailPengguna.toTambahPenggunaRequest())
        }
        return statusSimpan is StatusSimpan.Success
    }
}

// State form tambah akun
data class UIStatePengguna(
    val detailPengguna: DetailPengguna = DetailPengguna(),
    val isEntryValid: Boolean = false,
    val galatEmail: PesanValidasi? = null,
    val galatPassword: PesanValidasi? = null,
    val galatNama: PesanValidasi? = null
)

data class DetailPengguna(
    val email: String = "",
    val password: String = "",
    val role: String = PeranPengguna.PELANGGAN,
    val nama: String = ""
)

// Aturan email dan password sama dengan Register, nama hanya huruf
fun DetailPengguna.toUiStatePengguna(): UIStatePengguna {
    val salahEmail = cekEmail(email)
    val salahPassword = cekPassword(password)
    val salahNama = cekNama(nama)
    val peranValid = role in PeranPengguna.pilihanPeran
    return UIStatePengguna(
        detailPengguna = this,
        isEntryValid = salahEmail == null && salahPassword == null && salahNama == null && peranValid,
        galatEmail = if (email.isBlank()) null else salahEmail,
        galatPassword = if (password.isEmpty()) null else salahPassword,
        galatNama = if (nama.isBlank()) null else salahNama
    )
}

fun DetailPengguna.toTambahPenggunaRequest(): TambahPenggunaRequest = TambahPenggunaRequest(
    email = email.rapikan().lowercase(),
    password = password,
    role = role,
    nama = nama.rapikan()
)
