package com.techvehicle.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.techvehicle.app.data.local.FuelEntryEntity
import com.techvehicle.app.data.local.VehicleEntity
import com.techvehicle.app.ui.theme.TvaDarkSurface
import com.techvehicle.app.ui.theme.TvaGrayBorder
import java.text.SimpleDateFormat
import java.util.*



@Composable
fun FuelTrackerTopCard(
    fuelEntries: List<FuelEntryEntity>,
    vehicles: List<VehicleEntity>,
    userId: String,
    onSaveFuelEntry: (FuelEntryEntity, (Result<String>) -> Unit) -> Unit,
    onDeleteFuelEntry: (String) -> Unit,
    onOpenFullExpenseManager: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardBg = Color(0xFF12161E)
    val cardBorder = Color(0xFFF5B800).copy(alpha = 0.35f)
    val yellowAccent = Color(0xFFF5B800)
    val blueAccent = Color(0xFF1E88E5)
    val redWarning = Color(0xFFEF4444)

    var showLogModal by remember { mutableStateOf(false) }
    var expandedHistory by remember { mutableStateOf(false) }

    // Sort entries chronologically descending (newest first)
    val sortedEntries = remember(fuelEntries) {
        fuelEntries.sortedByDescending { it.date.ifBlank { it.dateTimeIso } }
    }

    val lastFill = sortedEntries.firstOrNull()
    val lastFillCost = lastFill?.totalCostInr ?: 0.0

    // Monthly spend or total spend fallback
    val calendar = Calendar.getInstance()
    val currentYearMonth = SimpleDateFormat("yyyy-MM", Locale.US).format(calendar.time)
    val monthlySpend = remember(sortedEntries) {
        val filtered = sortedEntries.filter { it.date.startsWith(currentYearMonth) || it.dateTimeIso.startsWith(currentYearMonth) }
        if (filtered.isNotEmpty()) filtered.sumOf { it.totalCostInr } else sortedEntries.sumOf { it.totalCostInr }
    }

    // Robust Mileage calculation (supports consecutive entries with odometer readings)
    val validOdoEntries = remember(sortedEntries) {
        sortedEntries.filter { it.odometerKm != null && it.odometerKm!! > 0.0 && it.quantity > 0.0 }
            .sortedBy { it.date.ifBlank { it.dateTimeIso } }
    }

    val latestMileage: Double? = remember(validOdoEntries) {
        if (validOdoEntries.size >= 2) {
            val prev = validOdoEntries[validOdoEntries.size - 2]
            val curr = validOdoEntries.last()
            val odoDelta = (curr.odometerKm ?: 0.0) - (prev.odometerKm ?: 0.0)
            val fuelQty = curr.quantity
            if (odoDelta > 0.0 && fuelQty > 0.0) odoDelta / fuelQty else null
        } else null
    }

    val averageMileage: Double? = remember(validOdoEntries) {
        if (validOdoEntries.size >= 2) {
            val first = validOdoEntries.first()
            val last = validOdoEntries.last()
            val totalOdo = (last.odometerKm ?: 0.0) - (first.odometerKm ?: 0.0)
            val totalFuel = validOdoEntries.drop(1).sumOf { it.quantity }
            if (totalOdo > 0.0 && totalFuel > 0.0) totalOdo / totalFuel else null
        } else null
    }

    val costPerKm: Double? = remember(validOdoEntries, sortedEntries) {
        val totalKm = if (validOdoEntries.size >= 2) {
            (validOdoEntries.last().odometerKm ?: 0.0) - (validOdoEntries.first().odometerKm ?: 0.0)
        } else 0.0
        val totalCost = sortedEntries.sumOf { it.totalCostInr }
        if (totalKm > 0.0 && totalCost > 0.0) totalCost / totalKm else null
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = BorderStroke(1.dp, cardBorder),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("fuel_tracker_top_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header Row with custom icon and title
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocalGasStation,
                        contentDescription = "Fuel Tracker",
                        tint = yellowAccent,
                        modifier = Modifier.size(28.dp)
                    )
                    Column {
                        Text(
                            text = "Fuel & Mileage Tracker",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = Color.White
                            )
                        )
                        Text(
                            text = if (vehicles.isNotEmpty()) "${vehicles.size} Vehicles Registered" else "No Vehicles Linked",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 12.sp,
                                color = Color(0xFF9CA3AF)
                            )
                        )
                    }
                }

                Button(
                    onClick = { showLogModal = true },
                    colors = ButtonDefaults.buttonColors(containerColor = blueAccent),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("log_fuel_fill_button")
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Log Fill", style = MaterialTheme.typography.labelMedium.copy(color = Color.White, fontWeight = FontWeight.SemiBold))
                }
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.08f), thickness = 1.dp)

            // KPI Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                FuelKpiItem(
                    label = "Latest Mileage",
                    value = latestMileage?.let { "%.1f km/L".format(Locale.US, it) } ?: "Needs 2 Fills",
                    highlightColor = yellowAccent
                )
                FuelKpiItem(
                    label = "Avg Mileage",
                    value = averageMileage?.let { "%.1f km/L".format(Locale.US, it) } ?: "---",
                    highlightColor = Color.White
                )
                FuelKpiItem(
                    label = "Monthly Spend",
                    value = "₹%.0f".format(Locale.US, monthlySpend),
                    highlightColor = if (monthlySpend > 10000.0) redWarning else Color.White
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                FuelKpiItem(
                    label = "Last Fill Cost",
                    value = "₹%.0f".format(Locale.US, lastFillCost),
                    highlightColor = Color.White
                )
                FuelKpiItem(
                    label = "Cost per km",
                    value = costPerKm?.let { "₹%.2f/km".format(Locale.US, it) } ?: "---",
                    highlightColor = yellowAccent
                )
                FuelKpiItem(
                    label = "Total Logs",
                    value = "${sortedEntries.size} Fills",
                    highlightColor = Color.White
                )
            }

            // Expandable Last Fills History toggle
            if (sortedEntries.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF1E2633))
                        .clickable { expandedHistory = !expandedHistory }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (expandedHistory) "Hide Recent Fills (${sortedEntries.size})" else "View Recent Fills & History",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium, color = yellowAccent)
                    )
                    Icon(
                        imageVector = if (expandedHistory) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                        contentDescription = null,
                        tint = yellowAccent,
                        modifier = Modifier.size(20.dp)
                    )
                }

                AnimatedVisibility(visible = expandedHistory) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        sortedEntries.take(5).forEach { entry ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFF18202D), RoundedCornerShape(10.dp))
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${entry.vehicleName.ifBlank { "Vehicle" }} • ${entry.date.ifBlank { entry.dateTimeIso.take(10) }}",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = Color.White)
                                    )
                                    Text(
                                        text = "${entry.quantity} ${entry.unit} @ ₹${entry.pricePerUnit}/unit • ${entry.stationName.ifBlank { "Fuel Pump" }}",
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp, color = Color(0xFF9CA3AF))
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "₹%.0f".format(Locale.US, entry.totalCostInr),
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = yellowAccent)
                                    )
                                    Text(
                                        text = if (entry.odometerKm != null) "Odo: ${entry.odometerKm}km" else "No Odo",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, color = Color(0xFF34D399))
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                IconButton(
                                    onClick = { onDeleteFuelEntry(entry.id) },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(imageVector = Icons.Rounded.Delete, contentDescription = "Delete", tint = redWarning, modifier = Modifier.size(16.dp))
                                }
                            }
                        }

                        TextButton(
                            onClick = onOpenFullExpenseManager,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Text("Open Full Expense & Mileage Manager", style = MaterialTheme.typography.labelMedium.copy(color = blueAccent))
                        }
                    }
                }
            }
        }
    }

    if (showLogModal) {
        LogFuelFillDialog(
            vehicles = vehicles,
            userId = userId,
            onDismiss = { showLogModal = false },
            onSave = { newEntry ->
                onSaveFuelEntry(newEntry) { result ->
                    if (result.isSuccess) {
                        showLogModal = false
                    }
                }
            }
        )
    }
}

