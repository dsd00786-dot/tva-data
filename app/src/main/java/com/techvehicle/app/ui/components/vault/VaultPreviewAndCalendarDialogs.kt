package com.techvehicle.app.ui.components.vault

import android.Manifest
import android.graphics.Bitmap
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.Button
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.techvehicle.app.data.local.DocumentEntity
import com.techvehicle.app.data.local.VaultFolderEntity
import com.techvehicle.app.data.local.VaultLogEntity
import com.techvehicle.app.data.local.VaultReminderPrefsEntity
import com.techvehicle.app.data.local.VehicleEntity
import com.techvehicle.app.data.model.ExpiryReminderTier
import com.techvehicle.app.data.model.ManagedFuelType
import com.techvehicle.app.data.model.VaultCategoryCatalog
import com.techvehicle.app.data.model.VaultDashboardMetrics
import com.techvehicle.app.data.model.VaultExpiryEngine
import com.techvehicle.app.data.model.VaultFileTypeFilter
import com.techvehicle.app.data.model.VaultReminderAlert
import com.techvehicle.app.data.model.VaultSearchEngine
import com.techvehicle.app.data.model.VaultVehicleType
import com.techvehicle.app.data.vault.VaultFileActionOutcome
import com.techvehicle.app.data.vault.VaultFileManager
import com.techvehicle.app.data.vault.VaultInventoryPdfGenerator
import com.techvehicle.app.data.vault.VaultNotificationHelper
import com.techvehicle.app.data.vision.VisionImageUtils
import com.techvehicle.app.ui.theme.LocalTvaColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun VaultDocumentPreviewDialog(
    doc: DocumentEntity,
    onDismiss: () -> Unit,
    onDownload: (DocumentEntity) -> Unit,
    onShare: (DocumentEntity) -> Unit,
    onEdit: (DocumentEntity) -> Unit,
    onReplace: (DocumentEntity) -> Unit,
    onMoveToTrash: (DocumentEntity) -> Unit
) {
    val context = LocalContext.current
    val tvaColors = LocalTvaColors.current
    val fileKind = remember(doc) { VaultSearchEngine.inferFileKind(doc) }
    val expiryInfo = remember(doc) { VaultExpiryEngine.evaluate(doc) }
    val localFile = remember(doc) { VaultFileManager.resolveDocumentFile(doc) }

    var isFullScreen by rememberSaveable { mutableStateOf(false) }
    var zoomScale by rememberFloatStateOfCompat(1f)
    var rotationDeg by remember { mutableIntStateOf(0) }
    var pdfPageIndex by remember { mutableIntStateOf(0) }
    var pdfPageCount by remember { mutableIntStateOf(doc.pageCount.coerceAtLeast(1)) }
    var renderedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isLoadingPreview by remember { mutableStateOf(true) }

    LaunchedEffect(doc.id, pdfPageIndex, fileKind) {
        isLoadingPreview = true
        renderedBitmap = withContext(Dispatchers.IO) {
            val resolvedFile = localFile ?: VaultFileManager.ensureLocalFileAvailable(context, doc.userId, doc)
            when (fileKind) {
                VaultFileTypeFilter.PDF -> {
                    if (resolvedFile != null) {
                        val (bmp, count) = VaultFileManager.renderPdfPage(resolvedFile, pdfPageIndex)
                        if (count > 0) pdfPageCount = count
                        bmp ?: VisionImageUtils.decodeThumbnailBase64(doc.thumbnailBase64)
                    } else {
                        VisionImageUtils.decodeThumbnailBase64(doc.thumbnailBase64)
                    }
                }
                VaultFileTypeFilter.IMAGE,
                VaultFileTypeFilter.OTHER,
                VaultFileTypeFilter.ALL -> {
                    if (resolvedFile != null) {
                        android.graphics.BitmapFactory.decodeFile(resolvedFile.absolutePath)
                            ?: VaultFileManager.loadBitmapForPreview(context, doc)
                    } else {
                        VaultFileManager.loadBitmapForPreview(context, doc)
                    }
                }
            }
        }
        isLoadingPreview = false
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .then(
                    if (isFullScreen) {
                        Modifier.fillMaxSize()
                    } else {
                        Modifier
                            .fillMaxWidth(0.95f)
                            .fillMaxHeight(0.88f)
                            .widthIn(max = 720.dp)
                    }
                )
                .testTag("vault_preview_dialog"),
            shape = RoundedCornerShape(if (isFullScreen) 0.dp else 20.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = doc.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${VaultCategoryCatalog.resolveDisplayCategory(doc)} • ${doc.vehicleNumber}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = { isFullScreen = !isFullScreen },
                        modifier = Modifier.testTag("vault_preview_fullscreen_toggle")
                    ) {
                        Icon(
                            imageVector = if (isFullScreen) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                            contentDescription = "Toggle full screen"
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("vault_preview_close_button")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close preview")
                    }
                }
                HorizontalDivider()

                // Canvas / Viewer area
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                        .pointerInput(renderedBitmap) {
                            detectTransformGestures { _, _, zoom, _ ->
                                zoomScale = (zoomScale * zoom).coerceIn(1f, 3.5f)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        isLoadingPreview -> {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(24.dp)
                            ) {
                                LinearProgressIndicator(modifier = Modifier.width(160.dp))
                                Text("Preparing preview...", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        renderedBitmap != null -> {
                            Image(
                                bitmap = renderedBitmap!!.asImageBitmap(),
                                contentDescription = doc.title,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(12.dp)
                                    .graphicsLayer {
                                        scaleX = zoomScale
                                        scaleY = zoomScale
                                        rotationZ = rotationDeg.toFloat()
                                    }
                            )
                        }
                        else -> {
                            Card(
                                modifier = Modifier
                                    .padding(24.dp)
                                    .widthIn(max = 380.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PictureAsPdf,
                                        contentDescription = null,
                                        modifier = Modifier.size(44.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = doc.fileName.ifBlank { doc.title },
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = if (doc.localFilePath.isBlank() && doc.imageUri.isBlank()) {
                                            "Metadata record only — attach or scan a PDF/photo using Replace File."
                                        } else {
                                            "In-app rendering is unavailable for '.${doc.fileExtension.ifBlank { "file" }}'. Download the original file to view externally."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                    Button(onClick = { onDownload(doc) }) {
                                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Download Original")
                                    }
                                }
                            }
                        }
                    }

                    // Floating zoom / PDF page controls
                    if (renderedBitmap != null) {
                        Surface(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(12.dp),
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            shadowElevation = 4.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (fileKind == VaultFileTypeFilter.PDF && pdfPageCount > 1) {
                                    IconButton(
                                        onClick = { if (pdfPageIndex > 0) pdfPageIndex-- },
                                        enabled = pdfPageIndex > 0
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous page")
                                    }
                                    Text(
                                        text = "Page ${pdfPageIndex + 1}/$pdfPageCount",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    IconButton(
                                        onClick = { if (pdfPageIndex < pdfPageCount - 1) pdfPageIndex++ },
                                        enabled = pdfPageIndex < pdfPageCount - 1
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next page")
                                    }
                                    Spacer(Modifier.width(4.dp))
                                }
                                IconButton(onClick = { zoomScale = (zoomScale - 0.5f).coerceAtLeast(1f) }) {
                                    Icon(Icons.Default.ZoomOut, contentDescription = "Zoom out")
                                }
                                Text(
                                    text = "${(zoomScale * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                IconButton(onClick = { zoomScale = (zoomScale + 0.5f).coerceAtMost(3.5f) }) {
                                    Icon(Icons.Default.ZoomIn, contentDescription = "Zoom in")
                                }
                                if (fileKind == VaultFileTypeFilter.IMAGE) {
                                    IconButton(onClick = { rotationDeg = (rotationDeg + 90) % 360 }) {
                                        Icon(Icons.AutoMirrored.Filled.RotateRight, contentDescription = "Rotate 90°")
                                    }
                                }
                            }
                        }
                    }
                }

                // Metadata strip + Action Footer
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val badgeColor = when {
                            expiryInfo.tier == ExpiryReminderTier.EXPIRED -> tvaColors.danger
                            expiryInfo.tier.isExpiringSoon -> tvaColors.warning
                            else -> tvaColors.success
                        }
                        Text(
                            text = expiryInfo.detailText,
                            style = MaterialTheme.typography.bodySmall,
                            color = badgeColor,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        if (doc.fileSizeBytes > 0L) {
                            Text(
                                text = VaultSearchEngine.formatBytes(doc.fileSizeBytes),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (doc.documentNumber.isNotBlank() || doc.issuingAuthority.isNotBlank() || doc.issueDate.isNotBlank()) {
                        Text(
                            text = listOfNotNull(
                                doc.documentNumber.takeIf { it.isNotBlank() }?.let { "Doc #: $it" },
                                doc.issueDate.takeIf { it.isNotBlank() }?.let { "Issued: $it" },
                                doc.issuingAuthority.takeIf { it.isNotBlank() }?.let { "By: $it" }
                            ).joinToString(" • "),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (doc.description.isNotBlank()) {
                        Text(
                            text = doc.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(onClick = { onDownload(doc) }) {
                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Download")
                        }
                        OutlinedButton(onClick = { onShare(doc) }) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Share")
                        }
                        OutlinedButton(onClick = {
                            onDismiss()
                            onEdit(doc)
                        }) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Edit")
                        }
                        OutlinedButton(onClick = {
                            onDismiss()
                            onReplace(doc)
                        }) {
                            Icon(Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Replace")
                        }
                        if (!doc.isTrashed) {
                            OutlinedButton(onClick = {
                                onMoveToTrash(doc)
                                onDismiss()
                            }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Trash")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun rememberFloatStateOfCompat(initial: Float) = remember { mutableFloatStateOf(initial) }

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VaultExpiryCalendarAndLogsDialog(
    documents: List<DocumentEntity>,
    alerts: List<VaultReminderAlert>,
    logs: List<VaultLogEntity>,
    reminderPrefs: VaultReminderPrefsEntity,
    metrics: VaultDashboardMetrics,
    onSaveReminderPrefs: (List<Int>, Boolean) -> Unit,
    onSelectDocument: (DocumentEntity) -> Unit,
    onPostMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val tvaColors = LocalTvaColors.current
    var selectedTab by rememberSaveable { mutableIntStateOf(0) } // 0=Calendar, 1=Reminders, 2=Activity & Storage
    var activeMonth by remember { mutableStateOf(YearMonth.now()) }
    var selectedDate by remember { mutableStateOf<LocalDate?>(null) }

    var selectedDays by remember(reminderPrefs.reminderDays) {
        mutableStateOf(reminderPrefs.reminderDays.ifEmpty { listOf(30, 15, 7, 1) }.toSet())
    }
    var notificationsEnabled by remember(reminderPrefs.localNotificationsEnabled) {
        mutableStateOf(reminderPrefs.localNotificationsEnabled)
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val sent = VaultNotificationHelper.dispatchLocalExpirySummary(context, alerts)
            onPostMessage(
                if (sent) "Local expiry notification dispatched." else "Notification channel enabled; no urgent expiries found."
            )
        } else {
            onPostMessage("Notification permission denied. In-app reminders remain active.")
        }
    }

    val docsByDate = remember(documents) {
        documents.filter { !it.isTrashed }.mapNotNull { doc ->
            VaultExpiryEngine.evaluate(doc).parsedExpiryDate?.let { date -> date to doc }
        }.groupBy({ it.first }, { it.second })
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.86f)
                .widthIn(max = 680.dp)
                .testTag("vault_calendar_dialog"),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Expiry Calendar, Alerts & Activity",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                TabRow(selectedTabIndex = selectedTab) {
                    Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Calendar") })
                    Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Alerts (${alerts.size})") })
                    Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Activity & Storage") })
                }

                when (selectedTab) {
                    0 -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(onClick = { activeMonth = activeMonth.minusMonths(1) }) {
                                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous month")
                                    }
                                    Text(
                                        text = "${activeMonth.month.getDisplayName(TextStyle.FULL, Locale.US)} ${activeMonth.year}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    IconButton(onClick = { activeMonth = activeMonth.plusMonths(1) }) {
                                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next month")
                                    }
                                }
                            }

                            item {
                                val firstOfMonth = activeMonth.atDay(1)
                                val leadingEmpty = (firstOfMonth.dayOfWeek.value - 1).coerceIn(0, 6)
                                val daysInMonth = activeMonth.lengthOfMonth()
                                val totalCells = leadingEmpty + daysInMonth
                                val rows = (totalCells + 6) / 7
                                val today = LocalDate.now()

                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth()) {
                                        listOf("M", "T", "W", "T", "F", "S", "S").forEach { d ->
                                            Text(
                                                text = d,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                    for (r in 0 until rows) {
                                        Row(modifier = Modifier.fillMaxWidth()) {
                                            for (c in 0 until 7) {
                                                val dayNum = r * 7 + c - leadingEmpty + 1
                                                if (dayNum in 1..daysInMonth) {
                                                    val cellDate = activeMonth.atDay(dayNum)
                                                    val cellDocs = docsByDate[cellDate].orEmpty()
                                                    val hasExpired = cellDocs.any { VaultExpiryEngine.evaluate(it).tier == ExpiryReminderTier.EXPIRED }
                                                    val isSel = selectedDate == cellDate
                                                    Box(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .height(44.dp)
                                                            .clip(RoundedCornerShape(8.dp))
                                                            .background(
                                                                when {
                                                                    isSel -> MaterialTheme.colorScheme.primaryContainer
                                                                    cellDate == today -> MaterialTheme.colorScheme.surfaceVariant
                                                                    else -> MaterialTheme.colorScheme.surface
                                                                }
                                                            )
                                                            .clickable {
                                                                selectedDate = if (isSel) null else cellDate
                                                            },
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                            Text(
                                                                text = "$dayNum",
                                                                style = MaterialTheme.typography.bodySmall,
                                                                fontWeight = if (cellDocs.isNotEmpty() || cellDate == today) FontWeight.Bold else FontWeight.Normal
                                                            )
                                                            if (cellDocs.isNotEmpty()) {
                                                                Box(
                                                                    modifier = Modifier
                                                                        .size(6.dp)
                                                                        .clip(CircleShape)
                                                                        .background(if (hasExpired) tvaColors.danger else tvaColors.warning)
                                                                )
                                                            }
                                                        }
                                                    }
                                                } else {
                                                    Spacer(modifier = Modifier.weight(1f))
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            val dayDocs = if (selectedDate != null) {
                                docsByDate[selectedDate].orEmpty()
                            } else {
                                docsByDate.entries
                                    .filter { it.key.year == activeMonth.year && it.key.month == activeMonth.month }
                                    .flatMap { it.value }
                            }

                            item {
                                Text(
                                    text = if (selectedDate != null) {
                                        "Expiries on $selectedDate (${dayDocs.size})"
                                    } else {
                                        "Expiries in ${activeMonth.month.getDisplayName(TextStyle.SHORT, Locale.US)} (${dayDocs.size})"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            if (dayDocs.isEmpty()) {
                                item {
                                    Text(
                                        text = "No document expiry dates fall on this selection.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            } else {
                                items(dayDocs, key = { it.id }) { doc ->
                                    val info = VaultExpiryEngine.evaluate(doc)
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                onDismiss()
                                                onSelectDocument(doc)
                                            },
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(doc.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                                Text("${doc.vehicleNumber} • ${info.detailText}", style = MaterialTheme.typography.bodySmall)
                                            }
                                            Text(
                                                text = info.badgeText,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (info.tier == ExpiryReminderTier.EXPIRED) tvaColors.danger else tvaColors.warning
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text("Smart Expiry Reminder Schedule", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = "Alerts highlight documents that are expired, expiring today, or within your chosen day thresholds.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            listOf(30, 15, 7, 1).forEach { day ->
                                                val active = day in selectedDays
                                                FilterChip(
                                                    selected = active,
                                                    onClick = {
                                                        selectedDays = if (active && selectedDays.size > 1) {
                                                            selectedDays - day
                                                        } else {
                                                            selectedDays + day
                                                        }
                                                    },
                                                    label = { Text("$day days before") }
                                                )
                                            }
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("On-Device Notification Alerts", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                                Text("Uses local Android notifications (optional)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            Switch(
                                                checked = notificationsEnabled,
                                                onCheckedChange = { notificationsEnabled = it }
                                            )
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Button(onClick = {
                                                onSaveReminderPrefs(selectedDays.toList(), notificationsEnabled)
                                            }) {
                                                Text("Save Schedule")
                                            }
                                            OutlinedButton(onClick = {
                                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                                    !VaultNotificationHelper.hasNotificationPermission(context)
                                                ) {
                                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                                } else {
                                                    val sent = VaultNotificationHelper.dispatchLocalExpirySummary(context, alerts)
                                                    onPostMessage(
                                                        if (sent) "Local expiry notification sent." else "No upcoming expiry alerts to notify."
                                                    )
                                                }
                                            }) {
                                                Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Notify Now")
                                            }
                                        }
                                    }
                                }
                            }

                            item {
                                Text(
                                    text = "Upcoming & Overdue Renewals (${alerts.size})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            if (alerts.isEmpty()) {
                                item {
                                    Text(
                                        text = "All active documents are up to date with zero urgent renewals.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            } else {
                                items(alerts, key = { it.document.id }) { alert ->
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                onDismiss()
                                                onSelectDocument(alert.document)
                                            }
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(alert.document.title, fontWeight = FontWeight.Bold)
                                                Text(
                                                    "${alert.document.vehicleNumber} • ${alert.expiryInfo.detailText}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Surface(
                                                color = if (alert.expiryInfo.tier == ExpiryReminderTier.EXPIRED) tvaColors.dangerSoft else tvaColors.warningSoft,
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text(
                                                    text = alert.expiryInfo.badgeText,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (alert.expiryInfo.tier == ExpiryReminderTier.EXPIRED) tvaColors.danger else tvaColors.warning,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text("Private On-Device Vault Storage", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = "Used: ${VaultSearchEngine.formatBytes(metrics.totalStorageBytes)} across ${metrics.totalDocuments} active document(s) + ${metrics.trashedDocuments} in Trash.",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        val usedFrac = (metrics.totalStorageBytes.toFloat() / (100f * 1024f * 1024f)).coerceIn(0.02f, 1f)
                                        LinearProgressIndicator(
                                            progress = { usedFrac },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(8.dp)
                                                .clip(RoundedCornerShape(4.dp))
                                        )
                                        Text(
                                            text = "Files are stored inside owner-isolated app-private storage (20 MB per file max), and metadata syncs securely to Firestore for your signed-in account.",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            item {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Recent Upload, Download & Share History (${logs.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                }
                            }

                            if (logs.isEmpty()) {
                                item {
                                    Text(
                                        text = "No activity recorded yet. Upload, download, or export a document to start your audit trail.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            } else {
                                items(logs, key = { it.id }) { log ->
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                    ) {
                                        Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(log.actionType, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                                Text(log.eventDateIso.take(16).replace("T", " "), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            Text(log.documentTitle, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                            if (log.details.isNotBlank()) {
                                                Text(log.details, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
                                    }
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
fun VaultVehicleProfileDialog(
    editingVehicle: VehicleEntity? = null,
    onDismiss: () -> Unit,
    onSave: (VehicleEntity) -> Unit
) {
    var selectedType by rememberSaveable { mutableStateOf(VaultVehicleType.fromId(editingVehicle?.vehicleType ?: "CAR")) }
    var name by rememberSaveable { mutableStateOf(editingVehicle?.name.orEmpty()) }
    var brand by rememberSaveable { mutableStateOf(editingVehicle?.brand.orEmpty()) }
    var model by rememberSaveable { mutableStateOf(editingVehicle?.model.orEmpty()) }
    var regNo by rememberSaveable { mutableStateOf(editingVehicle?.registrationNumber.orEmpty()) }
    var selectedFuel by rememberSaveable { mutableStateOf(ManagedFuelType.fromId(editingVehicle?.fuelType ?: "PETROL")) }
    var regYear by rememberSaveable { mutableStateOf(editingVehicle?.registrationYear.orEmpty()) }
    var photoUri by rememberSaveable { mutableStateOf(editingVehicle?.photoUri.orEmpty()) }
    var notes by rememberSaveable { mutableStateOf(editingVehicle?.notes.orEmpty()) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) photoUri = uri.toString()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .widthIn(max = 580.dp)
                .testTag("vault_vehicle_profile_dialog"),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (editingVehicle == null) "Add Vehicle Profile" else "Edit Vehicle Profile",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Text("Vehicle Category", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    VaultVehicleType.entries.forEach { vt ->
                        FilterChip(
                            selected = selectedType == vt,
                            onClick = { selectedType = vt },
                            label = { Text(vt.shortLabel) },
                            modifier = Modifier.testTag("vault_vehicle_type_${vt.id}")
                        )
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Vehicle Display Name *") },
                    placeholder = { Text("e.g., Site JCB 3DX or Family SUV") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("vault_vehicle_name_input")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = brand,
                        onValueChange = { brand = it },
                        label = { Text("Manufacturer") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = model,
                        onValueChange = { model = it },
                        label = { Text("Model") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = regNo,
                        onValueChange = { regNo = it.uppercase() },
                        label = { Text("Registration No *") },
                        placeholder = { Text("MH-12-AB-1234") },
                        singleLine = true,
                        modifier = Modifier.weight(1.4f).testTag("vault_vehicle_reg_input")
                    )
                    OutlinedTextField(
                        value = regYear,
                        onValueChange = { regYear = it.filter { ch -> ch.isDigit() }.take(4) },
                        label = { Text("Reg Year") },
                        placeholder = { Text("2024") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(0.9f)
                    )
                }

                Text("Fuel Type", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ManagedFuelType.entries.forEach { fuel ->
                        FilterChip(
                            selected = selectedFuel == fuel,
                            onClick = { selectedFuel = fuel },
                            label = { Text(fuel.labelEn) }
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    ) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (photoUri.isBlank()) "Attach Vehicle Photo" else "Change Photo")
                    }
                    if (photoUri.isNotBlank()) {
                        AsyncImage(
                            model = photoUri,
                            contentDescription = "Vehicle preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(44.dp).clip(RoundedCornerShape(8.dp))
                        )
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes (Optional)") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val finalReg = regNo.trim().uppercase().ifBlank { "UNREGISTERED" }
                            val finalName = name.trim().ifBlank {
                                listOf(brand.trim(), model.trim()).filter { it.isNotBlank() }.joinToString(" ").ifBlank { finalReg }
                            }
                            onSave(
                                (editingVehicle ?: VehicleEntity()).copy(
                                    vehicleType = selectedType.id,
                                    name = finalName,
                                    brand = brand.trim(),
                                    model = model.trim(),
                                    registrationNumber = finalReg,
                                    fuelType = selectedFuel.id,
                                    photoUri = photoUri,
                                    registrationYear = regYear.trim(),
                                    notes = notes.trim()
                                )
                            )
                        },
                        modifier = Modifier.testTag("vault_save_vehicle_button")
                    ) {
                        Text(if (editingVehicle == null) "Save Vehicle Folder" else "Update Vehicle")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VaultFolderEditorDialog(
    editingFolder: VaultFolderEntity? = null,
    onDismiss: () -> Unit,
    onSave: (VaultFolderEntity) -> Unit
) {
    var name by rememberSaveable { mutableStateOf(editingFolder?.name.orEmpty()) }
    var description by rememberSaveable { mutableStateOf(editingFolder?.description.orEmpty()) }
    var colorKey by rememberSaveable { mutableStateOf(editingFolder?.colorKey ?: "BLUE") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth().testTag("vault_folder_dialog")
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Folder, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (editingFolder == null) "Create Custom Folder" else "Rename Folder",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Folder Name *") },
                    placeholder = { Text("e.g., Highway Permits & Tax") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("vault_folder_name_input")
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("BLUE", "AMBER", "EMERALD", "ROSE", "VIOLET", "SLATE").forEach { key ->
                        FilterChip(
                            selected = colorKey == key,
                            onClick = { colorKey = key },
                            label = { Text(key.lowercase().replaceFirstChar { it.uppercase() }) }
                        )
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        enabled = name.trim().isNotEmpty(),
                        onClick = {
                            onSave(
                                (editingFolder ?: VaultFolderEntity()).copy(
                                    name = name.trim(),
                                    description = description.trim(),
                                    colorKey = colorKey
                                )
                            )
                        },
                        modifier = Modifier.testTag("vault_save_folder_button")
                    ) {
                        Text("Save Folder")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VaultInventoryExportDialog(
    vehicles: List<VehicleEntity>,
    documents: List<DocumentEntity>,
    onLogExport: (vehicleReg: String, details: String) -> Unit,
    onPostMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var selectedVehicle by remember { mutableStateOf<VehicleEntity?>(null) }
    var isExporting by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth().testTag("vault_export_inventory_dialog")
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Export Document Inventory PDF", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    text = "Creates a clean compliance inventory PDF listing categories, registration numbers, and expiry dates without attaching private document files.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text("Select Scope", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = selectedVehicle == null,
                        onClick = { selectedVehicle = null },
                        label = { Text("All Vehicles (${documents.count { !it.isTrashed }})") }
                    )
                    vehicles.forEach { veh ->
                        FilterChip(
                            selected = selectedVehicle?.id == veh.id,
                            onClick = { selectedVehicle = veh },
                            label = { Text(veh.name.take(18)) }
                        )
                    }
                }

                if (isExporting) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        enabled = !isExporting,
                        onClick = {
                            isExporting = true
                            scope.launch {
                                val res = withContext(Dispatchers.IO) {
                                    VaultInventoryPdfGenerator.generateInventorySummaryPdf(
                                        context = context,
                                        vehicles = vehicles,
                                        documents = documents,
                                        selectedVehicle = selectedVehicle
                                    )
                                }
                                isExporting = false
                                res.onSuccess { pdf ->
                                    when (val dl = VaultInventoryPdfGenerator.downloadInventoryPdf(context, pdf)) {
                                        is VaultFileActionOutcome.Success -> {
                                            onLogExport(
                                                selectedVehicle?.registrationNumber.orEmpty(),
                                                "Downloaded inventory PDF (${pdf.documentCount} docs)"
                                            )
                                            onPostMessage(dl.message)
                                            onDismiss()
                                        }
                                        is VaultFileActionOutcome.Error -> onPostMessage(dl.message)
                                    }
                                }.onFailure { err ->
                                    onPostMessage(err.localizedMessage ?: "Failed to generate inventory PDF.")
                                }
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Save PDF")
                    }

                    Button(
                        enabled = !isExporting,
                        onClick = {
                            isExporting = true
                            scope.launch {
                                val res = withContext(Dispatchers.IO) {
                                    VaultInventoryPdfGenerator.generateInventorySummaryPdf(
                                        context = context,
                                        vehicles = vehicles,
                                        documents = documents,
                                        selectedVehicle = selectedVehicle
                                    )
                                }
                                isExporting = false
                                res.onSuccess { pdf ->
                                    when (val sh = VaultInventoryPdfGenerator.shareInventoryPdf(context, pdf)) {
                                        is VaultFileActionOutcome.Success -> {
                                            onLogExport(
                                                selectedVehicle?.registrationNumber.orEmpty(),
                                                "Shared inventory PDF (${pdf.documentCount} docs)"
                                            )
                                            onPostMessage(sh.message)
                                            onDismiss()
                                        }
                                        is VaultFileActionOutcome.Error -> onPostMessage(sh.message)
                                    }
                                }.onFailure { err ->
                                    onPostMessage(err.localizedMessage ?: "Failed to share inventory PDF.")
                                }
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Share PDF")
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Close") }
                }
            }
        }
    }
}
