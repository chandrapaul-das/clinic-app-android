package com.example.clinic_app.data.repository

import com.example.clinic_app.data.api.RetrofitClient
import com.example.clinic_app.data.model.*

class PatientRepository {

    private val api = RetrofitClient.getApiService()

    suspend fun searchPatients(query: String, branchId: String? = null): Result<List<PatientDto>> {
        return try {
            val response = api.searchPatients(query, branchId)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.success(emptyList())
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createPatient(request: CreatePatientRequest): Result<PatientResponse> {
        return try {
            val response = api.createPatient(request)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to create patient"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getPatientDossier(patientId: String): Result<PatientDossierResponse> {
        return try {
            val response = api.getPatientDossier(patientId)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to fetch patient dossier"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
