package com.techvehicle.app.data.vision

import com.techvehicle.app.data.catalog.CarWarningLight
import com.techvehicle.app.data.catalog.DtcCatalogData
import com.techvehicle.app.data.catalog.MarketplaceAndLibraryData
import com.techvehicle.app.data.catalog.WarningLightsCatalog
import com.techvehicle.app.data.model.AiVisionStructuredReport
import com.techvehicle.app.data.model.DtcRecord
import com.techvehicle.app.data.model.RelatedCatalogBundle
import com.techvehicle.app.data.model.SparePartItem
import com.techvehicle.app.data.model.TechnicalManual
import com.techvehicle.app.data.model.VideoMasterclass
import com.techvehicle.app.data.model.VisionScanMode

object VisionCatalogMatcher {

    private val stopWords = setOf(
        "and", "the", "for", "with", "from", "into", "unit", "system", "assembly",
        "check", "warning", "lamp", "light", "indicator", "part", "vehicle", "car",
        "engine", "fault", "issue", "damage", "wear", "unidentified", "component"
    )

    fun match(
        report: AiVisionStructuredReport,
        dtcRecords: List<DtcRecord> = DtcCatalogData.verifiedDtcRecords,
        warningLights: List<CarWarningLight> = WarningLightsCatalog.allSymbols,
        manuals: List<TechnicalManual> = MarketplaceAndLibraryData.technicalManuals,
        videos: List<VideoMasterclass> = MarketplaceAndLibraryData.videoMasterclasses,
        spareParts: List<SparePartItem> = MarketplaceAndLibraryData.sparePartsCatalog
    ): RelatedCatalogBundle {
        if (!report.isAutomotiveRelated) {
            return RelatedCatalogBundle()
        }

        val normalizedCodes = report.relatedDtcCodes
            .map { it.trim().uppercase() }
            .filter { it.isNotBlank() }
            .toSet()

        val searchTokens = buildSearchTokens(report)

        val matchedDtcs = dtcRecords
            .mapNotNull { record ->
                val codeMatch = normalizedCodes.any { code ->
                    record.code.equals(code, ignoreCase = true) ||
                        record.code.startsWith("$code-", ignoreCase = true)
                }
                val tokenScore = scoreText(
                    "${record.code} ${record.faultDescription} ${record.affectedSystem} ${record.affectedComponent}",
                    searchTokens
                )
                when {
                    codeMatch -> record to 100
                    tokenScore >= 2 -> record to tokenScore
                    else -> null
                }
            }
            .sortedByDescending { it.second }
            .map { it.first }
            .distinctBy { it.code }
            .take(4)

        val matchedLights = if (report.scanMode == VisionScanMode.DASHBOARD_WARNING_SYMBOL ||
            report.category.contains("Dashboard", ignoreCase = true) ||
            report.category.contains("Warning", ignoreCase = true)
        ) {
            warningLights
                .mapNotNull { light ->
                    val score = scoreText(
                        "${light.officialName} ${light.englishName} ${light.shortTitle} ${light.category.displayName} ${light.keywords.joinToString(" ")}",
                        searchTokens
                    )
                    if (score >= 1) light to score else null
                }
                .sortedByDescending { it.second }
                .map { it.first }
                .distinctBy { it.id }
                .take(3)
        } else {
            emptyList()
        }

        val matchedManuals = manuals
            .mapNotNull { manual ->
                val score = scoreText(
                    "${manual.title} ${manual.category} ${manual.docType} ${manual.description} ${manual.modelCoverage}",
                    searchTokens
                )
                if (score >= 2) manual to score else null
            }
            .sortedByDescending { it.second }
            .map { it.first }
            .distinctBy { it.id }
            .take(3)

        val matchedVideos = videos
            .mapNotNull { video ->
                val ytMatch = matchedDtcs.any { it.youtubeId != null && it.youtubeId == video.youtubeId }
                val score = scoreText(
                    "${video.title} ${video.description} ${video.category} ${video.playlistTitle}",
                    searchTokens
                )
                when {
                    ytMatch -> video to 100
                    score >= 2 -> video to score
                    else -> null
                }
            }
            .sortedByDescending { it.second }
            .map { it.first }
            .distinctBy { it.videoId }
            .take(3)

        val matchedParts = spareParts
            .mapNotNull { part ->
                val score = scoreText(
                    "${part.name} ${part.partNumber} ${part.oemNumber} ${part.category} ${part.description} ${part.compatibleModels}",
                    searchTokens
                )
                if (score >= 2) part to score else null
            }
            .sortedByDescending { it.second }
            .map { it.first }
            .distinctBy { it.id }
            .take(3)

        return RelatedCatalogBundle(
            matchingDtcs = matchedDtcs,
            matchingWarningLights = matchedLights,
            matchingManuals = matchedManuals,
            matchingVideos = matchedVideos,
            matchingParts = matchedParts
        )
    }

    private fun buildSearchTokens(report: AiVisionStructuredReport): Set<String> {
        val rawText = buildString {
            append(report.identification).append(' ')
            append(report.technicalName).append(' ')
            append(report.commonName).append(' ')
            append(report.category).append(' ')
            append(report.vehicleType.machineDomain).append(' ')
            append(report.relatedSystems.joinToString(" ")).append(' ')
            append(report.relatedDtcCodes.joinToString(" "))
        }
        return rawText
            .lowercase()
            .split(Regex("[^a-z0-9/]+"))
            .map { it.trim() }
            .filter { it.length >= 3 && it !in stopWords }
            .toSet()
    }

    private fun scoreText(haystack: String, tokens: Set<String>): Int {
        if (tokens.isEmpty() || haystack.isBlank()) return 0
        val lower = haystack.lowercase()
        var score = 0
        tokens.forEach { token ->
            if (lower.contains(token)) score++
        }
        return score
    }
}
