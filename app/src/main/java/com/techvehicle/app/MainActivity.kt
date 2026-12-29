package com.techvehicle.app

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.HomeRepairService
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.HomeRepairService
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.techvehicle.app.data.catalog.DtcTranslationRepository
import com.techvehicle.app.data.firebase.CrashlyticsManager
import com.techvehicle.app.data.firebase.authStateFlow
import com.techvehicle.app.data.firebase.configureAppCheck
import com.techvehicle.app.data.firebase.signOutUser
import com.techvehicle.app.data.local.UserProfileEntity
import com.techvehicle.app.data.model.NearbyProviderType
import com.techvehicle.app.data.repository.TvaRepository
import com.techvehicle.app.location.LiveLocationService
import com.techvehicle.app.location.LocationPermissionStatus
import kotlinx.coroutines.launch
import com.techvehicle.app.data.knowledge.VehicleKnowledgeRepository
import com.techvehicle.app.data.network.MechanicNetworkCatalog
import com.techvehicle.app.data.network.MechanicNetworkRepository
import com.techvehicle.app.data.network.NetworkCatalogConfig
import com.techvehicle.app.data.network.NetworkSearchFilters
import com.techvehicle.app.data.network.NetworkStreamState
import com.techvehicle.app.navigation.AnalyticsTrendsRoute
import com.techvehicle.app.navigation.BikeServiceRoute
import com.techvehicle.app.navigation.UserAccountRoute
import com.techvehicle.app.ui.screens.UserAccountScreen
import com.techvehicle.app.ui.screens.computeAccountInitials
import com.techvehicle.app.navigation.CarServiceRoute
import com.techvehicle.app.navigation.DiagnosticsRoute
import com.techvehicle.app.navigation.EngineerOnboardingRoute
import com.techvehicle.app.navigation.EvCarAnalyzerRoute
import com.techvehicle.app.navigation.GarageVaultRoute
import com.techvehicle.app.navigation.GlobalKnowledgeSearchRoute
import com.techvehicle.app.navigation.HomeRoute
import com.techvehicle.app.navigation.JcbServiceRoute
import com.techvehicle.app.navigation.KnowledgeAdminRoute
import com.techvehicle.app.navigation.ManualsLibraryRoute
import com.techvehicle.app.navigation.ManufacturerHubRoute
import com.techvehicle.app.navigation.NetworkAdminRoute
import com.techvehicle.app.navigation.PartsServiceGuideRoute
import com.techvehicle.app.navigation.PhotoScannerRoute
import com.techvehicle.app.navigation.ProfessionalProfileRoute
import com.techvehicle.app.navigation.ServicesRoute
import com.techvehicle.app.navigation.SparePartsRoute
import com.techvehicle.app.navigation.SupportRequestsRoute
import com.techvehicle.app.navigation.VehicleDashboardRoute
import com.techvehicle.app.navigation.VehicleExpenseRoute
import com.techvehicle.app.navigation.VehicleKnowledgeRoute
import com.techvehicle.app.navigation.VideoLibraryRoute
import com.techvehicle.app.navigation.VehicleSensorCatalogRoute
import com.techvehicle.app.navigation.VehicleSensorDetailRoute
import com.techvehicle.app.navigation.WarningLightsRoute
import com.techvehicle.app.navigation.Vehicle3dDisassemblyRoute
import com.techvehicle.app.navigation.OfflineSyncRoute
import com.techvehicle.app.navigation.TechnicalLibraryRoute
import com.techvehicle.app.navigation.ReportExportRoute
import com.techvehicle.app.navigation.RepairEstimateRoute
import com.techvehicle.app.navigation.ServiceBookingRoute
import com.techvehicle.app.ui.screens.VehicleSensorCatalogScreen
import com.techvehicle.app.ui.screens.VehicleSensorDetailScreen
import com.techvehicle.app.ui.screens.Vehicle3dDisassemblyScreen
import com.techvehicle.app.ui.screens.OfflineSyncDashboardScreen
import com.techvehicle.app.ui.screens.TechnicalLibraryCacheScreen
import com.techvehicle.app.ui.screens.LocalReportExportCenterScreen
import com.techvehicle.app.ui.screens.RepairEstimateScreen
import com.techvehicle.app.ui.screens.ServiceBookingCalendarScreen
import com.techvehicle.app.ui.screens.VehicleSensorDetailScreen
import com.techvehicle.app.ui.components.LocationHubDialog
import com.techvehicle.app.ui.components.Tva3dAssetImage
import com.techvehicle.app.ui.components.SosEmergencyDialog
import com.techvehicle.app.ui.components.dialPhoneNumber
import com.techvehicle.app.ui.screens.AnalyticsTrendsScreen
import com.techvehicle.app.ui.screens.BikeServiceScreen
import com.techvehicle.app.ui.screens.CarServiceScreen
import com.techvehicle.app.ui.screens.DiagnosticsHubScreen
import com.techvehicle.app.ui.screens.EngineerOnboardingScreen
import com.techvehicle.app.ui.screens.EvCarAnalyzerScreen
import com.techvehicle.app.ui.screens.GarageVaultScreen
import com.techvehicle.app.ui.screens.GlobalKnowledgeSearchScreen
import com.techvehicle.app.ui.screens.HomeScreen
import com.techvehicle.app.ui.screens.JcbServiceScreen
import com.techvehicle.app.ui.screens.KnowledgeAdminScreen
import com.techvehicle.app.ui.screens.ManualsLibraryScreen
import com.techvehicle.app.ui.screens.VehicleCategoryDashboardScreen
import com.techvehicle.app.ui.screens.ManufacturerCatalogScreen
import com.techvehicle.app.ui.screens.PartsServiceGuideScreen
import com.techvehicle.app.ui.screens.PhotoScannerScreen
import com.techvehicle.app.ui.screens.ServicesScreen
import com.techvehicle.app.ui.screens.SparePartsScreen
import com.techvehicle.app.ui.screens.VehicleExpenseManagerScreen
import com.techvehicle.app.ui.screens.VehicleKnowledgeScreen
import com.techvehicle.app.ui.screens.VideoLibraryScreen
import com.techvehicle.app.ui.screens.WarningLightsScreen
import com.techvehicle.app.ui.screens.network.NetworkAdminScreen
import com.techvehicle.app.ui.screens.network.NetworkAuthGateDialog
import com.techvehicle.app.ui.screens.network.ProfessionalProfileScreen
import com.techvehicle.app.ui.screens.network.SupportRequestsAndNotificationsScreen
import com.techvehicle.app.ui.components.ThemeSelectionDialog
import com.techvehicle.app.ui.components.AppSettingsDrawer
import com.techvehicle.app.ui.components.Tva3dAccentTone
import com.techvehicle.app.ui.components.Tva3dRoundedIconContainer
import com.techvehicle.app.ui.components.liquidGlassSurface
import com.techvehicle.app.ui.theme.LocalIsDarkTheme
import com.techvehicle.app.ui.theme.LocalThemeController
import com.techvehicle.app.ui.theme.LocalTvaColors
import com.techvehicle.app.ui.theme.TvaAmber400
import com.techvehicle.app.ui.theme.TvaBlue100
import com.techvehicle.app.ui.theme.TvaBlue600
import com.techvehicle.app.ui.theme.TvaCyanLight
import com.techvehicle.app.ui.theme.TvaDarkSurface
import com.techvehicle.app.ui.theme.TvaGrayBorder
import com.techvehicle.app.ui.theme.TvaInk900
import com.techvehicle.app.ui.theme.TvaSlate200
import com.techvehicle.app.ui.theme.TvaSlate500
import com.techvehicle.app.ui.theme.TvaSlate800
import com.techvehicle.app.ui.theme.TvaSlate900
import com.techvehicle.app.data.vision.VisionLocalHistoryStore
import com.techvehicle.app.ui.theme.TvaThemeProvider
import com.techvehicle.app.ui.viewmodel.MechanicNetworkViewModel
import com.techvehicle.app.ui.viewmodel.TvaViewModel

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        CrashlyticsManager.initialize(applicationContext)
        enableEdgeToEdge()

        setContent {
            val windowSizeClass = calculateWindowSizeClass(this)
            TvaThemeProvider {
                AppNavigation(widthSizeClass = windowSizeClass.widthSizeClass)
            }
        }
    }
}

