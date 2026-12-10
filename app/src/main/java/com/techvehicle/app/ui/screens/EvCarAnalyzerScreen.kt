package com.techvehicle.app.ui.screens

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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.techvehicle.app.R
import com.techvehicle.app.data.ev.EvConnectorBlock
import com.techvehicle.app.data.ev.EvConnectorZone
import com.techvehicle.app.data.ev.EvFuseBoxLocation
import com.techvehicle.app.data.ev.EvManualDataset
import com.techvehicle.app.data.ev.WindsorEvRepository
import com.techvehicle.app.ui.components.Tva3dAccentTone
import com.techvehicle.app.ui.components.Tva3dRoundedIconContainer
import com.techvehicle.app.ui.components.TvaTopHeader
import com.techvehicle.app.ui.components.ev.EvConnectorCard
import com.techvehicle.app.ui.components.ev.EvConnectorPinoutDialog
import com.techvehicle.app.ui.components.ev.EvFuseSlotCard
import com.techvehicle.app.ui.components.ev.EvWireColorBadge
import com.techvehicle.app.ui.components.liquidGlassSurface
import com.techvehicle.app.data.knowledge.EvModuleDtcCatalog
import com.techvehicle.app.ui.theme.DevanagariFamily

private enum class EvAnalyzerTab(val id: String, val label: String) {
    CONNECTORS("CONNECTORS", "Connectors (324)"),
    DTCS("DTCS", "Electric Car DTCs"),
    FUSES("FUSES", "Fuses & Relays"),
    TRACE("TRACE", "Signal Tracer"),
    SCHEMATICS("SCHEMATICS", "Schematics & Ref"),
    PAGES("PAGES", "Pages (363)");

    companion object {
        fun fromId(raw: String): EvAnalyzerTab =
            entries.firstOrNull { it.id.equals(raw.trim(), ignoreCase = true) } ?: CONNECTORS
    }
}

