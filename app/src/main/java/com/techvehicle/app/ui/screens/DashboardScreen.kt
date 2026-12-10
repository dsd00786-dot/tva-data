package com.techvehicle.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.techvehicle.app.R
import com.techvehicle.app.data.catalog.MarketplaceAndLibraryData
import com.techvehicle.app.data.knowledge.KnowledgeFolderType
import com.techvehicle.app.data.knowledge.KnowledgeSnapshot
import com.techvehicle.app.data.knowledge.VehicleCategoryType
import com.techvehicle.app.data.local.DocumentEntity
import com.techvehicle.app.data.local.ExpenseEntity
import com.techvehicle.app.data.local.MaintenanceEntity
import com.techvehicle.app.data.local.RepairOrderEntity
import com.techvehicle.app.data.local.ServiceBookingEntity
import com.techvehicle.app.ui.components.ActiveDiagnosticsSummaryCard
import com.techvehicle.app.ui.components.DiagnosticGuideKind
import com.techvehicle.app.ui.components.DiagnosticGuideSearchBar
import com.techvehicle.app.ui.components.FleetReadinessHeroCard
import com.techvehicle.app.ui.components.FleetStatusSummaryCard
import com.techvehicle.app.ui.components.PartsCatalogShortcutsCard
import com.techvehicle.app.ui.components.Tva3dAccentTone
import com.techvehicle.app.ui.components.Tva3dAssetImage
import com.techvehicle.app.ui.components.Tva3dRoundedIconContainer
import com.techvehicle.app.ui.components.TvaTopHeader
import com.techvehicle.app.ui.components.VehicleCategory3dGrid
import com.techvehicle.app.ui.theme.LocalTvaColors

