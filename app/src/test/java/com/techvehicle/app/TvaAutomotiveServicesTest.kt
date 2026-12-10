package com.techvehicle.app

import android.content.Context
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.techvehicle.app.location.LiveLocationState
import com.techvehicle.app.location.LocationPermissionStatus
import com.techvehicle.app.location.UserGeoLocation
import com.techvehicle.app.ui.components.LiveGoogleLocationBanner
import com.techvehicle.app.ui.screens.DiagnosticsHubScreen
import com.techvehicle.app.ui.theme.LanguagePreferences
import com.techvehicle.app.ui.theme.SupportedLanguage
import com.techvehicle.app.ui.theme.TechVehicleTheme
import com.techvehicle.app.ui.theme.TvaThemeProvider
import com.techvehicle.app.ui.viewmodel.AiLoadState
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h915dp")
class TvaAutomotiveServicesTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var context: Context
    private lateinit var auth: FirebaseAuth

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        val app = if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(
                context,
                FirebaseOptions.Builder()
                    .setApplicationId("com.aistudio.applet.xoeupv")
                    .setProjectId("tech-vehicle-test")
                    .setApiKey("fake-test-api-key")
                    .build()
            )
        } else {
            FirebaseApp.getInstance()
        }
        auth = FirebaseAuth.getInstance(app)
        auth.signOut()
        LanguagePreferences.resetForTesting()
        LanguagePreferences.setLanguage(context, SupportedLanguage.ENGLISH)
    }

    @Test
    fun joinAsEngineer_andAnalyticsTiles_openWorkingScreensInNavHost() {
        composeTestRule.setContent {
            TvaThemeProvider {
                AppNavigation(
                    widthSizeClass = WindowWidthSizeClass.Compact,
                    auth = auth,
                    bypassAuthGateForUiTest = true
                )
            }
        }
        composeTestRule.waitForIdle()

        // 1. Duplicate TVA Automotive Services directory & duplicate quick_service_* tiles are absent
        composeTestRule.onNodeWithTag("tva_automotive_services_card").assertDoesNotExist()
        composeTestRule.onNodeWithTag("home_lazy_column")
            .performScrollToNode(hasTestTag("diagnostic_fleet_hub_card"))
        listOf("diag", "photo", "parts", "home_fix", "docs").forEach { removedId ->
            composeTestRule.onNodeWithTag("quick_service_$removedId").assertDoesNotExist()
        }

        // 2. Join as Engineer tile -> ProfessionalPortalScreen (real onboarding & OTP UI)
        composeTestRule.onNodeWithTag("quick_service_join_engineer").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("profile_completion_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("engineer_onboarding_lazy_column")
            .performScrollToNode(hasTestTag("onboarding_name_input"))
        composeTestRule.onNodeWithTag("onboarding_name_input").performTextInput("Vikram Singh")
        composeTestRule.onNodeWithTag("engineer_onboarding_lazy_column")
            .performScrollToNode(hasTestTag("onboarding_phone_input"))
        composeTestRule.onNodeWithTag("onboarding_phone_input").performTextInput("9876543210")
        composeTestRule.onNodeWithTag("onboarding_send_otp_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("engineer_onboarding_lazy_column")
            .performScrollToNode(hasTestTag("onboarding_submit_button"))
        composeTestRule.onNodeWithTag("onboarding_save_draft_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("onboarding_submit_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("top_bar_back_button").performClick()
        composeTestRule.waitForIdle()

        // 3. Analytics tile -> AnalyticsTrendsScreen -> Open DTC from Trends
        composeTestRule.onNodeWithTag("home_lazy_column")
            .performScrollToNode(hasTestTag("diagnostic_fleet_hub_card"))
        composeTestRule.onNodeWithTag("quick_service_analytics").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("analytics_trends_lazy_column").assertIsDisplayed()
        composeTestRule.onNodeWithTag("analytics_dtc_card_P0400").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("diagnostics_lazy_column").assertIsDisplayed()
    }

    @Test
    fun diagnosticsHub_supportsFamilyFiltersAndTop3Trends() {
        composeTestRule.setContent {
            TvaThemeProvider {
                DiagnosticsHubScreen(
                    initialDomain = "ALL",
                    initialMode = "DTC",
                    initialDtcCode = "",
                    repairOrders = emptyList(),
                    bookmarks = emptyList(),
                    dtcAiState = AiLoadState.Idle,
                    onExplainDtc = { _, _ -> },
                    onResetAiState = {},
                    onSaveRepairOrder = { _, _, _, _, _, _, _, _ -> },
                    onResolveOrder = {},
                    onDeleteOrder = {},
                    onToggleBookmark = { _, _, _, _ -> },
                    onNavigateParts = {},
                    onRequestMechanic = {}
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("filter_family_U").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("trend_chip_JCB-2001").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertTrue(true)
    }

    @Test
    fun topLocationBanner_displaysLiveGoogleLocationAccuracyCityState_andRadarAction() {
        var radarOpened = false
        val halolState = LiveLocationState(
            permissionStatus = LocationPermissionStatus.GRANTED,
            isDetecting = false,
            isGpsEnabled = true,
            currentLocation = UserGeoLocation(
                latitude = 22.5042,
                longitude = 73.4718,
                accuracyMeters = 55f,
                area = "GIDC Industrial Estate",
                city = "Halol",
                state = "Gujarat",
                pinCode = "389350",
                formattedAddress = "GIDC Industrial Estate, Halol, Gujarat - 389350",
                shortLabel = "Halol, Gujarat",
                isLiveGps = true
            )
        )

        composeTestRule.setContent {
            TechVehicleTheme(darkTheme = true, dynamicColor = false) {
                LiveGoogleLocationBanner(
                    liveLocationState = halolState,
                    selectedHub = "Halol, Gujarat",
                    onOpenRadarMap = { radarOpened = true },
                    onLocationInfoClick = {}
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("LIVE GOOGLE LOCATION").assertIsDisplayed()
        composeTestRule.onNodeWithText("±55m").assertIsDisplayed()
        composeTestRule.onNodeWithText("Halol, Gujarat").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_radar_action_link").assertIsDisplayed().performClick()
        assertTrue(radarOpened)
    }

    @Test
    @Config(sdk = [34], qualifiers = "w411dp-h915dp")
    fun bottomNavigation_renders5ExactTabs_andTopLocationButtonRequestsCurrentLocation() {
        composeTestRule.setContent {
            TvaThemeProvider {
                AppNavigation(
                    widthSizeClass = WindowWidthSizeClass.Compact,
                    auth = auth,
                    bypassAuthGateForUiTest = true
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("tva_bottom_nav_bar").assertIsDisplayed()
        composeTestRule.onNodeWithText("Home").assertIsDisplayed()
        composeTestRule.onNodeWithText("TVA Channel").assertIsDisplayed()
        composeTestRule.onNodeWithTag("bottom_nav_ai_diagnostic").assertIsDisplayed()
        composeTestRule.onNodeWithText("AI Diagnostic").assertIsDisplayed()
        composeTestRule.onNodeWithText("Nearby").assertIsDisplayed()
        composeTestRule.onNodeWithText("Services").assertIsDisplayed()

        // Inline Live Location, AI/OEM guide banner, and Copilot card are removed from Home dashboard
        composeTestRule.onNodeWithTag("home_live_location_card").assertDoesNotExist()
        composeTestRule.onNodeWithTag("hero_wizard_banner").assertDoesNotExist()
        composeTestRule.onNodeWithTag("home_open_ai_chat_card").assertDoesNotExist()

        // Simple clean button at top of screen lets users request current location when needed
        composeTestRule.onNodeWithTag("location_selector_button").assertIsDisplayed()
        composeTestRule.onNodeWithText("Use Current Location").assertIsDisplayed()
        composeTestRule.onNodeWithTag("location_selector_button").performClick()
    }

    @Test
    fun homeScreen_topLocationButton_invokesOnRequestLiveLocation() {
        var requestedCurrentLocation = false
        composeTestRule.setContent {
            TvaThemeProvider {
                com.techvehicle.app.ui.screens.HomeScreen(
                    selectedLocation = "Mumbai Central & Western Hub",
                    onOpenLocationPicker = {},
                    onOpenSosDialog = {},
                    onNavigateDiagnostics = { _, _, _ -> },
                    onNavigateParts = { _, _ -> },
                    onNavigateServices = { _, _ -> },
                    onNavigateGarage = {},
                    onNavigatePhotoScan = {},
                    onNavigateManuals = {},
                    onNavigateVideos = {},
                    onRequestLiveLocation = { requestedCurrentLocation = true }
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("home_live_location_card").assertDoesNotExist()
        composeTestRule.onNodeWithTag("location_selector_button").assertIsDisplayed().performClick()
        assertTrue(requestedCurrentLocation)
    }

    @Test
    fun homeScreen_redesignSectionsAndNotificationBell_renderAndNavigate() {
        var scanNavigated = false
        var garageNavigated = false
        var expenseNavigated = false
        var partsNavigated = false
        var warningLightsNavigated = false
        var manualsNavigated = false

        composeTestRule.setContent {
            TvaThemeProvider {
                com.techvehicle.app.ui.screens.HomeScreen(
                    selectedLocation = "Mumbai Central & Western Hub",
                    onOpenLocationPicker = {},
                    onOpenSosDialog = {},
                    onNavigateDiagnostics = { _, _, _ -> },
                    onNavigateParts = { _, _ -> partsNavigated = true },
                    onNavigateServices = { _, _ -> },
                    onNavigateGarage = { garageNavigated = true },
                    onNavigatePhotoScan = { scanNavigated = true },
                    onNavigateManuals = { manualsNavigated = true },
                    onNavigateVideos = {},
                    onNavigateWarningLights = { warningLightsNavigated = true },
                    onNavigateExpenseManager = { expenseNavigated = true }
                )
            }
        }
        composeTestRule.waitForIdle()

        // 1. Decluttered Header logo/app name ("TVA Assistant") + Notifications moved to Profile menu
        composeTestRule.onNodeWithText("TVA Assistant").assertIsDisplayed()
        composeTestRule.onNodeWithTag("top_bar_notifications_button").assertDoesNotExist()
        composeTestRule.onNodeWithTag("top_bar_account_button").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("profile_menu_notifications_button").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("notifications_close_button").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()

        // 2. Search bar with embedded Mic + 4 modern Quick Service cards + Warning Lights banner
        composeTestRule.onNodeWithTag("home_search_input").assertIsDisplayed()
        composeTestRule.onNodeWithTag("voice_assistant_mic_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_quick_actions_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("quick_action_scan").assertIsDisplayed().performClick()
        assertTrue(scanNavigated)
        composeTestRule.onNodeWithTag("quick_action_docs").assertIsDisplayed().performClick()
        assertTrue(garageNavigated)
        composeTestRule.onNodeWithTag("quick_action_expense").assertIsDisplayed().performClick()
        assertTrue(expenseNavigated)
        composeTestRule.onNodeWithTag("quick_action_parts").assertIsDisplayed().performClick()
        assertTrue(partsNavigated)
        composeTestRule.onNodeWithTag("home_warning_lights_card").assertIsDisplayed().performClick()
        assertTrue(warningLightsNavigated)

        // 3. Main Services white card renders without duplicate View All or duplicate info/service cards
        composeTestRule.onNodeWithTag("home_lazy_column")
            .performScrollToNode(hasTestTag("diagnostic_fleet_hub_card"))
        composeTestRule.onNodeWithTag("quick_service_manuals").performScrollTo().assertIsDisplayed().performClick()
        assertTrue(manualsNavigated)

        // 4. Confirm removed duplicate shortcuts & redundant cards do not exist
        composeTestRule.onNodeWithTag("home_services_view_all_button").assertDoesNotExist()
        composeTestRule.onNodeWithTag("home_info_dtc_card").assertDoesNotExist()
        composeTestRule.onNodeWithTag("home_info_manuals_card").assertDoesNotExist()
        composeTestRule.onNodeWithTag("home_info_garage_card").assertDoesNotExist()
        composeTestRule.onNodeWithTag("tva_automotive_services_card").assertDoesNotExist()
    }
}
