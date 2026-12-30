package com.example.pijatin.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pijatin.modeldata.PeranPengguna
import com.example.pijatin.repositori.RepositoryAuth
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

// Hasil pemeriksaan sesi saat aplikasi dibuka
sealed interface StatusSplash {
    object Memeriksa : StatusSplash
    object KeLogin : StatusSplash
    object KeDashboardAdmin : StatusSplash
    object KeBerandaPelanggan : StatusSplash
}

class SplashViewModel(private val repositoryAuth: RepositoryAuth) : ViewModel() {

    var statusSplash: StatusSplash by mutableStateOf(StatusSplash.Memeriksa)
        private set

    init {
        periksaSesi()
    }

    // Tanpa token ke Login; dengan token minta data akun ke server lalu buka halaman sesuai peran
    private fun periksaSesi() {
        viewModelScope.launch {
            statusSplash = if (!repositoryAuth.adaTokenTersimpan()) {
                StatusSplash.KeLogin
            } else {
                try {
                    tujuanPeran(repositoryAuth.getAkun().role)
                } catch (e: IOException) {
                    // Server tidak dapat dihubungi: buka halaman sesuai peran yang tersimpan
                    tujuanPeran(repositoryAuth.ambilPeranTersimpan())
                } catch (e: HttpException) {
                    // 401 setelah refresh token gagal: sesi sudah dihapus, buka Login
                    StatusSplash.KeLogin
                } catch (e: Exception) {
                    StatusSplash.KeLogin
                }
            }
        }
    }

    // Menentukan halaman tujuan dari peran pengguna
    private fun tujuanPeran(peran: String): StatusSplash = when (peran) {
        PeranPengguna.ADMIN -> StatusSplash.KeDashboardAdmin
        PeranPengguna.PELANGGAN -> StatusSplash.KeBerandaPelanggan
        else -> StatusSplash.KeLogin
    }
}
