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

private data class BikeServiceCheckItem(
    val id: String,
    val title: String,
    val interval: String,
    val specNote: String,
    val isEv2w: Boolean = false
)

@Composable
fun BikeServiceScreen(
    onBack: () -> Unit,
    onOpenBikeDiagnostics: () -> Unit,
    onOpenBikeWizard: () -> Unit,
    onOpenBikeKnowledge: (folderId: String) -> Unit,
    onOpenBikeParts: () -> Unit,
    onBookBikeMechanic: () -> Unit,
    onOpenExpenseManager: () -> Unit,
    onThemeClick: () -> Unit = {}
) {
    val isDark = LocalIsDarkTheme.current
    val cardContainer = if (isDark) TvaDarkSurface else Color.White
    val cardBorder = if (isDark) TvaSlate800 else TvaGrayBorder
    val bikeCrimson = Color(0xFFEF4444)
    var activePowertrain by rememberSaveable { mutableStateOf("ALL") } // ALL, PETROL, EV2W
    val checkedIds = remember { mutableStateListOf<String>() }

    val serviceChecklist = remember {
        listOf(
            BikeServiceCheckItem(
                id = "engine_oil",
                title = "Engine Oil & Oil Strainer / Filter",
                interval = "3,000–5,000 km",
                specNote = "Use JASO MA2 10W-30 / 10W-40 / 20W-50 & inspect drain washer"
            ),
            BikeServiceCheckItem(
                id = "chain_sprocket",
                title = "Drive Chain Cleaning, Lube & Slack Check",
                interval = "1,000 km",
                specNote = "Adjust 20–30 mm free play & inspect sprocket teeth wear"
            ),
            BikeServiceCheckItem(
                id = "brakes_abs",
                title = "Brake Pads, Discs & ABS Wheel Speed Sensor",
                interval = "6,000 km",
                specNote = "Verify pad thickness (>= 2 mm), DOT 4 fluid & tone ring gap"
            ),
            BikeServiceCheckItem(
                id = "air_spark",
                title = "Air Filter Element & Spark Plug Gap",
                interval = "6,000–10,000 km",
                specNote = "Replace paper filter & verify 0.7–0.8 mm spark plug gap"
            ),
            BikeServiceCheckItem(
                id = "fi_obd2b",
                title = "BS6 OBD2B FI Throttle Body, TPS & Fuel Pump",
                interval = "Every Service",
                specNote = "Scan P0122-FI TPS voltage, 3.0-bar rail pressure & O2 sensor"
            ),
            BikeServiceCheckItem(
                id = "suspension_tires",
                title = "Fork Oil Seals, Tire Tread & Steering Cone",
                interval = "Every Service",
                specNote = "Check front fork seals for leaks, tire PSI & handle cone play"
            ),
            BikeServiceCheckItem(
                id = "ev_battery",
                title = "EV 2W Battery Pack SoH, BMS & Charge Port",
                interval = "Every EV Service",
                specNote = "Inspect cell balance, thermal cutoff & charging connector pins",
                isEv2w = true
            ),
            BikeServiceCheckItem(
                id = "ev_motor",
                title = "Hub / Mid-Drive Motor, Controller & Regen Check",
                interval = "5,000 km",
                specNote = "Check Hall sensor phase continuity, belt drive & throttle Hall",
                isEv2w = true
            ),
            BikeServiceCheckItem(
                id = "ev_aux",
                title = "12V DC-DC Converter, Harness & MCB Isolator",
                interval = "Every EV Service",
                specNote = "Verify 12V auxiliary rail & waterproof connector seals",
                isEv2w = true
            )
        )
    }

    val visibleChecklist = remember(activePowertrain) {
        when (activePowertrain) {
            "PETROL" -> serviceChecklist.filter { !it.isEv2w }
            "EV2W" -> serviceChecklist.filter { it.isEv2w || it.id in setOf("brakes_abs", "suspension_tires") }
            else -> serviceChecklist
        }
    }

    val moduleItems = listOf(
        TvaServiceGridItem(
            id = "obd",
            label = "Bike OBD2B",
            iconRes = R.drawable.ic_3d_bike_service,
            accentTone = Tva3dAccentTone.YELLOW,
            testTag = "bike_service_obd_tile",
            onClick = onOpenBikeDiagnostics
        ),
        TvaServiceGridItem(
            id = "wiring",
            label = "Wiring",
            iconRes = R.drawable.ic_3d_schematics,
            accentTone = Tva3dAccentTone.BLUE,
            testTag = "bike_service_wiring_tile",
            onClick = { onOpenBikeKnowledge("DRAWINGS") }
        ),
        TvaServiceGridItem(
            id = "wizard",
            label = "Symptom",
            iconRes = R.drawable.ic_3d_symptom_wizard,
            accentTone = Tva3dAccentTone.BLUE,
            testTag = "bike_service_wizard_tile",
            onClick = onOpenBikeWizard
        ),
        TvaServiceGridItem(
            id = "parts",
            label = "Bike Parts",
            iconRes = R.drawable.ic_3d_spare_parts,
            accentTone = Tva3dAccentTone.STEEL,
            testTag = "bike_service_parts_tile",
            onClick = onOpenBikeParts
        ),
        TvaServiceGridItem(
            id = "symbols",
            label = "Symbols",
            iconRes = R.drawable.ic_3d_diagnostics,
            accentTone = Tva3dAccentTone.YELLOW,
            testTag = "bike_service_symbols_tile",
            onClick = { onOpenBikeKnowledge("SYMBOLS") }
        ),
        TvaServiceGridItem(
            id = "book",
            label = "Book Tech",
            iconRes = R.drawable.ic_3d_field_techs,
            accentTone = Tva3dAccentTone.GREEN,
            testTag = "bike_service_book_tile",
            onClick = onBookBikeMechanic
        )
    )

    Column(modifier = Modifier.fillMaxSize()) {
        TvaTopHeader(
            title = "Bike Service & Diagnostics",
            locationLabel = "BS6 FI • OBD2B • ABS • EV 2-Wheelers Ready",
            onBack = onBack,
            onThemeClick = onThemeClick
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("bike_service_lazy_column"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Clean Hero Card with large existing icon
            item(key = "bike_service_hero") {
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
                            drawableRes = R.drawable.ic_3d_bike_service,
                            contentDescription = "Bike Service Hub",
                            size = 72.dp
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Bike Service & FI Diagnostics Hub",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontSize = 18.5.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Periodic maintenance, BS6 OBD2B FI & ABS diagnostics, wiring diagrams, OEM parts & EV 2W checks.",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 14.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // 2. Bike Service Modules Grid (2 large primary cards + 4 compact cards)
            item(key = "bike_service_modules_grid") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Bike Service Modules",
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

            // 3. Highlighted Bike FI, ABS & EV 2W Diagnostic Hub Card
            item(key = "bike_service_fi_banner") {
                Card(
                    colors = CardDefaults.cardColors(containerColor = cardContainer),
                    border = BorderStroke(1.dp, bikeCrimson.copy(alpha = if (isDark) 0.45f else 0.35f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 2.dp else 4.dp),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenBikeKnowledge("DTC") }
                        .testTag("bike_service_fi_card")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Tva3dAssetImage(
                            drawableRes = R.drawable.ic_3d_bike_service,
                            contentDescription = "BS6 FI and ABS Bike Hub",
                            size = 56.dp
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "BS6 OBD2B FI, ABS & EV 2W Hub",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "TVS Apache, Bajaj Pulsar, Hero, Royal Enfield, Honda & EV Scooters • DTCs, Symbols & Wiring",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.5.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Open Bike Engineering Hub",
                            tint = bikeCrimson
                        )
                    }
                }
            }

            // 4. Interactive Bike Periodic & EV 2W Service Checklist
            item(key = "bike_service_checklist_header") {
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
                        val tabs = listOf(
                            "ALL" to "All Bikes",
                            "PETROL" to "BS6 Petrol / FI",
                            "EV2W" to "EV Bike / Scooter"
                        )
                        items(tabs, key = { it.first }) { (id, label) ->
                            FilterChip(
                                selected = activePowertrain == id,
                                onClick = { activePowertrain = id },
                                label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                                modifier = Modifier.testTag("bike_service_filter_$id")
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
                        .testTag("bike_check_${item.id}")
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

            // 5. Action Footer: Book Bike Service / Save Service Bill / Open Full Bike Folders
            item(key = "bike_service_footer_actions") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onBookBikeMechanic,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("bike_service_book_btn")
                        ) {
                            Icon(Icons.Rounded.Build, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Book Bike Service", fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = onOpenExpenseManager,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("bike_service_expense_btn")
                        ) {
                            Text("Save Service Bill", fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    OutlinedButton(
                        onClick = { onOpenBikeKnowledge("DTC") },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("bike_service_knowledge_btn")
                    ) {
                        Text("Open Full Bike Engineering Folders (DTC, Symbols, Drawings, Parts)", fontSize = 13.5.sp)
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }
            }
        }
    }
}
