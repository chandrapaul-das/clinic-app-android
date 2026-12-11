package com.example.clinic_app.data.repository

import com.example.clinic_app.data.api.RetrofitClient
import com.example.clinic_app.data.model.*

class AuthRepository {

    private val api = RetrofitClient.getApiService()

    suspend fun registerTenant(request: RegisterTenantRequest): Result<AuthResponse> {
        return try {
            val response = api.registerTenant(request)
            if (response.isSuccessful && response.body() != null) {
                val authRes = response.body()!!
                RetrofitClient.saveToken(authRes.token)
                Result.success(authRes)
            } else {
                Result.failure(Exception(response.errorBody()?.string() ?: "Registration failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun login(request: LoginRequest): Result<AuthResponse> {
        return try {
            val response = api.login(request)
            if (response.isSuccessful && response.body() != null) {
                val authRes = response.body()!!
                RetrofitClient.saveToken(authRes.token)
                Result.success(authRes)
            } else {
                Result.failure(Exception("Invalid credentials or server error"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getCurrentUser(): Result<AuthResponse> {
        return try {
            val response = api.getCurrentUser()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Session expired"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateTenantConfig(config: TenantConfigDto): Result<Boolean> {
        return try {
            val response = api.updateTenantConfig(config)
            if (response.isSuccessful) {
                Result.success(true)
            } else {
                Result.failure(Exception("Failed to update config"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun logout() {
        RetrofitClient.clearSession()
    }
}
