package com.techvehicle.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.techvehicle.app.R
import com.techvehicle.app.data.knowledge.KnowledgeFolderType
import com.techvehicle.app.data.knowledge.KnowledgeSnapshot
import com.techvehicle.app.data.knowledge.VehicleCategoryType
import com.techvehicle.app.data.knowledge.VehicleKnowledgeSeedCatalog
import com.techvehicle.app.data.knowledge.VehicleKnowledgeSeedPartsAndDrawings
import com.techvehicle.app.ui.components.DiagnosticGuideHit
import com.techvehicle.app.ui.components.DiagnosticGuideKind
import com.techvehicle.app.ui.components.DiagnosticGuideSearchBar
import com.techvehicle.app.ui.components.Tva3dAccentTone
import com.techvehicle.app.ui.components.Tva3dRoundedIconContainer
import com.techvehicle.app.ui.components.TvaTopHeader
import com.techvehicle.app.ui.components.VehicleCategory3dGrid
import com.techvehicle.app.ui.components.liquidGlassSurface

/**
 * Dedicated Vehicle Categories & Diagnostic Guides Dashboard screen component.
 * Features:
 * 1. Top Diagnostic Guide Search Bar with live matching guides & vehicle scope filters.
 * 2. Modern 3D Icon Grid displaying the 4 vehicle categories in strict order:
 *    1. JCB / Backhoe -> 2. Car -> 3. Truck -> 4. Bike.
 * 3. Instant 4-Folder Diagnostic Quick Access & Top Guides for the selected vehicle.
 */