@Suppress("UNUSED_PARAMETER")
@Composable
fun AppNavigation(
    widthSizeClass: WindowWidthSizeClass,
    auth: FirebaseAuth = Firebase.auth,
    bypassAuthGateForUiTest: Boolean = false
) {
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = if (bypassAuthGateForUiTest) null else currentUser
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val isSignedIn = user != null
    val sessionKey = user?.uid ?: TvaViewModel.GUEST_USER_ID

    val viewModel: TvaViewModel = viewModel(
        key = sessionKey,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                TvaViewModel(
                    repository = TvaRepository(
                        db = db,
                        dtcTranslationRepository = DtcTranslationRepository(app.applicationContext)
                    ),
                    currentUserId = sessionKey,
                    userDisplayName = user?.displayName.orEmpty(),
                    isGuestMode = !isSignedIn,
                    localVisionHistoryStore = VisionLocalHistoryStore(app.applicationContext),
                    knowledgeRepository = VehicleKnowledgeRepository(app.applicationContext)
                )
            }
        }
    )

    val isAdminUser = user != null && !user.isAnonymous && (
        (user.email.equals(MechanicNetworkCatalog.ADMIN_EMAIL, ignoreCase = true) && user.isEmailVerified) ||
            user.providerData.any {
                it.email.equals(MechanicNetworkCatalog.ADMIN_EMAIL, ignoreCase = true) && user.isEmailVerified
            }
    )

    val networkViewModel: MechanicNetworkViewModel = viewModel(
        key = "net_${sessionKey}_$isAdminUser",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                MechanicNetworkViewModel(
                    repository = MechanicNetworkRepository(app.applicationContext, db, auth),
                    currentUserId = sessionKey,
                    isSignedIn = isSignedIn,
                    isAdminUser = isAdminUser
                )
            }
        }
    )

    TechVehicleAppShell(
        viewModel = viewModel,
        networkViewModel = networkViewModel,
        widthSizeClass = widthSizeClass,
        isSignedIn = isSignedIn,
        userId = sessionKey,
        onRequestSignIn = null,
        onSignOut = {
            signOutUser(
                context = context,
                credentialManager = credentialManager,
                onSignOutComplete = {},
                scope = scope
            )
        }
    )
}

private data class TopLevelNavItem(
    val id: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val onSelect: () -> Unit,
    val isSelected: Boolean
)

