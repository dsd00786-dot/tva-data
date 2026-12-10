package com.techvehicle.app.data.ev

data class EvManualMetadata(
    val sourceFile: String,
    val pageCount: Int,
    val embeddedImageCount: Int,
    val connectorBlockCount: Int,
    val fuseRelayCount: Int,
    val totalPinsCount: Int
)

data class EvManualPage(
    val pdfPage: Int,
    val chapterTitle: String,
    val printedRef: String,
    val text: String
)

data class EvManualSectionEntry(
    val id: String,
    val chapter: String,
    val sectionCode: String,
    val title: String,
    val printedPageRef: String,
    val pdfPage: Int
)

enum class EvFuseBoxLocation(val label: String, val shortLabel: String) {
    FRONT_COMPARTMENT("Front Compartment Fuse Box (pp. 29–30)", "Front Box (UA)"),
    INSTRUMENT_PANEL("Instrument Panel Lower Fuse Box (pp. 31–33)", "IP Lower Box (D)")
}

data class EvFuseRelayEntry(
    val id: String,
    val fuseBox: EvFuseBoxLocation,
    val slotNo: Int,
    val reference: String,
    val ratedCurrent: String,
    val description: String,
    val pdfPage: Int,
    val isRelay: Boolean = reference.startsWith("KR", ignoreCase = true) ||
        reference.startsWith("WL", ignoreCase = true) ||
        description.contains("relay", ignoreCase = true)
)

enum class EvConnectorZone(val label: String) {
    ALL("All"),
    BATTERY_HV("HV & Battery"),
    ECU_MODULES("Control Units (K/T)"),
    INLINE_HARNESS("Inline Harness (X)"),
    SENSORS_SWITCHES("Sensors & Switches"),
    MOTORS_ACTUATORS("Motors & Valves"),
    LIGHTING_BODY("Lamps & Body")
}

data class EvConnectorPin(
    val pin: String,
    val wireColor: String,
    val lineNo: String,
    val diameterMm2: String,
    val signal: String
) {
    val isReserve: Boolean
        get() = signal.equals("Reserve", ignoreCase = true) ||
            (wireColor == "-" && lineNo == "-")
}

data class EvConnectorBlock(
    val id: String,
    val componentCode: String,
    val componentName: String,
    val connectorPartNo: String,
    val zone: EvConnectorZone,
    val pdfPage: Int,
    val pins: List<EvConnectorPin>,
    val rawSourceText: String
) {
    val activePinCount: Int get() = pins.count { !it.isReserve }
}

data class EvWireColorDef(
    val abbreviation: String,
    val colorName: String,
    val primaryHex: Long,
    val stripeHex: Long? = null
)

data class EvGroundPoint(
    val code: String,
    val name: String,
    val position: String,
    val pdfPage: Int
)

data class EvZoningRule(
    val numberRange: String,
    val zoneTitle: String,
    val coverage: String
)

data class EvRpoVariant(
    val rpoCode: String,
    val project: String,
    val description: String,
    val pack38kWh: String,
    val pack51kWh: String
)

data class EvSignalTraceHit(
    val connector: EvConnectorBlock,
    val pin: EvConnectorPin
)

data class EvSignalTraceResult(
    val query: String,
    val pinHits: List<EvSignalTraceHit>,
    val matchingFuses: List<EvFuseRelayEntry>,
    val matchingGrounds: List<EvGroundPoint>,
    val matchingSections: List<EvManualSectionEntry>,
    val matchingPages: List<EvManualPage>
)

data class EvManualDataset(
    val metadata: EvManualMetadata,
    val pages: List<EvManualPage>,
    val sections: List<EvManualSectionEntry>,
    val fusesAndRelays: List<EvFuseRelayEntry>,
    val connectors: List<EvConnectorBlock>,
    val grounds: List<EvGroundPoint>,
    val wireColors: List<EvWireColorDef>,
    val zoningRules: List<EvZoningRule>,
    val rpoVariants: List<EvRpoVariant>
)
