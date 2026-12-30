package com.example.pijatin.apiservice

import com.example.pijatin.modeldata.DataJadwal
import com.example.pijatin.modeldata.JadwalRequest
import com.example.pijatin.modeldata.ResponseData
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

// Endpoint jadwal (kelola: Admin, jadwal tersedia: Pelanggan)
interface ServiceApiJadwal {

    // Seluruh jadwal untuk Admin
    @GET("jadwal")
    suspend fun getJadwal(
        @Query("tanggal") tanggal: String?,
        @Query("gender") gender: String?,
        @Query("status") status: String?
    ): ResponseData<List<DataJadwal>>

    // Jadwal tersedia untuk Pelanggan
    @GET("jadwal/tersedia")
    suspend fun getJadwalTersedia(
        @Query("tanggal") tanggal: String?,
        @Query("gender") gender: String?
    ): ResponseData<List<DataJadwal>>

    // Tambah jadwal
    @POST("jadwal")
    suspend fun postJadwal(@Body jadwalRequest: JadwalRequest): Response<Void>

    // Ambil satu jadwal
    @GET("jadwal/{id}")
    suspend fun getSatuJadwal(@Path("id") id: Int): ResponseData<DataJadwal>

    // Ubah jadwal
    @PUT("jadwal/{id}")
    suspend fun editSatuJadwal(
        @Path("id") id: Int,
        @Body jadwalRequest: JadwalRequest
    ): Response<Void>

    // Hapus jadwal
    @DELETE("jadwal/{id}")
    suspend fun hapusSatuJadwal(@Path("id") id: Int): Response<Void>
}
