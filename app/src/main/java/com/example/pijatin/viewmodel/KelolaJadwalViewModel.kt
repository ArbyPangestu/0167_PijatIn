package com.example.pijatin.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pijatin.repositori.RepositoryJadwal
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

// Kelola Jadwal: seluruh jadwal dengan filter tanggal, gender, dan status (REQ-29, REQ-32)
class KelolaJadwalViewModel(private val repositoryJadwal: RepositoryJadwal) : ViewModel() {

    var listJadwal: StatusUiJadwal by mutableStateOf(StatusUiJadwal.Loading)
        private set

    // Kosong berarti semua
    var filterTanggal by mutableStateOf("")
        private set

    var filterGender by mutableStateOf("")
        private set

    var filterStatus by mutableStateOf("")
        private set

    private var jobMuat: Job? = null

    init {
        loadJadwal()
    }

    fun updateFilterTanggal(tanggal: String) {
        filterTanggal = tanggal
        loadJadwal()
    }

    fun updateFilterGender(gender: String) {
        filterGender = gender
        loadJadwal()
    }

    fun updateFilterStatus(status: String) {
        filterStatus = status
        loadJadwal()
    }

    fun loadJadwal() {
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch {
            listJadwal = StatusUiJadwal.Loading
            listJadwal = try {
                StatusUiJadwal.Success(
                    repositoryJadwal.getDataJadwal(
                        tanggal = filterTanggal.ifBlank { null },
                        gender = filterGender.ifBlank { null },
                        status = filterStatus.ifBlank { null }
                    )
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: IOException) {
                StatusUiJadwal.Error
            } catch (e: HttpException) {
                StatusUiJadwal.Error
            } catch (e: Exception) {
                StatusUiJadwal.Error
            }
        }
    }
}
