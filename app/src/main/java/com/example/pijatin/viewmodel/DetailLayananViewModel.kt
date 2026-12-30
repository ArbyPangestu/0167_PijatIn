package com.example.pijatin.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pijatin.modeldata.DataLayanan
import com.example.pijatin.repositori.RepositoryLayanan
import com.example.pijatin.uicontroller.route.DestinasiDetailLayanan
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

// Status tampilan detail layanan (Pelanggan dan Admin)
sealed interface StatusUIDetailLayanan {
    data class Success(val satuLayanan: DataLayanan) : StatusUIDetailLayanan
    object Error : StatusUIDetailLayanan
    object Loading : StatusUIDetailLayanan
}

class DetailLayananViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryLayanan: RepositoryLayanan
) : ViewModel() {

    // Id layanan yang dikirim lewat route
    private val idLayanan: Int = checkNotNull(savedStateHandle[DestinasiDetailLayanan.itemIdArg])

    var statusUIDetail: StatusUIDetailLayanan by mutableStateOf(StatusUIDetailLayanan.Loading)
        private set

    // Hasil menghapus layanan (khusus Admin)
    var statusHapus: StatusSimpan by mutableStateOf(StatusSimpan.Idle)
        private set

    init {
        getSatuLayanan()
    }

    // Mengambil detail layanan dari API
    fun getSatuLayanan() {
        viewModelScope.launch {
            statusUIDetail = StatusUIDetailLayanan.Loading
            statusUIDetail = try {
                StatusUIDetailLayanan.Success(satuLayanan = repositoryLayanan.getSatuLayanan(idLayanan))
            } catch (e: IOException) {
                StatusUIDetailLayanan.Error
            } catch (e: HttpException) {
                StatusUIDetailLayanan.Error
            } catch (e: Exception) {
                StatusUIDetailLayanan.Error
            }
        }
    }

    // Menghapus layanan; ditolak server jika sudah dipakai pesanan (REQ-16)
    suspend fun hapusSatuLayanan(): Boolean {
        statusHapus = StatusSimpan.Loading
        statusHapus = jalankanAksi { repositoryLayanan.hapusSatuLayanan(idLayanan) }
        return statusHapus is StatusSimpan.Success
    }
}
