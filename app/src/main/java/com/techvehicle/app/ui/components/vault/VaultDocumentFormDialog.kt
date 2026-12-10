package com.techvehicle.app.ui.components.vault

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.techvehicle.app.data.local.DocumentEntity
import com.techvehicle.app.data.local.VaultFolderEntity
import com.techvehicle.app.data.local.VehicleEntity
import com.techvehicle.app.data.model.VaultAiExtractionState
import com.techvehicle.app.data.model.VaultCategoryCatalog
import com.techvehicle.app.data.model.VaultVehicleType
import com.techvehicle.app.data.vault.VaultFileManager
import com.techvehicle.app.data.vault.VaultPreparedFile
import com.techvehicle.app.data.vision.CropAspectPreset
import com.techvehicle.app.data.vision.VisionImageUtils
import com.techvehicle.app.ui.theme.LocalTvaColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDate
import java.util.UUID

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VaultDocumentFormDialog(
    userId: String,
    vehicles: List<VehicleEntity>,
    folders: List<VaultFolderEntity>,
    existingDocuments: List<DocumentEntity>,
    editingDocument: DocumentEntity? = null,
    initialFolderContext: OpenedVaultFolder? = null,
    isReplaceFileMode: Boolean = false,
    startInScannerMode: Boolean = false,
    aiExtractionState: VaultAiExtractionState = VaultAiExtractionState.Idle,
    onRunAiExtraction: (bitmap: Bitmap?, filePath: String, mimeType: String, userAuthorized: Boolean, forceRefreshAppCheck: Boolean) -> Unit,
    onClearAiExtraction: () -> Unit,
    onSaveDocument: (doc: DocumentEntity, isReplacement: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val tvaColors = LocalTvaColors.current

    val initialVehicle = remember(editingDocument, initialFolderContext, vehicles) {
        when {
            editingDocument != null -> vehicles.firstOrNull {
                it.id == editingDocument.vehicleId ||
                    (editingDocument.vehicleNumber.isNotBlank() && it.registrationNumber.equals(editingDocument.vehicleNumber, ignoreCase = true))
            }
            initialFolderContext is OpenedVaultFolder.VehicleFolder -> initialFolderContext.vehicle
            initialFolderContext != null -> null
            else -> vehicles.firstOrNull()
        }
    }

    var selectedVehicleId by rememberSaveable {
        mutableStateOf(
            editingDocument?.vehicleId
                ?: (initialFolderContext as? OpenedVaultFolder.VehicleFolder)?.vehicle?.id
                ?: initialVehicle?.id.orEmpty()
        )
    }
    var selectedVehicleType by rememberSaveable {
        mutableStateOf(
            when {
                editingDocument != null -> VaultVehicleType.fromId(editingDocument.vehicleType)
                initialFolderContext is OpenedVaultFolder.CategoryFolder -> initialFolderContext.vehicleType
                initialFolderContext is OpenedVaultFolder.VehicleFolder -> VaultVehicleType.fromId(initialFolderContext.vehicle.vehicleType)
                initialFolderContext is OpenedVaultFolder.CustomFolder -> VaultVehicleType.OTHER
                initialFolderContext is OpenedVaultFolder.LegacyRegFolder -> VaultVehicleType.OTHER
                else -> VaultVehicleType.fromId(initialVehicle?.vehicleType ?: "CAR")
            }
        )
    }
    var vehicleNumber by rememberSaveable {
        mutableStateOf(
            editingDocument?.vehicleNumber
                ?: when (initialFolderContext) {
                    is OpenedVaultFolder.VehicleFolder -> initialFolderContext.vehicle.registrationNumber
                    is OpenedVaultFolder.LegacyRegFolder -> initialFolderContext.registrationNumber
                    is OpenedVaultFolder.CategoryFolder -> initialFolderContext.displayName.uppercase()
                    is OpenedVaultFolder.CustomFolder -> initialFolderContext.displayName.uppercase().take(60)
                    null -> initialVehicle?.registrationNumber.orEmpty()
                }
        )
    }
    var vehicleName by rememberSaveable {
        mutableStateOf(
            editingDocument?.vehicleName
                ?: when (initialFolderContext) {
                    is OpenedVaultFolder.VehicleFolder -> initialFolderContext.vehicle.name
                    is OpenedVaultFolder.CategoryFolder -> initialFolderContext.displayName
                    is OpenedVaultFolder.CustomFolder -> initialFolderContext.displayName
                    is OpenedVaultFolder.LegacyRegFolder -> initialFolderContext.registrationNumber
                    null -> initialVehicle?.name.orEmpty()
                }
        )
    }

    val availableCategories = remember(selectedVehicleType, initialVehicle) {
        VaultCategoryCatalog.categoriesFor(selectedVehicleType, initialVehicle?.fuelType.orEmpty())
    }
    var selectedCategory by rememberSaveable {
        mutableStateOf(
            editingDocument?.let { VaultCategoryCatalog.resolveDisplayCategory(it) }
                ?: availableCategories.firstOrNull()
                ?: "Registration Certificate (RC)"
        )
    }
    var customCategory by rememberSaveable { mutableStateOf(editingDocument?.customCategory.orEmpty()) }
    var title by rememberSaveable { mutableStateOf(editingDocument?.title.orEmpty()) }
    var documentNumber by rememberSaveable { mutableStateOf(editingDocument?.documentNumber.orEmpty()) }
    var issueDate by rememberSaveable { mutableStateOf(editingDocument?.issueDate.orEmpty()) }
    var expiryDate by rememberSaveable { mutableStateOf(editingDocument?.expiryDate.orEmpty()) }
    var issuingAuthority by rememberSaveable { mutableStateOf(editingDocument?.issuingAuthority.orEmpty()) }
    var description by rememberSaveable { mutableStateOf(editingDocument?.description.orEmpty()) }
    var selectedFolderId by rememberSaveable {
        mutableStateOf(
            editingDocument?.folderId
                ?: when (initialFolderContext) {
                    is OpenedVaultFolder.CategoryFolder -> initialFolderContext.folderKey
                    is OpenedVaultFolder.CustomFolder -> initialFolderContext.folder.id
                    else -> ""
                }
        )
    }
    var reminderDays by remember {
        mutableStateOf((editingDocument?.reminderOffsets ?: listOf(30, 15, 7, 1)).toSet())
    }

    // File / Scan state
    var preparedFile by remember {
        mutableStateOf(
            editingDocument?.takeIf { !isReplaceFileMode && (it.localFilePath.isNotBlank() || it.fileName.isNotBlank()) }?.let {
                VaultPreparedFile(
                    localFilePath = it.localFilePath,
                    fileName = it.fileName,
                    mimeType = it.mimeType,
                    fileExtension = it.fileExtension,
                    fileSizeBytes = it.fileSizeBytes,
                    pageCount = it.pageCount.coerceAtLeast(1),
                    contentHash = it.contentHash,
                    thumbnailBase64 = it.thumbnailBase64
                )
            }
        )
    }
    var imageUriFallback by rememberSaveable { mutableStateOf(editingDocument?.imageUri.orEmpty()) }
    var singlePreviewBitmap by remember { mutableStateOf<Bitmap?>(null) }
    val scanPages = remember { mutableStateListOf<Bitmap>() }
    var enhanceScan by rememberSaveable { mutableStateOf(startInScannerMode) }

    var isProcessingFile by remember { mutableStateOf(false) }
    var fileProgress by remember { mutableFloatStateOf(0f) }
    var fileError by remember { mutableStateOf<String?>(null) }
    var formValidationError by remember { mutableStateOf<String?>(null) }

    // Duplicate detection & optional AI consent states
    var duplicateCandidate by remember { mutableStateOf<DocumentEntity?>(null) }
    var allowDuplicateSave by remember { mutableStateOf(false) }
    var aiUserAuthorized by rememberSaveable { mutableStateOf(false) }
    var aiApplied by rememberSaveable { mutableStateOf(editingDocument?.aiExtracted == true) }

    var pendingCameraTempFile by remember { mutableStateOf<File?>(null) }
    var targetCameraForMultiScan by remember { mutableStateOf(startInScannerMode) }
    var showMoreOptions by rememberSaveable {
        mutableStateOf(
            editingDocument != null && (
                editingDocument.documentNumber.isNotBlank() ||
                    editingDocument.issueDate.isNotBlank() ||
                    editingDocument.issuingAuthority.isNotBlank() ||
                    editingDocument.description.isNotBlank()
                )
        )
    }
    val draftDocId = remember {
        editingDocument?.id?.takeIf { it.isNotBlank() } ?: "doc_${UUID.randomUUID().toString().replace("-", "").take(18)}"
    }

    fun processImportedFile(uri: Uri) {
        fileError = null
        isProcessingFile = true
        fileProgress = 0.1f
        scope.launch {
            val outcome = withContext(Dispatchers.IO) {
                VaultFileManager.prepareImportedUri(
                    context = context,
                    userId = userId,
                    docId = draftDocId,
                    sourceUri = uri,
                    onProgress = { p -> fileProgress = p }
                )
            }
            isProcessingFile = false
            outcome.onSuccess { prep ->
                preparedFile = prep
                imageUriFallback = ""
                if (prep.mimeType.startsWith("image/")) {
                    singlePreviewBitmap = BitmapFactory.decodeFile(prep.localFilePath)
                } else {
                    singlePreviewBitmap = null
                }
                if (title.isBlank()) {
                    title = prep.fileName.substringBeforeLast('.').replace('_', ' ').take(80)
                }
                val dup = VaultFileManager.computeDuplicateCandidate(
                    docs = existingDocuments,
                    contentHash = prep.contentHash,
                    excludeDocId = editingDocument?.id.orEmpty()
                )
                duplicateCandidate = dup
                allowDuplicateSave = false
            }.onFailure { err ->
                fileError = err.localizedMessage ?: "Failed to attach file."
            }
        }
    }

    fun processSingleBitmap(bmp: Bitmap) {
        fileError = null
        isProcessingFile = true
        fileProgress = 0.2f
        scope.launch {
            val res = withContext(Dispatchers.IO) {
                VaultFileManager.prepareSingleBitmapFile(
                    context = context,
                    userId = userId,
                    docId = draftDocId,
                    bitmap = bmp,
                    preferredName = "${selectedCategory.take(20)}.jpg",
                    enhanceScan = enhanceScan,
                    onProgress = { p -> fileProgress = p }
                )
            }
            isProcessingFile = false
            res.onSuccess { prep ->
                preparedFile = prep
                singlePreviewBitmap = BitmapFactory.decodeFile(prep.localFilePath) ?: bmp
                duplicateCandidate = VaultFileManager.computeDuplicateCandidate(
                    docs = existingDocuments,
                    contentHash = prep.contentHash,
                    excludeDocId = editingDocument?.id.orEmpty()
                )
                allowDuplicateSave = false
            }.onFailure { err ->
                fileError = err.localizedMessage ?: "Unable to process scanned image."
            }
        }
    }

    val openDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            processImportedFile(uri)
        }
    }

    val openAnyFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            processImportedFile(uri)
        }
    }

    val galleryImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val bmp = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
                }
                if (targetCameraForMultiScan && bmp != null) {
                    scanPages.add(bmp)
                } else {
                    processImportedFile(uri)
                }
            }
        }
    }

    fun launchFilePicker() {
        try {
            openDocumentLauncher.launch(
                arrayOf(
                    "application/pdf",
                    "image/*",
                    "application/msword",
                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                    "text/plain",
                    "*/*"
                )
            )
        } catch (_: Exception) {
            try {
                openAnyFileLauncher.launch("*/*")
            } catch (ex: Exception) {
                fileError = "Could not open file manager: ${ex.localizedMessage}"
            }
        }
    }

    fun launchGalleryPicker() {
        try {
            galleryImageLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        } catch (_: Exception) {
            try {
                openAnyFileLauncher.launch("image/*")
            } catch (ex: Exception) {
                fileError = "Could not open photo gallery: ${ex.localizedMessage}"
            }
        }
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val temp = pendingCameraTempFile
        if (success && temp != null && temp.exists()) {
            scope.launch {
                val bmp = withContext(Dispatchers.IO) { BitmapFactory.decodeFile(temp.absolutePath) }
                temp.delete()
                if (bmp != null) {
                    if (targetCameraForMultiScan) {
                        scanPages.add(bmp)
                    } else {
                        processSingleBitmap(bmp)
                    }
                } else {
                    fileError = "Captured camera image could not be decoded."
                }
            }
        } else {
            temp?.delete()
        }
    }

    fun launchCamera(multiPage: Boolean) {
        targetCameraForMultiScan = multiPage
        val cacheDir = File(context.cacheDir, "vault_cam").apply { mkdirs() }
        val tmp = File(cacheDir, "cam_${System.currentTimeMillis()}.jpg")
        pendingCameraTempFile = tmp
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", tmp)
        takePictureLauncher.launch(uri)
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchCamera(targetCameraForMultiScan)
        } else {
            fileError = "Camera permission is required to capture document photos. You can still pick from Gallery or PDF."
        }
    }

    fun requestCamera(multiPage: Boolean) {
        targetCameraForMultiScan = multiPage
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
        if (granted) {
            launchCamera(multiPage)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Dialog(
        onDismissRequest = {
            onClearAiExtraction()
            onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .widthIn(max = 660.dp)
                .testTag("vault_document_form_dialog"),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when {
                            isReplaceFileMode -> "Replace Document File"
                            editingDocument != null -> "Edit Document"
                            startInScannerMode -> "Scan Document"
                            else -> "Upload Document"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(
                        onClick = {
                            onClearAiExtraction()
                            onDismiss()
                        },
                        modifier = Modifier.size(40.dp).minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close", modifier = Modifier.size(20.dp))
                    }
                }

                // Compact Upload & Scanner Controls
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            item {
                                Button(
                                    onClick = { launchFilePicker() },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .heightIn(min = 36.dp)
                                        .minimumInteractiveComponentSize()
                                        .testTag("vault_pick_file_button")
                                ) {
                                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("File / PDF", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                                }
                            }
                            item {
                                Button(
                                    onClick = {
                                        targetCameraForMultiScan = false
                                        launchGalleryPicker()
                                    },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .heightIn(min = 36.dp)
                                        .minimumInteractiveComponentSize()
                                        .testTag("vault_pick_gallery_button")
                                ) {
                                    Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Gallery", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                                }
                            }
                            item {
                                Button(
                                    onClick = { requestCamera(multiPage = false) },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .heightIn(min = 36.dp)
                                        .minimumInteractiveComponentSize()
                                        .testTag("vault_camera_capture_button")
                                ) {
                                    Icon(Icons.Default.AddAPhoto, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Camera", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                                }
                            }
                            item {
                                OutlinedButton(
                                    onClick = { requestCamera(multiPage = true) },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .heightIn(min = 36.dp)
                                        .minimumInteractiveComponentSize()
                                        .testTag("vault_multiscan_add_page_button")
                                ) {
                                    Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("+Scan", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                                }
                            }
                        }

                        if (scanPages.isNotEmpty() || startInScannerMode || singlePreviewBitmap != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Enhance scan contrast",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f)
                                )
                                Switch(
                                    checked = enhanceScan,
                                    onCheckedChange = { enhanceScan = it }
                                )
                            }
                        }

                        // Multi-Page Scan Queue
                        if (scanPages.isNotEmpty() || startInScannerMode) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Scanned Pages Queue (${scanPages.size})",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    TextButton(
                                        onClick = {
                                            targetCameraForMultiScan = true
                                            galleryImageLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        }
                                    ) {
                                        Text("+ Page from Gallery")
                                    }
                                }
                                if (scanPages.isNotEmpty()) {
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        itemsIndexed(scanPages) { idx, bmp ->
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Image(
                                                    bitmap = bmp.asImageBitmap(),
                                                    contentDescription = "Page ${idx + 1}",
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier
                                                        .size(72.dp, 92.dp)
                                                        .clip(RoundedCornerShape(8.dp))
                                                )
                                                Row {
                                                    IconButton(
                                                        onClick = {
                                                            scanPages[idx] = VisionImageUtils.rotateBitmap90(bmp, true)
                                                        },
                                                        modifier = Modifier.size(28.dp)
                                                    ) {
                                                        Icon(Icons.AutoMirrored.Filled.RotateRight, contentDescription = "Rotate page", modifier = Modifier.size(16.dp))
                                                    }
                                                    IconButton(
                                                        onClick = { scanPages.removeAt(idx) },
                                                        modifier = Modifier.size(28.dp)
                                                    ) {
                                                        Icon(Icons.Default.Delete, contentDescription = "Remove page", modifier = Modifier.size(16.dp))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    Button(
                                        onClick = {
                                            fileError = null
                                            isProcessingFile = true
                                            fileProgress = 0.15f
                                            scope.launch {
                                                val res = withContext(Dispatchers.IO) {
                                                    VaultFileManager.buildMultiPagePdfFromBitmaps(
                                                        context = context,
                                                        userId = userId,
                                                        docId = draftDocId,
                                                        pages = scanPages.toList(),
                                                        preferredTitle = title.ifBlank { selectedCategory },
                                                        enhancePages = enhanceScan,
                                                        onProgress = { p -> fileProgress = p }
                                                    )
                                                }
                                                isProcessingFile = false
                                                res.onSuccess { prep ->
                                                    preparedFile = prep
                                                    singlePreviewBitmap = null
                                                    duplicateCandidate = VaultFileManager.computeDuplicateCandidate(
                                                        docs = existingDocuments,
                                                        contentHash = prep.contentHash,
                                                        excludeDocId = editingDocument?.id.orEmpty()
                                                    )
                                                    allowDuplicateSave = false
                                                }.onFailure { err ->
                                                    fileError = err.localizedMessage ?: "Failed to generate scanned PDF."
                                                }
                                            }
                                        },
                                        modifier = Modifier.testTag("vault_build_multipage_pdf_button")
                                    ) {
                                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Combine ${scanPages.size} Page(s) into PDF")
                                    }
                                }
                            }
                        }

                        if (isProcessingFile) {
                            LinearProgressIndicator(progress = { fileProgress }, modifier = Modifier.fillMaxWidth())
                            Text("Preparing file securely...", style = MaterialTheme.typography.bodySmall)
                        }

                        if (fileError != null) {
                            Surface(color = tvaColors.dangerSoft, shape = RoundedCornerShape(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = fileError ?: "",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = tvaColors.danger,
                                        modifier = Modifier.weight(1f)
                                    )
                                    TextButton(onClick = { fileError = null }) { Text("Dismiss") }
                                }
                            }
                        }

                        // Single-image rotate / crop tools
                        if (singlePreviewBitmap != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Image(
                                    bitmap = singlePreviewBitmap!!.asImageBitmap(),
                                    contentDescription = "Document image preview",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(60.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                                OutlinedButton(onClick = {
                                    singlePreviewBitmap?.let { bmp ->
                                        processSingleBitmap(VisionImageUtils.rotateBitmap90(bmp, true))
                                    }
                                }) {
                                    Icon(Icons.AutoMirrored.Filled.RotateRight, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Rotate")
                                }
                                OutlinedButton(onClick = {
                                    singlePreviewBitmap?.let { bmp ->
                                        processSingleBitmap(VisionImageUtils.applyCropPreset(bmp, CropAspectPreset.ZOOM_DETAIL))
                                    }
                                }) {
                                    Icon(Icons.Default.Crop, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Crop")
                                }
                            }
                        }

                        // Attached summary badge
                        preparedFile?.let { prep ->
                            Surface(color = tvaColors.successSoft, shape = RoundedCornerShape(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = tvaColors.success, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "${prep.fileName} (${prep.fileExtension.uppercase()}, ${prep.pageCount}p)",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        // Duplicate file notice
                        duplicateCandidate?.let { dup ->
                            if (!allowDuplicateSave) {
                                Surface(color = tvaColors.warningSoft, shape = RoundedCornerShape(10.dp)) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Warning, contentDescription = null, tint = tvaColors.warning, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = "Possible duplicate of '${dup.title}' (${dup.vehicleNumber}).",
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            TextButton(onClick = { allowDuplicateSave = true }) { Text("Save Anyway") }
                                            TextButton(onClick = {
                                                preparedFile = null
                                                duplicateCandidate = null
                                            }) { Text("Discard File") }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Optional User-Authorized Gemini AI Metadata Extraction (shown when expanded or active)
                val canExtractWithAi = singlePreviewBitmap != null ||
                    (preparedFile?.localFilePath?.isNotBlank() == true &&
                        preparedFile?.mimeType in setOf("application/pdf", "image/jpeg", "image/png", "image/webp"))

                if (!isReplaceFileMode) {
                    // Vehicle Selector & Category Section (compact horizontal rows)
                    if (vehicles.isNotEmpty()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(vehicles, key = { it.id }) { veh ->
                                FilterChip(
                                    selected = selectedVehicleId == veh.id,
                                    onClick = {
                                        selectedVehicleId = veh.id
                                        selectedVehicleType = VaultVehicleType.fromId(veh.vehicleType)
                                        vehicleName = veh.name
                                        if (veh.registrationNumber.isNotBlank()) {
                                            vehicleNumber = veh.registrationNumber
                                        }
                                    },
                                    label = { Text("${veh.name} (${veh.registrationNumber})", maxLines = 1) }
                                )
                            }
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(availableCategories) { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = {
                                    selectedCategory = cat
                                    if (title.isBlank() && cat != VaultCategoryCatalog.CUSTOM_CATEGORY_LABEL) {
                                        title = cat
                                    }
                                },
                                label = { Text(cat, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                            )
                        }
                    }

                    if (selectedCategory == VaultCategoryCatalog.CUSTOM_CATEGORY_LABEL) {
                        OutlinedTextField(
                            value = customCategory,
                            onValueChange = { customCategory = it },
                            label = { Text("Custom Category Name *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Document Title *") },
                        placeholder = { Text("e.g., Comprehensive Policy FY 2026-27") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("vault_doc_title_input")
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = vehicleNumber,
                            onValueChange = { vehicleNumber = it.uppercase() },
                            label = { Text("Vehicle Reg No *") },
                            placeholder = { Text("MH-14-EA-9821") },
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("vault_doc_reg_input")
                        )
                        OutlinedTextField(
                            value = expiryDate,
                            onValueChange = { expiryDate = it },
                            label = { Text("Expiry Date") },
                            placeholder = { Text("YYYY-MM-DD") },
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("vault_doc_expiry_input")
                        )
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(
                            listOf(
                                "+6M" to LocalDate.now().plusMonths(6).toString(),
                                "+1Y" to LocalDate.now().plusYears(1).toString(),
                                "+5Y" to LocalDate.now().plusYears(5).toString(),
                                "No Expiry" to ""
                            )
                        ) { (label, valIso) ->
                            FilterChip(
                                selected = (valIso.isBlank() && expiryDate.isBlank()) || expiryDate == valIso,
                                onClick = { expiryDate = valIso },
                                label = { Text(label) }
                            )
                        }
                    }

                    // More Options toggle for secondary fields & optional AI assist
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showMoreOptions = !showMoreOptions }
                            .testTag("vault_more_options_toggle"),
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "More Options (Doc No, Folder, Notes, Alerts)",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = if (showMoreOptions) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = if (showMoreOptions) "Collapse options" else "Expand options",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    if (showMoreOptions || aiExtractionState !is VaultAiExtractionState.Idle) {
                        if (canExtractWithAi) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f)),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().clickable { aiUserAuthorized = !aiUserAuthorized },
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Checkbox(checked = aiUserAuthorized, onCheckedChange = { aiUserAuthorized = it })
                                        Text(
                                            text = "Use Gemini AI to auto-fill fields (review required)",
                                            style = MaterialTheme.typography.bodySmall,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    Button(
                                        enabled = aiUserAuthorized && aiExtractionState !is VaultAiExtractionState.Extracting,
                                        onClick = {
                                            onRunAiExtraction(
                                                singlePreviewBitmap,
                                                preparedFile?.localFilePath.orEmpty(),
                                                preparedFile?.mimeType ?: "image/jpeg",
                                                aiUserAuthorized,
                                                false
                                            )
                                        },
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        modifier = Modifier.testTag("vault_ai_extract_button")
                                    ) {
                                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Extract Fields", style = MaterialTheme.typography.labelMedium)
                                    }

                                    when (aiExtractionState) {
                                        is VaultAiExtractionState.Extracting -> {
                                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                                            Text(aiExtractionState.message, style = MaterialTheme.typography.bodySmall)
                                        }
                                        is VaultAiExtractionState.Error -> {
                                            Text(aiExtractionState.message, style = MaterialTheme.typography.bodySmall, color = tvaColors.danger)
                                            TextButton(onClick = {
                                                onRunAiExtraction(
                                                    singlePreviewBitmap,
                                                    preparedFile?.localFilePath.orEmpty(),
                                                    preparedFile?.mimeType ?: "image/jpeg",
                                                    aiUserAuthorized,
                                                    true
                                                )
                                            }) {
                                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Retry")
                                            }
                                        }
                                        is VaultAiExtractionState.ReviewReady -> {
                                            val ex = aiExtractionState.extracted
                                            Surface(color = tvaColors.infoBlueSoft, shape = RoundedCornerShape(10.dp)) {
                                                Column(
                                                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Text("AI Suggestions Ready:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                                    if (ex.documentType.isNotBlank()) Text("• Category: ${ex.documentType}", style = MaterialTheme.typography.bodySmall)
                                                    if (ex.vehicleRegistrationNumber.isNotBlank()) Text("• Reg No: ${ex.vehicleRegistrationNumber}", style = MaterialTheme.typography.bodySmall)
                                                    if (ex.issueDate.isNotBlank()) Text("• Issue Date: ${ex.issueDate}", style = MaterialTheme.typography.bodySmall)
                                                    if (ex.expiryDate.isNotBlank()) Text("• Expiry Date: ${ex.expiryDate}", style = MaterialTheme.typography.bodySmall)
                                                    if (ex.issuingAuthority.isNotBlank()) Text("• Authority: ${ex.issuingAuthority}", style = MaterialTheme.typography.bodySmall)
                                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                        Button(
                                                            onClick = {
                                                                if (ex.documentType.isNotBlank()) {
                                                                    val matched = availableCategories.firstOrNull {
                                                                        it.contains(ex.documentType, ignoreCase = true)
                                                                    }
                                                                    if (matched != null) {
                                                                        selectedCategory = matched
                                                                    } else {
                                                                        selectedCategory = VaultCategoryCatalog.CUSTOM_CATEGORY_LABEL
                                                                        customCategory = ex.documentType
                                                                    }
                                                                    if (title.isBlank()) title = ex.documentType
                                                                }
                                                                if (ex.vehicleRegistrationNumber.isNotBlank()) vehicleNumber = ex.vehicleRegistrationNumber
                                                                if (ex.issueDate.isNotBlank()) issueDate = ex.issueDate
                                                                if (ex.expiryDate.isNotBlank()) expiryDate = ex.expiryDate
                                                                if (ex.issuingAuthority.isNotBlank()) issuingAuthority = ex.issuingAuthority
                                                                aiApplied = true
                                                            },
                                                            modifier = Modifier.testTag("vault_apply_ai_suggestions_button")
                                                        ) {
                                                            Text("Apply")
                                                        }
                                                        TextButton(onClick = onClearAiExtraction) { Text("Dismiss") }
                                                    }
                                                }
                                            }
                                        }
                                        VaultAiExtractionState.Idle -> Unit
                                    }
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = documentNumber,
                                onValueChange = { documentNumber = it },
                                label = { Text("Doc / Policy No") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = issueDate,
                                onValueChange = { issueDate = it },
                                label = { Text("Issue Date") },
                                placeholder = { Text("YYYY-MM-DD") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        OutlinedTextField(
                            value = issuingAuthority,
                            onValueChange = { issuingAuthority = it },
                            label = { Text("Issuing Authority / Insurer") },
                            placeholder = { Text("e.g., RTO Pune / HDFC ERGO") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (folders.isNotEmpty()) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                item {
                                    FilterChip(
                                        selected = selectedFolderId.isBlank(),
                                        onClick = { selectedFolderId = "" },
                                        label = { Text("No Folder") }
                                    )
                                }
                                items(folders, key = { it.id }) { fld ->
                                    FilterChip(
                                        selected = selectedFolderId == fld.id,
                                        onClick = { selectedFolderId = fld.id },
                                        label = { Text(fld.name) }
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text("Notes") },
                            maxLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(listOf(30, 15, 7, 1)) { day ->
                                FilterChip(
                                    selected = day in reminderDays,
                                    onClick = {
                                        reminderDays = if (day in reminderDays) reminderDays - day else reminderDays + day
                                    },
                                    label = { Text("${day}d alert") }
                                )
                            }
                        }
                    }
                }

                formValidationError?.let { msg ->
                    Text(msg, style = MaterialTheme.typography.bodySmall, color = tvaColors.danger)
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = {
                        onClearAiExtraction()
                        onDismiss()
                    }) { Text("Cancel") }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        enabled = !isProcessingFile,
                        onClick = {
                            if (duplicateCandidate != null && !allowDuplicateSave) {
                                formValidationError = "Review the duplicate file notice above before saving."
                                return@Button
                            }
                            if (isReplaceFileMode && preparedFile == null) {
                                formValidationError = "Select a new PDF, photo, or scan to replace the existing file."
                                return@Button
                            }
                            if (selectedCategory == VaultCategoryCatalog.CUSTOM_CATEGORY_LABEL && customCategory.trim().isBlank()) {
                                formValidationError = "Enter a custom category name."
                                return@Button
                            }

                            val finalTitle = title.trim().ifBlank {
                                if (selectedCategory == VaultCategoryCatalog.CUSTOM_CATEGORY_LABEL) customCategory.trim()
                                else selectedCategory
                            }
                            val finalReg = vehicleNumber.trim().uppercase().ifBlank {
                                initialVehicle?.registrationNumber?.ifBlank { "MH-01-TV-1001" } ?: "MH-01-TV-1001"
                            }
                            val resolvedLegacyDocType = VaultCategoryCatalog.toLegacyDocType(
                                category = if (selectedCategory == VaultCategoryCatalog.CUSTOM_CATEGORY_LABEL) customCategory else selectedCategory,
                                currentLegacy = editingDocument?.docType.orEmpty()
                            )

                            val base = editingDocument ?: DocumentEntity(id = "")
                            val entityToSave = base.copy(
                                title = finalTitle,
                                docType = resolvedLegacyDocType,
                                vehicleNumber = finalReg,
                                expiryDate = expiryDate.trim(),
                                issueDate = issueDate.trim(),
                                expiryStatus = if (expiryDate.isBlank()) "No Expiry Date" else base.expiryStatus,
                                imageUri = if (preparedFile == null) imageUriFallback else "",
                                vehicleId = selectedVehicleId,
                                vehicleName = vehicleName.ifBlank { initialVehicle?.name.orEmpty() },
                                vehicleType = selectedVehicleType.id,
                                docCategory = selectedCategory,
                                customCategory = customCategory.trim(),
                                documentNumber = documentNumber.trim(),
                                issuingAuthority = issuingAuthority.trim(),
                                description = description.trim(),
                                fileName = preparedFile?.fileName ?: base.fileName,
                                mimeType = preparedFile?.mimeType ?: base.mimeType,
                                fileExtension = preparedFile?.fileExtension ?: base.fileExtension,
                                fileSizeBytes = preparedFile?.fileSizeBytes ?: base.fileSizeBytes,
                                localFilePath = preparedFile?.localFilePath ?: base.localFilePath,
                                thumbnailBase64 = preparedFile?.thumbnailBase64 ?: base.thumbnailBase64,
                                pageCount = preparedFile?.pageCount ?: base.pageCount,
                                contentHash = preparedFile?.contentHash ?: base.contentHash,
                                folderId = selectedFolderId,
                                reminderOffsets = reminderDays.toList().sortedDescending(),
                                aiExtracted = aiApplied,
                                uploadStatus = "SAVED"
                            )
                            onClearAiExtraction()
                            onSaveDocument(entityToSave, isReplaceFileMode)
                        },
                        modifier = Modifier.testTag("vault_save_document_button")
                    ) {
                        Text(
                            when {
                                isReplaceFileMode -> "Replace & Save"
                                editingDocument != null -> "Update Document"
                                else -> "Save to Vault"
                            }
                        )
                    }
                }
            }
        }
    }
}
