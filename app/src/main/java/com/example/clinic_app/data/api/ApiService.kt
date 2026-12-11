package com.example.clinic_app.data.api

import com.example.clinic_app.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // Auth & Onboarding
    @POST("api/v1/auth/register-tenant")
    suspend fun registerTenant(@Body request: RegisterTenantRequest): Response<AuthResponse>

    @POST("api/v1/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @GET("api/v1/auth/me")
    suspend fun getCurrentUser(): Response<AuthResponse>

    // Tenant Configuration (Branding & Features)
    @GET("api/v1/tenant/config")
    suspend fun getTenantConfig(): Response<TenantConfigDto>

    @PUT("api/v1/tenant/config")
    suspend fun updateTenantConfig(@Body config: TenantConfigDto): Response<Map<String, String>>

    @GET("api/v1/tenant/branches")
    suspend fun getBranches(): Response<List<BranchDto>>

    // Patient Directory & Search
    @GET("api/v1/patients/search")
    suspend fun searchPatients(
        @Query("q") query: String,
        @Query("branchId") branchId: String? = null
    ): Response<List<PatientDto>>

    @POST("api/v1/patients")
    suspend fun createPatient(@Body request: CreatePatientRequest): Response<PatientResponse>

    @GET("api/v1/patients/{id}/dossier")
    suspend fun getPatientDossier(@Path("id") patientId: String): Response<PatientDossierResponse>

    // Clinical Schedule
    @GET("api/v1/appointments")
    suspend fun getSchedule(
        @Query("date") date: String,
        @Query("branchId") branchId: String? = null
    ): Response<ScheduleResponse>

    @POST("api/v1/appointments")
    suspend fun createAppointment(@Body request: CreateAppointmentRequest): Response<Map<String, Any>>

    @PATCH("api/v1/appointments/{id}/status")
    suspend fun updateAppointmentStatus(
        @Path("id") appointmentId: String,
        @Body body: Map<String, String>
    ): Response<AppointmentDto>

    @GET("api/v1/appointments/requests")
    suspend fun getOnlineRequests(): Response<List<AppointmentRequestDto>>

    @PATCH("api/v1/appointments/requests/{id}/abandon")
    suspend fun abandonRequest(@Path("id") requestId: String): Response<Map<String, String>>

    // Financials & Billing
    @POST("api/v1/billing/payments")
    suspend fun recordPayment(@Body request: RecordPaymentRequest): Response<Map<String, Any>>

    @GET("api/v1/billing/pending-dues")
    suspend fun getPendingDues(): Response<List<PendingDueDto>>

    @PATCH("api/v1/billing/cases/{id}")
    suspend fun updateCase(
        @Path("id") caseId: String,
        @Body body: Map<String, Any>
    ): Response<CaseDto>

    // Lab Orders
    @GET("api/v1/lab-orders")
    suspend fun getLabOrders(
        @Query("status") status: String? = null,
        @Query("branchId") branchId: String? = null
    ): Response<List<LabOrderDto>>

    @POST("api/v1/lab-orders")
    suspend fun createLabOrder(@Body request: CreateLabOrderRequest): Response<LabOrderDto>

    // Prescriptions
    @GET("api/v1/prescriptions")
    suspend fun getPrescriptions(@Query("patientId") patientId: String? = null): Response<List<PrescriptionDto>>

    @POST("api/v1/prescriptions")
    suspend fun createPrescription(@Body request: CreatePrescriptionRequest): Response<PrescriptionDto>

    // S3 Media Upload
    @POST("api/v1/files/upload-url")
    suspend fun getUploadUrl(@Body body: Map<String, String>): Response<UploadUrlResponse>

    @GET("api/v1/files/patient/{patientId}")
    suspend fun getPatientFiles(@Path("patientId") patientId: String): Response<List<PatientFileDto>>
}
