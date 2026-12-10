package com.techvehicle.app.data.catalog

import com.techvehicle.app.data.model.DtcDecoderRecord
import com.techvehicle.app.data.model.DtcRecord
import com.techvehicle.app.data.model.TranslatedDtcBundle
import com.techvehicle.app.ui.theme.SupportedLanguage
import java.util.Locale

/**
 * Generates clear, natural, workshop-ready Hindi explanations for ALL DTCs
 * (OBD-II, JCB Stage V, UDS Failure Type Bytes, SAE J1939 SPN/FMI, EV BMS/MCU/VCU, and Commercial Fleet)
 * across description, causes, symptoms, diagnostic steps, wiring checks, repairs, and safety precautions.
 */
object DtcHindiExplainer {

    private val DEVANAGARI_REGEX = Regex("[\\u0900-\\u097F]")
    private const val GENERIC_PLACEHOLDER_HI = "सेंसर रीडिंग, एक्चुएटर या CAN संचार सीमा से बाहर दर्ज किया गया है"

    fun hasMeaningfulHindi(text: String?): Boolean {
        if (text.isNullOrBlank()) return false
        return DEVANAGARI_REGEX.containsMatchIn(text) && !text.contains(GENERIC_PLACEHOLDER_HI)
    }

    fun resolveDecoderHindi(record: DtcDecoderRecord): String {
        if (hasMeaningfulHindi(record.descriptionHi)) {
            return record.descriptionHi.trim()
        }
        return explainDescriptionHi(
            code = record.code,
            descriptionEn = record.descriptionEn.ifBlank { record.standardTitle },
            systemSubsystem = record.systemSubsystem,
            ecuName = record.ecuName.ifBlank { record.manufacturer },
            spn = record.spn,
            fmi = record.fmi
        )
    }

    fun resolveRecordHindi(record: DtcRecord): String {
        if (hasMeaningfulHindi(record.hindiSummary)) {
            return record.hindiSummary.trim()
        }
        return explainDescriptionHi(
            code = record.code,
            descriptionEn = record.faultDescription,
            systemSubsystem = record.affectedSystem,
            ecuName = record.ecuName.ifBlank { record.manufacturer },
            spn = record.spn,
            fmi = record.fmi
        )
    }

    fun explainDescriptionHi(
        code: String,
        descriptionEn: String,
        systemSubsystem: String = "",
        ecuName: String = "",
        spn: Int? = null,
        fmi: Int? = null
    ): String {
        val rawDesc = descriptionEn.trim()
        val lower = rawDesc.lowercase(Locale.ROOT)
        val sysLower = systemSubsystem.lowercase(Locale.ROOT)
        val combined = "$lower $sysLower"

        val ecuLabel = resolveEcuHindiLabel(ecuName)
        val componentHi = resolveComponentHindi(combined, ecuLabel)
        val faultHi = resolveFaultConditionHindi(lower, code, fmi)
        val fmiDetail = fmi?.let { fmiHindiMeaning(it) }

        val prefix = if (ecuLabel.isNotBlank()) "$ecuLabel ($code)" else "कोड $code"
        val body = buildString {
            append("$prefix: ")
            append(componentHi)
            append(" — ")
            append(faultHi)
            if (!fmiDetail.isNullOrBlank() && !faultHi.contains(fmiDetail.take(12))) {
                append(" (FMI $fmi: $fmiDetail)")
            }
            append("।")
            if (spn != null) {
                append(" [SPN $spn")
                if (fmi != null) append(" / FMI $fmi")
                append("]")
            }
        }
        return body
    }

    private fun resolveEcuHindiLabel(ecu: String): String {
        val e = ecu.trim()
        val el = e.lowercase(Locale.ROOT)
        return when {
            e.isBlank() -> ""
            "engine" in el || "0x00" in el -> "इंजन ECU (0x00)"
            "mecu" in el || "0x27" in el -> "MECU मुख्य कंट्रोलर (0x27)"
            "dcu" in el || "0x3d" in el -> "DCU डोज़िंग कंट्रोल यूनिट (0x3D)"
            "transmission" in el || "0x03" in el -> "ट्रांसमिशन ECU (0x03)"
            "display" in el || "0x28" in el -> "कैब डिस्प्ले (0x28)"
            "front cluster" in el || "0x21" in el -> "फ्रंट वार्निंग क्लस्टर (0x21)"
            "rotary" in el || "0x68" in el -> "रोटरी एन्कोडर डायल (0x68)"
            "immobiliser" in el || "0x1d" in el -> "इमोबिलाइज़र मॉड्यूल (0x1D)"
            "livelink" in el || "0x4a" in el -> "LiveLink टेलीमैटिक्स यूनिट (0x4A)"
            "bms" in el -> "BMS बैटरी मैनेजमेंट सिस्टम"
            "mcu" in el -> "MCU मोटर कंट्रोल यूनिट"
            "vcu" in el -> "VCU व्हीकल कंट्रोल यूनिट"
            "cdu" in el || "obc" in el -> "CDU/OBC चार्जर यूनिट"
            "ebs" in el || "abs" in el || "esc" in el -> "ABS/ESC ब्रेकिंग कंट्रोलर"
            else -> e
        }
    }

