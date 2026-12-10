package com.techvehicle.app.data.ev

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.InputStream

object WindsorEvRepository {

    private const val ASSET_FILE_NAME = "windsor_ev_extraction.json"

    private val mutex = Mutex()
    @Volatile
    private var cachedDataset: EvManualDataset? = null

    private val jsonParser = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    suspend fun loadDataset(context: Context): EvManualDataset {
        cachedDataset?.let { return it }
        return mutex.withLock {
            cachedDataset?.let { return@withLock it }
            withContext(Dispatchers.IO) {
                val parsed = context.applicationContext.assets.open(ASSET_FILE_NAME).use { stream ->
                    parseFromStream(stream)
                }
                cachedDataset = parsed
                parsed
            }
        }
    }

    fun parseFromStream(stream: InputStream): EvManualDataset {
        val raw = stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        return parseFromJsonString(raw)
    }

    fun parseFromJsonString(jsonText: String): EvManualDataset {
        val root = jsonParser.parseToJsonElement(jsonText).jsonObject

        val metaObj = root["metadata"]?.jsonObject
        val sourceFile = metaObj?.get("source_file")?.jsonPrimitive?.content ?: "Windsor.pdf"
        val embeddedCount = metaObj?.get("unique_embedded_images")?.jsonPrimitive?.intOrNull ?: 484

        val pages = parsePages(root["pages"]?.jsonArray ?: JsonArray(emptyList()))
        val connectors = parseConnectors(root["connector_blocks"]?.jsonArray ?: JsonArray(emptyList()))
        val fusesAndRelays = parseFuseRelayTables(pages)
        val sections = parseSectionIndex(pages)
        val grounds = parseGroundPoints(pages)
        val totalPins = connectors.sumOf { it.pins.size }

        return EvManualDataset(
            metadata = EvManualMetadata(
                sourceFile = sourceFile,
                pageCount = pages.size,
                embeddedImageCount = embeddedCount,
                connectorBlockCount = connectors.size,
                fuseRelayCount = fusesAndRelays.size,
                totalPinsCount = totalPins
            ),
            pages = pages,
            sections = sections,
            fusesAndRelays = fusesAndRelays,
            connectors = connectors,
            grounds = grounds,
            wireColors = defaultWireColors(),
            zoningRules = defaultZoningRules(),
            rpoVariants = defaultRpoVariants()
        )
    }

    fun traceSignal(dataset: EvManualDataset, rawQuery: String): EvSignalTraceResult {
        val q = rawQuery.trim()
        if (q.isEmpty()) {
            return EvSignalTraceResult(
                query = "",
                pinHits = emptyList(),
                matchingFuses = emptyList(),
                matchingGrounds = emptyList(),
                matchingSections = emptyList(),
                matchingPages = emptyList()
            )
        }

        val pinHits = mutableListOf<EvSignalTraceHit>()
        for (conn in dataset.connectors) {
            val connMatches = conn.componentCode.equals(q, ignoreCase = true) ||
                conn.componentName.contains(q, ignoreCase = true) ||
                conn.connectorPartNo.contains(q, ignoreCase = true)
            for (pin in conn.pins) {
                val pinMatches = pin.lineNo.equals(q, ignoreCase = true) ||
                    pin.signal.contains(q, ignoreCase = true) ||
                    (connMatches && !pin.isReserve)
                if (pinMatches) {
                    pinHits += EvSignalTraceHit(connector = conn, pin = pin)
                }
            }
        }

        val matchingFuses = dataset.fusesAndRelays.filter { f ->
            f.reference.contains(q, ignoreCase = true) ||
                f.description.contains(q, ignoreCase = true) ||
                f.ratedCurrent.equals(q, ignoreCase = true)
        }

        val matchingGrounds = dataset.grounds.filter { g ->
            g.code.contains(q, ignoreCase = true) ||
                g.name.contains(q, ignoreCase = true) ||
                g.position.contains(q, ignoreCase = true)
        }

        val matchingSections = dataset.sections.filter { s ->
            s.title.contains(q, ignoreCase = true) ||
                s.sectionCode.contains(q, ignoreCase = true) ||
                s.chapter.contains(q, ignoreCase = true)
        }

        val matchingPages = dataset.pages.filter { p ->
            p.text.contains(q, ignoreCase = true)
        }.take(25)

        return EvSignalTraceResult(
            query = q,
            pinHits = pinHits,
            matchingFuses = matchingFuses,
            matchingGrounds = matchingGrounds,
            matchingSections = matchingSections,
            matchingPages = matchingPages
        )
    }

