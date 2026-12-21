package com.techvehicle.app.ui.components.vault

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.RestoreFromTrash
import androidx.compose.material.icons.filled.Scanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.techvehicle.app.R
import com.techvehicle.app.data.local.DocumentEntity
import com.techvehicle.app.data.local.VaultFolderEntity
import com.techvehicle.app.data.local.VehicleEntity
import com.techvehicle.app.data.model.ExpiryReminderTier
import com.techvehicle.app.data.model.VaultCategoryCatalog
import com.techvehicle.app.data.model.VaultDashboardMetrics
import com.techvehicle.app.data.model.VaultExpiryEngine
import com.techvehicle.app.data.model.VaultFileTypeFilter
import com.techvehicle.app.data.model.VaultReminderAlert
import com.techvehicle.app.data.model.VaultSearchEngine
import com.techvehicle.app.data.model.VaultSearchFilterState
import com.techvehicle.app.data.model.VaultSection
import com.techvehicle.app.data.model.VaultSortOrder
import com.techvehicle.app.data.model.VaultUploadState
import com.techvehicle.app.data.model.VaultValidityFilter
import com.techvehicle.app.data.model.VaultVehicleType
import com.techvehicle.app.data.vision.VisionImageUtils
import com.techvehicle.app.ui.components.EmptyStateCard
import com.techvehicle.app.ui.components.liquidGlassSurface
import com.techvehicle.app.ui.theme.LocalTvaColors

