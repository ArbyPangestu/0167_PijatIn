package com.example.pijatin.apiservice

import com.example.pijatin.modeldata.AlamatRequest
import com.example.pijatin.modeldata.DataPesanan
import com.example.pijatin.modeldata.PesananRequest
import com.example.pijatin.modeldata.ResponseData
import com.example.pijatin.modeldata.StatusRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

// Endpoint pesanan (Pelanggan dan Admin)
interface ServiceApiPesanan {

    // Riwayat pesanan milik Pelanggan
    @GET("pesanan/saya")
    suspend fun getPesananSaya(
        @Query("cari") cari: String,
        @Query("status") status: String?
    ): ResponseData<List<DataPesanan>>

    // Seluruh pesanan untuk Admin
    @GET("pesanan")
    suspend fun getPesanan(
        @Query("cari") cari: String,
        @Query("tanggal") tanggal: String?,
        @Query("status") status: String?
    ): ResponseData<List<DataPesanan>>

    // Detail pesanan
    @GET("pesanan/{id}")
    suspend fun getSatuPesanan(@Path("id") id: Int): ResponseData<DataPesanan>

    // Buat pesanan (Pelanggan)
    @POST("pesanan")
    suspend fun postPesanan(@Body pesananRequest: PesananRequest): Response<ResponseData<DataPesanan>>

    // Ubah alamat pesanan (Pelanggan)
    @PUT("pesanan/{id}")
    suspend fun editAlamatPesanan(
        @Path("id") id: Int,
        @Body alamatRequest: AlamatRequest
    ): Response<Void>

    // Batalkan pesanan (Pelanggan)
    @PATCH("pesanan/{id}/batal")
    suspend fun batalPesanan(@Path("id") id: Int): Response<Void>

    // Ubah status pesanan (Admin)
    @PATCH("pesanan/{id}/status")
    suspend fun ubahStatusPesanan(
        @Path("id") id: Int,
        @Body statusRequest: StatusRequest
    ): Response<Void>

    // Hapus pesanan (Admin)
    @DELETE("pesanan/{id}")
    suspend fun hapusSatuPesanan(@Path("id") id: Int): Response<Void>
}