@Composable
fun VehicleCategoryDashboardScreen(
    widthSizeClass: WindowWidthSizeClass = WindowWidthSizeClass.Compact,
    selectedLocation: String = "India Service Hub",
    snapshot: KnowledgeSnapshot? = null,
    onBack: (() -> Unit)? = null,
    onOpenLocationPicker: () -> Unit = {},
    onOpenSosDialog: () -> Unit = {},
    onThemeClick: (() -> Unit)? = null,
    onNavigateVehicleKnowledge: (categoryId: String, folderId: String, query: String) -> Unit,
    onNavigateGlobalSearch: (query: String, categoryId: String) -> Unit,
    onNavigateManuals: () -> Unit = {},
    onNavigateWarningLights: () -> Unit = {},
    onNavigatePhotoScan: () -> Unit = {},
    onOpenEvCarAnalyzer: (tab: String, query: String) -> Unit = { _, _ -> }
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var searchScopeCategoryId by rememberSaveable { mutableStateOf("ALL") }
    var activeCategoryId by rememberSaveable { mutableStateOf(VehicleCategoryType.JCB.id) }

    val searchScopeCategory = remember(searchScopeCategoryId) {
        VehicleCategoryType.ordered.firstOrNull { it.id == searchScopeCategoryId }
    }
    val activeCategory = remember(activeCategoryId) {
        VehicleCategoryType.fromId(activeCategoryId)
    }

    val featuredDtcs = remember(snapshot, activeCategory) {
        (snapshot?.dtcs ?: VehicleKnowledgeSeedCatalog.brandLinkedDtcs)
            .filter { it.vehicleCategory == activeCategory }
            .take(3)
    }

    val featuredDrawings = remember(snapshot, activeCategory) {
        (snapshot?.drawings ?: VehicleKnowledgeSeedPartsAndDrawings.technicalDrawings)
            .filter { it.vehicleCategory == activeCategory }
            .take(2)
    }

    fun handleGuideHit(hit: DiagnosticGuideHit) {
        when (hit.kind) {
            DiagnosticGuideKind.MANUAL -> onNavigateManuals()
            DiagnosticGuideKind.WARNING_SYMBOL -> {
                onNavigateVehicleKnowledge(hit.category.id, KnowledgeFolderType.SYMBOLS.id, hit.targetCodeOrQuery)
            }
            DiagnosticGuideKind.DRAWING -> {
                onNavigateVehicleKnowledge(hit.category.id, KnowledgeFolderType.DRAWINGS.id, hit.targetCodeOrQuery)
            }
            DiagnosticGuideKind.SPARE_PART -> {
                onNavigateVehicleKnowledge(hit.category.id, KnowledgeFolderType.PARTS.id, hit.targetCodeOrQuery)
            }
            DiagnosticGuideKind.DTC_GUIDE -> {
                onNavigateVehicleKnowledge(hit.category.id, KnowledgeFolderType.DTC.id, hit.targetCodeOrQuery)
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TvaTopHeader(
            title = stringResource(R.string.vehicle_dashboard_title),
            locationLabel = selectedLocation,
            showLocationBar = true,
            onBack = onBack,
            onLocationClick = onOpenLocationPicker,
            onSosClick = onOpenSosDialog,
            onThemeClick = onThemeClick
        )

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            val contentMaxWidth = if (widthSizeClass == WindowWidthSizeClass.Compact) 600.dp else 920.dp
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = contentMaxWidth)
                    .testTag("vehicle_dashboard_lazy_column"),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Top Diagnostic Guide Search Bar
                item(key = "top_guide_search_bar") {
                    DiagnosticGuideSearchBar(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        selectedScopeCategory = searchScopeCategory,
                        onSelectScopeCategory = { cat ->
                            searchScopeCategoryId = cat?.id ?: "ALL"
                            if (cat != null) activeCategoryId = cat.id
                        },
                        onSubmitQuery = { submitted ->
                            val clean = submitted.trim()
                            if (clean.isNotEmpty()) {
                                onNavigateGlobalSearch(clean, searchScopeCategory?.id ?: "ALL")
                            }
                        },
                        onOpenGuideHit = ::handleGuideHit,
                        snapshot = snapshot
                    )
                }

                // 2. Modern 3D Vehicle Category Grid (Strict order: 1. JCB/Backhoe, 2. Car, 3. Truck, 4. Bike)
                item(key = "vehicle_categories_3d_grid") {
                    VehicleCategory3dGrid(
                        selectedCategory = activeCategory,
                        snapshot = snapshot,
                        onCategoryClick = { clickedCategory ->
                            activeCategoryId = clickedCategory.id
                            onNavigateVehicleKnowledge(clickedCategory.id, KnowledgeFolderType.DTC.id, "")
                        }
                    )
                }

                // 3. Active Vehicle 4-Folder Diagnostic Workspace Card
                item(key = "selected_category_folders") {
                    val accentColor = Color(activeCategory.accentColorHex)
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .liquidGlassSurface(
                                shape = RoundedCornerShape(20.dp),
                                accentGlow = accentColor
                            )
                            .testTag("dashboard_selected_category_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${activeCategory.orderIndex}. ${activeCategory.displayName} Diagnostic Folders",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Surface(
                                    color = accentColor.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = activeCategory.shortName,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                                val folderCols = if (maxWidth >= 520.dp) 4 else 2
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    KnowledgeFolderType.ordered.chunked(folderCols).forEach { folderRow ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            folderRow.forEach { folder ->
                                                val tone = when (folder) {
                                                    KnowledgeFolderType.DTC -> Tva3dAccentTone.YELLOW
                                                    KnowledgeFolderType.SYMBOLS -> Tva3dAccentTone.YELLOW
                                                    KnowledgeFolderType.DRAWINGS -> Tva3dAccentTone.BLUE
                                                    KnowledgeFolderType.PARTS -> Tva3dAccentTone.GREEN
                                                }
                                                Surface(
                                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
                                                    shape = RoundedCornerShape(14.dp),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .minimumInteractiveComponentSize()
                                                        .clickable {
                                                            onNavigateVehicleKnowledge(activeCategory.id, folder.id, "")
                                                        }
                                                        .testTag("dashboard_folder_btn_${folder.id}")
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(10.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        Tva3dRoundedIconContainer(
                                                            drawableRes = folder.iconRes,
                                                            contentDescription = folder.shortTitle,
                                                            accentTone = tone,
                                                            containerSize = 36.dp,
                                                            iconSize = 24.dp,
                                                            cornerRadius = 10.dp
                                                        )
                                                        Column(modifier = Modifier.weight(1f)) {
                                                            Text(
                                                                text = "${folder.folderNumber}. ${folder.shortTitle}",
                                                                style = MaterialTheme.typography.labelMedium,
                                                                fontWeight = FontWeight.Bold,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                            Text(
                                                                text = folder.subtitle,
                                                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            if (featuredDtcs.isNotEmpty() || featuredDrawings.isNotEmpty()) {
                                Text(
                                    text = "Popular Diagnostic Guides (${activeCategory.shortName})",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                featuredDtcs.forEach { dtc ->
                                    Surface(
                                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .minimumInteractiveComponentSize()
                                            .clickable {
                                                onNavigateVehicleKnowledge(activeCategory.id, KnowledgeFolderType.DTC.id, dtc.code)
                                            }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "${dtc.code} • ${dtc.title}",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "${dtc.manufacturerName} • ${dtc.systemName}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                                contentDescription = "Open DTC guide",
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                                featuredDrawings.forEach { drawing ->
                                    Surface(
                                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .minimumInteractiveComponentSize()
                                            .clickable {
                                                onNavigateVehicleKnowledge(activeCategory.id, KnowledgeFolderType.DRAWINGS.id, drawing.title)
                                            }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = drawing.title,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "${drawing.drawingType.label} • ${drawing.manufacturerName}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                                contentDescription = "Open diagram guide",
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            if (activeCategory == VehicleCategoryType.CAR) {
                                Button(
                                    onClick = { onOpenEvCarAnalyzer("CONNECTORS", "") },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("dashboard_ev_car_analyzer_btn")
                                ) {
                                    Text("Open EV Car Electrical & Pinout Analyzer (324 Connectors)", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = onNavigatePhotoScan,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                ) {
                                    Text("AI Camera Scan", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                OutlinedButton(
                                    onClick = onNavigateWarningLights,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                ) {
                                    Text("Warning Lights", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