@OptIn(ExperimentalLayoutApi::class)
fun LazyListScope.vaultDocumentLockerItems(
    allDocuments: List<DocumentEntity>,
    filteredDocuments: List<DocumentEntity>,
    vehicles: List<VehicleEntity>,
    folders: List<VaultFolderEntity>,
    metrics: VaultDashboardMetrics,
    reminderAlerts: List<VaultReminderAlert>,
    filterState: VaultSearchFilterState,
    uploadState: VaultUploadState,
    actionMessage: String?,
    showFiltersPanel: Boolean,
    selectionMode: Boolean,
    selectedDocIds: Set<String>,
    onToggleFiltersPanel: () -> Unit,
    onUpdateFilter: ((VaultSearchFilterState) -> VaultSearchFilterState) -> Unit,
    onResetFilters: () -> Unit,
    onDismissMessage: () -> Unit,
    onRetryOrDismissUpload: () -> Unit,
    onOpenUpload: () -> Unit,
    onOpenScan: () -> Unit,
    onOpenCalendarLogs: () -> Unit,
    onOpenExportInventory: () -> Unit,
    onOpenAddVehicle: () -> Unit,
    onEditVehicle: (VehicleEntity) -> Unit,
    onRequestRemoveVehicle: (VehicleEntity) -> Unit,
    onOpenCreateFolder: () -> Unit,
    onEditFolder: (VaultFolderEntity) -> Unit,
    onDeleteFolder: (VaultFolderEntity) -> Unit,
    onToggleSelectionMode: () -> Unit,
    onToggleDocSelection: (String) -> Unit,
    onBatchDownloadZip: () -> Unit,
    onSelectAllFiltered: () -> Unit,
    onPreviewDoc: (DocumentEntity) -> Unit,
    onDownloadDoc: (DocumentEntity) -> Unit,
    onShareDoc: (DocumentEntity) -> Unit,
    onEditDoc: (DocumentEntity) -> Unit,
    onReplaceDoc: (DocumentEntity) -> Unit,
    onMoveToFolderDoc: (DocumentEntity) -> Unit,
    onToggleFavourite: (DocumentEntity) -> Unit,
    onTrashOrPermanentDelete: (DocumentEntity) -> Unit,
    onRestoreDoc: (DocumentEntity) -> Unit,
    onOpenFolder: (OpenedVaultFolder) -> Unit = {}
) {
    // 1. Wallet Hero Banner
    item(key = "vault_wallet_hero") {
        VaultWalletHeroBanner(
            metrics = metrics,
            alertCount = reminderAlerts.size,
            onOpenCalendarLogs = onOpenCalendarLogs
        )
    }

    // 2. Status & Upload feedback banners
    if (actionMessage != null) {
        item(key = "vault_action_banner") {
            VaultFeedbackBanner(
                message = actionMessage,
                isError = false,
                onDismiss = onDismissMessage
            )
        }
    }

    if (uploadState !is VaultUploadState.Idle) {
        item(key = "vault_upload_state_banner") {
            VaultUploadProgressBanner(
                uploadState = uploadState,
                onAction = onRetryOrDismissUpload
            )
        }
    }

    // 3. Quick Actions Bar - placed right at top for instant upload access
    item(key = "vault_quick_actions") {
        VaultQuickActionsStrip(
            onOpenUpload = onOpenUpload,
            onOpenScan = onOpenScan,
            onViewAll = {
                onUpdateFilter { it.copy(section = VaultSection.ALL, selectedVehicleId = null, selectedFolderId = null) }
            },
            onOpenCalendarLogs = onOpenCalendarLogs,
            onOpenExportInventory = onOpenExportInventory
        )
    }

    // 4. 6 KPI Summary Cards
    item(key = "vault_kpi_grid") {
        VaultSummaryKpiGrid(
            metrics = metrics,
            onSelectSection = { section ->
                onUpdateFilter { it.copy(section = section, selectedVehicleId = null, selectedFolderId = null) }
            }
        )
    }

    // 5. Urgent Expiry Reminder Banner
    if (reminderAlerts.isNotEmpty() && filterState.section != VaultSection.TRASH) {
        item(key = "vault_expiry_alerts_banner") {
            VaultUrgentReminderCard(
                alerts = reminderAlerts,
                onViewExpiring = {
                    onUpdateFilter { it.copy(section = VaultSection.EXPIRING_SOON) }
                },
                onManageReminders = onOpenCalendarLogs
            )
        }
    }

    // 5b. Independent Document Folders Grid (Car, Bike, Truck, JCB / Heavy, Other Vehicles)
    item(key = "vault_document_folders_grid") {
        VaultDocumentFoldersGrid(
            documents = allDocuments,
            onOpenFolder = onOpenFolder
        )
    }

    // 6. Vehicle Folders Management Strip
    item(key = "vault_vehicle_folders") {
        VaultVehicleFoldersStrip(
            vehicles = vehicles,
            documents = allDocuments,
            selectedVehicleId = filterState.selectedVehicleId,
            onSelectVehicle = { vehicleKey ->
                val matchedVehicle = vehicles.firstOrNull { it.id == vehicleKey }
                if (matchedVehicle != null) {
                    onOpenFolder(OpenedVaultFolder.VehicleFolder(matchedVehicle))
                } else {
                    onOpenFolder(OpenedVaultFolder.LegacyRegFolder(vehicleKey))
                }
            },
            onOpenAddVehicle = onOpenAddVehicle,
            onEditVehicle = onEditVehicle,
            onRequestRemoveVehicle = onRequestRemoveVehicle
        )
    }

    // 7. Section Tabs (All, Vehicles, Expiring Soon, Expired, Recent, Favourites, Folders, Trash)
    item(key = "vault_sections_strip") {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            VaultSection.entries.forEach { sec ->
                val countSuffix = when (sec) {
                    VaultSection.ALL -> " (${metrics.totalDocuments})"
                    VaultSection.EXPIRING_SOON -> " (${metrics.expiringSoonDocuments})"
                    VaultSection.EXPIRED -> " (${metrics.expiredDocuments})"
                    VaultSection.TRASH -> " (${metrics.trashedDocuments})"
                    else -> ""
                }
                FilterChip(
                    selected = filterState.section == sec,
                    onClick = { onUpdateFilter { it.copy(section = sec) } },
                    label = { Text("${sec.labelEn}$countSuffix", maxLines = 1) },
                    modifier = Modifier.testTag("vault_section_${sec.id}")
                )
            }
        }
    }

    // 8. Custom Folders Bar (visible when CUSTOM_FOLDERS section is selected or folders exist)
    if (filterState.section == VaultSection.CUSTOM_FOLDERS || folders.isNotEmpty()) {
        item(key = "vault_custom_folders_bar") {
            VaultCustomFoldersManagerCard(
                folders = folders,
                documents = allDocuments,
                selectedFolderId = filterState.selectedFolderId,
                onSelectFolder = { fid ->
                    val matchedFolder = folders.firstOrNull { it.id == fid }
                    if (matchedFolder != null) {
                        onOpenFolder(OpenedVaultFolder.CustomFolder(matchedFolder))
                    } else {
                        onUpdateFilter { curr ->
                            curr.copy(selectedFolderId = if (curr.selectedFolderId == fid) null else fid)
                        }
                    }
                },
                onCreateFolder = onOpenCreateFolder,
                onEditFolder = onEditFolder,
                onDeleteFolder = onDeleteFolder
            )
        }
    }

    // 9. Trash retention banner
    if (filterState.section == VaultSection.TRASH) {
        item(key = "vault_trash_notice") {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth().testTag("vault_trash_retention_banner")
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.vault_trash_retention_notice),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }

    // 10. Search, Filters Toggle, Multi-Select & Batch ZIP Bar
    item(key = "vault_search_and_filter_bar") {
        VaultSearchAndFilterHeader(
            allDocuments = allDocuments,
            vehicles = vehicles,
            folders = folders,
            filterState = filterState,
            showFiltersPanel = showFiltersPanel,
            selectionMode = selectionMode,
            selectedCount = selectedDocIds.size,
            filteredCount = filteredDocuments.size,
            onToggleFiltersPanel = onToggleFiltersPanel,
            onUpdateFilter = onUpdateFilter,
            onResetFilters = onResetFilters,
            onToggleSelectionMode = onToggleSelectionMode,
            onSelectAllFiltered = onSelectAllFiltered,
            onBatchDownloadZip = onBatchDownloadZip
        )
    }

    // 11. Filtered Document List or Empty State
    if (filteredDocuments.isEmpty()) {
        item(key = "vault_empty_state") {
            EmptyStateCard(
                icon = Icons.Default.Description,
                title = when (filterState.section) {
                    VaultSection.TRASH -> "Trash is empty"
                    VaultSection.EXPIRED -> "No expired documents"
                    VaultSection.EXPIRING_SOON -> "No expiring documents soon"
                    VaultSection.FAVOURITES -> "No favourite documents yet"
                    else -> "No matching documents found"
                },
                tip = if (filterState.query.isNotBlank() || filterState.selectedVehicleId != null ||
                    filterState.selectedCategory != null || filterState.validityFilter != VaultValidityFilter.ALL
                ) {
                    "Try clearing active search or filters, or upload a new vehicle document."
                } else {
                    "Tap Upload Document or Scan Document above to store RC, Insurance, PUC, Permits, and bills securely."
                }
            )
        }
    } else {
        items(filteredDocuments, key = { it.id }) { doc ->
            VaultDocumentCard(
                doc = doc,
                folderName = folders.firstOrNull { it.id == doc.folderId }?.name,
                selectionMode = selectionMode,
                isSelected = selectedDocIds.contains(doc.id),
                onToggleSelect = { onToggleDocSelection(doc.id) },
                onPreview = { onPreviewDoc(doc) },
                onDownload = { onDownloadDoc(doc) },
                onShare = { onShareDoc(doc) },
                onEdit = { onEditDoc(doc) },
                onReplace = { onReplaceDoc(doc) },
                onMoveToFolder = { onMoveToFolderDoc(doc) },
                onToggleFavourite = { onToggleFavourite(doc) },
                onTrashOrDelete = { onTrashOrPermanentDelete(doc) },
                onRestore = { onRestoreDoc(doc) }
            )
        }
    }
}

