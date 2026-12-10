package com.techvehicle.app

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.techvehicle.app.data.ev.WindsorEvRepository
import com.techvehicle.app.data.knowledge.VehicleKnowledgeRepository
import com.techvehicle.app.ui.screens.BikeServiceScreen
import com.techvehicle.app.ui.screens.CarServiceScreen
import com.techvehicle.app.ui.screens.DiagnosticsHubScreen
import com.techvehicle.app.ui.screens.EvCarAnalyzerScreen
import com.techvehicle.app.ui.screens.HomeScreen
import com.techvehicle.app.ui.screens.JcbServiceScreen
import com.techvehicle.app.ui.screens.VehicleKnowledgeScreen
import com.techvehicle.app.ui.theme.LanguagePreferences
import com.techvehicle.app.ui.theme.SupportedLanguage
import com.techvehicle.app.ui.theme.TechVehicleTheme
import com.techvehicle.app.ui.viewmodel.AiLoadState
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h915dp")
class EvCarWindsorAnalyzerTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        LanguagePreferences.resetForTesting()
        LanguagePreferences.setLanguage(context, SupportedLanguage.ENGLISH)
    }

    @Test
    fun windsorEvDataset_parsesAll363Pages_324Connectors_fusesAndGrounds() {
        runBlocking {
        val dataset = WindsorEvRepository.loadDataset(context)

        assertEquals(363, dataset.pages.size)
        assertEquals(324, dataset.connectors.size)
        assertTrue("Expected >= 1800 parsed pins, got ${dataset.metadata.totalPinsCount}", dataset.metadata.totalPinsCount >= 1800)

        assertTrue(dataset.fusesAndRelays.any { it.reference == "F1UA" })
        assertTrue(dataset.fusesAndRelays.any { it.reference == "F6UA" && it.description.contains("VCU", ignoreCase = true) })
        assertTrue(dataset.fusesAndRelays.any { it.reference == "F1D" && it.description.contains("Blower", ignoreCase = true) })
        assertTrue(dataset.fusesAndRelays.any { it.reference == "F22D" })
        assertTrue(dataset.fusesAndRelays.any { it.reference == "KR73" && it.isRelay })

        assertTrue(dataset.grounds.any { it.code == "G101" })
        assertTrue(dataset.grounds.any { it.code == "G402" })
        assertTrue(dataset.sections.isNotEmpty())
        assertTrue(dataset.rpoVariants.isNotEmpty())
        }
    }

    @Test
    fun signalTracer_findsConnectedEcanPinsAcrossModules() {
        runBlocking {
        val dataset = WindsorEvRepository.loadDataset(context)
        val trace = WindsorEvRepository.traceSignal(dataset, "1461")

        assertTrue(trace.pinHits.isNotEmpty())
        assertTrue(
            "Expected BMS connector A4 on ECAN-H line 1461",
            trace.pinHits.any { it.connector.componentCode == "A4" && it.pin.lineNo == "1461" }
        )
        assertTrue(trace.matchingPages.isNotEmpty())
        }
    }

    @Test
    fun evCarAnalyzerScreen_rendersTabs_filtersConnectors_andOpensPinoutDialog() {
        val dataset = runBlocking { WindsorEvRepository.loadDataset(context) }
        val a4Connector = dataset.connectors.first { it.componentCode == "A4" }

        composeTestRule.setContent {
            TechVehicleTheme(darkTheme = false, dynamicColor = false) {
                EvCarAnalyzerScreen(
                    preloadedDataset = dataset,
                    onBack = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("ev_analyzer_lazy_column").assertIsDisplayed()
        composeTestRule.onNodeWithTag("ev_analyzer_search_input").performTextInput("A4")
        composeTestRule.waitForIdle()

        val cardTag = "ev_connector_card_${a4Connector.id}"
        composeTestRule.onNodeWithTag("ev_analyzer_lazy_column")
            .performScrollToNode(hasTestTag(cardTag))
        composeTestRule.onNodeWithTag(cardTag).performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("ev_connector_pinout_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("close_ev_pinout_dialog").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("ev_tab_FUSES").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("ev_tab_TRACE").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("ev_trace_summary_card").assertIsDisplayed()

        composeTestRule.onNodeWithTag("ev_tab_SCHEMATICS").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("ev_tab_PAGES").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("ev_page_text_card").assertIsDisplayed()
    }

    @Test
    fun carCategoryAndDiagnosticsDomain_exposeEvCarAnalyzerEntryPoints() {
        val knowledgeRepo = VehicleKnowledgeRepository(context)
        var launchedFromKnowledge: Pair<String, String>? = null

        composeTestRule.setContent {
            TechVehicleTheme(darkTheme = false, dynamicColor = false) {
                VehicleKnowledgeScreen(
                    snapshot = knowledgeRepo.snapshot.value,
                    initialCategoryId = "CAR",
                    initialFolderId = "DTC",
                    onBack = {},
                    onOpenBrands = {},
                    onOpenGlobalSearch = {},
                    onOpenAdmin = {},
                    onOpenEvCarAnalyzer = { tab, query ->
                        launchedFromKnowledge = tab to query
                    }
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("vehicle_knowledge_lazy_column")
            .performScrollToNode(hasTestTag("ev_car_knowledge_hub_card"))
        composeTestRule.onNodeWithTag("open_ev_car_analyzer_btn").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals("CONNECTORS" to "", launchedFromKnowledge)
    }

    @Test
    fun carDiagnosticsDomain_showsEvAnalyzerBanner() {
        var launchedFromDiagnostics: Pair<String, String>? = null

        composeTestRule.setContent {
            TechVehicleTheme(darkTheme = true, dynamicColor = false) {
                DiagnosticsHubScreen(
                    initialDomain = "CAR",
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
                    onRequestMechanic = {},
                    onOpenEvCarAnalyzer = { tab, query ->
                        launchedFromDiagnostics = tab to query
                    }
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("banner_car_ev_electrical_analyzer")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()
        composeTestRule.waitForIdle()
        assertEquals("CONNECTORS" to "", launchedFromDiagnostics)
    }

    @Test
    fun homeScreen_showsCarServiceTileNextToJcbService_andInvokesCallback() {
        var carServiceOpened = false

        composeTestRule.setContent {
            TechVehicleTheme(darkTheme = false, dynamicColor = false) {
                HomeScreen(
                    selectedLocation = "Pune Hub",
                    onOpenLocationPicker = {},
                    onOpenSosDialog = {},
                    onNavigateDiagnostics = { _, _, _ -> },
                    onNavigateParts = { _, _ -> },
                    onNavigateServices = { _, _ -> },
                    onNavigateGarage = {},
                    onNavigatePhotoScan = {},
                    onNavigateManuals = {},
                    onNavigateVideos = {},
                    onOpenCarService = { carServiceOpened = true }
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("home_lazy_column")
            .performScrollToNode(hasTestTag("diagnostic_fleet_hub_card"))
        composeTestRule.onNodeWithTag("quick_service_jcb").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("quick_service_car_service").performScrollTo().assertIsDisplayed()
        composeTestRule.onNode(
            hasText("Car Service") and hasAnyAncestor(hasTestTag("quick_service_car_service")),
            useUnmergedTree = true
        ).assertIsDisplayed()

        composeTestRule.onNodeWithTag("quick_service_car_service").performClick()
        composeTestRule.waitForIdle()
        assertTrue(carServiceOpened)
    }

    @Test
    fun carServiceScreen_rendersModulesAndInteractiveChecklist() {
        var openedEvAnalyzer = false
        var bookedMechanic = false

        composeTestRule.setContent {
            TechVehicleTheme(darkTheme = true, dynamicColor = false) {
                CarServiceScreen(
                    onBack = {},
                    onOpenCarDiagnostics = {},
                    onOpenEvAnalyzer = { _, _ -> openedEvAnalyzer = true },
                    onOpenCarKnowledge = {},
                    onOpenWarningLights = {},
                    onOpenCarParts = {},
                    onBookCarMechanic = { bookedMechanic = true },
                    onOpenExpenseManager = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("car_service_ev_tile").assertIsDisplayed().performClick()
        assertTrue(openedEvAnalyzer)

        composeTestRule.onNodeWithTag("car_service_lazy_column")
            .performScrollToNode(hasTestTag("car_check_oil"))
        composeTestRule.onNodeWithTag("car_check_oil").performClick()

        composeTestRule.onNodeWithTag("car_service_lazy_column")
            .performScrollToNode(hasTestTag("car_service_book_btn"))
        composeTestRule.onNodeWithTag("car_service_book_btn").performClick()
        assertTrue(bookedMechanic)
    }

    @Test
    fun jcbServiceScreen_rendersSameLayoutModulesStage5CardAndChecklist() {
        var openedJcbDtc = false
        var bookedJcbMechanic = false

        composeTestRule.setContent {
            TechVehicleTheme(darkTheme = true, dynamicColor = false) {
                JcbServiceScreen(
                    onBack = {},
                    onOpenJcbDiagnostics = { openedJcbDtc = true },
                    onOpenJcbWizard = {},
                    onOpenJcbKnowledge = {},
                    onOpenJcbParts = {},
                    onBookJcbMechanic = { bookedJcbMechanic = true },
                    onOpenExpenseManager = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("jcb_service_lazy_column").assertIsDisplayed()
        composeTestRule.onNodeWithTag("jcb_service_dtc_tile").assertIsDisplayed().performClick()
        assertTrue(openedJcbDtc)

        composeTestRule.onNodeWithTag("jcb_service_stage5_card").assertIsDisplayed()

        composeTestRule.onNodeWithTag("jcb_service_lazy_column")
            .performScrollToNode(hasTestTag("jcb_check_hyd_oil"))
        composeTestRule.onNodeWithTag("jcb_check_hyd_oil").performClick()

        composeTestRule.onNodeWithTag("jcb_service_lazy_column")
            .performScrollToNode(hasTestTag("jcb_service_book_btn"))
        composeTestRule.onNodeWithTag("jcb_service_book_btn").performClick()
        assertTrue(bookedJcbMechanic)
    }

    @Test
    fun homeScreen_showsBikeServiceTile_andBikeServiceScreenRendersAllModulesAndChecklist() {
        var bikeServiceOpened = false

        composeTestRule.setContent {
            TechVehicleTheme(darkTheme = false, dynamicColor = false) {
                HomeScreen(
                    selectedLocation = "Pune Hub",
                    onOpenLocationPicker = {},
                    onOpenSosDialog = {},
                    onNavigateDiagnostics = { _, _, _ -> },
                    onNavigateParts = { _, _ -> },
                    onNavigateServices = { _, _ -> },
                    onNavigateGarage = {},
                    onNavigatePhotoScan = {},
                    onNavigateManuals = {},
                    onNavigateVideos = {},
                    onOpenBikeService = { bikeServiceOpened = true }
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("home_lazy_column")
            .performScrollToNode(hasTestTag("diagnostic_fleet_hub_card"))
        composeTestRule.onNodeWithTag("quick_service_bike_service").performScrollTo().assertIsDisplayed()
        composeTestRule.onNode(
            hasText("Bike Service") and hasAnyAncestor(hasTestTag("quick_service_bike_service")),
            useUnmergedTree = true
        ).assertIsDisplayed()
        composeTestRule.onNodeWithTag("quick_service_bike_service").performClick()
        assertTrue(bikeServiceOpened)
    }

    @Test
    fun bikeServiceScreen_rendersSameLayoutModulesFiCardAndChecklist() {
        var openedBikeObd = false
        var bookedBikeMechanic = false

        composeTestRule.setContent {
            TechVehicleTheme(darkTheme = true, dynamicColor = false) {
                BikeServiceScreen(
                    onBack = {},
                    onOpenBikeDiagnostics = { openedBikeObd = true },
                    onOpenBikeWizard = {},
                    onOpenBikeKnowledge = {},
                    onOpenBikeParts = {},
                    onBookBikeMechanic = { bookedBikeMechanic = true },
                    onOpenExpenseManager = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("bike_service_lazy_column").assertIsDisplayed()
        composeTestRule.onNodeWithTag("bike_service_obd_tile").assertIsDisplayed().performClick()
        assertTrue(openedBikeObd)

        composeTestRule.onNodeWithTag("bike_service_fi_card").assertIsDisplayed()

        composeTestRule.onNodeWithTag("bike_service_lazy_column")
            .performScrollToNode(hasTestTag("bike_check_engine_oil"))
        composeTestRule.onNodeWithTag("bike_check_engine_oil").performClick()

        composeTestRule.onNodeWithTag("bike_service_lazy_column")
            .performScrollToNode(hasTestTag("bike_service_book_btn"))
        composeTestRule.onNodeWithTag("bike_service_book_btn").performClick()
        assertTrue(bookedBikeMechanic)
    }
}
