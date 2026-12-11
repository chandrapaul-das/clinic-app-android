package com.example.clinic_app.data.repository

import com.example.clinic_app.data.api.RetrofitClient
import com.example.clinic_app.data.model.*

class BillingRepository {

    private val api = RetrofitClient.getApiService()

    suspend fun recordPayment(request: RecordPaymentRequest): Result<Boolean> {
        return try {
            val response = api.recordPayment(request)
            if (response.isSuccessful) {
                Result.success(true)
            } else {
                Result.failure(Exception("Failed to record payment"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getPendingDues(): Result<List<PendingDueDto>> {
        return try {
            val response = api.getPendingDues()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.success(emptyList())
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateCase(caseId: String, totalCost: Double? = null, status: String? = null, notes: String? = null): Result<CaseDto> {
        return try {
            val body = mutableMapOf<String, Any>()
            totalCost?.let { body["totalCost"] = it }
            status?.let { body["status"] = it }
            notes?.let { body["notes"] = it }

            val response = api.updateCase(caseId, body)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to update treatment case"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
