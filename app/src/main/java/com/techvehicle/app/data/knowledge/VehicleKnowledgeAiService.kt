package com.techvehicle.app.data.knowledge

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.techvehicle.app.data.firebase.AppCheckVerificationResult
import com.techvehicle.app.data.firebase.FirebaseAiConfig
import com.techvehicle.app.data.firebase.verifyAppCheckToken
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
private data class AiDiagnosticJsonPayload(
    val faultDescription: String = "",
    val probableCauses: List<String> = emptyList(),
    val sensorAndComponentMapping: List<String> = emptyList(),
    val stepByStepDiagnostics: List<String> = emptyList(),
    val repairAndResetProcedure: List<String> = emptyList()
)

class VehicleKnowledgeAiService(
    private val appCheckVerifier: suspend (Boolean) -> AppCheckVerificationResult = { force ->
        verifyAppCheckToken(force)
    }
) {
    private val json = Json { ignoreUnknownKeys = true }

    private val diagnosticSchema = Schema.obj(
        mapOf(
            "faultDescription" to Schema.string("Concise technical description of the vehicle fault or symptom."),
            "probableCauses" to Schema.array(Schema.string("Ranked probable root cause")),
            "sensorAndComponentMapping" to Schema.array(Schema.string("Related sensor, ECU, wiring pin, or spare part")),
            "stepByStepDiagnostics" to Schema.array(Schema.string("Multimeter, pressure, or scan-tool test step")),
            "repairAndResetProcedure" to Schema.array(Schema.string("Repair solution and DTC reset/verification procedure"))
        )
    )

    private val model: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FirebaseAiConfig.Models.GENERAL,
            generationConfig = generationConfig {
                temperature = 0.25f
                responseMimeType = "application/json"
                responseSchema = diagnosticSchema
            },
            systemInstruction = content {
                text(
                    "You are a senior multi-brand automotive, heavy earthmoving (JCB), commercial truck (SAE J1939), " +
                        "and motorcycle FI diagnostic engineer. Strictly prioritize any verified database context provided in the prompt. " +
                        "Never invent fake OEM part numbers. If a specific OEM part number is not provided in the verified context, say 'Confirm OEM number with manufacturer catalog'."
                )
            }
        )
    }

    suspend fun analyzeWithPriority(
        query: String,
        category: VehicleCategoryType?,
        brandName: String,
        modelName: String,
        matchedResults: GlobalSearchResultBundle
    ): AiDiagnosticAdvisory {
        val cleanQuery = query.trim()
        val verifiedDtcSummaries = matchedResults.dtcs.take(3).map { d ->
            "${d.code} (${d.manufacturerName} • ${d.systemName}): ${d.title}. Causes: ${d.possibleCauses.take(3).joinToString("; ")}. " +
                "Parts: ${d.relatedPartsAndSensors.joinToString(", ")}"
        }
        val verifiedPartSummaries = matchedResults.parts.take(3).map { p ->
            "${p.partName} [OEM: ${p.oemNumber}] (${p.brandName}) — Related DTCs: ${p.relatedDtcCodes.joinToString(", ")}"
        }
        val verifiedSymbolSummaries = matchedResults.symbols.take(2).map { s ->
            "${s.title} (${s.indicatorColorName}): ${s.meaning}"
        }

        val vehicleContext = listOfNotNull(
            category?.displayName,
            brandName.takeIf { it.isNotBlank() },
            modelName.takeIf { it.isNotBlank() }
        ).joinToString(" • ").ifBlank { "Multi-Vehicle Fleet" }

        val verifiedMatchIds = (matchedResults.dtcs.take(3).map { it.id } + matchedResults.parts.take(3).map { it.id }).distinct()

        val prompt = buildString {
            appendLine("Diagnostic Query: $cleanQuery")
            appendLine("Vehicle Context: $vehicleContext")
            appendLine("--- VERIFIED APP DATABASE MATCHES (PRIORITIZE THESE) ---")
            if (verifiedDtcSummaries.isNotEmpty()) appendLine("DTC Matches:\n${verifiedDtcSummaries.joinToString("\n")}")
            if (verifiedPartSummaries.isNotEmpty()) appendLine("OEM Part Matches:\n${verifiedPartSummaries.joinToString("\n")}")
            if (verifiedSymbolSummaries.isNotEmpty()) appendLine("Warning Symbol Matches:\n${verifiedSymbolSummaries.joinToString("\n")}")
            if (verifiedDtcSummaries.isEmpty() && verifiedPartSummaries.isEmpty()) {
                appendLine("No direct verified OEM match found; provide general workshop guidance and remind technician to confirm OEM numbers.")
            }
        }

        return try {
            val check = appCheckVerifier(false)
            if (check is AppCheckVerificationResult.Unavailable) {
                Log.w(TAG, "AppCheck unavailable; using grounded offline diagnostic synthesis: ${check.reason}")
                return buildGroundedOfflineAdvisory(cleanQuery, vehicleContext, matchedResults, verifiedMatchIds)
            }
            val rawJson = withTimeout(FirebaseAiConfig.Timeouts.AI_REQUEST_TIMEOUT_MS) {
                model.generateContent(prompt).text.orEmpty()
            }
            val parsed = json.decodeFromString<AiDiagnosticJsonPayload>(rawJson)
            AiDiagnosticAdvisory(
                query = cleanQuery,
                vehicleContext = vehicleContext,
                faultDescription = parsed.faultDescription.ifBlank {
                    matchedResults.dtcs.firstOrNull()?.description ?: "Diagnostic analysis for $cleanQuery"
                },
                probableCauses = parsed.probableCauses.ifEmpty {
                    matchedResults.dtcs.firstOrNull()?.possibleCauses ?: listOf("Inspect wiring harness, sensor 5V reference, and ground continuity.")
                },
                sensorAndComponentMapping = parsed.sensorAndComponentMapping.ifEmpty {
                    matchedResults.parts.take(3).map { "${it.partName} (OEM ${it.oemNumber})" }
                        .ifEmpty { listOf("Confirm OEM part number via manufacturer catalog") }
                },
                stepByStepDiagnostics = parsed.stepByStepDiagnostics.ifEmpty {
                    matchedResults.dtcs.firstOrNull()?.diagnosticProcedure ?: listOf("Run live scan tool data stream & multimeter continuity test.")
                },
                repairAndResetProcedure = parsed.repairAndResetProcedure.ifEmpty {
                    matchedResults.dtcs.firstOrNull()?.resetVerificationProcedure ?: listOf("Repair fault, clear DTC memory, and perform road verification drive.")
                },
                verifiedDbMatchIds = verifiedMatchIds,
                isLiveAi = true,
                provenanceBadge = if (verifiedMatchIds.isNotEmpty()) {
                    "Verified DB + AI Synthesis • Confirm OEM Specs"
                } else {
                    KnowledgeSourceProvenance.AI_UNVERIFIED.badgeText
                }
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Live Gemini advisory unavailable; falling back to grounded DB synthesis.", e)
            buildGroundedOfflineAdvisory(cleanQuery, vehicleContext, matchedResults, verifiedMatchIds)
        }
    }

    fun buildGroundedOfflineAdvisory(
        query: String,
        vehicleContext: String,
        matched: GlobalSearchResultBundle,
        verifiedMatchIds: List<String>
    ): AiDiagnosticAdvisory {
        val topDtc = matched.dtcs.firstOrNull()
        val topPart = matched.parts.firstOrNull()
        val topSym = matched.symbols.firstOrNull()

        return AiDiagnosticAdvisory(
            query = query,
            vehicleContext = vehicleContext,
            faultDescription = topDtc?.let { "${it.code}: ${it.title} — ${it.description}" }
                ?: topPart?.let { "${it.partName} (OEM ${it.oemNumber}): ${it.technicalDescription}" }
                ?: topSym?.let { "${it.title}: ${it.meaning}" }
                ?: "No exact OEM record matched '$query' in the verified catalog. Use system checks below and confirm specifications with manufacturer service data.",
            probableCauses = topDtc?.possibleCauses
                ?: topPart?.failureSymptoms
                ?: topSym?.possibleCauses
                ?: listOf(
                    "Open or high-resistance sensor wiring harness / corroded connector pins",
                    "Missing 5.0V ECU reference or weak chassis/engine ground strap",
                    "Failed primary transducer, solenoid actuator, or mechanical wear"
                ),
            sensorAndComponentMapping = buildList {
                matched.parts.take(3).forEach { add("${it.partName} • Verified OEM: ${it.oemNumber}") }
                topDtc?.relatedPartsAndSensors?.forEach { add("Related Component: $it") }
                matched.drawings.take(2).forEach { add("Schematic: ${it.title}") }
                if (isEmpty()) add("No verified OEM part linked — confirm part number in official OEM catalog.")
            }.distinct(),
            stepByStepDiagnostics = topDtc?.diagnosticProcedure
                ?: topPart?.testingProcedure
                ?: topSym?.troubleshootingSteps
                ?: listOf(
                    "1. Connect diagnostic scan tool to read stored & pending DTCs and freeze frame telemetry.",
                    "2. Inspect connector terminals for moisture, bent pins, or oil contamination.",
                    "3. Measure 5V/12V/24V supply voltage and end-to-end wire continuity (< 0.5 Ohm)."
                ),
            repairAndResetProcedure = topDtc?.let { it.repairSolutions + it.resetVerificationProcedure }
                ?: topPart?.replacementProcedure
                ?: listOf(
                    "Complete mechanical/electrical repair using OEM-grade components.",
                    "Clear fault memory, perform 15-minute load/road test, and confirm warning indicator stays OFF."
                ),
            verifiedDbMatchIds = verifiedMatchIds,
            isLiveAi = false,
            provenanceBadge = if (verifiedMatchIds.isNotEmpty()) {
                "Verified DB Priority Match (Offline Synthesis)"
            } else {
                "Offline Guidance • Unverified (Confirm with OEM)"
            }
        )
    }

    companion object {
        private const val TAG = "VehicleKnowledgeAi"
    }
}