    private fun resolveComponentHindi(lower: String, ecuLabel: String): String = when {
        "egr" in lower && ("cooler" in lower || "delta" in lower) -> "EGR (एग्जॉस्ट गैस रीसर्कुलेशन) वाल्व और कूलर सिस्टम"
        "egr" in lower -> "EGR (एग्जॉस्ट गैस रीसर्कुलेशन) वाल्व व पोज़िशन सेंसर"
        "intake throttle" in lower || "throttle valve" in lower || "throttle actuator" in lower -> "इंटेक थ्रॉटल एक्टुएटर (हवा नियंत्रक वाल्व)"
        "throttle position" in lower || "tps" in lower -> "थ्रॉटल पोज़िशन सेंसर (TPS)"
        "accelerator pedal" in lower || "acceleration pedal" in lower || "app sensor" in lower -> "एक्सीलेटर पेडल पोज़िशन सेंसर (APP)"
        "water in fuel" in lower -> "फ्यूल फ़िल्टर में पानी बताने वाला (Water in Fuel) सेंसर"
        "rail pressure" in lower || "fuel rail" in lower -> "कॉमन रेल डीज़ल प्रेशर सेंसर / प्रेशर सिस्टम"
        "imv" in lower || "inlet metering" in lower -> "IMV (फ्यूल पंप इनलेट मीटरिंग वाल्व)"
        "hpv" in lower || "high pressure valve" in lower || "high-pressure valve" in lower -> "HPV (हाई-प्रेशर फ्यूल रेगुलेटर वाल्व)"
        "injector" in lower -> "फ्यूल इंजेक्टर और इंजेक्शन कंट्रोल सर्किट"
        "fuel pump" in lower || "lift pump" in lower -> "फ्यूल सप्लाई पंप और रिले सर्किट"
        "turbo" in lower || "boost" in lower || "vgt" in lower -> "टर्बोचार्जर, VGT एक्टुएटर और बूस्ट प्रेशर सिस्टम"
        "maf" in lower || "mass air flow" in lower -> "MAF (मास एयर फ्लो) हवा मापने वाला सेंसर"
        "map" in lower || "manifold" in lower -> "MAP (इंटेक मैनिफोल्ड प्रेशर) सेंसर"
        "dpf" in lower || "particulate filter" in lower || "differential pressure" in lower || "delta pressure" in lower ->
            "DPF (डीज़ल पार्टिकुलेट फिल्टर) व डिफरेंशियल प्रेशर सेंसर"
        "nox" in lower -> "NOx (नाइट्रोजन ऑक्साइड) एग्जॉस्ट सेंसर"
        "def" in lower || "diesel exhaust fluid" in lower || "adblue" in lower || "urea" in lower || "dosing" in lower || "scr" in lower ->
            "AdBlue / DEF (यूरिया) टैंक, सप्लाई पंप, हीटर या डोज़िंग सिस्टम"
        "backflow pump" in lower -> "DEF बैकफ्लो पंप एक्टुएटर"
        "coolant" in lower -> "इंजन कूलेंट तापमान / स्तर (Coolant) सेंसर"
        "oil pressure" in lower -> "इंजन / ट्रांसमिशन ऑयल प्रेशर सेंसर या स्विच"
        "oil temp" in lower -> "इंजन / हाइड्रोलिक ऑयल तापमान सेंसर"
        "air filter" in lower -> "एयर फ़िल्टर चोक / एयर इनलेट सिस्टम"
        "camshaft" in lower || "cmp" in lower -> "कैमशाफ्ट पोज़िशन (CMP) सेंसर"
        "crankshaft" in lower || "ckp" in lower || "engine speed" in lower -> "क्रैंकशाफ्ट / इंजन स्पीड (RPM) सेंसर"
        "start inhibit" in lower || "starter" in lower -> "स्टार्टर मोटर / स्टार्ट इनहिबिट रिले सर्किट"
        "hand brake" in lower || "park brake" in lower -> "हैंड ब्रेक / पार्किंग ब्रेक स्विच सर्किट"
        "washer fluid" in lower -> "विंडशील्ड वॉशर पानी स्तर स्विच"
        "stabiliser" in lower || "stab lever" in lower -> "स्टेबलाइज़र लेग कंट्रोल लीवर व सोलेनॉइड सर्किट"
        "loader energise" in lower || "excavator energise" in lower || "hydraulic" in lower || "mrv" in lower ->
            "हाइड्रोलिक लोडर/बूम या प्रेशर रिलीफ वाल्व सिस्टम"
        "forward solenoid" in lower || "reverse solenoid" in lower || "transmission" in lower || "gear" in lower || "torque convertor" in lower ->
            "गियरबॉक्स / ट्रांसमिशन सोलेनॉइड व ड्राइव कंट्रोल"
        "button" in lower || "rotary" in lower || "encoder" in lower || "switch" in lower ->
            "ऑपरेटर कंट्रोल बटन, रोटरी डायल या स्विच"
        "illumination" in lower || "backlight" in lower || "lamp" in lower || "headlight" in lower || "beam" in lower ->
            "डैशबोर्ड बैकलाइट / लाइटिंग सर्किट"
        "immobiliser" in lower || "transponder" in lower || "immo" in lower ->
            "इमोबिलाइज़र एंटी-थेफ़्ट सुरक्षा व चाबी ट्रांसपोंडर"
        "livelink" in lower || "telematics" in lower || "t-box" in lower ->
            "LiveLink / टेलीमैटिक्स GPS-GSM यूनिट व बैकअप बैटरी"
        "wheel speed" in lower || "abs" in lower || "esc" in lower || "hsv" in lower || "usv" in lower || "pump motor" in lower ->
            "ABS/ESC ब्रेक सिस्टम, व्हील स्पीड सेंसर या पंप मोटर"
        "steering" in lower || "eps" in lower || "torque sensor" in lower ->
            "इलेक्ट्रिक पावर स्टीयरिंग (EPS) मोटर व टॉर्क सेंसर"
        "airbag" in lower || "srs" in lower || "squib" in lower ->
            "SRS एयरबैग और सीटबेल्ट सुरक्षा सर्किट"
        "hvil" in lower || "interlock" in lower -> "हाई-वोल्टेज इंटरलॉक लूप (HVIL सुरक्षा सर्किट)"
        "isores" in lower || "insulation" in lower || "isolation" in lower ->
            "हाई-वोल्टेज बैटरी पैक इंसुलेशन / करंट लीकेज सुरक्षा"
        "thermal runaway" in lower || "thrmlrunwy" in lower ->
            "EV बैटरी पैक अत्यधिक गर्मी (Thermal Runaway) चेतावनी"
        "cell voltage" in lower -> "EV बैटरी के अंदरूनी सेल का वोल्टेज"
        "cell temp" in lower || "temp sensor" in lower -> "EV बैटरी सेल तापमान सेंसर"
        "contactor" in lower || "relay sticking" in lower || "precharge" in lower ->
            "हाई-वोल्टेज मुख्य रिले (Contactor) या प्री-चार्ज सर्किट"
        "resolver" in lower || "igbt" in lower || "drive motor" in lower || "motor stalling" in lower || "stalling" in lower ->
            "EV ड्राइव मोटर, रिज़ॉल्वर सेंसर या IGBT इन्वर्टर"
        "obc" in lower || "dcdc" in lower || "dc-dc" in lower || "dc bus" in lower || "charging" in lower ->
            "ऑन-बोर्ड चार्जर (OBC), DC-DC कन्वर्टर या DC बस वोल्टेज"
        "compressor" in lower || "eas" in lower || "eac" in lower ->
            "इलेक्ट्रिक AC कंप्रेसर और हाई-वोल्टेज ड्राइव"
        "exv" in lower || "air distribution" in lower || "temperature door" in lower || "recirculation" in lower || "blower" in lower || "hvac" in lower ->
            "AC फ्लैप मोटर, ब्लोअर या EXV कूलिंग वाल्व"
        "oxygen" in lower || "o2" in lower || "catalyst" in lower ->
            "कैटेलिटिक कन्वर्टर और ऑक्सीजन (O2) सेंसर"
        "misfire" in lower -> "इंजन सिलेंडर मिसफायर (स्पार्क प्लग / इंजेक्टर / कॉइल)"
        "eeprom" in lower || "ram integrity" in lower || "checksum" in lower || "memory" in lower || "watchdog" in lower ->
            "ECU कंट्रोलर की आंतरिक मेमोरी / प्रोसेसर"
        "can bus" in lower || "can-" in lower || "j1939" in lower || "message" in lower || "communication" in lower ->
            "CAN Bus डेटा नेटवर्क संचार (ECU के बीच सिग्नल)"
        "battery voltage" in lower || "supply voltage" in lower || "5v" in lower || "12v" in lower ->
            "बैटरी / ECU पावर सप्लाई वोल्टेज"
        "temperature" in lower || "temp" in lower -> "तापमान सेंसर सर्किट"
        "pressure" in lower -> "प्रेशर सेंसर या दबाव नियंत्रण सिस्टम"
        ecuLabel.isNotBlank() -> "$ecuLabel से जुड़ा सेंसर / एक्टुएटर सिस्टम"
        else -> "सेंसर, एक्टुएटर या वायरिंग सर्किट"
    }

