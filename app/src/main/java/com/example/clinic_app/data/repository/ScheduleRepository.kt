package com.example.clinic_app.data.repository

import com.example.clinic_app.data.api.RetrofitClient
import com.example.clinic_app.data.model.*

class ScheduleRepository {

    private val api = RetrofitClient.getApiService()

    suspend fun getSchedule(date: String, branchId: String? = null): Result<ScheduleResponse> {
        return try {
            val response = api.getSchedule(date, branchId)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to fetch schedule"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createAppointment(request: CreateAppointmentRequest): Result<Boolean> {
        return try {
            val response = api.createAppointment(request)
            if (response.isSuccessful) {
                Result.success(true)
            } else {
                Result.failure(Exception("Failed to schedule appointment"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateAppointmentStatus(appointmentId: String, status: String, notes: String = ""): Result<AppointmentDto> {
        return try {
            val response = api.updateAppointmentStatus(appointmentId, mapOf("status" to status, "notes" to notes))
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to update status"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getOnlineRequests(): Result<List<AppointmentRequestDto>> {
        return try {
            val response = api.getOnlineRequests()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.success(emptyList())
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun abandonRequest(requestId: String): Result<Boolean> {
        return try {
            val response = api.abandonRequest(requestId)
            if (response.isSuccessful) {
                Result.success(true)
            } else {
                Result.failure(Exception("Failed to abandon request"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
