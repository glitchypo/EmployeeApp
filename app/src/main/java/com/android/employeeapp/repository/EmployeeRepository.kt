package com.android.employeeapp.repository


import android.content.Context
import com.android.employeeapp.model.ApiResponse
import com.android.employeeapp.model.Employee
import com.android.employeeapp.network.RetrofitClient
import com.android.employeeapp.util.Result
import com.android.employeeapp.util.SecureStorage
import retrofit2.HttpException
import java.io.IOException

class EmployeeRepository(private val context: Context) {

    private suspend fun <T> safeApiCall(block: suspend () -> ApiResponse<T>): Result<T> {
        return try {
            if (SecureStorage.isTokenExpired(context)) {
                return Result.Error("Sesi telah berakhir, silakan login ulang", 401)
            }
            val response = block()
            if (response.success && response.data != null) {
                Result.Success(response.data)
            } else {
                Result.Error(response.message.ifEmpty { "Terjadi kesalahan" })
            }
        } catch (e: IOException) {
            Result.Error("Tidak ada koneksi internet. Periksa koneksi Anda.")
        } catch (e: HttpException) {
            val errorMsg = when (e.code()) {
                401 -> "Sesi habis, silakan login ulang"
                404 -> "Data tidak ditemukan"
                409 -> "Email sudah terdaftar"
                else -> "HTTP Error: ${e.code()}"
            }
            Result.Error(errorMsg, e.code())
        } catch (e: Exception) {
            Result.Error(e.message ?: "Terjadi kesalahan")
        }
    }

    suspend fun getAllEmployees(search: String, department: String): Result<List<Employee>> {
        val filterDept = if (department == "Semua") "" else department
        return safeApiCall {
            RetrofitClient.getInstance(context).getEmployees(search, filterDept)
        }
    }

    suspend fun getEmployeeById(id: Int): Result<Employee> {
        return safeApiCall {
            RetrofitClient.getInstance(context).getEmployee(id)
        }
    }

    suspend fun createEmployee(employee: Employee): Result<Map<String, Int>> {
        return safeApiCall {
            RetrofitClient.getInstance(context).createEmployee(employee)
        }
    }

    suspend fun updateEmployee(id: Int, employee: Employee): Result<Unit> {
        return safeApiCall {
            RetrofitClient.getInstance(context).updateEmployee(id, employee)
        }
    }

    suspend fun deleteEmployee(id: Int): Result<Unit> {
        return safeApiCall {
            RetrofitClient.getInstance(context).deleteEmployee(id)
        }
    }
}