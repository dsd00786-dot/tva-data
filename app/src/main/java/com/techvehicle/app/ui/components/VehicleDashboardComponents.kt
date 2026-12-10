package com.techvehicle.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.PrecisionManufacturing
import androidx.compose.material.icons.rounded.Schema
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.techvehicle.app.R
import com.techvehicle.app.data.catalog.DtcCatalogData
import com.techvehicle.app.data.catalog.DtcHindiExplainer
import com.techvehicle.app.data.catalog.MarketplaceAndLibraryData
import com.techvehicle.app.data.knowledge.KnowledgeFolderType
import com.techvehicle.app.data.knowledge.KnowledgeSnapshot
import com.techvehicle.app.data.knowledge.VehicleCategoryType
import com.techvehicle.app.data.knowledge.VehicleKnowledgeSeedCatalog
import com.techvehicle.app.data.knowledge.VehicleKnowledgeSeedPartsAndDrawings
import com.techvehicle.app.ui.theme.LocalIsDarkTheme
import com.techvehicle.app.ui.theme.LocalTvaColors
import com.techvehicle.app.ui.theme.TvaBlue600
import com.techvehicle.app.ui.theme.TvaSlate100
import com.techvehicle.app.ui.theme.TvaSlate900

enum class DiagnosticGuideKind(val label: String) {
    DTC_GUIDE("DTC Guide"),
    MANUAL("Tech Manual"),
    WARNING_SYMBOL("Warning Symbol"),
    DRAWING("Drawing / Pinout"),
    SPARE_PART("Spare Part")
}

data class DiagnosticGuideHit(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: VehicleCategoryType,
    val folder: KnowledgeFolderType,
    val kind: DiagnosticGuideKind,
    val targetCodeOrQuery: String
)

/**
 * Searches real bundled & user-curated diagnostic guides (DTCs, Technical Manuals,
 * Dashboard Warning Symbols, Technical Drawings, and Spare Parts) for the Dashboard top search bar.
 */
