package com.example.pijatin.repositori

import com.example.pijatin.apiservice.ServiceApiAuth
import com.example.pijatin.modeldata.DataPengguna
import com.example.pijatin.modeldata.DataToken
import com.example.pijatin.modeldata.LoginRequest
import com.example.pijatin.modeldata.RefreshRequest
import com.example.pijatin.modeldata.RegisterRequest
import com.example.pijatin.modeldata.ResponseData
import retrofit2.Response

interface RepositoryAuth {
    suspend fun login(email: String, password: String): Response<ResponseData<DataToken>>
    suspend fun register(email: String, password: String): Response<Void>
    suspend fun getAkun(): DataPengguna
    suspend fun logout()
    suspend fun adaTokenTersimpan(): Boolean
    suspend fun ambilPeranTersimpan(): String
}

class JaringanRepositoryAuth(
    private val serviceApiAuth: ServiceApiAuth,
    private val sesiLogin: SesiLogin
) : RepositoryAuth {

    // Simpan token dan peran jika login berhasil
    override suspend fun login(email: String, password: String): Response<ResponseData<DataToken>> {
        val respon = serviceApiAuth.login(LoginRequest(email = email, password = password))
        val token = respon.body()?.data
        if (respon.isSuccessful && token != null) {
            sesiLogin.simpanSesi(
                accessToken = token.accessToken,
                refreshToken = token.refreshToken,
                peran = token.pengguna?.role ?: "",
                idPengguna = token.pengguna?.id ?: 0
            )
        }
        return respon
    }

    override suspend fun register(email: String, password: String): Response<Void> =
        serviceApiAuth.register(RegisterRequest(email = email, password = password))

    override suspend fun getAkun(): DataPengguna = serviceApiAuth.getAkun().data

    // Hapus refresh token di server, lalu hapus sesi di perangkat walaupun server tidak terhubung
    override suspend fun logout() {
        try {
            serviceApiAuth.logout(RefreshRequest(sesiLogin.ambilRefreshToken()))
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            sesiLogin.hapusSesi()
        }
    }

    override suspend fun adaTokenTersimpan(): Boolean = sesiLogin.ambilAccessToken().isNotBlank()

    override suspend fun ambilPeranTersimpan(): String = sesiLogin.ambilPeran()
}
