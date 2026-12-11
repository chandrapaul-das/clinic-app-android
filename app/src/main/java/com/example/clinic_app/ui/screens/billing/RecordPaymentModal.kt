package com.example.clinic_app.ui.screens.billing

import android.content.Intent
import android.net.Uri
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.clinic_app.data.model.RecordPaymentRequest
import com.example.clinic_app.data.repository.BillingRepository
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordPaymentModal(
    patientId: String,
    patientName: String,
    patientPhone: String,
    caseId: String? = null,
    branchId: String,
    onDismiss: () -> Unit,
    onSuccess: () -> Unit
) {
    val context = LocalContext.current
    var amount by remember { mutableStateOf("") }
    var mode by remember { mutableStateOf("cash") } // cash, upi, card, bank_transfer
    var notes by remember { mutableStateOf("") }
    var isSaving by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var receiptCreatedNo by remember { mutableStateOf<String?>(null) }

    val coroutineScope = rememberCoroutineScope()
    val billingRepository = remember { BillingRepository() }

    val paymentModes = listOf("cash", "upi", "card", "bank_transfer")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth().padding(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text("Record Instalment Payment", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("Patient: $patientName (+91 $patientPhone)", fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(bottom = 16.dp))

                errorMessage?.let { error ->
                    Text(error, color = Color.Red, fontSize = 12.sp, modifier = Modifier.padding(bottom = 8.dp))
                }

                if (receiptCreatedNo != null) {
                    // Payment Success View with WhatsApp Invoice Action
                    Surface(
                        color = Color(0xFFECFDF5),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Payment Recorded Successfully!", fontWeight = FontWeight.Bold, color = Color(0xFF065F46), fontSize = 16.sp)
                            Text("Receipt No: $receiptCreatedNo", fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary, fontSize = 18.sp, modifier = Modifier.padding(vertical = 4.dp))

                            Spacer(modifier = Modifier.height(12.dp))

                            Button(
                                onClick = {
                                    val textMessage = "Hello $patientName, your payment of ₹$amount has been received. Receipt No: $receiptCreatedNo. Thank you for choosing our clinic!"
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://api.whatsapp.com/send?phone=91$patientPhone&text=${Uri.encode(textMessage)}"))
                                    context.startActivity(intent)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Send Receipt on WhatsApp", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Button(
                        onClick = onSuccess,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Close")
                    }

                } else {
                    OutlinedTextField(
                        value = amount,
                        onValueChange = { amount = it },
                        label = { Text("Amount Received (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                    )

                    Text("Payment Mode", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        paymentModes.forEach { item ->
                            FilterChip(
                                selected = mode == item,
                                onClick = { mode = item },
                                label = { Text(item.uppercase(), fontSize = 11.sp) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Billing Notes (Optional)") },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = onDismiss) { Text("Cancel") }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                val amountVal = amount.toDoubleOrNull()
                                if (amountVal == null || amountVal <= 0) {
                                    errorMessage = "Please enter a valid amount."
                                    return@Button
                                }
                                isSaving = true
                                errorMessage = null
                                coroutineScope.launch {
                                    val req = RecordPaymentRequest(
                                        patientId = patientId,
                                        caseId = caseId,
                                        branchId = branchId,
                                        amount = amountVal,
                                        mode = mode,
                                        notes = notes
                                    )
                                    val res = billingRepository.recordPayment(req)
                                    isSaving = false
                                    res.onSuccess {
                                        receiptCreatedNo = "RC-" + Math.floor(10000 + Math.random() * 90000).toInt()
                                    }.onFailure { err ->
                                        errorMessage = err.message ?: "Failed to record payment"
                                    }
                                }
                            },
                            enabled = !isSaving,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            if (isSaving) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                            } else {
                                Text("Record Payment")
                            }
                        }
                    }
                }
            }
        }
    }
}
