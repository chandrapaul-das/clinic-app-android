package com.example.clinic_app.ui.screens.auth

import androidx.compose.foundation.background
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
    var primaryHex by remember { mutableStateOf("#0D9488") }
    var secondaryHex by remember { mutableStateOf("#0284C7") }

    // Feature Flags
    var enableLabOrders by remember { mutableStateOf(true) }
    var enablePrescriptions by remember { mutableStateOf(true) }
    var enableXrayStorage by remember { mutableStateOf(true) }
    var enableWhatsappReceipts by remember { mutableStateOf(true) }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val coroutineScope = rememberCoroutineScope()
    val authRepository = remember { AuthRepository() }

    val presetPrimaryColors = listOf("#0D9488", "#0284C7", "#7C3AED", "#2563EB", "#DC2626", "#059669")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tenant Setup Wizard", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { if (step > 1) step-- else onBackToLogin() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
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
                HorizontalDivider(modifier = Modifier.weight(1f).padding(horizontal = 8.dp))
                StepBadge(stepNumber = 2, title = "Branding", isActive = step == 2, isDone = step > 2)
                HorizontalDivider(modifier = Modifier.weight(1f).padding(horizontal = 8.dp))
                StepBadge(stepNumber = 3, title = "Features", isActive = step == 3, isDone = false)
            }

            errorMessage?.let { error ->
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                ) {
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            when (step) {
                1 -> {
                    Text("Admin Account & Clinic Info", fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 16.dp))

                    OutlinedTextField(
                        value = brandName,
                        onValueChange = { brandName = it },
                        label = { Text("Clinic / Brand Name (e.g. SmileArk Dental)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                    )

                    OutlinedTextField(
                        value = branchName,
                        onValueChange = { branchName = it },
                        label = { Text("Primary Branch Name (e.g. Bowbazar Branch)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                    )

                    OutlinedTextField(
                        value = adminName,
                        onValueChange = { adminName = it },
                        label = { Text("Your Full Name (Tenant Admin)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                    )

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email Address") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                    )

                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Mobile Phone Number") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Account Password") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
                    )

                    Button(
                        onClick = {
                            if (brandName.isBlank() || adminName.isBlank() || email.isBlank() || password.isBlank()) {
                                errorMessage = "Please fill in all fields."
                            } else {
                                errorMessage = null
                                step = 2
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Next: Branding Customization", fontWeight = FontWeight.Bold)
                    }
                }

                2 -> {
                    Text("App Cosmetics & Color Palette", fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 16.dp))

                    Text("Primary Brand Color", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.fillMaxWidth())

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        presetPrimaryColors.forEach { hex ->
                            val color = parseHexColor(hex, Color.Gray)
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .clickable { primaryHex = hex },
                                contentAlignment = Alignment.Center
                            ) {
                                if (primaryHex.equals(hex, ignoreCase = true)) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White)
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = primaryHex,
                        onValueChange = { primaryHex = it },
                        label = { Text("Custom Primary Hex Code") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
                    )

                    Button(
                        onClick = { step = 3 },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Next: Feature Toggles", fontWeight = FontWeight.Bold)
                    }
                }

                3 -> {
                    Text("Enable / Disable App Features", fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 16.dp))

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
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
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
private fun StepBadge(stepNumber: Int, title: String, isActive: Boolean, isDone: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(
            shape = CircleShape,
            color = if (isDone || isActive) MaterialTheme.colorScheme.primary else Color.LightGray,
            modifier = Modifier.size(28.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(text = "$stepNumber", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = title, fontSize = 12.sp, fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal)
    }
}

@Composable
private fun FeatureToggleRow(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(subtitle, fontSize = 12.sp, color = Color.Gray)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