    private fun parsePages(arr: JsonArray): List<EvManualPage> {
        return arr.mapNotNull { elem ->
            val obj = elem.jsonObject
            val pdfPage = obj["pdf_page"]?.jsonPrimitive?.intOrNull ?: return@mapNotNull null
            val rawHeading = obj["chapter_heading"]?.jsonPrimitive?.content.orEmpty().trim()
            val text = obj["text"]?.jsonPrimitive?.content.orEmpty()
            val (chapter, printedRef) = classifyPageChapter(pdfPage, rawHeading)
            EvManualPage(
                pdfPage = pdfPage,
                chapterTitle = chapter,
                printedRef = printedRef,
                text = text
            )
        }
    }

    private fun classifyPageChapter(pdfPage: Int, rawHeading: String): Pair<String, String> {
        val refMatch = Regex("""\b([1-7]-\d+)\b""").find(rawHeading)
        val printedRef = refMatch?.groupValues?.getOrNull(1).orEmpty()
        val chapter = when (pdfPage) {
            in 1..3 -> "Table of Contents"
            in 4..27 -> "Chapter I • Symbols, Colors, Zoning & RPO"
            in 28..33 -> "Chapter II • Fuse & Relay Centers"
            in 34..66 -> "Chapter III • Power & Ground Schematics"
            in 67..157 -> "Chapter IV • Vehicle Electrical Schematics"
            in 158..171 -> "Chapter V • Main Electrical Components"
            in 172..198 -> "Chapter VI • Harness Routing Diagrams"
            else -> "Chapter VII • Connector End Views & Pinouts"
        }
        return chapter to printedRef
    }

    private fun parseConnectors(arr: JsonArray): List<EvConnectorBlock> {
        val rawEntries = arr.mapIndexedNotNull { idx, elem ->
            val obj = elem.jsonObject
            val compName = obj["component_name_as_printed"]?.jsonPrimitive?.content.orEmpty().trim()
            val partInfo = obj["connector_component_information"]?.jsonPrimitive?.content.orEmpty().trim()
            val pdfPage = obj["pdf_page"]?.jsonPrimitive?.intOrNull ?: return@mapIndexedNotNull null
            val sourceText = obj["source_text"]?.jsonPrimitive?.content.orEmpty()
            Triple(idx, Triple(compName, partInfo, pdfPage), sourceText)
        }

        return rawEntries.mapIndexed { idx, (_, meta, sourceText) ->
            val (compName, partInfo, pdfPage) = meta
            val nextName = rawEntries.getOrNull(idx + 1)?.second?.first.orEmpty()
            val code = extractComponentCode(compName)
            val pins = parsePinsFromSourceText(sourceText, nextName)
            val zone = classifyConnectorZone(code, compName)
            EvConnectorBlock(
                id = "conn_${idx}_${pdfPage}_${code.ifBlank { "x" }}",
                componentCode = code,
                componentName = compName,
                connectorPartNo = partInfo,
                zone = zone,
                pdfPage = pdfPage,
                pins = pins,
                rawSourceText = sourceText
            )
        }
    }

    private fun extractComponentCode(name: String): String {
        val match = Regex("""^([A-Z]\d+[A-Z0-9]*)\b""").find(name.trim())
        return match?.groupValues?.getOrNull(1) ?: name.substringBefore(' ').take(10)
    }

    private fun classifyConnectorZone(code: String, name: String): EvConnectorZone {
        val upperName = name.uppercase()
        val upperCode = code.uppercase()
        return when {
            upperCode.startsWith("X") || upperName.contains("HARNESS TO") -> EvConnectorZone.INLINE_HARNESS
            upperCode.startsWith("A4") ||
                upperName.contains("BATTERY PACK") ||
                upperName.contains("CHARGING") ||
                upperName.contains("INVERTER") ||
                upperName.contains("VCU") ||
                upperName.contains("BMS") ||
                upperCode.startsWith("K114") ||
                upperCode.startsWith("K107") ||
                upperCode.startsWith("T18W") -> EvConnectorZone.BATTERY_HV
            upperCode.startsWith("K") || upperCode.startsWith("A") || upperCode.startsWith("T") ->
                EvConnectorZone.ECU_MODULES
            upperCode.startsWith("B") || upperCode.startsWith("S") ->
                EvConnectorZone.SENSORS_SWITCHES
            upperCode.startsWith("M") || upperCode.startsWith("Y") || upperCode.startsWith("P") ->
                EvConnectorZone.MOTORS_ACTUATORS
            else -> EvConnectorZone.LIGHTING_BODY
        }
    }

