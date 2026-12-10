package com.techvehicle.app.data.catalog

import androidx.annotation.DrawableRes
import com.techvehicle.app.R

enum class GuideVehicleType(
    val label: String,
    val labelHi: String,
    val knowledgeCategoryId: String,
    val diagnosticsDomain: String,
    val sparePartsCategory: String
) {
    CAR(
        label = "Car",
        labelHi = "कार",
        knowledgeCategoryId = "CAR",
        diagnosticsDomain = "CAR",
        sparePartsCategory = "CAR"
    ),
    BIKE(
        label = "Bike",
        labelHi = "बाइक",
        knowledgeCategoryId = "BIKE",
        diagnosticsDomain = "ALL",
        sparePartsCategory = "ALL"
    ),
    JCB(
        label = "JCB",
        labelHi = "JCB",
        knowledgeCategoryId = "JCB",
        diagnosticsDomain = "JCB",
        sparePartsCategory = "JCB"
    );

    companion object {
        fun fromId(id: String?): GuideVehicleType =
            entries.firstOrNull { it.name.equals(id, ignoreCase = true) } ?: CAR
    }
}

data class ServiceGuidePartItem(
    val id: String,
    val title: String,
    val titleHi: String,
    @DrawableRes val iconRes: Int,
    val intervals: Map<GuideVehicleType, String>,
    val intervalsHi: Map<GuideVehicleType, String>,
    val shortIntervals: Map<GuideVehicleType, String>,
    val shortIntervalsHi: Map<GuideVehicleType, String>,
    val functionSummary: String,
    val functionSummaryHi: String,
    val warningSigns: List<String>,
    val warningSignsHi: List<String>,
    val smartTip: String,
    val smartTipHi: String,
    val dtcQueries: Map<GuideVehicleType, String>,
    val sparePartQuery: String,
    val isJcbHighlighted: Boolean = false
) {
    fun titleFor(isHindi: Boolean): String = if (isHindi) titleHi else title

    fun intervalFor(vehicle: GuideVehicleType, isHindi: Boolean = false): String =
        if (isHindi) {
            intervalsHi[vehicle] ?: intervals[vehicle] ?: "हर नियमित सर्विस पर जांचें"
        } else {
            intervals[vehicle] ?: "Inspect at every periodic service"
        }

    fun shortIntervalFor(vehicle: GuideVehicleType, isHindi: Boolean = false): String =
        if (isHindi) {
            shortIntervalsHi[vehicle] ?: shortIntervals[vehicle] ?: "जांच"
        } else {
            shortIntervals[vehicle] ?: "Check"
        }

    fun functionFor(isHindi: Boolean): String = if (isHindi) functionSummaryHi else functionSummary

    fun warningSignsFor(isHindi: Boolean): List<String> = if (isHindi) warningSignsHi else warningSigns

    fun tipFor(isHindi: Boolean): String = if (isHindi) smartTipHi else smartTip

    fun dtcQueryFor(vehicle: GuideVehicleType): String =
        dtcQueries[vehicle] ?: dtcQueries[GuideVehicleType.CAR].orEmpty()
}

object PartsServiceGuideCatalog {

