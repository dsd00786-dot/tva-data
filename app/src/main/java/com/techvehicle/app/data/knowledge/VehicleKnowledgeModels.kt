package com.techvehicle.app.data.knowledge

import com.techvehicle.app.R
import com.techvehicle.app.data.model.DtcDecoderRecord
import kotlinx.serialization.Serializable

/**
 * Exact 1-4 display & navigation order required by the Tech Vehicle Knowledge System:
 * 1. JCB / Backhoe Loader
 * 2. Car
 * 3. Truck
 * 4. Bike
 */
@Serializable
enum class VehicleCategoryType(
    val id: String,
    val displayName: String,
    val shortName: String,
    val subtitleTag: String,
    val accentColorHex: Long,
    val iconRes: Int,
    val orderIndex: Int
) {
    JCB(
        id = "JCB",
        displayName = "JCB / Backhoe Loader",
        shortName = "JCB",
        subtitleTag = "Stage V • Hydraulics",
        accentColorHex = 0xFFEAB308,
        iconRes = R.drawable.ic_3d_jcb_service,
        orderIndex = 1
    ),
    CAR(
        id = "CAR",
        displayName = "Car",
        shortName = "Car",
        subtitleTag = "OBD-II • EV • CRDi",
        accentColorHex = 0xFF2563EB,
        iconRes = R.drawable.ic_3d_car_service,
        orderIndex = 2
    ),
    TRUCK(
        id = "TRUCK",
        displayName = "Truck",
        shortName = "Truck",
        subtitleTag = "SAE J1939 • BS6",
        accentColorHex = 0xFF4F46E5,
        iconRes = R.drawable.ic_3d_cat_truck,
        orderIndex = 3
    ),
    BIKE(
        id = "BIKE",
        displayName = "Bike",
        shortName = "Bike",
        subtitleTag = "FI • ABS • OBD2B",
        accentColorHex = 0xFFEF4444,
        iconRes = R.drawable.ic_3d_bike_service,
        orderIndex = 4
    );

    companion object {
        val ordered: List<VehicleCategoryType> = listOf(JCB, CAR, TRUCK, BIKE)

        fun fromId(raw: String?): VehicleCategoryType =
            ordered.firstOrNull { it.id.equals(raw?.trim(), ignoreCase = true) } ?: JCB
    }
}

@Serializable
enum class KnowledgeFolderType(
    val id: String,
    val folderNumber: Int,
    val title: String,
    val shortTitle: String,
    val subtitle: String,
    val iconRes: Int
) {
    DTC(
        id = "DTC",
        folderNumber = 1,
        title = "DTC – Diagnostic Trouble Codes",
        shortTitle = "DTC Codes",
        subtitle = "Fault codes, causes, testing & repair",
        iconRes = R.drawable.ic_3d_diagnostics
    ),
    SYMBOLS(
        id = "SYMBOLS",
        folderNumber = 2,
        title = "Vehicle Symbols & Warning Indicators",
        shortTitle = "Warning Symbols",
        subtitle = "Cluster indicators, causes & reset",
        iconRes = R.drawable.ic_3d_folder_symbols
    ),
    DRAWINGS(
        id = "DRAWINGS",
        folderNumber = 3,
        title = "Technical Drawings & Diagrams",
        shortTitle = "Tech Drawings",
        subtitle = "Engine, wiring, hydraulic & pinouts",
        iconRes = R.drawable.ic_3d_schematics
    ),
    PARTS(
        id = "PARTS",
        folderNumber = 4,
        title = "Spare Parts & Component Details",
        shortTitle = "Spare Parts",
        subtitle = "OEM numbers, specs, testing & prices",
        iconRes = R.drawable.ic_3d_spare_parts
    );

    companion object {
        val ordered: List<KnowledgeFolderType> = listOf(DTC, SYMBOLS, DRAWINGS, PARTS)

        fun fromId(raw: String?): KnowledgeFolderType =
            ordered.firstOrNull { it.id.equals(raw?.trim(), ignoreCase = true) } ?: DTC
    }
}

@Serializable
enum class KnowledgeSourceProvenance(val badgeText: String) {
    VERIFIED_OEM("Verified OEM"),
    FACTORY_CATALOG("Verified DB"),
    USER_ADMIN_DB("My Database"),
    AI_UNVERIFIED("AI-Generated • Confirm with OEM")
}

@Serializable
enum class TechnicalDrawingType(val label: String) {
    ENGINE("Engine Diagram"),
    WIRING("Electrical Wiring Diagram"),
    HYDRAULIC("Hydraulic Circuit"),
    TRANSMISSION("Transmission Diagram"),
    SENSOR_LOCATION("Sensor Location Drawing"),
    CONNECTOR_PINOUT("Connector & Pinout Diagram"),
    EXPLODED_VIEW("Component Exploded View"),
    ASSEMBLY("Assembly & Disassembly")
}

