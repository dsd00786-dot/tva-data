package com.techvehicle.app.network

import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.techvehicle.app.data.firebase.AiErrorDiagnostics
import com.techvehicle.app.data.firebase.AppCheckTokenException
import com.techvehicle.app.data.firebase.AppCheckVerificationResult
import com.techvehicle.app.data.firebase.FirebaseAiConfig
import com.techvehicle.app.data.firebase.classifyFirebaseAiError
import com.techvehicle.app.data.firebase.verifyAppCheckToken
import com.techvehicle.app.data.model.AiVisionStructuredReport
import com.techvehicle.app.data.model.ScanVehicleType
import com.techvehicle.app.data.model.VisionConfidence
import com.techvehicle.app.data.model.VisionFaultDetail
import com.techvehicle.app.data.model.VisionFollowUpTurn
import com.techvehicle.app.data.model.VisionScanMode
import com.techvehicle.app.data.model.VisionScanStage
import com.techvehicle.app.data.model.VisionSeverity
import com.techvehicle.app.data.vision.VisionImageUtils
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant

class FirebaseAiVisionService(
    private val appCheckVerifier: suspend (forceRefresh: Boolean) -> AppCheckVerificationResult = { forceRefresh ->
        verifyAppCheckToken(forceRefresh)
    },
    private val primaryTimeoutMs: Long = 35_000L,
    private val fallbackTimeoutMs: Long = FirebaseAiConfig.Timeouts.FALLBACK_UNARY_TIMEOUT_MS
) {

    private val faultDetailSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Short fault or defect title"),
            "cause" to Schema.string(description = "Root mechanical, electrical, or hydraulic cause"),
            "symptoms" to Schema.string(description = "Noticeable vehicle symptoms caused by this issue"),
            "severity" to Schema.string(description = "One of: Informational, Caution, Critical")
        )
    )

    private val visionReportSchema = Schema.obj(
        properties = mapOf(
            "identification" to Schema.string(description = "Clear name of the identified automotive component or dashboard warning symbol"),
            "technicalName" to Schema.string(description = "Standard OEM or engineering technical term in English"),
            "commonName" to Schema.string(description = "Everyday mechanic or workshop name"),
            "category" to Schema.string(description = "Vehicle subsystem category (e.g. Cooling System, Turbo & Intake, Brake System, Dashboard Warning)"),
            "vehicleType" to Schema.string(description = "Matching vehicle type context"),
            "confidence" to Schema.string(description = "One of: High, Medium, Low"),
            "isAutomotiveRelated" to Schema.boolean(description = "True only if the image shows an automotive part, dashboard symbol, engine bay, wiring, or vehicle system"),
            "imageObservations" to Schema.array(
                items = Schema.string(),
                description = "Specific visual cues observed directly in the photo (leaks, corrosion, belt cracks, soot, lit warning color)"
            ),
            "mainFunction" to Schema.string(description = "What this component or dashboard indicator does"),
            "workingPrinciple" to Schema.string(description = "How the part or sensor system operates"),
            "location" to Schema.string(description = "Where this component is typically located or mounted"),
            "possibleFaults" to Schema.array(
                items = faultDetailSchema,
                description = "Likely faults correlated with visual evidence and vehicle type"
            ),
            "symptoms" to Schema.array(
                items = Schema.string(),
                description = "Common symptoms a driver or operator notices"
            ),
            "inspectionSteps" to Schema.array(
                items = Schema.string(),
                description = "Numbered practical diagnostic and bench/meter checks"
            ),
            "repairRecommendations" to Schema.array(
                items = Schema.string(),
                description = "Actionable repair solutions and when to visit a certified mechanic"
            ),
            "requiredTools" to Schema.array(
                items = Schema.string(),
                description = "Tools or test meters needed (multimeter, OBD scanner, pressure gauge, etc.)"
            ),
            "safetyWarnings" to Schema.array(
                items = Schema.string(),
                description = "Critical technician & driver safety precautions"
            ),
            "severity" to Schema.string(description = "Overall urgency level: Informational, Caution, or Critical"),
            "immediateAction" to Schema.string(description = "Clear guidance on whether the vehicle can be driven carefully or must stop immediately"),
            "relatedSystems" to Schema.array(
                items = Schema.string(),
                description = "Connected vehicle systems or assemblies"
            ),
            "relatedDtcCodes" to Schema.array(
                items = Schema.string(),
                description = "Relevant OBD-II or J1939 DTC codes only when genuinely associated"
            ),
            "additionalInformation" to Schema.string(description = "Manufacturer notes, prevention tips, or extra field guidance"),
            "clarificationNeeded" to Schema.string(description = "Empty if clear; otherwise specific guidance if photo is blurry/dark or make/model/year is needed")
        )
    )

    private fun createVisionModel(modelName: String) = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            responseMimeType = "application/json"
            responseSchema = visionReportSchema
            temperature = 0.2f
        },
        systemInstruction = content {
            text(
                """
                You are TVA AI Vision, an expert automotive, two-wheeler, commercial truck/bus, EV, and JCB heavy equipment visual diagnostician.
                STRICT ACCURACY & SAFETY RULES:
                1. Inspect the ACTUAL submitted image carefully before answering.
                2. If the image is NOT related to vehicles, machinery, engines, mechanical/electrical automotive parts, tools, or dashboard indicators, set "isAutomotiveRelated": false, "confidence": "Low", and explain in "clarificationNeeded" that an automotive/machinery photo is required.
                3. If the image is blurry, dark, occluded, or too distant to identify reliably, set "confidence": "Low" and ask for a clearer photo or vehicle make/model/year in "clarificationNeeded".
                4. NEVER fabricate OEM part numbers, bolt torque specs, fluid capacities, or sensor pinouts that you are not certain about.
                5. For Critical faults (brake failure, steering loss, severe engine overheating, zero oil pressure, active EV high-voltage isolation hazard, fuel leak), explicitly state in "immediateAction" and "safetyWarnings" to STOP driving/operating immediately.
                6. Output ONLY valid JSON matching the configured schema.
                """.trimIndent()
            )
        }
    )

    private suspend fun ensureAppCheckReady(modelName: String, forceRefresh: Boolean) {
        when (val status = appCheckVerifier(forceRefresh)) {
            is AppCheckVerificationResult.Ready -> {
                Log.d(TAG, "App Check ready for Vision model '$modelName' (${status.providerMode}).")
            }
            is AppCheckVerificationResult.Unavailable -> {
                val diagnostics = AiErrorDiagnostics(
                    userMessage = status.userMessage,
                    logSummary = "App Check token unavailable before calling '$modelName': ${status.reason}",
                    troubleshootingHint = status.diagnosticDetails,
                    isAppCheckError = status.isInvalidToken,
                    isRetryable = true
                )
                Log.e(TAG, "${diagnostics.logSummary}\n${diagnostics.troubleshootingHint}")
                throw AppCheckTokenException(diagnostics)
            }
        }
    }

    suspend fun analyzeVehicleImage(
        bitmap: Bitmap,
        vehicleType: ScanVehicleType,
        scanMode: VisionScanMode,
        userDescription: String,
        languageCode: String,
        forceRefreshAppCheck: Boolean = false,
        onStageUpdate: (VisionScanStage) -> Unit = {}
    ): AiVisionStructuredReport {
        onStageUpdate(VisionScanStage.PREPARING_IMAGE)
        val preparedBitmap = VisionImageUtils.prepareBitmapForVision(bitmap)
            .getOrElse { err ->
                throw IllegalArgumentException(err.message ?: "Unable to process selected image.")
            }

        val primaryModelName = FirebaseAiConfig.Models.GENERAL
        ensureAppCheckReady(primaryModelName, forceRefreshAppCheck)

        onStageUpdate(VisionScanStage.ANALYSING_VISUAL)
        val promptText = buildVisionPrompt(
            vehicleType = vehicleType,
            scanMode = scanMode,
            userDescription = userDescription,
            languageCode = languageCode
        )

        val requestContent = content("user") {
            image(preparedBitmap)
            text(promptText)
        }

        var usedModel = primaryModelName
        val response = try {
            withTimeout(FirebaseAiConfig.Timeouts.AI_REQUEST_TIMEOUT_MS) {
                try {
                    withTimeout(primaryTimeoutMs) {
                        createVisionModel(primaryModelName).generateContent(requestContent)
                    }
                } catch (timeout: TimeoutCancellationException) {
                    usedModel = FirebaseAiConfig.Models.FAST_LOOKUP
                    Log.w(TAG, "Vision primary model '$primaryModelName' timed out; falling back to '$usedModel'.", timeout)
                    withTimeout(fallbackTimeoutMs) {
                        createVisionModel(usedModel).generateContent(requestContent)
                    }
                }
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (e: Exception) {
            val diagnostics = classifyFirebaseAiError(e, usedModel)
            if (diagnostics.isAppCheckError && e !is AppCheckTokenException) {
                throw AppCheckTokenException(diagnostics, e)
            }
            throw e
        }

        onStageUpdate(VisionScanStage.GENERATING_RESULT)
        val rawText = response.text?.trim().orEmpty()
        if (rawText.isBlank()) {
            throw IllegalStateException("Gemini Vision returned an empty response. Please try again.")
        }

        return parseVisionAnalysisJson(
            rawJson = rawText,
            selectedVehicleType = vehicleType,
            scanMode = scanMode,
            languageCode = languageCode,
            modelUsed = usedModel
        )
    }

    suspend fun askFollowUpQuestion(
        bitmap: Bitmap?,
        report: AiVisionStructuredReport,
        priorTurns: List<VisionFollowUpTurn>,
        question: String,
        languageCode: String,
        forceRefreshAppCheck: Boolean = false
    ): String {
        val cleanQuestion = question.trim()
        require(cleanQuestion.isNotBlank()) { "Please enter a question to ask Gemini." }

        val modelName = FirebaseAiConfig.Models.GENERAL
        ensureAppCheckReady(modelName, forceRefreshAppCheck)

        val isHindi = languageCode.equals("hi", ignoreCase = true)
        val languageDirective = if (isHindi) {
            "Respond in clear, simple workshop Hindi while keeping technical component names and DTC codes in English."
        } else {
            "Respond in clear, practical automotive English."
        }

        val followUpModel = Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = content {
                text(
                    """
                    You are TVA AI Vision Follow-Up Assistant.
                    Answer technician or vehicle-owner follow-up questions grounded in the captured vehicle image and the structured diagnostic report below.
                    $languageDirective
                    Keep answers practical, concise, safety-first, and honest. Never invent OEM torque values or part numbers if unsure.
                    If safety risk is Critical, strongly advise stopping vehicle operation and consulting a qualified mechanic.
                    """.trimIndent()
                )
            }
        )

        val contextSummary = buildString {
            appendLine("SAVED SCAN SUMMARY:")
            appendLine("Identified: ${report.identification} (${report.technicalName})")
            appendLine("Vehicle Type: ${report.vehicleType.displayName} | Mode: ${report.scanMode.label}")
            appendLine("Category: ${report.category} | Severity: ${report.severity.label} | Confidence: ${report.confidence.label}")
            appendLine("Immediate Action: ${report.immediateAction}")
            if (report.imageObservations.isNotEmpty()) {
                appendLine("Visual Observations: ${report.imageObservations.joinToString("; ")}")
            }
            if (report.possibleFaults.isNotEmpty()) {
                appendLine("Possible Faults: ${report.possibleFaults.joinToString("; ") { "${it.title}: ${it.cause}" }}")
            }
            if (report.relatedDtcCodes.isNotEmpty()) {
                appendLine("Related DTCs: ${report.relatedDtcCodes.joinToString(", ")}")
            }
        }

        val chatHistory = buildList<Content> {
            add(
                content("user") {
                    if (bitmap != null && !bitmap.isRecycled) {
                        val prepared = VisionImageUtils.downscaleIfNeeded(bitmap, 960)
                        image(prepared)
                    }
                    text("Here is the vehicle image I scanned and the initial diagnostic report:\n$contextSummary")
                }
            )
            add(
                content("model") {
                    text("Understood. I have reviewed the scanned vehicle image and diagnostic report for ${report.identification}. Ask any follow-up question.")
                }
            )
            priorTurns
                .filter { !it.isError && it.text.isNotBlank() }
                .takeLast(12)
                .forEach { turn ->
                    add(
                        content(if (turn.isUser) "user" else "model") {
                            text(turn.text)
                        }
                    )
                }
        }

        return try {
            withTimeout(FirebaseAiConfig.Timeouts.AI_REQUEST_TIMEOUT_MS) {
                val reply = try {
                    withTimeout(primaryTimeoutMs) {
                        followUpModel.startChat(history = chatHistory).sendMessage(cleanQuestion)
                    }
                } catch (_: TimeoutCancellationException) {
                    val fastModel = Firebase.ai.generativeModel(
                        modelName = FirebaseAiConfig.Models.FAST_LOOKUP,
                        systemInstruction = content {
                            text("You are TVA AI Vision Follow-Up Assistant. $languageDirective")
                        }
                    )
                    withTimeout(fallbackTimeoutMs) {
                        fastModel.startChat(history = chatHistory).sendMessage(cleanQuestion)
                    }
                }
                reply.text?.trim()?.takeIf { it.isNotBlank() }
                    ?: throw IllegalStateException("Gemini returned an empty answer.")
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (e: Exception) {
            val diagnostics = classifyFirebaseAiError(e, modelName)
            if (diagnostics.isAppCheckError && e !is AppCheckTokenException) {
                throw AppCheckTokenException(diagnostics, e)
            }
            throw e
        }
    }

    internal fun buildVisionPrompt(
        vehicleType: ScanVehicleType,
        scanMode: VisionScanMode,
        userDescription: String,
        languageCode: String
    ): String {
        val isHindi = languageCode.equals("hi", ignoreCase = true)
        val langInstructions = if (isHindi) {
            """
            OUTPUT LANGUAGE:
            - Keep "technicalName", DTC codes, enum values ("High"/"Medium"/"Low" and "Informational"/"Caution"/"Critical"), and standard technical nouns (ECU, ABS, DPF, EGR, OBD-II, Injector, Turbo) in clear English.
            - Write "identification", "commonName", "imageObservations", "mainFunction", "workingPrinciple", "location", "possibleFaults", "symptoms", "inspectionSteps", "repairRecommendations", "safetyWarnings", "immediateAction", "additionalInformation", and "clarificationNeeded" in simple, natural workshop Hindi (not heavy Sanskritized Hindi).
            """.trimIndent()
        } else {
            """
            OUTPUT LANGUAGE:
            - Write all fields in clear, practical, workshop-friendly English suitable for both vehicle owners and mechanics.
            """.trimIndent()
        }

        val vehicleGuidance = when (vehicleType) {
            ScanVehicleType.JCB -> "Focus on JCB backhoe loader systems: hydraulic boom/dipper/bucket cylinders, seals, MRV/spool valves, EcoMAX/Stage V diesel components, air/fuel filtration, and dashboard machine alerts."
            ScanVehicleType.EXCAVATOR -> "Focus on heavy excavator assemblies: track undercarriage/rollers, slew bearing, swing motor, main hydraulic pump, boom/arm hoses, pilot controls, and cluster warnings."
            ScanVehicleType.TRACTOR -> "Focus on agricultural tractor components: diesel fuel injector/water separator, radiator screen/chaff cooling, PTO shaft, 3-point linkage hydraulics, clutch/gearbox, and dashboard lamps."
            ScanVehicleType.TRUCK_BUS -> "Focus on commercial truck/bus systems: turbo intercooler pipes, SCR/AdBlue/DEF dosing, air brake chambers/slack adjusters, leaf springs, and heavy-duty instrument telltales."
            ScanVehicleType.TWO_WHEELER -> "Focus on motorcycle/scooter parts: chain/sprocket wear, disc brake caliper/pads, stator/wiring harness, carburetor/FI throttle body, spark plug condition, and console FI/ABS lights."
            ScanVehicleType.CAR -> "Focus on passenger car systems: belts/pulleys, coolant/oil leaks, battery/alternator wiring, brake/suspension hardware, and OBD-II dashboard telltale lights."
            ScanVehicleType.ELECTRIC_VEHICLE -> "Focus on EV high-voltage warnings, thermal coolant loops, LV 12V auxiliary battery, inverter/motor mounts, and charging port lock/pins."
            ScanVehicleType.OTHER -> "Inspect mechanical, hydraulic, electrical, and dashboard indicators carefully."
        }

        val modeFocus = when (scanMode) {
            VisionScanMode.COMPONENT_INSPECTION -> """
                SCAN MODE: Component / Engine / Mechanical / Electrical Defect Scan
                - Identify the exact component or assembly shown in the photo.
                - Inspect visible surfaces for oil leaks, coolant crust, frayed belts, swollen hoses, soot, corrosion, broken tabs, loose wiring, or hydraulic seepage.
                - $vehicleGuidance
            """.trimIndent()

            VisionScanMode.DASHBOARD_WARNING_SYMBOL -> """
                SCAN MODE: Dashboard Warning Symbol Recognition
                - Identify the exact illuminated dashboard warning symbol or telltale icon shown in the image.
                - $vehicleGuidance
                - Classify severity strictly by color and meaning:
                  * Red hazard/critical lights (Oil pressure, High coolant temp, Brake failure, Battery/charging failure, Airbag, EV HV isolation): "Critical" -> tell driver to stop safely immediately.
                  * Amber/Yellow warnings (Check Engine MIL, ABS, TPMS, DPF, AdBlue, Glow Plug, Traction): "Caution" -> inspect and service soon; avoid heavy load.
                  * Green/Blue/White active status indicators (High beam, Cruise, Eco, Fog lamp, Turn signal): "Informational" -> normal active feature explanation.
                - Mention in "clarificationNeeded" or "additionalInformation" if vehicle make, model, or year is needed when symbol designs vary by OEM.
            """.trimIndent()
        }

        val userNoteSection = if (userDescription.isNotBlank()) {
            "USER NOTES / REPORTED SYMPTOMS: $userDescription"
        } else {
            "USER NOTES / REPORTED SYMPTOMS: None provided."
        }

        return """
            Analyze the attached image carefully.
            SELECTED VEHICLE TYPE: ${vehicleType.displayName} (${vehicleType.machineDomain})
            $modeFocus
            $userNoteSection
            $langInstructions
        """.trimIndent()
    }

    companion object {
        private const val TAG = "FirebaseAiVision"

        fun parseVisionAnalysisJson(
            rawJson: String,
            selectedVehicleType: ScanVehicleType,
            scanMode: VisionScanMode,
            languageCode: String,
            modelUsed: String = FirebaseAiConfig.Models.GENERAL
        ): AiVisionStructuredReport {
            val cleaned = extractJsonObjectText(rawJson)
            val root = JSONObject(cleaned)

            val faultsArray = root.optJSONArray("possibleFaults") ?: JSONArray()
            val faults = buildList {
                for (i in 0 until faultsArray.length()) {
                    val obj = faultsArray.optJSONObject(i) ?: continue
                    val title = obj.optString("title").trim()
                    if (title.isNotBlank()) {
                        add(
                            VisionFaultDetail(
                                title = title,
                                cause = obj.optString("cause").trim(),
                                symptoms = obj.optString("symptoms").trim(),
                                severity = VisionSeverity.fromRaw(obj.optString("severity"))
                            )
                        )
                    }
                }
            }

            val isAutomotive = if (root.has("isAutomotiveRelated")) {
                root.optBoolean("isAutomotiveRelated", true)
            } else {
                true
            }

            val parsedIdentification = root.optString("identification").trim()
                .ifBlank { if (isAutomotive) "Unidentified Vehicle Component" else "Non-Automotive Image Detected" }

            val rawSeverity = root.optString("severity").trim()
            val severity = if (!isAutomotive) {
                VisionSeverity.CAUTION
            } else {
                VisionSeverity.fromRaw(rawSeverity)
            }

            return AiVisionStructuredReport(
                identification = parsedIdentification,
                technicalName = root.optString("technicalName").trim().ifBlank { parsedIdentification },
                commonName = root.optString("commonName").trim().ifBlank { parsedIdentification },
                category = root.optString("category").trim().ifBlank {
                    if (scanMode == VisionScanMode.DASHBOARD_WARNING_SYMBOL) "Dashboard Warning" else "Vehicle System"
                },
                vehicleType = selectedVehicleType,
                confidence = VisionConfidence.fromRaw(root.optString("confidence")),
                isAutomotiveRelated = isAutomotive,
                imageObservations = jsonArrayToStrings(root.optJSONArray("imageObservations")),
                mainFunction = root.optString("mainFunction").trim(),
                workingPrinciple = root.optString("workingPrinciple").trim(),
                location = root.optString("location").trim(),
                possibleFaults = faults,
                symptoms = jsonArrayToStrings(root.optJSONArray("symptoms")),
                inspectionSteps = jsonArrayToStrings(root.optJSONArray("inspectionSteps")),
                repairRecommendations = jsonArrayToStrings(root.optJSONArray("repairRecommendations")),
                requiredTools = jsonArrayToStrings(root.optJSONArray("requiredTools")),
                safetyWarnings = jsonArrayToStrings(root.optJSONArray("safetyWarnings")),
                severity = severity,
                immediateAction = root.optString("immediateAction").trim(),
                relatedSystems = jsonArrayToStrings(root.optJSONArray("relatedSystems")),
                relatedDtcCodes = jsonArrayToStrings(root.optJSONArray("relatedDtcCodes"))
                    .map { it.uppercase() }
                    .distinct(),
                additionalInformation = root.optString("additionalInformation").trim(),
                clarificationNeeded = root.optString("clarificationNeeded").trim(),
                scanMode = scanMode,
                languageCode = languageCode.ifBlank { "en" },
                isLiveAi = true,
                modelUsed = modelUsed,
                createdAtIso = Instant.now().toString()
            )
        }

        private fun extractJsonObjectText(raw: String): String {
            val trimmed = raw.trim()
            if (trimmed.startsWith("{") && trimmed.endsWith("}")) return trimmed
            val start = trimmed.indexOf('{')
            val end = trimmed.lastIndexOf('}')
            return if (start >= 0 && end > start) {
                trimmed.substring(start, end + 1)
            } else {
                trimmed
            }
        }

        private fun jsonArrayToStrings(array: JSONArray?): List<String> {
            if (array == null) return emptyList()
            return buildList {
                for (i in 0 until array.length()) {
                    val value = array.optString(i).trim()
                    if (value.isNotEmpty() && !value.equals("null", ignoreCase = true)) {
                        add(value)
                    }
                }
            }
        }
    }
}
