package com.techvehicle.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WhatsApp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.techvehicle.app.ui.components.liquidGlassSurface
import com.techvehicle.app.ui.theme.LocalTvaColors
import java.util.Locale
import java.util.UUID

data class RepairPartItem(
    val partName: String,
    val quantity: Int,
    val unitPriceInr: Double
) {
    val totalInr: Double get() = quantity * unitPriceInr
}

data class RepairEstimateRecord(
    val id: String,
    val customerName: String,
    val customerPhone: String,
    val vehicleModel: String,
    val registrationNumber: String,
    val parts: List<RepairPartItem>,
    val laborChargesInr: Double,
    val taxRatePercent: Double = 18.0,
    val status: EstimateStatus = EstimateStatus.PENDING,
    val date: String
) {
    val partsSubtotalInr: Double get() = parts.sumOf { it.totalInr }
    val subtotalInr: Double get() = partsSubtotalInr + laborChargesInr
    val taxAmountInr: Double get() = subtotalInr * (taxRatePercent / 100.0)
    val grandTotalInr: Double get() = subtotalInr + taxAmountInr
}

enum class EstimateStatus {
    PENDING,
    APPROVED,
    REJECTED
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RepairEstimateScreen(
    onBack: () -> Unit,
    onThemeClick: (() -> Unit)? = null,
    onSignOut: (() -> Unit)? = null,
    onSignIn: (() -> Unit)? = null
) {
    val tvaColors = LocalTvaColors.current
    val context = LocalContext.current

    var showCreateDialog by rememberSaveable { mutableStateOf(false) }
    var editingEstimate by remember { mutableStateOf<RepairEstimateRecord?>(null) }
    var previewEstimate by remember { mutableStateOf<RepairEstimateRecord?>(null) }

    // Form inputs
    var customerNameInput by rememberSaveable { mutableStateOf("Rajesh Kumar") }
    var customerPhoneInput by rememberSaveable { mutableStateOf("9876543210") }
    var vehicleModelInput by rememberSaveable { mutableStateOf("JCB 3DX Super") }
    var regNumberInput by rememberSaveable { mutableStateOf("MH 12 AB 1234") }
    var laborInput by rememberSaveable { mutableStateOf("3500") }
    var partNameInput by rememberSaveable { mutableStateOf("Hydraulic Return Filter") }
    var partQtyInput by rememberSaveable { mutableStateOf("2") }
    var partPriceInput by rememberSaveable { mutableStateOf("1850") }

    val estimates = remember {
        mutableStateListOf(
            RepairEstimateRecord(
                id = "est_001",
                customerName = "Vikram Patil",
                customerPhone = "9822012345",
                vehicleModel = "Tata Signa 4825",
                registrationNumber = "MH 14 CX 5678",
                parts = listOf(
                    RepairPartItem("SCR Quality Sensor", 1, 6500.0),
                    RepairPartItem("AdBlue Injector Nozzle", 1, 4200.0)
                ),
                laborChargesInr = 2500.0,
                status = EstimateStatus.APPROVED,
                date = "29 Dec 2026"
            ),
            RepairEstimateRecord(
                id = "est_002",
                customerName = "Suresh Shinde",
                customerPhone = "9923098765",
                vehicleModel = "Mahindra Treo EV",
                registrationNumber = "MH 04 EV 9911",
                parts = listOf(
                    RepairPartItem("HV Contactor Relay 500A", 1, 8900.0)
                ),
                laborChargesInr = 1800.0,
                status = EstimateStatus.PENDING,
                date = "29 Dec 2026"
            )
        )
    }

    BackHandler(enabled = true) {
        onBack()
    }

    fun shareViaWhatsApp(est: RepairEstimateRecord) {
        val msg = "Tech Vehicle Estimate #${est.id.take(6)}\n" +
            "Customer: ${est.customerName}\n" +
            "Vehicle: ${est.vehicleModel} (${est.registrationNumber})\n" +
            "Total Amount: ₹${String.format(Locale.US, "%.2f", est.grandTotalInr)} (Incl. 18% GST)\n" +
            "Status: ${est.status.name}\n" +
            "Please review and approve repairs."
        val encoded = Uri.encode(msg)
        val url = "https://api.whatsapp.com/send?phone=91${est.customerPhone}&text=$encoded"
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        }
    }