    private fun resolveFaultConditionHindi(lower: String, code: String, fmi: Int?): String = when {
        "short circuit to ground" in lower || "short to ground" in lower || "short cut to gnd" in lower ||
            "sc2g" in lower || "shorted to low source" in lower || code.endsWith("-11") || code.endsWith("-14") ->
            "वायरिंग या सेंसर ग्राउंड (Earth/Negative) से शॉर्ट हो गया है"
        "short circuit to battery" in lower || "short to battery" in lower || "short cut to power" in lower ||
            "shortcut to power" in lower || "sc2v" in lower || "sc2vbatt" in lower || "shorted to high source" in lower ||
            code.endsWith("-12") ->
            "वायरिंग बैटरी वोल्टेज (+Vbatt / +5V) से शॉर्ट हो गई है"
        "open circuit" in lower || "open load" in lower || "(oc)" in lower || "circuit open" in lower ||
            code.endsWith("-13") ->
            "इलेक्ट्रिकल सर्किट खुला है — तार कटा हो सकता है, प्लग ढीला है या रिले/कॉइल खराब है"
        "bus off" in lower ->
            "CAN Bus नेटवर्क पूरी तरह बंद (Bus Off) हो गया है — 120-Ohm टर्मिनेशन व CAN-H/CAN-L तार जांचें"
        "missing message" in lower || "lost from" in lower || "lost communication" in lower ||
            "time out" in lower || "timeout" in lower || code.endsWith("-87") ->
            "कंट्रोलर को CAN नेटवर्क पर समय पर सिग्नल/मैसेज नहीं मिल रहा है (Communication Lost)"
        "data invalid" in lower || "deemed invalid" in lower || "plausibility" in lower ||
            "gradient fault" in lower || "noise fault" in lower || "signal processing" in lower || code.endsWith("-86") ->
            "सेंसर से आने वाला सिग्नल गलत, अस्थिर या अमान्य आ रहा है (Signal Plausibility/Invalid)"
        "out of range" in lower || "threshold" in lower ->
            "मापा गया मान तय ऑपरेटिंग रेंज (सीमा) से बाहर चला गया है"
        "overpressure" in lower || "over pressure" in lower ->
            "सिस्टम में दबाव सुरक्षित सीमा से अधिक बढ़ गया है (Overpressure)"
        "underpressure" in lower || "under pressure" in lower || "too low" in lower || "below" in lower ||
            "underboost" in lower || "undervoltage" in lower || "under voltage" in lower || "low input" in lower ||
            "low error" in lower || code.endsWith("-16") ->
            "रीडिंग, प्रेशर या वोल्टेज सामान्य सीमा से कम है (Low / Under)"
        "overvoltage" in lower || "over voltage" in lower || "too high" in lower || "above" in lower ||
            "high input" in lower || "high error" in lower || "overrun" in lower || code.endsWith("-17") ->
            "रीडिंग, वोल्टेज या तापमान सामान्य सीमा से अधिक है (High / Over)"
        "over temperature" in lower || "overtemperature" in lower || ">250" in lower || "thermal runaway" in lower ->
            "तापमान सुरक्षित सीमा से काफी अधिक बढ़ गया है (Overheating)"
        "over current" in lower || "overcurrent" in lower ->
            "सर्किट में सामान्य से अधिक करंट बह रहा है (Overcurrent)"
        "stuck" in lower || "stall" in lower || "jam" in lower || "sticking" in lower ->
            "मोटर, रिले, बटन या मैकेनिकल वाल्व जाम/अटका हुआ है"
        "drift" in lower ->
            "समय के साथ सेंसर या इंजेक्टर की कैलिब्रेशन रीडिंग खिसक गई है (Drift Fault)"
        "inducement" in lower || "limp" in lower || "derate" in lower ->
            "सुरक्षा/उत्सर्जन नियम के कारण इंजन की ताकत व स्पीड सीमित (Limp/Derate) कर दी गई है"
        "plugged" in lower || "blocked" in lower || "soot" in lower || "ash" in lower ->
            "फ़िल्टर या रास्ता कालिख/कचरे से जाम हो गया है"
        "water in fuel" in lower ->
            "ईंधन प्रणाली में पानी आ गया है — तुरंत वाटर सेपरेटर ड्रेन करें"
        "ram integrity" in lower || "eeprom" in lower || "checksum" in lower || "selftest" in lower || "initialisation" in lower ->
            "ECU के अंदरूनी मेमोरी या सेल्फ-चेक टेस्ट में खराबी पाई गई है"
        "unconfigured" in lower || "not configured" in lower || "vin has not been written" in lower ->
            "मॉड्यूल में सॉफ्टवेयर/VIN कॉन्फ़िगरेशन पूरा नहीं है"
        "fuse blown" in lower ->
            "संबंधित सप्लाई फ्यूज़ उड़ गया है — शॉर्ट सर्किट जांचकर नया फ्यूज़ लगाएँ"
        "crash" in lower ->
            "टक्कर (Crash) सिग्नल दर्ज होने से हाई-वोल्टेज सुरक्षा कट-ऑफ सक्रिय है"
        fmi != null -> "सिस्टम में इलेक्ट्रिकल या मैकेनिकल फॉल्ट दर्ज हुआ है"
        else -> "सेंसर सिग्नल, प्रेशर या सर्किट निर्धारित मान से मेल नहीं खा रहा है"
    }

