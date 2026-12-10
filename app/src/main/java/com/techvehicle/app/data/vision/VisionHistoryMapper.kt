package com.techvehicle.app.data.vision

import com.techvehicle.app.data.local.VisionScanHistoryEntity
import com.techvehicle.app.data.model.AiVisionStructuredReport
import com.techvehicle.app.data.model.ScanVehicleType
import com.techvehicle.app.data.model.VisionConfidence
import com.techvehicle.app.data.model.VisionFaultDetail
import com.techvehicle.app.data.model.VisionFollowUpTurn
import com.techvehicle.app.data.model.VisionScanMode
import com.techvehicle.app.data.model.VisionSeverity

object VisionHistoryMapper {

    fun toEntity(
        scanId: String,
        userId: String,
        report: AiVisionStructuredReport,
        userNotes: String,
        localImagePath: String,
        thumbnailBase64: String,
        followUpTurns: List<VisionFollowUpTurn>
    ): VisionScanHistoryEntity {
        val safeTitle = report.identification.ifBlank { "Vehicle Scan" }.take(200)
        val payload = mapOf<String, Any>(
            "identification" to safeTitle,
            "imageObservations" to report.imageObservations.take(12),
            "mainFunction" to report.mainFunction.take(1000),
            "workingPrinciple" to report.workingPrinciple.take(1200),
            "location" to report.location.take(500),
            "possibleFaults" to report.possibleFaults.take(10).map { fault ->
                mapOf(
                    "title" to fault.title.take(160),
                    "cause" to fault.cause.take(400),
                    "symptoms" to fault.symptoms.take(400),
                    "severity" to fault.severity.id
                )
            },
            "symptoms" to report.symptoms.take(12),
            "inspectionSteps" to report.inspectionSteps.take(15),
            "repairRecommendations" to report.repairRecommendations.take(15),
            "requiredTools" to report.requiredTools.take(15),
            "safetyWarnings" to report.safetyWarnings.take(12),
            "relatedSystems" to report.relatedSystems.take(12),
            "relatedDtcCodes" to report.relatedDtcCodes.take(12),
            "additionalInformation" to report.additionalInformation.take(1000),
            "clarificationNeeded" to report.clarificationNeeded.take(500),
            "modelUsed" to report.modelUsed.take(64),
            "createdAtIso" to report.createdAtIso.take(40),
            "isAutomotiveRelated" to report.isAutomotiveRelated
        )

        val serializedTurns = followUpTurns
            .filter { !it.isError && it.text.isNotBlank() }
            .takeLast(40)
            .map { turn ->
                mapOf<String, Any>(
                    "id" to turn.id.take(40),
                    "isUser" to turn.isUser,
                    "text" to turn.text.take(2000),
                    "languageCode" to turn.languageCode.take(12),
                    "timestampMs" to turn.timestampMs
                )
            }

        return VisionScanHistoryEntity(
            id = scanId,
            userId = userId,
            title = safeTitle,
            technicalName = report.technicalName.take(200),
            commonName = report.commonName.take(200),
            category = report.category.ifBlank { "Automotive System" }.take(120),
            vehicleType = report.vehicleType.id,
            scanMode = report.scanMode.id,
            confidence = report.confidence.id,
            severity = report.severity.id,
            languageCode = report.languageCode.ifBlank { "en" }.take(12),
            immediateAction = report.immediateAction.take(1000),
            userNotes = userNotes.take(1000),
            localImagePath = localImagePath.take(500),
            thumbnailBase64 = thumbnailBase64,
            reportPayload = payload,
            followUpHistory = serializedTurns
        )
    }