    fun shareViaSms(est: RepairEstimateRecord) {
        val msg = "Tech Vehicle Estimate #${est.id.take(6)} for ${est.vehicleModel}: Total ₹${String.format(Locale.US, "%.2f", est.grandTotalInr)}. Status: ${est.status.name}."
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("sms:${est.customerPhone}?body=${Uri.encode(msg)}"))
            context.startActivity(intent)
        }
    }

    Scaffold(
        containerColor = tvaColors.canvas,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "WhatsApp & SMS Repair Estimates",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = tvaColors.inkPrimary
                        )
                        Text(
                            text = "Customer Estimates • Branded PDFs • Instant WhatsApp/SMS Sharing",
                            style = MaterialTheme.typography.bodySmall,
                            color = tvaColors.inkSecondary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = tvaColors.inkPrimary)
                    }
                },
                actions = {
                    Button(
                        onClick = {
                            editingEstimate = null
                            showCreateDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = tvaColors.accentAmber),
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .testTag("create_estimate_btn")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("New Estimate", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = tvaColors.onAccentAmber)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = tvaColors.card)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(tvaColors.canvas)
                .testTag("repair_estimates_lazy_column"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "estimates_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Estimate History (${estimates.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = tvaColors.inkPrimary
                    )
                    Text(
                        text = "Tracked & Revision Ready",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = tvaColors.emerald
                    )
                }
            }

            items(estimates, key = { it.id }) { est ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlassSurface(shape = RoundedCornerShape(14.dp))
                        .testTag("estimate_card_${est.id}"),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${est.vehicleModel} (${est.registrationNumber})",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = tvaColors.inkPrimary
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = when (est.status) {
                                    EstimateStatus.APPROVED -> tvaColors.emerald.copy(alpha = 0.15f)
                                    EstimateStatus.PENDING -> tvaColors.accentAmber.copy(alpha = 0.15f)
                                    EstimateStatus.REJECTED -> Color.Red.copy(alpha = 0.15f)
                                }
                            ) {
                                Text(
                                    text = est.status.name,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = when (est.status) {
                                        EstimateStatus.APPROVED -> tvaColors.emerald
                                        EstimateStatus.PENDING -> tvaColors.accentAmber
                                        EstimateStatus.REJECTED -> Color.Red
                                    },
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Text(
                            text = "Customer: ${est.customerName} (${est.customerPhone})",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = tvaColors.inkSecondary
                        )

                        Text(
                            text = "Parts (${est.parts.size}) + Labor • Total: ₹${String.format(Locale.US, "%.2f", est.grandTotalInr)} (Incl. GST)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = tvaColors.accentBlue
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Date: ${est.date}",
                                fontSize = 10.sp,
                                color = tvaColors.inkSecondary
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                IconButton(
                                    onClick = { shareViaWhatsApp(est) },
                                    modifier = Modifier.size(36.dp).testTag("whatsapp_share_${est.id}")
                                ) {
                                    Icon(Icons.Default.WhatsApp, contentDescription = "WhatsApp", tint = Color(0xFF25D366), modifier = Modifier.size(20.dp))
                                }
                                IconButton(
                                    onClick = { shareViaSms(est) },
                                    modifier = Modifier.size(36.dp).testTag("sms_share_${est.id}")
                                ) {
                                    Icon(Icons.Default.Message, contentDescription = "SMS", tint = tvaColors.accentBlue, modifier = Modifier.size(20.dp))
                                }
                                TextButton(
                                    onClick = {
                                        editingEstimate = est
                                        customerNameInput = est.customerName
                                        customerPhoneInput = est.customerPhone
                                        vehicleModelInput = est.vehicleModel
                                        regNumberInput = est.registrationNumber
                                        laborInput = est.laborChargesInr.toInt().toString()
                                        showCreateDialog = true
                                    }
                                ) {
                                    Text("Revise", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text(if (editingEstimate == null) "Create Repair Estimate" else "Revise Repair Estimate", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = customerNameInput,
                        onValueChange = { customerNameInput = it },
                        label = { Text("Customer Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("est_customer_name")
                    )
                    OutlinedTextField(
                        value = customerPhoneInput,
                        onValueChange = { customerPhoneInput = it },
                        label = { Text("Customer Mobile (WhatsApp)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("est_customer_phone")
                    )
                    OutlinedTextField(
                        value = vehicleModelInput,
                        onValueChange = { vehicleModelInput = it },
                        label = { Text("Vehicle Model") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("est_vehicle_model")
                    )
                    OutlinedTextField(
                        value = regNumberInput,
                        onValueChange = { regNumberInput = it },
                        label = { Text("Registration Number") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("est_reg_number")
                    )
                    OutlinedTextField(
                        value = partNameInput,
                        onValueChange = { partNameInput = it },
                        label = { Text("Spare Part Item") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("est_part_name")
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = partQtyInput,
                            onValueChange = { partQtyInput = it },
                            label = { Text("Qty") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = partPriceInput,
                            onValueChange = { partPriceInput = it },
                            label = { Text("Price (₹)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = laborInput,
                        onValueChange = { laborInput = it },
                        label = { Text("Labor Charges (₹)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("est_labor_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val qty = partQtyInput.toIntOrNull() ?: 1
                        val price = partPriceInput.toDoubleOrNull() ?: 0.0
                        val labor = laborInput.toDoubleOrNull() ?: 0.0
                        val part = RepairPartItem(partNameInput.ifBlank { "General Spare Part" }, qty, price)

                        if (editingEstimate != null) {
                            val idx = estimates.indexOfFirst { it.id == editingEstimate?.id }
                            if (idx >= 0) {
                                estimates[idx] = editingEstimate!!.copy(
                                    customerName = customerNameInput.trim(),
                                    customerPhone = customerPhoneInput.trim(),
                                    vehicleModel = vehicleModelInput.trim(),
                                    registrationNumber = regNumberInput.trim(),
                                    parts = listOf(part),
                                    laborChargesInr = labor
                                )
                            }
                        } else {
                            val newRec = RepairEstimateRecord(
                                id = "est_${UUID.randomUUID().toString().take(8)}",
                                customerName = customerNameInput.trim(),
                                customerPhone = customerPhoneInput.trim(),
                                vehicleModel = vehicleModelInput.trim(),
                                registrationNumber = regNumberInput.trim(),
                                parts = listOf(part),
                                laborChargesInr = labor,
                                status = EstimateStatus.PENDING,
                                date = java.time.LocalDate.now().toString()
                            )
                            estimates.add(0, newRec)
                        }
                        showCreateDialog = false
                        editingEstimate = null
                    },
                    modifier = Modifier.testTag("save_estimate_btn")
                ) {
                    Text(if (editingEstimate == null) "Save & Generate Estimate" else "Save Revision")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showCreateDialog = false
                        editingEstimate = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}
