package com.techvehicle.app.data.model

import androidx.annotation.DrawableRes

data class DiagnosticCheckStep(
    val step: Int,
    val title: String,
    val procedure: String,
    val toolRequired: String,
    val expectedReading: String
)

data class DtcRecord(
    val id: String,
    val code: String,
    val domain: String, // "EV", "CAR", "JCB", "COMMERCIAL"
    val systemType: String, // "MECHANICAL", "ELECTRICAL"
    val categoryChar: String, // "P", "B", "C", "U", "JCB"
    val manufacturer: String,
    val compatibleModels: List<String>,
    val faultDescription: String,
    val hindiSummary: String,
    val severity: String, // "LOW", "MEDIUM", "HIGH", "CRITICAL"
    val affectedSystem: String,
    val affectedComponent: String,
    val symptoms: List<String>,
    val possibleCauses: List<String>,
    val diagnosticChecks: List<DiagnosticCheckStep>,
    val correctiveActions: List<String>,
    val safetyWarnings: List<String>,
    val recommendedOemPart: String,
    val youtubeId: String? = null,
    val videoTitle: String? = null,
    val spn: Int? = null,
    val fmi: Int? = null,
    val ecuName: String = ""
)

data class GeminiWorkshopExplanation(
    val simpleExplanation: String,
    val whatHappened: String,
    val actionSteps: List<String>,
    val safetyAlert: String,
    val tvaMasterTip: String,
    val isLiveAi: Boolean
)

@kotlinx.serialization.Serializable
data class TranslatedDtcBundle(
    val dtcCode: String,
    val languageCode: String,
    val originalEnglishDescription: String,
    val translatedDescription: String,
    val possibleCauses: List<String>,
    val symptoms: List<String>,
    val diagnosticProcedure: List<String>,
    val repairSolutions: List<String>,
    val safetyPrecautions: List<String>,
    val sourceLabel: String = "Firebase AI Logic • Cached",
    val isAiGenerated: Boolean = false
)

sealed interface DtcTranslationUiState {
    data object Idle : DtcTranslationUiState
    data class Loading(val dtcCode: String, val languageCode: String) : DtcTranslationUiState
    data class Success(val bundle: TranslatedDtcBundle) : DtcTranslationUiState
    data class Error(
        val dtcCode: String,
        val languageCode: String,
        val message: String,
        val fallbackBundle: TranslatedDtcBundle? = null
    ) : DtcTranslationUiState
}

data class VehicleMachineSpec(
    val id: String,
    val name: String,
    val machineType: String, // "JCB" or "CAR"
    val subCategory: String,
    val yearRange: String,
    val powertrain: String,
    val systemVoltage: String,
    val nominalPressureOrBoost: String,
    val fluidOrBatteryType: String,
    val canBusSpec: String,
    val ecuArchitecture: String
)

data class SymptomOption(
    val id: String,
    val label: String,
    val category: String, // "Hydraulics", "Engine & Fuel", "Electrical & CAN", "EV High Voltage", "Transmission"
    val applicableTo: String, // "JCB", "CAR", "BOTH"
    val severityHint: String,
    val suspectedSystem: String,
    val linkedDtcCodes: List<String>
)

data class TestBenchmark(
    val id: String,
    val name: String,
    val applicableTo: String, // "JCB", "CAR", "BOTH"
    val unit: String,
    val minNominal: Double,
    val maxNominal: Double,
    val toolRequired: String,
    val failureInterpretationLow: String,
    val failureInterpretationHigh: String
)

data class RecordedBenchTest(
    val benchmark: TestBenchmark,
    val measuredValue: Double
) {
    val isOutOfSpec: Boolean
        get() = measuredValue < benchmark.minNominal || measuredValue > benchmark.maxNominal

    val deviationSummary: String
        get() = when {
            measuredValue < benchmark.minNominal ->
                "LOW (${measuredValue} ${benchmark.unit} vs ${benchmark.minNominal}-${benchmark.maxNominal} ${benchmark.unit}): ${benchmark.failureInterpretationLow}"
            measuredValue > benchmark.maxNominal ->
                "HIGH (${measuredValue} ${benchmark.unit} vs ${benchmark.minNominal}-${benchmark.maxNominal} ${benchmark.unit}): ${benchmark.failureInterpretationHigh}"
            else ->
                "PASS (${measuredValue} ${benchmark.unit} within ${benchmark.minNominal}-${benchmark.maxNominal} ${benchmark.unit})"
        }
}

