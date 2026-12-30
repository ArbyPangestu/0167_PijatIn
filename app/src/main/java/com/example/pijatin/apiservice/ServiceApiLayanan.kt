package com.example.pijatin.apiservice

import com.example.pijatin.modeldata.DataLayanan
import com.example.pijatin.modeldata.ResponseData
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

// Endpoint layanan, token dikirim otomatis oleh interceptor
interface ServiceApiLayanan {

    // Daftar dan pencarian layanan
    @GET("layanan")
    suspend fun getLayanan(@Query("cari") cari: String): ResponseData<List<DataLayanan>>

    // Tambah layanan
    @POST("layanan")
    suspend fun postLayanan(@Body dataLayanan: DataLayanan): Response<Void>

    // Ambil satu layanan
    @GET("layanan/{id}")
    suspend fun getSatuLayanan(@Path("id") id: Int): ResponseData<DataLayanan>

    // Ubah layanan
    @PUT("layanan/{id}")
    suspend fun editSatuLayanan(
        @Path("id") id: Int,
        @Body dataLayanan: DataLayanan
    ): Response<Void>

    // Hapus layanan
    @DELETE("layanan/{id}")
    suspend fun hapusSatuLayanan(@Path("id") id: Int): Response<Void>
}