    fun fmiHindiMeaning(fmi: Int): String = when (fmi) {
        0 -> "मान सामान्य सीमा से बहुत अधिक"
        1 -> "मान सामान्य सीमा से बहुत कम"
        2 -> "डेटा अस्थिर, गलत या अमान्य"
        3 -> "वोल्टेज सामान्य से अधिक / बैटरी शॉर्ट"
        4 -> "वोल्टेज सामान्य से कम / ग्राउंड शॉर्ट"
        5 -> "करंट कम या ओपन सर्किट (तार टूटा)"
        6 -> "करंट अधिक या ग्राउंड से शॉर्ट"
        7 -> "मैकेनिकल सिस्टम ठीक से काम नहीं कर रहा"
        8 -> "सिग्नल फ्रीक्वेंसी या पल्स गड़बड़"
        9 -> "CAN नेटवर्क पर अपडेट/मैसेज टाइमआउट"
        10 -> "रीडिंग में असामान्य बदलाव की दर"
        11 -> "अज्ञात या आंतरिक कारण"
        12 -> "सेंसर या कंट्रोल डिवाइस खराब"
        13 -> "कैलिब्रेशन सीमा से बाहर"
        14 -> "विशेष निर्देश / सुरक्षा लिमिट"
        15 -> "मान थोड़ा अधिक (चेतावनी स्तर)"
        16 -> "मान मध्यम रूप से अधिक"
        17 -> "मान थोड़ा कम (चेतावनी स्तर)"
        18 -> "मान मध्यम रूप से कम"
        19 -> "CAN नेटवर्क से गलत/अमान्य डेटा प्राप्त"
        20 -> "डेटा ऊपर की ओर ड्रिफ्ट"
        21 -> "डेटा नीचे की ओर ड्रिफ्ट"
        31 -> "विशेष/अवस्था आधारित खराबी सक्रिय"
        else -> "FMI $fmi स्थिति सक्रिय"
    }

