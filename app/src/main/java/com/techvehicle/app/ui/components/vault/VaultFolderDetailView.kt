package com.techvehicle.app.ui.components.vault

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Scanner
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.techvehicle.app.R
import com.techvehicle.app.data.local.DocumentEntity
import com.techvehicle.app.data.local.VaultFolderEntity
import com.techvehicle.app.data.local.VehicleEntity
import com.techvehicle.app.data.model.VaultCategoryCatalog
import com.techvehicle.app.data.model.VaultFileTypeFilter
import com.techvehicle.app.data.model.VaultSearchEngine
import com.techvehicle.app.data.model.VaultVehicleType
import com.techvehicle.app.data.vault.VaultFileManager
import com.techvehicle.app.data.vault.VaultPreparedFile
import com.techvehicle.app.data.vision.VisionImageUtils
import com.techvehicle.app.ui.theme.LocalTvaColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale
import java.util.UUID

sealed interface OpenedVaultFolder {
    val stableId: String
    val displayName: String
    val subtitle: String

    data class CategoryFolder(
        val vehicleType: VaultVehicleType,
        val folderKey: String,
        override val displayName: String,
        override val subtitle: String,
        @DrawableRes val iconRes: Int
    ) : OpenedVaultFolder {
        override val stableId: String = folderKey
    }

    data class VehicleFolder(
        val vehicle: VehicleEntity
    ) : OpenedVaultFolder {
        override val stableId: String = "vehicle_${vehicle.id}"
        override val displayName: String = vehicle.name.ifBlank { vehicle.registrationNumber }
        override val subtitle: String = listOfNotNull(
            vehicle.registrationNumber.takeIf { it.isNotBlank() },
            VaultVehicleType.fromId(vehicle.vehicleType).shortLabel
        ).joinToString(" • ")

        @DrawableRes
        val iconRes: Int = vaultIconResForVehicleType(VaultVehicleType.fromId(vehicle.vehicleType))
    }

    data class LegacyRegFolder(
        val registrationNumber: String
    ) : OpenedVaultFolder {
        override val stableId: String = "legacy_$registrationNumber"
        override val displayName: String = registrationNumber
        override val subtitle: String = "Vehicle Registration Folder"

        @DrawableRes
        val iconRes: Int = R.drawable.ic_3d_doc_locker
    }

    data class CustomFolder(
        val folder: VaultFolderEntity
    ) : OpenedVaultFolder {
        override val stableId: String = "custom_${folder.id}"
        override val displayName: String = folder.name
        override val subtitle: String = folder.description.ifBlank { "Custom Document Folder" }
    }
}

object VaultBuiltInFolders {
    val categoryFolders: List<OpenedVaultFolder.CategoryFolder> = listOf(
        OpenedVaultFolder.CategoryFolder(
            vehicleType = VaultVehicleType.CAR,
            folderKey = "cat_CAR",
            displayName = "Car",
            subtitle = "RC, Insurance, PUC, Driving Licence, Service Records",
            iconRes = R.drawable.ic_3d_car_service
        ),
        OpenedVaultFolder.CategoryFolder(
            vehicleType = VaultVehicleType.TWO_WHEELER,
            folderKey = "cat_TWO_WHEELER",
            displayName = "Bike",
            subtitle = "RC, Insurance, PUC, Service Records",
            iconRes = R.drawable.ic_3d_bike_service
        ),
        OpenedVaultFolder.CategoryFolder(
            vehicleType = VaultVehicleType.TRUCK,
            folderKey = "cat_TRUCK",
            displayName = "Truck",
            subtitle = "RC, Insurance, Fitness Certificate, Permit, Service Records",
            iconRes = R.drawable.ic_3d_cat_truck
        ),
        OpenedVaultFolder.CategoryFolder(
            vehicleType = VaultVehicleType.JCB,
            folderKey = "cat_JCB",
            displayName = "JCB / Heavy",
            subtitle = "Machine Invoice, Insurance, Fitness, Operator Licence",
            iconRes = R.drawable.ic_3d_jcb_service
        ),
        OpenedVaultFolder.CategoryFolder(
            vehicleType = VaultVehicleType.OTHER,
            folderKey = "cat_OTHER",
            displayName = "Other Vehicles",
            subtitle = "Custom Documents",
            iconRes = R.drawable.ic_3d_doc_locker
        )
    )
}