@Serializable
data class ManufacturerBrand(
    val id: String,
    val name: String,
    val shortCode: String,
    val country: String = "India",
    val tagline: String = "",
    val primaryColorHex: Long = 0xFF1D4ED8,
    val secondaryColorHex: Long = 0xFF0F172A,
    val categories: List<VehicleCategoryType>,
    val isIndianBrand: Boolean = true,
    val customLogoUri: String = "",
    val isUserAdded: Boolean = false
)

@Serializable
data class VehicleModelSpec(
    val id: String,
    val manufacturerId: String,
    val category: VehicleCategoryType,
    val name: String,
    val productionYears: String = "2018 – 2026",
    val segmentTag: String = "",
    val isUserAdded: Boolean = false
)

@Serializable
data class VehicleVariantSpec(
    val id: String,
    val modelId: String,
    val manufacturerId: String,
    val name: String,
    val engineCode: String,
    val engineSpec: String,
    val fuelType: String,
    val emissionNorm: String,
    val ecuArchitecture: String,
    val voltageSystem: String = "12V",
    val transmissionType: String = "Manual / AMT",
    val isUserAdded: Boolean = false
)

@Serializable
data class VehicleSystemSpec(
    val id: String,
    val category: VehicleCategoryType,
    val manufacturerId: String,
    val modelId: String,
    val systemName: String,
    val systemCategory: String, // Powertrain, Hydraulic, Braking, Electrical, Aftertreatment, HV EV
    val keyModules: List<String> = emptyList(),
    val linkedDtcCodes: List<String> = emptyList(),
    val linkedSymbolIds: List<String> = emptyList(),
    val linkedDrawingIds: List<String> = emptyList(),
    val linkedPartIds: List<String> = emptyList()
)

@Serializable
data class EnrichedDtcEntry(
    val id: String,
    val code: String,
    val title: String,
    val description: String,
    val faultCategory: String, // P, B, C, U, SPN-FMI
    val systemName: String,
    val vehicleCategory: VehicleCategoryType,
    val manufacturerId: String,
    val manufacturerName: String,
    val compatibleModels: List<String>,
    val possibleCauses: List<String>,
    val symptoms: List<String>,
    val diagnosticProcedure: List<String>,
    val testingProcedure: List<String>,
    val requiredTools: List<String>,
    val repairSolutions: List<String>,
    val resetVerificationProcedure: List<String>,
    val relatedPartsAndSensors: List<String>,
    val manufacturerSpecificNote: String = "",
    val severity: String = "MEDIUM",
    val provenance: KnowledgeSourceProvenance = KnowledgeSourceProvenance.FACTORY_CATALOG,
    val decoderRecord: DtcDecoderRecord? = null,
    val isUserAdded: Boolean = false,
    val hindiExplanation: String = ""
)

@Serializable
data class VehicleWarningSymbol(
    val id: String,
    val symbolIconKey: String,
    val title: String,
    val hindiTitle: String = "",
    val categoryLabel: String,
    val vehicleCategories: List<VehicleCategoryType>,
    val indicatorColorName: String, // RED, YELLOW, GREEN, BLUE, WHITE
    val severity: String, // CRITICAL, HIGH, MEDIUM, INFO
    val meaning: String,
    val possibleCauses: List<String>,
    val troubleshootingSteps: List<String>,
    val solutionSummary: String,
    val relatedDtcCodes: List<String> = emptyList(),
    val manufacturerIds: List<String> = emptyList(),
    val customImageUri: String = "",
    val provenance: KnowledgeSourceProvenance = KnowledgeSourceProvenance.FACTORY_CATALOG,
    val isUserAdded: Boolean = false
)

@Serializable
data class TechnicalDrawingItem(
    val id: String,
    val title: String,
    val drawingType: TechnicalDrawingType,
    val vehicleCategory: VehicleCategoryType,
    val manufacturerId: String,
    val manufacturerName: String,
    val modelNames: List<String>,
    val systemName: String,
    val description: String,
    val keyPinoutsAndSpecs: List<String>,
    val componentCallouts: List<String>,
    val safetyNotes: List<String>,
    val schematicPresetKey: String = "WIRING_ECU",
    val customAttachmentUri: String = "",
    val provenance: KnowledgeSourceProvenance = KnowledgeSourceProvenance.FACTORY_CATALOG,
    val isUserAdded: Boolean = false
)

