package com.example.pijatin.repositori

import android.app.Application
import android.content.Context
import com.example.pijatin.BuildConfig
import com.example.pijatin.apiservice.ServiceApiAuth
import com.example.pijatin.apiservice.ServiceApiJadwal
import com.example.pijatin.apiservice.ServiceApiLayanan
import com.example.pijatin.apiservice.ServiceApiPengguna
import com.example.pijatin.apiservice.ServiceApiPesanan
import com.example.pijatin.apiservice.ServiceApiTerapis
import com.example.pijatin.modeldata.RefreshRequest
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit

interface ContainerApp {
    val sesiLogin: SesiLogin
    val repositoryAuth: RepositoryAuth
    val repositoryLayanan: RepositoryLayanan
    val repositoryTerapis: RepositoryTerapis
    val repositoryJadwal: RepositoryJadwal
    val repositoryPesanan: RepositoryPesanan
    val repositoryPengguna: RepositoryPengguna
    val repositoryBukti: RepositoryBukti
}

class DefaultContainerApp(context: Context) : ContainerApp {

    // Alamat backend diambil dari build.gradle.kts
    private val baseurl = BuildConfig.BASE_URL

    override val sesiLogin = SesiLogin(context)

    // Mencatat isi request dan response di Logcat hanya saat debug
    private val logging = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) {
            HttpLoggingInterceptor.Level.BODY
        } else {
            HttpLoggingInterceptor.Level.NONE
        }
    }

    // Menyisipkan access token pada header Authorization setiap request
    private val sisipToken = Interceptor { chain ->
        val token = runBlocking { sesiLogin.ambilAccessToken() }
        val request = if (token.isNotBlank()) {
            chain.request().newBuilder().header(HEADER_AUTH, "$BEARER $token").build()
        } else {
            chain.request()
        }
        chain.proceed(request)
    }

    // Jika server membalas 401, minta access token baru lalu ulangi request sekali
    private val perbaruiToken = object : Authenticator {
        override fun authenticate(route: Route?, response: Response): Request? {
            val path = response.request.url.encodedPath
            val tanpaPerbarui = ENDPOINT_TANPA_PERBARUI.any { path.endsWith(it) }
            if (tanpaPerbarui || response.priorResponse != null) return null

            return runBlocking {
                val tokenBaru = try {
                    val respon = serviceApiAuth.refresh(RefreshRequest(sesiLogin.ambilRefreshToken()))
                    if (respon.isSuccessful) respon.body()?.data?.accessToken else null
                } catch (e: Exception) {
                    null
                }

                if (tokenBaru.isNullOrBlank()) {
                    // Refresh token tidak berlaku, sesi dihapus sehingga aplikasi kembali ke Login
                    sesiLogin.hapusSesi()
                    null
                } else {
                    sesiLogin.simpanAccessToken(tokenBaru)
                    response.request.newBuilder().header(HEADER_AUTH, "$BEARER $tokenBaru").build()
                }
            }
        }
    }

    private val klien = OkHttpClient.Builder()
        .addInterceptor(sisipToken)
        .addInterceptor(logging)
        .authenticator(perbaruiToken)
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(baseurl)
        .addConverterFactory(
            Json {
                ignoreUnknownKeys = true
                prettyPrint = true
                isLenient = true
            }.asConverterFactory("application/json".toMediaType())
        )
        .client(klien)
        .build()

    private val serviceApiAuth: ServiceApiAuth by lazy {
        retrofit.create(ServiceApiAuth::class.java)
    }

    private val serviceApiLayanan: ServiceApiLayanan by lazy {
        retrofit.create(ServiceApiLayanan::class.java)
    }

    private val serviceApiTerapis: ServiceApiTerapis by lazy {
        retrofit.create(ServiceApiTerapis::class.java)
    }

    private val serviceApiJadwal: ServiceApiJadwal by lazy {
        retrofit.create(ServiceApiJadwal::class.java)
    }

    private val serviceApiPesanan: ServiceApiPesanan by lazy {
        retrofit.create(ServiceApiPesanan::class.java)
    }

    private val serviceApiPengguna: ServiceApiPengguna by lazy {
        retrofit.create(ServiceApiPengguna::class.java)
    }

    override val repositoryAuth: RepositoryAuth by lazy {
        JaringanRepositoryAuth(serviceApiAuth, sesiLogin)
    }

    override val repositoryLayanan: RepositoryLayanan by lazy {
        JaringanRepositoryLayanan(serviceApiLayanan)
    }

    override val repositoryTerapis: RepositoryTerapis by lazy {
        JaringanRepositoryTerapis(serviceApiTerapis)
    }

    override val repositoryJadwal: RepositoryJadwal by lazy {
        JaringanRepositoryJadwal(serviceApiJadwal)
    }

    override val repositoryPesanan: RepositoryPesanan by lazy {
        JaringanRepositoryPesanan(serviceApiPesanan)
    }

    override val repositoryPengguna: RepositoryPengguna by lazy {
        JaringanRepositoryPengguna(serviceApiPengguna)
    }

    // Berkas bukti pesanan disimpan di penyimpanan internal aplikasi
    override val repositoryBukti: RepositoryBukti by lazy {
        PenyimpananRepositoryBukti(context)
    }

    // Nama header dan endpoint yang tidak memicu pembaruan token
    private companion object {
        const val HEADER_AUTH = "Authorization"
        const val BEARER = "Bearer"
        val ENDPOINT_TANPA_PERBARUI = listOf("auth/login", "auth/register", "auth/refresh")
    }
}

// Class aplikasi, didaftarkan di AndroidManifest
class AplikasiPijatIn : Application() {
    lateinit var container: ContainerApp

    override fun onCreate() {
        super.onCreate()
        this.container = DefaultContainerApp(this)
    }
}
