package com.techvehicle.app.ui.screens

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.PrecisionManufacturing
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.techvehicle.app.data.catalog.DtcHindiExplainer
import com.techvehicle.app.data.catalog.JcbEnginePartsCatalog
import com.techvehicle.app.data.knowledge.EnrichedDtcEntry
import com.techvehicle.app.data.knowledge.EnrichedSparePart
import com.techvehicle.app.data.knowledge.KnowledgeFolderType
import com.techvehicle.app.data.knowledge.KnowledgeSnapshot
import com.techvehicle.app.data.knowledge.TechnicalDrawingItem
import com.techvehicle.app.data.knowledge.VehicleCategoryType
import com.techvehicle.app.data.knowledge.VehicleWarningSymbol
import com.techvehicle.app.ui.components.Tva3dAccentTone
import com.techvehicle.app.ui.components.Tva3dRoundedIconContainer
import com.techvehicle.app.ui.components.TvaTopHeader
import com.techvehicle.app.ui.components.WarningLightVectorIcon
import com.techvehicle.app.ui.components.knowledge.DtcKnowledgeDetailDialog
import com.techvehicle.app.ui.components.knowledge.KnowledgeProvenanceChip
import com.techvehicle.app.ui.components.knowledge.SparePartDetailDialog
import com.techvehicle.app.ui.components.knowledge.TechnicalDrawingDetailDialog
import com.techvehicle.app.ui.components.knowledge.TechnicalSchematicCanvas
import com.techvehicle.app.ui.components.knowledge.WarningSymbolDetailDialog
import com.techvehicle.app.ui.components.liquidGlassSurface
import com.techvehicle.app.ui.theme.DevanagariFamily

