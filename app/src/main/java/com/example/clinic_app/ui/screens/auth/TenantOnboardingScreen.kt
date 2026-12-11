package com.example.clinic_app.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.clinic_app.data.model.FeatureFlags
import com.example.clinic_app.data.model.RegisterTenantRequest
import com.example.clinic_app.data.repository.AuthRepository
import com.example.clinic_app.ui.theme.parseHexColor
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TenantOnboardingScreen(
    onOnboardingSuccess: () -> Unit,
    onBackToLogin: () -> Unit
) {
    var step by remember { mutableStateOf(1) } // Step 1: Account, Step 2: Branding, Step 3: Features

    // Form State
    var adminName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var brandName by remember { mutableStateOf("") }
    var branchName by remember { mutableStateOf("") }

    // Cosmetics
    var primaryHex by remember { mutableStateOf("#10B981") }
    var secondaryHex by remember { mutableStateOf("#06B6D4") }

    // Feature Flags
    var enableLabOrders by remember { mutableStateOf(true) }
    var enablePrescriptions by remember { mutableStateOf(true) }
    var enableXrayStorage by remember { mutableStateOf(true) }
    var enableWhatsappReceipts by remember { mutableStateOf(true) }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val coroutineScope = rememberCoroutineScope()
    val authRepository = remember { AuthRepository() }

    val presetPrimaryColors = listOf("#10B981", "#06B6D4", "#8B5CF6", "#2563EB", "#EF4444", "#F59E0B")

    Scaffold(
        containerColor = Color(0xFF0B0F17),
        topBar = {
            TopAppBar(
                title = { Text("Tenant Setup Wizard", fontWeight = FontWeight.Bold, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { if (step > 1) step-- else onBackToLogin() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0B0F17))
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
            // Step Indicators
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StepBadge(stepNumber = 1, title = "Admin", isActive = step == 1, isDone = step > 1)
                HorizontalDivider(modifier = Modifier.weight(1f).padding(horizontal = 8.dp), color = Color(0xFF334155))
                StepBadge(stepNumber = 2, title = "Branding", isActive = step == 2, isDone = step > 2)
                HorizontalDivider(modifier = Modifier.weight(1f).padding(horizontal = 8.dp), color = Color(0xFF334155))
                StepBadge(stepNumber = 3, title = "Features", isActive = step == 3, isDone = false)
            }

            errorMessage?.let { error ->
                Surface(
                    color = Color(0xFF7F1D1D),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                ) {
                    Text(
                        text = error,
                        color = Color(0xFFFCA5A5),
                        fontSize = 13.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            when (step) {
                1 -> {
                    Text("Admin Account & Clinic Info", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(bottom = 16.dp))

                    DarkTextField(value = brandName, onValueChange = { brandName = it }, label = "Clinic / Brand Name (e.g. SmileArk Dental)")
                    DarkTextField(value = branchName, onValueChange = { branchName = it }, label = "Primary Branch Name (e.g. Bowbazar Branch)")
                    DarkTextField(value = adminName, onValueChange = { adminName = it }, label = "Your Full Name (Tenant Admin)")
                    DarkTextField(value = email, onValueChange = { email = it }, label = "Email Address", keyboardType = KeyboardType.Email)
                    DarkTextField(value = phone, onValueChange = { phone = it }, label = "Mobile Phone Number", keyboardType = KeyboardType.Phone)
                    DarkTextField(value = password, onValueChange = { password = it }, label = "Account Password", keyboardType = KeyboardType.Password)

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
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981), contentColor = Color.Black)
                    ) {
                        Text("Next: Branding Customization", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }

                2 -> {
                    Text("App Cosmetics & Color Palette", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(bottom = 16.dp))

                    Text("Primary Brand Color", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF94A3B8), modifier = Modifier.fillMaxWidth())

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        presetPrimaryColors.forEach { hex ->
                            val color = parseHexColor(hex, Color.Gray)
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .border(if (primaryHex.equals(hex, ignoreCase = true)) 2.dp else 0.dp, Color.White, CircleShape)
                                    .clickable { primaryHex = hex },
                                contentAlignment = Alignment.Center
                            ) {
                                if (primaryHex.equals(hex, ignoreCase = true)) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.Black)
                                }
                            }
                        }
                    }

                    DarkTextField(value = primaryHex, onValueChange = { primaryHex = it }, label = "Custom Primary Hex Code")

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { step = 3 },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(26.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981), contentColor = Color.Black)
                    ) {
                        Text("Next: Feature Toggles", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }

                3 -> {
                    Text("Enable / Disable App Features", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(bottom = 16.dp))

                    FeatureToggleRow(title = "Dental Lab Orders", subtitle = "Track crowns, bridges, shades & due dates", checked = enableLabOrders) { enableLabOrders = it }
                    FeatureToggleRow(title = "Prescription Generator", subtitle = "Build Rx & treatment templates", checked = enablePrescriptions) { enablePrescriptions = it }
                    FeatureToggleRow(title = "X-Rays & File Storage", subtitle = "Store IOPA photos & PDFs in cloud S3", checked = enableXrayStorage) { enableXrayStorage = it }
                    FeatureToggleRow(title = "WhatsApp Receipts", subtitle = "Send PDF invoices & reminders via WhatsApp", checked = enableWhatsappReceipts) { enableWhatsappReceipts = it }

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
                                    primaryColor = primaryHex,
                                    secondaryColor = secondaryHex,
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
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981), contentColor = Color.Black)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(color = Color.Black, modifier = Modifier.size(24.dp))
                        } else {
                            Text("Complete Setup & Launch App", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DarkTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, color = Color(0xFF94A3B8)) },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedBorderColor = Color(0xFF10B981),
            unfocusedBorderColor = Color(0xFF334155)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
    )
}

@Composable
private fun StepBadge(stepNumber: Int, title: String, isActive: Boolean, isDone: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(
            shape = CircleShape,
            color = if (isDone || isActive) Color(0xFF10B981) else Color(0xFF334155),
            modifier = Modifier.size(28.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(text = "$stepNumber", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = title, fontSize = 12.sp, color = if (isActive) Color.White else Color(0xFF94A3B8), fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal)
    }
}

@Composable
private fun FeatureToggleRow(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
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
                Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White)
                Text(subtitle, fontSize = 12.sp, color = Color(0xFF94A3B8))
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Color(0xFF10B981))
            )
        }
    }
}
