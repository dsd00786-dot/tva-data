package com.techvehicle.app.ui.screens

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.techvehicle.app.R
import com.techvehicle.app.data.catalog.MarketplaceAndLibraryData
import com.techvehicle.app.data.export.PdfActionOutcome
import com.techvehicle.app.data.local.BookmarkEntity
import com.techvehicle.app.data.local.VisionScanHistoryEntity
import com.techvehicle.app.data.model.EngineFocusSystem
import com.techvehicle.app.data.model.PhotoAnalysisResult
import com.techvehicle.app.data.model.PhotoPresetComponent
import com.techvehicle.app.data.model.ScanVehicleType
import com.techvehicle.app.data.model.VisionAnalysisUiState
import com.techvehicle.app.data.model.VisionFollowUpTurn
import com.techvehicle.app.data.model.VisionScanMode
import com.techvehicle.app.data.vision.CropAspectPreset
import com.techvehicle.app.data.vision.VisionCatalogMatcher
import com.techvehicle.app.data.vision.VisionHistoryMapper
import com.techvehicle.app.data.vision.VisionImageUtils
import com.techvehicle.app.data.vision.VisionScanPdfGenerator
import com.techvehicle.app.ui.components.EngineCameraScanner
import com.techvehicle.app.ui.components.SeverityBadge
import com.techvehicle.app.ui.components.TvaTopHeader
import com.techvehicle.app.ui.components.liquidGlassSurface
import com.techvehicle.app.ui.components.vision.VisionFollowUpChatCard
import com.techvehicle.app.ui.components.vision.VisionPreviewEditorCard
import com.techvehicle.app.ui.components.vision.VisionScanHistoryDialogs
import com.techvehicle.app.ui.components.vision.VisionScanHistoryList
import com.techvehicle.app.ui.components.vision.VisionStructuredReportView
import com.techvehicle.app.ui.theme.LocalLanguageController
import com.techvehicle.app.ui.theme.LocalTvaColors
import com.techvehicle.app.ui.theme.SupportedLanguage
import com.techvehicle.app.ui.viewmodel.AiLoadState
import java.util.UUID

