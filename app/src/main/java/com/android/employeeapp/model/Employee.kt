package com.android.employeeapp.model

import com.google.gson.annotations.SerializedName

/**
 * Data class untuk merepresentasikan entitas Karyawan
 */
data class Employee(
    val id: Int = 0,
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val position: String = "",
    val department: String = "",
    val salary: Double = 0.0,
    @SerializedName("join_date")
    val joinDate: String = "",
    @SerializedName("is_active")
    val isActive: Int = 1,
    @SerializedName("created_at")
    val createdAt: String = ""
)