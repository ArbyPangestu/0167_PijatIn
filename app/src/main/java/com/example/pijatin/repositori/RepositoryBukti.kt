package com.example.pijatin.repositori

import android.content.Context
import com.example.pijatin.modeldata.DataBukti
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

// Simpan dan baca berkas bukti pesanan (.txt) di internal storage, tanpa REST API (REQ-61 sampai 66)
interface RepositoryBukti {
    suspend fun simpanBukti(idPesanan: Int, isi: String)
    suspend fun getDaftarBukti(): List<DataBukti>
    suspend fun bacaBukti(namaBerkas: String): String
}

class PenyimpananRepositoryBukti(private val context: Context) : RepositoryBukti {

    // Nama berkas: bukti_pesanan_[nomor pesanan].txt, ditimpa jika sudah ada (REQ-63)
    override suspend fun simpanBukti(idPesanan: Int, isi: String) = withContext(Dispatchers.IO) {
        File(context.filesDir, "$AWALAN_BERKAS$idPesanan$AKHIRAN_BERKAS").writeText(isi)
    }

    // Daftar berkas bukti, yang terbaru di atas
    override suspend fun getDaftarBukti(): List<DataBukti> = withContext(Dispatchers.IO) {
        val berkas = context.filesDir.listFiles() ?: arrayOf()
        berkas.filter { it.isFile && POLA_BERKAS.matches(it.name) }
            .sortedByDescending { it.lastModified() }
            .map { DataBukti(namaBerkas = it.name, terakhirDiubah = it.lastModified()) }
    }

    // Nama berkas diperiksa agar hanya berkas bukti yang dapat dibaca
    override suspend fun bacaBukti(namaBerkas: String): String = withContext(Dispatchers.IO) {
        require(POLA_BERKAS.matches(namaBerkas))
        File(context.filesDir, namaBerkas).readText()
    }

    private companion object {
        const val AWALAN_BERKAS = "bukti_pesanan_"
        const val AKHIRAN_BERKAS = ".txt"
        val POLA_BERKAS = Regex("^${AWALAN_BERKAS}[0-9]+\\$AKHIRAN_BERKAS$")
    }
}
