package com.example.clinic_app.ui.screens.patients

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.filled.Call
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.clinic_app.data.model.PatientDossierResponse
import com.example.clinic_app.data.repository.PatientRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatientDossierScreen(
    patientId: String,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var dossier by remember { mutableStateOf<PatientDossierResponse?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var selectedTab by remember { mutableStateOf(0) } // 0: Overview, 1: Treatments, 2: Rx, 3: Lab, 4: Files

    val patientRepository = remember { PatientRepository() }

    LaunchedEffect(patientId) {
        isLoading = true
        patientRepository.getPatientDossier(patientId).onSuccess { data ->
            dossier = data
        }
        isLoading = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(dossier?.patient?.name ?: "Patient Dossier", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (dossier == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Failed to load patient dossier", color = Color.Gray)
            }
        } else {
            val patient = dossier!!.patient

            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                // Header Profile Card
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth().padding(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(patient.name, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                                Text("PT Code: ${patient.ptCode} • ${patient.age ?: ""} yrs ${patient.sex ?: ""}", fontSize = 13.sp, color = Color.Gray)
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                IconButton(onClick = {
                                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:+91${patient.phone}"))
                                    context.startActivity(intent)
                                }) {
                                    Icon(Icons.Default.Call, contentDescription = "Call", tint = MaterialTheme.colorScheme.primary)
                                }

                                IconButton(onClick = {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://api.whatsapp.com/send?phone=91${patient.phone}"))
                                    context.startActivity(intent)
                                }) {
                                    Icon(Icons.AutoMirrored.Filled.Message, contentDescription = "WhatsApp", tint = Color(0xFF25D366))
                                }
                            }
                        }

                        if (!patient.allergies.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFFEF2F2)
                            ) {
                                Text(
                                    text = "Allergy Warning: ${patient.allergies}",
                                    color = Color(0xFFDC2626),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                // Scrollable Tabs Header
                ScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 16.dp) {
                    Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }) { Text("Overview", modifier = Modifier.padding(12.dp)) }
                    Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }) { Text("Treatments", modifier = Modifier.padding(12.dp)) }
                    Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }) { Text("Prescriptions", modifier = Modifier.padding(12.dp)) }
                    Tab(selected = selectedTab == 3, onClick = { selectedTab = 3 }) { Text("Lab Orders", modifier = Modifier.padding(12.dp)) }
                    Tab(selected = selectedTab == 4, onClick = { selectedTab = 4 }) { Text("X-Rays & Files", modifier = Modifier.padding(12.dp)) }
                }

                // Tab Contents
                when (selectedTab) {
                    0 -> { // Overview
                        LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            item {
                                SectionCard(title = "Medical History") {
                                    Text(if (patient.medicalHistory.isNullOrBlank()) "No medical history recorded." else patient.medicalHistory, fontSize = 13.sp)
                                }
                            }
                            item {
                                SectionCard(title = "Visit Timeline") {
                                    Text("Total appointments: ${dossier!!.appointments.size}", fontSize = 13.sp)
                                }
                            }
                        }
                    }

                    1 -> { // Treatments & Instalments
                        LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(dossier!!.cases) { c ->
                                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(c.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                        Text("Status: ${c.status} • Total Cost: ₹${c.totalCost.toInt()}", fontSize = 13.sp, color = Color.Gray)
                                        if (!c.notes.isNullOrBlank()) {
                                            Text("Notes: ${c.notes}", fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    2 -> { // Prescriptions
                        LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(dossier!!.prescriptions) { rx ->
                                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text("Diagnosis: ${rx.diagnosis ?: "General"}", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        Text("Prescribed by: ${rx.doctorName ?: "Doctor"}", fontSize = 12.sp, color = Color.Gray)
                                        Spacer(modifier = Modifier.height(8.dp))
                                        rx.medications.forEach { med ->
                                            Text("• ${med.medicine} - ${med.dosage} (${med.timing}, ${med.duration})", fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    3 -> { // Lab Orders
                        LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(dossier!!.labOrders) { lab ->
                                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text("Order #${lab.orderNo} - ${lab.itemType}", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        Text("Shade: ${lab.shade ?: "N/A"} • Lab: ${lab.labName ?: "N/A"}", fontSize = 12.sp, color = Color.Gray)
                                        Text("Status: ${lab.status}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }

                    4 -> { // X-Rays & Files
                        LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(dossier!!.files) { file ->
                                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(file.fileName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Text("Type: ${file.fileType} • Uploaded: ${file.createdAt}", fontSize = 11.sp, color = Color.Gray)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.padding(bottom = 8.dp))
            content()
        }
    }
}
