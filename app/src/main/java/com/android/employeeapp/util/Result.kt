package com.android.employeeapp.util

/**
 * Sealed class untuk membungkus State data asinkronus (L/S/E Pattern)
 */
sealed class Result<out T> {
    object Loading : Result<Nothing>()
    data class Success<out T>(val data: T) : Result<T>()
    data class Error(val message: String, val code: Int = -1) : Result<Nothing>()
}