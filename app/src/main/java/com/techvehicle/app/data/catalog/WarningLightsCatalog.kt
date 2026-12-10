package com.techvehicle.app.data.catalog

import android.content.Context
import androidx.compose.ui.graphics.Color

enum class WarningLightSeverity(
    val filterKey: String,
    val badgeText: String,
    val accentColor: Color
) {
    CRITICAL_RED(
        filterKey = "RED",
        badgeText = "CRITICAL - STOP IMMEDIATELY",
        accentColor = Color(0xFFEF4444)
    ),
    WARNING_YELLOW(
        filterKey = "YELLOW",
        badgeText = "WARNING - CHECK SOON",
        accentColor = Color(0xFFF59E0B)
    ),
    INFO_GREEN_BLUE(
        filterKey = "INFO",
        badgeText = "INFO - ACTIVE STATUS",
        accentColor = Color(0xFF10B981)
    )
}

enum class WarningIndicatorColor(
    val filterKey: String,
    val label: String,
    val dotColor: Color
) {
    RED("RED", "Red", Color(0xFFEF4444)),
    YELLOW("YELLOW", "Amber / Yellow", Color(0xFFF59E0B)),
    GREEN("GREEN", "Green", Color(0xFF10B981)),
    BLUE("BLUE", "Blue", Color(0xFF3B82F6)),
    WHITE("WHITE", "White", Color(0xFFE2E8F0))
}

enum class WarningLevel(
    val filterKey: String,
    val label: String,
    val hindiLabel: String
) {
    CRITICAL("CRITICAL", "Critical", "अति गंभीर"),
    HIGH("HIGH", "High", "उच्च"),
    MEDIUM("MEDIUM", "Medium", "मध्यम"),
    INFORMATIONAL("INFORMATIONAL", "Informational", "सूचनात्मक")
}

enum class WarningSymbolType(
    val label: String,
    val hindiLabel: String
) {
    WARNING("Warning", "चेतावनी"),
    STATUS("Status", "स्थिति"),
    INFORMATIONAL("Informational", "सूचना")
}

enum class VehicleApplicability(
    val label: String,
    val filterGroup: String
) {
    PETROL("Petrol", "CAR"),
    DIESEL("Diesel", "DIESEL"),
    CNG("CNG", "CAR"),
    HYBRID("Hybrid", "CAR"),
    EV("EV", "EV"),
    JCB_MACHINERY("JCB/Machinery", "JCB")
}

enum class WarningLightCategory(
    val id: String,
    val displayName: String,
    val shortName: String
) {
    ENGINE_MECHANICAL("engine_mechanical", "Engine & Mechanical Warning", "Engine"),
    ENGINE_OIL("engine_oil", "Engine Oil & Lubrication", "Engine Oil"),
    COOLING_TEMP("cooling_temp", "Engine Temperature & Cooling", "Cooling"),
    BATTERY_CHARGING("battery_charging", "Battery & Charging System", "Battery"),
    BRAKES_ABS("brakes_abs", "Brake System & ABS", "Brakes & ABS"),
    TYRE_TPMS("tyre_tpms", "Tyre Pressure & TPMS", "Tyre / TPMS"),
    AIRBAG_SRS("airbag_srs", "Airbag & SRS", "Airbag / SRS"),
    SEATBELT_SAFETY("seatbelt_safety", "Seat Belt & Occupant Safety", "Safety"),
    LIGHTS_INDICATORS("lights_indicators", "Lights & Indicators", "Lights"),
    FOG_LAMPS("fog_lamps", "Fog Lamps", "Fog Lamps"),
    FUEL_SYSTEM("fuel_system", "Fuel System", "Fuel"),
    DIESEL_DPF("diesel_dpf", "Diesel Engine & DPF", "Diesel / DPF"),
    ADBLUE_DEF("adblue_def", "AdBlue / DEF & Emissions", "AdBlue / DEF"),
    TRANSMISSION_GEARBOX("transmission_gearbox", "Transmission & Gearbox", "Gearbox"),
    STEERING_SYSTEM("steering_system", "Steering System", "Steering"),
    STABILITY_TRACTION("stability_traction", "Stability / ESC / Traction", "ESC / Traction"),
    PARKING_ASSIST("parking_assist", "Parking Assist & Sensors", "Parking Assist"),
    JCB_MACHINERY("jcb_machinery", "JCB & Heavy Construction Machinery", "JCB / Machinery")
}

data class CarWarningLight(
    val id: String,
    val officialName: String,
    val englishName: String,
    val hindiName: String,
    val shortTitle: String,
    val category: WarningLightCategory,
    val severity: WarningLightSeverity,
    val indicatorColor: WarningIndicatorColor,
    val warningLevel: WarningLevel,
    val symbolType: WarningSymbolType,
    val vehicleTypes: List<VehicleApplicability>,
    val iconColor: Color,
    val colorName: String,
    val keywords: List<String>,
    val meaningEn: String,
    val meaningHi: String,
    val whyAppearsEn: String,
    val whyAppearsHi: String,
    val possibleCausesEn: List<String>,
    val possibleCausesHi: List<String>,
    val immediateActionEn: String,
    val immediateActionHi: String,
    val driveabilitySummaryEn: String,
    val driveabilitySummaryHi: String,
    val troubleshootingSteps: List<String>,
    val troubleshootingStepsHi: List<String>,
    val preventionTipsEn: List<String>,
    val preventionTipsHi: List<String>,
    val manufacturerNoteEn: String,
    val manufacturerNoteHi: String
)

object WarningLightsCatalog {
    internal val red = Color(0xFFEF4444)
    internal val yellow = Color(0xFFF59E0B)
    internal val green = Color(0xFF10B981)
    internal val blue = Color(0xFF3B82F6)
    internal val white = Color(0xFFE2E8F0)

    private val allIceVehicles = listOf(
        VehicleApplicability.PETROL,
        VehicleApplicability.DIESEL,
        VehicleApplicability.CNG,
        VehicleApplicability.HYBRID
    )
    private val allPassengerAndMachinery = listOf(
        VehicleApplicability.PETROL,
        VehicleApplicability.DIESEL,
        VehicleApplicability.CNG,
        VehicleApplicability.HYBRID,
        VehicleApplicability.EV,
        VehicleApplicability.JCB_MACHINERY
    )
    private val allCarsIncludingEv = listOf(
        VehicleApplicability.PETROL,
        VehicleApplicability.DIESEL,
        VehicleApplicability.CNG,
        VehicleApplicability.HYBRID,
        VehicleApplicability.EV
    )

