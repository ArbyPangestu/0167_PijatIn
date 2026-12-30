package com.example.pijatin.apiservice

import com.example.pijatin.modeldata.DataTerapis
import com.example.pijatin.modeldata.ResponseData
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

// Endpoint terapis (khusus Admin)
interface ServiceApiTerapis {

    // Daftar terapis, filter yang bernilai null tidak dikirim
    @GET("terapis")
    suspend fun getTerapis(
        @Query("cari") cari: String,
        @Query("gender") gender: String?,
        @Query("status") status: String?
    ): ResponseData<List<DataTerapis>>

    // Tambah terapis
    @POST("terapis")
    suspend fun postTerapis(@Body dataTerapis: DataTerapis): Response<Void>

    // Ambil satu terapis
    @GET("terapis/{id}")
    suspend fun getSatuTerapis(@Path("id") id: Int): ResponseData<DataTerapis>

    // Ubah terapis
    @PUT("terapis/{id}")
    suspend fun editSatuTerapis(
        @Path("id") id: Int,
        @Body dataTerapis: DataTerapis
    ): Response<Void>

    // Hapus terapis
    @DELETE("terapis/{id}")
    suspend fun hapusSatuTerapis(@Path("id") id: Int): Response<Void>
}
