package com.example.pijatin.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.pijatin.repositori.AplikasiPijatIn

// Mengambil objek aplikasi untuk mengakses container
fun CreationExtras.aplikasiPijatIn(): AplikasiPijatIn = (
        this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                as AplikasiPijatIn
        )

// Pembuat semua ViewModel
object PenyediaViewModel {
    val Factory = viewModelFactory {
        // Sesi, autentikasi, dan Keluar
        initializer { SesiViewModel(aplikasiPijatIn().container.sesiLogin) }

        initializer { SplashViewModel(aplikasiPijatIn().container.repositoryAuth) }

        initializer { LoginViewModel(aplikasiPijatIn().container.repositoryAuth) }

        initializer { RegisterViewModel(aplikasiPijatIn().container.repositoryAuth) }

        initializer { KeluarViewModel(aplikasiPijatIn().container.repositoryAuth) }

        // Halaman Pelanggan
        initializer { BerandaViewModel(aplikasiPijatIn().container.repositoryLayanan) }

        initializer {
            DetailLayananViewModel(
                this.createSavedStateHandle(),
                aplikasiPijatIn().container.repositoryLayanan
            )
        }

        initializer {
            PilihJadwalViewModel(
                this.createSavedStateHandle(),
                aplikasiPijatIn().container.repositoryJadwal
            )
        }

        initializer {
            FormPesananViewModel(
                this.createSavedStateHandle(),
                aplikasiPijatIn().container.repositoryLayanan,
                aplikasiPijatIn().container.repositoryJadwal,
                aplikasiPijatIn().container.repositoryPengguna,
                aplikasiPijatIn().container.repositoryPesanan
            )
        }

        initializer { RiwayatViewModel(aplikasiPijatIn().container.repositoryPesanan) }

        initializer {
            DetailPesananViewModel(
                this.createSavedStateHandle(),
                aplikasiPijatIn().container.repositoryPesanan,
                aplikasiPijatIn().container.repositoryBukti
            )
        }

        initializer {
            UbahAlamatViewModel(
                this.createSavedStateHandle(),
                aplikasiPijatIn().container.repositoryPesanan
            )
        }

        initializer { BuktiViewModel(aplikasiPijatIn().container.repositoryBukti) }

        initializer {
            IsiBuktiViewModel(
                this.createSavedStateHandle(),
                aplikasiPijatIn().container.repositoryBukti
            )
        }

        initializer { ProfilViewModel(aplikasiPijatIn().container.repositoryPengguna) }
    }
}
