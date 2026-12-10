package com.techvehicle.app.ui.components.knowledge

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.techvehicle.app.data.knowledge.EnrichedDtcEntry
import com.techvehicle.app.data.knowledge.EnrichedSparePart
import com.techvehicle.app.data.knowledge.ManufacturerBrand
import com.techvehicle.app.data.knowledge.TechnicalDrawingItem
import com.techvehicle.app.data.knowledge.TechnicalDrawingType
import com.techvehicle.app.data.knowledge.VehicleCategoryType
import com.techvehicle.app.data.knowledge.VehicleModelSpec
import com.techvehicle.app.data.knowledge.VehicleWarningSymbol
import java.util.UUID

@Composable
fun AdminDtcEditorDialog(
    initial: EnrichedDtcEntry? = null,
    brands: List<ManufacturerBrand>,
    onDismiss: () -> Unit,
    onSave: (EnrichedDtcEntry) -> Unit
) {
    var code by remember { mutableStateOf(initial?.code.orEmpty()) }
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var description by remember { mutableStateOf(initial?.description.orEmpty()) }
    var systemName by remember { mutableStateOf(initial?.systemName ?: "Powertrain & Sensors") }
    var category by remember { mutableStateOf(initial?.vehicleCategory ?: VehicleCategoryType.JCB) }
    var brandId by remember { mutableStateOf(initial?.manufacturerId ?: brands.firstOrNull()?.id.orEmpty()) }
    var modelsText by remember { mutableStateOf(initial?.compatibleModels?.joinToString(", ").orEmpty()) }
    var causesText by remember { mutableStateOf(initial?.possibleCauses?.joinToString("\n").orEmpty()) }
    var repairsText by remember { mutableStateOf(initial?.repairSolutions?.joinToString("\n").orEmpty()) }
    var validationError by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth().padding(14.dp)) {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(if (initial == null) "Add DTC Record" else "Edit ${initial.code}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(VehicleCategoryType.ordered, key = { it.id }) { cat ->
                        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat.shortName) })
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(brands, key = { it.id }) { b ->
                        FilterChip(selected = brandId == b.id, onClick = { brandId = b.id }, label = { Text(b.shortCode) })
                    }
                }
                OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("DTC Code (e.g. P0400, SPN-3251)") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("admin_dtc_code_input"))
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Fault Title") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("admin_dtc_title_input"))
                OutlinedTextField(value = systemName, onValueChange = { systemName = it }, label = { Text("System / Subsystem") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = modelsText, onValueChange = { modelsText = it }, label = { Text("Compatible Models (comma separated)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Detailed Description") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = causesText, onValueChange = { causesText = it }, label = { Text("Possible Causes (one per line)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = repairsText, onValueChange = { repairsText = it }, label = { Text("Repair & Reset Solutions (one per line)") }, modifier = Modifier.fillMaxWidth())
                if (validationError.isNotBlank()) Text(validationError, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    OutlinedButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (code.isBlank() || title.isBlank()) {
                                validationError = "DTC Code and Title are required."
                                return@Button
                            }
                            val brandName = brands.firstOrNull { it.id == brandId }?.name ?: "Custom OEM"
                            onSave(
                                EnrichedDtcEntry(
                                    id = initial?.id ?: "usr_dtc_${UUID.randomUUID().toString().take(8)}",
                                    code = code.trim().uppercase(),
                                    title = title.trim(),
                                    description = description.ifBlank { title.trim() },
                                    faultCategory = code.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "P",
                                    systemName = systemName.ifBlank { "Powertrain" },
                                    vehicleCategory = category,
                                    manufacturerId = brandId,
                                    manufacturerName = brandName,
                                    compatibleModels = modelsText.split(",").map { it.trim() }.filter { it.isNotBlank() }.ifEmpty { listOf("All Models") },
                                    possibleCauses = causesText.lines().map { it.trim() }.filter { it.isNotBlank() }.ifEmpty { listOf("Inspect wiring harness & sensor output") },
                                    symptoms = listOf("Warning indicator illuminated"),
                                    diagnosticProcedure = listOf("Connect scan tool, read live PIDs, and inspect wiring connector."),
                                    testingProcedure = listOf("Measure 5V/12V supply and harness continuity (< 0.5 Ohm)."),
                                    requiredTools = listOf("OBD-II / J1939 Scanner", "Digital Multimeter"),
                                    repairSolutions = repairsText.lines().map { it.trim() }.filter { it.isNotBlank() }.ifEmpty { listOf("Repair damaged circuit or replace faulty component.") },
                                    resetVerificationProcedure = listOf("Clear DTC memory and perform 15-minute load/road test."),
                                    relatedPartsAndSensors = listOf(systemName)
                                )
                            )
                        },
                        modifier = Modifier.testTag("admin_save_dtc_btn")
                    ) { Text("Save DTC") }
                }
            }
        }
    }
}

