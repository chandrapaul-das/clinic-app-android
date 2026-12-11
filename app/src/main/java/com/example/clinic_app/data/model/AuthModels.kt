package com.example.clinic_app.data.model

import com.google.gson.annotations.SerializedName

data class RegisterTenantRequest(
    val name: String,
    val email: String,
    val phone: String,
    val password: String,
    val brandName: String,
    val primaryColor: String? = "#0D9488",
    val secondaryColor: String? = "#0284C7",
    val gradientColors: List<String>? = listOf("#FFF7ED", "#FED7AA", "#E0F2FE", "#38BDF8"),
    val branchName: String? = "Main Clinic",
    val branchCode: String? = "MAIN",
    val features: FeatureFlags? = FeatureFlags()
)

data class FeatureFlags(
    @SerializedName("enable_lab_orders") val enableLabOrders: Boolean = true,
    @SerializedName("enable_prescriptions") val enablePrescriptions: Boolean = true,
    @SerializedName("enable_xray_storage") val enableXrayStorage: Boolean = true,
    @SerializedName("enable_whatsapp_receipts") val enableWhatsappReceipts: Boolean = true,
    @SerializedName("enable_online_requests") val enableOnlineRequests: Boolean = true,
    @SerializedName("enable_instalments") val enableInstalments: Boolean = true
)

data class LoginRequest(
    val identifier: String,
    val password: String
)

data class AuthResponse(
    val token: String,
    val user: UserDto,
    val tenant: TenantConfigDto,
    val branches: List<BranchDto>,
    val primaryBranchId: String? = null
)

data class UserDto(
    val id: String,
    val name: String,
    val email: String,
    val phone: String,
    val role: String,
    val permissions: List<String> = emptyList()
)

data class TenantConfigDto(
    @SerializedName("brand_name") val brandName: String? = "maft.ai",
    @SerializedName("logo_url") val logoUrl: String? = null,
    @SerializedName("primary_color") val primaryColor: String? = "#0D9488",
    @SerializedName("secondary_color") val secondaryColor: String? = "#0284C7",
    @SerializedName("gradient_colors") val gradientColors: List<String>? = listOf("#FFF7ED", "#FED7AA", "#E0F2FE", "#38BDF8"),
    @SerializedName("rx_header_text") val rxHeaderText: String? = "",
    @SerializedName("invoice_footer_text") val invoiceFooterText: String? = "Thank you for choosing our clinic.",
    @SerializedName("currency_symbol") val currencySymbol: String? = "₹",
    val features: FeatureFlags? = FeatureFlags()
)

data class BranchDto(
    val id: String,
    val name: String,
    val code: String,
    val address: String? = "",
    val phone: String? = ""
)
