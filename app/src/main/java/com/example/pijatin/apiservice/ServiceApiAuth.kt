package com.example.pijatin.apiservice

import com.example.pijatin.modeldata.DataPengguna
import com.example.pijatin.modeldata.DataToken
import com.example.pijatin.modeldata.LoginRequest
import com.example.pijatin.modeldata.RefreshRequest
import com.example.pijatin.modeldata.RegisterRequest
import com.example.pijatin.modeldata.ResponseData
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

// Endpoint autentikasi
interface ServiceApiAuth {

    // Login, menghasilkan access token dan refresh token
    @POST("auth/login")
    suspend fun login(@Body loginRequest: LoginRequest): Response<ResponseData<DataToken>>

    // Registrasi akun Pelanggan
    @POST("auth/register")
    suspend fun register(@Body registerRequest: RegisterRequest): Response<Void>

    // Access token baru dari refresh token
    @POST("auth/refresh")
    suspend fun refresh(@Body refreshRequest: RefreshRequest): Response<ResponseData<DataToken>>

    // Data akun yang sedang login
    @GET("auth/profil")
    suspend fun getAkun(): ResponseData<DataPengguna>

    // Menghapus refresh token di server
    @POST("auth/logout")
    suspend fun logout(@Body refreshRequest: RefreshRequest): Response<Void>
}