@Composable
fun FuelKpiItem(label: String, value: String, highlightColor: Color) {
    Column(
        modifier = Modifier.width(100.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, color = Color(0xFF9CA3AF), fontWeight = FontWeight.Medium),
            maxLines = 1,
            overflow = TextOverflow.Clip
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold, color = highlightColor),
            maxLines = 1,
            overflow = TextOverflow.Clip
        )
    }
}

@Composable
fun LogFuelFillDialog(
    vehicles: List<VehicleEntity>,
    userId: String,
    onDismiss: () -> Unit,
    onSave: (FuelEntryEntity) -> Unit
) {
    val defaultVehicle = vehicles.firstOrNull()
    var selectedVehicleId by remember { mutableStateOf(defaultVehicle?.id ?: "veh_default") }
    var selectedVehicleName by remember { mutableStateOf(defaultVehicle?.name.takeIf { !it.isNullOrBlank() } ?: "My Car") }
    var selectedVehicleType by remember { mutableStateOf(defaultVehicle?.vehicleType ?: "CAR") }
    var fuelType by remember { mutableStateOf(defaultVehicle?.fuelType ?: "PETROL") }

    var odoText by remember { mutableStateOf("") }
    var litersText by remember { mutableStateOf("") }
    var pricePerUnitText by remember { mutableStateOf("96.50") }
    var totalCostText by remember { mutableStateOf("") }
    var stationName by remember { mutableStateOf("") }
    var isFullTank by remember { mutableStateOf(true) }

    val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val todayDate = dateFormat.format(Date())
    var dateText by remember { mutableStateOf(todayDate) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Fuel Fill", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 440.dp)
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Vehicle selection
                if (vehicles.isNotEmpty()) {
                    Text("Select Vehicle", style = MaterialTheme.typography.labelMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        vehicles.take(3).forEach { v ->
                            val isSelected = v.id == selectedVehicleId
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    selectedVehicleId = v.id
                                    selectedVehicleName = v.name.ifBlank { v.brand }
                                    selectedVehicleType = v.vehicleType
                                    fuelType = v.fuelType
                                },
                                label = { Text(v.name.ifBlank { v.brand }, maxLines = 1) }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = dateText,
                    onValueChange = { dateText = it },
                    label = { Text("Date (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = odoText,
                    onValueChange = { odoText = it },
                    label = { Text("Odometer (km)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = litersText,
                        onValueChange = {
                            litersText = it
                            val l = it.toDoubleOrNull() ?: 0.0
                            val p = pricePerUnitText.toDoubleOrNull() ?: 0.0
                            if (l > 0.0 && p > 0.0) {
                                totalCostText = "%.2f".format(Locale.US, l * p)
                            }
                        },
                        label = { Text("Quantity (L/kWh)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = pricePerUnitText,
                        onValueChange = {
                            pricePerUnitText = it
                            val l = litersText.toDoubleOrNull() ?: 0.0
                            val p = it.toDoubleOrNull() ?: 0.0
                            if (l > 0.0 && p > 0.0) {
                                totalCostText = "%.2f".format(Locale.US, l * p)
                            }
                        },
                        label = { Text("Price/Unit (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = totalCostText,
                    onValueChange = { totalCostText = it },
                    label = { Text("Total Cost (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = stationName,
                    onValueChange = { stationName = it },
                    label = { Text("Fuel Station / Brand") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Full Tank Fill?", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = isFullTank, onCheckedChange = { isFullTank = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val liters = litersText.toDoubleOrNull() ?: 0.0
                    val totalCost = totalCostText.toDoubleOrNull() ?: (liters * (pricePerUnitText.toDoubleOrNull() ?: 0.0))
                    val odo = odoText.toDoubleOrNull()
                    val priceUnit = pricePerUnitText.toDoubleOrNull() ?: (if (liters > 0.0) totalCost / liters else 0.0)

                    val entry = FuelEntryEntity(
                        id = "fuel_${UUID.randomUUID().toString().replace("-", "").take(16)}",
                        userId = userId,
                        vehicleId = selectedVehicleId,
                        vehicleName = selectedVehicleName,
                        vehicleType = selectedVehicleType,
                        fuelType = fuelType,
                        dateTimeIso = "${dateText}T10:00:00",
                        date = dateText,
                        quantity = liters,
                        unit = if (fuelType == "ELECTRIC") "kWh" else if (fuelType == "CNG") "KG" else "L",
                        totalCostInr = totalCost,
                        pricePerUnit = priceUnit,
                        odometerKm = odo,
                        stationName = stationName,
                        isFullTank = isFullTank
                    )
                    onSave(entry)
                }
            ) {
                Text("Save Fuel Fill")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
