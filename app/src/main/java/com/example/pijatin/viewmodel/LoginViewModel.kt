package com.example.pijatin.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.pijatin.R
import com.example.pijatin.modeldata.PeranPengguna
import com.example.pijatin.repositori.RepositoryAuth
import java.io.IOException

class LoginViewModel(private val repositoryAuth: RepositoryAuth) : ViewModel() {

    var uiStateLogin by mutableStateOf(UIStateLogin())
        private set

    var statusLogin: StatusSimpan by mutableStateOf(StatusSimpan.Idle)
        private set

    // Peran akun yang berhasil login, dipakai untuk memilih halaman tujuan
    var peranLogin by mutableStateOf("")
        private set

    // Email harus berformat benar dan password wajib diisi
    private fun validasiInput(uiState: DetailLogin = uiStateLogin.detailLogin): Boolean {
        return with(uiState) {
            cekEmail(email) == null && password.isNotEmpty()
        }
    }

    fun updateUiState(detailLogin: DetailLogin) {
        uiStateLogin = UIStateLogin(
            detailLogin = detailLogin,
            isEntryValid = validasiInput(detailLogin),
            galatEmail = cekEmail(detailLogin.email),
            galatPassword = if (detailLogin.password.isEmpty()) PesanValidasi(R.string.val_wajib_diisi, R.string.label_password) else null
        )
        // Pesan gagal sebelumnya dihapus saat pengguna mengubah isian
        if (statusLogin is StatusSimpan.Error) statusLogin = StatusSimpan.Idle
    }

    // Mengembalikan true jika login berhasil dan peran dikenali
    suspend fun login(): Boolean {
        if (!validasiInput()) return false

        statusLogin = StatusSimpan.Loading
        statusLogin = try {
            val respon = repositoryAuth.login(
                email = uiStateLogin.detailLogin.email.rapikan().lowercase(),
                password = uiStateLogin.detailLogin.password
            )
            val peran = respon.body()?.data?.pengguna?.role ?: ""
            if (respon.isSuccessful && peran in PeranPengguna.pilihanPeran) {
                peranLogin = peran
                StatusSimpan.Success
            } else {
                StatusSimpan.Error(
                    pesanServer = ambilPesanError(respon.errorBody()?.string()),
                    pesanRes = R.string.login_gagal
                )
            }
        } catch (e: IOException) {
            StatusSimpan.Error(pesanRes = R.string.server_tidak_terhubung)
        } catch (e: Exception) {
            StatusSimpan.Error()
        }
        return statusLogin is StatusSimpan.Success
    }
}

data class UIStateLogin(
    val detailLogin: DetailLogin = DetailLogin(),
    val isEntryValid: Boolean = false,
    val galatEmail: PesanValidasi? = null,
    val galatPassword: PesanValidasi? = null
)

data class DetailLogin(
    val email: String = "",
    val password: String = ""
)
