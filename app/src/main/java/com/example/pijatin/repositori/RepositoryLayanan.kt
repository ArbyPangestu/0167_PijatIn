package com.example.pijatin.repositori

import com.example.pijatin.apiservice.ServiceApiLayanan
import com.example.pijatin.modeldata.DataLayanan
import retrofit2.Response

interface RepositoryLayanan {
    suspend fun getDataLayanan(cari: String): List<DataLayanan>
    suspend fun postDataLayanan(dataLayanan: DataLayanan): Response<Void>
    suspend fun getSatuLayanan(id: Int): DataLayanan
    suspend fun editSatuLayanan(id: Int, dataLayanan: DataLayanan): Response<Void>
    suspend fun hapusSatuLayanan(id: Int): Response<Void>
}

class JaringanRepositoryLayanan(
    private val serviceApiLayanan: ServiceApiLayanan
) : RepositoryLayanan {

    override suspend fun getDataLayanan(cari: String): List<DataLayanan> =
        serviceApiLayanan.getLayanan(cari).data

    override suspend fun postDataLayanan(dataLayanan: DataLayanan): Response<Void> =
        serviceApiLayanan.postLayanan(dataLayanan)

    override suspend fun getSatuLayanan(id: Int): DataLayanan =
        serviceApiLayanan.getSatuLayanan(id).data

    override suspend fun editSatuLayanan(id: Int, dataLayanan: DataLayanan): Response<Void> =
        serviceApiLayanan.editSatuLayanan(id, dataLayanan)

    override suspend fun hapusSatuLayanan(id: Int): Response<Void> =
        serviceApiLayanan.hapusSatuLayanan(id)
}
