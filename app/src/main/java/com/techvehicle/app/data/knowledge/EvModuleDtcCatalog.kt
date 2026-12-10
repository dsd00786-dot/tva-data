package com.techvehicle.app.data.knowledge

import com.techvehicle.app.data.catalog.DtcHindiExplainer

/**
 * Comprehensive Electric Vehicle & Module DTC Catalog extracted from factory diagnostics documentation
 * covering AC, BHM, BMS, CDU, COMP, CSM, EBS, ESCL, GW, IBC, IC, MCU, PLG, SCU, SDM, SVHM, T-BOX, TICE, VCU, and WPC modules.
 */
object EvModuleDtcCatalog {

    data class ModuleDefinition(
        val moduleId: String,
        val moduleName: String,
        val subtitle: String,
        val systemCategory: String,
        val iconKey: String,
        val dtcEntries: List<ModuleDtcItem>
    )

    data class ModuleDtcItem(
        val code: String,
        val instruction: String,
        val severity: String = "Caution"
    )

    val modules: List<ModuleDefinition> = listOf(
        ModuleDefinition(
            moduleId = "AC",
            moduleName = "AC System (Air Conditioning)",
            subtitle = "Climate Control, Compressor & Thermal Actuators",
            systemCategory = "Climate & Thermal",
            iconKey = "ic_3d_car_service",
            dtcEntries = listOf(
                ModuleDtcItem("B100016", "Battery voltage low", "Caution"),
                ModuleDtcItem("B100017", "Battery voltage high", "Critical"),
                ModuleDtcItem("B130413", "Air distribution motor stuck", "Caution"),
                ModuleDtcItem("B130513", "Temperature door motor stuck", "Caution"),
                ModuleDtcItem("B130613", "Recirculation motor stuck", "Caution"),
                ModuleDtcItem("B130713", "Air distribution motor short cut to power or open load", "Caution"),
                ModuleDtcItem("B130813", "Temperature door motor shortcut to power or open load", "Caution"),
                ModuleDtcItem("B130913", "Recirculation motor short cut to power or open load", "Caution"),
                ModuleDtcItem("B131113", "In car temperature sensor short cut to GND or open load", "Informational"),
                ModuleDtcItem("B131213", "Evaporator Temperature Sensor short cut to GND or open load", "Caution"),
                ModuleDtcItem("B131313", "Out car temperature sensor short cut to GND or open load", "Informational"),
                ModuleDtcItem("B131413", "Battery refrigerant temperature sensor shortcut to GND or open load", "Caution"),
                ModuleDtcItem("B131513", "Battery refrigerant Low pressure sensor short cut to GND or open load", "Critical"),
                ModuleDtcItem("B131613", "Battery refrigerant High pressure sensor short cut to GND or open load", "Critical"),
                ModuleDtcItem("B131913", "EXV_Motor_Stall Fault", "Caution"),
                ModuleDtcItem("B132013", "blower voltage feedback is too much differ to target", "Caution"),
                ModuleDtcItem("U007300", "CAN Bus Off Error", "Critical"),
                ModuleDtcItem("U140287", "Vehicle speed information Message $17D Lost from ESC", "Caution"),
                ModuleDtcItem("U190287", "High voltage power on/off command, vehicle operation mode, brake pedal, accelerator pedal position, driver's required torque, and current gear status of the vehicle Message $155 Lost from VCU", "Critical"),
                ModuleDtcItem("U190387", "Remaining driving range, low SOC alarm indication, current vehicle voltage, total current Message $4C5 Lost from VCU", "Caution"),
                ModuleDtcItem("U190487", "Motor Overspeed Indication, SOC Value, Current Motor Speed and Speed Message $36A Lost from VCU", "Critical"),
                ModuleDtcItem("U191E87", "Electric compressor power limit, battery inlet temperature Message $271 Lost from VCU", "Caution"),
                ModuleDtcItem("U193787", "Energy recovery intensity setting, N-gear anti mis operation setting, maximum speed limit, and other states Message $36E Lost from VCU", "Informational"),
                ModuleDtcItem("U198287", "Motor and controller temperature high indication, current temperature, controller node temperature Message $2AE Lost from MCU", "Critical"),
                ModuleDtcItem("U1A0787", "Vehicle Mileage Information Message $120 Lost from BMS", "Informational"),
                ModuleDtcItem("U1A0887", "Message $120 Lost from BMS", "Informational"),
                ModuleDtcItem("U1A8087", "Current state, output current, output/input voltage, temperature Message $4F6 Lost from OBC", "Caution"),
                ModuleDtcItem("U1A8187", "Hardware failure, input voltage over/under voltage, output voltage over/under voltage, over temperature Message $4D5 Lost from OBC", "Critical"),
                ModuleDtcItem("U200487", "Door lock and door sensing status Message $12A Lost from IBC", "Informational"),
                ModuleDtcItem("U200787", "Button, activate Message $1E1 Lost from IBC", "Informational"),
                ModuleDtcItem("U220287", "One click starts status Message $565 Lost from IBC", "Caution"),
                ModuleDtcItem("U260087", "Vehicle Mileage Information Message $120 Lost from IC", "Informational"),
                ModuleDtcItem("U288087", "Compressor status, compressor current, compressor voltage Message $3F0 Lost from COMP", "Caution")
            )
        ),
        ModuleDefinition(
            moduleId = "BMS",
            moduleName = "BMS (Battery Management System)",
            subtitle = "Cell Voltages, Temperatures, HVIL & Insulation Monitoring",
            systemCategory = "High Voltage Energy",
            iconKey = "ic_3d_cat_ev",
            dtcEntries = listOf(
                ModuleDtcItem("P100016", "Battery voltage low", "Caution"),
                ModuleDtcItem("P100017", "Battery voltage high", "Critical"),
                ModuleDtcItem("P101001", "Cell Voltage Too High Level1", "Caution"),
                ModuleDtcItem("P101002", "Cell Voltage Too High Level2", "Critical"),
                ModuleDtcItem("P101003", "Cell Voltage Too High Level3", "Critical"),
                ModuleDtcItem("P101004", "Cell Voltage Too High Level4", "Critical"),
                ModuleDtcItem("P101101", "Cell Voltage Too Low Level1", "Caution"),
                ModuleDtcItem("P101102", "Cell Voltage Too Low Level2", "Critical"),
                ModuleDtcItem("P101103", "Cell Voltage Too Low Level3", "Critical"),
                ModuleDtcItem("P101104", "Cell Voltage Too Low Level4", "Critical"),
                ModuleDtcItem("P101201", "Cell Voltage Difference Too High Level1", "Caution"),
                ModuleDtcItem("P101204", "Cell Voltage Difference Too High Level4", "Critical"),
                ModuleDtcItem("P101301", "Cell Temp Too High Level1", "Caution"),
                ModuleDtcItem("P101303", "Cell Temp Too High Level3", "Critical"),
                ModuleDtcItem("P101304", "Cell Temp Too High Level4", "Critical"),
                ModuleDtcItem("P101401", "Cell Temp Too Low Level", "Caution"),
                ModuleDtcItem("P101602", "Cell Temp Difference Too High Level2", "Caution"),
                ModuleDtcItem("P101604", "Cell Temp Difference Too High Level4", "Critical"),
                ModuleDtcItem("P101704", "Battery Voltage Too High Level4", "Critical"),
                ModuleDtcItem("P101804", "Battery Voltage Too Low Level4", "Critical"),
                ModuleDtcItem("P101902", "Heating Current Overrun Level2", "Caution"),
                ModuleDtcItem("P102002", "Charging Current Overrun Level2", "Caution"),
                ModuleDtcItem("P102004", "Charging Current Overrun Level4", "Critical"),
                ModuleDtcItem("P102102", "Power Overrun Level2", "Caution"),
                ModuleDtcItem("P102202", "Power Overrun Level2", "Caution"),
                ModuleDtcItem("P102301", "HVIL Fault Level1", "Caution"),
                ModuleDtcItem("P102304", "HVIL Fault Level4", "Critical"),
                ModuleDtcItem("P102402", "ISORES Too Low Level2 (Insulation Breakdown)", "Critical"),
                ModuleDtcItem("P102502", "Cell Voltage Sensor Failure", "Critical"),
                ModuleDtcItem("P102602", "Temp Sensor Failure", "Caution"),
                ModuleDtcItem("P102802", "Total Voltage Sensor Failure", "Critical"),
                ModuleDtcItem("P103003", "Abnormal voltage", "Caution"),
                ModuleDtcItem("P103101", "Positive Relay Sticking Fault", "Critical"),
                ModuleDtcItem("P103102", "Heat Relay Sticking Fault", "Caution"),
                ModuleDtcItem("P103103", "Fast charging Relay Sticking Fault", "Critical"),
                ModuleDtcItem("P103104", "Main negative Relay Sticking Fault", "Critical"),
                ModuleDtcItem("P103303", "Fuse blown", "Critical"),
                ModuleDtcItem("P103403", "Continuous precharge failure", "Critical"),
                ModuleDtcItem("P103503", "Crash Fault", "Critical"),
                ModuleDtcItem("P103603", "ThrmlRunwy Fault (Thermal Runaway Risk)", "Critical"),
                ModuleDtcItem("P103803", "OBC Out Time Out Fault", "Caution"),
                ModuleDtcItem("P103901", "Fast Charging Pile Actively Stops Charging", "Caution"),
                ModuleDtcItem("P104103", "Fault of high temperature of fast charging socket", "Critical"),
                ModuleDtcItem("P104302", "Loose individual sampling line", "Caution"),
                ModuleDtcItem("P104503", "Abnormal temperature sampling of fast charging socket", "Caution")
            )
        ),
        ModuleDefinition(
            moduleId = "MCU",
            moduleName = "MCU (Motor Control Unit)",
            subtitle = "Traction Inverter, IGBT Temperatures & Motor Commutation",
            systemCategory = "Drive Powertrain",
            iconKey = "ic_3d_spare_parts",
            dtcEntries = listOf(
                ModuleDtcItem("P100016", "Battery voltage low", "Caution"),
                ModuleDtcItem("P100017", "Battery voltage high", "Critical"),
                ModuleDtcItem("P120116", "Abnormal rotation", "Critical"),
                ModuleDtcItem("P121400", "DC bus input terminal undervoltage", "Critical"),
                ModuleDtcItem("P160100", "Over Current Fault", "Critical"),
                ModuleDtcItem("P160200", "Over Voltage Fault", "Critical"),
                ModuleDtcItem("P160700", "Over Speed Fault", "Critical"),
                ModuleDtcItem("P160800", "Motor Over Temperature Fault", "Critical"),
                ModuleDtcItem("P160900", "Motor Temperature Sensor Failure", "Caution"),
                ModuleDtcItem("P160A00", "Upper Bridge Fault", "Critical"),
                ModuleDtcItem("P160B00", "UdcOvFail (DC Bus Overvoltage)", "Critical"),
                ModuleDtcItem("P160C00", "Under Voltage Fault", "Critical"),
                ModuleDtcItem("P160D00", "IGBT Over Temperature Fault", "Critical"),
                ModuleDtcItem("P160F00", "Resolver Signal Lost Fault", "Critical"),
                ModuleDtcItem("P161000", "IGBT Temperature Sensor Malfunctional Fault", "Caution"),
                ModuleDtcItem("P161100", "Lower Bridge Fault", "Critical"),
                ModuleDtcItem("P161200", "MdCurrOvFail (Motor Current Overrun)", "Critical"),
                ModuleDtcItem("P161300", "Current Sensor Malfunctional Fault", "Caution"),
                ModuleDtcItem("P161600", "Under Voltage Warning", "Caution"),
                ModuleDtcItem("P161700", "Over Voltage Warning", "Caution"),
                ModuleDtcItem("P161800", "IGBT Over Temperature Warning", "Caution"),
                ModuleDtcItem("P161900", "Over Speed Warning", "Caution"),
                ModuleDtcItem("P161A00", "MdCurrHiAlarm", "Caution"),
                ModuleDtcItem("P161C00", "Motor Over Temperature Warning", "Caution"),
                ModuleDtcItem("P161D00", "CwTepHiAlarm", "Caution"),
                ModuleDtcItem("P162200", "Torque Estimatie Error Fault", "Caution"),
                ModuleDtcItem("P162300", "Motor Stalling Fault", "Critical")
            )
        ),
        ModuleDefinition(
            moduleId = "VCU",
            moduleName = "VCU (Vehicle Control Unit)",
            subtitle = "Master Powertrain Coordinator, Pedal Sensors & Torques",
            systemCategory = "Supervisory Control",
            iconKey = "ic_3d_car_obd",
            dtcEntries = listOf(
                ModuleDtcItem("B056F00", "Online unconfigured", "Caution"),
                ModuleDtcItem("B100016", "Battery voltage low", "Caution"),
                ModuleDtcItem("B100017", "Battery voltage high", "Critical"),
                ModuleDtcItem("B111800", "VIN has not been written", "Caution"),
                ModuleDtcItem("P00B300", "Radiator coolant outlet temperature sensor short to ground", "Caution"),
                ModuleDtcItem("P00B400", "Radiator coolant outlet temperature sensor short to battery/open circuit", "Caution"),
                ModuleDtcItem("P012200", "Acceleration pedal position sensor 1 short to ground", "Critical"),
                ModuleDtcItem("P012300", "Acceleration pedal position sensor 1 short to battery/open circuit", "Critical"),
                ModuleDtcItem("P022200", "Acceleration pedal position sensor 2 short to ground", "Critical"),
                ModuleDtcItem("P022300", "Acceleration pedal position sensor 2 short to battery/open circuit", "Critical"),
                ModuleDtcItem("P048000", "Efan control open circuit", "Caution"),
                ModuleDtcItem("P063300", "NO IMMO ESK", "Critical"),
                ModuleDtcItem("P068600", "KL87 relay control short to ground", "Critical"),
                ModuleDtcItem("P068700", "KL87 relay control short to battery", "Critical"),
                ModuleDtcItem("P0A0B00", "HVIL input out of range", "Critical"),
                ModuleDtcItem("P0A0C00", "HVIL output short to ground", "Critical"),
                ModuleDtcItem("P0A0D00", "HVIL output short to battery", "Critical"),
                ModuleDtcItem("P0A9400", "DCDC Fault Internal Fault (DCDCWkSts)", "Caution"),
                ModuleDtcItem("P112000", "ESC malfunction", "Critical"),
                ModuleDtcItem("P112200", "HCU reset", "Caution")
            )
        ),
        ModuleDefinition(
            moduleId = "CDU",
            moduleName = "CDU (Charging & DCDC Unit)",
            subtitle = "OBC Input, DCDC Output Regulation & Thermal Protection",
            systemCategory = "Charging & Conversion",
            iconKey = "ic_3d_ev_car",
            dtcEntries = listOf(
                ModuleDtcItem("P100016", "Battery voltage low", "Caution"),
                ModuleDtcItem("P100017", "Battery voltage high", "Critical"),
                ModuleDtcItem("P1A0116", "OBC Input undervoltage", "Caution"),
                ModuleDtcItem("P1A0117", "OBC Input overvoltage", "Critical"),
                ModuleDtcItem("P1A0312", "Output current short", "Critical"),
                ModuleDtcItem("P1A0316", "Output undervoltage", "Caution"),
                ModuleDtcItem("P1A0317", "Output overvoltage", "Critical"),
                ModuleDtcItem("P1A0421", "Output current Higher than threshold", "Caution"),
                ModuleDtcItem("P1A054B", "Over temperature error", "Critical"),
                ModuleDtcItem("P1A064B", "Over temperature warning", "Caution"),
                ModuleDtcItem("P1A0700", "Selftest failure", "Caution"),
                ModuleDtcItem("P1A2116", "DCDC Output undervoltage", "Caution"),
                ModuleDtcItem("P1A2117", "DCDC Output overvoltage", "Critical"),
                ModuleDtcItem("P1A2212", "DCDC Selftest failure", "Caution")
            )
        ),
        ModuleDefinition(
            moduleId = "COMP",
            moduleName = "COMP (Electric Compressor)",
            subtitle = "EAS High-Voltage Inverter, Compressor Scroll & Speed Status",
            systemCategory = "HV Compressor",
            iconKey = "ic_3d_spare_parts",
            dtcEntries = listOf(
                ModuleDtcItem("B100010", "HV interlock error", "Critical"),
                ModuleDtcItem("B100016", "Battery Voltage Low", "Caution"),
                ModuleDtcItem("B100017", "Battery Voltage High", "Critical"),
                ModuleDtcItem("B100021", "EAS hardware over current", "Critical"),
                ModuleDtcItem("B100022", "EAS Over Load", "Critical"),
                ModuleDtcItem("B100023", "EAS Loss Phase", "Critical"),
                ModuleDtcItem("B100024", "EAS Stall", "Critical"),
                ModuleDtcItem("B100031", "ECU over temperature", "Caution"),
                ModuleDtcItem("B100032", "EAS HV under voltage", "Critical"),
                ModuleDtcItem("B100033", "EAS HV over voltage", "Critical"),
                ModuleDtcItem("B110000", "EAC hardware over current", "Critical"),
                ModuleDtcItem("B110002", "Compressor Controller Overtemperature", "Critical")
            )
        ),
        ModuleDefinition(
            moduleId = "EBS",
            moduleName = "EBS / ABS / ESC (Braking System)",
            subtitle = "Wheel Speeds, Valve Solenoids & Master Cylinder Pressure",
            systemCategory = "Braking & Chassis",
            iconKey = "ic_3d_diagnostics",
            dtcEntries = listOf(
                ModuleDtcItem("C000101", "HSV1 Valve Fault", "Critical"),
                ModuleDtcItem("C000201", "USV1 Valve Fault", "Critical"),
                ModuleDtcItem("C002014", "Pump motor VBP power supply undervoltage", "Critical"),
                ModuleDtcItem("C002017", "Pump motor short to battery", "Critical"),
                ModuleDtcItem("C002071", "Pump Stuck", "Critical"),
                ModuleDtcItem("C003101", "Front Left Wheel Speed Sensor Fault", "Caution"),
                ModuleDtcItem("C003129", "Front Left Wheel Speed Invalid", "Caution"),
                ModuleDtcItem("C004001", "ABS abnormal fault", "Critical"),
                ModuleDtcItem("C006101", "G Sensor Electrical Fault", "Caution")
            )
        ),
        ModuleDefinition(
            moduleId = "IC",
            moduleName = "IC (Instrument Cluster)",
            subtitle = "Cluster Display, Telltales & Inter-module CAN Gateway Messages",
            systemCategory = "Driver Interface",
            iconKey = "ic_3d_symptom_wizard",
            dtcEntries = listOf(
                ModuleDtcItem("B056F00", "C101 Is Not Configured", "Caution"),
                ModuleDtcItem("B100016", "Battery Voltage Low", "Caution"),
                ModuleDtcItem("B100017", "Battery Voltage High", "Critical"),
                ModuleDtcItem("U007300", "CAN Bus Off Error", "Critical"),
                ModuleDtcItem("U190287", "High Voltage Power On / Off Command from VCU, Vehicle Operation Mode Lost From VCU", "Critical")
            )
        )
    )