fun searchDiagnosticGuides(
    query: String,
    categoryFilter: VehicleCategoryType? = null,
    snapshot: KnowledgeSnapshot? = null,
    maxResults: Int = 8
): List<DiagnosticGuideHit> {
    val q = query.trim()
    if (q.isEmpty()) return emptyList()

    val hits = mutableListOf<DiagnosticGuideHit>()
    val seenIds = mutableSetOf<String>()

    fun addHit(hit: DiagnosticGuideHit) {
        if (categoryFilter != null && hit.category != categoryFilter) return
        if (seenIds.add("${hit.kind.name}:${hit.id}")) {
            hits += hit
        }
    }

    val dtcSource = snapshot?.dtcs ?: VehicleKnowledgeSeedCatalog.brandLinkedDtcs
    dtcSource.asSequence()
        .filter {
            it.code.contains(q, true) ||
                it.title.contains(q, true) ||
                it.hindiExplanation.contains(q, true) ||
                it.systemName.contains(q, true) ||
                it.manufacturerName.contains(q, true) ||
                it.compatibleModels.any { m -> m.contains(q, true) }
        }
        .take(4)
        .forEach { dtc ->
            val hi = if (DtcHindiExplainer.hasMeaningfulHindi(dtc.hindiExplanation)) {
                dtc.hindiExplanation.trim()
            } else {
                DtcHindiExplainer.explainDescriptionHi(
                    code = dtc.code,
                    descriptionEn = dtc.description.ifBlank { dtc.title },
                    systemSubsystem = dtc.systemName,
                    ecuName = dtc.manufacturerName
                )
            }
            addHit(
                DiagnosticGuideHit(
                    id = dtc.id,
                    title = "${dtc.code} • ${dtc.title}",
                    subtitle = hi,
                    category = dtc.vehicleCategory,
                    folder = KnowledgeFolderType.DTC,
                    kind = DiagnosticGuideKind.DTC_GUIDE,
                    targetCodeOrQuery = dtc.code
                )
            )
        }

    if (hits.size < maxResults) {
        DtcCatalogData.verifiedDtcRecords.asSequence()
            .filter {
                it.code.contains(q, true) ||
                    it.faultDescription.contains(q, true) ||
                    it.hindiSummary.contains(q, true) ||
                    it.affectedSystem.contains(q, true) ||
                    it.manufacturer.contains(q, true) ||
                    it.compatibleModels.any { m -> m.contains(q, true) }
            }
            .take(3)
            .forEach { rec ->
                val cat = when {
                    rec.domain.equals("JCB", true) -> VehicleCategoryType.JCB
                    rec.domain.equals("COMMERCIAL", true) -> VehicleCategoryType.TRUCK
                    rec.manufacturer.contains("TVS", true) ||
                        rec.manufacturer.contains("Bajaj", true) ||
                        rec.manufacturer.contains("Hero", true) -> VehicleCategoryType.BIKE
                    else -> VehicleCategoryType.CAR
                }
                addHit(
                    DiagnosticGuideHit(
                        id = rec.id,
                        title = "${rec.code} • ${rec.faultDescription}",
                        subtitle = DtcHindiExplainer.resolveRecordHindi(rec),
                        category = cat,
                        folder = KnowledgeFolderType.DTC,
                        kind = DiagnosticGuideKind.DTC_GUIDE,
                        targetCodeOrQuery = rec.code
                    )
                )
            }
    }

    val drawingsSource = snapshot?.drawings ?: VehicleKnowledgeSeedPartsAndDrawings.technicalDrawings
    drawingsSource.asSequence()
        .filter {
            it.title.contains(q, true) ||
                it.systemName.contains(q, true) ||
                it.description.contains(q, true) ||
                it.modelNames.any { m -> m.contains(q, true) }
        }
        .take(3)
        .forEach { drawing ->
            addHit(
                DiagnosticGuideHit(
                    id = drawing.id,
                    title = drawing.title,
                    subtitle = "${drawing.drawingType.label} • ${drawing.manufacturerName}",
                    category = drawing.vehicleCategory,
                    folder = KnowledgeFolderType.DRAWINGS,
                    kind = DiagnosticGuideKind.DRAWING,
                    targetCodeOrQuery = drawing.title
                )
            )
        }

    MarketplaceAndLibraryData.technicalManuals.asSequence()
        .filter {
            it.title.contains(q, true) ||
                it.description.contains(q, true) ||
                it.modelCoverage.contains(q, true) ||
                it.docType.contains(q, true)
        }
        .take(3)
        .forEach { manual ->
            val cat = when {
                manual.category.contains("Heavy", true) || manual.title.contains("JCB", true) -> VehicleCategoryType.JCB
                manual.title.contains("Truck", true) || manual.title.contains("BS6", true) -> VehicleCategoryType.TRUCK
                manual.title.contains("Bike", true) -> VehicleCategoryType.BIKE
                else -> VehicleCategoryType.CAR
            }
            addHit(
                DiagnosticGuideHit(
                    id = manual.id,
                    title = manual.title,
                    subtitle = "${manual.docType} • ${manual.modelCoverage}",
                    category = cat,
                    folder = KnowledgeFolderType.DRAWINGS,
                    kind = DiagnosticGuideKind.MANUAL,
                    targetCodeOrQuery = manual.title
                )
            )
        }

    val symbolSource = snapshot?.symbols ?: VehicleKnowledgeSeedCatalog.buildAllWarningSymbols()
    symbolSource.asSequence()
        .filter {
            it.title.contains(q, true) ||
                it.meaning.contains(q, true) ||
                it.categoryLabel.contains(q, true)
        }
        .take(3)
        .forEach { sym ->
            addHit(
                DiagnosticGuideHit(
                    id = sym.id,
                    title = sym.title,
                    subtitle = "${sym.categoryLabel} • ${sym.severity}",
                    category = sym.vehicleCategories.firstOrNull() ?: VehicleCategoryType.CAR,
                    folder = KnowledgeFolderType.SYMBOLS,
                    kind = DiagnosticGuideKind.WARNING_SYMBOL,
                    targetCodeOrQuery = sym.title
                )
            )
        }

    val partsSource = snapshot?.parts ?: VehicleKnowledgeSeedPartsAndDrawings.spareParts
    partsSource.asSequence()
        .filter {
            it.partName.contains(q, true) ||
                it.oemNumber.contains(q, true) ||
                it.partCategory.contains(q, true) ||
                it.relatedDtcCodes.any { code -> code.contains(q, true) }
        }
        .take(3)
        .forEach { part ->
            addHit(
                DiagnosticGuideHit(
                    id = part.id,
                    title = "${part.partName} (${part.oemNumber})",
                    subtitle = "${part.brandName} • ${part.partCategory}",
                    category = part.vehicleCategories.firstOrNull() ?: VehicleCategoryType.JCB,
                    folder = KnowledgeFolderType.PARTS,
                    kind = DiagnosticGuideKind.SPARE_PART,
                    targetCodeOrQuery = part.oemNumber
                )
            )
        }

    return hits.take(maxResults)
}