@Composable
fun AdminPartEditorDialog(
    initial: EnrichedSparePart? = null,
    brands: List<ManufacturerBrand>,
    onDismiss: () -> Unit,
    onSave: (EnrichedSparePart) -> Unit
) {
    var partName by remember { mutableStateOf(initial?.partName.orEmpty()) }
    var oemNumber by remember { mutableStateOf(initial?.oemNumber.orEmpty()) }
    var partCategory by remember { mutableStateOf(initial?.partCategory ?: "Sensors & Actuators") }
    var category by remember { mutableStateOf(initial?.vehicleCategories?.firstOrNull() ?: VehicleCategoryType.JCB) }
    var brandId by remember { mutableStateOf(initial?.brandId ?: brands.firstOrNull()?.id.orEmpty()) }
    var modelsText by remember { mutableStateOf(initial?.compatibleModels?.joinToString(", ").orEmpty()) }
    var description by remember { mutableStateOf(initial?.technicalDescription.orEmpty()) }
    var principle by remember { mutableStateOf(initial?.workingPrinciple.orEmpty()) }
    var testing by remember { mutableStateOf(initial?.testingProcedure?.joinToString("\n").orEmpty()) }
    var replacement by remember { mutableStateOf(initial?.replacementProcedure?.joinToString("\n").orEmpty()) }
    var priceText by remember { mutableStateOf(initial?.estimatedPriceInr?.toString().orEmpty()) }
    var imageUri by remember { mutableStateOf(initial?.customImageUri.orEmpty()) }
    var validationError by remember { mutableStateOf("") }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        uri?.let { imageUri = it.toString() }
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth().padding(14.dp)) {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(if (initial == null) "Add Spare Part" else "Edit ${initial.oemNumber}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(VehicleCategoryType.ordered, key = { it.id }) { cat ->
                        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat.shortName) })
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(brands, key = { it.id }) { b ->
                        FilterChip(selected = brandId == b.id, onClick = { brandId = b.id }, label = { Text(b.shortCode) })
                    }
                }
                OutlinedTextField(value = partName, onValueChange = { partName = it }, label = { Text("Part Name") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("admin_part_name_input"))
                OutlinedTextField(value = oemNumber, onValueChange = { oemNumber = it }, label = { Text("OEM / Part Number") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("admin_part_oem_input"))
                OutlinedTextField(value = partCategory, onValueChange = { partCategory = it }, label = { Text("Part Category") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = modelsText, onValueChange = { modelsText = it }, label = { Text("Compatible Models (comma separated)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = priceText, onValueChange = { priceText = it.filter { c -> c.isDigit() } }, label = { Text("Estimated Price (INR)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Technical Description") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = principle, onValueChange = { principle = it }, label = { Text("Working Principle") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = testing, onValueChange = { testing = it }, label = { Text("Testing Procedure") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = replacement, onValueChange = { replacement = it }, label = { Text("Replacement Procedure") }, modifier = Modifier.fillMaxWidth())
                OutlinedButton(
                    onClick = { imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (imageUri.isBlank()) "Attach Part Image" else "Part Image Attached ✓")
                }
                if (validationError.isNotBlank()) Text(validationError, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    OutlinedButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (partName.isBlank() || oemNumber.isBlank()) {
                                validationError = "Part Name and OEM Number are required."
                                return@Button
                            }
                            val brandName = brands.firstOrNull { it.id == brandId }?.name ?: "Custom OEM"
                            onSave(
                                EnrichedSparePart(
                                    id = initial?.id ?: "usr_part_${UUID.randomUUID().toString().take(8)}",
                                    partName = partName.trim(),
                                    oemNumber = oemNumber.trim().uppercase(),
                                    partCategory = partCategory.ifBlank { "OEM Replacement" },
                                    vehicleCategories = listOf(category),
                                    brandId = brandId,
                                    brandName = brandName,
                                    compatibleModels = modelsText.split(",").map { it.trim() }.filter { it.isNotBlank() }.ifEmpty { listOf("Standard Model") },
                                    compatibleVariants = emptyList(),
                                    technicalDescription = description.ifBlank { partName.trim() },
                                    workingPrinciple = principle.ifBlank { "OEM component specification." },
                                    technicalSpecs = listOf("OEM Ref: ${oemNumber.trim().uppercase()}"),
                                    relatedDtcCodes = emptyList(),
                                    failureSymptoms = listOf("Wear or circuit failure"),
                                    testingProcedure = testing.lines().map { it.trim() }.filter { it.isNotBlank() }.ifEmpty { listOf("Check resistance and pressure spec.") },
                                    replacementProcedure = replacement.lines().map { it.trim() }.filter { it.isNotBlank() }.ifEmpty { listOf("Follow OEM installation torque.") },
                                    alternatePartNumbers = emptyList(),
                                    estimatedPriceInr = priceText.toIntOrNull(),
                                    customImageUri = imageUri
                                )
                            )
                        },
                        modifier = Modifier.testTag("admin_save_part_btn")
                    ) { Text("Save Part") }
                }
            }
        }
    }
}

