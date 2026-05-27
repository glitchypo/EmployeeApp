package com.android.employeeapp.model

import com.google.gson.annotations.SerializedName

/**
 * Data class generik wrapper dari format standard response server API
 */
data class ApiResponse<T>(
    @SerializedName("success")
    val success: Boolean = false,
    @SerializedName("message")
    val message: String = "",
    @SerializedName("data")
    val data: T? = null
)