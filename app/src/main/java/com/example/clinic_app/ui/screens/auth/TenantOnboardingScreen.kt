package com.example.clinic_app.ui.screens.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.clinic_app.R
import com.example.clinic_app.data.model.FeatureFlags
import com.example.clinic_app.data.model.RegisterTenantRequest
import com.example.clinic_app.data.repository.AuthRepository
import com.example.clinic_app.ui.theme.CyanPulse
import com.example.clinic_app.ui.theme.ElectricCobalt
import com.example.clinic_app.ui.theme.LyncTypography
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TenantOnboardingScreen(
    onOnboardingSuccess: () -> Unit,
    onBackToLogin: () -> Unit
) {
    var step by remember { mutableStateOf(1) } // Step 1: Admin & Clinic Info, Step 2: Feature Toggles

    // Form State
    var adminName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var brandName by remember { mutableStateOf("") }
    var branchName by remember { mutableStateOf("") }

    // Feature Flags
    var enableLabOrders by remember { mutableStateOf(true) }
    var enablePrescriptions by remember { mutableStateOf(true) }
    var enableXrayStorage by remember { mutableStateOf(true) }
    var enableWhatsappReceipts by remember { mutableStateOf(true) }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val coroutineScope = rememberCoroutineScope()
    val authRepository = remember { AuthRepository() }

    Scaffold(
        containerColor = Color(0xFFF8FAFC),
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.logo_color),
                            contentDescription = "lync logo",
                            modifier = Modifier.height(32.dp).padding(end = 8.dp)
                        )
                        Column {
                            Text("lync Onboarding", fontWeight = FontWeight.Bold, color = Color(0xFF0F172A), fontSize = 18.sp)
                            Text("management at fingertips", fontSize = 11.sp, color = Color(0xFF64748B))
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { if (step > 1) step-- else onBackToLogin() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFF0F172A))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFF8FAFC))
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Step Badges
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StepBadge(stepNumber = 1, title = "Admin & Clinic", isActive = step == 1, isDone = step > 1)
                HorizontalDivider(modifier = Modifier.weight(1f).padding(horizontal = 12.dp), color = Color(0xFFE2E8F0))
                StepBadge(stepNumber = 2, title = "Features", isActive = step == 2, isDone = false)
            }

            errorMessage?.let { error ->
                Surface(
                    color = Color(0xFFFEF2F2),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                ) {
                    Text(
                        text = error,
                        color = Color(0xFFDC2626),
                        fontSize = 13.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            when (step) {
                1 -> {
                    Text("Admin Account & Clinic Setup", style = LyncTypography.titleLarge, color = Color(0xFF0F172A), modifier = Modifier.padding(bottom = 16.dp))

                    LyncTextField(value = brandName, onValueChange = { brandName = it }, label = "Clinic / Brand Name (e.g. SmileArk Dental)")
                    LyncTextField(value = branchName, onValueChange = { branchName = it }, label = "Primary Branch Name (e.g. Bowbazar Branch)")
                    LyncTextField(value = adminName, onValueChange = { adminName = it }, label = "Your Full Name (Tenant Admin)")
                    LyncTextField(value = email, onValueChange = { email = it }, label = "Email Address", keyboardType = KeyboardType.Email)
                    LyncTextField(value = phone, onValueChange = { phone = it }, label = "Mobile Phone Number", keyboardType = KeyboardType.Phone)
                    LyncTextField(value = password, onValueChange = { password = it }, label = "Account Password", keyboardType = KeyboardType.Password)

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            if (brandName.isBlank() || adminName.isBlank() || email.isBlank() || password.isBlank()) {
                                errorMessage = "Please fill in all required fields."
                            } else {
                                errorMessage = null
                                step = 2
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(26.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCobalt, contentColor = Color.White)
                    ) {
                        Text("Next: Feature Customization", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }

                2 -> {
                    Text("Enable / Disable App Modules", style = LyncTypography.titleLarge, color = Color(0xFF0F172A), modifier = Modifier.padding(bottom = 16.dp))

                    FeatureToggleRow(title = "Dental Lab Orders", subtitle = "Track crowns, bridges, shades & due dates", checked = enableLabOrders) { enableLabOrders = it }
                    FeatureToggleRow(title = "Prescription Generator", subtitle = "Build Rx & treatment templates", checked = enablePrescriptions) { enablePrescriptions = it }
                    FeatureToggleRow(title = "X-Rays & File Storage", subtitle = "Store IOPA photos & PDFs in cloud S3", checked = enableXrayStorage) { enableXrayStorage = it }
                    FeatureToggleRow(title = "WhatsApp Invoices", subtitle = "Send PDF receipts & reminders via WhatsApp", checked = enableWhatsappReceipts) { enableWhatsappReceipts = it }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            isLoading = true
                            errorMessage = null
                            coroutineScope.launch {
                                val req = RegisterTenantRequest(
                                    name = adminName,
                                    email = email,
                                    phone = phone,
                                    password = password,
                                    brandName = brandName,
                                    branchName = if (branchName.isBlank()) "Main Clinic" else branchName,
                                    primaryColor = "#2563EB",
                                    secondaryColor = "#06B6D4",
                                    features = FeatureFlags(
                                        enableLabOrders = enableLabOrders,
                                        enablePrescriptions = enablePrescriptions,
                                        enableXrayStorage = enableXrayStorage,
                                        enableWhatsappReceipts = enableWhatsappReceipts
                                    )
                                )
                                val result = authRepository.registerTenant(req)
                                isLoading = false
                                result.onSuccess {
                                    onOnboardingSuccess()
                                }.onFailure { err ->
                                    errorMessage = err.message ?: "Registration failed"
                                }
                            }
                        },
                        enabled = !isLoading,
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                        shape = RoundedCornerShape(27.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCobalt, contentColor = Color.White)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                        } else {
                            Text("Complete Setup & Launch lync", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LyncTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, color = Color(0xFF64748B)) },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color(0xFF0F172A),
            unfocusedTextColor = Color(0xFF0F172A),
            focusedBorderColor = ElectricCobalt,
            unfocusedBorderColor = Color(0xFFCBD5E1),
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White
        ),
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
    )
}

@Composable
private fun StepBadge(stepNumber: Int, title: String, isActive: Boolean, isDone: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(
            shape = CircleShape,
            color = if (isDone || isActive) ElectricCobalt else Color(0xFFCBD5E1),
            modifier = Modifier.size(28.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(text = "$stepNumber", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = title, fontSize = 12.sp, color = if (isActive) Color(0xFF0F172A) else Color(0xFF64748B), fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal)
    }
}

@Composable
private fun FeatureToggleRow(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF0F172A))
                Text(subtitle, fontSize = 12.sp, color = Color(0xFF64748B))
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = CyanPulse)
            )
        }
    }
}