    fun translateCauseToHindi(raw: String): String {
        val cleaned = raw.replace(Regex("\\s*\\[(HIGH|MEDIUM|LOW)[^]]*]$"), "").trim()
        if (hasMeaningfulHindi(cleaned)) return cleaned
        val l = cleaned.lowercase(Locale.ROOT)
        return when {
            "short" in l && "ground" in l -> "सेंसर या वायरिंग हार्नेस का चेसिस ग्राउंड से शॉर्ट होना"
            "short" in l && ("battery" in l || "vbatt" in l || "power" in l) -> "वायरिंग का +12V/+24V बैटरी सप्लाई से शॉर्ट होना"
            "open" in l || "chafed" in l || "torn" in l || "broken" in l || "pinched" in l ->
                "वायरिंग हार्नेस कटना, रगड़ खाना या कपलर पिन का ढीला/टूटा होना"
            "corroded" in l || "moisture" in l || "water" in l || "wet" in l || "oxidized" in l ->
                "कनेक्टर पिन में नमी, पानी जाना या हरा/सफेद जंग (ऑक्सीडेशन) लगना"
            "def" in l || "urea" in l || "adblue" in l || "crystallized" in l ->
                "मिलावटी या कमजोर AdBlue/DEF (32.5% से कम), या डोज़र नोज़ल में यूरिया क्रिस्टल जमना"
            "soot" in l || "carbon" in l || "clogged" in l || "plugged" in l || "sludge" in l ->
                "कालिख (कार्बन), धूल या कचरे के कारण वाल्व, फ़िल्टर या पाइप जाम होना"
            "hoses" in l || "hose" in l || "pipe" in l || "vacuum" in l || "leak" in l ->
                "रबर/सिलिकॉन होज़ फटना, क्लैंप ढीला होना या एयर/प्रेशर लीकेज"
            "can" in l || "120-ohm" in l || "termination" in l || "j1939" in l ->
                "CAN-High / CAN-Low ट्विस्टेड तार में खराबी या 120-Ohm टर्मिनेटिंग रेसिस्टर खराब होना"
            "fuse" in l || "relay" in l || "switched power" in l ->
                "संबंधित सप्लाई फ्यूज़ उड़ना या इग्निशन रिले में खराब संपर्क"
            "battery" in l || "12v" in l || "alternator" in l || "voltage" in l ->
                "बैटरी वोल्टेज कमजोर होना या ग्राउंड कनेक्शन में जंग लगना"
            "air gap" in l || "tone ring" in l || "encoder" in l ->
                "सेंसर और टोन रिंग के बीच एयर गैप गलत होना (>1.2 mm) या धातु के कण चिपकना"
            "imv" in l || "hpv" in l || "injector" in l || "rail" in l || "fuel filter" in l ->
                "डीज़ल फ़िल्टर जाम होना, IMV/HPV वाल्व अटकना या इंजेक्टर बैक-लीक अधिक होना"
            "sensor" in l || "potentiometer" in l || "transducer" in l ->
                "संबंधित सेंसर खराब होना या उसका सिग्नल कैलिब्रेशन से बाहर जाना"
            "ecu" in l || "ecm" in l || "bcm" in l || "calibration" in l || "eeprom" in l ->
                "कंट्रोल मॉड्यूल (ECU) ड्राइवर स्टेज, मेमोरी या कैलिब्रेशन में खराबी"
            else -> "संबंधित सेंसर सिग्नल का रेंज से बाहर होना, ढीला कनेक्टर पिन या वायरिंग हार्नेस दोष ($cleaned)"
        }
    }

    fun translateSymptomToHindi(raw: String, code: String = ""): String {
        if (hasMeaningfulHindi(raw)) return raw.trim()
        val l = raw.lowercase(Locale.ROOT)
        return when {
            "inducement" in l || "derate" in l || "limp" in l || "torque" in l || "restricted" in l ->
                "इंजन की ताकत/पिकअप कम होना और गाड़ी या मशीन का लिम्प-होम (कम स्पीड) मोड में जाना"
            "warning" in l || "mil" in l || "check engine" in l || "lamp" in l || "buzzer" in l ->
                "डैशबोर्ड क्लस्टर पर चेक इंजन / मास्टर वार्निंग लाइट जलना या बज़र बजना"
            "crank" in l || "start" in l || "stall" in l || "shut" in l ->
                "सेल्फ लंबा लेना, स्टार्ट न होना या चलते समय इंजन अचानक बंद पड़ना"
            "smoke" in l || "soot" in l || "odor" in l ->
                "साइलेंसर से अधिक काला धुआँ निकलना या ईंधन की तेज़ गंध आना"
            "hydraulic" in l || "boom" in l || "stabiliser" in l || "gear" in l ->
                "हाइड्रोलिक बूम/स्टेबलाइज़र धीमा चलना या गियर बदलने में देरी/झटका लगना"
            "abs" in l || "esc" in l || "brake" in l || "speedometer" in l ->
                "ABS/ESC लाइट जलना, ब्रेक पेडल में कंपन या स्पीडोमीटर रीडिंग बंद होना"
            "charging" in l || "ready" in l || "contactor" in l || "drive" in l ->
                "EV चार्जिंग रुक जाना या डैशबोर्ड पर READY मोड ऑन न होना"
            "freeze frame" in l || "stored" in l || "logged" in l ->
                "ECU मेमोरी में फॉल्ट कोड ${if (code.isNotBlank()) code else ""} और फ्रीज़-फ्रेम डेटा दर्ज होना"
            else -> "सेंसर या कंट्रोल सिस्टम के सामान्य कामकाज में बाधा ($raw)"
        }
    }

