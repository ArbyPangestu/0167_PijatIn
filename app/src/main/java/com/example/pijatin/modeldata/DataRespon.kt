package com.example.pijatin.modeldata

import kotlinx.serialization.Serializable

// Bentuk respons backend: { success, message, data }
@Serializable
data class ResponseData<T>(
    val success: Boolean = false,
    val message: String = "",
    val data: T
)

// Respons error dari backend: { success: false, message, data: null }
@Serializable
data class PesanError(
    val message: String = ""
)
