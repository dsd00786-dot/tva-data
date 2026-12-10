package com.techvehicle.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.techvehicle.app.data.catalog.DtcHindiExplainer
import com.techvehicle.app.data.catalog.JcbEnginePartsCatalog
import com.techvehicle.app.data.knowledge.AiDiagnosticUiState
import com.techvehicle.app.data.knowledge.EnrichedDtcEntry
import com.techvehicle.app.data.knowledge.EnrichedSparePart
import com.techvehicle.app.data.knowledge.GlobalSearchFilters
import com.techvehicle.app.data.knowledge.GlobalSearchResultBundle
import com.techvehicle.app.data.knowledge.KnowledgeSnapshot
import com.techvehicle.app.data.knowledge.TechnicalDrawingItem
import com.techvehicle.app.data.knowledge.VehicleCategoryType
import com.techvehicle.app.data.knowledge.VehicleWarningSymbol
import com.techvehicle.app.ui.components.TvaTopHeader
import com.techvehicle.app.ui.components.knowledge.DtcKnowledgeDetailDialog
import com.techvehicle.app.ui.components.knowledge.KnowledgeProvenanceChip
import com.techvehicle.app.ui.components.knowledge.SparePartDetailDialog
import com.techvehicle.app.ui.components.knowledge.TechnicalDrawingDetailDialog
import com.techvehicle.app.ui.components.knowledge.WarningSymbolDetailDialog
import com.techvehicle.app.ui.components.liquidGlassSurface
import com.techvehicle.app.ui.theme.DevanagariFamily

