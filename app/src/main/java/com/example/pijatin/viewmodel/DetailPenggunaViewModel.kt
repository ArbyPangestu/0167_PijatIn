package com.example.pijatin.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pijatin.modeldata.DataPengguna
import com.example.pijatin.repositori.RepositoryPengguna
import com.example.pijatin.uicontroller.route.DestinasiDetailPengguna
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

// Status tampilan detail pengguna
sealed interface StatusUIDetailPengguna {
    data class Success(val satuPengguna: DataPengguna) : StatusUIDetailPengguna
    object Error : StatusUIDetailPengguna
    object Loading : StatusUIDetailPengguna
}

class DetailPenggunaViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryPengguna: RepositoryPengguna
) : ViewModel() {

    private val idPengguna: Int = checkNotNull(savedStateHandle[DestinasiDetailPengguna.itemIdArg])

    var statusUIDetail: StatusUIDetailPengguna by mutableStateOf(StatusUIDetailPengguna.Loading)
        private set

    var statusHapus: StatusSimpan by mutableStateOf(StatusSimpan.Idle)
        private set

    init {
        getSatuPengguna()
    }

    fun getSatuPengguna() {
        viewModelScope.launch {
            statusUIDetail = StatusUIDetailPengguna.Loading
            statusUIDetail = try {
                StatusUIDetailPengguna.Success(satuPengguna = repositoryPengguna.getSatuPengguna(idPengguna))
            } catch (e: IOException) {
                StatusUIDetailPengguna.Error
            } catch (e: HttpException) {
                StatusUIDetailPengguna.Error
            } catch (e: Exception) {
                StatusUIDetailPengguna.Error
            }
        }
    }

    // Akun sendiri atau yang masih memiliki pesanan ditolak server (REQ-57)
    suspend fun hapusSatuPengguna(): Boolean {
        statusHapus = StatusSimpan.Loading
        statusHapus = jalankanAksi { repositoryPengguna.hapusSatuPengguna(idPengguna) }
        return statusHapus is StatusSimpan.Success
    }
}
