package com.techvehicle.app.data.model

import kotlinx.serialization.Serializable
import java.util.Locale

object DtcClassification {
    const val ALL = "ALL"
    const val GENERIC_OBD2 = "GENERIC_OBD2"
    const val MANUFACTURER_SPECIFIC = "MANUFACTURER_SPECIFIC"
    const val UDS_FAILURE_BYTE = "UDS_FAILURE_BYTE"
    const val HEAVY_EQUIPMENT_SPN_FMI = "HEAVY_EQUIPMENT_SPN_FMI"

    val filterOptions: List<Pair<String, String>> = listOf(
        ALL to "All Types",
        GENERIC_OBD2 to "Generic OBD-II",
        MANUFACTURER_SPECIFIC to "OEM Specific",
        UDS_FAILURE_BYTE to "UDS 3-Byte / FTB",
        HEAVY_EQUIPMENT_SPN_FMI to "Heavy SPN / FMI"
    )

    fun friendlyLabel(classification: String): String = when (classification.uppercase(Locale.ROOT)) {
        ALL -> "All Types"
        GENERIC_OBD2 -> "Generic OBD-II"
        MANUFACTURER_SPECIFIC -> "OEM Specific"
        UDS_FAILURE_BYTE -> "UDS 3-Byte / FTB"
        HEAVY_EQUIPMENT_SPN_FMI -> "Heavy SPN / FMI"
        else -> classification.replace('_', ' ').lowercase(Locale.ROOT)
            .split(' ')
            .joinToString(" ") { word -> word.replaceFirstChar { it.titlecase(Locale.ROOT) } }
    }

    fun friendlyVerificationLabel(status: String): String = when (status.uppercase(Locale.ROOT)) {
        "OEM_OFFICIAL" -> "OEM Official"
        "VERIFIED" -> "Verified"
        "SYNTHESIZED" -> "SAE Standard"
        else -> status.replace('_', ' ').lowercase(Locale.ROOT)
            .split(' ')
            .joinToString(" ") { word -> word.replaceFirstChar { it.titlecase(Locale.ROOT) } }
    }
}

object DtcManufacturerCatalog {
    const val ALL = "ALL"
    val manufacturers: List<String> = listOf(
        "ALL",
        "Generic",
        "JCB",
        "Maruti Suzuki",
        "Tata",
        "Mahindra",
        "Hyundai",
        "Kia",
        "Toyota",
        "Honda",
        "VW",
        "BMW",
        "Mercedes-Benz",
        "MG"
    )
}

@Serializable
data class DtcPossibleCause(
    val likelihood: String, // "HIGH", "MEDIUM", "LOW"
    val text: String,
    val system: String
)

@Serializable
data class DtcRequiredTool(
    val tool: String,
    val specification: String,
    val expectedMeasurement: String
)

@Serializable
data class DtcProcedureStep(
    val step: Int,
    val title: String,
    val procedure: String,
    val toolRequired: String,
    val expectedReading: String
)

