package com.techvehicle.app.data.catalog

import com.techvehicle.app.data.model.DiagnosticCheckStep
import com.techvehicle.app.data.model.DtcRecord
import java.io.BufferedReader
import java.io.InputStreamReader
import java.nio.charset.StandardCharsets
import java.util.Locale

data class JcbStage5RawEntry(
    val index: Int,
    val code: String,
    val ecuSourceAddress: String,
    val description: String
)

/**
 * Loads the complete JCB Stage V (P762 & P763, Vers 5 - 29/04/2021) DTC catalog
 * bundled in jcb_stage5_dtc_catalog.tsv and enriches every entry with subsystem,
 * natural workshop Hindi summary, checks, corrective actions, and safety precautions.
 */
object JcbStage5DtcCatalog {

    const val RESOURCE_NAME = "jcb_stage5_dtc_catalog.tsv"
    const val CATALOG_TITLE = "JCB Stage V - DTC Listing (P762 & P763)"
    const val CATALOG_VERSION = "Vers : 5 • 29/04/2021"

    val ecuSourceAddresses: List<String> = listOf(
        "Engine (0x00)",
        "MECU (0x27)",
        "DCU (0x3D)",
        "Display (0x28)",
        "Front Cluster (0x21)",
        "Transmission (0x03)",
        "Rotary Encoder (0x68)",
        "Immobiliser (0x1D)",
        "Livelink (0x4A)"
    )

    val rawEntries: List<JcbStage5RawEntry> by lazy { loadRawEntries() }

    val records: List<DtcRecord> by lazy {
        rawEntries.map { entry -> buildDtcRecord(entry) }
    }

    internal fun buildDtcRecordForEntry(
        id: String,
        code: String,
        ecu: String,
        description: String,
        spn: Int? = null,
        fmi: Int? = null
    ): DtcRecord = buildDtcRecord(
        entry = JcbStage5RawEntry(
            index = 0,
            code = code,
            ecuSourceAddress = ecu,
            description = description
        ),
        overrideId = id,
        spn = spn,
        fmi = fmi
    )

    private fun loadRawEntries(): List<JcbStage5RawEntry> {
        val stream = JcbStage5DtcCatalog::class.java.classLoader?.getResourceAsStream(RESOURCE_NAME)
            ?: Thread.currentThread().contextClassLoader?.getResourceAsStream(RESOURCE_NAME)
            ?: return emptyList()

        val result = ArrayList<JcbStage5RawEntry>(920)
        BufferedReader(InputStreamReader(stream, StandardCharsets.UTF_8)).use { reader ->
            var idx = 0
            reader.lineSequence().forEach { line ->
                val trimmed = line.trim()
                if (trimmed.isEmpty() || trimmed.startsWith("#")) return@forEach
                val parts = trimmed.split('\t')
                if (parts.size >= 3) {
                    val code = parts[0].trim().uppercase(Locale.ROOT)
                    val ecu = parts[1].trim()
                    val desc = parts.drop(2).joinToString(" ").trim()
                    if (code.isNotEmpty() && ecu.isNotEmpty() && desc.isNotEmpty()) {
                        result += JcbStage5RawEntry(
                            index = idx++,
                            code = code,
                            ecuSourceAddress = ecu,
                            description = desc
                        )
                    }
                }
            }
        }
        return result
    }

