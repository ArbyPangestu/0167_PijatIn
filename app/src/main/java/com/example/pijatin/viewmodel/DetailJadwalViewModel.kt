package com.example.pijatin.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pijatin.modeldata.DataJadwal
import com.example.pijatin.repositori.RepositoryJadwal
import com.example.pijatin.uicontroller.route.DestinasiDetailJadwal
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

// Status tampilan detail jadwal
sealed interface StatusUIDetailJadwal {
    data class Success(val satuJadwal: DataJadwal) : StatusUIDetailJadwal
    object Error : StatusUIDetailJadwal
    object Loading : StatusUIDetailJadwal
}

class DetailJadwalViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryJadwal: RepositoryJadwal
) : ViewModel() {

    private val idJadwal: Int = checkNotNull(savedStateHandle[DestinasiDetailJadwal.itemIdArg])

    var statusUIDetail: StatusUIDetailJadwal by mutableStateOf(StatusUIDetailJadwal.Loading)
        private set

    var statusHapus: StatusSimpan by mutableStateOf(StatusSimpan.Idle)
        private set

    init {
        getSatuJadwal()
    }

    fun getSatuJadwal() {
        viewModelScope.launch {
            statusUIDetail = StatusUIDetailJadwal.Loading
            statusUIDetail = try {
                StatusUIDetailJadwal.Success(satuJadwal = repositoryJadwal.getSatuJadwal(idJadwal))
            } catch (e: IOException) {
                StatusUIDetailJadwal.Error
            } catch (e: HttpException) {
                StatusUIDetailJadwal.Error
            } catch (e: Exception) {
                StatusUIDetailJadwal.Error
            }
        }
    }

    // Menghapus jadwal; ditolak server jika sudah dipesan atau pernah dipakai (REQ-31)
    suspend fun hapusSatuJadwal(): Boolean {
        statusHapus = StatusSimpan.Loading
        statusHapus = jalankanAksi { repositoryJadwal.hapusSatuJadwal(idJadwal) }
        return statusHapus is StatusSimpan.Success
    }
}
