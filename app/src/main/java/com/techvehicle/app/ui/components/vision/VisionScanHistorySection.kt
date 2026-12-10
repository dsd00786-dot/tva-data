package com.techvehicle.app.ui.components.vision

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.techvehicle.app.data.local.VisionScanHistoryEntity
import com.techvehicle.app.data.model.ScanVehicleType
import com.techvehicle.app.data.model.VisionSeverity
import com.techvehicle.app.data.vision.VisionImageUtils
import com.techvehicle.app.ui.components.EmptyStateCard
import com.techvehicle.app.ui.components.liquidGlassSurface
import com.techvehicle.app.ui.theme.LocalTvaColors

@Composable
fun VisionScanHistoryList(
    scans: List<VisionScanHistoryEntity>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onOpenScan: (VisionScanHistoryEntity) -> Unit,
    onRequestEditNotes: (VisionScanHistoryEntity) -> Unit,
    onRequestDeleteScan: (VisionScanHistoryEntity) -> Unit,
    onDownloadPdf: (VisionScanHistoryEntity) -> Unit,
    onSharePdf: (VisionScanHistoryEntity) -> Unit
) {
    val tvaColors = LocalTvaColors.current

    val filtered = remember(scans, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            scans
        } else {
            scans.filter { item ->
                item.title.contains(q, ignoreCase = true) ||
                    item.technicalName.contains(q, ignoreCase = true) ||
                    item.category.contains(q, ignoreCase = true) ||
                    item.vehicleType.contains(q, ignoreCase = true) ||
                    item.userNotes.contains(q, ignoreCase = true)
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            placeholder = { Text("Search saved scans by part, vehicle, or notes...") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("vision_history_search_input")
        )

        if (filtered.isEmpty()) {
            EmptyStateCard(
                icon = Icons.Default.CameraAlt,
                title = if (scans.isEmpty()) "No Saved AI Vision Scans Yet" else "No Matching Scans Found",
                tip = if (scans.isEmpty()) {
                    "Run a vehicle scan and tap Save Scan to keep private diagnostic reports here."
                } else {
                    "Try searching with a different component name, vehicle type, or keyword."
                }
            )
        } else {
            filtered.forEach { entity ->
                val thumb = remember(entity.id, entity.thumbnailBase64, entity.localImagePath) {
                    VisionImageUtils.decodeThumbnailBase64(entity.thumbnailBase64)
                        ?: VisionImageUtils.loadPrivateScanImage(entity.localImagePath)
                }
                val sev = VisionSeverity.fromRaw(entity.severity)
                val (sevBg, sevFg) = when (sev) {
                    VisionSeverity.CRITICAL -> tvaColors.dangerSoft to tvaColors.danger
                    VisionSeverity.CAUTION -> tvaColors.warningSoft to tvaColors.warning
                    VisionSeverity.INFORMATIONAL -> tvaColors.infoBlueSoft to tvaColors.infoBlue
                }
                val vehicleObj = ScanVehicleType.fromId(entity.vehicleType)
                val isItemHindi = entity.languageCode.equals("hi", ignoreCase = true)
                val vehicleLabel = if (isItemHindi) vehicleObj.hindiName else vehicleObj.displayName
                val sevText = if (isItemHindi) "${sev.hindiLabel} • ${sev.label.uppercase()}" else sev.label.uppercase()

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlassSurface(shape = RoundedCornerShape(16.dp), accentGlow = sevFg.copy(alpha = 0.4f))
                        .testTag("vision_history_card_${entity.id}"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (thumb != null && !thumb.isRecycled) {
                                val bmp = remember(thumb) { thumb.asImageBitmap() }
                                Image(
                                    bitmap = bmp,
                                    contentDescription = entity.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.CameraAlt, contentDescription = null)
                                }
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(color = sevBg, shape = RoundedCornerShape(6.dp)) {
                                        Text(
                                            text = sevText,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = sevFg,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    Text(
                                        text = vehicleLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = tvaColors.infoBlue,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Text(
                                    text = entity.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = entity.category,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (entity.userNotes.isNotBlank()) {
                            Text(
                                text = "Notes: ${entity.userNotes}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = { onOpenScan(entity) },
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("vision_history_open_${entity.id}")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Open")
                            }
                            IconButton(
                                onClick = { onRequestEditNotes(entity) },
                                modifier = Modifier.testTag("vision_history_edit_notes_${entity.id}")
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit notes")
                            }
                            IconButton(
                                onClick = { onDownloadPdf(entity) },
                                modifier = Modifier.testTag("vision_history_pdf_${entity.id}")
                            ) {
                                Icon(Icons.Default.Download, contentDescription = "Download PDF")
                            }
                            IconButton(
                                onClick = { onSharePdf(entity) },
                                modifier = Modifier.testTag("vision_history_share_${entity.id}")
                            ) {
                                Icon(Icons.Default.Share, contentDescription = "Share report")
                            }
                            IconButton(
                                onClick = { onRequestDeleteScan(entity) },
                                modifier = Modifier.testTag("vision_history_delete_${entity.id}")
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete saved scan", tint = tvaColors.danger)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VisionScanHistoryDialogs(
    editingEntity: VisionScanHistoryEntity?,
    editedNotesDraft: String,
    onNotesDraftChange: (String) -> Unit,
    onDismissEdit: () -> Unit,
    onConfirmEdit: (String, String) -> Unit,
    deletingEntity: VisionScanHistoryEntity?,
    onDismissDelete: () -> Unit,
    onConfirmDelete: (String, String) -> Unit
) {
    val tvaColors = LocalTvaColors.current

    editingEntity?.let { entity ->
        Dialog(
            onDismissRequest = onDismissEdit,
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = AlertDialogDefaults.containerColor,
                tonalElevation = AlertDialogDefaults.TonalElevation,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .widthIn(max = 520.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Edit Scan Notes",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedTextField(
                        value = editedNotesDraft,
                        onValueChange = onNotesDraftChange,
                        label = { Text("Technician or Owner Notes") },
                        minLines = 3,
                        maxLines = 5,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("vision_edit_notes_dialog_input")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = onDismissEdit) {
                            Text("Cancel")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = { onConfirmEdit(entity.id, editedNotesDraft.trim()) },
                            modifier = Modifier.testTag("vision_edit_notes_save_button")
                        ) {
                            Text("Save Notes")
                        }
                    }
                }
            }
        }
    }

    deletingEntity?.let { entity ->
        Dialog(
            onDismissRequest = onDismissDelete,
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = AlertDialogDefaults.containerColor,
                tonalElevation = AlertDialogDefaults.TonalElevation,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .widthIn(max = 520.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Delete Saved Scan?",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Remove '${entity.title}' and its private diagnostic photo permanently?",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = onDismissDelete) {
                            Text("Cancel")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = { onConfirmDelete(entity.id, entity.localImagePath) },
                            colors = ButtonDefaults.buttonColors(containerColor = tvaColors.danger),
                            modifier = Modifier.testTag("vision_delete_confirm_button")
                        ) {
                            Text("Delete")
                        }
                    }
                }
            }
        }
    }
}