    private fun buildDtcRecord(
        entry: JcbStage5RawEntry,
        overrideId: String? = null,
        spn: Int? = null,
        fmi: Int? = null
    ): DtcRecord {
        val lower = entry.description.lowercase(Locale.ROOT)
        val ecu = entry.ecuSourceAddress
        val categoryChar = entry.code.take(1)

        val systemType = classifySystemType(entry.code, ecu, lower)
        val severity = classifySeverity(lower)
        val affectedSystem = resolveAffectedSystem(ecu, lower)
        val affectedComponent = resolveAffectedComponent(ecu, lower)
        val hindiSummary = buildNaturalHindiSummary(entry.code, ecu, entry.description, lower)
        val checks = buildDiagnosticChecks(entry.code, ecu, lower)
        val causes = buildPossibleCauses(ecu, lower)
        val symptoms = buildSymptoms(ecu, lower, severity)
        val actions = buildCorrectiveActions(ecu, lower)
        val safety = buildSafetyWarnings(ecu, lower)

        return DtcRecord(
            id = overrideId ?: "JCB-SV-${entry.index + 1}-${entry.code}",
            code = entry.code,
            domain = "JCB",
            systemType = systemType,
            categoryChar = categoryChar,
            manufacturer = "JCB Stage V (P762 & P763) • $ecu",
            compatibleModels = listOf(
                "JCB 3DX / 3CX Stage V (P762)",
                "JCB 4DX / 4CX Stage V (P763)"
            ),
            faultDescription = entry.description,
            hindiSummary = hindiSummary,
            severity = severity,
            affectedSystem = affectedSystem,
            affectedComponent = affectedComponent,
            symptoms = symptoms,
            possibleCauses = causes,
            diagnosticChecks = checks,
            correctiveActions = actions,
            safetyWarnings = safety,
            recommendedOemPart = resolveOemPart(ecu, lower, entry.code),
            youtubeId = null,
            videoTitle = null,
            spn = spn,
            fmi = fmi,
            ecuName = ecu
        )
    }

    private fun classifySystemType(code: String, ecu: String, lower: String): String {
        val isExplicitElectrical = code.startsWith("U") ||
            code.startsWith("B") ||
            "short" in lower || "open circuit" in lower || "open load" in lower ||
            "voltage" in lower || "current" in lower || "h-bridge" in lower ||
            "can " in lower || "can-" in lower || "eeprom" in lower || "watchdog" in lower ||
            "relay" in lower || "solenoid" in lower || "switch" in lower || "button" in lower ||
            "led" in lower || "sensor" in lower || "adc" in lower || "bus" in lower ||
            ecu in setOf(
                "Rotary Encoder (0x68)", "Immobiliser (0x1D)",
                "Livelink (0x4A)", "Display (0x28)", "Front Cluster (0x21)"
            )
        val isMechanicalPrimary = !isExplicitElectrical ||
            ("rail pressure" in lower && "sensor" !in lower) ||
            "underboost" in lower || "anti-stuck" in lower || "valve is stuck" in lower ||
            "plugged" in lower || "pre-plugged" in lower || "ash" in lower ||
            "regen" in lower || "egr low flow" in lower || "oil pressure" in lower && "switch" !in lower ||
            "air filter blocked" in lower || "inducement" in lower || "tampering" in lower ||
            "coolant over temperature" in lower || "oil temp" in lower

        return if (isMechanicalPrimary && ecu == "Engine (0x00)" && !isExplicitElectrical) {
            "MECHANICAL"
        } else if (isMechanicalPrimary && ("blocked" in lower || "plugged" in lower || "underboost" in lower || "stuck" in lower || "ash" in lower || "regen" in lower || "egr low flow" in lower)) {
            "MECHANICAL"
        } else {
            "ELECTRICAL"
        }
    }

    private fun classifySeverity(lower: String): String = when {
        "level 3" in lower || "level3" in lower || "lockout" in lower || "anti tamper" in lower ||
            "disabled the fuel injectors" in lower || "bus off" in lower || "red stop" in lower ||
            "overpressure" in lower || "over pressure" in lower || "critically low" in lower ||
            "no fuel" in lower || "plugged" in lower && "pre-plugged" !in lower ||
            "overloaded" in lower || "eeprom complete failure" in lower || "watchdog" in lower -> "CRITICAL"
        "short" in lower || "open circuit" in lower || "open load" in lower ||
            "stuck" in lower || "lost communication" in lower || "missing message" in lower ||
            "time out" in lower || "timeout" in lower || "level 2" in lower || "level 1" in lower ||
            "inducement" in lower || "nox" in lower || "injector" in lower || "rail" in lower ||
            "immobiliser" in lower || "limp home" in lower || "reduced torque" in lower -> "HIGH"
        "washer fluid" in lower || "warning requested" in lower || "backlight" in lower || "moderate" in lower -> "LOW"
        else -> "MEDIUM"
    }

