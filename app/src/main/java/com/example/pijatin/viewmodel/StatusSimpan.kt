package com.example.pijatin.viewmodel

import androidx.annotation.StringRes
import com.example.pijatin.R
import com.example.pijatin.modeldata.PesanError
import kotlinx.serialization.json.Json
import retrofit2.Response
import java.io.IOException

// Status proses kirim data ke server (simpan, hapus, ubah status)
sealed interface StatusSimpan {
    object Idle : StatusSimpan
    object Loading : StatusSimpan
    object Success : StatusSimpan

    // pesanServer: pesan dari backend, pesanRes: pesan cadangan dari strings.xml
    data class Error(
        val pesanServer: String? = null,
        @StringRes val pesanRes: Int = R.string.terjadi_kesalahan
    ) : StatusSimpan
}

// Pembaca JSON error backend
private val jsonError = Json { ignoreUnknownKeys = true }

// Mengambil isi "message" dari response error backend
fun ambilPesanError(errorBody: String?): String? {
    if (errorBody.isNullOrBlank()) return null
    return try {
        jsonError.decodeFromString(PesanError.serializer(), errorBody).message.ifBlank { null }
    } catch (e: Exception) {
        null
    }
}

// Menjalankan aksi ke server lalu mengubah hasilnya menjadi StatusSimpan
suspend fun jalankanAksi(aksi: suspend () -> Response<*>): StatusSimpan = try {
    val respon = aksi()
    if (respon.isSuccessful) {
        StatusSimpan.Success
    } else {
        StatusSimpan.Error(pesanServer = ambilPesanError(respon.errorBody()?.string()))
    }
} catch (e: IOException) {
    StatusSimpan.Error(pesanRes = R.string.server_tidak_terhubung)
} catch (e: Exception) {
    StatusSimpan.Error()
}
