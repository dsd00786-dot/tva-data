package com.techvehicle.app.data.catalog

import com.techvehicle.app.data.model.DiagnosticCheckStep
import com.techvehicle.app.data.model.DtcRecord

data class EvDtcModule(
    val moduleId: String,
    val moduleName: String,
    val description: String,
    val dtcs: List<DtcRecord>
)

object ElectricVehicleDtcCatalog {

    val evModules: List<EvDtcModule> by lazy {
        listOf(
            EvDtcModule(
                moduleId = "AC",
                moduleName = "AC & Compressor Management",
                description = "Air Conditioning, Evaporator, Expansion Valve (EXV), blower & climate control bus messages",
                dtcs = listOf(
                    createDtc("AC-B100016", "B100016", "AC", "Battery voltage low", "AC/HVAC सिस्टम के लिए 12V/HV बैटरी वोल्टेज तय सीमा से कम हो गया है।", "MEDIUM", "HVAC Power", "Climate Control ECU"),
                    createDtc("AC-B100017", "B100017", "AC", "Battery voltage high", "AC/HVAC सिस्टम में बैटरी वोल्टेज अधिकतम सुरक्षित सीमा से अधिक है।", "HIGH", "HVAC Power", "Climate Control ECU"),
                    createDtc("AC-B130413", "B130413", "AC", "Air distribution motor stuck", "AC एयर डिस्ट्रीब्यूशन फ्लैप मोटर जाम हो गई है या लिंकेज अटका हुआ है।", "MEDIUM", "HVAC Distribution", "Air Distribution Flap Motor"),
                    createDtc("AC-B130513", "B130513", "AC", "Temperature door motor stuck", "AC टेम्परेचर ब्लेंड डोर मोटर जाम हो गई है — गर्म/ठंडी हवा फ्लैप काम नहीं कर रहा।", "MEDIUM", "HVAC Temperature", "Temperature Blend Motor"),
                    createDtc("AC-B130613", "B130613", "AC", "Recirculation motor stuck", "फ्रेश/रीसर्कुलेशन एयर फ्लैप मोटर जाम या स्टॉल हो गई है।", "MEDIUM", "HVAC Air Intake", "Recirculation Flap Motor"),
                    createDtc("AC-B130713", "B130713", "AC", "Air distribution motor short cut to power or open load", "एयर डिस्ट्रीब्यूशन मोटर की वायरिंग पावर सप्लाई से शॉर्ट है या सर्किट खुला (Open) है।", "HIGH", "HVAC Circuit", "Air Distribution Motor Harness"),
                    createDtc("AC-B131913", "B131913", "AC", "EXV_Motor_Stall Fault", "इलेक्ट्रॉनिक एक्सपेंशन वाल्व (EXV) स्टेपर मोटर अटक गई है।", "HIGH", "Thermal Management", "Electronic Expansion Valve (EXV)"),
                    createDtc("AC-B132013", "B132013", "AC", "blower voltage feedback is too much differ to target", "केबिन ब्लोअर मोटर की स्पीड/वोल्टेज फीडबैक तय कमांड से मेल नहीं खा रही है।", "MEDIUM", "Blower Control", "Blower Motor Controller"),
                    createDtc("AC-U007300", "U007300", "AC", "CAN Bus Off Error", "क्लाइमेट कंट्रोल सिस्टम में CAN Bus नेटवर्क संचार पूरी तरह बंद (Bus Off) है।", "CRITICAL", "CAN Communication", "CAN Transceiver & Bus"),
                    createDtc("AC-U288087", "U288087", "AC", "Compressor status, compressor current, compressor voltage Message $3F0 Lost from COMP", "इलेक्ट्रिक AC कंप्रेसर से आने वाला CAN मैसेज $3F0 गायब है।", "HIGH", "CAN Communication", "Electric Compressor Bus")
                )
            ),
            EvDtcModule(
                moduleId = "BMS",
                moduleName = "Battery Management System (BMS)",
                description = "Cell voltage, cell temperature, insulation resistance, contactor relays, HVIL & charging current monitoring",
                dtcs = listOf(
                    createDtc("BMS-P100016", "P100016", "BMS", "Battery voltage low", "EV बैटरी पैक का मुख्य वोल्टेज सुरक्षित न्यूनतम सीमा से कम हो गया है।", "CRITICAL", "High Voltage Pack", "BMS Control Unit"),
                    createDtc("BMS-P100017", "P100017", "BMS", "Battery voltage high", "EV बैटरी पैक का वोल्टेज सामान्य सीमा से अधिक हो गया है।", "CRITICAL", "High Voltage Pack", "BMS Control Unit"),
                    createDtc("BMS-P101001", "P101001", "BMS", "Cell Voltage Too High Level1", "बैटरी पैक के किसी सेल का वोल्टेज लेवल-1 अधिकतम सीमा से अधिक है।", "HIGH", "Cell Monitoring", "Li-Ion Cell Group"),
                    createDtc("BMS-P101101", "P101101", "BMS", "Cell Voltage Too Low Level1", "बैटरी पैक के किसी सेल का वोल्टेज लेवल-1 न्यूनतम सीमा से कम है।", "HIGH", "Cell Monitoring", "Li-Ion Cell Group"),
                    createDtc("BMS-P101301", "P101301", "BMS", "Cell Temp Too High Level1", "बैटरी सेल तापमान सेंसर की रीडिंग सुरक्षित सीमा से अधिक है — कूलिंग जांचें।", "HIGH", "Thermal Management", "BMS Temperature Sensors"),
                    createDtc("BMS-P102301", "P102301", "BMS", "HVIL Fault Level1", "हाई-वोल्टेज इंटरलॉक लूप (HVIL) की कंटिन्यूटी टूट गई है या कपलर ढीला है।", "CRITICAL", "HV Safety", "HVIL Loop Connectors"),
                    createDtc("BMS-P102402", "P102402", "BMS", "ISORES Too Low Level2", "हाई-वोल्टेज बैटरी और चेसिस ग्राउंड के बीच इंसुलेशन रेजिस्टेंस कम है (लीकेज खतरा)।", "CRITICAL", "HV Insulation", "HV Isolation Monitor"),
                    createDtc("BMS-P103101", "P103101", "BMS", "Positive Relay Sticking Fault", "बैटरी पैक का मुख्य पॉजिटिव कॉन्टैक्टर रिले चिपक (Stuck Closed) गया है।", "CRITICAL", "HV Contactors", "Main Positive Contactor"),
                    createDtc("BMS-P103603", "P103603", "BMS", "ThrmlRunwy Fault", "खतरा: बैटरी पैक का तापमान व वोल्टेज अचानक बदल रहा है (Thermal Runaway जोखिम)।", "CRITICAL", "Thermal Safety", "Battery Pack Thermal Array"),
                    createDtc("BMS-U1A0887", "U1A0887", "BMS", "Message $120 Lost from BMS", "VCU/गेटवे को BMS से आने वाला CAN मैसेज $120 नहीं मिल रहा है।", "HIGH", "CAN Communication", "BMS CAN Interface")
                )
            ),
            EvDtcModule(
                moduleId = "VCU",
                moduleName = "Vehicle Control Unit (VCU)",
                description = "Master vehicle control, accelerator pedal sensors, high-voltage interlocks, cooling fans & inverter command coordination",
                dtcs = listOf(
                    createDtc("VCU-P012200", "P012200", "VCU", "Acceleration pedal position sensor 1 short to ground", "एक्सीलेटर पेडल पोज़िशन सेंसर-1 का सिग्नल तार ग्राउंड से शॉर्ट हो गया है।", "HIGH", "Accelerator Controls", "Accelerator Pedal Sensor 1"),
                    createDtc("VCU-P022200", "P022200", "VCU", "Acceleration pedal position sensor 2 short to ground", "एक्सीलेटर पेडल पोज़िशन सेंसर-2 का सिग्नल तार ग्राउंड से शॉर्ट हो गया है।", "HIGH", "Accelerator Controls", "Accelerator Pedal Sensor 2"),
                    createDtc("VCU-P0A0B00", "P0A0B00", "VCU", "HVIL input out of range", "हाई-वोल्टेज इंटरलॉक लूप (HVIL) का इनपुट वोल्टेज निर्धारित सीमा से बाहर है।", "CRITICAL", "HV Interlock", "VCU HVIL Monitor"),
                    createDtc("VCU-P0C4400", "P0C4400", "VCU", "High voltage battery coolant inlet temperature sensor", "HV बैटरी कूलेंट इनलेट तापमान सेंसर सर्किट में खराबी है।", "MEDIUM", "Thermal Loop", "Coolant Inlet Sensor"),
                    createDtc("VCU-P117900", "P117900", "VCU", "Battery Fault Level (BatFltLvl) Discharge Limp Performance", "BMS फॉल्ट के कारण VCU ने बैटरी की डिस्चार्ज पावर सीमित (Limp Mode) कर दी है।", "HIGH", "Power Management", "VCU Power Limiter"),
                    createDtc("VCU-U190287", "U190287", "VCU", "High Voltage Power On / Off Command Message $155 Lost From VCU", "मास्टर VCU से आने वाला HV पावर ON/OFF CAN मैसेज $155 गायब है।", "CRITICAL", "CAN Communication", "VCU CAN Bus")
                )
            ),
            EvDtcModule(
                moduleId = "MCU",
                moduleName = "Motor Control Unit (MCU)",
                description = "Inverter, IGBT temperature, resolver, overcurrent, motor stalling & bus voltage monitoring",
                dtcs = listOf(
                    createDtc("MCU-P121400", "P121400", "MCU", "DC bus input terminal undervoltage", "इन्वर्टर के DC बस इनपुट टर्मिनल पर वोल्टेज सामान्य सीमा से कम है।", "CRITICAL", "Inverter Power", "DC Link Capacitor Bus"),
                    createDtc("MCU-P160100", "P160100", "MCU", "Over Current Fault", "इन्वर्टर/मोटर फेज़ में करंट अधिकतम सुरक्षित सीमा से अधिक हो गया है।", "CRITICAL", "Drive Motor Power", "Inverter IGBT Bridge"),
                    createDtc("MCU-P160800", "P160800", "MCU", "Motor Over Temperature Fault", "ट्रैक्शन ड्राइव मोटर वाइंडिंग का तापमान सुरक्षित सीमा से अधिक हो गया है।", "HIGH", "Thermal Protection", "Drive Motor Temp Sensor"),
                    createDtc("MCU-P160F00", "P160F00", "MCU", "Resolver Signal Lost Fault", "ड्राइव मोटर के रोटर पोज़िशन (Resolver) सेंसर का सिग्नल टूट गया है।", "CRITICAL", "Motor Commutation", "Motor Resolver Sensor"),
                    createDtc("MCU-P162300", "P162300", "MCU", "Motor Stalling Fault", "ट्रैक्शन ड्राइव मोटर का रोटर जाम हो गया है या घूम नहीं पा रहा है (Stall Fault)।", "CRITICAL", "Drive Train", "Traction Motor Assembly")
                )
            ),
            EvDtcModule(
                moduleId = "OBC_CDU",
                moduleName = "Charging Distribution Unit (CDU / OBC)",
                description = "On-board charger input voltage, DCDC converter output, AC/DC charging conversion & thermal limits",
                dtcs = listOf(
                    createDtc("CDU-P1A0116", "P1A0116", "CDU", "OBC Input undervoltage", "ऑन-बोर्ड चार्जर (OBC) का AC इनपुट वोल्टेज तय सीमा से कम है।", "HIGH", "Charging System", "OBC Input Circuit"),
                    createDtc("CDU-P1A0117", "P1A0117", "CDU", "OBC Input overvoltage", "ऑन-बोर्ड चार्जर (OBC) का AC इनपुट वोल्टेज अधिकतम सीमा से अधिक है।", "CRITICAL", "Charging System", "OBC Input Circuit"),
                    createDtc("CDU-P1A2116", "P1A2116", "CDU", "DCDC Output undervoltage", "DC-DC कन्वर्टर का 12V आउटपुट वोल्टेज कम आ रहा है — 12V बैटरी चार्जिंग प्रभावित है।", "HIGH", "Auxiliary 12V Power", "DCDC Converter Unit"),
                    createDtc("CDU-P1A054B", "P1A054B", "CDU", "Over temperature error", "OBC / DC-DC यूनिट ओवर-टेम्परेचर सुरक्षा के कारण चार्जिंग रोक दी गई है।", "CRITICAL", "Charging Thermal", "CDU Cooling Loop")
                )
            ),
            EvDtcModule(
                moduleId = "EPS_ESC_ABS",
                moduleName = "Chassis, EPS & ESC Braking",
                description = "Electronic Power Steering, Electronic Stability Control, wheel speed sensors & braking feedback",
                dtcs = listOf(
                    createDtc("EPS-C047500", "C047500", "EPS", "Electric Steering Motor Circuit", "इलेक्ट्रिक पावर स्टीयरिंग (EPS) मोटर वाइंडिंग या ड्राइवर सर्किट में खराबी है।", "HIGH", "Steering System", "Electric Steering Motor"),
                    createDtc("EPS-C054500", "C054500", "EPS", "Steering Wheel Torque Sensor", "स्टीयरिंग टॉर्क सेंसर का सिग्नल अमान्य है या सर्किट दोष है।", "HIGH", "Steering Sensor", "Column Torque Sensor"),
                    createDtc("ESC-C00101", "C00101", "ESC", "HSV1 Valve Fault", "ESC हाइड्रोलिक मॉड्यूलेटर के हाई-प्रेशर स्विचिंग वाल्व-1 में इलेक्ट्रिकल खराबी है।", "HIGH", "Brake Hydraulics", "ESC Hydraulic Modulator"),
                    createDtc("ESC-C003101", "ESC-C003101", "ESC", "Front Left Wheel Speed SensorFault", "आगे बाएँ (FL) पहिए के ABS व्हील स्पीड सेंसर का सिग्नल गायब या गलत है।", "HIGH", "Wheel Speed", "FL Wheel Speed Sensor")
                )
            ),
            EvDtcModule(
                moduleId = "IC_BCM_GW",
                moduleName = "Instrument Cluster, BCM & Gateway",
                description = "Cluster display, gateway bus routing, door status, ignition and body electrical control",
                dtcs = listOf(
                    createDtc("IC-B100016", "B100016", "IC", "Battery Voltage Low", "12V ऑक्सिलरी सिस्टम वोल्टेज कम है — बैटरी टर्मिनल व चार्जिंग जांचें।", "MEDIUM", "Body Electrical", "Instrument Cluster Power"),
                    createDtc("GW-U007301", "U007301", "GW", "B-CAN Bus off error", "बॉडी CAN (B-CAN) नेटवर्क संचार पूरी तरह बंद (Bus Off) हो गया है।", "CRITICAL", "CAN Gateway", "Body CAN Bus"),
                    createDtc("IBC-B110411", "IBC-B110411", "IBC", "Left low beam lamp short circuit to ground", "बाईं लो-बीम हेडलाइट की वायरिंग ग्राउंड से शॉर्ट हो गई है।", "MEDIUM", "Lighting System", "Left Headlight Circuit")
                )
            )
        )
    }

