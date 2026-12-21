package com.techvehicle.app.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.FilterAlt
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Inventory
import androidx.compose.material.icons.rounded.Numbers
import androidx.compose.material.icons.rounded.PrecisionManufacturing
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.techvehicle.app.R
import com.techvehicle.app.data.catalog.JcbEnginePartItem
import com.techvehicle.app.data.catalog.JcbEnginePartsCatalog
import com.techvehicle.app.data.catalog.JcbStage5DtcCatalog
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
import kotlinx.coroutines.delay

private data class JcbServiceCheckItem(
    val id: String,
    val title: String,
    val interval: String,
    val specNote: String,
    val isHydraulics: Boolean = false,
    val isStage5: Boolean = false
)

@Composable
fun JcbServiceScreen(
    onBack: () -> Unit,
    onOpenJcbDiagnostics: () -> Unit,
    onOpenJcbWizard: () -> Unit,
    onOpenJcbKnowledge: (folderId: String) -> Unit,
    onOpenJcbParts: () -> Unit,
    onBookJcbMechanic: () -> Unit,
    onOpenExpenseManager: () -> Unit,
    onThemeClick: () -> Unit = {}
) {
    val isDark = LocalIsDarkTheme.current
    val jcbAmber = Color(0xFFF59E0B)

    // Primary Tab: "SERVICE" or "ENGINE_PARTS"
    var activeTab by rememberSaveable { mutableStateOf("SERVICE") }

    // Intercept back button to return to SERVICE tab if currently in ENGINE_PARTS
    BackHandler(enabled = activeTab == "ENGINE_PARTS") {
        activeTab = "SERVICE"
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TvaTopHeader(
            title = if (activeTab == "ENGINE_PARTS") "JCB Engine Parts & Numbers" else "JCB Service & Diagnostics",
            locationLabel = if (activeTab == "ENGINE_PARTS") {
                "${JcbEnginePartsCatalog.OFFICIAL_COMPANY} • EcoMAX 444 / 448 Engine Parts"
            } else {
                "3DX • 4DX • NXT 205 • EcoMAX Stage V & Hydraulics"
            },
            onBack = {
                if (activeTab == "ENGINE_PARTS") {
                    activeTab = "SERVICE"
                } else {
                    onBack()
                }
            },
            onThemeClick = onThemeClick
        )

        // Primary Tab Bar Switcher
        TabRow(
            selectedTabIndex = if (activeTab == "SERVICE") 0 else 1,
            containerColor = if (isDark) TvaDarkSurface else MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
            indicator = { tabPositions ->
                val tabIdx = if (activeTab == "SERVICE") 0 else 1
                if (tabPositions.isNotEmpty() && tabIdx < tabPositions.size) {
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[tabIdx]),
                        color = jcbAmber,
                        height = 3.dp
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Tab(
                selected = activeTab == "SERVICE",
                onClick = { activeTab = "SERVICE" },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("jcb_service_tab_checklist"),
                text = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Build,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = if (activeTab == "SERVICE") jcbAmber else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Service & Inspection",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = if (activeTab == "SERVICE") FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (activeTab == "SERVICE") {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
            )

            Tab(
                selected = activeTab == "ENGINE_PARTS",
                onClick = { activeTab = "ENGINE_PARTS" },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("jcb_service_tab_parts"),
                text = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Numbers,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = if (activeTab == "ENGINE_PARTS") jcbAmber else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Engine Parts & Numbers",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = if (activeTab == "ENGINE_PARTS") FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (activeTab == "ENGINE_PARTS") {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = jcbAmber.copy(alpha = if (isDark) 0.25f else 0.15f)
                        ) {
                            Text(
                                text = "${JcbEnginePartsCatalog.parts.size}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                ),
                                color = if (isDark) Color(0xFFFDE68A) else Color(0xFFB45309),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            )
        }

        // Tab Content
        if (activeTab == "SERVICE") {
            JcbServiceChecklistView(
                onOpenJcbDiagnostics = onOpenJcbDiagnostics,
                onOpenJcbWizard = onOpenJcbWizard,
                onOpenJcbKnowledge = onOpenJcbKnowledge,
                onOpenJcbParts = onOpenJcbParts,
                onOpenEnginePartsCatalog = { activeTab = "ENGINE_PARTS" },
                onBookJcbMechanic = onBookJcbMechanic,
                onOpenExpenseManager = onOpenExpenseManager
            )
        } else {
            JcbEnginePartsCatalogView(
                onOpenJcbPartsOrder = onOpenJcbParts
            )
        }
    }
}

@Composable
private fun JcbServiceChecklistView(
    onOpenJcbDiagnostics: () -> Unit,
    onOpenJcbWizard: () -> Unit,
    onOpenJcbKnowledge: (folderId: String) -> Unit,
    onOpenJcbParts: () -> Unit,
    onOpenEnginePartsCatalog: () -> Unit,
    onBookJcbMechanic: () -> Unit,
    onOpenExpenseManager: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val cardContainer = if (isDark) TvaDarkSurface else Color.White
    val cardBorder = if (isDark) TvaSlate800 else TvaGrayBorder
    val jcbAmber = Color(0xFFF59E0B)
    val isHindi = LocalLanguageController.current.currentLanguage == SupportedLanguage.HINDI
    var activeSystemFilter by rememberSaveable { mutableStateOf("ALL") }
    var showJcbParts3dDialog by rememberSaveable { mutableStateOf(false) }
    val checkedIds = remember { mutableStateListOf<String>() }

    val serviceChecklist = remember {
        listOf(
            JcbServiceCheckItem(
                id = "engine_oil",
                title = "Engine Oil & Filter (EcoMAX 444 / 448)",
                interval = "500 hrs",
                specNote = "Check 15W-40 / 10W-40 low-SAPS spec & crankcase breather"
            ),
            JcbServiceCheckItem(
                id = "hyd_oil",
                title = "Hydraulic Oil, Return Filter & 250-Bar MRV",
                interval = "1,000 hrs",
                specNote = "Verify 250-bar main relief pressure & clean suction strainer",
                isHydraulics = true
            ),
            JcbServiceCheckItem(
                id = "greasing",
                title = "Boom, Dipper, Bucket & Kingpost Greasing",
                interval = "10 hrs / Daily",
                specNote = "Grease all 16 pivot pins & inspect bush/pin play",
                isHydraulics = true
            ),
            JcbServiceCheckItem(
                id = "fuel_water",
                title = "Fuel Water Separator & Dual Filter Service",
                interval = "250 hrs",
                specNote = "Drain sedimenter bowl & check common-rail lift pressure"
            ),
            JcbServiceCheckItem(
                id = "transmission",
                title = "Powershift Transmission & Axle Oil Check",
                interval = "1,000 hrs",
                specNote = "Check hot transmission oil level & clean magnetic plug",
                isHydraulics = true
            ),
            JcbServiceCheckItem(
                id = "cooling",
                title = "Radiator Core, Hydraulic Cooler & Fan Belt",
                interval = "Every Service",
                specNote = "Clean cooler fins, check belt tension & coolant freeze point"
            ),
            JcbServiceCheckItem(
                id = "stage5_dpf",
                title = "Stage V DPF Soot Load & Forced Regen Check",
                interval = "Every Stage V Service",
                specNote = "Inspect differential pressure sensor & ash load via ECU (0x00)",
                isStage5 = true
            ),
            JcbServiceCheckItem(
                id = "stage5_scr",
                title = "DEF / AdBlue SCR Injector & DCU (0x3D) Check",
                interval = "500 hrs",
                specNote = "Verify 32.5% DEF quality, dosing pressure & NOx sensors",
                isStage5 = true
            ),
            JcbServiceCheckItem(
                id = "livelink_can",
                title = "J1939 CAN Bus, MECU (0x27) & Battery Check",
                interval = "Every Service",
                specNote = "Verify alternator charging, 60-ohm CAN bus & active fault log",
                isStage5 = true
            )
        )
    }

    val visibleChecklist = remember(activeSystemFilter) {
        when (activeSystemFilter) {
            "HYDRAULICS" -> serviceChecklist.filter { it.isHydraulics || it.id in setOf("engine_oil", "fuel_water", "cooling") }
            "STAGE5" -> serviceChecklist.filter { it.isStage5 || it.id in setOf("engine_oil", "fuel_water", "cooling") }
            else -> serviceChecklist
        }
    }

    val moduleItems = listOf(
        TvaServiceGridItem(
            id = "parts_catalog",
            label = "Engine Parts",
            iconRes = R.drawable.ic_3d_spare_parts,
            accentTone = Tva3dAccentTone.YELLOW,
            testTag = "jcb_service_engine_parts_tile",
            onClick = onOpenEnginePartsCatalog
        ),
        TvaServiceGridItem(
            id = "dtc",
            label = "JCB DTCs",
            iconRes = R.drawable.ic_3d_jcb_service,
            accentTone = Tva3dAccentTone.YELLOW,
            testTag = "jcb_service_dtc_tile",
            onClick = onOpenJcbDiagnostics
        ),
        TvaServiceGridItem(
            id = "hydraulics",
            label = "Hydraulics",
            iconRes = R.drawable.ic_3d_schematics,
            accentTone = Tva3dAccentTone.BLUE,
            testTag = "jcb_service_drawings_tile",
            onClick = { onOpenJcbKnowledge("DRAWINGS") }
        ),
        TvaServiceGridItem(
            id = "wizard",
            label = "Symptom",
            iconRes = R.drawable.ic_3d_symptom_wizard,
            accentTone = Tva3dAccentTone.BLUE,
            testTag = "jcb_service_wizard_tile",
            onClick = onOpenJcbWizard
        ),
        TvaServiceGridItem(
            id = "spares",
            label = "All Spares",
            iconRes = R.drawable.ic_3d_spare_parts,
            accentTone = Tva3dAccentTone.STEEL,
            testTag = "jcb_service_parts_tile",
            onClick = onOpenJcbParts
        ),
        TvaServiceGridItem(
            id = "book",
            label = "Book Tech",
            iconRes = R.drawable.ic_3d_field_techs,
            accentTone = Tva3dAccentTone.GREEN,
            testTag = "jcb_service_book_tile",
            onClick = onBookJcbMechanic
        )
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("jcb_service_lazy_column"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Clean Hero Card
        item(key = "jcb_service_hero") {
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
                        drawableRes = R.drawable.ic_3d_jcb_service,
                        contentDescription = "JCB Service Hub",
                        size = 72.dp
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "JCB Service & Hydraulics Hub",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontSize = 18.5.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Periodic 250/500/1000-hr maintenance, Stage V DTCs, 250-bar hydraulics & ${JcbEnginePartsCatalog.OFFICIAL_COMPANY} engine parts catalog.",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 14.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // 2. Spotlight Banner for JCB Engine Parts Name & Number Feature
        item(key = "jcb_engine_parts_spotlight") {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isDark) Color(0xFF1E1B18) else Color(0xFFFFFBEB)
                ),
                border = BorderStroke(1.2.dp, jcbAmber.copy(alpha = if (isDark) 0.6f else 0.5f)),
                elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 2.dp else 4.dp),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenEnginePartsCatalog() }
                    .testTag("jcb_service_parts_spotlight_card")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Tva3dAssetImage(
                        drawableRes = R.drawable.ic_3d_spare_parts,
                        contentDescription = "JCB Engine Parts",
                        size = 60.dp
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "JCB Engine Parts & Numbers",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = jcbAmber
                            ) {
                                Text(
                                    text = JcbEnginePartsCatalog.OFFICIAL_COMPANY,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.Black
                                    ),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "${JcbEnginePartsCatalog.parts.size}+ ${JcbEnginePartsCatalog.OFFICIAL_COMPANY} part numbers (320/XXXXX) for pistons, FIP, gaskets, belts & 1-tap copy.",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.5.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Browse Engine Parts Catalog",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isDark) Color(0xFFFBBF24) else Color(0xFFB45309)
                                )
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = if (isDark) Color(0xFFFBBF24) else Color(0xFFB45309),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        // 3D Heavy Machinery Parts Inspector Card
        item(key = "jcb_parts_3d_inspector_card") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showJcbParts3dDialog = true }
                    .testTag("jcb_parts_3d_inspector_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = cardContainer),
                border = BorderStroke(1.dp, jcbAmber.copy(alpha = 0.4f)),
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
                        contentDescription = "JCB Parts 3D",
                        size = 56.dp
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = if (isHindi) "3D जेसीबी पार्ट्स और हाइड्रोलिक कंपोनेंट इंस्पेक्टर" else "3D JCB Parts & Hydraulic Component Inspector",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isHindi) "EcoMAX 444 इंजन पार्ट्स, हाइड्रोलिक पंप, सिलिंडर्स और 3D पार्ट्स विवरण" else "Explore EcoMAX parts, hydraulic pumps, cylinders, OEM codes & specs",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // 3. JCB Service Modules Grid
        item(key = "jcb_service_modules_grid") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "JCB Service Modules",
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

        // 4. Highlighted JCB Stage V Diagnostic Catalog Card
        item(key = "jcb_service_stage5_banner") {
            Card(
                colors = CardDefaults.cardColors(containerColor = cardContainer),
                border = BorderStroke(1.dp, jcbAmber.copy(alpha = if (isDark) 0.48f else 0.40f)),
                elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 2.dp else 4.dp),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenJcbDiagnostics() }
                    .testTag("jcb_service_stage5_card")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Tva3dAssetImage(
                        drawableRes = R.drawable.ic_3d_jcb_service,
                        contentDescription = "JCB Stage V Diagnostic Catalog",
                        size = 56.dp
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "${JcbStage5DtcCatalog.CATALOG_TITLE} (${JcbStage5DtcCatalog.records.size} DTCs)",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 17.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "EcoMAX 444/448 • Engine (0x00), MECU (0x27), DCU (0x3D) • SPN/FMI & 250-Bar MRV",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.5.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = "Open JCB Stage V Catalog",
                        tint = jcbAmber
                    )
                }
            }
        }

        // 5. Interactive JCB Periodic & Stage V Service Checklist
        item(key = "jcb_service_checklist_header") {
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
                        "ALL" to "All JCB",
                        "HYDRAULICS" to "Hydraulics & 3DX",
                        "STAGE5" to "EcoMAX Stage V"
                    )
                    items(tabs, key = { it.first }) { (id, label) ->
                        FilterChip(
                            selected = activeSystemFilter == id,
                            onClick = { activeSystemFilter = id },
                            label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                            modifier = Modifier.testTag("jcb_service_filter_$id")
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
                    .testTag("jcb_check_${item.id}")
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

        // 6. Action Footer
        item(key = "jcb_service_footer_actions") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onBookJcbMechanic,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("jcb_service_book_btn")
                    ) {
                        Icon(Icons.Rounded.Build, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Book JCB Service", fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    OutlinedButton(
                        onClick = onOpenExpenseManager,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("jcb_service_expense_btn")
                    ) {
                        Text("Save Service Bill", fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                OutlinedButton(
                    onClick = onOpenEnginePartsCatalog,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("jcb_service_parts_catalog_btn")
                ) {
                    Icon(Icons.Rounded.Numbers, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Open JCB Engine Part Names & Numbers Directory", fontSize = 13.5.sp)
                }
                OutlinedButton(
                    onClick = { onOpenJcbKnowledge("DTC") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("jcb_service_knowledge_btn")
                ) {
                    Text("Open Full JCB Engineering Folders (DTC, Symbols, Drawings)", fontSize = 13.5.sp)
                }
                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }

    if (showJcbParts3dDialog) {
        JcbParts3dInspectorDialog(
            isHindi = isHindi,
            onDismiss = { showJcbParts3dDialog = false }
        )
    }
}

private data class JcbPart3dDetail(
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
private fun JcbParts3dInspectorDialog(
    isHindi: Boolean,
    onDismiss: () -> Unit
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var expandedPartId by rememberSaveable { mutableStateOf<String?>(null) }

    val partsList = remember {
        listOf(
            JcbPart3dDetail(
                id = "jcb_mecu",
                nameEn = "EcoMAX 444/448 Cylinder Head & Valves",
                nameHi = "इकोमैक्स 444/448 सिलेंडर हेड और वाल्व",
                category = "Engine Assembly",
                oemNumber = "OEM-320/09200",
                photoRes = R.drawable.img_part_jcb_mecu,
                accentTone = Tva3dAccentTone.YELLOW,
                lifespan = "10,000 hrs",
                detailsEn = "Heavy-duty cast iron cylinder head with precision intake/exhaust valve guides and direct injection ports for EcoMAX diesels.",
                detailsHi = "हेवी-ड्यूटी कास्ट आयरन सिलेंडर हेड जिसमें सटीक वाल्व गाइड और डायरेक्ट इंजेक्शन पोर्ट हैं।",
                specs = listOf("Valves per cylinder: 4", "Material: High-alloy cast iron", "Torque Spec: 180 Nm + 90 deg")
            ),
            JcbPart3dDetail(
                id = "jcb_mrv",
                nameEn = "Main Hydraulic Piston Pump (Rexroth/Kawasaki)",
                nameHi = "मुख्य हाइड्रोलिक पिस्टन पंप (रेक्सroth / कावासाकी)",
                category = "Hydraulics",
                oemNumber = "OEM-20/925300",
                photoRes = R.drawable.img_part_jcb_mrv,
                accentTone = Tva3dAccentTone.BLUE,
                lifespan = "8,000 hrs",
                detailsEn = "Swashplate axial piston pump generating up to 250 bar system pressure for backhoe loader and excavator hydraulics.",
                detailsHi = "स्वाशप्लेट अक्षीय पिस्टन पंप जो बैकहो लोडर और एक्स्कवेटर हाइड्रोलिक्स के लिए 250 बार तक का दबाव उत्पन्न करता है।",
                specs = listOf("Max Pressure: 250 bar", "Displacement: 110 cc/rev", "Relief Setting: 250 bar")
            ),
            JcbPart3dDetail(
                id = "jcb_cyl",
                nameEn = "Backhoe Boom & Dipper Hydraulic Cylinder",
                nameHi = "बैकहो बूम और डिपर हाइड्रोलिक सिलेंडर",
                category = "Hydraulic Cylinders",
                oemNumber = "OEM-556/32800",
                photoRes = R.drawable.img_part_tractor_cyl,
                accentTone = Tva3dAccentTone.STEEL,
                lifespan = "6,000 hrs",
                detailsEn = "Double-acting hardened chrome-plated hydraulic actuator cylinder designed for high lifting forces and shock loads.",
                detailsHi = "डबल-एक्टिंग हार्डन क्रोम-प्लेटेड हाइड्रोलिक एक्ट्यूएटर सिलेंडर जो उच्च लिफ्टिंग बल के लिए डिज़ाइन किया गया है।",
                specs = listOf("Bore Diameter: 110mm", "Rod Diameter: 65mm", "Working Pressure: 230 bar")
            ),
            JcbPart3dDetail(
                id = "jcb_turbo",
                nameEn = "EcoMAX VGT Turbocharger",
                nameHi = "इकोमैक्स VGT टर्बोचार्जर",
                category = "Air Induction",
                oemNumber = "OEM-320/06076",
                photoRes = R.drawable.img_part_turbo,
                accentTone = Tva3dAccentTone.STEEL,
                lifespan = "7,000 hrs",
                detailsEn = "Variable Geometry Turbocharger tuned specifically for EcoMAX tier 4/5 engines to deliver instant low-end torque.",
                detailsHi = "वेरिएबल ज्योमेट्री टर्बोचार्जर जो लो-एंड टॉर्क प्रदान करने के लिए इकोमैक्स इंजनों के लिए तैयार किया गया है।",
                specs = listOf("Max Boost: 1.6 bar", "Wastegate: Electronic actuator", "Cooling: Oil lubricated")
            ),
            JcbPart3dDetail(
                id = "jcb_fuel",
                nameEn = "Fuel Water Separator & Lift Pump",
                nameHi = "फ्यूल वाटर सेपरेटर और लिफ्ट पंप",
                category = "Fuel System",
                oemNumber = "OEM-32/925572",
                photoRes = R.drawable.img_guide_fuel_filter,
                accentTone = Tva3dAccentTone.YELLOW,
                lifespan = "1,000 hrs",
                detailsEn = "Dual-stage filtration unit removing moisture and particulate contaminants before diesel reaches the high-rail pump.",
                detailsHi = "ड्यूअल-स्टेज फिल्ट्रेशन यूनिट जो डीजल के कॉमन-रेल पंप तक पहुंचने से पहले नमी को हटाती है।",
                specs = listOf("Water Separation: 99.4%", "Filtration Rating: 5 micron", "Primer: Hand squeeze bulb")
            ),
            JcbPart3dDetail(
                id = "jcb_hose",
                nameEn = "High-Pressure Hydraulic Hose Assembly",
                nameHi = "हाई-प्रेशर हाइड्रोलिक होज़ असेंबली",
                category = "Hydraulics",
                oemNumber = "OEM-914/86300",
                photoRes = R.drawable.img_guide_hydraulic_hose,
                accentTone = Tva3dAccentTone.GREEN,
                lifespan = "3,000 hrs",
                detailsEn = "Steel-wire braided reinforced hydraulic hose designed to withstand high surge pressures across loader and backhoe circuits.",
                detailsHi = "स्टील-वायर ब्रेडेड प्रबलित हाइड्रोलिक होज़ जो लोडर और बैकहो सर्किट में उच्च दबाव को सहन करती है।",
                specs = listOf("Burst Pressure: 900 bar", "Working Pressure: 300 bar", "Temperature: -40C to +100C")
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
                    text = if (isHindi) "3D जेसीबी पार्ट्स और हाइड्रोलिक कैटलॉग" else "3D JCB Parts & Hydraulics Catalog",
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
                    modifier = Modifier.fillMaxWidth().testTag("jcb_parts_search_input")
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
                                .testTag("jcb_part_item_${part.id}"),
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
                                            color = Color(0xFFB45309)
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
                                            color = Color(0xFFB45309)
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

@Composable
private fun JcbEnginePartsCatalogView(
    onOpenJcbPartsOrder: () -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val isDark = LocalIsDarkTheme.current
    val cardContainer = if (isDark) TvaDarkSurface else Color.White
    val cardBorder = if (isDark) TvaSlate800 else TvaGrayBorder
    val jcbAmber = Color(0xFFF59E0B)

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("ALL") }
    var inspectingPart by remember { mutableStateOf<JcbEnginePartItem?>(null) }
    var recentlyCopiedPartNumber by remember { mutableStateOf<String?>(null) }

    // Auto-clear copied state feedback after 2.5s
    LaunchedEffect(recentlyCopiedPartNumber) {
        if (recentlyCopiedPartNumber != null) {
            delay(2500)
            recentlyCopiedPartNumber = null
        }
    }

    val filteredParts = remember(searchQuery, selectedCategory) {
        JcbEnginePartsCatalog.search(searchQuery, selectedCategory)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("jcb_engine_parts_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Engine Series Info Header Card
        item(key = "engine_parts_info_header") {
            Card(
                colors = CardDefaults.cardColors(containerColor = cardContainer),
                border = BorderStroke(1.dp, cardBorder),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 2.dp else 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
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
                                shape = RoundedCornerShape(8.dp),
                                color = jcbAmber
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PrecisionManufacturing,
                                    contentDescription = null,
                                    tint = Color.Black,
                                    modifier = Modifier
                                        .size(28.dp)
                                        .padding(4.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "JCB EcoMAX Engine Parts",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontSize = 17.5.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "4.4L & 4.8L • Tier 2 / 3 / 4 / Stage V / BS3 / BS4",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                        ) {
                            Text(
                                text = "${filteredParts.size} of ${JcbEnginePartsCatalog.parts.size} Parts",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                ),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Text(
                        text = "Verified ${JcbEnginePartsCatalog.OFFICIAL_COMPANY} part numbers and exact component names for EcoMAX engines. Tap any number to copy instantly.",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 2. Search Field
        item(key = "engine_parts_search_bar") {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("jcb_parts_search_field"),
                placeholder = {
                    Text(
                        "Search Part No (e.g. 320/03382) or Part Name...",
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp)
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search",
                        tint = jcbAmber
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { searchQuery = "" },
                            modifier = Modifier.testTag("jcb_parts_clear_search")
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )
        }

        // 3. Category Filter Chips
        item(key = "engine_parts_category_filters") {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "System Sub-Assembly",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    items(JcbEnginePartsCatalog.categories, key = { it.first }) { (catId, catLabel) ->
                        val count = if (catId == "ALL") {
                            JcbEnginePartsCatalog.parts.size
                        } else {
                            JcbEnginePartsCatalog.parts.count { it.category == catId }
                        }
                        FilterChip(
                            selected = selectedCategory == catId,
                            onClick = { selectedCategory = catId },
                            label = {
                                Text("$catLabel ($count)", style = MaterialTheme.typography.labelMedium)
                            },
                            modifier = Modifier.testTag("jcb_parts_cat_$catId")
                        )
                    }
                }
            }
        }

        // 4. Parts List or Empty State
        if (filteredParts.isEmpty()) {
            item(key = "parts_empty_state") {
                Card(
                    colors = CardDefaults.cardColors(containerColor = cardContainer),
                    border = BorderStroke(1.dp, cardBorder),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = "No JCB Engine Parts Found",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "No parts matched \"$searchQuery\" in the selected category filter.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = {
                                searchQuery = ""
                                selectedCategory = "ALL"
                            },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Reset All Filters")
                        }
                    }
                }
            }
        } else {
            items(filteredParts, key = { it.partNumber }) { part ->
                val isCopied = recentlyCopiedPartNumber == part.partNumber
                JcbEnginePartCard(
                    part = part,
                    isCopied = isCopied,
                    onCopy = {
                        clipboardManager.setText(AnnotatedString(part.partNumber))
                        recentlyCopiedPartNumber = part.partNumber
                        Toast.makeText(context, "Part number ${part.partNumber} copied", Toast.LENGTH_SHORT).show()
                    },
                    onInspect = { inspectingPart = part },
                    onOrder = onOpenJcbPartsOrder
                )
            }
        }
    }

    // Detail Dialog
    inspectingPart?.let { part ->
        JcbPartDetailDialog(
            part = part,
            onDismiss = { inspectingPart = null },
            onCopy = {
                clipboardManager.setText(AnnotatedString(part.partNumber))
                recentlyCopiedPartNumber = part.partNumber
                Toast.makeText(context, "Part number ${part.partNumber} copied", Toast.LENGTH_SHORT).show()
            },
            onOrder = {
                inspectingPart = null
                onOpenJcbPartsOrder()
            }
        )
    }
}

@Composable
private fun JcbEnginePartCard(
    part: JcbEnginePartItem,
    isCopied: Boolean,
    onCopy: () -> Unit,
    onInspect: () -> Unit,
    onOrder: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val cardContainer = if (isDark) TvaDarkSurface else Color.White
    val cardBorder = if (isDark) TvaSlate800 else TvaGrayBorder
    val jcbAmber = Color(0xFFF59E0B)

    Card(
        colors = CardDefaults.cardColors(containerColor = cardContainer),
        border = BorderStroke(1.dp, cardBorder),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 1.5.dp else 2.5.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onInspect() }
            .testTag("jcb_part_card_${part.partNumber.replace('/', '_')}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Row: JCB Private Limited Part Number Badge + 1-Tap Copy Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Monospaced JCB Private Limited Part Number Pill
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isDark) Color(0xFF3B2A08) else Color(0xFFFEF3C7),
                    border = BorderStroke(
                        1.dp,
                        if (isDark) Color(0xFF78350F) else Color(0xFFFDE68A)
                    ),
                    modifier = Modifier.clickable { onCopy() }
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        Text(
                            text = JcbEnginePartsCatalog.OFFICIAL_COMPANY,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (isDark) Color(0xFFFBBF24) else Color(0xFFB45309),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = part.partNumber,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 16.5.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            ),
                            color = if (isDark) Color(0xFFFDE68A) else Color(0xFF92400E)
                        )
                    }
                }

                // 1-Tap Copy Action
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isCopied) {
                        Color(0xFF059669).copy(alpha = 0.18f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    },
                    modifier = Modifier
                        .clickable { onCopy() }
                        .minimumInteractiveComponentSize()
                        .testTag("jcb_part_copy_btn_${part.partNumber.replace('/', '_')}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (isCopied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                            contentDescription = if (isCopied) "Copied" else "Copy Part Number",
                            tint = if (isCopied) Color(0xFF10B981) else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (isCopied) "Copied!" else "Copy",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = if (isCopied) Color(0xFF10B981) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Part Name
            Text(
                text = part.partName,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            // Company Badge + Engine Application Tag
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Official Company Badge
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                ) {
                    Text(
                        text = JcbEnginePartsCatalog.OFFICIAL_COMPANY,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.5.sp
                        ),
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Category Tag
                val categoryLabel = JcbEnginePartsCatalog.categories
                    .firstOrNull { it.first == part.category }?.second ?: part.category
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.40f)
                ) {
                    Text(
                        text = categoryLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.sp
                        ),
                        color = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Description / Note
            if (part.description.isNotEmpty()) {
                Text(
                    text = part.description,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Engine model compatibility
            Text(
                text = "Fits: ${part.engineModel}",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.outline
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // Bottom action row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onInspect,
                    modifier = Modifier.testTag("jcb_part_details_btn_${part.partNumber.replace('/', '_')}")
                ) {
                    Icon(Icons.Rounded.Info, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("View Specs", fontSize = 12.5.sp)
                }
                Spacer(modifier = Modifier.width(4.dp))
                OutlinedButton(
                    onClick = onOrder,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Rounded.ShoppingCart, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Find in Spares", fontSize = 12.5.sp)
                }
            }
        }
    }
}

@Composable
private fun JcbPartDetailDialog(
    part: JcbEnginePartItem,
    onDismiss: () -> Unit,
    onCopy: () -> Unit,
    onOrder: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val jcbAmber = Color(0xFFF59E0B)
    val categoryLabel = JcbEnginePartsCatalog.categories
        .firstOrNull { it.first == part.category }?.second ?: part.category

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = jcbAmber
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PrecisionManufacturing,
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier
                            .size(28.dp)
                            .padding(4.dp)
                    )
                }
                Column {
                    Text(
                        text = "JCB Engine Part Details",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "${JcbEnginePartsCatalog.OFFICIAL_COMPANY} • Specifications & Application",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Large Part Number Callout Box
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isDark) Color(0xFF3B2A08) else Color(0xFFFEF3C7),
                    border = BorderStroke(1.dp, if (isDark) Color(0xFF78350F) else Color(0xFFFDE68A)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "JCB PRIVATE LIMITED • PART NUMBER",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDark) Color(0xFFFBBF24) else Color(0xFFB45309)
                                )
                            )
                            Text(
                                text = part.partNumber,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = if (isDark) Color(0xFFFDE68A) else Color(0xFF92400E)
                                )
                            )
                        }
                        Button(
                            onClick = onCopy,
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("jcb_part_dialog_copy")
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Copy", fontSize = 13.sp)
                        }
                    }
                }

                // Part Name
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "PART NAME / DESCRIPTION",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                    Text(
                        text = part.partName,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                // Specification Note
                if (part.description.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "TECHNICAL SPECIFICATION",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                        Text(
                            text = part.description,
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp)
                        )
                    }
                }

                // Company & Subsystem
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "COMPANY",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                        Text(
                            text = JcbEnginePartsCatalog.OFFICIAL_COMPANY,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                    }

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "SYSTEM CATEGORY",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                        Text(
                            text = categoryLabel,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                    }
                }

                // Applicable Engine Series
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "COMPATIBLE ENGINES",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                    Text(
                        text = part.engineModel,
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onOrder,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("jcb_part_dialog_order")
            ) {
                Icon(Icons.Rounded.ShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Search in Spare Parts")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("jcb_part_dialog_close")
            ) {
                Text("Close")
            }
        }
    )
}
