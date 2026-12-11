package com.example.clinic_app.ui.screens.dashboard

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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.clinic_app.data.model.AppointmentDto
import com.example.clinic_app.data.model.PendingDueDto
import com.example.clinic_app.data.repository.BillingRepository
import com.example.clinic_app.data.repository.ScheduleRepository
import com.example.clinic_app.ui.theme.Default4ColorGradient
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onNavigateToSearch: () -> Unit
) {
    var selectedDate by remember { mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())) }
    var selectedBranchId by remember { mutableStateOf<String?>(null) } // null = All Clinics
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
        containerColor = Color(0xFF0B0F17),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("maft.ai", fontWeight = FontWeight.Black, fontSize = 22.sp, color = Color.White)
                        Text("management at fingertips", fontSize = 11.sp, color = Color(0xFF94A3B8))
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToSearch) {
                        Icon(Icons.Default.Search, contentDescription = "Search Patient", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0B0F17))
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { /* Open New Appointment Modal */ },
                containerColor = Color(0xFF38BDF8),
                contentColor = Color.Black,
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
                .background(Color(0xFF0B0F17))
        ) {
            // Metrics Summary Row (Yellow-Orange-Blue Gradient Styling)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricCard("Booked", "$bookedCount", Color(0xFF38BDF8), modifier = Modifier.weight(1f))
                MetricCard("Arrived", "$arrivedCount", Color(0xFFFED7AA), modifier = Modifier.weight(1f))
                MetricCard("Completed", "$completedCount", Color(0xFF10B981), modifier = Modifier.weight(1f))
            }

            // Pending Dues Carousel
            if (pendingDues.isNotEmpty()) {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    Text(
                        text = "Pending Dues (${pendingDues.size} patients)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(pendingDues) { due ->
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                                modifier = Modifier
                                    .width(220.dp)
                                    .border(1.dp, Color(0xFF334155), RoundedCornerShape(20.dp))
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(due.patientName, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
                                    Text("PT: ${due.ptCode} • ${due.caseTitle}", fontSize = 11.sp, color = Color(0xFF94A3B8))
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Due: ₹${due.balanceDue.toInt()}", fontWeight = FontWeight.ExtraBold, color = Color(0xFFEF4444), fontSize = 13.sp)
                                        Button(
                                            onClick = { /* Record payment */ },
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF38BDF8), contentColor = Color.Black),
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
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFF38BDF8))
                }
            } else if (appointments.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Event, contentDescription = null, tint = Color(0xFF475569), modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("No appointments scheduled for this date", color = Color(0xFF94A3B8), fontSize = 14.sp)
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
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, color = color)
            Text(title, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF94A3B8))
        }
    }
}

@Composable
private fun AppointmentCard(
    appointment: AppointmentDto,
    onStatusChange: (String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
        modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFF334155), RoundedCornerShape(24.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(appointment.patientName, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
                    Text("+91 ${appointment.patientPhone} • ${appointment.patientAge ?: ""} yrs ${appointment.patientSex ?: ""}", fontSize = 12.sp, color = Color(0xFF94A3B8))
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF38BDF8).copy(alpha = 0.15f)
                ) {
                    Text(
                        text = appointment.treatment,
                        color = Color(0xFF38BDF8),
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
                    color = Color(0xFF7F1D1D)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFFCA5A5), modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Allergy: ${appointment.allergies}", color = Color(0xFFFCA5A5), fontSize = 11.sp, fontWeight = FontWeight.Bold)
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
                    Text("Arrived", fontSize = 11.sp, color = Color(0xFF38BDF8))
                }

                Button(
                    onClick = { onStatusChange("completed") },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF38BDF8), contentColor = Color.Black),
                    modifier = Modifier.weight(1f).height(38.dp),
                    contentPadding = PaddingValues(2.dp)
                ) {
                    Text("Complete", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