@Composable
fun EvCarAnalyzerScreen(
    initialTab: String = "CONNECTORS",
    initialQuery: String = "",
    onBack: () -> Unit,
    onThemeClick: () -> Unit = {},
    preloadedDataset: EvManualDataset? = null
) {
    val context = LocalContext.current
    var dataset by remember(preloadedDataset) { mutableStateOf(preloadedDataset) }
    var loadError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(preloadedDataset) {
        if (preloadedDataset == null && dataset == null) {
            runCatching { WindsorEvRepository.loadDataset(context) }
                .onSuccess { dataset = it }
                .onFailure { loadError = it.message ?: "Failed to load EV electrical manual" }
        }
    }

    var activeTabId by rememberSaveable(initialTab) { mutableStateOf(EvAnalyzerTab.fromId(initialTab).id) }
    var searchQuery by rememberSaveable(initialQuery) { mutableStateOf(initialQuery) }
    var selectedZone by rememberSaveable { mutableStateOf(EvConnectorZone.ALL.name) }
    var selectedFuseBox by rememberSaveable { mutableStateOf("ALL") }
    var selectedPdfPage by rememberSaveable { mutableIntStateOf(1) }
    var connectorLimit by rememberSaveable { mutableIntStateOf(40) }
    var activeConnectorDialog by remember { mutableStateOf<EvConnectorBlock?>(null) }

    val activeTab = EvAnalyzerTab.fromId(activeTabId)

    BackHandler(enabled = activeConnectorDialog != null) {
        activeConnectorDialog = null
    }

    fun jumpToTrace(query: String) {
        activeConnectorDialog = null
        searchQuery = query
        activeTabId = EvAnalyzerTab.TRACE.id
    }

    fun jumpToPage(pageNum: Int) {
        activeConnectorDialog = null
        selectedPdfPage = pageNum.coerceIn(1, dataset?.pages?.size ?: 363)
        activeTabId = EvAnalyzerTab.PAGES.id
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TvaTopHeader(
            title = "EV Car Electrical Analyzer",
            locationLabel = "MG Windsor EV • 38/51 kWh • 363 Pages • 324 Connectors",
            onBack = onBack,
            onThemeClick = onThemeClick
        )

        val currentData = dataset
        if (loadError != null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = loadError.orEmpty(),
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(24.dp)
                )
            }
            return
        }

        if (currentData == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    CircularProgressIndicator()
                    Text("Loading EV Car Electrical Database...", style = MaterialTheme.typography.bodyMedium)
                }
            }
            return
        }

        val quickChips = remember {
            listOf("A4" to "BMS A4", "K114D" to "VCU K114D", "K107" to "Drive Motor", "ECAN" to "ECAN", "CAN0" to "CAN0", "HV" to "HV Interlock", "X84" to "OBD X84", "G10" to "Grounds")
        }

        val zoneEnum = remember(selectedZone) {
            EvConnectorZone.entries.firstOrNull { it.name == selectedZone } ?: EvConnectorZone.ALL
        }

        val filteredConnectors = remember(currentData, searchQuery, zoneEnum) {
            val q = searchQuery.trim()
            currentData.connectors.filter { c ->
                val zoneOk = zoneEnum == EvConnectorZone.ALL || c.zone == zoneEnum
                val qOk = q.isBlank() ||
                    c.componentCode.contains(q, true) ||
                    c.componentName.contains(q, true) ||
                    c.connectorPartNo.contains(q, true) ||
                    c.pins.any { p ->
                        p.signal.contains(q, true) ||
                            p.lineNo.equals(q, true) ||
                            p.wireColor.contains(q, true)
                    }
                zoneOk && qOk
            }
        }

        val filteredFuses = remember(currentData, searchQuery, selectedFuseBox) {
            val q = searchQuery.trim()
            currentData.fusesAndRelays.filter { f ->
                val boxOk = selectedFuseBox == "ALL" || f.fuseBox.name == selectedFuseBox
                val qOk = q.isBlank() ||
                    f.reference.contains(q, true) ||
                    f.description.contains(q, true) ||
                    f.ratedCurrent.contains(q, true)
                boxOk && qOk
            }
        }

        val traceResult = remember(currentData, searchQuery, activeTab) {
            if (activeTab == EvAnalyzerTab.TRACE) {
                WindsorEvRepository.traceSignal(currentData, searchQuery.ifBlank { "ECAN" })
            } else null
        }

        var selectedModuleId by rememberSaveable { mutableStateOf("ALL") }
        var selectedLanguage by rememberSaveable { mutableStateOf("hi") }

        val filteredModules = remember(selectedModuleId, searchQuery) {
            val q = searchQuery.trim().lowercase()
            EvModuleDtcCatalog.modules.filter { m ->
                val matchMod = selectedModuleId == "ALL" || m.moduleId == selectedModuleId
                val matchQuery = q.isBlank() ||
                    m.moduleName.lowercase().contains(q) ||
                    m.systemCategory.lowercase().contains(q) ||
                    m.dtcEntries.any { it.code.lowercase().contains(q) || it.instruction.lowercase().contains(q) }
                matchMod && matchQuery
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("ev_analyzer_lazy_column"),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Hero Banner
            item(key = "ev_hero_summary") {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlassSurface(shape = RoundedCornerShape(18.dp), accentGlow = Color(0xFF06B6D4))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Tva3dRoundedIconContainer(
                            drawableRes = R.drawable.ic_3d_ev_car,
                            contentDescription = "EV Car Electrical Analyzer",
                            accentTone = Tva3dAccentTone.BLUE,
                            containerSize = 56.dp,
                            iconSize = 40.dp,
                            cornerRadius = 16.dp
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "MG Windsor EV • HV & LV Electrical Manual",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "${currentData.metadata.pageCount} pages • ${currentData.metadata.connectorBlockCount} connectors • ${currentData.metadata.totalPinsCount} pins • ${currentData.fusesAndRelays.size} fuses/relays",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Search Bar + Quick Engineer Filter Chips
            item(key = "ev_search_bar") {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = {
                            searchQuery = it
                            connectorLimit = 40
                        },
                        modifier = Modifier.fillMaxWidth().testTag("ev_analyzer_search_input"),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        placeholder = { Text("Search pin, wire #1461, ECAN, K114D, F6UA, A4, G101...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        trailingIcon = {
                            if (searchQuery.isNotBlank()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Rounded.Clear, contentDescription = "Clear")
                                }
                            }
                        }
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(quickChips, key = { it.first }) { (q, label) ->
                            FilterChip(
                                selected = searchQuery.equals(q, ignoreCase = true),
                                onClick = {
                                    searchQuery = if (searchQuery.equals(q, true)) "" else q
                                },
                                label = { Text(label, fontSize = 11.5.sp) }
                            )
                        }
                    }
                }
            }

            // 5 Engineering Mode Tabs
            item(key = "ev_mode_tabs") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.testTag("ev_analyzer_tab_bar")
                ) {
                    items(EvAnalyzerTab.entries, key = { it.id }) { tab ->
                        FilterChip(
                            selected = activeTab == tab,
                            onClick = { activeTabId = tab.id },
                            label = { Text(tab.label, fontWeight = FontWeight.Bold) },
                            modifier = Modifier.testTag("ev_tab_${tab.id}")
                        )
                    }
                }
            }

            when (activeTab) {
                EvAnalyzerTab.DTCS -> {
                    item(key = "dtc_language_selector") {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("🌐 Translate DTC Descriptions & Instructions", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(EvModuleDtcCatalog.supportedLanguages, key = { it.code }) { lang ->
                                    FilterChip(
                                        selected = selectedLanguage == lang.code,
                                        onClick = { selectedLanguage = lang.code },
                                        label = { Text("${lang.flag} ${lang.name}", fontSize = 11.sp) }
                                    )
                                }
                            }
                        }
                    }

                    item(key = "dtc_module_filters") {
                        val allModuleIds = listOf("ALL") + EvModuleDtcCatalog.modules.map { it.moduleId }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(allModuleIds, key = { it }) { modId ->
                                FilterChip(
                                    selected = selectedModuleId == modId,
                                    onClick = { selectedModuleId = modId },
                                    label = { Text(modId, fontSize = 11.5.sp, fontWeight = FontWeight.Bold) }
                                )
                            }
                        }
                    }

                    item(key = "dtc_count_header") {
                        val totalCount = filteredModules.sumOf { it.dtcEntries.size }
                        Text(
                            text = "Showing $totalCount DTCs across ${filteredModules.size} EV/Vehicle modules",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    items(filteredModules, key = { it.moduleId }) { mod ->
                        val matchingDtcs = mod.dtcEntries.filter { item ->
                            val q = searchQuery.trim().lowercase()
                            q.isBlank() || item.code.lowercase().contains(q) || item.instruction.lowercase().contains(q) || mod.moduleName.lowercase().contains(q)
                        }
                        if (matchingDtcs.isNotEmpty()) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .liquidGlassSurface(shape = RoundedCornerShape(16.dp))
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.size(38.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(mod.moduleId, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                            }
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(mod.moduleName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                            Text(mod.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Surface(
                                            color = MaterialTheme.colorScheme.secondaryContainer,
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(
                                                text = "${matchingDtcs.size} DTCs",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }

                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        matchingDtcs.forEach { item ->
                                            Surface(
                                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                                                shape = RoundedCornerShape(10.dp),
                                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(10.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                                ) {
                                                    Surface(
                                                        color = if (item.severity == "Critical") Color(0xFFDC2626).copy(alpha = 0.15f) else Color(0xFFEAB308).copy(alpha = 0.15f),
                                                        shape = RoundedCornerShape(6.dp)
                                                    ) {
                                                        Text(
                                                            text = item.code,
                                                            style = MaterialTheme.typography.labelMedium,
                                                            fontWeight = FontWeight.Black,
                                                            color = if (item.severity == "Critical") Color(0xFFDC2626) else Color(0xFFB45309),
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                                        )
                                                    }
                                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                        val translatedInstruction = EvModuleDtcCatalog.translate(item.instruction, selectedLanguage)
                                                        Text(
                                                            text = translatedInstruction,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            fontFamily = if (selectedLanguage == "hi") DevanagariFamily else FontFamily.Default,
                                                            fontWeight = FontWeight.SemiBold
                                                        )
                                                        if (selectedLanguage != "en" && !translatedInstruction.equals(item.instruction, ignoreCase = true)) {
                                                            Text(
                                                                text = item.instruction,
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                                            )
                                                        }
                                                        Text(
                                                            text = "Severity: ${item.severity} • Module: ${mod.moduleId}",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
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

                EvAnalyzerTab.CONNECTORS -> {
                    item(key = "zone_filters") {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(EvConnectorZone.entries, key = { it.name }) { zone ->
                                FilterChip(
                                    selected = zoneEnum == zone,
                                    onClick = {
                                        selectedZone = zone.name
                                        connectorLimit = 40
                                    },
                                    label = { Text(zone.label, fontSize = 11.5.sp) }
                                )
                            }
                        }
                    }

                    item(key = "conn_count_hdr") {
                        Text(
                            text = "Showing ${filteredConnectors.size} connector blocks (tap any connector for cavity diagram & pinout)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    items(filteredConnectors.take(connectorLimit), key = { it.id }) { conn ->
                        EvConnectorCard(
                            connector = conn,
                            onClick = { activeConnectorDialog = conn }
                        )
                    }

                    if (filteredConnectors.size > connectorLimit) {
                        item(key = "load_more_conn") {
                            Button(
                                onClick = { connectorLimit += 40 },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Load More Connectors (${filteredConnectors.size - connectorLimit} remaining)")
                            }
                        }
                    }
                }

                EvAnalyzerTab.FUSES -> {
                    item(key = "fuse_box_filters") {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            item {
                                FilterChip(
                                    selected = selectedFuseBox == "ALL",
                                    onClick = { selectedFuseBox = "ALL" },
                                    label = { Text("All Boxes (${currentData.fusesAndRelays.size})") }
                                )
                            }
                            items(EvFuseBoxLocation.entries, key = { it.name }) { box ->
                                FilterChip(
                                    selected = selectedFuseBox == box.name,
                                    onClick = { selectedFuseBox = box.name },
                                    label = { Text(box.shortLabel) }
                                )
                            }
                        }
                    }

                    items(filteredFuses, key = { it.id }) { fuse ->
                        EvFuseSlotCard(
                            entry = fuse,
                            onTraceCircuit = {
                                val firstKeyword = fuse.description
                                    .replace("Reserve", "")
                                    .split('/', ',', ' ')
                                    .firstOrNull { it.length >= 3 }
                                    ?: fuse.reference
                                jumpToTrace(firstKeyword)
                            }
                        )
                    }
                }

                EvAnalyzerTab.TRACE -> {
                    val result = traceResult
                    if (result != null) {
                        item(key = "trace_summary") {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().testTag("ev_trace_summary_card")
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "Signal & Wire Trace for \"${result.query}\"",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${result.pinHits.size} connector pins • ${result.matchingFuses.size} fuses/relays • ${result.matchingGrounds.size} ground points • ${result.matchingPages.size}+ manual pages",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }

                        if (result.pinHits.isNotEmpty()) {
                            item { Text("Connected Pins & Endpoints (${result.pinHits.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold) }
                            items(result.pinHits.take(60), key = { "th_${it.connector.id}_${it.pin.pin}" }) { hit ->
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { activeConnectorDialog = hit.connector }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Surface(
                                            color = Color(0xFF06B6D4).copy(alpha = 0.16f),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(
                                                text = "${hit.connector.componentCode} #${hit.pin.pin}",
                                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold),
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(hit.pin.signal, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                            Text(
                                                text = "${hit.connector.componentName} • p.${hit.connector.pdfPage}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                                EvWireColorBadge(wireColorCode = hit.pin.wireColor)
                                                Text("Line ${hit.pin.lineNo} (${hit.pin.diameterMm2} mm²)", style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (result.matchingFuses.isNotEmpty()) {
                            item { Text("Matching Fuses & Relays (${result.matchingFuses.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold) }
                            items(result.matchingFuses, key = { "tf_${it.id}" }) { fuse ->
                                EvFuseSlotCard(entry = fuse, onTraceCircuit = { jumpToPage(fuse.pdfPage) })
                            }
                        }

                        if (result.matchingGrounds.isNotEmpty()) {
                            item { Text("Ground Locations (${result.matchingGrounds.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold) }
                            items(result.matchingGrounds, key = { "tg_${it.code}" }) { g ->
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth().clickable { jumpToPage(g.pdfPage) }
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text("${g.code} — ${g.name}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                        Text("${g.position} (PDF p.${g.pdfPage})", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }

                        if (result.matchingPages.isNotEmpty()) {
                            item { Text("Manual Pages Mentioning \"${result.query}\"", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold) }
                            items(result.matchingPages.take(15), key = { "tp_${it.pdfPage}" }) { pg ->
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.30f),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth().clickable { jumpToPage(pg.pdfPage) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Page ${pg.pdfPage} • ${pg.chapterTitle}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                            Text(
                                                text = pg.text.lines().firstOrNull { it.contains(result.query, true) }?.trim().orEmpty(),
                                                style = MaterialTheme.typography.bodySmall,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Open page")
                                    }
                                }
                            }
                        }
                    }
                }

                EvAnalyzerTab.SCHEMATICS -> {
                    item(key = "rpo_card") {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().liquidGlassSurface(shape = RoundedCornerShape(16.dp))
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Battery Pack & RPO Variants (38 kWh vs 51 kWh)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                currentData.rpoVariants.forEach { r ->
                                    Text("• ${r.rpoCode} (${r.project}): ${r.description} [38kWh: ${r.pack38kWh} | 51kWh: ${r.pack51kWh}]", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }

                    item(key = "zoning_card") {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().liquidGlassSurface(shape = RoundedCornerShape(16.dp))
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Vehicle Zoning Strategy (100–999)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                currentData.zoningRules.forEach { z ->
                                    Text("• ${z.numberRange} — ${z.zoneTitle}: ${z.coverage}", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }

                    item(key = "color_legend_card") {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().liquidGlassSurface(shape = RoundedCornerShape(16.dp))
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Conductor Color Abbreviations (Ch I §1.1)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                currentData.wireColors.chunked(2).forEach { row ->
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        row.forEach { c ->
                                            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                EvWireColorBadge(wireColorCode = c.abbreviation)
                                                Text(c.colorName, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    val filteredSections = currentData.sections.filter { s ->
                        val q = searchQuery.trim()
                        q.isBlank() || s.title.contains(q, true) || s.sectionCode.contains(q, true) || s.chapter.contains(q, true)
                    }
                    item(key = "sections_hdr") {
                        Text("Schematics, Routing & Component Index (${filteredSections.size} sections)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    items(filteredSections, key = { it.id }) { sec ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { jumpToPage(sec.pdfPage) }
                                .testTag("ev_section_${sec.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${sec.sectionCode} • ${sec.title}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    Text("${sec.chapter} • Ref ${sec.printedPageRef} (PDF p.${sec.pdfPage})", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                }
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Open page", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                EvAnalyzerTab.PAGES -> {
                    val activePage = currentData.pages.firstOrNull { it.pdfPage == selectedPdfPage } ?: currentData.pages.first()
                    item(key = "page_navigator") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = { if (selectedPdfPage > 1) selectedPdfPage-- },
                                enabled = selectedPdfPage > 1,
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Prev")
                                Spacer(Modifier.width(4.dp))
                                Text("Prev")
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Page ${activePage.pdfPage} / ${currentData.pages.size}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(activePage.chapterTitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                            OutlinedButton(
                                onClick = { if (selectedPdfPage < currentData.pages.size) selectedPdfPage++ },
                                enabled = selectedPdfPage < currentData.pages.size,
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text("Next")
                                Spacer(Modifier.width(4.dp))
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Next")
                            }
                        }
                    }

                    item(key = "chapter_quick_jumps") {
                        val chapterStarts = listOf(
                            1 to "TOC",
                            5 to "Ch I Color/Zone",
                            29 to "Ch II Fuses",
                            35 to "Ch III Power/Gnd",
                            67 to "Ch IV Schematics",
                            139 to "4.17 Charging",
                            143 to "4.19 HV/VCU",
                            159 to "Ch V Parts",
                            172 to "Ch VI Harness",
                            201 to "Ch VII Pinouts"
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(chapterStarts, key = { it.first }) { (pg, lbl) ->
                                FilterChip(
                                    selected = selectedPdfPage == pg,
                                    onClick = { selectedPdfPage = pg },
                                    label = { Text(lbl, fontSize = 11.sp) }
                                )
                            }
                        }
                    }

                    item(key = "page_body") {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().testTag("ev_page_text_card")
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (activePage.printedRef.isNotBlank()) {
                                    Text("Manual Ref: ${activePage.printedRef}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                }
                                HorizontalDivider()
                                Text(
                                    text = activePage.text.ifBlank { "(Divider / diagram-only page in source manual. Check adjacent pages or Connector/Schematic tabs.)" },
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    activeConnectorDialog?.let { conn ->
        EvConnectorPinoutDialog(
            connector = conn,
            onDismiss = { activeConnectorDialog = null },
            onTraceLineOrSignal = { q -> jumpToTrace(q) },
            onOpenManualPage = { pg -> jumpToPage(pg) }
        )
    }
}
