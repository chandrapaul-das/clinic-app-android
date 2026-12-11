package com.example.clinic_app.data.model

import com.google.gson.annotations.SerializedName

data class PatientDto(
    val id: String,
    @SerializedName("pt_code") val ptCode: String,
    val name: String,
    val phone: String,
    val age: Int? = null,
    val sex: String? = null,
    val allergies: String? = "",
    @SerializedName("medical_history") val medicalHistory: String? = "",
    @SerializedName("last_visit") val lastVisit: String? = null,
    @SerializedName("total_appointments") val totalAppointments: Int = 0
)

data class CreatePatientRequest(
    val name: String,
    val phone: String,
    val age: Int? = null,
    val sex: String? = null,
    val allergies: String? = "",
    val medicalHistory: String? = "",
    val primaryBranchId: String? = null
)

data class PatientResponse(
    val isExisting: Boolean,
    val patient: PatientDto
)

data class PatientDossierResponse(
    val patient: PatientDto,
    val cases: List<CaseDto> = emptyList(),
    val appointments: List<AppointmentDto> = emptyList(),
    val payments: List<PaymentDto> = emptyList(),
    val prescriptions: List<PrescriptionDto> = emptyList(),
    val labOrders: List<LabOrderDto> = emptyList(),
    val files: List<PatientFileDto> = emptyList()
)
