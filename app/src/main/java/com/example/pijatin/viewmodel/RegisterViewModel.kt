package com.example.pijatin.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.pijatin.repositori.RepositoryAuth

class RegisterViewModel(private val repositoryAuth: RepositoryAuth) : ViewModel() {

    var uiStateRegister by mutableStateOf(UIStateRegister())
        private set

    var statusRegister: StatusSimpan by mutableStateOf(StatusSimpan.Idle)
        private set

    // Email dan password harus lolos aturan yang sama dengan backend (REQ-2)
    private fun validasiInput(uiState: DetailRegister = uiStateRegister.detailRegister): Boolean {
        return with(uiState) {
            cekEmail(email) == null && cekPassword(password) == null
        }
    }

    fun updateUiState(detailRegister: DetailRegister) {
        uiStateRegister = UIStateRegister(
            detailRegister = detailRegister,
            isEntryValid = validasiInput(detailRegister),
            galatEmail = galatJikaDiisi(detailRegister.email, ::cekEmail),
            galatPassword = galatJikaDiisi(detailRegister.password, ::cekPassword)
        )
        if (statusRegister is StatusSimpan.Error) statusRegister = StatusSimpan.Idle
    }

    // Mengembalikan true jika registrasi berhasil
    suspend fun register(): Boolean {
        if (!validasiInput()) return false

        statusRegister = StatusSimpan.Loading
        statusRegister = jalankanAksi {
            repositoryAuth.register(
                email = uiStateRegister.detailRegister.email.rapikan().lowercase(),
                password = uiStateRegister.detailRegister.password
            )
        }
        return statusRegister is StatusSimpan.Success
    }
}

data class UIStateRegister(
    val detailRegister: DetailRegister = DetailRegister(),
    val isEntryValid: Boolean = false,
    val galatEmail: PesanValidasi? = null,
    val galatPassword: PesanValidasi? = null
)

data class DetailRegister(
    val email: String = "",
    val password: String = ""
)
