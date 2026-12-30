package com.example.pijatin.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.pijatin.repositori.RepositoryAuth

// Menangani tombol Keluar (Dashboard Admin dan Profil Pelanggan)
class KeluarViewModel(private val repositoryAuth: RepositoryAuth) : ViewModel() {

    var sedangKeluar by mutableStateOf(false)
        private set

    // Menghapus refresh token di server serta token dan peran di perangkat (REQ-11)
    suspend fun keluar() {
        sedangKeluar = true
        repositoryAuth.logout()
        sedangKeluar = false
    }
}