    private fun resolveAffectedSystem(ecu: String, lower: String): String = when {
        "def" in lower || "diesel exhaust fluid" in lower || "scr" in lower || "dosing" in lower ||
            "nox" in lower || "supply module" in lower || ecu == "DCU (0x3D)" ->
            "Stage V SCR / DEF Aftertreatment ($ecu)"
        "dpf" in lower || "particulate filter" in lower || "doc " in lower || "differential pressure" in lower ||
            "delta pressure" in lower ->
            "Stage V DOC / DPF Exhaust Aftertreatment ($ecu)"
        "egr" in lower -> "High-Pressure EGR Emissions System ($ecu)"
        "imv" in lower || "hpv" in lower || "rail" in lower || "injector" in lower || "mdp" in lower ->
            "Common Rail Diesel Fuel Injection ($ecu)"
        "turbo" in lower -> "Turbocharger & Boost Control ($ecu)"
        "stabiliser" in lower || "stab lever" in lower || "loader energise" in lower || "excavator energise" in lower ->
            "Backhoe Hydraulics & Stabiliser Controls ($ecu)"
        "rotary" in lower || "button" in lower || ecu == "Rotary Encoder (0x68)" ->
            "Operator Rotary Control Panel ($ecu)"
        "immobiliser" in lower || "transponder" in lower || ecu == "Immobiliser (0x1D)" ->
            "JCB Key / Keypad Immobiliser Security ($ecu)"
        "livelink" in lower || ecu == "Livelink (0x4A)" ->
            "LiveLink Fleet Telematics & GPS/GSM ($ecu)"
        ecu == "Transmission (0x03)" || "gear" in lower || "solenoid" in lower || "torque convertor" in lower ->
            "Powershift Transmission & 2WD/4WD Drive ($ecu)"
        "can bus" in lower || "j1939" in lower || "bus idle" in lower ->
            "J1939 / High-Speed CAN Bus Network ($ecu)"
        ecu == "Front Cluster (0x21)" || ecu == "Display (0x28)" ->
            "Operator Instrument Cluster & Cab Display ($ecu)"
        else -> "JCB Stage V Electronic Control ($ecu)"
    }

    private fun resolveAffectedComponent(ecu: String, lower: String): String = when {
        "imv" in lower -> "Inlet Metering Valve (IMV) & High-Pressure Pump Harness"
        "hpv" in lower -> "High-Pressure Valve (HPV) & Fuel Rail Regulator Circuit"
        "injector" in lower -> "Common Rail Piezo/Solenoid Injector & C2I Trim Calibration"
        "rail pressure" in lower -> "Common Rail Pressure Sensor & Relief Valve (LHPLV)"
        "turbo" in lower -> "VGT / Waste-Gate Turbo Actuator & H-Bridge Driver"
        "egr" in lower -> "Electronic EGR Valve, H-Bridge Driver & Cooler Assembly"
        "dpf" in lower || "differential pressure" in lower -> "DPF Substrate, SENT Delta-P Sensor & Temp Probes"
        "nox" in lower -> "Upstream / Downstream NOx Sensor & Ceramic Heater"
        "dosing" in lower || "def" in lower || "tank head" in lower -> "DEF Supply Module, Dosing Valve & Tank Head Unit"
        "stabiliser" in lower || "stab lever" in lower -> "Stabiliser Joystick Track Sensor & Solenoid Coil"
        "rotary" in lower || "button" in lower -> "6-Button Rotary Encoder Jog-Dial Module (0x68)"
        "immobiliser" in lower || "transponder" in lower -> "Immobiliser Transponder Coil, Key Chip & Starter Relays"
        "livelink" in lower -> "LiveLink ECU, Internal Backup Battery & GPS/GSM Antennas"
        "can " in lower || "j1939" in lower -> "120-Ohm Terminated CAN Backbone & Deutsch Connectors"
        else -> "$ecu Control Module, Sensor Circuit & Machine Wiring Harness"
    }

