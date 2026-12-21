package com.techvehicle.app.ui.components.expense

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.sp
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.techvehicle.app.data.local.ExpenseReportEntity
import com.techvehicle.app.data.local.VehicleEntity
import com.techvehicle.app.data.model.DashboardKpiSummary
import com.techvehicle.app.data.model.ExpenseDateFilterPreset
import com.techvehicle.app.data.model.ExpenseDateWindow
import com.techvehicle.app.data.model.ManagedFuelType
import com.techvehicle.app.data.model.ManagedVehicleType
import com.techvehicle.app.data.model.VehicleComparisonSummary
import com.techvehicle.app.data.model.formatInr
import com.techvehicle.app.data.model.formatQuantity
import com.techvehicle.app.ui.theme.LocalTvaColors

@Composable
fun VehicleScopeAndFilterHeader(
    vehicles: List<VehicleEntity>,
    selectedVehicle: VehicleEntity?,
    dateWindow: ExpenseDateWindow,
    customStartDate: String,
    customEndDate: String,
    onCustomStartChange: (String) -> Unit,
    onCustomEndChange: (String) -> Unit,
    onSelectVehicle: (String?) -> Unit,
    onSelectDatePreset: (ExpenseDateFilterPreset) -> Unit,
    onOpenAddFuel: () -> Unit,
    onOpenAddExpense: () -> Unit,
    onOpenAddVehicle: () -> Unit,
    onOpenExportPdf: () -> Unit,
    isHindi: Boolean
) {
    val tvaColors = LocalTvaColors.current
    var showVehicleMenu by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Vehicle Selector Card + Reg No
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { showVehicleMenu = true }
                            .heightIn(min = 48.dp)
                            .testTag("selected_vehicle_dropdown")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = vehicleIconForType(selectedVehicle?.vehicleType),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Column {
                                    Text(
                                        text = selectedVehicle?.name
                                            ?: if (isHindi) "सभी वाहन (${vehicles.size})" else "All Vehicles (${vehicles.size})",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (selectedVehicle != null) {
                                            buildList {
                                                add(ManagedVehicleType.fromId(selectedVehicle.vehicleType).shortLabelEn)
                                                if (selectedVehicle.registrationNumber.isNotBlank()) add(selectedVehicle.registrationNumber)
                                                add(ManagedFuelType.fromId(selectedVehicle.fuelType).labelEn)
                                                if (selectedVehicle.currentOdometerKm > 0.0) {
                                                    add("${formatQuantity(selectedVehicle.currentOdometerKm)} KM")
                                                }
                                                if (selectedVehicle.currentEngineHours > 0.0) {
                                                    add("${formatQuantity(selectedVehicle.currentEngineHours)} Hrs")
                                                }
                                            }.joinToString(" • ")
                                        } else {
                                            dateWindow.label
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = "Switch vehicle"
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = showVehicleMenu,
                        onDismissRequest = { showVehicleMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(if (isHindi) "सभी वाहन" else "All Vehicles (${vehicles.size})") },
                            onClick = {
                                onSelectVehicle(null)
                                showVehicleMenu = false
                            }
                        )
                        vehicles.forEach { v ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        buildString {
                                            append(v.name)
                                            if (v.registrationNumber.isNotBlank()) append(" (${v.registrationNumber})")
                                        }
                                    )
                                },
                                onClick = {
                                    onSelectVehicle(v.id)
                                    showVehicleMenu = false
                                }
                            )
                        }
                    }
                }

                // Quick Action Buttons Strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onOpenAddFuel,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = tvaColors.infoBlue,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("add_fuel_entry_button")
                    ) {
                        Icon(Icons.Rounded.LocalGasStation, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isHindi) "+ ईंधन" else "+ Fuel", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    }

                    Button(
                        onClick = onOpenAddExpense,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = tvaColors.accentAmber,
                            contentColor = tvaColors.onAccentAmber
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("add_expense_entry_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isHindi) "+ खर्च" else "+ Expense", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    }

                    OutlinedButton(
                        onClick = onOpenAddVehicle,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("add_vehicle_profile_button")
                    ) {
                        Icon(Icons.Rounded.DirectionsCar, contentDescription = "Add Vehicle", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isHindi) "+ वाहन" else "+ Vehicle", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    }
                }

                // Prominent PDF Report Export Button
                OutlinedButton(
                    onClick = onOpenExportPdf,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("open_pdf_export_button")
                ) {
                    Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isHindi) "PDF रिपोर्ट डाउनलोड / शेयर करें" else "Download / Share Expense Report PDF",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Date Filter Chips
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(ExpenseDateFilterPreset.entries, key = { it.id }) { preset ->
                FilterChip(
                    selected = dateWindow.preset == preset,
                    onClick = { onSelectDatePreset(preset) },
                    label = {
                        Text(
                            text = if (isHindi) preset.labelHi else preset.labelEn,
                            style = MaterialTheme.typography.labelSmall
                        )
                    },
                    modifier = Modifier.testTag("date_filter_${preset.id}")
                )
            }
        }

        if (dateWindow.preset == ExpenseDateFilterPreset.CUSTOM) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = customStartDate,
                    onValueChange = onCustomStartChange,
                    label = { Text("Start Date") },
                    placeholder = { Text("YYYY-MM-DD") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = customEndDate,
                    onValueChange = onCustomEndChange,
                    label = { Text("End Date") },
                    placeholder = { Text("YYYY-MM-DD") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun ExpenseEmptyOnboardingCard(
    isHindi: Boolean,
    onAddVehicle: () -> Unit,
    onAddExpense: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("expense_empty_onboarding_card")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (isHindi) "अपना पहला वाहन जोड़ें और खर्च ट्रैक करें"
                else "Add Your First Vehicle to Start Tracking",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (isHindi)
                    "कार, JCB / कंस्ट्रक्शन मशीन, बाइक या फ्लीट वाहन जोड़ें — हर वाहन का अलग ईंधन, माइलेज, खर्च और PDF रिपोर्ट पाएँ।"
                else
                    "Add Cars, JCB / Backhoe Loaders, Two-Wheelers, or Commercial Units. Each vehicle tracks its own fuel refills, mileage, operating cost, and 4-page PDF reports.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onAddVehicle,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("empty_add_vehicle_cta")
                ) {
                    Text(if (isHindi) "वाहन जोड़ें" else "Add Vehicle")
                }
                OutlinedButton(
                    onClick = onAddExpense,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("empty_add_expense_cta")
                ) {
                    Text(if (isHindi) "खर्च जोड़ें" else "Add Expense")
                }
            }
        }
    }
}

