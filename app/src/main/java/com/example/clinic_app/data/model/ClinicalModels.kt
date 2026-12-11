package com.example.clinic_app.data.model

import com.google.gson.annotations.SerializedName

// 1. Appointments & Schedule
data class AppointmentDto(
    val id: String,
    @SerializedName("case_id") val caseId: String? = null,
    val treatment: String,
    @SerializedName("scheduled_at") val scheduledAt: String,
    @SerializedName("duration_minutes") val durationMinutes: Int = 30,
    val notes: String? = "",
    val status: String = "scheduled",
    @SerializedName("patient_id") val patientId: String,
    @SerializedName("pt_code") val ptCode: String? = null,
    @SerializedName("patient_name") val patientName: String,
    @SerializedName("patient_phone") val patientPhone: String,
    @SerializedName("patient_age") val patientAge: Int? = null,
    @SerializedName("patient_sex") val patientSex: String? = null,
    val allergies: String? = "",
    @SerializedName("branch_id") val branchId: String,
    @SerializedName("branch_name") val branchName: String? = null,
    @SerializedName("doctor_name") val doctorName: String? = null
)

data class CreateAppointmentRequest(
    val phone: String,
    val name: String,
    val age: Int? = null,
    val sex: String? = null,
    val allergies: String? = "",
    val branchId: String,
    val treatment: String,
    val scheduledAt: String,
    val durationMinutes: Int = 30,
    val notes: String? = "",
    val requestId: String? = null
)

data class ScheduleResponse(
    val appointments: List<AppointmentDto> = emptyList(),
    val counts: Map<String, Int> = emptyMap()
)

data class AppointmentRequestDto(
    val id: String,
    val name: String,
    val phone: String,
    @SerializedName("preferred_date") val preferredDate: String,
    val timeslot: String,
    val status: String,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("branch_name") val branchName: String? = null
)

// 2. Cases & Financials
data class CaseDto(
    val id: String,
    val title: String,
    val notes: String? = "",
    @SerializedName("total_cost") val totalCost: Double = 0.0,
    val status: String = "open",
    @SerializedName("created_at") val createdAt: String? = null
)

data class PaymentDto(
    val id: String,
    @SerializedName("case_id") val caseId: String? = null,
    @SerializedName("receipt_no") val receiptNo: String,
    val amount: Double,
    val mode: String,
    val notes: String? = "",
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("recorded_by") val recordedBy: String? = null
)

data class RecordPaymentRequest(
    val patientId: String,
    val caseId: String? = null,
    val branchId: String,
    val amount: Double,
    val mode: String,
    val notes: String? = ""
)

data class PendingDueDto(
    @SerializedName("case_id") val caseId: String,
    @SerializedName("case_title") val caseTitle: String,
    @SerializedName("total_cost") val totalCost: Double,
    @SerializedName("patient_id") val patientId: String,
    @SerializedName("pt_code") val ptCode: String,
    @SerializedName("patient_name") val patientName: String,
    @SerializedName("patient_phone") val patientPhone: String,
    @SerializedName("total_paid") val totalPaid: Double,
    @SerializedName("balance_due") val balanceDue: Double
)

// 3. Lab Orders, Prescriptions & Files
data class LabOrderDto(
    val id: String,
    @SerializedName("order_no") val orderNo: String,
    @SerializedName("item_type") val itemType: String,
    val shade: String? = "",
    @SerializedName("lab_name") val labName: String? = "",
    @SerializedName("due_date") val dueDate: String? = null,
    val status: String = "at_lab",
    val notes: String? = "",
    @SerializedName("patient_name") val patientName: String? = null,
    @SerializedName("branch_name") val branchName: String? = null
)

data class CreateLabOrderRequest(
    val patientId: String,
    val branchId: String,
    val itemType: String,
    val shade: String? = "",
    val labName: String? = "",
    val dueDate: String? = null,
    val notes: String? = ""
)

data class PrescriptionDto(
    val id: String,
    val diagnosis: String? = "",
    val medications: List<MedicationDto> = emptyList(),
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("patient_name") val patientName: String? = null,
    @SerializedName("doctor_name") val doctorName: String? = null
)

data class MedicationDto(
    val medicine: String,
    val dosage: String,
    val timing: String,
    val duration: String
)

data class CreatePrescriptionRequest(
    val patientId: String,
    val diagnosis: String? = "",
    val medications: List<MedicationDto>
)

data class PatientFileDto(
    val id: String,
    @SerializedName("file_name") val fileName: String,
    @SerializedName("file_url") val fileUrl: String,
    @SerializedName("file_type") val fileType: String = "xray",
    val caption: String? = "",
    @SerializedName("created_at") val createdAt: String
)

data class UploadUrlResponse(
    val uploadUrl: String,
    val fileRecord: PatientFileDto
)