    fun translateDiagnosticStepToHindi(
        stepNum: Int,
        title: String,
        procedure: String,
        toolRequired: String,
        expectedReading: String
    ): String {
        if (hasMeaningfulHindi(procedure)) {
            return "स्टेप $stepNum — $title: $procedure (टूल: $toolRequired | सही मान: $expectedReading)"
        }
        val l = "$title $procedure".lowercase(Locale.ROOT)
        val hindiBody = when {
            "can" in l && ("60" in l || "resistance" in l || "termination" in l) ->
                "बैटरी आइसोलेटर/टर्मिनल बंद कर 60 सेकंड रुकें, फिर डायग्नोस्टिक पोर्ट पर CAN-H और CAN-L के बीच रेजिस्टेंस मापें।"
            "servicemaster" in l || "live" in l || "pid" in l || "freeze frame" in l || "scan" in l ->
                "डायग्नोस्टिक स्कैनर ($toolRequired) कनेक्ट करें, एक्टिव/स्टोर्ड कोड व लाइव डेटा PID देखें और कनेक्टर पिन में नमी या जंग जांचें।"
            "continuity" in l || "harness" in l || "ground" in l || "isolation" in l ->
                "इग्निशन बंद करके सेंसर और ECU प्लग खोलें; मल्टीमीटर से तार की कंटिन्यूटी और ग्राउंड शॉर्ट जांचें।"
            "pressure" in l || "stall" in l || "bar" in l || "gauge" in l ->
                "प्रेशर टेस्ट गेज ($toolRequired) लगाकर लोड पर सिस्टम प्रेशर चेक करें।"
            "smoke" in l || "vacuum" in l || "hose" in l ->
                "एयर/वैक्यूम पाइप में लीक और एक्चुएटर की पूरी चाल (movement) जांचें।"
            "megger" in l || "msd" in l || "high voltage" in l || "500v" in l ->
                "1000V इंसुलेटेड दस्ताने पहनकर MSD प्लग निकालें, 10 मिनट बाद 0V DC जांचें और फिर मेगर से आइसोलेशन टेस्ट करें।"
            "voltage" in l || "supply" in l || "5v" in l || "12v" in l ->
                "चाबी ON रखकर बैक-प्रोब पिन से 5V रेफ़रेंस, 12V/24V सप्लाई और सिग्नल वोल्टेज मल्टीमीटर से जांचें।"
            else ->
                "स्कैन टूल व मल्टीमीटर ($toolRequired) से संबंधित सेंसर/सर्किट कनेक्टर, सप्लाई वोल्टेज और सिग्नल रीडिंग की जाँच करें।"
        }
        return "स्टेप $stepNum — $hindiBody [टूल: $toolRequired | अपेक्षित मान: $expectedReading]"
    }

    fun translateRepairToHindi(raw: String): String {
        if (hasMeaningfulHindi(raw)) return raw.trim()
        val l = raw.lowercase(Locale.ROOT)
        return when {
            "def" in l && ("flush" in l || "refractometer" in l || "adblue" in l) ->
                "AdBlue/DEF टैंक को साफ कर असली ISO 22241 (32.5% यूरिया) भरें और डोज़र टिप पर जमी सफेद परत साफ करें।"
            "dpf" in l || "regeneration" in l || "delta-p" in l ->
                "Delta-P प्रेशर पाइप साफ करें/बदलें और खुली जगह पर स्कैनर से सर्विस DPF रीजनरेशन चलाएँ।"
            "chafed" in l || "splice" in l || "deutsch" in l || "pins" in l || "connector" in l || "corroded" in l ->
                "कटी हुई वायरिंग रिपेयर करें, कॉन्टैक्ट क्लीनर से कनेक्टर पिन साफ करें और हार्नेस क्लिप मजबूती से लगाएँ।"
            "ground" in l || "lugs" in l ->
                "चेसिस ग्राउंड पॉइंट और बैटरी टर्मिनल को अच्छी तरह साफ करके कसें।"
            "battery" in l && ("alternator" in l || "health" in l || "12v" in l) ->
                "बैटरी की हेल्थ व चार्जिंग वोल्टेज (13.8V-14.4V) जांचें और कमजोर होने पर बदलें।"
            "fuse" in l ->
                "उड़ा हुआ फ्यूज़ सही एम्पियर रेटिंग वाले नए फ्यूज़ से बदलें और शॉर्ट सर्किट जांचें।"
            "clear" in l || "reset" in l || "inducement" in l || "adaptation" in l ->
                "मरम्मत के बाद डायग्नोस्टिक स्कैनर से फॉल्ट मेमोरी क्लियर/रीसेट करें और 15 मिनट लोड टेस्ट करें।"
            "replace" in l || "install" in l ->
                "खराब पुर्जे/सेंसर की पुष्टि होने के बाद उसे असली OEM पार्ट से बदलें और टेस्ट ड्राइव कर सत्यापित करें।"
            else -> "वायरिंग व कनेक्टर सुधारें, खराब पुर्जा OEM पार्ट से बदलें और स्कैनर से कोड क्लियर कर टेस्ट करें ($raw)"
        }
    }

    fun translateSafetyToHindi(raw: String): String {
        if (hasMeaningfulHindi(raw)) return raw.trim()
        val l = raw.lowercase(Locale.ROOT)
        return when {
            "high-pressure fuel" in l || "1800 bar" in l || "2000 bar" in l ->
                "हाई-प्रेशर फ्यूल खतरा (>1800 Bar): इंजन चलते समय या बंद करने के तुरंत बाद कॉमन रेल पाइप कभी न खोलें; कम से कम 5 मिनट प्रतीक्षा करें।"
            "hydraulic" in l || "crush" in l || "boom" in l || "stabiliser" in l ->
                "हाइड्रोलिक सुरक्षा चेतावनी: किसी भी वाल्व या प्लग को खोलने से पहले बूम, लोडर और स्टेबलाइज़र को जमीन पर टिका दें और प्रेशर रिलीज़ करें।"
            "500°c" in l || "650°c" in l || "burn" in l || "hot" in l || "exhaust" in l ->
                "अत्यधिक गर्मी खतरा: साइलेंसर/DPF/टर्बो 500°C से अधिक गर्म होता है — काम शुरू करने से पहले पूरी तरह ठंडा होने दें।"
            "high voltage" in l || "msd" in l || "class-0" in l || "1000v" in l || "hv" in l ->
                "हाई-वोल्टेज सुरक्षा: ऑरेंज केबल छूने से पहले 1000V इंसुलेटेड दस्ताने पहनें, MSD प्लग निकालें और 10 मिनट डिस्चार्ज होने दें।"
            "oil pressure" in l ->
                "इंजन तुरंत बंद करें: बिना ऑयल प्रेशर के इंजन चलाने से क्रैंकशाफ्ट और टर्बो सीज हो सकते हैं।"
            "srs" in l || "airbag" in l ->
                "एयरबैग सुरक्षा: बैटरी टर्मिनल हटाकर कम से कम 10 मिनट रुकें ताकि बैकअप कैपेसिटर डिस्चार्ज हो जाए।"
            "battery" in l || "ignition off" in l || "isolator" in l ->
                "सर्विस शुरू करने से पहले चाबी (इग्निशन) बंद करें और मुख्य बैटरी आइसोलेटर स्विच / नेगेटिव टर्मिनल अलग करें।"
            else -> "सुरक्षा सावधानी: वायरिंग या पार्ट खोलने से पहले इग्निशन और बैटरी सप्लाई बंद करें और सुरक्षा गियर पहनें।"
        }
    }

