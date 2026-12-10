package com.techvehicle.app.network

import android.graphics.Bitmap
import android.util.Base64
import com.techvehicle.app.BuildConfig
import com.techvehicle.app.data.catalog.DtcHindiExplainer
import com.techvehicle.app.data.model.DtcRecord
import com.techvehicle.app.data.model.EngineFocusSystem
import com.techvehicle.app.data.model.GeminiWorkshopExplanation
import com.techvehicle.app.data.model.PhotoAnalysisResult
import com.techvehicle.app.data.model.PhotoPresetComponent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.io.ByteArrayOutputStream
import java.util.concurrent.TimeUnit
import kotlin.math.max
import kotlin.math.roundToInt

@Serializable
data class GenerateContentRequest(
    val contents: List<Content>,
    val generationConfig: GenerationConfig? = null,
    val systemInstruction: Content? = null
)

@Serializable
data class Content(
    val parts: List<Part>
)

@Serializable
data class Part(
    val text: String? = null,
    val inlineData: InlineData? = null
)

@Serializable
data class InlineData(
    val mimeType: String,
    val data: String
)

@Serializable
data class GenerationConfig(
    val responseMimeType: String? = null,
    val responseSchema: JsonObject? = null,
    val temperature: Float? = null
)

@Serializable
data class GenerateContentResponse(
    val candidates: List<Candidate> = emptyList()
)

@Serializable
data class Candidate(
    val content: Content? = null
)

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