@Serializable
data class DtcDecoderRecord(
    val id: String,
    val code: String,
    val baseCode: String,
    val failureTypeByte: String = "",
    val standardTitle: String,
    val descriptionEn: String,
    val descriptionHi: String,
    val category: String, // "P", "B", "C", "U"
    val classification: String, // GENERIC_OBD2, MANUFACTURER_SPECIFIC, UDS_FAILURE_BYTE, HEAVY_EQUIPMENT_SPN_FMI
    val systemSubsystem: String,
    val affectedComponents: List<String> = emptyList(),
    val manufacturer: String,
    val compatibleModels: List<String> = emptyList(),
    val applicableYears: String = "2016 – 2026",
    val symptoms: List<String> = emptyList(),
    val warningLights: List<String> = emptyList(),
    val possibleCauses: List<DtcPossibleCause> = emptyList(),
    val requiredTools: List<DtcRequiredTool> = emptyList(),
    val safetyPrecautions: List<String> = emptyList(),
    val diagnosticProcedure: List<DtcProcedureStep> = emptyList(),
    val wiringHarnessChecks: List<String> = emptyList(),
    val multimeterScanToolInstructions: List<String> = emptyList(),
    val recommendedRepairActions: List<String> = emptyList(),
    val postRepairVerification: List<String> = emptyList(),
    val relatedCodes: List<String> = emptyList(),
    val verificationStatus: String = "VERIFIED", // "VERIFIED", "OEM_OFFICIAL", "SYNTHESIZED"
    val isGeneric: Boolean = false,
    val severity: String = "MEDIUM",
    val domain: String = "CAR",
    val systemType: String = "ELECTRICAL",
    val recommendedOemPart: String = "",
    val youtubeId: String? = null,
    val videoTitle: String? = null,
    val spn: Int? = null,
    val fmi: Int? = null,
    val ecuName: String = ""
) {
    fun toDtcRecord(): DtcRecord {
        val resolvedDomain = domain.ifBlank {
            when {
                manufacturer.contains("JCB", ignoreCase = true) -> "JCB"
                code.startsWith("SPN", ignoreCase = true) -> "COMMERCIAL"
                code == "P0AA6" || systemSubsystem.contains("High-Voltage", ignoreCase = true) -> "EV"
                else -> "CAR"
            }
        }
        val resolvedCategoryChar = when {
            category in listOf("P", "B", "C", "U") -> category
            code.firstOrNull()?.uppercaseChar() in listOf('P', 'B', 'C', 'U') -> code.first().uppercaseChar().toString()
            else -> "P"
        }
        val resolvedSysType = systemType.ifBlank {
            if (category == "U" || category == "B" ||
                systemSubsystem.contains("CAN", ignoreCase = true) ||
                systemSubsystem.contains("Sensor", ignoreCase = true) ||
                systemSubsystem.contains("Voltage", ignoreCase = true)
            ) "ELECTRICAL" else "MECHANICAL"
        }
        return DtcRecord(
            id = id,
            code = code,
            domain = resolvedDomain,
            systemType = resolvedSysType,
            categoryChar = resolvedCategoryChar,
            manufacturer = manufacturer,
            compatibleModels = compatibleModels,
            faultDescription = standardTitle.ifBlank { descriptionEn },
            hindiSummary = descriptionHi,
            severity = severity,
            affectedSystem = systemSubsystem,
            affectedComponent = affectedComponents.joinToString(", ").ifBlank { systemSubsystem },
            symptoms = symptoms,
            possibleCauses = possibleCauses.map { "${it.text} [${it.likelihood} • ${it.system}]" },
            diagnosticChecks = diagnosticProcedure.map {
                DiagnosticCheckStep(
                    step = it.step,
                    title = it.title,
                    procedure = it.procedure,
                    toolRequired = it.toolRequired,
                    expectedReading = it.expectedReading
                )
            },
            correctiveActions = recommendedRepairActions,
            safetyWarnings = safetyPrecautions,
            recommendedOemPart = recommendedOemPart.ifBlank { affectedComponents.firstOrNull() ?: "OEM Verified Component" },
            youtubeId = youtubeId,
            videoTitle = videoTitle,
            spn = spn,
            fmi = fmi,
            ecuName = ecuName
        )
    }
}

@Serializable
data class DtcApiSearchResponse(
    val records: List<DtcDecoderRecord> = emptyList(),
    val results: List<DtcDecoderRecord> = emptyList(),
    val data: List<DtcDecoderRecord> = emptyList(),
    val totalCount: Int = 0,
    val total: Int = 0,
    val page: Int = 1,
    val pageSize: Int = 20,
    val source: String = "LIVE_API"
) {
    fun resolvedRecords(): List<DtcDecoderRecord> =
        records.ifEmpty { results }.ifEmpty { data }

    fun resolvedTotal(): Int = when {
        totalCount > 0 -> totalCount
        total > 0 -> total
        else -> resolvedRecords().size
    }
}

@Serializable
data class DtcApiCodeResponse(
    val record: DtcDecoderRecord? = null,
    val data: DtcDecoderRecord? = null,
    val source: String = "LIVE_API"
)

@Serializable
data class DtcApiStatsResponse(
    val totalCodes: Int = 0,
    val total: Int = 0,
    val genericCount: Int = 0,
    val oemCount: Int = 0,
    val jcbCount: Int = 0,
    val heavyEquipmentCount: Int = 0,
    val verifiedCount: Int = 0,
    val source: String = "LIVE_API"
) {
    fun resolvedTotalCodes(): Int = if (totalCodes > 0) totalCodes else total
}

@Serializable
data class DtcHindiTranslateRequest(
    val code: String,
    val standardTitle: String,
    val descriptionEn: String,
    val systemSubsystem: String = ""
)

@Serializable
data class DtcHindiTranslateResponse(
    val code: String = "",
    val descriptionHi: String = "",
    val source: String = "API"
)