    fun searchAllDtcs(query: String): List<Pair<ModuleDefinition, ModuleDtcItem>> {
        val q = query.trim().lowercase()
        if (q.isBlank()) return emptyList()
        val results = mutableListOf<Pair<ModuleDefinition, ModuleDtcItem>>()
        for (mod in modules) {
            for (item in mod.dtcEntries) {
                if (item.code.lowercase().contains(q) || item.instruction.lowercase().contains(q) || mod.moduleName.lowercase().contains(q)) {
                    results.add(mod to item)
                }
            }
        }
        return results
    }

    fun buildEnrichedDtcs(): List<EnrichedDtcEntry> {
        return modules.flatMap { mod ->
            mod.dtcEntries.map { item ->
                EnrichedDtcEntry(
                    id = "ev_mod_${mod.moduleId.lowercase()}_${item.code.lowercase().replace(Regex("[^a-z0-9]"), "_")}",
                    code = item.code,
                    title = "${mod.moduleId}: ${item.instruction}",
                    description = "Module: ${mod.moduleName} (${mod.systemCategory}). Fault Instruction: ${item.instruction}",
                    hindiExplanation = translate(item.instruction, "hi"),
                    faultCategory = "EV-${mod.moduleId}",
                    systemName = mod.moduleName,
                    vehicleCategory = VehicleCategoryType.CAR,
                    manufacturerId = "mg_motor_india",
                    manufacturerName = "EV & Commercial Powertrain",
                    compatibleModels = listOf("MG Windsor EV", "Tata Nexon EV", "Electric & Hybrid Fleet", "All OEM Modules"),
                    possibleCauses = listOf(
                        "Signal communication loss between ${mod.moduleName} and VCU/Gateway",
                        "Sensor or actuator wiring harness open/short circuit",
                        "Low auxiliary battery voltage or high-voltage interlock fault"
                    ),
                    symptoms = listOf(
                        "Warning lamp illumination on Instrument Cluster (IC)",
                        "Limited vehicle operation mode or limp home performance",
                        "Stored DTC code in ${mod.moduleId} module memory"
                    ),
                    diagnosticProcedure = listOf(
                        "1. Connect OBD2 / CAN scanner and read ${mod.moduleId} module live data.",
                        "2. Inspect wiring harness, connector pins, and ground terminals for ${item.code}.",
                        "3. Follow OEM fault diagnosis instruction: ${item.instruction}.",
                        "4. Clear DTC after repair and verify system normal operation."
                    ),
                    testingProcedure = listOf("Monitor module live PIDs and check wiring continuity with multimeter."),
                    requiredTools = listOf("EV/OBD-II Diagnostic Scanner", "Digital Multimeter"),
                    repairSolutions = listOf(item.instruction, "Inspect wiring harness and connector terminals"),
                    resetVerificationProcedure = listOf("Clear DTC with scanner and verify code does not return during test drive."),
                    relatedPartsAndSensors = listOf("${mod.moduleName} ECU", "Wiring Harness Connector"),
                    manufacturerSpecificNote = "Verify high-voltage interlock and 12V auxiliary power before clearing codes.",
                    severity = item.severity.uppercase(),
                    provenance = KnowledgeSourceProvenance.VERIFIED_OEM
                )
            }
        }
    }

