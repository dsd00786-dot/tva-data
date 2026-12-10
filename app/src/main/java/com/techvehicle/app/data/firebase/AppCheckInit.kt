package com.techvehicle.app.data.firebase

import android.content.Context
import android.content.Intent
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory
import com.techvehicle.app.BuildConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

private const val TAG = "AppCheckInit"

data class AppCheckConfigurationState(
    val isConfigured: Boolean = false,
    val providerMode: String = "UNCONFIGURED",
    val projectId: String = "",
    val hasExplicitDebugToken: Boolean = false,
    val initError: String? = null
)

sealed interface AppCheckVerificationResult {
    data class Ready(
        val tokenLength: Int,
        val providerMode: String
    ) : AppCheckVerificationResult

    data class Unavailable(
        val reason: String,
        val userMessage: String,
        val diagnosticDetails: String,
        val isInvalidToken: Boolean
    ) : AppCheckVerificationResult
}

data class AiErrorDiagnostics(
    val userMessage: String,
    val logSummary: String,
    val troubleshootingHint: String,
    val isAppCheckError: Boolean,
    val isRetryable: Boolean
)

class AppCheckTokenException(
    val diagnostics: AiErrorDiagnostics,
    cause: Throwable? = null
) : Exception(diagnostics.userMessage, cause)

object AppCheckRuntimeState {
    @Volatile
    var currentState: AppCheckConfigurationState = AppCheckConfigurationState()
        internal set
}

fun configureAppCheck(context: Context, intent: Intent?) {
    try {
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
        }

        val runtimeInfo = FirebaseAiConfig.readRuntimeInfo(context)
        val persistenceKey = runCatching { FirebaseApp.getInstance().persistenceKey }.getOrDefault("")

        if (BuildConfig.DEBUG) {
            val resolvedToken = FirebaseAiConfig.AppCheck.resolveDebugToken(context, intent)
            val prefs = context.getSharedPreferences(
                "${FirebaseAiConfig.AppCheck.DEBUG_STORE_PREFIX}$persistenceKey",
                Context.MODE_PRIVATE
            )

            val hasToken = if (resolvedToken != null) {
                // Synchronous commit() guarantees the debug secret is persisted before
                // DebugAppCheckProviderFactory.getInstance() reads SharedPreferences.
                val committed = prefs.edit()
                    .putString(FirebaseAiConfig.AppCheck.DEBUG_SECRET_KEY, resolvedToken.token)
                    .commit()
                Log.d(
                    TAG,
                    "App Check debug secret saved from ${resolvedToken.source} " +
                        "(commit=$committed, project=${runtimeInfo.projectId})."
                )
                true
            } else {
                val existingSecret = prefs.getString(
                    FirebaseAiConfig.AppCheck.DEBUG_SECRET_KEY,
                    null
                )
                if (!existingSecret.isNullOrBlank()) {
                    Log.i(
                        TAG,
                        "No ${FirebaseAiConfig.AppCheck.DEBUG_TOKEN_EXTRA} extra in launch Intent; " +
                            "reusing previously persisted local debug token for project=${runtimeInfo.projectId}."
                    )
                    false
                } else {
                    Log.w(
                        TAG,
                        "No App Check debug token provided in launch Intent " +
                            "(${FirebaseAiConfig.AppCheck.DEBUG_TOKEN_EXTRA}) or resource " +
                            "(${FirebaseAiConfig.AppCheck.OPTIONAL_DEBUG_TOKEN_RES}). " +
                            "DebugAppCheckProviderFactory will generate a local UUID secret; " +
                            "if Firebase returns 'Firebase App Check token is invalid', ensure " +
                            "Firebase AI Logic ('ai_logic') is provisioned or allow-list the debug secret " +
                            "in Firebase Console -> App Check -> Apps (${runtimeInfo.packageName})."
                    )
                    false
                }
            }

            FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                DebugAppCheckProviderFactory.getInstance()
            )
            AppCheckRuntimeState.currentState = AppCheckConfigurationState(
                isConfigured = true,
                providerMode = "DEBUG",
                projectId = runtimeInfo.projectId,
                hasExplicitDebugToken = hasToken
            )
            Log.d(TAG, "DebugAppCheckProviderFactory installed for ${runtimeInfo.packageName}.")
        } else {
            val siteKey = FirebaseAiConfig.AppCheck.resolveRecaptchaSiteKey(context)
            if (!siteKey.isNullOrBlank()) {
                FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                    RecaptchaAppCheckProviderFactory.getInstance(siteKey)
                )
                AppCheckRuntimeState.currentState = AppCheckConfigurationState(
                    isConfigured = true,
                    providerMode = "RECAPTCHA_ENTERPRISE",
                    projectId = runtimeInfo.projectId,
                    hasExplicitDebugToken = false
                )
                Log.d(TAG, "RecaptchaAppCheckProviderFactory installed for ${runtimeInfo.packageName}.")
            } else {
                val missingMsg = "${FirebaseAiConfig.AppCheck.RECAPTCHA_SITE_KEY_RES} string resource " +
                    "is missing or placeholder in release build for ${runtimeInfo.packageName}."
                Log.e(TAG, missingMsg)
                AppCheckRuntimeState.currentState = AppCheckConfigurationState(
                    isConfigured = false,
                    providerMode = "UNCONFIGURED",
                    projectId = runtimeInfo.projectId,
                    initError = missingMsg
                )
            }
        }
    } catch (e: Exception) {
        Log.e(TAG, "Failed to initialize Firebase App Check", e)
        CrashlyticsManager.recordNonFatal("AppCheckInit", e)
        AppCheckRuntimeState.currentState = AppCheckConfigurationState(
            isConfigured = false,
            providerMode = if (BuildConfig.DEBUG) "DEBUG_ERROR" else "RELEASE_ERROR",
            initError = e.localizedMessage ?: e::class.java.simpleName
        )
    }
}