@DrawableRes
fun vaultIconResForVehicleType(type: VaultVehicleType): Int = when (type) {
    VaultVehicleType.CAR -> R.drawable.ic_3d_car_service
    VaultVehicleType.TWO_WHEELER -> R.drawable.ic_3d_bike_service
    VaultVehicleType.TRUCK,
    VaultVehicleType.BUS,
    VaultVehicleType.COMMERCIAL_VEHICLE -> R.drawable.ic_3d_cat_truck
    VaultVehicleType.JCB -> R.drawable.ic_3d_jcb_service
    VaultVehicleType.TRACTOR -> R.drawable.ic_3d_cat_agri
    VaultVehicleType.ELECTRIC_VEHICLE -> R.drawable.ic_3d_ev_car
    VaultVehicleType.OTHER -> R.drawable.ic_3d_doc_locker
}

fun filterDocumentsForFolder(
    folder: OpenedVaultFolder,
    allDocuments: List<DocumentEntity>
): List<DocumentEntity> {
    val active = allDocuments.filter { !it.isTrashed }
    return when (folder) {
        is OpenedVaultFolder.CategoryFolder -> active.filter { doc ->
            doc.folderId == folder.folderKey ||
                (doc.folderId.isBlank() &&
                    doc.vehicleId.isBlank() &&
                    VaultVehicleType.fromId(doc.vehicleType) == folder.vehicleType)
        }
        is OpenedVaultFolder.VehicleFolder -> active.filter { doc ->
            doc.vehicleId == folder.vehicle.id ||
                (doc.vehicleId.isBlank() &&
                    doc.folderId.isBlank() &&
                    folder.vehicle.registrationNumber.isNotBlank() &&
                    doc.vehicleNumber.equals(folder.vehicle.registrationNumber, ignoreCase = true))
        }
        is OpenedVaultFolder.LegacyRegFolder -> active.filter { doc ->
            doc.vehicleId.isBlank() &&
                doc.folderId.isBlank() &&
                doc.vehicleNumber.equals(folder.registrationNumber, ignoreCase = true)
        }
        is OpenedVaultFolder.CustomFolder -> active.filter { doc ->
            doc.folderId == folder.folder.id
        }
    }
}

fun formatDocumentUploadDate(doc: DocumentEntity): String {
    doc.createdAt?.toDate()?.let { date ->
        return SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(date)
    }
    if (doc.issueDate.isNotBlank()) {
        runCatching {
            val parsed = LocalDate.parse(doc.issueDate.trim())
            return parsed.format(DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.getDefault()))
        }
    }
    return SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
}

fun formatDocumentFileFormat(doc: DocumentEntity): String {
    val ext = doc.fileExtension.trim().uppercase(Locale.US)
    if (ext.isNotBlank()) return ext
    val fromName = doc.fileName.substringAfterLast('.', "").trim().uppercase(Locale.US)
    if (fromName.isNotBlank() && fromName.length <= 5) return fromName
    return when (VaultSearchEngine.inferFileKind(doc)) {
        VaultFileTypeFilter.PDF -> "PDF"
        VaultFileTypeFilter.IMAGE -> "IMAGE"
        else -> "DOC"
    }
}

private val FOLDER_UPLOAD_MIME_TYPES = arrayOf(
    "application/pdf",
    "image/jpeg",
    "image/png",
    "image/webp",
    "image/*",
    "application/msword",
    "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
    "text/plain"
)

