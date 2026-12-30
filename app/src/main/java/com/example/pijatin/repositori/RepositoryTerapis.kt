package com.example.pijatin.repositori

import com.example.pijatin.apiservice.ServiceApiTerapis
import com.example.pijatin.modeldata.DataTerapis
import retrofit2.Response

interface RepositoryTerapis {
    suspend fun getDataTerapis(cari: String, gender: String?, status: String?): List<DataTerapis>
    suspend fun postDataTerapis(dataTerapis: DataTerapis): Response<Void>
    suspend fun getSatuTerapis(id: Int): DataTerapis
    suspend fun editSatuTerapis(id: Int, dataTerapis: DataTerapis): Response<Void>
    suspend fun hapusSatuTerapis(id: Int): Response<Void>
}

class JaringanRepositoryTerapis(
    private val serviceApiTerapis: ServiceApiTerapis
) : RepositoryTerapis {

    override suspend fun getDataTerapis(cari: String, gender: String?, status: String?): List<DataTerapis> =
        serviceApiTerapis.getTerapis(cari, gender, status).data

    override suspend fun postDataTerapis(dataTerapis: DataTerapis): Response<Void> =
        serviceApiTerapis.postTerapis(dataTerapis)

    override suspend fun getSatuTerapis(id: Int): DataTerapis =
        serviceApiTerapis.getSatuTerapis(id).data

    override suspend fun editSatuTerapis(id: Int, dataTerapis: DataTerapis): Response<Void> =
        serviceApiTerapis.editSatuTerapis(id, dataTerapis)

    override suspend fun hapusSatuTerapis(id: Int): Response<Void> =
        serviceApiTerapis.hapusSatuTerapis(id)
}
