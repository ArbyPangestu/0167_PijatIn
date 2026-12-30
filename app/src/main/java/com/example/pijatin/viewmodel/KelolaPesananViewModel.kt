package com.example.pijatin.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pijatin.repositori.RepositoryPesanan
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

// Kelola Pesanan: cari nama Pelanggan, filter tanggal jadwal dan status (REQ-47, REQ-51)
class KelolaPesananViewModel(private val repositoryPesanan: RepositoryPesanan) : ViewModel() {

    var listPesanan: StatusUiPesanan by mutableStateOf(StatusUiPesanan.Loading)
        private set

    var kataCari by mutableStateOf("")
        private set

    // Kosong berarti semua
    var filterTanggal by mutableStateOf("")
        private set

    var filterStatus by mutableStateOf("")
        private set

    private var jobMuat: Job? = null

    // Data dimuat oleh halaman setiap kali dibuka, agar status terbaru tampil setelah kembali dari detail

    fun updateKataCari(kata: String) {
        kataCari = kata
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch {
            delay(JEDA_CARI)
            ambilPesanan()
        }
    }

    fun updateFilterTanggal(tanggal: String) {
        filterTanggal = tanggal
        loadPesanan()
    }

    fun updateFilterStatus(status: String) {
        filterStatus = status
        loadPesanan()
    }

    fun loadPesanan() {
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch { ambilPesanan() }
    }

    private suspend fun ambilPesanan() {
        listPesanan = StatusUiPesanan.Loading
        listPesanan = try {
            StatusUiPesanan.Success(
                repositoryPesanan.getDataPesanan(
                    cari = kataCari.rapikan(),
                    tanggal = filterTanggal.ifBlank { null },
                    status = filterStatus.ifBlank { null }
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            StatusUiPesanan.Error
        } catch (e: HttpException) {
            StatusUiPesanan.Error
        } catch (e: Exception) {
            StatusUiPesanan.Error
        }
    }

    companion object {
        private const val JEDA_CARI = 400L
    }
}
