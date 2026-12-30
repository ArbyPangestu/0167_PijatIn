package com.example.pijatin.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Data yang dikirim saat login
@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

// Data yang dikirim saat registrasi Pelanggan
@Serializable
data class RegisterRequest(
    val email: String,
    val password: String
)

// Refresh token untuk meminta access token baru dan untuk logout
@Serializable
data class RefreshRequest(
    @SerialName("refresh_token")
    val refreshToken: String
)

// Data token hasil login atau refresh
@Serializable
data class DataToken(
    @SerialName("access_token")
    val accessToken: String = "",
    @SerialName("refresh_token")
    val refreshToken: String = "",
    val pengguna: DataPengguna? = null
)