    fun translateHarnessCheckToHindi(raw: String): String {
        if (hasMeaningfulHindi(raw)) return raw.trim()
        val l = raw.lowercase(Locale.ROOT)
        return when {
            "wiggle" in l -> "इंजन चलते समय या चाबी ON में स्कैनर की लाइव रीडिंग देखते हुए हार्नेस को हल्के से हिलाकर (Wiggle Test) लूज संपर्क की जांच करें।"
            "isolation" in l || "continuity" in l -> "इग्निशन बंद कर मल्टीमीटर से वायरिंग की एंड-टू-एंड कंटिन्यूटी (< 0.5 Ohm) और ग्राउंड आइसोलेशन (> 10 MOhm) चेक करें।"
            "unplug" in l || "female terminals" in l || "moisture" in l -> "सेंसर का कपलर खोलकर पिन में नमी, मुड़ी हुई पिन या हरे जंग की जांच करें।"
            else -> "संबंधित सेंसर प्लग, 5V/12V सप्लाई व ग्राउंड वायरिंग की मल्टीमीटर से जांच करें।"
        }
    }

    fun translatePostVerificationToHindi(raw: String, code: String): String {
        if (hasMeaningfulHindi(raw)) return raw.trim()
        val l = raw.lowercase(Locale.ROOT)
        return when {
            "clear" in l -> "मरम्मत पूरी होने के बाद डायग्नोस्टिक स्कैनर से स्टोर्ड और पेंडिंग DTC मेमोरी क्लियर करें।"
            "15-minute" in l || "road" in l || "load test" in l -> "आइडल, क्रूज़ और पूरे लोड पर 15 मिनट का रोड/मशीन टेस्ट चलाकर लाइव डेटा देखें।"
            "drive cycles" in l || "return" in l -> "2 बार चाबी बंद/चालू ड्राइव साइकिल चलाएँ और पक्का करें कि $code दोबारा वापस न आए।"
            else -> "स्कैनर से कोड क्लियर करके लोड पर टेस्ट करें कि फॉल्ट दोबारा न आए।"
        }
    }

