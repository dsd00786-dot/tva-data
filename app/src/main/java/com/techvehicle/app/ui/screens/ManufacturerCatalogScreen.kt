package com.techvehicle.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.techvehicle.app.data.catalog.DtcHindiExplainer
import com.techvehicle.app.data.catalog.JcbEnginePartsCatalog
import com.techvehicle.app.data.knowledge.EnrichedDtcEntry
import com.techvehicle.app.data.knowledge.EnrichedSparePart
import com.techvehicle.app.data.knowledge.KnowledgeFolderType
import com.techvehicle.app.data.knowledge.KnowledgeSnapshot
import com.techvehicle.app.data.knowledge.ManufacturerBrand
import com.techvehicle.app.data.knowledge.TechnicalDrawingItem
import com.techvehicle.app.data.knowledge.VehicleCategoryType
import com.techvehicle.app.ui.components.TvaTopHeader
import com.techvehicle.app.ui.components.knowledge.DtcKnowledgeDetailDialog
import com.techvehicle.app.ui.components.knowledge.ManufacturerBrandBadge
import com.techvehicle.app.ui.components.knowledge.SparePartDetailDialog
import com.techvehicle.app.ui.components.knowledge.TechnicalDrawingDetailDialog
import com.techvehicle.app.ui.components.liquidGlassSurface
import com.techvehicle.app.ui.theme.DevanagariFamily