    val allParts: List<ServiceGuidePartItem> = listOf(
        ServiceGuidePartItem(
            id = "engine_oil_filter",
            title = "Engine Oil & Filter",
            titleHi = "इंजन ऑयल व फ़िल्टर",
            iconRes = R.drawable.img_guide_engine_oil,
            intervals = mapOf(
                GuideVehicleType.CAR to "10,000 km / 1 Year",
                GuideVehicleType.BIKE to "3,000–5,000 km",
                GuideVehicleType.JCB to "500 Hours"
            ),
            intervalsHi = mapOf(
                GuideVehicleType.CAR to "10,000 किमी / 1 साल",
                GuideVehicleType.BIKE to "3,000–5,000 किमी",
                GuideVehicleType.JCB to "500 घंटे"
            ),
            shortIntervals = mapOf(
                GuideVehicleType.CAR to "10k km / 1Y",
                GuideVehicleType.BIKE to "3k–5k km",
                GuideVehicleType.JCB to "500 Hrs"
            ),
            shortIntervalsHi = mapOf(
                GuideVehicleType.CAR to "10k किमी",
                GuideVehicleType.BIKE to "3-5k किमी",
                GuideVehicleType.JCB to "500 घंटे"
            ),
            functionSummary = "Lubricates moving pistons, crankshaft, and turbo bearings while trapping carbon sludge and metal wear particles.",
            functionSummaryHi = "इंजन के पिस्टन, क्रैंकशाफ्ट और टर्बो बेयरिंग को चिकनाई देता है और तेल में जमा कार्बन व धातु के कणों को छानता है।",
            warningSigns = listOf(
                "Dark, gritty oil on dipstick or low oil pressure warning light",
                "Rough engine knocking sound or elevated operating temperature"
            ),
            warningSignsHi = listOf(
                "डिपस्टिक पर तेल काला/गाढ़ा दिखना या डैशबोर्ड पर ऑयल प्रेशर लाइट जलना",
                "इंजन से खट-खट की आवाज़ आना या इंजन का जल्दी गर्म होना"
            ),
            smartTip = "Always replace the oil filter and drain plug crush washer with every oil change.",
            smartTipHi = "इंजन ऑयल बदलते समय हमेशा नया ऑयल फ़िल्टर और ड्रेन बोल्ट वाशर ज़रूर बदलें।",
            dtcQueries = mapOf(
                GuideVehicleType.CAR to "P052",
                GuideVehicleType.BIKE to "P052",
                GuideVehicleType.JCB to "Oil"
            ),
            sparePartQuery = "Oil"
        ),
        ServiceGuidePartItem(
            id = "air_filter",
            title = "Air Filter",
            titleHi = "एयर फ़िल्टर",
            iconRes = R.drawable.img_guide_air_filter,
            intervals = mapOf(
                GuideVehicleType.CAR to "10,000–15,000 km",
                GuideVehicleType.BIKE to "8,000–10,000 km",
                GuideVehicleType.JCB to "250–500 Hours"
            ),
            intervalsHi = mapOf(
                GuideVehicleType.CAR to "10,000–15,000 किमी",
                GuideVehicleType.BIKE to "8,000–10,000 किमी",
                GuideVehicleType.JCB to "250–500 घंटे"
            ),
            shortIntervals = mapOf(
                GuideVehicleType.CAR to "10k–15k km",
                GuideVehicleType.BIKE to "8k–10k km",
                GuideVehicleType.JCB to "250–500 Hrs"
            ),
            shortIntervalsHi = mapOf(
                GuideVehicleType.CAR to "10-15k किमी",
                GuideVehicleType.BIKE to "8-10k किमी",
                GuideVehicleType.JCB to "250-500 घं"
            ),
            functionSummary = "Blocks abrasive dust, sand, and debris from entering the engine intake manifold and turbocharger blades.",
            functionSummaryHi = "धूल, मिट्टी और कचरे को इंजन के इंटेक और टर्बोचार्जर के अंदर जाने से रोकता है ताकि साफ हवा मिल सके।",
            warningSigns = listOf(
                "Sluggish throttle pickup, black exhaust smoke, or poor mileage",
                "Air filter restriction indicator tripped or clogged dark pleats"
            ),
            warningSignsHi = listOf(
                "गाड़ी का पिकअप कम होना, काला धुआँ निकलना और माइलेज गिरना",
                "एयर फ़िल्टर चोक इंडिकेटर जलना या फ़िल्टर पर मोटी धूल जमना"
            ),
            smartTip = "In dusty JCB/construction sites, clean the outer safety element gently and replace on schedule.",
            smartTipHi = "धूल भरी JCB साइट पर एयर फ़िल्टर को समय पर बदलें; इनर सेफ्टी फ़िल्टर को कभी हवा से साफ न करें।",
            dtcQueries = mapOf(
                GuideVehicleType.CAR to "P0101",
                GuideVehicleType.BIKE to "P0107",
                GuideVehicleType.JCB to "MAF"
            ),
            sparePartQuery = "Filter"
        ),
        ServiceGuidePartItem(
            id = "fuel_filter_water_separator",
            title = "Fuel Filter / Water Separator",
            titleHi = "फ्यूल फ़िल्टर / वाटर सेपरेटर",
            iconRes = R.drawable.img_guide_fuel_filter,
            intervals = mapOf(
                GuideVehicleType.CAR to "20,000–30,000 km",
                GuideVehicleType.BIKE to "15,000 km",
                GuideVehicleType.JCB to "500 Hours (daily water drain)"
            ),
            intervalsHi = mapOf(
                GuideVehicleType.CAR to "20,000–30,000 किमी",
                GuideVehicleType.BIKE to "15,000 किमी",
                GuideVehicleType.JCB to "500 घंटे (रोज़ाना पानी ड्रेन करें)"
            ),
            shortIntervals = mapOf(
                GuideVehicleType.CAR to "20k–30k km",
                GuideVehicleType.BIKE to "15k km",
                GuideVehicleType.JCB to "500 Hrs"
            ),
            shortIntervalsHi = mapOf(
                GuideVehicleType.CAR to "20-30k किमी",
                GuideVehicleType.BIKE to "15k किमी",
                GuideVehicleType.JCB to "500 घंटे"
            ),
            functionSummary = "Screens microscopic dirt particles and drains moisture from fuel before it damages high-pressure injectors.",
            functionSummaryHi = "डीज़ल/पेट्रोल से बारीक कचरा और पानी की बूंदों को अलग करता है ताकि हाई-प्रेशर फ्यूल पंप व इंजेक्टर सुरक्षित रहें।",
            warningSigns = listOf(
                "Hard cold starting, engine hesitation, or stalling under load",
                "Water-in-fuel indicator illuminated or cloudy sediment in bowl"
            ),
            warningSignsHi = listOf(
                "सुबह गाड़ी स्टार्ट होने में दिक्कत, लोड पर झटके लेना या बंद होना",
                "डैशबोर्ड पर Water-in-Fuel लाइट जलना या बाउल में पानी दिखना"
            ),
            smartTip = "Drain water from the JCB separator bowl every morning before starting the engine.",
            smartTipHi = "JCB मशीन में रोज़ सुबह काम शुरू करने से पहले वाटर सेपरेटर के नीचे का ड्रेन नट खोलकर पानी निकालें।",
            dtcQueries = mapOf(
                GuideVehicleType.CAR to "P0087",
                GuideVehicleType.BIKE to "Fuel",
                GuideVehicleType.JCB to "Fuel"
            ),
            sparePartQuery = "Fuel"
        ),
        ServiceGuidePartItem(
            id = "brake_pads_discs",
            title = "Brake Pads & Discs",
            titleHi = "ब्रेक पैड और डिस्क",
            iconRes = R.drawable.img_guide_brake_pads,
            intervals = mapOf(
                GuideVehicleType.CAR to "30,000–40,000 km",
                GuideVehicleType.BIKE to "12,000–18,000 km",
                GuideVehicleType.JCB to "1,000–1,500 Hours"
            ),
            intervalsHi = mapOf(
                GuideVehicleType.CAR to "30,000–40,000 किमी",
                GuideVehicleType.BIKE to "12,000–18,000 किमी",
                GuideVehicleType.JCB to "1,000–1,500 घंटे"
            ),
            shortIntervals = mapOf(
                GuideVehicleType.CAR to "30k–40k km",
                GuideVehicleType.BIKE to "12k–18k km",
                GuideVehicleType.JCB to "1k–1.5k Hrs"
            ),
            shortIntervalsHi = mapOf(
                GuideVehicleType.CAR to "30-40k किमी",
                GuideVehicleType.BIKE to "12-18k किमी",
                GuideVehicleType.JCB to "1-1.5k घं"
            ),
            functionSummary = "Converts hydraulic caliper force into friction against steel rotors to decelerate and hold the vehicle safely.",
            functionSummaryHi = "हाइड्रोलिक कैलिपर के दबाव से डिस्क रोटर को पकड़कर गाड़ी या मशीन को सुरक्षित तरीके से रोकता है।",
            warningSigns = listOf(
                "High-pitched squealing, grinding noise, or brake pedal vibration",
                "Longer stopping distance or pad friction thickness below 3 mm"
            ),
            warningSignsHi = listOf(
                "ब्रेक लगाते समय चीखने/रगड़ने की आवाज़ या पेडल में कंपन महसूस होना",
                "गाड़ी रुकने में ज़्यादा दूरी लेना या पैड की मोटाई 3 mm से कम होना"
            ),
            smartTip = "Inspect brake fluid moisture level and disc lip wear whenever fitting new pads.",
            smartTipHi = "नए ब्रेक पैड लगाते समय डिस्क पर स्क्रैच और ब्रेक ऑयल (DOT4) का लेवल भी ज़रूर चेक करें।",
            dtcQueries = mapOf(
                GuideVehicleType.CAR to "C00",
                GuideVehicleType.BIKE to "C0035",
                GuideVehicleType.JCB to "Brake"
            ),
            sparePartQuery = "ABS"
        ),
        ServiceGuidePartItem(
            id = "clutch_plate_transmission",
            title = "Clutch Plate & Transmission",
            titleHi = "क्लच प्लेट व ट्रांसमिशन",
            iconRes = R.drawable.img_guide_clutch_plate,
            intervals = mapOf(
                GuideVehicleType.CAR to "60,000–80,000 km",
                GuideVehicleType.BIKE to "25,000–35,000 km",
                GuideVehicleType.JCB to "1,000 Hours (trans oil/strainer)"
            ),
            intervalsHi = mapOf(
                GuideVehicleType.CAR to "60,000–80,000 किमी",
                GuideVehicleType.BIKE to "25,000–35,000 किमी",
                GuideVehicleType.JCB to "1,000 घंटे (ट्रांसमिशन ऑयल व स्ट्रेनर)"
            ),
            shortIntervals = mapOf(
                GuideVehicleType.CAR to "60k–80k km",
                GuideVehicleType.BIKE to "25k–35k km",
                GuideVehicleType.JCB to "1,000 Hrs"
            ),
            shortIntervalsHi = mapOf(
                GuideVehicleType.CAR to "60-80k किमी",
                GuideVehicleType.BIKE to "25-35k किमी",
                GuideVehicleType.JCB to "1,000 घंटे"
            ),
            functionSummary = "Couples engine torque smoothly to the gearbox and protects shuttle/gear teeth under heavy load shifts.",
            functionSummaryHi = "इंजन की ताकत को गियरबॉक्स तक बिना झटके पहुँचाता है और भारी लोड में गियर शिफ्टिंग को स्मूथ रखता है।",
            warningSigns = listOf(
                "Engine revs rise without speed gain (clutch slipping) on inclines",
                "Hard gear engagement, burning smell, or jerky shuttle drive"
            ),
            warningSignsHi = listOf(
                "चढ़ाई पर इंजन की रेस बढ़ना लेकिन गाड़ी की स्पीड न बढ़ना (क्लच स्लिप)",
                "गियर अटकना, जलने की बदबू आना या JCB शटल में झटका लगना"
            ),
            smartTip = "Never rest your foot on the clutch pedal while driving; clean JCB transmission suction strainer every 1,000 hrs.",
            smartTipHi = "चलती गाड़ी में क्लच पेडल पर पैर न रखें; JCB में हर 1,000 घंटे पर ट्रांसमिशन स्ट्रेनर साफ करें।",
            dtcQueries = mapOf(
                GuideVehicleType.CAR to "P07",
                GuideVehicleType.BIKE to "Gear",
                GuideVehicleType.JCB to "Transmission"
            ),
            sparePartQuery = "Transmission"
        ),
        ServiceGuidePartItem(
            id = "suspension_shocker",
            title = "Suspension & Shocker",
            titleHi = "सस्पेंशन और शॉकर",
            iconRes = R.drawable.img_guide_suspension,
            intervals = mapOf(
                GuideVehicleType.CAR to "60,000–80,000 km",
                GuideVehicleType.BIKE to "Fork oil @ 20,000 km",
                GuideVehicleType.JCB to "Kingpin/bush grease @ 50 Hours"
            ),
            intervalsHi = mapOf(
                GuideVehicleType.CAR to "60,000–80,000 किमी",
                GuideVehicleType.BIKE to "फोर्क ऑयल @ 20,000 किमी",
                GuideVehicleType.JCB to "किंगपिन व बुश ग्रीस @ 50 घंटे"
            ),
            shortIntervals = mapOf(
                GuideVehicleType.CAR to "60k–80k km",
                GuideVehicleType.BIKE to "20k km",
                GuideVehicleType.JCB to "50 Hrs"
            ),
            shortIntervalsHi = mapOf(
                GuideVehicleType.CAR to "60-80k किमी",
                GuideVehicleType.BIKE to "20k किमी",
                GuideVehicleType.JCB to "50 घंटे"
            ),
            functionSummary = "Dampens bumps and heavy axle impacts to preserve tyre contact, steering precision, and ride stability.",
            functionSummaryHi = "गड्ढों और भारी झटकों को सोखकर टायरों की सड़क पर पकड़ और स्टीयरिंग का संतुलन बनाए रखता है।",
            warningSigns = listOf(
                "Oil leaking down damper body or excessive nose-dive when braking",
                "Clunking knocks over potholes or sloppy kingpin/bush play"
            ),
            warningSignsHi = listOf(
                "शॉकर के पाइप पर तेल रिसना या ब्रेक मारते समय गाड़ी आगे ज़्यादा झुकना",
                "गड्ढों में ठक-ठक की आवाज़ आना या पिन-बुश में ज़्यादा प्ले होना"
            ),
            smartTip = "Replace shock absorbers in axle pairs (left + right together) for balanced handling.",
            smartTipHi = "संतुलित राइड के लिए आगे या पीछे के दोनों शॉकर हमेशा एक साथ जोड़ी में बदलें।",
            dtcQueries = mapOf(
                GuideVehicleType.CAR to "Steering",
                GuideVehicleType.BIKE to "ABS",
                GuideVehicleType.JCB to "Hydraulic"
            ),
            sparePartQuery = ""
        ),
        ServiceGuidePartItem(
            id = "tyres_alignment",
            title = "Tyres & Alignment",
            titleHi = "टायर व व्हील अलाइनमेंट",
            iconRes = R.drawable.img_guide_tyre_align,
            intervals = mapOf(
                GuideVehicleType.CAR to "Alignment @ 5,000 km, Tyre @ 45,000 km",
                GuideVehicleType.BIKE to "Tyre @ 25,000–30,000 km",
                GuideVehicleType.JCB to "2,000–3,000 Hours"
            ),
            intervalsHi = mapOf(
                GuideVehicleType.CAR to "अलाइनमेंट @ 5,000 किमी, टायर @ 45,000 किमी",
                GuideVehicleType.BIKE to "टायर @ 25,000–30,000 किमी",
                GuideVehicleType.JCB to "2,000–3,000 घंटे"
            ),
            shortIntervals = mapOf(
                GuideVehicleType.CAR to "Align 5k / 45k",
                GuideVehicleType.BIKE to "25k–30k km",
                GuideVehicleType.JCB to "2k–3k Hrs"
            ),
            shortIntervalsHi = mapOf(
                GuideVehicleType.CAR to "5k / 45k किमी",
                GuideVehicleType.BIKE to "25-30k किमी",
                GuideVehicleType.JCB to "2-3k घंटे"
            ),
            functionSummary = "Delivers road traction, load capacity, and straight-line wheel geometry while minimizing rolling wear.",
            functionSummaryHi = "सड़क पर ग्रिप, भारी वज़न संभालने की क्षमता और सीधी स्टीयरिंग ज्योमेट्री बनाए रखता है।",
            warningSigns = listOf(
                "Uneven shoulder tread wear or steering pulling left/right",
                "Sidewall cracks, bulges, or steering wobble above 60 km/h"
            ),
            warningSignsHi = listOf(
                "टायर के एक किनारे का ज़्यादा घिसना या स्टीयरिंग का एक तरफ खिंचना",
                "टायर साइड में दरार/फूलन या 60 किमी/घंटा से ऊपर स्टीयरिंग कांपना"
            ),
            smartTip = "Rotate car tyres every 10,000 km and check air pressure cold every week.",
            smartTipHi = "हर 10,000 किमी पर कार के टायर रोटेट करें और ठंडे टायर में सही हवा का प्रेशर बनाए रखें।",
            dtcQueries = mapOf(
                GuideVehicleType.CAR to "Wheel Speed",
                GuideVehicleType.BIKE to "C0035",
                GuideVehicleType.JCB to "Speed"
            ),
            sparePartQuery = "Wheel"
        ),
        ServiceGuidePartItem(
            id = "battery_alternator",
            title = "Battery & Alternator",
            titleHi = "बैटरी व अल्टरनेटर",
            iconRes = R.drawable.img_guide_battery_alt,
            intervals = mapOf(
                GuideVehicleType.CAR to "3–4 Years life (check voltage & terminals every service)",
                GuideVehicleType.BIKE to "3–4 Years life (check voltage & terminals every service)",
                GuideVehicleType.JCB to "3–4 Years life (check voltage & terminals every service)"
            ),
            intervalsHi = mapOf(
                GuideVehicleType.CAR to "3–4 साल लाइफ (हर सर्विस पर वोल्टेज व टर्मिनल जांचें)",
                GuideVehicleType.BIKE to "3–4 साल लाइफ (हर सर्विस पर वोल्टेज व टर्मिनल जांचें)",
                GuideVehicleType.JCB to "3–4 साल लाइफ (हर सर्विस पर वोल्टेज व टर्मिनल जांचें)"
            ),
            shortIntervals = mapOf(
                GuideVehicleType.CAR to "3–4 Years",
                GuideVehicleType.BIKE to "3–4 Years",
                GuideVehicleType.JCB to "3–4 Years"
            ),
            shortIntervalsHi = mapOf(
                GuideVehicleType.CAR to "3–4 साल",
                GuideVehicleType.BIKE to "3–4 साल",
                GuideVehicleType.JCB to "3–4 साल"
            ),
            functionSummary = "Supplies cranking power for starting and maintains steady 13.8V–14.4V charging output for all vehicle ECUs.",
            functionSummaryHi = "इंजन स्टार्ट करने के लिए हाई करंट देता है और अल्टरनेटर द्वारा ECU व लाइट्स को 13.8V–14.4V चार्जिंग देता है।",
            warningSigns = listOf(
                "Slow starter cranking, dim lamps, or battery alert icon while driving",
                "Acid corrosion on terminals or recurring ECU low-voltage codes"
            ),
            warningSignsHi = listOf(
                "सेल्फ धीमा घूमना, हेडलाइट धीमी पड़ना या चलते समय बैटरी आइकन जलना",
                "टर्मिनल पर सफेद/हरा जंग जमना या बार-बार ECU लो-वोल्टेज एरर आना"
            ),
            smartTip = "Healthy idle charging should measure 13.8V–14.4V; resting battery should read >= 12.5V.",
            smartTipHi = "इंजन चालू होने पर चार्जिंग वोल्टेज 13.8V–14.4V और बंद हालत में बैटरी 12.5V+ होनी चाहिए।",
            dtcQueries = mapOf(
                GuideVehicleType.CAR to "P0562",
                GuideVehicleType.BIKE to "P0562",
                GuideVehicleType.JCB to "P0562"
            ),
            sparePartQuery = ""
        ),
        ServiceGuidePartItem(
            id = "spark_plug_fuel_injector",
            title = "Spark Plug / Fuel Injector",
            titleHi = "स्पार्क प्लग / फ्यूल इंजेक्टर",
            iconRes = R.drawable.img_guide_spark_injector,
            intervals = mapOf(
                GuideVehicleType.CAR to "Fuel Injector = 60,000+ km",
                GuideVehicleType.BIKE to "Spark Plug = 10,000–15,000 km",
                GuideVehicleType.JCB to "Fuel Injector = 2,000 Hours"
            ),
            intervalsHi = mapOf(
                GuideVehicleType.CAR to "फ्यूल इंजेक्टर = 60,000+ किमी",
                GuideVehicleType.BIKE to "स्पार्क प्लग = 10,000–15,000 किमी",
                GuideVehicleType.JCB to "फ्यूल इंजेक्टर = 2,000 घंटे"
            ),
            shortIntervals = mapOf(
                GuideVehicleType.CAR to "60,000+ km",
                GuideVehicleType.BIKE to "10k–15k km",
                GuideVehicleType.JCB to "2,000 Hrs"
            ),
            shortIntervalsHi = mapOf(
                GuideVehicleType.CAR to "60k+ किमी",
                GuideVehicleType.BIKE to "10-15k किमी",
                GuideVehicleType.JCB to "2,000 घंटे"
            ),
            functionSummary = "Ignites the compressed air-fuel charge (spark plug) or atomizes high-pressure diesel mist into cylinders (injector).",
            functionSummaryHi = "सिलेंडर में हवा-पेट्रोल मिश्रण को चिंगारी (स्पार्क प्लग) देता है या हाई-प्रेशर डीज़ल की महीन फुहार (इंजेक्टर) छोड़ता है।",
            warningSigns = listOf(
                "Rough engine idle, misfire shudder, or delayed throttle response",
                "Excessive black/white exhaust smoke or sharp drop in fuel economy"
            ),
            warningSignsHi = listOf(
                "इंजन का कांपना (मिसफायर), आइडल में बंद होना या रेस धीमे लेना",
                "एग्जॉस्ट से ज़्यादा काला/सफेद धुआँ आना और एवरेज अचानक गिरना"
            ),
            smartTip = "Never hammer or open CRDi injectors without cleanroom calibration; replace copper seating washers every removal.",
            smartTipHi = "इंजेक्टर खोलने पर हमेशा नया कॉपर वाशर लगाएँ और स्पार्क प्लग गैप 0.75–0.85 mm पर सेट रखें।",
            dtcQueries = mapOf(
                GuideVehicleType.CAR to "P0300",
                GuideVehicleType.BIKE to "P0300",
                GuideVehicleType.JCB to "Injector"
            ),
            sparePartQuery = "Injector"
        ),
        ServiceGuidePartItem(
            id = "coolant_radiator",
            title = "Coolant & Radiator",
            titleHi = "कूलेंट व रेडिएटर",
            iconRes = R.drawable.img_guide_coolant_rad,
            intervals = mapOf(
                GuideVehicleType.CAR to "40,000 km / 2 Years",
                GuideVehicleType.BIKE to "20,000 km (liquid cooled)",
                GuideVehicleType.JCB to "1,000 Hours"
            ),
            intervalsHi = mapOf(
                GuideVehicleType.CAR to "40,000 किमी / 2 साल",
                GuideVehicleType.BIKE to "20,000 किमी (लिक्विड कूल्ड)",
                GuideVehicleType.JCB to "1,000 घंटे"
            ),
            shortIntervals = mapOf(
                GuideVehicleType.CAR to "40k km / 2Y",
                GuideVehicleType.BIKE to "20,000 km",
                GuideVehicleType.JCB to "1,000 Hrs"
            ),
            shortIntervalsHi = mapOf(
                GuideVehicleType.CAR to "40k किमी",
                GuideVehicleType.BIKE to "20k किमी",
                GuideVehicleType.JCB to "1,000 घंटे"
            ),
            functionSummary = "Transfers excess combustion heat from engine jackets to the radiator fins while preventing scale and boiling.",
            functionSummaryHi = "इंजन की अत्यधिक गर्मी को रेडिएटर के ज़रिए बाहर निकालता है और अंदर जंग व उबलने (Overheating) से बचाता है।",
            warningSigns = listOf(
                "Coolant temperature gauge climbing high or cooling fan running nonstop",
                "Rusty brown coolant, sweet smell, or damp hose/radiator leaks"
            ),
            warningSignsHi = listOf(
                "मीटर पर टेम्परेचर गेज लाल निशान की ओर बढ़ना या कूलिंग फैन लगातार चलना",
                "कूलेंट का रंग मटमैला/जंग जैसा होना या पाइप से लीकेज दिखना"
            ),
            smartTip = "Never open a hot radiator cap; top up only with premixed OEM coolant—not plain tap water.",
            smartTipHi = "गर्म इंजन का रेडिएटर कैप कभी न खोलें; हमेशा सादा पानी की जगह OEM प्री-मिक्स्ड कूलेंट ही डालें।",
            dtcQueries = mapOf(
                GuideVehicleType.CAR to "P011",
                GuideVehicleType.BIKE to "P011",
                GuideVehicleType.JCB to "Coolant"
            ),
            sparePartQuery = ""
        ),
        ServiceGuidePartItem(
            id = "timing_belt_chain_kit",
            title = "Timing Belt / Chain Kit",
            titleHi = "टाइमिंग बेल्ट / चेन किट",
            iconRes = R.drawable.img_guide_timing_kit,
            intervals = mapOf(
                GuideVehicleType.CAR to "Timing Belt = 80,000–1,00,000 km",
                GuideVehicleType.BIKE to "Chain Sprocket = 15,000–20,000 km",
                GuideVehicleType.JCB to "Gear train / belt check @ 500 Hours"
            ),
            intervalsHi = mapOf(
                GuideVehicleType.CAR to "टाइमिंग बेल्ट = 80,000–1,00,000 किमी",
                GuideVehicleType.BIKE to "चेन स्प्रॉकेट = 15,000–20,000 किमी",
                GuideVehicleType.JCB to "गियर ट्रेन / बेल्ट जांच @ 500 घंटे"
            ),
            shortIntervals = mapOf(
                GuideVehicleType.CAR to "80k–1L km",
                GuideVehicleType.BIKE to "15k–20k km",
                GuideVehicleType.JCB to "500 Hrs"
            ),
            shortIntervalsHi = mapOf(
                GuideVehicleType.CAR to "80k-1L किमी",
                GuideVehicleType.BIKE to "15-20k किमी",
                GuideVehicleType.JCB to "500 घंटे"
            ),
            functionSummary = "Keeps crankshaft and camshaft timing synchronized or transfers reliable mechanical drive without slip.",
            functionSummaryHi = "क्रैंकशाफ्ट और कैमशाफ्ट की टाइमिंग को बिल्कुल सही तालमेल में रखता है (या बाइक में पहिये को पावर ट्रांसफर करता है)।",
            warningSigns = listOf(
                "Rattling, whining, or slapping sound from timing cover or chain",
                "Cracked belt ribs, hooked sprocket teeth, or cam/crank sync error"
            ),
            warningSignsHi = listOf(
                "टाइमिंग कवर या चेन से खड़खड़ाहट/सीटी जैसी आवाज़ आना",
                "बेल्ट में दरारें दिखना, स्प्रॉकेट के दांत घिसना या कैम/क्रैंक फॉल्ट कोड आना"
            ),
            smartTip = "Replace the tensioner pulley and water pump together when doing a car timing belt overhaul.",
            smartTipHi = "कार की टाइमिंग बेल्ट बदलते समय टेंशनर पुली और वाटर पंप की जांच भी साथ में ज़रूर करें।",
            dtcQueries = mapOf(
                GuideVehicleType.CAR to "P0016",
                GuideVehicleType.BIKE to "Cam",
                GuideVehicleType.JCB to "P0340"
            ),
            sparePartQuery = ""
        ),
        ServiceGuidePartItem(
            id = "hydraulic_oil_hoses",
            title = "Hydraulic Oil & Hoses",
            titleHi = "हाइड्रोलिक ऑयल व होज़",
            iconRes = R.drawable.img_guide_hydraulic_hose,
            intervals = mapOf(
                GuideVehicleType.CAR to "Power steering fluid check @ 40,000 km",
                GuideVehicleType.BIKE to "N/A (check fork seals)",
                GuideVehicleType.JCB to "Filter @ 500–1,000 Hrs, Oil @ 2,000 Hrs, Grease @ 10–50 Hrs"
            ),
            intervalsHi = mapOf(
                GuideVehicleType.CAR to "पावर स्टीयरिंग ऑयल जांच @ 40,000 किमी",
                GuideVehicleType.BIKE to "लागू नहीं (फोर्क सील जांचें)",
                GuideVehicleType.JCB to "फ़िल्टर @ 500–1,000 घंटे, ऑयल @ 2,000 घंटे, ग्रीस @ 10–50 घंटे"
            ),
            shortIntervals = mapOf(
                GuideVehicleType.CAR to "40,000 km",
                GuideVehicleType.BIKE to "Fork Seals",
                GuideVehicleType.JCB to "500 / 2k Hrs"
            ),
            shortIntervalsHi = mapOf(
                GuideVehicleType.CAR to "40k किमी",
                GuideVehicleType.BIKE to "फोर्क सील",
                GuideVehicleType.JCB to "500 / 2k घं"
            ),
            functionSummary = "Delivers pressurized hydraulic power to loader arms, backhoe rams, and power steering through reinforced hoses.",
            functionSummaryHi = "मज़बूत हाई-प्रेशर होज़ पाइप के ज़रिए JCB बूम, लोडर सिलेंडर व पावर स्टीयरिंग को हाइड्रोलिक प्रेशर पहुंचाता है।",
            warningSigns = listOf(
                "Slow, jerky boom/steering response or loud hydraulic pump whine",
                "Oil weeping at crimped hose ferrules, cracks, or milky foam in tank"
            ),
            warningSignsHi = listOf(
                "बूम या स्टीयरिंग का धीमा/झटके से चलना या हाइड्रोलिक पंप से तेज़ आवाज़ आना",
                "होज़ फिटिंग से तेल रिसना, रबर में दरार या टैंक में दूधिया झाग बनना"
            ),
            smartTip = "Never feel for hydraulic pinhole leaks with bare hands—pressurized fluid can pierce skin.",
            smartTipHi = "हाइड्रोलिक लीकेज कभी नंगे हाथ से चेक न करें; काम से पहले बूम व लोडर को जमीन पर टिका दें।",
            dtcQueries = mapOf(
                GuideVehicleType.CAR to "Steering",
                GuideVehicleType.BIKE to "ABS",
                GuideVehicleType.JCB to "JCB-2001"
            ),
            sparePartQuery = "Hydraulic",
            isJcbHighlighted = true
        )
    )
}