@Composable
fun GlobalKnowledgeSearchScreen(
    snapshot: KnowledgeSnapshot,
    initialQuery: String = "",
    initialCategory: String = "ALL",
    searchResultProvider: (String, GlobalSearchFilters) -> GlobalSearchResultBundle,
    aiUiState: AiDiagnosticUiState,
    onAskAiAssistant: (query: String, category: VehicleCategoryType?, brandName: String, modelName: String, results: GlobalSearchResultBundle) -> Unit,
    onOpenBrandDetail: (String) -> Unit,
    onBack: () -> Unit,
    onThemeClick: () -> Unit = {}
) {
    var query by rememberSaveable { mutableStateOf(initialQuery) }
    var selectedCategoryId by rememberSaveable { mutableStateOf(initialCategory) }
    var selectedBrandId by rememberSaveable { mutableStateOf("") }
    var engineTypeFilter by rememberSaveable { mutableStateOf("") }
    var systemFilter by rememberSaveable { mutableStateOf("") }
    var partCategoryFilter by rememberSaveable { mutableStateOf("") }
    var showAdvancedFilters by rememberSaveable { mutableStateOf(false) }
    var activeResultTab by rememberSaveable { mutableStateOf("ALL") }

    var detailDtc by remember { mutableStateOf<EnrichedDtcEntry?>(null) }
    var detailPart by remember { mutableStateOf<EnrichedSparePart?>(null) }
    var detailSymbol by remember { mutableStateOf<VehicleWarningSymbol?>(null) }
    var detailDrawing by remember { mutableStateOf<TechnicalDrawingItem?>(null) }

    val activeCat = VehicleCategoryType.ordered.firstOrNull { it.id.equals(selectedCategoryId, true) }
    val filters = remember(activeCat, selectedBrandId, engineTypeFilter, systemFilter, partCategoryFilter) {
        GlobalSearchFilters(
            category = activeCat,
            manufacturerId = selectedBrandId,
            engineType = engineTypeFilter,
            systemName = systemFilter,
            partCategory = partCategoryFilter
        )
    }

    val results = remember(snapshot, query, filters) {
        searchResultProvider(query, filters)
    }

    val selectedBrandName = snapshot.brands.firstOrNull { it.id == selectedBrandId }?.name.orEmpty()

    Column(modifier = Modifier.fillMaxSize()) {
        TvaTopHeader(
            title = "Global Search & AI Assistant",
            locationLabel = "DTC • OEM Parts • Symbols • Drawings • Brands",
            onBack = onBack,
            onThemeClick = onThemeClick
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("global_knowledge_search_list"),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(key = "global_search_box") {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth().testTag("global_search_input"),
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    placeholder = { Text("Search P0400, 25/222658, MRV, ABS, Rail Sensor, Tata...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        Row {
                            IconButton(
                                onClick = { showAdvancedFilters = !showAdvancedFilters },
                                modifier = Modifier.testTag("toggle_filters_btn")
                            ) {
                                Icon(Icons.Rounded.FilterList, contentDescription = "Toggle filters")
                            }
                            if (query.isNotBlank()) {
                                IconButton(onClick = { query = "" }) {
                                    Icon(Icons.Rounded.Clear, contentDescription = "Clear search")
                                }
                            }
                        }
                    }
                )
            }

            // Category Filter Chips (1. JCB -> 2. Car -> 3. Truck -> 4. Bike)
            item(key = "category_filter_row") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        FilterChip(
                            selected = activeCat == null,
                            onClick = { selectedCategoryId = "ALL" },
                            label = { Text("All Fleet") }
                        )
                    }
                    items(VehicleCategoryType.ordered, key = { it.id }) { cat ->
                        FilterChip(
                            selected = activeCat == cat,
                            onClick = { selectedCategoryId = if (activeCat == cat) "ALL" else cat.id },
                            label = { Text("${cat.orderIndex}. ${cat.shortName}") }
                        )
                    }
                }
            }

            // Multi-facet Advanced Filters
            item(key = "advanced_filters") {
                AnimatedVisibility(visible = showAdvancedFilters) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().testTag("advanced_filters_panel")
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Multi-Facet Filters", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                item {
                                    FilterChip(
                                        selected = selectedBrandId.isBlank(),
                                        onClick = { selectedBrandId = "" },
                                        label = { Text("Any Brand") }
                                    )
                                }
                                items(snapshot.brands, key = { it.id }) { brand ->
                                    FilterChip(
                                        selected = selectedBrandId == brand.id,
                                        onClick = { selectedBrandId = if (selectedBrandId == brand.id) "" else brand.id },
                                        label = { Text(brand.shortCode) }
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = engineTypeFilter,
                                    onValueChange = { engineTypeFilter = it },
                                    label = { Text("Engine / Fuel") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = systemFilter,
                                    onValueChange = { systemFilter = it },
                                    label = { Text("System (e.g. Hydraulic)") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            OutlinedTextField(
                                value = partCategoryFilter,
                                onValueChange = { partCategoryFilter = it },
                                label = { Text("Part Category (e.g. Hydraulic Valves, Sensors)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // Intelligent AI Diagnostic Assistant Trigger & Priority Card
            item(key = "ai_assistant_card") {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlassSurface(shape = RoundedCornerShape(18.dp), accentGlow = Color(0xFF078BFF))
                        .testTag("ai_diagnostic_assistant_card")
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text("Intelligent AI Diagnostic Assistant", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            }
                            Text("${results.totalMatches} DB hits", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                        Text(
                            "Searches verified app & My Database records first, maps related sensors/parts/drawings, and separates verified OEM facts from AI guidance.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = {
                                val effectiveQuery = query.trim().ifBlank { "JCB Stage V P0400 EGR fault" }
                                onAskAiAssistant(effectiveQuery, activeCat, selectedBrandName, "", results)
                            },
                            modifier = Modifier.fillMaxWidth().testTag("ask_ai_assistant_btn")
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(if (query.isBlank()) "Analyze Example Fault (P0400)" else "Run AI Diagnostic Synthesis")
                        }

                        when (aiUiState) {
                            is AiDiagnosticUiState.Loading -> {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                    Text("Prioritizing verified DB matches & synthesizing...", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            is AiDiagnosticUiState.Success -> {
                                val adv = aiUiState.advisory
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth().testTag("ai_advisory_result")
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        KnowledgeProvenanceChip(
                                            badgeText = adv.provenanceBadge,
                                            isAiUnverified = adv.verifiedDbMatchIds.isEmpty() || adv.isLiveAi
                                        )
                                        Text("${adv.query} • ${adv.vehicleContext}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text(adv.faultDescription, style = MaterialTheme.typography.bodySmall)
                                        Text("Probable Causes:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        adv.probableCauses.take(3).forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
                                        Text("Related Sensors & Components:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        adv.sensorAndComponentMapping.take(3).forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
                                        Text("Step-by-Step Diagnostics & Repair:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        (adv.stepByStepDiagnostics.take(2) + adv.repairAndResetProcedure.take(2)).forEach {
                                            Text("• $it", style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                }
                            }
                            is AiDiagnosticUiState.Error -> {
                                Text(aiUiState.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                            }
                            AiDiagnosticUiState.Idle -> Unit
                        }
                    }
                }
            }

            // Result Type Tabs
            item(key = "result_tabs") {
                val tabs = listOf(
                    "ALL" to "All (${results.totalMatches})",
                    "DTC" to "DTC (${results.dtcs.size})",
                    "PARTS" to "Parts (${results.parts.size})",
                    "SYMBOLS" to "Symbols (${results.symbols.size})",
                    "DRAWINGS" to "Drawings (${results.drawings.size})",
                    "BRANDS" to "Brands (${results.brands.size})"
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(tabs, key = { it.first }) { (id, label) ->
                        FilterChip(
                            selected = activeResultTab == id,
                            onClick = { activeResultTab = id },
                            label = { Text(label) }
                        )
                    }
                }
            }

            if (activeResultTab in listOf("ALL", "BRANDS") && results.brands.isNotEmpty()) {
                item { Text("Matching Manufacturers", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold) }
                items(results.brands.take(6), key = { "rb_${it.id}" }) { b ->
                    OutlinedButton(
                        onClick = { onOpenBrandDetail(b.id) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("${b.name} — ${b.categories.joinToString { it.shortName }}")
                    }
                }
            }

            if (activeResultTab in listOf("ALL", "DTC") && results.dtcs.isNotEmpty()) {
                item { Text("Matching DTC Fault Codes", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold) }
                items(results.dtcs.take(25), key = { "rd_${it.id}" }) { dtc ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().clickable { detailDtc = dtc }
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${dtc.code} • ${dtc.vehicleCategory.shortName}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                                KnowledgeProvenanceChip(badgeText = dtc.provenance.badgeText, isAiUnverified = false)
                            }
                            val hiSummary = remember(dtc.id) {
                                when {
                                    DtcHindiExplainer.hasMeaningfulHindi(dtc.hindiExplanation) -> dtc.hindiExplanation.trim()
                                    dtc.decoderRecord != null -> DtcHindiExplainer.resolveDecoderHindi(dtc.decoderRecord)
                                    else -> DtcHindiExplainer.explainDescriptionHi(
                                        code = dtc.code,
                                        descriptionEn = dtc.description.ifBlank { dtc.title },
                                        systemSubsystem = dtc.systemName,
                                        ecuName = dtc.manufacturerName
                                    )
                                }
                            }
                            Text(
                                text = hiSummary,
                                style = MaterialTheme.typography.titleSmall,
                                fontFamily = DevanagariFamily,
                                fontWeight = FontWeight.Bold
                            )
                            Text(dtc.title, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${dtc.manufacturerName} • ${dtc.systemName}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            if (activeResultTab in listOf("ALL", "PARTS") && results.parts.isNotEmpty()) {
                item { Text("Matching Spare Parts & OEM Numbers", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold) }
                items(results.parts, key = { "rp_${it.id}" }) { part ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().clickable { detailPart = part }
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                val isJcbPart = VehicleCategoryType.JCB in part.vehicleCategories
                                Text(part.partName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    text = if (isJcbPart) "${JcbEnginePartsCatalog.OFFICIAL_COMPANY} • ${part.oemNumber}" else "OEM: ${part.oemNumber} • ${part.brandName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            part.estimatedPriceInr?.let { Text("₹$it", fontWeight = FontWeight.ExtraBold) }
                        }
                    }
                }
            }

            if (activeResultTab in listOf("ALL", "SYMBOLS") && results.symbols.isNotEmpty()) {
                item { Text("Matching Warning Symbols", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold) }
                items(results.symbols.take(15), key = { "rs_${it.id}" }) { sym ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().clickable { detailSymbol = sym }
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(sym.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("${sym.categoryLabel} • ${sym.severity}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            if (activeResultTab in listOf("ALL", "DRAWINGS") && results.drawings.isNotEmpty()) {
                item { Text("Matching Technical Drawings", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold) }
                items(results.drawings, key = { "rdr_${it.id}" }) { drw ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().clickable { detailDrawing = drw }
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(drw.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("${drw.drawingType.label} • ${drw.manufacturerName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }

    detailDtc?.let { dtc ->
        DtcKnowledgeDetailDialog(dtc = dtc, onDismiss = { detailDtc = null }, onSearchRelatedPart = { query = it; detailDtc = null })
    }
    detailPart?.let { part ->
        SparePartDetailDialog(part = part, onDismiss = { detailPart = null }, onOpenDtcCode = { query = it; detailPart = null })
    }
    detailSymbol?.let { sym ->
        WarningSymbolDetailDialog(symbol = sym, onDismiss = { detailSymbol = null }, onOpenDtcCode = { query = it; detailSymbol = null })
    }
    detailDrawing?.let { drw ->
        TechnicalDrawingDetailDialog(drawing = drw, onDismiss = { detailDrawing = null })
    }
}
