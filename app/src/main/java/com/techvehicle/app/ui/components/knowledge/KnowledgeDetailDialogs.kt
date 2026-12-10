package com.techvehicle.app.ui.components.knowledge

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.techvehicle.app.data.catalog.DtcHindiExplainer
import com.techvehicle.app.data.catalog.JcbEnginePartsCatalog
import com.techvehicle.app.data.knowledge.EnrichedDtcEntry
import com.techvehicle.app.data.knowledge.EnrichedSparePart
import com.techvehicle.app.data.knowledge.TechnicalDrawingItem
import com.techvehicle.app.data.knowledge.VehicleCategoryType
import com.techvehicle.app.data.knowledge.VehicleWarningSymbol
import com.techvehicle.app.ui.components.WarningLightVectorIcon
import com.techvehicle.app.ui.theme.DevanagariFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DtcKnowledgeDetailDialog(
    dtc: EnrichedDtcEntry,
    onDismiss: () -> Unit,
    onSearchRelatedPart: (String) -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
                .testTag("dtc_knowledge_detail_dialog")
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = dtc.code,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            KnowledgeProvenanceChip(
                                badgeText = dtc.provenance.badgeText,
                                isAiUnverified = false
                            )
                        }
                        Text(
                            text = dtc.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_dtc_detail_btn")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close DTC details")
                    }
                }

                var showHindi by rememberSaveable(dtc.id) { mutableStateOf(true) }
                val hindiText = remember(dtc.id) {
                    when {
                        DtcHindiExplainer.hasMeaningfulHindi(dtc.hindiExplanation) -> dtc.hindiExplanation.trim()
                        dtc.decoderRecord != null -> DtcHindiExplainer.resolveDecoderHindi(dtc.decoderRecord)
                        else -> DtcHindiExplainer.explainDescriptionHi(
                            code = dtc.code,
                            descriptionEn = dtc.description.ifBlank { dtc.title },
                            systemSubsystem = dtc.systemName,
                            ecuName = dtc.manufacturerName
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = showHindi,
                        onClick = { showHindi = true },
                        label = { Text("हिन्दी व्याख्या", fontFamily = DevanagariFamily, fontWeight = FontWeight.Bold) }
                    )
                    FilterChip(
                        selected = !showHindi,
                        onClick = { showHindi = false },
                        label = { Text("English OEM", fontWeight = FontWeight.SemiBold) }
                    )
                }

                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "हिन्दी व्याख्या (Hindi Explanation)",
                            style = MaterialTheme.typography.labelLarge,
                            fontFamily = DevanagariFamily,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = hindiText,
                            style = MaterialTheme.typography.bodyMedium,
                            fontFamily = DevanagariFamily,
                            lineHeight = 22.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                DetailSectionBlock(
                    if (showHindi) "सिस्टम और श्रेणी (System & Category)" else "Fault Category & System",
                    listOf(
                        "Vehicle Type: ${dtc.vehicleCategory.displayName}",
                        "Fault Category: ${dtc.faultCategory} | System: ${dtc.systemName}",
                        "Severity: ${dtc.severity} | OEM: ${dtc.manufacturerName}"
                    ),
                    useDevanagari = showHindi
                )
                DetailSectionBlock(
                    if (showHindi) "अंग्रेजी कोड विवरण (OEM English)" else "Fault Code Description",
                    listOf(dtc.description)
                )
                DetailSectionBlock(
                    if (showHindi) "संभावित कारण (Possible Causes)" else "Possible Causes",
                    if (showHindi) dtc.possibleCauses.map { DtcHindiExplainer.translateCauseToHindi(it) } else dtc.possibleCauses,
                    useDevanagari = showHindi
                )
                DetailSectionBlock(
                    if (showHindi) "लक्षण व चेतावनी संकेत (Symptoms)" else "Symptoms & Warning Indications",
                    if (showHindi) dtc.symptoms.map { DtcHindiExplainer.translateSymptomToHindi(it, dtc.code) } else dtc.symptoms,
                    useDevanagari = showHindi
                )
                DetailSectionBlock(
                    if (showHindi) "स्टेप-बाय-स्टेप जांच प्रक्रिया (Diagnostic Steps)" else "Step-by-Step Diagnostic Procedure",
                    if (showHindi) {
                        dtc.diagnosticProcedure.mapIndexed { idx, step ->
                            DtcHindiExplainer.translateDiagnosticStepToHindi(
                                stepNum = idx + 1,
                                title = "जांच चरण ${idx + 1}",
                                procedure = step,
                                toolRequired = dtc.requiredTools.firstOrNull() ?: "Multimeter / Scanner",
                                expectedReading = "OEM मान के अनुसार"
                            )
                        }
                    } else dtc.diagnosticProcedure,
                    useDevanagari = showHindi
                )
                DetailSectionBlock(
                    if (showHindi) "वायरिंग व मल्टीमीटर जांच (Testing Procedure)" else "Testing Procedure",
                    if (showHindi) dtc.testingProcedure.map { DtcHindiExplainer.translateHarnessCheckToHindi(it) } else dtc.testingProcedure,
                    useDevanagari = showHindi
                )
                DetailSectionBlock("Required Tools & Equipment", dtc.requiredTools)
                DetailSectionBlock(
                    if (showHindi) "मरम्मत समाधान (Repair Solutions)" else "Possible Repair Solutions",
                    if (showHindi) dtc.repairSolutions.map { DtcHindiExplainer.translateRepairToHindi(it) } else dtc.repairSolutions,
                    useDevanagari = showHindi
                )
                DetailSectionBlock(
                    if (showHindi) "रीसेट व टेस्ट सत्यापन (Reset & Verification)" else "Reset & Verification Procedure",
                    if (showHindi) dtc.resetVerificationProcedure.map { DtcHindiExplainer.translatePostVerificationToHindi(it, dtc.code) } else dtc.resetVerificationProcedure,
                    useDevanagari = showHindi
                )

                if (dtc.relatedPartsAndSensors.isNotEmpty()) {
                    Text(
                        text = "Related Parts & Sensors",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        dtc.relatedPartsAndSensors.forEach { part ->
                            AssistChip(
                                onClick = { onSearchRelatedPart(part) },
                                label = { Text(part) }
                            )
                        }
                    }
                }

                DetailSectionBlock(
                    "Manufacturer-Specific Information",
                    listOfNotNull(
                        dtc.manufacturerSpecificNote.takeIf { it.isNotBlank() },
                        "Compatible Models: ${dtc.compatibleModels.joinToString(", ").ifBlank { "Multi-Model" }}"
                    )
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WarningSymbolDetailDialog(
    symbol: VehicleWarningSymbol,
    onDismiss: () -> Unit,
    onOpenDtcCode: (String) -> Unit
) {
    val badgeColor = when (symbol.indicatorColorName.uppercase()) {
        "RED" -> Color(0xFFEF4444)
        "GREEN" -> Color(0xFF10B981)
        "BLUE" -> Color(0xFF3B82F6)
        else -> Color(0xFFF59E0B)
    }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.5f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
                .testTag("symbol_detail_dialog")
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(badgeColor.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (symbol.customImageUri.isNotBlank()) {
                            AsyncImage(
                                model = Uri.parse(symbol.customImageUri),
                                contentDescription = symbol.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(52.dp).clip(CircleShape)
                            )
                        } else {
                            WarningLightVectorIcon(
                                symbolId = symbol.symbolIconKey,
                                tintColor = badgeColor,
                                modifier = Modifier.size(40.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(symbol.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        if (symbol.hindiTitle.isNotBlank()) {
                            Text(symbol.hindiTitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text("${symbol.categoryLabel} • ${symbol.severity}", style = MaterialTheme.typography.labelSmall, color = badgeColor, fontWeight = FontWeight.Bold)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close symbol details")
                    }
                }

                DetailSectionBlock("Meaning & Indicator Significance", listOf(symbol.meaning))
                DetailSectionBlock("Possible Causes", symbol.possibleCauses)
                DetailSectionBlock("How to Identify & Troubleshoot", symbol.troubleshootingSteps)
                DetailSectionBlock("Recommended Solution", listOf(symbol.solutionSummary))

                if (symbol.relatedDtcCodes.isNotEmpty()) {
                    Text("Linked DTC Fault Codes", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        symbol.relatedDtcCodes.forEach { code ->
                            AssistChip(onClick = { onOpenDtcCode(code) }, label = { Text(code) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TechnicalDrawingDetailDialog(
    drawing: TechnicalDrawingItem,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
                .testTag("drawing_detail_dialog")
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(drawing.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("${drawing.drawingType.label} • ${drawing.manufacturerName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close diagram")
                    }
                }

                TechnicalSchematicCanvas(drawing = drawing, height = 225.dp)

                DetailSectionBlock("System & Model Coverage", listOf("System: ${drawing.systemName}", "Models: ${drawing.modelNames.joinToString(", ")}"))
                DetailSectionBlock("Engineering Description", listOf(drawing.description))
                DetailSectionBlock("Connector Pinouts & Specifications", drawing.keyPinoutsAndSpecs)
                DetailSectionBlock("Component Callouts", drawing.componentCallouts)
                DetailSectionBlock("Workshop Safety Precautions", drawing.safetyNotes)

                OutlinedButton(
                    onClick = {
                        val shareText = buildString {
                            appendLine(drawing.title)
                            appendLine("${drawing.drawingType.label} | ${drawing.manufacturerName}")
                            appendLine("Models: ${drawing.modelNames.joinToString(", ")}")
                            appendLine()
                            appendLine(drawing.description)
                            appendLine("\nPinouts & Specs:")
                            drawing.keyPinoutsAndSpecs.forEach { appendLine("• $it") }
                        }
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, drawing.title)
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        runCatching { context.startActivity(Intent.createChooser(intent, "Export Technical Sheet")) }
                            .onFailure { Toast.makeText(context, "Technical sheet ready for export.", Toast.LENGTH_SHORT).show() }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Download / Share Technical Spec Sheet")
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SparePartDetailDialog(
    part: EnrichedSparePart,
    onDismiss: () -> Unit,
    onOpenDtcCode: (String) -> Unit,
    onUploadPartAsset: (() -> Unit)? = null
) {
    val context = LocalContext.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
                .testTag("spare_part_detail_dialog")
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        KnowledgeProvenanceChip(badgeText = part.provenance.badgeText, isAiUnverified = false)
                        Spacer(Modifier.height(4.dp))
                        val isJcbPart = VehicleCategoryType.JCB in part.vehicleCategories
                        Text(part.partName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            text = if (isJcbPart) "${JcbEnginePartsCatalog.OFFICIAL_COMPANY} • Part #: ${part.oemNumber}" else "OEM #: ${part.oemNumber} • ${part.brandName}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close spare part details")
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                    contentAlignment = Alignment.Center
                ) {
                    if (part.customImageUri.isNotBlank()) {
                        AsyncImage(
                            model = Uri.parse(part.customImageUri),
                            contentDescription = part.partName,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxWidth().padding(8.dp)
                        )
                    } else {
                        Image(
                            painter = painterResource(part.imageRes),
                            contentDescription = part.partName,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxWidth().padding(8.dp)
                        )
                    }
                }

                DetailSectionBlock("Technical Description", listOf(part.technicalDescription))
                DetailSectionBlock("Working Principle", listOf(part.workingPrinciple))
                DetailSectionBlock(
                    "Compatibility & Category",
                    listOf(
                        "Category: ${part.partCategory} | Vehicle Type: ${part.vehicleCategories.joinToString { it.shortName }}",
                        "Compatible Models: ${part.compatibleModels.joinToString(", ")}",
                        "Compatible Variants: ${part.compatibleVariants.joinToString(", ").ifBlank { "Standard Fleet Variant" }}"
                    )
                )
                DetailSectionBlock("Technical Specifications", part.technicalSpecs)
                DetailSectionBlock("Failure Symptoms", part.failureSymptoms)
                DetailSectionBlock("Testing Procedure", part.testingProcedure)
                DetailSectionBlock("Replacement Procedure", part.replacementProcedure)
                val isJcbPart = VehicleCategoryType.JCB in part.vehicleCategories
                DetailSectionBlock(
                    if (isJcbPart) "Pricing, Company & Alternates" else "Pricing, Supplier & Alternates",
                    listOf(
                        "Estimated Price: ${part.estimatedPriceInr?.let { "₹$it" } ?: "Quote on Request"}",
                        if (isJcbPart) "Company: ${JcbEnginePartsCatalog.OFFICIAL_COMPANY}" else "Supplier Info: ${part.supplierInfo}",
                        "Alternate / Cross-Reference Numbers: ${part.alternatePartNumbers.joinToString(", ").ifBlank { if (isJcbPart) JcbEnginePartsCatalog.OFFICIAL_COMPANY else "OEM Only" }}"
                    )
                )

                if (part.relatedDtcCodes.isNotEmpty()) {
                    Text("Related Fault Codes", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        part.relatedDtcCodes.forEach { code ->
                            AssistChip(onClick = { onOpenDtcCode(code) }, label = { Text(code) })
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val summary = "${part.partName}\nOEM: ${part.oemNumber}\nBrand: ${part.brandName}\nModels: ${part.compatibleModels.joinToString(", ")}\n\n${part.technicalDescription}\n\nWorking Principle:\n${part.workingPrinciple}"
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "${part.partName} (${part.oemNumber})")
                                putExtra(Intent.EXTRA_TEXT, summary)
                            }
                            runCatching { context.startActivity(Intent.createChooser(intent, "Download / Share Part Spec")) }
                                .onFailure { Toast.makeText(context, "Part spec exported.", Toast.LENGTH_SHORT).show() }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Download")
                    }
                    if (onUploadPartAsset != null) {
                        Button(
                            onClick = onUploadPartAsset,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Edit / Upload")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailSectionBlock(
    heading: String,
    items: List<String>,
    useDevanagari: Boolean = false
) {
    if (items.isEmpty()) return
    val textFont = if (useDevanagari) DevanagariFamily else FontFamily.Default
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = heading,
                style = MaterialTheme.typography.labelLarge,
                fontFamily = textFont,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            items.forEach { line ->
                Text(
                    text = if (items.size > 1 && !line.startsWith("Step") && !line.startsWith("स्टेप")) "• $line" else line,
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = textFont,
                    lineHeight = if (useDevanagari) 20.sp else 17.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
