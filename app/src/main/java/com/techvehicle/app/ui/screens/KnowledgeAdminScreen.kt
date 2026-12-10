package com.techvehicle.app.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.techvehicle.app.data.knowledge.AdminCustomKnowledgeBundle
import com.techvehicle.app.data.knowledge.AdminImportDraftBundle
import com.techvehicle.app.data.knowledge.AdminImportEntityType
import com.techvehicle.app.data.knowledge.BulkCommitSummary
import com.techvehicle.app.data.knowledge.EnrichedDtcEntry
import com.techvehicle.app.data.knowledge.EnrichedSparePart
import com.techvehicle.app.data.knowledge.KnowledgeSnapshot
import com.techvehicle.app.data.knowledge.ManufacturerBrand
import com.techvehicle.app.data.knowledge.TechnicalDrawingItem
import com.techvehicle.app.data.knowledge.VehicleCategoryType
import com.techvehicle.app.data.knowledge.VehicleModelSpec
import com.techvehicle.app.data.knowledge.VehicleWarningSymbol
import com.techvehicle.app.ui.components.TvaTopHeader
import com.techvehicle.app.ui.components.knowledge.AdminBrandAndModelDialog
import com.techvehicle.app.ui.components.knowledge.AdminDtcEditorDialog
import com.techvehicle.app.ui.components.knowledge.AdminPartEditorDialog
import com.techvehicle.app.ui.components.knowledge.AdminSymbolAndDrawingDialog
import com.techvehicle.app.ui.components.liquidGlassSurface

