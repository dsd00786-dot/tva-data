package com.techvehicle.app.data.model

import com.techvehicle.app.data.catalog.CarWarningLight

enum class ScanVehicleType(
    val id: String,
    val displayName: String,
    val hindiName: String,
    val machineDomain: String
) {
    JCB("JCB", "JCB / Backhoe", "जेसीबी / बैकहो", "JCB"),
    EXCAVATOR("EXCAVATOR", "Excavator", "एक्सकेवेटर", "EXCAVATOR"),
    TRUCK_BUS("TRUCK_BUS", "Truck / Bus", "ट्रक / बस", "COMMERCIAL"),
    CAR("CAR", "Car", "कार", "CAR"),
    TWO_WHEELER("TWO_WHEELER", "Bike / Two-Wheeler", "बाइक / दोपहिया", "TWO_WHEELER"),
    TRACTOR("TRACTOR", "Tractor", "ट्रैक्टर", "TRACTOR"),
    ELECTRIC_VEHICLE("ELECTRIC_VEHICLE", "Electric Vehicle", "इलेक्ट्रिक वाहन (EV)", "EV"),
    OTHER("OTHER", "Other Vehicle", "अन्य वाहन", "OTHER");

    companion object {
        fun fromId(raw: String?): ScanVehicleType {
            val clean = raw.orEmpty().trim()
            return entries.firstOrNull {
                it.id.equals(clean, ignoreCase = true) ||
                    it.displayName.equals(clean, ignoreCase = true) ||
                    it.hindiName.equals(clean, ignoreCase = true)
            } ?: when {
                clean.contains("EXCAVATOR", ignoreCase = true) || clean.contains("POCLAIN", ignoreCase = true) -> EXCAVATOR
                clean.contains("TRACTOR", ignoreCase = true) -> TRACTOR
                clean.contains("BIKE", ignoreCase = true) || clean.contains("MOTORCYCLE", ignoreCase = true) -> TWO_WHEELER
                clean.contains("TRUCK", ignoreCase = true) || clean.contains("BUS", ignoreCase = true) -> TRUCK_BUS
                clean.contains("JCB", ignoreCase = true) || clean.contains("BACKHOE", ignoreCase = true) -> JCB
                else -> CAR
            }
        }
    }
}

enum class VisionScanMode(
    val id: String,
    val label: String,
    val hindiLabel: String,
    val subtitle: String
) {
    COMPONENT_INSPECTION(
        id = "COMPONENT_INSPECTION",
        label = "Component / Engine Scan",
        hindiLabel = "पुर्जा / इंजन स्कैन",
        subtitle = "Identify parts, leaks, wear, sensors, wiring & hydraulic faults"
    ),
    DASHBOARD_WARNING_SYMBOL(
        id = "DASHBOARD_WARNING_SYMBOL",
        label = "Dashboard Warning Symbol",
        hindiLabel = "डैशबोर्ड चेतावनी चिह्न",
        subtitle = "Identify dashboard warning lights, danger level & safe-to-drive advice"
    );

    companion object {
        fun fromId(raw: String?): VisionScanMode {
            return entries.firstOrNull { it.id.equals(raw?.trim(), ignoreCase = true) }
                ?: COMPONENT_INSPECTION
        }
    }
}

enum class VisionSeverity(
    val id: String,
    val label: String,
    val hindiLabel: String,
    val legacySeverity: String
) {
    INFORMATIONAL("INFORMATIONAL", "Informational", "सूचनात्मक", "LOW"),
    CAUTION("CAUTION", "Caution", "सावधानी", "HIGH"),
    CRITICAL("CRITICAL", "Critical", "अति गंभीर", "CRITICAL");

    companion object {
        fun fromRaw(raw: String?): VisionSeverity {
            val upper = raw.orEmpty().trim().uppercase()
            return when {
                upper.contains("CRIT") || upper.contains("DANGER") || upper.contains("STOP") -> CRITICAL
                upper.contains("CAUT") || upper.contains("WARN") || upper.contains("HIGH") || upper.contains("MED") -> CAUTION
                else -> INFORMATIONAL
            }
        }
    }
}

enum class VisionConfidence(
    val id: String,
    val label: String,
    val hindiLabel: String
) {
    HIGH("HIGH", "High", "उच्च"),
    MEDIUM("MEDIUM", "Medium", "मध्यम"),
    LOW("LOW", "Low", "कम");

    companion object {
        fun fromRaw(raw: String?): VisionConfidence {
            val upper = raw.orEmpty().trim().uppercase()
            return when {
                upper.contains("HIGH") -> HIGH
                upper.contains("LOW") -> LOW
                else -> MEDIUM
            }
        }
    }
}

data class VisionFaultDetail(
    val title: String,
    val cause: String,
    val symptoms: String,
    val severity: VisionSeverity
)