    private fun buildNaturalHindiSummary(
        code: String,
        ecu: String,
        description: String,
        lower: String
    ): String = DtcHindiExplainer.explainDescriptionHi(
        code = code,
        descriptionEn = description,
        systemSubsystem = resolveAffectedSystem(ecu, lower),
        ecuName = ecu
    )

    private fun buildPossibleCauses(ecu: String, lower: String): List<String> = when {
        "short" in lower || "open circuit" in lower || "open load" in lower -> listOf(
            "Chafed, pinched, or oil-soaked harness near chassis bulkhead or $ecu connector",
            "Corroded Deutsch / AMP pins or backed-out terminal sockets causing high resistance",
            "Failed internal actuator coil, sensor element, or ECU driver stage"
        )
        "missing message" in lower || "time out" in lower || "can bus" in lower || "lost comm" in lower -> listOf(
            "Open or shorted CAN-High / CAN-Low twisted pair backbone wiring",
            "Missing ignition/switched power or blown fuse at target ECU ($ecu)",
            "Incorrect 120-Ohm bus termination resistance or corroded CAN splice block"
        )
        "def" in lower || "scr" in lower || "nox" in lower || ecu == "DCU (0x3D)" -> listOf(
            "Contaminated, diluted, or crystallized DEF (AdBlue) below 32.5% urea concentration",
            "Frozen or blocked DEF pressure/suction lines or failed heater relay circuit",
            "Damaged NOx sensor ceramic element or fouled dosing injector nozzle"
        )
        "dpf" in lower || "egr" in lower -> listOf(
            "Excessive soot/ash buildup from prolonged low-idle duty or aborted regens",
            "Plugged, cracked, or swapped Delta-P pressure silicone sense hoses",
            "Carbon-seized EGR valve pintle or failed H-bridge actuator position feedback"
        )
        "imv" in lower || "hpv" in lower || "rail" in lower || "injector" in lower -> listOf(
            "Clogged primary/secondary diesel fuel filters or water/air ingress in suction line",
            "Sticking IMV/HPV metering valve or high injector back-leakage",
            "Failing rail pressure sensor 5V reference or C2I injector calibration mismatch"
        )
        else -> listOf(
            "Sensor output signal outside calibrated threshold monitored by $ecu",
            "Loose connector latch, moisture ingress, or unstable 12V/24V battery supply",
            "Component wear or missing calibration/configuration profile in ECU memory"
        )
    }

    private fun buildSymptoms(ecu: String, lower: String, severity: String): List<String> = buildList {
        add("Active $ecu fault code logged on JCB Stage V operator cluster / ServiceMaster")
        when {
            "inducement" in lower || "limp" in lower || "reduced torque" in lower -> {
                add("Severe engine torque and RPM derate active (Stage V emission inducement)")
                add("Audible cab buzzer and warning lamp illuminated until fault is rectified")
            }
            "immobiliser" in lower || "lockout" in lower || "start inhibit" in lower -> {
                add("Starter motor crank inhibited or machine shuts down after security timeout")
            }
            "stabiliser" in lower -> {
                add("LH/RH stabiliser leg extend/retract disabled or erratic lever response")
            }
            severity == "CRITICAL" -> {
                add("Immediate warning buzzer / Red Stop Lamp with protective engine/hydraulic cut-off")
            }
            else -> {
                add("Reduced hydraulic responsiveness, amber warning icon, or delayed gear/feature response")
            }
        }
    }

