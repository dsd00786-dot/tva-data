package com.techvehicle.app.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.techvehicle.app.ui.components.liquidGlassSurface
import com.techvehicle.app.ui.theme.LocalTvaColors

data class CachedTechnicalDocument(
    val id: String,
    val title: String,
    val docType: String, // WIRING_DIAGRAM, REPAIR_MANUAL, DTC_PROCEDURE, FUSE_CONNECTOR, AI_DOSSIER
    val brand: String,
    val model: String,
    val year: String,
    val category: String,
    val pageReference: String,
    val fileSizeBytes: String,
    val isDownloadedOffline: Boolean,
    val contentSummary: String,
    val technicalDetails: Map<String, String>
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TechnicalLibraryCacheScreen(
    onBack: () -> Unit,
    onThemeClick: (() -> Unit)? = null,
    onSignOut: (() -> Unit)? = null,
    onSignIn: (() -> Unit)? = null
) {
    val tvaColors = LocalTvaColors.current

    var selectedTab by rememberSaveable { mutableStateOf("ALL") }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedBrand by rememberSaveable { mutableStateOf("ALL") }
    var previewDocument by remember { mutableStateOf<CachedTechnicalDocument?>(null) }

    val documents = remember {
        mutableStateOf(
            listOf(
                CachedTechnicalDocument(
                    id: "doc_001",
                    title: "EcoMAX Stage-V Engine Wiring & ECU Pinout Diagram",
                    docType: "WIRING_DIAGRAM",
                    brand: "JCB",
                    model: "3DX Super",
                    year: "2024",
                    category: "Engine & ECU",
                    pageReference: "Sec. 4, Page 142-145",
                    fileSizeBytes: "4.2 MB",
                    isDownloadedOffline: true,
                    contentSummary: "Comprehensive CAN-Bus harness schematic, ECU pin 32 (CAN-H), pin 34 (CAN-L), and injector harness grounding.",
                    technicalDetails: mapOf(
                        "Protocol" to "SAE J1939 / ISO 11898",
                        "Pin CAN-H" to "Terminal 32 (Yellow/Green 0.75mm²)",
                        "Pin CAN-L" to "Terminal 34 (Yellow/Brown 0.75mm²)",
                        "Terminal Resistance" to "120 Ohms (Main Bus)"
                    )
                ),
                CachedTechnicalDocument(
                    id: "doc_002",
                    title: "Powershift Transmission Overhaul & Hydraulic Circuit Manual",
                    docType: "REPAIR_MANUAL",
                    brand: "JCB",
                    model: "3DX / 4DX",
                    year: "2023",
                    category: "Transmission",
                    pageReference: "Manual Ref: TR-M-88, Pg 88-112",
                    fileSizeBytes: "14.8 MB",
                    isDownloadedOffline: true,
                    contentSummary: "Step-by-step disassembly procedure for torque converter, clutch pack pressure testing, and solenoid valve specs.",
                    technicalDetails: mapOf(
                        "Operating Pressure" to "1.4 - 1.6 MPa (14-16 bar)",
                        "Clutch Clearance" to "0.8 - 1.2 mm",
                        "Recommended Oil" to "ATF Dexron III / JCB Transfluid Plus"
                    )
                ),
                CachedTechnicalDocument(
                    id: "doc_003",
                    title: "DTC P0087 Fuel Rail Pressure Too Low - Diagnostic Dossier",
                    docType: "AI_DOSSIER",
                    brand: "Tata",
                    model: "Signa 4825",
                    year: "2024",
                    category: "Fuel System",
                    pageReference: "AI Dossier #9924-A",
                    fileSizeBytes: "850 KB",
                    isDownloadedOffline: true,
                    contentSummary: "AI-generated diagnostic dossier with live pressure threshold analysis, HPFP suction control valve test, and leak-back evaluation.",
                    technicalDetails: mapOf(
                        "Normal Rail Pressure" to "1200 - 1500 Bar (Full Load)",
                        "Fault Threshold" to "< 250 Bar at Cranking",
                        "Primary Suspect" to "High Pressure Fuel Pump Suction Control Valve (SCV)"
                    )
                ),
                CachedTechnicalDocument(
                    id: "doc_004",
                    title: "Cabin & Engine Fuse Box Layout & Relay Identification",
                    docType: "FUSE_CONNECTOR",
                    brand: "Maruti Suzuki",
                    model: "Swift / Dzire",
                    year: "2023",
                    category: "Electrical & Body",
                    pageReference: "Electrical Guide Pg 24",
                    fileSizeBytes: "1.9 MB",
                    isDownloadedOffline: false,
                    contentSummary: "Complete fuse box rating schedule (F1 to F42), relay pinouts for fuel pump, blower motor, and headlamp control.",
                    technicalDetails: mapOf(
                        "Fuel Pump Fuse" to "15A (Blue) - Slot F18",
                        "ECU Main Relay" to "30A (Green) - Primary Box",
                        "Blower Motor Fuse" to "40A (Orange) - Cabin Box"
                    )
                )
            )
        )
    }

    val categories = listOf("ALL", "WIRING_DIAGRAM", "REPAIR_MANUAL", "DTC_PROCEDURE", "FUSE_CONNECTOR", "AI_DOSSIER")
    val brands = listOf("ALL", "JCB", "Tata", "Maruti Suzuki", "Mahindra", "Hyundai")

    val filteredDocs = remember(documents.value, selectedTab, selectedBrand, searchQuery) {
        documents.value.filter { doc ->
            val matchesTab = selectedTab == "ALL" || doc.docType == selectedTab
            val matchesBrand = selectedBrand == "ALL" || doc.brand.equals(selectedBrand, ignoreCase = true)
            val q = searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                doc.title.contains(q, ignoreCase = true) ||
                doc.brand.contains(q, ignoreCase = true) ||
                doc.model.contains(q, ignoreCase = true) ||
                doc.category.contains(q, ignoreCase = true) ||
                doc.contentSummary.contains(q, ignoreCase = true)
            matchesTab && matchesBrand && matchesQuery
        }
    }

    BackHandler(enabled = true) {
        onBack()
    }

    Scaffold(
        containerColor = tvaColors.canvas,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Technical Library & Offline Dossiers",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = tvaColors.inkPrimary
                        )
                        Text(
                            text = "Wiring Diagrams • Repair Manuals • Fuse Layouts • Cached Locally",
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(tvaColors.canvas),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Search & Brand Filter Bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search manuals, wiring diagrams, DTC dossiers, fuses...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Refresh, contentDescription = "Clear")
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_technical_input")
                )

                // Brand Chips Carousel
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(brands) { brand ->
                        val isSelected = selectedBrand == brand
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) tvaColors.accentBlue else tvaColors.card,
                            border = BorderStroke(1.dp, if (isSelected) tvaColors.accentBlue else tvaColors.border),
                            modifier = Modifier
                                .clickable { selectedBrand = brand }
                                .testTag("brand_chip_${brand.lowercase()}")
                        ) {
                            Text(
                                text = brand,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) tvaColors.onAccentBlue else tvaColors.inkPrimary
                            )
                        }
                    }
                }

                // Doc Type Tabs
                ScrollableTabRow(
                    selectedTabIndex = categories.indexOf(selectedTab).coerceAtLeast(0),
                    edgePadding = 0.dp,
                    containerColor = Color.Transparent,
                    indicator = {},
                    divider = {}
                ) {
                    categories.forEach { cat ->
                        val isSelected = selectedTab == cat
                        Tab(
                            selected = isSelected,
                            onClick = { selectedTab = cat },
                            text = {
                                Text(
                                    text = cat.replace("_", " "),
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) tvaColors.accentBlue else tvaColors.inkPrimary
                                )
                            },
                            modifier = Modifier.testTag("tab_cat_${cat.lowercase()}")
                        )
                    }
                }
            }

            // Documents List
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("technical_docs_lazy_column"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredDocs, key = { it.id }) { doc ->
                    Card(
                        onClick = { previewDocument = doc },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                        border = BorderStroke(1.dp, tvaColors.border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .liquidGlassSurface(shape = RoundedCornerShape(14.dp))
                            .testTag("tech_doc_card_${doc.id}")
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
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = tvaColors.accentBlue.copy(alpha = 0.15f)
                                ) {
                                    Text(
                                        text = doc.brandModelDisplay(),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = tvaColors.accentBlue,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (doc.isDownloadedOffline) tvaColors.emerald.copy(alpha = 0.15f) else tvaColors.accentAmber.copy(alpha = 0.15f)
                                ) {
                                    Text(
                                        text = if (doc.isDownloadedOffline) "Downloaded Offline (${doc.fileSizeBytes})" else "Cloud Cache Available",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (doc.isDownloadedOffline) tvaColors.emerald else tvaColors.accentAmber,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Text(
                                text = doc.title,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = tvaColors.inkPrimary
                            )

                            Text(
                                text = doc.contentSummary,
                                fontSize = 12.sp,
                                color = tvaColors.inkSecondary,
                                maxLines = 2
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Ref: ${doc.pageReference}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = tvaColors.inkSecondary
                                )
                                Button(
                                    onClick = {
                                        val idx = documents.value.indexOfFirst { it.id == doc.id }
                                        if (idx >= 0) {
                                            val updated = documents.value.toMutableList()
                                            updated[idx] = doc.copy(isDownloadedOffline = true)
                                            documents.value = updated
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (doc.isDownloadedOffline) tvaColors.card else tvaColors.emerald
                                    ),
                                    modifier = Modifier.testTag("download_doc_${doc.id}")
                                ) {
                                    Icon(
                                        imageVector = if (doc.isDownloadedOffline) Icons.Default.CheckCircle else Icons.Default.Download,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp),
                                        tint = if (doc.isDownloadedOffline) tvaColors.emerald else Color.White
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = if (doc.isDownloadedOffline) "Offline Ready" else "Download PDF",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (doc.isDownloadedOffline) tvaColors.inkPrimary else Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    previewDocument?.let { doc ->
        AlertDialog(
            onDismissRequest = { previewDocument = null },
            title = {
                Column {
                    Text(text = doc.title, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text(text = "${doc.brand} ${doc.model} (${doc.year}) • ${doc.pageReference}", fontSize = 12.sp, color = tvaColors.inkSecondary)
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = doc.contentSummary,
                        fontSize = 13.sp,
                        color = tvaColors.inkPrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Technical Specifications & Pinouts:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = tvaColors.accentBlue
                    )
                    doc.technicalDetails.forEach { entry ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = entry.key, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = tvaColors.inkSecondary)
                            Text(text = entry.value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = tvaColors.inkPrimary)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { previewDocument = null },
                    modifier = Modifier.testTag("close_doc_preview_btn")
                ) {
                    Text("Close Document")
                }
            }
        )
    }
}

private fun CachedTechnicalDocument.brandModelDisplay(): String {
    return "$brand $model ($year) • $category"
}
