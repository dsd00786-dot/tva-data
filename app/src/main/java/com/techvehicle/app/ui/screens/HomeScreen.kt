package com.techvehicle.app.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.FolderCopy
import androidx.compose.material.icons.rounded.Handyman
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.techvehicle.app.R
import com.techvehicle.app.data.catalog.MarketplaceAndLibraryData
import com.techvehicle.app.data.model.FieldEngineer
import com.techvehicle.app.data.model.NearbyProviderType
import com.techvehicle.app.data.model.NearbyServiceProvider
import com.techvehicle.app.location.DistanceCalculator
import com.techvehicle.app.location.LiveLocationState
import com.techvehicle.app.ui.components.LanguageSelectorDialog
import com.techvehicle.app.ui.components.Tva3dAccentTone
import com.techvehicle.app.ui.components.TvaServiceCategoryGrid
import com.techvehicle.app.ui.components.TvaServiceGridItem
import com.techvehicle.app.ui.components.TvaTopHeader
import com.techvehicle.app.ui.components.VoiceDiagnosticsAssistantDialog
import com.techvehicle.app.ui.components.WarningLightVectorIcon
import com.techvehicle.app.ui.components.WorkshopNotificationsDialog
import com.techvehicle.app.ui.components.FuelTrackerTopCard
import com.techvehicle.app.data.local.FuelEntryEntity
import com.techvehicle.app.data.local.VehicleEntity
import com.techvehicle.app.ui.components.dialPhoneNumber
import com.techvehicle.app.ui.components.liquidGlassSurface
import com.techvehicle.app.ui.components.openExternalUrl
import com.techvehicle.app.ui.components.openGoogleMapsDirections
import com.techvehicle.app.ui.theme.LocalIsDarkTheme
import com.techvehicle.app.ui.theme.LocalLanguageController
import com.techvehicle.app.ui.theme.LocalThemeController
import com.techvehicle.app.ui.theme.LocalTvaColors
import com.techvehicle.app.ui.theme.SupportedLanguage
import com.techvehicle.app.ui.theme.TvaAmber400
import com.techvehicle.app.ui.theme.TvaBlue500
import com.techvehicle.app.ui.theme.TvaBlue600
import com.techvehicle.app.ui.theme.TvaDarkSurface
import com.techvehicle.app.ui.theme.TvaEmerald500
import com.techvehicle.app.ui.theme.TvaGrayBorder
import com.techvehicle.app.ui.theme.TvaSlate800

private data class MachineCategoryTile(
    val id: String,
    val name: String,
    val tag: String,
    val color: Color,
    val models: String,
    val topDtc: String,
    val topFaultLabel: String,
    @DrawableRes val iconRes: Int,
    val accentTone: Tva3dAccentTone,
    val domain: String = "ALL"
)

private data class QuickServiceItem(
    val id: String,
    val label: String,
    val subtitle: String? = null,
    @DrawableRes val iconRes: Int,
    val accentTone: Tva3dAccentTone = Tva3dAccentTone.STEEL,
    val onClick: () -> Unit
)

