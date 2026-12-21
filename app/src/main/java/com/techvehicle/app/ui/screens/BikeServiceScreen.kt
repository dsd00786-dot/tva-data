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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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

import com.techvehicle.app.ui.theme.LocalLanguageController
import com.techvehicle.app.ui.theme.SupportedLanguage
import androidx.compose.foundation.Image
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField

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
    val isHindi = LocalLanguageController.current.currentLanguage == SupportedLanguage.HINDI
    var activePowertrain by rememberSaveable { mutableStateOf("ALL") } // ALL, PETROL, EV2W
    var showBikeParts3dDialog by rememberSaveable { mutableStateOf(false) }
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

            // 3D Two-Wheeler Parts Inspector Card
            item(key = "bike_parts_3d_inspector_card") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showBikeParts3dDialog = true }
                        .testTag("bike_parts_3d_inspector_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = cardContainer),
                    border = BorderStroke(1.dp, bikeCrimson.copy(alpha = 0.4f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 2.dp else 4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Tva3dAssetImage(
                            drawableRes = R.drawable.ic_3d_spare_parts,
                            contentDescription = "Bike Parts 3D",
                            size = 56.dp
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = if (isHindi) "3D बाइक पार्ट्स और कंपोनेंट इंस्पेक्टर" else "3D Bike Parts & Component Inspector",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isHindi) "BS6 FI इंजेक्टर, क्लच प्लेट, चेन-सप्रोकेट और 3D पार्ट्स विवरण देखें" else "Explore BS6 FI injectors, clutch plates, chain-sprockets & specs",
                                style = MaterialTheme.typography.bodySmall,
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

    if (showBikeParts3dDialog) {
        BikeParts3dInspectorDialog(
            isHindi = isHindi,
            onDismiss = { showBikeParts3dDialog = false }
        )
    }
}

private data class BikePart3dDetail(
    val id: String,
    val nameEn: String,
    val nameHi: String,
    val category: String,
    val oemNumber: String,
    val photoRes: Int,
    val accentTone: Tva3dAccentTone,
    val lifespan: String,
    val detailsEn: String,
    val detailsHi: String,
    val specs: List<String>
)

@Composable
private fun BikeParts3dInspectorDialog(
    isHindi: Boolean,
    onDismiss: () -> Unit
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var expandedPartId by rememberSaveable { mutableStateOf<String?>(null) }

    val partsList = remember {
        listOf(
            BikePart3dDetail(
                id = "bike_fi",
                nameEn = "BS6 FI Injector & Throttle Body",
                nameHi = "बीएस6 एफआई इंजेक्टर और थ्रॉटल बॉडी",
                category = "Fuel Injection",
                oemNumber = "OEM-BIKE-FI01",
                photoRes = R.drawable.img_guide_spark_injector,
                accentTone = Tva3dAccentTone.BLUE,
                lifespan = "50,000 km",
                detailsEn = "Electronic fuel injection nozzle and throttle valve delivering exact air-fuel ratio governed by BS6 OBD2B ECU maps.",
                detailsHi = "इलेक्ट्रॉनिक फ्यूल इंजेक्शन नोजल और थ्रॉटल वाल्व जो बीएस6 ईसीयू के अनुसार सटीक हवा-ईंधन अनुपात प्रदान करता है।",
                specs = listOf("Fuel Pressure: 3.0 bar", "Injector Type: 6-hole atomizing", "TPS Sensor: Integrated Hall effect")
            ),
            BikePart3dDetail(
                id = "bike_clutch",
                nameEn = "Wet Multi-plate Clutch Assembly",
                nameHi = "वेट मल्टी-प्लेट क्लच असेंबली",
                category = "Transmission",
                oemNumber = "OEM-BIKE-CL99",
                photoRes = R.drawable.img_guide_clutch_plate,
                accentTone = Tva3dAccentTone.STEEL,
                lifespan = "30,000 km",
                detailsEn = "Friction plates and clutch springs submerged in engine oil providing smooth engagement and progressive slip control.",
                detailsHi = "फ्रिक्शन प्लेट्स और क्लच स्प्रिंग्स जो इंजन ऑयल में डूबे होते हैं और सुचारू जुड़ाव प्रदान करते हैं।",
                specs = listOf("Plates: 5 Friction / 4 Steel", "Spring Tension: Heavy duty", "Oil Spec: JASO MA2")
            ),
            BikePart3dDetail(
                id = "bike_chain",
                nameEn = "Drive Chain & O-Ring Sprocket Kit",
                nameHi = "ड्राइव चेन और ओ-रिंग स्प्रोकेट किट",
                category = "Drivetrain",
                oemNumber = "OEM-BIKE-CHN4",
                photoRes = R.drawable.img_guide_timing_kit,
                accentTone = Tva3dAccentTone.YELLOW,
                lifespan = "20,000 km",
                detailsEn = "Heavy-duty sealed O-ring chain and high-tensile steel front/rear sprockets transmitting engine torque to the rear wheel.",
                detailsHi = "हेवी-ड्यूटी सील्ड ओ-रिंग चेन और हाई-टेन्साइल स्टील फ्रंट/रियर स्प्रोकेट जो इंजन टॉर्क को पिछले पहिये तक पहुंचाते हैं।",
                specs = listOf("Chain Pitch: 428 / 520", "Links: 118 / 122", "Tensile Strength: 22 kN")
            ),
            BikePart3dDetail(
                id = "bike_brakes",
                nameEn = "Hydraulic Brake Pads & Rotor Discs",
                nameHi = "हाइड्रोलिक ब्रेक पैड्स और रोटर डिस्क",
                category = "Braking System",
                oemNumber = "OEM-BIKE-BRK2",
                photoRes = R.drawable.img_guide_brake_pads,
                accentTone = Tva3dAccentTone.YELLOW,
                lifespan = "15,000 km",
                detailsEn = "Sintered metal brake pads and drilled stainless steel disc rotors equipped with dual-channel ABS hydraulic modulation.",
                detailsHi = "सिंtered मेटल ब्रेक पैड्स और ड्रिल किए गए स्टेनलेस स्टील डिस्क रोटर्स जो डुअल-चैनल ABS हाइड्रोलिक्स से सुसज्जित हैं।",
                specs = listOf("Rotor Thickness: 4.5mm", "Pad Compound: Sintered HH", "Fluid: DOT 4")
            ),
            BikePart3dDetail(
                id = "bike_fork",
                nameEn = "Front Telescopic Fork & Oil Seals",
                nameHi = "फ्रंट टेलीस्कोपिक फोर्क और ऑयल सील्स",
                category = "Suspension",
                oemNumber = "OEM-BIKE-FRK8",
                photoRes = R.drawable.img_guide_suspension,
                accentTone = Tva3dAccentTone.GREEN,
                lifespan = "40,000 km",
                detailsEn = "Hydraulic front forks absorbing road impacts with precision inner tubes, damper valves, and leak-proof wiper seals.",
                detailsHi = "हाइड्रोलिक फ्रंट फोर्क्स जो सटीक इनर ट्यूबों और वाइपर सील के साथ सड़क के झटकों को अवशोषित करते हैं।",
                specs = listOf("Fork Oil: SAE 10W / 15W", "Tube Diameter: 37mm / 41mm", "Travel: 120mm - 135mm")
            ),
            BikePart3dDetail(
                id = "bike_cdi",
                nameEn = "Magneto Coil & CDI Ignition Unit",
                nameHi = "मैग्नेटो कॉइल और सीडीआई इग्निशन यूनिट",
                category = "Electrical & Ignition",
                oemNumber = "OEM-BIKE-CDI5",
                photoRes = R.drawable.img_guide_battery_alt,
                accentTone = Tva3dAccentTone.BLUE,
                lifespan = "Vehicle Lifetime",
                detailsEn = "Generates alternating current electricity and computes optimal ignition spark timing across all throttle positions.",
                detailsHi = "प्रत्यावर्ती धारा (AC) बिजली उत्पन्न करता है और सभी थ्रॉटल पोजीशन पर इग्निशन स्पार्क समय की गणना करता है।",
                specs = listOf("Stator Output: 12V 10A", "Ignition Timing: Microprocessor mapped", "Spark Voltage: 25,000V")
            )
        )
    }

    val filtered = partsList.filter {
        val q = searchQuery.trim()
        q.isEmpty() ||
            it.nameEn.contains(q, true) ||
            it.nameHi.contains(q, true) ||
            it.category.contains(q, true) ||
            it.oemNumber.contains(q, true)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {},
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isHindi) "3D बाइक पार्ट्स कैटलॉग और डिटेल्स" else "3D Bike Parts Catalog & Details",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close")
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(480.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(if (isHindi) "पार्ट्स, ओईएम कोड या श्रेणी खोजें..." else "Search parts, OEM code, category...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear")
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("bike_parts_search_input")
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.id }) { part ->
                        val isExpanded = expandedPartId == part.id
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expandedPartId = if (isExpanded) null else part.id }
                                .testTag("bike_part_item_${part.id}"),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Image(
                                        painter = painterResource(id = part.photoRes),
                                        contentDescription = part.nameEn,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = if (isHindi) part.nameHi else part.nameEn,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${part.category} • OEM: ${part.oemNumber}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFFEF4444)
                                        )
                                    }
                                }

                                Text(
                                    text = if (isHindi) part.detailsHi else part.detailsEn,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                if (isExpanded) {
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = if (isHindi) "तकनीकी विशिष्टता (Specifications):" else "Technical Specifications:",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        part.specs.forEach { spec ->
                                            Text(
                                                text = "• $spec",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "${if (isHindi) "अनुमानित कार्य जीवनकाल" else "Expected Lifespan"}: ${part.lifespan}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFFEF4444)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        shape = RoundedCornerShape(24.dp)
    )
}
