package com.example.pijatin.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pijatin.repositori.RepositoryPesanan
import com.example.pijatin.uicontroller.route.DestinasiDetailPesananAdmin
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

// Detail pesanan Admin: Konfirmasi, Selesai, Batalkan, dan Hapus sesuai status (REQ-48 sampai 50)
class DetailPesananAdminViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryPesanan: RepositoryPesanan
) : ViewModel() {

    private val idPesanan: Int = checkNotNull(savedStateHandle[DestinasiDetailPesananAdmin.itemIdArg])

    var statusUIDetail: StatusUIDetailPesanan by mutableStateOf(StatusUIDetailPesanan.Loading)
        private set

    // Hasil ubah status atau hapus
    var statusAksi: StatusSimpan by mutableStateOf(StatusSimpan.Idle)
        private set

    init {
        getSatuPesanan()
    }

    fun getSatuPesanan() {
        viewModelScope.launch {
            statusUIDetail = StatusUIDetailPesanan.Loading
            statusUIDetail = try {
                StatusUIDetailPesanan.Success(satuPesanan = repositoryPesanan.getSatuPesanan(idPesanan))
            } catch (e: IOException) {
                StatusUIDetailPesanan.Error
            } catch (e: HttpException) {
                StatusUIDetailPesanan.Error
            } catch (e: Exception) {
                StatusUIDetailPesanan.Error
            }
        }
    }

    // Mengubah status; urutan yang tidak sah ditolak server dengan pesan penjelasan
    suspend fun ubahStatus(statusBaru: String) {
        statusAksi = StatusSimpan.Loading
        statusAksi = jalankanAksi { repositoryPesanan.ubahStatusPesanan(idPesanan, statusBaru) }
        if (statusAksi is StatusSimpan.Success) getSatuPesanan()
    }

    // Menghapus pesanan berstatus dibatalkan, mengembalikan true jika berhasil
    suspend fun hapusSatuPesanan(): Boolean {
        statusAksi = StatusSimpan.Loading
        statusAksi = jalankanAksi { repositoryPesanan.hapusSatuPesanan(idPesanan) }
        return statusAksi is StatusSimpan.Success
    }
}