@Composable
fun HomeScreen(
    selectedLocation: String,
    onOpenLocationPicker: () -> Unit,
    onOpenSosDialog: () -> Unit,
    onNavigateDiagnostics: (domain: String, mode: String, dtcCode: String) -> Unit,
    onNavigateParts: (category: String, query: String) -> Unit,
    onNavigateServices: (tab: String, issue: String) -> Unit,
    onNavigateGarage: (section: String) -> Unit,
    onNavigatePhotoScan: () -> Unit,
    onNavigateManuals: () -> Unit,
    onNavigateVideos: () -> Unit,
    onBack: (() -> Unit)? = null,
    onMenuClick: (() -> Unit)? = null,
    onThemeClick: (() -> Unit)? = null,
    onSignOut: (() -> Unit)? = null,
    onSignIn: (() -> Unit)? = null,
    liveLocationState: LiveLocationState = LiveLocationState(),
    nearbyEngineers: List<FieldEngineer> = MarketplaceAndLibraryData.fieldEngineers,
    nearbyProviders: List<NearbyServiceProvider> = MarketplaceAndLibraryData.nearbyProviders,
    onRequestLiveLocation: () -> Unit = {},
    onNavigateServicesWithFilter: (tab: String, providerFilter: String, issue: String) -> Unit = { tab, _, issue ->
        onNavigateServices(tab, issue)
    },
    onNavigateEngineerOnboarding: () -> Unit = {},
    onNavigateAnalytics: () -> Unit = {},
    onNavigateWarningLights: () -> Unit = {},
    onNavigateVehicleSensors: () -> Unit = {},
    onNavigateExpenseManager: () -> Unit = { onNavigateGarage("EXPENSES") },
    onNavigateVehicleKnowledge: (categoryId: String, folderId: String) -> Unit = { cat, _ ->
        onNavigateDiagnostics(cat, "DTC", "")
    },
    onNavigateManufacturers: (brandId: String) -> Unit = {},
    onNavigateGlobalKnowledgeSearch: (query: String) -> Unit = { q ->
        onNavigateDiagnostics("ALL", "DTC", q)
    },
    onNavigateKnowledgeAdmin: () -> Unit = {},
    onNavigateVehicleDashboard: () -> Unit = {},
    onOpenEvCarAnalyzer: (tab: String, query: String) -> Unit = { _, _ -> },
    onOpenCarService: () -> Unit = {},
    onOpenJcbService: (() -> Unit)? = null,
    onOpenBikeService: () -> Unit = {},
    onOpenPartsServiceGuide: (String) -> Unit = {},
    accountInitials: String? = null,
    isSignedIn: Boolean = false,
    onOpenUserAccount: (() -> Unit)? = null,
    fuelEntries: List<FuelEntryEntity> = emptyList(),
    vehicles: List<VehicleEntity> = emptyList(),
    userId: String = "",
    onSaveFuelEntry: (FuelEntryEntity, (Result<String>) -> Unit) -> Unit = { _, _ -> },
    onDeleteFuelEntry: (String) -> Unit = {},
    onNavigate3dDisassembly: () -> Unit = {},
    onNavigateOfflineSync: () -> Unit = {},
    onNavigateTechnicalLibrary: () -> Unit = {},
    onNavigateReportExport: () -> Unit = {},
    onNavigateRepairEstimate: () -> Unit = {},
    onNavigateServiceBooking: () -> Unit = {}
) {
    val tvaColors = LocalTvaColors.current
    val isDark = LocalIsDarkTheme.current
    val themeController = LocalThemeController.current
    val languageController = LocalLanguageController.current
    val isHindi = languageController.currentLanguage == SupportedLanguage.HINDI
    val primaryBlue = if (isDark) Color(0xFF60A5FA) else TvaBlue600
    val context = LocalContext.current
    val listState = rememberLazyListState()
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("JCB") }
    var showPrivacyPolicyDialog by rememberSaveable { mutableStateOf(false) }
    var showVoiceDialog by rememberSaveable { mutableStateOf(false) }
    var showProfileMenuSheet by rememberSaveable { mutableStateOf(false) }
    var showNotificationsDialog by rememberSaveable { mutableStateOf(false) }
    var showLanguageDialog by rememberSaveable { mutableStateOf(false) }

    val categories = remember(isHindi) {
        listOf(
            MachineCategoryTile(
                id = "JCB",
                name = if (isHindi) "JCB / बैकहो" else "JCB / Backhoe",
                tag = if (isHindi) "Stage V और हाइड्रोलिक" else "Stage V & Hyd",
                color = Color(0xFFEAB308),
                domain = "JCB",
                models = "JCB 3DX Super, 4DX Powershift, NXT 205, Mahindra EarthMaster",
                topDtc = "JCB-2001",
                topFaultLabel = if (isHindi) {
                    "JCB-2001 • 250-बार MRV और EcoMAX Stage V सिस्टम"
                } else {
                    "JCB-2001 • 250-Bar MRV & EcoMAX Stage V Systems"
                },
                iconRes = R.drawable.ic_3d_jcb_service,
                accentTone = Tva3dAccentTone.YELLOW
            ),
            MachineCategoryTile(
                id = "CAR",
                name = if (isHindi) "कार" else "Car",
                tag = if (isHindi) "OBD-II और EV" else "OBD-II & EV",
                color = Color(0xFF2563EB),
                domain = "CAR",
                models = "MG Windsor EV, Tata Nexon EV, Mahindra Scorpio-N, Maruti Swift, Hyundai Creta, Kia",
                topDtc = "P0193",
                topFaultLabel = if (isHindi) {
                    "P0193 / P0AA6 • CRDi फ्यूल रेल, EV BMS और ABS सिस्टम"
                } else {
                    "P0193 / P0AA6 • CRDi Fuel Rail, EV BMS & ABS Systems"
                },
                iconRes = R.drawable.ic_3d_car_service,
                accentTone = Tva3dAccentTone.BLUE
            ),
            MachineCategoryTile(
                id = "TRUCK",
                name = if (isHindi) "ट्रक" else "Truck",
                tag = if (isHindi) "J1939 और BS6" else "J1939 & BS6",
                color = Color(0xFF4F46E5),
                domain = "COMMERCIAL",
                models = "Tata Prima 5530, Ashok Leyland AVTR, BharatBenz 2823R, Eicher Pro",
                topDtc = "SPN-3251",
                topFaultLabel = if (isHindi) {
                    "SPN-3251 / SPN-4364 • DPF, SCR AdBlue और एयर ब्रेक"
                } else {
                    "SPN-3251 / SPN-4364 • DPF, SCR AdBlue & Air Brakes"
                },
                iconRes = R.drawable.ic_3d_cat_truck,
                accentTone = Tva3dAccentTone.STEEL
            ),
            MachineCategoryTile(
                id = "BIKE",
                name = if (isHindi) "बाइक" else "Bike",
                tag = if (isHindi) "FI और OBD2B" else "FI & OBD2B",
                color = Color(0xFFEF4444),
                domain = "CAR",
                models = "TVS Apache RR310, Bajaj Pulsar NS200, Hero Xpulse, Royal Enfield 450",
                topDtc = "P0122-FI",
                topFaultLabel = if (isHindi) {
                    "P0122-FI / C0035-ABS • थ्रॉटल FI, फ्यूल पंप और ABS"
                } else {
                    "P0122-FI / C0035-ABS • Throttle FI, Fuel Pump & ABS"
                },
                iconRes = R.drawable.ic_3d_bike_service,
                accentTone = Tva3dAccentTone.YELLOW
            )
        )
    }

    val activeCategoryTile = categories.firstOrNull { it.id == selectedCategory } ?: categories.first()

    val quickServices = listOf(
        // First 2 rows (2 large cards per row): flagship vehicle services & diagnostics
        QuickServiceItem(
            id = "jcb",
            label = stringResource(R.string.service_jcb),
            subtitle = stringResource(R.string.service_jcb_subtitle),
            iconRes = R.drawable.ic_3d_jcb_service,
            accentTone = Tva3dAccentTone.YELLOW
        ) {
            if (onOpenJcbService != null) {
                onOpenJcbService()
            } else {
                onNavigateDiagnostics("JCB", "DTC", "")
            }
        },
        QuickServiceItem(
            id = "car_service",
            label = stringResource(R.string.service_car),
            subtitle = stringResource(R.string.service_car_subtitle),
            iconRes = R.drawable.ic_3d_car_service,
            accentTone = Tva3dAccentTone.BLUE
        ) {
            onOpenCarService()
        },
        QuickServiceItem(
            id = "bike_service",
            label = stringResource(R.string.service_bike),
            iconRes = R.drawable.ic_3d_bike_service,
            accentTone = Tva3dAccentTone.YELLOW
        ) {
            onOpenBikeService()
        },
        QuickServiceItem(
            id = "wizard",
            label = stringResource(R.string.service_symptom_wizard),
            iconRes = R.drawable.ic_3d_symptom_wizard,
            accentTone = Tva3dAccentTone.BLUE
        ) {
            onNavigateDiagnostics("ALL", "WIZARD", "")
        },
        // Remaining row (3 compact cards per row)
        QuickServiceItem("manuals", stringResource(R.string.service_schematics), null, R.drawable.ic_3d_schematics, Tva3dAccentTone.BLUE) {
            onNavigateManuals()
        },
        QuickServiceItem("analytics", stringResource(R.string.service_analytics), null, R.drawable.ic_3d_diagnostics, Tva3dAccentTone.YELLOW) {
            onNavigateAnalytics()
        },
        QuickServiceItem("join_engineer", stringResource(R.string.service_join_engineer), null, R.drawable.ic_3d_field_techs, Tva3dAccentTone.GREEN) {
            onNavigateEngineerOnboarding()
        }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        val detectedShortLabel = liveLocationState.currentLocation?.shortLabel?.takeIf { it.isNotBlank() }
        TvaTopHeader(
            title = stringResource(R.string.home_directory_title),
            locationLabel = detectedShortLabel ?: selectedLocation,
            showLocationBar = false,
            isDetectingLocation = liveLocationState.isDetecting,
            hasLiveGpsFix = liveLocationState.currentLocation?.isLiveGps == true,
            onBack = onBack,
            onMenuClick = onMenuClick,
            onLocationClick = onRequestLiveLocation,
            onSosClick = onOpenSosDialog,
            onThemeClick = onThemeClick,
            onSignOutClick = onSignOut,
            onSignInClick = onSignIn,
            onAccountClick = { showProfileMenuSheet = true },
            accountInitials = accountInitials,
            isAccountSignedIn = isSignedIn,
            declutterHomeHeader = true,
            brandTitle = stringResource(R.string.header_brand_name)
        )

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .testTag("home_lazy_column"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 44.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 1. Clean Native Rounded Search Bar with Integrated Voice Search (Mic) Icon
            item(key = "search_bar") {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = if (isDark) 0.dp else 3.dp,
                            shape = RoundedCornerShape(18.dp),
                            ambientColor = Color(0x120F172A),
                            spotColor = Color(0x160F172A)
                        )
                        .testTag("home_search_input"),
                    placeholder = {
                        Text(
                            text = stringResource(R.string.search_placeholder_home),
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Clip
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = primaryBlue
                        )
                    },
                    trailingIcon = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(end = 4.dp)
                        ) {
                            if (searchQuery.isNotBlank()) {
                                IconButton(
                                    onClick = { searchQuery = "" },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = "Clear search",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        onNavigateGlobalKnowledgeSearch(searchQuery.trim())
                                    },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .testTag("home_search_submit")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = "Run diagnostic search",
                                        tint = primaryBlue,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                            IconButton(
                                onClick = { showVoiceDialog = true },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("voice_assistant_mic_button")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isDark) TvaAmber400.copy(alpha = 0.14f) else TvaBlue600.copy(alpha = 0.08f)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Mic,
                                        contentDescription = stringResource(R.string.voice_search_cd),
                                        tint = if (isDark) TvaAmber400 else TvaBlue600,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                        }
                    }

                    // WhatsApp & SMS Repair Estimates Card (Module 09)
                    Card(
                        colors = CardDefaults.cardColors(containerColor = if (isDark) TvaDarkSurface else Color.White),
                        border = BorderStroke(1.dp, if (isDark) Color(0xFF3B82F6).copy(alpha = 0.28f) else TvaGrayBorder),
                        elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 2.dp else 4.dp),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth().clickable(onClick = onNavigateRepairEstimate).testTag("home_repair_estimate_card")
                    ) {
                        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFF25D366).copy(alpha = 0.15f)), contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.WhatsApp, contentDescription = null, tint = Color(0xFF25D366), modifier = Modifier.size(26.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("WhatsApp & SMS Repair Estimates", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                Text("Instant estimate generator with WhatsApp/SMS sharing & revision tracking", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }

                    // Service Booking Calendar & Reminders Card (Module 10)
                    Card(
                        colors = CardDefaults.cardColors(containerColor = if (isDark) TvaDarkSurface else Color.White),
                        border = BorderStroke(1.dp, if (isDark) Color(0xFF3B82F6).copy(alpha = 0.28f) else TvaGrayBorder),
                        elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 2.dp else 4.dp),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth().clickable(onClick = onNavigateServiceBooking).testTag("home_service_booking_card")
                    ) {
                        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFF6366F1).copy(alpha = 0.15f)), contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = Color(0xFF6366F1), modifier = Modifier.size(26.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Service Booking Calendar & Reminders", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                Text("Conflict-free workshop scheduling, calendar sync & push alerts", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }

                    // 3D AR Component Disassembly Card (Module 04)
                    Card(
                        colors = CardDefaults.cardColors(containerColor = if (isDark) TvaDarkSurface else Color.White),
                        border = BorderStroke(1.dp, if (isDark) Color(0xFF3B82F6).copy(alpha = 0.28f) else TvaGrayBorder),
                        elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 2.dp else 4.dp),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth().clickable(onClick = onNavigate3dDisassembly).testTag("home_3d_disassembly_card")
                    ) {
                        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFF8B5CF6).copy(alpha = 0.15f)), contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.CenterFocusStrong, contentDescription = null, tint = Color(0xFF8B5CF6), modifier = Modifier.size(26.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("3D AR Component Disassembly", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                Text("Interactive GLB/glTF models, exploded views & AR quick-look", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }

                    // Offline Sync & Conflict-Free Card (Module 05)
                    Card(
                        colors = CardDefaults.cardColors(containerColor = if (isDark) TvaDarkSurface else Color.White),
                        border = BorderStroke(1.dp, if (isDark) Color(0xFF3B82F6).copy(alpha = 0.28f) else TvaGrayBorder),
                        elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 2.dp else 4.dp),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth().clickable(onClick = onNavigateOfflineSync).testTag("home_offline_sync_card")
                    ) {
                        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFF10B981).copy(alpha = 0.15f)), contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Cloud, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(26.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Offline Sync & Conflict Resolver", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                Text("Airplane mode safe local queue & automatic reconnection sync", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }

                    // Technical Library & Offline Dossiers Card (Module 07)
                    Card(
                        colors = CardDefaults.cardColors(containerColor = if (isDark) TvaDarkSurface else Color.White),
                        border = BorderStroke(1.dp, if (isDark) Color(0xFF3B82F6).copy(alpha = 0.28f) else TvaGrayBorder),
                        elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 2.dp else 4.dp),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth().clickable(onClick = onNavigateTechnicalLibrary).testTag("home_technical_library_card")
                    ) {
                        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFF0284C7).copy(alpha = 0.15f)), contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Storage, contentDescription = null, tint = Color(0xFF0284C7), modifier = Modifier.size(26.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Technical Library & AI Dossiers", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                Text("Wiring schematics, repair manuals, pinouts & cached AI dossiers", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }

                    // Automated Report Export Center Card (Module 08)
                    Card(
                        colors = CardDefaults.cardColors(containerColor = if (isDark) TvaDarkSurface else Color.White),
                        border = BorderStroke(1.dp, if (isDark) Color(0xFF3B82F6).copy(alpha = 0.28f) else TvaGrayBorder),
                        elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 2.dp else 4.dp),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth().clickable(onClick = onNavigateReportExport).testTag("home_report_export_card")
                    ) {
                        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFFF59E0B).copy(alpha = 0.15f)), contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Download, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(26.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Automated Report Export Center", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                Text("PDF & CSV export for diagnostic, DTC, service & fleet reports", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }

,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            if (searchQuery.isNotBlank()) {
                                onNavigateGlobalKnowledgeSearch(searchQuery.trim())
                            }
                        }
                    ),
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = if (isDark) TvaDarkSurface else Color.White,
                        unfocusedContainerColor = if (isDark) TvaDarkSurface else Color.White,
                        focusedBorderColor = primaryBlue,
                        unfocusedBorderColor = if (isDark) TvaSlate800 else TvaGrayBorder,
                        cursorColor = primaryBlue
                    )
                )
            }


            // 2. Modern Quick Services (No nested boxes; uniform gradient vector icons inside sleek glassmorphic cards)
            item(key = "quick_actions") {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_quick_actions_card"),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.quick_actions_title),
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontSize = 18.5.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ModernQuickServiceCard(
                                label = stringResource(R.string.quick_action_camera),
                                icon = Icons.Rounded.CenterFocusStrong,
                                gradientColors = listOf(Color(0xFF38BDF8), Color(0xFF2563EB)),
                                onClick = onNavigatePhotoScan,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .testTag("quick_action_scan")
                            )
                            ModernQuickServiceCard(
                                label = stringResource(R.string.service_doc_locker),
                                icon = Icons.Rounded.FolderCopy,
                                gradientColors = listOf(Color(0xFF60A5FA), Color(0xFF4F46E5)),
                                onClick = { onNavigateGarage("DOCUMENTS") },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .testTag("quick_action_docs")
                            )
                            ModernQuickServiceCard(
                                label = stringResource(R.string.quick_action_expense),
                                icon = Icons.Rounded.AccountBalanceWallet,
                                gradientColors = listOf(Color(0xFF34D399), Color(0xFF059669)),
                                onClick = onNavigateExpenseManager,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .testTag("quick_action_expense")
                            )
                            ModernQuickServiceCard(
                                label = stringResource(R.string.quick_action_parts),
                                icon = Icons.Rounded.Handyman,
                                gradientColors = listOf(Color(0xFFFACC15), Color(0xFFF59E0B)),
                                onClick = { onNavigateParts("ALL", "") },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .testTag("quick_action_parts")
                            )
                        }
                    }

                    // Prominent "Warning Lights of Car" Clean Localized Card (No Ellipsis)
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isDark) TvaDarkSurface else Color.White
                        ),
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isDark) Color(0xFFF59E0B).copy(alpha = 0.28f) else TvaGrayBorder
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 2.dp else 4.dp),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onNavigateWarningLights)
                            .testTag("home_warning_lights_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(15.dp))
                                    .background(Color(0xFFF59E0B).copy(alpha = if (isDark) 0.16f else 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                WarningLightVectorIcon(
                                    symbolId = "check_engine_mil",
                                    tintColor = if (isDark) Color(0xFFFACC15) else Color(0xFFD97706),
                                    modifier = Modifier.size(40.dp)
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.home_warning_lights_title),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontSize = 15.5.sp,
                                            lineHeight = 20.sp,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 2,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Surface(
                                        color = Color(0xFFEF4444).copy(alpha = if (isDark) 0.24f else 0.12f),
                                        shape = RoundedCornerShape(999.dp)
                                    ) {
                                        Text(
                                            text = stringResource(R.string.home_warning_lights_badge),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = if (isDark) Color(0xFFF87171) else Color(0xFFDC2626),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = stringResource(R.string.home_warning_lights_subtitle),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 13.sp,
                                        lineHeight = 17.5.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2
                                )
                            }
                            Surface(
                                color = if (isDark) Color(0xFF1E293B) else Color(0xFFFEF3C7),
                                shape = CircleShape,
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                        contentDescription = stringResource(R.string.home_warning_lights_title),
                                        tint = if (isDark) Color(0xFFFACC15) else Color(0xFFB45309),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Prominent "Vehicle Sensor Details" Card
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isDark) TvaDarkSurface else Color.White
                        ),
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isDark) Color(0xFF3B82F6).copy(alpha = 0.28f) else TvaGrayBorder
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 2.dp else 4.dp),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onNavigateVehicleSensors)
                            .testTag("home_vehicle_sensors_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(15.dp))
                                    .background(Color(0xFF3B82F6).copy(alpha = if (isDark) 0.16f else 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CenterFocusStrong,
                                    contentDescription = null,
                                    tint = if (isDark) Color(0xFF60A5FA) else Color(0xFF2563EB),
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Vehicle Sensor Details",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontSize = 15.5.sp,
                                            lineHeight = 20.sp,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 2,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Surface(
                                        color = Color(0xFF3B82F6).copy(alpha = if (isDark) 0.24f else 0.12f),
                                        shape = RoundedCornerShape(999.dp)
                                    ) {
                                        Text(
                                            text = "PRO 16 CATS",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = if (isDark) Color(0xFF60A5FA) else Color(0xFF2563EB),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "Complete Automotive Sensor Technical Library & 17-Section Diagnostic Guides",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Surface(
                                color = if (isDark) Color(0xFF1E293B) else Color(0xFFE0F2FE),
                                shape = CircleShape,
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                        contentDescription = "Vehicle Sensor Details",
                                        tint = if (isDark) Color(0xFF60A5FA) else Color(0xFF0369A1),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Vehicle Parts & Service Guide Card (100% Localized & Zero Truncation)
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isDark) TvaDarkSurface else Color.White
                        ),
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isDark) Color(0xFF3B82F6).copy(alpha = 0.28f) else TvaGrayBorder
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 2.dp else 4.dp),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenPartsServiceGuide("CAR") }
                            .testTag("home_parts_service_guide_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                color = Color.White,
                                shape = RoundedCornerShape(15.dp),
                                border = BorderStroke(1.dp, Color(0xFFE4E9F0)),
                                modifier = Modifier.size(56.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_guide_engine_oil),
                                    contentDescription = stringResource(R.string.home_parts_guide_title),
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(6.dp)
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.home_parts_guide_title),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontSize = 15.5.sp,
                                            lineHeight = 20.sp,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 2,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Surface(
                                        color = Color(0xFF1A73E8).copy(alpha = if (isDark) 0.24f else 0.12f),
                                        shape = RoundedCornerShape(999.dp)
                                    ) {
                                        Text(
                                            text = stringResource(R.string.home_parts_guide_badge),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = if (isDark) Color(0xFF60A5FA) else Color(0xFF1A73E8),
                                            softWrap = false,
                                            maxLines = 1,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = stringResource(R.string.home_parts_guide_subtitle),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 13.sp,
                                        lineHeight = 17.5.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2
                                )
                            }
                            Surface(
                                color = if (isDark) Color(0xFF1E293B) else Color(0xFFEFF5FF),
                                shape = CircleShape,
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                        contentDescription = stringResource(R.string.home_parts_guide_title),
                                        tint = if (isDark) Color(0xFF60A5FA) else Color(0xFF1A73E8),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Diagnostic & Fleet Hub: Large JCB & Car cards feature 1-line subtitles & color-coded glow
            item(key = "main_services_hub") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("diagnostic_fleet_hub_card"),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.home_diagnostic_hub_title),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontSize = 18.5.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    TvaServiceCategoryGrid(
                        items = quickServices.map { service ->
                            TvaServiceGridItem(
                                id = service.id,
                                label = service.label,
                                subtitle = service.subtitle,
                                iconRes = service.iconRes,
                                accentTone = service.accentTone,
                                testTag = "quick_service_${service.id}",
                                onClick = service.onClick
                            )
                        },
                        largeRows = 2,
                        compactColumns = 4
                    )
                }
            }



            // Official @techvehicle Video Masterclasses Strip (direct video playback; full library via TVA Channel tab)
            item {
                Text(
                    text = stringResource(R.string.home_masterclasses_title),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontSize = 18.5.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(MarketplaceAndLibraryData.videoMasterclasses.take(3), key = { it.videoId }) { video ->
                        Card(
                            modifier = Modifier
                                .width(276.dp)
                                .clickable {
                                    openExternalUrl(context, "https://www.youtube.com/watch?v=${video.youtubeId}")
                                },
                            colors = CardDefaults.cardColors(
                                containerColor = if (isDark) TvaDarkSurface else Color.White
                            ),
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isDark) TvaSlate800 else TvaGrayBorder
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 2.dp else 4.dp),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Surface(
                                        color = tvaColors.infoBlueSoft,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = video.category,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = tvaColors.infoBlue,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    Text(
                                        text = "${video.duration} • ${video.views}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = video.title,
                                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 16.sp),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = video.playlistTitle,
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.5.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Verified Field Engineers Quick Call Strip (full dispatch hub via Nearby tab)
            item {
                Text(
                    text = stringResource(R.string.home_nearby_engineers_title),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontSize = 18.5.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            items(nearbyEngineers.take(2), key = { it.id }) { eng ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isDark) TvaDarkSurface else Color.White
                    ),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isDark) TvaSlate800 else TvaGrayBorder
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 2.dp else 4.dp),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_engineer_card_${eng.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .background(tvaColors.infoBlueSoft, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = eng.name.take(2).uppercase(),
                                style = MaterialTheme.typography.titleMedium,
                                color = tvaColors.infoBlue
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(eng.name, style = MaterialTheme.typography.titleSmall)
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    Icons.Default.Verified,
                                    contentDescription = "Verified Engineer",
                                    tint = tvaColors.infoBlue,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = "${eng.role} • ${DistanceCalculator.formatDistance(eng.distanceKm)} (${eng.city})",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(
                            onClick = { dialPhoneNumber(context, eng.phoneNumber) },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("home_call_engineer_${eng.id}")
                        ) {
                            Text(stringResource(R.string.home_call_cta), style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }

            // Nearest Garages & Spare-Parts Shops sorted by live GPS distance
            if (nearbyProviders.isNotEmpty()) {
                item {
                    val closestFacilities = nearbyProviders
                        .filter {
                            it.providerType == NearbyProviderType.GARAGE ||
                                it.providerType == NearbyProviderType.SPARE_PARTS
                        }
                        .take(3)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(closestFacilities, key = { it.id }) { shop ->
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isDark) TvaDarkSurface else Color.White
                                ),
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (isDark) TvaSlate800 else TvaGrayBorder
                                ),
                                elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 2.dp else 4.dp),
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier
                                    .width(256.dp)
                                    .clickable {
                                        openGoogleMapsDirections(context, shop.latitude, shop.longitude, shop.name)
                                    }
                                    .testTag("home_nearby_facility_${shop.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            color = if (shop.providerType == NearbyProviderType.GARAGE) {
                                                tvaColors.infoBlueSoft
                                            } else {
                                                tvaColors.accentAmberSoft
                                            },
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = if (shop.providerType == NearbyProviderType.GARAGE) {
                                                    stringResource(R.string.nearby_filter_garages)
                                                } else {
                                                    stringResource(R.string.nearby_filter_spare_parts)
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (shop.providerType == NearbyProviderType.GARAGE) {
                                                    tvaColors.infoBlue
                                                } else {
                                                    tvaColors.warning
                                                },
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                        Text(
                                            text = DistanceCalculator.formatDistance(shop.distanceKm),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = tvaColors.success
                                        )
                                    }
                                    Text(
                                        text = shop.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${shop.area}, ${shop.city} - ${shop.pinCode}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.home_footer_tagline),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    TextButton(
                        onClick = { showPrivacyPolicyDialog = true },
                        modifier = Modifier.testTag("privacy_policy_button")
                    ) {
                        Text(
                            text = stringResource(R.string.home_privacy_policy_cta),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }
    }

    // Profile & Quick Settings Menu (houses Notifications & Dark/Light Theme toggle)
    if (showProfileMenuSheet) {
        fun dismissProfileSheet(afterDismiss: () -> Unit = {}) {
            showProfileMenuSheet = false
            afterDismiss()
        }

        AlertDialog(
            onDismissRequest = { showProfileMenuSheet = false },
            containerColor = if (isDark) TvaDarkSurface else Color.White,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = MaterialTheme.colorScheme.onSurface,
            shape = RoundedCornerShape(24.dp),
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(primaryBlue.copy(alpha = 0.16f))
                            .border(1.5.dp, if (isSignedIn) TvaEmerald500 else primaryBlue, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        val initials = accountInitials?.trim().orEmpty().take(2)
                        if (initials.isNotBlank()) {
                            Text(
                                text = initials,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp,
                                color = primaryBlue
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = null,
                                tint = primaryBlue,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.profile_menu_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(R.string.header_brand_name),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .testTag("profile_quick_menu_sheet"),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {

                // 1. Open Full TVA Account & Fleet Screen
                if (onOpenUserAccount != null) {
                    ProfileMenuActionRow(
                        icon = Icons.Rounded.Person,
                        iconTint = primaryBlue,
                        title = stringResource(R.string.profile_menu_open_account),
                        subtitle = stringResource(R.string.profile_menu_open_account_desc),
                        onClick = { dismissProfileSheet { onOpenUserAccount() } },
                        modifier = Modifier.testTag("profile_menu_open_account_btn")
                    )
                }

                // 2. Notifications Bell (moved from top header)
                ProfileMenuActionRow(
                    icon = Icons.Outlined.Notifications,
                    iconTint = Color(0xFF38BDF8),
                    title = stringResource(R.string.profile_menu_notifications),
                    subtitle = stringResource(R.string.profile_menu_notifications_desc),
                    badgeCount = "2",
                    onClick = { dismissProfileSheet { showNotificationsDialog = true } },
                    modifier = Modifier.testTag("profile_menu_notifications_button")
                )

                // 3. Dark / Light Theme Toggle (moved from top header)
                Surface(
                    color = if (isDark) Color(0xFF111B2E) else Color(0xFFF8FAFC),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, if (isDark) TvaSlate800 else TvaGrayBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            if (onThemeClick != null) {
                                dismissProfileSheet { onThemeClick() }
                            } else {
                                themeController.onToggleTheme()
                            }
                        }
                        .testTag("profile_menu_theme_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(TvaAmber400.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isDark) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                                contentDescription = null,
                                tint = TvaAmber400,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.profile_menu_theme),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = stringResource(
                                    if (isDark) R.string.profile_menu_theme_dark else R.string.profile_menu_theme_light
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = isDark,
                            onCheckedChange = { themeController.onToggleTheme() },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color(0xFF0B1120),
                                checkedTrackColor = TvaAmber400
                            ),
                            modifier = Modifier.testTag("profile_menu_theme_switch")
                        )
                    }
                }

                // 4. App Language Selector
                ProfileMenuActionRow(
                    icon = Icons.Rounded.Translate,
                    iconTint = Color(0xFF818CF8),
                    title = stringResource(R.string.profile_menu_language),
                    subtitle = "${languageController.currentLanguage.nativeName} (${languageController.currentLanguage.englishName})",
                    onClick = { dismissProfileSheet { showLanguageDialog = true } },
                    modifier = Modifier.testTag("profile_menu_language_button")
                )

                // 5. Sign In / Sign Out
                if (isSignedIn && onSignOut != null) {
                    OutlinedButton(
                        onClick = { dismissProfileSheet { onSignOut() } },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.55f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("sign_out_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.sign_out_label), fontWeight = FontWeight.Bold)
                    }
                } else if (!isSignedIn && onSignIn != null) {
                    Button(
                        onClick = { dismissProfileSheet { onSignIn() } },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("sign_in_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Login, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.sign_in_label), fontWeight = FontWeight.Bold)
                    }
                }
                }
            },
            confirmButton = {
                TextButton(onClick = { showProfileMenuSheet = false }) {
                    Text(stringResource(R.string.notifications_empty_cta))
                }
            }
        )
    }

    if (showVoiceDialog) {
        VoiceDiagnosticsAssistantDialog(
            onDismiss = { showVoiceDialog = false }
        )
    }

    if (showNotificationsDialog) {
        WorkshopNotificationsDialog(
            onDismiss = { showNotificationsDialog = false }
        )
    }

    if (showLanguageDialog) {
        LanguageSelectorDialog(
            selectedLanguage = languageController.currentLanguage,
            onSelectLanguage = { lang ->
                languageController.onLanguageChange(lang)
                showLanguageDialog = false
            },
            onDismiss = { showLanguageDialog = false }
        )
    }

    if (showPrivacyPolicyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyPolicyDialog = false },
            title = {
                Text("Privacy Policy — TVA Assistant", style = MaterialTheme.typography.titleMedium)
            },
            text = {
                val scrollState = rememberScrollState()
                Column(
                    modifier = Modifier
                        .verticalScroll(scrollState)
                        .padding(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Effective Date: October 26, 2026\nDeveloper: Tech Vehicle Team\nContact: dsd00786@gmail.com\nApplication ID: com.aistudio.applet.xoeupv",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "1. Data Collection & Authentication:\nWe use Google Sign-In via Jetpack Credential Manager to authenticate user accounts. Your Google User ID, display name, and email are used solely to isolate and secure your personal vehicle garage and repair dossiers in Cloud Firestore.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "2. Camera Access (android.permission.CAMERA):\nThe camera is accessed only when you use the Engine Bay Camera Scanner to inspect vehicle parts, belts, connectors, and hydraulic components for physical damage. Captured images are processed for diagnostic analysis and are never sold or shared with data brokers.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "3. Live GPS Location (ACCESS_FINE_LOCATION / ACCESS_COARSE_LOCATION):\nForeground location is used strictly with your consent to detect your city, area, state, and PIN code and calculate real distances to nearby mechanics, garages, workshops, and spare-parts shops. No background location tracking is performed.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "4. AI Diagnostics:\nDTC trouble codes, vehicle symptoms, and component photos are evaluated by Google Gemini AI to assist mechanics with technical troubleshooting steps and OEM maintenance references.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "5. Data Security & Storage:\nAll cloud communications are encrypted via TLS. Zero-trust Firestore security rules guarantee that only you have read and write access to your private vehicles and dossiers.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "6. User Rights & Data Deletion:\nYou can modify or delete your vehicle records and dossiers directly inside the app. To request permanent account erasure, contact dsd00786@gmail.com.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showPrivacyPolicyDialog = false },
                    modifier = Modifier.testTag("privacy_policy_close_button")
                ) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
private fun ProfileMenuActionRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    badgeCount: String? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    Surface(
        color = if (isDark) Color(0xFF111B2E) else Color(0xFFF8FAFC),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, if (isDark) TvaSlate800 else TvaGrayBorder),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(iconTint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (!badgeCount.isNullOrBlank()) {
                Surface(
                    color = TvaBlue600,
                    shape = CircleShape
                ) {
                    Text(
                        text = badgeCount,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Modern Quick Service card without nested box-inside-a-box containers.
 * Places a uniform subtle-gradient vector icon directly inside a sleek glassmorphic card
 * with a crisp, non-truncating auto-fit label underneath.
 */
@Composable
private fun ModernQuickServiceCard(
    label: String,
    icon: ImageVector,
    gradientColors: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "modern_quick_card_scale"
    )
    val accent = gradientColors.firstOrNull() ?: TvaBlue500
    val cardShape = RoundedCornerShape(18.dp)
    val cardBgBrush = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF131F36).copy(alpha = 0.94f),
                Color(0xFF0B1221).copy(alpha = 0.98f)
            )
        )
    } else {
        Brush.verticalGradient(colors = listOf(Color.White, Color(0xFFF8FAFC)))
    }
    val borderBrush = Brush.linearGradient(
        colors = listOf(
            accent.copy(alpha = if (isDark) 0.42f else 0.28f),
            if (isDark) Color.White.copy(alpha = 0.08f) else TvaGrayBorder
        )
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (isDark) 3.dp else 4.dp,
                shape = cardShape,
                ambientColor = accent.copy(alpha = 0.16f),
                spotColor = accent.copy(alpha = 0.24f)
            )
            .clip(cardShape)
            .background(brush = cardBgBrush, shape = cardShape)
            .border(width = 1.dp, brush = borderBrush, shape = cardShape)
            .minimumInteractiveComponentSize()
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                role = Role.Button,
                onClick = onClick
            )
            .padding(horizontal = 6.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier
                    .size(30.dp)
                    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                    .drawWithCache {
                        val iconBrush = Brush.linearGradient(colors = gradientColors)
                        onDrawWithContent {
                            drawContent()
                            drawRect(brush = iconBrush, blendMode = BlendMode.SrcIn)
                        }
                    }
            )
            AutoFitQuickLabel(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.5.sp,
                    lineHeight = 14.5.sp
                ),
                minFontSize = 9.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun AutoFitQuickLabel(
    text: String,
    style: TextStyle,
    minFontSize: TextUnit,
    color: Color
) {
    var currentSize by remember(text, style.fontSize) { mutableStateOf(style.fontSize) }
    val scaleRatio = if (style.fontSize.value > 0f) currentSize.value / style.fontSize.value else 1f
    val lineHeight = if (style.lineHeight != TextUnit.Unspecified) {
        (style.lineHeight.value * scaleRatio).sp
    } else {
        TextUnit.Unspecified
    }
    Text(
        text = text,
        style = style.copy(fontSize = currentSize, lineHeight = lineHeight),
        color = color,
        textAlign = TextAlign.Center,
        maxLines = 2,
        overflow = TextOverflow.Clip,
        onTextLayout = { result ->
            if ((result.hasVisualOverflow || result.didOverflowHeight || result.didOverflowWidth) &&
                currentSize.value > minFontSize.value
            ) {
                currentSize = (currentSize.value - 0.5f).coerceAtLeast(minFontSize.value).sp
            }
        },
        modifier = Modifier.fillMaxWidth()
    )
}
