package com.android.employeeapp.model

import com.google.gson.annotations.SerializedName

/**
 * Data class payload kembalian server ketika login sukses
 */
data class LoginData(
    val token: String,
    val name: String,
    val role: String,
    @SerializedName("expires_at")
    val expiresAt: String
)