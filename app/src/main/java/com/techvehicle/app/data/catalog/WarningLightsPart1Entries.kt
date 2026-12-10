package com.techvehicle.app.data.catalog

/**
 * Part 1 expansion entries covering Categories 1 to 18 + JCB/Heavy Construction Machinery.
 * Every ID here is strictly unique and non-duplicating with the 20 base symbols.
 */
internal object WarningLightsPart1Entries {
    private val red = WarningLightsCatalog.red
    private val yellow = WarningLightsCatalog.yellow
    private val green = WarningLightsCatalog.green
    private val white = WarningLightsCatalog.white

    private val allIceVehicles = listOf(
        VehicleApplicability.PETROL,
        VehicleApplicability.DIESEL,
        VehicleApplicability.CNG,
        VehicleApplicability.HYBRID
    )
    private val allCarsIncludingEv = allIceVehicles + VehicleApplicability.EV
    private val allVehicles = allCarsIncludingEv + VehicleApplicability.JCB_MACHINERY

    val entries: List<CarWarningLight> = listOf(
        // ==================== CAT 1: ENGINE & MECHANICAL ====================
        CarWarningLight(
            id = "limp_mode",
            officialName = "Reduced Engine Power / Limp Home Mode Indicator",
            englishName = "Limp Mode / Reduced Power",
            hindiName = "लिम्प मोड / पावर कम",
            shortTitle = "Limp Mode",
            category = WarningLightCategory.ENGINE_MECHANICAL,
            severity = WarningLightSeverity.WARNING_YELLOW,
            indicatorColor = WarningIndicatorColor.YELLOW,
            warningLevel = WarningLevel.HIGH,
            symbolType = WarningSymbolType.WARNING,
            vehicleTypes = allVehicles,
            iconColor = yellow,
            colorName = "Yellow",
            keywords = listOf("limp", "reduced power", "turtle", "speed limit", "derate", "rpm cap", "safe mode"),
            meaningEn = "The ECU/VCU has intentionally capped engine RPM (typically 2,000–2,500 RPM) and vehicle speed to protect the powertrain or HV battery from catastrophic damage.",
            meaningHi = "इंजन या EV सिस्टम को बड़े नुकसान से बचाने के लिए ECU ने गाड़ी की पावर और स्पीड (अक्सर 2,000–2,500 RPM तक) सीमित कर दी है।",
            whyAppearsEn = "Triggered when turbo over/under-boost, DPF Level 3 blockage, fuel rail pressure error, or EV motor overheat is detected.",
            whyAppearsHi = "टर्बो बूस्ट फॉल्ट, DPF पूरी तरह चोक होने, फ्यूल प्रेशर गड़बड़ी या EV मोटर गर्म होने पर यह मोड चालू होता है।",
            possibleCausesEn = listOf(
                "Clogged DPF soot load or failed EGR/turbo actuator",
                "Split intercooler/boost hose (P0299)",
                "Electronic throttle body or accelerator pedal sensor fault",
                "HV battery thermal derating on EVs/Hybrids"
            ),
            possibleCausesHi = listOf(
                "DPF चोक होना या EGR/टर्बो एक्ट्यूएटर खराबी",
                "इंटरकूलर पाइप फटना (P0299)",
                "थ्रॉटल बॉडी या एक्सीलेटर पैडल सेंसर फॉल्ट",
                "EV बैटरी या इन्वर्टर अधिक गर्म होना"
            ),
            immediateActionEn = "Switch on hazard lights if in fast traffic, drive steadily in the slow lane to the nearest workshop, and avoid steep overtakes.",
            immediateActionHi = "तेज़ ट्रैफिक में हज़ार्ड लाइट जलाएं, धीमी लेन में चलें और ओवरटेक न करें — सीधे मैकेनिक के पास जाएं।",
            driveabilitySummaryEn = "REDUCED POWER MODE — Drive slowly to workshop.",
            driveabilitySummaryHi = "कम पावर मोड — धीमी गति से सीधे वर्कशॉप जाएं।",
            troubleshootingSteps = listOf(
                "Pull over safely, switch ignition OFF for 60 seconds, and restart to check if fault clears or returns immediately.",
                "Connect OBD-II scanner to read active powertrain P-codes or JCB SPN/FMI derate codes.",
                "Inspect turbocharger hoses, air filter, and throttle body connector."
            ),
            troubleshootingStepsHi = listOf(
                "सुरक्षित रुककर 60 सेकंड के लिए इंजन बंद करें व दोबारा स्टार्ट कर देखें।",
                "OBD-II या JCB डायग्नोस्टिक स्कैनर से एक्टिव कोड पढ़ें।",
                "टर्बो पाइप, एयर फ़िल्टर और थ्रॉटल बॉडी कपलर की जांच करें।"
            ),
            preventionTipsEn = listOf(
                "Address steady Check Engine or DPF warnings early before the ECU triggers power derating."
            ),
            preventionTipsHi = listOf(
                "चेक इंजन या DPF लाइट दिखते ही समय पर जांच कराएं ताकि गाड़ी लिम्प मोड में न जाए।"
            ),
            manufacturerNoteEn = "EVs display a 'Turtle' icon; JCB Stage V shows 'Engine Derate' with spanner/wrench lamp; VW/Skoda flashes Glow/EPC.",
            manufacturerNoteHi = "EV कारों में कछुए (Turtle) का निशान दिखता है, जबकि JCB में इंजन डीरेट अलर्ट आता है।"
        ),
        CarWarningLight(
            id = "throttle_control",
            officialName = "Electronic Throttle Control (ETC / EPC) Warning",
            englishName = "Throttle Control / EPC Fault",
            hindiName = "थ्रॉटल कंट्रोल / EPC फॉल्ट",
            shortTitle = "Throttle / EPC",
            category = WarningLightCategory.ENGINE_MECHANICAL,
            severity = WarningLightSeverity.WARNING_YELLOW,
            indicatorColor = WarningIndicatorColor.YELLOW,
            warningLevel = WarningLevel.HIGH,
            symbolType = WarningSymbolType.WARNING,
            vehicleTypes = allIceVehicles,
            iconColor = yellow,
            colorName = "Yellow",
            keywords = listOf("throttle", "epc", "etc", "accelerator", "pedal", "rpm", "p2135", "p2101"),
            meaningEn = "A discrepancy was detected between the accelerator pedal position sensor (APP) and the motorized electronic throttle body.",
            meaningHi = "एक्सीलेटर पैडल सेंसर और इलेक्ट्रॉनिक थ्रॉटल बॉडी के तालमेल में खराबी आ गई है। रेस कम या अनियमित हो सकती है।",
            whyAppearsEn = "ECU spots mismatched voltage between dual redundant throttle/pedal potentiometer tracks.",
            whyAppearsHi = "थ्रॉटल बॉडी में कार्बन जमने या पैडल/थ्रॉटल सेंसर के सिग्नल मैच न होने पर EPC या थ्रॉटल लाइट जलती है।",
            possibleCausesEn = listOf(
                "Carbon deposits sticking the electronic throttle butterfly plate",
                "Faulty Accelerator Pedal Position (APP) or TPS sensor",
                "Loose throttle body wiring harness or corroded pins"
            ),
            possibleCausesHi = listOf(
                "थ्रॉटल बॉडी फ्लैप पर कार्बन व गंदगी जमना",
                "एक्सीलेटर पैडल या थ्रॉटल सेंसर खराब होना",
                "थ्रॉटल वायरिंग कपलर ढीला या कार्बन लगा होना"
            ),
            immediateActionEn = "Expect delayed or limited throttle response. Drive carefully at steady speed to a workshop; stop if RPM surges uncontrollably.",
            immediateActionHi = "रेस ठीक से न लगे तो सावधानी से वर्कशॉप जाएं। अगर RPM अपने-आप तेज़ बढ़े तो तुरंत रोकें।",
            driveabilitySummaryEn = "INSPECT SOON — Throttle response may be limited.",
            driveabilitySummaryHi = "जल्द जांच कराएं — एक्सीलेटर रिस्पॉन्स कम हो सकता है।",
            troubleshootingSteps = listOf(
                "Scan ECU for P2101, P2119, or P2135 throttle correlation codes.",
                "Inspect and clean carbon soot from the throttle body bore using throttle cleaner spray.",
                "Perform throttle body idle relearn / adaptation via diagnostic scanner after cleaning."
            ),
            troubleshootingStepsHi = listOf(
                "स्कैनर से P2101 या P2135 जैसे कोड चेक करें।",
                "थ्रॉटल बॉडी क्लीनर स्प्रे से थ्रॉटल फ्लैप का कार्बन साफ करें।",
                "सफाई के बाद स्कैनर से थ्रॉटल बॉडी री-लर्न (adaptation) करवाएं।"
            ),
            preventionTipsEn = listOf(
                "Clean throttle body every 30,000–40,000 km and use quality air filters."
            ),
            preventionTipsHi = listOf(
                "हर 30,000–40,000 किमी पर थ्रॉटल बॉडी साफ करवाएं और अच्छा एयर फ़िल्टर लगाएं।"
            ),
            manufacturerNoteEn = "Shown as lightning bolt inside )|( brackets on Jeep/Fiat/Mahindra, or 'EPC' text on VW/Skoda/Audi.",
            manufacturerNoteHi = "Jeep/Mahindra में बिजली जैसा निशान और VW/Skoda में 'EPC' लिखा आता है।"
        ),

        // ==================== CAT 2: ENGINE OIL & LUBRICATION ====================
        CarWarningLight(
            id = "oil_level_low",
            officialName = "Engine Oil Level Low Warning Indicator",
            englishName = "Engine Oil Level Low",
            hindiName = "इंजन ऑयल लेवल कम",
            shortTitle = "Oil Level Low",
            category = WarningLightCategory.ENGINE_OIL,
            severity = WarningLightSeverity.WARNING_YELLOW,
            indicatorColor = WarningIndicatorColor.YELLOW,
            warningLevel = WarningLevel.MEDIUM,
            symbolType = WarningSymbolType.WARNING,
            vehicleTypes = allIceVehicles + VehicleApplicability.JCB_MACHINERY,
            iconColor = yellow,
            colorName = "Yellow",
            keywords = listOf("oil level", "low oil", "dipstick", "sump", "top up", "min"),
            meaningEn = "Engine oil volume in the sump has fallen near the MIN mark, though oil pressure is still adequate for now.",
            meaningHi = "इंजन के चैंबर (संप) में ऑयल का स्तर कम होकर न्यूनतम निशान के पास पहुंच गया है (अभी प्रेशर ठीक है लेकिन टॉप-अप जरूरी है)।",
            whyAppearsEn = "Electronic ultrasonic/thermal oil level sensor in the oil pan detected low oil height.",
            whyAppearsHi = "ऑयल संप में लगे लेवल सेंसर ने पाया है कि इंजन ऑयल कम हो गया है।",
            possibleCausesEn = listOf(
                "Normal oil consumption between long service intervals",
                "Minor oil seepage from valve cover gasket or sump plug",
                "Turbocharger oil seal wear"
            ),
            possibleCausesHi = listOf(
                "लंबे अंतराल में इंजन द्वारा थोड़ा ऑयल खपत होना",
                "टैपेट कवर गैस्केट या ड्रेन नट से हल्का रिसाव",
                "टर्बो ऑयल सील से ऑयल जलना"
            ),
            immediateActionEn = "Park on level ground, wait 5 minutes, check dipstick, and top up 0.5–1.0 L of correct oil grade before long drives.",
            immediateActionHi = "समतल जगह गाड़ी रोककर 5 मिनट बाद डिपस्टिक जांचें और सही ग्रेड का इंजन ऑयल टॉप-अप करें।",
            driveabilitySummaryEn = "TOP UP OIL SOON — Check level before continuing.",
            driveabilitySummaryHi = "जल्द ऑयल टॉप-अप करें — प्रेशर गिरने से पहले भरें।",
            troubleshootingSteps = listOf(
                "Park on a flat surface, shut engine off for 5 minutes, pull dipstick, wipe, reinsert, and read level.",
                "Add recommended engine oil (e.g., 5W-30 / 0W-20) in small 250 ml increments until between MIN and MAX.",
                "Watch for leaks or blue exhaust smoke if oil drops again quickly."
            ),
            troubleshootingStepsHi = listOf(
                "समतल जमीन पर इंजन बंद कर 5 मिनट रुकें और डिपस्टिक साफ कर लेवल देखें।",
                "सही ग्रेड का ऑयल 250 ml करके डालें जब तक लेवल MIN-MAX के बीच न आ जाए।",
                "अगर ऑयल जल्दी फिर कम हो तो लीकेज या नीले धुएं की जांच कराएं।"
            ),
            preventionTipsEn = listOf(
                "Inspect dipstick monthly and keep a 1L sealed top-up bottle of OEM-grade oil in the boot."
            ),
            preventionTipsHi = listOf(
                "महीने में एक बार ऑयल लेवल देखें और डिग्गी में 1 लीटर सही ग्रेड का ऑयल रखें।"
            ),
            manufacturerNoteEn = "Displayed as Yellow oil can over a wavy oil line (unlike Red oil can with drop, which is critical pressure loss).",
            manufacturerNoteHi = "पीले ऑयल कैन के नीचे लहरदार रेखा = लेवल कम है; लाल ऑयल कैन के नीचे बूंद = प्रेशर खतरनाक रूप से कम है।"
        ),
        CarWarningLight(
            id = "oil_temp_high",
            officialName = "Engine Oil Temperature High Warning",
            englishName = "Engine Oil Temperature High",
            hindiName = "इंजन ऑयल तापमान अधिक",
            shortTitle = "Oil Temp High",
            category = WarningLightCategory.ENGINE_OIL,
            severity = WarningLightSeverity.CRITICAL_RED,
            indicatorColor = WarningIndicatorColor.RED,
            warningLevel = WarningLevel.CRITICAL,
            symbolType = WarningSymbolType.WARNING,
            vehicleTypes = allIceVehicles + VehicleApplicability.JCB_MACHINERY,
            iconColor = red,
            colorName = "Red",
            keywords = listOf("oil temp", "oil temperature", "overheat", "oil cooler", "thermometer"),
            meaningEn = "Engine oil temperature has exceeded safe lubrication viscosity limits (~130–145°C). Overheated oil thins out and stops protecting bearings.",
            meaningHi = "इंजन ऑयल बहुत ज़्यादा गर्म हो गया है। अधिक गर्म होने पर ऑयल पानी की तरह पतला हो जाता है और इंजन बेयरिंग घिस सकते हैं।",
            whyAppearsEn = "Oil temperature sensor detected extreme thermal stress under heavy towing, blocked oil cooler, or low coolant.",
            whyAppearsHi = "भारी लोड, पहाड़ी चढ़ाई, ऑयल कूलर चोक होने या कम ऑयल के कारण तापमान सीमा पार होने पर यह चेतावनी आती है।",
            possibleCausesEn = listOf(
                "Clogged engine oil cooler or low coolant flow to oil cooler",
                "Severe towing/hill climb in wrong low gear at high RPM",
                "Low or severely degraded engine oil"
            ),
            possibleCausesHi = listOf(
                "इंजन ऑयल कूलर चोक होना या कूलेंट प्रवाह कम होना",
                "कम गियर में बहुत तेज़ RPM पर भारी लोड खींचना",
                "पुराना या कम इंजन ऑयल"
            ),
            immediateActionEn = "Pull over immediately, shift to Neutral/Park, let the engine idle briefly to circulate cooling, then shut down if temperature stays critical.",
            immediateActionHi = "तुरंत किनारे रोकें, A/C बंद करें, कुछ क्षण आइडल पर ठंडा होने दें और तापमान न गिरे तो इंजन बंद कर दें।",
            driveabilitySummaryEn = "STOP SAFELY — Allow engine & oil to cool down.",
            driveabilitySummaryHi = "रुकें व ठंडा होने दें — ऑयल बहुत गर्म है।",
            troubleshootingSteps = listOf(
                "Switch off A/C and stop safely; inspect coolant and engine oil levels once cooled.",
                "Inspect oil cooler housing for mud/debris blockage or coolant-oil mixing (milky residue).",
                "Replace heat-stressed engine oil and filter after an overheating event."
            ),
            troubleshootingStepsHi = listOf(
                "AC बंद कर रुकें और ठंडा होने पर कूलेंट व इंजन ऑयल दोनों का स्तर देखें।",
                "ऑयल कूलर पर गंदगी या कूलेंट-ऑयल मिक्स (दूधिया रंग) होने की जांच करें।",
                "अधिक गर्म होने के बाद इंजन ऑयल व फ़िल्टर बदलवाना सुरक्षित रहता है।"
            ),
            preventionTipsEn = listOf(
                "Use full-synthetic oil for turbocharged engines and heavy hill driving."
            ),
            preventionTipsHi = listOf(
                "टर्बो गाड़ियों और भारी काम के लिए हमेशा फुल-सिंथेटिक ऑयल इस्तेमाल करें।"
            ),
            manufacturerNoteEn = "Shown as oil can paired with a thermometer stem in performance cars, trucks, and JCB machinery.",
            manufacturerNoteHi = "ऑयल कैन के साथ थर्मामीटर का चिन्ह हाई ऑयल टेम्परेचर दर्शाता है।"
        ),

        // ==================== CAT 3: ENGINE TEMP & COOLING ====================
        CarWarningLight(
            id = "low_coolant_level",
            officialName = "Engine Coolant Level Low Warning",
            englishName = "Low Coolant Level",
            hindiName = "कूलेंट लेवल कम है",
            shortTitle = "Low Coolant",
            category = WarningLightCategory.COOLING_TEMP,
            severity = WarningLightSeverity.WARNING_YELLOW,
            indicatorColor = WarningIndicatorColor.YELLOW,
            warningLevel = WarningLevel.HIGH,
            symbolType = WarningSymbolType.WARNING,
            vehicleTypes = allVehicles,
            iconColor = yellow,
            colorName = "Yellow",
            keywords = listOf("low coolant", "radiator", "expansion tank", "antifreeze", "coolant level"),
            meaningEn = "Coolant volume inside the expansion reservoir has fallen below the minimum sensor probe. Overheating can occur rapidly if ignored.",
            meaningHi = "कूलेंट बोतल (Expansion Tank) में कूलेंट का स्तर कम हो गया है। ध्यान न देने पर इंजन ओवरहीट हो सकता है।",
            whyAppearsEn = "Triggered by float or conductivity prongs inside the coolant expansion tank before engine temperature spikes.",
            whyAppearsHi = "कूलेंट की बोतल में लगे लेवल सेंसर ने कूलेंट की कमी पकड़ी है — यह ओवरहीटिंग से पहले की चेतावनी है।",
            possibleCausesEn = listOf(
                "Slow leak from radiator hose clamp, water pump weep hole, or expansion cap",
                "Evaporation over time or trapped air pocket after coolant service",
                "Faulty expansion tank level sensor"
            ),
            possibleCausesHi = listOf(
                "पाइप क्लैंप, वॉटर पंप या ढक्कन से हल्का कूलेंट रिसाव",
                "सर्विस के बाद एयर पॉकेट या लंबे समय में वाष्पीकरण",
                "एक्सपेंशन टैंक सेंसर की खराबी"
            ),
            immediateActionEn = "Stop safely, let engine cool completely, then inspect the coolant bottle level and top up with premixed coolant.",
            immediateActionHi = "सुरक्षित रुककर इंजन ठंडा होने दें, फिर बोतल में कूलेंट का स्तर देखकर सही कूलेंट भरें।",
            driveabilitySummaryEn = "STOP & TOP UP WHEN COOL — Avoid overheating.",
            driveabilitySummaryHi = "ठंडा होने पर कूलेंट भरें — ओवरहीटिंग से बचें।",
            troubleshootingSteps = listOf(
                "Wait until the radiator upper hose is cool to the touch before unscrewing the expansion cap.",
                "Top up with manufacturer-specified coolant/distilled water mix to MAX line.",
                "Pressure-test the cooling system at a workshop if level drops again within days."
            ),
            troubleshootingStepsHi = listOf(
                "रेडिएटर पाइप ठंडा होने का इंतज़ार करें, तभी ढक्कन खोलें।",
                "बोतल के MAX निशान तक सही कूलेंट/डिस्टिल्ड पानी भरें।",
                "यदि कुछ ही दिनों में कूलेंट फिर कम हो तो प्रेशर-टेस्ट से लीक पता कराएं।"
            ),
            preventionTipsEn = listOf(
                "Inspect translucent coolant bottle level weekly before morning cold start."
            ),
            preventionTipsHi = listOf(
                "हफ्ते में एक बार सुबह गाड़ी स्टार्ट करने से पहले कूलेंट बोतल पर नज़र डालें।"
            ),
            manufacturerNoteEn = "EVs have two coolant loops (Battery thermal loop & Motor/Inverter loop); low coolant disables DC fast charging.",
            manufacturerNoteHi = "EV गाड़ियों में कूलेंट कम होने पर DC फास्ट चार्जिंग बंद हो सकती है।"
        ),

        // ==================== CAT 5: BRAKE SYSTEM & ABS ====================
        CarWarningLight(
            id = "brake_pad_wear",
            officialName = "Brake Pad Wear Limit Warning",
            englishName = "Brake Pad Wear Warning",
            hindiName = "ब्रेक पैड घिस गए हैं",
            shortTitle = "Brake Pads",
            category = WarningLightCategory.BRAKES_ABS,
            severity = WarningLightSeverity.WARNING_YELLOW,
            indicatorColor = WarningIndicatorColor.YELLOW,
            warningLevel = WarningLevel.MEDIUM,
            symbolType = WarningSymbolType.WARNING,
            vehicleTypes = allCarsIncludingEv,
            iconColor = yellow,
            colorName = "Yellow",
            keywords = listOf("brake pad", "wear", "disc", "rotor", "squeal", "lining"),
            meaningEn = "Brake pad friction lining has worn down to the embedded wear sensor (~2–3 mm remaining). Continuing too long will score and damage the brake rotors.",
            meaningHi = "गाड़ी के ब्रेक पैड घिसकर न्यूनतम सीमा पर पहुंच गए हैं। समय पर न बदलने से ब्रेक डिस्क (रोटर) कट सकती है।",
            whyAppearsEn = "As friction material wears down, the exposed wire loop contacts the brake disc or wears through, breaking the sensor circuit.",
            whyAppearsHi = "पैड घिसने पर उसमें लगा वेयर-सेंसर तार डिस्क को छूने या टूटने से डैशबोर्ड पर यह लाइट जलाता है।",
            possibleCausesEn = listOf(
                "Front or rear brake pads worn down to minimum thickness",
                "Broken or unplugged brake pad wear sensor pigtail"
            ),
            possibleCausesHi = listOf(
                "आगे या पीछे के ब्रेक पैड घिस जाना",
                "ब्रेक पैड वेयर सेंसर की तार टूटना या प्लग निकलना"
            ),
            immediateActionEn = "Brakes still operate safely for short urban trips, but schedule brake pad replacement promptly before metal-on-metal grinding starts.",
            immediateActionHi = "ब्रेक अभी काम कर रहे हैं, लेकिन लोहे से लोहा घिसने (आवाज़ आने) से पहले जल्द नए ब्रेक पैड लगवा लें।",
            driveabilitySummaryEn = "REPLACE PADS SOON — Normal braking still works.",
            driveabilitySummaryHi = "जल्द ब्रेक पैड बदलवाएं — अभी ब्रेक काम कर रहे हैं।",
            troubleshootingSteps = listOf(
                "Visually inspect inner and outer brake pad thickness through wheel spokes on all 4 wheels.",
                "Replace worn axle pads as a matched pair along with a new wear sensor wire.",
                "Inspect brake disc thickness/grooves and clean/grease caliper guide pins."
            ),
            troubleshootingStepsHi = listOf(
                "चारों पहियों में अंदर व बाहर वाले ब्रेक पैड की मोटाई जांचें।",
                "घिस चुके एक्सल के दोनों तरफ के नए पैड और नया सेंसर तार लगवाएं।",
                "ब्रेक डिस्क की सतह और कैलिपर गाइड पिन की सफाई/ग्रीसिंग कराएं।"
            ),
            preventionTipsEn = listOf(
                "Use engine braking on long downhill ghats instead of riding the brake pedal."
            ),
            preventionTipsHi = listOf(
                "पहाड़ी ढलान पर लगातार ब्रेक दबाने की जगह निचले गियर (इंजन ब्रेकिंग) का इस्तेमाल करें।"
            ),
            manufacturerNoteEn = "Note: On many cars, once a pad wear wire cuts, a new sensor must be fitted with the new pads to extinguish the lamp.",
            manufacturerNoteHi = "नए पैड डलवाते समय कटा हुआ वेयर-सेंसर भी नया लगवाना जरूरी होता है।"
        ),

        // ==================== CAT 6: TYRE PRESSURE & TPMS ====================
        CarWarningLight(
            id = "tpms_sensor_fault",
            officialName = "TPMS Sensor / Receiver System Fault",
            englishName = "TPMS Sensor Fault",
            hindiName = "TPMS सेंसर में खराबी",
            shortTitle = "TPMS Fault",
            category = WarningLightCategory.TYRE_TPMS,
            severity = WarningLightSeverity.WARNING_YELLOW,
            indicatorColor = WarningIndicatorColor.YELLOW,
            warningLevel = WarningLevel.MEDIUM,
            symbolType = WarningSymbolType.WARNING,
            vehicleTypes = allCarsIncludingEv,
            iconColor = yellow,
            colorName = "Yellow",
            keywords = listOf("tpms fault", "sensor battery", "tyre sensor", "no signal", "tpms error"),
            meaningEn = "The TPMS receiver cannot read data from one or more wheel pressure sensors (dead sensor battery, damaged valve sensor, or missing spare sensor).",
            meaningHi = "टायर प्रेशर मॉनिटरिंग (TPMS) सिस्टम को किसी पहिए के सेंसर से सिग्नल नहीं मिल रहा है (सेंसर बैटरी खत्म या सेंसर खराब)।",
            whyAppearsEn = "Flashes ~60 seconds at startup and stays solid when RF telemetry from a wheel sensor times out.",
            whyAppearsHi = "स्टार्ट होने पर लगभग 60 सेकंड झपक कर स्थिर जलती है — यह हवा कम नहीं बल्कि सेंसर/सिग्नल की खराबी दर्शाता है।",
            possibleCausesEn = listOf(
                "Dead internal coin battery inside wheel TPMS sensor (5–7 year lifespan)",
                "Sensor stem damaged during careless tyre puncture/mounting",
                "Aftermarket alloy wheel or stepney fitted without TPMS sensor"
            ),
            possibleCausesHi = listOf(
                "पहिए के अंदर लगे TPMS सेंसर की बैटरी खत्म होना (5–7 साल बाद)",
                "टायर खोलते समय लापरवाही से सेंसर टूटना",
                "बिना सेंसर वाली स्टेपनी या अलॉय व्हील लगा होना"
            ),
            immediateActionEn = "Manually verify all four tyre pressures with a gauge since electronic monitoring is blind for the faulted wheel.",
            immediateActionHi = "चूंकि सेंसर सिग्नल नहीं दे रहा है, इसलिए हवा वाले पंप/गेज से खुद चारों टायर की हवा चेक करें।",
            driveabilitySummaryEn = "CHECK AIR MANUALLY — Safe to drive; service sensor soon.",
            driveabilitySummaryHi = "हवा हाथ से चेक करें — गाड़ी सुरक्षित है, सेंसर ठीक कराएं।",
            troubleshootingSteps = listOf(
                "Check all 4 tyre pressures manually with a reliable air gauge.",
                "Look at the cluster display to see which wheel position shows '--' or blank PSI.",
                "Read TPMS module with a TPMS activation/OBD tool to identify dead battery vs unlearned ID and reprogram."
            ),
            troubleshootingStepsHi = listOf(
                "सभी टायरों की हवा खुद गेज से नाप लें।",
                "मीटर डिस्प्ले में देखें किस पहिए की जगह '--' दिख रहा है।",
                "TPMS टूल से सेंसर की बैटरी/ID जांच कर नया सेंसर प्रोग्राम कराएं।"
            ),
            preventionTipsEn = listOf(
                "Always inform the tyre shop before puncture repair so the tyre bead doesn't snap the TPMS stem."
            ),
            preventionTipsHi = listOf(
                "टायर पंचर बनवाते समय कारीगर को पहले बता दें कि इसमें TPMS सेंसर लगा है।"
            ),
            manufacturerNoteEn = "TPMS sensors typically last 5–7 years; replacing the whole sensor assembly is standard when the sealed battery dies.",
            manufacturerNoteHi = "सेंसर की सील्ड बैटरी 5–7 साल चलने के बाद पूरा सेंसर बदलना पड़ता है।"
        ),

        // ==================== CAT 7: AIRBAG & SRS ====================
        CarWarningLight(
            id = "passenger_airbag_off",
            officialName = "Front Passenger Airbag Disabled Status",
            englishName = "Passenger Airbag OFF",
            hindiName = "पैसेंजर एयरबैग बंद (OFF)",
            shortTitle = "Pax Airbag OFF",
            category = WarningLightCategory.AIRBAG_SRS,
            severity = WarningLightSeverity.WARNING_YELLOW,
            indicatorColor = WarningIndicatorColor.YELLOW,
            warningLevel = WarningLevel.INFORMATIONAL,
            symbolType = WarningSymbolType.STATUS,
            vehicleTypes = allCarsIncludingEv,
            iconColor = yellow,
            colorName = "Yellow",
            keywords = listOf("passenger airbag", "airbag off", "child seat", "isofix", "occupancy"),
            meaningEn = "The front passenger airbag is intentionally switched OFF (key switch or light occupant weight sensor), usually to protect a rear-facing child seat.",
            meaningHi = "आगे की यात्री सीट का एयरबैग बंद (OFF) किया गया है — यह सामान्यतः आगे की सीट पर चाइल्ड सीट रखने या हल्के वज़न पर आता है।",
            whyAppearsEn = "Triggered when the passenger airbag key-switch on the dashboard side is set to OFF or seat weight is below adult threshold.",
            whyAppearsHi = "डैशबोर्ड के किनारे लगे एयरबैग लॉक को OFF करने या सीट खाली/कम वज़न होने पर यह स्टेटस लाइट दिखती है।",
            possibleCausesEn = listOf(
                "Passenger airbag cut-off switch turned OFF with ignition key",
                "Small child or light object sitting on front passenger seat"
            ),
            possibleCausesHi = listOf(
                "चाबी से पैसेंजर एयरबैग स्विच OFF किया होना",
                "सीट पर छोटा बच्चा या कम वज़न होना"
            ),
            immediateActionEn = "If an adult passenger is sitting in the front seat, turn the Passenger Airbag switch back ON immediately.",
            immediateActionHi = "अगर आगे कोई वयस्क यात्री बैठा है, तो तुरंत चाबी वाले स्विच से पैसेंजर एयरबैग को ON करें।",
            driveabilitySummaryEn = "STATUS INFO — Enable ON if an adult rides in front.",
            driveabilitySummaryHi = "स्थिति सूचना — आगे वयस्क बैठे हों तो एयरबैग ON रखें।",
            troubleshootingSteps = listOf(
                "Open the front passenger door and check the side of the dashboard for the 'PASSENGER AIRBAG ON/OFF' key slot.",
                "Turn to ON for adult passengers; keep OFF ONLY for rear-facing child seats.",
                "If it stays OFF with an adult seated, check the seat occupancy mat sensor."
            ),
            troubleshootingStepsHi = listOf(
                "आगे का बायां दरवाज़ा खोलकर डैशबोर्ड के किनारे चाबी वाला स्विच जांचें।",
                "वयस्क यात्री के लिए हमेशा ON रखें; केवल चाइल्ड सीट पर ही OFF करें।",
                "वयस्क बैठने पर भी OFF दिखे तो सीट वज़न सेंसर चेक कराएं।"
            ),
            preventionTipsEn = listOf(
                "Place child seats in the rear ISOFIX seats whenever possible."
            ),
            preventionTipsHi = listOf(
                "बच्चों की सीट हमेशा पीछे की ISOFIX सीट पर लगाना सबसे सुरक्षित है।"
            ),
            manufacturerNoteEn = "Usually located near the center console or roof mirror console ('PASSENGER AIRBAG OFF').",
            manufacturerNoteHi = "यह इंडिकेटर अक्सर सेंटर कंसोल या मिरर के पास छत पर दिखता है।"
        ),

        // ==================== CAT 8: SEAT BELT & OCCUPANT SAFETY ====================
        CarWarningLight(
            id = "rear_seatbelt",
            officialName = "Rear Occupant Seat Belt Reminder",
            englishName = "Rear Seat Belt Reminder",
            hindiName = "पीछे की सीटबेल्ट चेतावनी",
            shortTitle = "Rear Seatbelt",
            category = WarningLightCategory.SEATBELT_SAFETY,
            severity = WarningLightSeverity.CRITICAL_RED,
            indicatorColor = WarningIndicatorColor.RED,
            warningLevel = WarningLevel.HIGH,
            symbolType = WarningSymbolType.WARNING,
            vehicleTypes = allCarsIncludingEv,
            iconColor = red,
            colorName = "Red",
            keywords = listOf("rear seatbelt", "back seat", "buckle", "3-point", "ais 145"),
            meaningEn = "One or more rear seat occupants have unfastened their seatbelts while the vehicle is moving (or heavy luggage is placed on a rear seat).",
            meaningHi = "पीछे की सीट पर बैठे यात्रियों ने सीटबेल्ट नहीं लगाई है (या पीछे की सीट पर भारी सामान रखा है)।",
            whyAppearsEn = "Rear seat cushion weight sensors or buckle state change detection triggered warning chime above ~15 km/h.",
            whyAppearsHi = "नई BS6.2 कारों में पीछे की सीट के बकल व वज़न सेंसर के कारण बेल्ट न लगाने पर यह चेतावनी और बीप आती है।",
            possibleCausesEn = listOf(
                "Rear passenger unbuckled or did not latch belt",
                "Heavy luggage placed on rear seat cushion without buckling",
                "Rear buckle switch wire pinched after folding rear seats"
            ),
            possibleCausesHi = listOf(
                "पीछे बैठे यात्री ने सीटबेल्ट नहीं लगाई",
                "पीछे की सीट पर भारी सूटकेस/सामान रखा होना",
                "सीट मोड़ते समय बकल का तार दब जाना"
            ),
            immediateActionEn = "Ask rear passengers to buckle their seatbelts properly, or move heavy bags into the boot.",
            immediateActionHi = "पीछे बैठे सभी यात्रियों से सीटबेल्ट लगवाएं या भारी बैग डिक्की में रख दें।",
            driveabilitySummaryEn = "BUCKLE REAR BELTS — Safety reminder for rear passengers.",
            driveabilitySummaryHi = "पीछे की बेल्ट लगाएं — सभी यात्रियों की सुरक्षा के लिए।",
            troubleshootingSteps = listOf(
                "Check which rear seat icon is highlighted in red on the MID cluster.",
                "Ensure rear seatbelts click firmly into their matching buckles (do not cross center & side buckles).",
                "Inspect under the rear bench cushion if seat was recently folded or removed."
            ),
            troubleshootingStepsHi = listOf(
                "मीटर पर देखें कि पीछे की कौन-सी सीट लाल दिख रही है।",
                "सही बकल में सीटबेल्ट क्लिक करें और भारी सामान सीट से हटाएं।",
                "सीट फोल्ड करने के बाद लाइट आए तो नीचे का वायर कपलर चेक करें।"
            ),
            preventionTipsEn = listOf(
                "Always ensure all rear passengers wear 3-point seatbelts on highways and city roads."
            ),
            preventionTipsHi = listOf(
                "हाईवे व शहर दोनों में पीछे बैठने वालों को भी सीटबेल्ट पहनने की आदत डालें।"
            ),
            manufacturerNoteEn = "Mandatory on newer Indian BS6 Phase-2 models (Maruti, Hyundai, Tata, Mahindra, Kia).",
            manufacturerNoteHi = "2023+ की सभी नई भारतीय कारों में रियर सीटबेल्ट रिमाइंडर अनिवार्य कर दिया गया है।"
        ),

        // ==================== CAT 9: LIGHTS & INDICATORS ====================
        CarWarningLight(
            id = "low_beam",
            officialName = "Low Beam / Dipped Headlights Active Indicator",
            englishName = "Low Beam Headlights ON",
            hindiName = "लो बीम हेडलाइट चालू",
            shortTitle = "Low Beam",
            category = WarningLightCategory.LIGHTS_INDICATORS,
            severity = WarningLightSeverity.INFO_GREEN_BLUE,
            indicatorColor = WarningIndicatorColor.GREEN,
            warningLevel = WarningLevel.INFORMATIONAL,
            symbolType = WarningSymbolType.INFORMATIONAL,
            vehicleTypes = allVehicles,
            iconColor = green,
            colorName = "Green",
            keywords = listOf("low beam", "dipped", "headlight", "night", "auto light", "green"),
            meaningEn = "Low Beam (dipped) headlights are switched ON — the standard setting for night driving in traffic without blinding oncoming drivers.",
            meaningHi = "गाड़ी की लो-बीम (डिपर) हेडलाइट चालू है — रात में शहर व ट्रैफिक के लिए यही सही मोड है।",
            whyAppearsEn = "Illuminates when headlight switch is in ON or AUTO night position.",
            whyAppearsHi = "हेडलाइट स्विच ON करने या AUTO मोड में अंधेरा होने पर यह हरी लाइट दिखती है।",
            possibleCausesEn = listOf(
                "Headlights switched ON manually or by Auto Headlamp twilight sensor"
            ),
            possibleCausesHi = listOf(
                "हेडलाइट स्विच चालू है या ऑटो सेंसर ने अंधेरे में लाइट जलाई है"
            ),
            immediateActionEn = "Normal informational status. Remember to turn headlights OFF after parking if your vehicle lacks auto-cut.",
            immediateActionHi = "यह सामान्य जानकारी है। पार्किंग के बाद हेडलाइट बंद करना न भूलें वरना बैटरी डिस्चार्ज हो सकती है।",
            driveabilitySummaryEn = "INFORMATIONAL — Standard dipped headlights active.",
            driveabilitySummaryHi = "सामान्य जानकारी — लो-बीम हेडलाइट चालू है।",
            troubleshootingSteps = listOf(
                "Verify left and right low-beam bulbs project evenly onto the road ahead.",
                "Adjust headlamp leveling dial (0–3) according to passenger/boot load so you don't glare oncoming traffic."
            ),
            troubleshootingStepsHi = listOf(
                "जांचें कि दोनों तरफ की हेडलाइट बराबर रोशनी दे रही हैं।",
                "पीछे वज़न होने पर हेडलाइट लेवलिंग स्विच (0–3) से फोकस नीचे करें।"
            ),
            preventionTipsEn = listOf(
                "Switch headlights OFF before leaving old non-auto-off vehicles to prevent dead battery."
            ),
            preventionTipsHi = listOf(
                "बिना ऑटो-कट वाली गाड़ियों में उतरते समय हेडलाइट जरूर बंद करें।"
            ),
            manufacturerNoteEn = "Angled downward beam lines in Green distinguish Low Beam from blue horizontal High Beam.",
            manufacturerNoteHi = "नीचे झुकी हुई हरी किरणें लो-बीम दर्शाती हैं, और नीली सीधी किरणें हाई-बीम।"
        ),
        CarWarningLight(
            id = "headlight_bulb_fault",
            officialName = "Exterior Lamp / Bulb Failure Warning",
            englishName = "Headlight / Exterior Bulb Fault",
            hindiName = "बल्ब / हेडलाइट खराब",
            shortTitle = "Bulb Fault",
            category = WarningLightCategory.LIGHTS_INDICATORS,
            severity = WarningLightSeverity.WARNING_YELLOW,
            indicatorColor = WarningIndicatorColor.YELLOW,
            warningLevel = WarningLevel.MEDIUM,
            symbolType = WarningSymbolType.WARNING,
            vehicleTypes = allCarsIncludingEv,
            iconColor = yellow,
            colorName = "Yellow",
            keywords = listOf("bulb", "headlight", "brake light", "indicator", "led", "lamp fault"),
            meaningEn = "The Body Control Module (BCM) detected a blown exterior bulb or open circuit in a headlight, brake lamp, tail lamp, or turn signal.",
            meaningHi = "गाड़ी के बाहर का कोई बल्ब (हेडलाइट, ब्रेक लाइट, टेल लाइट या इंडिकेटर) फ्यूज़ हो गया है या वायर ढीला है।",
            whyAppearsEn = "BCM current-sense monitoring spotted lower-than-expected amperage draw on an exterior lighting channel.",
            whyAppearsHi = "BCM ने किसी बाहरी लाइट के सर्किट में कम करंट या कटा तार पकड़ा है।",
            possibleCausesEn = listOf(
                "Burned-out brake light, reverse light, number plate bulb, or headlight",
                "Non-CANBUS aftermarket LED bulb fitted without load resistor",
                "Corroded tail lamp earth/ground socket"
            ),
            possibleCausesHi = listOf(
                "ब्रेक लाइट, इंडिकेटर, नंबर प्लेट या हेडलाइट बल्ब फ्यूज़ होना",
                "बिना CANBUS वाले आफ्टरमार्केट LED बल्ब लगाना",
                "टेल-लैंप होल्डर में जंग या ढीला अर्थिंग"
            ),
            immediateActionEn = "Walk around the vehicle and check headlights, brake lights, and turn indicators before night driving.",
            immediateActionHi = "गाड़ी के चारों ओर घूमकर हेडलाइट, ब्रेक लाइट और इंडिकेटर जांचें — खासकर रात में चलाने से पहले।",
            driveabilitySummaryEn = "REPLACE BULB SOON — Verify brake lights & headlamps work.",
            driveabilitySummaryHi = "जल्द बल्ब बदलवाएं — हेडलाइट व ब्रेक लाइट चेक करें।",
            troubleshootingSteps = listOf(
                "Turn on parking lights, low beams, hazards, and press the brake pedal (or check reflection) to find the dead bulb.",
                "Inspect the bulb filament and clean green oxidation inside the bulb holder.",
                "Replace with exact OEM wattage / CANBUS-compatible bulb and check lighting fuses."
            ),
            troubleshootingStepsHi = listOf(
                "पार्किंग, लो-बीम, इंडिकेटर व ब्रेक लाइट जलाकर देखें कौन-सा बल्ब नहीं जल रहा।",
                "बल्ब होल्डर की सफाई करें और सही वॉट का नया बल्ब लगाएं।",
                "संबंधित लाइट का फ्यूज़ भी जांचें।"
            ),
            preventionTipsEn = listOf(
                "Replace headlight and brake bulbs in pairs for balanced brightness."
            ),
            preventionTipsHi = listOf(
                "बेहतर रोशनी के लिए हेडलाइट व ब्रेक बल्ब हमेशा जोड़े में बदलें।"
            ),
            manufacturerNoteEn = "Often caused by cheap non-CANBUS LED bulbs on Skoda, VW, MG, Jeep, and BMW vehicles.",
            manufacturerNoteHi = "Skoda, VW, MG और BMW में सस्ते LED बल्ब लगाने पर भी यह बल्ब-एरर आ जाता है।"
        ),
        CarWarningLight(
            id = "adaptive_headlights",
            officialName = "Adaptive Front-Lighting System (AFS) Fault",
            englishName = "Adaptive Headlights Fault",
            hindiName = "अडैप्टिव हेडलाइट (AFS) फॉल्ट",
            shortTitle = "Adaptive Light",
            category = WarningLightCategory.LIGHTS_INDICATORS,
            severity = WarningLightSeverity.WARNING_YELLOW,
            indicatorColor = WarningIndicatorColor.YELLOW,
            warningLevel = WarningLevel.MEDIUM,
            symbolType = WarningSymbolType.WARNING,
            vehicleTypes = allCarsIncludingEv,
            iconColor = yellow,
            colorName = "Yellow",
            keywords = listOf("afs", "adaptive", "cornering", "leveling", "matrix", "headlight"),
            meaningEn = "The automatic headlight swiveling, cornering, or auto-leveling system has a motor or suspension height-sensor fault. Headlights remain fixed straight ahead.",
            meaningHi = "मोड़ पर घूमने वाली या ऑटो-लेवल होने वाली हेडलाइट (AFS) के मोटर या हाइट सेंसर में खराबी आ गई है।",
            whyAppearsEn = "AFS control unit failed self-calibration sweep or lost rear axle ride-height sensor input.",
            whyAppearsHi = "स्टार्ट होते समय हेडलाइट मोटर कैलिब्रेट न हो पाने या रियर सस्पेंशन हाइट सेंसर टूटने पर यह लाइट आती है।",
            possibleCausesEn = listOf(
                "Broken rear axle headlight leveling linkage rod",
                "Jammed AFS stepper motor inside headlamp assembly",
                "Low battery voltage resetting AFS calibration"
            ),
            possibleCausesHi = listOf(
                "पिछले एक्सल पर लगे लेवलिंग सेंसर की रॉड टूटना",
                "हेडलाइट के अंदर AFS मोटर अटकना",
                "कम बैटरी वोल्टेज के कारण कैलिब्रेशन बिगड़ना"
            ),
            immediateActionEn = "Headlamps still illuminate straight ahead safely, though cornering sweep and auto-leveling are disabled. Visit service soon.",
            immediateActionHi = "हेडलाइट सीधी दिशा में जलती रहेगी; सावधानी से चलाएं और सर्विस सेंटर पर लेवलिंग सेंसर चेक कराएं।",
            driveabilitySummaryEn = "HEADLIGHTS FIXED STRAIGHT — Check AFS sensor soon.",
            driveabilitySummaryHi = "हेडलाइट फिक्स हो गई है — जल्द AFS जांच कराएं।",
            troubleshootingSteps = listOf(
                "Restart vehicle on flat ground and watch whether headlights perform their up/down self-check sweep.",
                "Inspect the small ride-height linkage arm attached to the front/rear lower suspension control arm.",
                "Scan AFS/BCM module for leveling sensor voltage or motor jams."
            ),
            troubleshootingStepsHi = listOf(
                "समतल जमीन पर स्टार्ट कर देखें कि हेडलाइट ऊपर-नीचे घूमकर सेट होती है या नहीं।",
                "सस्पेंशन के पास लगे छोटे हाइट-सेंसर की लिंकेज रॉड टूटी तो नहीं देखें।",
                "स्कैनर से AFS मॉड्यूल की जांच व बेसिक सेटिंग कराएं।"
            ),
            preventionTipsEn = listOf(
                "Watch out for tall debris/mud on rough roads that can bend underbody leveling sensor arms."
            ),
            preventionTipsHi = listOf(
                "कच्चे व गहरे रास्तों पर निचले सस्पेंशन सेंसर को पत्थर से बचाएं।"
            ),
            manufacturerNoteEn = "Common on BMW, Mercedes, VW/Skoda, MG, and top-trim SUVs with projector/matrix LEDs.",
            manufacturerNoteHi = "प्रोजेक्टर व मैट्रिक्स LED वाली प्रीमियम SUV और सेडान गाड़ियों में यह फीचर होता है।"
        ),

        // ==================== CAT 10: FOG LAMPS ====================
        CarWarningLight(
            id = "rear_fog_light",
            officialName = "Rear Fog Lamp Active Indicator",
            englishName = "Rear Fog Light ON",
            hindiName = "रियर फॉग लाइट चालू है",
            shortTitle = "Rear Fog",
            category = WarningLightCategory.FOG_LAMPS,
            severity = WarningLightSeverity.WARNING_YELLOW,
            indicatorColor = WarningIndicatorColor.YELLOW,
            warningLevel = WarningLevel.INFORMATIONAL,
            symbolType = WarningSymbolType.STATUS,
            vehicleTypes = allCarsIncludingEv,
            iconColor = yellow,
            colorName = "Yellow",
            keywords = listOf("rear fog", "fog lamp", "fog light", "tail", "visibility"),
            meaningEn = "The high-intensity red Rear Fog Lamp is turned ON so vehicles behind can spot you in thick fog or heavy rain.",
            meaningHi = "पीछे वाली तेज़ लाल रियर फॉग लाइट चालू है, ताकि घने कोहरे में पीछे से आने वाले वाहन आपको दूर से देख सकें।",
            whyAppearsEn = "Activated via fog-lamp ring or console switch; Amber indicator warns driver not to leave it ON in clear weather.",
            whyAppearsHi = "फॉग स्विच से पीछे की तेज़ लाइट ऑन करने पर यह पीली चेतावनी दिखती है ताकि साफ मौसम में इसे बंद रखा जाए।",
            possibleCausesEn = listOf(
                "Rear fog lamp intentionally or accidentally turned ON"
            ),
            possibleCausesHi = listOf(
                "रियर फॉग लाइट का स्विच चालू है"
            ),
            immediateActionEn = "Normal when driving in heavy fog/rain. Switch OFF in clear weather because its bright glare blinds drivers behind you.",
            immediateActionHi = "केवल घने कोहरे में ही चालू रखें। साफ मौसम में तुरंत बंद करें वरना पीछे वाले ड्राइवर की आंखें चौंधियाती हैं।",
            driveabilitySummaryEn = "ACTIVE STATUS — Turn OFF in clear weather.",
            driveabilitySummaryHi = "सक्रिय स्थिति — साफ मौसम में बंद रखें।",
            troubleshootingSteps = listOf(
                "Check the fog-lamp switch on the dashboard or steering column stalk and twist back to OFF.",
                "If lit without switching ON, check trailer socket or tail lamp moisture."
            ),
            troubleshootingStepsHi = listOf(
                "डैशबोर्ड या लीवर पर रियर फॉग लाइट का स्विच बंद करें।",
                "स्विच बंद होने पर भी दिखे तो टेल-लैंप सॉकेट में नमी की जांच करें।"
            ),
            preventionTipsEn = listOf(
                "Avoid confusing rear fog light switch with front fog lights in clear night traffic."
            ),
            preventionTipsHi = listOf(
                "साफ रात में गलती से रियर फॉग लाइट न चलाएं।"
            ),
            manufacturerNoteEn = "Points RIGHT in Amber/Yellow (front fog points LEFT in Green).",
            manufacturerNoteHi = "रियर फॉग आइकन पीला व दाईं ओर इशारा करता है।"
        ),

        // ==================== CAT 11: FUEL SYSTEM ====================
        CarWarningLight(
            id = "fuel_cap_loose",
            officialName = "Loose Fuel Filler Cap / EVAP Seal Indicator",
            englishName = "Fuel Cap Loose / Check Cap",
            hindiName = "फ्यूल ढक्कन ढीला है",
            shortTitle = "Fuel Cap",
            category = WarningLightCategory.FUEL_SYSTEM,
            severity = WarningLightSeverity.WARNING_YELLOW,
            indicatorColor = WarningIndicatorColor.YELLOW,
            warningLevel = WarningLevel.MEDIUM,
            symbolType = WarningSymbolType.WARNING,
            vehicleTypes = listOf(VehicleApplicability.PETROL, VehicleApplicability.CNG, VehicleApplicability.HYBRID),
            iconColor = yellow,
            colorName = "Yellow",
            keywords = listOf("fuel cap", "gas cap", "evap", "petrol cap", "loose", "p0455", "p0457"),
            meaningEn = "The petrol filler cap is loose, cross-threaded, missing, or has a cracked rubber O-ring, allowing fuel vapors to escape.",
            meaningHi = "पेट्रोल टैंक का ढक्कन ढीला रह गया है या उसकी रबर सील खराब है, जिससे टैंक से भाप बाहर निकल रही है।",
            whyAppearsEn = "EVAP leak detection test noticed vacuum/pressure failure in the sealed fuel vapor tank.",
            whyAppearsHi = "फ्यूल भरवाने के बाद ढक्कन सही से 'क्लिक' करके बंद न होने पर EVAP सेंसर यह अलर्ट देता है।",
            possibleCausesEn = listOf(
                "Fuel cap not tightened after refueling",
                "Cracked or dry rubber O-ring on the fuel cap",
                "EVAP purge valve leak"
            ),
            possibleCausesHi = listOf(
                "पेट्रोल भरवाने के बाद ढक्कन ढीला रह जाना",
                "ढक्कन की रबर गैस्केट कटना या सूखना",
                "EVAP कनिस्टर या पर्ज वाल्व में लीक"
            ),
            immediateActionEn = "Stop safely, shut off the engine, and tighten the fuel filler cap until it clicks 2–3 times.",
            immediateActionHi = "सुरक्षित रुककर फ्यूल टैंक का ढक्कन तब तक कसें जब तक 2–3 बार 'क्लिक' की आवाज़ न आए।",
            driveabilitySummaryEn = "SAFE TO DRIVE — Tighten fuel cap until it clicks.",
            driveabilitySummaryHi = "चलाना सुरक्षित — टैंक का ढक्कन कसकर बंद करें।",
            troubleshootingSteps = listOf(
                "Open fuel flap and unscrew cap, check that the black rubber gasket is clean and intact.",
                "Tighten cap clockwise until you hear 2–3 solid clicks.",
                "Drive a few short trips — the indicator usually clears automatically after EVAP re-test."
            ),
            troubleshootingStepsHi = listOf(
                "फ्यूल फ्लैप खोलें, ढक्कन की काली रबर सील साफ व साबुत है या नहीं देखें।",
                "ढक्कन को 2–3 क्लिक आवाज़ आने तक कस दें।",
                "1–2 ट्रिप चलाने के बाद यह चेतावनी अपने-आप हट जाती है।"
            ),
            preventionTipsEn = listOf(
                "Always confirm the fuel attendant clicks the petrol cap shut before leaving the pump."
            ),
            preventionTipsHi = listOf(
                "पेट्रोल पंप पर ईंधन भरवाने के बाद ढक्कन क्लिक होने की पुष्टि जरूर करें।"
            ),
            manufacturerNoteEn = "On cars without a dedicated cap icon, a loose fuel cap triggers the standard Check Engine / MIL lamp (P0455/P0457).",
            manufacturerNoteHi = "कई कारों में अलग आइकन न होने पर ढीले ढक्कन से चेक इंजन लाइट (P0455/P0457) भी जलती है।"
        ),

        // ==================== CAT 12: DIESEL ENGINE & DPF ====================
        CarWarningLight(
            id = "high_exhaust_temp",
            officialName = "High Exhaust System Temperature (HEST) Indicator",
            englishName = "High Exhaust Temp (HEST)",
            hindiName = "एग्जॉस्ट तापमान बहुत अधिक",
            shortTitle = "High Exhaust",
            category = WarningLightCategory.DIESEL_DPF,
            severity = WarningLightSeverity.WARNING_YELLOW,
            indicatorColor = WarningIndicatorColor.YELLOW,
            warningLevel = WarningLevel.HIGH,
            symbolType = WarningSymbolType.STATUS,
            vehicleTypes = listOf(VehicleApplicability.DIESEL, VehicleApplicability.JCB_MACHINERY),
            iconColor = yellow,
            colorName = "Yellow",
            keywords = listOf("hest", "exhaust temp", "egt", "regen", "dpf", "hot", "stage v"),
            meaningEn = "Active DPF regeneration is burning soot at 600°C+. Exhaust tailpipe and underbody DPF canister are extremely hot.",
            meaningHi = "DPF ऑटो-क्लीनिंग (रेजेनरेशन) चालू होने के कारण एग्जॉस्ट साइलेंसर बहुत तेज़ गर्म (600°C+) हो गया है।",
            whyAppearsEn = "EGT sensors read high tailpipe heat during active DPF soot burn-off — normal during regen, but fire hazard if parked over dry grass.",
            whyAppearsHi = "DPF सफाई के दौरान साइलेंसर से अत्यधिक गर्मी निकलने पर यह सुरक्षा चेतावनी दिखती है।",
            possibleCausesEn = listOf(
                "Normal active or parked DPF regeneration in progress",
                "Faulty Exhaust Gas Temperature (EGT) sensor if lit on cold engine"
            ),
            possibleCausesHi = listOf(
                "DPF रेजेनरेशन प्रक्रिया चालू होना (सामान्य)",
                "ठंडे इंजन पर ही दिखे तो EGT सेंसर की खराबी"
            ),
            immediateActionEn = "Do NOT park or idle over dry grass, dry leaves, spilled fuel, or flammable materials. Keep bystanders away from the exhaust pipe.",
            immediateActionHi = "सूखी घास, पत्तों, तेल या किसी ज्वलनशील चीज़ के ऊपर गाड़ी/JCB बिल्कुल पार्क न करें — साइलेंसर से आग लग सकती है।",
            driveabilitySummaryEn = "HOT EXHAUST HAZARD — Keep clear of dry grass & flammables.",
            driveabilitySummaryHi = "तेज़ गर्म साइलेंसर — सूखी घास व ज्वलनशील चीज़ों से दूर रखें।",
            troubleshootingSteps = listOf(
                "Move to clean concrete or open bare ground if performing stationary DPF regeneration.",
                "Allow the regen cycle to finish smoothly; wait 10 minutes before shutting off engine or inspecting underbody.",
                "If light stays ON permanently even on a cold start, inspect EGT sensor resistance and wiring."
            ),
            troubleshootingStepsHi = listOf(
                "अगर मशीन खड़ी है तो पक्की ज़मीन या खाली जगह पर ही रीजेन पूरा होने दें।",
                "रीजेन पूरा होने तक न रुकें; बंद करने के बाद साइलेंसर के पास न जाएं।",
                "ठंडे इंजन में भी लाइट जलती रहे तो EGT सेंसर चेक कराएं।"
            ),
            preventionTipsEn = listOf(
                "Never interrupt active regeneration inside enclosed garages or dry fields."
            ),
            preventionTipsHi = listOf(
                "बंद गैराज या सूखे खेतों में कभी भी डीजल रीजेनरेशन न चलाएं।"
            ),
            manufacturerNoteEn = "Standard on JCB Stage V / Tier 4F construction equipment, Tata/Ashok Leyland BS6 trucks, and heavy SUVs.",
            manufacturerNoteHi = "JCB Stage V, BS6 ट्रक और डीज़ल SUV में यह आइकन प्रमुखता से आता है।"
        ),

        // ==================== CAT 13: ADBLUE / DEF ====================
        CarWarningLight(
            id = "adblue_level_low",
            officialName = "Diesel Exhaust Fluid (DEF / AdBlue) Low Level",
            englishName = "AdBlue / DEF Level Low",
            hindiName = "AdBlue / DEF यूरिया कम है",
            shortTitle = "AdBlue Low",
            category = WarningLightCategory.ADBLUE_DEF,
            severity = WarningLightSeverity.WARNING_YELLOW,
            indicatorColor = WarningIndicatorColor.YELLOW,
            warningLevel = WarningLevel.MEDIUM,
            symbolType = WarningSymbolType.WARNING,
            vehicleTypes = listOf(VehicleApplicability.DIESEL, VehicleApplicability.JCB_MACHINERY),
            iconColor = yellow,
            colorName = "Yellow",
            keywords = listOf("adblue", "def", "urea", "scr", "bs6", "no restart", "diesel fluid"),
            meaningEn = "The AdBlue / Diesel Exhaust Fluid (DEF) tank is running low. Once completely empty, BS6 / Stage V laws prevent the engine from restarting after shutoff.",
            meaningHi = "गाड़ी या JCB के AdBlue (DEF/यूरिया) टैंक में लिक्विड कम बचा है। पूरा खत्म होने पर इंजन बंद करने के बाद दोबारा स्टार्ट नहीं होगा।",
            whyAppearsEn = "DEF tank level sensor warns driver typically with ~1,500–2,400 km (or ~10 machine hours) remaining.",
            whyAppearsHi = "DEF टैंक लगभग 15–20% से नीचे आने पर यह चेतावनी बार-बार रिमाइंडर और बची दूरी दिखाती है।",
            possibleCausesEn = listOf(
                "Normal DEF consumption (requires refilling every 5,000–10,000 km)",
                "DEF tank leak or crystallized level sensor"
            ),
            possibleCausesHi = listOf(
                "सामान्य खपत के कारण टैंक खाली होना",
                "DEF टैंक से रिसाव या सेंसर पर सफेद क्रिस्टल जमना"
            ),
            immediateActionEn = "Top up with ISO 22241 certified pure AdBlue / DEF soon. NEVER pour DEF into the diesel tank or diesel into the DEF tank.",
            immediateActionHi = "जल्द असली ISO 22241 AdBlue (DEF) डलवाएं। सावधान: कभी भी DEF को डीज़ल टैंक में न डालें!",
            driveabilitySummaryEn = "REFILL DEF SOON — Engine will refuse restart at 0 km.",
            driveabilitySummaryHi = "जल्द DEF भरवाएं — 0 होने पर इंजन स्टार्ट नहीं होगा।",
            troubleshootingSteps = listOf(
                "Locate the blue DEF filler cap (next to diesel cap or inside engine/boot side).",
                "Pour fresh sealed ISO 22241 AdBlue (typically 5–15 liters) using a clean dedicated funnel.",
                "Turn ignition ON (without starting) for 30 seconds so the DEF level sensor resets before driving."
            ),
            troubleshootingStepsHi = listOf(
                "नीले रंग वाला AdBlue ढक्कन खोलें (कभी डीज़ल टैंक में न डालें)।",
                "साफ कीप से सील्ड ISO 22241 प्रमाणित AdBlue भरें।",
                "भरने के बाद चाबी ON करके 30 सेकंड रुकें ताकि लेवल सेंसर रीसेट हो सके।"
            ),
            preventionTipsEn = listOf(
                "Always buy sealed, fresh AdBlue stored away from direct sunlight; expired urea crystallizes and ruins injectors."
            ),
            preventionTipsHi = listOf(
                "हमेशा धूप से बचाकर रखा गया ताज़ा व सीलबंद AdBlue ही इस्तेमाल करें।"
            ),
            manufacturerNoteEn = "If ignored until countdown reaches zero, 'No Engine Restart' locks out the starter until filled.",
            manufacturerNoteHi = "काउंटडाउन शून्य होने पर 'No Restart' लॉक लग जाता है।"
        ),
        CarWarningLight(
            id = "adblue_scr_fault",
            officialName = "AdBlue / SCR Dosing & Quality System Fault",
            englishName = "AdBlue / SCR Dosing Fault",
            hindiName = "AdBlue / SCR सिस्टम फॉल्ट",
            shortTitle = "SCR / DEF Fault",
            category = WarningLightCategory.ADBLUE_DEF,
            severity = WarningLightSeverity.WARNING_YELLOW,
            indicatorColor = WarningIndicatorColor.YELLOW,
            warningLevel = WarningLevel.HIGH,
            symbolType = WarningSymbolType.WARNING,
            vehicleTypes = listOf(VehicleApplicability.DIESEL, VehicleApplicability.JCB_MACHINERY),
            iconColor = yellow,
            colorName = "Yellow",
            keywords = listOf("scr", "dosing", "adblue fault", "nox", "def pump", "dcu", "0x3d"),
            meaningEn = "The Selective Catalytic Reduction (SCR) dosing pump, DEF injector, NOx sensor, or urea quality sensor has failed. Power derate and no-restart countdown may start.",
            meaningHi = "AdBlue स्प्रे करने वाले SCR पंप, डोज़िंग इंजेक्टर, NOx सेंसर या यूरिया क्वालिटी में खराबी आई है। कुछ घंटे बाद स्पीड लॉक हो सकती है।",
            whyAppearsEn = "DCU / ECU detected low DEF dosing pressure (<5 bar), crystallized injector tip, contaminated DEF, or NOx sensor failure.",
            whyAppearsHi = "मिलावटी DEF, चोक डोज़िंग इंजेक्टर, खराब DEF पंप या NOx सेंसर फेल होने पर यह अलर्ट आता है।",
            possibleCausesEn = listOf(
                "Water-diluted or contaminated AdBlue triggering quality error",
                "White urea crystals blocking the SCR dosing injector nozzle",
                "Failed DEF supply pump/heater or downstream NOx sensor"
            ),
            possibleCausesHi = listOf(
                "मिलावटी या पुराना AdBlue (यूरिया क्वालिटी एरर)",
                "SCR इंजेक्टर पर सफेद यूरिया क्रिस्टल जमना",
                "DEF डोज़िंग पंप या NOx सेंसर खराब होना"
            ),
            immediateActionEn = "Do NOT turn off the engine in remote areas if a no-restart warning is active; head straight to a workshop for SCR diagnostics.",
            immediateActionHi = "अगर नो-रीस्टार्ट काउंटडाउन चल रहा हो तो सुनसान जगह पर इंजन बंद न करें; सीधे वर्कशॉप जाकर स्कैन कराएं।",
            driveabilitySummaryEn = "CHECK SCR SOON — Derate / no-restart countdown risk.",
            driveabilitySummaryHi = "जल्द SCR चेक कराएं — पावर कम व लॉक होने का खतरा।",
            troubleshootingSteps = listOf(
                "Scan DCU/ECM for SCR codes (e.g., SPN 3361/4334 dosing pressure, P20EE SCR efficiency).",
                "Test DEF concentration with a refractometer (must be 32.5% urea); drain and flush tank if contaminated.",
                "Remove and soak crystallized DEF dosing nozzle in warm distilled water, and test pump pressure (~5–9 bar)."
            ),
            troubleshootingStepsHi = listOf(
                "DCU/ECM स्कैन कर कोड पढ़ें (जैसे P20EE या SPN 3361/4334)।",
                "रिफ्रैक्टोमीटर से DEF शुद्धता (32.5% यूरिया) जांचें; खराब होने पर टैंक साफ करें।",
                "डोज़िंग नोजल पर जमा सफेद क्रिस्टल गुनगुने डिस्टिल्ड पानी से साफ करें व पंप प्रेशर जांचें।"
            ),
            preventionTipsEn = listOf(
                "Never dilute AdBlue with tap water or store in open metal cans."
            ),
            preventionTipsHi = listOf(
                "AdBlue में कभी सादा पानी न मिलाएं और न ही खुले डिब्बे में रखें।"
            ),
            manufacturerNoteEn = "On JCB Stage V machines, DCU (0x3D) logs SPN/FMI faults that progressively derate engine torque.",
            manufacturerNoteHi = "JCB Stage V मशीनों में DCU (0x3D) मॉड्यूल यह कोड दर्ज करके टॉर्क कम कर देता है।"
        ),
        CarWarningLight(
            id = "egr_valve_fault",
            officialName = "Exhaust Gas Recirculation (EGR) Fault Indicator",
            englishName = "EGR Valve / Emissions Fault",
            hindiName = "EGR वाल्व / एमिशन फॉल्ट",
            shortTitle = "EGR Fault",
            category = WarningLightCategory.ADBLUE_DEF,
            severity = WarningLightSeverity.WARNING_YELLOW,
            indicatorColor = WarningIndicatorColor.YELLOW,
            warningLevel = WarningLevel.HIGH,
            symbolType = WarningSymbolType.WARNING,
            vehicleTypes = allIceVehicles + VehicleApplicability.JCB_MACHINERY,
            iconColor = yellow,
            colorName = "Yellow",
            keywords = listOf("egr", "exhaust gas", "p0400", "p0401", "p046c", "soot", "black smoke"),
            meaningEn = "The EGR valve is stuck open/closed with carbon soot or its position feedback sensor is out of range, causing black smoke, knocking, or poor pickup.",
            meaningHi = "इंजन का EGR वाल्व कार्बन जमने से जाम हो गया है या उसका सेंसर खराब है। इससे काला धुआं, मिसिंग या पिकअप कम हो सकता है।",
            whyAppearsEn = "ECU commanded EGR opening/closing but intake MAF flow or EGR potentiometer voltage did not respond properly.",
            whyAppearsHi = "जब ECU के आदेश के अनुसार EGR वाल्व नहीं खुलता/बंद होता या पोजीशन फीडबैक गलत मिलता है तब यह चेतावनी आती है।",
            possibleCausesEn = listOf(
                "Soot & oil sludge jamming the EGR pintle/flap (P0400 / P0401)",
                "Failed EGR position feedback sensor (SPN 27 / P046C)",
                "Leaking EGR vacuum hose or clogged EGR cooler"
            ),
            possibleCausesHi = listOf(
                "कार्बन व ऑयल की कालिख से EGR वाल्व जाम होना (P0400/P0401)",
                "EGR पोजीशन सेंसर खराब होना (SPN 27 / P046C)",
                "वैक्यूम पाइप लीक या EGR कूलर चोक होना"
            ),
            immediateActionEn = "Vehicle can usually be driven gently to a workshop, though pickup may be sluggish and fuel economy drops.",
            immediateActionHi = "गाड़ी धीमे चलाकर वर्कशॉप ले जा सकते हैं; अनावश्यक तेज़ रेस न दें और जल्द सफाई/स्कैन कराएं।",
            driveabilitySummaryEn = "CHECK SOON — Expect sluggish pickup or black smoke.",
            driveabilitySummaryHi = "जल्द जांच कराएं — पिकअप कम व काला धुआं आ सकता है।",
            troubleshootingSteps = listOf(
                "Scan OBD/JCB codes (P0400–P0409 or SPN 27) to see if valve is stuck open, closed, or electrical.",
                "Remove and clean carbon buildup from EGR valve and intake manifold elbow.",
                "Check EGR stepper motor coil resistance and 5V reference wiring; perform ECU valve adaptation."
            ),
            troubleshootingStepsHi = listOf(
                "स्कैनर से P0400–P0409 या SPN 27 कोड चेक करें।",
                "EGR वाल्व व इंटेक एल्बो खोलकर जमे हुए कार्बन की सफाई करें।",
                "5V सप्लाई वायर और मोटर चेक कर ECU से वाल्व कैलिब्रेट कराएं।"
            ),
            preventionTipsEn = listOf(
                "Clean EGR and intake tract every 50,000–60,000 km on diesel vehicles."
            ),
            preventionTipsHi = listOf(
                "डीज़ल गाड़ियों में हर 50,000–60,000 किमी पर EGR वाल्व की सफाई करवाएं।"
            ),
            manufacturerNoteEn = "Often paired with Check Engine light on passenger cars or specific exhaust/EGR lamp on trucks & JCB.",
            manufacturerNoteHi = "पैसेंजर कारों में यह चेक इंजन के साथ और ट्रकों/JCB में अलग उत्सर्जन लैंप के रूप में दिखता है।"
        ),

        // ==================== CAT 14: TRANSMISSION & GEARBOX ====================
        CarWarningLight(
            id = "transmission_overheat",
            officialName = "Transmission / Gearbox Fluid Temperature High",
            englishName = "Transmission Overheating",
            hindiName = "गियरबॉक्स / ट्रांसमिशन ओवरहीट",
            shortTitle = "Gearbox Hot",
            category = WarningLightCategory.TRANSMISSION_GEARBOX,
            severity = WarningLightSeverity.CRITICAL_RED,
            indicatorColor = WarningIndicatorColor.RED,
            warningLevel = WarningLevel.CRITICAL,
            symbolType = WarningSymbolType.WARNING,
            vehicleTypes = allVehicles,
            iconColor = red,
            colorName = "Red",
            keywords = listOf("transmission overheat", "gearbox hot", "atf", "dct", "dsg", "amt", "cvt"),
            meaningEn = "Automatic/DCT/AMT/CVT or JCB Shuttle gearbox fluid has overheated (>125–140°C). Clutch packs or torque converter can burn if you keep driving.",
            meaningHi = "ऑटोमैटिक/AMT/DCT गियरबॉक्स या JCB शटल ट्रांसमिशन का ऑयल बहुत ज़्यादा गर्म हो गया है। लगातार चलाने से क्लच प्लेट जल सकती है।",
            whyAppearsEn = "Transmission fluid temperature (TFT) sensor exceeded critical limit during crawling traffic, mud recovery, or towing.",
            whyAppearsHi = "बंपर-टू-बंपर ट्रैफिक में बार-बार क्लच रगड़ने, कीचड़ में फंसने या कूलर चोक होने से ट्रांसमिशन ऑयल गर्म हो जाता है।",
            possibleCausesEn = listOf(
                "Creeping in steep uphill traffic (AMT/DCT dry clutch overheat)",
                "Low or degraded ATF / transmission oil",
                "Blocked transmission oil cooler or mud packed under JCB belly plate"
            ),
            possibleCausesHi = listOf(
                "खड़ी चढ़ाई के जाम में बार-बार धीरे रेंगना (AMT/DCT क्लच गर्म होना)",
                "गियरबॉक्स ऑयल (ATF) कम या खराब होना",
                "ट्रांसमिशन ऑयल कूलर चोक होना"
            ),
            immediateActionEn = "Pull over safely, shift to Park (P) or Neutral (N) — do NOT shut off immediately for 2–3 mins so cooler circulates, or wait 15–20 mins to cool down.",
            immediateActionHi = "सुरक्षित रुकें, गाड़ी Neutral (N) या Park (P) में डालें और 15–20 मिनट गियरबॉक्स ठंडा होने दें।",
            driveabilitySummaryEn = "STOP & COOL GEARBOX — Prevent clutch/gearbox failure.",
            driveabilitySummaryHi = "रुककर गियरबॉक्स ठंडा करें — क्लच जलने से बचाएं।",
            troubleshootingSteps = listOf(
                "Park safely in P/N with handbrake engaged and allow gearbox 15–20 minutes to cool.",
                "Inspect underbody and radiator/oil cooler for ATF leaks or blocked cooler fins.",
                "If recurring in traffic, get ATF level/quality checked and scan TCM for clutch slip codes."
            ),
            troubleshootingStepsHi = listOf(
                "हैंडब्रेक लगाकर N या P में 15–20 मिनट ठंडा होने दें।",
                "गियरबॉक्स व ऑयल कूलर के नीचे से लीकेज या जमी मिट्टी की जांच करें।",
                "बार-बार आने पर ATF ऑयल बदलवाएं व TCM स्कैन कराएं।"
            ),
            preventionTipsEn = listOf(
                "In long traffic stops with AMT/DCT, shift to Neutral instead of holding the car on the accelerator or brake in Drive."
            ),
            preventionTipsHi = listOf(
                "AMT/DCT गाड़ी को लंबे जाम में हमेशा Neutral (N) में रखें और पहाड़ी जाम में क्रॉल न करें।"
            ),
            manufacturerNoteEn = "Common on Tata/Maruti AMT, Hyundai/Kia/VW DCT/DSG, and JCB Powershift/Synchro Shuttle transmissions.",
            manufacturerNoteHi = "AMT, DCT/DSG कारों और JCB शटल ट्रांसमिशन में यह थर्मामीटर-गियर आइकन बहुत महत्वपूर्ण है।"
        ),
        CarWarningLight(
            id = "gearbox_fault",
            officialName = "Automatic / Automated Transmission Malfunction",
            englishName = "Gearbox / Transmission Fault",
            hindiName = "गियरबॉक्स / ट्रांसमिशन खराबी",
            shortTitle = "Gearbox Fault",
            category = WarningLightCategory.TRANSMISSION_GEARBOX,
            severity = WarningLightSeverity.WARNING_YELLOW,
            indicatorColor = WarningIndicatorColor.YELLOW,
            warningLevel = WarningLevel.HIGH,
            symbolType = WarningSymbolType.WARNING,
            vehicleTypes = allVehicles,
            iconColor = yellow,
            colorName = "Yellow",
            keywords = listOf("gearbox", "transmission", "tcm", "amt", "dsg", "shift", "cog"),
            meaningEn = "The Transmission Control Module (TCM) logged a shift solenoid, mechatronic pressure, clutch actuator, or speed-sensor fault. Gears may lock in 2nd/3rd gear.",
            meaningHi = "गियरबॉक्स कंट्रोल मॉड्यूल (TCM) ने शिफ्ट सोलेनॉइड, क्लच एक्ट्यूएटर या गियर सेंसर में फॉल्ट पकड़ा है। गियर बदलना बंद या झटके आ सकते हैं।",
            whyAppearsEn = "TCM detected gear ratio mismatch, hydraulic mechatronic pressure drop, or gear selector switch error.",
            whyAppearsHi = "गियर शिफ्ट मोटर, सोलेनॉइड वाल्व, मेकाट्रॉनिक यूनिट या गियर लीवर सेंसर में खराबी पर यह लाइट जलती है।",
            possibleCausesEn = listOf(
                "Low hydraulic pressure in AMT/DSG mechatronic accumulator",
                "Faulty gear shift solenoid or output speed sensor",
                "Worn clutch plate or uncalibrated clutch bite point",
                "Weak 12V battery causing TCM communication glitches"
            ),
            possibleCausesHi = listOf(
                "AMT/DSG मेकाट्रॉनिक पंप में प्रेशर की कमी",
                "शिफ्ट सोलेनॉइड या आउटपुट स्पीड सेंसर की खराबी",
                "क्लच प्लेट घिसना या क्लच कैलिब्रेशन बिगड़ना",
                "कमज़ोर 12V बैटरी से TCM एरर आना"
            ),
            immediateActionEn = "Expect harsh shifts or missing gears (limp gear). Avoid reversing into tight spots and drive smoothly to a transmission specialist.",
            immediateActionHi = "गियर झटके से लग सकते हैं या केवल एक-दो गियर में लॉक हो सकता है; धीरे चलाकर वर्कशॉप जाएं।",
            driveabilitySummaryEn = "INSPECT SOON — Shifting may be restricted.",
            driveabilitySummaryHi = "जल्द जांच कराएं — गियर शिफ्टिंग सीमित हो सकती है।",
            troubleshootingSteps = listOf(
                "Restart ignition after 1 minute to test if gear selection returns smoothly.",
                "Scan TCM for P0700-series or U0101 lost-communication codes.",
                "Check transmission oil level, battery health, and perform clutch kiss-point relearn."
            ),
            troubleshootingStepsHi = listOf(
                "सुरक्षित जगह रुककर 1 मिनट के लिए इग्निशन बंद कर दोबारा स्टार्ट करें।",
                "स्कैनर से TCM में P0700 सीरीज के कोड पढ़ें।",
                "गियर ऑयल, बैटरी वोल्टेज जांचें और क्लच पॉइंट री-लर्न कराएं।"
            ),
            preventionTipsEn = listOf(
                "Change automatic/AMT hydraulic & transmission fluid strictly per OEM intervals even if called 'sealed'."
            ),
            preventionTipsHi = listOf(
                "हर 60,000 किमी पर ऑटोमैटिक गियर ऑयल जरूर बदलवाएं।"
            ),
            manufacturerNoteEn = "Displayed as a gear cog with an exclamation mark (!) inside.",
            manufacturerNoteHi = "यह गियर (चक्र) के अंदर विस्मयादिबोधक चिन्ह (!) के रूप में दिखता है।"
        ),
        CarWarningLight(
            id = "transmission_oil_pressure",
            officialName = "Transmission Hydraulic Oil Pressure Low Warning",
            englishName = "Transmission Oil Pressure Low",
            hindiName = "ट्रांसमिशन ऑयल प्रेशर कम",
            shortTitle = "Trans Oil Press",
            category = WarningLightCategory.TRANSMISSION_GEARBOX,
            severity = WarningLightSeverity.CRITICAL_RED,
            indicatorColor = WarningIndicatorColor.RED,
            warningLevel = WarningLevel.CRITICAL,
            symbolType = WarningSymbolType.WARNING,
            vehicleTypes = listOf(VehicleApplicability.DIESEL, VehicleApplicability.PETROL, VehicleApplicability.JCB_MACHINERY),
            iconColor = red,
            colorName = "Red",
            keywords = listOf("transmission pressure", "trans oil", "torque converter", "jcb transmission", "shuttle"),
            meaningEn = "Transmission charge pump / hydraulic clutch oil pressure has fallen critically low. Machine will lose drive or burn multi-plate wet clutches instantly.",
            meaningHi = "ट्रांसमिशन गियरबॉक्स का ऑयल प्रेशर खतरनाक रूप से कम हो गया है। चलाने पर टॉर्क कन्वर्टर व क्लच पैक तुरंत खराब हो सकते हैं।",
            whyAppearsEn = "Transmission pressure switch trips when charge pressure drops below safe engagement bar rating.",
            whyAppearsHi = "ट्रांसमिशन फ़िल्टर चोक होने, ऑयल कम होने या चार्ज पंप कमजोर होने पर प्रेशर स्विच यह लाल लाइट जलाता है।",
            possibleCausesEn = listOf(
                "Low transmission ATF / TO-4 oil from burst cooler hose",
                "Clogged spin-on transmission oil filter or suction strainer",
                "Failing transmission charge pump or faulty pressure switch"
            ),
            possibleCausesHi = listOf(
                "कूलर पाइप फटने से ट्रांसमिशन ऑयल कम होना",
                "ट्रांसमिशन फ़िल्टर या सक्शन स्ट्रेनर चोक होना",
                "ट्रांसमिशन चार्ज पंप या प्रेशर स्विच की खराबी"
            ),
            immediateActionEn = "STOP machine/vehicle immediately, shift to Neutral, and shut down engine to inspect transmission dipstick and cooler hoses.",
            immediateActionHi = "तुरंत वाहन/मशीन रोकें, न्यूट्रल कर इंजन बंद करें और ट्रांसमिशन ऑयल लेवल व होज़ पाइप जांचें।",
            driveabilitySummaryEn = "STOP IMMEDIATELY — Risk of total gearbox seizure.",
            driveabilitySummaryHi = "तुरंत रोकें — गियरबॉक्स जलने का गंभीर खतरा।",
            troubleshootingSteps = listOf(
                "Inspect under the transmission belly and oil cooler lines for fresh red/amber ATF leaks.",
                "Check transmission oil level on dipstick/sight glass per machine manual (idle vs off).",
                "Replace clogged spin-on transmission filter and verify charge pressure with a gauge."
            ),
            troubleshootingStepsHi = listOf(
                "गियरबॉक्स व ऑयल कूलर पाइप के नीचे लीकेज की जांच करें।",
                "मैनुअल के अनुसार ट्रांसमिशन डिपस्टिक/गेज पर ऑयल लेवल चेक करें।",
                "चोक ट्रांसमिशन फ़िल्टर बदलें और गेज से प्रेशर टेस्ट कराएं।"
            ),
            preventionTipsEn = listOf(
                "Change transmission filter and clean magnetic suction strainer every 500–1,000 hours on JCB machines."
            ),
            preventionTipsHi = listOf(
                "JCB मशीनों में हर 500–1,000 घंटे पर ट्रांसमिशन फ़िल्टर बदलें और स्ट्रेनर साफ करें।"
            ),
            manufacturerNoteEn = "Critical warning on JCB 3DX/4DX Powershift, heavy trucks, and automatic SUVs.",
            manufacturerNoteHi = "JCB 3DX/4DX, भारी ट्रकों व ऑटोमैटिक गाड़ियों में इसके साथ बज़र भी बजता है।"
        ),

        // ==================== CAT 15: STEERING SYSTEM ====================
        CarWarningLight(
            id = "steering_lock_warning",
            officialName = "Electronic Steering Column Lock (ESL / ELV) Warning",
            englishName = "Steering Lock Warning",
            hindiName = "स्टीयरिंग लॉक चेतावनी",
            shortTitle = "Steering Lock",
            category = WarningLightCategory.STEERING_SYSTEM,
            severity = WarningLightSeverity.WARNING_YELLOW,
            indicatorColor = WarningIndicatorColor.YELLOW,
            warningLevel = WarningLevel.HIGH,
            symbolType = WarningSymbolType.WARNING,
            vehicleTypes = allCarsIncludingEv,
            iconColor = yellow,
            colorName = "Yellow",
            keywords = listOf("steering lock", "esl", "elv", "column lock", "key", "turn wheel"),
            meaningEn = "The Electronic Steering Column Lock is jammed against the tyres or has an actuator fault, which may prevent the ignition from turning ON.",
            meaningHi = "इलेक्ट्रॉनिक स्टीयरिंग लॉक फंस गया है या उसकी मोटर काम नहीं कर रही, जिससे इग्निशन ऑन होने में दिक्कत आ सकती है।",
            whyAppearsEn = "Parking with wheels turned tight against a curb puts tension on the steering lock bolt, preventing release.",
            whyAppearsHi = "पहिए मोड़कर पार्क करने पर स्टीयरिंग पिन पर दबाव पड़ने से या ESL मोटर खराब होने पर यह चेतावनी आती है।",
            possibleCausesEn = listOf(
                "Front wheels jammed against a curb or parked at sharp angle",
                "Low 12V battery voltage starving the ESL actuator motor",
                "Failing Electronic Steering Lock (ESL/ELV) module"
            ),
            possibleCausesHi = listOf(
                "फुटपाथ से टकराकर या मोड़कर पहिया लॉक होने से तनाव पड़ना",
                "कमज़ोर 12V बैटरी से लॉक मोटर को पूरा करंट न मिलना",
                "ESL लॉक मोटर या मॉड्यूल खराब होना"
            ),
            immediateActionEn = "Wiggle the steering wheel gently left and right while pressing Start/Stop or turning the key to relieve tension on the lock bolt.",
            immediateActionHi = "स्टार्ट बटन दबाते या चाबी घुमाते समय स्टीयरिंग व्हील को हल्का बाएं-दाएं हिलाएं ताकि लॉक आसानी से खुल सके।",
            driveabilitySummaryEn = "RELEASE LOCK BEFORE START — If Red while driving, stop safely.",
            driveabilitySummaryHi = "स्टार्ट करने से पहले स्टीयरिंग हिलाकर लॉक खोलें।",
            troubleshootingSteps = listOf(
                "Turn steering wheel slightly left/right to take load off the lock pin and press Start button.",
                "Check 12V battery charge (>12.4V) and key fob battery.",
                "If Red Steering Lock error stays and car won't crank, have ESL module scanned before parking somewhere inconvenient."
            ),
            troubleshootingStepsHi = listOf(
                "स्टीयरिंग को हल्का बाएं-दाएं घुमाते हुए स्टार्ट बटन दबाएं।",
                "12V कार बैटरी और स्मार्ट की सेल की जांच करें।",
                "यदि लॉक न खुले तो गाड़ी बंद करने से पहले ही सर्विस सेंटर पर ESL स्कैन कराएं।"
            ),
            preventionTipsEn = listOf(
                "Straighten front wheels before switching off the ignition."
            ),
            preventionTipsHi = listOf(
                "गाड़ी बंद करने से पहले हमेशा आगे के पहिए सीधे कर लें।"
            ),
            manufacturerNoteEn = "Shown as a steering wheel next to a padlock symbol (Yellow = bound/service needed, Red = critical lock fault).",
            manufacturerNoteHi = "स्टीयरिंग व्हील के साथ ताले (Padlock) का चिन्ह स्टीयरिंग लॉक चेतावनी दर्शाता है।"
        ),

        // ==================== CAT 16: STABILITY / ESC / TRACTION ====================
        CarWarningLight(
            id = "traction_control_off",
            officialName = "Stability / Traction Control Manually Disabled (ESP OFF)",
            englishName = "Traction Control OFF",
            hindiName = "ट्रैक्शन कंट्रोल बंद (OFF)",
            shortTitle = "Traction OFF",
            category = WarningLightCategory.STABILITY_TRACTION,
            severity = WarningLightSeverity.WARNING_YELLOW,
            indicatorColor = WarningIndicatorColor.YELLOW,
            warningLevel = WarningLevel.INFORMATIONAL,
            symbolType = WarningSymbolType.STATUS,
            vehicleTypes = allCarsIncludingEv,
            iconColor = yellow,
            colorName = "Yellow",
            keywords = listOf("esp off", "tcs off", "esc off", "traction off", "drift", "snow"),
            meaningEn = "Traction Control / Electronic Stability Program has been manually switched OFF. Anti-skid protection and wheel-spin limiting are currently inactive.",
            meaningHi = "गाड़ी का ट्रैक्शन कंट्रोल / ESP सिस्टम मैनुअली बंद (OFF) किया गया है। फिसलने पर इलेक्ट्रॉनिक मदद अभी काम नहीं करेगी।",
            whyAppearsEn = "Driver pressed the 'ESP OFF' or 'TCS OFF' button (useful only briefly to rock free from deep mud or sand).",
            whyAppearsHi = "गहरे कीचड़ या रेत से निकालने के लिए बटन दबाकर ट्रैक्शन कंट्रोल बंद किया गया है।",
            possibleCausesEn = listOf(
                "ESP OFF / Traction Control OFF button pressed manually",
                "Certain 4x4 Low-Range (4L) modes automatically disable stability control"
            ),
            possibleCausesHi = listOf(
                "गलती से या जानबूझकर 'ESP OFF' बटन दब जाना",
                "4x4 Low (4L) गियर लगाने पर ऑटोमैटिक बंद होना"
            ),
            immediateActionEn = "Press the ESP/Traction button again to turn stability protection back ON for normal highway and wet-road driving.",
            immediateActionHi = "कीचड़ से निकलने के बाद सामान्य सड़क पर चलाने के लिए 'ESP' बटन दोबारा दबाकर इसे चालू (ON) कर लें।",
            driveabilitySummaryEn = "SYSTEM MANUALLY OFF — Re-enable ESP for normal roads.",
            driveabilitySummaryHi = "सिस्टम बंद है — सामान्य सड़क पर इसे वापस चालू करें।",
            troubleshootingSteps = listOf(
                "Locate the skidding-car 'OFF' button on the lower dashboard or center console and press it once.",
                "Verify the 'OFF' light disappears from the cluster; restart ignition if needed."
            ),
            troubleshootingStepsHi = listOf(
                "डैशबोर्ड या कंसोल पर फिसलती कार वाले 'OFF' बटन को एक बार दबाएं।",
                "देखें कि मीटर से OFF लाइट हट गई है (4L मोड से 2H में आने पर भी बंद होती है)।"
            ),
            preventionTipsEn = listOf(
                "Keep Traction Control / ESP ON during rain, highway speeds, and cornering."
            ),
            preventionTipsHi = listOf(
                "बारिश व हाईवे ड्राइविंग में ट्रैक्शन कंट्रोल हमेशा ON रखें।"
            ),
            manufacturerNoteEn = "Same skidding car icon as ESP, with the word 'OFF' underneath.",
            manufacturerNoteHi = "फिसलती हुई कार के आइकन के नीचे 'OFF' लिखा दिखता है।"
        ),

        // ==================== CAT 17: PARKING ASSIST & SENSORS ====================
        CarWarningLight(
            id = "parking_sensor_fault",
            officialName = "Park Distance Control (PDC / Parking Sensor) Fault",
            englishName = "Parking Sensor Fault",
            hindiName = "पार्किंग सेंसर खराबी",
            shortTitle = "Parking Sensor",
            category = WarningLightCategory.PARKING_ASSIST,
            severity = WarningLightSeverity.WARNING_YELLOW,
            indicatorColor = WarningIndicatorColor.YELLOW,
            warningLevel = WarningLevel.MEDIUM,
            symbolType = WarningSymbolType.WARNING,
            vehicleTypes = allCarsIncludingEv,
            iconColor = yellow,
            colorName = "Yellow",
            keywords = listOf("parking sensor", "pdc", "reverse sensor", "sonar", "ultrasonic", "bumper"),
            meaningEn = "One or more ultrasonic bumper parking sensors are dirty, iced over, unplugged, or failed. Reverse parking alerts may not beep properly.",
            meaningHi = "बंपर में लगे पार्किंग सेंसर में मिट्टी जमा है, तार कटा है या कोई सेंसर खराब हो गया है — रिवर्स बीप ठीक से नहीं आ सकती।",
            whyAppearsEn = "PDC module measures abnormal ultrasonic ring-down time or open wiring circuit on a bumper sensor.",
            whyAppearsHi = "बंपर के किसी अल्ट्रासोनिक सेंसर पर कीचड़ लगने, टक्कर से तार टूटने या सेंसर फेल होने पर यह अलर्ट आता है।",
            possibleCausesEn = listOf(
                "Mud, paint overspray, or heavy rain film covering bumper sensors",
                "Unplugged or damaged sensor harness behind rear/front bumper",
                "Failed ultrasonic sensor capsule"
            ),
            possibleCausesHi = listOf(
                "सेंसर के ऊपर सूखी मिट्टी, पेंट या पानी की मोटी परत जमा होना",
                "हल्की टक्कर से बंपर के अंदर सेंसर का तार निकलना",
                "कोई एक पार्किंग सेंसर खराब होना"
            ),
            immediateActionEn = "Clean all bumper sensors with a damp cloth and physically check mirrors/surroundings while reversing.",
            immediateActionHi = "बंपर पर लगे सभी गोल सेंसर साफ कपड़े से पोंछें और रिवर्स करते समय मिरर व पीछे खुद देखकर चलाएं।",
            driveabilitySummaryEn = "USE MIRRORS MANUALLY — Parking sensors may be offline.",
            driveabilitySummaryHi = "मिरर देखकर रिवर्स करें — पार्किंग सेंसर बंद हो सकते हैं।",
            troubleshootingSteps = listOf(
                "Wipe clean every round parking sensor on the front and rear bumpers.",
                "Put ignition ON and Reverse gear (engine off, handbrake ON) and listen closely or touch each sensor lightly — working sensors emit a faint rapid ticking/buzz.",
                "Replace the silent/dead sensor or repair pinched bumper harness."
            ),
            troubleshootingStepsHi = listOf(
                "आगे व पीछे के बंपर पर लगे सभी गोल सेंसर गीले कपड़े से साफ करें।",
                "इंजन बंद व हैंडब्रेक लगाकर रिवर्स गियर डालें — सही सेंसर से हल्की टिक-टिक आवाज़/कंपन आती है।",
                "जो सेंसर शांत हो उसका वायर या वह सेंसर बदलवाएं।"
            ),
            preventionTipsEn = listOf(
                "Keep bumper sensors free from thick wax polish and mud."
            ),
            preventionTipsHi = listOf(
                "बंपर पॉलिश या कीचड़ से सेंसर को साफ रखें।"
            ),
            manufacturerNoteEn = "Shown as 'P' next to radar waves and a traffic cone (or 'Check Sonar / Parking Aid' message).",
            manufacturerNoteHi = "अक्सर 'P' के साथ रडार तरंगें और ट्रैफिक कोन के आइकन में दिखता है।"
        ),
        CarWarningLight(
            id = "rear_cross_traffic",
            officialName = "Rear Cross Traffic / AEB Blind Spot Alert",
            englishName = "Rear Cross Traffic / AEB",
            hindiName = "रियर क्रॉस ट्रैफिक / AEB अलर्ट",
            shortTitle = "Cross Traffic",
            category = WarningLightCategory.PARKING_ASSIST,
            severity = WarningLightSeverity.WARNING_YELLOW,
            indicatorColor = WarningIndicatorColor.YELLOW,
            warningLevel = WarningLevel.MEDIUM,
            symbolType = WarningSymbolType.WARNING,
            vehicleTypes = allCarsIncludingEv,
            iconColor = yellow,
            colorName = "Yellow",
            keywords = listOf("rcta", "rear cross traffic", "aeb", "blind spot", "radar", "bsm", "adas"),
            meaningEn = "Either the rear bumper corner radar detects approaching side traffic while reversing, OR the RCTA/Blind-Spot/AEB radar sensor is blocked or faulted.",
            meaningHi = "रिवर्स करते समय बगल से कोई गाड़ी आ रही है, या बंपर में लगा रडार (RCTA / AEB / ब्लाइंड स्पॉट) ब्लॉक या खराब हो गया है।",
            whyAppearsEn = "Corner millimeter-wave radars behind the rear bumper alert to hidden crossing traffic or flag blockage.",
            whyAppearsHi = "बंपर के कोने में लगे रडार सेंसर द्वारा क्रॉसिंग ट्रैफिक दिखने या सेंसर पर कीचड़ लगने पर यह चेतावनी आती है।",
            possibleCausesEn = listOf(
                "Crossing vehicle/bike approaching while backing out (active alert)",
                "Thick mud, bumper stickers, or metal bumper guard blocking corner radar",
                "Misaligned radar bracket after a minor rear corner tap"
            ),
            possibleCausesHi = listOf(
                "पार्किंग से बैक करते समय बगल से वाहन/बाइक आना",
                "पीछे के बंपर पर कीचड़, स्टीकर या लोहे का बंपर गार्ड रडार को ढकना",
                "हल्की टक्कर से रडार ब्रैकेट टेढ़ा होना"
            ),
            immediateActionEn = "STOP reversing immediately if alerting while backing out; if steady fault light, clean rear bumper corners and avoid aftermarket metal rear guards.",
            immediateActionHi = "बैक करते समय अलर्ट बजे तो तुरंत ब्रेक लगाएं। अगर लाइट लगातार रहे तो बंपर कोनों से कीचड़ या गार्ड हटाएं।",
            driveabilitySummaryEn = "STOP IF REVERSING • Clean rear bumper radar corners.",
            driveabilitySummaryHi = "बैक करते समय तुरंत रुकें • बंपर रडार कोने साफ रखें।",
            troubleshootingSteps = listOf(
                "Inspect left and right corners of rear bumper and windshield camera for mud or metallic stickers.",
                "Remove metallic aftermarket rear bull-bars if interfering with corner radar.",
                "Get ADAS radar calibration done after any rear bumper repainting or repair."
            ),
            troubleshootingStepsHi = listOf(
                "पीछे के बंपर के दोनों कोनों व विंडशील्ड कैमरे से धूल-कीचड़ साफ करें।",
                "लोहे का रियर गार्ड रडार के सामने आ रहा हो तो हटवाएं।",
                "बंपर रिपेयर/पेंट के बाद ADAS रडार कैलिब्रेशन करवाएं।"
            ),
            preventionTipsEn = listOf(
                "Never stick thick metallic decals or bull-bars over ADAS radar zones."
            ),
            preventionTipsHi = listOf(
                "रडार वाले बंपर पर कभी भारी पेंट पुट्टी या मेटल गार्ड न लगवाएं।"
            ),
            manufacturerNoteEn = "Equipped on ADAS-enabled Tata Safari/Harrier, Mahindra XUV700, Hyundai, Kia, MG, and Honda models.",
            manufacturerNoteHi = "ADAS वाली नई Tata, Mahindra, Hyundai, Kia, MG व Honda गाड़ियों में यह रडार फीचर होता है।"
        ),

        // ==================== CAT 18: JCB & HEAVY CONSTRUCTION MACHINERY ====================
        CarWarningLight(
            id = "jcb_hydraulic_oil_temp",
            officialName = "Hydraulic Oil Temperature High Warning (Machinery)",
            englishName = "Hydraulic Oil Temp High",
            hindiName = "हाइड्रोलिक ऑयल बहुत गर्म",
            shortTitle = "Hyd Oil Temp",
            category = WarningLightCategory.JCB_MACHINERY,
            severity = WarningLightSeverity.CRITICAL_RED,
            indicatorColor = WarningIndicatorColor.RED,
            warningLevel = WarningLevel.CRITICAL,
            symbolType = WarningSymbolType.WARNING,
            vehicleTypes = listOf(VehicleApplicability.JCB_MACHINERY),
            iconColor = red,
            colorName = "Red",
            keywords = listOf("jcb", "hydraulic", "oil temp", "overheat", "3dx", "4dx", "excavator", "boom"),
            meaningEn = "Hydraulic tank/system oil temperature has exceeded safe operating limits (~95–105°C). Seals, O-rings, hoses, and the main hydraulic pump can fail quickly.",
            meaningHi = "JCB/मशीन के हाइड्रोलिक ऑयल का तापमान बहुत ज़्यादा बढ़ गया है। लगातार चलाने से ऑयल सील, होज़ पाइप और मेन हाइड्रोलिक पंप खराब हो सकते हैं।",
            whyAppearsEn = "Hydraulic oil temperature switch trips when clogged oil cooler, low hydraulic fluid, or stuck relief valve overheats oil.",
            whyAppearsHi = "हाइड्रोलिक ऑयल कूलर चोक होने, ऑयल कम होने या रिलीफ वाल्व लगातार बाईपास होने पर ऑयल बहुत गर्म हो जाता है।",
            possibleCausesEn = listOf(
                "Dust, straw, or mud clogging the hydraulic oil cooler radiator core",
                "Low hydraulic oil level in sight glass",
                "Stuck hydraulic main relief valve or worn pump causing internal bypass heat",
                "Continuous heavy rock-breaker work without cooling breaks"
            ),
            possibleCausesHi = listOf(
                "हाइड्रोलिक ऑयल कूलर की जाली में धूल/भूसा भरना",
                "टैंक में हाइड्रोलिक ऑयल का स्तर कम होना",
                "मेन रिलीफ वाल्व अटकना या पंप के अंदर इंटरनल लीकेज",
                "लगातार हैवी ब्रेकर चलाने से ऑयल गरम होना"
            ),
            immediateActionEn = "Lower loader bucket & excavator boom safely to the ground, stop digging, run engine at low idle 2–3 mins (if fan spins) to cool, then shut off and clean cooler.",
            immediateActionHi = "बकेट व बूम को सुरक्षित ज़मीन पर टिकाएं, खुदाई तुरंत बंद करें और 2–3 मिनट लो-आइडल पर ठंडा कर मशीन बंद करें।",
            driveabilitySummaryEn = "STOP HYDRAULIC WORK — Lower boom & let oil cool.",
            driveabilitySummaryHi = "खुदाई तुरंत रोकें — बूम नीचे रखकर ऑयल ठंडा होने दें।",
            troubleshootingSteps = listOf(
                "Wait for hydraulic oil to cool; check oil level on the hydraulic tank sight glass with boom parked correctly.",
                "Blow compressed air carefully through the hydraulic cooler fins to clear packed dust.",
                "Check hydraulic filter and verify no lever/spool is partially stuck forcing oil over relief valve."
            ),
            troubleshootingStepsHi = listOf(
                "ऑयल ठंडा होने पर सही पोज़िशन में हाइड्रोलिक टैंक ग्लास से ऑयल लेवल देखें।",
                "एयर गन से हाइड्रोलिक ऑयल कूलर की जाली में फंसी धूल साफ करें।",
                "जांचें कि कोई लीवर/वाल्व आधा अटका तो नहीं है और फ़िल्टर चेक करें।"
            ),
            preventionTipsEn = listOf(
                "Blow out radiator & hydraulic cooler cores daily in dusty quarry or demolition work."
            ),
            preventionTipsHi = listOf(
                "धूल या क्रशर साइट पर रोज़ काम से पहले ऑयल कूलर की जाली हवा से साफ करें।"
            ),
            manufacturerNoteEn = "Key red buzzer alarm on JCB 3DX, 4DX, JS140/JS205 excavators, and wheel loaders.",
            manufacturerNoteHi = "JCB 3DX/4DX और JS सीरीज एक्सकेवेटर में इसके साथ तेज़ बज़र भी बजता है।"
        ),
        CarWarningLight(
            id = "jcb_hydraulic_filter",
            officialName = "Hydraulic Return / Suction Filter Clogged Warning",
            englishName = "Hydraulic Filter Clogged",
            hindiName = "हाइड्रोलिक फ़िल्टर चोक",
            shortTitle = "Hyd Filter",
            category = WarningLightCategory.JCB_MACHINERY,
            severity = WarningLightSeverity.WARNING_YELLOW,
            indicatorColor = WarningIndicatorColor.YELLOW,
            warningLevel = WarningLevel.HIGH,
            symbolType = WarningSymbolType.WARNING,
            vehicleTypes = listOf(VehicleApplicability.JCB_MACHINERY),
            iconColor = yellow,
            colorName = "Yellow",
            keywords = listOf("jcb", "hydraulic filter", "clogged", "bypass", "strainer", "3dx", "return filter"),
            meaningEn = "The hydraulic oil return or charge filter is clogged with contaminants and has entered bypass mode, sending unfiltered oil toward expensive hydraulic valves and pump.",
            meaningHi = "हाइड्रोलिक ऑयल फ़िल्टर कचरे से चोक हो गया है और ऑयल बाईपास हो रहा है — बिना छना गंदा ऑयल वाल्व व पंप को नुकसान पहुंचा सकता है।",
            whyAppearsEn = "Differential restriction switch across the hydraulic filter housing closes when pressure drop exceeds bypass spring threshold.",
            whyAppearsHi = "फ़िल्टर जाम होने पर उसके आर-पार प्रेशर बढ़ने से क्लॉगिंग स्विच यह अलर्ट देता है (ठंडी सुबह में कुछ मिनट दिखना सामान्य हो सकता है)।",
            possibleCausesEn = listOf(
                "Overdue hydraulic return/suction filter element",
                "Water contamination or metal wear particles inside hydraulic oil",
                "Very cold thick oil on morning startup (clears once warm)"
            ),
            possibleCausesHi = listOf(
                "हाइड्रोलिक फ़िल्टर समय पर न बदलना (चोक होना)",
                "ऑयल में पानी या लोहे के कण मिलना",
                "सर्दियों की सुबह ऑयल गाढ़ा होना (गर्म होने पर बुझ जाती है)"
            ),
            immediateActionEn = "If it disappears after 5 minutes of warm-up on a cold morning, it's normal. If it stays ON while warm, stop heavy work and change the hydraulic filter.",
            immediateActionHi = "अगर सुबह गर्म होने पर 5 मिनट में बंद हो जाए तो ठीक है; गर्म मशीन में जलती रहे तो काम रोककर फ़िल्टर बदलवाएं।",
            driveabilitySummaryEn = "CHANGE FILTER SOON — Stop heavy work if hot & solid.",
            driveabilitySummaryHi = "गर्म में भी जले तो काम रोककर हाइड्रोलिक फ़िल्टर बदलें।",
            troubleshootingSteps = listOf(
                "Warm up oil gently at medium idle; confirm if light clears as oil thins.",
                "Inspect hydraulic oil color on sight glass (milky = water contamination; glittery = pump/cylinder wear).",
                "Replace hydraulic return filter and clean tank suction strainer with genuine OEM element."
            ),
            troubleshootingStepsHi = listOf(
                "मशीन हल्का गर्म करके देखें कि लाइट बुझती है या नहीं।",
                "साइट ग्लास में ऑयल देखें (सफेद/दूधिया = पानी; चमकदार कण = पंप घिसाव)।",
                "असली OEM हाइड्रोलिक फ़िल्टर नया डालें और सक्शन स्ट्रेनर साफ करें।"
            ),
            preventionTipsEn = listOf(
                "Clean quick-release breaker couplings thoroughly before attaching hydraulic hammers."
            ),
            preventionTipsHi = listOf(
                "रॉक-ब्रेकर पाइप जोड़ते समय कपलिंग को अच्छी तरह साफ करें ताकि मिट्टी अंदर न जाए।"
            ),
            manufacturerNoteEn = "JCB 3DX/4DX & Excavators typically require hydraulic filter change every 500–1,000 service hours.",
            manufacturerNoteHi = "JCB मशीनों में हर 500–1,000 घंटे पर हाइड्रोलिक फ़िल्टर बदलना अनिवार्य है।"
        ),
        CarWarningLight(
            id = "jcb_air_filter",
            officialName = "Engine Air Filter Restriction Warning",
            englishName = "Air Filter Restricted",
            hindiName = "एयर फ़िल्टर चोक (धूल भरा)",
            shortTitle = "Air Filter",
            category = WarningLightCategory.JCB_MACHINERY,
            severity = WarningLightSeverity.WARNING_YELLOW,
            indicatorColor = WarningIndicatorColor.YELLOW,
            warningLevel = WarningLevel.HIGH,
            symbolType = WarningSymbolType.WARNING,
            vehicleTypes = listOf(VehicleApplicability.JCB_MACHINERY, VehicleApplicability.DIESEL),
            iconColor = yellow,
            colorName = "Yellow",
            keywords = listOf("air filter", "restriction", "choked", "jcb", "intake", "dust", "black smoke"),
            meaningEn = "Engine intake air filter is severely choked with dust, starving the engine and turbocharger of air — causing high fuel consumption, black smoke, and turbo damage.",
            meaningHi = "इंजन का एयर फ़िल्टर धूल से बुरी तरह चोक हो गया है। इंजन को हवा नहीं मिल रही जिससे काला धुआं, डीज़ल खपत व टर्बो खराबी का खतरा है।",
            whyAppearsEn = "Vacuum restriction switch on the air-cleaner outlet pipe trips when suction vacuum exceeds limit.",
            whyAppearsHi = "फ़िल्टर जाम होने पर इंजन अंदर की ओर ज़्यादा वैक्यूम खींचता है जिससे एयर-क्लीनर स्विच यह लाइट जलाता है।",
            possibleCausesEn = listOf(
                "Outer and inner safety air filter elements choked with site dust",
                "Blocked pre-cleaner dust bowl or crushed intake hose",
                "Faulty air filter restriction sensor"
            ),
            possibleCausesHi = listOf(
                "मुख्य व सेफ्टी एयर फ़िल्टर में भारी धूल जमा होना",
                "प्री-क्लीनर बाउल भरना या इंटेक पाइप दबना",
                "एयर रेस्ट्रिक्शन स्विच खराब होना"
            ),
            immediateActionEn = "Stop work cleanly, switch off engine, and inspect/replace the outer air filter element. Never operate a machine with the filter removed.",
            immediateActionHi = "काम रोकें, इंजन बंद करें और बाहरी एयर फ़िल्टर साफ करें या नया बदलें। बिना फ़िल्टर के कभी मशीन न चलाएं!",
            driveabilitySummaryEn = "SERVICE AIR FILTER NOW — Prevents turbo & piston wear.",
            driveabilitySummaryHi = "अभी एयर फ़िल्टर साफ/बदलें — टर्बो और इंजन बचाएं।",
            troubleshootingSteps = listOf(
                "Shut off engine and empty the dust-ejector vacuator valve on the air filter housing.",
                "Inspect the outer paper element (clean gently from inside out with <3 bar air ONLY if permitted, or replace if oily/damaged).",
                "Leave the inner safety element untouched unless replacing — reset the mechanical restriction button if fitted."
            ),
            troubleshootingStepsHi = listOf(
                "इंजन बंद करके एयर क्लीनर हाउसिंग के नीचे का डस्ट वाल्व दबाकर धूल निकालें।",
                "बाहरी फ़िल्टर को बदलें (या हल्की सूखी धूल हो तो अंदर से बाहर कम हवा से साफ करें; ऑयल लगा हो तो तुरंत नया डालें)।",
                "अंदरूनी सेफ्टी फ़िल्टर को बार-बार न निकालें — केवल बदलने के समय ही खोलें।"
            ),
            preventionTipsEn = listOf(
                "Squeeze the rubber dust vacuator valve at the bottom of the air filter box every morning."
            ),
            preventionTipsHi = listOf(
                "हर सुबह काम से पहले एयर फ़िल्टर बॉक्स के नीचे लगा रबर डस्ट वाल्व दबाकर धूल झाड़ें।"
            ),
            manufacturerNoteEn = "Never tap the air filter on tyres or hard ground — it cracks the internal filter paper and ruins the turbo.",
            manufacturerNoteHi = "एयर फ़िल्टर को कभी ज़मीन या टायर पर पटककर साफ न करें — कागज़ फटने से धूल सीधे टर्बो में चली जाती है।"
        ),
        CarWarningLight(
            id = "jcb_4wd_engaged",
            officialName = "Four-Wheel Drive (4WD) Engaged Status",
            englishName = "4WD Engaged",
            hindiName = "4WD (फोर-व्हील ड्राइव) चालू",
            shortTitle = "4WD Engaged",
            category = WarningLightCategory.JCB_MACHINERY,
            severity = WarningLightSeverity.INFO_GREEN_BLUE,
            indicatorColor = WarningIndicatorColor.WHITE,
            warningLevel = WarningLevel.INFORMATIONAL,
            symbolType = WarningSymbolType.STATUS,
            vehicleTypes = listOf(VehicleApplicability.JCB_MACHINERY, VehicleApplicability.DIESEL, VehicleApplicability.PETROL),
            iconColor = white,
            colorName = "White",
            keywords = listOf("4wd", "4x4", "all wheel", "front axle", "jcb", "traction", "road"),
            meaningEn = "Four-Wheel Drive (4WD) is actively engaged, locking power to both front and rear axles for maximum grip in mud, trenches, and loader digging.",
            meaningHi = "फोर-व्हील ड्राइव (4WD) सक्रिय है — अब आगे व पीछे चारों पहियों में बराबर ताकत मिल रही है (कीचड़ व खुदाई के लिए)।",
            whyAppearsEn = "Lights up when the 4WD rocker switch is pressed ON or during 4WD braking assistance on JCB backhoe loaders.",
            whyAppearsHi = "4WD स्विच दबाने पर या 4WD ब्रेकिंग चालू होने पर डैशबोर्ड पर यह सफेद स्थिति संकेत दिखता है।",
            possibleCausesEn = listOf(
                "Operator engaged 4WD rocker switch for mud/excavation grip"
            ),
            possibleCausesHi = listOf(
                "ऑपरेटर द्वारा कीचड़ या लोडिंग के लिए 4WD चालू किया गया है"
            ),
            immediateActionEn = "Normal active mode off-road. Disengage 4WD before driving fast on hard paved tarmac roads to prevent tyre scrubbing and axle wind-up.",
            immediateActionHi = "कच्ची ज़मीन पर सामान्य स्थिति। पक्की सड़क (डामर/कंक्रीट) पर तेज़ चलाने से पहले 4WD बंद कर दें वरना टायर व एक्सल घिसेंगे।",
            driveabilitySummaryEn = "ACTIVE STATUS — Turn OFF 4WD on hard paved roads.",
            driveabilitySummaryHi = "सक्रिय स्थिति — पक्की सड़क पर चलाने से पहले 4WD बंद करें।",
            troubleshootingSteps = listOf(
                "Press the 4WD switch back to 2WD before road travel in 3rd/4th gear.",
                "If light stays ON while switched OFF, check the 4WD solenoid coil and axle engagement relay."
            ),
            troubleshootingStepsHi = listOf(
                "पक्की सड़क पर 3rd/4th गियर में चलाने से पहले स्विच से 2WD कर लें।",
                "बंद करने पर भी न हटे तो 4WD सोलेनॉइड वाल्व और रिले की जांच कराएं।"
            ),
            preventionTipsEn = listOf(
                "Avoid sharp U-turns on concrete in 4WD mode to protect front axle universal joints and crown wheel."
            ),
            preventionTipsHi = listOf(
                "4WD चालू हालत में पक्के फर्श पर तीखा मोड़ न काटें।"
            ),
            manufacturerNoteEn = "Note: On JCB 3DX/4DX, pressing both brake pedals together engages 4WD braking automatically for extra stopping grip.",
            manufacturerNoteHi = "JCB 3DX/4DX में दोनों ब्रेक पैडल एक साथ दबाने पर बेहतर ब्रेकिंग के लिए 4WD ऑटोमैटिक जुड़ जाता है।"
        ),
        CarWarningLight(
            id = "jcb_stabilizer_boom_lock",
            officialName = "Stabilizer Legs / Boom Lock Safety Warning",
            englishName = "Stabilizer / Boom Lock Warning",
            hindiName = "स्टेबलाइज़र / बूम लॉक चेतावनी",
            shortTitle = "Boom/Stab Lock",
            category = WarningLightCategory.JCB_MACHINERY,
            severity = WarningLightSeverity.CRITICAL_RED,
            indicatorColor = WarningIndicatorColor.RED,
            warningLevel = WarningLevel.CRITICAL,
            symbolType = WarningSymbolType.WARNING,
            vehicleTypes = listOf(VehicleApplicability.JCB_MACHINERY),
            iconColor = red,
            colorName = "Red",
            keywords = listOf("stabilizer", "boom lock", "outrigger", "slew lock", "jcb", "transport", "3dx"),
            meaningEn = "Rear stabilizer outrigger legs are NOT fully raised OR the excavator boom transport/slew lock pin is unlatched while driving in road gear.",
            meaningHi = "चलने से पहले पीछे के स्टेबलाइज़र पैर पूरी तरह ऊपर नहीं उठे हैं या बूम/स्लू ट्रांसपोर्ट लॉक पिन लगा नहीं है — सड़क पर गंभीर दुर्घटना हो सकती है।",
            whyAppearsEn = "Proximity sensor on stabilizer cylinders or boom-lock micro-switch detects unlocked travel posture.",
            whyAppearsHi = "मशीन रोड गियर में चलते समय स्टेबलाइज़र या बूम लॉक सेंसर के असुरक्षित स्थिति में होने पर यह लाल अलार्म जलता है।",
            possibleCausesEn = listOf(
                "Stabilizer outrigger legs left partially down before moving machine",
                "Boom transport safety latch / slew lock pin not engaged for road travel",
                "Mud or damaged proximity sensor on stabilizer frame"
            ),
            possibleCausesHi = listOf(
                "मशीन आगे बढ़ाते समय स्टेबलाइज़र पूरी तरह ऊपर न होना",
                "रोड पर जाते समय बूम सेफ्टी लॉक व स्लू पिन न लगाना",
                "स्टेबलाइज़र सेंसर पर मिट्टी या वायर टूटना"
            ),
            immediateActionEn = "STOP moving immediately! Raise both stabilizers completely, center the excavator arm, engage the mechanical Boom Lock & Slew Pin before driving on any road.",
            immediateActionHi = "तुरंत मशीन रोकें! दोनों स्टेबलाइज़र पूरे ऊपर उठाएं, बूम को बीच में लाकर बूम लॉक व स्लू लॉक पिन लगाएं।",
            driveabilitySummaryEn = "STOP MACHINE — Raise stabilizers & lock boom before road travel.",
            driveabilitySummaryHi = "तुरंत रोकें — सड़क पर चलने से पहले स्टेबलाइज़र उठाएं व बूम लॉक करें।",
            troubleshootingSteps = listOf(
                "Pull both stabilizer levers fully to raise legs all the way up until cylinders bottom out cleanly.",
                "Retract dipper, pull boom transport lock lever/pin, and fit the manual slew-lock pin.",
                "If locked properly and alert remains, clean mud from the stabilizer proximity switch and check harness."
            ),
            troubleshootingStepsHi = listOf(
                "दोनों स्टेबलाइज़र लीवर खींचकर पैरों को पूरा ऊपर टिका दें।",
                "बूम को अंदर समेटकर बूम लॉक लीवर और स्लू लॉक पिन पूरी तरह लगाएं।",
                "सब लॉक होने पर भी लाइट न बुझे तो सेंसर स्विच व वायर की सफाई/जांच करें।"
            ),
            preventionTipsEn = listOf(
                "Always double-check mirrors for raised stabilizers and locked boom before entering public roads."
            ),
            preventionTipsHi = listOf(
                "मुख्य सड़क पर निकलने से पहले साइड मिरर से स्टेबलाइज़र और बूम लॉक जरूर देख लें।"
            ),
            manufacturerNoteEn = "Mandatory safety interlock warning on JCB 3DX/4DX backhoe loaders and wheeled excavators.",
            manufacturerNoteHi = "JCB 3DX/4DX बैकहो लोडर में सड़क सुरक्षा के लिए यह सबसे जरूरी इंटरलॉक चेतावनी है।"
        )
    )
}
