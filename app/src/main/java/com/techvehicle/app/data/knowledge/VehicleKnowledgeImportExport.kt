package com.techvehicle.app.data.knowledge

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader
import java.util.Locale
import java.util.UUID
import java.util.zip.ZipInputStream

/**
 * Parses CSV, Excel (.xlsx), PDF text streams, and Image attachments into a structured
 * AdminImportDraftBundle for review-before-save and duplicate validation.
 */
object VehicleKnowledgeImportExport {

    fun resolveDisplayName(context: Context, uri: Uri): String {
        return runCatching {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0 && cursor.moveToFirst()) cursor.getString(idx) else null
            }
        }.getOrNull()?.takeIf { it.isNotBlank() } ?: uri.lastPathSegment ?: "imported_file"
    }

    fun buildDraftFromCsvText(
        fileName: String,
        csvText: String,
        entityType: AdminImportEntityType,
        repository: VehicleKnowledgeRepository,
        defaultCategory: VehicleCategoryType = VehicleCategoryType.JCB,
        defaultBrandId: String = "jcb_india",
        defaultBrandName: String = "JCB India"
    ): AdminImportDraftBundle {
        val rows = parseCsvRows(csvText)
        val dataRows = if (rows.size > 1 && looksLikeHeader(rows.first())) rows.drop(1) else rows
        val items = dataRows.mapIndexedNotNull { idx, cols ->
            val cleaned = cols.map { it.trim() }
            if (cleaned.all { it.isBlank() }) return@mapIndexedNotNull null
            when (entityType) {
                AdminImportEntityType.DTC -> buildDtcDraft(idx, cleaned, repository, defaultCategory, defaultBrandId, defaultBrandName)
                AdminImportEntityType.SPARE_PART -> buildPartDraft(idx, cleaned, repository, defaultCategory, defaultBrandId, defaultBrandName)
                AdminImportEntityType.WARNING_SYMBOL -> buildSymbolDraft(idx, cleaned, repository, defaultCategory, defaultBrandId)
                AdminImportEntityType.TECHNICAL_DRAWING -> buildDrawingDraft(idx, cleaned, repository, defaultCategory, defaultBrandId, defaultBrandName)
                AdminImportEntityType.BRAND_MODEL -> buildModelDraft(idx, cleaned, repository, defaultCategory, defaultBrandId)
            }
        }
        return AdminImportDraftBundle(
            sourceFileName = fileName,
            entityType = entityType,
            items = items,
            rawExcerpt = csvText.take(600)
        )
    }

    fun buildDraftFromUri(
        context: Context,
        uri: Uri,
        entityType: AdminImportEntityType,
        repository: VehicleKnowledgeRepository,
        defaultCategory: VehicleCategoryType = VehicleCategoryType.JCB,
        defaultBrandId: String = "jcb_india",
        defaultBrandName: String = "JCB India"
    ): AdminImportDraftBundle {
        val name = resolveDisplayName(context, uri)
        val mime = context.contentResolver.getType(uri).orEmpty().lowercase(Locale.ROOT)
        val lowerName = name.lowercase(Locale.ROOT)

        return context.contentResolver.openInputStream(uri)?.use { stream ->
            when {
                lowerName.endsWith(".xlsx") || mime.contains("spreadsheetml") -> {
                    val csvText = extractXlsxAsCsv(stream)
                    buildDraftFromCsvText(name, csvText, entityType, repository, defaultCategory, defaultBrandId, defaultBrandName)
                }
                lowerName.endsWith(".pdf") || mime.contains("pdf") -> {
                    val extracted = extractReadablePdfLines(stream)
                    buildDraftFromUnstructuredText(name, extracted, entityType, repository, defaultCategory, defaultBrandId, defaultBrandName, uri.toString())
                }
                mime.startsWith("image/") || lowerName.endsWith(".png") || lowerName.endsWith(".jpg") || lowerName.endsWith(".jpeg") -> {
                    buildImageAttachmentDraft(name, uri.toString(), entityType, defaultCategory, defaultBrandId, defaultBrandName)
                }
                else -> {
                    val text = BufferedReader(InputStreamReader(stream)).readText()
                    buildDraftFromCsvText(name, text, entityType, repository, defaultCategory, defaultBrandId, defaultBrandName)
                }
            }
        } ?: AdminImportDraftBundle(name, entityType, emptyList(), "Unable to open selected file stream.")
    }

    fun buildDraftFromUnstructuredText(
        fileName: String,
        text: String,
        entityType: AdminImportEntityType,
        repository: VehicleKnowledgeRepository,
        defaultCategory: VehicleCategoryType,
        defaultBrandId: String,
        defaultBrandName: String,
        attachmentUri: String = ""
    ): AdminImportDraftBundle {
        val dtcRegex = Regex("\\b([PCBU][0-9A-F]{4}(?:-[0-9A-F]{2})?|SPN[- ]?\\d{2,6}|JCB[- ]?\\d{4})\\b", RegexOption.IGNORE_CASE)
        val lines = text.lines().map { it.trim() }.filter { it.length >= 6 }

        val items = when (entityType) {
            AdminImportEntityType.DTC -> {
                val found = mutableListOf<AdminImportDraftItem>()
                lines.forEachIndexed { idx, line ->
                    val m = dtcRegex.find(line)
                    if (m != null) {
                        val code = m.groupValues[1].uppercase(Locale.ROOT).replace(" ", "-")
                        val desc = line.replace(m.value, "").trim(' ', '-', ':', '|', ',', ';')
                            .ifBlank { "Extracted service manual fault entry for $code" }
                        found += buildDtcDraft(
                            idx,
                            listOf(code, desc, defaultCategory.id, defaultBrandName, "Workshop Manual Import"),
                            repository, defaultCategory, defaultBrandId, defaultBrandName
                        )
                    }
                }
                found.distinctBy { it.dtcDraft?.code }.take(40)
            }
            AdminImportEntityType.TECHNICAL_DRAWING -> {
                listOf(
                    AdminImportDraftItem(
                        tempId = "drw_pdf_${UUID.randomUUID().toString().take(8)}",
                        title = fileName.substringBeforeLast('.').replace('_', ' ').ifBlank { "Imported Technical Schematic" },
                        subtitle = "Attached PDF Schematic • ${defaultCategory.shortName} ($defaultBrandName)",
                        isDuplicate = false,
                        drawingDraft = TechnicalDrawingItem(
                            id = "usr_drw_${UUID.randomUUID().toString().take(8)}",
                            title = fileName.substringBeforeLast('.').replace('_', ' ').ifBlank { "Imported Technical Schematic" },
                            drawingType = TechnicalDrawingType.WIRING,
                            vehicleCategory = defaultCategory,
                            manufacturerId = defaultBrandId,
                            manufacturerName = defaultBrandName,
                            modelNames = listOf("Workshop Reference"),
                            systemName = "Imported Technical Document",
                            description = lines.take(4).joinToString(" ").ifBlank { "Uploaded PDF technical diagram & pinout sheet." },
                            keyPinoutsAndSpecs = lines.take(5).ifEmpty { listOf("Attached PDF Document: $fileName") },
                            componentCallouts = listOf("See attached technical PDF"),
                            safetyNotes = listOf("Verify OEM harness revision year before probing."),
                            schematicPresetKey = "WIRING_ECU",
                            customAttachmentUri = attachmentUri
                        )
                    )
                )
            }
            else -> buildDraftFromCsvText(fileName, text, entityType, repository, defaultCategory, defaultBrandId, defaultBrandName).items
        }
        return AdminImportDraftBundle(
            sourceFileName = fileName,
            entityType = entityType,
            items = items,
            rawExcerpt = text.take(600)
        )
    }

    private fun buildImageAttachmentDraft(
        fileName: String,
        uriString: String,
        entityType: AdminImportEntityType,
        defaultCategory: VehicleCategoryType,
        defaultBrandId: String,
        defaultBrandName: String
    ): AdminImportDraftBundle {
        val cleanTitle = fileName.substringBeforeLast('.').replace('_', ' ').ifBlank { "Uploaded Component Image" }
        val item = when (entityType) {
            AdminImportEntityType.SPARE_PART -> AdminImportDraftItem(
                tempId = "img_part_${UUID.randomUUID().toString().take(8)}",
                title = cleanTitle,
                subtitle = "Part Photo Attached • Review OEM number before saving",
                isDuplicate = false,
                partDraft = EnrichedSparePart(
                    id = "usr_part_${UUID.randomUUID().toString().take(8)}",
                    partName = cleanTitle,
                    oemNumber = "OEM-${UUID.randomUUID().toString().take(6).uppercase(Locale.ROOT)}",
                    partCategory = "Workshop Uploaded Component",
                    vehicleCategories = listOf(defaultCategory),
                    brandId = defaultBrandId,
                    brandName = defaultBrandName,
                    compatibleModels = listOf("Specify compatible model"),
                    compatibleVariants = emptyList(),
                    technicalDescription = "Uploaded part reference photo ($fileName).",
                    workingPrinciple = "Add working principle in Admin editor before or after saving.",
                    technicalSpecs = listOf("Source Image: $fileName"),
                    relatedDtcCodes = emptyList(),
                    failureSymptoms = emptyList(),
                    testingProcedure = listOf("Visual and bench continuity inspection"),
                    replacementProcedure = listOf("Follow OEM torque & calibration instructions"),
                    alternatePartNumbers = emptyList(),
                    customImageUri = uriString
                )
            )
            AdminImportEntityType.WARNING_SYMBOL -> AdminImportDraftItem(
                tempId = "img_sym_${UUID.randomUUID().toString().take(8)}",
                title = cleanTitle,
                subtitle = "Dashboard Symbol Image Attached • ${defaultCategory.shortName}",
                isDuplicate = false,
                symbolDraft = VehicleWarningSymbol(
                    id = "usr_sym_${UUID.randomUUID().toString().take(8)}",
                    symbolIconKey = "check_engine_mil",
                    title = cleanTitle,
                    categoryLabel = "Workshop Dashboard Indicator",
                    vehicleCategories = listOf(defaultCategory),
                    indicatorColorName = "YELLOW",
                    severity = "HIGH",
                    meaning = "Uploaded warning indicator photo ($fileName).",
                    possibleCauses = listOf("Inspect associated system sensor or module"),
                    troubleshootingSteps = listOf("Run full ECU diagnostic scan"),
                    solutionSummary = "Review fault codes and repair root cause.",
                    manufacturerIds = listOf(defaultBrandId),
                    customImageUri = uriString
                )
            )
            else -> AdminImportDraftItem(
                tempId = "img_drw_${UUID.randomUUID().toString().take(8)}",
                title = cleanTitle,
                subtitle = "Technical Diagram Image Attached • ${defaultCategory.shortName}",
                isDuplicate = false,
                drawingDraft = TechnicalDrawingItem(
                    id = "usr_drw_${UUID.randomUUID().toString().take(8)}",
                    title = cleanTitle,
                    drawingType = TechnicalDrawingType.SENSOR_LOCATION,
                    vehicleCategory = defaultCategory,
                    manufacturerId = defaultBrandId,
                    manufacturerName = defaultBrandName,
                    modelNames = listOf("Workshop Reference"),
                    systemName = "Uploaded Diagram",
                    description = "Uploaded wiring / schematic / exploded image ($fileName).",
                    keyPinoutsAndSpecs = listOf("Attached Image Asset: $fileName"),
                    componentCallouts = emptyList(),
                    safetyNotes = listOf("Confirm battery/HV isolation before repair."),
                    customAttachmentUri = uriString
                )
            )
        }
        return AdminImportDraftBundle(
            sourceFileName = fileName,
            entityType = entityType,
            items = listOf(item),
            rawExcerpt = "Image attached: $fileName"
        )
    }

    private fun buildDtcDraft(
        idx: Int,
        cols: List<String>,
        repo: VehicleKnowledgeRepository,
        defaultCategory: VehicleCategoryType,
        defaultBrandId: String,
        defaultBrandName: String
    ): AdminImportDraftItem {
        val code = cols.getOrElse(0) { "P000$idx" }.uppercase(Locale.ROOT)
        val title = cols.getOrElse(1) { "Imported DTC $code" }.ifBlank { "Imported DTC $code" }
        val cat = VehicleCategoryType.ordered.firstOrNull {
            it.id.equals(cols.getOrNull(2), true) || it.shortName.equals(cols.getOrNull(2), true)
        } ?: defaultCategory
        val brandName = cols.getOrNull(3)?.takeIf { it.isNotBlank() } ?: defaultBrandName
        val brandId = repo.snapshot.value.brands.firstOrNull {
            it.name.contains(brandName, true) || it.shortCode.equals(brandName, true)
        }?.id ?: defaultBrandId
        val system = cols.getOrNull(4)?.takeIf { it.isNotBlank() } ?: "Powertrain & Electronics"
        val models = cols.getOrNull(5)?.split(';', '|')?.map { it.trim() }?.filter { it.isNotBlank() }
            ?: listOf("All Compatible Models")

        val dup = repo.findDuplicateDtc(code, brandId)
        val entry = EnrichedDtcEntry(
            id = "usr_dtc_${code}_${brandId}_${idx}",
            code = code,
            title = title,
            description = cols.getOrNull(6)?.takeIf { it.isNotBlank() } ?: title,
            faultCategory = code.firstOrNull()?.uppercaseChar()?.toString() ?: "P",
            systemName = system,
            vehicleCategory = cat,
            manufacturerId = brandId,
            manufacturerName = brandName,
            compatibleModels = models,
            possibleCauses = listOf(cols.getOrNull(7)?.takeIf { it.isNotBlank() } ?: "Wiring harness fault or sensor out of range"),
            symptoms = listOf("Warning lamp active", "Performance derate"),
            diagnosticProcedure = listOf("Inspect connector pins, 5V reference, and live scan PIDs."),
            testingProcedure = listOf("Verify < 0.5 Ohm wire continuity and stable sensor voltage."),
            requiredTools = listOf("Diagnostic Scanner", "Digital Multimeter"),
            repairSolutions = listOf(cols.getOrNull(8)?.takeIf { it.isNotBlank() } ?: "Repair harness or replace faulty component."),
            resetVerificationProcedure = listOf("Clear DTC memory and perform 2 road test drive cycles."),
            relatedPartsAndSensors = listOf(system)
        )
        return AdminImportDraftItem(
            tempId = "draft_dtc_${idx}_$code",
            title = "$code — $title",
            subtitle = "${cat.shortName} • $brandName • $system",
            isDuplicate = dup != null,
            duplicateReason = if (dup != null) "Duplicate DTC for ${dup.manufacturerName}" else "",
            dtcDraft = entry
        )
    }

    private fun buildPartDraft(
        idx: Int,
        cols: List<String>,
        repo: VehicleKnowledgeRepository,
        defaultCategory: VehicleCategoryType,
        defaultBrandId: String,
        defaultBrandName: String
    ): AdminImportDraftItem {
        val partName = cols.getOrElse(0) { "Spare Part #$idx" }
        val oem = cols.getOrElse(1) { "OEM-$idx" }.uppercase(Locale.ROOT)
        val brandName = cols.getOrNull(2)?.takeIf { it.isNotBlank() } ?: defaultBrandName
        val brandId = repo.snapshot.value.brands.firstOrNull {
            it.name.contains(brandName, true) || it.shortCode.equals(brandName, true)
        }?.id ?: defaultBrandId
        val cat = VehicleCategoryType.ordered.firstOrNull {
            it.id.equals(cols.getOrNull(3), true)
        } ?: defaultCategory
        val models = cols.getOrNull(4)?.split(';', '|')?.map { it.trim() }?.filter { it.isNotBlank() }
            ?: listOf("Workshop Standard")
        val price = cols.getOrNull(5)?.filter { it.isDigit() }?.toIntOrNull()
        val desc = cols.getOrNull(6)?.takeIf { it.isNotBlank() } ?: "$partName ($oem) for $brandName"

        val dup = repo.findDuplicatePart(oem, partName, brandId)
        val part = EnrichedSparePart(
            id = "usr_part_${oem}_${idx}",
            partName = partName,
            oemNumber = oem,
            partCategory = cols.getOrNull(7)?.takeIf { it.isNotBlank() } ?: "OEM Replacement",
            vehicleCategories = listOf(cat),
            brandId = brandId,
            brandName = brandName,
            compatibleModels = models,
            compatibleVariants = emptyList(),
            technicalDescription = desc,
            workingPrinciple = "OEM-grade replacement assembly imported via CSV/Excel.",
            technicalSpecs = listOf("OEM Ref: $oem"),
            relatedDtcCodes = emptyList(),
            failureSymptoms = listOf("Wear, leakage, or out-of-spec sensor output"),
            testingProcedure = listOf("Inspect seals, electrical resistance, and bench pressure"),
            replacementProcedure = listOf("Isolate battery/pressure, fit OEM part, torque to spec"),
            alternatePartNumbers = emptyList(),
            estimatedPriceInr = price
        )
        return AdminImportDraftItem(
            tempId = "draft_part_${idx}_$oem",
            title = "$partName ($oem)",
            subtitle = "${cat.shortName} • $brandName${price?.let { " • ₹$it" } ?: ""}",
            isDuplicate = dup != null,
            duplicateReason = if (dup != null) "Duplicate OEM number (${dup.oemNumber})" else "",
            partDraft = part
        )
    }

    private fun buildSymbolDraft(
        idx: Int,
        cols: List<String>,
        repo: VehicleKnowledgeRepository,
        defaultCategory: VehicleCategoryType,
        defaultBrandId: String
    ): AdminImportDraftItem {
        val title = cols.getOrElse(0) { "Warning Indicator #$idx" }
        val color = cols.getOrElse(1) { "YELLOW" }.uppercase(Locale.ROOT)
        val meaning = cols.getOrElse(2) { "Dashboard warning symbol imported from spreadsheet." }
        val dup = repo.snapshot.value.symbols.any { it.title.equals(title.trim(), true) }
        val symbol = VehicleWarningSymbol(
            id = "usr_sym_${idx}_${title.hashCode()}",
            symbolIconKey = "check_engine_mil",
            title = title,
            categoryLabel = cols.getOrElse(3) { "Dashboard Warning" },
            vehicleCategories = listOf(defaultCategory),
            indicatorColorName = color,
            severity = if (color == "RED") "CRITICAL" else "HIGH",
            meaning = meaning,
            possibleCauses = listOf(cols.getOrElse(4) { "Inspect related wiring & sensors" }),
            troubleshootingSteps = listOf("Connect diagnostic scan tool to verify active DTCs"),
            solutionSummary = cols.getOrElse(5) { "Inspect and clear fault after repair." },
            manufacturerIds = listOf(defaultBrandId)
        )
        return AdminImportDraftItem(
            tempId = "draft_sym_$idx",
            title = title,
            subtitle = "$color • ${defaultCategory.shortName}",
            isDuplicate = dup,
            duplicateReason = if (dup) "Duplicate symbol title" else "",
            symbolDraft = symbol
        )
    }

    private fun buildDrawingDraft(
        idx: Int,
        cols: List<String>,
        repo: VehicleKnowledgeRepository,
        defaultCategory: VehicleCategoryType,
        defaultBrandId: String,
        defaultBrandName: String
    ): AdminImportDraftItem {
        val title = cols.getOrElse(0) { "Diagram #$idx" }
        val system = cols.getOrElse(1) { "Electrical / Hydraulic" }
        val desc = cols.getOrElse(2) { "Imported technical diagram specification." }
        val dup = repo.snapshot.value.drawings.any {
            it.title.equals(title.trim(), true) && it.vehicleCategory == defaultCategory
        }
        val drawing = TechnicalDrawingItem(
            id = "usr_drw_${idx}_${title.hashCode()}",
            title = title,
            drawingType = TechnicalDrawingType.WIRING,
            vehicleCategory = defaultCategory,
            manufacturerId = defaultBrandId,
            manufacturerName = defaultBrandName,
            modelNames = listOf(cols.getOrElse(3) { "All Models" }),
            systemName = system,
            description = desc,
            keyPinoutsAndSpecs = listOf(cols.getOrElse(4) { "Pin 1: +12V, Pin 2: GND" }),
            componentCallouts = emptyList(),
            safetyNotes = listOf("Isolate power before testing.")
        )
        return AdminImportDraftItem(
            tempId = "draft_drw_$idx",
            title = title,
            subtitle = "${defaultCategory.shortName} • $system",
            isDuplicate = dup,
            duplicateReason = if (dup) "Duplicate drawing title" else "",
            drawingDraft = drawing
        )
    }

    private fun buildModelDraft(
        idx: Int,
        cols: List<String>,
        repo: VehicleKnowledgeRepository,
        defaultCategory: VehicleCategoryType,
        defaultBrandId: String
    ): AdminImportDraftItem {
        val modelName = cols.getOrElse(0) { "Model #$idx" }
        val brandName = cols.getOrNull(1).orEmpty()
        val brandId = repo.snapshot.value.brands.firstOrNull {
            it.name.contains(brandName, true)
        }?.id ?: defaultBrandId
        val dup = repo.findDuplicateModel(brandId, modelName) != null
        val model = VehicleModelSpec(
            id = "usr_mod_${idx}_${modelName.hashCode()}",
            manufacturerId = brandId,
            category = defaultCategory,
            name = modelName,
            productionYears = cols.getOrElse(2) { "2020 – 2026" },
            segmentTag = cols.getOrElse(3) { "Workshop Model" }
        )
        return AdminImportDraftItem(
            tempId = "draft_mod_$idx",
            title = modelName,
            subtitle = "${defaultCategory.shortName} • ${model.productionYears}",
            isDuplicate = dup,
            duplicateReason = if (dup) "Duplicate model under brand" else "",
            modelDraft = model
        )
    }

    private fun looksLikeHeader(row: List<String>): Boolean {
        val joined = row.joinToString(" ").lowercase(Locale.ROOT)
        return joined.contains("code") || joined.contains("oem") || joined.contains("title") || joined.contains("part")
    }

    internal fun parseCsvRows(raw: String): List<List<String>> {
        val result = mutableListOf<List<String>>()
        raw.lines().forEach { line ->
            if (line.isBlank()) return@forEach
            val row = mutableListOf<String>()
            val current = StringBuilder()
            var inQuotes = false
            for (ch in line) {
                when {
                    ch == '"' -> inQuotes = !inQuotes
                    ch == ',' && !inQuotes -> {
                        row += current.toString()
                        current.clear()
                    }
                    else -> current.append(ch)
                }
            }
            row += current.toString()
            result += row
        }
        return result
    }

    private fun extractXlsxAsCsv(stream: InputStream): String {
        val sharedStrings = mutableListOf<String>()
        var sheetXml = ""
        ZipInputStream(stream).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                if (entry.name == "xl/sharedStrings.xml") {
                    sharedStrings += parseSharedStrings(zis.readBytes().decodeToString())
                } else if (entry.name == "xl/worksheets/sheet1.xml") {
                    sheetXml = zis.readBytes().decodeToString()
                }
                entry = zis.nextEntry
            }
        }
        if (sheetXml.isBlank()) return ""
        val rows = mutableListOf<List<String>>()
        var currentRow = mutableListOf<String>()
        var currentType = ""
        var currentVal = StringBuilder()
        var inVal = false

        val parser = XmlPullParserFactory.newInstance().newPullParser()
        parser.setInput(sheetXml.reader())
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.START_TAG -> when (parser.name) {
                    "row" -> currentRow = mutableListOf()
                    "c" -> currentType = parser.getAttributeValue(null, "t").orEmpty()
                    "v", "t" -> {
                        inVal = true
                        currentVal = StringBuilder()
                    }
                }
                XmlPullParser.TEXT -> if (inVal) currentVal.append(parser.text)
                XmlPullParser.END_TAG -> when (parser.name) {
                    "v", "t" -> if (inVal) {
                        val raw = currentVal.toString()
                        val resolved = if (currentType == "s") {
                            raw.toIntOrNull()?.let { sharedStrings.getOrNull(it) }.orEmpty()
                        } else raw
                        currentRow += resolved
                        inVal = false
                    }
                    "row" -> if (currentRow.isNotEmpty()) rows += currentRow
                }
            }
            event = parser.next()
        }
        return rows.joinToString("\n") { cols -> cols.joinToString(",") { "\"${it.replace("\"", "\"\"")}\"" } }
    }

    private fun parseSharedStrings(xml: String): List<String> {
        val list = mutableListOf<String>()
        val parser = XmlPullParserFactory.newInstance().newPullParser()
        parser.setInput(xml.reader())
        var inText = false
        val sb = StringBuilder()
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.START_TAG -> if (parser.name == "si") sb.clear() else if (parser.name == "t") inText = true
                XmlPullParser.TEXT -> if (inText) sb.append(parser.text)
                XmlPullParser.END_TAG -> if (parser.name == "t") inText = false else if (parser.name == "si") list += sb.toString()
            }
            event = parser.next()
        }
        return list
    }

    private fun extractReadablePdfLines(stream: InputStream): String {
        val bytes = stream.readBytes()
        val raw = bytes.toString(Charsets.ISO_8859_1)
        val asciiTokens = Regex("[A-Za-z0-9][A-Za-z0-9\\s.,:/()\\-]{5,120}")
            .findAll(raw)
            .map { it.value.trim() }
            .filterNot { it.startsWith("obj") || it.startsWith("endobj") || it.contains("FlateDecode") }
            .take(120)
            .toList()
        return asciiTokens.joinToString("\n")
    }
}
