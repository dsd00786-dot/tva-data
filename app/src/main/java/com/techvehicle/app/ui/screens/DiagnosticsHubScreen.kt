package com.techvehicle.app.ui.screens

import android.content.ContextWrapper
import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.techvehicle.app.R
import com.techvehicle.app.data.catalog.DtcCodeType
import com.techvehicle.app.data.catalog.DtcDecoderQueryResult
import com.techvehicle.app.data.catalog.DtcDecoderRepository
import com.techvehicle.app.data.catalog.DtcHindiExplainer
import com.techvehicle.app.data.catalog.DtcTranslationRepository
import com.techvehicle.app.data.catalog.JcbStage5DtcCatalog
import com.techvehicle.app.data.local.BookmarkEntity
import com.techvehicle.app.data.local.RepairOrderEntity
import com.techvehicle.app.data.model.DtcClassification
import com.techvehicle.app.data.model.DtcDecoderRecord
import com.techvehicle.app.data.model.DtcManufacturerCatalog
import com.techvehicle.app.data.model.DtcRecord
import com.techvehicle.app.data.model.DtcTranslationUiState
import com.techvehicle.app.data.model.GeminiWorkshopExplanation
import com.techvehicle.app.ui.components.EmptyStateCard
import com.techvehicle.app.ui.components.LanguageSelectorDialog
import com.techvehicle.app.ui.components.SeverityBadge
import com.techvehicle.app.ui.components.TvaTopHeader
import com.techvehicle.app.ui.components.liquidGlassSurface
import com.techvehicle.app.ui.components.openExternalUrl
import com.techvehicle.app.ui.theme.DevanagariFamily
import com.techvehicle.app.ui.theme.InterFamily
import com.techvehicle.app.ui.theme.LocalIsDarkTheme
import com.techvehicle.app.ui.theme.LocalLanguageController
import com.techvehicle.app.ui.theme.LocalTvaColors
import com.techvehicle.app.ui.theme.SupportedLanguage
import com.techvehicle.app.ui.theme.TvaAmber400
import com.techvehicle.app.ui.theme.TvaAmber900
import com.techvehicle.app.ui.theme.TvaBlue100
import com.techvehicle.app.ui.theme.TvaBlue600
import com.techvehicle.app.ui.theme.TvaDtcCodeStyle
import com.techvehicle.app.ui.theme.TvaEmerald100
import com.techvehicle.app.ui.theme.TvaEmerald500
import com.techvehicle.app.ui.theme.TvaEmerald900
import com.techvehicle.app.ui.theme.TvaSlate200
import com.techvehicle.app.ui.theme.TvaSlate600
import com.techvehicle.app.ui.theme.TvaSlate800
import com.techvehicle.app.ui.theme.TvaSlate900
import com.techvehicle.app.ui.theme.fontFamilyForLanguage
import com.techvehicle.app.ui.theme.isIndicOrComplexScript
import com.techvehicle.app.ui.viewmodel.AiLoadState
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DiagnosticsHubScreen(
    initialDomain: String,
    initialMode: String,
    initialDtcCode: String,
    repairOrders: List<RepairOrderEntity>,
    bookmarks: List<BookmarkEntity>,
    dtcAiState: AiLoadState<GeminiWorkshopExplanation>,
    onExplainDtc: (DtcRecord, String) -> Unit,
    onResetAiState: () -> Unit,
    onSaveRepairOrder: (String, String, String, String, String, String, String, String) -> Unit,
    onResolveOrder: (String) -> Unit,
    onDeleteOrder: (String) -> Unit,
    onToggleBookmark: (String, String, String, String) -> Unit,
    onNavigateParts: (String) -> Unit,
    onRequestMechanic: (String) -> Unit,
    onNavigatePhotoScan: () -> Unit = {},
    dtcTranslationState: DtcTranslationUiState = DtcTranslationUiState.Idle,
    onTranslateDtc: (DtcRecord, String, Boolean) -> Unit = { _, _, _ -> },
    onThemeClick: (() -> Unit)? = null,
    onOpenEvCarAnalyzer: (tab: String, query: String) -> Unit = { _, _ -> }
) {
    val tvaColors = LocalTvaColors.current
    val isDark = LocalIsDarkTheme.current
    val context = LocalContext.current
    val languageController = LocalLanguageController.current
    val decoderRepo = remember(context) { DtcDecoderRepository(context) }
    val coroutineScope = rememberCoroutineScope()

    var activeMode by rememberSaveable(initialMode) { mutableStateOf(initialMode) } // DASHBOARD, DTC, WIZARD, RECORDS
    var selectedDomain by rememberSaveable(initialDomain) { mutableStateOf(initialDomain) } // ALL, JCB, EV, CAR, COMMERCIAL
    var selectedSystem by rememberSaveable { mutableStateOf("ALL") } // ALL, MECHANICAL, ELECTRICAL
    var selectedFamily by rememberSaveable { mutableStateOf("ALL") } // ALL, P, B, C, U
    var selectedClassification by rememberSaveable { mutableStateOf(DtcClassification.ALL) }
    var selectedManufacturer by rememberSaveable { mutableStateOf(DtcManufacturerCatalog.ALL) }
    var selectedEcu by rememberSaveable { mutableStateOf("ALL") } // ALL or JCB Stage V ECU Source Address
    var useLiveApiSync by rememberSaveable { mutableStateOf(false) }
    var showMoreDtcFilters by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable(initialDtcCode) { mutableStateOf(initialDtcCode) }
    var expandedDtcId by rememberSaveable {
        mutableStateOf(
            if (initialDtcCode.isNotBlank()) {
                decoderRepo.searchOffline(initialDtcCode).records.firstOrNull()?.id
            } else null
        )
    }
    var activeDossierRecord by remember { mutableStateOf<DtcDecoderRecord?>(null) }
    var remoteQueryResult by remember { mutableStateOf<DtcDecoderQueryResult?>(null) }
    var isSyncingLiveApi by remember { mutableStateOf(false) }
    var dtcStats by remember { mutableStateOf<com.techvehicle.app.data.model.DtcApiStatsResponse?>(null) }

    var favoritesSearchQuery by rememberSaveable { mutableStateOf("") }
    var showOnlyBookmarkedInDtc by rememberSaveable { mutableStateOf(false) }

    val bookmarkedDtcRecords = remember(bookmarks) {
        val allOffline = decoderRepo.allOfflineDecoderRecords()
        val allOfflineByCode = allOffline.associateBy { it.code.trim().uppercase(Locale.ROOT) }
        val allOfflineById = allOffline.associateBy { it.id.trim() }

        bookmarks.filter { it.itemType == "DTC" || it.itemKey.startsWith("DTC:") }
            .mapNotNull { bm ->
                val raw = bm.itemKey.removePrefix("DTC:").trim()
                allOfflineById[raw] ?: allOfflineByCode[raw.uppercase(Locale.ROOT)]
            }
            .distinctBy { it.code.trim().uppercase(Locale.ROOT) }
    }

    val bookmarkedDtcCodes = remember(bookmarkedDtcRecords) {
        bookmarkedDtcRecords.map { it.code.trim().uppercase(Locale.ROOT) }.toSet()
    }

    var aiLang by rememberSaveable { mutableStateOf("hi") }
    var showDtcLanguageDialog by rememberSaveable { mutableStateOf(false) }
    var viewOriginalEnglish by rememberSaveable { mutableStateOf(false) }

    val activeLanguage = languageController.currentLanguage
    val offlineTranslationHelper = remember(context) { DtcTranslationRepository(context) }

    val recentPrefs = remember(context) {
        context.applicationContext.getSharedPreferences("tva_recent_dtc_searches", android.content.Context.MODE_PRIVATE)
    }
    var recentSearches by remember {
        mutableStateOf(
            recentPrefs.getString("recent_list", "")
                ?.split("|")
                ?.filter { it.isNotBlank() }
                ?: emptyList()
        )
    }

    val offlineQueryResult = remember(
        searchQuery,
        selectedFamily,
        selectedClassification,
        selectedManufacturer,
        selectedDomain,
        selectedSystem,
        selectedEcu
    ) {
        decoderRepo.searchOffline(
            query = searchQuery,
            category = selectedFamily,
            classification = selectedClassification,
            manufacturer = selectedManufacturer,
            domain = selectedDomain,
            systemType = selectedSystem,
            ecu = selectedEcu,
            page = 1,
            pageSize = 1000
        )
    }

    LaunchedEffect(
        useLiveApiSync,
        searchQuery,
        selectedFamily,
        selectedClassification,
        selectedManufacturer
    ) {
        if (useLiveApiSync) {
            isSyncingLiveApi = true
            remoteQueryResult = decoderRepo.searchWithLiveApiFallback(
                query = searchQuery,
                category = selectedFamily,
                classification = selectedClassification,
                manufacturer = selectedManufacturer
            )
            dtcStats = decoderRepo.fetchStatsWithFallback()
            isSyncingLiveApi = false
        } else {
            remoteQueryResult = null
            isSyncingLiveApi = false
        }
    }

    val searchEngineResult = if (useLiveApiSync && remoteQueryResult != null) {
        remoteQueryResult!!
    } else {
        offlineQueryResult
    }
    val validation = searchEngineResult.validation
    val baseDecoderRecords = searchEngineResult.records
    val decoderRecords = remember(baseDecoderRecords, showOnlyBookmarkedInDtc, bookmarkedDtcCodes) {
        if (showOnlyBookmarkedInDtc) {
            baseDecoderRecords.filter { bookmarkedDtcCodes.contains(it.code.trim().uppercase(Locale.ROOT)) }
        } else {
            baseDecoderRecords
        }
    }
    val displayDtcs = remember(decoderRecords) { decoderRecords.map { it.toDtcRecord() } }

    LaunchedEffect(searchQuery, validation.isValid) {
        val cleaned = searchQuery.trim().uppercase(Locale.ROOT)
        if (validation.isValid && cleaned.length >= 4 && !recentSearches.firstOrNull().equals(cleaned, ignoreCase = true)) {
            val updated = (listOf(cleaned) + recentSearches.filterNot { it.equals(cleaned, ignoreCase = true) }).take(6)
            recentSearches = updated
            recentPrefs.edit().putString("recent_list", updated.joinToString("|")).apply()
        }
    }

    LaunchedEffect(expandedDtcId, activeLanguage.code) {
        val rec = displayDtcs.firstOrNull { it.id == expandedDtcId }
        if (rec != null) {
            onTranslateDtc(rec, activeLanguage.code, false)
        }
    }

    val modeItems = listOf(
        "DASHBOARD" to stringResource(R.string.diag_mode_dashboard),
        "DTC" to stringResource(R.string.diag_mode_dtc),
        "FAVORITES" to "★ Favorites (${bookmarkedDtcRecords.size})",
        "WIZARD" to stringResource(R.string.diag_mode_wizard),
        "RECORDS" to stringResource(R.string.diag_mode_records, repairOrders.size)
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            TvaTopHeader(
                title = stringResource(R.string.diag_title),
                subtitle = stringResource(R.string.diag_subtitle),
                onThemeClick = onThemeClick
            )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("diagnostics_lazy_column"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 4-Mode Segmented Switcher
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(modeItems, key = { it.first }) { (modeId, label) ->
                        val selected = activeMode == modeId
                        FilterChip(
                            selected = selected,
                            onClick = { activeMode = modeId },
                            label = { Text(label, fontWeight = FontWeight.Bold) },
                            modifier = Modifier.testTag("diag_mode_$modeId")
                        )
                    }
                }
            }

            when (activeMode) {
                "DASHBOARD" -> {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onNavigatePhotoScan)
                                .testTag("diag_camera_scanner_banner"),
                            colors = CardDefaults.cardColors(containerColor = tvaColors.headerBg),
                            border = BorderStroke(1.dp, tvaColors.accentAmber),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Live Engine Bay Camera Scanner",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = tvaColors.headerContent
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Aim your camera at turbos, belts, injectors, hoses, or hydraulic valves to detect leaks & wear with Gemini AI.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = tvaColors.headerSubtle
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Button(
                                    onClick = onNavigatePhotoScan,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = tvaColors.accentAmber,
                                        contentColor = tvaColors.onAccentAmber
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.testTag("diag_open_camera_button")
                                ) {
                                    Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Scan", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                    item {
                        Text(
                            text = "Select System Architecture Folder",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .liquidGlassSurface(
                                        shape = RoundedCornerShape(16.dp),
                                        accentGlow = tvaColors.warning
                                    )
                                    .clickable {
                                        selectedSystem = "MECHANICAL"
                                        activeMode = "DTC"
                                    }
                                    .testTag("folder_mechanical"),
                                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Icon(Icons.Default.Build, contentDescription = null, tint = tvaColors.warning)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("Mechanical Folder", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "250-Bar Hydraulics, VGT Turbos, CRDi Injectors & EGR",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .liquidGlassSurface(
                                        shape = RoundedCornerShape(16.dp),
                                        accentGlow = tvaColors.infoBlue
                                    )
                                    .clickable {
                                        selectedSystem = "ELECTRICAL"
                                        activeMode = "DTC"
                                    }
                                    .testTag("folder_electrical"),
                                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Icon(Icons.Default.ElectricBolt, contentDescription = null, tint = tvaColors.infoBlue)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("Electrical & HV Folder", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "EV Isolation, 94-Pin ECU, J1939 CAN & Solenoids",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .liquidGlassSurface(
                                    shape = RoundedCornerShape(16.dp),
                                    accentGlow = tvaColors.accentAmber
                                )
                                .clickable {
                                    selectedDomain = "JCB"
                                    selectedSystem = "ALL"
                                    selectedEcu = "ALL"
                                    selectedClassification = DtcClassification.ALL
                                    selectedManufacturer = DtcManufacturerCatalog.ALL
                                    activeMode = "DTC"
                                }
                                .testTag("card_jcb_stage5_pdf_catalog"),
                            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Engineering,
                                    contentDescription = "JCB Stage V PDF Catalog",
                                    tint = tvaColors.accentAmber,
                                    modifier = Modifier.size(30.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${JcbStage5DtcCatalog.CATALOG_TITLE} (${JcbStage5DtcCatalog.records.size} DTCs)",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${JcbStage5DtcCatalog.CATALOG_VERSION} • EcoMAX 444/448, 250-Bar MRV • Engine (0x00), MECU (0x27), DCU (0x3D)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .liquidGlassSurface(
                                    shape = RoundedCornerShape(16.dp),
                                    accentGlow = Color(0xFF06B6D4)
                                )
                                .clickable { onOpenEvCarAnalyzer("CONNECTORS", "") }
                                .testTag("card_car_ev_electrical_analyzer"),
                            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                com.techvehicle.app.ui.components.Tva3dRoundedIconContainer(
                                    drawableRes = R.drawable.ic_3d_ev_car,
                                    contentDescription = "EV Car Electrical Analyzer",
                                    accentTone = com.techvehicle.app.ui.components.Tva3dAccentTone.BLUE,
                                    containerSize = 44.dp,
                                    iconSize = 32.dp,
                                    cornerRadius = 12.dp
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "EV Car Electrical & Pinout Analyzer (324 Connectors)",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "MG Windsor EV • 363 Pages, 1,804 Pins, Front/IP Fuse Boxes, CAN & Wire Tracer",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    val domainCards = listOf(
                        Triple("EV", "Electric Vehicle High-Voltage & BMS", "P0AA6 Isolation, Pre-charge Contactors, 12V DC-DC"),
                        Triple("CAR", "Passenger Car Petrol & CRDi OBD-II", "Misfire P0300, VGT Underboost P0299, Fuel Trim P0171"),
                        Triple("COMMERCIAL", "Heavy Commercial SAE J1939", "SPN/FMI Cross-Reference, BS6 DPF & AdBlue SCR")
                    )
                    items(domainCards, key = { it.first }) { (domId, title, desc) ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .liquidGlassSurface(shape = RoundedCornerShape(16.dp))
                                .clickable {
                                    selectedDomain = domId
                                    selectedSystem = "ALL"
                                    selectedClassification = DtcClassification.ALL
                                    selectedManufacturer = DtcManufacturerCatalog.ALL
                                    if (domId != "JCB") selectedEcu = "ALL"
                                    activeMode = "DTC"
                                },
                            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.FolderOpen,
                                    contentDescription = null,
                                    tint = tvaColors.accentAmber,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(title, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        desc,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                "WIZARD" -> {
                    item {
                        SymptomWizardView(
                            onSaveWorkOrder = onSaveRepairOrder,
                            onRequestMechanic = onRequestMechanic
                        )
                    }
                }

                "RECORDS" -> {
                    item {
                        Text("Saved Field Work Orders & Bookmarks", style = MaterialTheme.typography.titleMedium)
                    }
                    if (repairOrders.isEmpty() && bookmarks.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Default.FolderOpen,
                                title = "No Saved Field Records Yet",
                                tip = "Complete a Symptom Wizard triage or bookmark a DTC / Manual to store records offline."
                            )
                        }
                    }
                    items(repairOrders, key = { "order_${it.id}" }) { order ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .liquidGlassSurface(shape = RoundedCornerShape(16.dp))
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(order.vehicleModel, style = MaterialTheme.typography.titleSmall)
                                    SeverityBadge(order.severity)
                                }
                                Text(
                                    "DTC: ${order.dtcCodes} • ${order.operatingHoursOrKm} • Status: ${order.status}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = tvaColors.infoBlue
                                )
                                Text("Finding: ${order.confirmedFaults}", style = MaterialTheme.typography.bodySmall)
                                Text(
                                    "Action: ${order.repairPlanSummary}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (order.status != "RESOLVED") {
                                        OutlinedButton(onClick = { onResolveOrder(order.id) }) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Mark Resolved")
                                        }
                                    }
                                    IconButton(onClick = { onDeleteOrder(order.id) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete work order")
                                    }
                                }
                            }
                        }
                    }

                    if (bookmarks.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Bookmarked Guides (${bookmarks.size})", style = MaterialTheme.typography.titleSmall)
                        }
                        items(bookmarks, key = { it.itemKey }) { bm ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .liquidGlassSurface(shape = RoundedCornerShape(12.dp))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(bm.title, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            bm.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(
                                        onClick = { onToggleBookmark(bm.itemKey, bm.itemType, bm.title, bm.subtitle) }
                                    ) {
                                        Icon(Icons.Default.Bookmark, contentDescription = "Remove bookmark", tint = tvaColors.accentAmber)
                                    }
                                }
                            }
                        }
                    }
                }

                else -> {
                    // Industrial DTC & Fault Decoder Banner (#0F172A + #FACC15 JCB Safety Yellow)
                    item {
                        Surface(
                            color = TvaSlate900,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, TvaAmber400.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("dtc_industrial_banner")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(
                                            color = TvaAmber400,
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = "TVA FAULT DECODER",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = TvaSlate900,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        val totalStat = dtcStats?.resolvedTotalCodes() ?: 0
                                        Text(
                                            text = if (searchEngineResult.isLiveApiResult) {
                                                if (totalStat > 0) "LIVE API ($totalStat)" else "LIVE API"
                                            } else {
                                                "OFFLINE READY"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (searchEngineResult.isLiveApiResult) TvaAmber400 else TvaEmerald500
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "OBD-II • UDS 3-Byte (029913) • JCB Stage V SPN/FMI",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFCBD5E1)
                                    )
                                }
                                Surface(
                                    color = if (useLiveApiSync) TvaAmber400 else TvaSlate800,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, TvaAmber400.copy(alpha = 0.6f)),
                                    modifier = Modifier
                                        .clickable { useLiveApiSync = !useLiveApiSync }
                                        .testTag("dtc_live_api_toggle")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (isSyncingLiveApi) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(14.dp),
                                                strokeWidth = 2.dp,
                                                color = if (useLiveApiSync) TvaSlate900 else TvaAmber400
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Default.Sync,
                                                contentDescription = "Toggle Live API Sync",
                                                tint = if (useLiveApiSync) TvaSlate900 else TvaAmber400,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (useLiveApiSync) "Live On" else "Sync API",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (useLiveApiSync) TvaSlate900 else Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (selectedDomain == "CAR" || selectedDomain == "EV") {
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .liquidGlassSurface(
                                        shape = RoundedCornerShape(16.dp),
                                        accentGlow = Color(0xFF06B6D4)
                                    )
                                    .clickable { onOpenEvCarAnalyzer("CONNECTORS", "") }
                                    .testTag("banner_car_ev_electrical_analyzer"),
                                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    com.techvehicle.app.ui.components.Tva3dRoundedIconContainer(
                                        drawableRes = R.drawable.ic_3d_ev_car,
                                        contentDescription = "EV Car Electrical Manual",
                                        accentTone = com.techvehicle.app.ui.components.Tva3dAccentTone.BLUE,
                                        containerSize = 48.dp,
                                        iconSize = 34.dp,
                                        cornerRadius = 14.dp
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "EV Car • MG Windsor Electrical Analyzer",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Tap for 324 Connectors, 1,804 Pins, Fuses (UA/D) & Signal Tracer",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = "Open EV Car Analyzer",
                                        tint = Color(0xFF06B6D4)
                                    )
                                }
                            }
                        }
                    }

                    // Prominent Offline & Live DTC Search Input
                    item {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("dtc_search_input"),
                            placeholder = {
                                Text(
                                    text = stringResource(R.string.diag_search_hint),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search DTC",
                                    tint = if (isDark) TvaAmber400 else tvaColors.infoBlue
                                )
                            },
                            trailingIcon = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    if (validation.isValid) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "Valid search query",
                                            tint = tvaColors.success,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    } else if (validation.isPartial) {
                                        Icon(
                                            imageVector = Icons.Default.Info,
                                            contentDescription = "Typing code...",
                                            tint = tvaColors.accentAmber,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    } else if (validation.codeType == DtcCodeType.INVALID_FORMAT) {
                                        Icon(
                                            imageVector = Icons.Default.Warning,
                                            contentDescription = "Invalid code format",
                                            tint = tvaColors.danger,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    if (searchQuery.isNotEmpty()) {
                                        IconButton(onClick = { searchQuery = "" }) {
                                            Icon(Icons.Default.Clear, contentDescription = "Clear search")
                                        }
                                    }
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = if (isDark) TvaSlate900 else Color.White,
                                unfocusedContainerColor = if (isDark) TvaSlate900 else Color.White,
                                focusedBorderColor = if (isDark) TvaAmber400 else tvaColors.infoBlue,
                                unfocusedBorderColor = if (isDark) TvaSlate800 else TvaSlate200
                            ),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp)
                        )
                    }

                    // Compact Validation Feedback Strip (shown only when searching)
                    if (searchQuery.isNotBlank()) {
                        item {
                            Surface(
                                color = when {
                                    validation.isValid -> tvaColors.successSoft
                                    validation.isPartial -> tvaColors.infoBlueSoft
                                    else -> tvaColors.dangerSoft
                                },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(
                                    1.dp,
                                    when {
                                        validation.isValid -> tvaColors.success.copy(alpha = 0.5f)
                                        validation.isPartial -> tvaColors.infoBlue.copy(alpha = 0.45f)
                                        else -> tvaColors.danger.copy(alpha = 0.5f)
                                    }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("dtc_validation_banner")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = when {
                                            validation.isValid -> Icons.Default.CheckCircle
                                            validation.isPartial -> Icons.Default.Info
                                            else -> Icons.Default.Warning
                                        },
                                        contentDescription = null,
                                        tint = when {
                                            validation.isValid -> tvaColors.success
                                            validation.isPartial -> tvaColors.infoBlue
                                            else -> tvaColors.danger
                                        },
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = validation.feedbackMessage,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = when {
                                                validation.isValid -> tvaColors.success
                                                validation.isPartial -> tvaColors.infoBlue
                                                else -> tvaColors.danger
                                            }
                                        )
                                        if (!validation.isValid) {
                                            Text(
                                                text = validation.helperHint,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Clean, Uncluttered Filter Section: 4 Categories + Brand + Expandable Domain/ECU/Type
                    item {
                        val chipColors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = if (isDark) TvaAmber400 else TvaSlate900,
                            selectedLabelColor = if (isDark) TvaSlate900 else TvaAmber400
                        )
                        val activeFilterCount = listOf(
                            selectedFamily != "ALL",
                            selectedManufacturer != DtcManufacturerCatalog.ALL,
                            selectedClassification != DtcClassification.ALL,
                            selectedDomain != "ALL",
                            selectedSystem != "ALL",
                            selectedEcu != "ALL"
                        ).count { it }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            // 1. Primary Category Filter Row — STRICTLY 4 options: ALL, P (Powertrain), C (Chassis), U (Network)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                val families = listOf(
                                    "ALL" to "ALL",
                                    "P" to "P (Powertrain)",
                                    "C" to "C (Chassis)",
                                    "U" to "U (Network)"
                                )
                                items(families, key = { it.first }) { (id, label) ->
                                    FilterChip(
                                        selected = selectedFamily == id,
                                        onClick = { selectedFamily = id },
                                        colors = chipColors,
                                        label = {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                        },
                                        modifier = Modifier.testTag("filter_family_$id")
                                    )
                                }
                            }

                            // 2. Clean Brand Filter Row
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                item {
                                    Text(
                                        text = "Brand:",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(end = 2.dp)
                                    )
                                }
                                items(DtcManufacturerCatalog.manufacturers, key = { it }) { mfg ->
                                    FilterChip(
                                        selected = selectedManufacturer == mfg,
                                        onClick = { selectedManufacturer = mfg },
                                        colors = chipColors,
                                        label = {
                                            Text(
                                                text = if (mfg == DtcManufacturerCatalog.ALL) "All Brands" else mfg,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = if (selectedManufacturer == mfg) FontWeight.Bold else FontWeight.Medium
                                            )
                                        },
                                        modifier = Modifier.testTag("filter_manufacturer_$mfg")
                                    )
                                }
                            }

                            // 3. Domain & ECU Drawer Toggle + Quick Picks
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                item {
                                    val extraCount = listOf(
                                        selectedDomain != "ALL",
                                        selectedSystem != "ALL",
                                        selectedEcu != "ALL",
                                        selectedClassification != DtcClassification.ALL
                                    ).count { it }
                                    FilterChip(
                                        selected = showMoreDtcFilters || extraCount > 0,
                                        onClick = { showMoreDtcFilters = !showMoreDtcFilters },
                                        colors = chipColors,
                                        label = {
                                            val suffix = if (extraCount > 0) " ($extraCount)" else ""
                                            Text(
                                                text = if (showMoreDtcFilters) "Hide Domain & ECU$suffix" else "Domain & ECU$suffix",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        },
                                        modifier = Modifier.testTag("filter_more_toggle")
                                    )
                                }
                                val top3Trends = listOf(
                                    "P0400" to "EGR Flow",
                                    "P0299" to "Turbo",
                                    "JCB-2001" to "Hydraulics"
                                )
                                items(top3Trends, key = { "trend_${it.first}" }) { (code, tag) ->
                                    FilterChip(
                                        selected = searchQuery.equals(code, ignoreCase = true),
                                        onClick = { searchQuery = code },
                                        colors = chipColors,
                                        label = { Text("$code • $tag", style = MaterialTheme.typography.labelSmall) },
                                        modifier = Modifier.testTag("trend_chip_$code")
                                    )
                                }
                                if (recentSearches.isNotEmpty()) {
                                    items(recentSearches, key = { "recent_$it" }) { recentCode ->
                                        FilterChip(
                                            selected = searchQuery.equals(recentCode, ignoreCase = true),
                                            onClick = { searchQuery = recentCode },
                                            colors = chipColors,
                                            label = { Text("↻ $recentCode", style = MaterialTheme.typography.labelSmall) },
                                            modifier = Modifier.testTag("recent_search_chip_$recentCode")
                                        )
                                    }
                                }
                            }

                            // 4. Matching Count Summary Bar & Clear Action
                            Surface(
                                color = if (isDark) TvaSlate900 else Color.White,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, if (isDark) TvaSlate800 else TvaSlate200),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val countNum = searchEngineResult.totalCount
                                    val countText = if (countNum == 1) "1 matching fault code" else "$countNum matching fault codes"
                                    val modeSuffix = if (searchEngineResult.isLiveApiResult) "Live API" else "Offline JSON"
                                    Text(
                                        text = "$countText • $modeSuffix",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isDark) TvaAmber400 else tvaColors.infoBlue,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.testTag("dtc_results_count_badge")
                                    )
                                    if (activeFilterCount > 0 || searchQuery.isNotBlank()) {
                                        Text(
                                            text = "Reset",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isDark) Color(0xFF93C5FD) else tvaColors.infoBlue,
                                            modifier = Modifier
                                                .clickable {
                                                    searchQuery = ""
                                                    selectedFamily = "ALL"
                                                    selectedManufacturer = DtcManufacturerCatalog.ALL
                                                    selectedClassification = DtcClassification.ALL
                                                    selectedDomain = "ALL"
                                                    selectedSystem = "ALL"
                                                    selectedEcu = "ALL"
                                                }
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                                .testTag("dtc_reset_filters_button")
                                        )
                                    }
                                }
                            }

                            // Expandable Clean Panel: Domain, ECU Controller, Code Type (friendly labels), and System
                            if (showMoreDtcFilters) {
                                Surface(
                                    color = if (isDark) TvaSlate900 else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, if (isDark) TvaSlate800 else TvaSlate200),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "Domain",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            val domains = listOf(
                                                "ALL" to "All Domains",
                                                "JCB" to "JCB Stage V & EcoMAX",
                                                "CAR" to "Cars (OBD-II)",
                                                "COMMERCIAL" to "Trucks (J1939)",
                                                "EV" to "EV High-Voltage"
                                            )
                                            items(domains, key = { it.first }) { (id, label) ->
                                                FilterChip(
                                                    selected = selectedDomain == id,
                                                    onClick = {
                                                        selectedDomain = id
                                                        if (id != "JCB" && id != "ALL") {
                                                            selectedEcu = "ALL"
                                                        }
                                                    },
                                                    colors = chipColors,
                                                    label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                                    modifier = Modifier.testTag("filter_domain_$id")
                                                )
                                            }
                                        }

                                        if (selectedDomain == "ALL" || selectedDomain == "JCB") {
                                            Text(
                                                text = "ECU Controller",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                val ecuItems = listOf("ALL" to "All ECUs") +
                                                    JcbStage5DtcCatalog.ecuSourceAddresses.map { it to it }
                                                items(ecuItems, key = { it.first }) { (ecuKey, ecuLabel) ->
                                                    FilterChip(
                                                        selected = selectedEcu == ecuKey,
                                                        onClick = { selectedEcu = ecuKey },
                                                        colors = chipColors,
                                                        label = { Text(ecuLabel, style = MaterialTheme.typography.labelSmall) },
                                                        modifier = Modifier.testTag("filter_ecu_${ecuKey.replace(" ", "_")}")
                                                    )
                                                }
                                            }
                                        }

                                        Text(
                                            text = "Code Type",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            items(DtcClassification.filterOptions, key = { it.first }) { (classId, friendlyLabel) ->
                                                FilterChip(
                                                    selected = selectedClassification == classId,
                                                    onClick = { selectedClassification = classId },
                                                    colors = chipColors,
                                                    label = {
                                                        Text(
                                                            text = friendlyLabel,
                                                            style = MaterialTheme.typography.labelSmall
                                                        )
                                                    },
                                                    modifier = Modifier.testTag("filter_classification_$classId")
                                                )
                                            }
                                        }

                                        Text(
                                            text = "System",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            val systems = listOf(
                                                "ALL" to "All Systems",
                                                "MECHANICAL" to "Mechanical",
                                                "ELECTRICAL" to "Electrical & Sensors"
                                            )
                                            items(systems, key = { it.first }) { (id, label) ->
                                                FilterChip(
                                                    selected = selectedSystem == id,
                                                    onClick = { selectedSystem = id },
                                                    colors = chipColors,
                                                    label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                                    modifier = Modifier.testTag("filter_system_$id")
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Dynamic Retrieval Banner (if retrieved dynamically via SAE Decoder Engine)
                    if (searchEngineResult.isDynamicRetrieval && displayDtcs.isNotEmpty()) {
                        item {
                            Surface(
                                color = tvaColors.infoBlueSoft,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, tvaColors.infoBlue.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("dtc_engine_retrieval_notice")
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = tvaColors.infoBlue,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = searchEngineResult.sourceLabel,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = tvaColors.infoBlue
                                        )
                                        Text(
                                            text = "Diagnostic specifications, multimeter procedures, and safety actions retrieved according to SAE J2012 / ISO standard rules.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (displayDtcs.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Default.Search,
                                title = "No Matching Fault Code Found",
                                tip = if (validation.isValid) {
                                    "No direct record matched your filter (${selectedFamily} / ${DtcClassification.friendlyLabel(selectedClassification)} / ${if (selectedManufacturer == DtcManufacturerCatalog.ALL) "All Brands" else selectedManufacturer}). Try resetting filters."
                                } else {
                                    "Try searching by SPN (27, 3251), FMI (FMI 19), DTC (P046C-24, P0299), or ECU (Engine, DCU, 0x27)."
                                }
                            )
                        }
                    }

                    items(decoderRecords, key = { it.id }) { decoderRec ->
                        val dtc = remember(decoderRec) { decoderRec.toDtcRecord() }
                        val isExpanded = expandedDtcId == dtc.id
                        val bookmarkKey = "DTC:${dtc.id}"
                        val isSaved = bookmarks.any { it.itemKey == bookmarkKey }
                        val cardBg = if (isDark) MaterialTheme.colorScheme.surface else Color.White
                        val cardBorder = if (isDark) MaterialTheme.colorScheme.outline else TvaSlate200

                        val verLabel = DtcClassification.friendlyVerificationLabel(decoderRec.verificationStatus)
                        val verColors = when (decoderRec.verificationStatus.uppercase()) {
                            "OEM_OFFICIAL" -> if (isDark) {
                                Triple(Color(0xFF172554), Color(0xFF93C5FD), verLabel)
                            } else {
                                Triple(TvaBlue100, TvaBlue600, verLabel)
                            }
                            "VERIFIED" -> if (isDark) {
                                Triple(Color(0xFF064E3B), Color(0xFF6EE7B7), verLabel)
                            } else {
                                Triple(TvaEmerald100, TvaEmerald900, verLabel)
                            }
                            else -> if (isDark) {
                                Triple(Color(0xFF451A03), TvaAmber400, verLabel)
                            } else {
                                Triple(tvaColors.accentAmberSoft, TvaAmber900, verLabel)
                            }
                        }

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .liquidGlassSurface(shape = RoundedCornerShape(16.dp))
                                .clickable {
                                    activeDossierRecord = decoderRec
                                    onResetAiState()
                                }
                                .testTag("dtc_card_${dtc.code}"),
                            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    FlowRow(
                                        modifier = Modifier.weight(1f),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Surface(
                                            color = if (dtc.domain == "JCB") TvaAmber400 else TvaSlate900,
                                            shape = RoundedCornerShape(8.dp),
                                            border = if (isDark && dtc.domain != "JCB") BorderStroke(1.dp, TvaAmber400.copy(alpha = 0.5f)) else null
                                        ) {
                                            Text(
                                                text = dtc.code,
                                                style = TvaDtcCodeStyle.copy(fontSize = if (isExpanded) 20.sp else 15.sp),
                                                color = if (dtc.domain == "JCB") TvaSlate900 else TvaAmber400,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                        SeverityBadge(dtc.severity)
                                        if (decoderRec.spn != null) {
                                            Surface(
                                                color = if (isDark) TvaAmber400.copy(alpha = 0.16f) else tvaColors.accentAmberSoft,
                                                shape = RoundedCornerShape(6.dp),
                                                border = BorderStroke(0.8.dp, TvaAmber400.copy(alpha = 0.8f)),
                                                modifier = Modifier.testTag("dtc_spn_badge_${dtc.code}")
                                            ) {
                                                Text(
                                                    text = buildString {
                                                        append("SPN ${decoderRec.spn}")
                                                        if (decoderRec.fmi != null) {
                                                            append(" • FMI ${decoderRec.fmi}")
                                                        }
                                                    },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isDark) TvaAmber400 else TvaAmber900,
                                                    maxLines = 1,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        if (decoderRec.ecuName.isNotBlank()) {
                                            Surface(
                                                color = if (isDark) Color(0xFF1E3A8A).copy(alpha = 0.55f) else TvaBlue100,
                                                shape = RoundedCornerShape(6.dp),
                                                modifier = Modifier.testTag("dtc_ecu_badge_${dtc.code}")
                                            ) {
                                                Text(
                                                    text = "ECU: ${decoderRec.ecuName}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = if (isDark) Color(0xFF93C5FD) else TvaBlue600,
                                                    maxLines = 1,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        Surface(
                                            color = verColors.first,
                                            shape = RoundedCornerShape(6.dp),
                                            modifier = Modifier.testTag("dtc_verification_${dtc.code}")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Verified,
                                                    contentDescription = null,
                                                    tint = verColors.second,
                                                    modifier = Modifier.size(11.dp)
                                                )
                                                Spacer(modifier = Modifier.width(3.dp))
                                                Text(
                                                    text = verColors.third,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = verColors.second,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = {
                                                onToggleBookmark(bookmarkKey, "DTC", "${dtc.code} — ${dtc.domain}", dtc.faultDescription)
                                            }
                                        ) {
                                            Icon(
                                                imageVector = if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                                contentDescription = "Bookmark fault guide"
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                expandedDtcId = if (isExpanded) null else dtc.id
                                                onResetAiState()
                                            },
                                            modifier = Modifier.testTag("dtc_expand_toggle_${dtc.code}")
                                        ) {
                                            Icon(
                                                imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                                contentDescription = if (isExpanded) "Collapse quick preview" else "Expand quick preview"
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                val previewBundle = remember(dtc.code, activeLanguage.code, dtcTranslationState, viewOriginalEnglish) {
                                    when {
                                        viewOriginalEnglish || activeLanguage == SupportedLanguage.ENGLISH -> null
                                        dtcTranslationState is DtcTranslationUiState.Success &&
                                            dtcTranslationState.bundle.dtcCode == dtc.code &&
                                            dtcTranslationState.bundle.languageCode == activeLanguage.code -> dtcTranslationState.bundle
                                        dtcTranslationState is DtcTranslationUiState.Error &&
                                            dtcTranslationState.fallbackBundle?.dtcCode == dtc.code &&
                                            dtcTranslationState.fallbackBundle.languageCode == activeLanguage.code -> dtcTranslationState.fallbackBundle
                                        else -> offlineTranslationHelper.getCachedTranslation(dtc.code, activeLanguage.code)
                                            ?: offlineTranslationHelper.curatedTranslation(dtc, activeLanguage)
                                    }
                                }
                                val previewHeadline = previewBundle?.translatedDescription?.takeIf { it.isNotBlank() }
                                    ?: if (!viewOriginalEnglish && activeLanguage == SupportedLanguage.HINDI) {
                                        DtcHindiExplainer.resolveDecoderHindi(decoderRec)
                                    } else {
                                        decoderRec.standardTitle
                                    }
                                val previewFont = if (!viewOriginalEnglish && activeLanguage != SupportedLanguage.ENGLISH) {
                                    fontFamilyForLanguage(activeLanguage)
                                } else {
                                    InterFamily
                                }
                                Text(
                                    text = previewHeadline,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontFamily = previewFont,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${decoderRec.systemSubsystem} • ${decoderRec.manufacturer}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isDark) MaterialTheme.colorScheme.onSurfaceVariant else TvaSlate600
                                )
                                if (!viewOriginalEnglish && activeLanguage != SupportedLanguage.ENGLISH) {
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = "EN: ${decoderRec.standardTitle}",
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else if (decoderRec.descriptionEn.isNotBlank() &&
                                    !decoderRec.descriptionEn.equals(decoderRec.standardTitle, ignoreCase = true)
                                ) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = decoderRec.descriptionEn,
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = DtcClassification.friendlyLabel(decoderRec.classification),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Medium,
                                        color = if (isDark) Color(0xFF93C5FD) else tvaColors.infoBlue
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "Full Dossier",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isDark) TvaAmber400 else tvaColors.infoBlue
                                        )
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                            contentDescription = "Open Full Dossier",
                                            tint = if (isDark) TvaAmber400 else tvaColors.infoBlue,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }

                                if (isExpanded) {
                                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                                    // Inline DTC Language Selector Bar + View Original English Toggle
                                    val effectiveLanguage = if (viewOriginalEnglish) SupportedLanguage.ENGLISH else activeLanguage
                                    val resolvedBundle = when {
                                        viewOriginalEnglish || effectiveLanguage == SupportedLanguage.ENGLISH ->
                                            DtcTranslationRepository.englishBundle(dtc)
                                        dtcTranslationState is DtcTranslationUiState.Success &&
                                            dtcTranslationState.bundle.dtcCode == dtc.code &&
                                            dtcTranslationState.bundle.languageCode == effectiveLanguage.code ->
                                            dtcTranslationState.bundle
                                        dtcTranslationState is DtcTranslationUiState.Error &&
                                            dtcTranslationState.fallbackBundle?.dtcCode == dtc.code ->
                                            dtcTranslationState.fallbackBundle
                                        else ->
                                            offlineTranslationHelper.getCachedTranslation(dtc.code, effectiveLanguage.code)
                                                ?: offlineTranslationHelper.curatedTranslation(dtc, effectiveLanguage)
                                                ?: DtcTranslationRepository.englishBundle(dtc)
                                    }

                                    val scriptFont = fontFamilyForLanguage(effectiveLanguage)
                                    val complexScript = isIndicOrComplexScript(effectiveLanguage)
                                    val bodyLineHeight = if (effectiveLanguage == SupportedLanguage.URDU) 28.sp else if (complexScript) 24.sp else 22.sp
                                    val rtlLayoutDir = if (effectiveLanguage.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 10.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            OutlinedButton(
                                                onClick = { showDtcLanguageDialog = true },
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("dtc_language_selector_${dtc.code}")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Translate,
                                                    contentDescription = stringResource(R.string.dtc_language_chip),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "${stringResource(R.string.dtc_language_chip)}: ${activeLanguage.nativeName}",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    maxLines = 1
                                                )
                                            }

                                            FilterChip(
                                                selected = viewOriginalEnglish,
                                                onClick = { viewOriginalEnglish = !viewOriginalEnglish },
                                                leadingIcon = {
                                                    Icon(Icons.Default.Language, contentDescription = null, modifier = Modifier.size(16.dp))
                                                },
                                                label = {
                                                    Text(
                                                        text = stringResource(R.string.view_original_english),
                                                        style = MaterialTheme.typography.labelMedium,
                                                        maxLines = 1
                                                    )
                                                },
                                                modifier = Modifier.testTag("dtc_view_original_english_${dtc.code}")
                                            )
                                        }
                                    }

                                    // Translation Loading / Error State
                                    if (!viewOriginalEnglish && dtcTranslationState is DtcTranslationUiState.Loading &&
                                        dtcTranslationState.dtcCode == dtc.code
                                    ) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Surface(
                                            color = tvaColors.infoBlueSoft,
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("dtc_translation_loading")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                                Text(
                                                    text = stringResource(R.string.translating_loading),
                                                    style = MaterialTheme.typography.bodySmall
                                                )
                                            }
                                        }
                                    } else if (!viewOriginalEnglish && dtcTranslationState is DtcTranslationUiState.Error &&
                                        dtcTranslationState.dtcCode == dtc.code
                                    ) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Surface(
                                            color = tvaColors.warningSoft,
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("dtc_translation_error")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Icon(
                                                        Icons.Default.Warning,
                                                        contentDescription = null,
                                                        tint = tvaColors.warning,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = stringResource(R.string.translation_error_msg),
                                                        style = MaterialTheme.typography.bodySmall
                                                    )
                                                }
                                                TextButton(
                                                    onClick = { onTranslateDtc(dtc, activeLanguage.code, true) }
                                                ) {
                                                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(stringResource(R.string.retry_translation))
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    // 8-Section DTC Details Block (1. Code, 2. Original English, 3. Translated Desc, 4. Causes, 5. Symptoms, 6. Procedure, 7. Repairs, 8. Safety)
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        // 1 & 2: DTC Code + Original English Description (always LTR in Inter/Roboto)
                                        Surface(
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("dtc_original_english_box_${dtc.code}")
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(12.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    text = "${stringResource(R.string.dtc_section_code)}: ${dtc.code}",
                                                    style = TvaDtcCodeStyle,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Text(
                                                    text = stringResource(R.string.dtc_section_original_english),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Text(
                                                    text = dtc.faultDescription,
                                                    fontFamily = InterFamily,
                                                    fontSize = 15.sp,
                                                    lineHeight = 22.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }

                                        // Sections 3-8 rendered in active script font and RTL if Arabic/Urdu (or English when View Original English is active)
                                        val baseSectionConfig = LocalConfiguration.current
                                        val baseSectionContext = LocalContext.current
                                        val englishConfig = remember(baseSectionConfig) {
                                            Configuration(baseSectionConfig).apply {
                                                setLocale(Locale.ENGLISH)
                                                setLayoutDirection(Locale.ENGLISH)
                                            }
                                        }
                                        val englishContext = remember(baseSectionContext, englishConfig) {
                                            val cfgCtx = baseSectionContext.createConfigurationContext(englishConfig)
                                            object : ContextWrapper(baseSectionContext) {
                                                override fun getResources() = cfgCtx.resources
                                            }
                                        }
                                        val activeSectionConfig = if (viewOriginalEnglish) englishConfig else baseSectionConfig
                                        val activeSectionContext = if (viewOriginalEnglish) englishContext else baseSectionContext

                                        CompositionLocalProvider(
                                            LocalLayoutDirection provides rtlLayoutDir,
                                            LocalConfiguration provides activeSectionConfig,
                                            LocalContext provides activeSectionContext
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("dtc_translated_sections_${dtc.code}"),
                                                verticalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                // 3. Translated Description
                                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    Text(
                                                        text = stringResource(R.string.dtc_section_translated_desc),
                                                        style = MaterialTheme.typography.titleLarge.copy(
                                                            fontFamily = scriptFont
                                                        ),
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                    Text(
                                                        text = resolvedBundle.translatedDescription,
                                                        fontFamily = scriptFont,
                                                        fontSize = 16.sp,
                                                        lineHeight = bodyLineHeight,
                                                        fontWeight = FontWeight.Medium,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                }

                                                // 4. Possible Causes
                                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    Text(
                                                        text = stringResource(R.string.dtc_section_causes),
                                                        style = MaterialTheme.typography.titleLarge.copy(
                                                            fontFamily = scriptFont
                                                        )
                                                    )
                                                    resolvedBundle.possibleCauses.forEach { cause ->
                                                        Text(
                                                            text = "• $cause",
                                                            fontFamily = scriptFont,
                                                            fontSize = 16.sp,
                                                            lineHeight = bodyLineHeight,
                                                            color = MaterialTheme.colorScheme.onSurface
                                                        )
                                                    }
                                                }

                                                // 5. Symptoms
                                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    Text(
                                                        text = stringResource(R.string.dtc_section_symptoms),
                                                        style = MaterialTheme.typography.titleLarge.copy(
                                                            fontFamily = scriptFont
                                                        )
                                                    )
                                                    resolvedBundle.symptoms.forEach { sym ->
                                                        Text(
                                                            text = "• $sym",
                                                            fontFamily = scriptFont,
                                                            fontSize = 16.sp,
                                                            lineHeight = bodyLineHeight,
                                                            color = MaterialTheme.colorScheme.onSurface
                                                        )
                                                    }
                                                }

                                                // 6. Diagnostic Procedure
                                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    Text(
                                                        text = stringResource(R.string.dtc_section_procedure),
                                                        style = MaterialTheme.typography.titleLarge.copy(
                                                            fontFamily = scriptFont
                                                        )
                                                    )
                                                    resolvedBundle.diagnosticProcedure.forEach { stepText ->
                                                        Surface(
                                                            color = MaterialTheme.colorScheme.surfaceVariant,
                                                            shape = RoundedCornerShape(10.dp),
                                                            modifier = Modifier.fillMaxWidth()
                                                        ) {
                                                            Text(
                                                                text = stepText,
                                                                fontFamily = scriptFont,
                                                                fontSize = 16.sp,
                                                                lineHeight = bodyLineHeight,
                                                                color = MaterialTheme.colorScheme.onSurface,
                                                                modifier = Modifier.padding(10.dp)
                                                            )
                                                        }
                                                    }
                                                }

                                                // 7. Repair Solutions
                                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    Text(
                                                        text = stringResource(R.string.dtc_section_repairs),
                                                        style = MaterialTheme.typography.titleLarge.copy(
                                                            fontFamily = scriptFont
                                                        )
                                                    )
                                                    resolvedBundle.repairSolutions.forEachIndexed { i, act ->
                                                        Text(
                                                            text = "${i + 1}. $act",
                                                            fontFamily = scriptFont,
                                                            fontSize = 16.sp,
                                                            lineHeight = bodyLineHeight,
                                                            color = MaterialTheme.colorScheme.onSurface
                                                        )
                                                    }
                                                }

                                                // 8. Safety Precautions
                                                Surface(
                                                    color = tvaColors.dangerSoft,
                                                    shape = RoundedCornerShape(12.dp),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Column(
                                                        modifier = Modifier.padding(12.dp),
                                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                                    ) {
                                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                            Icon(Icons.Default.Warning, contentDescription = null, tint = tvaColors.danger)
                                                            Spacer(modifier = Modifier.width(6.dp))
                                                            Text(
                                                                text = stringResource(R.string.dtc_section_safety),
                                                                style = MaterialTheme.typography.titleMedium.copy(
                                                                    fontFamily = scriptFont
                                                                ),
                                                                color = tvaColors.danger
                                                            )
                                                        }
                                                        resolvedBundle.safetyPrecautions.forEach { warn ->
                                                            Text(
                                                                text = "• $warn",
                                                                fontFamily = scriptFont,
                                                                fontSize = 16.sp,
                                                                lineHeight = bodyLineHeight,
                                                                color = MaterialTheme.colorScheme.onSurface
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    // Gemini AI Workshop Briefing Box
                                    Surface(
                                        color = tvaColors.infoBlueSoft,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(
                                                        Icons.Default.AutoAwesome,
                                                        contentDescription = null,
                                                        tint = tvaColors.infoBlue,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        "Workshop AI Briefing",
                                                        style = MaterialTheme.typography.titleSmall,
                                                        color = tvaColors.infoBlue
                                                    )
                                                }
                                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    OutlinedButton(
                                                        onClick = {
                                                            aiLang = if (aiLang == "en") "hi" else "en"
                                                            onExplainDtc(dtc, aiLang)
                                                        },
                                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                                    ) {
                                                        Icon(Icons.Default.Translate, contentDescription = null, modifier = Modifier.size(14.dp))
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text(if (aiLang == "en") "हिंदी" else "English", style = MaterialTheme.typography.labelSmall)
                                                    }
                                                    Button(
                                                        onClick = { onExplainDtc(dtc, aiLang) },
                                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                        modifier = Modifier.testTag("dtc_ai_explain_${dtc.code}")
                                                    ) {
                                                        Text(stringResource(R.string.dtc_explain_button), style = MaterialTheme.typography.labelSmall)
                                                    }
                                                }
                                            }

                                            when (dtcAiState) {
                                                is AiLoadState.Idle -> {
                                                    Text(
                                                        text = stringResource(R.string.ai_prototype_notice),
                                                        style = MaterialTheme.typography.bodySmall
                                                    )
                                                }
                                                is AiLoadState.Loading -> {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                                        Spacer(modifier = Modifier.width(8.dp))
                                                        Text("Synthesizing workshop briefing...", style = MaterialTheme.typography.bodySmall)
                                                    }
                                                }
                                                is AiLoadState.Success -> {
                                                    val exp = dtcAiState.data
                                                    Text(exp.simpleExplanation, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                                    Text(exp.whatHappened, style = MaterialTheme.typography.bodySmall)
                                                    exp.actionSteps.forEach { s ->
                                                        Text("• $s", style = MaterialTheme.typography.bodySmall)
                                                    }
                                                    Text(
                                                        exp.tvaMasterTip,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = tvaColors.infoBlue
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = { onNavigateParts(dtc.recommendedOemPart.take(12)) },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Default.ShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(stringResource(R.string.dtc_oem_part_btn))
                                        }
                                        OutlinedButton(
                                            onClick = { onRequestMechanic("${dtc.code}: ${dtc.faultDescription}") },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Default.Engineering, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(stringResource(R.string.dtc_dispatch_btn))
                                        }
                                        if (dtc.youtubeId != null) {
                                            Button(
                                                onClick = {
                                                    openExternalUrl(context, "https://www.youtube.com/watch?v=${dtc.youtubeId}")
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = tvaColors.danger)
                                            ) {
                                                Icon(Icons.Default.PlayArrow, contentDescription = "Watch repair video", modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        }

        val currentDossier = activeDossierRecord
        if (currentDossier != null) {
            val dossierBookmarkKey = "DTC:${currentDossier.id}"
            DtcFullDossierScreen(
                record = currentDossier,
                isBookmarked = bookmarks.any { it.itemKey == dossierBookmarkKey },
                onToggleBookmark = {
                    onToggleBookmark(
                        dossierBookmarkKey,
                        "DTC",
                        "${currentDossier.code} — ${currentDossier.manufacturer}",
                        currentDossier.standardTitle
                    )
                },
                onClose = { activeDossierRecord = null },
                onSelectRelatedCode = { relCode ->
                    val localMatch = decoderRepo.searchOffline(query = relCode).records.firstOrNull()
                    if (localMatch != null) {
                        activeDossierRecord = localMatch
                    } else if (useLiveApiSync) {
                        coroutineScope.launch {
                            decoderRepo.getCodeDetailWithFallback(relCode)?.let { fetched ->
                                activeDossierRecord = fetched
                            }
                        }
                    }
                },
                onFetchRemoteHindi = { rec -> decoderRepo.fetchHindiTranslation(rec) },
                onNavigateParts = { q ->
                    activeDossierRecord = null
                    onNavigateParts(q)
                },
                onRequestMechanic = { issue ->
                    activeDossierRecord = null
                    onRequestMechanic(issue)
                }
            )
        }
    }

    if (showDtcLanguageDialog) {
        val activeRec = displayDtcs.firstOrNull { it.id == expandedDtcId }
        LanguageSelectorDialog(
            selectedLanguage = if (viewOriginalEnglish) SupportedLanguage.ENGLISH else activeLanguage,
            onSelectLanguage = { pickedLang ->
                viewOriginalEnglish = false
                languageController.onLanguageChange(pickedLang)
                if (activeRec != null) {
                    onTranslateDtc(activeRec, pickedLang.code, false)
                }
            },
            onDismiss = { showDtcLanguageDialog = false },
            onViewOriginalEnglish = { viewOriginalEnglish = true },
            isTranslating = dtcTranslationState is DtcTranslationUiState.Loading,
            translationError = (dtcTranslationState as? DtcTranslationUiState.Error)?.message,
            onRetryTranslation = {
                if (activeRec != null) {
                    onTranslateDtc(activeRec, activeLanguage.code, true)
                }
            }
        )
    }
}
