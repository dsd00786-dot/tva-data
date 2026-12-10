package com.techvehicle.app

import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import com.techvehicle.app.data.knowledge.VehicleCategoryType
import com.techvehicle.app.data.local.DocumentEntity
import com.techvehicle.app.data.local.ExpenseEntity
import com.techvehicle.app.data.local.MaintenanceEntity
import com.techvehicle.app.data.local.RepairOrderEntity
import com.techvehicle.app.ui.components.searchDiagnosticGuides
import com.techvehicle.app.ui.screens.DashboardScreen
import com.techvehicle.app.ui.screens.VehicleCategoryDashboardScreen
import com.techvehicle.app.ui.theme.TechVehicleTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h915dp")
class DashboardScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun dashboardScreen_rendersFleetDiagnosticsAndPartsShortcuts_andNavigates() {
        var openedPartsCategory: String? = null
        var resolvedOrderId: String? = null

        val sampleOrders = listOf(
            RepairOrderEntity(
                id = "ro_101",
                userId = "u1",
                vehicleModel = "JCB 3DX Super",
                machineType = "JCB",
                operatingHoursOrKm = "3240 hrs",
                symptomsSummary = "Slow boom lift",
                dtcCodes = "JCB-2001",
                confirmedFaults = "Main relief stall pressure low at 185 Bar",
                repairPlanSummary = "Replace 250-bar MRV cartridge",
                severity = "HIGH",
                status = "OPEN"
            )
        )

        val sampleDocs = listOf(
            DocumentEntity(
                id = "doc_1",
                userId = "u1",
                title = "Heavy Equipment Insurance",
                docType = "INSURANCE",
                vehicleNumber = "MH-14-EA-9821",
                expiryStatus = "Valid until Aug 2027"
            )
        )

        val samplePm = listOf(
            MaintenanceEntity(
                id = "pm_1",
                userId = "u1",
                vehicleName = "JCB 3DX Super",
                category = "Hydraulics PM",
                taskTitle = "Check 250-Bar MRV Stall Pressure",
                dueSchedule = "In 35 Hours",
                intervalHoursOrKm = "Every 500 Hours",
                estimatedCostInr = 4500L,
                isCompleted = false
            )
        )

        val sampleExpenses = listOf(
            ExpenseEntity(
                id = "exp_1",
                userId = "u1",
                title = "Hydraulic Return Filter",
                category = "Spare Parts",
                amountInr = 14850L,
                date = "2026-10-25",
                vehicleName = "JCB 3DX Super",
                vendor = "JCB Spares Hub",
                paymentMethod = "UPI"
            )
        )

