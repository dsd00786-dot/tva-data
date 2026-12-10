package com.techvehicle.app.ui.components.vision

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.techvehicle.app.R
import com.techvehicle.app.data.model.AiVisionStructuredReport
import com.techvehicle.app.data.model.RelatedCatalogBundle
import com.techvehicle.app.data.model.VisionConfidence
import com.techvehicle.app.data.model.VisionSeverity
import com.techvehicle.app.ui.components.liquidGlassSurface
import com.techvehicle.app.ui.components.openExternalUrl
import com.techvehicle.app.ui.theme.LocalTvaColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VisionStructuredReportView(
    report: AiVisionStructuredReport,
    relatedCatalog: RelatedCatalogBundle,
    previewBitmap: Bitmap?,
    isSavedToHistory: Boolean,
    isBookmarked: Boolean,
    repairOrderSaved: Boolean,
    onSaveScanWithConsent: () -> Unit,
    onDownloadPdf: () -> Unit,
    onSharePdf: () -> Unit,
    onToggleBookmark: () -> Unit,
    onLogRepairOrder: () -> Unit,
    onOpenDtc: (String) -> Unit,
    onFindPart: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val tvaColors = LocalTvaColors.current
    val isHindi = report.languageCode.equals("hi", ignoreCase = true)

    var expandOverview by rememberSaveable(report.identification) { mutableStateOf(true) }
    var expandHowItWorks by rememberSaveable(report.identification) { mutableStateOf(false) }
    var expandFaults by rememberSaveable(report.identification) { mutableStateOf(true) }
    var expandDiagnosis by rememberSaveable(report.identification) { mutableStateOf(true) }
    var expandRepair by rememberSaveable(report.identification) { mutableStateOf(true) }
    var expandSafety by rememberSaveable(report.identification) { mutableStateOf(true) }
    var expandRelated by rememberSaveable(report.identification) { mutableStateOf(true) }

    val (sevBg, sevFg) = when (report.severity) {
        VisionSeverity.CRITICAL -> tvaColors.dangerSoft to tvaColors.danger
        VisionSeverity.CAUTION -> tvaColors.warningSoft to tvaColors.warning
        VisionSeverity.INFORMATIONAL -> tvaColors.infoBlueSoft to tvaColors.infoBlue
    }
    val (confBg, confFg) = when (report.confidence) {
        VisionConfidence.HIGH -> tvaColors.successSoft to tvaColors.success
        VisionConfidence.MEDIUM -> tvaColors.warningSoft to tvaColors.warning
        VisionConfidence.LOW -> tvaColors.dangerSoft to tvaColors.danger
    }

    val severityText = if (isHindi) {
        "${report.severity.hindiLabel} (${report.severity.label})"
    } else {
        "Severity: ${report.severity.label.uppercase()}"
    }
    val confidenceText = if (isHindi) {
        "विश्वसनीयता: ${report.confidence.hindiLabel}"
    } else {
        "Confidence: ${report.confidence.label}"
    }
    val completedText = if (isHindi) "AI जांच पूर्ण" else "Analysis Completed"

    Card(
        modifier = modifier
            .fillMaxWidth()
            .liquidGlassSurface(shape = RoundedCornerShape(18.dp), accentGlow = sevFg.copy(alpha = 0.4f))
            .testTag("photo_analysis_result_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f)),
        border = BorderStroke(1.5.dp, sevFg.copy(alpha = 0.65f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Status Strip & Bookmark
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    StatusPill(text = severityText, bg = sevBg, fg = sevFg)
                    StatusPill(text = confidenceText, bg = confBg, fg = confFg)
                    StatusPill(
                        text = completedText,
                        bg = tvaColors.successSoft,
                        fg = tvaColors.success
                    )
                }
                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.testTag("camera_bookmark_scan_button")
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "Bookmark inspection"
                    )
                }
            }

            // Summary Banner with Thumbnail + Identification
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (previewBitmap != null && !previewBitmap.isRecycled) {
                    val imgBmp = remember(previewBitmap) { previewBitmap.asImageBitmap() }
                    Image(
                        bitmap = imgBmp,
                        contentDescription = report.identification,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(76.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = report.identification,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    if (report.technicalName.isNotBlank() && report.technicalName != report.identification) {
                        Text(
                            text = if (isHindi) "तकनीकी नाम: ${report.technicalName}" else "Technical: ${report.technicalName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (report.commonName.isNotBlank() && report.commonName != report.identification) {
                        Text(
                            text = if (isHindi) "सामान्य नाम: ${report.commonName}" else "Common: ${report.commonName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    val vName = if (isHindi) report.vehicleType.hindiName else report.vehicleType.displayName
                    Text(
                        text = "${report.category} • $vName",
                        style = MaterialTheme.typography.labelMedium,
                        color = tvaColors.infoBlue,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Visual Condition Meter
            val scoreColor = when (report.severity) {
                VisionSeverity.INFORMATIONAL -> tvaColors.success
                VisionSeverity.CAUTION -> tvaColors.warning
                VisionSeverity.CRITICAL -> tvaColors.danger
            }
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (isHindi) "कंडीशन इंडेक्स: ${report.visualHealthScore}/100" else "Visual Condition Index: ${report.visualHealthScore}/100",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isHindi) report.scanMode.hindiLabel else report.scanMode.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (report.visualHealthScore / 100f).coerceIn(0f, 1f) },
                        color = scoreColor,
                        trackColor = MaterialTheme.colorScheme.outline,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                }
            }

            // Immediate Action & Safety Advice Banner
            if (report.immediateAction.isNotBlank()) {
                Surface(
                    color = sevBg,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, sevFg.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vision_immediate_action_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = if (report.severity == VisionSeverity.INFORMATIONAL) Icons.Default.Info else Icons.Default.Warning,
                            contentDescription = null,
                            tint = sevFg,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = if (isHindi) "सुरक्षा सलाह व तुरंत कार्रवाई (Safety Advice)" else "Safety Advice & Immediate Action",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = sevFg
                            )
                            Text(
                                text = report.immediateAction,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Clarification Banner if Blurry / Vehicle Model Needed
            if (report.clarificationNeeded.isNotBlank()) {
                Surface(
                    color = tvaColors.accentAmberSoft,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lightbulb,
                            contentDescription = null,
                            tint = tvaColors.warning,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = report.clarificationNeeded,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // 1. Problem & Quick Overview
            ExpandableVisionSection(
                title = if (isHindi) "समस्या व पहचान (Problem Overview)" else "Problem & Overview",
                icon = Icons.Default.Info,
                expanded = expandOverview,
                onToggle = { expandOverview = !expandOverview },
                testTag = "vision_section_overview"
            ) {
                if (report.mainFunction.isNotBlank()) {
                    Text(
                        text = if (isHindi) "मुख्य कार्य: ${report.mainFunction}" else "Function: ${report.mainFunction}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                if (report.location.isNotBlank()) {
                    Text(
                        text = if (isHindi) "स्थान: ${report.location}" else "Location: ${report.location}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
                    )
                }
                if (report.imageObservations.isNotEmpty()) {
                    Text(
                        text = if (isHindi) "तस्वीर में क्या दिखा:" else "What Gemini Observed:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    report.imageObservations.forEach { obs ->
                        Text(text = "• $obs", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            // 2. How It Works
            if (report.workingPrinciple.isNotBlank()) {
                ExpandableVisionSection(
                    title = if (isHindi) "यह कैसे काम करता है (How It Works)" else "How It Works",
                    icon = Icons.Default.Engineering,
                    expanded = expandHowItWorks,
                    onToggle = { expandHowItWorks = !expandHowItWorks },
                    testTag = "vision_section_working"
                ) {
                    Text(
                        text = report.workingPrinciple,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            // 3. Causes & Possible Faults
            if (report.possibleFaults.isNotEmpty() || report.symptoms.isNotEmpty()) {
                ExpandableVisionSection(
                    title = if (isHindi) {
                        "संभावित कारण व दोष (${report.possibleFaults.size})"
                    } else {
                        "Possible Causes & Faults (${report.possibleFaults.size})"
                    },
                    icon = Icons.Default.Warning,
                    expanded = expandFaults,
                    onToggle = { expandFaults = !expandFaults },
                    testTag = "vision_section_faults"
                ) {
                    report.possibleFaults.forEach { fault ->
                        val fColor = when (fault.severity) {
                            VisionSeverity.CRITICAL -> tvaColors.danger
                            VisionSeverity.CAUTION -> tvaColors.warning
                            VisionSeverity.INFORMATIONAL -> tvaColors.infoBlue
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, fColor.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = fault.title,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = if (isHindi) fault.severity.hindiLabel else fault.severity.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = fColor,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                if (fault.cause.isNotBlank()) {
                                    Text(
                                        text = if (isHindi) "कारण: ${fault.cause}" else "Cause: ${fault.cause}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                if (fault.symptoms.isNotBlank()) {
                                    Text(
                                        text = if (isHindi) "लक्षण: ${fault.symptoms}" else "Symptoms: ${fault.symptoms}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                    if (report.symptoms.isNotEmpty()) {
                        Text(
                            text = if (isHindi) {
                                "मुख्य लक्षण: ${report.symptoms.joinToString(" • ")}"
                            } else {
                                "Common Symptoms: ${report.symptoms.joinToString(" • ")}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // 4. Diagnosis & Inspection
            if (report.inspectionSteps.isNotEmpty()) {
                ExpandableVisionSection(
                    title = if (isHindi) "जांच के कदम (Inspection Steps)" else "Diagnosis & Inspection Steps",
                    icon = Icons.Default.Search,
                    expanded = expandDiagnosis,
                    onToggle = { expandDiagnosis = !expandDiagnosis },
                    testTag = "vision_section_diagnosis"
                ) {
                    report.inspectionSteps.forEachIndexed { idx, step ->
                        Text(
                            text = "${idx + 1}. $step",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            // 5. Solutions & Repair Steps
            if (report.repairRecommendations.isNotEmpty() || report.requiredTools.isNotEmpty()) {
                ExpandableVisionSection(
                    title = if (isHindi) "समाधान व मरम्मत (Solutions)" else "Solutions & Repair Steps",
                    icon = Icons.Default.Build,
                    expanded = expandRepair,
                    onToggle = { expandRepair = !expandRepair },
                    testTag = "vision_section_repair"
                ) {
                    report.repairRecommendations.forEachIndexed { idx, rec ->
                        Text(
                            text = "${idx + 1}. $rec",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    if (report.requiredTools.isNotEmpty()) {
                        Text(
                            text = if (isHindi) "आवश्यक टूल्स:" else "Tools Needed:",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            report.requiredTools.forEach { tool ->
                                Surface(
                                    color = tvaColors.infoBlueSoft,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = tool,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = tvaColors.infoBlue,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 6. Safety Advice & Precautions
            if (report.safetyWarnings.isNotEmpty() || report.immediateAction.isNotBlank()) {
                ExpandableVisionSection(
                    title = if (isHindi) "सुरक्षा सलाह व सावधानियाँ (Safety Advice)" else "Safety Advice & Precautions",
                    icon = Icons.Default.Warning,
                    expanded = expandSafety,
                    onToggle = { expandSafety = !expandSafety },
                    tint = tvaColors.danger,
                    testTag = "vision_section_safety"
                ) {
                    Surface(
                        color = tvaColors.dangerSoft,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (report.safetyWarnings.isEmpty()) {
                                Text(
                                    text = "• ${report.immediateAction}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = tvaColors.danger,
                                    fontWeight = FontWeight.Medium
                                )
                            } else {
                                report.safetyWarnings.forEach { warn ->
                                    Text(
                                        text = "• $warn",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = tvaColors.danger,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 7. Related Systems & Genuine Catalog Cross-References Only
            if (!relatedCatalog.isEmpty || report.relatedDtcCodes.isNotEmpty() || report.relatedSystems.isNotEmpty() || report.additionalInformation.isNotBlank()) {
                ExpandableVisionSection(
                    title = "Related Info & Verified Catalog",
                    icon = Icons.Default.Lightbulb,
                    expanded = expandRelated,
                    onToggle = { expandRelated = !expandRelated },
                    testTag = "vision_section_related"
                ) {
                    if (report.relatedSystems.isNotEmpty()) {
                        Text(
                            text = "Related Systems: ${report.relatedSystems.joinToString(", ")}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    if (report.relatedDtcCodes.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            report.relatedDtcCodes.forEachIndexed { idx, dtc ->
                                AssistChip(
                                    onClick = { onOpenDtc(dtc) },
                                    label = { Text("DTC $dtc") },
                                    modifier = Modifier.testTag(if (idx == 0) "camera_open_dtc_button" else "vision_dtc_chip_$dtc")
                                )
                            }
                        }
                    }
                    if (relatedCatalog.matchingWarningLights.isNotEmpty()) {
                        Text(
                            text = "Matching Dashboard Indicators:",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                        relatedCatalog.matchingWarningLights.forEach { light ->
                            Text(
                                text = "• ${light.englishName} (${light.hindiName}) — ${light.driveabilitySummaryEn}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                    if (relatedCatalog.matchingManuals.isNotEmpty()) {
                        Text(
                            text = "Relevant Manuals:",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                        relatedCatalog.matchingManuals.forEach { manual ->
                            Text(
                                text = "• ${manual.title} (${manual.pages} pages)",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                    if (relatedCatalog.matchingVideos.isNotEmpty()) {
                        Text(
                            text = "Repair Video Guides:",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                        relatedCatalog.matchingVideos.forEach { video ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        openExternalUrl(context, "https://www.youtube.com/watch?v=${video.youtubeId}")
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.PlayCircle, contentDescription = null, tint = tvaColors.danger, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = "${video.title} (${video.duration})",
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = "Watch video", modifier = Modifier.size(15.dp))
                                }
                            }
                        }
                    }
                    if (relatedCatalog.matchingParts.isNotEmpty()) {
                        Text(
                            text = "Verified OEM Spare Parts:",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                        relatedCatalog.matchingParts.forEachIndexed { idx, part ->
                            OutlinedButton(
                                onClick = { onFindPart(part.partNumber) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .testTag(if (idx == 0) "camera_find_part_button" else "vision_part_${part.id}")
                            ) {
                                Icon(Icons.Default.ShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("${part.partNumber} • ${part.name}", maxLines = 1)
                            }
                        }
                    }
                    if (report.additionalInformation.isNotBlank()) {
                        Text(
                            text = report.additionalInformation,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            HorizontalDivider()

            // Primary Report Actions: Save Scan, Download PDF, Share PDF, Log Repair Order
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onSaveScanWithConsent,
                    enabled = !isSavedToHistory,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSavedToHistory) tvaColors.success else tvaColors.accentAmber,
                        contentColor = if (isSavedToHistory) Color.White else tvaColors.onAccentAmber
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("vision_save_scan_button")
                ) {
                    Icon(
                        imageVector = if (isSavedToHistory) Icons.Default.CheckCircle else Icons.Default.Save,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when {
                            isSavedToHistory && isHindi -> "सेव हो गया"
                            isSavedToHistory -> "Saved"
                            isHindi -> "सेव करें"
                            else -> "Save Scan"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = onDownloadPdf,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("vision_download_pdf_button")
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("PDF")
                }

                OutlinedButton(
                    onClick = onSharePdf,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("vision_share_pdf_button")
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share")
                }
            }

            Button(
                onClick = onLogRepairOrder,
                enabled = !repairOrderSaved,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (repairOrderSaved) tvaColors.success else MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("camera_log_repair_order_button")
            ) {
                Icon(
                    imageVector = if (repairOrderSaved) Icons.Default.CheckCircle else Icons.Default.Build,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (repairOrderSaved) "Saved to Cloud Repair Orders" else "Log Issue as Cloud Repair Order",
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = stringResource(R.string.ai_prototype_notice),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun StatusPill(text: String, bg: Color, fg: Color) {
    Surface(color = bg, shape = RoundedCornerShape(8.dp)) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun ExpandableVisionSection(
    title: String,
    icon: ImageVector,
    expanded: Boolean,
    onToggle: () -> Unit,
    tint: Color = MaterialTheme.colorScheme.primary,
    testTag: String,
    content: @Composable () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clickable(onClick = onToggle)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .testTag(testTag),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "Collapse" else "Expand"
                )
            }
            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    content()
                }
            }
        }
    }
}