private val QUICK_SYMPTOM_TAGS = listOf(
    "Oil Seepage",
    "Coolant Crust",
    "Cracked Belt/Hose",
    "Black Soot / Blow-by",
    "Pin Corrosion",
    "Dashboard Light ON"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PhotoScannerScreen(
    photoScanState: AiLoadState<PhotoAnalysisResult>,
    bookmarks: List<BookmarkEntity>,
    onAnalyzeEngineScan: (Bitmap?, EngineFocusSystem, PhotoPresetComponent?, String) -> Unit,
    onClearScan: () -> Unit,
    onToggleBookmark: (String, String, String, String) -> Unit,
    onSaveRepairOrder: (String, String, String, String, String, String, String, String) -> Unit,
    onOpenDtc: (String) -> Unit,
    onFindPart: (String) -> Unit,
    onBack: () -> Unit,
    onThemeClick: (() -> Unit)? = null,
    visionScanState: VisionAnalysisUiState = VisionAnalysisUiState.Idle,
    visionFollowUpTurns: List<VisionFollowUpTurn> = emptyList(),
    isVisionFollowUpLoading: Boolean = false,
    visionFollowUpError: String? = null,
    visionActionMessage: String? = null,
    visionScanHistory: List<VisionScanHistoryEntity> = emptyList(),
    onStartVisionScan: (Bitmap?, ScanVehicleType, VisionScanMode, String, String, Boolean) -> Unit = { _, _, _, _, _, _ -> },
    onCancelVisionScan: () -> Unit = {},
    onAskVisionFollowUp: (Bitmap?, String, String, Boolean) -> Unit = { _, _, _, _ -> },
    onRetryVisionFollowUp: (Bitmap?, String, Boolean) -> Unit = { _, _, _ -> },
    onSaveVisionScan: (String, String, String, String) -> Unit = { _, _, _, _ -> },
    onOpenSavedVisionScan: (VisionScanHistoryEntity) -> Unit = {},
    onUpdateSavedScanNotes: (String, String) -> Unit = { _, _ -> },
    onDeleteSavedVisionScan: (String, String) -> Unit = { _, _ -> },
    onDismissVisionMessage: () -> Unit = {}
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val tvaColors = LocalTvaColors.current
    val appLanguage = LocalLanguageController.current.currentLanguage

    val focusSystems = MarketplaceAndLibraryData.engineFocusSystems
    val presets = MarketplaceAndLibraryData.photoScanPresets

    var selectedTopTab by rememberSaveable { mutableIntStateOf(0) } // 0 = New Scan, 1 = History
    var historySearchQuery by rememberSaveable { mutableStateOf("") }

    var activeInputMode by rememberSaveable { mutableStateOf("CAMERA") } // CAMERA, GALLERY, PRESETS
    var selectedVehicleId by rememberSaveable { mutableStateOf(ScanVehicleType.CAR.id) }
    val selectedVehicleType = ScanVehicleType.fromId(selectedVehicleId)

    var selectedScanModeId by rememberSaveable { mutableStateOf(VisionScanMode.COMPONENT_INSPECTION.id) }
    val selectedScanMode = VisionScanMode.fromId(selectedScanModeId)

    var responseLangCode by rememberSaveable {
        mutableStateOf(if (appLanguage == SupportedLanguage.HINDI) "hi" else "en")
    }

    var selectedFocusId by rememberSaveable { mutableStateOf(focusSystems.first().id) }
    val activeFocus = focusSystems.firstOrNull { it.id == selectedFocusId } ?: focusSystems.first()

    var selectedPresetId by rememberSaveable { mutableStateOf(presets.first().id) }
    val selectedPreset = presets.firstOrNull { it.id == selectedPresetId } ?: presets.first()

    var rawCapturedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var workingBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var rotationCount by rememberSaveable { mutableIntStateOf(0) }
    var selectedCropPreset by remember { mutableStateOf(CropAspectPreset.FULL) }

    var selectedTags by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var technicianNotes by rememberSaveable { mutableStateOf("") }
    var repairOrderSaved by rememberSaveable { mutableStateOf(false) }

    var showSaveConsentDialog by remember { mutableStateOf(false) }
    var editingHistoryEntity by remember { mutableStateOf<VisionScanHistoryEntity?>(null) }
    var editedHistoryNotesDraft by remember { mutableStateOf("") }
    var deletingHistoryEntity by remember { mutableStateOf<VisionScanHistoryEntity?>(null) }
    var localFeedbackBanner by remember { mutableStateOf<String?>(null) }

    val speechRecognizerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            val spokenText = result.data?.getStringArrayListExtra(android.speech.RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spokenText.isNullOrBlank()) {
                technicianNotes = if (technicianNotes.isBlank()) spokenText else "$technicianNotes $spokenText"
            }
        }
    }

    LaunchedEffect(visionActionMessage) {
        if (!visionActionMessage.isNullOrBlank()) {
            localFeedbackBanner = visionActionMessage
            onDismissVisionMessage()
        }
    }

    fun rebuildEditedBitmap(
        source: Bitmap?,
        quarterTurns: Int,
        crop: CropAspectPreset
    ): Bitmap? {
        if (source == null || source.isRecycled) return null
        var current: Bitmap = source
        val normalizedTurns = ((quarterTurns % 4) + 4) % 4
        repeat(normalizedTurns) {
            current = VisionImageUtils.rotateBitmap90(current, clockwise = true)
        }
        return VisionImageUtils.applyCropPreset(current, crop)
    }

    fun combinedIssueDescription(): String {
        val tagPrefix = if (selectedTags.isNotEmpty()) {
            "Observed symptoms: ${selectedTags.joinToString(", ")}. "
        } else {
            ""
        }
        val focusPrefix = if (selectedScanMode == VisionScanMode.COMPONENT_INSPECTION && activeFocus.id != "auto") {
            "Subsystem hint: ${activeFocus.label}. "
        } else {
            ""
        }
        return "$focusPrefix$tagPrefix${technicianNotes.trim()}".trim()
    }

    fun clearActiveImage() {
        rawCapturedBitmap = null
        workingBitmap = null
        rotationCount = 0
        selectedCropPreset = CropAspectPreset.FULL
        repairOrderSaved = false
        onClearScan()
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            activeInputMode = "GALLERY"
            val decoded = runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    val source = ImageDecoder.createSource(context.contentResolver, uri)
                    ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                        decoder.isMutableRequired = true
                    }
                } else {
                    @Suppress("DEPRECATION")
                    MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                }
            }.getOrNull()

            if (decoded != null) {
                rawCapturedBitmap = decoded
                rotationCount = 0
                selectedCropPreset = CropAspectPreset.FULL
                workingBitmap = decoded
                repairOrderSaved = false
                localFeedbackBanner = null
                onClearScan()
            } else {
                localFeedbackBanner = "Unable to decode the selected image. Please choose another JPG or PNG photo."
            }
        }
    }

    fun triggerPdfAction(
        report: com.techvehicle.app.data.model.AiVisionStructuredReport,
        catalog: com.techvehicle.app.data.model.RelatedCatalogBundle,
        notes: String,
        bmp: Bitmap?,
        shareInsteadOfDownload: Boolean
    ) {
        val pdfRes = VisionScanPdfGenerator.generateVisionReportPdf(
            context = context,
            report = report,
            relatedCatalog = catalog,
            userNotes = notes,
            capturedBitmap = bmp
        )
        pdfRes.onSuccess { generated ->
            val outcome = if (shareInsteadOfDownload) {
                VisionScanPdfGenerator.sharePdfViaAndroidSheet(context, generated, report.identification)
            } else {
                VisionScanPdfGenerator.savePdfToDownloads(context, generated)
            }
            localFeedbackBanner = when (outcome) {
                is PdfActionOutcome.Success -> outcome.message
                is PdfActionOutcome.Error -> outcome.message
            }
        }.onFailure { err ->
            localFeedbackBanner = err.localizedMessage ?: "Failed to generate PDF report."
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TvaTopHeader(
            title = stringResource(R.string.camera_scanner_title),
            subtitle = stringResource(R.string.camera_scanner_subtitle),
            onBack = onBack,
            onThemeClick = onThemeClick
        )

        TabRow(selectedTabIndex = selectedTopTab) {
            Tab(
                selected = selectedTopTab == 0,
                onClick = { selectedTopTab = 0 },
                text = { Text("New Scan", fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.testTag("vision_tab_new_scan")
            )
            Tab(
                selected = selectedTopTab == 1,
                onClick = { selectedTopTab = 1 },
                text = { Text("History (${visionScanHistory.size})", fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.testTag("vision_tab_history")
            )
        }

        if (!localFeedbackBanner.isNullOrBlank()) {
            Surface(
                color = tvaColors.infoBlueSoft,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = localFeedbackBanner.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { localFeedbackBanner = null }, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Dismiss message", modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("engine_scanner_lazy_column"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (selectedTopTab == 1) {
                item {
                    VisionScanHistoryList(
                        scans = visionScanHistory,
                        searchQuery = historySearchQuery,
                        onSearchQueryChange = { historySearchQuery = it },
                        onOpenScan = { entity ->
                            val restoredBmp = VisionImageUtils.loadPrivateScanImage(entity.localImagePath)
                                ?: VisionImageUtils.decodeThumbnailBase64(entity.thumbnailBase64)
                            if (restoredBmp != null) {
                                rawCapturedBitmap = restoredBmp
                                workingBitmap = restoredBmp
                                rotationCount = 0
                                selectedCropPreset = CropAspectPreset.FULL
                            }
                            technicianNotes = entity.userNotes
                            selectedVehicleId = entity.vehicleType
                            selectedScanModeId = entity.scanMode
                            responseLangCode = entity.languageCode.ifBlank { "en" }
                            onOpenSavedVisionScan(entity)
                            selectedTopTab = 0
                        },
                        onRequestEditNotes = { entity ->
                            editingHistoryEntity = entity
                            editedHistoryNotesDraft = entity.userNotes
                        },
                        onRequestDeleteScan = { entity ->
                            deletingHistoryEntity = entity
                        },
                        onDownloadPdf = { entity ->
                            val r = VisionHistoryMapper.toReport(entity)
                            val c = VisionCatalogMatcher.match(r)
                            val bmp = VisionImageUtils.loadPrivateScanImage(entity.localImagePath)
                                ?: VisionImageUtils.decodeThumbnailBase64(entity.thumbnailBase64)
                            triggerPdfAction(r, c, entity.userNotes, bmp, shareInsteadOfDownload = false)
                        },
                        onSharePdf = { entity ->
                            val r = VisionHistoryMapper.toReport(entity)
                            val c = VisionCatalogMatcher.match(r)
                            val bmp = VisionImageUtils.loadPrivateScanImage(entity.localImagePath)
                                ?: VisionImageUtils.decodeThumbnailBase64(entity.thumbnailBase64)
                            triggerPdfAction(r, c, entity.userNotes, bmp, shareInsteadOfDownload = true)
                        }
                    )
                }
                return@LazyColumn
            }

            // 3-Mode Input Switcher: Capture Image | Upload Image | OEM Presets
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val modes = listOf(
                        Triple("CAMERA", "Capture Image", Icons.Default.CameraAlt),
                        Triple("GALLERY", "Upload Image", Icons.Default.PhotoLibrary),
                        Triple("PRESETS", "OEM Presets", Icons.Default.Tune)
                    )
                    modes.forEach { (modeId, label, icon) ->
                        FilterChip(
                            selected = activeInputMode == modeId,
                            onClick = {
                                activeInputMode = modeId
                                repairOrderSaved = false
                                onClearScan()
                            },
                            leadingIcon = {
                                Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            label = { Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold) },
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("scanner_mode_$modeId")
                        )
                    }
                }
            }

            when (activeInputMode) {
                "CAMERA" -> {
                    item {
                        val activePreview = workingBitmap
                        if (activePreview == null) {
                            EngineCameraScanner(
                                framingHint = if (selectedScanMode == VisionScanMode.DASHBOARD_WARNING_SYMBOL) {
                                    "Center the illuminated dashboard warning symbol inside the reticle"
                                } else {
                                    activeFocus.framingHint
                                },
                                capturedBitmap = null,
                                isAnalyzing = visionScanState is VisionAnalysisUiState.Loading,
                                onFrameCapturedAndScan = { bitmap ->
                                    rawCapturedBitmap = bitmap
                                    workingBitmap = bitmap
                                    rotationCount = 0
                                    selectedCropPreset = CropAspectPreset.FULL
                                    repairOrderSaved = false
                                    localFeedbackBanner = null
                                },
                                onRetake = { clearActiveImage() },
                                onReanalyzeCaptured = {},
                                onPickFromGalleryFallback = {
                                    photoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                            )
                        } else {
                            VisionPreviewEditorCard(
                                bitmap = activePreview,
                                selectedCropPreset = selectedCropPreset,
                                canResetEdits = rotationCount % 4 != 0 || selectedCropPreset != CropAspectPreset.FULL,
                                isFromCamera = true,
                                onRotateLeft = {
                                    rotationCount = (rotationCount + 3) % 4
                                    workingBitmap = rebuildEditedBitmap(rawCapturedBitmap, rotationCount, selectedCropPreset)
                                },
                                onRotateRight = {
                                    rotationCount = (rotationCount + 1) % 4
                                    workingBitmap = rebuildEditedBitmap(rawCapturedBitmap, rotationCount, selectedCropPreset)
                                },
                                onSelectCropPreset = { preset ->
                                    selectedCropPreset = preset
                                    workingBitmap = rebuildEditedBitmap(rawCapturedBitmap, rotationCount, preset)
                                },
                                onResetEdits = {
                                    rotationCount = 0
                                    selectedCropPreset = CropAspectPreset.FULL
                                    workingBitmap = rawCapturedBitmap
                                },
                                onRetakeOrReplace = { clearActiveImage() },
                                onRemoveImage = { clearActiveImage() }
                            )
                        }
                    }
                }

                "GALLERY" -> {
                    item {
                        val activePreview = workingBitmap
                        if (activePreview != null) {
                            VisionPreviewEditorCard(
                                bitmap = activePreview,
                                selectedCropPreset = selectedCropPreset,
                                canResetEdits = rotationCount % 4 != 0 || selectedCropPreset != CropAspectPreset.FULL,
                                isFromCamera = false,
                                onRotateLeft = {
                                    rotationCount = (rotationCount + 3) % 4
                                    workingBitmap = rebuildEditedBitmap(rawCapturedBitmap, rotationCount, selectedCropPreset)
                                },
                                onRotateRight = {
                                    rotationCount = (rotationCount + 1) % 4
                                    workingBitmap = rebuildEditedBitmap(rawCapturedBitmap, rotationCount, selectedCropPreset)
                                },
                                onSelectCropPreset = { preset ->
                                    selectedCropPreset = preset
                                    workingBitmap = rebuildEditedBitmap(rawCapturedBitmap, rotationCount, preset)
                                },
                                onResetEdits = {
                                    rotationCount = 0
                                    selectedCropPreset = CropAspectPreset.FULL
                                    workingBitmap = rawCapturedBitmap
                                },
                                onRetakeOrReplace = {
                                    photoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                onRemoveImage = { clearActiveImage() }
                            )
                        } else {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .liquidGlassSurface(shape = RoundedCornerShape(18.dp)),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f)),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PhotoLibrary,
                                        contentDescription = null,
                                        tint = tvaColors.infoBlue,
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Text(
                                        text = if (responseLangCode == "hi") {
                                            "गैलरी से वाहन या डैशबोर्ड की फ़ोटो चुनें"
                                        } else {
                                            "Upload an Existing Vehicle or Dashboard Photo"
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (responseLangCode == "hi") {
                                            "JCB, एक्सकेवेटर, ट्रक, कार, बाइक या ट्रैक्टर की तस्वीर चुनें।"
                                        } else {
                                            "Uses Android Photo Picker for JCB, Excavator, Truck, Car, Bike & Tractor photos."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    OutlinedButton(
                                        onClick = {
                                            photoPicker.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .minimumInteractiveComponentSize()
                                            .testTag("photo_scanner_pick_image_button")
                                    ) {
                                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            if (responseLangCode == "hi") "गैलरी से फोटो चुनें" else "Choose Image from Gallery"
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                "PRESETS" -> {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(presets, key = { it.id }) { preset ->
                                    FilterChip(
                                        selected = preset.id == selectedPreset.id,
                                        onClick = {
                                            selectedPresetId = preset.id
                                            repairOrderSaved = false
                                            onClearScan()
                                        },
                                        label = { Text(preset.title) },
                                        modifier = Modifier.testTag("photo_preset_${preset.id}")
                                    )
                                }
                            }

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Image(
                                        painter = painterResource(id = selectedPreset.drawableRes),
                                        contentDescription = selectedPreset.componentName,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(190.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                    )
                                    Text(
                                        text = selectedPreset.componentName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${selectedPreset.machineCategory} • OEM: ${selectedPreset.replacementOemPart}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Button(
                                        onClick = {
                                            repairOrderSaved = false
                                            onAnalyzeEngineScan(
                                                null,
                                                activeFocus,
                                                selectedPreset,
                                                combinedIssueDescription()
                                            )
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = tvaColors.accentAmber,
                                            contentColor = tvaColors.onAccentAmber
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .minimumInteractiveComponentSize()
                                            .testTag("run_photo_ai_analysis_button")
                                    ) {
                                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Run OEM Reference Inspection", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Vehicle Type, Scan Mode, Language & Issue Context (for Camera & Gallery Gemini Vision scans)
            if (activeInputMode != "PRESETS") {
                item {
                    val isUiHindi = responseLangCode.equals("hi", ignoreCase = true)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .liquidGlassSurface(shape = RoundedCornerShape(16.dp)),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f)),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.DirectionsCar, contentDescription = null, tint = tvaColors.infoBlue, modifier = Modifier.size(18.dp))
                                Text(
                                    text = if (isUiHindi) "1. वाहन / मशीन चुनें" else "1. Select Vehicle Type",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                ScanVehicleType.entries.forEach { vt ->
                                    FilterChip(
                                        selected = selectedVehicleType == vt,
                                        onClick = { selectedVehicleId = vt.id },
                                        label = {
                                            Text(
                                                text = if (isUiHindi) vt.hindiName else vt.displayName,
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        },
                                        modifier = Modifier.testTag("vision_vehicle_${vt.id}")
                                    )
                                }
                            }

                            HorizontalDivider()

                            Text(
                                text = if (isUiHindi) "2. जांच मोड व रिपोर्ट भाषा चुनें" else "2. Inspection Mode & Output Language",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                VisionScanMode.entries.forEach { mode ->
                                    FilterChip(
                                        selected = selectedScanMode == mode,
                                        onClick = { selectedScanModeId = mode.id },
                                        label = {
                                            Text(
                                                text = if (isUiHindi) mode.hindiLabel else mode.label,
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        },
                                        modifier = Modifier.testTag("vision_scan_mode_${mode.id}")
                                    )
                                }
                            }

                            if (selectedScanMode == VisionScanMode.COMPONENT_INSPECTION) {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(focusSystems, key = { it.id }) { sys ->
                                        FilterChip(
                                            selected = sys.id == activeFocus.id,
                                            onClick = { selectedFocusId = sys.id },
                                            label = { Text(sys.label, style = MaterialTheme.typography.labelSmall) },
                                            modifier = Modifier.testTag("engine_focus_${sys.id}")
                                        )
                                    }
                                }
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Translate, contentDescription = null, modifier = Modifier.size(16.dp))
                                FilterChip(
                                    selected = responseLangCode == "en",
                                    onClick = { responseLangCode = "en" },
                                    label = { Text("English") },
                                    modifier = Modifier.testTag("vision_lang_en")
                                )
                                FilterChip(
                                    selected = responseLangCode == "hi",
                                    onClick = { responseLangCode = "hi" },
                                    label = { Text("हिन्दी (Hindi)") },
                                    modifier = Modifier.testTag("vision_lang_hi")
                                )
                            }

                            HorizontalDivider()

                            Text(
                                text = "3. Optional Issue Description",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                QUICK_SYMPTOM_TAGS.forEach { tag ->
                                    val active = tag in selectedTags
                                    FilterChip(
                                        selected = active,
                                        onClick = {
                                            selectedTags = if (active) selectedTags - tag else selectedTags + tag
                                        },
                                        label = { Text(tag, style = MaterialTheme.typography.labelSmall) },
                                        modifier = Modifier.testTag("symptom_tag_${tag.lowercase().replace(Regex("[^a-z0-9]"), "_")}")
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = technicianNotes,
                                onValueChange = { technicianNotes = it },
                                label = { Text("Describe symptoms, noise, leak, or warning light behavior") },
                                minLines = 2,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("photo_scanner_notes_input")
                            )

                            OutlinedButton(
                                onClick = {
                                    val intent = android.content.Intent(android.speech.RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                        putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE_MODEL, android.speech.RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                        putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE, if (responseLangCode == "hi") "hi-IN" else "en-US")
                                        putExtra(android.speech.RecognizerIntent.EXTRA_PROMPT, if (responseLangCode == "hi") "अपनी समस्या बोलकर बताएं (Gemini AI)..." else "Speak symptoms for Gemini AI...")
                                    }
                                    runCatching {
                                        speechRecognizerLauncher.launch(intent)
                                    }.onFailure {
                                        localFeedbackBanner = "Voice recognition not supported on this device."
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("voice_record_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Mic,
                                    contentDescription = "Record voice assistant",
                                    tint = tvaColors.cyanLight
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (responseLangCode == "hi") "🎙️ बोलकर समस्या दर्ज करें (Gemini Voice)" else "🎙️ Record Voice for Gemini Assist",
                                    fontWeight = FontWeight.Bold,
                                    color = tvaColors.cyanLight
                                )
                            }

                            val isScanning = visionScanState is VisionAnalysisUiState.Loading
                            Button(
                                onClick = {
                                    repairOrderSaved = false
                                    localFeedbackBanner = null
                                    onStartVisionScan(
                                        workingBitmap,
                                        selectedVehicleType,
                                        selectedScanMode,
                                        combinedIssueDescription(),
                                        responseLangCode,
                                        false
                                    )
                                },
                                enabled = workingBitmap != null && !isScanning,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = tvaColors.accentAmber,
                                    contentColor = tvaColors.onAccentAmber
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .testTag(
                                        if (activeInputMode == "GALLERY") "run_gallery_ai_analysis_button" else "vision_start_ai_analysis_button"
                                    )
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Start AI Analysis", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Gemini Vision Result States (Camera & Gallery)
            if (activeInputMode != "PRESETS") {
                when (visionScanState) {
                    VisionAnalysisUiState.Idle -> Unit

                    is VisionAnalysisUiState.Loading -> {
                        item {
                            val progress = ((visionScanState.stage.index + 1).toFloat() / visionScanState.totalStages.toFloat()).coerceIn(0.1f, 1f)
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("vision_loading_card"),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.5.dp, tvaColors.accentAmber)
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Step ${visionScanState.stage.index + 1} of ${visionScanState.totalStages}",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = tvaColors.accentAmber
                                        )
                                        TextButton(
                                            onClick = onCancelVisionScan,
                                            modifier = Modifier.testTag("vision_cancel_scan_button")
                                        ) {
                                            Text("Cancel")
                                        }
                                    }
                                    LinearProgressIndicator(
                                        progress = { progress },
                                        color = tvaColors.accentAmber,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                    )
                                    Text(
                                        text = visionScanState.stage.labelFor(responseLangCode),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Inspecting image pixels with Gemini Vision...",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    is VisionAnalysisUiState.Error -> {
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("vision_error_card"),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.5.dp, tvaColors.danger)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (visionScanState.isAppCheckError) Icons.Default.Security else Icons.Default.Warning,
                                            contentDescription = null,
                                            tint = tvaColors.danger
                                        )
                                        Text(
                                            text = when {
                                                visionScanState.isNonAutomotive -> "Non-Automotive Image"
                                                visionScanState.isQualityIssue -> "Image Check Needed"
                                                visionScanState.isAppCheckError -> "App Verification Required"
                                                else -> "Analysis Interrupted"
                                            },
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = tvaColors.danger
                                        )
                                    }
                                    Text(
                                        text = visionScanState.userMessage,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    if (visionScanState.troubleshootingHint.isNotBlank()) {
                                        Text(
                                            text = visionScanState.troubleshootingHint,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        if (visionScanState.canRetry && workingBitmap != null) {
                                            Button(
                                                onClick = {
                                                    onStartVisionScan(
                                                        workingBitmap,
                                                        selectedVehicleType,
                                                        selectedScanMode,
                                                        combinedIssueDescription(),
                                                        responseLangCode,
                                                        visionScanState.isAppCheckError
                                                    )
                                                },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .minimumInteractiveComponentSize()
                                                    .testTag("vision_error_retry_button")
                                            ) {
                                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(if (visionScanState.isAppCheckError) "Refresh & Retry" else "Retry")
                                            }
                                        }
                                        OutlinedButton(
                                            onClick = { clearActiveImage() },
                                            modifier = Modifier
                                                .weight(1f)
                                                .minimumInteractiveComponentSize()
                                                .testTag("vision_error_change_image_button")
                                        ) {
                                            Text("Change Image")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    is VisionAnalysisUiState.Success -> {
                        val report = visionScanState.report
                        val bookmarkKey = "SCAN:${report.identification}"
                        val isBookmarked = bookmarks.any { it.itemKey == bookmarkKey }

                        if (workingBitmap != null && !report.languageCode.equals(responseLangCode, ignoreCase = true)) {
                            item {
                                val targetLangLabel = if (responseLangCode == "hi") "हिन्दी (Hindi)" else "English"
                                Surface(
                                    color = tvaColors.accentAmberSoft,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, tvaColors.accentAmber.copy(alpha = 0.6f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (responseLangCode == "hi") {
                                                "पूरी रिपोर्ट हिन्दी में देखने के लिए री-स्कैन करें:"
                                            } else {
                                                "Re-generate full report in English?"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        OutlinedButton(
                                            onClick = {
                                                onStartVisionScan(
                                                    workingBitmap,
                                                    selectedVehicleType,
                                                    selectedScanMode,
                                                    combinedIssueDescription(),
                                                    responseLangCode,
                                                    false
                                                )
                                            },
                                            modifier = Modifier.testTag("vision_rerun_language_button")
                                        ) {
                                            Text(targetLangLabel, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            VisionStructuredReportView(
                                report = report,
                                relatedCatalog = visionScanState.relatedCatalog,
                                previewBitmap = workingBitmap,
                                isSavedToHistory = visionScanState.savedScanId != null,
                                isBookmarked = isBookmarked,
                                repairOrderSaved = repairOrderSaved,
                                onSaveScanWithConsent = { showSaveConsentDialog = true },
                                onDownloadPdf = {
                                    triggerPdfAction(
                                        report = report,
                                        catalog = visionScanState.relatedCatalog,
                                        notes = technicianNotes,
                                        bmp = workingBitmap,
                                        shareInsteadOfDownload = false
                                    )
                                },
                                onSharePdf = {
                                    triggerPdfAction(
                                        report = report,
                                        catalog = visionScanState.relatedCatalog,
                                        notes = technicianNotes,
                                        bmp = workingBitmap,
                                        shareInsteadOfDownload = true
                                    )
                                },
                                onToggleBookmark = {
                                    onToggleBookmark(
                                        bookmarkKey,
                                        "PHOTO_SCAN",
                                        report.identification,
                                        report.immediateAction.ifBlank { report.mainFunction }
                                    )
                                },
                                onLogRepairOrder = {
                                    onSaveRepairOrder(
                                        report.identification.take(140),
                                        report.vehicleType.machineDomain,
                                        "TVA AI Vision Scan",
                                        combinedIssueDescription().ifBlank { report.imageObservations.joinToString("; ") }.ifBlank { report.mainFunction },
                                        report.relatedDtcCodes.joinToString(", "),
                                        report.possibleFaults.joinToString("; ") { "${it.title}: ${it.cause}" }.ifBlank { report.mainFunction },
                                        report.repairRecommendations.ifEmpty { report.inspectionSteps }.joinToString(" | "),
                                        report.severity.legacySeverity
                                    )
                                    repairOrderSaved = true
                                },
                                onOpenDtc = onOpenDtc,
                                onFindPart = onFindPart
                            )
                        }

                        item {
                            VisionFollowUpChatCard(
                                report = report,
                                turns = visionFollowUpTurns,
                                isLoading = isVisionFollowUpLoading,
                                errorMessage = visionFollowUpError,
                                selectedLanguageCode = responseLangCode,
                                onSelectLanguageCode = { responseLangCode = it },
                                onAskQuestion = { question ->
                                    onAskVisionFollowUp(workingBitmap, question, responseLangCode, false)
                                },
                                onRetryLast = {
                                    onRetryVisionFollowUp(workingBitmap, responseLangCode, false)
                                }
                            )
                        }
                    }
                }
            } else {
                // Preserved OEM Preset Inspection Report Flow
                when (photoScanState) {
                    AiLoadState.Idle -> Unit
                    AiLoadState.Loading -> {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, tvaColors.accentAmber)
                            ) {
                                Text(
                                    text = "Running OEM Workshop Reference Inspection...",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(18.dp)
                                )
                            }
                        }
                    }
                    is AiLoadState.Success -> {
                        val res = photoScanState.data
                        val bookmarkKey = "SCAN:${res.componentIdentified}"
                        val isBookmarked = bookmarks.any { it.itemKey == bookmarkKey }
                        item {
                            LegacyPresetReportCard(
                                result = res,
                                isBookmarked = isBookmarked,
                                repairOrderSaved = repairOrderSaved,
                                onToggleBookmark = {
                                    onToggleBookmark(bookmarkKey, "PHOTO_SCAN", res.componentIdentified, res.probableRootCause)
                                },
                                onLogRepairOrder = {
                                    val machineType = if (res.componentIdentified.contains("JCB", ignoreCase = true) ||
                                        res.relatedDtc.startsWith("JCB", ignoreCase = true)
                                    ) "JCB" else "CAR"
                                    onSaveRepairOrder(
                                        res.componentIdentified.take(140),
                                        machineType,
                                        "OEM Reference Inspection",
                                        combinedIssueDescription().ifBlank { res.visualObservations },
                                        res.relatedDtc,
                                        res.detectedIssues.joinToString("; ").ifBlank { res.visualObservations },
                                        res.recommendedChecks.joinToString(" | "),
                                        res.severity
                                    )
                                    repairOrderSaved = true
                                },
                                onOpenDtc = onOpenDtc,
                                onFindPart = onFindPart
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSaveConsentDialog) {
        AlertDialog(
            onDismissRequest = { showSaveConsentDialog = false },
            title = { Text("Save Private Scan & Report?") },
            text = {
                Text(
                    "Your scanned image will be stored privately inside TVA app storage and its structured report will be saved to your scan history. It is never posted publicly or placed in the device gallery."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSaveConsentDialog = false
                        val scanId = "vscan_${UUID.randomUUID().toString().replace("-", "").take(16)}"
                        val bmp = workingBitmap
                        val localPath = if (bmp != null && !bmp.isRecycled) {
                            runCatching { VisionImageUtils.savePrivateScanImage(context, scanId, bmp) }.getOrDefault("")
                        } else {
                            ""
                        }
                        val thumbB64 = if (bmp != null && !bmp.isRecycled) {
                            runCatching { VisionImageUtils.encodeCompactThumbnailBase64(bmp) }.getOrDefault("")
                        } else {
                            ""
                        }
                        onSaveVisionScan(scanId, localPath, thumbB64, technicianNotes.trim())
                    },
                    modifier = Modifier.testTag("vision_save_consent_confirm_button")
                ) {
                    Text("Confirm & Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveConsentDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    VisionScanHistoryDialogs(
        editingEntity = editingHistoryEntity,
        editedNotesDraft = editedHistoryNotesDraft,
        onNotesDraftChange = { editedHistoryNotesDraft = it },
        onDismissEdit = { editingHistoryEntity = null },
        onConfirmEdit = { scanId, notes ->
            onUpdateSavedScanNotes(scanId, notes)
            editingHistoryEntity = null
        },
        deletingEntity = deletingHistoryEntity,
        onDismissDelete = { deletingHistoryEntity = null },
        onConfirmDelete = { scanId, localPath ->
            onDeleteSavedVisionScan(scanId, localPath)
            deletingHistoryEntity = null
        }
    )
}

@Composable
private fun LegacyPresetReportCard(
    result: PhotoAnalysisResult,
    isBookmarked: Boolean,
    repairOrderSaved: Boolean,
    onToggleBookmark: () -> Unit,
    onLogRepairOrder: () -> Unit,
    onOpenDtc: (String) -> Unit,
    onFindPart: (String) -> Unit
) {
    val tvaColors = LocalTvaColors.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("photo_analysis_result_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, tvaColors.accentAmber)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SeverityBadge(severity = result.severity)
                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.testTag("camera_bookmark_scan_button")
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "Bookmark OEM inspection"
                    )
                }
            }
            Text(
                text = result.componentIdentified,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold
            )
            Text(text = "Visual Observations: ${result.visualObservations}", style = MaterialTheme.typography.bodyMedium)
            Text(text = "Probable Root Cause: ${result.probableRootCause}", style = MaterialTheme.typography.bodyMedium)
            result.recommendedChecks.forEachIndexed { idx, step ->
                Text(text = "${idx + 1}. $step", style = MaterialTheme.typography.bodySmall)
            }
            Button(
                onClick = onLogRepairOrder,
                enabled = !repairOrderSaved,
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("camera_log_repair_order_button")
            ) {
                Icon(if (repairOrderSaved) Icons.Default.CheckCircle else Icons.Default.Build, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (repairOrderSaved) "Saved to Cloud Repair Orders" else "Log Issue as Cloud Repair Order")
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (result.relatedDtc.isNotBlank()) {
                    OutlinedButton(
                        onClick = { onOpenDtc(result.relatedDtc) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("camera_open_dtc_button")
                    ) { Text("DTC ${result.relatedDtc}") }
                }
                if (result.recommendedPartQuery.isNotBlank()) {
                    OutlinedButton(
                        onClick = { onFindPart(result.recommendedPartQuery) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("camera_find_part_button")
                    ) {
                        Icon(Icons.Default.ShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Find Part")
                    }
                }
            }
        }
    }
}
