package com.example.pijatin.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pijatin.modeldata.DataLayanan
import com.example.pijatin.repositori.RepositoryLayanan
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

// Status tampilan daftar layanan
sealed interface StatusUiLayanan {
    data class Success(val layanan: List<DataLayanan> = listOf()) : StatusUiLayanan
    object Error : StatusUiLayanan
    object Loading : StatusUiLayanan
}

// Dipakai Beranda Pelanggan dan Kelola Layanan Admin
class BerandaViewModel(private val repositoryLayanan: RepositoryLayanan) : ViewModel() {

    var listLayanan: StatusUiLayanan by mutableStateOf(StatusUiLayanan.Loading)
        private set

    // Kata kunci pencarian, dikirim ke API sebagai parameter ?cari=
    var kataCari by mutableStateOf("")
        private set

    private var jobCari: Job? = null

    init {
        loadLayanan()
    }

    // Menunggu pengguna selesai mengetik sebelum memanggil API
    fun updateKataCari(kata: String) {
        kataCari = kata
        jobCari?.cancel()
        jobCari = viewModelScope.launch {
            delay(JEDA_CARI)
            ambilLayanan()
        }
    }

    // Mengambil data layanan dari API
    fun loadLayanan() {
        jobCari?.cancel()
        jobCari = viewModelScope.launch { ambilLayanan() }
    }

    private suspend fun ambilLayanan() {
        listLayanan = StatusUiLayanan.Loading
        listLayanan = try {
            StatusUiLayanan.Success(repositoryLayanan.getDataLayanan(kataCari.rapikan()))
        } catch (e: CancellationException) {
            // Pencarian lama dibatalkan karena ada pencarian baru
            throw e
        } catch (e: IOException) {
            StatusUiLayanan.Error
        } catch (e: HttpException) {
            StatusUiLayanan.Error
        } catch (e: Exception) {
            StatusUiLayanan.Error
        }
    }

    companion object {
        private const val JEDA_CARI = 400L
    }
}