    private fun parsePinsFromSourceText(sourceText: String, nextComponentName: String): List<EvConnectorPin> {
        val lines = sourceText.lines().map { it.trim() }.filter { it.isNotEmpty() }
        if (lines.isEmpty()) return emptyList()

        val headerIndex = lines.take(15).indexOfLast {
            it.contains("Function Signal", ignoreCase = true) || it == "Signal"
        }
        val body = if (headerIndex >= 0) lines.drop(headerIndex + 1) else lines

        val pinRegex = Regex("""^([A-Za-z]?\d+(?:[-–~][A-Za-z]?\d+)?)$""")
        val colorRegex = Regex("""^([A-Z]{2}(?:\s*/\s*[A-Z]{2})?|-)$""")
        val diamRegex = Regex("""^(\d+(?:\.\d+)?|-)$""")
        val nextHeaderPrefixRegex = Regex("""^[A-Z]\d+[A-Z0-9]*\s+[A-Z]""")

        val pins = mutableListOf<EvConnectorPin>()
        var i = 0
        while (i < body.size) {
            val tok = body[i]
            if (i + 3 < body.size &&
                pinRegex.matches(tok) &&
                colorRegex.matches(body[i + 1]) &&
                diamRegex.matches(body[i + 3])
            ) {
                val pinId = tok
                val wireColor = body[i + 1].replace(" ", "")
                val lineNo = body[i + 2]
                val diameter = body[i + 3]
                i += 4
                val signalParts = mutableListOf<String>()
                while (i < body.size) {
                    val nt = body[i]
                    val looksLikeNextPin = i + 3 < body.size &&
                        pinRegex.matches(nt) &&
                        colorRegex.matches(body[i + 1]) &&
                        diamRegex.matches(body[i + 3])
                    if (looksLikeNextPin) break

                    val isTrailingComponentHeading = nt.endsWith("(continued)", ignoreCase = true) ||
                        (nextComponentName.isNotBlank() && nt.equals(nextComponentName, ignoreCase = true)) ||
                        nextHeaderPrefixRegex.containsMatchIn(nt)
                    if (isTrailingComponentHeading) {
                        i = body.size
                        break
                    }
                    signalParts += nt
                    i++
                }
                pins += EvConnectorPin(
                    pin = pinId,
                    wireColor = wireColor,
                    lineNo = lineNo,
                    diameterMm2 = diameter,
                    signal = signalParts.joinToString(" ").ifBlank { "-" }
                )
            } else {
                i++
            }
        }
        return pins
    }

    private fun parseFuseRelayTables(pages: List<EvManualPage>): List<EvFuseRelayEntry> {
        val entries = mutableListOf<EvFuseRelayEntry>()
        val targetPages = pages.filter { it.pdfPage in 29..33 }
        val slotRegex = Regex("""^\d{1,2}$""")
        val refRegex = Regex("""^(F\d+(?:UA|D)|KR[A-Z0-9]+|WL\d+|-)$""")
        val currentRegex = Regex("""^(\d+A|-)$""", RegexOption.IGNORE_CASE)

        for (page in targetPages) {
            val box = if (page.pdfPage <= 30) {
                EvFuseBoxLocation.FRONT_COMPARTMENT
            } else {
                EvFuseBoxLocation.INSTRUMENT_PANEL
            }
            val lines = page.text.lines().map { it.trim() }.filter { it.isNotEmpty() }
            var i = 0
            while (i < lines.size) {
                val line = lines[i]
                if (slotRegex.matches(line) &&
                    i + 2 < lines.size &&
                    refRegex.matches(lines[i + 1]) &&
                    currentRegex.matches(lines[i + 2])
                ) {
                    val slotNo = line.toIntOrNull() ?: 0
                    val ref = lines[i + 1]
                    val current = lines[i + 2]
                    i += 3
                    val descParts = mutableListOf<String>()
                    while (i < lines.size) {
                        val next = lines[i]
                        val startsNewSlot = slotRegex.matches(next) &&
                            i + 2 < lines.size &&
                            refRegex.matches(lines[i + 1]) &&
                            currentRegex.matches(lines[i + 2])
                        if (startsNewSlot ||
                            next.startsWith("Power Distribution", ignoreCase = true) ||
                            next.startsWith("Instrument Panel", ignoreCase = true) ||
                            next.startsWith("Chapter II", ignoreCase = true) ||
                            next == "No."
                        ) {
                            break
                        }
                        descParts += next
                        i++
                    }
                    val desc = descParts.joinToString(" ").ifBlank { "Reserve" }
                    if (ref != "-" || !desc.equals("Reserve", ignoreCase = true)) {
                        entries += EvFuseRelayEntry(
                            id = "${box.name}_${slotNo}_${ref}_${page.pdfPage}",
                            fuseBox = box,
                            slotNo = slotNo,
                            reference = if (ref == "-") "Slot $slotNo" else ref,
                            ratedCurrent = current,
                            description = desc,
                            pdfPage = page.pdfPage
                        )
                    }
                } else {
                    i++
                }
            }
        }
        return entries.sortedWith(compareBy({ it.fuseBox.ordinal }, { it.slotNo }))
    }