data class SynthesisDossier(
    val model: VehicleMachineSpec,
    val overallSeverity: String,
    val confirmedFaults: List<String>,
    val possibleHypotheses: List<String>,
    val prioritizedSteps: List<String>,
    val safetyPrecautions: List<String>,
    val recommendedParts: List<String>
)

data class MarketplaceOffer(
    val marketplace: String,
    val sellerName: String,
    val priceInr: Int?,
    val shippingInr: Int,
    val availability: String,
    val isVerifiedOem: Boolean,
    val productUrl: String,
    val note: String = ""
)

data class SparePartItem(
    val id: String,
    val partNumber: String,
    val oemNumber: String,
    val crossReferenceOem: String = "",
    val name: String,
    val category: String, // "JCB", "CAR", "EV", "ELECTRICAL", "CONSUMABLES", "TOOLS"
    val brand: String,
    val manufacturer: String = brand,
    val compatibleModels: String,
    val description: String,
    val specifications: List<String> = emptyList(),
    val warranty: String,
    @param:DrawableRes val imageRes: Int,
    val offers: List<MarketplaceOffer>,
    val isBookmarked: Boolean = false
)

data class TechnicalManual(
    val id: String,
    val title: String,
    val category: String,
    val docType: String,
    val description: String,
    val modelCoverage: String,
    val fileSize: String,
    val pages: Int,
    val securityClassification: String,
    val keyPinoutsAndSpecs: List<String>,
    val safetyNotes: List<String>
)

data class VideoMasterclass(
    val videoId: String,
    val youtubeId: String,
    val title: String,
    val description: String,
    val category: String, // "JCB", "SENSORS", "EV", "ENGINE", "TEARDOWN"
    val duration: String,
    val views: String,
    val playlistTitle: String
)

data class FieldEngineer(
    val id: String,
    val name: String,
    val role: String,
    val specialties: List<String>,
    val rating: Double,
    val reviewCount: Int,
    val zoneName: String,
    val distanceKm: Double,
    val phoneNumber: String,
    val available: Boolean,
    val verified: Boolean,
    val latitude: Double = 19.0760,
    val longitude: Double = 72.8777,
    val area: String = "",
    val city: String = "Mumbai",
    val state: String = "Maharashtra",
    val pinCode: String = "400001"
)

enum class NearbyProviderType {
    MECHANIC,
    GARAGE,
    SPARE_PARTS
}

data class NearbyServiceProvider(
    val id: String,
    val name: String,
    val providerType: NearbyProviderType,
    val specialtyRole: String,
    val specialties: List<String>,
    val address: String,
    val area: String,
    val city: String,
    val state: String,
    val pinCode: String,
    val latitude: Double,
    val longitude: Double,
    val rating: Double,
    val reviewCount: Int,
    val phoneNumber: String,
    val isOpen24x7: Boolean = false,
    val verified: Boolean = true,
    val distanceKm: Double = 0.0
)

data class HomeServiceItem(
    val id: String,
    val name: String,
    val category: String, // "ELECTRICAL", "PLUMBING", "APPLIANCE", "HVAC", "GENERATOR_SOLAR"
    val categoryLabel: String,
    val shortDesc: String,
    val estimatedCostRange: String,
    val turnaroundTime: String,
    val warrantyDays: Int,
    val inclusions: List<String>,
    val emergencyAvailable: Boolean
)

data class PhotoPresetComponent(
    val id: String,
    val title: String,
    val machineCategory: String,
    val componentName: String,
    @param:DrawableRes val drawableRes: Int,
    val defaultDefectSummary: String,
    val severity: String,
    val inspectionChecklist: List<String>,
    val relatedDtc: String,
    val replacementOemPart: String
)

data class EngineFocusSystem(
    val id: String,
    val label: String,
    val framingHint: String,
    val defaultComponent: String,
    val defaultIssues: List<String>,
    val defaultChecklist: List<String>,
    val defaultDtc: String,
    val defaultPartQuery: String
)

data class PhotoAnalysisResult(
    val componentIdentified: String,
    val severity: String,
    val visualObservations: String,
    val probableRootCause: String,
    val recommendedChecks: List<String>,
    val safetyWarning: String,
    val relatedDtc: String,
    val isLiveAi: Boolean,
    val healthScore: Int = 68,
    val detectedIssues: List<String> = emptyList(),
    val estimatedUrgency: String = "Workshop Inspection Recommended",
    val recommendedPartQuery: String = ""
)
