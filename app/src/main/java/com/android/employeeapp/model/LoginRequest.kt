package com.android.employeeapp.model

/**
 * Data class untuk request body authentication login endpoint
 */
data class LoginRequest(
    val email: String,
    val password: String
)