    private fun parseSectionIndex(pages: List<EvManualPage>): List<EvManualSectionEntry> {
        val tocPageNums = setOf(1, 2, 3, 35, 67, 68, 69, 158, 172)
        val sections = mutableListOf<EvManualSectionEntry>()
        val seen = mutableSetOf<String>()

        val pageOffsetByChapter = mapOf(
            1 to 4,    // 1-1 is PDF page 5
            2 to 28,   // 2-1 is PDF page 29
            3 to 35,   // 3-1 is PDF page 36
            4 to 69,   // 4-1 is PDF page 70
            5 to 158,  // 5-1 is PDF page 159
            6 to 158,  // 6-14 is PDF page 173
            7 to 200   // 7-1 is PDF page 201
        )

        val lineRegex = Regex("""^(\d+(?:\.\d+){0,2})\s*(.+?)\s*\.{2,}\s*([1-7]-\d+)$""")
        val chapterRegex = Regex("""^(Chapter\s+[IVX]+\s+.+?)\s*\.{2,}\s*([1-7]-\d+)$""")

        for (p in pages.filter { it.pdfPage in tocPageNums }) {
            for (rawLine in p.text.lines()) {
                val clean = rawLine.trim()
                if (clean.isEmpty()) continue
                val m = lineRegex.find(clean)
                if (m != null) {
                    val code = m.groupValues[1]
                    val title = m.groupValues[2].trim()
                    val ref = m.groupValues[3]
                    val chNum = ref.substringBefore('-').toIntOrNull() ?: 1
                    val chPage = ref.substringAfter('-').toIntOrNull() ?: 1
                    val estPdfPage = ((pageOffsetByChapter[chNum] ?: 0) + chPage).coerceIn(1, pages.size)
                    val key = "${code}_$ref"
                    if (seen.add(key)) {
                        sections += EvManualSectionEntry(
                            id = "sec_$key",
                            chapter = "Chapter $chNum",
                            sectionCode = code,
                            title = title,
                            printedPageRef = ref,
                            pdfPage = estPdfPage
                        )
                    }
                    continue
                }
                val cm = chapterRegex.find(clean)
                if (cm != null) {
                    val title = cm.groupValues[1].trim()
                    val ref = cm.groupValues[2]
                    val chNum = ref.substringBefore('-').toIntOrNull() ?: 1
                    val chPage = ref.substringAfter('-').toIntOrNull() ?: 1
                    val estPdfPage = ((pageOffsetByChapter[chNum] ?: 0) + chPage).coerceIn(1, pages.size)
                    val key = "ch_${chNum}_$ref"
                    if (seen.add(key)) {
                        sections += EvManualSectionEntry(
                            id = "sec_$key",
                            chapter = "Chapter $chNum",
                            sectionCode = "Ch $chNum",
                            title = title,
                            printedPageRef = ref,
                            pdfPage = estPdfPage
                        )
                    }
                }
            }
        }
        return sections
    }

    private fun parseGroundPoints(pages: List<EvManualPage>): List<EvGroundPoint> {
        val points = mutableListOf<EvGroundPoint>()
        val seen = mutableSetOf<String>()
        val gCodeRegex = Regex("""^G\d{3}[A-Z]?$""")
        for (p in pages.filter { it.pdfPage in 12..14 }) {
            val lines = p.text.lines().map { it.trim() }.filter { it.isNotEmpty() }
            var i = 0
            while (i + 2 < lines.size) {
                if (gCodeRegex.matches(lines[i])) {
                    val code = lines[i]
                    val name = lines[i + 1]
                    val pos = lines[i + 2]
                    if (seen.add(code)) {
                        points += EvGroundPoint(code = code, name = name, position = pos, pdfPage = p.pdfPage)
                    }
                    i += 3
                } else {
                    i++
                }
            }
        }
        return points
    }

