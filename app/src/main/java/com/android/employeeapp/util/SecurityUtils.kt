package com.android.employeeapp.util


import java.io.File

object SecurityUtils {
    // Daftar path binary standar indikator device telah di-root
    private val ROOT_INDICATORS = listOf(
        "/system/app/Superuser.apk",
        "/system/app/SuperSU.apk",
        "/system/bin/su",
        "/system/xbin/su",
        "/sbin/su",
        "/data/local/su",
        "/data/local/bin/su",
        "/system/sd/xbin/su",
        "/system/bin/failsafe/su"
    )

    /**
     * Mendeteksi status modifikasi OS root menggunakan dual-checking mechanism
     */
    fun isDeviceRooted(): Boolean {
        // Method 1: Pengecekan manifestasi file indicator su binary
        for (path in ROOT_INDICATORS) {
            if (File(path).exists()) return true
        }

        // Method 2: Eksekusi low-level sub-process command terminal shell 'which su'
        return try {
            val process = Runtime.getRuntime().exec(arrayOf("/system/xbin/which", "su"))
            val exitCode = process.waitFor()
            exitCode == 0
        } catch (e: Exception) {
            false
        }
    }
}