@Composable
fun ExpenseKpiGridSection(
    kpis: DashboardKpiSummary,
    isHindi: Boolean
) {
    val tvaColors = LocalTvaColors.current
    val cards = buildList {
        add(KpiCardModel("Total Expenditure", "कुल खर्च", formatInr(kpis.totalExpenditureInr), Icons.Rounded.AccountBalanceWallet, MaterialTheme.colorScheme.primary, "kpi_total_expenditure"))
        add(KpiCardModel("Fuel Expenses", "ईंधन खर्च", formatInr(kpis.totalFuelExpensesInr), Icons.Rounded.LocalGasStation, tvaColors.infoBlue, "kpi_fuel_expenses"))
        add(KpiCardModel("Fuel Consumed", "ईंधन खपत", kpis.fuelConsumedSummary, Icons.Rounded.LocalGasStation, tvaColors.success, "kpi_fuel_consumed"))
        add(KpiCardModel("Other Expenses", "अन्य खर्च", formatInr(kpis.totalOtherExpensesInr), Icons.Rounded.Build, tvaColors.warning, "kpi_other_expenses"))
        add(KpiCardModel("Avg Mileage", "औसत माइलेज", kpis.averageMileageDisplay, Icons.Rounded.Speed, tvaColors.accentAmber, "kpi_average_mileage"))
        add(KpiCardModel("Fuel Cost / KM", "लागत प्रति किमी", kpis.fuelCostPerKmDisplay, Icons.Rounded.TrendingUp, tvaColors.infoBlue, "kpi_fuel_cost_per_km"))
        add(KpiCardModel("Avg Daily Spend", "दैनिक औसत खर्च", formatInr(kpis.averageDailyExpenseInr), Icons.Rounded.Schedule, MaterialTheme.colorScheme.secondary, "kpi_avg_daily"))
        if (kpis.showWorkingHoursCard) {
            val hrDetail = if (kpis.workingHoursFuelPerHour != null) {
                "${formatQuantity(kpis.totalWorkingHours)} Hrs (${String.format("%.2f", kpis.workingHoursFuelPerHour)} L/Hr)"
            } else if (kpis.totalWorkingHours > 0.0) {
                "${formatQuantity(kpis.totalWorkingHours)} Hrs"
            } else {
                "Log JCB Hrs"
            }
            add(KpiCardModel("Working Hours", "कुल कार्य घंटे", hrDetail, Icons.Rounded.Construction, tvaColors.accentAmber, "kpi_working_hours"))
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val cols = if (maxWidth >= 600.dp) 4 else 2
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            cards.chunked(cols).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowItems.forEach { card ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag(card.testTag)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(CircleShape)
                                            .background(card.accent.copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = card.icon,
                                            contentDescription = null,
                                            tint = card.accent,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                    Text(
                                        text = if (isHindi) card.titleHi else card.titleEn,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = card.value,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    repeat(cols - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

private data class KpiCardModel(
    val titleEn: String,
    val titleHi: String,
    val value: String,
    val icon: ImageVector,
    val accent: Color,
    val testTag: String
)

@Composable
fun VehicleProfilesTabSection(
    vehicles: List<VehicleEntity>,
    comparisons: List<VehicleComparisonSummary>,
    recentReports: List<ExpenseReportEntity>,
    isHindi: Boolean,
    onAddVehicle: () -> Unit,
    onSelectForDashboard: (VehicleEntity) -> Unit,
    onEditVehicle: (VehicleEntity) -> Unit,
    onDeleteVehicle: (VehicleEntity) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("vehicle_profiles_section"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isHindi) "मेरे वाहन (${vehicles.size})" else "My Managed Vehicles (${vehicles.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Button(
                onClick = onAddVehicle,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("vehicles_tab_add_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (isHindi) "वाहन जोड़ें" else "Add Vehicle")
            }
        }

        if (vehicles.isEmpty()) {
            ExpenseEmptyOnboardingCard(
                isHindi = isHindi,
                onAddVehicle = onAddVehicle,
                onAddExpense = onAddVehicle
            )
        } else {
            val compareById = comparisons.associateBy { it.vehicle.id }
            vehicles.forEach { vehicle ->
                val summary = compareById[vehicle.id]
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vehicle_card_${vehicle.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (vehicle.photoUri.isNotBlank()) {
                                AsyncImage(
                                    model = Uri.parse(vehicle.photoUri),
                                    contentDescription = vehicle.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                )
                            } else {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.size(56.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = vehicleIconForType(vehicle.vehicleType),
                                            contentDescription = vehicle.name,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = vehicle.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = buildList {
                                        add(ManagedVehicleType.fromId(vehicle.vehicleType).shortLabelEn)
                                        if (vehicle.brand.isNotBlank() || vehicle.model.isNotBlank()) {
                                            add("${vehicle.brand} ${vehicle.model}".trim())
                                        }
                                        if (vehicle.registrationNumber.isNotBlank()) add(vehicle.registrationNumber)
                                    }.joinToString(" • "),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = buildList {
                                        add(ManagedFuelType.fromId(vehicle.fuelType).labelEn)
                                        if (vehicle.currentOdometerKm > 0.0) add("${formatQuantity(vehicle.currentOdometerKm)} KM")
                                        if (vehicle.currentEngineHours > 0.0) add("${formatQuantity(vehicle.currentEngineHours)} Hrs")
                                    }.joinToString(" • "),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        if (summary != null) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Total: ${formatInr(summary.totalExpenditureInr)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Mileage: ${summary.mileageDisplay}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = LocalTvaColors.current.success,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = { onSelectForDashboard(vehicle) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text(if (isHindi) "डैशबोर्ड देखें" else "View Dashboard")
                            }
                            Row {
                                IconButton(
                                    onClick = { onEditVehicle(vehicle) },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("edit_vehicle_${vehicle.id}")
                                ) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Edit vehicle")
                                }
                                IconButton(
                                    onClick = { onDeleteVehicle(vehicle) },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("delete_vehicle_${vehicle.id}")
                                ) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete vehicle", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }

        if (recentReports.isNotEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (isHindi) "हाल की PDF रिपोर्ट्स" else "Generated PDF Report History",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    recentReports.take(5).forEach { report ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${report.vehicleLabel} (${report.startDate}..${report.endDate})",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${formatInr(report.totalAmountInr)} • ${report.fuelCount + report.expenseCount} entries",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

fun vehicleIconForType(vehicleType: String?): ImageVector = when (ManagedVehicleType.fromId(vehicleType.orEmpty())) {
    ManagedVehicleType.JCB -> Icons.Rounded.Construction
    ManagedVehicleType.TWO_WHEELER -> Icons.Rounded.TwoWheeler
    ManagedVehicleType.CAR, ManagedVehicleType.OTHER -> Icons.Rounded.DirectionsCar
}

@Composable
fun CarMileageAndCostTrackerCard(
    kpis: DashboardKpiSummary,
    isHindi: Boolean,
    modifier: Modifier = Modifier
) {
    val tvaColors = LocalTvaColors.current
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, tvaColors.cyanLight.copy(alpha = 0.3f)),
        modifier = modifier.fillMaxWidth().testTag("car_mileage_cost_tracker_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = tvaColors.cyanLight.copy(alpha = 0.15f),
                        shape = CircleShape,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Speed,
                                contentDescription = null,
                                tint = tvaColors.cyanLight,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = if (isHindi) "कार माइलेज और लागत प्रति किमी" else "Car Mileage & Cost / KM",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isHindi) "सटीक ईंधन खपत और रनिंग कॉस्ट विश्लेषण" else "Precise fuel consumption & running cost breakdown",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Mileage Card
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (isHindi) "औसत माइलेज" else "Average Mileage",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = kpis.averageMileageDisplay,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = tvaColors.success
                        )
                        Text(
                            text = if (isHindi) "फुल-टैंक गणना" else "Full-tank calculation",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                        )
                    }
                }

                // Cost per KM Card
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (isHindi) "लागत प्रति किमी" else "Cost per Kilometer",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = kpis.fuelCostPerKmDisplay,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = tvaColors.accentAmber
                        )
                        Text(
                            text = if (isHindi) "ईंधन खर्च / कुल दूरी" else "Fuel cost / Total distance",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TireRotationReminderCard(
    kpis: DashboardKpiSummary,
    isHindi: Boolean,
    onRecordTireRotation: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val tvaColors = LocalTvaColors.current
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, tvaColors.accentAmber.copy(alpha = 0.3f)),
        modifier = modifier.fillMaxWidth().testTag("tire_rotation_reminder_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = tvaColors.accentAmber.copy(alpha = 0.15f),
                        shape = CircleShape,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Build,
                                contentDescription = null,
                                tint = tvaColors.accentAmber,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = if (isHindi) "टायर रोटेशन रिमाइंडर" else "Tire Rotation Reminder",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isHindi) "हर 10,000 किमी पर टायर रोटेशन आवश्यक है" else "Recommended every 10,000 km for even tread wear",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = if (isHindi) "अंतिम रोटेशन: 12,500 किमी" else "Last Rotated: 12,500 km",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isHindi) "अगला रोटेशन 22,500 किमी पर देय" else "Next due at: 22,500 km (In 4,200 km)",
                        fontSize = 12.sp,
                        color = tvaColors.success
                    )
                }
                Button(
                    onClick = onRecordTireRotation,
                    colors = ButtonDefaults.buttonColors(containerColor = tvaColors.accentAmber),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("record_tire_rotation_button")
                ) {
                    Text(
                        text = if (isHindi) "रोटेशन लॉग करें" else "Log Rotation",
                        fontSize = 12.sp,
                        color = Color.Black,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