fun DtcRecord.toDecoderRecord(): DtcDecoderRecord {
    val upperCode = code.uppercase(Locale.ROOT)
    val parts = upperCode.split("-")
    val derivedBaseCode = when {
        parts.size == 2 && parts[1].length == 2 -> parts[0]
        upperCode.matches(Regex("^[PCBU][0-9A-F]{6}$")) -> upperCode.take(5)
        else -> upperCode
    }
    val derivedFtb = when {
        parts.size == 2 && parts[1].length == 2 -> parts[1]
        upperCode.matches(Regex("^[PCBU][0-9A-F]{6}$")) -> upperCode.takeLast(2)
        else -> ""
    }
    val derivedCategory = when (categoryChar.uppercase(Locale.ROOT)) {
        "P", "B", "C", "U" -> categoryChar.uppercase(Locale.ROOT)
        else -> when (upperCode.firstOrNull()) {
            'B' -> "B"
            'C' -> "C"
            'U' -> "U"
            else -> "P"
        }
    }
    val derivedClassification = when {
        upperCode.startsWith("SPN") || upperCode.startsWith("JCB") -> DtcClassification.HEAVY_EQUIPMENT_SPN_FMI
        derivedFtb.isNotEmpty() || id.startsWith("JCB-SV-") -> DtcClassification.UDS_FAILURE_BYTE
        upperCode.length >= 2 && upperCode[1] in listOf('1', '2', '3') &&
            !manufacturer.contains("Generic", ignoreCase = true) -> DtcClassification.MANUFACTURER_SPECIFIC
        domain == "JCB" && !manufacturer.contains("Generic", ignoreCase = true) -> DtcClassification.MANUFACTURER_SPECIFIC
        else -> DtcClassification.GENERIC_OBD2
    }
    val derivedVerification = when {
        id.startsWith("SYNTH-") -> "SYNTHESIZED"
        id.startsWith("JCB-SV-") || manufacturer.contains("JCB", ignoreCase = true) ||
            manufacturer.contains("Bosch", ignoreCase = true) ||
            manufacturer.contains("OEM", ignoreCase = true) -> "OEM_OFFICIAL"
        else -> "VERIFIED"
    }
    val derivedIsGeneric = derivedClassification == DtcClassification.GENERIC_OBD2 &&
        (manufacturer.contains("Generic", ignoreCase = true) || manufacturer.contains("SAE", ignoreCase = true))

    val derivedWarningLights = when {
        upperCode.startsWith("B00") || affectedSystem.contains("SRS", ignoreCase = true) ||
            affectedSystem.contains("Airbag", ignoreCase = true) -> listOf("SRS Airbag", "Cluster Alert")
        derivedCategory == "C" || affectedSystem.contains("ABS", ignoreCase = true) -> listOf("ABS", "ESC / Traction", "Brake")
        derivedCategory == "U" -> listOf("MIL", "CAN Fault", "ABS / Cluster")
        domain == "JCB" || upperCode.startsWith("SPN") -> listOf("Master Caution", "MIL / Amber Derate", "LiveLink Alert")
        upperCode == "P0AA6" -> listOf("HV Isolation Lamp", "Ready Off", "MIL")
        else -> listOf("MIL (Check Engine)")
    }

    val structuredCauses = possibleCauses.mapIndexed { idx, raw ->
        val cleaned = raw.replace(Regex("\\s*\\[(HIGH|MEDIUM|LOW)[^]]*]$"), "").trim()
        val explicitLikelihood = Regex("\\[(HIGH|MEDIUM|LOW)").find(raw)?.groupValues?.getOrNull(1)
        val likelihood = explicitLikelihood ?: when (idx) {
            0 -> "HIGH"
            1, 2 -> "MEDIUM"
            else -> "LOW"
        }
        val sys = when {
            cleaned.contains("wire", true) || cleaned.contains("harness", true) ||
                cleaned.contains("connector", true) || cleaned.contains("pin", true) ||
                cleaned.contains("ground", true) || cleaned.contains("can", true) -> "Wiring & Connectors"
            cleaned.contains("sensor", true) || cleaned.contains("switch", true) -> "Sensors & Transducers"
            cleaned.contains("ecu", true) || cleaned.contains("ecm", true) ||
                cleaned.contains("bcm", true) || cleaned.contains("module", true) -> "Control Module"
            else -> affectedSystem.ifBlank { "Mechanical / Subsystem" }
        }
        DtcPossibleCause(likelihood = likelihood, text = cleaned, system = sys)
    }

    val structuredTools = diagnosticChecks.map { step ->
        DtcRequiredTool(
            tool = step.toolRequired,
            specification = step.title,
            expectedMeasurement = step.expectedReading
        )
    }.ifEmpty {
        listOf(
            DtcRequiredTool(
                tool = "Digital Multimeter (True RMS)",
                specification = "DC Volts 0-40V / Resistance 0-200 Ohms",
                expectedMeasurement = "5.0V ref ± 0.1V or < 0.5 Ohm harness drop"
            ),
            DtcRequiredTool(
                tool = "OBD-II / J1939 Diagnostic Scanner",
                specification = "Live PID graphing & freeze frame read",
                expectedMeasurement = "Stable sensor telemetry with zero dropouts"
            )
        )
    }

    val parsedComponents = affectedComponent.split(",", "&")
        .map { it.trim() }
        .filter { it.isNotBlank() }
        .ifEmpty { listOf(affectedSystem) }

    val harnessChecks = listOf(
        "Unplug ${parsedComponents.first()} connector and inspect female terminals for fretting corrosion, bent pins, or moisture ingress.",
        "Perform wiggle test on engine/chassis harness near mounting clips while monitoring live scanner PIDs for momentary open-circuit spikes.",
        "Verify wire-to-ground isolation (> 10 MOhm) and end-to-end continuity (< 0.5 Ohm) back to the controller ECU pins."
    )

    val meterInstructions = diagnosticChecks.map {
        "Step ${it.step} [${it.toolRequired}]: ${it.procedure} -> Target: ${it.expectedReading}"
    }.ifEmpty {
        listOf("Connect diagnostic scan tool, record Freeze Frame RPM/load/coolant temp, and verify 5V/12V supply with back-probe pins.")
    }

    val verificationSteps = listOf(
        "Clear stored & pending DTC memory with diagnostic scan tool after completing repair.",
        "Run 15-minute road/load test covering idle, cruise, and peak demand while monitoring live telemetry.",
        "Perform 2 key-off/key-on drive cycles and confirm $upperCode does not return to pending or permanent memory."
    )

    val related = when (derivedCategory) {
        "P" -> when {
            upperCode.startsWith("P040") -> listOf("P0401", "P0402", "P0404", "P0299")
            upperCode.startsWith("P029") -> listOf("P0234", "P0101", "P0400", "P2263")
            upperCode == "P0AA6" -> listOf("P0A0D", "P0A7F", "P0A80", "U0100")
            else -> listOf("P0171", "P0300", "P0400", "U0100")
        }
        "C" -> listOf("C0035", "C0040", "C0045", "U0121")
        "B" -> listOf("B0001", "B1000", "B00B7-29", "U0155")
        else -> listOf("U0100", "U0101", "U0121", "U0155")
    }.filterNot { it.equals(upperCode, ignoreCase = true) }.take(4)

    return DtcDecoderRecord(
        id = id,
        code = upperCode,
        baseCode = derivedBaseCode,
        failureTypeByte = derivedFtb,
        standardTitle = faultDescription,
        descriptionEn = faultDescription,
        descriptionHi = hindiSummary,
        category = derivedCategory,
        classification = derivedClassification,
        systemSubsystem = affectedSystem,
        affectedComponents = parsedComponents,
        manufacturer = manufacturer,
        compatibleModels = compatibleModels,
        applicableYears = if (domain == "JCB") "2018 – 2026 Stage V / BS4-BS5" else "2015 – 2026",
        symptoms = symptoms,
        warningLights = derivedWarningLights,
        possibleCauses = structuredCauses,
        requiredTools = structuredTools,
        safetyPrecautions = safetyWarnings,
        diagnosticProcedure = diagnosticChecks.map {
            DtcProcedureStep(
                step = it.step,
                title = it.title,
                procedure = it.procedure,
                toolRequired = it.toolRequired,
                expectedReading = it.expectedReading
            )
        },
        wiringHarnessChecks = harnessChecks,
        multimeterScanToolInstructions = meterInstructions,
        recommendedRepairActions = correctiveActions,
        postRepairVerification = verificationSteps,
        relatedCodes = related,
        verificationStatus = derivedVerification,
        isGeneric = derivedIsGeneric,
        severity = severity,
        domain = domain,
        systemType = systemType,
        recommendedOemPart = recommendedOemPart,
        youtubeId = youtubeId,
        videoTitle = videoTitle,
        spn = spn,
        fmi = fmi,
        ecuName = ecuName.ifBlank { extractEcuFromManufacturer(manufacturer) }
    )
}

internal fun extractEcuFromManufacturer(manufacturer: String): String {
    val parts = manufacturer.split("•")
    if (parts.size >= 2) {
        return parts.last().trim()
    }
    return Regex("[A-Za-z ]+\\(0x[0-9A-Fa-f]{2}\\)").find(manufacturer)?.value?.trim().orEmpty()
}