    fun translateEvInstructionToHindi(english: String): String {
        if (english.isBlank() || hasMeaningfulHindi(english)) return english
        val t = english.lowercase(Locale.ROOT)
        return when {
            "battery voltage low" in t -> "12V/HV बैटरी वोल्टेज सामान्य सीमा से कम है (Undervoltage)"
            "battery voltage high" in t -> "12V/HV बैटरी वोल्टेज सामान्य सीमा से अधिक है (Overvoltage)"
            "cell voltage too high" in t -> "बैटरी सेल वोल्टेज सुरक्षित सीमा से बहुत अधिक है — BMS सेल बैलेंसिंग जांचें"
            "cell voltage too low" in t -> "बैटरी सेल वोल्टेज सुरक्षित सीमा से बहुत कम है — कमजोर सेल मॉड्यूल जांचें"
            "cell voltage difference too high" in t -> "बैटरी सेलों के बीच वोल्टेज का अंतर (Imbalance) बहुत अधिक है"
            "cell temp too high" in t -> "बैटरी सेल का तापमान बहुत अधिक बढ़ गया है — कूलिंग लूप जांचें"
            "cell temp too low" in t -> "बैटरी सेल का तापमान बहुत कम है"
            "cell temp difference" in t -> "बैटरी सेलों के बीच तापमान का अंतर अधिक है"
            "hvil fault" in t || "hv interlock" in t || "hvil input" in t || "hvil output" in t ->
                "हाई-वोल्टेज इंटरलॉक लूप (HVIL) में सर्किट खुला या शॉर्ट है — ऑरेंज HV कपलर जांचें"
            "isores too low" in t || "insulation" in t ->
                "हाई-वोल्टेज इंसुलेशन रेजिस्टेंस बहुत कम है (करंट लीकेज खतरा) — मेगर टेस्ट करें"
            "relay sticking" in t || "contactor" in t ->
                "हाई-वोल्टेज रिले / कॉन्टैक्टर चिपक गया है (Sticking Fault)"
            "thrmlrunwy" in t || "thermal runaway" in t ->
                "खतरा: बैटरी पैक में थर्मल रनवे (तेज़ ओवरहीटिंग) का जोखिम — गाड़ी तुरंत रोकें"
            "fuse blown" in t -> "हाई-वोल्टेज मुख्य फ्यूज़ उड़ गया है"
            "precharge failure" in t -> "बैटरी प्री-चार्ज प्रक्रिया फेल हो गई है — प्री-चार्ज रेसिस्टर/रिले जांचें"
            "crash fault" in t -> "टक्कर (Crash) सिग्नल दर्ज — सुरक्षा के लिए HV सिस्टम लॉक है"
            "resolver signal lost" in t -> "ड्राइव मोटर रिज़ॉल्वर (रोटर पोज़िशन सेंसर) का सिग्नल खो गया है"
            "motor stalling" in t || "eas stall" in t || "exv_motor_stall" in t ->
                "मोटर जाम या स्टॉल (घूमने में असमर्थ) हो गई है"
            "motor over temperature" in t -> "ट्रैक्शन ड्राइव मोटर का तापमान बहुत अधिक हो गया है"
            "igbt over temperature" in t -> "इन्वर्टर IGBT पावर मॉड्यूल बहुत गर्म हो गया है — कूलेंट पंप जांचें"
            "over current" in t -> "मोटर/कंप्रेसर में ओवर-करंट खराबी (तय सीमा से अधिक करंट)"
            "undervoltage" in t || "under voltage" in t -> "सप्लाई या DC बस वोल्टेज सामान्य से कम है"
            "overvoltage" in t || "over voltage" in t -> "सप्लाई या DC बस वोल्टेज सामान्य से अधिक है"
            "obc input" in t -> "ऑन-बोर्ड चार्जर (OBC) इनपुट वोल्टेज या सप्लाई में खराबी"
            "dcdc" in t -> "DC-DC कन्वर्टर (12V चार्जिंग) आउटपुट या सेल्फ-टेस्ट में खराबी"
            "acceleration pedal position sensor 1" in t -> "एक्सीलेटर पेडल सेंसर-1 में शॉर्ट/ओपन सर्किट खराबी"
            "acceleration pedal position sensor 2" in t -> "एक्सीलेटर पेडल सेंसर-2 में शॉर्ट/ओपन सर्किट खराबी"
            "air distribution motor" in t -> "AC एयर डिस्ट्रीब्यूशन फ्लैप मोटर जाम या सर्किट खराबी"
            "temperature door motor" in t -> "AC टेम्परेचर ब्लेंड डोर मोटर जाम या सर्किट खराबी"
            "recirculation motor" in t -> "AC फ्रेश/रीसर्कुलेशन फ्लैप मोटर जाम या सर्किट खराबी"
            "blower voltage feedback" in t -> "AC ब्लोअर मोटर स्पीड फीडबैक तय मान से मेल नहीं खा रहा है"
            "can bus off error" in t -> "CAN Bus संचार पूरी तरह बंद (Bus Off) हो गया है"
            "lost from" in t || "lost" in t ->
                "CAN नेटवर्क पर दूसरे कंट्रोल मॉड्यूल से आने वाला डेटा मैसेज गायब है ($english)"
            "wheel speed" in t -> "व्हील स्पीड (ABS) सेंसर का सिग्नल गायब या गलत आ रहा है"
            "torque sensor" in t || "steering" in t -> "इलेक्ट्रिक पावर स्टीयरिंग (EPS) मोटर या टॉर्क सेंसर में खराबी"
            "short cut to gnd" in t || "short to ground" in t -> "सेंसर या वायरिंग ग्राउंड (GND) से शॉर्ट है"
            "open load" in t || "open circuit" in t -> "ओपन सर्किट (तार कटा या कनेक्टर ढीला है)"
            "over temperature" in t || "overtemperature" in t -> "तापमान सुरक्षित सीमा से अधिक हो गया है"
            else -> explainDescriptionHi(code = "EV", descriptionEn = english)
        }
    }

    fun buildFullHindiBundle(record: DtcRecord): TranslatedDtcBundle {
        val descHi = resolveRecordHindi(record)
        val causesHi = record.possibleCauses.map { translateCauseToHindi(it) }
            .ifEmpty { listOf("संबंधित सेंसर, कनेक्टर पिन या वायरिंग हार्नेस की जांच करें।") }
        val symptomsHi = record.symptoms.map { translateSymptomToHindi(it, record.code) }
            .ifEmpty { listOf("डैशबोर्ड पर वार्निंग लाइट जलना और परफॉर्मेंस प्रभावित होना।") }
        val checksHi = record.diagnosticChecks.map { chk ->
            translateDiagnosticStepToHindi(
                stepNum = chk.step,
                title = chk.title,
                procedure = chk.procedure,
                toolRequired = chk.toolRequired,
                expectedReading = chk.expectedReading
            )
        }.ifEmpty {
            listOf("स्टेप 1 — डायग्नोस्टिक स्कैनर व मल्टीमीटर से सेंसर सप्लाई, ग्राउंड और लाइव रीडिंग जांचें।")
        }
        val repairsHi = record.correctiveActions.map { translateRepairToHindi(it) }
            .ifEmpty { listOf("कनेक्टर व वायरिंग सुधारें, खराब पुर्जा OEM पार्ट से बदलें और कोड क्लियर करें।") }
        val safetyHi = record.safetyWarnings.map { translateSafetyToHindi(it) }
            .ifEmpty { listOf("सर्विस से पहले चाबी बंद करें और बैटरी टर्मिनल सुरक्षित रूप से अलग करें।") }

        return TranslatedDtcBundle(
            dtcCode = record.code,
            languageCode = SupportedLanguage.HINDI.code,
            originalEnglishDescription = record.faultDescription,
            translatedDescription = descHi,
            possibleCauses = causesHi,
            symptoms = symptomsHi,
            diagnosticProcedure = checksHi,
            repairSolutions = repairsHi,
            safetyPrecautions = safetyHi,
            sourceLabel = "TVA हिंदी वर्कशॉप मैनुअल",
            isAiGenerated = false
        )
    }
}
