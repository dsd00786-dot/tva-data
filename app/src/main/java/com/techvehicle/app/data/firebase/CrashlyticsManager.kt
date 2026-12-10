package com.techvehicle.app.data.firebase

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.crashlytics.CustomKeysAndValues
import com.google.firebase.crashlytics.crashlytics
import com.techvehicle.app.BuildConfig

/**
 * Centralized, PII-safe Firebase Crashlytics stability & diagnostics monitor.
 * Captures uncaught crashes, network failures, Firebase Auth/OTP errors,
 * Firestore rejections, and App Check failures in real time.
 */
object CrashlyticsManager {
    private const val TAG = "TvaCrashlytics"

    @Volatile
    private var initialized: Boolean = false

    fun initialize(context: Context) {
        runCatching {
            if (FirebaseApp.getApps(context).isEmpty()) {
                FirebaseApp.initializeApp(context)
            }
            val crashlytics = Firebase.crashlytics
            crashlytics.isCrashlyticsCollectionEnabled = true

            val keys = CustomKeysAndValues.Builder()
                .putInt("app_version_code", BuildConfig.VERSION_CODE)
                .putString("app_version_name", BuildConfig.VERSION_NAME)
                .putString("application_id", BuildConfig.APPLICATION_ID)
                .putString("build_type", BuildConfig.BUILD_TYPE)
                .putString("app_check_mode", AppCheckRuntimeState.currentState.providerMode)
                .putBoolean("network_available", isNetworkAvailable(context))
                .build()
            crashlytics.setCustomKeys(keys)
            crashlytics.log(
                "Crashlytics initialized: pkg=${BuildConfig.APPLICATION_ID}, " +
                    "v=${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE}), " +
                    "appCheck=${AppCheckRuntimeState.currentState.providerMode}"
            )
            initialized = true
        }.onFailure { err ->
            // Safe fallback for Robolectric/unit test environments without Play Services
            Log.w(TAG, "Crashlytics initialization skipped/unavailable: ${err.message}")
        }
    }

    fun setPublicUserId(publicUserId: String?) {
        runCatching {
            val safeId = publicUserId?.trim().orEmpty()
            Firebase.crashlytics.setUserId(safeId)
            Firebase.crashlytics.setCustomKey("vd_user_id", safeId)
        }
    }

    fun logBreadcrumb(message: String) {
        if (message.isBlank()) return
        runCatching {
            Firebase.crashlytics.log(message.take(500))
        }
    }

    fun recordNonFatal(
        tag: String,
        throwable: Throwable,
        extras: Map<String, String> = emptyMap()
    ) {
        runCatching {
            val crashlytics = Firebase.crashlytics
            val builder = CustomKeysAndValues.Builder()
                .putString("error_tag", tag.take(80))
                .putString("error_type", throwable::class.java.simpleName)
            extras.entries.take(12).forEach { (k, v) ->
                builder.putString(k.take(40), v.take(120))
            }
            crashlytics.setCustomKeys(builder.build())
            crashlytics.log("[$tag] ${throwable::class.java.simpleName}: ${throwable.message.orEmpty().take(200)}")
            crashlytics.recordException(throwable)
        }
    }

    fun recordNetworkDiagnostic(feature: String, throwable: Throwable, detail: String = "") {
        recordNonFatal(
            tag = "NetworkDiagnostic",
            throwable = throwable,
            extras = mapOf(
                "feature" to feature,
                "detail" to detail
            )
        )
    }

    private fun isNetworkAvailable(context: Context): Boolean {
        return runCatching {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return@runCatching false
            val network = cm.activeNetwork ?: return@runCatching false
            val caps = cm.getNetworkCapabilities(network) ?: return@runCatching false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        }.getOrDefault(false)
    }
}