    fun toReport(entity: VisionScanHistoryEntity): AiVisionStructuredReport {
        val payload = entity.reportPayload
        val faultMaps = (payload["possibleFaults"] as? List<*>)
            ?.mapNotNull { item ->
                val m = item as? Map<*, *> ?: return@mapNotNull null
                val title = (m["title"] as? String).orEmpty()
                if (title.isBlank()) return@mapNotNull null
                VisionFaultDetail(
                    title = title,
                    cause = (m["cause"] as? String).orEmpty(),
                    symptoms = (m["symptoms"] as? String).orEmpty(),
                    severity = VisionSeverity.fromRaw(m["severity"] as? String)
                )
            }
            .orEmpty()

        return AiVisionStructuredReport(
            identification = (payload["identification"] as? String)?.ifBlank { entity.title } ?: entity.title,
            technicalName = entity.technicalName,
            commonName = entity.commonName,
            category = entity.category,
            vehicleType = ScanVehicleType.fromId(entity.vehicleType),
            confidence = VisionConfidence.fromRaw(entity.confidence),
            isAutomotiveRelated = (payload["isAutomotiveRelated"] as? Boolean) ?: true,
            imageObservations = stringListFromPayload(payload, "imageObservations"),
            mainFunction = (payload["mainFunction"] as? String).orEmpty(),
            workingPrinciple = (payload["workingPrinciple"] as? String).orEmpty(),
            location = (payload["location"] as? String).orEmpty(),
            possibleFaults = faultMaps,
            symptoms = stringListFromPayload(payload, "symptoms"),
            inspectionSteps = stringListFromPayload(payload, "inspectionSteps"),
            repairRecommendations = stringListFromPayload(payload, "repairRecommendations"),
            requiredTools = stringListFromPayload(payload, "requiredTools"),
            safetyWarnings = stringListFromPayload(payload, "safetyWarnings"),
            severity = VisionSeverity.fromRaw(entity.severity),
            immediateAction = entity.immediateAction,
            relatedSystems = stringListFromPayload(payload, "relatedSystems"),
            relatedDtcCodes = stringListFromPayload(payload, "relatedDtcCodes"),
            additionalInformation = (payload["additionalInformation"] as? String).orEmpty(),
            clarificationNeeded = (payload["clarificationNeeded"] as? String).orEmpty(),
            scanMode = VisionScanMode.fromId(entity.scanMode),
            languageCode = entity.languageCode.ifBlank { "en" },
            isLiveAi = true,
            modelUsed = (payload["modelUsed"] as? String).orEmpty(),
            createdAtIso = (payload["createdAtIso"] as? String).orEmpty()
        )
    }

    fun toFollowUpTurns(entity: VisionScanHistoryEntity): List<VisionFollowUpTurn> {
        return entity.followUpHistory.mapNotNull { item ->
            val text = (item["text"] as? String).orEmpty()
            if (text.isBlank()) return@mapNotNull null
            VisionFollowUpTurn(
                id = (item["id"] as? String).orEmpty().ifBlank { "turn_${System.nanoTime()}" },
                isUser = (item["isUser"] as? Boolean) ?: false,
                text = text,
                languageCode = (item["languageCode"] as? String).orEmpty().ifBlank { entity.languageCode },
                timestampMs = (item["timestampMs"] as? Number)?.toLong() ?: System.currentTimeMillis(),
                isError = false
            )
        }
    }

    fun serializeFollowUpTurns(turns: List<VisionFollowUpTurn>): List<Map<String, Any>> {
        return turns
            .filter { !it.isError && it.text.isNotBlank() }
            .takeLast(40)
            .map { turn ->
                mapOf<String, Any>(
                    "id" to turn.id.take(40),
                    "isUser" to turn.isUser,
                    "text" to turn.text.take(2000),
                    "languageCode" to turn.languageCode.take(12),
                    "timestampMs" to turn.timestampMs
                )
            }
    }

    private fun stringListFromPayload(payload: Map<String, Any>, key: String): List<String> {
        val rawList = payload[key] as? List<*> ?: return emptyList()
        return rawList.mapNotNull { (it as? String)?.trim()?.takeIf { s -> s.isNotEmpty() } }
    }
}
