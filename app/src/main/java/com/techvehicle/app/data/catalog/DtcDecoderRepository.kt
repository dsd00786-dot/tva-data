package com.techvehicle.app.data.catalog

import android.content.Context
import android.util.Log
import com.techvehicle.app.data.model.DtcClassification
import com.techvehicle.app.data.model.DtcDecoderRecord
import com.techvehicle.app.data.model.DtcHindiTranslateRequest
import com.techvehicle.app.data.model.toDecoderRecord
import com.techvehicle.app.data.network.DtcApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

data class DtcDecoderQueryResult(
    val records: List<DtcDecoderRecord>,
    val totalCount: Int,
    val page: Int,
    val pageSize: Int,
    val validation: DtcValidationResult,
    val isLiveApiResult: Boolean,
    val isDynamicRetrieval: Boolean,
    val sourceLabel: String
)

class DtcDecoderRepository(
    context: Context? = null,
    private val apiService: DtcApiService = DtcApiService.create()
) {
    private val appContext = context?.applicationContext

    @Volatile
    private var cachedOfflinePool: List<DtcDecoderRecord>? = null

    fun allOfflineDecoderRecords(): List<DtcDecoderRecord> {
        cachedOfflinePool?.let { return it }
        synchronized(this) {
            cachedOfflinePool?.let { return it }
            val jsonRecords = OfflineDtcDatasetLoader.loadRecords(appContext)
            val jsonCodes = jsonRecords.map { it.code.uppercase(Locale.ROOT) }.toSet()

            val dtcDataEntries = OfflineDtcDataJsonLoader.loadEntries(appContext)
            val dtcDataByKey = dtcDataEntries.associateBy {
                it.dtc.trim().uppercase(Locale.ROOT) to it.ecu.trim().uppercase(Locale.ROOT)
            }
            val matchedDtcDataKeys = HashSet<Pair<String, String>>(dtcDataByKey.size)

            // Include factory base & Stage V catalog records, enriching with SPN/FMI/ECU from dtc_data.json
            val catalogRecords = DtcCatalogData.verifiedDtcRecords
                .filterNot { it.code.uppercase(Locale.ROOT) in jsonCodes && it.domain != "JCB" }
                .map { rec ->
                    val baseDec = rec.toDecoderRecord()
                    val key = baseDec.code.uppercase(Locale.ROOT) to baseDec.ecuName.trim().uppercase(Locale.ROOT)
                    val dataMatch = dtcDataByKey[key]
                    if (dataMatch != null) {
                        matchedDtcDataKeys += key
                        val cleanDesc = dataMatch.description.trim()
                        val cleanEcu = dataMatch.ecu.trim()
                        baseDec.copy(
                            spn = dataMatch.spn,
                            fmi = dataMatch.fmi,
                            ecuName = cleanEcu,
                            standardTitle = cleanDesc,
                            descriptionEn = cleanDesc
                        )
                    } else {
                        baseDec
                    }
                }

            // Append any entries present in dtc_data.json that were not already represented by (dtc, ecu)
            val extraDtcDataRecords = dtcDataEntries.mapIndexedNotNull { idx, entry ->
                val key = entry.dtc.trim().uppercase(Locale.ROOT) to entry.ecu.trim().uppercase(Locale.ROOT)
                if (key in matchedDtcDataKeys) {
                    null
                } else {
                    OfflineDtcDataJsonLoader.buildDecoderRecord(entry, idx)
                }
            }

            return (jsonRecords + catalogRecords + extraDtcDataRecords).also {
                cachedOfflinePool = it
            }
        }
    }

    private data class ParsedSpnFmiQuery(
        val spn: Int? = null,
        val fmi: Int? = null,
        val isBareNumber: Boolean = false
    )

    private fun parseSpnFmiQuery(trimmed: String): ParsedSpnFmiQuery? {
        Regex("^(?:SPN[:\\- ]*)?(\\d{1,7})[:\\- ]+FMI[:\\- ]*(\\d{1,2})$", RegexOption.IGNORE_CASE)
            .matchEntire(trimmed)
            ?.let { m ->
                val spn = m.groupValues[1].toIntOrNull()
                val fmi = m.groupValues[2].toIntOrNull()
                if (spn != null && fmi != null) return ParsedSpnFmiQuery(spn = spn, fmi = fmi)
            }
        Regex("^SPN[:\\- ]*(\\d{1,7})$", RegexOption.IGNORE_CASE)
            .matchEntire(trimmed)
            ?.let { m ->
                val spn = m.groupValues[1].toIntOrNull()
                if (spn != null) return ParsedSpnFmiQuery(spn = spn)
            }
        Regex("^FMI[:\\- ]*(\\d{1,2})$", RegexOption.IGNORE_CASE)
            .matchEntire(trimmed)
            ?.let { m ->
                val fmi = m.groupValues[1].toIntOrNull()
                if (fmi != null) return ParsedSpnFmiQuery(fmi = fmi)
            }
        if (trimmed.all { it.isDigit() } && trimmed.length in 1..7) {
            trimmed.toIntOrNull()?.let { num ->
                return ParsedSpnFmiQuery(spn = num, isBareNumber = true)
            }
        }
        return null
    }

    fun searchOffline(
        query: String,
        category: String = "ALL",
        classification: String = DtcClassification.ALL,
        manufacturer: String = "ALL",
        domain: String = "ALL",
        systemType: String = "ALL",
        ecu: String = "ALL",
        page: Int = 1,
        pageSize: Int = 200
    ): DtcDecoderQueryResult {
        val trimmed = query.trim().replace(Regex("\\s+"), " ")
        val validation = DtcValidator.validate(trimmed)
        val mergedPool = allOfflineDecoderRecords()

        val rawMatches: List<DtcDecoderRecord>
        var isDynamic = false
        var source = "Offline JSON + Verified Factory Catalog"

        if (trimmed.isEmpty()) {
            rawMatches = mergedPool
        } else {
            val normalizedCode = validation.normalizedCode.uppercase(Locale.ROOT)
            val upperTrimmed = trimmed.uppercase(Locale.ROOT)
            val spnFmiQuery = parseSpnFmiQuery(trimmed)

            val spnFmiMatches: List<DtcDecoderRecord> = when {
                spnFmiQuery?.spn != null && spnFmiQuery.fmi != null -> {
                    mergedPool.filter {
                        (it.spn == spnFmiQuery.spn && it.fmi == spnFmiQuery.fmi) ||
                            it.code.equals("SPN-${spnFmiQuery.spn}", ignoreCase = true)
                    }
                }
                spnFmiQuery?.spn != null -> {
                    val target = spnFmiQuery.spn
                    val exactSpn = mergedPool.filter {
                        it.spn == target || it.code.equals("SPN-$target", ignoreCase = true)
                    }
                    if (spnFmiQuery.isBareNumber && target <= 31) {
                        val fmiSecondary = mergedPool.filter { it.fmi == target && it.spn != target }
                        (exactSpn + fmiSecondary).distinctBy { it.id }
                    } else {
                        exactSpn
                    }
                }
                spnFmiQuery?.fmi != null -> {
                    mergedPool.filter { it.fmi == spnFmiQuery.fmi }
                }
                else -> emptyList()
            }

            if (spnFmiMatches.isNotEmpty()) {
                rawMatches = spnFmiMatches
                source = "Offline dtc_data.json (SPN / FMI Index)"
            } else {
                val exactCodeMatches = mergedPool.filter {
                    it.code.equals(upperTrimmed, ignoreCase = true) ||
                        it.code.equals(normalizedCode, ignoreCase = true)
                }
                val baseCodeMatches = if (exactCodeMatches.isEmpty()) {
                    mergedPool.filter {
                        it.baseCode.equals(upperTrimmed, ignoreCase = true) ||
                            it.baseCode.equals(normalizedCode, ignoreCase = true) ||
                            it.code.startsWith("$upperTrimmed-", ignoreCase = true)
                    }
                } else {
                    emptyList()
                }
                val combinedCodeMatches = exactCodeMatches.ifEmpty { baseCodeMatches }

                if (combinedCodeMatches.isNotEmpty()) {
                    rawMatches = combinedCodeMatches
                    source = "Offline JSON + Verified OEM Catalog"
                } else {
                    val partialMatches = mergedPool.filter { item ->
                        item.code.contains(trimmed, ignoreCase = true) ||
                            item.baseCode.contains(trimmed, ignoreCase = true) ||
                            (item.spn != null && (
                                item.spn.toString().contains(trimmed) ||
                                    "SPN ${item.spn}".contains(trimmed, ignoreCase = true) ||
                                    "SPN-${item.spn}".contains(trimmed, ignoreCase = true)
                                )) ||
                            (item.fmi != null && (
                                "FMI ${item.fmi}".contains(trimmed, ignoreCase = true) ||
                                    "FMI-${item.fmi}".contains(trimmed, ignoreCase = true)
                                )) ||
                            item.ecuName.contains(trimmed, ignoreCase = true) ||
                            item.domain.contains(trimmed, ignoreCase = true) ||
                            item.standardTitle.contains(trimmed, ignoreCase = true) ||
                            item.descriptionEn.contains(trimmed, ignoreCase = true) ||
                            item.descriptionHi.contains(trimmed, ignoreCase = true) ||
                            item.systemSubsystem.contains(trimmed, ignoreCase = true) ||
                            item.manufacturer.contains(trimmed, ignoreCase = true) ||
                            item.affectedComponents.any { it.contains(trimmed, ignoreCase = true) } ||
                            item.symptoms.any { it.contains(trimmed, ignoreCase = true) } ||
                            item.compatibleModels.any { it.contains(trimmed, ignoreCase = true) }
                    }
                    if (partialMatches.isNotEmpty()) {
                        rawMatches = partialMatches.sortedByDescending { item ->
                            when {
                                item.ecuName.equals(trimmed, ignoreCase = true) -> 3
                                item.ecuName.contains(trimmed, ignoreCase = true) -> 2
                                item.code.startsWith(trimmed, ignoreCase = true) -> 1
                                else -> 0
                            }
                        }
                        source = "Offline SPN / FMI / ECU & Keyword Index"
                    } else {
                        // Fall back to dynamic SAE / UDS / SPN decoding only if not found in offline bundle
                        val engineResult = DtcSearchEngine.search(
                            query = trimmed,
                            selectedDomain = "ALL",
                            selectedSystem = "ALL",
                            selectedEcu = "ALL"
                        )
                        if (engineResult.records.isNotEmpty()) {
                            rawMatches = engineResult.records.map { it.toDecoderRecord() }
                            isDynamic = engineResult.isDynamicRetrieval
                            source = engineResult.sourceLabel
                        } else {
                            rawMatches = emptyList()
                            source = "No Records Found"
                        }
                    }
                }
            }
        }

        val filtered = rawMatches.filter { item ->
            val catMatch = category == "ALL" || item.category.equals(category, ignoreCase = true)
            val classMatch = classification == DtcClassification.ALL ||
                item.classification.equals(classification, ignoreCase = true)
            val mfgMatch = manufacturer == "ALL" ||
                item.manufacturer.contains(manufacturer, ignoreCase = true) ||
                item.compatibleModels.any { it.contains(manufacturer, ignoreCase = true) }
            val domainMatch = domain == "ALL" || item.domain.equals(domain, ignoreCase = true)
            val sysMatch = systemType == "ALL" || item.systemType.equals(systemType, ignoreCase = true)
            val ecuMatch = ecu == "ALL" ||
                item.ecuName.contains(ecu, ignoreCase = true) ||
                item.manufacturer.contains(ecu, ignoreCase = true)
            catMatch && classMatch && mfgMatch && domainMatch && sysMatch && ecuMatch
        }

        val safePage = page.coerceAtLeast(1)
        val safePageSize = pageSize.coerceAtLeast(1)
        val paged = filtered.drop((safePage - 1) * safePageSize).take(safePageSize)

        return DtcDecoderQueryResult(
            records = paged,
            totalCount = filtered.size,
            page = safePage,
            pageSize = safePageSize,
            validation = validation,
            isLiveApiResult = false,
            isDynamicRetrieval = isDynamic,
            sourceLabel = source
        )
    }

    suspend fun searchWithLiveApiFallback(
        query: String,
        category: String = "ALL",
        classification: String = DtcClassification.ALL,
        manufacturer: String = "ALL",
        page: Int = 1,
        pageSize: Int = 20
    ): DtcDecoderQueryResult = withContext(Dispatchers.IO) {
        val offlineFallback = searchOffline(
            query = query,
            category = category,
            classification = classification,
            manufacturer = manufacturer,
            page = page,
            pageSize = pageSize
        )

        val remote = runCatching {
            apiService.searchDtc(
                query = query.trim(),
                category = category,
                classification = classification,
                manufacturer = manufacturer,
                page = page,
                pageSize = pageSize
            )
        }.onFailure { err ->
            Log.d(TAG, "REST /api/dtc/v2/search unavailable (${err.message}); using offline dataset.")
        }.getOrNull()

        if (remote != null && remote.resolvedRecords().isNotEmpty()) {
            offlineFallback.copy(
                records = remote.resolvedRecords(),
                totalCount = remote.resolvedTotal(),
                isLiveApiResult = true,
                sourceLabel = "Live REST API (/api/dtc/v2/search)"
            )
        } else {
            offlineFallback
        }
    }

    suspend fun getCodeDetailWithFallback(code: String): DtcDecoderRecord? = withContext(Dispatchers.IO) {
        val remote = runCatching {
            val element = apiService.getDtcByCodeRaw(code.trim())
            decodeCodeElement(element)
        }.getOrNull()
        remote ?: searchOffline(query = code).records.firstOrNull()
    }

    suspend fun fetchStatsWithFallback(): com.techvehicle.app.data.model.DtcApiStatsResponse =
        withContext(Dispatchers.IO) {
            val remote = runCatching { apiService.getDtcStats() }.getOrNull()
            if (remote != null && remote.resolvedTotalCodes() > 0) {
                remote
            } else {
                val offline = allOfflineDecoderRecords()
                com.techvehicle.app.data.model.DtcApiStatsResponse(
                    totalCodes = offline.size,
                    genericCount = offline.count { it.classification == DtcClassification.GENERIC_OBD2 },
                    oemCount = offline.count { it.classification == DtcClassification.MANUFACTURER_SPECIFIC },
                    jcbCount = offline.count { it.manufacturer.contains("JCB", ignoreCase = true) },
                    heavyEquipmentCount = offline.count { it.classification == DtcClassification.HEAVY_EQUIPMENT_SPN_FMI },
                    verifiedCount = offline.count { it.verificationStatus == "VERIFIED" || it.verificationStatus == "OEM_OFFICIAL" },
                    source = "OFFLINE_BUNDLE"
                )
            }
        }

    suspend fun fetchHindiTranslation(record: DtcDecoderRecord): String = withContext(Dispatchers.IO) {
        val remoteHi = runCatching {
            apiService.translateDtcToHindi(
                DtcHindiTranslateRequest(
                    code = record.code,
                    standardTitle = record.standardTitle,
                    descriptionEn = record.descriptionEn,
                    systemSubsystem = record.systemSubsystem
                )
            ).descriptionHi
        }.getOrNull()
        remoteHi?.takeIf { it.isNotBlank() } ?: record.descriptionHi
    }

    private fun decodeCodeElement(element: kotlinx.serialization.json.JsonElement): DtcDecoderRecord? {
        val obj = element as? kotlinx.serialization.json.JsonObject ?: return null
        val json = DtcApiService.networkJson
        if (obj.containsKey("code") && obj.containsKey("standardTitle")) {
            return runCatching { json.decodeFromJsonElement(DtcDecoderRecord.serializer(), obj) }.getOrNull()
        }
        val wrapped = runCatching {
            json.decodeFromJsonElement(com.techvehicle.app.data.model.DtcApiCodeResponse.serializer(), obj)
        }.getOrNull()
        return wrapped?.record ?: wrapped?.data
    }

    companion object {
        private const val TAG = "DtcDecoderRepository"
    }
}
