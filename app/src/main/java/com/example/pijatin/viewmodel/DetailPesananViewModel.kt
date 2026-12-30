package com.example.pijatin.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pijatin.R
import com.example.pijatin.modeldata.DataPesanan
import com.example.pijatin.repositori.RepositoryBukti
import com.example.pijatin.repositori.RepositoryPesanan
import com.example.pijatin.uicontroller.route.DestinasiDetailPesanan
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

// Status tampilan detail pesanan
sealed interface StatusUIDetailPesanan {
    data class Success(val satuPesanan: DataPesanan) : StatusUIDetailPesanan
    object Error : StatusUIDetailPesanan
    object Loading : StatusUIDetailPesanan
}

// Detail pesanan Pelanggan: batalkan dan simpan bukti (REQ-42, REQ-45, REQ-61)
class DetailPesananViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryPesanan: RepositoryPesanan,
    private val repositoryBukti: RepositoryBukti
) : ViewModel() {

    // Id pesanan yang dikirim lewat route
    private val idPesanan: Int = checkNotNull(savedStateHandle[DestinasiDetailPesanan.itemIdArg])

    var statusUIDetail: StatusUIDetailPesanan by mutableStateOf(StatusUIDetailPesanan.Loading)
        private set

    // Hasil membatalkan pesanan
    var statusBatal: StatusSimpan by mutableStateOf(StatusSimpan.Idle)
        private set

    // Hasil menyimpan berkas bukti
    var statusBukti: StatusSimpan by mutableStateOf(StatusSimpan.Idle)
        private set

    init {
        getSatuPesanan()
    }

    // Mengambil detail pesanan dari API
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

    // Membatalkan pesanan menunggu, lalu memuat ulang detail jika berhasil
    suspend fun batalkanPesanan() {
        statusBatal = StatusSimpan.Loading
        statusBatal = jalankanAksi { repositoryPesanan.batalPesanan(idPesanan) }
        if (statusBatal is StatusSimpan.Success) {
            statusBukti = StatusSimpan.Idle
            getSatuPesanan()
        }
    }

    // Menyimpan bukti pesanan ke berkas .txt, isi berkas disusun oleh halaman dari strings.xml
    suspend fun simpanBukti(isi: String) {
        statusBukti = StatusSimpan.Loading
        statusBukti = try {
            repositoryBukti.simpanBukti(idPesanan, isi)
            StatusSimpan.Success
        } catch (e: Exception) {
            // Gagal menyimpan tidak menghentikan aplikasi (REQ-66)
            StatusSimpan.Error(pesanRes = R.string.bukti_gagal_disimpan)
        }
    }
}
