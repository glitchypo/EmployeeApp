package com.android.employeeapp.util


import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Object Singleton enkripsi lokal SharedPreferences via Android Keystore (Tee/Hsm)
 */
object SecureStorage {
    private const val PREFS_NAME = "secure_employee_prefs"

    private const val KEY_API_KEY = "api_key"
    private const val KEY_TOKEN = "auth_token"
    private const val KEY_USERNAME = "username"
    private const val KEY_ROLE = "user_role"
    private const val KEY_TOKEN_EXP = "token_exp"

    private const val DEFAULT_API_KEY = "EmpApp_SecureKey_2024_XYZ789"

    private fun getEncryptedPrefs(ctx: Context): SharedPreferences {
        val masterKey = MasterKey.Builder(ctx)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        return EncryptedSharedPreferences.create(
            ctx,
            PREFS_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    fun getApiKey(ctx: Context): String {
        val prefs = getEncryptedPrefs(ctx)
        val storedKey = prefs.getString(KEY_API_KEY, null)
        if (storedKey.isNullOrEmpty()) {
            prefs.edit().putString(KEY_API_KEY, DEFAULT_API_KEY).apply()
            return DEFAULT_API_KEY
        }
        return storedKey
    }

    fun saveToken(ctx: Context, token: String) {
        getEncryptedPrefs(ctx).edit().putString(KEY_TOKEN, token).apply()
    }

    fun getToken(ctx: Context): String {
        return getEncryptedPrefs(ctx).getString(KEY_TOKEN, "") ?: ""
    }

    fun saveUserInfo(ctx: Context, name: String, role: String) {
        getEncryptedPrefs(ctx).edit().apply {
            putString(KEY_USERNAME, name)
            putString(KEY_ROLE, role)
        }.apply()
    }

    fun getUsername(ctx: Context): String {
        return getEncryptedPrefs(ctx).getString(KEY_USERNAME, "User") ?: "User"
    }

    fun saveTokenExp(ctx: Context, exp: String) {
        getEncryptedPrefs(ctx).edit().putString(KEY_TOKEN_EXP, exp).apply()
    }

    fun isLoggedIn(ctx: Context): Boolean {
        val token = getToken(ctx)
        return token.isNotEmpty() && !isTokenExpired(ctx)
    }

    fun isTokenExpired(ctx: Context): Boolean {
        val expStr = getEncryptedPrefs(ctx).getString(KEY_TOKEN_EXP, null) ?: return true
        return try {
            val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
            val expTime = LocalDateTime.parse(expStr, formatter)
            val now = LocalDateTime.now()
            now.isAfter(expTime)
        } catch (e: Exception) {
            true // jika parsing gagal, amankan dengan menganggap expired
        }
    }

    fun clearAll(ctx: Context) {
        getEncryptedPrefs(ctx).edit().clear().apply()
    }
}