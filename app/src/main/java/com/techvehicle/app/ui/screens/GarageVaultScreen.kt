package com.techvehicle.app.ui.screens

import android.graphics.Bitmap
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.techvehicle.app.R
import com.techvehicle.app.data.local.DocumentEntity
import com.techvehicle.app.data.local.ExpenseEntity
import com.techvehicle.app.data.local.MaintenanceEntity
import com.techvehicle.app.data.local.UserProfileEntity
import com.techvehicle.app.data.local.VaultFolderEntity
import com.techvehicle.app.data.local.VaultLogEntity
import com.techvehicle.app.data.local.VaultReminderPrefsEntity
import com.techvehicle.app.data.local.VehicleEntity
import com.techvehicle.app.data.model.VaultAiExtractionState
import com.techvehicle.app.data.model.VaultDashboardMetrics
import com.techvehicle.app.data.model.VaultExpiryEngine
import com.techvehicle.app.data.model.VaultReminderAlert
import com.techvehicle.app.data.model.VaultSearchEngine
import com.techvehicle.app.data.model.VaultSearchFilterState
import com.techvehicle.app.data.model.VaultUploadState
import com.techvehicle.app.data.vault.VaultFileActionOutcome
import com.techvehicle.app.data.vault.VaultFileManager
import androidx.compose.ui.graphics.Color
import com.techvehicle.app.ui.components.AccountSecurityAndLinkingDialog
import com.techvehicle.app.ui.components.EmptyStateCard
import com.techvehicle.app.ui.components.LanguageSelectorDialog
import com.techvehicle.app.ui.components.TvaTopHeader
import com.techvehicle.app.ui.components.liquidGlassSurface
import com.techvehicle.app.ui.components.vault.OpenedVaultFolder
import com.techvehicle.app.ui.components.vault.VaultBuiltInFolders
import com.techvehicle.app.ui.components.vault.VaultDeleteConfirmationDialog
import com.techvehicle.app.ui.components.vault.VaultDocumentFormDialog
import com.techvehicle.app.ui.components.vault.VaultDocumentPreviewDialog
import com.techvehicle.app.ui.components.vault.VaultExpiryCalendarAndLogsDialog
import com.techvehicle.app.ui.components.vault.VaultFolderDetailContent
import com.techvehicle.app.ui.components.vault.VaultFolderEditorDialog
import com.techvehicle.app.ui.components.vault.VaultInventoryExportDialog
import com.techvehicle.app.ui.components.vault.VaultVehicleProfileDialog
import com.techvehicle.app.ui.components.vault.vaultDocumentLockerItems
import com.techvehicle.app.ui.theme.LocalLanguageController
import com.techvehicle.app.ui.theme.LocalTvaColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun GarageVaultScreen(
    initialSection: String = "DOCUMENTS",
    userProfile: UserProfileEntity? = null,
    documents: List<DocumentEntity>,
    maintenanceLogs: List<MaintenanceEntity>,
    expenses: List<ExpenseEntity>,
    onAddDocument: (title: String, docType: String, vehicleNumber: String, expiryStatus: String, imageUri: String?) -> Unit,
    onDeleteDocument: (String) -> Unit,
    onAddMaintenance: (vehicleName: String, category: String, taskTitle: String, dueSchedule: String, intervalHoursOrKm: String, estimatedCostInr: Int) -> Unit,
    onToggleMaintenance: (MaintenanceEntity) -> Unit,
    onDeleteMaintenance: (String) -> Unit,
    onAddExpense: (title: String, category: String, amountInr: Int, date: String, vehicleName: String, vendor: String, paymentMethod: String, notes: String) -> Unit,
    onDeleteExpense: (String) -> Unit,
    onUpdateProfile: ((displayName: String, email: String, phoneNumber: String, accountType: String, selectedHub: String) -> Unit)? = null,
    onThemeClick: (() -> Unit)? = null,
    onSignOut: (() -> Unit)? = null,
    onSignIn: (() -> Unit)? = null,
    onOpenFullExpenseManager: (() -> Unit)? = null,
    userId: String = "guest_local",
    vehicles: List<VehicleEntity> = emptyList(),
    filteredDocuments: List<DocumentEntity>? = null,
    vaultMetrics: VaultDashboardMetrics? = null,
    vaultFolders: List<VaultFolderEntity> = emptyList(),
    vaultLogs: List<VaultLogEntity> = emptyList(),
    vaultReminderPrefs: VaultReminderPrefsEntity = VaultReminderPrefsEntity(),
    vaultSearchFilter: VaultSearchFilterState = VaultSearchFilterState(),
    vaultUploadState: VaultUploadState = VaultUploadState.Idle,
    vaultAiExtractionState: VaultAiExtractionState = VaultAiExtractionState.Idle,
    vaultReminderAlerts: List<VaultReminderAlert>? = null,
    vaultActionMessage: String? = null,
    onUpdateVaultFilter: (((VaultSearchFilterState) -> VaultSearchFilterState) -> Unit)? = null,
    onResetVaultFilters: (() -> Unit)? = null,
    onDismissVaultMessage: (() -> Unit)? = null,
    onPostVaultMessage: ((String) -> Unit)? = null,
    onResetVaultUploadState: (() -> Unit)? = null,
    onSaveVaultDocument: ((doc: DocumentEntity, isReplacement: Boolean) -> Unit)? = null,
    onToggleDocumentFavourite: ((DocumentEntity) -> Unit)? = null,
    onMoveDocumentToTrash: ((DocumentEntity) -> Unit)? = null,
    onRestoreDocumentFromTrash: ((DocumentEntity) -> Unit)? = null,
    onPermanentlyDeleteDocument: ((DocumentEntity) -> Unit)? = null,
    onSaveVehicleProfile: ((VehicleEntity) -> Unit)? = null,
    onRemoveVehicleKeepDocuments: ((String) -> Unit)? = null,
    onSaveVaultFolder: ((VaultFolderEntity) -> Unit)? = null,
    onDeleteVaultFolder: ((String) -> Unit)? = null,
    onSaveVaultReminderPrefs: ((List<Int>, Boolean) -> Unit)? = null,
    onLogVaultActivity: ((actionType: String, docId: String, docTitle: String, vehicleReg: String, details: String) -> Unit)? = null,
    onExtractDocumentAi: ((bitmap: Bitmap?, filePath: String, mimeType: String, userAuthorized: Boolean, forceRefreshAppCheck: Boolean) -> Unit)? = null,
    onClearDocumentAi: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val tvaColors = LocalTvaColors.current
    val languageController = LocalLanguageController.current
    val currencyFormatter = NumberFormat.getNumberInstance(Locale("en", "IN"))

    var activeSection by rememberSaveable(initialSection) {
        mutableStateOf(if (initialSection == "MAINTENANCE") "MAINTENANCE" else "DOCUMENTS")
    }
    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    var showEditProfileDialog by rememberSaveable { mutableStateOf(false) }
    var showSecurityLinkingDialog by rememberSaveable { mutableStateOf(false) }
    var showLanguageSelectorDialog by rememberSaveable { mutableStateOf(false) }

    // Smart Document Vault interactive states (with standalone fallbacks if optional ViewModel hooks aren't supplied)
    var localFilterState by remember { mutableStateOf(vaultSearchFilter) }
    val effectiveFilter = if (onUpdateVaultFilter != null) vaultSearchFilter else localFilterState
    val effectiveUpdateFilter: ((VaultSearchFilterState) -> VaultSearchFilterState) -> Unit = { transform ->
        if (onUpdateVaultFilter != null) {
            onUpdateVaultFilter(transform)
        } else {
            localFilterState = transform(localFilterState)
        }
    }
    var localMessage by remember { mutableStateOf<String?>(null) }
    val effectiveMessage = vaultActionMessage ?: localMessage
    val postMessage: (String) -> Unit = { msg ->
        if (onPostVaultMessage != null) onPostVaultMessage(msg) else localMessage = msg
    }

    val effectiveMetrics = remember(vaultMetrics, vehicles, documents) {
        vaultMetrics ?: VaultSearchEngine.computeMetrics(vehicles, documents)
    }
    val effectiveFilteredDocs = remember(filteredDocuments, documents, effectiveFilter) {
        filteredDocuments ?: VaultSearchEngine.filterAndSort(documents, effectiveFilter)
    }
    val effectiveAlerts = remember(vaultReminderAlerts, documents, vaultReminderPrefs) {
        vaultReminderAlerts ?: VaultExpiryEngine.buildReminderAlerts(documents, vaultReminderPrefs.reminderDays)
    }

    var showFiltersPanel by rememberSaveable { mutableStateOf(false) }
    var selectionMode by rememberSaveable { mutableStateOf(false) }
    var selectedDocIds by remember { mutableStateOf<Set<String>>(emptySet()) }

    var showDocFormModal by rememberSaveable { mutableStateOf(false) }
    var docFormEditingDoc by remember { mutableStateOf<DocumentEntity?>(null) }
    var docFormReplaceMode by rememberSaveable { mutableStateOf(false) }
    var docFormScannerMode by rememberSaveable { mutableStateOf(false) }

    var previewDoc by remember { mutableStateOf<DocumentEntity?>(null) }
    var openedFolder by remember { mutableStateOf<OpenedVaultFolder?>(null) }
    var confirmDeleteDoc by remember { mutableStateOf<DocumentEntity?>(null) }
    var showCalendarLogsDialog by rememberSaveable { mutableStateOf(false) }
    var showVehicleDialog by rememberSaveable { mutableStateOf(false) }
    var editingVehicle by remember { mutableStateOf<VehicleEntity?>(null) }
    var confirmRemoveVehicle by remember { mutableStateOf<VehicleEntity?>(null) }
    var showFolderEditorDialog by rememberSaveable { mutableStateOf(false) }
    var editingFolder by remember { mutableStateOf<VaultFolderEntity?>(null) }
    var moveFolderTargetDoc by remember { mutableStateOf<DocumentEntity?>(null) }
    var showInventoryExportDialog by rememberSaveable { mutableStateOf(false) }

    val openDocUploadModal: (DocumentEntity?, Boolean, Boolean) -> Unit = { editing, replaceMode, scanMode ->
        docFormEditingDoc = editing
        docFormReplaceMode = replaceMode
        docFormScannerMode = scanMode
        showDocFormModal = true
    }

    val executeConfirmedDelete: (DocumentEntity) -> Unit = { doc ->
        if (doc.isTrashed) {
            if (onPermanentlyDeleteDocument != null) {
                onPermanentlyDeleteDocument(doc)
            } else {
                onDeleteDocument(doc.id)
            }
        } else {
            if (onMoveDocumentToTrash != null) {
                onMoveDocumentToTrash(doc)
            } else {
                onDeleteDocument(doc.id)
            }
        }
    }

    val runSingleDownload: (DocumentEntity) -> Unit = { doc ->
        scope.launch {
            val outcome = withContext(Dispatchers.IO) {
                VaultFileManager.downloadSingleDocument(context, doc, userId)
            }
            when (outcome) {
                is VaultFileActionOutcome.Success -> {
                    onLogVaultActivity?.invoke("DOWNLOAD", doc.id, doc.title, doc.vehicleNumber, outcome.message)
                    postMessage(outcome.message)
                }
                is VaultFileActionOutcome.Error -> postMessage(outcome.message)
            }
        }
    }

    val runSingleShare: (DocumentEntity) -> Unit = { doc ->
        scope.launch {
            withContext(Dispatchers.IO) {
                VaultFileManager.ensureLocalFileAvailable(context, userId, doc)
            }
            when (val outcome = VaultFileManager.shareSingleDocument(context, doc, userId)) {
                is VaultFileActionOutcome.Success -> {
                    onLogVaultActivity?.invoke("SHARE", doc.id, doc.title, doc.vehicleNumber, "Shared single document")
                    postMessage(outcome.message)
                }
                is VaultFileActionOutcome.Error -> postMessage(outcome.message)
            }
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TvaTopHeader(
                title = stringResource(R.string.garage_vault_title),
                subtitle = stringResource(R.string.garage_vault_subtitle),
                onThemeClick = onThemeClick,
                onSignOutClick = onSignOut,
                onSignInClick = onSignIn
            )
        },
        floatingActionButton = {
            if (activeSection == "MAINTENANCE") {
                ExtendedFloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = tvaColors.accentAmber,
                    contentColor = tvaColors.onAccentAmber,
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text("Add Maintenance", fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("garage_fab_add")
                )
            }
        }
    ) { innerPadding ->
        val currentOpenedFolder = openedFolder
        if (activeSection == "DOCUMENTS" && currentOpenedFolder != null) {
            VaultFolderDetailContent(
                folder = currentOpenedFolder,
                userId = userId,
                allDocuments = documents,
                modifier = Modifier.padding(innerPadding),
                onBack = { openedFolder = null },
                onSaveDocument = { savedDoc ->
                    if (onSaveVaultDocument != null) {
                        onSaveVaultDocument(savedDoc, false)
                    } else {
                        onAddDocument(
                            savedDoc.title,
                            savedDoc.docType,
                            savedDoc.vehicleNumber,
                            savedDoc.expiryStatus,
                            savedDoc.imageUri.ifBlank { null }
                        )
                    }
                },
                onOpenFullUploadModal = { openDocUploadModal(null, false, false) },
                onPreviewDoc = { doc -> previewDoc = doc },
                onDownloadDoc = runSingleDownload,
                onShareDoc = runSingleShare,
                onEditDoc = { doc -> openDocUploadModal(doc, false, false) },
                onReplaceDoc = { doc -> openDocUploadModal(doc, true, false) },
                onMoveToFolderDoc = { doc -> moveFolderTargetDoc = doc },
                onRequestDeleteDoc = { doc -> confirmDeleteDoc = doc }
            )
        } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("garage_vault_lazy_column"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "garage_section_tabs") {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = activeSection == "DOCUMENTS",
                        onClick = { activeSection = "DOCUMENTS" },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        modifier = Modifier.testTag("garage_tab_documents")
                    ) {
                        Text(
                            "${stringResource(R.string.garage_tab_documents)} (${documents.size})",
                            maxLines = 1,
                            fontWeight = if (activeSection == "DOCUMENTS") FontWeight.Bold else FontWeight.Normal
                        )
                    }
                    SegmentedButton(
                        selected = activeSection == "MAINTENANCE",
                        onClick = { activeSection = "MAINTENANCE" },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        modifier = Modifier.testTag("garage_tab_maintenance")
                    ) {
                        Text(
                            "${stringResource(R.string.garage_tab_maintenance)} (${maintenanceLogs.size})",
                            maxLines = 1,
                            fontWeight = if (activeSection == "MAINTENANCE") FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }

            when (activeSection) {
                "DOCUMENTS" -> {
                    vaultDocumentLockerItems(
                        allDocuments = documents,
                        filteredDocuments = effectiveFilteredDocs,
                        vehicles = vehicles,
                        folders = vaultFolders,
                        metrics = effectiveMetrics,
                        reminderAlerts = effectiveAlerts,
                        filterState = effectiveFilter,
                        uploadState = vaultUploadState,
                        actionMessage = effectiveMessage,
                        showFiltersPanel = showFiltersPanel,
                        selectionMode = selectionMode,
                        selectedDocIds = selectedDocIds,
                        onToggleFiltersPanel = { showFiltersPanel = !showFiltersPanel },
                        onUpdateFilter = effectiveUpdateFilter,
                        onResetFilters = {
                            if (onResetVaultFilters != null) {
                                onResetVaultFilters()
                            } else {
                                localFilterState = VaultSearchFilterState(section = effectiveFilter.section)
                            }
                        },
                        onDismissMessage = {
                            localMessage = null
                            onDismissVaultMessage?.invoke()
                        },
                        onRetryOrDismissUpload = { onResetVaultUploadState?.invoke() },
                        onOpenUpload = { openDocUploadModal(null, false, false) },
                        onOpenScan = { openDocUploadModal(null, false, true) },
                        onOpenCalendarLogs = { showCalendarLogsDialog = true },
                        onOpenExportInventory = { showInventoryExportDialog = true },
                        onOpenAddVehicle = {
                            editingVehicle = null
                            showVehicleDialog = true
                        },
                        onEditVehicle = { veh ->
                            editingVehicle = veh
                            showVehicleDialog = true
                        },
                        onRequestRemoveVehicle = { veh ->
                            confirmRemoveVehicle = veh
                        },
                        onOpenCreateFolder = {
                            editingFolder = null
                            showFolderEditorDialog = true
                        },
                        onEditFolder = { fld ->
                            editingFolder = fld
                            showFolderEditorDialog = true
                        },
                        onDeleteFolder = { fld ->
                            onDeleteVaultFolder?.invoke(fld.id)
                        },
                        onToggleSelectionMode = {
                            selectionMode = !selectionMode
                            if (!selectionMode) selectedDocIds = emptySet()
                        },
                        onToggleDocSelection = { docId ->
                            selectedDocIds = if (selectedDocIds.contains(docId)) {
                                selectedDocIds - docId
                            } else {
                                selectedDocIds + docId
                            }
                        },
                        onSelectAllFiltered = {
                            selectedDocIds = effectiveFilteredDocs.map { it.id }.toSet()
                        },
                        onBatchDownloadZip = {
                            val chosen = effectiveFilteredDocs.filter { selectedDocIds.contains(it.id) }
                            scope.launch {
                                val outcome = withContext(Dispatchers.IO) {
                                    VaultFileManager.batchDownloadAsZip(context, chosen)
                                }
                                when (outcome) {
                                    is VaultFileActionOutcome.Success -> {
                                        onLogVaultActivity?.invoke(
                                            "DOWNLOAD",
                                            "",
                                            "Batch ZIP (${chosen.size} docs)",
                                            "",
                                            outcome.message
                                        )
                                        postMessage(outcome.message)
                                        selectionMode = false
                                        selectedDocIds = emptySet()
                                    }
                                    is VaultFileActionOutcome.Error -> postMessage(outcome.message)
                                }
                            }
                        },
                        onPreviewDoc = { doc -> previewDoc = doc },
                        onDownloadDoc = runSingleDownload,
                        onShareDoc = runSingleShare,
                        onEditDoc = { doc -> openDocUploadModal(doc, false, false) },
                        onReplaceDoc = { doc -> openDocUploadModal(doc, true, false) },
                        onMoveToFolderDoc = { doc -> moveFolderTargetDoc = doc },
                        onToggleFavourite = { doc -> onToggleDocumentFavourite?.invoke(doc) },
                        onTrashOrPermanentDelete = { doc -> confirmDeleteDoc = doc },
                        onRestoreDoc = { doc -> onRestoreDocumentFromTrash?.invoke(doc) },
                        onOpenFolder = { folderToOpen -> openedFolder = folderToOpen }
                    )
                }

                else -> {
                    if (maintenanceLogs.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Default.Build,
                                title = "No scheduled maintenance tasks",
                                tip = "Tap + to schedule 500-hr hydraulic filter changes, engine oil intervals, or EV coolant flushes."
                            )
                        }
                    } else {
                        items(maintenanceLogs, key = { it.id }) { item ->
                            MaintenanceTaskCard(
                                item = item,
                                currencyFormatter = currencyFormatter,
                                onToggle = { onToggleMaintenance(item) },
                                onDelete = { onDeleteMaintenance(item.id) }
                            )
                        }
                    }
                }
            }
        }
        }
    }

    if (showAddDialog && activeSection == "MAINTENANCE") {
        AddMaintenanceDialog(
            onDismiss = { showAddDialog = false },
            onSave = { vehicle, category, task, due, interval, cost ->
                onAddMaintenance(vehicle, category, task, due, interval, cost)
                showAddDialog = false
            }
        )
    }

    if (showEditProfileDialog) {
        val currentUser = remember { runCatching { Firebase.auth.currentUser }.getOrNull() }
        var editName by rememberSaveable { mutableStateOf(userProfile?.displayName?.ifBlank { currentUser?.displayName } ?: currentUser?.displayName ?: "") }
        var editEmail by rememberSaveable { mutableStateOf(userProfile?.email?.ifBlank { currentUser?.email } ?: currentUser?.email ?: "") }
        var editPhone by rememberSaveable { mutableStateOf(userProfile?.phoneNumber ?: "") }
        var editAccountType by rememberSaveable { mutableStateOf(userProfile?.accountType ?: "Vehicle / Machine Owner") }
        var editHub by rememberSaveable { mutableStateOf(userProfile?.selectedHub ?: "Mumbai Central & Western Hub") }

        AlertDialog(
            onDismissRequest = { showEditProfileDialog = false },
            title = {
                Text("Edit Profile & Account Type", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Full Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("edit_profile_name_input")
                    )
                    OutlinedTextField(
                        value = editPhone,
                        onValueChange = { editPhone = it },
                        label = { Text("Mobile Number") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth().testTag("edit_profile_phone_input")
                    )
                    OutlinedTextField(
                        value = editEmail,
                        onValueChange = { editEmail = it },
                        label = { Text("Email Address") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth().testTag("edit_profile_email_input")
                    )

                    Text(
                        text = "Account Type",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { editAccountType = "Vehicle / Machine Owner" },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = editAccountType == "Vehicle / Machine Owner",
                            onClick = { editAccountType = "Vehicle / Machine Owner" }
                        )
                        Text(
                            text = "Vehicle / Machine Owner",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { editAccountType = "Service Provider / Automotive Professional" },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = editAccountType == "Service Provider / Automotive Professional",
                            onClick = { editAccountType = "Service Provider / Automotive Professional" }
                        )
                        Text(
                            text = "Service Provider / Automotive Professional",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }

                    OutlinedTextField(
                        value = editHub,
                        onValueChange = { editHub = it },
                        label = { Text("Primary Location Hub") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateProfile?.invoke(
                            editName.trim(),
                            editEmail.trim(),
                            editPhone.trim(),
                            editAccountType,
                            editHub.trim()
                        )
                        showEditProfileDialog = false
                    },
                    modifier = Modifier.testTag("save_profile_button")
                ) {
                    Text("Save Changes")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditProfileDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showDocFormModal) {
        VaultDocumentFormDialog(
            userId = userId,
            vehicles = vehicles,
            folders = vaultFolders,
            existingDocuments = documents,
            editingDocument = docFormEditingDoc,
            initialFolderContext = if (docFormEditingDoc == null) openedFolder else null,
            isReplaceFileMode = docFormReplaceMode,
            startInScannerMode = docFormScannerMode,
            aiExtractionState = vaultAiExtractionState,
            onRunAiExtraction = { bmp, path, mime, authChecked, forceRefresh ->
                onExtractDocumentAi?.invoke(bmp, path, mime, authChecked, forceRefresh)
            },
            onClearAiExtraction = { onClearDocumentAi?.invoke() },
            onSaveDocument = { savedDoc, isReplacement ->
                if (onSaveVaultDocument != null) {
                    onSaveVaultDocument(savedDoc, isReplacement)
                } else {
                    onAddDocument(
                        savedDoc.title,
                        savedDoc.docType,
                        savedDoc.vehicleNumber,
                        savedDoc.expiryStatus,
                        savedDoc.imageUri.ifBlank { null }
                    )
                }
                showDocFormModal = false
                docFormEditingDoc = null
            },
            onDismiss = {
                onClearDocumentAi?.invoke()
                showDocFormModal = false
                docFormEditingDoc = null
            }
        )
    }

    previewDoc?.let { docToPreview ->
        VaultDocumentPreviewDialog(
            doc = docToPreview,
            onDismiss = { previewDoc = null },
            onDownload = runSingleDownload,
            onShare = runSingleShare,
            onEdit = { d ->
                previewDoc = null
                openDocUploadModal(d, false, false)
            },
            onReplace = { d ->
                previewDoc = null
                openDocUploadModal(d, true, false)
            },
            onMoveToTrash = { d ->
                previewDoc = null
                confirmDeleteDoc = d
            }
        )
    }

    confirmDeleteDoc?.let { docToDelete ->
        VaultDeleteConfirmationDialog(
            doc = docToDelete,
            onConfirmDelete = { confirmed ->
                executeConfirmedDelete(confirmed)
                confirmDeleteDoc = null
            },
            onDismiss = { confirmDeleteDoc = null }
        )
    }

    if (showCalendarLogsDialog) {
        VaultExpiryCalendarAndLogsDialog(
            documents = documents,
            alerts = effectiveAlerts,
            logs = vaultLogs,
            reminderPrefs = vaultReminderPrefs,
            metrics = effectiveMetrics,
            onSaveReminderPrefs = { days, enabled ->
                onSaveVaultReminderPrefs?.invoke(days, enabled)
            },
            onSelectDocument = { selected ->
                showCalendarLogsDialog = false
                previewDoc = selected
            },
            onPostMessage = postMessage,
            onDismiss = { showCalendarLogsDialog = false }
        )
    }

    if (showVehicleDialog) {
        VaultVehicleProfileDialog(
            editingVehicle = editingVehicle,
            onDismiss = {
                showVehicleDialog = false
                editingVehicle = null
            },
            onSave = { savedVehicle ->
                onSaveVehicleProfile?.invoke(savedVehicle)
                showVehicleDialog = false
                editingVehicle = null
            }
        )
    }

    confirmRemoveVehicle?.let { vehToRemove ->
        AlertDialog(
            onDismissRequest = { confirmRemoveVehicle = null },
            title = { Text("Remove Vehicle Folder?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Remove '${vehToRemove.name}' (${vehToRemove.registrationNumber}) from Vehicle Folders?\n\n" +
                        "All documents linked to this vehicle will be safely preserved in All Documents."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRemoveVehicleKeepDocuments?.invoke(vehToRemove.id)
                        confirmRemoveVehicle = null
                    },
                    modifier = Modifier.testTag("vault_confirm_remove_vehicle_btn")
                ) {
                    Text("Remove Vehicle")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmRemoveVehicle = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showFolderEditorDialog) {
        VaultFolderEditorDialog(
            editingFolder = editingFolder,
            onDismiss = {
                showFolderEditorDialog = false
                editingFolder = null
            },
            onSave = { savedFolder ->
                onSaveVaultFolder?.invoke(savedFolder)
                showFolderEditorDialog = false
                editingFolder = null
            }
        )
    }

    moveFolderTargetDoc?.let { targetDoc ->
        AlertDialog(
            onDismissRequest = { moveFolderTargetDoc = null },
            title = { Text("Move to Folder", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Choose a folder for '${targetDoc.title}':",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (targetDoc.folderId.isBlank()) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSaveVaultDocument?.invoke(targetDoc.copy(folderId = ""), false)
                                moveFolderTargetDoc = null
                            }
                    ) {
                        Text(
                            text = "No Folder (Unassigned)",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                    VaultBuiltInFolders.categoryFolders.forEach { catFolder ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (targetDoc.folderId == catFolder.folderKey) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSaveVaultDocument?.invoke(
                                        targetDoc.copy(
                                            folderId = catFolder.folderKey,
                                            vehicleType = catFolder.vehicleType.id
                                        ),
                                        false
                                    )
                                    moveFolderTargetDoc = null
                                }
                        ) {
                            Text(
                                text = catFolder.displayName,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                    vaultFolders.forEach { fld ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (targetDoc.folderId == fld.id) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSaveVaultDocument?.invoke(targetDoc.copy(folderId = fld.id), false)
                                    moveFolderTargetDoc = null
                                }
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Folder, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(fld.name, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { moveFolderTargetDoc = null }) { Text("Close") }
            }
        )
    }

    if (showInventoryExportDialog) {
        VaultInventoryExportDialog(
            vehicles = vehicles,
            documents = documents,
            onLogExport = { reg, details ->
                onLogVaultActivity?.invoke("EXPORT", "", "Inventory Summary PDF", reg, details)
            },
            onPostMessage = postMessage,
            onDismiss = { showInventoryExportDialog = false }
        )
    }

    if (showSecurityLinkingDialog) {
        AccountSecurityAndLinkingDialog(
            userProfile = userProfile,
            onDismiss = { showSecurityLinkingDialog = false }
        )
    }

    if (showLanguageSelectorDialog) {
        LanguageSelectorDialog(
            selectedLanguage = languageController.currentLanguage,
            onSelectLanguage = { lang -> languageController.onLanguageChange(lang) },
            onDismiss = { showLanguageSelectorDialog = false }
        )
    }
}

@Composable
private fun MaintenanceTaskCard(
    item: MaintenanceEntity,
    currencyFormatter: NumberFormat,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlassSurface(shape = RoundedCornerShape(14.dp))
            .testTag("maintenance_card_${item.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = item.isCompleted,
                onCheckedChange = { onToggle() },
                modifier = Modifier.testTag("toggle_maintenance_${item.id}")
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.taskTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    textDecoration = if (item.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                )
                Text(
                    text = "${item.vehicleName} • ${item.intervalHoursOrKm}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Due: ${item.dueSchedule} • Est. ₹${currencyFormatter.format(item.estimatedCostInr)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_maintenance_${item.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete maintenance reminder",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun AddMaintenanceDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, Int) -> Unit
) {
    var vehicleName by rememberSaveable { mutableStateOf("JCB 3DX Super") }
    var taskTitle by rememberSaveable { mutableStateOf("") }
    var interval by rememberSaveable { mutableStateOf("Every 500 Hours") }
    var dueSchedule by rememberSaveable { mutableStateOf("Next 40 Operating Hours") }
    var costText by rememberSaveable { mutableStateOf("6500") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Schedule Maintenance") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = vehicleName,
                    onValueChange = { vehicleName = it },
                    label = { Text("Vehicle / Machine") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = taskTitle,
                    onValueChange = { taskTitle = it },
                    label = { Text("Service Task") },
                    placeholder = { Text("Hydraulic Return Filter & Oil") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("maint_task_input")
                )
                OutlinedTextField(
                    value = interval,
                    onValueChange = { interval = it },
                    label = { Text("Interval (Hours / km)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = dueSchedule,
                    onValueChange = { dueSchedule = it },
                    label = { Text("Due Schedule") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = costText,
                    onValueChange = { costText = it.filter(Char::isDigit) },
                    label = { Text("Estimated Cost (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        vehicleName.ifBlank { "Fleet Unit" },
                        "Preventive PM",
                        taskTitle.ifBlank { "Scheduled Preventive Service" },
                        dueSchedule.ifBlank { "Upcoming" },
                        interval.ifBlank { "500 Hours" },
                        costText.toIntOrNull() ?: 0
                    )
                },
                modifier = Modifier.testTag("maint_save_button")
            ) {
                Text("Add Reminder")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
