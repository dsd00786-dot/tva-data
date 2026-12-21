package com.techvehicle.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.techvehicle.app.R
import kotlin.math.cos
import kotlin.math.sin

enum class ViewerMode {
    SOLID, WIREFRAME, XRAY, EXPLODED
}

data class Hotspot3d(
    val id: String,
    val titleEn: String,
    val titleHi: String,
    val descEn: String,
    val descHi: String,
    val relativeX: Float,
    val relativeY: Float
)

data class Component3dItem(
    val id: String,
    val nameEn: String,
    val nameHi: String,
    val categoryEn: String,
    val categoryHi: String,
    val oemCode: String,
    val photoRes: Int,
    val badgeColor: Color,
    val lifespan: String,
    val torqueSpec: String,
    val materialGrade: String,
    val failureSymptomsEn: String,
    val failureSymptomsHi: String,
    val associatedDtc: String,
    val detailsEn: String,
    val detailsHi: String,
    val specs: List<String>,
    val hotspots: List<Hotspot3d>
)

@Composable
fun Interactive3dViewerDialog(
    initialCategory: String = "JCB", // "JCB", "CAR", "BIKE"
    isHindi: Boolean = false,
    onDismiss: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf(initialCategory) }
    
    val items = remember(selectedCategory) {
        when (selectedCategory) {
            "JCB" -> listOf(
                Component3dItem(
                    id = "jcb_boom",
                    nameEn = "JCB Heavy Excavator Boom & Hydraulic Cylinder Assembly",
                    nameHi = "जेसीबी भारी एक्सकेवेटर बूम और हाइड्रोलिक सिलेंडर असेंबली",
                    categoryEn = "Heavy Machinery / Hydraulics",
                    categoryHi = "भारी मशीनरी / हाइड्रोलिक्स",
                    oemCode = "OEM-JCB-BM91",
                    photoRes = R.drawable.img_part_tractor_cyl,
                    badgeColor = Color(0xFFEAB308), // Yellow
                    lifespan = "12,000 Operating Hours",
                    torqueSpec = "420 Nm (Pivot Bolts)",
                    materialGrade = "Hardox 450 Abrasion Resistant Steel",
                    failureSymptomsEn = "Hydraulic pressure drop, oil weeping at glands, slow boom lift response.",
                    failureSymptomsHi = "हाइड्रोलिक दबाव में गिरावट, ग्लैंड्स पर तेल रिसाव, बूम उठने में धीमी प्रतिक्रिया।",
                    associatedDtc = "JCB-HYD-502 / SPN 3342",
                    detailsEn = "Engineered for extreme earthmoving and quarry workloads. Features multi-stage induction hardened chrome-plated piston rods and heavy box-section robotic welds.",
                    detailsHi = "अत्यधिक मिट्टी खुदाई और खदान के काम के लिए इंजीनियर किया गया। इसमें मल्टी-स्टेज क्रोम-प्लेटेड पिस्टन रॉड और रोबोटिक वेल्ड्स हैं।",
                    specs = listOf("Operating Pressure: 280 bar", "Boom Reach: 5.7m", "Cylinder Bore: 110mm", "Oil Flow: 150 LPM"),
                    hotspots = listOf(
                        Hotspot3d("h1", "Hydraulic Sealing Gland", "हाइड्रोलिक सीलिंग ग्लैंड", "Prevents high-pressure oil leakage during heavy excavation loads.", "भारी खुदाई के दौरान उच्च दबाव वाले तेल के रिसाव को रोकता है।", -0.3f, -0.4f),
                        Hotspot3d("h2", "Forged Steel Pivot Pin", "फोर्ज्ड स्टील पिवट पिन", "Heat-treated pivot joint supporting high torque articulation.", "हाई टॉर्क आर्टिकुलेशन का समर्थन करने वाला हीट-ट्रीटेड पिवट ज्वाइंट।", 0.2f, 0.1f),
                        Hotspot3d("h3", "Reinforced Boom Arm", "प्रबलित बूम आर्म", "Box-section robotic welded steel structure for maximum bending resistance.", "अधिकतम झुकने के प्रतिरोध के लिए बॉक्स-सेक्शन रोबोटिक वेल्डेड स्टील संरचना।", 0.0f, 0.4f)
                    )
                ),
                Component3dItem(
                    id = "jcb_engine",
                    nameEn = "JCB Dieselmax 444 Tier-4 Stage V Turbo Engine",
                    nameHi = "जेसीबी डीजलमैक्स 444 टियर-4 स्टेज V टर्बो इंजन",
                    categoryEn = "Power Unit / Powertrain",
                    categoryHi = "पावर यूनिट / पावरट्रेन",
                    oemCode = "OEM-JCB-ENG4",
                    photoRes = R.drawable.img_part_jcb_mecu,
                    badgeColor = Color(0xFFD97706), // Amber
                    lifespan = "15,000 Operating Hours",
                    torqueSpec = "440 Nm @ 1200 RPM",
                    materialGrade = "Compact Graphite Iron (CGI) Block",
                    failureSymptomsEn = "Black exhaust smoke, hard cold start, low turbo boost pressure, EGR clogging.",
                    failureSymptomsHi = "काला निकास धुआं, कठिन कोल्ड स्टार्ट, कम टर्बो बूस्ट दबाव, ईजीआर चोक होना।",
                    associatedDtc = "SPN 110 FMI 4 / P0234",
                    detailsEn = "High-torque heavy commercial diesel engine delivering robust performance under severe duty cycles with advanced common rail injection.",
                    detailsHi = "उन्नत कॉमन रेल इंजेक्शन के साथ गंभीर ड्यूटी चक्रों के तहत मजबूत प्रदर्शन देने वाला भारी वाणिज्यिक डीजल इंजन।",
                    specs = listOf("Displacement: 4.4 Litres", "Power: 74HP - 100HP", "Aspiration: Turbocharged Intercooled", "Injection: Delphi CRS"),
                    hotspots = listOf(
                        Hotspot3d("e1", "Turbocharger Turbine", "टर्बोचार्जर टर्बाइन", "Boosts intake air pressure utilizing exhaust gas energy.", "निकास गैस ऊर्जा का उपयोग करके सेवन वायु दबाव को बढ़ाता है।", 0.3f, -0.3f),
                        Hotspot3d("e2", "High-Pressure Common Rail", "हाई-प्रेशर कॉमन रेल", "Delivers precise fuel atomization at 1600 bar injection pressure.", "1600 बार इंजेक्शन दबाव पर सटीक ईंधन परमाणुकरण प्रदान करता है।", -0.2f, -0.1f),
                        Hotspot3d("e3", "Heavy Cast Iron Crankcase", "हेवी कास्ट आयरन क्रैंककेस", "Rigid structural housing absorbing high combustion pressures.", "उच्च दहन दबाव को अवशोषित करने वाली कठोर संरचनात्मक आवास।", 0.0f, 0.4f)
                    )
                )
            )
            "CAR" -> listOf(
                Component3dItem(
                    id = "car_turbo",
                    nameEn = "Variable Geometry Twin-Scroll Turbocharger",
                    nameHi = "वैरिएबल ज्योमेट्री ट्विन-स्क्रॉल टर्बोचार्जर",
                    categoryEn = "Forced Induction / Engine",
                    categoryHi = "फोर्सड इंडक्शन / इंजन",
                    oemCode = "OEM-CAR-TRB8",
                    photoRes = R.drawable.img_part_turbo,
                    badgeColor = Color(0xFF2563EB), // Blue
                    lifespan = "1,50,000 km",
                    torqueSpec = "N/A (Exhaust Driven)",
                    materialGrade = "Inconel Turbine Wheel & Billet Aluminum Impeller",
                    failureSymptomsEn = "Whining turbine noise, excessive oil consumption, sluggish pickup, blue smoke.",
                    failureSymptomsHi = "सीटी की आवाज, अत्यधिक तेल की खपत, धीमी पिकअप, नीला धुआं।",
                    associatedDtc = "P0299 (Underboost) / P0234 (Overboost)",
                    detailsEn = "Precision forced induction unit designed to eliminate turbo lag and deliver instantaneous throttle response across all RPM bands.",
                    detailsHi = "सभी आरपीएम बैंड में टर्बो लैग को खत्म करने और त्वरित प्रतिक्रिया देने के लिए डिज़ाइन किया गया सटीक फोर्सड इंडक्शन यूनिट।",
                    specs = listOf("Max RPM: 240,000 RPM", "Bearing: Dual Ceramic Ball", "Boost: 1.8 bar", "Actuator: Electronic Stepper"),
                    hotspots = listOf(
                        Hotspot3d("t1", "Compressor Impeller", "कंप्रेसर इम्पेलर", "Milled from forged aluminum billet for rapid spooling.", "तेज स्पूलिंग के लिए फोर्ज्ड एल्युमिनियम बिलेट से milled।", -0.3f, -0.2f),
                        Hotspot3d("t2", "VNT Vanes", "वीएनटी वेन्स", "Adjustable angle vanes optimizing exhaust flow across all engine RPM.", "सभी इंजन आरपीएम पर निकास प्रवाह को अनुकूलित करने वाले समायोज्य कोण वेन्स।", 0.2f, 0.2f)
                    )
                ),
                Component3dItem(
                    id = "car_battery",
                    nameEn = "High-Voltage Li-Ion EV Battery Pack Module",
                    nameHi = "हाई-वोल्टेज ली-आयन ईवी बैटरी पैक मॉड्यूल",
                    categoryEn = "Electric Powertrain / BMS",
                    categoryHi = "इलेक्ट्रिक पावरट्रेन / बीएमएस",
                    oemCode = "OEM-CAR-EV66",
                    photoRes = R.drawable.img_part_ev_battery,
                    badgeColor = Color(0xFF059669), // Emerald
                    lifespan = "3,00,000 km / 8 Years",
                    torqueSpec = "28 Nm (Busbar Fasteners)",
                    materialGrade = "NMC 811 Lithium Cells in IP68 Aluminum Enclosure",
                    failureSymptomsEn = "Reduced driving range, cell imbalance warning, thermal runaway alert.",
                    failureSymptomsHi = "कम ड्राइविंग रेंज, सेल असंतुलन चेतावनी, थर्मल रनवे अलर्ट।",
                    associatedDtc = "P0AA6 (Isolation Fault) / P1E00",
                    detailsEn = "Advanced modular EV battery pack featuring intelligent cell balancing, liquid thermal management, and fail-safe disconnect contactors.",
                    detailsHi = "बुद्धिमान सेल संतुलन, तरल थर्मल प्रबंधन और फेल-सेफ डिस्कनेक्ट कॉन्टैक्टर्स के साथ उन्नत मॉड्यूलर ईवी बैटरी पैक।",
                    specs = listOf("Voltage: 400V DC", "Capacity: 75 kWh", "Cooling: Glycol Loop", "Cell Format: Prismatic"),
                    hotspots = listOf(
                        Hotspot3d("b1", "Cell Management Unit", "सेल मैनेजमेंट यूनिट", "Monitors individual cell voltage, temperature, and state of charge.", "व्यक्तिगत सेल वोल्टेज, तापमान और चार्ज की स्थिति की निगरानी करता है।", 0.0f, -0.3f),
                        Hotspot3d("b2", "Liquid Thermal Cooling Plate", "लिक्विड थर्मल कूलिंग प्लेट", "Maintains optimal operating temperature between 25°C - 35°C.", "25°C - 35°C के बीच इष्टतम ऑपरेटिंग तापमान बनाए रखता है।", 0.0f, 0.3f)
                    )
                )
            )
            else -> listOf(
                Component3dItem(
                    id = "bike_clutch",
                    nameEn = "Wet Multi-Plate Clutch & Slipper Assembly",
                    nameHi = "वेट मल्टी-प्लेट क्लच और स्लिपर असेंबली",
                    categoryEn = "Transmission / Powertrain",
                    categoryHi = "ट्रांसमिशन / पावरट्रेन",
                    oemCode = "OEM-BIKE-CL99",
                    photoRes = R.drawable.img_guide_clutch_plate,
                    badgeColor = Color(0xFF7C3AED), // Purple
                    lifespan = "35,000 km",
                    torqueSpec = "12 Nm (Spring Bolts)",
                    materialGrade = "Kevlar Reinforced Friction Plates & Alloy Steel Hub",
                    failureSymptomsEn = "Clutch slip during acceleration, heavy clutch lever pull, spongy engagement.",
                    failureSymptomsHi = "त्वरण के दौरान क्लच स्लिप होना, क्लच लीवर भारी होना, स्पंजी जुड़ाव।",
                    associatedDtc = "BIKE-TRN-04",
                    detailsEn = "Performance wet multi-plate clutch engineered with slipper cam mechanism to prevent rear-wheel lockup during rapid downshifts.",
                    detailsHi = "तेज़ डाउनशिफ्ट के दौरान पिछले पहिये के लॉक होने को रोकने के लिए स्लिपर कैम तंत्र के साथ इंजीनियर किया गया क्लच।",
                    specs = listOf("Plates: 5 Friction / 4 Steel", "Type: Wet Multi-plate", "Springs: Heavy Duty Coil"),
                    hotspots = listOf(
                        Hotspot3d("c1", "Friction Plate Disc", "फ्रिक्शन प्लेट डिस्क", "High-friction paper-based composite material for smooth engagement.", "सुचारू जुड़ाव के लिए उच्च-घर्षण पेपर-आधारित कंपोजिट सामग्री।", -0.2f, -0.2f),
                        Hotspot3d("c2", "Slipper Cam Ramp", "स्लिपर कैम रैंप", "Reduces rear wheel hop during aggressive downshifting.", "आक्रामक डाउनशिफ्टिंग के दौरान रियर व्हील हॉप को कम करता है।", 0.2f, 0.2f)
                    )
                ),
                Component3dItem(
                    id = "bike_suspension",
                    nameEn = "Inverted Upside-Down Front Fork Assembly",
                    nameHi = "इन्वर्टेड अपसाइड-डाउन फ्रंट फोर्क असेंबली",
                    categoryEn = "Suspension / Chassis",
                    categoryHi = "सस्पेंशन / चेसिस",
                    oemCode = "OEM-BIKE-FRK8",
                    photoRes = R.drawable.img_guide_suspension,
                    badgeColor = Color(0xFF0284C7), // Light Blue
                    lifespan = "50,000 km",
                    torqueSpec = "22 Nm (Triple Clamp Pinch Bolts)",
                    materialGrade = "DLC Coated Inner Tubes & Aircraft Grade Aluminum",
                    failureSymptomsEn = "Oil leakage past wiper seals, bottoming out over bumps, unstable front steering.",
                    failureSymptomsHi = "वाइपर सील से तेल रिसाव, झटकों पर नीचे बैठना, अस्थिर स्टीयरिंग।",
                    associatedDtc = "BIKE-SUS-12",
                    detailsEn = "Upside-down hydraulic front fork offering reduced unsprung weight, high torsional rigidity, and precise cornering feedback.",
                    detailsHi = "कम असंगठित वजन, उच्च मरोड़ कठोरता और सटीक कॉर्नरिंग प्रतिक्रिया प्रदान करने वाला हाइड्रोलिक फ्रंट फोर्क।",
                    specs = listOf("Stanchion: 43mm", "Damping: Cartridge Adjustable", "Travel: 130mm", "Oil: SAE 10W"),
                    hotspots = listOf(
                        Hotspot3d("s1", "DLC Coated Stanchion", "डीएलसी कोटेड स्टैंचियन", "Diamond-like carbon coating reducing stiction and stiction wear.", "स्टिक्शन और घिसाव को कम करने वाला डायमंड जैसी कार्बन कोटिंग।", 0.0f, -0.3f),
                        Hotspot3d("s2", "Adjustable Compression Valve", "समायोज्य कंप्रेशन वाल्व", "Fine-tunes hydraulic oil flow under high-speed impacts.", "हाई-स्पीड प्रभावों के तहत हाइड्रोलिक तेल के प्रवाह को ठीक करता है।", 0.0f, 0.4f)
                    )
                )
            )
        }
    }

    var selectedPartIndex by remember(selectedCategory) { mutableStateOf(0) }
    val currentPart = items.getOrElse(selectedPartIndex) { items[0] }

    var viewerMode by remember { mutableStateOf(ViewerMode.SOLID) }
    var rotationYaw by remember { mutableStateOf(0f) }
    var rotationPitch by remember { mutableStateOf(15f) }
    var zoomScale by remember { mutableStateOf(1.0f) }
    var explodedOffset by remember { mutableStateOf(0f) }
    var isAutoSpinning by remember { mutableStateOf(false) }
    var activeHotspot by remember { mutableStateOf<Hotspot3d?>(null) }

    val infiniteTransition = rememberInfiniteTransition(label = "spin_3d_full")
    val autoSpinAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "auto_spin_full"
    )

    val effectiveYaw = if (isAutoSpinning) autoSpinAngle else rotationYaw

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = true)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Top Header Row with colorful badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = currentPart.badgeColor.copy(alpha = 0.2f),
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.PrecisionManufacturing,
                                    contentDescription = null,
                                    tint = currentPart.badgeColor
                                )
                            }
                        }
                        Column {
                            Text(
                                text = if (isHindi) "पूर्ण स्क्रीन 3D और तकनीकी पार्ट्स स्टूडियो" else "Full-Screen 3D & Technical Parts Studio",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isHindi) "${currentPart.categoryHi} • ओईएम कोड: ${currentPart.oemCode}" else "${currentPart.categoryEn} • OEM: ${currentPart.oemCode}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = currentPart.badgeColor,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(48.dp)
                            .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close")
                    }
                }

                // Vehicle Category Tabs
                ScrollableTabRow(
                    selectedTabIndex = when (selectedCategory) {
                        "JCB" -> 0
                        "CAR" -> 1
                        else -> 2
                    },
                    edgePadding = 0.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Tab(
                        selected = selectedCategory == "JCB",
                        onClick = { selectedCategory = "JCB"; selectedPartIndex = 0; activeHotspot = null },
                        text = { Text(if (isHindi) "जेसीबी भारी मशीनरी (JCB)" else "JCB Heavy Machinery") }
                    )
                    Tab(
                        selected = selectedCategory == "CAR",
                        onClick = { selectedCategory = "CAR"; selectedPartIndex = 0; activeHotspot = null },
                        text = { Text(if (isHindi) "कार पार्ट्स (Car Components)" else "Car Components") }
                    )
                    Tab(
                        selected = selectedCategory == "BIKE",
                        onClick = { selectedCategory = "BIKE"; selectedPartIndex = 0; activeHotspot = null },
                        text = { Text(if (isHindi) "बाइक पार्ट्स (Bike Two-Wheeler)" else "Bike Two-Wheeler") }
                    )
                }

                // Part Selector Chips
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(items.indices.toList()) { idx ->
                        val item = items[idx]
                        FilterChip(
                            selected = selectedPartIndex == idx,
                            onClick = { selectedPartIndex = idx; activeHotspot = null },
                            label = { Text(if (isHindi) item.nameHi else item.nameEn) },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(item.badgeColor, CircleShape)
                                )
                            },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                    }
                }

                // Main Full-Screen 3D Canvas Viewport (Takes more vertical space)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1.1f)
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            when (viewerMode) {
                                ViewerMode.WIREFRAME -> Color(0xFF070B14)
                                ViewerMode.XRAY -> Color(0xFF0F172A)
                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                            }
                        )
                        .border(2.dp, currentPart.badgeColor.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
                        .pointerInput(Unit) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                if (!isAutoSpinning) {
                                    rotationYaw = (rotationYaw + dragAmount.x * 0.5f) % 360f
                                    rotationPitch = (rotationPitch - dragAmount.y * 0.5f).coerceIn(-75f, 75f)
                                }
                            }
                        }
                ) {
                    val painter = painterResource(id = currentPart.photoRes)

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val width = size.width
                        val height = size.height
                        val centerX = width / 2f
                        val centerY = height / 2f

                        // Grid background for CAD / Wireframe mode
                        if (viewerMode == ViewerMode.WIREFRAME || viewerMode == ViewerMode.XRAY) {
                            val gridSpacing = 45.dp.toPx()
                            var x = 0f
                            while (x < width) {
                                drawLine(
                                    color = currentPart.badgeColor.copy(alpha = 0.15f),
                                    start = Offset(x, 0f),
                                    end = Offset(x, height),
                                    strokeWidth = 1f
                                )
                                x += gridSpacing
                            }
                            var y = 0f
                            while (y < height) {
                                drawLine(
                                    color = currentPart.badgeColor.copy(alpha = 0.15f),
                                    start = Offset(0f, y),
                                    end = Offset(width, y),
                                    strokeWidth = 1f
                                )
                                y += gridSpacing
                            }
                        }

                        rotate(rotationPitch, pivot = Offset(centerX, centerY)) {
                            rotate(effectiveYaw, pivot = Offset(centerX, centerY)) {
                                val baseSize = minOf(width, height) * 0.62f * zoomScale
                                val expandedDelta = explodedOffset * 50f

                                if (viewerMode == ViewerMode.EXPLODED) {
                                    drawCircle(
                                        color = currentPart.badgeColor.copy(alpha = 0.4f),
                                        radius = baseSize * 0.65f + expandedDelta,
                                        center = Offset(centerX, centerY - expandedDelta),
                                        style = Stroke(width = 2.5f.dp.toPx())
                                    )
                                    drawCircle(
                                        color = Color.Cyan.copy(alpha = 0.4f),
                                        radius = baseSize * 0.45f,
                                        center = Offset(centerX, centerY + expandedDelta),
                                        style = Stroke(width = 2.dp.toPx())
                                    )
                                }

                                val imgWidth = baseSize
                                val imgHeight = baseSize
                                val left = centerX - imgWidth / 2f
                                val top = centerY - imgHeight / 2f

                                translate(left, top) {
                                    with(painter) {
                                        draw(size = Size(imgWidth, imgHeight))
                                    }
                                }

                                if (viewerMode == ViewerMode.WIREFRAME) {
                                    drawRect(
                                        color = currentPart.badgeColor,
                                        topLeft = Offset(centerX - baseSize / 2f, centerY - baseSize / 2f),
                                        size = Size(baseSize, baseSize),
                                        style = Stroke(width = 2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 12f)))
                                    )
                                }
                            }
                        }
                    }

                    // Hotspot Pins
                    currentPart.hotspots.forEach { hotspot ->
                        val radYaw = Math.toRadians(effectiveYaw.toDouble())
                        val cosY = cos(radYaw).toFloat()
                        val sinY = sin(radYaw).toFloat()
                        val px = 0.5f + (hotspot.relativeX * cosY - hotspot.relativeY * sinY) * 0.38f
                        val py = 0.5f + hotspot.relativeY * 0.38f

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            contentAlignment = Alignment.TopStart
                        ) {
                            Box(
                                modifier = Modifier
                                    .offset(x = (px * 340).dp, y = (py * 260).dp)
                            ) {
                                IconButton(
                                    onClick = { activeHotspot = hotspot },
                                    modifier = Modifier
                                        .size(40.dp)
                                        .background(
                                            if (activeHotspot == hotspot) currentPart.badgeColor else MaterialTheme.colorScheme.surface,
                                            CircleShape
                                        )
                                        .border(2.dp, currentPart.badgeColor, CircleShape)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.MyLocation,
                                        contentDescription = hotspot.titleEn,
                                        tint = if (activeHotspot == hotspot) Color.White else currentPart.badgeColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Floating Controls (Auto-spin & Reset)
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilledTonalIconButton(
                            onClick = { isAutoSpinning = !isAutoSpinning },
                            modifier = Modifier.size(42.dp)
                        ) {
                            Icon(
                                imageVector = if (isAutoSpinning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = "Auto Spin",
                                tint = currentPart.badgeColor
                            )
                        }
                        FilledTonalIconButton(
                            onClick = {
                                rotationYaw = 0f
                                rotationPitch = 15f
                                zoomScale = 1.0f
                                explodedOffset = 0f
                                isAutoSpinning = false
                                activeHotspot = null
                            },
                            modifier = Modifier.size(42.dp)
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Reset", tint = currentPart.badgeColor)
                        }
                    }

                    // Mode Selector Bar (Bottom inside viewport)
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(12.dp),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                        tonalElevation = 6.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ViewerMode.values().forEach { mode ->
                                FilterChip(
                                    selected = viewerMode == mode,
                                    onClick = { viewerMode = mode },
                                    label = {
                                        Text(
                                            text = when (mode) {
                                                ViewerMode.SOLID -> if (isHindi) "सॉलिड" else "Solid"
                                                ViewerMode.WIREFRAME -> if (isHindi) "वायरफ्रेम" else "Wireframe"
                                                ViewerMode.XRAY -> if (isHindi) "एक्स-रे" else "X-Ray"
                                                ViewerMode.EXPLODED -> if (isHindi) "विस्फोटित" else "Exploded"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                )
                            }
                        }
                    }
                }

                // Exploded View Slider
                AnimatedVisibility(visible = viewerMode == ViewerMode.EXPLODED) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isHindi) "विस्फोटित परत दूरी (Exploded Layer Depth):" else "Exploded Layer Depth:",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold
                        )
                        Slider(
                            value = explodedOffset,
                            onValueChange = { explodedOffset = it },
                            valueRange = 0f..2f,
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 12.dp)
                        )
                        Text(
                            text = "${(explodedOffset * 50).toInt()}%",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = currentPart.badgeColor
                        )
                    }
                }

                // Comprehensive Technical Details Scrollable Card (Colorful Badges & Full Specs)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.9f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (activeHotspot != null) {
                                        if (isHindi) activeHotspot!!.titleHi else activeHotspot!!.titleEn
                                    } else {
                                        if (isHindi) currentPart.nameHi else currentPart.nameEn
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = currentPart.badgeColor
                                )
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = currentPart.badgeColor.copy(alpha = 0.2f)
                                ) {
                                    Text(
                                        text = currentPart.oemCode,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        color = currentPart.badgeColor
                                    )
                                }
                            }
                        }

                        item {
                            Text(
                                text = if (activeHotspot != null) {
                                    if (isHindi) activeHotspot!!.descHi else activeHotspot!!.descEn
                                } else {
                                    if (isHindi) currentPart.detailsHi else currentPart.detailsEn
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        if (activeHotspot == null) {
                            item {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            }

                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = if (isHindi) "🛠️ तकनीकी एवं सामग्री विवरण (Technical & Material Details):" else "🛠️ Technical & Material Engineering Specs:",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = currentPart.badgeColor
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = MaterialTheme.colorScheme.surface,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Column(modifier = Modifier.padding(8.dp)) {
                                                Text(text = if (isHindi) "टॉर्क रेटिंग (Torque)" else "Torque Rating", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                Text(text = currentPart.torqueSpec, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = MaterialTheme.colorScheme.surface,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Column(modifier = Modifier.padding(8.dp)) {
                                                Text(text = if (isHindi) "डिजाइन आयु (Lifespan)" else "Lifespan", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                Text(text = currentPart.lifespan, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(8.dp)) {
                                            Text(text = if (isHindi) "सामग्री ग्रेड (Material Grade)" else "Material Grade & Metallurgy", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text(text = currentPart.materialGrade, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = currentPart.badgeColor)
                                        }
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(8.dp)) {
                                            Text(text = if (isHindi) "खराबी के लक्षण और डीटीसी कोड (Failure Symptoms & DTC)" else "Failure Symptoms & Associated DTC", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text(text = "• ${if (isHindi) currentPart.failureSymptomsHi else currentPart.failureSymptomsEn}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                                            Text(text = "• DTC Code: ${currentPart.associatedDtc}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }

                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = if (isHindi) "सटीक विशिष्टताएँ (Precision Specs):" else "Precision Specifications:",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    currentPart.specs.forEach { spec ->
                                        Text(
                                            text = "• $spec",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Close Full-Screen Studio Button
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = currentPart.badgeColor)
                ) {
                    Text(
                        text = if (isHindi) "स्टूडियो बंद करें और वापस लौटें" else "Close 3D Parts Studio",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