@Composable
fun AdminSymbolAndDrawingDialog(
    isSymbolMode: Boolean,
    brands: List<ManufacturerBrand>,
    onDismiss: () -> Unit,
    onSaveSymbol: (VehicleWarningSymbol) -> Unit,
    onSaveDrawing: (TechnicalDrawingItem) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var subtitle by remember { mutableStateOf("") }
    var details by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(VehicleCategoryType.JCB) }
    var brandId by remember { mutableStateOf(brands.firstOrNull()?.id.orEmpty()) }
    var drawingType by remember { mutableStateOf(TechnicalDrawingType.WIRING) }
    var attachmentUri by remember { mutableStateOf("") }
    var err by remember { mutableStateOf("") }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { attachmentUri = it.toString() }
    }
    val docPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { attachmentUri = it.toString() }
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth().padding(14.dp)) {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(if (isSymbolMode) "Add Warning Symbol" else "Add Technical Drawing", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(VehicleCategoryType.ordered, key = { it.id }) { cat ->
                        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat.shortName) })
                    }
                }
                if (!isSymbolMode) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(TechnicalDrawingType.entries, key = { it.name }) { t ->
                            FilterChip(selected = drawingType == t, onClick = { drawingType = t }, label = { Text(t.label) })
                        }
                    }
                }
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = subtitle, onValueChange = { subtitle = it }, label = { Text(if (isSymbolMode) "Category (e.g. Hydraulic, ABS)" else "System Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = details, onValueChange = { details = it }, label = { Text(if (isSymbolMode) "Meaning & Solution" else "Description & Pinouts") }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }, modifier = Modifier.weight(1f)) {
                        Text("Attach Image")
                    }
                    if (!isSymbolMode) {
                        OutlinedButton(onClick = { docPicker.launch(arrayOf("application/pdf", "image/*")) }, modifier = Modifier.weight(1f)) {
                            Text("Attach PDF")
                        }
                    }
                }
                if (err.isNotBlank()) Text(err, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    OutlinedButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(Modifier.width(8.dp))
                    Button(onClick = {
                        if (title.isBlank()) {
                            err = "Title is required."
                            return@Button
                        }
                        if (isSymbolMode) {
                            onSaveSymbol(
                                VehicleWarningSymbol(
                                    id = "usr_sym_${UUID.randomUUID().toString().take(8)}",
                                    symbolIconKey = "check_engine_mil",
                                    title = title.trim(),
                                    categoryLabel = subtitle.ifBlank { "Custom Warning Indicator" },
                                    vehicleCategories = listOf(category),
                                    indicatorColorName = "YELLOW",
                                    severity = "HIGH",
                                    meaning = details.ifBlank { title.trim() },
                                    possibleCauses = listOf("Inspect associated circuit & sensor"),
                                    troubleshootingSteps = listOf("Scan vehicle ECU with diagnostic tool"),
                                    solutionSummary = details.ifBlank { "Repair root fault and clear warning." },
                                    manufacturerIds = listOf(brandId),
                                    customImageUri = attachmentUri
                                )
                            )
                        } else {
                            val bName = brands.firstOrNull { it.id == brandId }?.name ?: "Custom OEM"
                            onSaveDrawing(
                                TechnicalDrawingItem(
                                    id = "usr_drw_${UUID.randomUUID().toString().take(8)}",
                                    title = title.trim(),
                                    drawingType = drawingType,
                                    vehicleCategory = category,
                                    manufacturerId = brandId,
                                    manufacturerName = bName,
                                    modelNames = listOf("Workshop Reference"),
                                    systemName = subtitle.ifBlank { drawingType.label },
                                    description = details.ifBlank { title.trim() },
                                    keyPinoutsAndSpecs = details.lines().filter { it.isNotBlank() }.ifEmpty { listOf("Refer to attached diagram") },
                                    componentCallouts = emptyList(),
                                    safetyNotes = listOf("Disconnect battery / relieve pressure before service."),
                                    customAttachmentUri = attachmentUri
                                )
                            )
                        }
                    }) { Text("Save") }
                }
            }
        }
    }
}