    private val base20Symbols: List<CarWarningLight> = listOf(
        // ==================== RED (CRITICAL) ====================
        CarWarningLight(
            id = "oil_pressure",
            officialName = "Engine Oil Pressure Warning Lamp (ISO 2575)",
            englishName = "Engine Oil Pressure Low",
            hindiName = "इंजन ऑयल प्रेशर कम",
            shortTitle = "Oil Pressure",
            category = WarningLightCategory.ENGINE_OIL,
            severity = WarningLightSeverity.CRITICAL_RED,
            indicatorColor = WarningIndicatorColor.RED,
            warningLevel = WarningLevel.CRITICAL,
            symbolType = WarningSymbolType.WARNING,
            vehicleTypes = allIceVehicles + VehicleApplicability.JCB_MACHINERY,
            iconColor = red,
            colorName = "Red",
            keywords = listOf("oil", "lubrication", "pressure", "seize", "sump", "dipstick", "lube"),
            meaningEn = "Engine oil pressure has dropped below safe lubrication limits. Continuing to run the engine can cause severe piston, bearing, or crankshaft seizure within seconds.",
            meaningHi = "इंजन में ऑयल का प्रेशर खतरनाक स्तर से नीचे गिर गया है। बिना चिकनाई (lubrication) के इंजन के हिस्से आपस में रगड़ खाकर सीज़ हो सकते हैं।",
            whyAppearsEn = "Appears momentarily during ignition self-test and clears once started; stays ON if oil pump pressure drops below 0.5–1.0 bar.",
            whyAppearsHi = "इग्निशन ऑन करने पर कुछ सेकंड दिखता है, लेकिन इंजन चालू रहने पर दिखे तो इसका मतलब ऑयल पंप या स्तर में गंभीर कमी है।",
            possibleCausesEn = listOf(
                "Critically low engine oil due to external leak or burning",
                "Failed oil pressure switch / sending unit",
                "Clogged oil pickup strainer or worn oil pump",
                "Wrong oil viscosity or severely degraded oil"
            ),
            possibleCausesHi = listOf(
                "इंजन ऑयल का स्तर बहुत कम होना या लीकेज",
                "खराब ऑयल प्रेशर स्विच / सेंसर",
                "चोक ऑयल स्ट्रेनर या कमजोर ऑयल पंप",
                "गलत ग्रेड का या बहुत पुराना ऑयल"
            ),
            immediateActionEn = "Pull over safely and TURN OFF the engine immediately. Do NOT drive the vehicle until oil level and pressure are verified.",
            immediateActionHi = "तुरंत गाड़ी को सुरक्षित किनारे रोकें और इंजन बंद कर दें। ऑयल चेक किए बिना गाड़ी बिल्कुल न चलाएं।",
            driveabilitySummaryEn = "STOP ENGINE IMMEDIATELY — Do not drive.",
            driveabilitySummaryHi = "तुरंत इंजन बंद करें — गाड़ी बिल्कुल न चलाएं।",
            troubleshootingSteps = listOf(
                "Wait 3–5 minutes after shutting off engine and check oil level via dipstick.",
                "Inspect beneath the vehicle and around the oil filter/drain plug for fresh oil leaks.",
                "If oil is low, top up with manufacturer-recommended viscosity grade (e.g., 5W-30 / 15W-40).",
                "If oil level is full, suspect a faulty oil pressure switch, clogged pickup strainer, or failing oil pump — tow to a workshop."
            ),
            troubleshootingStepsHi = listOf(
                "इंजन बंद करके 3–5 मिनट रुकें और डिपस्टिक से ऑयल लेवल चेक करें।",
                "गाड़ी के नीचे, ऑयल फ़िल्टर और ड्रेन बोल्ट के पास ताज़ा लीकेज देखें।",
                "ऑयल कम हो तो सही ग्रेड (जैसे 5W-30 / 15W-40) का ऑयल टॉप-अप करें।",
                "ऑयल पूरा होने पर भी लाइट जले तो ऑयल पंप या सेंसर खराब हो सकता है — गाड़ी टो करवाएं।"
            ),
            preventionTipsEn = listOf(
                "Change engine oil and OEM oil filter on schedule.",
                "Check dipstick level before long highway trips or heavy machinery shifts."
            ),
            preventionTipsHi = listOf(
                "समय पर इंजन ऑयल और असली ऑयल फ़िल्टर बदलवाएं।",
                "लंबी यात्रा या मशीन शिफ्ट से पहले ऑयल लेवल जरूर जांचें।"
            ),
            manufacturerNoteEn = "On JCB 3DX/4DX & commercial diesels, accompanied by an audible buzzer; some cars show 'LOW OIL PRESSURE STOP' text.",
            manufacturerNoteHi = "JCB 3DX/4DX व कमर्शियल डीज़ल में इसके साथ तेज़ बज़र अलार्म भी बजता है।"
        ),
        CarWarningLight(
            id = "coolant_temp",
            officialName = "Engine Coolant Temperature High Indicator",
            englishName = "Engine Overheating / Coolant",
            hindiName = "इंजन ओवरहीटिंग / कूलेंट",
            shortTitle = "Overheating",
            category = WarningLightCategory.COOLING_TEMP,
            severity = WarningLightSeverity.CRITICAL_RED,
            indicatorColor = WarningIndicatorColor.RED,
            warningLevel = WarningLevel.CRITICAL,
            symbolType = WarningSymbolType.WARNING,
            vehicleTypes = allPassengerAndMachinery,
            iconColor = red,
            colorName = "Red",
            keywords = listOf("coolant", "overheat", "temperature", "radiator", "fan", "steam", "ect"),
            meaningEn = "Engine coolant temperature has exceeded the safe operating limit (typically >110°C). Risk of blown head gasket or warped cylinder head.",
            meaningHi = "इंजन का तापमान बहुत ज़्यादा बढ़ गया है (ओवरहीटिंग)। लगातार चलाने से हेड गैस्केट फट सकती है या इंजन ब्लॉक खराब हो सकता है।",
            whyAppearsEn = "Triggered by Engine Coolant Temperature (ECT) sensor when cooling capacity cannot dissipate heat from combustion or EV battery/inverter loop.",
            whyAppearsHi = "जब रेडिएटर, पंखा या कूलेंट पंप इंजन या EV सिस्टम की गर्मी बाहर नहीं निकाल पाता तो ECT सेंसर यह लाइट जलाता है।",
            possibleCausesEn = listOf(
                "Low coolant from leaking radiator hose, water pump, or cap",
                "Radiator cooling fan motor not spinning or blown fan relay/fuse",
                "Thermostat stuck closed blocking coolant flow",
                "Clogged radiator fins (mud/dust in heavy machinery)"
            ),
            possibleCausesHi = listOf(
                "रेडिएटर पाइप, वॉटर पंप या ढक्कन से कूलेंट लीकेज",
                "रेडिएटर कूलिंग फैन न चलना या रिले/फ्यूज़ खराब होना",
                "थर्मोस्टेट वाल्व का जाम होना",
                "रेडिएटर की जाली में मिट्टी या कचरा फंसना"
            ),
            immediateActionEn = "Stop the car safely, switch off A/C, and shut down the engine. NEVER open the hot radiator cap while steaming.",
            immediateActionHi = "गाड़ी तुरंत रोकें, AC बंद करें और इंजन बंद कर दें। जब तक इंजन ठंडा न हो, रेडिएटर का ढक्कन बिल्कुल न खोलें (भाप से हाथ जल सकता है)।",
            driveabilitySummaryEn = "STOP ENGINE IMMEDIATELY — Let cool 30+ mins.",
            driveabilitySummaryHi = "तुरंत रुकें व इंजन बंद करें — ठंडा होने दें।",
            troubleshootingSteps = listOf(
                "Allow engine to cool down completely (at least 30–45 minutes) before inspecting.",
                "Check coolant level in the translucent expansion reservoir tank.",
                "Inspect radiator hoses, water pump, and clamps for coolant leaks or bursts.",
                "Verify radiator cooling fan spins when engine reaches operating temperature and check fan fuse/relay.",
                "Top up with 50/50 premixed coolant (avoid plain tap water long-term) and inspect thermostat operation."
            ),
            troubleshootingStepsHi = listOf(
                "जांच से पहले इंजन को 30–45 मिनट पूरी तरह ठंडा होने दें।",
                "एक्सपेंशन टैंक (बोतल) में कूलेंट का स्तर MIN-MAX के बीच देखें।",
                "रेडिएटर होज़, वॉटर पंप और क्लैंप के पास रिसाव चेक करें।",
                "जांचें कि तापमान बढ़ने पर रेडिएटर फैन घूमता है या नहीं (फ्यूज़/रिले देखें)।",
                "50/50 प्रीमिक्स कूलेंट डालें और थर्मोस्टेट की जांच कराएं।"
            ),
            preventionTipsEn = listOf(
                "Flush and replace coolant every 40,000–60,000 km.",
                "Clean dust and grass chaff from radiator fins regularly on JCB and farm tractors."
            ),
            preventionTipsHi = listOf(
                "हर 40,000–60,000 किमी पर कूलेंट बदलवाएं।",
                "JCB व भारी मशीनों के रेडिएटर की जाली को रोज़ हवा से साफ करें।"
            ),
            manufacturerNoteEn = "Blue version on cold start (Maruti/Hyundai/Honda) means engine is still cold; Red means overheating.",
            manufacturerNoteHi = "कुछ कारों में सुबह स्टार्ट करते समय नीली लाइट दिखती है जिसका मतलब इंजन अभी ठंडा है — लाल लाइट ही ओवरहीटिंग है।"
        ),
        CarWarningLight(
            id = "battery_alternator",
            officialName = "Battery / Alternator Charging System Fault",
            englishName = "Battery / Alternator Charging",
            hindiName = "बैटरी / अल्टरनेटर चार्जिंग",
            shortTitle = "Battery / Alt",
            category = WarningLightCategory.BATTERY_CHARGING,
            severity = WarningLightSeverity.CRITICAL_RED,
            indicatorColor = WarningIndicatorColor.RED,
            warningLevel = WarningLevel.HIGH,
            symbolType = WarningSymbolType.WARNING,
            vehicleTypes = allPassengerAndMachinery,
            iconColor = red,
            colorName = "Red",
            keywords = listOf("battery", "alternator", "charging", "voltage", "belt", "12v", "dc-dc"),
            meaningEn = "The charging system is not supplying 13.8V–14.5V to the battery. The car is running purely on remaining battery reserve and will stall once drained.",
            meaningHi = "अल्टरनेटर बैटरी को चार्ज नहीं कर रहा है। गाड़ी अभी सिर्फ बैटरी की बची हुई पावर पर चल रही है और कभी भी बंद हो सकती है।",
            whyAppearsEn = "Illuminates when 12V charging voltage falls below ~12.4V with the engine or EV DC-DC converter active.",
            whyAppearsHi = "इंजन चालू होने पर भी जब अल्टरनेटर या EV का 12V DC-DC कन्वर्टर बैटरी को चार्ज नहीं कर पाता तब यह लाइट जलती है।",
            possibleCausesEn = listOf(
                "Snapped or slipping alternator/serpentine drive belt",
                "Failed alternator regulator, rectifier diode, or worn brushes",
                "Loose or corroded battery terminal clamps",
                "Blown main alternator fuse or DC-DC converter fault (EV/Hybrid)"
            ),
            possibleCausesHi = listOf(
                "अल्टरनेटर बेल्ट टूटना या ढीली होना",
                "अल्टरनेटर कट-आउट, डायोड या कार्बन ब्रश खराब होना",
                "बैटरी टर्मिनल क्लैंप ढीले या जंग लगे होना",
                "मेन चार्जिंग फ्यूज़ उड़ना या EV DC-DC कन्वर्टर फॉल्ट"
            ),
            immediateActionEn = "Turn off non-essential loads (A/C, music system, seat heaters) and drive directly to the nearest workshop or stop safely if steering stiffens.",
            immediateActionHi = "AC, म्यूज़िक सिस्टम और अतिरिक्त लाइट बंद करें और तुरंत नजदीकी मैकेनिक के पास जाएं।",
            driveabilitySummaryEn = "LIMITED RANGE — Drive to workshop immediately without restarting engine.",
            driveabilitySummaryHi = "सीमित दूरी — AC/लाइट बंद कर सीधे वर्कशॉप जाएं।",
            troubleshootingSteps = listOf(
                "Pop the hood (engine off) and inspect the serpentine/alternator drive belt for snapping or slippage.",
                "Check battery terminals (+ and -) for loose clamps or heavy white/green corrosion.",
                "Test battery voltage with a multimeter: ~12.6V key-off, 13.8V–14.4V with engine idling.",
                "Check alternator main B+ cable, charging fuse, and worn alternator brushes/rectifier."
            ),
            troubleshootingStepsHi = listOf(
                "बोनट खोलकर देखें कि अल्टरनेटर की बेल्ट टूटी या ढीली तो नहीं है।",
                "बैटरी के (+ और -) टर्मिनल की कसावट और सफेद/हरे कार्बन की जांच करें।",
                "मल्टीमीटर से वोल्टेज जांचें: बंद इंजन पर ~12.6V, चालू पर 13.8V–14.4V होना चाहिए।",
                "अल्टरनेटर के मोटे B+ तार और चार्जिंग फ्यूज़ की जांच करें।"
            ),
            preventionTipsEn = listOf(
                "Inspect drive belt cracks every 20,000 km.",
                "Keep battery terminals clean and coated with petroleum jelly."
            ),
            preventionTipsHi = listOf(
                "हर 20,000 किमी पर बेल्ट की दरारें और कसावट जांचें।",
                "बैटरी टर्मिनल साफ रखें और हल्की ग्रीस/वैसलीन लगाएं।"
            ),
            manufacturerNoteEn = "On EVs & Hybrids, a red 12V battery icon indicates a DC-DC converter failure even when the main HV battery is full.",
            manufacturerNoteHi = "EV और हाइब्रिड गाड़ियों में बड़ी बैटरी फुल होने पर भी 12V DC-DC कन्वर्टर खराब होने से यह लाल आइकन आ सकता है।"
        ),
        CarWarningLight(
            id = "brake_handbrake",
            officialName = "Brake System & Low Brake Fluid Warning",
            englishName = "Brake System / Handbrake",
            hindiName = "ब्रेक सिस्टम / हैंडब्रेक",
            shortTitle = "Brake System",
            category = WarningLightCategory.BRAKES_ABS,
            severity = WarningLightSeverity.CRITICAL_RED,
            indicatorColor = WarningIndicatorColor.RED,
            warningLevel = WarningLevel.CRITICAL,
            symbolType = WarningSymbolType.WARNING,
            vehicleTypes = allPassengerAndMachinery,
            iconColor = red,
            colorName = "Red",
            keywords = listOf("brake", "handbrake", "parking", "fluid", "dot4", "leak", "epb"),
            meaningEn = "Either the parking brake is still engaged, OR brake fluid level in the master cylinder has dropped critically low due to worn pads or a hydraulic leak.",
            meaningHi = "या तो हैंडब्रेक लगा हुआ है, या ब्रेक ऑयल (Brake Fluid) का स्तर बहुत कम हो गया है / पाइप में लीकेज है।",
            whyAppearsEn = "Triggered by parking brake micro-switch or brake reservoir float switch (also lights up when EBD electronic brake distribution fails).",
            whyAppearsHi = "हैंडब्रेक स्विच ऑन होने पर या ब्रेक ऑयल की बोतल में स्तर कम होने / लीकेज पर यह चेतावनी आती है।",
            possibleCausesEn = listOf(
                "Parking brake / EPB lever not fully released",
                "Critically low DOT 3 / DOT 4 brake fluid",
                "Hydraulic leak at wheel cylinder, caliper, or brake hose",
                "Severely worn brake pads lowering fluid reservoir level"
            ),
            possibleCausesHi = listOf(
                "हैंडब्रेक या इलेक्ट्रॉनिक पार्किंग ब्रेक पूरी तरह न छूट पाना",
                "ब्रेक फ्लूइड (DOT 3 / DOT 4) बहुत कम होना",
                "ब्रेक पाइप, व्हील सिलेंडर या कैलिपर से लीकेज",
                "ब्रेक पैड बहुत अधिक घिस जाना"
            ),
            immediateActionEn = "Check if handbrake is fully released. If light stays ON or pedal feels spongy, STOP IMMEDIATELY — brake failure risk.",
            immediateActionHi = "पहले हैंडब्रेक पूरा नीचे करें। अगर लाइट फिर भी जलती रहे या ब्रेक पैडल ढीला लगे तो गाड़ी तुरंत रोकें।",
            driveabilitySummaryEn = "STOP IMMEDIATELY — Brake failure hazard if handbrake is off.",
            driveabilitySummaryHi = "तुरंत रोकें — हैंडब्रेक नीचे होने पर भी लाइट जले तो ब्रेक फेल हो सकते हैं।",
            troubleshootingSteps = listOf(
                "Confirm the handbrake lever/electronic parking switch is completely disengaged.",
                "Open the hood and inspect brake fluid level between MIN and MAX on the master cylinder reservoir.",
                "Check behind all four wheels and brake lines for wet hydraulic brake fluid leaks.",
                "Inspect brake pad thickness; top up with specified DOT 3 or DOT 4 fluid only if safe, and have calipers bled."
            ),
            troubleshootingStepsHi = listOf(
                "सुनिश्चित करें कि हैंडब्रेक या EPB स्विच पूरी तरह नीचे/बंद है।",
                "बोनट खोलकर मास्टर सिलेंडर की बोतल में ब्रेक ऑयल का स्तर MIN-MAX देखें।",
                "चारों पहियों के अंदर और ब्रेक पाइप पर गीले ऑयल के निशान जांचें।",
                "ब्रेक पैड की मोटाई जांचें; सुरक्षित होने पर केवल सही DOT 3/DOT 4 फ्लूइड डालें और एयर ब्लीडिंग कराएं।"
            ),
            preventionTipsEn = listOf(
                "Replace hygroscopic brake fluid every 2 years or 40,000 km.",
                "Inspect brake hoses and pad thickness at every service."
            ),
            preventionTipsHi = listOf(
                "हर 2 साल या 40,000 किमी पर ब्रेक फ्लूइड बदलवाएं।",
                "हर सर्विस पर ब्रेक पाइप और पैड की जांच करवाएं।"
            ),
            manufacturerNoteEn = "Some clusters show (!), others show 'BRAKE' or 'P'; if lit together with ABS light, EBD is inactive — do not drive.",
            manufacturerNoteHi = "अगर यह लाइट ABS लाइट के साथ जलती है तो EBD बंद है — गाड़ी न चलाएं।"
        ),
        CarWarningLight(
            id = "airbag_srs",
            officialName = "Supplemental Restraint System (SRS / Airbag) Fault",
            englishName = "Airbag / SRS Fault",
            hindiName = "एयरबैग / SRS सिस्टम",
            shortTitle = "Airbag / SRS",
            category = WarningLightCategory.AIRBAG_SRS,
            severity = WarningLightSeverity.CRITICAL_RED,
            indicatorColor = WarningIndicatorColor.RED,
            warningLevel = WarningLevel.HIGH,
            symbolType = WarningSymbolType.WARNING,
            vehicleTypes = allCarsIncludingEv,
            iconColor = red,
            colorName = "Red",
            keywords = listOf("airbag", "srs", "crash", "clockspring", "pretensioner", "b0001"),
            meaningEn = "A fault has been detected in the Supplemental Restraint System (airbags, seatbelt pretensioners, or crash sensors). Airbags may NOT deploy in a collision.",
            meaningHi = "गाड़ी के एयरबैग या सीटबेल्ट प्री-टेंशनर सिस्टम में खराबी है। दुर्घटना होने पर एयरबैग नहीं खुल सकते।",
            whyAppearsEn = "SRS ECU detected open circuit, high resistance, or shorted squib wire in airbag inflator, clock spring, or seat harness.",
            whyAppearsHi = "सीट के नीचे का कपलर ढीला होने, स्टीयरिंग क्लॉक-स्प्रिंग टूटने या क्रैश सेंसर में फॉल्ट होने पर SRS ECU यह लाइट जलाता है।",
            possibleCausesEn = listOf(
                "Loose yellow SRS connector under driver/passenger seat",
                "Broken steering wheel clock-spring spiral cable",
                "Faulty seatbelt pretensioner or impact sensor",
                "Low battery voltage fault stored in SRS module"
            ),
            possibleCausesHi = listOf(
                "सीट के नीचे पीला SRS कपलर ढीला या कटा होना",
                "स्टीयरिंग व्हील की क्लॉक-स्प्रिंग केबल टूटना",
                "सीटबेल्ट प्री-टेंशनर या क्रैश सेंसर की खराबी",
                "कम वोल्टेज के कारण SRS मॉड्यूल में फॉल्ट सेव होना"
            ),
            immediateActionEn = "Ensure seatbelt is fastened and drive cautiously to an authorized service center for SRS diagnostic scanning.",
            immediateActionHi = "सीटबेल्ट जरूर पहनें और सावधानी से सर्विस सेंटर जाकर SRS स्कैन करवाएं।",
            driveabilitySummaryEn = "DRIVE CAUTIOUSLY TO SERVICE — Airbags may not deploy in a crash.",
            driveabilitySummaryHi = "सावधानी से सर्विस सेंटर जाएं — दुर्घटना में एयरबैग नहीं खुल सकते।",
            troubleshootingSteps = listOf(
                "Check under the front driver and passenger seats for loose yellow SRS wiring connectors.",
                "If horn or steering buttons also stopped working, inspect the steering wheel clock-spring spiral cable.",
                "Scan the SRS module with an OBD-II/SRS scanner to read exact B-codes (e.g., B0001, B1346).",
                "Never probe airbag connectors directly with a standard multimeter ohmmeter."
            ),
            troubleshootingStepsHi = listOf(
                "ड्राइवर और आगे की सीट के नीचे पीले SRS वायरिंग कपलर की जांच करें।",
                "अगर हॉर्न और स्टीयरिंग बटन भी बंद हैं तो क्लॉक-स्प्रिंग की जांच कराएं।",
                "OBD-II/SRS स्कैनर से सटीक B-कोड (जैसे B0001) पढ़ें।",
                "सावधान: कभी भी एयरबैग कपलर पर सीधा मल्टीमीटर न लगाएं।"
            ),
            preventionTipsEn = listOf(
                "Avoid shoving tall bottles or sharp items under front seats.",
                "Always disconnect 12V negative terminal for 10 minutes before unplugging seats."
            ),
            preventionTipsHi = listOf(
                "आगे की सीटों के नीचे भारी सामान या पानी की बोतलें न फंसाएं।",
                "सीट की वायरिंग खोलने से पहले 12V बैटरी टर्मिनल हटाकर 10 मिनट रुकें।"
            ),
            manufacturerNoteEn = "SRS fault codes usually require an OBD/SRS diagnostic scanner reset even after fixing a loose plug.",
            manufacturerNoteHi = "सीट कपलर ठीक करने के बाद भी कई गाड़ियों में स्कैनर से SRS कोड रीसेट करना पड़ता है।"
        ),
        CarWarningLight(
            id = "power_steering",
            officialName = "Electric / Hydraulic Power Steering Malfunction",
            englishName = "Power Steering (EPS / Fluid)",
            hindiName = "पावर स्टीयरिंग खराबी",
            shortTitle = "Power Steering",
            category = WarningLightCategory.STEERING_SYSTEM,
            severity = WarningLightSeverity.CRITICAL_RED,
            indicatorColor = WarningIndicatorColor.RED,
            warningLevel = WarningLevel.CRITICAL,
            symbolType = WarningSymbolType.WARNING,
            vehicleTypes = allPassengerAndMachinery,
            iconColor = red,
            colorName = "Red",
            keywords = listOf("steering", "eps", "hydraulic", "rack", "heavy", "torque sensor"),
            meaningEn = "Electric Power Steering (EPS) motor/torque sensor fault or low hydraulic steering fluid. The steering wheel will become extremely heavy to turn.",
            meaningHi = "पावर स्टीयरिंग सिस्टम काम नहीं कर रहा है। स्टीयरिंग अचानक बहुत भारी (जाम जैसा) हो सकता है।",
            whyAppearsEn = "EPS module lost assist due to torque sensor error, motor overheating, blown EPS fuse, or low hydraulic pump pressure.",
            whyAppearsHi = "EPS मोटर गर्म होने, टॉर्क सेंसर खराब होने, फ्यूज़ उड़ने या हाइड्रोलिक स्टीयरिंग ऑयल कम होने पर यह चेतावनी आती है।",
            possibleCausesEn = listOf(
                "Weak 12V battery or failing alternator causing EPS shutdown",
                "Faulty steering torque/angle sensor or EPS control module",
                "Blown high-amp EPS fuse (40A–80A)",
                "Low ATF/PS fluid or snapped belt (hydraulic steering)"
            ),
            possibleCausesHi = listOf(
                "कमज़ोर 12V बैटरी या अल्टरनेटर की कमी से EPS बंद होना",
                "स्टीयरिंग टॉर्क या एंगल सेंसर की खराबी",
                "इंजन बे का बड़ा EPS फ्यूज़ (40A–80A) उड़ना",
                "हाइड्रोलिक स्टीयरिंग ऑयल कम होना या बेल्ट टूटना"
            ),
            immediateActionEn = "Grip the steering wheel firmly with both hands, slow down smoothly, and pull over safely. Restarting once can sometimes reset temporary EPS glitches.",
            immediateActionHi = "दोनों हाथों से स्टीयरिंग मजबूती से पकड़ें, स्पीड कम करें और सुरक्षित जगह पर रुककर जांच करें।",
            driveabilitySummaryEn = "STOP & INSPECT — Steering can suddenly become very heavy.",
            driveabilitySummaryHi = "रुककर जांचें — स्टीयरिंग बहुत भारी हो सकता है।",
            troubleshootingSteps = listOf(
                "Restart the ignition after 30 seconds to check if EPS motor resets after low-voltage crank.",
                "Check battery voltage and the high-amp EPS fuse (typically 40A–80A) in the engine fuse box.",
                "For hydraulic systems, check power steering fluid reservoir level and belt condition.",
                "Scan EPS module for steering angle or torque sensor calibration faults."
            ),
            troubleshootingStepsHi = listOf(
                "गाड़ी को 30 सेकंड के लिए बंद करके दोबारा स्टार्ट करें (कभी-कभी लो-वोल्टेज ग्लिच रीसेट होता है)।",
                "बैटरी वोल्टेज और फ्यूज़ बॉक्स में 40A–80A EPS फ्यूज़ चेक करें।",
                "हाइड्रोलिक स्टीयरिंग में ऑयल रिजर्वॉयर का स्तर और बेल्ट देखें।",
                "EPS स्कैन कर टॉर्क या स्टीयरिंग एंगल सेंसर की जांच कराएं।"
            ),
            preventionTipsEn = listOf(
                "Avoid holding the steering wheel locked at full turn for more than 5 seconds.",
                "Replace weak batteries promptly before winter."
            ),
            preventionTipsHi = listOf(
                "स्टीयरिंग को पूरा एक तरफ घुमाकर 5 सेकंड से ज़्यादा न दबाए रखें।",
                "कमज़ोर बैटरी को समय पर बदलवाएं।"
            ),
            manufacturerNoteEn = "Yellow steering light usually indicates temporary calibration loss or minor fault; Red means total loss of steering assist.",
            manufacturerNoteHi = "पीला स्टीयरिंग आइकन कैलिब्रेशन या हल्के फॉल्ट का संकेत है, जबकि लाल आइकन का अर्थ पावर असिस्ट पूरी तरह बंद होना है।"
        ),
        CarWarningLight(
            id = "seatbelt",
            officialName = "Front Seat Belt Reminder Warning",
            englishName = "Seatbelt Unbuckled",
            hindiName = "सीटबेल्ट रिमाइंडर",
            shortTitle = "Seatbelt",
            category = WarningLightCategory.SEATBELT_SAFETY,
            severity = WarningLightSeverity.CRITICAL_RED,
            indicatorColor = WarningIndicatorColor.RED,
            warningLevel = WarningLevel.HIGH,
            symbolType = WarningSymbolType.WARNING,
            vehicleTypes = allCarsIncludingEv,
            iconColor = red,
            colorName = "Red",
            keywords = listOf("seatbelt", "buckle", "chime", "safety", "occupant"),
            meaningEn = "Driver or occupied passenger seat belt is not fastened, or heavy luggage on the passenger seat triggered the occupancy weight sensor.",
            meaningHi = "ड्राइवर या आगे की सीट पर बैठे यात्री ने सीटबेल्ट नहीं लगाई है (या सीट पर भारी सामान रखा है)।",
            whyAppearsEn = "Activated above ~15–20 km/h when buckle switch remains open while occupant weight sensor detects load.",
            whyAppearsHi = "15–20 किमी/घंटा से ऊपर चलने पर अगर सीट पर वज़न है और बकल लॉक नहीं है तो अलार्म व लाइट चालू हो जाती है।",
            possibleCausesEn = listOf(
                "Driver or front passenger seatbelt unbuckled",
                "Heavy bag or laptop triggering passenger seat weight sensor",
                "Damaged buckle microswitch or under-seat connector"
            ),
            possibleCausesHi = listOf(
                "ड्राइवर या आगे के यात्री द्वारा सीटबेल्ट न लगाना",
                "आगे की सीट पर भारी बैग या लैपटॉप रखा होना",
                "बकल स्विच या सीट के नीचे के तार में खराबी"
            ),
            immediateActionEn = "Buckle all occupied front seatbelts before driving. Airbags work safely only with buckled seatbelts.",
            immediateActionHi = "गाड़ी चलाने से पहले सभी सीटबेल्ट सही से लगाएं। भारी बैग आगे की सीट से हटाएं।",
            driveabilitySummaryEn = "BUCKLE BEFORE DRIVING — Required for airbag safety.",
            driveabilitySummaryHi = "चलाने से पहले बेल्ट लगाएं — एयरबैग सुरक्षा के लिए जरूरी।",
            troubleshootingSteps = listOf(
                "Ensure driver and front passenger seatbelts click securely into the buckle latch.",
                "Remove heavy bags or laptops from the front passenger seat.",
                "If light stays ON while buckled, inspect the buckle switch wire beneath the seat for damage or debris inside the latch."
            ),
            troubleshootingStepsHi = listOf(
                "सुनिश्चित करें कि ड्राइवर और यात्री की सीटबेल्ट 'क्लिक' आवाज के साथ लॉक हो।",
                "खाली यात्री सीट से भारी बैग/लैपटॉप हटाकर फुटवेल या बूट में रखें।",
                "बेल्ट लगाने पर भी लाइट जलती रहे तो बकल के अंदर की धूल साफ करें और नीचे का वायर देखें।"
            ),
            preventionTipsEn = listOf(
                "Never use fake seat-belt silencer clips — they disable safety coordination with airbags."
            ),
            preventionTipsHi = listOf(
                "कभी भी नकली सीटबेल्ट क्लिप (silencer) का उपयोग न करें — यह जानलेवा हो सकता है।"
            ),
            manufacturerNoteEn = "AIS-145 Indian safety norms mandate continuous audio-visual chimes above 15 km/h for front occupants.",
            manufacturerNoteHi = "भारतीय सुरक्षा नियमों (AIS-145) के अनुसार 15 किमी/घंटा से ऊपर लगातार बीप और लाइट अनिवार्य है।"
        ),
        CarWarningLight(
            id = "door_open",
            officialName = "Door / Bonnet / Tailgate Ajar Indicator",
            englishName = "Door / Tailgate Open",
            hindiName = "दरवाज़ा / डिक्की खुला",
            shortTitle = "Door Open",
            category = WarningLightCategory.SEATBELT_SAFETY,
            severity = WarningLightSeverity.CRITICAL_RED,
            indicatorColor = WarningIndicatorColor.RED,
            warningLevel = WarningLevel.HIGH,
            symbolType = WarningSymbolType.WARNING,
            vehicleTypes = allCarsIncludingEv,
            iconColor = red,
            colorName = "Red",
            keywords = listOf("door", "boot", "trunk", "hood", "latch", "ajar", "bonnet"),
            meaningEn = "One or more passenger doors, the boot/tailgate, or bonnet is not latched completely shut.",
            meaningHi = "गाड़ी का कोई दरवाज़ा, डिक्की (Boot) या बोनट पूरी तरह से बंद नहीं हुआ है।",
            whyAppearsEn = "Door jamb plunger or latch micro-switch remains open while ignition is ON.",
            whyAppearsHi = "इग्निशन ऑन होने पर किसी दरवाज़े, बोनट या डिक्की का लॉक सेंसर खुला होने पर यह लाइट दिखती है।",
            possibleCausesEn = listOf(
                "Partially closed door, boot lid, or engine hood",
                "Seatbelt buckle or cloth trapped in door latch",
                "Stuck or corroded door ajar micro-switch"
            ),
            possibleCausesHi = listOf(
                "कोई दरवाज़ा, डिक्की या बोनट हल्का खुला रहना",
                "दरवाज़े में सीटबेल्ट या कपड़ा फंसा होना",
                "दरवाज़े का डोर-स्विच जाम या खराब होना"
            ),
            immediateActionEn = "Stop briefly in a safe spot and firmly re-close all doors, trunk, and hood before continuing.",
            immediateActionHi = "सुरक्षित जगह पर रुककर सभी दरवाज़े, डिक्की और बोनट अच्छी तरह बंद करें।",
            driveabilitySummaryEn = "STOP & SHUT DOORS — Prevent door opening while moving.",
            driveabilitySummaryHi = "रुककर दरवाज़ा बंद करें — चलते समय खुलने का खतरा।",
            troubleshootingSteps = listOf(
                "Open and firmly shut each door, the rear tailgate, and the engine hood.",
                "Check for seatbelt webbing or floor mat edges trapped in the door striker.",
                "If light remains lit with all doors closed, clean or replace the faulty door jamb pin/micro-latch switch."
            ),
            troubleshootingStepsHi = listOf(
                "सभी चारों दरवाज़े, डिक्की और बोनट खोलकर मजबूती से बंद करें।",
                "देखें कि दरवाज़े के लॉक में सीटबेल्ट या रबर बीडिंग तो नहीं फंसी।",
                "फिर भी लाइट न बुझे तो डोर पिन स्विच या लैच माइक्रो-स्विच चेक कराएं।"
            ),
            preventionTipsEn = listOf(
                "Lubricate door latches lightly during periodic servicing."
            ),
            preventionTipsHi = listOf(
                "सर्विसिंग के समय डोर लैच पर हल्का लुब्रिकेंट लगवाएं।"
            ),
            manufacturerNoteEn = "Modern MID clusters highlight the exact door/bonnet/boot open on the car diagram.",
            manufacturerNoteHi = "आधुनिक डिजिटल मीटर में स्पष्ट दिखता है कि कौन-सा दरवाज़ा या बोनट खुला है।"
        ),

        // ==================== YELLOW / AMBER (WARNING) ====================
        CarWarningLight(
            id = "check_engine_mil",
            officialName = "Malfunction Indicator Lamp (MIL / OBD-II)",
            englishName = "Check Engine / MIL",
            hindiName = "चेक इंजन लाइट (MIL)",
            shortTitle = "Check Engine",
            category = WarningLightCategory.ENGINE_MECHANICAL,
            severity = WarningLightSeverity.WARNING_YELLOW,
            indicatorColor = WarningIndicatorColor.YELLOW,
            warningLevel = WarningLevel.HIGH,
            symbolType = WarningSymbolType.WARNING,
            vehicleTypes = allIceVehicles + VehicleApplicability.JCB_MACHINERY,
            iconColor = yellow,
            colorName = "Yellow",
            keywords = listOf("check engine", "mil", "obd", "sensor", "misfire", "emissions", "p0420", "ecu", "cel"),
            meaningEn = "Engine Control Unit (ECU) detected a fault in fuel injection, ignition, turbo boost, EGR, or emissions sensors. If FLASHING, severe engine misfire is occurring.",
            meaningHi = "इंजन ECU ने किसी सेंसर (ऑक्सीजन, MAF, EGR, टर्बो या इग्निशन) में गड़बड़ी पकड़ी है। अगर लाइट ब्लिंक (झपक) रही है तो गंभीर मिसफायर हो रहा है।",
            whyAppearsEn = "Triggered whenever Engine Control Module logs an emissions or powertrain Diagnostic Trouble Code (P-code) across two drive cycles or critical misfire.",
            whyAppearsHi = "इंजन कंट्रोल मॉड्यूल (ECM) में कोई भी P-कोड या उत्सर्जन (emission) संबंधी त्रुटि रिकॉर्ड होने पर MIL लाइट जलती है।",
            possibleCausesEn = listOf(
                "Faulty Oxygen (O2), MAF, MAP, or Crank/Cam position sensor",
                "Ignition coil or spark plug misfire (causes flashing MIL)",
                "Turbo boost leak, clogged EGR valve, or catalytic converter inefficiency",
                "Loose fuel cap causing EVAP purge leak"
            ),
            possibleCausesHi = listOf(
                "ऑक्सीजन (O2), MAF, MAP या क्रैंक सेंसर की खराबी",
                "स्पार्क प्लग या इग्निशन कॉइल मिसफायर (लाइट ब्लिंक होती है)",
                "टर्बो होज़ लीक, EGR जाम या कैटेलिटिक कन्वर्टर समस्या",
                "फ्यूल टैंक का ढक्कन ढीला रहना"
            ),
            immediateActionEn = "If steady yellow, drive gently to a workshop for OBD-II scanning. If FLASHING rapidly, reduce speed immediately and stop to prevent catalytic converter damage.",
            immediateActionHi = "अगर लाइट लगातार जल रही है तो आराम से चलाकर OBD-II स्कैन कराएं। अगर लाइट ब्लिंक कर रही है तो तुरंत स्पीड कम करके गाड़ी रोकें।",
            driveabilitySummaryEn = "Steady: INSPECT SOON • Flashing: STOP & DO NOT REV ENGINE.",
            driveabilitySummaryHi = "लगातार पीली: जल्द स्कैन कराएं • ब्लिंक कर रही हो: तुरंत रोकें।",
            troubleshootingSteps = listOf(
                "Check if the fuel tank cap is loose or unsealed (a common EVAP leak trigger).",
                "Notice symptoms: rough idle, black smoke, loss of power, or sluggish pickup.",
                "Connect an OBD-II scanner (or use TVA Fault Decoder tab) to read P-codes (e.g., P0299, P0300, P0400).",
                "Inspect air filter, spark plugs/coils, MAF sensor plug, and intercooler/vacuum hoses."
            ),
            troubleshootingStepsHi = listOf(
                "सबसे पहले जांचें कि फ्यूल टैंक का ढक्कन कसकर बंद है या नहीं।",
                "गाड़ी के लक्षण देखें: झटके लगना, पिकअप कम होना या काला धुआं आना।",
                "OBD-II स्कैनर लगाकर कोड पढ़ें और ऐप के DTC Decoder में उसका समाधान देखें।",
                "एयर फ़िल्टर, स्पार्क प्लग/कॉइल, MAF सेंसर कपलर और टर्बो पाइप जांचें।"
            ),
            preventionTipsEn = listOf(
                "Use clean, quality fuel and replace air & fuel filters on time.",
                "Never wash the engine bay directly with high-pressure water."
            ),
            preventionTipsHi = listOf(
                "साफ ईंधन डलवाएं और एयर/फ्यूल फ़िल्टर समय पर बदलें।",
                "इंजन के ऊपर तेज़ प्रेशर के पानी से धुलाई न करें।"
            ),
            manufacturerNoteEn = "BS6 / Stage V vehicles have a separate OBD/MIL icon and Spanner/Wrench maintenance icon on many clusters.",
            manufacturerNoteHi = "BS6 और Stage V वाहनों में चेक इंजन के साथ कभी-कभी पाना (Spanner) आइकन भी दिखता है।"
        ),
        CarWarningLight(
            id = "abs",
            officialName = "Anti-Lock Braking System (ABS) Malfunction Lamp",
            englishName = "ABS (Anti-Lock Braking)",
            hindiName = "ABS एंटी-लॉक ब्रेक",
            shortTitle = "ABS",
            category = WarningLightCategory.BRAKES_ABS,
            severity = WarningLightSeverity.WARNING_YELLOW,
            indicatorColor = WarningIndicatorColor.YELLOW,
            warningLevel = WarningLevel.HIGH,
            symbolType = WarningSymbolType.WARNING,
            vehicleTypes = allCarsIncludingEv,
            iconColor = yellow,
            colorName = "Yellow",
            keywords = listOf("abs", "wheel speed", "sensor", "skid", "c0035", "anti-lock"),
            meaningEn = "The Anti-Lock Braking System has disabled due to a faulty wheel speed sensor, tone ring dirt, or ABS pump fault. Standard brakes still work, but wheels may lock during panic braking.",
            meaningHi = "ABS सिस्टम में खराबी आई है (अक्सर व्हील स्पीड सेंसर या वायरिंग के कारण)। सामान्य ब्रेक काम करेंगे, लेकिन तेज़ ब्रेक लगाने पर पहिए फिसल सकते हैं।",
            whyAppearsEn = "ABS module disables anti-lock modulation when wheel speed signal drops out, voltage dips, or pump solenoid fails self-check.",
            whyAppearsHi = "किसी पहिए के ABS स्पीड सेंसर का सिग्नल कटने, तार चूहों द्वारा काटने या ABS पंप फ्यूज़ खराब होने पर यह लाइट जलती है।",
            possibleCausesEn = listOf(
                "Cut or damaged wheel speed sensor wire (often chewed by rodents)",
                "Mud or magnetic iron dust coating the wheel speed sensor/tone ring",
                "Faulty ABS hydraulic modulator or blown ABS fuse",
                "Low battery voltage during cranking"
            ),
            possibleCausesHi = listOf(
                "व्हील स्पीड सेंसर का तार कटना या चूहों द्वारा कुतरना",
                "पहिए के सेंसर या टोन-रिंग पर कीचड़/लोहे का बुरादा जमना",
                "ABS पंप मॉड्यूलेटर या ABS फ्यूज़ की खराबी",
                "कमज़ोर बैटरी से वोल्टेज ड्रॉप होना"
            ),
            immediateActionEn = "Normal braking remains active. Increase following distance, avoid sudden hard braking on wet roads, and visit a mechanic soon.",
            immediateActionHi = "सामान्य ब्रेक काम कर रहे हैं, लेकिन गीली सड़क पर अचानक तेज़ ब्रेक न लगाएं और जल्द ही ABS सेंसर चेक कराएं।",
            driveabilitySummaryEn = "DRIVE CAREFULLY — Standard brakes work; ABS is disabled.",
            driveabilitySummaryHi = "सावधानी से चलाएं — सामान्य ब्रेक काम कर रहे हैं, ABS बंद है।",
            troubleshootingSteps = listOf(
                "Scan the ABS module for wheel speed sensor codes (e.g., C0035 Left Front Wheel Speed Sensor).",
                "Inspect behind each wheel hub for cut sensor wires (often chewed by rodents or rubbed by tires).",
                "Clean mud, iron filings, and brake dust from magnetic wheel speed sensors and tone rings.",
                "Check ABS pump fuses and battery charging voltage (low voltage triggers false ABS lights)."
            ),
            troubleshootingStepsHi = listOf(
                "ABS मॉड्यूल स्कैन कर किस पहिए का कोड (जैसे C0035) आ रहा है पता करें।",
                "हर पहिए के पीछे जाकर ABS सेंसर के तार की जांच करें।",
                "मैग्नेटिक सेंसर और व्हील हब रिंग से कीचड़ व गंदगी साफ करें।",
                "ABS फ्यूज़ और बैटरी वोल्टेज की जांच करें।"
            ),
            preventionTipsEn = listOf(
                "Clean mud from wheel arches after off-roading or monsoon driving.",
                "Use rodent-repellent spray if parked near drains."
            ),
            preventionTipsHi = listOf(
                "कीचड़ में चलाने के बाद पहियों के अंदर की सफाई करवाएं।",
                "पार्किंग में चूहों से वायरिंग बचाने का उपाय रखें।"
            ),
            manufacturerNoteEn = "If BOTH the Yellow ABS light and Red Brake (!) light glow together, EBD is off — stop driving immediately.",
            manufacturerNoteHi = "यदि पीली ABS और लाल Brake (!) लाइट दोनों एक साथ जलें तो गाड़ी तुरंत रोकें।"
        ),
        CarWarningLight(
            id = "tpms",
            officialName = "Tyre Pressure Monitoring System (TPMS) Low Pressure Warning",
            englishName = "Tire Pressure / TPMS",
            hindiName = "टायर प्रेशर कम (TPMS)",
            shortTitle = "Tire Pressure",
            category = WarningLightCategory.TYRE_TPMS,
            severity = WarningLightSeverity.WARNING_YELLOW,
            indicatorColor = WarningIndicatorColor.YELLOW,
            warningLevel = WarningLevel.MEDIUM,
            symbolType = WarningSymbolType.WARNING,
            vehicleTypes = allCarsIncludingEv,
            iconColor = yellow,
            colorName = "Yellow",
            keywords = listOf("tpms", "tire", "tyre", "pressure", "puncture", "air", "psi"),
            meaningEn = "One or more tires have significantly low air pressure (or a flat/puncture), or a wheel TPMS sensor battery has died.",
            meaningHi = "किसी एक या अधिक टायर में हवा का दबाव कम हो गया है (पंक्चर की संभावना) या टायर प्रेशर बहुत नीचे है।",
            whyAppearsEn = "Direct valve-stem TPMS sensors or indirect ABS wheel-circumference logic detected a 20–25% pressure drop.",
            whyAppearsHi = "जब किसी टायर की हवा निर्धारित PSI से 20–25% कम हो जाती है या पंक्चर होता है तब TPMS यह संकेत देता है।",
            possibleCausesEn = listOf(
                "Slow puncture from nail, screw, or leaking valve stem",
                "Natural seasonal pressure drop during cold weather",
                "Recently swapped spare tyre without TPMS sensor"
            ),
            possibleCausesHi = listOf(
                "कील/पेंच से धीमा पंक्चर या वॉल्व नोजल से लीक",
                "सर्दियों में हवा का दबाव कम होना",
                "बिना TPMS सेंसर वाला स्टेपनी टायर लगाना"
            ),
            immediateActionEn = "Pull over safely and visually inspect all four tires for a nail, sidewall cut, or sagging flat before driving at highway speed.",
            immediateActionHi = "सुरक्षित जगह रुककर चारों टायर देखें कि कहीं हवा कम या पंक्चर तो नहीं है। तुरंत हवा भरवाएं।",
            driveabilitySummaryEn = "CHECK TYRES PROMPTLY — Inflate or repair puncture.",
            driveabilitySummaryHi = "जल्द टायर जांचें — हवा भरवाएं या पंक्चर ठीक कराएं।",
            troubleshootingSteps = listOf(
                "Check cold tire pressures using a reliable gauge against the door-pillar PSI placard (typically 32–35 PSI).",
                "Inspect treads and sidewalls for nails, screws, or slow valve-stem leaks.",
                "Inflate all tires (including the spare if equipped with TPMS) to recommended PSI.",
                "Drive 10–15 minutes or press the TPMS Reset button in cluster/infotainment to clear the warning."
            ),
            troubleshootingStepsHi = listOf(
                "दरवाज़े के पिलर पर लिखे सही PSI के अनुसार चारों टायर की ठंडी हवा जांचें।",
                "टायर के ट्रेड व साइडवॉल में कील या कटाव चेक करें।",
                "सभी टायरों (और सेंसर वाली स्टेपनी) में सही हवा भरवाएं।",
                "10–15 मिनट चलाएं या मीटर में TPMS Reset दबाएं।"
            ),
            preventionTipsEn = listOf(
                "Check tyre pressure every 15 days and keep a portable 12V inflator in the boot."
            ),
            preventionTipsHi = listOf(
                "हर 15 दिन में हवा चेक कराएं और गाड़ी में छोटा 12V एयर पंप रखें।"
            ),
            manufacturerNoteEn = "Solid TPMS = low tyre pressure; Flashing TPMS for 60–90 seconds then solid = TPMS sensor/receiver fault.",
            manufacturerNoteHi = "लगातार जलती लाइट = हवा कम है; पहले झपक कर फिर स्थिर जलना = TPMS सेंसर में फॉल्ट।"
        ),
        CarWarningLight(
            id = "dpf_filter",
            officialName = "Diesel Particulate Filter (DPF) Soot Accumulation Warning",
            englishName = "DPF (Diesel Particulate Filter)",
            hindiName = "DPF फ़िल्टर चोक (डीज़ल)",
            shortTitle = "DPF Filter",
            category = WarningLightCategory.DIESEL_DPF,
            severity = WarningLightSeverity.WARNING_YELLOW,
            indicatorColor = WarningIndicatorColor.YELLOW,
            warningLevel = WarningLevel.HIGH,
            symbolType = WarningSymbolType.WARNING,
            vehicleTypes = listOf(VehicleApplicability.DIESEL, VehicleApplicability.JCB_MACHINERY),
            iconColor = yellow,
            colorName = "Yellow",
            keywords = listOf("dpf", "soot", "regeneration", "diesel", "bs6", "exhaust", "regen", "spn 3251", "p2463"),
            meaningEn = "The Diesel Particulate Filter (BS6/Euro 6) is clogged with exhaust soot from frequent short city trips and needs high-temperature regeneration.",
            meaningHi = "डीज़ल गाड़ी का DPF फ़िल्टर कार्बन (कालिख) से भर गया है। छोटी दूरी और कम स्पीड पर बार-बार चलाने से ऐसा होता है।",
            whyAppearsEn = "Differential pressure sensor detects excessive exhaust back-pressure as soot load exceeds 70–85%.",
            whyAppearsHi = "कम स्पीड व छोटे सफर के कारण एग्जॉस्ट की कालिख नहीं जल पाती और DPF सेंसर चोक होने की चेतावनी देता है।",
            possibleCausesEn = listOf(
                "Frequent bumper-to-bumper city trips without highway regen",
                "Aborted automatic DPF regenerations (turning engine off too early)",
                "Faulty DPF differential pressure sensor or cracked silicone hoses",
                "Low-grade diesel or wrong non-low-SAPS engine oil"
            ),
            possibleCausesHi = listOf(
                "केवल शहर के ट्रैफिक व छोटी दूरी पर बार-बार चलाना",
                "ऑटो रेजेनरेशन के बीच में ही इंजन बंद कर देना",
                "DPF प्रेशर सेंसर या उसके रबर पाइप फटना",
                "खराब क्वालिटी का डीज़ल या गलत ग्रेड का इंजन ऑयल"
            ),
            immediateActionEn = "Do not ignore — if soot exceeds threshold, the ECU will enter limp mode. Perform a safe highway regen drive if steady yellow.",
            immediateActionHi = "इसे नज़रअंदाज़ न करें, वरना गाड़ी लिम्प-मोड (स्पीड लॉक) में जा सकती है। सुरक्षित हाईवे पर रेजेनरेशन ड्राइव करें।",
            driveabilitySummaryEn = "PERFORM REGEN DRIVE SOON — Prevent limp mode.",
            driveabilitySummaryHi = "जल्द रेजेनरेशन ड्राइव करें — वरना स्पीड लॉक हो सकती है।",
            troubleshootingSteps = listOf(
                "Check fuel level (>1/4 tank) and drive steadily at 60–80 km/h in 4th/5th gear (2,000–2,500 RPM) for 20–30 minutes.",
                "For parked BS6 vehicles with a manual DPF Regen button, park outdoors away from dry grass and trigger stationary regen.",
                "If light flashes alongside Check Engine, inspect differential pressure sensor hoses (SPN-3251 / P2463) and run forced scanner regen."
            ),
            troubleshootingStepsHi = listOf(
                "टैंक में 1/4 से ज़्यादा डीज़ल रखें और 4th/5th गियर में 60–80 किमी/घंटा (2,000–2,500 RPM) पर 20–30 मिनट लगातार चलाएं।",
                "अगर गाड़ी या JCB में मैनुअल DPF Regen बटन है, तो खुले मैदान में पार्क कर स्टेशनरी रीजेन चालू करें।",
                "यदि चेक इंजन लाइट भी साथ जले तो प्रेशर सेंसर पाइप चेक कर स्कैनर से फ़ोर्स्ड रीजेन करवाएं।"
            ),
            preventionTipsEn = listOf(
                "Always use BS6 low-SAPS (ACEA C3/C5) engine oil.",
                "Take diesel BS6 cars onto open highway at least once every 2 weeks."
            ),
            preventionTipsHi = listOf(
                "हमेशा BS6 Low-SAPS (ACEA C3/C5) इंजन ऑयल ही डलवाएं।",
                "हर 15 दिन में एक बार 20 मिनट हाईवे ड्राइव जरूर करें।"
            ),
            manufacturerNoteEn = "BS6 Tata, Mahindra, Maruti, Hyundai & JCB Stage V machines require parked/active regen when soot hits Level 2.",
            manufacturerNoteHi = "BS6 कारों व JCB Stage V में सूट लेवल बढ़ने पर डैशबोर्ड पर 'Regen Required' संदेश भी आता है।"
        ),
        CarWarningLight(
            id = "glow_plug",
            officialName = "Diesel Glow Plug / Pre-Heat Indicator",
            englishName = "Glow Plug Pre-Heat (Diesel)",
            hindiName = "ग्लो प्लग प्री-हीट (डीज़ल)",
            shortTitle = "Glow Plug",
            category = WarningLightCategory.DIESEL_DPF,
            severity = WarningLightSeverity.WARNING_YELLOW,
            indicatorColor = WarningIndicatorColor.YELLOW,
            warningLevel = WarningLevel.MEDIUM,
            symbolType = WarningSymbolType.STATUS,
            vehicleTypes = listOf(VehicleApplicability.DIESEL, VehicleApplicability.JCB_MACHINERY),
            iconColor = yellow,
            colorName = "Yellow",
            keywords = listOf("glow plug", "diesel", "preheat", "coil", "cold start", "heater"),
            meaningEn = "On key-on, indicates diesel combustion chambers are warming up (normal for 2–5 seconds). If FLASHING while driving, indicates a failed glow plug or diesel injection/ECU fault.",
            meaningHi = "चाबी ऑन करने पर 2–5 सेकंड जलना सामान्य है (इंजन गर्म हो रहा है)। अगर चलते समय यह लाइट ब्लिंक करे, तो ग्लो प्लग या डीज़ल इंजेक्शन सिस्टम में फॉल्ट है।",
            whyAppearsEn = "Glow plug relay warms cylinders before cranking; flashing during driving signals glow circuit open or diesel powertrain fault (often paired on VW/Skoda/Tata).",
            whyAppearsHi = "सर्दियों में डीज़ल स्टार्ट करने के लिए सिलेंडर गर्म होने पर कुछ सेकंड दिखती है; चलते समय ब्लिंक होना हीटर प्लग या फ्यूल रेल फॉल्ट बताता है।",
            possibleCausesEn = listOf(
                "Normal pre-heating cycle during ignition ON",
                "One or more burned-out glow plugs",
                "Faulty glow plug relay or blown strip fuse",
                "Secondary ECU powertrain fault (on European diesels)"
            ),
            possibleCausesHi = listOf(
                "चाबी ऑन करने पर सामान्य प्री-हीटिंग",
                "एक या अधिक ग्लो प्लग फ्यूज़/खराब होना",
                "ग्लो प्लग रिले या फ्यूज़ खराब होना",
                "VW/Skoda/Tata में डीज़ल इंजेक्शन या EGR फॉल्ट"
            ),
            immediateActionEn = "Wait for the coil light to turn OFF before cranking on cold mornings. If blinking while driving, schedule diagnostic check soon.",
            immediateActionHi = "सुबह स्टार्ट करने से पहले लाइट बंद होने का इंतज़ार करें। अगर चलते समय ब्लिंक करे तो मैकेनिक को दिखाएं।",
            driveabilitySummaryEn = "Steady at key-on: WAIT 3 SEC • Blinking driving: CHECK SOON.",
            driveabilitySummaryHi = "स्टार्ट से पहले: 3 सेकंड रुकें • चलते में ब्लिंक: जल्द जांच कराएं।",
            troubleshootingSteps = listOf(
                "Turn key to ON (not Start) and wait 3–5 seconds until coil indicator extinguishes before cranking.",
                "If flashing during driving, scan ECU for glow plug circuit (P0671–P0674) or fuel rail pressure faults.",
                "Test resistance of each glow plug (healthy plug is typically 0.5–2.0 Ohms) and check the glow plug relay."
            ),
            troubleshootingStepsHi = listOf(
                "चाबी ON करके लाइट बुझने तक 3–5 सेकंड इंतज़ार करें, फिर सेल्फ मारें।",
                "चलते में ब्लिंक हो तो स्कैनर से P0671–P0674 या फ्यूल रेल प्रेशर कोड पढ़ें।",
                "प्रत्येक ग्लो प्लग का रेजिस्टेंस (0.5–2.0 Ohm होना चाहिए) और रिले जांचें।"
            ),
            preventionTipsEn = listOf(
                "Never crank a cold diesel engine immediately without letting glow plugs cycle."
            ),
            preventionTipsHi = listOf(
                "ठंडे डीज़ल इंजन को बिना प्री-हीट लाइट बुझे तुरंत क्रैंक न करें।"
            ),
            manufacturerNoteEn = "On VW/Skoda/Audi cars, a flashing coil lamp also acts as a diesel limp-mode warning for turbo/EGR/rail faults.",
            manufacturerNoteHi = "VW/Skoda गाड़ियों में यह कॉइल लाइट टर्बो, EGR या ब्रेक-स्विच फॉल्ट पर भी ब्लिंक करती है।"
        ),
        CarWarningLight(
            id = "low_fuel",
            officialName = "Low Fuel Reserve Warning Indicator",
            englishName = "Low Fuel Level",
            hindiName = "फ्यूल कम है (रिज़र्व)",
            shortTitle = "Low Fuel",
            category = WarningLightCategory.FUEL_SYSTEM,
            severity = WarningLightSeverity.WARNING_YELLOW,
            indicatorColor = WarningIndicatorColor.YELLOW,
            warningLevel = WarningLevel.MEDIUM,
            symbolType = WarningSymbolType.WARNING,
            vehicleTypes = allIceVehicles + VehicleApplicability.JCB_MACHINERY,
            iconColor = yellow,
            colorName = "Yellow",
            keywords = listOf("fuel", "petrol", "diesel", "reserve", "empty", "pump", "cng"),
            meaningEn = "Fuel tank has entered reserve capacity (usually 5–8 liters remaining, ~50–80 km range). Running dry can overheat the in-tank fuel pump or air-lock diesel injectors.",
            meaningHi = "टैंक में पेट्रोल/डीज़ल बहुत कम बचा है (रिज़र्व)। टैंक पूरा खाली होने पर फ्यूल पंप खराब हो सकता है या डीज़ल लाइन में हवा भर सकती है।",
            whyAppearsEn = "Tank float sender dropped below ~12–15% fuel reserve threshold.",
            whyAppearsHi = "फ्यूल टैंक का फ्लोट सेंसर रिज़र्व स्तर (~12–15%) से नीचे आने पर यह लाइट जलाता है।",
            possibleCausesEn = listOf(
                "Fuel level below reserve threshold",
                "Faulty fuel gauge float sender or corroded tank wiring (if tank is full)"
            ),
            possibleCausesHi = listOf(
                "टैंक में ईंधन रिज़र्व से कम होना",
                "टैंक फुल होने पर भी जले तो फ्यूल फ्लोट सेंसर की खराबी"
            ),
            immediateActionEn = "Refuel at the nearest petrol/diesel station promptly. Avoid hard cornering or steep climbs while near empty.",
            immediateActionHi = "जल्द से जल्द नजदीकी पेट्रोल पंप पर ईंधन भरवाएं। टैंक पूरी तरह खाली न होने दें।",
            driveabilitySummaryEn = "REFUEL SOON — Do not run tank completely dry.",
            driveabilitySummaryHi = "जल्द ईंधन भरवाएं — टैंक पूरा खाली न होने दें।",
            troubleshootingSteps = listOf(
                "Refill with clean, correct fuel type (verify Petrol vs Diesel nozzle).",
                "If warning persists even with a full tank, check the fuel tank float/level sender unit and cluster wiring.",
                "If a diesel engine ran completely dry, prime the fuel filter hand-bulb/electric pump before cranking."
            ),
            troubleshootingStepsHi = listOf(
                "सही ईंधन (पेट्रोल/डीज़ल नोजल जांच कर) भरवाएं।",
                "फुल टैंक के बाद भी लाइट न बुझे तो फ्यूल टैंक फ्लोट यूनिट की जांच कराएं।",
                "अगर डीज़ल पूरा सूख जाए तो सेल्फ मारने से पहले हैंड-प्राइमर पंप से हवा निकालें।"
            ),
            preventionTipsEn = listOf(
                "Refuel before reaching 1/4 tank to keep the submerged fuel pump cool and avoid tank sediment."
            ),
            preventionTipsHi = listOf(
                "हमेशा 1/4 टैंक होने पर ईंधन भरवाएं ताकि टैंक का कचरा पंप में न जाए।"
            ),
            manufacturerNoteEn = "The little triangle arrow next to the pump icon points to which side of the vehicle your fuel filler cap is located.",
            manufacturerNoteHi = "फ्यूल पंप आइकन के पास बना छोटा त्रिकोण तीर बताता है कि गाड़ी का फ्यूल ढक्कन किस तरफ है।"
        ),
        CarWarningLight(
            id = "water_in_fuel",
            officialName = "Water-in-Fuel Separator Warning Lamp",
            englishName = "Water in Fuel Filter (Sedimenter)",
            hindiName = "डीज़ल फ़िल्टर में पानी",
            shortTitle = "Water in Fuel",
            category = WarningLightCategory.FUEL_SYSTEM,
            severity = WarningLightSeverity.WARNING_YELLOW,
            indicatorColor = WarningIndicatorColor.YELLOW,
            warningLevel = WarningLevel.HIGH,
            symbolType = WarningSymbolType.WARNING,
            vehicleTypes = listOf(VehicleApplicability.DIESEL, VehicleApplicability.JCB_MACHINERY),
            iconColor = yellow,
            colorName = "Yellow",
            keywords = listOf("water", "fuel", "sedimenter", "diesel", "filter", "injector", "crdi"),
            meaningEn = "Water condensation or contaminated fuel has accumulated inside the diesel fuel filter/water separator. Water reaching high-pressure CRDi injectors causes instant rust and seizure.",
            meaningHi = "डीज़ल फ़िल्टर में पानी जमा हो गया है। अगर यह पानी CRDi इंजेक्टर या पंप तक गया तो बहुत महंगा नुकसान हो सकता है।",
            whyAppearsEn = "Conductivity sensor at the bottom of the diesel sedimenter bowl detects separated water instead of non-conductive diesel.",
            whyAppearsHi = "डीज़ल फ़िल्टर के निचले हिस्से में पानी की मात्रा बढ़ने पर सेडिमेंटर सेंसर यह अलर्ट देता है।",
            possibleCausesEn = listOf(
                "Water-contaminated diesel from fuel station or underground tank rain seepage",
                "Condensation inside partially empty fuel tank",
                "Faulty sedimenter water sensor plug"
            ),
            possibleCausesHi = listOf(
                "पेट्रोल पंप से पानी मिला हुआ डीज़ल भर जाना",
                "खाली टैंक में नमी से पानी बनना",
                "सेडिमेंटर सेंसर कपलर की खराबी"
            ),
            immediateActionEn = "Avoid high RPMs and drain the fuel filter water sedimenter at the earliest safe stop.",
            immediateActionHi = "तेज़ रेस न दें और जल्द से जल्द डीज़ल फ़िल्टर के नीचे लगे ड्रेन वाल्व से पानी निकलवाएं।",
            driveabilitySummaryEn = "DRAIN SEDIMENTER SOON — Protect CRDi injectors.",
            driveabilitySummaryHi = "जल्द फ़िल्टर से पानी निकालें — इंजेक्टर बचाएं।",
            troubleshootingSteps = listOf(
                "Locate the diesel fuel filter assembly under the hood or chassis rail.",
                "Place a clear catch cup below and unscrew the bottom white/black water drain knob 2–3 turns.",
                "Drain until clean pure diesel flows (zero water droplets), tighten securely, and pump primer until firm.",
                "If light keeps returning, replace the fuel filter and avoid suspect fuel stations."
            ),
            troubleshootingStepsHi = listOf(
                "बोनट के अंदर या चेसिस पर डीज़ल फ़िल्टर असेंबली देखें।",
                "नीचे साफ कप रखकर ड्रेन नॉब को 2–3 बार घुमाकर पानी बाहर निकालें।",
                "जब शुद्ध साफ डीज़ल आने लगे तो नॉब कस दें और प्राइमर पंप दबाकर हार्ड करें।",
                "बार-बार लाइट आए तो डीज़ल फ़िल्टर बदलवाएं।"
            ),
            preventionTipsEn = listOf(
                "Drain JCB / tractor sedimenter bowls weekly and refuel only at high-turnover pumps."
            ),
            preventionTipsHi = listOf(
                "JCB व ट्रैक्टर के वाटर सेपरेटर का पानी हर हफ्ते ड्रेन करें।"
            ),
            manufacturerNoteEn = "Very common in Mahindra Scorpio/Bolero, Tata Safari/Harrier, Toyota Innova/Fortuner, and JCB EcoMAX engines.",
            manufacturerNoteHi = "Mahindra, Tata, Toyota और JCB डीज़ल इंजनों में मानसून के समय यह चेतावनी अक्सर आती है।"
        ),
        CarWarningLight(
            id = "traction_esp",
            officialName = "Electronic Stability Control (ESC / ESP / TCS) Indicator",
            englishName = "Traction Control / ESP",
            hindiName = "ट्रैक्शन कंट्रोल / ESP",
            shortTitle = "Traction / ESP",
            category = WarningLightCategory.STABILITY_TRACTION,
            severity = WarningLightSeverity.WARNING_YELLOW,
            indicatorColor = WarningIndicatorColor.YELLOW,
            warningLevel = WarningLevel.MEDIUM,
            symbolType = WarningSymbolType.WARNING,
            vehicleTypes = allCarsIncludingEv,
            iconColor = yellow,
            colorName = "Yellow",
            keywords = listOf("esp", "esc", "traction", "skid", "slip", "tcs", "vsc"),
            meaningEn = "Flashing briefly means ESP/Traction Control is actively preventing wheel slip on gravel, mud, or wet roads. Staying SOLID means ESP is turned off or has a sensor fault.",
            meaningHi = "अगर झपक रही है तो फिसलन में सिस्टम पहियों को संभाल रहा है। अगर लगातार जल रही है तो ESP बंद है या सेंसर में खराबी है।",
            whyAppearsEn = "Flashes when wheel-speed/yaw sensors command selective wheel braking; stays solid on Steering Angle Sensor (SAS) or ABS sensor error.",
            whyAppearsHi = "फिसलन वाली सड़क पर पहिया स्लिप होने पर यह झपकती है; स्टेयरिंग एंगल सेंसर या व्हील सेंसर फॉल्ट पर लगातार जलती है।",
            possibleCausesEn = listOf(
                "Normal traction intervention on wet, muddy, or gravel road (flashing)",
                "Uncalibrated Steering Angle Sensor (SAS) after wheel alignment or battery disconnect",
                "Faulty wheel speed sensor or mismatched spare tyre diameter"
            ),
            possibleCausesHi = listOf(
                "गीली या कच्ची सड़क पर ट्रैक्शन कंट्रोल का सक्रिय होना (ब्लिंक)",
                "व्हील अलाइनमेंट या बैटरी हटने के बाद SAS कैलिब्रेशन बिगड़ना",
                "व्हील स्पीड सेंसर की खराबी या छोटे आकार की स्टेपनी"
            ),
            immediateActionEn = "Reduce throttle on slippery surfaces. If solid, verify the 'ESP OFF' dashboard switch wasn't pressed accidentally.",
            immediateActionHi = "गीली या कच्ची सड़क पर स्पीड कम रखें। जांच करें कि 'ESP OFF' बटन गलती से तो नहीं दबा है।",
            driveabilitySummaryEn = "Flashing: NORMAL ACTIVE GRIP • Solid: DRIVE CAREFULLY & CHECK.",
            driveabilitySummaryHi = "ब्लिंक: सामान्य सक्रिय नियंत्रण • स्थिर: सावधानी से चलाएं व जांचें।",
            troubleshootingSteps = listOf(
                "Press the Traction/ESP button on the dashboard/console to ensure it wasn't manually toggled OFF.",
                "Check tire sizes and pressures — mismatched spare tires confuse wheel speed comparisons.",
                "Scan ABS/ESP module for steering angle sensor (SAS) or wheel speed sensor faults."
            ),
            troubleshootingStepsHi = listOf(
                "डैशबोर्ड पर 'ESP OFF' बटन दबाकर देखें कि कहीं गलती से सिस्टम बंद तो नहीं हुआ।",
                "चारों टायरों की हवा व साइज की समानता जांचें।",
                "ABS/ESP स्कैन कर स्टेयरिंग एंगल और व्हील सेंसर की जांच कराएं।"
            ),
            preventionTipsEn = listOf(
                "Re-calibrate Steering Angle Sensor after suspension repairs or wheel alignment."
            ),
            preventionTipsHi = listOf(
                "सस्पेंशन या व्हील अलाइनमेंट के बाद स्टीयरिंग एंगल सेंसर कैलिब्रेट कराएं।"
            ),
            manufacturerNoteEn = "Called ESP (Hyundai/VW/Tata), VSC (Toyota), ESC (Maruti/Mahindra), or TCS across OEMs.",
            manufacturerNoteHi = "कंपनी के अनुसार इसे ESP, ESC, VSC या TCS नाम से जाना जाता है।"
        ),
        CarWarningLight(
            id = "washer_fluid",
            officialName = "Windshield Washer Fluid Low Warning",
            englishName = "Windshield Washer Fluid Low",
            hindiName = "वाइपर वॉशर पानी कम",
            shortTitle = "Washer Fluid",
            category = WarningLightCategory.LIGHTS_INDICATORS,
            severity = WarningLightSeverity.WARNING_YELLOW,
            indicatorColor = WarningIndicatorColor.YELLOW,
            warningLevel = WarningLevel.MEDIUM,
            symbolType = WarningSymbolType.WARNING,
            vehicleTypes = allCarsIncludingEv + VehicleApplicability.JCB_MACHINERY,
            iconColor = yellow,
            colorName = "Yellow",
            keywords = listOf("washer", "wiper", "windshield", "fluid", "water", "spray"),
            meaningEn = "The windshield washer reservoir tank is nearly empty. Mud or bug splatter on the highway could impair visibility.",
            meaningHi = "विंडशील्ड वाइपर के वॉशर टैंक में पानी/लिक्विड कम हो गया है।",
            whyAppearsEn = "Float switch inside the washer fluid bottle signals low reserve level.",
            whyAppearsHi = "वॉशर बोतल के अंदर लगा फ्लोट सेंसर पानी खत्म होने पर यह अलर्ट देता है।",
            possibleCausesEn = listOf(
                "Empty washer fluid reservoir",
                "Cracked washer bottle or leaking pump grommet",
                "Stuck level sensor float"
            ),
            possibleCausesHi = listOf(
                "वॉशर टैंक में पानी समाप्त होना",
                "बोतल में दरार या मोटर सील से रिसाव",
                "लेवल सेंसर फ्लोट अटकना"
            ),
            immediateActionEn = "Safe to continue driving, but refill the washer tank before highway or monsoon driving.",
            immediateActionHi = "गाड़ी चलाना सुरक्षित है, लेकिन अगले स्टॉप पर वॉशर टैंक में साफ पानी/वॉशर फ्लूइड भर लें।",
            driveabilitySummaryEn = "SAFE TO DRIVE — Refill washer tank at next stop.",
            driveabilitySummaryHi = "गाड़ी चलाना सुरक्षित — अगले स्टॉप पर वॉशर पानी भर लें।",
            troubleshootingSteps = listOf(
                "Open the hood and find the blue/black cap marked with a windshield-fountain icon (do NOT confuse with coolant cap).",
                "Refill with clean water + automotive windshield washer concentrate.",
                "If full and light stays ON, inspect the reservoir float level sensor connector for corrosion."
            ),
            troubleshootingStepsHi = listOf(
                "बोनट में वाइपर निशान वाला नीला/काला ढक्कन खोजें (कूलेंट टैंक में न डालें)।",
                "साफ पानी और विंडशील्ड वॉशर शैम्पू/कंसंट्रेट भरें।",
                "टैंक भरने पर भी लाइट जले तो बोतल के नीचे लगे सेंसर प्लग की सफाई करें।"
            ),
            preventionTipsEn = listOf(
                "Use filtered/distilled water with washer concentrate to avoid nozzle limescale blockages."
            ),
            preventionTipsHi = listOf(
                "नोजल चोक होने से बचाने के लिए साफ/फ़िल्टर पानी का ही उपयोग करें।"
            ),
            manufacturerNoteEn = "Washer reservoir cap usually features a blue windshield spray symbol; never use household dish soap.",
            manufacturerNoteHi = "वॉशर टैंक का ढक्कन अक्सर नीला होता है; इसमें कभी घरेलू बर्तन धोने का साबुन न डालें।"
        ),

        // ==================== GREEN / BLUE (INFO) ====================
        CarWarningLight(
            id = "fog_light",
            officialName = "Front Fog Lamps Active Indicator",
            englishName = "Fog Light Indicator",
            hindiName = "फ्रंट फॉग लाइट चालू है",
            shortTitle = "Fog Light",
            category = WarningLightCategory.FOG_LAMPS,
            severity = WarningLightSeverity.INFO_GREEN_BLUE,
            indicatorColor = WarningIndicatorColor.GREEN,
            warningLevel = WarningLevel.INFORMATIONAL,
            symbolType = WarningSymbolType.INFORMATIONAL,
            vehicleTypes = allCarsIncludingEv + VehicleApplicability.JCB_MACHINERY,
            iconColor = green,
            colorName = "Green",
            keywords = listOf("fog", "front fog", "lamp", "light", "visibility", "mist"),
            meaningEn = "Indicates that the front (Green) fog lamps are switched ON to cut through dense fog, mist, or heavy rain.",
            meaningHi = "आपकी गाड़ी की फ्रंट फॉग लाइट चालू है। यह घने कोहरे या भारी बारिश में पास की सड़क दिखाने में मदद करती है।",
            whyAppearsEn = "Lights up whenever the headlight stalk collar or dashboard switch activates the lower front bumper fog lamps.",
            whyAppearsHi = "हेडलाइट स्विच से फ्रंट फॉग लैंप चालू करने पर यह हरी सूचना लाइट जलती है।",
            possibleCausesEn = listOf(
                "Front fog lamp switch rotated ON intentionally or accidentally"
            ),
            possibleCausesHi = listOf(
                "फ्रंट फॉग लाइट स्विच चालू है"
            ),
            immediateActionEn = "Informational indicator. Turn fog lamps OFF in clear weather to avoid dazzling oncoming traffic and draining battery.",
            immediateActionHi = "यह केवल सूचना (Info) लाइट है। साफ मौसम में फॉग लाइट बंद कर दें।",
            driveabilitySummaryEn = "INFORMATIONAL — Normal active lighting status.",
            driveabilitySummaryHi = "सामान्य जानकारी — फ्रंट फॉग लाइट चालू है।",
            troubleshootingSteps = listOf(
                "Check the headlight stalk collar or dashboard fog-lamp switch position.",
                "Verify both lower bumper fog lamp bulbs illuminate evenly when engaged.",
                "Switch OFF when clear visibility returns."
            ),
            troubleshootingStepsHi = listOf(
                "स्टीयरिंग के बाईं तरफ हेडलाइट स्टॉल्क रिंग या डैशबोर्ड स्विच देखें।",
                "जांचें कि दोनों निचले बंपर फॉग लैंप सही से जल रहे हैं।",
                "मौसम साफ होने पर स्विच बंद कर दें।"
            ),
            preventionTipsEn = listOf(
                "Reserve fog lamps for fog, heavy rain, or dust storms — not clear city roads."
            ),
            preventionTipsHi = listOf(
                "साफ रात में बिना जरूरत फॉग लाइट न चलाएं।"
            ),
            manufacturerNoteEn = "Front fog icon points LEFT in Green; Rear fog icon points RIGHT in Amber/Yellow.",
            manufacturerNoteHi = "फ्रंट फॉग लाइट का आइकन हरा व बाईं ओर होता है, जबकि रियर फॉग लाइट पीली व दाईं ओर होती है।"
        ),
        CarWarningLight(
            id = "high_beam",
            officialName = "Main / High Beam Headlights Indicator",
            englishName = "High Beam Headlights ON",
            hindiName = "हाई बीम हेडलाइट चालू",
            shortTitle = "High Beam",
            category = WarningLightCategory.LIGHTS_INDICATORS,
            severity = WarningLightSeverity.INFO_GREEN_BLUE,
            indicatorColor = WarningIndicatorColor.BLUE,
            warningLevel = WarningLevel.INFORMATIONAL,
            symbolType = WarningSymbolType.INFORMATIONAL,
            vehicleTypes = allPassengerAndMachinery,
            iconColor = blue,
            colorName = "Blue",
            keywords = listOf("high beam", "headlight", "blue", "upper", "dipper", "main beam"),
            meaningEn = "Main/High Beam headlights are switched ON for maximum long-range night illumination.",
            meaningHi = "गाड़ी की हेडलाइट हाई-बीम (अपर) मोड में चालू है।",
            whyAppearsEn = "Headlight stalk pushed forward (or flashed) engaging full-power high-beam filaments/LEDs.",
            whyAppearsHi = "हेडलाइट स्टॉल्क को आगे दबाने (अपर मोड) पर यह नीली इंडिकेटर लाइट जलती है।",
            possibleCausesEn = listOf(
                "High beam stalk engaged",
                "Auto High-Beam Assist active on dark open highway"
            ),
            possibleCausesHi = listOf(
                "हेडलाइट अपर (हाई बीम) चालू है",
                "अंधेरे हाईवे पर ऑटो हाई-बीम सक्रिय है"
            ),
            immediateActionEn = "Always dip back to Low Beam when approaching oncoming vehicles or following closely behind another car.",
            immediateActionHi = "सामने से गाड़ी आने पर या शहर में ट्रैफिक के दौरान हेडलाइट को लो-बीम (Dipper) पर कर लें।",
            driveabilitySummaryEn = "INFORMATIONAL — Dip to Low Beam for oncoming traffic.",
            driveabilitySummaryHi = "सामान्य जानकारी — सामने से गाड़ी आने पर लो-बीम करें।",
            troubleshootingSteps = listOf(
                "Pull or push the left steering column light stalk back to the neutral Low-Beam position.",
                "If Auto High-Beam is enabled, clean the windshield camera area behind the rear-view mirror."
            ),
            troubleshootingStepsHi = listOf(
                "स्टीयरिंग के लाइट लीवर को वापस बीच की (Low Beam) स्थिति में लाएं।",
                "ऑटो हाई-बीम फीचर होने पर मिरर के पीछे के विंडशील्ड हिस्से को साफ रखें।"
            ),
            preventionTipsEn = listOf(
                "Use high beam responsibly on unlit highways only."
            ),
            preventionTipsHi = listOf(
                "शहर और ट्रैफिक के अंदर हमेशा लो-बीम का प्रयोग करें।"
            ),
            manufacturerNoteEn = "Blue high-beam indicator is universally standardized across all passenger cars, trucks, and JCBs (horizontal rays).",
            manufacturerNoteHi = "नीली सीधी किरणों वाला आइकन सभी कारों, ट्रकों और JCB में एक समान होता है।"
        ),
        CarWarningLight(
            id = "cruise_control",
            officialName = "Electronic Cruise Control Status Indicator",
            englishName = "Cruise Control Active",
            hindiName = "क्रूज़ कंट्रोल चालू है",
            shortTitle = "Cruise Control",
            category = WarningLightCategory.STABILITY_TRACTION,
            severity = WarningLightSeverity.INFO_GREEN_BLUE,
            indicatorColor = WarningIndicatorColor.GREEN,
            warningLevel = WarningLevel.INFORMATIONAL,
            symbolType = WarningSymbolType.STATUS,
            vehicleTypes = allCarsIncludingEv,
            iconColor = green,
            colorName = "Green",
            keywords = listOf("cruise", "speed", "highway", "set", "green", "acc", "adas"),
            meaningEn = "Electronic Cruise Control is armed or actively maintaining your selected highway speed without pressing the accelerator pedal.",
            meaningHi = "गाड़ी का क्रूज़ कंट्रोल चालू है और बिना एक्सीलेटर दबाए तय स्पीड को बनाए हुए है।",
            whyAppearsEn = "Engaged via steering-wheel CRUISE/SET buttons above minimum speed (typically >30–40 km/h).",
            whyAppearsHi = "स्टीयरिंग पर CRUISE व SET बटन दबाने पर गाड़ी चुनी गई स्पीड पर लॉक हो जाती है और यह हरी लाइट दिखती है।",
            possibleCausesEn = listOf(
                "Driver armed or activated Cruise Control / Adaptive Cruise"
            ),
            possibleCausesHi = listOf(
                "ड्राइवर द्वारा क्रूज़ कंट्रोल चालू किया गया है"
            ),
            immediateActionEn = "Normal active feature on open highways. Tap the brake pedal or press CANCEL immediately in traffic, rain, or sharp curves.",
            immediateActionHi = "यह हाईवे पर आरामदायक ड्राइविंग के लिए है। ट्रैफिक, बारिश या मोड़ आने पर तुरंत ब्रेक दबाकर या CANCEL बटन से इसे बंद करें।",
            driveabilitySummaryEn = "ACTIVE STATUS — Tap brake or CANCEL anytime to disengage.",
            driveabilitySummaryHi = "सक्रिय स्थिति — बंद करने के लिए ब्रेक दबाएं या CANCEL बटन दबाएं।",
            troubleshootingSteps = listOf(
                "Press the brake pedal or steering wheel CANCEL/OFF button anytime to disengage instantly.",
                "Keep your foot resting near the brake pedal; never use Cruise Control on wet/icy roads or city traffic.",
                "If Cruise Control refuses to SET, inspect the brake light pedal switch or clutch switch."
            ),
            troubleshootingStepsHi = listOf(
                "तुरंत बंद करने के लिए हल्का ब्रेक दबाएं या CANCEL दबाएं।",
                "बारिश, कोहरे या शहर के ट्रैफिक में कभी क्रूज़ कंट्रोल न चलाएं।",
                "अगर क्रूज़ SET न हो तो ब्रेक या क्लच पैडल स्विच की जांच कराएं।"
            ),
            preventionTipsEn = listOf(
                "Never use standard Cruise Control on slippery roads — sudden braking can unsettle traction."
            ),
            preventionTipsHi = listOf(
                "फिसलन भरी सड़क पर क्रूज़ कंट्रोल बंद रखें।"
            ),
            manufacturerNoteEn = "White/Amber icon often means Cruise is 'Armed/Standby'; Green means speed is actively 'SET'.",
            manufacturerNoteHi = "सफ़ेद/पीला आइकन का अर्थ क्रूज़ तैयार (Standby) है, और हरे रंग का अर्थ स्पीड लॉक (SET) हो चुकी है।"
        )
    )

    val allSymbols: List<CarWarningLight> = base20Symbols + WarningLightsPart1Entries.entries
}

class WarningLightsNoteStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(
        "tva_warning_light_notes",
        Context.MODE_PRIVATE
    )

    fun getNote(symbolId: String): String {
        return prefs.getString("note_$symbolId", "") ?: ""
    }

    fun saveNote(symbolId: String, note: String) {
        val cleaned = note.trim()
        if (cleaned.isEmpty()) {
            prefs.edit().remove("note_$symbolId").apply()
        } else {
            prefs.edit().putString("note_$symbolId", cleaned).apply()
        }
    }

    fun getAllNotedIds(): Set<String> {
        return prefs.all
            .filter { (k, v) -> k.startsWith("note_") && (v as? String)?.isNotBlank() == true }
            .keys
            .map { it.removePrefix("note_") }
            .toSet()
    }
}