@Composable
fun ManufacturerCatalogScreen(
    snapshot: KnowledgeSnapshot,
    initialBrandId: String = "",
    onBack: () -> Unit,
    onOpenVehicleFolder: (categoryId: String, folderId: String, brandId: String) -> Unit,
    onThemeClick: () -> Unit = {},
    onOpenEvCarAnalyzer: (tab: String, query: String) -> Unit = { _, _ -> }
) {
    var selectedCategoryId by rememberSaveable { mutableStateOf("ALL") }
    var searchBrandQuery by rememberSaveable { mutableStateOf("") }
    var activeBrandId by rememberSaveable { mutableStateOf(initialBrandId) }
    var selectedModelId by rememberSaveable { mutableStateOf("") }

    var previewDtc by remember { mutableStateOf<EnrichedDtcEntry?>(null) }
    var previewDrawing by remember { mutableStateOf<TechnicalDrawingItem?>(null) }
    var previewPart by remember { mutableStateOf<EnrichedSparePart?>(null) }

    val activeBrand: ManufacturerBrand? = remember(snapshot.brands, activeBrandId) {
        snapshot.brands.firstOrNull { it.id == activeBrandId }
    }

    val filteredBrands = remember(snapshot.brands, selectedCategoryId, searchBrandQuery) {
        val q = searchBrandQuery.trim()
        snapshot.brands.filter { b ->
            val catOk = selectedCategoryId == "ALL" || b.categories.any { it.id == selectedCategoryId }
            val qOk = q.isBlank() || b.name.contains(q, true) || b.shortCode.contains(q, true) || b.tagline.contains(q, true)
            catOk && qOk
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TvaTopHeader(
            title = activeBrand?.name ?: "Indian & OEM Brands",
            locationLabel = activeBrand?.tagline ?: "${snapshot.brands.size} Manufacturers • Linked Models & OEM Specs",
            onBack = {
                if (activeBrand != null && initialBrandId.isBlank()) {
                    activeBrandId = ""
                    selectedModelId = ""
                } else {
                    onBack()
                }
            },
            onThemeClick = onThemeClick
        )

        if (activeBrand == null) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("manufacturer_grid_list"),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "brand_search") {
                    OutlinedTextField(
                        value = searchBrandQuery,
                        onValueChange = { searchBrandQuery = it },
                        modifier = Modifier.fillMaxWidth().testTag("brand_search_input"),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        placeholder = { Text("Search Tata, Mahindra, Maruti, JCB, TVS, Bajaj...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) }
                    )
                }

                item(key = "brand_cat_filter") {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item {
                            FilterChip(
                                selected = selectedCategoryId == "ALL",
                                onClick = { selectedCategoryId = "ALL" },
                                label = { Text("All (${snapshot.brands.size})") }
                            )
                        }
                        items(VehicleCategoryType.ordered, key = { it.id }) { cat ->
                            FilterChip(
                                selected = selectedCategoryId == cat.id,
                                onClick = { selectedCategoryId = cat.id },
                                label = { Text("${cat.orderIndex}. ${cat.shortName}") }
                            )
                        }
                    }
                }

                item(key = "brands_responsive_grid") {
                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val cols = if (maxWidth >= 560.dp) 3 else 2
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            filteredBrands.chunked(cols).forEach { rowBrands ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    rowBrands.forEach { brand ->
                                        Card(
                                            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                                            shape = RoundedCornerShape(18.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .liquidGlassSurface(
                                                    shape = RoundedCornerShape(18.dp),
                                                    accentGlow = Color(brand.primaryColorHex)
                                                )
                                                .clickable {
                                                    activeBrandId = brand.id
                                                    selectedModelId = ""
                                                }
                                                .testTag("brand_card_${brand.id}")
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(12.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                ManufacturerBrandBadge(brand = brand, size = 54.dp)
                                                Text(
                                                    text = brand.name,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    textAlign = TextAlign.Center,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = brand.categories.joinToString(" • ") { it.shortName },
                                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                    color = MaterialTheme.colorScheme.primary,
                                                    fontWeight = FontWeight.SemiBold,
                                                    textAlign = TextAlign.Center
                                                )
                                                Text(
                                                    text = brand.tagline,
                                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    textAlign = TextAlign.Center,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                    repeat(cols - rowBrands.size) {
                                        Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            val brandModels = remember(snapshot.models, activeBrand) {
                snapshot.models.filter { it.manufacturerId == activeBrand.id }
            }
            val activeModel = brandModels.firstOrNull { it.id == selectedModelId } ?: brandModels.firstOrNull()
            val modelVariants = remember(snapshot.variants, activeModel, activeBrand) {
                snapshot.variants.filter { v ->
                    v.manufacturerId == activeBrand.id && (activeModel == null || v.modelId == activeModel.id)
                }
            }
            val brandDtcs = remember(snapshot.dtcs, activeBrand, activeModel) {
                snapshot.dtcs.filter { d ->
                    d.manufacturerId == activeBrand.id &&
                        (activeModel == null || d.compatibleModels.isEmpty() || d.compatibleModels.any {
                            it.contains(activeModel.name.substringBefore(" /"), true)
                        })
                }.take(12)
            }
            val brandDrawings = remember(snapshot.drawings, activeBrand) {
                snapshot.drawings.filter { it.manufacturerId == activeBrand.id }
            }
            val brandParts = remember(snapshot.parts, activeBrand) {
                snapshot.parts.filter { it.brandId == activeBrand.id }
            }
            val brandSymbols = remember(snapshot.symbols, activeBrand) {
                snapshot.symbols.filter { s ->
                    activeBrand.id in s.manufacturerIds || s.vehicleCategories.any { it in activeBrand.categories }
                }.take(8)
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("manufacturer_detail_list"),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "brand_hero") {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .liquidGlassSurface(shape = RoundedCornerShape(18.dp), accentGlow = Color(activeBrand.primaryColorHex))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ManufacturerBrandBadge(brand = activeBrand, size = 60.dp)
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(activeBrand.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                                Text(activeBrand.tagline, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    "Categories: ${activeBrand.categories.joinToString { it.displayName }}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                // Models & Engine Variants
                item(key = "brand_models") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Vehicle Models (${brandModels.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(brandModels, key = { it.id }) { m ->
                                FilterChip(
                                    selected = activeModel?.id == m.id,
                                    onClick = { selectedModelId = m.id },
                                    label = { Text("${m.name} (${m.category.shortName})") }
                                )
                            }
                        }
                        modelVariants.forEach { variant ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().testTag("variant_spec_${variant.id}")
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text("${variant.name} • ${variant.emissionNorm}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("Engine: ${variant.engineCode} — ${variant.engineSpec}", style = MaterialTheme.typography.bodySmall)
                                    Text("ECU: ${variant.ecuArchitecture} • ${variant.voltageSystem} • ${variant.transmissionType}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }

                // 4 Folder Jump Bar scoped to this Brand
                if (activeBrand.id == "mg_motor_india" || activeModel?.id == "mod-mg-windsor-ev" || activeModel?.id == "mod-tata-nexon-ev") {
                    item(key = "brand_ev_car_analyzer") {
                        Button(
                            onClick = { onOpenEvCarAnalyzer("CONNECTORS", "") },
                            modifier = Modifier.fillMaxWidth().testTag("brand_open_ev_car_analyzer")
                        ) {
                            Text("Open EV Car Electrical & Pinout Analyzer (MG Windsor EV)")
                        }
                    }
                }

                item(key = "brand_folder_shortcuts") {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val primaryCat = activeModel?.category ?: activeBrand.categories.first()
                        KnowledgeFolderType.ordered.forEach { folder ->
                            OutlinedButton(
                                onClick = { onOpenVehicleFolder(primaryCat.id, folder.id, activeBrand.id) },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(folder.shortTitle.substringBefore(' '), fontSize = 11.sp, maxLines = 1)
                            }
                        }
                    }
                }

                // Linked Brand DTCs
                if (brandDtcs.isNotEmpty()) {
                    item { Text("Linked OEM DTC Fault Codes (${brandDtcs.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold) }
                    items(brandDtcs, key = { "bd_${it.id}" }) { dtc ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().clickable { previewDtc = dtc }
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                val hiSummary = if (DtcHindiExplainer.hasMeaningfulHindi(dtc.hindiExplanation)) {
                                    dtc.hindiExplanation.trim()
                                } else {
                                    DtcHindiExplainer.explainDescriptionHi(
                                        code = dtc.code,
                                        descriptionEn = dtc.description.ifBlank { dtc.title },
                                        systemSubsystem = dtc.systemName,
                                        ecuName = dtc.manufacturerName
                                    )
                                }
                                Text(
                                    text = "${dtc.code} — $hiSummary",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontFamily = DevanagariFamily,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(dtc.title, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${dtc.systemName} • ${dtc.compatibleModels.joinToString(", ")}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                // Linked Brand OEM Parts
                if (brandParts.isNotEmpty()) {
                    item { Text("OEM & Compatible Spare Parts (${brandParts.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold) }
                    items(brandParts, key = { "bp_${it.id}" }) { part ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().clickable { previewPart = part }
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    val isJcbPart = VehicleCategoryType.JCB in part.vehicleCategories
                                    Text(part.partName, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = if (isJcbPart) "${JcbEnginePartsCatalog.OFFICIAL_COMPANY} • ${part.oemNumber} • ${part.compatibleModels.joinToString(", ")}" else "OEM: ${part.oemNumber} • ${part.compatibleModels.joinToString(", ")}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                part.estimatedPriceInr?.let {
                                    Text("₹$it", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }

                // Linked Brand Drawings & Symbols summary
                if (brandDrawings.isNotEmpty()) {
                    item { Text("Technical Drawings & Diagrams (${brandDrawings.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold) }
                    items(brandDrawings, key = { "bdr_${it.id}" }) { drw ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().clickable { previewDrawing = drw }
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(drw.title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                Text("${drw.drawingType.label} • ${drw.systemName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }

                item {
                    Button(
                        onClick = {
                            activeBrandId = ""
                            selectedModelId = ""
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Switch Indian / OEM Brand (${brandSymbols.size} linked symbols available)")
                    }
                }
            }
        }
    }

    previewDtc?.let { dtc ->
        DtcKnowledgeDetailDialog(dtc = dtc, onDismiss = { previewDtc = null }, onSearchRelatedPart = { previewDtc = null })
    }
    previewDrawing?.let { drw ->
        TechnicalDrawingDetailDialog(drawing = drw, onDismiss = { previewDrawing = null })
    }
    previewPart?.let { part ->
        SparePartDetailDialog(part = part, onDismiss = { previewPart = null }, onOpenDtcCode = { previewPart = null })
    }
}