    private fun defaultWireColors(): List<EvWireColorDef> = listOf(
        EvWireColorDef("RD", "Red", 0xFFDC2626),
        EvWireColorDef("YE", "Yellow", 0xFFEAB308),
        EvWireColorDef("BU", "Blue", 0xFF2563EB),
        EvWireColorDef("GN", "Green", 0xFF16A34A),
        EvWireColorDef("OG", "Orange (HV / Signal)", 0xFFEA580C),
        EvWireColorDef("VT", "Violet", 0xFF7C3AED),
        EvWireColorDef("GY", "Gray", 0xFF64748B),
        EvWireColorDef("BN", "Brown", 0xFF78350F),
        EvWireColorDef("BK", "Black (Ground)", 0xFF111827),
        EvWireColorDef("WH", "White", 0xFFF8FAFC),
        EvWireColorDef("PK", "Pink", 0xFFEC4899),
        EvWireColorDef("WH/RD", "White / Red", 0xFFF8FAFC, 0xFFDC2626),
        EvWireColorDef("YE/BU", "Yellow / Blue (ECAN-H)", 0xFFEAB308, 0xFF2563EB),
        EvWireColorDef("WH/BU", "White / Blue (ECAN-L)", 0xFFF8FAFC, 0xFF2563EB),
        EvWireColorDef("GN/RD", "Green / Red", 0xFF16A34A, 0xFFDC2626),
        EvWireColorDef("RD/BU", "Red / Blue", 0xFFDC2626, 0xFF2563EB)
    )

    private fun defaultZoningRules(): List<EvZoningRule> = listOf(
        EvZoningRule("100 – 199", "Front & Motor Compartment", "Front harness, VCU, cooling fans, ESC/EBS, PTC, onboard charger & charging port (G101–G106, X101+)"),
        EvZoningRule("200 – 299", "Instrument Panel & Console", "IP harness, BCM/IBC, gateway K56, cluster, OBD X84, climate control, airbags (G201–G211, X201+)"),
        EvZoningRule("300 – 399", "Passenger Cabin & Floor", "Chassis harness, traction battery A4, seats, B-pillar & cabin sensors (G301–G304, X301+)"),
        EvZoningRule("400 – 499", "Rear Quarter & Tail", "Rear chassis, parking radar, rear lamps, C-pillar grounds (G401–G402, X401+)"),
        EvZoningRule("500 – 999", "Doors & Power Liftgate", "Front left (500), front right (600), rear left (700), rear right (800), liftgate (900)")
    )

    private fun defaultRpoVariants(): List<EvRpoVariant> = listOf(
        EvRpoVariant("LV0- / LV0 / LV1 / LV2", "38 kWh Pack", "100 kW / 360 km CLTC Trim Architecture", "Standard (S)", "-"),
        EvRpoVariant("LV1+ / LV3", "51 kWh Pack", "100 kW / 460 km Extended Range Architecture", "-", "Standard (S)"),
        EvRpoVariant("P8Y", "Drive Motor", "Integrated Drive Motor TZ180XS2A0 (100 kW)", "S", "S"),
        EvRpoVariant("C60 / C67", "HVAC", "Manual A/C (C60) vs Automatic Climate (C67)", "S", "S"),
        EvRpoVariant("5ZI / U99", "Cabin Tech", "Wireless Phone Charger (5ZI) & Amplifier Audio (U99)", "Trim Dep.", "S"),
        EvRpoVariant("UVH / ADAS", "Vision & Radar", "360° Panoramic View (UVH) & Front Camera/Radar", "Trim Dep.", "S")
    )

    fun resolveWireColors(code: String): Pair<Long, Long?> {
        val clean = code.trim().uppercase().replace(" ", "")
        if (clean.isBlank() || clean == "-") return 0xFF94A3B8 to null
        val colorMap = mapOf(
            "RD" to 0xFFDC2626,
            "YE" to 0xFFEAB308,
            "BU" to 0xFF2563EB,
            "GN" to 0xFF16A34A,
            "OG" to 0xFFEA580C,
            "VT" to 0xFF7C3AED,
            "GY" to 0xFF64748B,
            "BN" to 0xFF78350F,
            "BK" to 0xFF111827,
            "WH" to 0xFFF8FAFC,
            "PK" to 0xFFEC4899
        )
        val parts = clean.split('/')
        val primary = colorMap[parts.firstOrNull()] ?: 0xFF64748B
        val stripe = parts.getOrNull(1)?.let { colorMap[it] }
        return primary to stripe
    }
}