    val allEvDtcs: List<DtcRecord> by lazy {
        evModules.flatMap { it.dtcs }
    }

    private fun createDtc(
        id: String,
        code: String,
        domain: String,
        desc: String,
        hindi: String,
        severity: String,
        system: String,
        component: String
    ): DtcRecord {
        return DtcRecord(
            id = id,
            code = code,
            domain = domain,
            systemType = "EV_ELECTRICAL",
            categoryChar = code.take(1),
            manufacturer = "MG Windsor EV • Electric Platform",
            compatibleModels = listOf("MG Windsor EV 38kWh", "MG Windsor EV 51kWh", "MG ZS EV"),
            faultDescription = "$code — $desc",
            hindiSummary = DtcHindiExplainer.hasMeaningfulHindi(hindi).let { if (it) hindi else DtcHindiExplainer.translateEvInstructionToHindi(desc) },
            severity = severity,
            affectedSystem = system,
            affectedComponent = component,
            symptoms = listOf(
                "Diagnostic warning lamp on instrument cluster",
                "Subsystem operating in restricted or limp mode",
                "Stored fault code in $domain module memory"
            ),
            possibleCauses = listOf(
                "Wiring harness connector pin loose, oxidized, or water ingress",
                "Internal component or sensor failure",
                "CAN communication timeout or message loss"
            ),
            diagnosticChecks = listOf(
                DiagnosticCheckStep(
                    step = 1,
                    title = "Module Connector & Wiring Inspection",
                    procedure = "Inspect wiring harness connector for $component, verify pin tightness and clean terminals.",
                    toolRequired = "Multimeter & Contact Cleaner",
                    expectedReading = "Continuity < 0.5 ohm, 12V/5V supply within spec"
                )
            ),
            correctiveActions = listOf(
                "Clear fault code via diagnostic scanner after repairing wiring or replacing component.",
                "Verify normal operation through live parameter data."
            ),
            safetyWarnings = listOf(
                "High voltage safety protocol: Isolate HV service disconnect before servicing high-voltage components."
            ),
            recommendedOemPart = "OEM Replacement $component",
            youtubeId = "EV_DTC_DIAG",
            videoTitle = "MG Windsor EV $domain Diagnostic Troubleshooting Guide"
        )
    }
}