suspend fun verifyAppCheckToken(forceRefresh: Boolean = false): AppCheckVerificationResult {
    val state = AppCheckRuntimeState.currentState
    if (!state.isConfigured && state.initError != null) {
        val hint = buildAppCheckTroubleshootingHint(state, BuildConfig.DEBUG)
        Log.e(TAG, "App Check pre-flight check failed before token fetch: ${state.initError}\n$hint")
        return AppCheckVerificationResult.Unavailable(
            reason = state.initError,
            userMessage = friendlyAppCheckErrorMessage(BuildConfig.DEBUG),
            diagnosticDetails = "${state.initError}\n$hint",
            isInvalidToken = true
        )
    }

    return try {
        val tokenResult = withTimeout(FirebaseAiConfig.Timeouts.APP_CHECK_TOKEN_TIMEOUT_MS) {
            FirebaseAppCheck.getInstance().getAppCheckToken(forceRefresh).await()
        }
        val tokenValue = tokenResult.token
        if (tokenValue.isBlank()) {
            val hint = buildAppCheckTroubleshootingHint(state, BuildConfig.DEBUG)
            Log.e(TAG, "Firebase App Check returned an empty token (provider=${state.providerMode}).\n$hint")
            AppCheckVerificationResult.Unavailable(
                reason = "Received blank Firebase App Check token.",
                userMessage = friendlyAppCheckErrorMessage(BuildConfig.DEBUG),
                diagnosticDetails = "Blank App Check token from ${state.providerMode}.\n$hint",
                isInvalidToken = true
            )
        } else {
            Log.d(
                TAG,
                "App Check token verified (provider=${state.providerMode}, " +
                    "forceRefresh=$forceRefresh, length=${tokenValue.length})."
            )
            AppCheckVerificationResult.Ready(
                tokenLength = tokenValue.length,
                providerMode = state.providerMode
            )
        }
    } catch (timeout: TimeoutCancellationException) {
        val hint = buildAppCheckTroubleshootingHint(state, BuildConfig.DEBUG)
        Log.e(TAG, "Timed out retrieving Firebase App Check token.\n$hint", timeout)
        AppCheckVerificationResult.Unavailable(
            reason = "Timed out fetching Firebase App Check token.",
            userMessage = "App verification timed out. Check your internet connection and tap Retry.",
            diagnosticDetails = "App Check token timeout after ${FirebaseAiConfig.Timeouts.APP_CHECK_TOKEN_TIMEOUT_MS}ms.\n$hint",
            isInvalidToken = false
        )
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (e: Exception) {
        val diagnostics = classifyFirebaseAiError(
            error = e,
            modelName = "AppCheckTokenExchange",
            isDebugBuild = BuildConfig.DEBUG
        )
        Log.e(TAG, "${diagnostics.logSummary}\n${diagnostics.troubleshootingHint}", e)
        CrashlyticsManager.recordNonFatal(
            tag = "AppCheckTokenExchange",
            throwable = e,
            extras = mapOf("isAppCheckError" to diagnostics.isAppCheckError.toString())
        )
        AppCheckVerificationResult.Unavailable(
            reason = e.localizedMessage ?: e::class.java.simpleName,
            userMessage = diagnostics.userMessage,
            diagnosticDetails = "${diagnostics.logSummary}\n${diagnostics.troubleshootingHint}",
            isInvalidToken = diagnostics.isAppCheckError
        )
    }
}

fun classifyFirebaseAiError(
    error: Throwable,
    modelName: String,
    isDebugBuild: Boolean = BuildConfig.DEBUG
): AiErrorDiagnostics {
    if (error is AppCheckTokenException) {
        return error.diagnostics
    }

    val state = AppCheckRuntimeState.currentState
    val causeChain = generateSequence(error) { it.cause }.toList()
    val rawMessages = causeChain
        .mapNotNull { it.message?.trim()?.takeIf(String::isNotEmpty) }
        .distinct()
    val combinedLower = rawMessages.joinToString(" | ").lowercase()
    val isAppCheckFailure = combinedLower.contains("app check") ||
        combinedLower.contains("appcheck") ||
        combinedLower.contains("token is invalid") ||
        combinedLower.contains("attestation") ||
        combinedLower.contains("firebaseappcheck") ||
        (combinedLower.contains("403") && combinedLower.contains("forbidden"))

    if (isAppCheckFailure) {
        val hint = buildAppCheckTroubleshootingHint(state, isDebugBuild)
        return AiErrorDiagnostics(
            userMessage = friendlyAppCheckErrorMessage(isDebugBuild),
            logSummary = "App Check token validation failed for model '$modelName' " +
                "(provider=${state.providerMode}, project=${state.projectId.ifBlank { "unknown" }}): " +
                "${rawMessages.firstOrNull() ?: error::class.java.simpleName}",
            troubleshootingHint = hint,
            isAppCheckError = true,
            isRetryable = true
        )
    }

    if (error is TimeoutCancellationException || causeChain.any { it is TimeoutCancellationException || it is SocketTimeoutException }) {
        return AiErrorDiagnostics(
            userMessage = "Gemini AI took longer than expected to respond with $modelName. Tap Retry to try again.",
            logSummary = "Gemini request timed out for model '$modelName' after ${FirebaseAiConfig.Timeouts.AI_REQUEST_TIMEOUT_MS}ms.",
            troubleshootingHint = "Verify internet stability or switch to Fast Lookup (${FirebaseAiConfig.Models.FAST_LOOKUP}).",
            isAppCheckError = false,
            isRetryable = true
        )
    }

    if (causeChain.any { it is UnknownHostException || it is ConnectException } ||
        combinedLower.contains("unable to resolve host") ||
        combinedLower.contains("network error") ||
        combinedLower.contains("offline")
    ) {
        return AiErrorDiagnostics(
            userMessage = "Unable to reach TVA Gemini AI. Check your internet connection and tap Retry.",
            logSummary = "Network failure while calling model '$modelName': ${rawMessages.firstOrNull().orEmpty()}",
            troubleshootingHint = "Device appears offline or blocked from reaching Firebase AI endpoints.",
            isAppCheckError = false,
            isRetryable = true
        )
    }

    if (combinedLower.contains("not found") ||
        combinedLower.contains("404") ||
        combinedLower.contains("unsupported model") ||
        (combinedLower.contains("model") && combinedLower.contains("invalid"))
    ) {
        return AiErrorDiagnostics(
            userMessage = "The selected Gemini model ($modelName) is unavailable right now. Please tap Retry or update your connection.",
            logSummary = "Invalid or unavailable Gemini model ID '$modelName': ${rawMessages.firstOrNull().orEmpty()}",
            troubleshootingHint = "Update model IDs in FirebaseAiConfig.Models; verify AI Logic API enablement in Firebase Console.",
            isAppCheckError = false,
            isRetryable = true
        )
    }

    if (combinedLower.contains("429") ||
        combinedLower.contains("quota") ||
        combinedLower.contains("resource_exhausted") ||
        combinedLower.contains("billing")
    ) {
        return AiErrorDiagnostics(
            userMessage = "Gemini quota or billing limit reached for $modelName. Please try again shortly.",
            logSummary = "Quota/billing rejection for model '$modelName': ${rawMessages.firstOrNull().orEmpty()}",
            troubleshootingHint = "Models like ${FirebaseAiConfig.Models.DEEP_REASONING} require Blaze billing; default ${FirebaseAiConfig.Models.GENERAL} works on Spark/Blaze.",
            isAppCheckError = false,
            isRetryable = true
        )
    }

    val safeMessage = rawMessages.firstOrNull()
        ?: "Unable to reach TVA Gemini AI ($modelName). Check connectivity and tap Retry."
    return AiErrorDiagnostics(
        userMessage = safeMessage,
        logSummary = "Firebase AI call failed for model '$modelName': $safeMessage",
        troubleshootingHint = "Inspect logcat stack trace and Firebase AI Logic / App Check status.",
        isAppCheckError = false,
        isRetryable = true
    )
}

private fun friendlyAppCheckErrorMessage(isDebugBuild: Boolean): String {
    return if (isDebugBuild) {
        "App verification failed in preview/dev mode (Firebase App Check token invalid). " +
            "Tap Retry, or register this build's debug token in Firebase App Check."
    } else {
        "App verification could not be completed (Firebase App Check). " +
            "Please check your connection and tap Retry."
    }
}

private fun buildAppCheckTroubleshootingHint(
    state: AppCheckConfigurationState,
    isDebugBuild: Boolean
): String {
    return if (isDebugBuild) {
        "App Check Debug Diagnostics [provider=${state.providerMode}, project=${state.projectId}, " +
            "explicitIntentOrResToken=${state.hasExplicitDebugToken}]: " +
            "1) Ensure Firebase AI Logic ('ai_logic') is provisioned on project '${state.projectId}'. " +
            "2) In local/preview builds without launch extra ${FirebaseAiConfig.AppCheck.DEBUG_TOKEN_EXTRA}, " +
            "copy the DebugAppCheckProvider UUID printed by logcat into Firebase Console -> App Check -> Apps -> Manage debug tokens, " +
            "or set R.string.${FirebaseAiConfig.AppCheck.OPTIONAL_DEBUG_TOKEN_RES}."
    } else {
        "App Check Release Diagnostics [provider=${state.providerMode}, project=${state.projectId}]: " +
            "Ensure R.string.${FirebaseAiConfig.AppCheck.RECAPTCHA_SITE_KEY_RES} is set to a valid Android reCAPTCHA Enterprise site key " +
            "and registered under Firebase Console -> App Check for this app's package & SHA-256."
    }
}
