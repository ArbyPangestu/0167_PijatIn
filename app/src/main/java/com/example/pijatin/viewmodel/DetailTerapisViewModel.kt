package com.example.pijatin.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pijatin.modeldata.DataTerapis
import com.example.pijatin.repositori.RepositoryTerapis
import com.example.pijatin.uicontroller.route.DestinasiDetailTerapis
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

// Status tampilan detail terapis
sealed interface StatusUIDetailTerapis {
    data class Success(val satuTerapis: DataTerapis) : StatusUIDetailTerapis
    object Error : StatusUIDetailTerapis
    object Loading : StatusUIDetailTerapis
}

class DetailTerapisViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryTerapis: RepositoryTerapis
) : ViewModel() {

    private val idTerapis: Int = checkNotNull(savedStateHandle[DestinasiDetailTerapis.itemIdArg])

    var statusUIDetail: StatusUIDetailTerapis by mutableStateOf(StatusUIDetailTerapis.Loading)
        private set

    var statusHapus: StatusSimpan by mutableStateOf(StatusSimpan.Idle)
        private set

    init {
        getSatuTerapis()
    }

    fun getSatuTerapis() {
        viewModelScope.launch {
            statusUIDetail = StatusUIDetailTerapis.Loading
            statusUIDetail = try {
                StatusUIDetailTerapis.Success(satuTerapis = repositoryTerapis.getSatuTerapis(idTerapis))
            } catch (e: IOException) {
                StatusUIDetailTerapis.Error
            } catch (e: HttpException) {
                StatusUIDetailTerapis.Error
            } catch (e: Exception) {
                StatusUIDetailTerapis.Error
            }
        }
    }

    // Menghapus terapis; ditolak server jika masih memiliki jadwal (REQ-23)
    suspend fun hapusSatuTerapis(): Boolean {
        statusHapus = StatusSimpan.Loading
        statusHapus = jalankanAksi { repositoryTerapis.hapusSatuTerapis(idTerapis) }
        return statusHapus is StatusSimpan.Success
    }
}