@Composable
fun AdminBrandAndModelDialog(
    brands: List<ManufacturerBrand>,
    onDismiss: () -> Unit,
    onSaveBrand: (ManufacturerBrand) -> Unit,
    onSaveModel: (VehicleModelSpec) -> Unit
) {
    var createBrand by remember { mutableStateOf(false) }
    var brandName by remember { mutableStateOf("") }
    var shortCode by remember { mutableStateOf("") }
    var logoUri by remember { mutableStateOf("") }
    var selectedBrandId by remember { mutableStateOf(brands.firstOrNull()?.id.orEmpty()) }
    var modelName by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(VehicleCategoryType.CAR) }
    var years by remember { mutableStateOf("2022 – 2026") }
    var err by remember { mutableStateOf("") }

    val logoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { logoUri = it.toString() }
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth().padding(14.dp)) {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Add Manufacturer or Model", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = !createBrand, onClick = { createBrand = false }, label = { Text("Add Model") })
                    FilterChip(selected = createBrand, onClick = { createBrand = true }, label = { Text("Add Company") })
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(VehicleCategoryType.ordered, key = { it.id }) { cat ->
                        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat.shortName) })
                    }
                }
                if (createBrand) {
                    OutlinedTextField(value = brandName, onValueChange = { brandName = it }, label = { Text("Company Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = shortCode, onValueChange = { shortCode = it }, label = { Text("Short Code (e.g. BYD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedButton(onClick = { logoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }, modifier = Modifier.fillMaxWidth()) {
                        Text(if (logoUri.isBlank()) "Upload Brand Logo" else "Logo Selected ✓")
                    }
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(brands, key = { it.id }) { b ->
                            FilterChip(selected = selectedBrandId == b.id, onClick = { selectedBrandId = b.id }, label = { Text(b.shortCode) })
                        }
                    }
                    OutlinedTextField(value = modelName, onValueChange = { modelName = it }, label = { Text("Model Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = years, onValueChange = { years = it }, label = { Text("Years") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
                if (err.isNotBlank()) Text(err, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    OutlinedButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(Modifier.width(8.dp))
                    Button(onClick = {
                        if (createBrand) {
                            if (brandName.isBlank()) { err = "Company name required."; return@Button }
                            onSaveBrand(
                                ManufacturerBrand(
                                    id = "usr_brand_${UUID.randomUUID().toString().take(8)}",
                                    name = brandName.trim(),
                                    shortCode = shortCode.ifBlank { brandName.take(4) }.uppercase(),
                                    tagline = "${category.displayName} OEM",
                                    categories = listOf(category),
                                    customLogoUri = logoUri
                                )
                            )
                        } else {
                            if (modelName.isBlank()) { err = "Model name required."; return@Button }
                            onSaveModel(
                                VehicleModelSpec(
                                    id = "usr_mod_${UUID.randomUUID().toString().take(8)}",
                                    manufacturerId = selectedBrandId,
                                    category = category,
                                    name = modelName.trim(),
                                    productionYears = years
                                )
                            )
                        }
                    }) { Text("Save") }
                }
            }
        }
    }
}
