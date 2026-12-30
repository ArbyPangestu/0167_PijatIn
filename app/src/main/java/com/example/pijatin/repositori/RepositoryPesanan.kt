package com.example.pijatin.repositori

import com.example.pijatin.apiservice.ServiceApiPesanan
import com.example.pijatin.modeldata.AlamatRequest
import com.example.pijatin.modeldata.DataPesanan
import com.example.pijatin.modeldata.PesananRequest
import com.example.pijatin.modeldata.ResponseData
import com.example.pijatin.modeldata.StatusRequest
import retrofit2.Response

interface RepositoryPesanan {
    suspend fun getPesananSaya(cari: String, status: String?): List<DataPesanan>
    suspend fun getDataPesanan(cari: String, tanggal: String?, status: String?): List<DataPesanan>
    suspend fun getSatuPesanan(id: Int): DataPesanan
    suspend fun postPesanan(pesananRequest: PesananRequest): Response<ResponseData<DataPesanan>>
    suspend fun editAlamatPesanan(id: Int, alamatRequest: AlamatRequest): Response<Void>
    suspend fun batalPesanan(id: Int): Response<Void>
    suspend fun ubahStatusPesanan(id: Int, status: String): Response<Void>
    suspend fun hapusSatuPesanan(id: Int): Response<Void>
}

class JaringanRepositoryPesanan(
    private val serviceApiPesanan: ServiceApiPesanan
) : RepositoryPesanan {

    override suspend fun getPesananSaya(cari: String, status: String?): List<DataPesanan> =
        serviceApiPesanan.getPesananSaya(cari, status).data

    override suspend fun getDataPesanan(cari: String, tanggal: String?, status: String?): List<DataPesanan> =
        serviceApiPesanan.getPesanan(cari, tanggal, status).data

    override suspend fun getSatuPesanan(id: Int): DataPesanan =
        serviceApiPesanan.getSatuPesanan(id).data

    override suspend fun postPesanan(pesananRequest: PesananRequest): Response<ResponseData<DataPesanan>> =
        serviceApiPesanan.postPesanan(pesananRequest)

    override suspend fun editAlamatPesanan(id: Int, alamatRequest: AlamatRequest): Response<Void> =
        serviceApiPesanan.editAlamatPesanan(id, alamatRequest)

    override suspend fun batalPesanan(id: Int): Response<Void> =
        serviceApiPesanan.batalPesanan(id)

    override suspend fun ubahStatusPesanan(id: Int, status: String): Response<Void> =
        serviceApiPesanan.ubahStatusPesanan(id, StatusRequest(status))

    override suspend fun hapusSatuPesanan(id: Int): Response<Void> =
        serviceApiPesanan.hapusSatuPesanan(id)
}
