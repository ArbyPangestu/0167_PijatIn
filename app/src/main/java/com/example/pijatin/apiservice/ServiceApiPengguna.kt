package com.example.pijatin.apiservice

import com.example.pijatin.modeldata.DataDiriRequest
import com.example.pijatin.modeldata.DataPengguna
import com.example.pijatin.modeldata.ResponseData
import com.example.pijatin.modeldata.TambahPenggunaRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

// Endpoint kelola pengguna (Admin) dan profil (Pelanggan)
interface ServiceApiPengguna {

    // Daftar pengguna
    @GET("pengguna")
    suspend fun getPengguna(
        @Query("cari") cari: String,
        @Query("role") role: String?
    ): ResponseData<List<DataPengguna>>

    // Tambah akun
    @POST("pengguna")
    suspend fun postPengguna(@Body tambahPenggunaRequest: TambahPenggunaRequest): Response<Void>

    // Ambil satu pengguna
    @GET("pengguna/{id}")
    suspend fun getSatuPengguna(@Path("id") id: Int): ResponseData<DataPengguna>

    // Ubah data diri pengguna
    @PUT("pengguna/{id}")
    suspend fun editSatuPengguna(
        @Path("id") id: Int,
        @Body dataDiriRequest: DataDiriRequest
    ): Response<Void>

    // Hapus pengguna
    @DELETE("pengguna/{id}")
    suspend fun hapusSatuPengguna(@Path("id") id: Int): Response<Void>

    // Profil Pelanggan yang sedang login
    @GET("profil")
    suspend fun getProfil(): ResponseData<DataPengguna>

    // Ubah profil Pelanggan
    @PUT("profil")
    suspend fun editProfil(@Body dataDiriRequest: DataDiriRequest): Response<Void>
}