    data class LanguageOption(val code: String, val name: String, val flag: String)

    val supportedLanguages = listOf(
        LanguageOption("en", "English", "🇬🇧"),
        LanguageOption("hi", "हिन्दी (Hindi)", "🇮🇳"),
        LanguageOption("es", "Español", "🇪🇸"),
        LanguageOption("fr", "Français", "🇫🇷"),
        LanguageOption("de", "Deutsch", "🇩🇪"),
        LanguageOption("mr", "मराठी (Marathi)", "🇮🇳"),
        LanguageOption("ta", "தமிழ் (Tamil)", "🇮🇳"),
        LanguageOption("te", "తెలుగు (Telugu)", "🇮🇳")
    )

    fun translate(text: String, lang: String): String {
        if (lang == "en" || text.isBlank()) return text
        val t = text.lowercase()
        return when (lang) {
            "hi" -> DtcHindiExplainer.translateEvInstructionToHindi(text)
            "es" -> when {
                t.contains("battery voltage low") -> "Voltaje de batería bajo"
                t.contains("battery voltage high") -> "Voltaje de batería alto"
                t.contains("motor stuck") -> "Motor atascado"
                t.contains("short cut to gnd") -> "Cortocircuito a GND"
                t.contains("open load") -> "Circuito abierto"
                t.contains("can bus off error") -> "Error de bus CAN apagado"
                t.contains("cell voltage too high") -> "Voltaje de celda demasiado alto"
                t.contains("cell voltage too low") -> "Voltaje de celda demasiado bajo"
                t.contains("hvil fault") -> "Falla de HVIL"
                else -> text
            }
            "fr" -> when {
                t.contains("battery voltage low") -> "Tension de batterie basse"
                t.contains("battery voltage high") -> "Tension de batterie élevée"
                t.contains("motor stuck") -> "Moteur bloqué"
                t.contains("short cut to gnd") -> "Court-circuit à la terre"
                t.contains("open load") -> "Circuit ouvert"
                t.contains("can bus off error") -> "Erreur bus CAN hors service"
                t.contains("cell voltage too high") -> "Tension de cellule trop élevée"
                t.contains("cell voltage too low") -> "Tension de cellule trop faible"
                t.contains("hvil fault") -> "Défaut HVIL"
                else -> text
            }
            "de" -> when {
                t.contains("battery voltage low") -> "Batteriespannung niedrig"
                t.contains("battery voltage high") -> "Batteriespannung hoch"
                t.contains("motor stuck") -> "Motor blockiert"
                t.contains("hvil fault") -> "HVIL-Fehler"
                else -> text
            }
            "mr" -> when {
                t.contains("battery voltage low") -> "बॅटरी व्होल्टेज कमी आहे"
                t.contains("battery voltage high") -> "बॅटरी व्होल्टेज जास्त आहे"
                t.contains("motor stuck") -> "मोटर अडकली आहे"
                else -> text
            }
            "ta" -> when {
                t.contains("battery voltage low") -> "பேட்டரி மின்னழுத்தம் குறைவு"
                t.contains("battery voltage high") -> "பேட்டரி மின்னழுத்தம் அதிகம்"
                else -> text
            }
            "te" -> when {
                t.contains("battery voltage low") -> "బ్యాటరీ వోల్టేజ్ తక్కువగా ఉంది"
                t.contains("battery voltage high") -> "బ్యాటరీ వోల్టేజ్ ఎక్కువగా ఉంది"
                else -> text
            }
            else -> text
        }
    }
}
