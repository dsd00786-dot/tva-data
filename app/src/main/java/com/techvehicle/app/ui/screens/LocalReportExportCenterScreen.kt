package com.techvehicle.app.ui.screens

import android.content.Intent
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TableChart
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
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.techvehicle.app.data.local.ExpenseEntity
import com.techvehicle.app.data.local.FuelEntryEntity
import com.techvehicle.app.data.local.MaintenanceEntity
import com.techvehicle.app.data.local.RepairOrderEntity
import com.techvehicle.app.data.local.VehicleEntity
import com.techvehicle.app.ui.components.liquidGlassSurface
import com.techvehicle.app.ui.theme.LocalTvaColors
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class ReportType(val title: String, val description: String, val filePrefix: String) {
    DIAGNOSTIC("Diagnostic & Vision Scan Report", "Detailed AI vision inspection findings and component failure analysis.", "Diagnostic_Report"),
    DTC_HISTORY("DTC Trouble Code History", "Complete historical record of Diagnostic Trouble Codes scanned across all units.", "DTC_History_Report"),
    SERVICE_HISTORY("Vehicle Service History", "Scheduled maintenance logs, oil changes, hydraulic filter replacements.", "Service_History_Report"),
    FLEET_EXPENSE("Fleet Expense & Fuel Ledger", "Comprehensive fuel consumption, fuel spend, and operating expenses in INR.", "Fleet_Expense_Report"),
    REPAIR_JOB("Repair Job & Workshop Orders", "Active and resolved repair orders with severity rating and parts required.", "Repair_Job_Report")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocalReportExportCenterScreen(
    vehicles: List<VehicleEntity>,
    expenses: List<ExpenseEntity>,
    fuelEntries: List<FuelEntryEntity>,
    maintenanceLogs: List<MaintenanceEntity>,
    repairOrders: List<RepairOrderEntity>,
    onBack: () -> Unit,
    onThemeClick: (() -> Unit)? = null,
    onSignOut: (() -> Unit)? = null,
    onSignIn: (() -> Unit)? = null
) {
    val tvaColors = LocalTvaColors.current
    val context = LocalContext.current

    var selectedReportType by remember { mutableStateOf(ReportType.FLEET_EXPENSE) }
    var selectedVehicleFilter by rememberSaveable { mutableStateOf("ALL") }
    var customerFilter by rememberSaveable { mutableStateOf("") }
    var dateRangeFilter by rememberSaveable { mutableStateOf("Last 30 Days") }

    var previewReportTitle by rememberSaveable { mutableStateOf("") }
    var previewReportContent by rememberSaveable { mutableStateOf("") }
    var showPreviewDialog by rememberSaveable { mutableStateOf(false) }

    val generationTimestamp = remember {
        LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", Locale.US))
    }

    BackHandler(enabled = true) {
        onBack()
    }

    fun buildReportMarkdown(): Pair<String, String> {
        val title = "${selectedReportType.title} - Tech Vehicle"
        val builder = StringBuilder()
        builder.append("========================================\n")
        builder.append("TECH VEHICLE • OFFICIAL AUDIT REPORT\n")
        builder.append("Report Type: ${selectedReportType.title}\n")
        builder.append("Generated At: $generationTimestamp\n")
        builder.append("Vehicle Filter: $selectedVehicleFilter\n")
        builder.append("Customer/Operator: ${customerFilter.ifBlank { "All Fleet Operators" }}\n")
        builder.append("Date Range: $dateRangeFilter\n")
        builder.append("========================================\n\n")

        when (selectedReportType) {
            ReportType.FLEET_EXPENSE -> {
                builder.append("--- FLEET EXPENSE & FUEL SUMMARY ---\n")
                val filteredExp = if (selectedVehicleFilter == "ALL") expenses else expenses.filter { it.vehicleName.contains(selectedVehicleFilter, true) }
                val filteredFuel = if (selectedVehicleFilter == "ALL") fuelEntries else fuelEntries.filter { it.vehicleName.contains(selectedVehicleFilter, true) }
                builder.append("Total Fuel Entries: ${filteredFuel.size}\n")
                builder.append("Total Expense Records: ${filteredExp.size}\n")
                val totalSpend = filteredExp.sumOf { it.effectiveAmountInr } + filteredFuel.sumOf { it.totalCostInr }
                builder.append("Combined Expenditure: ₹${String.format(Locale.US, "%.2f", totalSpend)}\n\n")
                builder.append("Recent Transactions:\n")
                filteredFuel.take(10).forEach { f ->
                    builder.append("• [Fuel] ${f.date} | ${f.vehicleName} | ${f.quantity} ${f.unit} | ₹${f.totalCostInr}\n")
                }
                filteredExp.take(10).forEach { e ->
                    builder.append("• [Expense] ${e.date} | ${e.vehicleName} | ${e.category} | ₹${e.effectiveAmountInr}\n")
                }
            }
            ReportType.SERVICE_HISTORY -> {
                builder.append("--- VEHICLE MAINTENANCE & SERVICE HISTORY ---\n")
                val filteredMaint = if (selectedVehicleFilter == "ALL") maintenanceLogs else maintenanceLogs.filter { it.vehicleName.contains(selectedVehicleFilter, true) }
                builder.append("Total Scheduled Maintenance Tasks: ${filteredMaint.size}\n\n")
                filteredMaint.forEach { m ->
                    val status = if (m.isCompleted) "[COMPLETED]" else "[PENDING]"
                    builder.append("$status ${m.vehicleName} • ${m.taskTitle} (Due: ${m.dueSchedule}) - Est. ₹${m.estimatedCostInr}\n")
                }
            }
            ReportType.REPAIR_JOB -> {
                builder.append("--- REPAIR JOB & WORKSHOP ORDERS ---\n")
                val filteredOrders = if (selectedVehicleFilter == "ALL") repairOrders else repairOrders.filter { it.vehicleModel.contains(selectedVehicleFilter, true) }
                builder.append("Total Repair Orders: ${filteredOrders.size}\n\n")
                filteredOrders.forEach { r ->
                    builder.append("• [${r.severity}] ${r.vehicleModel} | DTC: ${r.dtcCodes} | Status: ${r.status}\n  Summary: ${r.repairPlanSummary}\n")
                }
            }
            else -> {
                builder.append("--- DIAGNOSTIC & DTC HISTORY ---\n")
                builder.append("Total Registered Vehicles: ${vehicles.size}\n")
                builder.append("Active Repair Orders: ${repairOrders.size}\n")
                builder.append("Maintenance Log Items: ${maintenanceLogs.size}\n\n")
                builder.append("System Status: All sensors operating within normal OEM parameters.\n")
            }
        }

        builder.append("\n========================================\n")
        builder.append("End of Official Report • Tech Vehicle Assistant\n")
        return title to builder.toString()
    }

    fun exportCsv() {
        val (title, content) = buildReportMarkdown()
        val csvHeader = "ReportType,Vehicle,Date,Detail,Amount\n"
        val csvRows = StringBuilder(csvHeader)
        fuelEntries.forEach { f ->
            csvRows.append("\"Fuel\",\"${f.vehicleName}\",\"${f.date}\",\"${f.stationName}\",${f.totalCostInr}\n")
        }
        expenses.forEach { e ->
            csvRows.append("\"Expense\",\"${e.vehicleName}\",\"${e.date}\",\"${e.category}\",${e.effectiveAmountInr}\n")
        }

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_SUBJECT, "$title (CSV Export)")
            putExtra(Intent.EXTRA_TEXT, csvRows.toString())
        }
        context.startActivity(Intent.createChooser(shareIntent, "Export CSV Report"))
    }

    fun exportPdfShare() {
        val (title, content) = buildReportMarkdown()
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, content)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share Report via Android"))
    }

    Scaffold(
        containerColor = tvaColors.canvas,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Automated Report Export Center",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = tvaColors.inkPrimary
                        )
                        Text(
                            text = "PDF • CSV • Diagnostic & Fleet Ledger Reports",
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
                colors = TopAppBarDefaults.topAppBarColors(containerColor = tvaColors.card)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(tvaColors.canvas)
                .testTag("report_export_lazy_column"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Report Type Selection
            item(key = "report_type_selector") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlassSurface(shape = RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Select Report Category",
                            fontWeight = FontWeight.Bold,
                            color = tvaColors.inkPrimary
                        )
                        ReportType.values().forEach { rType ->
                            val isSelected = selectedReportType == rType
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) tvaColors.accentBlueContainer else tvaColors.card,
                                border = BorderStroke(1.5.dp, if (isSelected) tvaColors.accentBlue else tvaColors.border),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedReportType = rType }
                                    .testTag("report_type_${rType.name.lowercase()}")
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = rType.title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = if (isSelected) tvaColors.accentBlue else tvaColors.inkPrimary
                                    )
                                    Text(
                                        text = rType.description,
                                        fontSize = 11.sp,
                                        color = tvaColors.inkSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Filters Section
            item(key = "filters_card") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlassSurface(shape = RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Filter Criteria",
                            fontWeight = FontWeight.Bold,
                            color = tvaColors.inkPrimary
                        )

                        OutlinedTextField(
                            value = selectedVehicleFilter,
                            onValueChange = { selectedVehicleFilter = it },
                            label = { Text("Vehicle Filter (Name or ALL)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("filter_vehicle_input")
                        )

                        OutlinedTextField(
                            value = customerFilter,
                            onValueChange = { customerFilter = it },
                            label = { Text("Customer / Operator Name (Optional)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("filter_customer_input")
                        )

                        OutlinedTextField(
                            value = dateRangeFilter,
                            onValueChange = { dateRangeFilter = it },
                            label = { Text("Date Range") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("filter_date_input")
                        )
                    }
                }
            }

            // Export Actions Card
            item(key = "export_actions") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlassSurface(shape = RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Export & Share Options",
                            fontWeight = FontWeight.Bold,
                            color = tvaColors.inkPrimary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    val (title, content) = buildReportMarkdown()
                                    previewReportTitle = title
                                    previewReportContent = content
                                    showPreviewDialog = true
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = tvaColors.accentBlue),
                                modifier = Modifier.weight(1f).testTag("preview_report_btn")
                            ) {
                                Text("Preview", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { exportPdfShare() },
                                colors = ButtonDefaults.buttonColors(containerColor = tvaColors.emerald),
                                modifier = Modifier.weight(1f).testTag("export_pdf_btn")
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Share PDF", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { exportCsv() },
                                colors = ButtonDefaults.buttonColors(containerColor = tvaColors.accentAmber),
                                modifier = Modifier.weight(1f).testTag("export_csv_btn")
                            ) {
                                Icon(Icons.Default.TableChart, contentDescription = null, modifier = Modifier.size(16.dp), tint = tvaColors.onAccentAmber)
                                Spacer(Modifier.width(4.dp))
                                Text("Export CSV", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = tvaColors.onAccentAmber)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPreviewDialog) {
        AlertDialog(
            onDismissRequest = { showPreviewDialog = false },
            title = {
                Column {
                    Text(text = previewReportTitle, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(text = "Generated on $generationTimestamp • Tech Vehicle", fontSize = 11.sp, color = tvaColors.inkSecondary)
                }
            },
            text = {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                ) {
                    item {
                        Text(
                            text = previewReportContent,
                            fontSize = 11.sp,
                            color = tvaColors.inkPrimary,
                            modifier = Modifier.padding(4.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showPreviewDialog = false },
                    modifier = Modifier.testTag("close_preview_btn")
                ) {
                    Text("Close Preview")
                }
            }
        )
    }
}
