package com.techvehicle.app.data.vault

import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.techvehicle.app.data.firebase.AiErrorDiagnostics
import com.techvehicle.app.data.firebase.AppCheckTokenException
import com.techvehicle.app.data.firebase.AppCheckVerificationResult
import com.techvehicle.app.data.firebase.FirebaseAiConfig
import com.techvehicle.app.data.firebase.classifyFirebaseAiError
import com.techvehicle.app.data.firebase.verifyAppCheckToken
import com.techvehicle.app.data.model.VaultAiExtractedMetadata
import com.techvehicle.app.data.vision.VisionImageUtils
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.io.File

class VaultGeminiExtractor(
    private val appCheckVerifier: suspend (forceRefresh: Boolean) -> AppCheckVerificationResult = { forceRefresh ->
        verifyAppCheckToken(forceRefresh)
    },
    private val primaryTimeoutMs: Long = 35_000L
) {
    private val extractionSchema = Schema.obj(
        properties = mapOf(
            "documentType" to Schema.string(description = "Detected automotive document category (e.g., Registration Certificate (RC), Insurance Policy, Pollution Under Control (PUC), Fitness Certificate, National Permit, Road Tax Receipt, Driving Licence, Operator Licence, Purchase Invoice)"),
            "vehicleRegistrationNumber" to Schema.string(description = "Vehicle registration or chassis number printed on the document, or empty string if unclear"),
            "issueDate" to Schema.string(description = "Issue / start date formatted strictly as YYYY-MM-DD, or empty string if missing or illegible"),
            "expiryDate" to Schema.string(description = "Expiry / valid-until date formatted strictly as YYYY-MM-DD, or empty string if no expiry or illegible"),
            "issuingAuthority" to Schema.string(description = "Issuing RTO, insurer, or regulatory authority printed on document, or empty string if unclear"),
            "vehicleMakeModel" to Schema.string(description = "Vehicle manufacturer/model printed on document if present, or empty string if unclear"),
            "confidenceNote" to Schema.string(description = "Brief factual note about clarity/legibility so the user knows which fields to double check")
        )
    )

    private fun createModel(modelName: String) = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            responseMimeType = "application/json"
            responseSchema = extractionSchema
            temperature = 0.1f
        },
        systemInstruction = content {
            text(
                """
                You extract factual metadata ONLY from user-authorized vehicle documents (RC, Insurance, PUC, Permits, Invoices, Fitness certificates).
                CRITICAL ACCURACY RULES:
                1. Read ONLY what is clearly printed or visible in the provided image or PDF.
                2. NEVER invent, guess, or extrapolate dates, registration numbers, or authorities that are missing, blurred, or cut off — leave uncertain fields as "".
                3. Format dates strictly as YYYY-MM-DD whenever readable; otherwise return "".
                4. Always include a short honest "confidenceNote" indicating fields the owner should verify before saving.
                """.trimIndent()
            )
        }
    )

    suspend fun extractMetadata(
        bitmap: Bitmap?,
        filePath: String,
        mimeType: String,
        userAuthorized: Boolean,
        forceRefreshAppCheck: Boolean = false
    ): VaultAiExtractedMetadata {
        require(userAuthorized) {
            "User authorization is required before sending document content to Gemini AI."
        }

        val modelName = FirebaseAiConfig.Models.GENERAL
        when (val status = appCheckVerifier(forceRefreshAppCheck)) {
            is AppCheckVerificationResult.Ready -> Unit
            is AppCheckVerificationResult.Unavailable -> {
                val diag = AiErrorDiagnostics(
                    userMessage = status.userMessage,
                    logSummary = "App Check unavailable before Document AI extraction: ${status.reason}",
                    troubleshootingHint = status.diagnosticDetails,
                    isAppCheckError = status.isInvalidToken,
                    isRetryable = true
                )
                throw AppCheckTokenException(diag)
            }
        }

        val fileObj = filePath.takeIf { it.isNotBlank() }?.let { File(it) }?.takeIf { it.exists() && it.isFile }
        val prompt = """
            Extract visible vehicle document fields into JSON for user verification.
            Leave any unreadable or absent field as "".
        """.trimIndent()

        val requestContent = content("user") {
            when {
                bitmap != null && !bitmap.isRecycled -> {
                    val prepared = VisionImageUtils.downscaleIfNeeded(bitmap, 1280)
                    image(prepared)
                }
                fileObj != null && fileObj.length() <= 6_000_000L && mimeType.equals("application/pdf", ignoreCase = true) -> {
                    inlineData(fileObj.readBytes(), "application/pdf")
                }
                fileObj != null -> {
                    val firstPage = VaultFileManager.renderPdfPage(fileObj, 0, 1280).first
                    if (firstPage != null) {
                        image(firstPage)
                    } else {
                        throw IllegalArgumentException("Unable to prepare this file for AI extraction. Please enter metadata manually.")
                    }
                }
                else -> throw IllegalArgumentException("Attach a readable image or PDF before running AI extraction.")
            }
            text(prompt)
        }

        val response = try {
            withTimeout(FirebaseAiConfig.Timeouts.AI_REQUEST_TIMEOUT_MS) {
                try {
                    withTimeout(primaryTimeoutMs) {
                        createModel(modelName).generateContent(requestContent)
                    }
                } catch (_: TimeoutCancellationException) {
                    withTimeout(FirebaseAiConfig.Timeouts.FALLBACK_UNARY_TIMEOUT_MS) {
                        createModel(FirebaseAiConfig.Models.FAST_LOOKUP).generateContent(requestContent)
                    }
                }
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (e: Exception) {
            val diag = classifyFirebaseAiError(e, modelName)
            if (diag.isAppCheckError && e !is AppCheckTokenException) {
                throw AppCheckTokenException(diag, e)
            }
            throw e
        }

        return parseExtractionJson(response.text.orEmpty())
    }

    companion object {
        private const val TAG = "VaultGeminiExtractor"

        fun parseExtractionJson(raw: String): VaultAiExtractedMetadata {
            val trimmed = raw.trim()
            val start = trimmed.indexOf('{')
            val end = trimmed.lastIndexOf('}')
            val jsonText = if (start >= 0 && end > start) trimmed.substring(start, end + 1) else trimmed
            val obj = runCatching { JSONObject(jsonText) }.getOrNull() ?: return VaultAiExtractedMetadata(
                confidenceNote = "Could not parse structured fields. Please fill metadata manually."
            )
            return VaultAiExtractedMetadata(
                documentType = obj.optString("documentType").trim(),
                vehicleRegistrationNumber = obj.optString("vehicleRegistrationNumber").trim().uppercase(),
                issueDate = obj.optString("issueDate").trim(),
                expiryDate = obj.optString("expiryDate").trim(),
                issuingAuthority = obj.optString("issuingAuthority").trim(),
                vehicleMakeModel = obj.optString("vehicleMakeModel").trim(),
                confidenceNote = obj.optString("confidenceNote").trim()
                    .ifBlank { "Please verify every auto-extracted field before saving to your vault." }
            )
        }
    }
}
