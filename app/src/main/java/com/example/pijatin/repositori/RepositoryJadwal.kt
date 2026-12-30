package com.example.pijatin.repositori

import com.example.pijatin.apiservice.ServiceApiJadwal
import com.example.pijatin.modeldata.DataJadwal
import com.example.pijatin.modeldata.JadwalRequest
import retrofit2.Response

interface RepositoryJadwal {
    suspend fun getDataJadwal(tanggal: String?, gender: String?, status: String?): List<DataJadwal>
    suspend fun getJadwalTersedia(tanggal: String?, gender: String?): List<DataJadwal>
    suspend fun postDataJadwal(jadwalRequest: JadwalRequest): Response<Void>
    suspend fun getSatuJadwal(id: Int): DataJadwal
    suspend fun editSatuJadwal(id: Int, jadwalRequest: JadwalRequest): Response<Void>
    suspend fun hapusSatuJadwal(id: Int): Response<Void>
}

class JaringanRepositoryJadwal(
    private val serviceApiJadwal: ServiceApiJadwal
) : RepositoryJadwal {

    override suspend fun getDataJadwal(tanggal: String?, gender: String?, status: String?): List<DataJadwal> =
        serviceApiJadwal.getJadwal(tanggal, gender, status).data

    override suspend fun getJadwalTersedia(tanggal: String?, gender: String?): List<DataJadwal> =
        serviceApiJadwal.getJadwalTersedia(tanggal, gender).data

    override suspend fun postDataJadwal(jadwalRequest: JadwalRequest): Response<Void> =
        serviceApiJadwal.postJadwal(jadwalRequest)

    override suspend fun getSatuJadwal(id: Int): DataJadwal =
        serviceApiJadwal.getSatuJadwal(id).data

    override suspend fun editSatuJadwal(id: Int, jadwalRequest: JadwalRequest): Response<Void> =
        serviceApiJadwal.editSatuJadwal(id, jadwalRequest)

    override suspend fun hapusSatuJadwal(id: Int): Response<Void> =
        serviceApiJadwal.hapusSatuJadwal(id)
}
