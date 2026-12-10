package com.techvehicle.app.data.firebase

import android.content.Context
import android.content.Intent
import android.util.Log
import com.google.firebase.FirebaseApp

/**
 * Centralized configuration for Firebase AI Logic, Gemini model selection,
 * and Firebase App Check providers. Keeping model names and provider settings
 * here avoids hardcoding fragile or deprecated model IDs across screens and services.
 */
object FirebaseAiConfig {

    private const val TAG = "FirebaseAiConfig"

    object Models {
        /** Default general-purpose diagnostic assistant & Google Maps grounding model. */
        const val GENERAL = "gemini-3.8-flash"

        /** High-capability reasoning model for complex multi-fault & wiring analysis. */
        const val DEEP_REASONING = "gemini-4-argon"

        /** Interactive step-by-step live troubleshooting walkthrough model. */
        const val INTERACTIVE_REPAIR = "gemini-3.8-flash"

        /** Ultra-fast low-latency model for quick DTC summaries & Hinglish lookup. */
        const val FAST_LOOKUP = "gemini-3.5-flash-lite"

        /** Model paired with Tool.googleMaps() for nearby workshop & EV charger search. */
        const val MAPS_GROUNDING = "gemini-3.8-flash"

        /** Structured JSON DTC multilingual translation model. */
        const val TRANSLATION = "gemini-3.8-flash"

        private val unsupportedOrDeprecatedPrefixes = listOf(
            "gemini-1.",
            "gemini-2.",
            "gemini-pro",
            "gemini-4-hydrogen",
            "gemini-4-carbon",
            "gemini-3.1-flash-lite"
        )

        val allConfiguredModels: List<String> = listOf(
            GENERAL,
            DEEP_REASONING,
            INTERACTIVE_REPAIR,
            FAST_LOOKUP,
            MAPS_GROUNDING,
            TRANSLATION
        ).distinct()

        fun isSupportedModelId(modelName: String): Boolean {
            val normalized = modelName.trim().lowercase()
            if (normalized.isEmpty() || !normalized.startsWith("gemini-")) return false
            return unsupportedOrDeprecatedPrefixes.none { normalized.startsWith(it) }
        }
    }

    object Timeouts {
        /** Recommended 60-second outer coroutine timeout for Gemini requests. */
        const val AI_REQUEST_TIMEOUT_MS = 60_000L

        /** First-chunk stall threshold before falling back to unary / fast model. */
        const val STREAM_FIRST_CHUNK_TIMEOUT_MS = 20_000L

        /** Timeout for unary fast-model fallback execution within the 60s budget. */
        const val FALLBACK_UNARY_TIMEOUT_MS = 25_000L

        /** Fast pre-flight / recovery check timeout for Firebase App Check token retrieval. */
        const val APP_CHECK_TOKEN_TIMEOUT_MS = 8_000L
    }

    object AppCheck {
        // Authoritative SDK / AI Studio harness keys — do not rename.
        const val DEBUG_TOKEN_EXTRA = "FIREBASE_APPCHECK_DEBUG_TOKEN"
        const val DEBUG_STORE_PREFIX = "com.google.firebase.appcheck.debug.store."
        const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"

        // Resource identifiers resolved safely via Resources.getIdentifier(...)
        const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"
        const val OPTIONAL_DEBUG_TOKEN_RES = "firebase_app_check_debug_token"

        private val placeholderTokens = setOf(
            "YOUR_RECAPTCHA_ENTERPRISE_SITE_KEY",
            "YOUR_APP_CHECK_DEBUG_TOKEN",
            "YOUR_DEBUG_TOKEN"
        )

        fun resolveDebugToken(context: Context, intent: Intent?): DebugTokenSource? {
            val fromIntent = intent?.getStringExtra(DEBUG_TOKEN_EXTRA)?.trim()
            if (!fromIntent.isNullOrEmpty() && fromIntent !in placeholderTokens) {
                return DebugTokenSource(token = fromIntent, source = "Intent extra ($DEBUG_TOKEN_EXTRA)")
            }

            val fromResource = readOptionalStringResource(context, OPTIONAL_DEBUG_TOKEN_RES)
            if (!fromResource.isNullOrEmpty() && fromResource !in placeholderTokens) {
                return DebugTokenSource(token = fromResource, source = "string resource ($OPTIONAL_DEBUG_TOKEN_RES)")
            }

            return null
        }

        fun resolveRecaptchaSiteKey(context: Context): String? {
            val key = readOptionalStringResource(context, RECAPTCHA_SITE_KEY_RES)
            if (key.isNullOrBlank() || key in placeholderTokens) {
                return null
            }
            return key
        }

        private fun readOptionalStringResource(context: Context, resName: String): String? {
            return runCatching {
                val resId = context.resources.getIdentifier(resName, "string", context.packageName)
                if (resId != 0) context.getString(resId).trim().takeIf { it.isNotEmpty() } else null
            }.onFailure { err ->
                Log.w(TAG, "Unable to read optional resource '$resName'", err)
            }.getOrNull()
        }
    }

    data class DebugTokenSource(
        val token: String,
        val source: String
    )

    data class FirebaseRuntimeInfo(
        val projectId: String,
        val applicationId: String,
        val packageName: String
    )

    fun readRuntimeInfo(context: Context): FirebaseRuntimeInfo {
        val options = runCatching {
            if (FirebaseApp.getApps(context).isNotEmpty()) {
                FirebaseApp.getInstance().options
            } else {
                null
            }
        }.getOrNull()

        return FirebaseRuntimeInfo(
            projectId = options?.projectId.orEmpty().ifBlank { "unconfigured" },
            applicationId = options?.applicationId.orEmpty().ifBlank { "unconfigured" },
            packageName = context.packageName
        )
    }
}
