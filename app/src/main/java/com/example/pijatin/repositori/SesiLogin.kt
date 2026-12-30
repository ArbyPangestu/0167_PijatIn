package com.example.pijatin.repositori

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// File DataStore tempat sesi login disimpan
private val Context.dataStoreSesi: DataStore<Preferences> by preferencesDataStore(name = "sesi_login")

// Menyimpan access token, refresh token, peran, dan id pengguna di Jetpack DataStore
class SesiLogin(private val context: Context) {

    private object Kunci {
        val ACCESS_TOKEN = stringPreferencesKey("access_token")
        val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        val PERAN = stringPreferencesKey("peran")
        val ID_PENGGUNA = intPreferencesKey("id_pengguna")
    }

    // true selama access token masih tersimpan
    val adaSesi: Flow<Boolean> = context.dataStoreSesi.data.map { data ->
        !data[Kunci.ACCESS_TOKEN].isNullOrBlank()
    }

    // Menyimpan sesi setelah login berhasil
    suspend fun simpanSesi(accessToken: String, refreshToken: String, peran: String, idPengguna: Int) {
        context.dataStoreSesi.edit { data ->
            data[Kunci.ACCESS_TOKEN] = accessToken
            data[Kunci.REFRESH_TOKEN] = refreshToken
            data[Kunci.PERAN] = peran
            data[Kunci.ID_PENGGUNA] = idPengguna
        }
    }

    // Mengganti access token setelah diperbarui dengan refresh token
    suspend fun simpanAccessToken(accessToken: String) {
        context.dataStoreSesi.edit { data -> data[Kunci.ACCESS_TOKEN] = accessToken }
    }

    suspend fun ambilAccessToken(): String = context.dataStoreSesi.data.first()[Kunci.ACCESS_TOKEN] ?: ""

    suspend fun ambilRefreshToken(): String = context.dataStoreSesi.data.first()[Kunci.REFRESH_TOKEN] ?: ""

    suspend fun ambilPeran(): String = context.dataStoreSesi.data.first()[Kunci.PERAN] ?: ""

    suspend fun ambilIdPengguna(): Int = context.dataStoreSesi.data.first()[Kunci.ID_PENGGUNA] ?: 0

    // Menghapus seluruh sesi (logout atau refresh token tidak berlaku)
    suspend fun hapusSesi() {
        context.dataStoreSesi.edit { data -> data.clear() }
    }
}
