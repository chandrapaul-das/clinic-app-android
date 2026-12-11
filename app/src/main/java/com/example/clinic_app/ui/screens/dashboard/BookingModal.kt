package com.example.clinic_app.ui.screens.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.clinic_app.data.model.BranchDto
import com.example.clinic_app.data.model.CreateAppointmentRequest
import com.example.clinic_app.data.repository.ScheduleRepository
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingModal(
    branches: List<BranchDto>,
    selectedBranchId: String?,
    onDismiss: () -> Unit,
    onSuccess: () -> Unit
) {
    var phone by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var sex by remember { mutableStateOf("male") }
    var allergies by remember { mutableStateOf("") }
    var branchId by remember { mutableStateOf(selectedBranchId ?: branches.firstOrNull()?.id ?: "") }
    var treatment by remember { mutableStateOf("OPD") }
    var durationMinutes by remember { mutableStateOf(30) }
    var notes by remember { mutableStateOf("") }
    var isSaving by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val coroutineScope = rememberCoroutineScope()
    val scheduleRepository = remember { ScheduleRepository() }

    val treatmentsList = listOf("OPD", "Follow Up", "RCT I", "RCT II", "Scaling I", "Scaling II", "Extraction", "Surgery", "FPD", "Denture", "Others")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text("Schedule New Appointment", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("Walk-in or registered patient booking", fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(bottom = 16.dp))

                errorMessage?.let { error ->
                    Text(error, color = Color.Red, fontSize = 12.sp, modifier = Modifier.padding(bottom = 8.dp))
                }

                // Branch Selector
                Text("Branch", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    branches.forEach { b ->
                        FilterChip(
                            selected = branchId == b.id,
                            onClick = { branchId = b.id },
                            label = { Text(b.name, fontSize = 12.sp) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone Number (+91)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Patient Full Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = age,
                        onValueChange = { age = it },
                        label = { Text("Age") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = sex,
                        onValueChange = { sex = it },
                        label = { Text("Sex (male/female)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = allergies,
                    onValueChange = { allergies = it },
                    label = { Text("Allergies / Medical Alerts (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                )

                Text("Treatment Category", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    treatmentsList.chunked(3).forEach { rowList ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(bottom = 6.dp)
                        ) {
                            rowList.forEach { item ->
                                FilterChip(
                                    selected = treatment == item,
                                    onClick = { treatment = item },
                                    label = { Text(item, fontSize = 11.sp) }
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Note for Doctor (Optional)") },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (phone.isBlank() || name.isBlank() || branchId.isBlank()) {
                                errorMessage = "Phone, Name, and Branch are required."
                                return@Button
                            }
                            isSaving = true
                            errorMessage = null
                            coroutineScope.launch {
                                val nowFormatted = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault()).format(Date())
                                val req = CreateAppointmentRequest(
                                    phone = phone,
                                    name = name,
                                    age = age.toIntOrNull(),
                                    sex = sex,
                                    allergies = allergies,
                                    branchId = branchId,
                                    treatment = treatment,
                                    scheduledAt = nowFormatted,
                                    durationMinutes = durationMinutes,
                                    notes = notes
                                )
                                val res = scheduleRepository.createAppointment(req)
                                isSaving = false
                                res.onSuccess {
                                    onSuccess()
                                }.onFailure { err ->
                                    errorMessage = err.message ?: "Failed to book appointment"
                                }
                            }
                        },
                        enabled = !isSaving,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                        } else {
                            Text("Confirm Booking")
                        }
                    }
                }
            }
        }
    }
}