@Composable
fun TechVehicleAppShell(
    viewModel: TvaViewModel,
    widthSizeClass: WindowWidthSizeClass,
    isSignedIn: Boolean = false,
    userId: String = TvaViewModel.GUEST_USER_ID,
    onRequestSignIn: (() -> Unit)? = null,
    onSignOut: () -> Unit = {},
    networkViewModel: MechanicNetworkViewModel? = null
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val tvaColors = LocalTvaColors.current
    val themeController = LocalThemeController.current
    val isDarkThemeActive = themeController.isDarkThemeActive

    val activeLocationLabel by viewModel.activeLocationLabel.collectAsStateWithLifecycle()
    val liveLocationState by viewModel.liveLocationState.collectAsStateWithLifecycle()
    val nearbyEngineers by viewModel.nearbyEngineers.collectAsStateWithLifecycle()
    val nearbyProviders by viewModel.nearbyProviders.collectAsStateWithLifecycle()
    val repairOrders by viewModel.repairOrders.collectAsStateWithLifecycle()
    val expenses by viewModel.expenses.collectAsStateWithLifecycle()
    val vehicles by viewModel.vehicles.collectAsStateWithLifecycle()
    val fuelEntries by viewModel.fuelEntries.collectAsStateWithLifecycle()
    val expenseReports by viewModel.expenseReports.collectAsStateWithLifecycle()
    val expenseBudgets by viewModel.expenseBudgets.collectAsStateWithLifecycle()
    val customTransactionCategories by viewModel.customTransactionCategories.collectAsStateWithLifecycle()
    val documents by viewModel.documents.collectAsStateWithLifecycle()
    val filteredVaultDocuments by viewModel.filteredVaultDocuments.collectAsStateWithLifecycle()
    val vaultMetrics by viewModel.vaultMetrics.collectAsStateWithLifecycle()
    val vaultFolders by viewModel.vaultFolders.collectAsStateWithLifecycle()
    val vaultLogs by viewModel.vaultLogs.collectAsStateWithLifecycle()
    val vaultReminderPrefs by viewModel.vaultReminderPrefs.collectAsStateWithLifecycle()
    val vaultSearchFilter by viewModel.vaultSearchFilter.collectAsStateWithLifecycle()
    val vaultUploadState by viewModel.vaultUploadState.collectAsStateWithLifecycle()
    val vaultAiExtractionState by viewModel.vaultAiExtractionState.collectAsStateWithLifecycle()
    val vaultReminderAlerts by viewModel.vaultReminderAlerts.collectAsStateWithLifecycle()
    val vaultActionMessage by viewModel.vaultActionMessage.collectAsStateWithLifecycle()
    val maintenanceLogs by viewModel.maintenanceLogs.collectAsStateWithLifecycle()
    val serviceBookings by viewModel.serviceBookings.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val dtcAiState by viewModel.dtcAiState.collectAsStateWithLifecycle()
    val dtcTranslationState by viewModel.dtcTranslationState.collectAsStateWithLifecycle()
    val photoScanState by viewModel.photoScanState.collectAsStateWithLifecycle()
    val visionScanState by viewModel.visionScanState.collectAsStateWithLifecycle()
    val visionFollowUpTurns by viewModel.visionFollowUpTurns.collectAsStateWithLifecycle()
    val isVisionFollowUpLoading by viewModel.isVisionFollowUpLoading.collectAsStateWithLifecycle()
    val visionFollowUpError by viewModel.visionFollowUpError.collectAsStateWithLifecycle()
    val visionActionMessage by viewModel.visionActionMessage.collectAsStateWithLifecycle()
    val visionScanHistory by viewModel.visionScanHistory.collectAsStateWithLifecycle()
    val syncError by viewModel.syncError.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val isGlobalLoading by viewModel.isGlobalLoading.collectAsStateWithLifecycle()
    val mapsLookupState by viewModel.mapsLookupState.collectAsStateWithLifecycle()
    val knowledgeSnapshot by viewModel.knowledgeSnapshot.collectAsStateWithLifecycle()
    val knowledgeAiState by viewModel.knowledgeAiState.collectAsStateWithLifecycle()

    val netPublishedPros by (networkViewModel?.publishedProfessionals?.collectAsStateWithLifecycle()
        ?: remember { mutableStateOf(NetworkStreamState.Loading) })
    val netFilteredPros by (networkViewModel?.filteredProfessionals?.collectAsStateWithLifecycle()
        ?: remember { mutableStateOf(emptyList()) })
    val netFilters by (networkViewModel?.searchFilters?.collectAsStateWithLifecycle()
        ?: remember { mutableStateOf(NetworkSearchFilters()) })
    val netCatalog by (networkViewModel?.networkCatalog?.collectAsStateWithLifecycle()
        ?: remember { mutableStateOf(NetworkCatalogConfig()) })
    val netMyProfile by (networkViewModel?.myProfessionalProfile?.collectAsStateWithLifecycle()
        ?: remember { mutableStateOf(null) })
    val netMyPrivateDetails by (networkViewModel?.myPrivateDetails?.collectAsStateWithLifecycle()
        ?: remember { mutableStateOf(null) })
    val netMySentRequests by (networkViewModel?.mySentRequests?.collectAsStateWithLifecycle()
        ?: remember { mutableStateOf(emptyList()) })
    val netIncomingRequests by (networkViewModel?.incomingRequests?.collectAsStateWithLifecycle()
        ?: remember { mutableStateOf(emptyList()) })
    val netNotifications by (networkViewModel?.notifications?.collectAsStateWithLifecycle()
        ?: remember { mutableStateOf(emptyList()) })
    val netUnreadCount by (networkViewModel?.unreadNotificationCount?.collectAsStateWithLifecycle()
        ?: remember { mutableStateOf(0) })
    val netSelectedReviews by (networkViewModel?.selectedProfileReviews?.collectAsStateWithLifecycle()
        ?: remember { mutableStateOf(emptyList()) })
    val netAdminPros by (networkViewModel?.adminProfessionals?.collectAsStateWithLifecycle()
        ?: remember { mutableStateOf(emptyList()) })
    val netAdminReports by (networkViewModel?.adminReports?.collectAsStateWithLifecycle()
        ?: remember { mutableStateOf(emptyList()) })
    val netConsentedPhones by (networkViewModel?.consentedPhones?.collectAsStateWithLifecycle()
        ?: remember { mutableStateOf(emptyMap()) })
    val netIsSavingProfile by (networkViewModel?.isSavingProfile?.collectAsStateWithLifecycle()
        ?: remember { mutableStateOf(false) })
    val netIsUploadingPhoto by (networkViewModel?.isUploadingPhoto?.collectAsStateWithLifecycle()
        ?: remember { mutableStateOf(false) })
    val netIsSubmittingRequest by (networkViewModel?.isSubmittingRequest?.collectAsStateWithLifecycle()
        ?: remember { mutableStateOf(false) })
    val netActionMessage by (networkViewModel?.actionMessage?.collectAsStateWithLifecycle()
        ?: remember { mutableStateOf<String?>(null) })
    val netErrorMessage by (networkViewModel?.errorMessage?.collectAsStateWithLifecycle()
        ?: remember { mutableStateOf<String?>(null) })
    val netAuthPromptReason by (networkViewModel?.authPromptReason?.collectAsStateWithLifecycle()
        ?: remember { mutableStateOf<String?>(null) })

    LaunchedEffect(liveLocationState.currentLocation) {
        networkViewModel?.updateUserGps(
            latitude = liveLocationState.currentLocation?.latitude,
            longitude = liveLocationState.currentLocation?.longitude
        )
    }

    LaunchedEffect(userProfile?.publicUserId) {
        CrashlyticsManager.setPublicUserId(userProfile?.publicUserId)
    }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val liveLocationService = remember(context) { LiveLocationService(context.applicationContext) }

    suspend fun detectAndApplyCurrentGps() {
        val gpsEnabled = liveLocationService.isLocationEnabled()
        if (!liveLocationService.hasLocationPermission()) {
            viewModel.setLocationPermissionStatus(granted = false, isGpsEnabled = gpsEnabled)
            return
        }
        viewModel.setLocationPermissionStatus(granted = true, isGpsEnabled = gpsEnabled)
        viewModel.setLocationDetecting(detecting = true)
        val location = liveLocationService.fetchCurrentLocation()
            ?: liveLocationService.getBestLastKnownLocation()
        if (location != null) {
            val geo = liveLocationService.reverseGeocode(
                latitude = location.latitude,
                longitude = location.longitude,
                accuracyMeters = if (location.hasAccuracy()) location.accuracy else null
            )
            viewModel.applyDetectedGeoLocation(geo)
        } else {
            viewModel.setLocationDetecting(
                detecting = false,
                error = if (!gpsEnabled) {
                    "Device GPS is disabled. Turn on Location Services or select a hub manually."
                } else {
                    "Waiting for live GPS signal lock. Tap Refresh GPS or choose a hub."
                }
            )
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true ||
            liveLocationService.hasLocationPermission()
        viewModel.setLocationPermissionStatus(
            granted = granted,
            isGpsEnabled = liveLocationService.isLocationEnabled()
        )
        if (granted) {
            scope.launch { detectAndApplyCurrentGps() }
        }
    }

    val requestLiveLocation: () -> Unit = {
        if (liveLocationService.hasLocationPermission()) {
            scope.launch { detectAndApplyCurrentGps() }
        } else {
            runCatching {
                locationPermissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
        }
    }

    LaunchedEffect(Unit) {
        if (liveLocationService.hasLocationPermission()) {
            detectAndApplyCurrentGps()
        } else {
            viewModel.setLocationPermissionStatus(
                granted = false,
                isGpsEnabled = liveLocationService.isLocationEnabled()
            )
        }
    }

    LaunchedEffect(liveLocationState.permissionStatus) {
        if (liveLocationState.permissionStatus == LocationPermissionStatus.GRANTED &&
            liveLocationService.hasLocationPermission()
        ) {
            liveLocationService.observeLocationUpdates(
                minTimeMs = 15_000L,
                minDistanceM = 50f
            ).collect { updatedLoc ->
                val geo = liveLocationService.reverseGeocode(
                    latitude = updatedLoc.latitude,
                    longitude = updatedLoc.longitude,
                    accuracyMeters = if (updatedLoc.hasAccuracy()) updatedLoc.accuracy else null
                )
                viewModel.applyDetectedGeoLocation(geo)
            }
        }
    }

    var showLocationDialog by rememberSaveable { mutableStateOf(false) }
    var showSosDialog by rememberSaveable { mutableStateOf(false) }
    var showSignOutConfirmDialog by rememberSaveable { mutableStateOf(false) }
    var showThemeDialog by rememberSaveable { mutableStateOf(false) }
    var showSettingsDrawer by rememberSaveable { mutableStateOf(false) }

    fun navigateHome() {
        if (currentDestination?.hasRoute<HomeRoute>() == true) {
            return
        }
        val popped = navController.popBackStack<HomeRoute>(inclusive = false)
        if (!popped) {
            navController.navigate(HomeRoute) {
                popUpTo(navController.graph.findStartDestination().id) {
                    inclusive = true
                }
                launchSingleTop = true
            }
        }
    }

    fun navigateBackOrHome() {
        if (!navController.popBackStack()) {
            navigateHome()
        }
    }

    fun navigateTopLevel(route: Any) {
        if (route == HomeRoute) {
            navigateHome()
            return
        }
        navController.navigate(route) {
            popUpTo<HomeRoute> {
                inclusive = false
            }
            launchSingleTop = true
        }
    }

    val activeServicesTab = if (currentDestination?.hasRoute<ServicesRoute>() == true) {
        runCatching { backStackEntry?.toRoute<ServicesRoute>()?.initialTab }.getOrNull() ?: "ENGINEERS"
    } else {
        null
    }

    val navItems = listOf(
        TopLevelNavItem(
            id = "home",
            labelRes = R.string.nav_home,
            selectedIcon = Icons.Rounded.Home,
            unselectedIcon = Icons.Outlined.Home,
            isSelected = currentDestination?.hasRoute<HomeRoute>() == true,
            onSelect = { navigateHome() }
        ),
        TopLevelNavItem(
            id = "diagnostics",
            labelRes = R.string.nav_diagnostics,
            selectedIcon = Icons.Rounded.Description,
            unselectedIcon = Icons.Outlined.Description,
            isSelected = currentDestination?.hasRoute<DiagnosticsRoute>() == true,
            onSelect = { navigateTopLevel(DiagnosticsRoute("ALL", "DTC", "")) }
        ),
        TopLevelNavItem(
            id = "parts",
            labelRes = R.string.nav_parts,
            selectedIcon = Icons.Rounded.Build,
            unselectedIcon = Icons.Outlined.Build,
            isSelected = currentDestination?.hasRoute<SparePartsRoute>() == true,
            onSelect = { navigateTopLevel(SparePartsRoute()) }
        ),
        TopLevelNavItem(
            id = "services",
            labelRes = R.string.nav_services,
            selectedIcon = Icons.Rounded.HomeRepairService,
            unselectedIcon = Icons.Outlined.HomeRepairService,
            isSelected = currentDestination?.hasRoute<ServicesRoute>() == true,
            onSelect = { navigateTopLevel(ServicesRoute(initialTab = "ENGINEERS")) }
        ),
        TopLevelNavItem(
            id = "profile",
            labelRes = R.string.nav_profile,
            selectedIcon = Icons.Rounded.Person,
            unselectedIcon = Icons.Outlined.Person,
            isSelected = currentDestination?.hasRoute<UserAccountRoute>() == true,
            onSelect = { navigateTopLevel(UserAccountRoute) }
        )
    )

    val useNavigationRail = widthSizeClass != WindowWidthSizeClass.Compact
    val isFullScreenExpenseMode = currentDestination?.hasRoute<VehicleExpenseRoute>() == true

    val isDarkShell = LocalIsDarkTheme.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Soft blurred ambient illumination behind Liquid Glass layers
        Box(
            modifier = Modifier
                .fillMaxSize()
                .blur(84.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                TvaBlue600.copy(alpha = if (isDarkShell) 0.24f else 0.05f),
                                Color.Transparent
                            ),
                            center = Offset(180f, 320f),
                            radius = 880f
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                TvaCyanLight.copy(alpha = if (isDarkShell) 0.16f else 0.04f),
                                Color.Transparent
                            ),
                            center = Offset(920f, 1180f),
                            radius = 780f
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                TvaAmber400.copy(alpha = if (isDarkShell) 0.11f else 0.03f),
                                Color.Transparent
                            ),
                            center = Offset(480f, 1880f),
                            radius = 740f
                        )
                    )
            )
        }

        Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (!useNavigationRail && !isFullScreenExpenseMode) {
                val activeWhite = Color.White
                val inactiveGrey = Color(0xFF9CA3AF)
                val glassBg = Color(0xFF181C24).copy(alpha = 0.85f)
                val glassBorder = Color.White.copy(alpha = 0.14f)
                val pillShape = RoundedCornerShape(percent = 50)
                val waterIndication = LocalIndication.current

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 12.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Surface(
                        color = glassBg,
                        shadowElevation = 18.dp,
                        border = BorderStroke(1.dp, glassBorder),
                        shape = pillShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(68.dp)
                            .testTag("tva_bottom_nav_bar")
                    ) {}

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(68.dp)
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        navItems.forEach { item ->
                            val label = stringResource(item.labelRes)
                            val selected = item.isSelected
                            val interactionSource = remember { MutableInteractionSource() }

                            val scale by animateFloatAsState(
                                targetValue = if (selected) 1.08f else 1f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMedium
                                ),
                                label = "nav_scale_${item.id}"
                            )

                            val tabElevation by animateDpAsState(
                                targetValue = if (selected) 6.dp else 0.dp,
                                animationSpec = spring(stiffness = Spring.StiffnessMedium),
                                label = "nav_elevation_${item.id}"
                            )

                            val activePillAlpha by animateFloatAsState(
                                targetValue = if (selected) 0.16f else 0f,
                                animationSpec = spring(stiffness = Spring.StiffnessMedium),
                                label = "nav_pill_alpha_${item.id}"
                            )

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .graphicsLayer {
                                        scaleX = scale
                                        scaleY = scale
                                    }
                                 onNavigate3dDisassembly = {
                                     navController.navigate(Vehicle3dDisassemblyRoute)
                                 },
                                 onNavigateOfflineSync = {
                                     navController.navigate(OfflineSyncRoute)
                                 },
                                 onNavigateTechnicalLibrary = {
                                     navController.navigate(TechnicalLibraryRoute)
                                 },
                                 onNavigateReportExport = {
                                     navController.navigate(ReportExportRoute)
                                 }
                                    .shadow(elevation = tabElevation, shape = pillShape, clip = false)
                                    .clip(pillShape)
                                    .background(Color.White.copy(alpha = activePillAlpha))
                                    .selectable(
                                        selected = selected,
                                        interactionSource = interactionSource,
                                        indication = waterIndication,
                                        role = Role.Tab,
                                        onClick = item.onSelect
                                    )
                                    .padding(vertical = 6.dp, horizontal = 4.dp)
                                    .testTag("bottom_nav_${item.id}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = label,
                                        tint = if (selected) activeWhite else inactiveGrey,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = label,
                                        fontSize = 11.sp,
                                        lineHeight = 13.sp,
                                        textAlign = TextAlign.Center,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                        color = if (selected) activeWhite else inactiveGrey,
                                        maxLines = 1,
                                        overflow = TextOverflow.Clip
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (useNavigationRail && !isFullScreenExpenseMode) {
                val isDark = LocalIsDarkTheme.current
                val activeBlue = if (isDark) Color(0xFF60A5FA) else TvaBlue600
                NavigationRail(
                    containerColor = if (isDark) TvaDarkSurface else Color.White
                ) {
                    navItems.forEach { item ->
                        val label = stringResource(item.labelRes)
                        val isCenterDiagnostic = item.id == "ai_diagnostic"
                        val jcbYellow = Color(0xFFFFC400)
                        val jcbBlack = Color(0xFF0B0F17)
                        NavigationRailItem(
                            selected = item.isSelected,
                            onClick = item.onSelect,
                            icon = {
                                if (isCenterDiagnostic) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(
                                                brush = Brush.verticalGradient(
                                                    colors = listOf(Color(0xFFFFD54F), jcbYellow)
                                                )
                                            )
                                            .border(
                                                width = 1.dp,
                                                color = Color.White.copy(alpha = 0.8f),
                                                shape = CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = item.selectedIcon,
                                            contentDescription = label,
                                            tint = jcbBlack,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                } else {
                                    Icon(
                                        imageVector = if (item.isSelected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = label,
                                        tint = if (item.isSelected) activeBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            },
                            label = {
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    color = when {
                                        item.isSelected && isCenterDiagnostic -> if (isDark) jcbYellow else Color(0xFFB45309)
                                        item.isSelected -> activeBlue
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    fontWeight = if (item.isSelected || isCenterDiagnostic) FontWeight.SemiBold else FontWeight.Medium
                                )
                            },
                            modifier = Modifier.testTag("rail_nav_${item.id}")
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(1.dp)
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = if (isDark) 0.24f else 0.85f),
                                    TvaCyanLight.copy(alpha = if (isDark) 0.18f else 0.22f),
                                    Color.Transparent
                                )
                            )
                        )
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clipToBounds()
            ) {
                if (syncError != null) {
                    Surface(
                        color = tvaColors.dangerSoft,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = syncError ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                color = tvaColors.danger,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = viewModel::dismissSyncError) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Dismiss sync alert",
                                    tint = tvaColors.danger
                                )
                            }
                        }
                    }
                }
                if (netErrorMessage != null && currentDestination?.hasRoute<ServicesRoute>() == true) {
                    Surface(
                        color = tvaColors.dangerSoft,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = netErrorMessage ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                color = tvaColors.danger,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { networkViewModel?.clearMessages() }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Dismiss alert",
                                    tint = tvaColors.danger
                                )
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clipToBounds()
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = HomeRoute,
                        modifier = Modifier
                            .fillMaxSize()
                            .clipToBounds(),
                        enterTransition = { fadeIn(animationSpec = tween(160)) },
                        exitTransition = { fadeOut(animationSpec = tween(140)) },
                        popEnterTransition = { fadeIn(animationSpec = tween(160)) },
                        popExitTransition = { fadeOut(animationSpec = tween(140)) }
                    ) {
                        composable<HomeRoute> {
                            HomeScreen(
                                selectedLocation = activeLocationLabel,
                                onOpenLocationPicker = { showLocationDialog = true },
                                onOpenSosDialog = { showSosDialog = true },
                                onNavigateDiagnostics = { domain, mode, dtcCode ->
                                    navController.navigate(
                                        DiagnosticsRoute(
                                            initialDomain = domain,
                                            initialMode = mode,
                                            initialDtcCode = dtcCode
                                        )
                                    )
                                },
                                onNavigateParts = { category, query ->
                                    navController.navigate(
                                        SparePartsRoute(
                                            initialCategory = category,
                                            initialQuery = query
                                        )
                                    )
                                },
                                onNavigateServices = { tab, issue ->
                                    navController.navigate(
                                        ServicesRoute(
                                            initialTab = tab,
                                            prefillIssue = issue
                                        )
                                    )
                                },
                                onNavigateGarage = { section ->
                                    navController.navigate(GarageVaultRoute(initialSection = section))
                                },
                                onNavigatePhotoScan = {
                                    navController.navigate(PhotoScannerRoute)
                                },
                                onNavigateManuals = {
                                    navController.navigate(ManualsLibraryRoute)
                                },
                                onNavigateVideos = {
                                    navController.navigate(VideoLibraryRoute)
                                },
                                onBack = null,
                                onThemeClick = { showThemeDialog = true },
                                onSignOut = if (isSignedIn) { { showSignOutConfirmDialog = true } } else null,
                                onSignIn = if (!isSignedIn) onRequestSignIn else null,
                                liveLocationState = liveLocationState,
                                nearbyEngineers = nearbyEngineers,
                                nearbyProviders = nearbyProviders,
                                onRequestLiveLocation = requestLiveLocation,
                                onNavigateServicesWithFilter = { tab, providerFilter, issue ->
                                    navController.navigate(
                                        ServicesRoute(
                                            initialTab = tab,
                                            prefillIssue = issue,
                                            initialProviderFilter = providerFilter
                                        )
                                    )
                                },
                                onNavigateEngineerOnboarding = {
                                    navController.navigate(EngineerOnboardingRoute)
                                },
                                onNavigateAnalytics = {
                                    navController.navigate(AnalyticsTrendsRoute)
                                },
                                onNavigateWarningLights = {
                                    navController.navigate(WarningLightsRoute)
                                },
                                onNavigateVehicleSensors = {
                                    navController.navigate(VehicleSensorCatalogRoute)
                                },
                                onNavigateExpenseManager = {
                                    navController.navigate(VehicleExpenseRoute)
                                },
                                onNavigateVehicleKnowledge = { categoryId, folderId ->
                                    navController.navigate(
                                        VehicleKnowledgeRoute(
                                            initialCategory = categoryId,
                                            initialFolder = folderId
                                        )
                                    )
                                },
                                onNavigateManufacturers = { brandId ->
                                    navController.navigate(ManufacturerHubRoute(initialBrandId = brandId))
                                },
                                onNavigateGlobalKnowledgeSearch = { query ->
                                    navController.navigate(GlobalKnowledgeSearchRoute(initialQuery = query))
                                },
                                onNavigateKnowledgeAdmin = {
                                    navController.navigate(KnowledgeAdminRoute)
                                },
                                onNavigateVehicleDashboard = {
                                    navController.navigate(VehicleDashboardRoute)
                                },
                                onOpenEvCarAnalyzer = { tab, query ->
                                    navController.navigate(EvCarAnalyzerRoute(initialTab = tab, initialQuery = query))
                                },
                                onOpenCarService = {
                                    navController.navigate(CarServiceRoute)
                                },
                                onOpenJcbService = {
                                    navController.navigate(JcbServiceRoute)
                                },
                                onOpenBikeService = {
                                    navController.navigate(BikeServiceRoute)
                                },
                                onOpenPartsServiceGuide = { vehicleType ->
                                    navController.navigate(PartsServiceGuideRoute(initialVehicleType = vehicleType))
                                },
                                accountInitials = computeAccountInitials(userProfile?.displayName),
                                isSignedIn = isSignedIn,
                                onOpenUserAccount = {
                                    navController.navigate(UserAccountRoute)
                                }
                            )
                        }

                        composable<DiagnosticsRoute> { entry ->
                            val route = entry.toRoute<DiagnosticsRoute>()
                            DiagnosticsHubScreen(
                                initialDomain = route.initialDomain,
                                initialMode = route.initialMode,
                                initialDtcCode = route.initialDtcCode,
                                repairOrders = repairOrders,
                                bookmarks = bookmarks,
                                dtcAiState = dtcAiState,
                                onExplainDtc = viewModel::generateDtcExplanation,
                                onResetAiState = viewModel::resetDtcAiExplanation,
                                onSaveRepairOrder = viewModel::saveRepairOrder,
                                onResolveOrder = viewModel::resolveRepairOrder,
                                onDeleteOrder = viewModel::deleteRepairOrder,
                                onToggleBookmark = viewModel::toggleBookmark,
                                onNavigateParts = { oemQuery ->
                                    navController.navigate(
                                        SparePartsRoute(initialCategory = "ALL", initialQuery = oemQuery)
                                    )
                                },
                                onRequestMechanic = { issueText ->
                                    navController.navigate(
                                        ServicesRoute(initialTab = "ENGINEERS", prefillIssue = issueText)
                                    )
                                },
                                onNavigatePhotoScan = {
                                    navController.navigate(PhotoScannerRoute)
                                },
                                dtcTranslationState = dtcTranslationState,
                                onTranslateDtc = viewModel::translateDtcRecord,
                                onThemeClick = { showThemeDialog = true },
                                onOpenEvCarAnalyzer = { tab, query ->
                                    navController.navigate(EvCarAnalyzerRoute(initialTab = tab, initialQuery = query))
                                }
                            )
                        }

                        composable<SparePartsRoute> { entry ->
                            val route = entry.toRoute<SparePartsRoute>()
                            SparePartsScreen(
                                initialCategory = route.initialCategory,
                                initialQuery = route.initialQuery,
                                onThemeClick = { showThemeDialog = true },
                                selectedLocationLabel = activeLocationLabel,
                                nearbySpareShops = nearbyProviders.filter {
                                    it.providerType == NearbyProviderType.SPARE_PARTS
                                }
                            )
                        }

                        composable<ServicesRoute> { entry ->
                            val route = entry.toRoute<ServicesRoute>()
                            ServicesScreen(
                                initialTab = route.initialTab,
                                prefillIssue = route.prefillIssue,
                                selectedLocationHub = activeLocationLabel,
                                bookings = serviceBookings,
                                onCreateBooking = viewModel::createServiceBooking,
                                onDeleteBooking = viewModel::deleteBooking,
                                mapsLookupState = mapsLookupState,
                                onSearchMapsGrounding = viewModel::searchNearbyMapsGrounding,
                                onClearMapsGrounding = viewModel::clearMapsGrounding,
                                onThemeClick = { showThemeDialog = true },
                                liveLocationState = liveLocationState,
                                nearbyEngineers = nearbyEngineers,
                                nearbyProviders = nearbyProviders,
                                onRequestLiveLocation = requestLiveLocation,
                                onOpenLocationPicker = { showLocationDialog = true },
                                initialProviderFilter = route.initialProviderFilter,
                                networkStreamState = if (networkViewModel != null) netPublishedPros else null,
                                networkFilteredPros = netFilteredPros,
                                networkFilters = netFilters,
                                networkCatalog = netCatalog,
                                unreadNetworkNotificationsCount = netUnreadCount,
                                hasMyProProfile = netMyProfile != null,
                                isAdminUser = networkViewModel?.isAdminUser == true,
                                onUpdateNetworkFilters = { transform -> networkViewModel?.updateFilters(transform) },
                                onClearNetworkFilters = { networkViewModel?.clearFilters() },
                                onOpenProPortal = { navController.navigate(EngineerOnboardingRoute) },
                                onOpenRequestsAndAlerts = { navController.navigate(SupportRequestsRoute()) },
                                onOpenNetworkAdmin = { navController.navigate(NetworkAdminRoute) },
                                onOpenProProfile = { pro -> navController.navigate(ProfessionalProfileRoute(pro.uid)) },
                                onContactNetworkPro = { pro ->
                                    networkViewModel?.revealConsentedPhone(pro.uid) { phone ->
                                        dialPhoneNumber(context, phone)
                                    }
                                },
                                onSendNetworkRequest = { pro ->
                                    navController.navigate(SupportRequestsRoute(pro.uid))
                                }
                            )
                        }

                        composable<GarageVaultRoute> { entry ->
                            val route = entry.toRoute<GarageVaultRoute>()
                            GarageVaultScreen(
                                initialSection = route.initialSection,
                                userProfile = userProfile,
                                onUpdateProfile = viewModel::updateUserProfile,
                                documents = documents,
                                maintenanceLogs = maintenanceLogs,
                                expenses = expenses,
                                onAddDocument = viewModel::addDocument,
                                onDeleteDocument = viewModel::deleteDocument,
                                onAddMaintenance = viewModel::addMaintenanceReminder,
                                onToggleMaintenance = viewModel::toggleMaintenanceComplete,
                                onDeleteMaintenance = viewModel::deleteMaintenance,
                                onAddExpense = viewModel::addExpense,
                                onDeleteExpense = viewModel::deleteExpense,
                                onThemeClick = { showThemeDialog = true },
                                onSignOut = if (isSignedIn) { { showSignOutConfirmDialog = true } } else null,
                                onSignIn = if (!isSignedIn) onRequestSignIn else null,
                                onOpenFullExpenseManager = { navController.navigate(VehicleExpenseRoute) },
                                userId = userId,
                                vehicles = vehicles,
                                filteredDocuments = filteredVaultDocuments,
                                vaultMetrics = vaultMetrics,
                                vaultFolders = vaultFolders,
                                vaultLogs = vaultLogs,
                                vaultReminderPrefs = vaultReminderPrefs,
                                vaultSearchFilter = vaultSearchFilter,
                                vaultUploadState = vaultUploadState,
                                vaultAiExtractionState = vaultAiExtractionState,
                                vaultReminderAlerts = vaultReminderAlerts,
                                vaultActionMessage = vaultActionMessage,
                                onUpdateVaultFilter = viewModel::updateVaultSearchFilter,
                                onResetVaultFilters = viewModel::resetVaultFilters,
                                onDismissVaultMessage = viewModel::dismissVaultActionMessage,
                                onPostVaultMessage = viewModel::postVaultMessage,
                                onResetVaultUploadState = viewModel::resetVaultUploadState,
                                onSaveVaultDocument = { doc, isRep -> viewModel.saveOrUpdateVaultDocument(doc, isRep) },
                                onToggleDocumentFavourite = viewModel::toggleDocumentFavourite,
                                onMoveDocumentToTrash = viewModel::moveDocumentToTrash,
                                onRestoreDocumentFromTrash = viewModel::restoreDocumentFromTrash,
                                onPermanentlyDeleteDocument = viewModel::permanentlyDeleteDocument,
                                onSaveVehicleProfile = { veh -> viewModel.saveOrUpdateVehicle(veh) },
                                onRemoveVehicleKeepDocuments = viewModel::removeVehicleKeepDocuments,
                                onSaveVaultFolder = { fld -> viewModel.saveOrUpdateVaultFolder(fld) },
                                onDeleteVaultFolder = viewModel::deleteVaultFolder,
                                onSaveVaultReminderPrefs = viewModel::saveVaultReminderPrefs,
                                onLogVaultActivity = viewModel::logVaultActivity,
                                onExtractDocumentAi = viewModel::extractDocumentMetadataWithGemini,
                                onClearDocumentAi = viewModel::clearVaultAiExtraction
                            )
                        }

                        composable<PhotoScannerRoute> {
                            PhotoScannerScreen(
                                photoScanState = photoScanState,
                                bookmarks = bookmarks,
                                onAnalyzeEngineScan = viewModel::analyzeEngineScan,
                                onClearScan = viewModel::clearVisionScan,
                                onToggleBookmark = viewModel::toggleBookmark,
                                onSaveRepairOrder = viewModel::saveRepairOrder,
                                onOpenDtc = { dtcCode ->
                                    navController.navigate(
                                        DiagnosticsRoute(
                                            initialDomain = "ALL",
                                            initialMode = "DTC",
                                            initialDtcCode = dtcCode
                                        )
                                    )
                                },
                                onFindPart = { partQuery ->
                                    navController.navigate(
                                        SparePartsRoute(
                                            initialCategory = "ALL",
                                            initialQuery = partQuery
                                        )
                                    )
                                },
                                onBack = { navigateBackOrHome() },
                                onThemeClick = { showThemeDialog = true },
                                visionScanState = visionScanState,
                                visionFollowUpTurns = visionFollowUpTurns,
                                isVisionFollowUpLoading = isVisionFollowUpLoading,
                                visionFollowUpError = visionFollowUpError,
                                visionActionMessage = visionActionMessage,
                                visionScanHistory = visionScanHistory,
                                onStartVisionScan = viewModel::startVisionScan,
                                onCancelVisionScan = viewModel::cancelVisionScan,
                                onAskVisionFollowUp = viewModel::askVisionFollowUp,
                                onRetryVisionFollowUp = viewModel::retryLastVisionFollowUp,
                                onSaveVisionScan = viewModel::saveCurrentVisionScan,
                                onOpenSavedVisionScan = viewModel::openSavedVisionScan,
                                onUpdateSavedScanNotes = viewModel::updateSavedVisionScanNotes,
                                onDeleteSavedVisionScan = viewModel::deleteSavedVisionScan,
                                onDismissVisionMessage = viewModel::dismissVisionActionMessage
                            )
                        }

                        composable<ManualsLibraryRoute> {
                            ManualsLibraryScreen(
                                bookmarks = bookmarks,
                                onToggleBookmark = viewModel::toggleBookmark,
                                onBack = { navigateBackOrHome() },
                                onThemeClick = { showThemeDialog = true }
                            )
                        }

                        composable<VideoLibraryRoute> {
                            VideoLibraryScreen(
                                onBack = { navigateBackOrHome() },
                                onThemeClick = { showThemeDialog = true }
                            )
                        }

                        composable<VehicleSensorCatalogRoute> {
                            VehicleSensorCatalogScreen(
                                onBack = { navigateBackOrHome() },
                                onOpenSensorDetail = { sensorId ->
                                    navController.navigate(VehicleSensorDetailRoute(sensorId = sensorId))
                                }
                            )
                        }

                        composable<VehicleSensorDetailRoute> { entry ->
                            val route = entry.toRoute<VehicleSensorDetailRoute>()
                            VehicleSensorDetailScreen(
                                sensorId = route.sensorId,
                                onBack = { navigateBackOrHome() }
                            )
                        }

                        composable<EngineerOnboardingRoute> {
                            EngineerOnboardingScreen(
                                defaultZone = activeLocationLabel,
                                onBack = { navigateBackOrHome() },
                                onThemeClick = { showThemeDialog = true },
                                isSignedIn = isSignedIn,
                                myProfile = netMyProfile,
                                myPrivateDetails = netMyPrivateDetails,
                                incomingRequests = netIncomingRequests,
                                catalog = netCatalog,
                                liveLocationState = liveLocationState,
                                isSaving = netIsSavingProfile,
                                isUploadingPhoto = netIsUploadingPhoto,
                                actionMessage = netActionMessage,
                                errorMessage = netErrorMessage,
                                onRequestLiveLocation = requestLiveLocation,
                                onUploadPhoto = { uri, onReady -> networkViewModel?.uploadProfilePhoto(uri, onReady) },
                                onSaveOrPublish = { draft, publishNow ->
                                    networkViewModel?.saveOrPublishProfile(draft, publishNow)
                                },
                                onUpdateDashboardControls = { avail, paused, radius, locVis, phoneVis, lat, lon ->
                                    networkViewModel?.updateDashboardControls(avail, paused, radius, locVis, phoneVis, lat, lon)
                                },
                                onUpdateRequestStatus = { req, status, note ->
                                    networkViewModel?.updateSupportRequestStatus(req, status, note)
                                },
                                onRequestAuth = { reason -> networkViewModel?.requestAuthPrompt(reason) },
                                onClearMessages = { networkViewModel?.clearMessages() }
                            )
                        }

                        composable<AnalyticsTrendsRoute> {
                            AnalyticsTrendsScreen(
                                repairOrders = repairOrders,
                                onOpenDtc = { domain, dtcCode ->
                                    navController.navigate(
                                        DiagnosticsRoute(
                                            initialDomain = domain,
                                            initialMode = "DTC",
                                            initialDtcCode = dtcCode
                                        )
                                    )
                                },
                                onBack = { navigateBackOrHome() },
                                onThemeClick = { showThemeDialog = true }
                            )
                        }

                        composable<WarningLightsRoute> {
                            WarningLightsScreen(
                                onBack = { navigateBackOrHome() }
                            )
                        }

                        composable<VehicleExpenseRoute> {
                            VehicleExpenseManagerScreen(
                                vehicles = vehicles,
                                fuelEntries = fuelEntries,
                                expenses = expenses,
                                expenseReports = expenseReports,
                                onSaveVehicle = viewModel::saveOrUpdateVehicle,
                                onDeleteVehicle = viewModel::deleteVehicle,
                                onSaveFuelEntry = viewModel::saveOrUpdateFuelEntry,
                                onDeleteFuelEntry = viewModel::deleteFuelEntry,
                                onSaveExpense = viewModel::saveOrUpdateManagedExpense,
                                onDeleteExpense = viewModel::deleteExpense,
                                onRecordGeneratedReport = viewModel::recordGeneratedReport,
                                onBack = { navigateBackOrHome() },
                                onThemeClick = { showThemeDialog = true },
                                onSignOut = if (isSignedIn) { { showSignOutConfirmDialog = true } } else null,
                                onSignIn = if (!isSignedIn) onRequestSignIn else null,
                                expenseBudgets = expenseBudgets,
                                customCategories = customTransactionCategories,
                                onSaveBudget = { viewModel.saveOrUpdateExpenseBudget(it) },
                                onDeleteBudget = viewModel::deleteExpenseBudget,
                                onAddCustomCategory = viewModel::addCustomTransactionCategory
                            )
                        }

                        composable<VehicleKnowledgeRoute> { entry ->
                            val route = entry.toRoute<VehicleKnowledgeRoute>()
                            VehicleKnowledgeScreen(
                                snapshot = knowledgeSnapshot,
                                initialCategoryId = route.initialCategory,
                                initialFolderId = route.initialFolder,
                                initialBrandId = route.initialBrandId,
                                initialQuery = route.initialQuery,
                                onBack = { navigateBackOrHome() },
                                onOpenBrands = { navController.navigate(ManufacturerHubRoute()) },
                                onOpenGlobalSearch = { q ->
                                    navController.navigate(
                                        GlobalKnowledgeSearchRoute(
                                            initialQuery = q,
                                            initialCategory = route.initialCategory
                                        )
                                    )
                                },
                                onOpenAdmin = { navController.navigate(KnowledgeAdminRoute) },
                                onThemeClick = { showThemeDialog = true },
                                onOpenEvCarAnalyzer = { tab, query ->
                                    navController.navigate(EvCarAnalyzerRoute(initialTab = tab, initialQuery = query))
                                },
                                onOpenBikeService = {
                                    navController.navigate(BikeServiceRoute)
                                },
                                onOpenJcbService = {
                                    navController.navigate(JcbServiceRoute)
                                }
                            )
                        }

                        composable<ManufacturerHubRoute> { entry ->
                            val route = entry.toRoute<ManufacturerHubRoute>()
                            ManufacturerCatalogScreen(
                                snapshot = knowledgeSnapshot,
                                initialBrandId = route.initialBrandId,
                                onBack = { navigateBackOrHome() },
                                onOpenVehicleFolder = { catId, folderId, brandId ->
                                    navController.navigate(
                                        VehicleKnowledgeRoute(
                                            initialCategory = catId,
                                            initialFolder = folderId,
                                            initialBrandId = brandId
                                        )
                                    )
                                },
                                onThemeClick = { showThemeDialog = true },
                                onOpenEvCarAnalyzer = { tab, query ->
                                    navController.navigate(EvCarAnalyzerRoute(initialTab = tab, initialQuery = query))
                                }
                            )
                        }

                        composable<GlobalKnowledgeSearchRoute> { entry ->
                            val route = entry.toRoute<GlobalKnowledgeSearchRoute>()
                            GlobalKnowledgeSearchScreen(
                                snapshot = knowledgeSnapshot,
                                initialQuery = route.initialQuery,
                                initialCategory = route.initialCategory,
                                searchResultProvider = viewModel::searchKnowledgeGlobal,
                                aiUiState = knowledgeAiState,
                                onAskAiAssistant = viewModel::askKnowledgeAiAssistant,
                                onOpenBrandDetail = { brandId ->
                                    navController.navigate(ManufacturerHubRoute(initialBrandId = brandId))
                                },
                                onBack = { navigateBackOrHome() },
                                onThemeClick = { showThemeDialog = true }
                            )
                        }

                        composable<VehicleDashboardRoute> {
                            VehicleCategoryDashboardScreen(
                                widthSizeClass = widthSizeClass,
                                selectedLocation = activeLocationLabel,
                                snapshot = knowledgeSnapshot,
                                onBack = { navigateBackOrHome() },
                                onOpenLocationPicker = { showLocationDialog = true },
                                onOpenSosDialog = { showSosDialog = true },
                                onThemeClick = { showThemeDialog = true },
                                onNavigateVehicleKnowledge = { catId, folderId, q ->
                                    navController.navigate(
                                        VehicleKnowledgeRoute(
                                            initialCategory = catId,
                                            initialFolder = folderId,
                                            initialQuery = q
                                        )
                                    )
                                },
                                onNavigateGlobalSearch = { q, catId ->
                                    navController.navigate(
                                        GlobalKnowledgeSearchRoute(
                                            initialQuery = q,
                                            initialCategory = catId
                                        )
                                    )
                                },
                                onNavigateManuals = { navController.navigate(ManualsLibraryRoute) },
                                onNavigateWarningLights = { navController.navigate(WarningLightsRoute) },
                                onNavigatePhotoScan = { navController.navigate(PhotoScannerRoute) },
                                onOpenEvCarAnalyzer = { tab, query ->
                                    navController.navigate(EvCarAnalyzerRoute(initialTab = tab, initialQuery = query))
                                }
                            )
                        }

                        composable<EvCarAnalyzerRoute> { entry ->
                            val route = entry.toRoute<EvCarAnalyzerRoute>()
                            EvCarAnalyzerScreen(
                                initialTab = route.initialTab,
                                initialQuery = route.initialQuery,
                                onBack = { navigateBackOrHome() },
                                onThemeClick = { showThemeDialog = true }
                            )
                        }

                        composable<CarServiceRoute> {
                            CarServiceScreen(
                                onBack = { navigateBackOrHome() },
                                onOpenCarDiagnostics = {
                                    navController.navigate(
                                        DiagnosticsRoute(initialDomain = "CAR", initialMode = "DTC")
                                    )
                                },
                                onOpenEvAnalyzer = { tab, query ->
                                    navController.navigate(EvCarAnalyzerRoute(initialTab = tab, initialQuery = query))
                                },
                                onOpenCarKnowledge = { folderId ->
                                    navController.navigate(
                                        VehicleKnowledgeRoute(initialCategory = "CAR", initialFolder = folderId)
                                    )
                                },
                                onOpenWarningLights = {
                                    navController.navigate(WarningLightsRoute)
                                },
                                onOpenCarParts = {
                                    navController.navigate(
                                        SparePartsRoute(initialCategory = "ALL", initialQuery = "Car")
                                    )
                                },
                                onBookCarMechanic = {
                                    navController.navigate(
                                        ServicesRoute(
                                            initialTab = "ENGINEERS",
                                            prefillIssue = "Car Service & Periodic Inspection"
                                        )
                                    )
                                },
                                onOpenExpenseManager = {
                                    navController.navigate(VehicleExpenseRoute)
                                },
                                onThemeClick = { showThemeDialog = true }
                            )
                        }

                        composable<JcbServiceRoute> {
                            JcbServiceScreen(
                                onBack = { navigateBackOrHome() },
                                onOpenJcbDiagnostics = {
                                    navController.navigate(
                                        DiagnosticsRoute(initialDomain = "JCB", initialMode = "DTC")
                                    )
                                },
                                onOpenJcbWizard = {
                                    navController.navigate(
                                        DiagnosticsRoute(initialDomain = "JCB", initialMode = "WIZARD")
                                    )
                                },
                                onOpenJcbKnowledge = { folderId ->
                                    navController.navigate(
                                        VehicleKnowledgeRoute(initialCategory = "JCB", initialFolder = folderId)
                                    )
                                },
                                onOpenJcbParts = {
                                    navController.navigate(
                                        SparePartsRoute(initialCategory = "JCB", initialQuery = "")
                                    )
                                },
                                onBookJcbMechanic = {
                                    navController.navigate(
                                        ServicesRoute(
                                            initialTab = "ENGINEERS",
                                            prefillIssue = "JCB Service, Hydraulics & Stage V Inspection"
                                        )
                                    )
                                },
                                onOpenExpenseManager = {
                                    navController.navigate(VehicleExpenseRoute)
                                },
                                onThemeClick = { showThemeDialog = true }
                            )
                        }

                        composable<BikeServiceRoute> {
                            BikeServiceScreen(
                                onBack = { navigateBackOrHome() },
                                onOpenBikeDiagnostics = {
                                    navController.navigate(
                                        VehicleKnowledgeRoute(initialCategory = "BIKE", initialFolder = "DTC")
                                    )
                                },
                                onOpenBikeWizard = {
                                    navController.navigate(
                                        DiagnosticsRoute(initialDomain = "CAR", initialMode = "WIZARD")
                                    )
                                },
                                onOpenBikeKnowledge = { folderId ->
                                    navController.navigate(
                                        VehicleKnowledgeRoute(initialCategory = "BIKE", initialFolder = folderId)
                                    )
                                },
                                onOpenBikeParts = {
                                    navController.navigate(
                                        VehicleKnowledgeRoute(initialCategory = "BIKE", initialFolder = "PARTS")
                                    )
                                },
                                onBookBikeMechanic = {
                                    navController.navigate(
                                        ServicesRoute(
                                            initialTab = "ENGINEERS",
                                            prefillIssue = "Bike Service, BS6 FI, ABS & EV 2W Inspection"
                                        )
                                    )
                                },
                                onOpenExpenseManager = {
                                    navController.navigate(VehicleExpenseRoute)
                                },
                                onThemeClick = { showThemeDialog = true }
                            )
                        }

                        composable<PartsServiceGuideRoute> { entry ->
                            val route = entry.toRoute<PartsServiceGuideRoute>()
                            PartsServiceGuideScreen(
                                initialVehicleType = route.initialVehicleType,
                                onBack = { navigateBackOrHome() },
                                onOpenDtcCodes = { vehicle, part ->
                                    navController.navigate(
                                        DiagnosticsRoute(
                                            initialDomain = vehicle.diagnosticsDomain,
                                            initialMode = "DTC",
                                            initialDtcCode = part.dtcQueryFor(vehicle)
                                        )
                                    )
                                },
                                onOpenSpareParts = { vehicle, part ->
                                    navController.navigate(
                                        VehicleKnowledgeRoute(
                                            initialCategory = vehicle.knowledgeCategoryId,
                                            initialFolder = "PARTS",
                                            initialQuery = part.sparePartQuery
                                        )
                                    )
                                }
                            )
                        }

                        composable<KnowledgeAdminRoute> {
                            KnowledgeAdminScreen(
                                snapshot = knowledgeSnapshot,
                                onVerifyPin = viewModel::verifyKnowledgeAdminPin,
                                onUpsertDtc = viewModel::upsertKnowledgeDtc,
                                onUpsertPart = viewModel::upsertKnowledgePart,
                                onUpsertSymbol = viewModel::upsertKnowledgeSymbol,
                                onUpsertDrawing = viewModel::upsertKnowledgeDrawing,
                                onUpsertBrand = viewModel::upsertKnowledgeBrand,
                                onUpsertModel = viewModel::upsertKnowledgeModel,
                                onDeleteRecord = viewModel::deleteKnowledgeRecord,
                                onParseImportUri = { uri, entityType, cat ->
                                    viewModel.parseKnowledgeImportUri(context, uri, entityType, cat)
                                },
                                onCommitImportDraft = viewModel::commitKnowledgeImportDraft,
                                onExportJson = viewModel::exportKnowledgeJson,
                                onExportCsv = viewModel::exportKnowledgeCsv,
                                onBack = { navigateBackOrHome() },
                                onThemeClick = { showThemeDialog = true },
                                onOpenNetworkAdmin = { navController.navigate(NetworkAdminRoute) }
                            )
                        }

                        composable<ProfessionalProfileRoute> { entry ->
                            val route = entry.toRoute<ProfessionalProfileRoute>()
                            LaunchedEffect(route.professionalId) {
                                networkViewModel?.openProfessionalProfile(route.professionalId)
                            }
                            val targetProfile = remember(route.professionalId, netPublishedPros, netMyProfile, netAdminPros) {
                                val fromPublished = (netPublishedPros as? NetworkStreamState.Success)
                                    ?.data
                                    ?.firstOrNull { it.uid == route.professionalId || it.id == route.professionalId }
                                fromPublished
                                    ?: netMyProfile?.takeIf { it.uid == route.professionalId || it.id == route.professionalId }
                                    ?: netAdminPros.firstOrNull { it.uid == route.professionalId || it.id == route.professionalId }
                            }
                            ProfessionalProfileScreen(
                                profile = targetProfile,
                                reviews = netSelectedReviews,
                                revealedPhone = netConsentedPhones[route.professionalId],
                                currentUserId = userId,
                                isSignedIn = isSignedIn,
                                errorMessage = netErrorMessage,
                                onBack = { navigateBackOrHome() },
                                onEditOwnProfile = { navController.navigate(EngineerOnboardingRoute) },
                                onRevealAndCall = { proUid ->
                                    networkViewModel?.revealConsentedPhone(proUid) { phone ->
                                        dialPhoneNumber(context, phone)
                                    }
                                },
                                onSendSupportRequest = { pro ->
                                    navController.navigate(SupportRequestsRoute(pro.uid))
                                },
                                onReportTarget = { targetType, targetId, proUid, reason, details ->
                                    networkViewModel?.submitModerationReport(targetType, targetId, proUid, reason, details) {}
                                },
                                onThemeClick = { showThemeDialog = true }
                            )
                        }

                        composable<SupportRequestsRoute> { entry ->
                            val route = entry.toRoute<SupportRequestsRoute>()
                            val targetPro = remember(route.initialProfessionalId, netPublishedPros, netAdminPros) {
                                if (route.initialProfessionalId.isBlank()) null
                                else ((netPublishedPros as? NetworkStreamState.Success)?.data.orEmpty() + netAdminPros)
                                    .firstOrNull { it.uid == route.initialProfessionalId || it.id == route.initialProfessionalId }
                            }
                            SupportRequestsAndNotificationsScreen(
                                targetProfessional = targetPro,
                                catalog = netCatalog,
                                liveLocationState = liveLocationState,
                                defaultLocationLabel = activeLocationLabel,
                                mySentRequests = netMySentRequests,
                                incomingRequests = netIncomingRequests,
                                notifications = netNotifications,
                                currentUserId = userId,
                                isSignedIn = isSignedIn,
                                defaultUserName = userProfile?.displayName.orEmpty(),
                                defaultUserPhone = userProfile?.phoneNumber.orEmpty(),
                                isSubmitting = netIsSubmittingRequest,
                                actionMessage = netActionMessage,
                                errorMessage = netErrorMessage,
                                onCreateSupportRequest = { input, uris, onDone ->
                                    networkViewModel?.createSupportRequest(input, uris) { onDone() }
                                },
                                onUpdateRequestStatus = { req, status, note ->
                                    networkViewModel?.updateSupportRequestStatus(req, status, note)
                                },
                                onSubmitReview = { req, overall, qual, qualNote, beh, behNote, tech, techNote, written, onDone ->
                                    networkViewModel?.submitVerifiedReview(
                                        request = req,
                                        overallRating = overall,
                                        serviceQualityRating = qual,
                                        serviceQualityFeedback = qualNote,
                                        behaviourRating = beh,
                                        behaviourFeedback = behNote,
                                        technicalKnowledgeRating = tech,
                                        technicalKnowledgeFeedback = techNote,
                                        writtenReview = written,
                                        onSuccess = onDone
                                    )
                                },
                                onMarkNotificationRead = { id -> networkViewModel?.markNotificationRead(id) },
                                onClearMessages = { networkViewModel?.clearMessages() },
                                onRequestAuth = { reason -> networkViewModel?.requestAuthPrompt(reason) },
                                onBack = { navigateBackOrHome() },
                                onThemeClick = { showThemeDialog = true }
                            )
                        }

                        composable<NetworkAdminRoute> {
                            NetworkAdminScreen(
                                isAdminUser = networkViewModel?.isAdminUser == true,
                                professionals = netAdminPros,
                                reports = netAdminReports,
                                catalog = netCatalog,
                                actionMessage = netActionMessage,
                                errorMessage = netErrorMessage,
                                onRequestAdminSignIn = {
                                    networkViewModel?.requestAuthPrompt(
                                        "Sign in with verified admin Gmail (${MechanicNetworkCatalog.ADMIN_EMAIL}) to moderate the Mechanic & Engineer Network."
                                    )
                                },
                                onUpdateProfessional = { proId, verStatus, docsOk, acctStatus, flags ->
                                    networkViewModel?.adminUpdateProfessional(proId, verStatus, docsOk, acctStatus, flags)
                                },
                                onResolveReport = { report, status, note, hideReview ->
                                    networkViewModel?.adminResolveReport(report, status, note, hideReview)
                                },
                                onAddCatalogItem = { isBrand, item ->
                                    networkViewModel?.adminAddCatalogItem(isBrand, item)
                                },
                                onRemoveCatalogItem = { isBrand, item ->
                                    networkViewModel?.adminRemoveCatalogItem(isBrand, item)
                                },
                                onClearMessages = { networkViewModel?.clearMessages() },
                                onBack = { navigateBackOrHome() },
                                onThemeClick = { showThemeDialog = true }
                            )
                        }

                        composable<Vehicle3dDisassemblyRoute> {
                            Vehicle3dDisassemblyScreen(
                                onBack = { navigateBackOrHome() },
                                onThemeClick = { showThemeDialog = true },
                                onSignOut = if (isSignedIn) { { showSignOutConfirmDialog = true } } else null,
                                onSignIn = if (!isSignedIn) onRequestSignIn else null
                            )
                        }

                        composable<OfflineSyncRoute> {
                            OfflineSyncDashboardScreen(
                                onBack = { navigateBackOrHome() },
                                onThemeClick = { showThemeDialog = true },
                                onSignOut = if (isSignedIn) { { showSignOutConfirmDialog = true } } else null,
                                onSignIn = if (!isSignedIn) onRequestSignIn else null
                            )
                        }

                        composable<TechnicalLibraryRoute> {
                            TechnicalLibraryCacheScreen(
                                onBack = { navigateBackOrHome() },
                                onThemeClick = { showThemeDialog = true },
                                onSignOut = if (isSignedIn) { { showSignOutConfirmDialog = true } } else null,
                                onSignIn = if (!isSignedIn) onRequestSignIn else null
                            )
                        }

                        composable<ReportExportRoute> {
                            LocalReportExportCenterScreen(
                                vehicles = vehicles,
                                expenses = expenses,
                                fuelEntries = fuelEntries,
                                maintenanceLogs = maintenanceLogs,
                                repairOrders = repairOrders,
                                onBack = { navigateBackOrHome() },
                                onThemeClick = { showThemeDialog = true },
                                onSignOut = if (isSignedIn) { { showSignOutConfirmDialog = true } } else null,
                                onSignIn = if (!isSignedIn) onRequestSignIn else null
                            )
                        }

                        composable<RepairEstimateRoute> {
                            RepairEstimateScreen(
                                onBack = { navigateBackOrHome() },
                                onThemeClick = { showThemeDialog = true },
                                onSignOut = if (isSignedIn) { { showSignOutConfirmDialog = true } } else null,
                                onSignIn = if (!isSignedIn) onRequestSignIn else null
                            )
                        }

                        composable<ServiceBookingRoute> {
                            ServiceBookingCalendarScreen(
                                onBack = { navigateBackOrHome() },
                                onThemeClick = { showThemeDialog = true },
                                onSignOut = if (isSignedIn) { { showSignOutConfirmDialog = true } } else null,
                                onSignIn = if (!isSignedIn) onRequestSignIn else null
                            )
                        }

                        composable<UserAccountRoute> {

                            UserAccountScreen(
                                userProfile = userProfile,
                                isSignedIn = isSignedIn,
                                activeLocationLabel = activeLocationLabel,
                                vehicles = vehicles,
                                repairOrders = repairOrders,
                                documents = documents,
                                expenses = expenses,
                                maintenanceLogs = maintenanceLogs,
                                serviceBookings = serviceBookings,
                                bookmarks = bookmarks,
                                visionScanHistory = visionScanHistory,
                                myProfessionalProfile = netMyProfile,
                                onUpdateProfile = viewModel::updateUserProfile,
                                onOpenLocationPicker = { showLocationDialog = true },
                                onOpenThemePicker = { showThemeDialog = true },
                                onOpenVehicles = { navController.navigate(VehicleExpenseRoute) },
                                onOpenDiagnosticsRecords = {
                                    navController.navigate(DiagnosticsRoute(initialDomain = "ALL", initialMode = "RECORDS"))
                                },
                                onOpenDocLocker = {
                                    navController.navigate(GarageVaultRoute(initialSection = "DOCUMENTS"))
                                },
                                onOpenExpenses = { navController.navigate(VehicleExpenseRoute) },
                                onOpenBookings = {
                                    navController.navigate(ServicesRoute(initialTab = "HOME_REPAIRS"))
                                },
                                onOpenAiScanner = { navController.navigate(PhotoScannerRoute) },
                                onOpenMaintenance = {
                                    navController.navigate(GarageVaultRoute(initialSection = "MAINTENANCE"))
                                },
                                onOpenEngineerOnboarding = {
                                    navController.navigate(EngineerOnboardingRoute)
                                },
                                onSignIn = if (!isSignedIn) onRequestSignIn else null,
                                onSignOut = if (isSignedIn) { { showSignOutConfirmDialog = true } } else null,
                                onBack = { navigateBackOrHome() }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showLocationDialog) {
        LocationHubDialog(
            selectedHub = activeLocationLabel,
            onSelectHub = viewModel::selectLocationHub,
            onDismiss = { showLocationDialog = false },
            liveLocationState = liveLocationState,
            onRequestLiveLocation = requestLiveLocation
        )
    }

    if (showSosDialog) {
        SosEmergencyDialog(
            currentHub = activeLocationLabel,
            onDismiss = { showSosDialog = false },
            onDispatchSos = {
                navController.navigate(
                    ServicesRoute(
                        initialTab = "ENGINEERS",
                        prefillIssue = "URGENT SOS: Field breakdown recovery requested at $activeLocationLabel"
                    )
                )
            }
        )
    }

    if (showSignOutConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutConfirmDialog = false },
            title = {
                Text("Sign out of Tech Vehicle?")
            },
            text = {
                Text("You will be signed out securely and returned to the login screen. Your VD account ID, cloud-synced vehicles, documents, and diagnostic records remain safely saved.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSignOutConfirmDialog = false
                        onSignOut()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    modifier = Modifier.testTag("confirm_sign_out_button")
                ) {
                    Text("Sign Out")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showSignOutConfirmDialog = false }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showThemeDialog) {
        ThemeSelectionDialog(
            onDismiss = { showThemeDialog = false }
        )
    }

    if (netAuthPromptReason != null) {
        NetworkAuthGateDialog(
            reason = netAuthPromptReason.orEmpty(),
            onDismiss = { networkViewModel?.dismissAuthPrompt() },
            onAuthenticated = {
                networkViewModel?.dismissAuthPrompt()
                networkViewModel?.loadMyPrivateDetails()
            }
        )
    }

    if (isGlobalLoading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f))
                .clickable(enabled = false) {}
                .testTag("global_loading_indicator"),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 10.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 28.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(36.dp),
                        color = MaterialTheme.colorScheme.primary,
                        strokeWidth = 3.dp
                    )
                    Text(
                        text = "Synchronizing...",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        AppSettingsDrawer(
            isOpen = showSettingsDrawer,
            onClose = { showSettingsDrawer = false },
            isSignedIn = isSignedIn,
            userDisplayName = userProfile?.displayName,
            accountInitials = computeAccountInitials(userProfile?.displayName),
            onOpenProfile = {
                navController.navigate(UserAccountRoute)
            },
            onOpenThemeSettings = {
                showThemeDialog = true
            },
            onSignOut = if (isSignedIn) { { showSignOutConfirmDialog = true } } else null,
            onSignIn = if (!isSignedIn) onRequestSignIn else null
        )
    }
}
}