class GeminiWorkshopClient {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = false
    }

    private val apiService: GeminiApiService by lazy {
        val okHttp = OkHttpClient.Builder()
            .connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .build()

        Retrofit.Builder()
            .baseUrl("https://generativelanguage.googleapis.com/")
            .client(okHttp)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(GeminiApiService::class.java)
    }

    fun hasValidApiKey(): Boolean {
        val key = BuildConfig.GEMINI_API_KEY
        return key.isNotBlank() &&
            key != "YOUR_GEMINI_API_KEY" &&
            !key.startsWith("MY_")
    }

    private fun prepareBitmapBase64(bitmap: Bitmap): String {
        val maxEdge = 1280
        val largest = max(bitmap.width, bitmap.height)
        val scaled = if (largest > maxEdge && largest > 0) {
            val ratio = maxEdge.toFloat() / largest.toFloat()
            val targetW = (bitmap.width * ratio).roundToInt().coerceAtLeast(1)
            val targetH = (bitmap.height * ratio).roundToInt().coerceAtLeast(1)
            Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
        } else {
            bitmap
        }

        val stream = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, 82, stream)
        return Base64.encodeToString(stream.toByteArray(), Base64.NO_WRAP)
    }

    suspend fun explainDtcFault(
        record: DtcRecord,
        languageCode: String // "en" or "hi"
    ): GeminiWorkshopExplanation = withContext(Dispatchers.IO) {
        if (!hasValidApiKey()) {
            return@withContext buildDeterministicExplanation(record, languageCode)
        }

        val langInstruction = if (languageCode == "hi") {
            "Respond in clear workshop Hindi (Hinglish technical terms like Multimeter, Bar, Sensor, ECU allowed)."
        } else {
            "Respond in concise, practical workshop English."
        }

        val schema = buildJsonObject {
            put("type", "OBJECT")
            putJsonObject("properties") {
                putJsonObject("simpleExplanation") { put("type", "STRING") }
                putJsonObject("whatHappened") { put("type", "STRING") }
                putJsonObject("actionSteps") {
                    put("type", "ARRAY")
                    putJsonObject("items") { put("type", "STRING") }
                }
                putJsonObject("safetyAlert") { put("type", "STRING") }
                putJsonObject("tvaMasterTip") { put("type", "STRING") }
            }
        }

        val prompt = """
            Explain Diagnostic Trouble Code ${record.code} (${record.faultDescription}) for ${record.compatibleModels.joinToString()}.
            System: ${record.affectedSystem}. Component: ${record.affectedComponent}.
            $langInstruction
        """.trimIndent()

        try {
            val response = apiService.generateContent(
                apiKey = BuildConfig.GEMINI_API_KEY,
                request = GenerateContentRequest(
                    contents = listOf(Content(parts = listOf(Part(text = prompt)))),
                    generationConfig = GenerationConfig(
                        responseMimeType = "application/json",
                        responseSchema = schema,
                        temperature = 0.3f
                    ),
                    systemInstruction = Content(
                        parts = listOf(Part(text = "You are a Senior Master Automotive & JCB Heavy Equipment Diagnostician at Tech Vehicle Assistance (TVA)."))
                    )
                )
            )
            val rawText = response.candidates.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: return@withContext buildDeterministicExplanation(record, languageCode)

            val root = json.parseToJsonElement(rawText).jsonObject
            val steps = root["actionSteps"]?.jsonArray?.mapNotNull { it.jsonPrimitive.content } ?: record.correctiveActions.take(3)

            GeminiWorkshopExplanation(
                simpleExplanation = root["simpleExplanation"]?.jsonPrimitive?.content ?: record.faultDescription,
                whatHappened = root["whatHappened"]?.jsonPrimitive?.content ?: record.possibleCauses.firstOrNull().orEmpty(),
                actionSteps = steps,
                safetyAlert = root["safetyAlert"]?.jsonPrimitive?.content ?: record.safetyWarnings.firstOrNull().orEmpty(),
                tvaMasterTip = root["tvaMasterTip"]?.jsonPrimitive?.content ?: "Always verify live PIDs under load after clearing ${record.code}.",
                isLiveAi = true
            )
        } catch (_: Exception) {
            buildDeterministicExplanation(record, languageCode)
        }
    }

    suspend fun analyzeEngineComponentScan(
        bitmap: Bitmap?,
        focusSystem: EngineFocusSystem,
        preset: PhotoPresetComponent?,
        technicianNotes: String
    ): PhotoAnalysisResult = withContext(Dispatchers.IO) {
        if (!hasValidApiKey() || bitmap == null) {
            return@withContext buildFallbackScanResult(focusSystem, preset, technicianNotes)
        }

        val base64Jpeg = prepareBitmapBase64(bitmap)

        val schema = buildJsonObject {
            put("type", "OBJECT")
            putJsonObject("properties") {
                putJsonObject("componentIdentified") {
                    put("type", "STRING")
                    put("description", "Specific vehicle engine, powertrain, electrical, or hydraulic component visible in the scan.")
                }
                putJsonObject("healthScore") {
                    put("type", "INTEGER")
                    put("description", "Estimated visual component health score from 0 (catastrophic failure) to 100 (factory clean/intact).")
                }
                putJsonObject("severity") {
                    put("type", "STRING")
                    put("description", "One of LOW, MEDIUM, HIGH, or CRITICAL.")
                }
                putJsonObject("detectedIssues") {
                    put("type", "ARRAY")
                    putJsonObject("items") { put("type", "STRING") }
                    put("description", "2 to 4 concrete potential issues, leaks, cracks, corrosion, belt wear, or anomalies visible or suspected.")
                }
                putJsonObject("visualObservations") {
                    put("type", "STRING")
                    put("description", "Detailed summary of surface condition, fluid traces, seals, hoses, wiring, or mechanical wear.")
                }
                putJsonObject("probableRootCause") {
                    put("type", "STRING")
                    put("description", "Engineering root cause explaining why these wear patterns or symptoms occur.")
                }
                putJsonObject("recommendedChecks") {
                    put("type", "ARRAY")
                    putJsonObject("items") { put("type", "STRING") }
                    put("description", "3 concrete workshop bench, gauge, or multimeter checks with target OEM tolerances.")
                }
                putJsonObject("estimatedUrgency") {
                    put("type", "STRING")
                    put("description", "Short actionable urgency label, e.g., Immediate Stop — Do Not Run Engine, Service Within 48 Hours, or Monitor at Next PM.")
                }
                putJsonObject("safetyWarning") {
                    put("type", "STRING")
                    put("description", "Mandatory technician safety precaution before touching or disassembling this engine component.")
                }
                putJsonObject("relatedDtc") {
                    put("type", "STRING")
                    put("description", "Closest SAE OBD-II or JCB/J1939 Diagnostic Trouble Code (e.g. P0299, P0087, P0118, P0562, P0AA6, JCB-2001) or empty string if none.")
                }
                putJsonObject("recommendedPartQuery") {
                    put("type", "STRING")
                    put("description", "Concise replacement part search term for an OEM spare parts catalog (e.g. VGT Turbocharger, Serpentine Belt, MRV Valve).")
                }
            }
        }

        val contextBlock = if (preset != null) {
            "Reference benchmark selected by technician: ${preset.componentName} (${preset.machineCategory})."
        } else {
            "Engine subsystem focus: ${focusSystem.label} (${focusSystem.framingHint}). Auto-identify the exact engine component shown in the camera frame."
        }

        val prompt = """
            Inspect this camera scan of a vehicle engine bay or heavy machinery component.
            $contextBlock
            Technician observations / symptoms: ${technicianNotes.ifBlank { "None reported — rely on visual inspection of the component." }}
            
            Carefully examine the image for:
            1. Oil seepage, fuel weeping, dried coolant crust, or soot blow-by.
            2. Cracked/glazed serpentine or timing belts, split boost/coolant hoses, or loose worm clamps.
            3. Melted insulation, green pin oxidation, corroded battery/alternator terminals, or damaged sensor housings.
            4. Scoring, pitting, extruded O-rings, or mechanical misalignment.
            If the image does not clearly show a damaged vehicle part, state what is visible honestly, set severity to LOW, and list preventive engine bay checks.
        """.trimIndent()

        try {
            val response = apiService.generateContent(
                apiKey = BuildConfig.GEMINI_API_KEY,
                request = GenerateContentRequest(
                    contents = listOf(
                        Content(
                            parts = listOf(
                                Part(text = prompt),
                                Part(inlineData = InlineData(mimeType = "image/jpeg", data = base64Jpeg))
                            )
                        )
                    ),
                    generationConfig = GenerationConfig(
                        responseMimeType = "application/json",
                        responseSchema = schema,
                        temperature = 0.2f
                    ),
                    systemInstruction = Content(
                        parts = listOf(
                            Part(
                                text = "You are a Senior Master Automotive, Diesel CRDi, EV, and JCB Heavy Equipment Diagnostic Inspector. Provide accurate, safety-first visual defect assessments from engine bay camera scans."
                            )
                        )
                    )
                )
            )
            val rawText = response.candidates.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: throw IllegalStateException("Empty Gemini vision response")
            val root = json.parseToJsonElement(rawText).jsonObject

            val normalizedSeverity = (root["severity"]?.jsonPrimitive?.content ?: "MEDIUM")
                .uppercase()
                .let { if (it in setOf("LOW", "MEDIUM", "HIGH", "CRITICAL")) it else "MEDIUM" }

            val defaultScore = when (normalizedSeverity) {
                "CRITICAL" -> 25
                "HIGH" -> 45
                "MEDIUM" -> 68
                else -> 88
            }
            val score = (root["healthScore"]?.jsonPrimitive?.intOrNull ?: defaultScore).coerceIn(0, 100)

            val issues = root["detectedIssues"]?.jsonArray
                ?.mapNotNull { it.jsonPrimitive.content.takeIf(String::isNotBlank) }
                .orEmpty()
                .ifEmpty { focusSystem.defaultIssues }

            val checks = root["recommendedChecks"]?.jsonArray
                ?.mapNotNull { it.jsonPrimitive.content.takeIf(String::isNotBlank) }
                .orEmpty()
                .ifEmpty { preset?.inspectionChecklist ?: focusSystem.defaultChecklist }

            PhotoAnalysisResult(
                componentIdentified = root["componentIdentified"]?.jsonPrimitive?.content
                    ?.takeIf { it.isNotBlank() }
                    ?: preset?.componentName
                    ?: focusSystem.defaultComponent,
                severity = normalizedSeverity,
                visualObservations = root["visualObservations"]?.jsonPrimitive?.content
                    ?.takeIf { it.isNotBlank() }
                    ?: preset?.defaultDefectSummary
                    ?: "Surface inspection completed across visible housings, joints, and electrical terminations.",
                probableRootCause = root["probableRootCause"]?.jsonPrimitive?.content
                    ?.takeIf { it.isNotBlank() }
                    ?: "Thermal cycling, seal elastomer fatigue, or vibration-induced clamp/connector loosening.",
                recommendedChecks = checks,
                safetyWarning = root["safetyWarning"]?.jsonPrimitive?.content
                    ?.takeIf { it.isNotBlank() }
                    ?: "Ensure engine is OFF, exhaust manifold is cool, and 12V/HV battery is isolated before hands-on inspection.",
                relatedDtc = root["relatedDtc"]?.jsonPrimitive?.content?.trim().orEmpty()
                    .ifBlank { preset?.relatedDtc ?: focusSystem.defaultDtc },
                isLiveAi = true,
                healthScore = score,
                detectedIssues = issues,
                estimatedUrgency = root["estimatedUrgency"]?.jsonPrimitive?.content
                    ?.takeIf { it.isNotBlank() }
                    ?: urgencyFromSeverity(normalizedSeverity),
                recommendedPartQuery = root["recommendedPartQuery"]?.jsonPrimitive?.content
                    ?.takeIf { it.isNotBlank() }
                    ?: preset?.replacementOemPart
                    ?: focusSystem.defaultPartQuery
            )
        } catch (_: Exception) {
            buildFallbackScanResult(focusSystem, preset, technicianNotes)
        }
    }

    suspend fun analyzeComponentPhoto(
        bitmap: Bitmap?,
        preset: PhotoPresetComponent,
        technicianNotes: String
    ): PhotoAnalysisResult = analyzeEngineComponentScan(
        bitmap = bitmap,
        focusSystem = EngineFocusSystem(
            id = "preset",
            label = preset.machineCategory,
            framingHint = preset.title,
            defaultComponent = preset.componentName,
            defaultIssues = listOf(preset.defaultDefectSummary),
            defaultChecklist = preset.inspectionChecklist,
            defaultDtc = preset.relatedDtc,
            defaultPartQuery = preset.replacementOemPart
        ),
        preset = preset,
        technicianNotes = technicianNotes
    )

    private fun urgencyFromSeverity(severity: String): String = when (severity) {
        "CRITICAL" -> "Immediate Lockout — Do Not Start Engine"
        "HIGH" -> "Service Prior to Next Heavy Load Shift"
        "MEDIUM" -> "Schedule Workshop Service Within 7 Days"
        else -> "Routine Preventive Monitoring"
    }

    private fun buildFallbackScanResult(
        focusSystem: EngineFocusSystem,
        preset: PhotoPresetComponent?,
        technicianNotes: String
    ): PhotoAnalysisResult {
        if (preset != null) {
            val score = when (preset.severity) {
                "CRITICAL" -> 24
                "HIGH" -> 44
                "MEDIUM" -> 64
                else -> 86
            }
            return PhotoAnalysisResult(
                componentIdentified = "${preset.componentName} (${preset.machineCategory})",
                severity = preset.severity,
                visualObservations = if (technicianNotes.isNotBlank()) {
                    "${preset.defaultDefectSummary} Field observation logged: $technicianNotes"
                } else {
                    preset.defaultDefectSummary
                },
                probableRootCause = "Seal wear, thermal cycling stress, or connector pin oxidation on ${preset.componentName}.",
                recommendedChecks = preset.inspectionChecklist,
                safetyWarning = "Depressurize hydraulic/fuel lines and isolate 12V/HV battery disconnect before disassembly.",
                relatedDtc = preset.relatedDtc,
                isLiveAi = false,
                healthScore = score,
                detectedIssues = listOf(
                    preset.defaultDefectSummary,
                    "Verify OEM tolerance readings before ordering ${preset.replacementOemPart}"
                ),
                estimatedUrgency = urgencyFromSeverity(preset.severity),
                recommendedPartQuery = preset.replacementOemPart
            )
        }

        val inferredSeverity = when {
            technicianNotes.contains("smoke", ignoreCase = true) ||
                technicianNotes.contains("burn", ignoreCase = true) ||
                technicianNotes.contains("hv", ignoreCase = true) -> "CRITICAL"
            technicianNotes.contains("leak", ignoreCase = true) ||
                technicianNotes.contains("crack", ignoreCase = true) ||
                technicianNotes.contains("knock", ignoreCase = true) -> "HIGH"
            else -> "MEDIUM"
        }

        val score = when (inferredSeverity) {
            "CRITICAL" -> 28
            "HIGH" -> 48
            else -> 68
        }

        val noteSummary = if (technicianNotes.isNotBlank()) {
            "Technician field notes correlated: \"$technicianNotes\". "
        } else {
            ""
        }

        return PhotoAnalysisResult(
            componentIdentified = focusSystem.defaultComponent,
            severity = inferredSeverity,
            visualObservations = "${noteSummary}Frame captured under '${focusSystem.label}' inspection profile. Configure GEMINI_API_KEY in AI Studio Secrets for real-time pixel-level Gemini 3.5 Flash defect vision.",
            probableRootCause = "Heat-soak elastomer degradation, clamp torque relaxation, or electrical contact fretting in the ${focusSystem.label} assembly.",
            recommendedChecks = focusSystem.defaultChecklist,
            safetyWarning = "Allow exhaust manifold & turbocharger to cool below 50°C, chock wheels, and disconnect negative battery terminal prior to hands-on probing.",
            relatedDtc = focusSystem.defaultDtc,
            isLiveAi = false,
            healthScore = score,
            detectedIssues = focusSystem.defaultIssues,
            estimatedUrgency = urgencyFromSeverity(inferredSeverity),
            recommendedPartQuery = focusSystem.defaultPartQuery
        )
    }

    private fun buildDeterministicExplanation(
        record: DtcRecord,
        languageCode: String
    ): GeminiWorkshopExplanation {
        return if (languageCode == "hi") {
            val resolvedHi = DtcHindiExplainer.resolveRecordHindi(record)
            val actionListHi = record.correctiveActions.take(2).map { DtcHindiExplainer.translateRepairToHindi(it) }
            val safetyHi = record.safetyWarnings.firstOrNull()?.let { DtcHindiExplainer.translateSafetyToHindi(it) }
                ?: "काम शुरू करने से पहले बैटरी नेगेटिव टर्मिनल हटाएं।"
            GeminiWorkshopExplanation(
                simpleExplanation = resolvedHi,
                whatHappened = "${record.affectedComponent} से सिग्नल या प्रेशर OEM रेंज से बाहर मिला है (${record.affectedSystem})।",
                actionSteps = listOf(
                    "सबसे पहले कनेक्टर पिन और वायरिंग हार्नेस में 5V/12V सप्लाई व ग्राउंड मल्टीमीटर से जांचें।",
                    record.diagnosticChecks.firstOrNull()?.let { "${it.toolRequired} से जांच करें — अपेक्षित रीडिंग: ${it.expectedReading}" }
                        ?: "सेंसर और एक्चुएटर की लाइव डेटा रीडिंग चेक करें।"
                ) + actionListHi.ifEmpty {
                    listOf("जरूरत पड़ने पर OEM पार्ट (${record.recommendedOemPart}) बदलें और DTC क्लियर कर टेस्ट ड्राइव लें।")
                },
                safetyAlert = safetyHi,
                tvaMasterTip = "TVA टिप: बिना मल्टीमीटर/गेज टेस्ट किए सीधे महंगा पार्ट न बदलें — 40% मामलों में वायरिंग या लूज पिन कारण होता है।",
                isLiveAi = false
            )
        } else {
            GeminiWorkshopExplanation(
                simpleExplanation = "${record.code}: ${record.faultDescription}",
                whatHappened = "The ECU detected an out-of-range feedback or performance drift in ${record.affectedComponent} (${record.affectedSystem}).",
                actionSteps = record.correctiveActions.take(3),
                safetyAlert = record.safetyWarnings.firstOrNull() ?: "Disconnect battery negative post and relieve residual line pressure before service.",
                tvaMasterTip = "Verify wiring pin tension and ground drop (< 0.2 Ohm) with a calibrated multimeter before replacing ${record.recommendedOemPart}.",
                isLiveAi = false
            )
        }
    }
}