@Composable
fun DashboardScreen(
    widthSizeClass: WindowWidthSizeClass,
    selectedLocation: String,
    repairOrders: List<RepairOrderEntity>,
    documents: List<DocumentEntity>,
    maintenanceLogs: List<MaintenanceEntity>,
    expenses: List<ExpenseEntity>,
    serviceBookings: List<ServiceBookingEntity>,
    onOpenLocationPicker: () -> Unit,
    onOpenSosDialog: () -> Unit,
    onNavigateDiagnostics: (domain: String, mode: String, dtcCode: String) -> Unit,
    onNavigateParts: (category: String, query: String) -> Unit,
    onNavigateServices: (tab: String, issue: String) -> Unit,
    onNavigateGarage: (section: String) -> Unit,
    onNavigatePhotoScan: () -> Unit,
    onNavigateWorkshopDirectory: () -> Unit,
    onNavigateManuals: () -> Unit,
    onNavigateVideos: () -> Unit,
    onResolveOrder: (String) -> Unit,
    onToggleMaintenance: (MaintenanceEntity) -> Unit,
    onThemeClick: (() -> Unit)? = null,
    onSignOut: (() -> Unit)? = null,
    onSignIn: (() -> Unit)? = null,
    onOpenExpenseManager: (() -> Unit)? = null,
    knowledgeSnapshot: KnowledgeSnapshot? = null,
    onNavigateVehicleKnowledge: ((categoryId: String, folderId: String, query: String) -> Unit)? = null,
    onNavigateGlobalSearch: ((query: String, categoryId: String) -> Unit)? = null
) {
    val tvaColors = LocalTvaColors.current
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var searchScopeCategoryId by rememberSaveable { mutableStateOf("ALL") }
    val searchScopeCategory = remember(searchScopeCategoryId) {
        VehicleCategoryType.ordered.firstOrNull { it.id == searchScopeCategoryId }
    }

    val trackedFleetCount by remember(documents, expenses, maintenanceLogs, repairOrders) {
        derivedStateOf {
            val uniqueVehicles = buildSet {
                documents.mapTo(this) { it.vehicleNumber.trim().uppercase() }
                expenses.mapTo(this) { it.vehicleName.substringBefore("(").trim().uppercase() }
                maintenanceLogs.mapTo(this) { it.vehicleName.substringBefore("(").trim().uppercase() }
                repairOrders.mapTo(this) { it.vehicleModel.substringBefore("(").trim().uppercase() }
            }.filter { it.isNotBlank() }
            uniqueVehicles.size.coerceAtLeast(1)
        }
    }

    val openOrdersCount by remember(repairOrders) {
        derivedStateOf { repairOrders.count { it.status == "OPEN" } }
    }

    val pendingMaintenanceCount by remember(maintenanceLogs) {
        derivedStateOf { maintenanceLogs.count { !it.isCompleted } }
    }

    val readinessScore by remember(repairOrders, maintenanceLogs) {
        derivedStateOf {
            val openOrders = repairOrders.filter { it.status == "OPEN" }
            val criticalPenalty = openOrders.count { it.severity == "CRITICAL" } * 22
            val highPenalty = openOrders.count { it.severity == "HIGH" } * 14
            val mediumPenalty = openOrders.count { it.severity == "MEDIUM" || it.severity == "LOW" } * 7
            val pmPenalty = maintenanceLogs.count { !it.isCompleted } * 6
            (100 - criticalPenalty - highPenalty - mediumPenalty - pmPenalty).coerceIn(18, 100)
        }
    }

    fun submitQuickJump(rawQuery: String) {
        val trimmed = rawQuery.trim()
        if (trimmed.isEmpty()) return
        val matchesPart = MarketplaceAndLibraryData.sparePartsCatalog.any { part ->
            part.oemNumber.contains(trimmed, ignoreCase = true) ||
                part.partNumber.contains(trimmed, ignoreCase = true) ||
                part.name.contains(trimmed, ignoreCase = true)
        }
        if (matchesPart) {
            onNavigateParts("ALL", trimmed)
        } else {
            onNavigateDiagnostics("ALL", "DTC", trimmed)
        }
    }

    val isExpandedGrid = widthSizeClass != WindowWidthSizeClass.Compact

    Column(modifier = Modifier.fillMaxSize()) {
        TvaTopHeader(
            title = stringResource(R.string.app_name),
            locationLabel = selectedLocation,
            onLocationClick = onOpenLocationPicker,
            onSosClick = onOpenSosDialog,
            onThemeClick = onThemeClick,
            onSignOutClick = onSignOut,
            onSignInClick = onSignIn
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("dashboard_lazy_column"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "dashboard_top_search") {
                DiagnosticGuideSearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    selectedScopeCategory = searchScopeCategory,
                    onSelectScopeCategory = { cat -> searchScopeCategoryId = cat?.id ?: "ALL" },
                    onSubmitQuery = { submitted ->
                        val clean = submitted.trim()
                        if (clean.isNotEmpty()) {
                            if (onNavigateGlobalSearch != null) {
                                onNavigateGlobalSearch(clean, searchScopeCategory?.id ?: "ALL")
                            } else {
                                submitQuickJump(clean)
                            }
                        }
                    },
                    onOpenGuideHit = { hit ->
                        when {
                            onNavigateVehicleKnowledge != null -> {
                                onNavigateVehicleKnowledge(hit.category.id, hit.folder.id, hit.targetCodeOrQuery)
                            }
                            hit.kind == DiagnosticGuideKind.MANUAL -> onNavigateManuals()
                            hit.kind == DiagnosticGuideKind.SPARE_PART -> onNavigateParts("ALL", hit.targetCodeOrQuery)
                            else -> onNavigateDiagnostics(
                                if (hit.category == VehicleCategoryType.TRUCK) "COMMERCIAL" else hit.category.id,
                                "DTC",
                                hit.targetCodeOrQuery
                            )
                        }
                    },
                    snapshot = knowledgeSnapshot,
                    placeholderText = stringResource(R.string.dashboard_search_placeholder)
                )
            }

            item {
                FleetReadinessHeroCard(
                    readinessScore = readinessScore,
                    trackedFleetCount = trackedFleetCount,
                    openOrdersCount = openOrdersCount,
                    pendingMaintenanceCount = pendingMaintenanceCount,
                    onQuickScanClick = onNavigatePhotoScan,
                    onWizardClick = { onNavigateDiagnostics("ALL", "WIZARD", "") }
                )
            }

            if (isExpandedGrid) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        FleetStatusSummaryCard(
                            trackedFleetCount = trackedFleetCount,
                            documents = documents,
                            maintenanceLogs = maintenanceLogs,
                            expenses = expenses,
                            serviceBookings = serviceBookings,
                            onToggleMaintenance = onToggleMaintenance,
                            onOpenGarageSection = onNavigateGarage,
                            onOpenServices = { onNavigateServices("ENGINEERS", "") },
                            onOpenExpenseManager = onOpenExpenseManager,
                            modifier = Modifier.weight(1f)
                        )
                        ActiveDiagnosticsSummaryCard(
                            repairOrders = repairOrders,
                            onResolveOrder = onResolveOrder,
                            onOpenDiagnosticsHub = onNavigateDiagnostics,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            } else {
                item {
                    FleetStatusSummaryCard(
                        trackedFleetCount = trackedFleetCount,
                        documents = documents,
                        maintenanceLogs = maintenanceLogs,
                        expenses = expenses,
                        serviceBookings = serviceBookings,
                        onToggleMaintenance = onToggleMaintenance,
                        onOpenGarageSection = onNavigateGarage,
                        onOpenServices = { onNavigateServices("ENGINEERS", "") },
                        onOpenExpenseManager = onOpenExpenseManager
                    )
                }

                item {
                    ActiveDiagnosticsSummaryCard(
                        repairOrders = repairOrders,
                        onResolveOrder = onResolveOrder,
                        onOpenDiagnosticsHub = onNavigateDiagnostics
                    )
                }
            }

            item(key = "dashboard_vehicle_3d_grid") {
                VehicleCategory3dGrid(
                    selectedCategory = searchScopeCategory,
                    snapshot = knowledgeSnapshot,
                    onCategoryClick = { cat ->
                        if (onNavigateVehicleKnowledge != null) {
                            onNavigateVehicleKnowledge(cat.id, KnowledgeFolderType.DTC.id, "")
                        } else {
                            onNavigateDiagnostics(
                                if (cat == VehicleCategoryType.TRUCK) "COMMERCIAL" else cat.id,
                                "DTC",
                                ""
                            )
                        }
                    }
                )
            }

            item {
                PartsCatalogShortcutsCard(
                    onOpenPartsCategory = onNavigateParts
                )
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dashboard_workshop_directory_card")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Tva3dRoundedIconContainer(
                                drawableRes = R.drawable.ic_3d_nav_home,
                                contentDescription = null,
                                accentTone = Tva3dAccentTone.BLUE,
                                containerSize = 44.dp,
                                iconSize = 30.dp,
                                cornerRadius = 13.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.dashboard_workshop_directory_title),
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = stringResource(R.string.dashboard_workshop_directory_subtitle),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onNavigateWorkshopDirectory,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("dashboard_open_directory_button")
                            ) {
                                Text(stringResource(R.string.dashboard_open_directory_cta))
                            }
                            OutlinedButton(
                                onClick = onNavigateManuals,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("dashboard_open_manuals_button")
                            ) {
                                Tva3dAssetImage(
                                    drawableRes = R.drawable.ic_3d_schematics,
                                    contentDescription = "Technical Manuals",
                                    size = 20.dp
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Manuals")
                            }
                            OutlinedButton(
                                onClick = onNavigateVideos,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("dashboard_open_videos_button")
                            ) {
                                Tva3dAssetImage(
                                    drawableRes = R.drawable.ic_3d_masterclasses,
                                    contentDescription = "Video Masterclasses",
                                    size = 22.dp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
