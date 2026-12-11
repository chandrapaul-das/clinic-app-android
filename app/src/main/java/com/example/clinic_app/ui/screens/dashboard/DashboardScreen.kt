package com.example.clinic_app.ui.screens.dashboard

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.clinic_app.R
import com.example.clinic_app.data.model.AppointmentDto
import com.example.clinic_app.data.model.PendingDueDto
import com.example.clinic_app.data.repository.BillingRepository
import com.example.clinic_app.data.repository.ScheduleRepository
import com.example.clinic_app.ui.theme.CyanPulse
import com.example.clinic_app.ui.theme.ElectricCobalt
import com.example.clinic_app.ui.theme.LyncTypography
import com.example.clinic_app.ui.theme.SolarAmber
import com.example.clinic_app.ui.theme.WarmCream
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onNavigateToSearch: () -> Unit
) {
    var selectedDate by remember { mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())) }
    var selectedBranchId by remember { mutableStateOf<String?>(null) }
    var appointments by remember { mutableStateOf<List<AppointmentDto>>(emptyList()) }
    var pendingDues by remember { mutableStateOf<List<PendingDueDto>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()
    val scheduleRepository = remember { ScheduleRepository() }
    val billingRepository = remember { BillingRepository() }

    fun refreshData() {
        isLoading = true
        coroutineScope.launch {
            scheduleRepository.getSchedule(selectedDate, selectedBranchId).onSuccess { res ->
                appointments = res.appointments
            }
            billingRepository.getPendingDues().onSuccess { dues ->
                pendingDues = dues
            }
            isLoading = false
        }
    }

    LaunchedEffect(selectedDate, selectedBranchId) {
        refreshData()
    }

    val bookedCount = appointments.count { it.status == "scheduled" }
    val arrivedCount = appointments.count { it.status == "arrived" }
    val completedCount = appointments.count { it.status == "completed" }

    Scaffold(
        containerColor = Color(0xFFF8FAFC),
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.logo_color),
                            contentDescription = "lync logo",
                            modifier = Modifier.height(36.dp).padding(end = 10.dp)
                        )
                        Column {
                            Text("lync", style = LyncTypography.titleLarge, color = Color(0xFF0F172A))
                            Text("management at fingertips", style = LyncTypography.bodyMedium, color = Color(0xFF64748B), fontSize = 11.sp)
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToSearch) {
                        Icon(Icons.Default.Search, contentDescription = "Search Patient", tint = Color(0xFF0F172A))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFF8FAFC))
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { /* Open New Appointment Modal */ },
                containerColor = ElectricCobalt,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "New Appointment")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Color(0xFFF8FAFC))
        ) {
            // Metrics Summary Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricCard("Booked", "$bookedCount", ElectricCobalt, modifier = Modifier.weight(1f))
                MetricCard("Arrived", "$arrivedCount", SolarAmber, modifier = Modifier.weight(1f))
                MetricCard("Completed", "$completedCount", Color(0xFF10B981), modifier = Modifier.weight(1f))
            }

            // Pending Dues Carousel with Solar Amber & Warm Cream Highlights
            if (pendingDues.isNotEmpty()) {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = WarmCream,
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Text("AI INSIGHT", color = Color(0xFF92400E), fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                        Text(
                            text = "Pending Dues (${pendingDues.size} patients)",
                            style = LyncTypography.titleMedium,
                            color = Color(0xFF0F172A)
                        )
                    }

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(pendingDues) { due ->
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                modifier = Modifier
                                    .width(230.dp)
                                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(20.dp))
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(due.patientName, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF0F172A))
                                    Text("PT: ${due.ptCode} • ${due.caseTitle}", fontSize = 11.sp, color = Color(0xFF64748B))
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Due: ₹${due.balanceDue.toInt()}", fontWeight = FontWeight.ExtraBold, color = Color(0xFFDC2626), fontSize = 13.sp)
                                        Button(
                                            onClick = { /* Record payment */ },
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = ElectricCobalt, contentColor = Color.White),
                                            modifier = Modifier.height(32.dp)
                                        ) {
                                            Text("Record", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Text(
                text = "Today's Clinical Schedule",
                style = LyncTypography.titleMedium,
                color = Color(0xFF0F172A),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = ElectricCobalt)
                }
            } else if (appointments.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Event, contentDescription = null, tint = Color(0xFF94A3B8), modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("No appointments scheduled for this date", color = Color(0xFF64748B), fontSize = 14.sp)
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(appointments) { appt ->
                        AppointmentCard(
                            appointment = appt,
                            onStatusChange = { newStatus ->
                                coroutineScope.launch {
                                    scheduleRepository.updateAppointmentStatus(appt.id, newStatus)
                                    refreshData()
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricCard(title: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, color = color)
            Text(title, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF64748B))
        }
    }
}

@Composable
private fun AppointmentCard(
    appointment: AppointmentDto,
    onStatusChange: (String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(20.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(appointment.patientName, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF0F172A))
                    Text("+91 ${appointment.patientPhone} • ${appointment.patientAge ?: ""} yrs ${appointment.patientSex ?: ""}", fontSize = 12.sp, color = Color(0xFF64748B))
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ElectricCobalt.copy(alpha = 0.1f)
                ) {
                    Text(
                        text = appointment.treatment,
                        color = ElectricCobalt,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Allergy Warning Highlight
            if (!appointment.allergies.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFFFEF2F2)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFDC2626), modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Allergy: ${appointment.allergies}", color = Color(0xFFDC2626), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action Status Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { onStatusChange("arrived") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(38.dp),
                    contentPadding = PaddingValues(2.dp)
                ) {
                    Text("Arrived", fontSize = 11.sp, color = ElectricCobalt)
                }

                Button(
                    onClick = { onStatusChange("completed") },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCobalt, contentColor = Color.White),
                    modifier = Modifier.weight(1f).height(38.dp),
                    contentPadding = PaddingValues(2.dp)
                ) {
                    Text("Complete", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