@Composable
fun VehicleKnowledgeScreen(
    snapshot: KnowledgeSnapshot,
    initialCategoryId: String = "JCB",
    initialFolderId: String = "DTC",
    initialBrandId: String = "",
    initialQuery: String = "",
    onBack: () -> Unit,
    onOpenBrands: () -> Unit,
    onOpenGlobalSearch: (String) -> Unit,
    onOpenAdmin: () -> Unit,
    onThemeClick: () -> Unit = {},
    onOpenEvCarAnalyzer: (tab: String, query: String) -> Unit = { _, _ -> },
    onOpenBikeService: () -> Unit = {},
    onOpenJcbService: () -> Unit = {}
) {
    var activeCategoryId by rememberSaveable { mutableStateOf(VehicleCategoryType.fromId(initialCategoryId).id) }
    var activeFolderId by rememberSaveable { mutableStateOf(KnowledgeFolderType.fromId(initialFolderId).id) }
    var selectedBrandId by rememberSaveable { mutableStateOf(initialBrandId) }
    var selectedModelName by rememberSaveable { mutableStateOf("") }
    var folderQuery by rememberSaveable { mutableStateOf(initialQuery) }
    var pageLimit by rememberSaveable { mutableIntStateOf(30) }

    var activeDtcDialog by remember { mutableStateOf<EnrichedDtcEntry?>(null) }
    var activeSymbolDialog by remember { mutableStateOf<VehicleWarningSymbol?>(null) }
    var activeDrawingDialog by remember { mutableStateOf<TechnicalDrawingItem?>(null) }
    var activePartDialog by remember { mutableStateOf<EnrichedSparePart?>(null) }

    val activeCategory = VehicleCategoryType.fromId(activeCategoryId)
    val activeFolder = KnowledgeFolderType.fromId(activeFolderId)

    val brandsForCat = remember(snapshot.brands, activeCategory) {
        snapshot.brands.filter { activeCategory in it.categories }
    }
    val modelsForCat = remember(snapshot.models, activeCategory, selectedBrandId) {
        snapshot.models.filter { m ->
            m.category == activeCategory && (selectedBrandId.isBlank() || m.manufacturerId == selectedBrandId)
        }
    }

    val filteredDtcs = remember(snapshot.dtcs, activeCategory, selectedBrandId, selectedModelName, folderQuery) {
        val q = folderQuery.trim()
        snapshot.dtcs.filter { d ->
            d.vehicleCategory == activeCategory &&
                (selectedBrandId.isBlank() || d.manufacturerId == selectedBrandId) &&
                (selectedModelName.isBlank() || d.compatibleModels.any { it.contains(selectedModelName, true) }) &&
                (q.isBlank() || d.code.contains(q, true) || d.title.contains(q, true) ||
                    d.systemName.contains(q, true) || d.relatedPartsAndSensors.any { it.contains(q, true) })
        }
    }
    val filteredSymbols = remember(snapshot.symbols, activeCategory, selectedBrandId, folderQuery) {
        val q = folderQuery.trim()
        snapshot.symbols.filter { s ->
            activeCategory in s.vehicleCategories &&
                (selectedBrandId.isBlank() || s.manufacturerIds.isEmpty() || selectedBrandId in s.manufacturerIds) &&
                (q.isBlank() || s.title.contains(q, true) || s.categoryLabel.contains(q, true) || s.meaning.contains(q, true))
        }
    }
    val filteredDrawings = remember(snapshot.drawings, activeCategory, selectedBrandId, selectedModelName, folderQuery) {
        val q = folderQuery.trim()
        snapshot.drawings.filter { dr ->
            dr.vehicleCategory == activeCategory &&
                (selectedBrandId.isBlank() || dr.manufacturerId == selectedBrandId) &&
                (selectedModelName.isBlank() || dr.modelNames.any { it.contains(selectedModelName, true) }) &&
                (q.isBlank() || dr.title.contains(q, true) || dr.drawingType.label.contains(q, true) || dr.systemName.contains(q, true))
        }
    }
    val filteredParts = remember(snapshot.parts, activeCategory, selectedBrandId, selectedModelName, folderQuery) {
        val q = folderQuery.trim()
        snapshot.parts.filter { p ->
            activeCategory in p.vehicleCategories &&
                (selectedBrandId.isBlank() || p.brandId == selectedBrandId) &&
                (selectedModelName.isBlank() || p.compatibleModels.any { it.contains(selectedModelName, true) }) &&
                (q.isBlank() || p.partName.contains(q, true) || p.oemNumber.contains(q, true) ||
                    p.partCategory.contains(q, true) || p.relatedDtcCodes.any { it.contains(q, true) })
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TvaTopHeader(
            title = activeCategory.displayName,
            locationLabel = "${activeCategory.subtitleTag} • 4 Knowledge Folders",
            onBack = onBack,
            onThemeClick = onThemeClick
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("vehicle_knowledge_lazy_column"),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Ordered 4 Vehicle Category Selector (1. JCB -> 2. Car -> 3. Truck -> 4. Bike)
            item(key = "vehicle_selector_row") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .testTag("vehicle_knowledge_category_bar"),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    VehicleCategoryType.ordered.forEach { cat ->
                        val isSelected = cat == activeCategory
                        val tone = when (cat) {
                            VehicleCategoryType.JCB -> Tva3dAccentTone.YELLOW
                            VehicleCategoryType.CAR -> Tva3dAccentTone.BLUE
                            VehicleCategoryType.TRUCK -> Tva3dAccentTone.STEEL
                            VehicleCategoryType.BIKE -> Tva3dAccentTone.YELLOW
                        }
                        Surface(
                            color = if (isSelected) Color(cat.accentColorHex).copy(alpha = 0.20f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            border = BorderStroke(if (isSelected) 1.6.dp else 1.dp, if (isSelected) Color(cat.accentColorHex) else MaterialTheme.colorScheme.outlineVariant),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .clickable {
                                    activeCategoryId = cat.id
                                    selectedBrandId = ""
                                    selectedModelName = ""
                                    pageLimit = 30
                                }
                                .testTag("knowledge_cat_tab_${cat.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Tva3dRoundedIconContainer(
                                    drawableRes = cat.iconRes,
                                    contentDescription = cat.displayName,
                                    accentTone = tone,
                                    containerSize = 36.dp,
                                    iconSize = 26.dp,
                                    cornerRadius = 10.dp,
                                    isSelected = isSelected
                                )
                                Column {
                                    Text(
                                        text = "${cat.orderIndex}. ${cat.shortName}",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = cat.subtitleTag,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Quick Hub Actions (Indian Brands, Global Search + AI, My Database Admin)
            item(key = "knowledge_quick_actions") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenBrands,
                        modifier = Modifier.weight(1f).testTag("open_brands_from_knowledge")
                    ) {
                        Icon(Icons.Rounded.DirectionsCar, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Brands", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    OutlinedButton(
                        onClick = { onOpenGlobalSearch(folderQuery) },
                        modifier = Modifier.weight(1f).testTag("open_global_search_from_knowledge")
                    ) {
                        Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("AI Search", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    OutlinedButton(
                        onClick = onOpenAdmin,
                        modifier = Modifier.weight(1f).testTag("open_admin_from_knowledge")
                    ) {
                        Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("My DB", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }

            // 3. Brand & Model Relational Drill-Down Chips
            item(key = "brand_model_drilldown") {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item {
                            FilterChip(
                                selected = selectedBrandId.isBlank(),
                                onClick = {
                                    selectedBrandId = ""
                                    selectedModelName = ""
                                },
                                label = { Text("All ${activeCategory.shortName} Brands (${brandsForCat.size})") }
                            )
                        }
                        items(brandsForCat, key = { it.id }) { brand ->
                            FilterChip(
                                selected = selectedBrandId == brand.id,
                                onClick = {
                                    selectedBrandId = if (selectedBrandId == brand.id) "" else brand.id
                                    selectedModelName = ""
                                },
                                label = { Text(brand.name) }
                            )
                        }
                    }

                    if (modelsForCat.isNotEmpty()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            item {
                                FilterChip(
                                    selected = selectedModelName.isBlank(),
                                    onClick = { selectedModelName = "" },
                                    label = { Text("All Models") }
                                )
                            }
                            items(modelsForCat, key = { it.id }) { model ->
                                FilterChip(
                                    selected = selectedModelName == model.name,
                                    onClick = {
                                        selectedModelName = if (selectedModelName == model.name) "" else model.name
                                    },
                                    label = { Text(model.name) }
                                )
                            }
                        }
                    }
                }
            }

            // 3B. Dedicated EV Car Electrical & Pinout Analyzer Hub (when Car is selected)
            if (activeCategory == VehicleCategoryType.CAR) {
                item(key = "ev_car_analyzer_hub") {
                    val evCyan = Color(0xFF06B6D4)
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .liquidGlassSurface(shape = RoundedCornerShape(18.dp), accentGlow = evCyan)
                            .clickable { onOpenEvCarAnalyzer("CONNECTORS", "") }
                            .testTag("ev_car_knowledge_hub_card")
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
                                Tva3dRoundedIconContainer(
                                    drawableRes = com.techvehicle.app.R.drawable.ic_3d_ev_car,
                                    contentDescription = "EV Car Electrical Analyzer",
                                    accentTone = Tva3dAccentTone.BLUE,
                                    containerSize = 54.dp,
                                    iconSize = 38.dp,
                                    cornerRadius = 15.dp,
                                    isSelected = true
                                )
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "EV Car • Electrical & Pinout Analyzer",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = "MG Windsor EV (38/51 kWh) • 363 Pages • 324 Connectors • 1,804 Pins • Fuses & Schematics",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Button(
                                    onClick = { onOpenEvCarAnalyzer("CONNECTORS", "") },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                    modifier = Modifier.weight(1.2f).testTag("open_ev_car_analyzer_btn")
                                ) {
                                    Text("Open EV Analyzer", fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                OutlinedButton(
                                    onClick = { onOpenEvCarAnalyzer("FUSES", "") },
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                                    modifier = Modifier.weight(1f).testTag("open_ev_car_fuses_btn")
                                ) {
                                    Text("Fuses", fontSize = 11.sp, maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = { onOpenEvCarAnalyzer("TRACE", "ECAN") },
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                                    modifier = Modifier.weight(1f).testTag("open_ev_car_trace_btn")
                                ) {
                                    Text("Signal Trace", fontSize = 11.sp, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }

            if (activeCategory == VehicleCategoryType.BIKE) {
                item(key = "bike_service_hub_card_item") {
                    val bikeCrimson = Color(0xFFEF4444)
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .liquidGlassSurface(shape = RoundedCornerShape(18.dp), accentGlow = bikeCrimson)
                            .clickable { onOpenBikeService() }
                            .testTag("bike_service_knowledge_hub_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Tva3dRoundedIconContainer(
                                drawableRes = com.techvehicle.app.R.drawable.ic_3d_bike_service,
                                contentDescription = "Bike Service Hub",
                                accentTone = Tva3dAccentTone.YELLOW,
                                containerSize = 54.dp,
                                iconSize = 38.dp,
                                cornerRadius = 15.dp,
                                isSelected = true
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Bike Service • BS6 FI, ABS & EV 2W Hub",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = "Periodic checklist, OBD2B FI diagnostics, wiring, OEM parts & mechanic booking",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Button(
                                    onClick = onOpenBikeService,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier.testTag("open_bike_service_hub_btn")
                                ) {
                                    Text("Open Bike Service Hub", fontSize = 11.5.sp)
                                }
                            }
                        }
                    }
                }
            }

            // 4. Four Main Folders Grid (Folder 1 DTC, Folder 2 Symbols, Folder 3 Drawings, Folder 4 Spare Parts)
            item(key = "four_folders_grid") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.testTag("knowledge_folders_grid")) {
                    KnowledgeFolderType.ordered.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            pair.forEach { folder ->
                                val isSelected = folder == activeFolder
                                val count = when (folder) {
                                    KnowledgeFolderType.DTC -> filteredDtcs.size
                                    KnowledgeFolderType.SYMBOLS -> filteredSymbols.size
                                    KnowledgeFolderType.DRAWINGS -> filteredDrawings.size
                                    KnowledgeFolderType.PARTS -> filteredParts.size
                                }
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .liquidGlassSurface(
                                            shape = RoundedCornerShape(16.dp),
                                            accentGlow = if (isSelected) Color(activeCategory.accentColorHex) else null,
                                            borderWidth = if (isSelected) 1.7.dp else 1.dp
                                        )
                                        .clickable {
                                            activeFolderId = folder.id
                                            pageLimit = 30
                                        }
                                        .testTag("folder_card_${folder.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Tva3dRoundedIconContainer(
                                            drawableRes = folder.iconRes,
                                            contentDescription = folder.title,
                                            accentTone = if (isSelected) Tva3dAccentTone.BLUE else Tva3dAccentTone.STEEL,
                                            containerSize = 42.dp,
                                            iconSize = 28.dp,
                                            cornerRadius = 12.dp,
                                            isSelected = isSelected
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "F${folder.folderNumber}: ${folder.shortTitle}",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "$count items",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 5. Folder Search Field
            item(key = "folder_search_bar") {
                OutlinedTextField(
                    value = folderQuery,
                    onValueChange = { folderQuery = it },
                    modifier = Modifier.fillMaxWidth().testTag("folder_search_input"),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    placeholder = { Text("Search inside ${activeFolder.shortTitle}...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (folderQuery.isNotBlank()) {
                            IconButton(onClick = { folderQuery = "" }) {
                                Icon(Icons.Rounded.Clear, contentDescription = "Clear")
                            }
                        }
                    }
                )
            }

            // 6. Active Folder Content Stream
            when (activeFolder) {
                KnowledgeFolderType.DTC -> {
                    val visible = filteredDtcs.take(pageLimit)
                    items(visible, key = { it.id }) { dtc ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .liquidGlassSurface(shape = RoundedCornerShape(16.dp))
                                .clickable { activeDtcDialog = dtc }
                                .testTag("dtc_entry_${dtc.code}")
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${dtc.code} • ${dtc.systemName}",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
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
                                Text(
                                    text = dtc.title,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${dtc.manufacturerName} • ${dtc.compatibleModels.firstOrNull() ?: activeCategory.displayName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    if (filteredDtcs.size > pageLimit) {
                        item {
                            Button(onClick = { pageLimit += 30 }, modifier = Modifier.fillMaxWidth()) {
                                Text("Load More DTCs (${filteredDtcs.size - pageLimit} remaining)")
                            }
                        }
                    }
                }

                KnowledgeFolderType.SYMBOLS -> {
                    items(filteredSymbols, key = { it.id }) { symbol ->
                        val tint = when (symbol.indicatorColorName.uppercase()) {
                            "RED" -> Color(0xFFEF4444)
                            "GREEN" -> Color(0xFF10B981)
                            "BLUE" -> Color(0xFF3B82F6)
                            else -> Color(0xFFF59E0B)
                        }
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .liquidGlassSurface(shape = RoundedCornerShape(16.dp), accentGlow = tint)
                                .clickable { activeSymbolDialog = symbol }
                                .testTag("symbol_entry_${symbol.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(50.dp)
                                        .clip(CircleShape)
                                        .background(tint.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (symbol.customImageUri.isNotBlank()) {
                                        AsyncImage(
                                            model = Uri.parse(symbol.customImageUri),
                                            contentDescription = symbol.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.size(46.dp).clip(CircleShape)
                                        )
                                    } else {
                                        WarningLightVectorIcon(
                                            symbolId = symbol.symbolIconKey,
                                            tintColor = tint,
                                            modifier = Modifier.size(34.dp)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(symbol.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("${symbol.categoryLabel} • ${symbol.severity}", style = MaterialTheme.typography.labelSmall, color = tint, fontWeight = FontWeight.Bold)
                                    Text(symbol.meaning, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }

                KnowledgeFolderType.DRAWINGS -> {
                    items(filteredDrawings, key = { it.id }) { drawing ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .liquidGlassSurface(shape = RoundedCornerShape(16.dp))
                                .clickable { activeDrawingDialog = drawing }
                                .testTag("drawing_entry_${drawing.id}")
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                TechnicalSchematicCanvas(drawing = drawing, height = 148.dp)
                                Text(drawing.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "${drawing.manufacturerName} • ${drawing.drawingType.label} • ${drawing.systemName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                KnowledgeFolderType.PARTS -> {
                    if (activeCategory == VehicleCategoryType.JCB) {
                        item(key = "jcb_engine_parts_callout_banner") {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.2.dp, Color(0xFFF59E0B)),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenJcbService() }
                                    .testTag("knowledge_jcb_engine_parts_callout")
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color(0xFFF59E0B).copy(alpha = 0.15f),
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.PrecisionManufacturing,
                                                contentDescription = null,
                                                tint = Color(0xFFF59E0B),
                                                modifier = Modifier.size(28.dp)
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = "JCB Engine Parts & Numbers",
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(4.dp),
                                                color = Color(0xFFF59E0B)
                                            ) {
                                                Text(
                                                    text = JcbEnginePartsCatalog.OFFICIAL_COMPANY,
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.Black
                                                    ),
                                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = "${JcbEnginePartsCatalog.parts.size} ${JcbEnginePartsCatalog.OFFICIAL_COMPANY} part numbers (320/XXXXX) for EcoMAX 444/448 with 1-tap copy.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = null,
                                        tint = Color(0xFFF59E0B),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                    items(filteredParts, key = { it.id }) { part ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .liquidGlassSurface(shape = RoundedCornerShape(16.dp))
                                .clickable { activePartDialog = part }
                                .testTag("part_entry_${part.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (part.customImageUri.isNotBlank()) {
                                        AsyncImage(
                                            model = Uri.parse(part.customImageUri),
                                            contentDescription = part.partName,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Image(
                                            painter = painterResource(part.imageRes),
                                            contentDescription = part.partName,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier.fillMaxSize().padding(4.dp)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(part.partName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 2)
                                    val isJcbPart = VehicleCategoryType.JCB in part.vehicleCategories
                                    Text(
                                        text = if (isJcbPart) "${JcbEnginePartsCatalog.OFFICIAL_COMPANY} • ${part.oemNumber}" else "OEM: ${part.oemNumber} • ${part.brandName}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        part.estimatedPriceInr?.let { price ->
                                            Text("₹$price", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold)
                                        }
                                        Text(part.partCategory, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    activeDtcDialog?.let { dtc ->
        DtcKnowledgeDetailDialog(
            dtc = dtc,
            onDismiss = { activeDtcDialog = null },
            onSearchRelatedPart = { partQuery ->
                activeDtcDialog = null
                activeFolderId = KnowledgeFolderType.PARTS.id
                folderQuery = partQuery
            }
        )
    }

    activeSymbolDialog?.let { symbol ->
        WarningSymbolDetailDialog(
            symbol = symbol,
            onDismiss = { activeSymbolDialog = null },
            onOpenDtcCode = { code ->
                activeSymbolDialog = null
                activeFolderId = KnowledgeFolderType.DTC.id
                folderQuery = code
            }
        )
    }

    activeDrawingDialog?.let { drawing ->
        TechnicalDrawingDetailDialog(
            drawing = drawing,
            onDismiss = { activeDrawingDialog = null }
        )
    }

    activePartDialog?.let { part ->
        SparePartDetailDialog(
            part = part,
            onDismiss = { activePartDialog = null },
            onOpenDtcCode = { code ->
                activePartDialog = null
                activeFolderId = KnowledgeFolderType.DTC.id
                folderQuery = code
            },
            onUploadPartAsset = {
                activePartDialog = null
                onOpenAdmin()
            }
        )
    }
}
