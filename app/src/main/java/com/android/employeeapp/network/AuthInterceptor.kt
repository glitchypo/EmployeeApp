package com.android.employeeapp.network



import android.content.Context
import com.android.employeeapp.util.SecureStorage
import okhttp3.Interceptor
import okhttp3.Response

/**
 * OkHttp Interceptor untuk injeksi otomatis header X-API-KEY & Bearer Token secara dinamis
 */
class AuthInterceptor(private val context: Context) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val requestBuilder = originalRequest.newBuilder()

        // Injeksi API Key wajib
        val apiKey = SecureStorage.getApiKey(context)
        requestBuilder.addHeader("X-API-KEY", apiKey)

        // Injeksi token jwt bearer jika tersedia di session storage lokal
        val token = SecureStorage.getToken(context)
        if (token.isNotEmpty()) {
            requestBuilder.addHeader("Authorization", "Bearer $token")
        }

        requestBuilder.addHeader("Content-Type", "application/json")

        val modifiedRequest = requestBuilder.build()
        val response = chain.proceed(modifiedRequest)

        // Sentralisasi handling HTTP 401 (Unauthorized/Expired Token)
        if (response.code == 401) {
            SecureStorage.clearAll(context)
        }

        return response
    }
}