@Composable
fun KnowledgeAdminScreen(
    snapshot: KnowledgeSnapshot,
    onVerifyPin: (String) -> Boolean,
    onUpsertDtc: (EnrichedDtcEntry) -> Result<EnrichedDtcEntry>,
    onUpsertPart: (EnrichedSparePart) -> Result<EnrichedSparePart>,
    onUpsertSymbol: (VehicleWarningSymbol) -> Result<VehicleWarningSymbol>,
    onUpsertDrawing: (TechnicalDrawingItem) -> Result<TechnicalDrawingItem>,
    onUpsertBrand: (ManufacturerBrand) -> Result<ManufacturerBrand>,
    onUpsertModel: (VehicleModelSpec) -> Result<VehicleModelSpec>,
    onDeleteRecord: (String) -> Unit,
    onParseImportUri: (Uri, AdminImportEntityType, VehicleCategoryType) -> AdminImportDraftBundle,
    onCommitImportDraft: (AdminImportDraftBundle) -> BulkCommitSummary,
    onExportJson: () -> String,
    onExportCsv: () -> String,
    onBack: () -> Unit,
    onThemeClick: () -> Unit = {},
    onOpenNetworkAdmin: () -> Unit = {}
) {
    val context = LocalContext.current
    var isUnlocked by rememberSaveable { mutableStateOf(true) }

    var activeTab by rememberSaveable { mutableStateOf("DTC") }
    var statusMessage by rememberSaveable { mutableStateOf("") }
    var isStatusError by rememberSaveable { mutableStateOf(false) }

    var editingDtc by remember { mutableStateOf<EnrichedDtcEntry?>(null) }
    var showAddDtc by remember { mutableStateOf(false) }
    var editingPart by remember { mutableStateOf<EnrichedSparePart?>(null) }
    var showAddPart by remember { mutableStateOf(false) }
    var showSymbolDialog by remember { mutableStateOf(false) }
    var showDrawingDialog by remember { mutableStateOf(false) }
    var showBrandModelDialog by remember { mutableStateOf(false) }

    var importEntityType by remember { mutableStateOf(AdminImportEntityType.DTC) }
    var importCategory by remember { mutableStateOf(VehicleCategoryType.JCB) }
    var pendingDraft by remember { mutableStateOf<AdminImportDraftBundle?>(null) }

    val documentImportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let {
            pendingDraft = onParseImportUri(it, importEntityType, importCategory)
        }
    }
    val imageImportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let {
            pendingDraft = onParseImportUri(it, importEntityType, importCategory)
        }
    }

    fun reportResult(res: Result<*>, successText: String) {
        if (res.isSuccess) {
            isStatusError = false
            statusMessage = successText
        } else {
            isStatusError = true
            statusMessage = res.exceptionOrNull()?.message ?: "Operation failed."
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TvaTopHeader(
            title = "My Database (Workshop)",
            locationLabel = "Direct Access • Add / Edit / Bulk Import",
            onBack = onBack,
            onThemeClick = onThemeClick
        )

        LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("admin_workspace_list"),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item(key = "network_admin_shortcut") {
                    OutlinedButton(
                        onClick = onOpenNetworkAdmin,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("open_network_admin_from_knowledge")
                    ) {
                        Text("Open Mechanic & Engineer Network Moderation")
                    }
                }

                item(key = "admin_tabs") {
                    val tabs = listOf(
                        "DTC" to "DTCs (${snapshot.dtcs.size})",
                        "PARTS" to "Parts (${snapshot.parts.size})",
                        "SYMBOLS" to "Symbols (${snapshot.symbols.size})",
                        "DRAWINGS" to "Drawings (${snapshot.drawings.size})",
                        "BRANDS" to "Brands (${snapshot.brands.size})",
                        "IMPORT" to "Import / Export"
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(tabs, key = { it.first }) { (id, label) ->
                            FilterChip(
                                selected = activeTab == id,
                                onClick = { activeTab = id },
                                label = { Text(label) },
                                modifier = Modifier.testTag("admin_tab_$id")
                            )
                        }
                    }
                }

                if (statusMessage.isNotBlank()) {
                    item(key = "admin_status_banner") {
                        Surface(
                            color = if (isStatusError) MaterialTheme.colorScheme.errorContainer else Color(0xFF10B981).copy(alpha = 0.18f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("admin_status_banner")
                        ) {
                            Text(
                                text = statusMessage,
                                color = if (isStatusError) MaterialTheme.colorScheme.onErrorContainer else Color(0xFF047857),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }

                when (activeTab) {
                    "DTC" -> {
                        item {
                            Button(onClick = { showAddDtc = true }, modifier = Modifier.fillMaxWidth().testTag("admin_add_dtc_btn")) {
                                Icon(Icons.Rounded.Add, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Add New DTC Code")
                            }
                        }
                        val editableDtcs = snapshot.dtcs.sortedByDescending { it.isUserAdded }.take(40)
                        items(editableDtcs, key = { it.id }) { dtc ->
                            AdminRowCard(
                                title = "${dtc.code} — ${dtc.title}",
                                subtitle = "${dtc.vehicleCategory.shortName} • ${dtc.manufacturerName} • ${dtc.provenance.badgeText}",
                                onEdit = { editingDtc = dtc },
                                onDelete = null
                            )
                        }
                    }

                    "PARTS" -> {
                        item {
                            Button(onClick = { showAddPart = true }, modifier = Modifier.fillMaxWidth().testTag("admin_add_part_btn")) {
                                Icon(Icons.Rounded.Add, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Add New Spare Part")
                            }
                        }
                        items(snapshot.parts.sortedByDescending { it.isUserAdded }, key = { it.id }) { part ->
                            AdminRowCard(
                                title = "${part.partName} (${part.oemNumber})",
                                subtitle = "${part.brandName} • ${part.vehicleCategories.joinToString { it.shortName }}",
                                onEdit = { editingPart = part },
                                onDelete = null
                            )
                        }
                    }

                    "SYMBOLS" -> {
                        item {
                            Button(onClick = { showSymbolDialog = true }, modifier = Modifier.fillMaxWidth().testTag("admin_add_symbol_btn")) {
                                Icon(Icons.Rounded.Add, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Add Warning Symbol")
                            }
                        }
                        items(snapshot.symbols.sortedByDescending { it.isUserAdded }.take(30), key = { it.id }) { sym ->
                            AdminRowCard(
                                title = sym.title,
                                subtitle = "${sym.categoryLabel} • ${sym.indicatorColorName}",
                                onEdit = null,
                                onDelete = null
                            )
                        }
                    }

                    "DRAWINGS" -> {
                        item {
                            Button(onClick = { showDrawingDialog = true }, modifier = Modifier.fillMaxWidth().testTag("admin_add_drawing_btn")) {
                                Icon(Icons.Rounded.Add, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Add Technical Drawing / Wiring Diagram")
                            }
                        }
                        items(snapshot.drawings.sortedByDescending { it.isUserAdded }, key = { it.id }) { drw ->
                            AdminRowCard(
                                title = drw.title,
                                subtitle = "${drw.vehicleCategory.shortName} • ${drw.drawingType.label} • ${drw.manufacturerName}",
                                onEdit = null,
                                onDelete = null
                            )
                        }
                    }

                    "BRANDS" -> {
                        item {
                            Button(onClick = { showBrandModelDialog = true }, modifier = Modifier.fillMaxWidth().testTag("admin_add_brand_model_btn")) {
                                Icon(Icons.Rounded.Add, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Add Company or Vehicle Model")
                            }
                        }
                        items(snapshot.brands, key = { it.id }) { brand ->
                            val count = snapshot.models.count { it.manufacturerId == brand.id }
                            AdminRowCard(
                                title = brand.name,
                                subtitle = "${brand.categories.joinToString { it.shortName }} • $count models",
                                onEdit = null,
                                onDelete = null
                            )
                        }
                    }

                    "IMPORT" -> {
                        item(key = "bulk_import_panel") {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("Bulk Upload (PDF, CSV, Excel .xlsx, Image)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("Review extracted items and duplicate checks before saving.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        items(AdminImportEntityType.entries, key = { it.name }) { et ->
                                            FilterChip(selected = importEntityType == et, onClick = { importEntityType = et }, label = { Text(et.label) })
                                        }
                                    }
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        items(VehicleCategoryType.ordered, key = { it.id }) { cat ->
                                            FilterChip(selected = importCategory == cat, onClick = { importCategory = cat }, label = { Text(cat.shortName) })
                                        }
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = {
                                                documentImportLauncher.launch(
                                                    arrayOf("text/csv", "text/comma-separated-values", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "application/pdf", "text/plain")
                                                )
                                            },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("CSV / Excel / PDF")
                                        }
                                        OutlinedButton(
                                            onClick = { imageImportLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Upload Image")
                                        }
                                    }

                                    pendingDraft?.let { draft ->
                                        Surface(
                                            color = MaterialTheme.colorScheme.surface,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxWidth().testTag("import_draft_review_card")
                                        ) {
                                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Text("Review Draft: ${draft.sourceFileName} (${draft.items.size} items)", fontWeight = FontWeight.Bold)
                                                draft.items.take(8).forEach { item ->
                                                    Text(
                                                        text = if (item.isDuplicate) "[DUPLICATE SKIPPED] ${item.title} — ${item.duplicateReason}" else "[NEW] ${item.title} (${item.subtitle})",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = if (item.isDuplicate) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                                                    )
                                                }
                                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    OutlinedButton(onClick = { pendingDraft = null }, modifier = Modifier.weight(1f)) { Text("Discard") }
                                                    Button(
                                                        onClick = {
                                                            val summary = onCommitImportDraft(draft)
                                                            pendingDraft = null
                                                            isStatusError = false
                                                            statusMessage = summary.message
                                                        },
                                                        modifier = Modifier.weight(1f)
                                                    ) { Text("Confirm & Save") }
                                                }
                                            }
                                        }
                                    }

                                    Spacer(Modifier.height(4.dp))
                                    Text("Export Database Backup", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(
                                            onClick = {
                                                val intent = Intent(Intent.ACTION_SEND).apply {
                                                    type = "text/plain"
                                                    putExtra(Intent.EXTRA_SUBJECT, "TechVehicle_KnowledgeDB.json")
                                                    putExtra(Intent.EXTRA_TEXT, onExportJson())
                                                }
                                                runCatching { context.startActivity(Intent.createChooser(intent, "Export JSON")) }
                                                    .onFailure { Toast.makeText(context, "JSON Backup Generated", Toast.LENGTH_SHORT).show() }
                                            },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Export JSON")
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                val intent = Intent(Intent.ACTION_SEND).apply {
                                                    type = "text/csv"
                                                    putExtra(Intent.EXTRA_SUBJECT, "TechVehicle_KnowledgeDB.csv")
                                                    putExtra(Intent.EXTRA_TEXT, onExportCsv())
                                                }
                                                runCatching { context.startActivity(Intent.createChooser(intent, "Export CSV")) }
                                                    .onFailure { Toast.makeText(context, "CSV Export Generated", Toast.LENGTH_SHORT).show() }
                                            },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Export CSV")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showAddDtc || editingDtc != null) {
        AdminDtcEditorDialog(
            initial = editingDtc,
            brands = snapshot.brands,
            onDismiss = { showAddDtc = false; editingDtc = null },
            onSave = { entry ->
                val res = onUpsertDtc(entry)
                reportResult(res, "Saved DTC ${entry.code}.")
                if (res.isSuccess) { showAddDtc = false; editingDtc = null }
            }
        )
    }

    if (showAddPart || editingPart != null) {
        AdminPartEditorDialog(
            initial = editingPart,
            brands = snapshot.brands,
            onDismiss = { showAddPart = false; editingPart = null },
            onSave = { part ->
                val res = onUpsertPart(part)
                reportResult(res, "Saved Part ${part.oemNumber}.")
                if (res.isSuccess) { showAddPart = false; editingPart = null }
            }
        )
    }

    if (showSymbolDialog || showDrawingDialog) {
        AdminSymbolAndDrawingDialog(
            isSymbolMode = showSymbolDialog,
            brands = snapshot.brands,
            onDismiss = { showSymbolDialog = false; showDrawingDialog = false },
            onSaveSymbol = { sym ->
                val res = onUpsertSymbol(sym)
                reportResult(res, "Saved Symbol ${sym.title}.")
                if (res.isSuccess) showSymbolDialog = false
            },
            onSaveDrawing = { drw ->
                val res = onUpsertDrawing(drw)
                reportResult(res, "Saved Drawing ${drw.title}.")
                if (res.isSuccess) showDrawingDialog = false
            }
        )
    }

    if (showBrandModelDialog) {
        AdminBrandAndModelDialog(
            brands = snapshot.brands,
            onDismiss = { showBrandModelDialog = false },
            onSaveBrand = { br ->
                val res = onUpsertBrand(br)
                reportResult(res, "Saved Brand ${br.name}.")
                if (res.isSuccess) showBrandModelDialog = false
            },
            onSaveModel = { mod ->
                val res = onUpsertModel(mod)
                reportResult(res, "Saved Model ${mod.name}.")
                if (res.isSuccess) showBrandModelDialog = false
            }
        )
    }
}

@Composable
private fun AdminRowCard(
    title: String,
    subtitle: String,
    onEdit: (() -> Unit)?,
    onDelete: (() -> Unit)?
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (onEdit != null) {
                IconButton(onClick = onEdit) { Icon(Icons.Rounded.Edit, contentDescription = "Edit") }
            }
        }
    }
}
