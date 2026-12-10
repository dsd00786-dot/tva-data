package com.techvehicle.app.data.catalog

import android.content.Context
import android.util.Log
import com.techvehicle.app.data.model.DtcDecoderRecord
import com.techvehicle.app.data.model.toDecoderRecord
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.util.Locale

@Serializable
data class DtcJsonEntry(
    val spn: Int,
    val fmi: Int,
    val dtc: String,
    val ecu: String,
    val description: String
)

/**
 * Loads the bundled offline `dtc_data.json` fault code dataset (SPN, FMI, DTC, ECU, Description)
 * and builds indexed lookups + rich bilingual `DtcDecoderRecord` entries for 100% offline search.
 */
object OfflineDtcDataJsonLoader {
    private const val TAG = "OfflineDtcDataJsonLoader"
    private const val ASSET_FILE = "dtc_data.json"

    private val jsonCodec = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    @Volatile
    private var cachedEntries: List<DtcJsonEntry>? = null

    @Volatile
    private var cachedDecoderRecords: List<DtcDecoderRecord>? = null

    @Volatile
    private var cachedPairLookup: Map<Pair<String, String>, DtcJsonEntry>? = null

    fun loadEntries(context: Context? = null): List<DtcJsonEntry> {
        cachedEntries?.let { return it }
        synchronized(this) {
            cachedEntries?.let { return it }
            val rawJson = readJsonAsset(context) ?: return emptyList()
            val parsed = runCatching {
                jsonCodec.decodeFromString<List<DtcJsonEntry>>(rawJson)
            }.onFailure { err ->
                Log.w(TAG, "Failed to parse $ASSET_FILE: ${err.message}")
            }.getOrDefault(emptyList())
            if (parsed.isNotEmpty()) {
                cachedEntries = parsed
                cachedPairLookup = parsed.associateBy {
                    it.dtc.trim().uppercase(Locale.ROOT) to it.ecu.trim().uppercase(Locale.ROOT)
                }
            }
            return parsed
        }
    }

    fun findMatchingEntry(dtcCode: String, ecuName: String, context: Context? = null): DtcJsonEntry? {
        if (cachedPairLookup == null) {
            loadEntries(context)
        }
        val key = dtcCode.trim().uppercase(Locale.ROOT) to ecuName.trim().uppercase(Locale.ROOT)
        return cachedPairLookup?.get(key)
    }

    fun loadDecoderRecords(context: Context? = null): List<DtcDecoderRecord> {
        cachedDecoderRecords?.let { return it }
        val entries = loadEntries(context)
        if (entries.isEmpty()) return emptyList()
        synchronized(this) {
            cachedDecoderRecords?.let { return it }
            val built = entries.mapIndexed { idx, entry -> buildDecoderRecord(entry, idx) }
            cachedDecoderRecords = built
            return built
        }
    }

    fun buildDecoderRecord(entry: DtcJsonEntry, index: Int): DtcDecoderRecord {
        val normalizedDtc = entry.dtc.trim().uppercase(Locale.ROOT)
        val cleanEcu = entry.ecu.trim()
        val cleanDesc = entry.description.trim()
        val id = "DTCD-${index + 1}-SPN${entry.spn}-FMI${entry.fmi}-$normalizedDtc"
        val base = JcbStage5DtcCatalog.buildDtcRecordForEntry(
            id = id,
            code = normalizedDtc,
            ecu = cleanEcu,
            description = cleanDesc,
            spn = entry.spn,
            fmi = entry.fmi
        ).toDecoderRecord()

        return base.copy(
            standardTitle = cleanDesc,
            descriptionEn = cleanDesc,
            spn = entry.spn,
            fmi = entry.fmi,
            ecuName = cleanEcu,
            verificationStatus = "OEM_OFFICIAL"
        )
    }

    private fun readJsonAsset(context: Context?): String? {
        if (context != null) {
            runCatching {
                context.assets.open(ASSET_FILE).bufferedReader().use { it.readText() }
            }.getOrNull()?.let { return it }
        }
        val candidatePaths = listOf(
            "app/src/main/assets/$ASSET_FILE",
            "src/main/assets/$ASSET_FILE",
            "public/assets/aistudio/dtc_data_066fbbd2.json"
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
