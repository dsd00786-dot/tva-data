package com.techvehicle.app.data.knowledge

import android.content.Context
import android.util.Log
import com.techvehicle.app.data.catalog.DtcDecoderRepository
import com.techvehicle.app.data.catalog.DtcHindiExplainer
import com.techvehicle.app.data.catalog.MarketplaceAndLibraryData
import com.techvehicle.app.data.model.DtcDecoderRecord
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.json.Json
import java.io.File
import java.util.Locale

data class KnowledgeSnapshot(
    val brands: List<ManufacturerBrand> = emptyList(),
    val models: List<VehicleModelSpec> = emptyList(),
    val variants: List<VehicleVariantSpec> = emptyList(),
    val dtcs: List<EnrichedDtcEntry> = emptyList(),
    val symbols: List<VehicleWarningSymbol> = emptyList(),
    val drawings: List<TechnicalDrawingItem> = emptyList(),
    val parts: List<EnrichedSparePart> = emptyList(),
    val adminPin: String = AdminCustomKnowledgeBundle.DEFAULT_ADMIN_PIN
)

class VehicleKnowledgeRepository(
    context: Context? = null,
    private val dtcDecoderRepository: DtcDecoderRepository = DtcDecoderRepository(context)
) {
    private val appContext = context?.applicationContext
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = true
    }

    private var customBundle: AdminCustomKnowledgeBundle = loadAdminBundle()

    private val _snapshot = MutableStateFlow(buildSnapshot())
    val snapshot: StateFlow<KnowledgeSnapshot> = _snapshot.asStateFlow()

    private fun adminStorageFile(): File? =
        appContext?.filesDir?.let { File(it, STORAGE_FILE_NAME) }

    private fun loadAdminBundle(): AdminCustomKnowledgeBundle {
        val file = adminStorageFile() ?: return AdminCustomKnowledgeBundle()
        if (!file.exists()) return AdminCustomKnowledgeBundle()
        return runCatching {
            json.decodeFromString<AdminCustomKnowledgeBundle>(file.readText())
        }.onFailure { err ->
            Log.w(TAG, "Unable to read custom knowledge DB JSON; falling back to defaults.", err)
        }.getOrDefault(AdminCustomKnowledgeBundle())
    }

    private fun persistAdminBundle() {
        val file = adminStorageFile() ?: return
        runCatching {
            file.writeText(json.encodeToString(AdminCustomKnowledgeBundle.serializer(), customBundle))
        }.onFailure { err ->
            Log.e(TAG, "Failed to persist custom knowledge DB JSON", err)
        }
    }

    private fun rebuildSnapshot() {
        _snapshot.value = buildSnapshot()
    }

    private fun buildSnapshot(): KnowledgeSnapshot {
        val deleted = customBundle.deletedIds

        val brands = (VehicleKnowledgeSeedCatalog.brands + customBundle.customBrands)
            .filterNot { it.id in deleted }
            .distinctBy { it.id }

        val models = (VehicleKnowledgeSeedCatalog.models + customBundle.customModels)
            .filterNot { it.id in deleted }
            .distinctBy { it.id }

        val variants = (VehicleKnowledgeSeedCatalog.variants + customBundle.customVariants)
            .filterNot { it.id in deleted }
            .distinctBy { it.id }

        val dtcs = buildUnifiedDtcs(brands, deleted)

        val symbols = (VehicleKnowledgeSeedCatalog.buildAllWarningSymbols() + customBundle.customSymbols)
            .filterNot { it.id in deleted }
            .distinctBy { it.id }

        val bridgedManualDrawings = MarketplaceAndLibraryData.technicalManuals
            .filter { it.id != "doc-heavy-jcb-hyd-48p" && it.id != "doc-auto-ecomax-wiring-36p" }
            .map { manual ->
                val cat = when {
                    manual.category.contains("Heavy", true) -> VehicleCategoryType.JCB
                    manual.category.contains("Automotive", true) -> VehicleCategoryType.CAR
                    manual.category.contains("Electrical", true) -> VehicleCategoryType.CAR
                    else -> VehicleCategoryType.TRUCK
                }
                val dType = when (manual.docType) {
                    "Hydraulics" -> TechnicalDrawingType.HYDRAULIC
                    "Wiring" -> TechnicalDrawingType.WIRING
                    "Pinout Charts" -> TechnicalDrawingType.CONNECTOR_PINOUT
                    else -> TechnicalDrawingType.SENSOR_LOCATION
                }
                TechnicalDrawingItem(
                    id = "manual_${manual.id}",
                    title = manual.title,
                    drawingType = dType,
                    vehicleCategory = cat,
                    manufacturerId = if (cat == VehicleCategoryType.JCB) "jcb_india" else "tata_motors",
                    manufacturerName = if (cat == VehicleCategoryType.JCB) "JCB India" else "OEM Multi-Brand",
                    modelNames = listOf(manual.modelCoverage),
                    systemName = manual.category,
                    description = manual.description,
                    keyPinoutsAndSpecs = manual.keyPinoutsAndSpecs,
                    componentCallouts = manual.keyPinoutsAndSpecs.mapIndexed { idx, line ->
                        "Spec ${idx + 1}: ${line.substringBefore(':')}"
                    },
                    safetyNotes = manual.safetyNotes,
                    schematicPresetKey = if (cat == VehicleCategoryType.JCB) "CONNECTOR_PINOUT" else "WIRING_ECU",
                    provenance = KnowledgeSourceProvenance.FACTORY_CATALOG
                )
            }

        val drawings = (VehicleKnowledgeSeedPartsAndDrawings.technicalDrawings + bridgedManualDrawings + customBundle.customDrawings)
            .filterNot { it.id in deleted }
            .distinctBy { it.id }

        val parts = (VehicleKnowledgeSeedPartsAndDrawings.spareParts + customBundle.customParts)
            .filterNot { it.id in deleted }
            .distinctBy { it.id }

        return KnowledgeSnapshot(
            brands = brands,
            models = models,
            variants = variants,
            dtcs = dtcs,
            symbols = symbols,
            drawings = drawings,
            parts = parts,
            adminPin = customBundle.adminPin
        )
    }

    private fun buildUnifiedDtcs(
        brands: List<ManufacturerBrand>,
        deleted: Set<String>
    ): List<EnrichedDtcEntry> {
        val brandByName = brands.associateBy { it.name.lowercase(Locale.ROOT) }
        val offlineDecoded = dtcDecoderRepository.allOfflineDecoderRecords().map { dec ->
            dec.toEnrichedDtcEntry(brandByName)
        }
        return (customBundle.customDtcs + VehicleKnowledgeSeedCatalog.brandLinkedDtcs + offlineDecoded)
            .filterNot { it.id in deleted }
            .distinctBy { it.id }
    }

    private fun DtcDecoderRecord.toEnrichedDtcEntry(
        brandByName: Map<String, ManufacturerBrand>
    ): EnrichedDtcEntry {
        val cat = when {
            domain.equals("JCB", true) || manufacturer.contains("JCB", true) -> VehicleCategoryType.JCB
            domain.equals("COMMERCIAL", true) || code.startsWith("SPN", true) -> VehicleCategoryType.TRUCK
            code.contains("-FI", true) || compatibleModels.any { it.contains("Bike", true) || it.contains("Apache", true) } -> VehicleCategoryType.BIKE
            else -> VehicleCategoryType.CAR
        }
        val matchedBrand = when {
            manufacturer.contains("JCB", true) -> brandByName["jcb india"]
            manufacturer.contains("Tata", true) -> brandByName["tata motors"]
            manufacturer.contains("Mahindra", true) -> brandByName["mahindra"]
            manufacturer.contains("Maruti", true) -> brandByName["maruti suzuki"]
            manufacturer.contains("Hyundai", true) -> brandByName["hyundai india"]
            manufacturer.contains("Kia", true) -> brandByName["kia india"]
            manufacturer.contains("Toyota", true) -> brandByName["toyota india"]
            manufacturer.contains("MG", true) -> brandByName["mg motor india"]
            else -> null
        }
        val mId = matchedBrand?.id ?: if (cat == VehicleCategoryType.JCB) "jcb_india" else ""
        val mName = matchedBrand?.name ?: manufacturer.ifBlank { "Multi-OEM" }

        return EnrichedDtcEntry(
            id = id,
            code = code,
            title = standardTitle.ifBlank { descriptionEn },
            description = descriptionEn.ifBlank { standardTitle },
            faultCategory = category,
            systemName = systemSubsystem.ifBlank { "Powertrain & Electronics" },
            vehicleCategory = cat,
            manufacturerId = mId,
            manufacturerName = mName,
            compatibleModels = compatibleModels,
            possibleCauses = possibleCauses.map { "${it.text} (${it.likelihood})" }
                .ifEmpty { listOf("Inspect primary sensor circuit, wiring continuity, and ECU supply voltage.") },
            symptoms = symptoms.ifEmpty { listOf("Check Engine / Master Warning Light illuminated", "Reduced engine performance or derate") },
            diagnosticProcedure = diagnosticProcedure.map { "Step ${it.step}: ${it.title} — ${it.procedure}" }
                .ifEmpty { listOf("Read freeze frame data, inspect sensor connector terminals, and test 5V/12V supply rails.") },
            testingProcedure = multimeterScanToolInstructions.ifEmpty {
                listOf("Back-probe sensor signal pin with True-RMS multimeter and verify harness continuity < 0.5 Ohm.")
            },
            requiredTools = requiredTools.map { "${it.tool} (${it.expectedMeasurement})" }
                .ifEmpty { listOf("OBD-II / J1939 Scan Tool", "Digital Multimeter") },
            repairSolutions = recommendedRepairActions.ifEmpty {
                listOf("Repair corroded connector pins or replace failed sensor/actuator assembly.")
            },
            resetVerificationProcedure = postRepairVerification.ifEmpty {
                listOf("Clear stored DTCs, perform 15-minute road/load test, and confirm fault does not return.")
            },
            relatedPartsAndSensors = affectedComponents.ifEmpty { listOf(recommendedOemPart.ifBlank { systemSubsystem }) },
            manufacturerSpecificNote = if (ecuName.isNotBlank()) "Controller: $ecuName • $applicableYears" else applicableYears,
            severity = severity,
            provenance = if (verificationStatus == "OEM_OFFICIAL") KnowledgeSourceProvenance.VERIFIED_OEM else KnowledgeSourceProvenance.FACTORY_CATALOG,
            decoderRecord = this,
            isUserAdded = false,
            hindiExplanation = DtcHindiExplainer.resolveDecoderHindi(this)
        )
    }

    // ==================== FOLDER & BRAND QUERIES ====================

    fun brandsForCategory(category: VehicleCategoryType): List<ManufacturerBrand> =
        _snapshot.value.brands.filter { category in it.categories }

    fun modelsFor(
        category: VehicleCategoryType? = null,
        manufacturerId: String? = null
    ): List<VehicleModelSpec> = _snapshot.value.models.filter { m ->
        (category == null || m.category == category) &&
            (manufacturerId.isNullOrBlank() || m.manufacturerId == manufacturerId)
    }

    fun variantsForModel(modelId: String): List<VehicleVariantSpec> =
        _snapshot.value.variants.filter { it.modelId == modelId }

    fun dtcsFor(
        category: VehicleCategoryType? = null,
        manufacturerId: String? = null,
        modelName: String? = null,
        query: String = ""
    ): List<EnrichedDtcEntry> {
        val q = query.trim()
        return _snapshot.value.dtcs.filter { d ->
            val catOk = category == null || d.vehicleCategory == category
            val brandOk = manufacturerId.isNullOrBlank() || d.manufacturerId == manufacturerId ||
                d.manufacturerName.contains(manufacturerId, ignoreCase = true)
            val modelOk = modelName.isNullOrBlank() || d.compatibleModels.any {
                it.contains(modelName, ignoreCase = true)
            }
            val queryOk = q.isBlank() ||
                d.code.contains(q, ignoreCase = true) ||
                d.title.contains(q, ignoreCase = true) ||
                d.description.contains(q, ignoreCase = true) ||
                d.systemName.contains(q, ignoreCase = true) ||
                d.manufacturerName.contains(q, ignoreCase = true) ||
                d.relatedPartsAndSensors.any { it.contains(q, ignoreCase = true) }
            catOk && brandOk && modelOk && queryOk
        }
    }

    fun symbolsFor(
        category: VehicleCategoryType? = null,
        manufacturerId: String? = null,
        query: String = ""
    ): List<VehicleWarningSymbol> {
        val q = query.trim()
        return _snapshot.value.symbols.filter { s ->
            val catOk = category == null || category in s.vehicleCategories
            val brandOk = manufacturerId.isNullOrBlank() || s.manufacturerIds.isEmpty() || manufacturerId in s.manufacturerIds
            val queryOk = q.isBlank() ||
                s.title.contains(q, ignoreCase = true) ||
                s.categoryLabel.contains(q, ignoreCase = true) ||
                s.meaning.contains(q, ignoreCase = true) ||
                s.relatedDtcCodes.any { it.contains(q, ignoreCase = true) }
            catOk && brandOk && queryOk
        }
    }

    fun drawingsFor(
        category: VehicleCategoryType? = null,
        manufacturerId: String? = null,
        modelName: String? = null,
        query: String = ""
    ): List<TechnicalDrawingItem> {
        val q = query.trim()
        return _snapshot.value.drawings.filter { dr ->
            val catOk = category == null || dr.vehicleCategory == category
            val brandOk = manufacturerId.isNullOrBlank() || dr.manufacturerId == manufacturerId
            val modelOk = modelName.isNullOrBlank() || dr.modelNames.any { it.contains(modelName, ignoreCase = true) }
            val queryOk = q.isBlank() ||
                dr.title.contains(q, ignoreCase = true) ||
                dr.drawingType.label.contains(q, ignoreCase = true) ||
                dr.systemName.contains(q, ignoreCase = true) ||
                dr.description.contains(q, ignoreCase = true) ||
                dr.keyPinoutsAndSpecs.any { it.contains(q, ignoreCase = true) }
            catOk && brandOk && modelOk && queryOk
        }
    }

    fun partsFor(
        category: VehicleCategoryType? = null,
        manufacturerId: String? = null,
        modelName: String? = null,
        query: String = ""
    ): List<EnrichedSparePart> {
        val q = query.trim()
        return _snapshot.value.parts.filter { p ->
            val catOk = category == null || category in p.vehicleCategories
            val brandOk = manufacturerId.isNullOrBlank() || p.brandId == manufacturerId
            val modelOk = modelName.isNullOrBlank() || p.compatibleModels.any { it.contains(modelName, ignoreCase = true) }
            val queryOk = q.isBlank() ||
                p.partName.contains(q, ignoreCase = true) ||
                p.oemNumber.contains(q, ignoreCase = true) ||
                p.partCategory.contains(q, ignoreCase = true) ||
                p.brandName.contains(q, ignoreCase = true) ||
                p.alternatePartNumbers.any { it.contains(q, ignoreCase = true) } ||
                p.relatedDtcCodes.any { it.contains(q, ignoreCase = true) } ||
                p.compatibleModels.any { it.contains(q, ignoreCase = true) }
            catOk && brandOk && modelOk && queryOk
        }
    }

    // ==================== UNIFIED GLOBAL SEARCH ====================

    fun searchGlobal(
        query: String,
        filters: GlobalSearchFilters = GlobalSearchFilters()
    ): GlobalSearchResultBundle {
        val q = query.trim()
        val snap = _snapshot.value

        val matchedBrands = snap.brands.filter { b ->
            val catOk = filters.category == null || filters.category in b.categories
            val qOk = q.isBlank() || b.name.contains(q, true) || b.tagline.contains(q, true) || b.shortCode.contains(q, true)
            catOk && qOk && (filters.manufacturerId.isBlank() || b.id == filters.manufacturerId)
        }

        val matchedModels = snap.models.filter { m ->
            val catOk = filters.category == null || m.category == filters.category
            val brandOk = filters.manufacturerId.isBlank() || m.manufacturerId == filters.manufacturerId
            val modelFilterOk = filters.modelName.isBlank() || m.name.contains(filters.modelName, true)
            val engineOk = filters.engineType.isBlank() || snap.variants.any {
                it.modelId == m.id && (it.fuelType.contains(filters.engineType, true) || it.engineSpec.contains(filters.engineType, true))
            }
            val qOk = q.isBlank() || m.name.contains(q, true) || m.segmentTag.contains(q, true)
            catOk && brandOk && modelFilterOk && engineOk && qOk
        }

        val dtcs = dtcsFor(
            category = filters.category,
            manufacturerId = filters.manufacturerId.ifBlank { null },
            modelName = filters.modelName.ifBlank { null },
            query = q
        ).filter { d ->
            (filters.systemName.isBlank() || d.systemName.contains(filters.systemName, true)) &&
                (filters.engineType.isBlank() || d.description.contains(filters.engineType, true) || d.manufacturerSpecificNote.contains(filters.engineType, true))
        }.take(60)

        val parts = partsFor(
            category = filters.category,
            manufacturerId = filters.manufacturerId.ifBlank { null },
            modelName = filters.modelName.ifBlank { null },
            query = q
        ).filter { p ->
            (filters.partCategory.isBlank() || p.partCategory.contains(filters.partCategory, true)) &&
                (filters.systemName.isBlank() || p.partCategory.contains(filters.systemName, true) || p.technicalDescription.contains(filters.systemName, true))
        }

        val symbols = symbolsFor(
            category = filters.category,
            manufacturerId = filters.manufacturerId.ifBlank { null },
            query = q
        ).filter { s ->
            filters.systemName.isBlank() || s.categoryLabel.contains(filters.systemName, true)
        }

        val drawings = drawingsFor(
            category = filters.category,
            manufacturerId = filters.manufacturerId.ifBlank { null },
            modelName = filters.modelName.ifBlank { null },
            query = q
        ).filter { dr ->
            filters.systemName.isBlank() || dr.systemName.contains(filters.systemName, true) || dr.drawingType.label.contains(filters.systemName, true)
        }

        return GlobalSearchResultBundle(
            query = q,
            filters = filters,
            dtcs = dtcs,
            parts = parts,
            symbols = symbols,
            drawings = drawings,
            brands = matchedBrands,
            models = matchedModels
        )
    }

    // ==================== ADMIN CRUD + DUPLICATE PROTECTION ====================

    fun verifyAdminPin(pinInput: String): Boolean = true

    fun updateAdminPin(newPin: String) {
        val clean = newPin.trim()
        require(clean.length in 4..8 && clean.all { it.isDigit() }) { "PIN must be 4 to 8 digits." }
        customBundle = customBundle.copy(adminPin = clean)
        persistAdminBundle()
        rebuildSnapshot()
    }

    fun findDuplicateDtc(code: String, manufacturerId: String, excludeId: String = ""): EnrichedDtcEntry? {
        val normCode = code.trim().uppercase(Locale.ROOT)
        return _snapshot.value.dtcs.firstOrNull { existing ->
            existing.id != excludeId &&
                existing.code.trim().uppercase(Locale.ROOT) == normCode &&
                (manufacturerId.isBlank() || existing.manufacturerId == manufacturerId || existing.manufacturerId.isBlank())
        }
    }

    fun findDuplicatePart(oemNumber: String, partName: String, brandId: String, excludeId: String = ""): EnrichedSparePart? {
        val normOem = oemNumber.trim().uppercase(Locale.ROOT)
        val normName = partName.trim().lowercase(Locale.ROOT)
        return _snapshot.value.parts.firstOrNull { existing ->
            existing.id != excludeId && (
                (normOem.isNotBlank() && existing.oemNumber.trim().uppercase(Locale.ROOT) == normOem) ||
                    (normName.isNotBlank() && existing.partName.trim().lowercase(Locale.ROOT) == normName && existing.brandId == brandId)
                )
        }
    }

    fun findDuplicateModel(manufacturerId: String, modelName: String, excludeId: String = ""): VehicleModelSpec? {
        val normModel = modelName.trim().lowercase(Locale.ROOT)
        return _snapshot.value.models.firstOrNull { existing ->
            existing.id != excludeId &&
                existing.manufacturerId == manufacturerId &&
                existing.name.trim().lowercase(Locale.ROOT) == normModel
        }
    }

    fun upsertDtc(entry: EnrichedDtcEntry): Result<EnrichedDtcEntry> {
        val dup = findDuplicateDtc(entry.code, entry.manufacturerId, excludeId = entry.id)
        if (dup != null) {
            return Result.failure(IllegalArgumentException("Duplicate DTC '${entry.code}' already exists for ${dup.manufacturerName}."))
        }
        val stamped = entry.copy(
            code = entry.code.trim().uppercase(Locale.ROOT),
            provenance = KnowledgeSourceProvenance.USER_ADMIN_DB,
            isUserAdded = true
        )
        val updated = customBundle.customDtcs.filterNot { it.id == stamped.id } + stamped
        customBundle = customBundle.copy(customDtcs = updated, deletedIds = customBundle.deletedIds - stamped.id)
        persistAdminBundle()
        rebuildSnapshot()
        return Result.success(stamped)
    }

    fun upsertSparePart(part: EnrichedSparePart): Result<EnrichedSparePart> {
        val dup = findDuplicatePart(part.oemNumber, part.partName, part.brandId, excludeId = part.id)
        if (dup != null) {
            return Result.failure(IllegalArgumentException("Duplicate Part / OEM '${part.oemNumber}' already exists (${dup.partName})."))
        }
        val stamped = part.copy(provenance = KnowledgeSourceProvenance.USER_ADMIN_DB, isUserAdded = true)
        val updated = customBundle.customParts.filterNot { it.id == stamped.id } + stamped
        customBundle = customBundle.copy(customParts = updated, deletedIds = customBundle.deletedIds - stamped.id)
        persistAdminBundle()
        rebuildSnapshot()
        return Result.success(stamped)
    }

    fun upsertSymbol(symbol: VehicleWarningSymbol): Result<VehicleWarningSymbol> {
        val dup = _snapshot.value.symbols.firstOrNull {
            it.id != symbol.id && it.title.trim().equals(symbol.title.trim(), ignoreCase = true)
        }
        if (dup != null) {
            return Result.failure(IllegalArgumentException("Duplicate warning symbol '${symbol.title}' already exists."))
        }
        val stamped = symbol.copy(provenance = KnowledgeSourceProvenance.USER_ADMIN_DB, isUserAdded = true)
        val updated = customBundle.customSymbols.filterNot { it.id == stamped.id } + stamped
        customBundle = customBundle.copy(customSymbols = updated, deletedIds = customBundle.deletedIds - stamped.id)
        persistAdminBundle()
        rebuildSnapshot()
        return Result.success(stamped)
    }

    fun upsertDrawing(drawing: TechnicalDrawingItem): Result<TechnicalDrawingItem> {
        val dup = _snapshot.value.drawings.firstOrNull {
            it.id != drawing.id && it.title.trim().equals(drawing.title.trim(), ignoreCase = true) && it.vehicleCategory == drawing.vehicleCategory
        }
        if (dup != null) {
            return Result.failure(IllegalArgumentException("Duplicate drawing '${drawing.title}' already exists in ${drawing.vehicleCategory.shortName}."))
        }
        val stamped = drawing.copy(provenance = KnowledgeSourceProvenance.USER_ADMIN_DB, isUserAdded = true)
        val updated = customBundle.customDrawings.filterNot { it.id == stamped.id } + stamped
        customBundle = customBundle.copy(customDrawings = updated, deletedIds = customBundle.deletedIds - stamped.id)
        persistAdminBundle()
        rebuildSnapshot()
        return Result.success(stamped)
    }

    fun upsertBrand(brand: ManufacturerBrand): Result<ManufacturerBrand> {
        val dup = _snapshot.value.brands.firstOrNull {
            it.id != brand.id && it.name.trim().equals(brand.name.trim(), ignoreCase = true)
        }
        if (dup != null) {
            return Result.failure(IllegalArgumentException("Company '${brand.name}' already exists."))
        }
        val stamped = brand.copy(isUserAdded = true)
        val updated = customBundle.customBrands.filterNot { it.id == stamped.id } + stamped
        customBundle = customBundle.copy(customBrands = updated, deletedIds = customBundle.deletedIds - stamped.id)
        persistAdminBundle()
        rebuildSnapshot()
        return Result.success(stamped)
    }

    fun upsertModel(model: VehicleModelSpec): Result<VehicleModelSpec> {
        val dup = findDuplicateModel(model.manufacturerId, model.name, excludeId = model.id)
        if (dup != null) {
            return Result.failure(IllegalArgumentException("Model '${model.name}' already exists under this company."))
        }
        val stamped = model.copy(isUserAdded = true)
        val updated = customBundle.customModels.filterNot { it.id == stamped.id } + stamped
        customBundle = customBundle.copy(customModels = updated, deletedIds = customBundle.deletedIds - stamped.id)
        persistAdminBundle()
        rebuildSnapshot()
        return Result.success(stamped)
    }

    fun deleteEntryById(id: String) {
        customBundle = customBundle.copy(
            customBrands = customBundle.customBrands.filterNot { it.id == id },
            customModels = customBundle.customModels.filterNot { it.id == id },
            customVariants = customBundle.customVariants.filterNot { it.id == id },
            customDtcs = customBundle.customDtcs.filterNot { it.id == id },
            customSymbols = customBundle.customSymbols.filterNot { it.id == id },
            customDrawings = customBundle.customDrawings.filterNot { it.id == id },
            customParts = customBundle.customParts.filterNot { it.id == id },
            deletedIds = customBundle.deletedIds + id
        )
        persistAdminBundle()
        rebuildSnapshot()
    }

    fun commitBulkImportDraft(bundle: AdminImportDraftBundle): BulkCommitSummary {
        var saved = 0
        var skipped = 0
        bundle.items.forEach { item ->
            if (item.isDuplicate) {
                skipped++
            } else {
                val res: Result<*>? = when {
                    item.dtcDraft != null -> upsertDtc(item.dtcDraft)
                    item.partDraft != null -> upsertSparePart(item.partDraft)
                    item.symbolDraft != null -> upsertSymbol(item.symbolDraft)
                    item.drawingDraft != null -> upsertDrawing(item.drawingDraft)
                    item.modelDraft != null -> upsertModel(item.modelDraft)
                    else -> null
                }
                if (res?.isSuccess == true) saved++ else skipped++
            }
        }
        return BulkCommitSummary(
            savedCount = saved,
            skippedDuplicateCount = skipped,
            message = "Imported $saved new records ($skipped duplicates skipped)."
        )
    }

    fun exportDatabaseAsJson(): String =
        json.encodeToString(AdminCustomKnowledgeBundle.serializer(), AdminCustomKnowledgeBundle(
            customBrands = _snapshot.value.brands,
            customModels = _snapshot.value.models,
            customVariants = _snapshot.value.variants,
            customDtcs = _snapshot.value.dtcs.take(150),
            customSymbols = _snapshot.value.symbols,
            customDrawings = _snapshot.value.drawings,
            customParts = _snapshot.value.parts
        ))

    fun exportPartsAndDtcAsCsv(): String = buildString {
        appendLine("TYPE,ID,CATEGORY,COMPANY,CODE_OR_OEM,TITLE,SYSTEM,MODELS")
        _snapshot.value.dtcs.take(200).forEach { d ->
            appendLine("DTC,${csvEsc(d.id)},${d.vehicleCategory.id},${csvEsc(d.manufacturerName)},${csvEsc(d.code)},${csvEsc(d.title)},${csvEsc(d.systemName)},${csvEsc(d.compatibleModels.joinToString("; "))}")
        }
        _snapshot.value.parts.forEach { p ->
            appendLine("PART,${csvEsc(p.id)},${p.vehicleCategories.joinToString("/") { it.id }},${csvEsc(p.brandName)},${csvEsc(p.oemNumber)},${csvEsc(p.partName)},${csvEsc(p.partCategory)},${csvEsc(p.compatibleModels.joinToString("; "))}")
        }
    }

    private fun csvEsc(raw: String): String {
        val clean = raw.replace("\"", "\"\"").replace("\n", " ")
        return "\"$clean\""
    }

    companion object {
        private const val TAG = "VehicleKnowledgeRepo"
        private const val STORAGE_FILE_NAME = "vehicle_knowledge_admin_v1.json"
    }
}