@Composable
private fun VaultWalletHeroBanner(
    metrics: VaultDashboardMetrics,
    alertCount: Int,
    onOpenCalendarLogs: () -> Unit
) {
    val tvaColors = LocalTvaColors.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlassSurface(
                shape = RoundedCornerShape(14.dp),
                accentGlow = MaterialTheme.colorScheme.primary
            )
            .testTag("vault_hero_banner"),
        shape = RoundedCornerShape(14.dp),
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = stringResource(R.string.vault_brand_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${metrics.totalDocuments} docs • ${VaultSearchEngine.formatBytes(metrics.totalStorageBytes)}" +
                        if (alertCount > 0) " • $alertCount alerts" else "",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (alertCount > 0) tvaColors.warning else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = onOpenCalendarLogs,
                modifier = Modifier
                    .size(40.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("vault_hero_alerts_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.NotificationsActive,
                    contentDescription = "Expiry alerts and activity logs",
                    tint = if (alertCount > 0) tvaColors.warning else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun VaultSummaryKpiGrid(
    metrics: VaultDashboardMetrics,
    onSelectSection: (VaultSection) -> Unit
) {
    val tvaColors = LocalTvaColors.current
    val kpis = listOf(
        Triple("Total Vehicles", metrics.totalVehicles.toString(), tvaColors.infoBlue) to VaultSection.VEHICLES,
        Triple("Total Documents", metrics.totalDocuments.toString(), MaterialTheme.colorScheme.primary) to VaultSection.ALL,
        Triple("Valid / Active", metrics.activeValidDocuments.toString(), tvaColors.success) to VaultSection.ALL,
        Triple("Expiring Soon", metrics.expiringSoonDocuments.toString(), tvaColors.warning) to VaultSection.EXPIRING_SOON,
        Triple("Expired", metrics.expiredDocuments.toString(), tvaColors.danger) to VaultSection.EXPIRED,
        Triple("Recently Added", metrics.recentlyAddedDocuments.toString(), tvaColors.accentAmber) to VaultSection.RECENTLY_ADDED
    )

    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        items(kpis) { (triple, targetSection) ->
            val (label, count, accent) = triple
            val shortLabel = when (label) {
                "Total Vehicles" -> "Vehicles"
                "Total Documents" -> "Docs"
                "Valid / Active" -> "Valid"
                "Expiring Soon" -> "Expiring"
                "Recently Added" -> "Recent"
                else -> label
            }
            Surface(
                modifier = Modifier
                    .clickable { onSelectSection(targetSection) }
                    .testTag("vault_kpi_${label.lowercase().replace(" ", "_").replace("/", "")}"),
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = count,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                    Text(
                        text = shortLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun VaultQuickActionsStrip(
    onOpenUpload: () -> Unit,
    onOpenScan: () -> Unit,
    onViewAll: () -> Unit,
    onOpenCalendarLogs: () -> Unit,
    onOpenExportInventory: () -> Unit
) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        item {
            Button(
                onClick = onOpenUpload,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .heightIn(min = 36.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("vault_quick_upload_btn")
            ) {
                Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(5.dp))
                Text("Upload", style = MaterialTheme.typography.labelMedium, maxLines = 1)
            }
        }
        item {
            OutlinedButton(
                onClick = onOpenScan,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .heightIn(min = 36.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("vault_quick_scan_btn")
            ) {
                Icon(Icons.Default.Scanner, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(5.dp))
                Text("Scan", style = MaterialTheme.typography.labelMedium, maxLines = 1)
            }
        }
        item {
            OutlinedButton(
                onClick = onOpenCalendarLogs,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .heightIn(min = 36.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("vault_quick_calendar_btn")
            ) {
                Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(5.dp))
                Text("Calendar", style = MaterialTheme.typography.labelMedium, maxLines = 1)
            }
        }
        item {
            OutlinedButton(
                onClick = onOpenExportInventory,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .heightIn(min = 36.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("vault_quick_export_pdf_btn")
            ) {
                Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(5.dp))
                Text("Export PDF", style = MaterialTheme.typography.labelMedium, maxLines = 1)
            }
        }
    }
}

@Composable
private fun VaultUrgentReminderCard(
    alerts: List<VaultReminderAlert>,
    onViewExpiring: () -> Unit,
    onManageReminders: () -> Unit
) {
    val tvaColors = LocalTvaColors.current
    val top = alerts.first()
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlassSurface(
                shape = RoundedCornerShape(14.dp),
                accentGlow = tvaColors.warning
            )
            .testTag("vault_urgent_reminder_card"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Warning, contentDescription = null, tint = tvaColors.warning, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "${alerts.size} Document Renewal Alert${if (alerts.size > 1) "s" else ""}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = "Most urgent: ${top.document.title} (${top.document.vehicleNumber}) — ${top.expiryInfo.badgeText}",
                style = MaterialTheme.typography.bodySmall
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onViewExpiring, contentPadding = PaddingValues(horizontal = 8.dp)) {
                    Text("View Expiring")
                }
                TextButton(onClick = onManageReminders, contentPadding = PaddingValues(horizontal = 8.dp)) {
                    Text("Calendar & Alerts")
                }
            }
        }
    }
}

@Composable
private fun VaultDocumentFoldersGrid(
    documents: List<DocumentEntity>,
    onOpenFolder: (OpenedVaultFolder) -> Unit
) {
    val categoryFolders = VaultBuiltInFolders.categoryFolders

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("vault_document_folders_section"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(R.string.vault_doc_folders_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val columns = if (maxWidth >= 600.dp) 3 else 2
            val rows = categoryFolders.chunked(columns)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                rows.forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowItems.forEach { folder ->
                            val count = remember(folder, documents) {
                                filterDocumentsForFolder(folder, documents).size
                            }
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onOpenFolder(folder) }
                                    .testTag("vault_category_folder_${folder.vehicleType.id}"),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
                                            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f), RoundedCornerShape(14.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Image(
                                            painter = painterResource(id = folder.iconRes),
                                            contentDescription = folder.displayName,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier.size(38.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = folder.displayName,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (count == 1) "1 document" else "$count documents",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                        repeat(columns - rowItems.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VaultVehicleFoldersStrip(
    vehicles: List<VehicleEntity>,
    documents: List<DocumentEntity>,
    selectedVehicleId: String?,
    onSelectVehicle: (String) -> Unit,
    onOpenAddVehicle: () -> Unit,
    onEditVehicle: (VehicleEntity) -> Unit,
    onRequestRemoveVehicle: (VehicleEntity) -> Unit
) {
    val activeDocs = remember(documents) { documents.filter { !it.isTrashed } }
    val legacyRegs = remember(vehicles, activeDocs) {
        val knownRegs = vehicles.map { it.registrationNumber.trim().uppercase() }.toSet()
        activeDocs
            .filter { it.vehicleId.isBlank() && it.vehicleNumber.isNotBlank() && !knownRegs.contains(it.vehicleNumber.trim().uppercase()) }
            .map { it.vehicleNumber.trim().uppercase() }
            .distinct()
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Vehicle Folders (${vehicles.size + legacyRegs.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            TextButton(
                onClick = onOpenAddVehicle,
                modifier = Modifier.testTag("vault_add_vehicle_btn")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Add Vehicle")
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(vehicles, key = { it.id }) { vehicle ->
                val vt = VaultVehicleType.fromId(vehicle.vehicleType)
                val count = activeDocs.count {
                    it.vehicleId == vehicle.id ||
                        (it.vehicleNumber.isNotBlank() && it.vehicleNumber.equals(vehicle.registrationNumber, ignoreCase = true))
                }
                val isSelected = selectedVehicleId == vehicle.id || selectedVehicleId == vehicle.registrationNumber
                Card(
                    modifier = Modifier
                        .width(205.dp)
                        .clickable { onSelectVehicle(vehicle.id) }
                        .testTag("vault_vehicle_folder_${vehicle.id}"),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        else MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = vt.shortLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Row {
                                IconButton(
                                    onClick = { onEditVehicle(vehicle) },
                                    modifier = Modifier.size(26.dp)
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit vehicle", modifier = Modifier.size(15.dp))
                                }
                                IconButton(
                                    onClick = { onRequestRemoveVehicle(vehicle) },
                                    modifier = Modifier.size(26.dp).testTag("vault_remove_vehicle_${vehicle.id}")
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Remove vehicle folder", modifier = Modifier.size(15.dp))
                                }
                            }
                        }
                        Text(
                            text = vehicle.name,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = vehicle.registrationNumber,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1
                        )
                        Text(
                            text = listOfNotNull(
                                vehicle.fuelType.takeIf { it.isNotBlank() },
                                vehicle.registrationYear.takeIf { it.isNotBlank() },
                                "$count docs"
                            ).joinToString(" • "),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }

            items(legacyRegs, key = { "legacy_$it" }) { regNo ->
                val count = activeDocs.count { it.vehicleNumber.equals(regNo, ignoreCase = true) }
                val isSelected = selectedVehicleId.equals(regNo, ignoreCase = true)
                Card(
                    modifier = Modifier
                        .width(176.dp)
                        .clickable { onSelectVehicle(regNo) },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        else MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Default.DirectionsCar, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Text(regNo, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1)
                        Text("$count linked docs", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VaultCustomFoldersManagerCard(
    folders: List<VaultFolderEntity>,
    documents: List<DocumentEntity>,
    selectedFolderId: String?,
    onSelectFolder: (String) -> Unit,
    onCreateFolder: () -> Unit,
    onEditFolder: (VaultFolderEntity) -> Unit,
    onDeleteFolder: (VaultFolderEntity) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlassSurface(shape = RoundedCornerShape(14.dp)),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Custom Vault Folders", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                OutlinedButton(
                    onClick = onCreateFolder,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.testTag("vault_create_folder_btn")
                ) {
                    Icon(Icons.Default.CreateNewFolder, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("New Folder", style = MaterialTheme.typography.labelSmall)
                }
            }
            if (folders.isEmpty()) {
                Text(
                    text = "Create custom folders like 'Highway Permits' or 'Warranty Invoices' without duplicating files.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    folders.forEach { folder ->
                        val docCount = documents.count { !it.isTrashed && it.folderId == folder.id }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selectedFolderId == folder.id) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, if (selectedFolderId == folder.id) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .clickable { onSelectFolder(folder.id) }
                                .testTag("vault_custom_folder_${folder.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Folder, contentDescription = null, modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(6.dp))
                                Text("${folder.name} ($docCount)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.width(4.dp))
                                IconButton(onClick = { onEditFolder(folder) }, modifier = Modifier.size(22.dp)) {
                                    Icon(Icons.Default.Edit, contentDescription = "Rename folder", modifier = Modifier.size(13.dp))
                                }
                                IconButton(onClick = { onDeleteFolder(folder) }, modifier = Modifier.size(22.dp)) {
                                    Icon(Icons.Default.Close, contentDescription = "Delete folder", modifier = Modifier.size(13.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VaultSearchAndFilterHeader(
    allDocuments: List<DocumentEntity>,
    vehicles: List<VehicleEntity>,
    folders: List<VaultFolderEntity>,
    filterState: VaultSearchFilterState,
    showFiltersPanel: Boolean,
    selectionMode: Boolean,
    selectedCount: Int,
    filteredCount: Int,
    onToggleFiltersPanel: () -> Unit,
    onUpdateFilter: ((VaultSearchFilterState) -> VaultSearchFilterState) -> Unit,
    onResetFilters: () -> Unit,
    onToggleSelectionMode: () -> Unit,
    onSelectAllFiltered: () -> Unit,
    onBatchDownloadZip: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = filterState.query,
            onValueChange = { q -> onUpdateFilter { it.copy(query = q) } },
            placeholder = { Text("Search RC, vehicle reg, category, doc #, authority...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (filterState.query.isNotEmpty()) {
                    IconButton(onClick = { onUpdateFilter { it.copy(query = "") } }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear search")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().testTag("vault_search_input")
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(
                    onClick = onToggleFiltersPanel,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("vault_toggle_filters_btn")
                ) {
                    Icon(Icons.Default.FilterList, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (showFiltersPanel) "Hide Filters" else "Filters & Sort", style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(
                    onClick = onToggleSelectionMode,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("vault_toggle_select_btn")
                ) {
                    Icon(Icons.Default.CheckBox, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (selectionMode) "Done ($selectedCount)" else "Select", style = MaterialTheme.typography.labelMedium)
                }
            }
            Text(
                text = "$filteredCount shown",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (selectionMode) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onSelectAllFiltered) { Text("Select All Shown") }
                Spacer(Modifier.weight(1f))
                Button(
                    enabled = selectedCount > 0,
                    onClick = onBatchDownloadZip,
                    modifier = Modifier.testTag("vault_batch_download_btn")
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Download ZIP ($selectedCount)")
                }
            }
        }

        if (showFiltersPanel) {
            val availableCategories = remember(allDocuments) {
                allDocuments.map { VaultCategoryCatalog.resolveDisplayCategory(it) }
                    .filter { it.isNotBlank() }
                    .distinct()
                    .sorted()
            }
            Card(
                modifier = Modifier.fillMaxWidth().testTag("vault_filters_panel"),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Validity Status", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        VaultValidityFilter.entries.forEach { vf ->
                            FilterChip(
                                selected = filterState.validityFilter == vf,
                                onClick = { onUpdateFilter { it.copy(validityFilter = vf) } },
                                label = { Text(vf.labelEn, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    Text("File Type", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        VaultFileTypeFilter.entries.forEach { ft ->
                            FilterChip(
                                selected = filterState.fileTypeFilter == ft,
                                onClick = { onUpdateFilter { it.copy(fileTypeFilter = ft) } },
                                label = { Text(ft.labelEn, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    if (availableCategories.isNotEmpty()) {
                        Text("Category", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            FilterChip(
                                selected = filterState.selectedCategory == null,
                                onClick = { onUpdateFilter { it.copy(selectedCategory = null) } },
                                label = { Text("All Categories", style = MaterialTheme.typography.labelSmall) }
                            )
                            availableCategories.take(10).forEach { cat ->
                                FilterChip(
                                    selected = filterState.selectedCategory == cat,
                                    onClick = {
                                        onUpdateFilter { curr ->
                                            curr.copy(selectedCategory = if (curr.selectedCategory == cat) null else cat)
                                        }
                                    },
                                    label = { Text(cat, style = MaterialTheme.typography.labelSmall, maxLines = 1) }
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = filterState.dateFromIso,
                            onValueChange = { d -> onUpdateFilter { it.copy(dateFromIso = d) } },
                            label = { Text("From (YYYY-MM-DD)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = filterState.dateToIso,
                            onValueChange = { d -> onUpdateFilter { it.copy(dateToIso = d) } },
                            label = { Text("To (YYYY-MM-DD)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Text("Sort Order", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        VaultSortOrder.entries.forEach { sort ->
                            FilterChip(
                                selected = filterState.sortOrder == sort,
                                onClick = { onUpdateFilter { it.copy(sortOrder = sort) } },
                                label = { Text(sort.labelEn, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    if (vehicles.isNotEmpty() || folders.isNotEmpty()) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(onClick = onResetFilters) { Text("Clear All Filters") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VaultDocumentCard(
    doc: DocumentEntity,
    folderName: String?,
    selectionMode: Boolean,
    isSelected: Boolean,
    onToggleSelect: () -> Unit,
    onPreview: () -> Unit,
    onDownload: () -> Unit,
    onShare: () -> Unit,
    onEdit: () -> Unit,
    onReplace: () -> Unit,
    onMoveToFolder: () -> Unit,
    onToggleFavourite: () -> Unit,
    onTrashOrDelete: () -> Unit,
    onRestore: () -> Unit
) {
    val tvaColors = LocalTvaColors.current
    val expiryInfo = remember(doc) { VaultExpiryEngine.evaluate(doc) }
    val fileKind = remember(doc) { VaultSearchEngine.inferFileKind(doc) }
    val thumbBitmap = remember(doc.thumbnailBase64) { VisionImageUtils.decodeThumbnailBase64(doc.thumbnailBase64) }
    val displayCategory = remember(doc) { VaultCategoryCatalog.resolveDisplayCategory(doc) }
    var showMenu by remember { mutableStateOf(false) }

    val statusColor = when {
        expiryInfo.tier == ExpiryReminderTier.EXPIRED || expiryInfo.tier == ExpiryReminderTier.EXPIRES_TODAY -> tvaColors.danger
        expiryInfo.tier.isExpiringSoon -> tvaColors.warning
        else -> tvaColors.success
    }

    val fileFormat = remember(doc) { formatDocumentFileFormat(doc) }
    val uploadDate = remember(doc) { formatDocumentUploadDate(doc) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlassSurface(
                shape = RoundedCornerShape(14.dp),
                accentGlow = if (isSelected) MaterialTheme.colorScheme.primary else null
            )
            .clickable { if (selectionMode) onToggleSelect() else onPreview() }
            .testTag("document_card_${doc.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (selectionMode) {
                    Checkbox(
                        checked = isSelected,
                        onCheckedChange = { onToggleSelect() }
                    )
                }

                // Thumbnail / PDF / Image Icon preview
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f))
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        thumbBitmap != null -> {
                            Image(
                                bitmap = thumbBitmap.asImageBitmap(),
                                contentDescription = doc.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(56.dp).clip(RoundedCornerShape(14.dp))
                            )
                        }
                        doc.imageUri.isNotBlank() && fileKind == VaultFileTypeFilter.IMAGE -> {
                            AsyncImage(
                                model = Uri.parse(doc.imageUri),
                                contentDescription = doc.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(56.dp).clip(RoundedCornerShape(14.dp))
                            )
                        }
                        fileKind == VaultFileTypeFilter.PDF -> {
                            Icon(
                                imageVector = Icons.Default.PictureAsPdf,
                                contentDescription = "PDF document",
                                tint = tvaColors.danger,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                        fileKind == VaultFileTypeFilter.IMAGE -> {
                            Icon(
                                imageVector = Icons.Default.Image,
                                contentDescription = "Image document",
                                tint = tvaColors.infoBlue,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                        else -> {
                            Icon(
                                imageVector = Icons.Default.Description,
                                contentDescription = "Document file",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(color = tvaColors.infoBlueSoft, shape = RoundedCornerShape(6.dp)) {
                            Text(
                                text = fileFormat,
                                style = MaterialTheme.typography.labelSmall,
                                color = tvaColors.infoBlue,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(6.dp)) {
                            Text(
                                text = displayCategory,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }
                        if (!folderName.isNullOrBlank()) {
                            Surface(color = MaterialTheme.colorScheme.tertiaryContainer, shape = RoundedCornerShape(6.dp)) {
                                Text(
                                    text = folderName,
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = doc.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = listOfNotNull(
                            doc.vehicleNumber.takeIf { it.isNotBlank() },
                            VaultSearchEngine.formatBytes(doc.fileSizeBytes).takeIf { doc.fileSizeBytes > 0L },
                            uploadDate
                        ).joinToString(" • "),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = expiryInfo.badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (!doc.isTrashed) {
                        IconButton(
                            onClick = onToggleFavourite,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                imageVector = if (doc.isFavourite) Icons.Default.Star else Icons.Default.StarBorder,
                                contentDescription = if (doc.isFavourite) "Remove favourite" else "Add favourite",
                                tint = if (doc.isFavourite) tvaColors.accentAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }

                    IconButton(
                        onClick = onTrashOrDelete,
                        modifier = Modifier.size(34.dp).testTag("delete_doc_${doc.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = if (doc.isTrashed) "Delete permanently" else "Move to Trash",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(19.dp)
                        )
                    }

                    Box {
                        IconButton(
                            onClick = { showMenu = true },
                            modifier = Modifier.size(34.dp).testTag("doc_menu_${doc.id}")
                        ) {
                            Icon(Icons.Default.MoreVert, contentDescription = "Document actions", modifier = Modifier.size(19.dp))
                        }
                        DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                            if (doc.isTrashed) {
                                DropdownMenuItem(
                                    text = { Text("Restore to Vault") },
                                    leadingIcon = { Icon(Icons.Default.RestoreFromTrash, contentDescription = null) },
                                    onClick = { showMenu = false; onRestore() }
                                )
                                DropdownMenuItem(
                                    text = { Text("Delete Permanently", color = MaterialTheme.colorScheme.error) },
                                    leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                                    onClick = { showMenu = false; onTrashOrDelete() }
                                )
                            } else {
                                DropdownMenuItem(
                                    text = { Text("Open") },
                                    leadingIcon = { Icon(Icons.Default.Visibility, contentDescription = null) },
                                    onClick = { showMenu = false; onPreview() }
                                )
                                DropdownMenuItem(
                                    text = { Text("Download to Device") },
                                    leadingIcon = { Icon(Icons.Default.Download, contentDescription = null) },
                                    onClick = { showMenu = false; onDownload() }
                                )
                                DropdownMenuItem(
                                    text = { Text("Share Document") },
                                    leadingIcon = { Icon(Icons.Default.Share, contentDescription = null) },
                                    onClick = { showMenu = false; onShare() }
                                )
                                HorizontalDivider()
                                DropdownMenuItem(
                                    text = { Text("Edit Metadata") },
                                    leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
                                    onClick = { showMenu = false; onEdit() }
                                )
                                DropdownMenuItem(
                                    text = { Text("Replace File") },
                                    leadingIcon = { Icon(Icons.Default.SwapHoriz, contentDescription = null) },
                                    onClick = { showMenu = false; onReplace() }
                                )
                                DropdownMenuItem(
                                    text = { Text("Move to Folder") },
                                    leadingIcon = { Icon(Icons.Default.Folder, contentDescription = null) },
                                    onClick = { showMenu = false; onMoveToFolder() }
                                )
                                DropdownMenuItem(
                                    text = { Text("Delete", color = MaterialTheme.colorScheme.error) },
                                    leadingIcon = { Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                                    onClick = { showMenu = false; onTrashOrDelete() }
                                )
                            }
                        }
                    }
                }
            }

            if (!doc.isTrashed) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onPreview,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).height(36.dp)
                    ) {
                        Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Open", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onDownload,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).height(36.dp)
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Download", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onShare,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).height(36.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Share", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun VaultFeedbackBanner(
    message: String,
    isError: Boolean,
    onDismiss: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isError) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
        modifier = Modifier.fillMaxWidth().testTag("vault_action_banner_card")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = message, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
            IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Default.Close, contentDescription = "Dismiss message", modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun VaultUploadProgressBanner(
    uploadState: VaultUploadState,
    onAction: () -> Unit
) {
    val isFailed = uploadState is VaultUploadState.Failed
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isFailed) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.secondaryContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                val label = when (uploadState) {
                    is VaultUploadState.InProgress -> uploadState.statusLabel
                    is VaultUploadState.Success -> uploadState.message
                    is VaultUploadState.Failed -> uploadState.message
                    VaultUploadState.Idle -> ""
                }
                Text(text = label, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                TextButton(onClick = onAction, contentPadding = PaddingValues(horizontal = 8.dp)) {
                    Text(if (isFailed) "Retry / Close" else "Dismiss")
                }
            }
            if (uploadState is VaultUploadState.InProgress) {
                LinearProgressIndicator(
                    progress = { uploadState.progress.coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