data class AiVisionStructuredReport(
    val identification: String,
    val technicalName: String,
    val commonName: String,
    val category: String,
    val vehicleType: ScanVehicleType,
    val confidence: VisionConfidence,
    val isAutomotiveRelated: Boolean,
    val imageObservations: List<String>,
    val mainFunction: String,
    val workingPrinciple: String,
    val location: String,
    val possibleFaults: List<VisionFaultDetail>,
    val symptoms: List<String>,
    val inspectionSteps: List<String>,
    val repairRecommendations: List<String>,
    val requiredTools: List<String>,
    val safetyWarnings: List<String>,
    val severity: VisionSeverity,
    val immediateAction: String,
    val relatedSystems: List<String>,
    val relatedDtcCodes: List<String>,
    val additionalInformation: String,
    val clarificationNeeded: String,
    val scanMode: VisionScanMode = VisionScanMode.COMPONENT_INSPECTION,
    val languageCode: String = "en",
    val isLiveAi: Boolean = true,
    val modelUsed: String = "",
    val createdAtIso: String = ""
) {
    val visualHealthScore: Int
        get() = when {
            !isAutomotiveRelated -> 0
            severity == VisionSeverity.CRITICAL -> 25
            severity == VisionSeverity.CAUTION -> 56
            else -> 88
        }

    fun toPhotoAnalysisResult(): PhotoAnalysisResult {
        val partQuery = when {
            technicalName.isNotBlank() && technicalName != "Unidentified" -> technicalName
            commonName.isNotBlank() -> commonName
            else -> identification
        }
        return PhotoAnalysisResult(
            componentIdentified = if (technicalName.isNotBlank() && !identification.contains(technicalName, ignoreCase = true)) {
                "$identification ($technicalName)"
            } else {
                identification
            },
            severity = severity.legacySeverity,
            healthScore = visualHealthScore,
            estimatedUrgency = immediateAction.ifBlank { severity.label },
            detectedIssues = possibleFaults.map { "${it.title}: ${it.cause}" }.ifEmpty { imageObservations },
            visualObservations = imageObservations.joinToString(" • ").ifBlank { mainFunction },
            probableRootCause = possibleFaults.firstOrNull()?.cause
                ?: additionalInformation.ifBlank { mainFunction },
            recommendedChecks = inspectionSteps.ifEmpty { repairRecommendations },
            safetyWarning = safetyWarnings.joinToString(" ").ifBlank { immediateAction },
            relatedDtc = relatedDtcCodes.firstOrNull().orEmpty(),
            recommendedPartQuery = partQuery,
            isLiveAi = isLiveAi
        )
    }
}

data class RelatedCatalogBundle(
    val matchingDtcs: List<DtcRecord> = emptyList(),
    val matchingWarningLights: List<CarWarningLight> = emptyList(),
    val matchingManuals: List<TechnicalManual> = emptyList(),
    val matchingVideos: List<VideoMasterclass> = emptyList(),
    val matchingParts: List<SparePartItem> = emptyList()
) {
    val isEmpty: Boolean
        get() = matchingDtcs.isEmpty() &&
            matchingWarningLights.isEmpty() &&
            matchingManuals.isEmpty() &&
            matchingVideos.isEmpty() &&
            matchingParts.isEmpty()
}

data class VisionFollowUpTurn(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val languageCode: String = "en",
    val timestampMs: Long = System.currentTimeMillis(),
    val isError: Boolean = false
)

enum class VisionScanStage(
    val index: Int,
    val labelEn: String,
    val labelHi: String
) {
    PREPARING_IMAGE(0, "Preparing image...", "फ़ोटो तैयार की जा रही है..."),
    ANALYSING_VISUAL(1, "Analysing visual components...", "विज़ुअल पुर्जों का विश्लेषण हो रहा है..."),
    IDENTIFYING_SYSTEM(2, "Identifying vehicle system...", "वाहन प्रणाली की पहचान हो रही है..."),
    CHECKING_FAULTS(3, "Checking possible faults...", "संभावित खराबी की जांच हो रही है..."),
    PREPARING_DIAGNOSIS(4, "Preparing diagnosis & repair steps...", "जांच व मरम्मत के चरण तैयार किए जा रहे हैं..."),
    GENERATING_RESULT(5, "Generating final result...", "अंतिम रिपोर्ट तैयार हो रही है...");

    fun labelFor(languageCode: String): String =
        if (languageCode.equals("hi", ignoreCase = true)) labelHi else labelEn
}

sealed interface VisionAnalysisUiState {
    data object Idle : VisionAnalysisUiState

    data class Loading(
        val stage: VisionScanStage,
        val totalStages: Int = VisionScanStage.entries.size
    ) : VisionAnalysisUiState

    data class Success(
        val report: AiVisionStructuredReport,
        val relatedCatalog: RelatedCatalogBundle = RelatedCatalogBundle(),
        val savedScanId: String? = null
    ) : VisionAnalysisUiState

    data class Error(
        val userMessage: String,
        val troubleshootingHint: String = "",
        val isAppCheckError: Boolean = false,
        val isNonAutomotive: Boolean = false,
        val isQualityIssue: Boolean = false,
        val canRetry: Boolean = true
    ) : VisionAnalysisUiState
}
