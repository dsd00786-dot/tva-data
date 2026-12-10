package com.techvehicle.app.data.vision

import android.content.Context
import android.util.Log
import com.google.firebase.Timestamp
import com.techvehicle.app.data.local.VisionScanHistoryEntity
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.Date

/**
 * Private on-device JSON store for guest/offline AI Diagnostic scan reports and history.
 * Ensures saved scan reports persist across app restarts even before signing in with Google.
 */
class VisionLocalHistoryStore(context: Context) {

    private val historyFile = File(
        File(context.applicationContext.filesDir, "vision_scans").apply { mkdirs() },
        "local_scan_history.json"
    )

    @Synchronized
    fun loadAll(): List<VisionScanHistoryEntity> {
        if (!historyFile.exists()) return emptyList()
        return runCatching {
            val raw = historyFile.readText()
            if (raw.isBlank()) return emptyList()
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    add(fromJson(obj))
                }
            }.sortedByDescending { it.updatedAt?.toDate()?.time ?: 0L }
        }.onFailure { err ->
            Log.w(TAG, "Unable to read local vision scan history", err)
        }.getOrDefault(emptyList())
    }

    @Synchronized
    fun saveAll(scans: List<VisionScanHistoryEntity>) {
        runCatching {
            val array = JSONArray()
            scans.take(MAX_CACHED_SCANS).forEach { entity ->
                array.put(toJson(entity))
            }
            historyFile.parentFile?.mkdirs()
            historyFile.writeText(array.toString())
        }.onFailure { err ->
            Log.w(TAG, "Unable to persist local vision scan history", err)
        }
    }

    private fun toJson(entity: VisionScanHistoryEntity): JSONObject {
        val reportObj = JSONObject()
        entity.reportPayload.forEach { (k, v) ->
            when (v) {
                is List<*> -> reportObj.put(k, JSONArray(v))
                else -> reportObj.put(k, v)
            }
        }

        val followUpArr = JSONArray()
        entity.followUpHistory.forEach { item ->
            val turnObj = JSONObject()
            item.forEach { (k, v) -> turnObj.put(k, v) }
            followUpArr.put(turnObj)
        }

        return JSONObject().apply {
            put("id", entity.id)
            put("userId", entity.userId)
            put("title", entity.title)
            put("technicalName", entity.technicalName)
            put("commonName", entity.commonName)
            put("category", entity.category)
            put("vehicleType", entity.vehicleType)
            put("scanMode", entity.scanMode)
            put("confidence", entity.confidence)
            put("severity", entity.severity)
            put("languageCode", entity.languageCode)
            put("immediateAction", entity.immediateAction)
            put("userNotes", entity.userNotes)
            put("localImagePath", entity.localImagePath)
            put("thumbnailBase64", entity.thumbnailBase64)
            put("reportPayload", reportObj)
            put("followUpHistory", followUpArr)
            put("updatedAtMillis", entity.updatedAt?.toDate()?.time ?: System.currentTimeMillis())
        }
    }

    private fun fromJson(obj: JSONObject): VisionScanHistoryEntity {
        val payloadObj = obj.optJSONObject("reportPayload") ?: JSONObject()
        val payloadMap = mutableMapOf<String, Any>()
        val keys = payloadObj.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val value = payloadObj.opt(key)
            if (value != null && value != JSONObject.NULL) {
                payloadMap[key] = when (value) {
                    is JSONArray -> {
                        val list = mutableListOf<Any>()
                        for (j in 0 until value.length()) {
                            val item = value.opt(j)
                            if (item != null && item != JSONObject.NULL) {
                                list.add(
                                    if (item is JSONObject) jsonObjectToMap(item) else item
                                )
                            }
                        }
                        list
                    }
                    is JSONObject -> jsonObjectToMap(value)
                    else -> value
                }
            }
        }

        val turnsArr = obj.optJSONArray("followUpHistory") ?: JSONArray()
        val turnsList = buildList {
            for (i in 0 until turnsArr.length()) {
                val item = turnsArr.optJSONObject(i) ?: continue
                add(jsonObjectToMap(item))
            }
        }

        val updatedMillis = obj.optLong("updatedAtMillis", System.currentTimeMillis())
        val ts = Timestamp(Date(updatedMillis))

        return VisionScanHistoryEntity(
            id = obj.optString("id"),
            userId = obj.optString("userId"),
            title = obj.optString("title"),
            technicalName = obj.optString("technicalName"),
            commonName = obj.optString("commonName"),
            category = obj.optString("category"),
            vehicleType = obj.optString("vehicleType"),
            scanMode = obj.optString("scanMode"),
            confidence = obj.optString("confidence"),
            severity = obj.optString("severity"),
            languageCode = obj.optString("languageCode", "en"),
            immediateAction = obj.optString("immediateAction"),
            userNotes = obj.optString("userNotes"),
            localImagePath = obj.optString("localImagePath"),
            thumbnailBase64 = obj.optString("thumbnailBase64"),
            reportPayload = payloadMap,
            followUpHistory = turnsList,
            createdAt = ts,
            updatedAt = ts
        )
    }

    private fun jsonObjectToMap(obj: JSONObject): Map<String, Any> {
        val map = mutableMapOf<String, Any>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            val v = obj.opt(k)
            if (v != null && v != JSONObject.NULL) {
                map[k] = v
            }
        }
        return map
    }

    companion object {
        private const val TAG = "VisionLocalHistoryStore"
        private const val MAX_CACHED_SCANS = 50
    }
}