@Serializable
data class EnrichedSparePart(
    val id: String,
    val partName: String,
    val oemNumber: String,
    val partCategory: String,
    val vehicleCategories: List<VehicleCategoryType>,
    val brandId: String,
    val brandName: String,
    val compatibleModels: List<String>,
    val compatibleVariants: List<String>,
    val technicalDescription: String,
    val workingPrinciple: String,
    val technicalSpecs: List<String>,
    val relatedDtcCodes: List<String>,
    val failureSymptoms: List<String>,
    val testingProcedure: List<String>,
    val replacementProcedure: List<String>,
    val alternatePartNumbers: List<String>,
    val estimatedPriceInr: Int? = null,
    val supplierInfo: String = "Authorized OEM / Boodmo / IndiaMART",
    val imageRes: Int = R.drawable.img_part_turbo,
    val customImageUri: String = "",
    val attachedDocumentUri: String = "",
    val provenance: KnowledgeSourceProvenance = KnowledgeSourceProvenance.VERIFIED_OEM,
    val isUserAdded: Boolean = false
)

@Serializable
data class AdminCustomKnowledgeBundle(
    val customBrands: List<ManufacturerBrand> = emptyList(),
    val customModels: List<VehicleModelSpec> = emptyList(),
    val customVariants: List<VehicleVariantSpec> = emptyList(),
    val customDtcs: List<EnrichedDtcEntry> = emptyList(),
    val customSymbols: List<VehicleWarningSymbol> = emptyList(),
    val customDrawings: List<TechnicalDrawingItem> = emptyList(),
    val customParts: List<EnrichedSparePart> = emptyList(),
    val deletedIds: Set<String> = emptySet(),
    val adminPin: String = DEFAULT_ADMIN_PIN
) {
    companion object {
        const val DEFAULT_ADMIN_PIN = "4820"
    }
}

data class GlobalSearchFilters(
    val category: VehicleCategoryType? = null,
    val manufacturerId: String = "",
    val modelName: String = "",
    val engineType: String = "",
    val systemName: String = "",
    val partCategory: String = ""
)

data class GlobalSearchResultBundle(
    val query: String,
    val filters: GlobalSearchFilters,
    val dtcs: List<EnrichedDtcEntry> = emptyList(),
    val parts: List<EnrichedSparePart> = emptyList(),
    val symbols: List<VehicleWarningSymbol> = emptyList(),
    val drawings: List<TechnicalDrawingItem> = emptyList(),
    val brands: List<ManufacturerBrand> = emptyList(),
    val models: List<VehicleModelSpec> = emptyList()
) {
    val totalMatches: Int
        get() = dtcs.size + parts.size + symbols.size + drawings.size + brands.size + models.size
}

@Serializable
data class AiDiagnosticAdvisory(
    val query: String,
    val vehicleContext: String,
    val faultDescription: String,
    val probableCauses: List<String>,
    val sensorAndComponentMapping: List<String>,
    val stepByStepDiagnostics: List<String>,
    val repairAndResetProcedure: List<String>,
    val verifiedDbMatchIds: List<String> = emptyList(),
    val isLiveAi: Boolean = false,
    val provenanceBadge: String = KnowledgeSourceProvenance.AI_UNVERIFIED.badgeText
)

sealed interface AiDiagnosticUiState {
    data object Idle : AiDiagnosticUiState
    data class Loading(val query: String) : AiDiagnosticUiState
    data class Success(val advisory: AiDiagnosticAdvisory) : AiDiagnosticUiState
    data class Error(val query: String, val message: String, val fallback: AiDiagnosticAdvisory? = null) : AiDiagnosticUiState
}

enum class AdminImportEntityType(val label: String) {
    DTC("DTC Records"),
    SPARE_PART("Spare Parts"),
    WARNING_SYMBOL("Warning Symbols"),
    TECHNICAL_DRAWING("Technical Drawings"),
    BRAND_MODEL("Companies & Models")
}

data class AdminImportDraftItem(
    val tempId: String,
    val title: String,
    val subtitle: String,
    val isDuplicate: Boolean,
    val duplicateReason: String = "",
    val dtcDraft: EnrichedDtcEntry? = null,
    val partDraft: EnrichedSparePart? = null,
    val symbolDraft: VehicleWarningSymbol? = null,
    val drawingDraft: TechnicalDrawingItem? = null,
    val modelDraft: VehicleModelSpec? = null
)

data class AdminImportDraftBundle(
    val sourceFileName: String,
    val entityType: AdminImportEntityType,
    val items: List<AdminImportDraftItem>,
    val rawExcerpt: String = ""
)

data class BulkCommitSummary(
    val savedCount: Int,
    val skippedDuplicateCount: Int,
    val message: String
)