/**
 * Top-of-Dashboard Search Bar that quickly finds diagnostic guides (DTCs, manuals,
 * warning symbols, wiring/hydraulic drawings, and spare parts) for any vehicle category.
 */
@Composable
fun DiagnosticGuideSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    selectedScopeCategory: VehicleCategoryType?,
    onSelectScopeCategory: (VehicleCategoryType?) -> Unit,
    onSubmitQuery: (String) -> Unit,
    onOpenGuideHit: (DiagnosticGuideHit) -> Unit,
    modifier: Modifier = Modifier,
    snapshot: KnowledgeSnapshot? = null,
    placeholderText: String = stringResource(R.string.dashboard_guide_search_placeholder)
) {
    val isDark = LocalIsDarkTheme.current
    val primaryBlue = if (isDark) Color(0xFF60A5FA) else TvaBlue600

    val liveHits = remember(query, selectedScopeCategory, snapshot) {
        searchDiagnosticGuides(
            query = query,
            categoryFilter = selectedScopeCategory,
            snapshot = snapshot,
            maxResults = 6
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("dashboard_guide_search_bar"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("dashboard_search_input"),
            placeholder = {
                Text(
                    text = placeholderText,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search diagnostic guides",
                    tint = primaryBlue
                )
            },
            trailingIcon = {
                if (query.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { onQueryChange("") },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("dashboard_search_clear")
                        ) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear search")
                        }
                        IconButton(
                            onClick = { onSubmitQuery(query) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("dashboard_search_submit")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Search diagnostic guides",
                                tint = primaryBlue
                            )
                        }
                    }
                }
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(
                onSearch = { onSubmitQuery(query) }
            ),
            singleLine = true,
            shape = RoundedCornerShape(22.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = if (isDark) TvaSlate900.copy(alpha = 0.78f) else Color.White.copy(alpha = 0.90f),
                unfocusedContainerColor = if (isDark) TvaSlate900.copy(alpha = 0.62f) else TvaSlate100.copy(alpha = 0.78f),
                focusedBorderColor = primaryBlue,
                unfocusedBorderColor = if (isDark) Color.White.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.88f),
                cursorColor = primaryBlue
            )
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            item(key = "scope_all") {
                FilterChip(
                    selected = selectedScopeCategory == null,
                    onClick = { onSelectScopeCategory(null) },
                    label = { Text("All Guides") },
                    modifier = Modifier.testTag("dashboard_guide_filter_ALL")
                )
            }
            items(VehicleCategoryType.ordered, key = { it.id }) { cat ->
                FilterChip(
                    selected = selectedScopeCategory == cat,
                    onClick = { onSelectScopeCategory(if (selectedScopeCategory == cat) null else cat) },
                    label = { Text("${cat.orderIndex}. ${cat.shortName}") },
                    modifier = Modifier.testTag("dashboard_guide_filter_${cat.id}")
                )
            }
        }

        AnimatedVisibility(
            visible = query.isNotBlank(),
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlassSurface(
                        shape = RoundedCornerShape(18.dp),
                        accentGlow = primaryBlue
                    )
                    .testTag("dashboard_guide_results_card")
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
                        Text(
                            text = stringResource(R.string.dashboard_guide_results_title),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            color = primaryBlue.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "${liveHits.size} found",
                                style = MaterialTheme.typography.labelSmall,
                                color = primaryBlue,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }

                    if (liveHits.isEmpty()) {
                        Text(
                            text = stringResource(R.string.dashboard_guide_empty_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        liveHits.forEachIndexed { index, hit ->
                            if (index > 0) {
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .clickable { onOpenGuideHit(hit) }
                                    .padding(vertical = 6.dp)
                                    .testTag("dashboard_guide_hit_${hit.id}"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                val kindIcon = when (hit.kind) {
                                    DiagnosticGuideKind.DTC_GUIDE -> Icons.Rounded.PrecisionManufacturing
                                    DiagnosticGuideKind.MANUAL -> Icons.Rounded.AutoStories
                                    DiagnosticGuideKind.WARNING_SYMBOL -> Icons.Rounded.WarningAmber
                                    DiagnosticGuideKind.DRAWING -> Icons.Rounded.Schema
                                    DiagnosticGuideKind.SPARE_PART -> Icons.Rounded.Build
                                }
                                Surface(
                                    color = Color(hit.category.accentColorHex).copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = kindIcon,
                                            contentDescription = hit.kind.label,
                                            tint = Color(hit.category.accentColorHex),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = hit.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${hit.category.shortName} • ${hit.kind.label} • ${hit.subtitle}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = "Open guide",
                                    tint = primaryBlue,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = { onSubmitQuery(query) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("dashboard_guide_search_all_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Open Full Guide & AI Lookup for \"$query\"", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

/**
 * Modern 3D Icon Grid displaying the four vehicle categories strictly in order:
 * 1. JCB / Backhoe
 * 2. Car
 * 3. Truck
 * 4. Bike
 */
@Composable
fun VehicleCategory3dGrid(
    selectedCategory: VehicleCategoryType? = null,
    snapshot: KnowledgeSnapshot? = null,
    onCategoryClick: (VehicleCategoryType) -> Unit,
    modifier: Modifier = Modifier,
    sectionTitle: String = stringResource(R.string.dashboard_vehicle_categories_title),
    sectionSubtitle: String = stringResource(R.string.dashboard_vehicle_categories_subtitle)
) {
    val tvaColors = LocalTvaColors.current
    val isDark = LocalIsDarkTheme.current
    val orderedCategories = VehicleCategoryType.ordered

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("dashboard_vehicle_categories_section"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = sectionTitle,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontSize = 18.5.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = sectionSubtitle,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 14.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                color = tvaColors.accentAmberSoft,
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = stringResource(R.string.dashboard_vehicle_cat_order_badge),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = tvaColors.warning,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val columns = if (maxWidth >= 600.dp) 4 else 2
            val rows = orderedCategories.chunked(columns)

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dashboard_vehicle_categories_grid")
            ) {
                rows.forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowItems.forEach { category ->
                            val isSelected = selectedCategory == category
                            val accentColor = Color(category.accentColorHex)
                            val accentTone = when (category) {
                                VehicleCategoryType.JCB -> Tva3dAccentTone.YELLOW
                                VehicleCategoryType.CAR -> Tva3dAccentTone.BLUE
                                VehicleCategoryType.TRUCK -> Tva3dAccentTone.STEEL
                                VehicleCategoryType.BIKE -> Tva3dAccentTone.YELLOW
                            }
                            val interactionSource = remember { MutableInteractionSource() }
                            val isPressed by interactionSource.collectIsPressedAsState()
                            val isHovered by interactionSource.collectIsHoveredAsState()

                            val guideCount = remember(snapshot, category) {
                                if (snapshot == null) {
                                    null
                                } else {
                                    snapshot.dtcs.count { it.vehicleCategory == category } +
                                        snapshot.drawings.count { it.vehicleCategory == category } +
                                        snapshot.parts.count { category in it.vehicleCategories }
                                }
                            }

                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isDark) Color(0xFF0B1120) else Color.White
                                ),
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) accentColor.copy(alpha = 0.78f) else if (isDark) Color(0xFF1E293B) else Color(0xFFE6EBF2)
                                ),
                                elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 2.dp else 4.dp),
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clickable(
                                        interactionSource = interactionSource,
                                        indication = androidx.compose.foundation.LocalIndication.current,
                                        onClick = { onCategoryClick(category) }
                                    )
                                    .testTag("dashboard_vehicle_cat_${category.id}")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .drawBehind {
                                            drawCircle(
                                                brush = Brush.radialGradient(
                                                    colors = listOf(
                                                        accentColor.copy(alpha = if (isDark) 0.14f else 0.08f),
                                                        Color.Transparent
                                                    ),
                                                    center = Offset(size.width * 0.5f, size.height * 0.36f),
                                                    radius = size.minDimension * 0.62f
                                                )
                                            )
                                        }
                                        .padding(horizontal = 14.dp, vertical = 16.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Surface(
                                                color = accentColor.copy(alpha = 0.16f),
                                                shape = CircleShape,
                                                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.42f))
                                            ) {
                                                Text(
                                                    text = "0${category.orderIndex}",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 11.sp
                                                    ),
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                )
                                            }
                                            Text(
                                                text = if (guideCount != null) "$guideCount guides" else "4 Folders",
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1
                                            )
                                        }

                                        Tva3dAssetImage(
                                            drawableRes = category.iconRes,
                                            contentDescription = "${category.orderIndex}. ${category.displayName}",
                                            size = 72.dp
                                        )

                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Text(
                                                text = if (category == VehicleCategoryType.JCB) "JCB / Backhoe" else category.shortName,
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 15.5.sp,
                                                    lineHeight = 22.sp
                                                ),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                textAlign = TextAlign.Center,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = category.subtitleTag,
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    fontSize = 13.5.sp,
                                                    fontWeight = FontWeight.Normal
                                                ),
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                textAlign = TextAlign.Center,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        val missing = columns - rowItems.size
                        if (missing > 0) {
                            repeat(missing) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}
