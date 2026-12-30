package com.example.pijatin.repositori

import com.example.pijatin.apiservice.ServiceApiPengguna
import com.example.pijatin.modeldata.DataDiriRequest
import com.example.pijatin.modeldata.DataPengguna
import com.example.pijatin.modeldata.TambahPenggunaRequest
import retrofit2.Response

interface RepositoryPengguna {
    suspend fun getDataPengguna(cari: String, role: String?): List<DataPengguna>
    suspend fun postDataPengguna(tambahPenggunaRequest: TambahPenggunaRequest): Response<Void>
    suspend fun getSatuPengguna(id: Int): DataPengguna
    suspend fun editSatuPengguna(id: Int, dataDiriRequest: DataDiriRequest): Response<Void>
    suspend fun hapusSatuPengguna(id: Int): Response<Void>
    suspend fun getProfil(): DataPengguna
    suspend fun editProfil(dataDiriRequest: DataDiriRequest): Response<Void>
}

class JaringanRepositoryPengguna(
    private val serviceApiPengguna: ServiceApiPengguna
) : RepositoryPengguna {

    override suspend fun getDataPengguna(cari: String, role: String?): List<DataPengguna> =
        serviceApiPengguna.getPengguna(cari, role).data

    override suspend fun postDataPengguna(tambahPenggunaRequest: TambahPenggunaRequest): Response<Void> =
        serviceApiPengguna.postPengguna(tambahPenggunaRequest)

    override suspend fun getSatuPengguna(id: Int): DataPengguna =
        serviceApiPengguna.getSatuPengguna(id).data

    override suspend fun editSatuPengguna(id: Int, dataDiriRequest: DataDiriRequest): Response<Void> =
        serviceApiPengguna.editSatuPengguna(id, dataDiriRequest)

    override suspend fun hapusSatuPengguna(id: Int): Response<Void> =
        serviceApiPengguna.hapusSatuPengguna(id)

    override suspend fun getProfil(): DataPengguna = serviceApiPengguna.getProfil().data

    override suspend fun editProfil(dataDiriRequest: DataDiriRequest): Response<Void> =
        serviceApiPengguna.editProfil(dataDiriRequest)
}