        composeTestRule.setContent {
            TechVehicleTheme {
                DashboardScreen(
                    widthSizeClass = WindowWidthSizeClass.Compact,
                    selectedLocation = "Mumbai Central & Western Hub",
                    repairOrders = sampleOrders,
                    documents = sampleDocs,
                    maintenanceLogs = samplePm,
                    expenses = sampleExpenses,
                    serviceBookings = emptyList(),
                    onOpenLocationPicker = {},
                    onOpenSosDialog = {},
                    onNavigateDiagnostics = { _, _, _ -> },
                    onNavigateParts = { category, _ -> openedPartsCategory = category },
                    onNavigateServices = { _, _ -> },
                    onNavigateGarage = {},
                    onNavigatePhotoScan = {},
                    onNavigateWorkshopDirectory = {},
                    onNavigateManuals = {},
                    onNavigateVideos = {},
                    onResolveOrder = { resolvedOrderId = it },
                    onToggleMaintenance = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("fleet_readiness_hero_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("fleet_status_summary_card").assertIsDisplayed()

        composeTestRule.onNodeWithTag("dashboard_lazy_column")
            .performScrollToNode(hasTestTag("active_diagnostics_summary_card"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("active_diagnostics_summary_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("dashboard_resolve_order_ro_101").performClick()
        assertEquals("ro_101", resolvedOrderId)

        composeTestRule.onNodeWithTag("dashboard_lazy_column")
            .performScrollToNode(hasTestTag("parts_catalog_shortcuts_card"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("parts_catalog_shortcuts_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("shortcut_parts_category_jcb").performClick()
        assertEquals("JCB", openedPartsCategory)
    }

    @Test
    fun vehicleCategoryDashboard_displaysTopGuideSearchAndStrict3dGridOrder1to4() {
        var clickedCategoryId: String? = null
        var clickedFolderId: String? = null
        var searchedQuery: String? = null

        composeTestRule.setContent {
            TechVehicleTheme(darkTheme = true, dynamicColor = false) {
                VehicleCategoryDashboardScreen(
                    widthSizeClass = WindowWidthSizeClass.Compact,
                    selectedLocation = "Pune Automotive Hub",
                    onNavigateVehicleKnowledge = { catId, folderId, query ->
                        clickedCategoryId = catId
                        clickedFolderId = folderId
                        if (query.isNotBlank()) searchedQuery = query
                    },
                    onNavigateGlobalSearch = { q, _ -> searchedQuery = q }
                )
            }
        }

        composeTestRule.waitForIdle()

        // Top search bar is displayed at top of dashboard
        composeTestRule.onNodeWithTag("dashboard_guide_search_bar").assertIsDisplayed()
        composeTestRule.onNodeWithTag("dashboard_search_input").assertIsDisplayed()
        composeTestRule.onNodeWithTag("dashboard_vehicle_categories_grid").assertIsDisplayed()

        // Verify exact 1 -> 2 -> 3 -> 4 grid spatial order:
        // 1. JCB/Backhoe (top-left), 2. Car (top-right), 3. Truck (bottom-left), 4. Bike (bottom-right)
        val jcbNode = composeTestRule.onNodeWithTag("dashboard_vehicle_cat_JCB").assertIsDisplayed()
        val carNode = composeTestRule.onNodeWithTag("dashboard_vehicle_cat_CAR").assertIsDisplayed()
        val truckNode = composeTestRule.onNodeWithTag("dashboard_vehicle_cat_TRUCK").assertIsDisplayed()
        val bikeNode = composeTestRule.onNodeWithTag("dashboard_vehicle_cat_BIKE").assertIsDisplayed()

        val jcbBounds = jcbNode.getBoundsInRoot()
        val carBounds = carNode.getBoundsInRoot()
        val truckBounds = truckNode.getBoundsInRoot()
        val bikeBounds = bikeNode.getBoundsInRoot()

        assertTrue("JCB must be left of Car in row 1", jcbBounds.left < carBounds.left)
        assertTrue("Row 1 (JCB/Car) must be above Row 2 (Truck/Bike)", jcbBounds.bottom <= truckBounds.top)
        assertTrue("Truck must be left of Bike in row 2", truckBounds.left < bikeBounds.left)

        assertEquals(
            listOf("JCB", "CAR", "TRUCK", "BIKE"),
            VehicleCategoryType.ordered.map { it.id }
        )

        // Type in top search bar -> live matching diagnostic guides card appears
        composeTestRule.onNodeWithTag("dashboard_search_input").performTextInput("P0193")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("dashboard_guide_results_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("dashboard_guide_search_all_btn").performClick()
        assertEquals("P0193", searchedQuery)

        // Tap JCB category tile -> navigates to JCB DTC folder
        jcbNode.performClick()
        assertEquals("JCB", clickedCategoryId)
        assertEquals("DTC", clickedFolderId)
    }

    @Test
    fun searchDiagnosticGuides_findsMatchingGuidesAndRespectsVehicleScope() {
        val jcbHits = searchDiagnosticGuides(query = "Hydraulic", categoryFilter = VehicleCategoryType.JCB)
        assertTrue(jcbHits.isNotEmpty())
        assertTrue(jcbHits.all { it.category == VehicleCategoryType.JCB })

        val bikeHits = searchDiagnosticGuides(query = "ABS", categoryFilter = VehicleCategoryType.BIKE)
        assertTrue(bikeHits.all { it.category == VehicleCategoryType.BIKE })
    }
}
