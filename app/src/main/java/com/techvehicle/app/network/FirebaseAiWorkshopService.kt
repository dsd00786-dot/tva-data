package com.techvehicle.app.network

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerateContentResponse
import com.google.firebase.ai.type.LatLng
import com.google.firebase.ai.type.RetrievalConfig
import com.google.firebase.ai.type.Tool
import com.google.firebase.ai.type.ToolConfig
import com.google.firebase.ai.type.content
import com.techvehicle.app.data.firebase.AiErrorDiagnostics
import com.techvehicle.app.data.firebase.AppCheckTokenException
import com.techvehicle.app.data.firebase.AppCheckVerificationResult
import com.techvehicle.app.data.firebase.FirebaseAiConfig
import com.techvehicle.app.data.firebase.classifyFirebaseAiError
import com.techvehicle.app.data.firebase.verifyAppCheckToken
import com.techvehicle.app.data.model.MapsGroundedPlace
import com.techvehicle.app.data.model.MapsSearchResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout

class FirebaseAiWorkshopService(
    private val appCheckVerifier: suspend (forceRefresh: Boolean) -> AppCheckVerificationResult = { forceRefresh ->
        verifyAppCheckToken(forceRefresh)
    },
    private val streamFirstChunkTimeoutMs: Long = FirebaseAiConfig.Timeouts.STREAM_FIRST_CHUNK_TIMEOUT_MS,
    private val unaryFallbackTimeoutMs: Long = FirebaseAiConfig.Timeouts.FALLBACK_UNARY_TIMEOUT_MS
) {

    private fun createMapsGroundedModel(
        hubName: String,
        userLat: Double? = null,
        userLng: Double? = null,
        modelNameOverride: String = FirebaseAiConfig.Models.MAPS_GROUNDING
    ): GenerativeModel {
        val targetLatLng = if (userLat != null && userLng != null) {
            LatLng(userLat, userLng)
        } else {
            hubCoordinates(hubName)
        }
        return Firebase.ai.generativeModel(
            modelName = modelNameOverride,
            tools = listOf(Tool.googleMaps()),
            toolConfig = ToolConfig(
                retrievalConfig = RetrievalConfig.builder()
                    .setLatLng(targetLatLng)
                    .setLanguageCode("en")
                    .build()
            ),
            systemInstruction = content {
                text("$MAPS_SYSTEM_INSTRUCTION Active service location context: $hubName.")
            }
        )
    }

    private suspend fun ensureAppCheckReady(
        modelName: String,
        forceRefresh: Boolean = false
    ) {
        if (!FirebaseAiConfig.Models.isSupportedModelId(modelName)) {
            Log.w(TAG, "Model ID '$modelName' is not in recommended FirebaseAiConfig.Models allowlist.")
        }
        when (val status = appCheckVerifier(forceRefresh)) {
            is AppCheckVerificationResult.Ready -> {
                Log.d(
                    TAG,
                    "App Check pre-flight ready for '$modelName' (provider=${status.providerMode})."
                )
            }
            is AppCheckVerificationResult.Unavailable -> {
                val diagnostics = AiErrorDiagnostics(
                    userMessage = status.userMessage,
                    logSummary = "App Check token unavailable before calling '$modelName': ${status.reason}",
                    troubleshootingHint = status.diagnosticDetails,
                    isAppCheckError = status.isInvalidToken,
                    isRetryable = true
                )
                if (status.isInvalidToken) {
                    Log.e(TAG, "${diagnostics.logSummary}\n${diagnostics.troubleshootingHint}")
                } else {
                    Log.w(TAG, "${diagnostics.logSummary} | ${diagnostics.troubleshootingHint}")
                }
                throw AppCheckTokenException(diagnostics)
            }
        }
    }

    suspend fun searchNearbyWithMapsGrounding(
        query: String,
        hubName: String,
        userLat: Double? = null,
        userLng: Double? = null,
        forceRefreshAppCheck: Boolean = false
    ): MapsSearchResult {
        val cleanQuery = query.trim().ifBlank { "Authorized automotive & JCB heavy equipment service centers" }
        val prompt = """
            Find up-to-date nearby locations near $hubName for: $cleanQuery.
            List the best matching workshops, EV charging hubs, or spare parts outlets with practical highlights (services offered, address/area, and why it fits).
        """.trimIndent()

        try {
            ensureAppCheckReady(
                modelName = FirebaseAiConfig.Models.MAPS_GROUNDING,
                forceRefresh = forceRefreshAppCheck
            )
            val response = try {
                withTimeout(streamFirstChunkTimeoutMs) {
                    createMapsGroundedModel(hubName, userLat, userLng).generateContent(prompt)
                }
            } catch (primaryTimeout: TimeoutCancellationException) {
                Log.w(
                    TAG,
                    "Maps grounding primary model '${FirebaseAiConfig.Models.MAPS_GROUNDING}' timed out; " +
                        "retrying with ${FirebaseAiConfig.Models.FAST_LOOKUP}.",
                    primaryTimeout
                )
                withTimeout(unaryFallbackTimeoutMs) {
                    createMapsGroundedModel(
                        hubName = hubName,
                        userLat = userLat,
                        userLng = userLng,
                        modelNameOverride = FirebaseAiConfig.Models.FAST_LOOKUP
                    ).generateContent(prompt)
                }
            }

            val text = response.text?.trim().orEmpty()
            val places = extractPlaces(response)

            if (text.isBlank() && places.isEmpty()) {
                throw IllegalStateException("Google Maps grounding returned an empty response.")
            }

            return MapsSearchResult(
                query = cleanQuery,
                summaryText = text.ifBlank { "Verified Google Maps locations near $hubName:" },
                places = places,
                hubLabel = hubName
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val diagnostics = classifyFirebaseAiError(e, FirebaseAiConfig.Models.MAPS_GROUNDING)
            if (diagnostics.isAppCheckError) {
                Log.e(
                    TAG,
                    "Maps grounding App Check error for '$cleanQuery' (${diagnostics.logSummary})\n${diagnostics.troubleshootingHint}"
                )
                if (e !is AppCheckTokenException) {
                    throw AppCheckTokenException(diagnostics, e)
                }
            } else {
                Log.w(
                    TAG,
                    "Maps grounding query failed for '$cleanQuery' (${diagnostics.logSummary}) | ${diagnostics.troubleshootingHint}"
                )
            }
            throw e
        }
    }

    private fun extractPlaces(response: GenerateContentResponse): List<MapsGroundedPlace> {
        return response.candidates
            .firstOrNull()
            ?.groundingMetadata
            ?.groundingChunks
            ?.mapNotNull { chunk ->
                val maps = chunk.maps ?: return@mapNotNull null
                val title = maps.title.orEmpty().ifBlank { "Google Maps Place" }
                val uri = maps.uri.orEmpty()
                if (uri.isBlank() && title.isBlank()) {
                    null
                } else {
                    MapsGroundedPlace(
                        title = title,
                        uri = uri,
                        placeId = maps.placeId.orEmpty()
                    )
                }
            }
            .orEmpty()
            .distinctBy { it.uri.ifBlank { it.placeId.ifBlank { it.title } } }
    }

    companion object {
        private const val TAG = "FirebaseAiWorkshop"
        const val AI_TIMEOUT_MS = FirebaseAiConfig.Timeouts.AI_REQUEST_TIMEOUT_MS
        private const val MAPS_SYSTEM_INSTRUCTION =
            "You are TVA Field Location & Spares Navigator grounded in Google Maps data. Help mechanics and fleet owners find nearby verified heavy equipment workshops, authorized JCB/commercial service centers, EV DC fast chargers, hydraulic hose crimping shops, and OEM spare parts dealers near their active hub."

        fun hubCoordinates(hubName: String): LatLng = when {
            hubName.contains("Panvel", ignoreCase = true) ||
                hubName.contains("Navi Mumbai", ignoreCase = true) -> LatLng(19.0330, 73.0297)
            hubName.contains("Pune", ignoreCase = true) ||
                hubName.contains("Chakan", ignoreCase = true) -> LatLng(18.7606, 73.8636)
            hubName.contains("Delhi", ignoreCase = true) ||
                hubName.contains("Faridabad", ignoreCase = true) -> LatLng(28.4089, 77.3178)
            hubName.contains("Bengaluru", ignoreCase = true) ||
                hubName.contains("Peenya", ignoreCase = true) -> LatLng(13.0285, 77.5197)
            else -> LatLng(19.0760, 72.8777) // Mumbai Central & Western Hub
        }
    }
}
