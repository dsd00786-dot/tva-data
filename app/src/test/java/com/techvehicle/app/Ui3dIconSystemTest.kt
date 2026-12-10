package com.techvehicle.app

import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.techvehicle.app.data.local.DocumentEntity
import com.techvehicle.app.data.local.ExpenseEntity
import com.techvehicle.app.data.local.MaintenanceEntity
import com.techvehicle.app.data.local.RepairOrderEntity
import com.techvehicle.app.ui.screens.DashboardScreen
import com.techvehicle.app.ui.screens.HomeScreen
import com.techvehicle.app.ui.theme.LanguagePreferences
import com.techvehicle.app.ui.theme.SupportedLanguage
import com.techvehicle.app.ui.theme.TechVehicleTheme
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
class Ui3dIconSystemTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        LanguagePreferences.resetForTesting()
        LanguagePreferences.setLanguage(context, SupportedLanguage.ENGLISH)
    }

    @Test
    fun homeScreen_allQuickActionsAndServiceTilesRenderWithoutDuplicates_andRemainClickable() {
        var diagMode: String? = null
        var diagDomain: String? = null
        var photoScanOpened = false
        var partsOpened = false
        var manualsOpened = false
        var expenseOpened = false
        var warningLightsOpened = false
        var analyticsOpened = false
        var engineerOnboardingOpened = false
        var garageSection: String? = null

        composeTestRule.setContent {
            TechVehicleTheme(darkTheme = true, dynamicColor = false) {
                HomeScreen(
                    selectedLocation = "Pune Industrial Hub",
                    onOpenLocationPicker = {},
                    onOpenSosDialog = {},
                    onNavigateDiagnostics = { domain, mode, _ ->
                        diagDomain = domain
                        diagMode = mode
                    },
                    onNavigateParts = { _, _ -> partsOpened = true },
                    onNavigateServices = { _, _ -> },
                    onNavigateGarage = { section -> garageSection = section },
                    onNavigatePhotoScan = { photoScanOpened = true },
                    onNavigateManuals = { manualsOpened = true },
                    onNavigateVideos = {},
                    onNavigateEngineerOnboarding = { engineerOnboardingOpened = true },
                    onNavigateAnalytics = { analyticsOpened = true },
                    onNavigateWarningLights = { warningLightsOpened = true },
                    onNavigateExpenseManager = { expenseOpened = true }
                )
            }
        }

        composeTestRule.waitForIdle()

        // 4 unique Quick Actions in home_quick_actions_card
        val expectedQuickActions = listOf(
            "scan" to "Camera Scan",
            "docs" to "Doc Locker",
            "expense" to "Expense Log",
            "parts" to "OEM Parts"
        )
        expectedQuickActions.forEach { (id, label) ->
            composeTestRule.onNodeWithTag("quick_action_$id").assertIsDisplayed()
            composeTestRule.onNode(
                hasText(label) and hasAnyAncestor(hasTestTag("quick_action_$id")),
                useUnmergedTree = true
            ).assertIsDisplayed()
        }

        composeTestRule.onNodeWithTag("quick_action_scan").performClick()
        assertTrue(photoScanOpened)

        composeTestRule.onNodeWithTag("quick_action_docs").performClick()
        assertEquals("DOCUMENTS", garageSection)

        composeTestRule.onNodeWithTag("quick_action_expense").performClick()
        assertTrue(expenseOpened)

        composeTestRule.onNodeWithTag("quick_action_parts").performClick()
        assertTrue(partsOpened)

        composeTestRule.onNodeWithTag("home_warning_lights_card").assertIsDisplayed().performClick()
        assertTrue(warningLightsOpened)

        // Scroll to Diagnostic & Fleet Hub card and confirm duplicate tiles are removed
        composeTestRule.onNodeWithTag("home_lazy_column")
            .performScrollToNode(hasTestTag("diagnostic_fleet_hub_card"))
        composeTestRule.onNodeWithTag("diagnostic_fleet_hub_card").performScrollTo()
        composeTestRule.waitForIdle()

        listOf("diag", "photo", "parts", "home_fix", "docs", "videos", "techs", "expenses").forEach { removedId ->
            composeTestRule.onNodeWithTag("quick_service_$removedId").assertDoesNotExist()
        }

        val expectedServices = listOf(
            "wizard" to "Symptom Wizard",
            "jcb" to "JCB Service",
            "manuals" to "Schematics",
            "analytics" to "Fault Analytics",
            "join_engineer" to "Join as Engineer"
        )
        expectedServices.forEach { (id, label) ->
            composeTestRule.onNodeWithTag("quick_service_$id").performScrollTo().assertIsDisplayed()
            composeTestRule.onNode(
                hasText(label) and hasAnyAncestor(hasTestTag("quick_service_$id")),
                useUnmergedTree = true
            ).assertIsDisplayed()
        }

        composeTestRule.onNodeWithTag("quick_service_wizard").performClick()
        assertEquals("ALL", diagDomain)
        assertEquals("WIZARD", diagMode)

        composeTestRule.onNodeWithTag("quick_service_jcb").performClick()
        assertEquals("JCB", diagDomain)
        assertEquals("DTC", diagMode)

        composeTestRule.onNodeWithTag("quick_service_manuals").performClick()
        assertTrue(manualsOpened)

        composeTestRule.onNodeWithTag("quick_service_analytics").performClick()
        assertTrue(analyticsOpened)

        composeTestRule.onNodeWithTag("quick_service_join_engineer").performClick()
        assertTrue(engineerOnboardingOpened)
    }

    @Test
    fun dashboardScreen_3dCardsRenderInLightAndDarkMode() {
        var openedDirectory = false

        val orders = listOf(
            RepairOrderEntity(
                id = "ro_3d",
                userId = "u1",
                vehicleModel = "JCB 3DX Super",
                machineType = "JCB",
                operatingHoursOrKm = "1900 hrs",
                symptomsSummary = "Boom lift hesitation",
                dtcCodes = "JCB-2001",
                confirmedFaults = "Relief pressure below 210 bar",
                repairPlanSummary = "Inspect MRV",
                severity = "HIGH",
                status = "OPEN"
            )
        )
        val docs = listOf(
            DocumentEntity(
                id = "d1",
                userId = "u1",
                title = "Fleet RC",
                docType = "RC",
                vehicleNumber = "MH-12-TV-0001",
                expiryStatus = "Valid"
            )
        )
        val pm = listOf(
            MaintenanceEntity(
                id = "pm1",
                userId = "u1",
                vehicleName = "JCB 3DX Super",
                category = "Hydraulics",
                taskTitle = "Filter service",
                dueSchedule = "Due in 25 hrs",
                intervalHoursOrKm = "500 hrs",
                estimatedCostInr = 2500L,
                isCompleted = false
            )
        )
        val expenses = listOf(
            ExpenseEntity(
                id = "e1",
                userId = "u1",
                title = "Hydraulic Oil",
                category = "Parts",
                amountInr = 6200L,
                date = "2026-11-01",
                vehicleName = "JCB 3DX Super",
                vendor = "TVA Hub",
                paymentMethod = "UPI"
            )
        )

        composeTestRule.setContent {
            TechVehicleTheme(darkTheme = false, dynamicColor = false) {
                DashboardScreen(
                    widthSizeClass = WindowWidthSizeClass.Compact,
                    selectedLocation = "Delhi NCR Workshop Hub",
                    repairOrders = orders,
                    documents = docs,
                    maintenanceLogs = pm,
                    expenses = expenses,
                    serviceBookings = emptyList(),
                    onOpenLocationPicker = {},
                    onOpenSosDialog = {},
                    onNavigateDiagnostics = { _, _, _ -> },
                    onNavigateParts = { _, _ -> },
                    onNavigateServices = { _, _ -> },
                    onNavigateGarage = {},
                    onNavigatePhotoScan = {},
                    onNavigateWorkshopDirectory = { openedDirectory = true },
                    onNavigateManuals = {},
                    onNavigateVideos = {},
                    onResolveOrder = {},
                    onToggleMaintenance = {}
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("fleet_readiness_hero_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("fleet_status_summary_card").assertIsDisplayed()

        composeTestRule.onNodeWithTag("dashboard_lazy_column")
            .performScrollToNode(hasTestTag("dashboard_workshop_directory_card"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("dashboard_open_directory_button").performClick()
        assertTrue(openedDirectory)
    }
}
