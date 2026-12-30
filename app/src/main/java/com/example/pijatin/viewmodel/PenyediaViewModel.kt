package com.example.pijatin.viewmodel

import androidx.lifecycle.ViewModelProvider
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
        initializer { SesiViewModel(aplikasiPijatIn().container.sesiLogin) }

        initializer { SplashViewModel(aplikasiPijatIn().container.repositoryAuth) }

        initializer { LoginViewModel(aplikasiPijatIn().container.repositoryAuth) }

        initializer { RegisterViewModel(aplikasiPijatIn().container.repositoryAuth) }

        initializer { KeluarViewModel(aplikasiPijatIn().container.repositoryAuth) }

        initializer { BerandaViewModel(aplikasiPijatIn().container.repositoryLayanan) }
    }
}