    private fun buildDiagnosticChecks(code: String, ecu: String, lower: String): List<DiagnosticCheckStep> = listOf(
        DiagnosticCheckStep(
            step = 1,
            title = "JCB ServiceMaster Live Telemetry & Connector Inspection ($ecu)",
            procedure = "Connect JCB Electronic Service Tool / OBD adapter to diagnostic port. Read active vs stored count for $code and inspect $ecu plug pins for moisture, green corrosion, or backed-out terminals.",
            toolRequired = "JCB ServiceMaster / Stage V CAN Scanner",
            expectedReading = "Clean dry contacts; stable $ecu supply 12.0V-14.4V (or 24V system equivalent)"
        ),
        DiagnosticCheckStep(
            step = 2,
            title = if ("can " in lower || "missing message" in lower || "time out" in lower) {
                "CAN Bus 60-Ohm Termination & Backbone Check"
            } else {
                "Harness Continuity & Signal/Resistance Test"
            },
            procedure = if ("can " in lower || "missing message" in lower || "time out" in lower) {
                "Switch battery isolator OFF, wait 60s, and measure resistance between CAN-High and CAN-Low at the diagnostic connector."
            } else {
                "Disconnect component and $ecu harness plugs; verify wire continuity end-to-end and check isolation to chassis ground."
            },
            toolRequired = "Fluke Digital Multimeter",
            expectedReading = if ("can " in lower || "missing message" in lower || "time out" in lower) {
                "60 Ohms ± 3 Ohms across CAN-H and CAN-L; > 1 MOhm to ground"
            } else {
                "Wire continuity < 0.5 Ohms; zero short to ground or +Vbatt"
            }
        )
    )

    private fun buildCorrectiveActions(ecu: String, lower: String): List<String> = when {
        "def" in lower || "scr" in lower || ecu == "DCU (0x3D)" -> listOf(
            "Test DEF fluid refractive index (target 32.5% urea); drain and flush tank if contaminated.",
            "Repair any damaged DCU heater/pump wiring, clear crystallized urea on dosing tip, and run dosing test.",
            "Reset Stage V inducement timers via JCB ServiceMaster after repair verification."
        )
        "dpf" in lower -> listOf(
            "Inspect Delta-P pressure hoses for blockages, pinholes, or crossed connections.",
            "Verify DPF inlet/outlet temperature sensors read accurately at ambient before ignition.",
            "Perform Service DPF Regeneration outdoors via ServiceMaster once root fault is cleared."
        )
        else -> listOf(
            "Repair any chafed wires, clean Deutsch pins with contact cleaner, and secure harness clips.",
            "Verify 12V battery state-of-health and alternator charging stability under full hydraulic load.",
            "Replace confirmed faulty sensor/actuator with genuine JCB Stage V OEM component and clear fault memory on $ecu."
        )
    }

    private fun buildSafetyWarnings(ecu: String, lower: String): List<String> = when {
        "rail" in lower || "imv" in lower || "hpv" in lower || "injector" in lower -> listOf(
            "EXTREME HIGH-PRESSURE FUEL (>1800 Bar): Never loosen high-pressure rail lines while engine is running; wait 5 minutes after shut-off."
        )
        "dpf" in lower || "egr" in lower || "scr" in lower || "nox" in lower -> listOf(
            "BURN & EXHAUST HAZARD: Aftertreatment DOC/DPF/SCR housings exceed 500°C; wear heat-resistant gloves and work in ventilated space."
        )
        "stabiliser" in lower || ecu == "MECU (0x27)" -> listOf(
            "HYDRAULIC CRUSH HAZARD: Lower stabilisers, loader bucket, and excavator boom safely to ground before unplugging MECU or solenoid valves."
        )
        else -> listOf(
            "Turn ignition OFF and isolate master battery disconnect switch before unplugging $ecu or back-probing vehicle harnesses."
        )
    }

    private fun resolveOemPart(ecu: String, lower: String, code: String): String = when {
        "imv" in lower -> "JCB Stage V OEM Inlet Metering Valve (IMV)"
        "nox" in lower -> "JCB Stage V OEM NOx Sensor Assembly"
        "def" in lower || "dosing" in lower -> "JCB Stage V DEF Supply Module / Dosing Injector"
        "dpf" in lower -> "JCB Stage V DPF Differential Pressure SENT Sensor"
        "rotary" in lower -> "JCB Stage V Rotary Encoder Control Dial (0x68)"
        "livelink" in lower -> "JCB LiveLink Telematics ECU & GPS/GSM Kit (0x4A)"
        "immobiliser" in lower -> "JCB Key Transponder / Immobiliser Module (0x1D)"
        else -> "JCB Genuine Stage V Part • $ecu ($code)"
    }
}
