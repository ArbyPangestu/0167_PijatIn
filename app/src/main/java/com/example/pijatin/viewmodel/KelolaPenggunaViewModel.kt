package com.example.pijatin.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pijatin.modeldata.DataPengguna
import com.example.pijatin.repositori.RepositoryPengguna
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

// Status tampilan daftar pengguna
sealed interface StatusUiPengguna {
    data class Success(val pengguna: List<DataPengguna> = listOf()) : StatusUiPengguna
    object Error : StatusUiPengguna
    object Loading : StatusUiPengguna
}

// Kelola Pengguna: cari nama atau email, filter peran (REQ-55, REQ-58)
class KelolaPenggunaViewModel(private val repositoryPengguna: RepositoryPengguna) : ViewModel() {

    var listPengguna: StatusUiPengguna by mutableStateOf(StatusUiPengguna.Loading)
        private set

    var kataCari by mutableStateOf("")
        private set

    // Kosong berarti semua peran
    var filterPeran by mutableStateOf("")
        private set

    private var jobMuat: Job? = null

    init {
        loadPengguna()
    }

    fun updateKataCari(kata: String) {
        kataCari = kata
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch {
            delay(JEDA_CARI)
            ambilPengguna()
        }
    }

    fun updateFilterPeran(peran: String) {
        filterPeran = peran
        loadPengguna()
    }

    fun loadPengguna() {
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch { ambilPengguna() }
    }

    private suspend fun ambilPengguna() {
        listPengguna = StatusUiPengguna.Loading
        listPengguna = try {
            StatusUiPengguna.Success(
                repositoryPengguna.getDataPengguna(cari = kataCari.rapikan(), role = filterPeran.ifBlank { null })
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            StatusUiPengguna.Error
        } catch (e: HttpException) {
            StatusUiPengguna.Error
        } catch (e: Exception) {
            StatusUiPengguna.Error
        }
    }

    companion object {
        private const val JEDA_CARI = 400L
    }
}
