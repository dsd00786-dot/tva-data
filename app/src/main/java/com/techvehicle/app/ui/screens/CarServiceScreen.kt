package com.techvehicle.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.techvehicle.app.R
import com.techvehicle.app.ui.components.Tva3dAccentTone
import com.techvehicle.app.ui.components.Tva3dAssetImage
import com.techvehicle.app.ui.components.TvaServiceCategoryGrid
import com.techvehicle.app.ui.components.TvaServiceGridItem
import com.techvehicle.app.ui.components.TvaTopHeader
import com.techvehicle.app.ui.theme.LocalIsDarkTheme
import com.techvehicle.app.ui.theme.TvaDarkSurface
import com.techvehicle.app.ui.theme.TvaGrayBorder
import com.techvehicle.app.ui.theme.TvaSlate800

private data class CarServiceCheckItem(
    val id: String,
    val title: String,
    val interval: String,
    val specNote: String,
    val isEvSpecific: Boolean = false
)

@Composable
fun CarServiceScreen(
    onBack: () -> Unit,
    onOpenCarDiagnostics: () -> Unit,
    onOpenEvAnalyzer: (tab: String, query: String) -> Unit,
    onOpenCarKnowledge: (folderId: String) -> Unit,
    onOpenWarningLights: () -> Unit,
    onOpenCarParts: () -> Unit,
    onBookCarMechanic: () -> Unit,
    onOpenExpenseManager: () -> Unit,
    onThemeClick: () -> Unit = {}
) {
    val isDark = LocalIsDarkTheme.current
    val cardContainer = if (isDark) TvaDarkSurface else Color.White
    val cardBorder = if (isDark) TvaSlate800 else TvaGrayBorder
    var activePowertrain by rememberSaveable { mutableStateOf("ALL") } // ALL, ICE, EV
    val checkedIds = remember { mutableStateListOf<String>() }

    val serviceChecklist = remember {
        listOf(
            CarServiceCheckItem("oil", "Engine Oil & Oil Filter Replacement", "10,000 km / 12 mo", "Check API SP / ACEA C3 viscosity & drain plug torque"),
            CarServiceCheckItem("brakes", "Brake Pads, Discs & DOT 4 Fluid", "20,000 km", "Measure pad thickness (>= 3mm) & bleed moisture"),
            CarServiceCheckItem("ac", "AC Cabin Filter & Condenser Cooling", "10,000 km", "Clean evaporator fins & verify high/low pressure"),
            CarServiceCheckItem("battery12v", "12V Auxiliary Battery & Charging Check", "Every Service", "Resting >= 12.6V; charging 13.8V–14.4V"),
            CarServiceCheckItem("alignment", "Wheel Alignment, Balancing & Tire Tread", "10,000 km", "Check tread depth (>= 2.5mm) & TPMS calibration"),
            CarServiceCheckItem("obd", "Full ECU & OBD-II Fault Code Scan", "Every Service", "Inspect live trims, ABS wheel sensors & readiness"),
            CarServiceCheckItem("ev_coolant", "EV Battery & Inverter Thermal Coolant", "40,000 km", "Inspect low-conductivity coolant level & pump", isEvSpecific = true),
            CarServiceCheckItem("ev_hv", "HV Isolation, Charging Port & BMS A4 Check", "Every EV Service", "Verify ECAN (1461/1462), HVIL loop & F6UA/F22D VCU", isEvSpecific = true),
            CarServiceCheckItem("ev_gear", "EV Reduction Gear Oil Inspection", "60,000 km", "Check drive motor gearbox seal & oil level", isEvSpecific = true)
        )
    }

    val visibleChecklist = remember(activePowertrain) {
        when (activePowertrain) {
            "ICE" -> serviceChecklist.filter { !it.isEvSpecific }
            "EV" -> serviceChecklist.filter { it.isEvSpecific || it.id in setOf("brakes", "ac", "battery12v", "alignment", "obd") }
            else -> serviceChecklist
        }
    }

    val moduleItems = listOf(
        TvaServiceGridItem(
            id = "obd",
            label = "Car OBD-II",
            iconRes = R.drawable.ic_3d_car_obd,
            accentTone = Tva3dAccentTone.BLUE,
            testTag = "car_service_obd_tile",
            onClick = onOpenCarDiagnostics
        ),
        TvaServiceGridItem(
            id = "ev",
            label = "EV Pinouts",
            iconRes = R.drawable.ic_3d_ev_car,
            accentTone = Tva3dAccentTone.BLUE,
            testTag = "car_service_ev_tile",
            onClick = { onOpenEvAnalyzer("CONNECTORS", "") }
        ),
        TvaServiceGridItem(
            id = "fuses",
            label = "EV Fuses",
            iconRes = R.drawable.ic_3d_schematics,
            accentTone = Tva3dAccentTone.YELLOW,
            testTag = "car_service_fuses_tile",
            onClick = { onOpenEvAnalyzer("FUSES", "") }
        ),
        TvaServiceGridItem(
            id = "parts",
            label = "Car Parts",
            iconRes = R.drawable.ic_3d_spare_parts,
            accentTone = Tva3dAccentTone.STEEL,
            testTag = "car_service_parts_tile",
            onClick = onOpenCarParts
        ),
        TvaServiceGridItem(
            id = "symbols",
            label = "Symbols",
            iconRes = R.drawable.ic_3d_diagnostics,
            accentTone = Tva3dAccentTone.YELLOW,
            testTag = "car_service_symbols_tile",
            onClick = onOpenWarningLights
        ),
        TvaServiceGridItem(
            id = "book",
            label = "Book Tech",
            iconRes = R.drawable.ic_3d_field_techs,
            accentTone = Tva3dAccentTone.GREEN,
            testTag = "car_service_book_tile",
            onClick = onBookCarMechanic
        )
    )

    Column(modifier = Modifier.fillMaxSize()) {
        TvaTopHeader(
            title = "Car Service & Diagnostics",
            locationLabel = "ICE • Hybrid • EV Cars • MG Windsor EV Ready",
            onBack = onBack,
            onThemeClick = onThemeClick
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("car_service_lazy_column"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Clean Hero Card with large existing icon
            item(key = "car_service_hero") {
                Card(
                    colors = CardDefaults.cardColors(containerColor = cardContainer),
                    border = BorderStroke(1.dp, cardBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 2.dp else 4.dp),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Tva3dAssetImage(
                            drawableRes = R.drawable.ic_3d_car_service,
                            contentDescription = "Car Service Hub",
                            size = 72.dp
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Car Service & Electrical Hub",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontSize = 18.5.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Periodic maintenance, OBD-II diagnostics, warning lights, spare parts & MG Windsor EV pinouts.",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 14.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // 2. Car Service Modules Grid (2 large primary cards + 4 compact cards)
            item(key = "car_service_modules_grid") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Car Service Modules",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontSize = 18.5.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    TvaServiceCategoryGrid(
                        items = moduleItems,
                        largeRows = 1,
                        compactColumns = 4
                    )
                }
            }

            // 3. Highlighted EV Car Electrical & Pinout Analyzer Card
            item(key = "car_service_ev_banner") {
                Card(
                    colors = CardDefaults.cardColors(containerColor = cardContainer),
                    border = BorderStroke(1.dp, Color(0xFF06B6D4).copy(alpha = if (isDark) 0.45f else 0.35f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 2.dp else 4.dp),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenEvAnalyzer("CONNECTORS", "") }
                        .testTag("car_service_ev_analyzer_card")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Tva3dAssetImage(
                            drawableRes = R.drawable.ic_3d_ev_car,
                            contentDescription = "MG Windsor EV Electrical Analyzer",
                            size = 56.dp
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "EV Car Electrical Analyzer (MG Windsor EV)",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "363 manual pages • 324 connectors • 1,804 pins • Fuses & Signal Tracer",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.5.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Open EV Analyzer",
                            tint = Color(0xFF06B6D4)
                        )
                    }
                }
            }

            // 4. Interactive Car Periodic & EV Service Checklist
            item(key = "car_service_checklist_header") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Service Inspection Checklist (${checkedIds.size}/${visibleChecklist.size})",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontSize = 18.5.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "Workshop Ready",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val tabs = listOf("ALL" to "All Cars", "ICE" to "Petrol / Diesel", "EV" to "EV Car")
                        items(tabs, key = { it.first }) { (id, label) ->
                            FilterChip(
                                selected = activePowertrain == id,
                                onClick = { activePowertrain = id },
                                label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                                modifier = Modifier.testTag("car_service_filter_$id")
                            )
                        }
                    }
                }
            }

            items(visibleChecklist, key = { it.id }) { item ->
                val checked = item.id in checkedIds
                Surface(
                    color = if (checked) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (isDark) 0.30f else 0.45f)
                    } else {
                        cardContainer
                    },
                    border = BorderStroke(
                        1.dp,
                        if (checked) MaterialTheme.colorScheme.primary else cardBorder
                    ),
                    shadowElevation = if (isDark) 1.dp else 2.dp,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (checked) checkedIds.remove(item.id) else checkedIds.add(item.id)
                        }
                        .testTag("car_check_${item.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = if (checked) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = if (checked) "Checked" else "Unchecked",
                            tint = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(24.dp)
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontSize = 15.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${item.interval} • ${item.specNote}",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.5.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // 5. Action Footer: Log Service Expense / Open Car Knowledge / Book Mechanic
            item(key = "car_service_footer_actions") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onBookCarMechanic,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("car_service_book_btn")
                        ) {
                            Icon(Icons.Rounded.Build, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Book Car Service", fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = onOpenExpenseManager,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("car_service_expense_btn")
                        ) {
                            Text("Save Service Bill", fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    OutlinedButton(
                        onClick = { onOpenCarKnowledge("DTC") },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("car_service_knowledge_btn")
                    ) {
                        Text("Open Full Car Engineering Folders (DTC, Symbols, Drawings, Parts)", fontSize = 13.5.sp)
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }
            }
        }
    }
}
