package com.techvehicle.app.data.catalog

import android.content.Context
import android.util.Log
import com.techvehicle.app.data.model.DtcDecoderRecord
import kotlinx.serialization.json.Json
import java.io.File

object OfflineDtcDatasetLoader {
    private const val TAG = "OfflineDtcDatasetLoader"
    private const val ASSET_FILE = "genericDtcDataset.json"

    private val jsonCodec = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    @Volatile
    private var cachedRecords: List<DtcDecoderRecord>? = null

    fun loadRecords(context: Context? = null): List<DtcDecoderRecord> {
        cachedRecords?.let { return it }
        synchronized(this) {
            cachedRecords?.let { return it }
            val rawJson = readDatasetJson(context) ?: return emptyList()
            val parsed = runCatching {
                jsonCodec.decodeFromString<List<DtcDecoderRecord>>(rawJson)
            }.onFailure { err ->
                Log.w(TAG, "Failed to parse $ASSET_FILE: ${err.message}")
            }.getOrDefault(emptyList())
            if (parsed.isNotEmpty()) {
                cachedRecords = parsed
            }
            return parsed
        }
    }

    private fun readDatasetJson(context: Context?): String? {
        if (context != null) {
            runCatching {
                context.assets.open(ASSET_FILE).bufferedReader().use { it.readText() }
            }.getOrNull()?.let { return it }
        }
        // Fallback for JVM unit tests where Context may be null
        val candidatePaths = listOf(
            "app/src/main/assets/$ASSET_FILE",
            "src/main/assets/$ASSET_FILE"
        )
        for (path in candidatePaths) {
            val file = File(path)
            if (file.exists() && file.isFile) {
                return runCatching { file.readText() }.getOrNull()
            }
        }
        return javaClass.classLoader?.getResourceAsStream(ASSET_FILE)?.bufferedReader()?.use { it.readText() }
    }
}
