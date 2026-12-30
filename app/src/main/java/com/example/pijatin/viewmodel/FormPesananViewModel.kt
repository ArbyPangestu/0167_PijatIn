package com.example.pijatin.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pijatin.R
import com.example.pijatin.modeldata.DataJadwal
import com.example.pijatin.modeldata.DataLayanan
import com.example.pijatin.modeldata.PesananRequest
import com.example.pijatin.repositori.RepositoryJadwal
import com.example.pijatin.repositori.RepositoryLayanan
import com.example.pijatin.repositori.RepositoryPengguna
import com.example.pijatin.repositori.RepositoryPesanan
import com.example.pijatin.uicontroller.route.DestinasiFormPesanan
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

// Status ringkasan layanan dan jadwal yang dipilih
sealed interface StatusUiRingkasan {
    data class Success(val layanan: DataLayanan, val jadwal: DataJadwal?) : StatusUiRingkasan
    object Error : StatusUiRingkasan
    object Loading : StatusUiRingkasan
}

// Form Pemesanan: data diri terisi otomatis dari profil (REQ-37 sampai 41)
class FormPesananViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryLayanan: RepositoryLayanan,
    private val repositoryJadwal: RepositoryJadwal,
    private val repositoryPengguna: RepositoryPengguna,
    private val repositoryPesanan: RepositoryPesanan
) : ViewModel() {

    // Id layanan dan id jadwal yang dikirim lewat route
    private val idLayanan: Int = checkNotNull(savedStateHandle[DestinasiFormPesanan.layananIdArg])
    private val idJadwal: Int = checkNotNull(savedStateHandle[DestinasiFormPesanan.jadwalIdArg])

    var statusRingkasan: StatusUiRingkasan by mutableStateOf(StatusUiRingkasan.Loading)
        private set

    var uiStateDataDiri by mutableStateOf(UIStateDataDiri())
        private set

    var statusKirim: StatusSimpan by mutableStateOf(StatusSimpan.Idle)
        private set

    // Id pesanan baru, dipakai untuk membuka Detail Pesanan
    var idPesananBaru by mutableStateOf(0)
        private set

    init {
        loadRingkasan()
        isiOtomatisDariProfil()
    }

    // Mengambil layanan dan jadwal yang dipilih; jadwal null berarti sudah tidak tersedia
    fun loadRingkasan() {
        viewModelScope.launch {
            statusRingkasan = StatusUiRingkasan.Loading
            statusRingkasan = try {
                val layanan = repositoryLayanan.getSatuLayanan(idLayanan)
                val jadwal = repositoryJadwal.getJadwalTersedia(tanggal = null, gender = null)
                    .firstOrNull { it.id == idJadwal }
                StatusUiRingkasan.Success(layanan = layanan, jadwal = jadwal)
            } catch (e: IOException) {
                StatusUiRingkasan.Error
            } catch (e: HttpException) {
                StatusUiRingkasan.Error
            } catch (e: Exception) {
                StatusUiRingkasan.Error
            }
        }
    }

    // Mengisi form dari profil Pelanggan jika datanya sudah ada (REQ-38)
    private fun isiOtomatisDariProfil() {
        viewModelScope.launch {
            try {
                val profil = repositoryPengguna.getProfil()
                // Isian yang sudah diketik pengguna tidak ditimpa
                if (uiStateDataDiri.detailDataDiri == DetailDataDiri()) {
                    updateUiState(profil.toDetailDataDiri())
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun updateUiState(detailDataDiri: DetailDataDiri) {
        uiStateDataDiri = detailDataDiri.toUiStateDataDiri(wajibLengkap = true)
        if (statusKirim is StatusSimpan.Error) statusKirim = StatusSimpan.Idle
    }

    // Mengirim pesanan, mengembalikan true jika berhasil
    suspend fun kirimPesanan(): Boolean {
        if (!uiStateDataDiri.isEntryValid) return false

        val dataDiri = uiStateDataDiri.detailDataDiri.toDataDiriRequest()
        statusKirim = StatusSimpan.Loading
        statusKirim = try {
            val respon = repositoryPesanan.postPesanan(
                PesananRequest(
                    serviceId = idLayanan,
                    scheduleId = idJadwal,
                    nama = dataDiri.nama,
                    noWhatsapp = dataDiri.noWhatsapp ?: "",
                    alamat = dataDiri.alamat ?: "",
                    linkMaps = dataDiri.linkMaps
                )
            )
            val pesanan = respon.body()?.data
            if (respon.isSuccessful && pesanan != null) {
                idPesananBaru = pesanan.id
                StatusSimpan.Success
            } else {
                // Contoh: "Jadwal sudah dipesan, silakan pilih jadwal lain" (REQ-40)
                StatusSimpan.Error(pesanServer = ambilPesanError(respon.errorBody()?.string()))
            }
        } catch (e: IOException) {
            StatusSimpan.Error(pesanRes = R.string.server_tidak_terhubung)
        } catch (e: Exception) {
            StatusSimpan.Error()
        }
        return statusKirim is StatusSimpan.Success
    }
}