@Composable
fun VaultFolderDetailContent(
    folder: OpenedVaultFolder,
    userId: String,
    allDocuments: List<DocumentEntity>,
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    onSaveDocument: (DocumentEntity) -> Unit,
    onOpenFullUploadModal: () -> Unit,
    onPreviewDoc: (DocumentEntity) -> Unit,
    onDownloadDoc: (DocumentEntity) -> Unit,
    onShareDoc: (DocumentEntity) -> Unit,
    onEditDoc: (DocumentEntity) -> Unit,
    onReplaceDoc: (DocumentEntity) -> Unit,
    onMoveToFolderDoc: (DocumentEntity) -> Unit,
    onRequestDeleteDoc: (DocumentEntity) -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val tvaColors = LocalTvaColors.current

    val folderDocuments = remember(folder, allDocuments) {
        filterDocumentsForFolder(folder, allDocuments)
    }

    var isUploading by remember { mutableStateOf(false) }
    var uploadProgress by remember { mutableFloatStateOf(0f) }
    var uploadStatusText by remember { mutableStateOf("") }
    var uploadSuccessMessage by remember { mutableStateOf<String?>(null) }
    var uploadErrorMessage by remember { mutableStateOf<String?>(null) }
    var lastFailedUri by remember { mutableStateOf<Uri?>(null) }
    var pendingDuplicate by remember { mutableStateOf<Pair<VaultPreparedFile, DocumentEntity>?>(null) }

    fun finalizePreparedUpload(prep: VaultPreparedFile) {
        scope.launch {
            isUploading = true
            uploadProgress = 0.6f
            uploadStatusText = "Saving '${prep.fileName}' to ${folder.displayName}..."
            val newDocId = "doc_${UUID.randomUUID().toString().replace("-", "").take(18)}"
            val cloudUrl = withContext(Dispatchers.IO) {
                VaultFileManager.uploadToCloudIfAvailable(
                    localFile = File(prep.localFilePath),
                    userId = userId,
                    docId = newDocId,
                    mimeType = prep.mimeType,
                    onProgress = { p -> uploadProgress = p }
                ).getOrNull().orEmpty()
            }

            val cleanTitle = prep.fileName.substringBeforeLast('.')
                .replace('_', ' ')
                .replace('-', ' ')
                .trim()
                .ifBlank { prep.fileName }
                .take(120)

            val docEntity = when (folder) {
                is OpenedVaultFolder.CategoryFolder -> DocumentEntity(
                    id = newDocId,
                    userId = userId,
                    title = cleanTitle,
                    docType = VaultCategoryCatalog.toLegacyDocType(cleanTitle),
                    vehicleNumber = folder.displayName.uppercase(Locale.US),
                    expiryStatus = "Active",
                    imageUri = cloudUrl,
                    vehicleId = "",
                    vehicleName = folder.displayName,
                    vehicleType = folder.vehicleType.id,
                    docCategory = VaultCategoryCatalog.categoriesFor(folder.vehicleType).firstOrNull() ?: "Document",
                    issueDate = LocalDate.now().toString(),
                    fileName = prep.fileName,
                    mimeType = prep.mimeType,
                    fileExtension = prep.fileExtension,
                    fileSizeBytes = prep.fileSizeBytes,
                    localFilePath = prep.localFilePath,
                    thumbnailBase64 = prep.thumbnailBase64,
                    pageCount = prep.pageCount,
                    folderId = folder.folderKey,
                    contentHash = prep.contentHash,
                    uploadStatus = "SAVED"
                )
                is OpenedVaultFolder.VehicleFolder -> DocumentEntity(
                    id = newDocId,
                    userId = userId,
                    title = cleanTitle,
                    docType = VaultCategoryCatalog.toLegacyDocType(cleanTitle),
                    vehicleNumber = folder.vehicle.registrationNumber.ifBlank { folder.displayName },
                    expiryStatus = "Active",
                    imageUri = cloudUrl,
                    vehicleId = folder.vehicle.id,
                    vehicleName = folder.vehicle.name,
                    vehicleType = folder.vehicle.vehicleType,
                    docCategory = VaultCategoryCatalog.categoriesFor(
                        VaultVehicleType.fromId(folder.vehicle.vehicleType)
                    ).firstOrNull() ?: "Document",
                    issueDate = LocalDate.now().toString(),
                    fileName = prep.fileName,
                    mimeType = prep.mimeType,
                    fileExtension = prep.fileExtension,
                    fileSizeBytes = prep.fileSizeBytes,
                    localFilePath = prep.localFilePath,
                    thumbnailBase64 = prep.thumbnailBase64,
                    pageCount = prep.pageCount,
                    folderId = "",
                    contentHash = prep.contentHash,
                    uploadStatus = "SAVED"
                )
                is OpenedVaultFolder.LegacyRegFolder -> DocumentEntity(
                    id = newDocId,
                    userId = userId,
                    title = cleanTitle,
                    docType = VaultCategoryCatalog.toLegacyDocType(cleanTitle),
                    vehicleNumber = folder.registrationNumber,
                    expiryStatus = "Active",
                    imageUri = cloudUrl,
                    vehicleId = "",
                    vehicleName = folder.registrationNumber,
                    vehicleType = VaultVehicleType.OTHER.id,
                    docCategory = "Vehicle Document",
                    issueDate = LocalDate.now().toString(),
                    fileName = prep.fileName,
                    mimeType = prep.mimeType,
                    fileExtension = prep.fileExtension,
                    fileSizeBytes = prep.fileSizeBytes,
                    localFilePath = prep.localFilePath,
                    thumbnailBase64 = prep.thumbnailBase64,
                    pageCount = prep.pageCount,
                    folderId = "",
                    contentHash = prep.contentHash,
                    uploadStatus = "SAVED"
                )
                is OpenedVaultFolder.CustomFolder -> DocumentEntity(
                    id = newDocId,
                    userId = userId,
                    title = cleanTitle,
                    docType = "CUSTOM",
                    vehicleNumber = folder.displayName.uppercase(Locale.US).take(60),
                    expiryStatus = "Active",
                    imageUri = cloudUrl,
                    vehicleId = "",
                    vehicleName = folder.displayName,
                    vehicleType = VaultVehicleType.OTHER.id,
                    docCategory = folder.displayName,
                    issueDate = LocalDate.now().toString(),
                    fileName = prep.fileName,
                    mimeType = prep.mimeType,
                    fileExtension = prep.fileExtension,
                    fileSizeBytes = prep.fileSizeBytes,
                    localFilePath = prep.localFilePath,
                    thumbnailBase64 = prep.thumbnailBase64,
                    pageCount = prep.pageCount,
                    folderId = folder.folder.id,
                    contentHash = prep.contentHash,
                    uploadStatus = "SAVED"
                )
            }

            uploadProgress = 1f
            onSaveDocument(docEntity)
            isUploading = false
            uploadErrorMessage = null
            lastFailedUri = null
            uploadSuccessMessage = "Uploaded '${prep.fileName}' to ${folder.displayName}."
        }
    }

    fun handleSelectedUri(uri: Uri) {
        uploadErrorMessage = null
        uploadSuccessMessage = null
        lastFailedUri = null
        isUploading = true
        uploadProgress = 0.12f
        uploadStatusText = "Reading selected file..."
        scope.launch {
            val draftId = "doc_${UUID.randomUUID().toString().replace("-", "").take(18)}"
            val result = withContext(Dispatchers.IO) {
                VaultFileManager.prepareImportedUri(
                    context = context,
                    userId = userId,
                    docId = draftId,
                    sourceUri = uri,
                    onProgress = { p -> uploadProgress = (p * 0.55f).coerceIn(0.1f, 0.55f) }
                )
            }
            result.onSuccess { prep ->
                val dup = VaultFileManager.computeFolderDuplicateCandidate(
                    folderDocs = folderDocuments,
                    contentHash = prep.contentHash,
                    fileName = prep.fileName
                )
                if (dup != null) {
                    isUploading = false
                    pendingDuplicate = prep to dup
                } else {
                    finalizePreparedUpload(prep)
                }
            }.onFailure { err ->
                isUploading = false
                lastFailedUri = uri
                uploadErrorMessage = err.localizedMessage ?: "Upload failed. Check file format and try again."
            }
        }
    }

    val openDocumentPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            handleSelectedUri(uri)
        }
    }

    val fallbackGetContentPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            handleSelectedUri(uri)
        }
    }

    fun launchSingleFolderUploadPicker() {
        try {
            openDocumentPicker.launch(FOLDER_UPLOAD_MIME_TYPES)
        } catch (_: Exception) {
            try {
                fallbackGetContentPicker.launch("*/*")
            } catch (ex: Exception) {
                uploadErrorMessage = ex.localizedMessage ?: "Unable to open file picker."
            }
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .testTag("folder_detail_lazy_column"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. COMPACT FOLDER HEADER WITH SINGLE INLINE UPLOAD BUTTON
            item(key = "folder_header") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("folder_detail_header"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("folder_detail_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back to document folders"
                            )
                        }
                        Spacer(Modifier.width(2.dp))

                        VaultFolderIconBadge(folder = folder, sizeDp = 40)

                        Spacer(Modifier.width(10.dp))

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = folder.displayName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.testTag("folder_detail_title")
                            )
                            val countText = if (folderDocuments.size == 1) {
                                "1 document"
                            } else {
                                "${folderDocuments.size} documents"
                            }
                            Text(
                                text = countText,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.testTag("folder_detail_count")
                            )
                        }

                        Spacer(Modifier.width(8.dp))

                        Button(
                            onClick = { launchSingleFolderUploadPicker() },
                            enabled = !isUploading,
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier
                                .heightIn(min = 38.dp)
                                .minimumInteractiveComponentSize()
                                .testTag("folder_upload_document_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.UploadFile,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "Upload",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Upload Progress / Confirmation / Error Feedback
            if (isUploading) {
                item(key = "folder_upload_progress") {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("folder_upload_progress_card"),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = uploadStatusText.ifBlank { "Uploading document..." },
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            LinearProgressIndicator(
                                progress = { uploadProgress.coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                            )
                        }
                    }
                }
            }

            uploadSuccessMessage?.let { msg ->
                item(key = "folder_upload_success") {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("folder_upload_success_banner"),
                        shape = RoundedCornerShape(12.dp),
                        color = tvaColors.successSoft,
                        border = BorderStroke(1.dp, tvaColors.success.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = tvaColors.success,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { uploadSuccessMessage = null },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Dismiss", modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            uploadErrorMessage?.let { err ->
                item(key = "folder_upload_error") {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("folder_upload_error_banner"),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = err,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.weight(1f)
                            )
                            if (lastFailedUri != null) {
                                TextButton(onClick = { lastFailedUri?.let(::handleSelectedUri) }) {
                                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Retry")
                                }
                            } else {
                                IconButton(
                                    onClick = { uploadErrorMessage = null },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Dismiss", modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }

            // 3. EMPTY FOLDER DESIGN OR UPLOADED DOCUMENT LIST
            if (folderDocuments.isEmpty()) {
                item(key = "folder_empty_state") {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("folder_empty_state"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            VaultFolderIconBadge(folder = folder, sizeDp = 48)
                            Text(
                                text = stringResource(R.string.vault_folder_empty_title),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(folderDocuments, key = { it.id }) { doc ->
                    VaultFolderDocumentCard(
                        doc = doc,
                        onOpen = { onPreviewDoc(doc) },
                        onDownload = { onDownloadDoc(doc) },
                        onShare = { onShareDoc(doc) },
                        onEdit = { onEditDoc(doc) },
                        onReplace = { onReplaceDoc(doc) },
                        onMoveToFolder = { onMoveToFolderDoc(doc) },
                        onDelete = { onRequestDeleteDoc(doc) }
                    )
                }
            }
        }
    }

    // Duplicate Upload Prevention Dialog
    pendingDuplicate?.let { (prep, existingDoc) ->
        AlertDialog(
            onDismissRequest = {
                VaultFileManager.deleteLocalFile(prep.localFilePath)
                pendingDuplicate = null
            },
            modifier = Modifier.testTag("folder_duplicate_dialog"),
            title = {
                Text(
                    text = stringResource(R.string.vault_duplicate_dialog_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.vault_duplicate_dialog_msg, existingDoc.title),
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        pendingDuplicate = null
                        finalizePreparedUpload(prep)
                    },
                    modifier = Modifier.testTag("folder_duplicate_upload_anyway_btn")
                ) {
                    Text("Upload Anyway")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        VaultFileManager.deleteLocalFile(prep.localFilePath)
                        pendingDuplicate = null
                    },
                    modifier = Modifier.testTag("folder_duplicate_cancel_btn")
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun VaultFolderIconBadge(
    folder: OpenedVaultFolder,
    sizeDp: Int = 44
) {
    val iconRes: Int? = when (folder) {
        is OpenedVaultFolder.CategoryFolder -> folder.iconRes
        is OpenedVaultFolder.VehicleFolder -> folder.iconRes
        is OpenedVaultFolder.LegacyRegFolder -> folder.iconRes
        is OpenedVaultFolder.CustomFolder -> null
    }
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
        contentAlignment = Alignment.Center
    ) {
        if (iconRes != null) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = folder.displayName,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size((sizeDp - 8).dp)
            )
        } else {
            Icon(
                imageVector = Icons.Default.Folder,
                contentDescription = folder.displayName,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size((sizeDp - 16).dp)
            )
        }
    }
}

@Composable
fun VaultFolderDocumentCard(
    doc: DocumentEntity,
    onOpen: () -> Unit,
    onDownload: () -> Unit,
    onShare: () -> Unit,
    onEdit: () -> Unit,
    onReplace: () -> Unit,
    onMoveToFolder: () -> Unit,
    onDelete: () -> Unit
) {
    val tvaColors = LocalTvaColors.current
    val fileKind = remember(doc) { VaultSearchEngine.inferFileKind(doc) }
    val thumbBitmap = remember(doc.thumbnailBase64) { VisionImageUtils.decodeThumbnailBase64(doc.thumbnailBase64) }
    val fileFormat = remember(doc) { formatDocumentFileFormat(doc) }
    val uploadDate = remember(doc) { formatDocumentUploadDate(doc) }
    val formattedSize = remember(doc.fileSizeBytes) {
        if (doc.fileSizeBytes > 0L) VaultSearchEngine.formatBytes(doc.fileSizeBytes) else "File saved"
    }
    var showMoreMenu by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .testTag("folder_doc_card_${doc.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Existing File-Type Icon / Thumbnail
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            when (fileKind) {
                                VaultFileTypeFilter.PDF -> tvaColors.dangerSoft
                                VaultFileTypeFilter.IMAGE -> tvaColors.infoBlueSoft
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        thumbBitmap != null -> {
                            Image(
                                bitmap = thumbBitmap.asImageBitmap(),
                                contentDescription = doc.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        doc.imageUri.isNotBlank() && fileKind == VaultFileTypeFilter.IMAGE -> {
                            AsyncImage(
                                model = Uri.parse(doc.imageUri),
                                contentDescription = doc.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        fileKind == VaultFileTypeFilter.PDF -> {
                            Icon(
                                imageVector = Icons.Default.PictureAsPdf,
                                contentDescription = "PDF file",
                                tint = tvaColors.danger,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        fileKind == VaultFileTypeFilter.IMAGE -> {
                            Icon(
                                imageVector = Icons.Default.Image,
                                contentDescription = "Image file",
                                tint = tvaColors.infoBlue,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        else -> {
                            Icon(
                                imageVector = Icons.Default.Description,
                                contentDescription = "Document file",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = doc.title.ifBlank { doc.fileName.ifBlank { "Untitled Document" } },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = when (fileKind) {
                                VaultFileTypeFilter.PDF -> tvaColors.dangerSoft
                                VaultFileTypeFilter.IMAGE -> tvaColors.infoBlueSoft
                                else -> MaterialTheme.colorScheme.secondaryContainer
                            }
                        ) {
                            Text(
                                text = fileFormat,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = when (fileKind) {
                                    VaultFileTypeFilter.PDF -> tvaColors.danger
                                    VaultFileTypeFilter.IMAGE -> tvaColors.infoBlue
                                    else -> MaterialTheme.colorScheme.onSecondaryContainer
                                },
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = "$formattedSize • $uploadDate",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Box {
                    IconButton(
                        onClick = { showMoreMenu = true },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("folder_doc_more_${doc.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "More options for ${doc.title}"
                        )
                    }
                    DropdownMenu(
                        expanded = showMoreMenu,
                        onDismissRequest = { showMoreMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Edit Details") },
                            leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
                            onClick = {
                                showMoreMenu = false
                                onEdit()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Replace File") },
                            leadingIcon = { Icon(Icons.Default.SwapHoriz, contentDescription = null) },
                            onClick = {
                                showMoreMenu = false
                                onReplace()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Move to Folder") },
                            leadingIcon = { Icon(Icons.Default.Folder, contentDescription = null) },
                            onClick = {
                                showMoreMenu = false
                                onMoveToFolder()
                            }
                        )
                        HorizontalDivider()
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = stringResource(R.string.vault_folder_action_delete),
                                    color = MaterialTheme.colorScheme.error
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error
                                )
                            },
                            onClick = {
                                showMoreMenu = false
                                onDelete()
                            },
                            modifier = Modifier.testTag("folder_doc_delete_menu_${doc.id}")
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            // Open / Download / Share Action Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onOpen,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .testTag("doc_action_open_${doc.id}")
                ) {
                    Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.vault_folder_action_open),
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = onDownload,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .testTag("doc_action_download_${doc.id}")
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.vault_folder_action_download),
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = onShare,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .testTag("doc_action_share_${doc.id}")
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.vault_folder_action_share),
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun VaultDeleteConfirmationDialog(
    doc: DocumentEntity,
    onConfirmDelete: (DocumentEntity) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("confirm_delete_doc_dialog"),
        title = {
            Text(
                text = stringResource(R.string.vault_delete_confirm_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Text(
                text = if (doc.isTrashed) {
                    stringResource(R.string.vault_delete_confirm_permanent_msg, doc.title.ifBlank { doc.fileName })
                } else {
                    stringResource(R.string.vault_delete_confirm_trash_msg, doc.title.ifBlank { doc.fileName })
                },
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            Button(
                onClick = { onConfirmDelete(doc) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ),
                modifier = Modifier.testTag("confirm_delete_confirm_btn")
            ) {
                Text(stringResource(R.string.vault_folder_action_delete))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("confirm_delete_cancel_btn")
            ) {
                Text("Cancel")
            }
        }
    )
}
