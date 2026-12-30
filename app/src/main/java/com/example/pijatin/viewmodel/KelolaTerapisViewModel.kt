package com.example.pijatin.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pijatin.modeldata.DataTerapis
import com.example.pijatin.repositori.RepositoryTerapis
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

// Status tampilan daftar terapis
sealed interface StatusUiTerapis {
    data class Success(val terapis: List<DataTerapis> = listOf()) : StatusUiTerapis
    object Error : StatusUiTerapis
    object Loading : StatusUiTerapis
}

// Kelola Terapis: cari nama, filter gender dan status (REQ-21, REQ-24)
class KelolaTerapisViewModel(private val repositoryTerapis: RepositoryTerapis) : ViewModel() {

    var listTerapis: StatusUiTerapis by mutableStateOf(StatusUiTerapis.Loading)
        private set

    var kataCari by mutableStateOf("")
        private set

    // Kosong berarti semua
    var filterGender by mutableStateOf("")
        private set

    var filterStatus by mutableStateOf("")
        private set

    private var jobMuat: Job? = null

    init {
        loadTerapis()
    }

    // Menunggu pengguna selesai mengetik sebelum memanggil API
    fun updateKataCari(kata: String) {
        kataCari = kata
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch {
            delay(JEDA_CARI)
            ambilTerapis()
        }
    }

    fun updateFilterGender(gender: String) {
        filterGender = gender
        loadTerapis()
    }

    fun updateFilterStatus(status: String) {
        filterStatus = status
        loadTerapis()
    }

    fun loadTerapis() {
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch { ambilTerapis() }
    }

    private suspend fun ambilTerapis() {
        listTerapis = StatusUiTerapis.Loading
        listTerapis = try {
            StatusUiTerapis.Success(
                repositoryTerapis.getDataTerapis(
                    cari = kataCari.rapikan(),
                    gender = filterGender.ifBlank { null },
                    status = filterStatus.ifBlank { null }
                )
            )
        } catch (e: CancellationException) {
            // Pencarian lama dibatalkan karena ada pencarian baru
            throw e
        } catch (e: IOException) {
            StatusUiTerapis.Error
        } catch (e: HttpException) {
            StatusUiTerapis.Error
        } catch (e: Exception) {
            StatusUiTerapis.Error
        }
    }

    companion object {
        private const val JEDA_CARI = 400L
    }
}
