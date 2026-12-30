package com.example.pijatin.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pijatin.modeldata.DataJadwal
import com.example.pijatin.repositori.RepositoryJadwal
import com.example.pijatin.uicontroller.route.DestinasiPilihJadwal
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

// Status tampilan daftar jadwal
sealed interface StatusUiJadwal {
    data class Success(val jadwal: List<DataJadwal> = listOf()) : StatusUiJadwal
    object Error : StatusUiJadwal
    object Loading : StatusUiJadwal
}

// Pelanggan memilih jadwal tersedia berdasarkan tanggal dan gender terapis (REQ-33)
class PilihJadwalViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryJadwal: RepositoryJadwal
) : ViewModel() {

    // Id layanan yang dipilih, diteruskan ke Form Pemesanan
    val idLayanan: Int = checkNotNull(savedStateHandle[DestinasiPilihJadwal.itemIdArg])

    var listJadwal: StatusUiJadwal by mutableStateOf(StatusUiJadwal.Loading)
        private set

    // Filter tanggal (yyyy-MM-dd) dan gender, kosong berarti semua
    var filterTanggal by mutableStateOf("")
        private set

    var filterGender by mutableStateOf("")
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

    // Mengambil jadwal tersedia dari API sesuai filter
    fun loadJadwal() {
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch {
            listJadwal = StatusUiJadwal.Loading
            listJadwal = try {
                StatusUiJadwal.Success(
                    repositoryJadwal.getJadwalTersedia(
                        tanggal = filterTanggal.ifBlank { null },
                        gender = filterGender.ifBlank { null }
                    )
                )
            } catch (e: CancellationException) {
                // Pencarian lama dibatalkan karena ada pencarian baru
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
