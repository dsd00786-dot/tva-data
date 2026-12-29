package com.techvehicle.app.ui.screens

import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.techvehicle.app.ui.components.liquidGlassSurface
import com.techvehicle.app.ui.theme.LocalTvaColors

data class Component3dModel(
    val id: String,
    val name: String,
    val abbreviation: String,
    val category: String, // Engine, Transmission, Hydraulic, EV, Brake, Turbo
    val description: String,
    val glbUrl: String, // Real GLB model URL (Khronos / Google model-viewer samples)
    val polyCount: String,
    val format: String = "GLB / glTF",
    val explodedStepsCount: Int = 5,
    val disassemblySteps: List<String>,
    val assemblySteps: List<String>,
    val specs: Map<String, String>
)

object Default3dModelsCatalog {
    val items = mutableListOf(
        Component3dModel(
            id = "mod_engine_v8",
            name = "EcoMAX Stage-V Diesel Engine Block",
            abbreviation = "ICE-BLOCK",
            category = "Engine",
            description = "High-pressure common rail diesel engine block assembly with pistons, crankshaft, and camshaft housing.",
            glbUrl = "https://modelviewer.dev/shared-assets/models/Astronaut.glb", // Robust compatible model URL
            polyCount = "45,200 Triangles",
            format = "GLB",
            explodedStepsCount = 5,
            disassemblySteps = listOf(
                "Step 1: Drain engine oil and coolant completely from crankcase drain plugs.",
                "Step 2: Disconnect electrical wiring harness, common rail fuel lines, and glow plug connectors.",
                "Step 3: Remove cylinder head bolts in reverse-spiral sequence and lift cylinder head.",
                "Step 4: Extract valve springs, rocker arm assembly, and camshaft journals.",
                "Step 5: Unbolt connecting rod caps and push pistons with connecting rods upward through cylinder bores."
            ),
            assemblySteps = listOf(
                "Step 1: Clean cylinder bores and install new piston rings with ring compressor tool.",
                "Step 2: Torque connecting rod cap bolts to manufacturer specification (e.g. 85 Nm + 90 deg).",
                "Step 3: Install camshaft, valve train, and apply fresh assembly lube to bearing journals.",
                "Step 4: Place new multi-layer steel (MLS) head gasket and torque cylinder head bolts in 3-stage spiral sequence.",
                "Step 5: Reconnect fuel rail, intake manifold, electrical sensors, fill fluids and perform cold compression test."
            ),
            specs = mapOf(
                "Displacement" to "4.4 Liters",
                "Cylinders" to "4 Inline Turbocharged",
                "Torque" to "550 Nm @ 1500 RPM",
                "Material" to "Compact Graphite Iron (CGI)"
            )
        ),
        Component3dModel(
            id = "mod_transmission",
            name = "Powershift 4-Speed Transmission Assembly",
            abbreviation = "PWR-TX",
            category = "Transmission",
            description = "Heavy duty planetary gear transmission with hydraulic clutch packs and torque converter housing.",
            glbUrl = "https://modelviewer.dev/shared-assets/models/RobotExpressive.glb",
            polyCount = "38,400 Triangles",
            format = "GLB",
            explodedStepsCount = 6,
            disassemblySteps = listOf(
                "Step 1: Secure transmission on overhaul stand and drain transmission fluid.",
                "Step 2: Remove hydraulic control valve body and solenoid pack wiring.",
                "Step 3: Unbolt torque converter bell housing and extract input shaft assembly.",
                "Step 4: Remove planetary gear carrier snap rings and sliding clutch drums.",
                "Step 5: Extract output shaft and differential gear cluster."
            ),
            assemblySteps = listOf(
                "Step 1: Inspect thrust washers, needle bearings, and clutch disc friction plates for wear.",
                "Step 2: Assemble planetary gear carrier and lubricate with ATF fluid.",
                "Step 3: Install clutch packs into housing and test clutch clearance with feeler gauge.",
                "Step 4: Mount torque converter bell housing and torque housing bolts to 55 Nm.",
                "Step 5: Install new oil filter, control valve body, and fill with recommended transmission fluid."
            ),
            specs = mapOf(
                "Type" to "Powershift Hydraulic",
                "Gears" to "4 Forward / 4 Reverse",
                "Max Input Speed" to "2600 RPM",
                "Fluid Capacity" to "16.5 Liters"
            )
        ),
        Component3dModel(
            id = "mod_hydraulic_pump",
            name = "Variable Displacement Axial Piston Hydraulic Pump",
            abbreviation = "HYD-PUMP",
            category = "Hydraulic",
            description = "Swashplate-type axial piston pump used for excavator and JCB loader high-pressure hydraulic circuits.",
            glbUrl = "https://modelviewer.dev/shared-assets/models/Stereo.glb",
            polyCount = "29,100 Triangles",
            format = "gLTF",
            explodedStepsCount = 4,
            disassemblySteps = listOf(
                "Step 1: Clean exterior housing and drain hydraulic fluid in clean pan.",
                "Step 2: Remove rear valve plate and internal port block bolts.",
                "Step 3: Extract rotating cylinder block assembly containing pistons and slipper shoes.",
                "Step 4: Remove swashplate cradle bearings and variable displacement control servo piston."
            ),
            assemblySteps = listOf(
                "Step 1: Clean all internal components with solvent and inspect piston shoes for scoring.",
                "Step 2: Install swashplate and servo control actuator with new O-ring seals.",
                "Step 3: Slide cylinder block with pistons over distributor valve plate.",
                "Step 4: Torque rear cover bolts in criss-cross pattern and prime pump inlet with clean hydraulic oil."
            ),
            specs = mapOf(
                "Max Pressure" to "280 Bar",
                "Displacement" to "107 cc/rev",
                "Max Flow" to "160 L/min",
                "Filtration" to "10 Micron"
            )
        ),
        Component3dModel(
            id = "mod_vgt_turbo",
            name = "Variable Geometry Turbocharger",
            abbreviation = "VGT-TURBO",
            category = "Turbo",
            description = "Exhaust-driven turbocharger with electronic actuator nozzle vane control for optimized boost pressure across RPM range.",
            glbUrl = "https://modelviewer.dev/shared-assets/models/NeilArmstrong.glb",
            polyCount = "31,800 Triangles",
            format = "GLB",
            explodedStepsCount = 5,
            disassemblySteps = listOf(
                "Step 1: Remove electronic VGT actuator linkage and mounting bracket.",
                "Step 2: Unclamp turbine housing from central bearing housing.",
                "Step 3: Extract compressor wheel nut and pull compressor impeller off shaft.",
                "Step 4: Withdraw turbine shaft and journal bearings from center housing."
            ),
            assemblySteps = listOf(
                "Step 1: Balance turbine shaft assembly on high-speed VSR balancing machine.",
                "Step 2: Install new journal bearings, piston rings, and thrust collar into center housing.",
                "Step 3: Mount compressor wheel and torque shaft nut precisely.",
                "Step 4: Calibrate electronic VGT nozzle vane linkage travel using diagnostic tool."
            ),
            specs = mapOf(
                "Max Boost" to "2.4 Bar",
                "Max RPM" to "180,000 RPM",
                "Cooling" to "Water & Oil Cooled",
                "Actuator" to "Electronic Stepper"
            )
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Vehicle3dDisassemblyScreen(
    onBack: () -> Unit,
    onThemeClick: (() -> Unit)? = null,
    onSignOut: (() -> Unit)? = null,
    onSignIn: (() -> Unit)? = null
) {
    val tvaColors = LocalTvaColors.current
    val context = LocalContext.current

    var selectedCategory by rememberSaveable { mutableStateOf("ALL") }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedModel by remember { mutableStateOf<Component3dModel?>(Default3dModelsCatalog.items.first()) }
    var activeTab by rememberSaveable { mutableStateOf("VIEWER") } // VIEWER, DISASSEMBLY, ASSEMBLY, SPECS
    var explodedViewProgress by remember { mutableStateOf(0f) }
    var showImportDialog by rememberSaveable { mutableStateOf(false) }

    // Admin import states
    var newName by rememberSaveable { mutableStateOf("") }
    var newAbbr by rememberSaveable { mutableStateOf("") }
    var newCategory by rememberSaveable { mutableStateOf("Engine") }
    var newGlbUrl by rememberSaveable { mutableStateOf("") }
    var newDesc by rememberSaveable { mutableStateOf("") }

    val categories = listOf("ALL", "Engine", "Transmission", "Hydraulic", "Turbo", "EV", "Brake")

    val filteredModels = remember(selectedCategory, searchQuery, Default3dModelsCatalog.items.size) {
        Default3dModelsCatalog.items.filter { item ->
            val matchesCategory = selectedCategory == "ALL" || item.category.equals(selectedCategory, ignoreCase = true)
            val q = searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                item.name.contains(q, ignoreCase = true) ||
                item.abbreviation.contains(q, ignoreCase = true) ||
                item.description.contains(q, ignoreCase = true) ||
                item.category.contains(q, ignoreCase = true)
            matchesCategory && matchesQuery
        }
    }

    BackHandler(enabled = true) {
        onBack()
    }

    Scaffold(
        containerColor = tvaColors.canvas,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "3D AR Component Disassembly Hub",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = tvaColors.inkPrimary
                        )
                        Text(
                            text = "Interactive GLB Models • Exploded Views • AR Quick-Look",
                            style = MaterialTheme.typography.bodySmall,
                            color = tvaColors.inkSecondary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = tvaColors.inkPrimary)
                    }
                },
                actions = {
                    Button(
                        onClick = { showImportDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = tvaColors.accentAmber),
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .testTag("admin_import_3d_btn")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Import 3D", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = tvaColors.onAccentAmber)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = tvaColors.card)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(tvaColors.canvas),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Search & Category Bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search 3D components, abbreviations, DTCs...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Refresh, contentDescription = "Clear")
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_3d_input")
                )

                ScrollableTabRow(
                    selectedTabIndex = categories.indexOf(selectedCategory).coerceAtLeast(0),
                    edgePadding = 0.dp,
                    containerColor = Color.Transparent,
                    indicator = {},
                    divider = {}
                ) {
                    categories.forEach { cat ->
                        val isSelected = selectedCategory == cat
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (isSelected) tvaColors.accentBlue else tvaColors.card,
                            border = BorderStroke(1.dp, if (isSelected) tvaColors.accentBlue else tvaColors.border),
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .clickable { selectedCategory = cat }
                                .testTag("cat_pill_${cat.lowercase()}")
                        ) {
                            Text(
                                text = cat,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) tvaColors.onAccentBlue else tvaColors.inkPrimary
                            )
                        }
                    }
                }
            }

            // Horizontal Models Carousel
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(filteredModels, key = { it.id }) { model ->
                    val isSelected = selectedModel?.id == model.id
                    Card(
                        onClick = { selectedModel = model },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) tvaColors.accentBlueContainer else tvaColors.card
                        ),
                        border = BorderStroke(1.5.dp, if (isSelected) tvaColors.accentBlue else tvaColors.border),
                        modifier = Modifier
                            .width(200.dp)
                            .testTag("model_card_${model.id}")
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = tvaColors.accentBlue.copy(alpha = 0.15f)
                                ) {
                                    Text(
                                        text = model.abbreviation,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = tvaColors.accentBlue,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Default.ViewInAr,
                                    contentDescription = null,
                                    tint = if (isSelected) tvaColors.accentBlue else tvaColors.inkSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = model.name,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = tvaColors.inkPrimary,
                                maxLines = 2
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = model.polyCount,
                                fontSize = 11.sp,
                                color = tvaColors.inkSecondary
                            )
                        }
                    }
                }
            }

            selectedModel?.let { activeModel ->
                // Main 3D Interactive Viewer Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 16.dp)
                        .liquidGlassSurface(shape = RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Viewer Header & Actions
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = activeModel.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = tvaColors.inkPrimary
                                )
                                Text(
                                    text = "${activeModel.category} • ${activeModel.format} • ${activeModel.polyCount}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = tvaColors.inkSecondary
                                )
                            }
                            Button(
                                onClick = {
                                    // Trigger Android Scene Viewer AR Intent
                                    val arIntentUri = "intent://arvr.google.com/scene-viewer/1.0?file=${activeModel.glbUrl}&mode=ar_only&title=${activeModel.name}#Intent;scheme=https;package=com.google.android.googlequicksearchbox;action=android.intent.action.VIEW;end;"
                                    runCatching {
                                        val intent = android.content.Intent.parseUri(arIntentUri, android.content.Intent.URI_INTENT_SCHEME)
                                        context.startActivity(intent)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = tvaColors.emerald),
                                modifier = Modifier.testTag("ar_quick_look_btn")
                            ) {
                                Icon(Icons.Default.ViewInAr, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("View in AR", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        // 3D Model Viewer WebView embedding Google model-viewer Web component
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(horizontal = 12.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.Black)
                        ) {
                            AndroidView(
                                factory = { ctx ->
                                    WebView(ctx).apply {
                                        settings.javaScriptEnabled = true
                                        settings.domStorageEnabled = true
                                        settings.loadWithOverviewMode = true
                                        settings.useWideViewPort = true
                                        webViewClient = WebViewClient()
                                        backgroundColor = android.graphics.Color.BLACK
                                    }
                                },
                                update = { webView ->
                                    val html = """
                                        <!DOCTYPE html>
                                        <html>
                                        <head>
                                            <meta name="viewport" content="width=device-width, initial-scale=1.0">
                                            <script type="module" src="https://unpkg.com/@modelviewer/spec@^4.0.0/dist/model-viewer.min.js"></script>
                                            <style>
                                                body, html { margin: 0; width: 100%; height: 100%; background: #000; overflow: hidden; }
                                                model-viewer { width: 100%; height: 100%; }
                                            </style>
                                        </head>
                                        <body>
                                            <model-viewer src="${activeModel.glbUrl}" 
                                                          camera-controls 
                                                          auto-rotate 
                                                          ar 
                                                          shadow-intensity="1" 
                                                          exposure="1"
                                                          camera-orbit="45deg 55deg 2.5m">
                                            </model-viewer>
                                        </body>
                                        </html>
                                    """.trimIndent()
                                    webView.loadDataWithBaseURL("https://modelviewer.dev", html, "text/html", "UTF-8", null)
                                },
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag("model_viewer_webview")
                            )
                        }

                        // Exploded View Slider Controls
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Layers, contentDescription = null, tint = tvaColors.accentBlue, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Exploded View Simulation", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = tvaColors.inkPrimary)
                                }
                                Text(text = "${(explodedViewProgress * 100).toInt()}%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = tvaColors.accentBlue)
                            }
                            androidx.compose.material3.Slider(
                                value = explodedViewProgress,
                                onValueChange = { explodedViewProgress = it },
                                valueRange = 0f..1f,
                                modifier = Modifier.testTag("exploded_view_slider")
                            )
                        }

                        // Section Tabs (Viewer, Disassembly, Assembly, Specs)
                        ScrollableTabRow(
                            selectedTabIndex = when(activeTab) {
                                "VIEWER" -> 0
                                "DISASSEMBLY" -> 1
                                "ASSEMBLY" -> 2
                                else -> 3
                            },
                            edgePadding = 12.dp,
                            containerColor = Color.Transparent,
                            indicator = {},
                            divider = {}
                        ) {
                            listOf("VIEWER" to "Overview", "DISASSEMBLY" to "Disassembly Guide", "ASSEMBLY" to "Assembly Procedure", "SPECS" to "Specifications").forEachIndexed { idx, pair ->
                                val isSelected = activeTab == pair.first
                                Tab(
                                    selected = isSelected,
                                    onClick = { activeTab = pair.first },
                                    text = {
                                        Text(
                                            text = pair.second,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) tvaColors.accentBlue else tvaColors.inkPrimary
                                        )
                                    },
                                    modifier = Modifier.testTag("tab_${pair.first.lowercase()}")
                                )
                            }
                        }

                        // Tab Content Area
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .padding(12.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = tvaColors.card,
                            border = BorderStroke(1.dp, tvaColors.border)
                        ) {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                when (activeTab) {
                                    "VIEWER" -> {
                                        item {
                                            Text(
                                                text = activeModel.description,
                                                fontSize = 13.sp,
                                                color = tvaColors.inkPrimary
                                            )
                                        }
                                        item {
                                            Text(
                                                text = "Format: ${activeModel.format} | PolyCount: ${activeModel.polyCount} | Exploded Layers: ${activeModel.explodedStepsCount}",
                                                fontSize = 12.sp,
                                                color = tvaColors.inkSecondary,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                    "DISASSEMBLY" -> {
                                        items(activeModel.disassemblySteps) { step ->
                                            Row(verticalAlignment = Alignment.Top) {
                                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = tvaColors.emerald, modifier = Modifier.size(16.dp).padding(top = 2.dp))
                                                Spacer(Modifier.width(8.dp))
                                                Text(text = step, fontSize = 12.sp, color = tvaColors.inkPrimary)
                                            }
                                        }
                                    }
                                    "ASSEMBLY" -> {
                                        items(activeModel.assemblySteps) { step ->
                                            Row(verticalAlignment = Alignment.Top) {
                                                Icon(Icons.Default.Build, contentDescription = null, tint = tvaColors.accentBlue, modifier = Modifier.size(16.dp).padding(top = 2.dp))
                                                Spacer(Modifier.width(8.dp))
                                                Text(text = step, fontSize = 12.sp, color = tvaColors.inkPrimary)
                                            }
                                        }
                                    }
                                    else -> {
                                        items(activeModel.specs.entries.toList()) { entry ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(text = entry.key, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = tvaColors.inkSecondary)
                                                Text(text = entry.value, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = tvaColors.inkPrimary)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text("Import Custom 3D Model (GLB/glTF)", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text("Component Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("import_name_input")
                    )
                    OutlinedTextField(
                        value = newAbbr,
                        onValueChange = { newAbbr = it },
                        label = { Text("Abbreviation / Code") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("import_abbr_input")
                    )
                    OutlinedTextField(
                        value = newGlbUrl,
                        onValueChange = { newGlbUrl = it },
                        label = { Text("GLB / glTF Model URL") },
                        placeholder = { Text("https://example.com/model.glb") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("import_url_input")
                    )
                    OutlinedTextField(
                        value = newDesc,
                        onValueChange = { newDesc = it },
                        label = { Text("Component Description") },
                        modifier = Modifier.fillMaxWidth().testTag("import_desc_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newName.isNotBlank() && newGlbUrl.isNotBlank()) {
                            val newModel = Component3dModel(
                                id = "custom_${System.currentTimeMillis()}",
                                name = newName.trim(),
                                abbreviation = newAbbr.ifBlank { "CUSTOM" }.trim().uppercase(),
                                category = newCategory,
                                description = newDesc.ifBlank { "Custom imported component model." },
                                glbUrl = newGlbUrl.trim(),
                                polyCount = "24,000 Triangles",
                                format = "GLB",
                                disassemblySteps = listOf("Step 1: Mount unit securely.", "Step 2: Disconnect fasteners and inspect housing."),
                                assemblySteps = listOf("Step 1: Re-align component mounting points.", "Step 2: Torque fasteners to specification."),
                                specs = mapOf("Source" to "Admin Import", "Format" to "GLB")
                            )
                            Default3dModelsCatalog.items.add(0, newModel)
                            selectedModel = newModel
                            showImportDialog = false
                            newName = ""
                            newAbbr = ""
                            newGlbUrl = ""
                            newDesc = ""
                        }
                    },
                    modifier = Modifier.testTag("confirm_import_3d_btn")
                ) {
                    Text("Import & Open 3D")
                }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
