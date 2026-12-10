package com.techvehicle.app

import android.content.Context
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.printToString
import androidx.test.core.app.ApplicationProvider
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.techvehicle.app.ui.theme.TvaThemeProvider
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h915dp")
class HomeNavigationTest {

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
    }

    private fun launchApp(widthSizeClass: WindowWidthSizeClass = WindowWidthSizeClass.Compact) {
        composeTestRule.setContent {
            TvaThemeProvider {
                AppNavigation(
                    widthSizeClass = widthSizeClass,
                    auth = auth,
                    bypassAuthGateForUiTest = true
                )
            }
        }
        composeTestRule.waitForIdle()
    }

    @Test
    fun launch_opensHomeAsDefaultScreen_andHighlightsHomeTab() {
        launchApp(WindowWidthSizeClass.Compact)

        composeTestRule.onNodeWithTag("home_lazy_column").assertIsDisplayed()
        composeTestRule.onNodeWithTag("bottom_nav_home").assertIsSelected()
        composeTestRule.onNodeWithTag("bottom_nav_videos").assertIsNotSelected()
        composeTestRule.onNodeWithTag("bottom_nav_ai_diagnostic").assertIsNotSelected()
        composeTestRule.onNodeWithTag("bottom_nav_nearby").assertIsNotSelected()
        composeTestRule.onNodeWithTag("bottom_nav_services").assertIsNotSelected()

        // Tapping Home while already on Home does not create blank/duplicate screens
        composeTestRule.onNodeWithTag("bottom_nav_home").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_lazy_column").assertIsDisplayed()
        composeTestRule.onNodeWithTag("bottom_nav_home").assertIsSelected()
    }

    @Test
    fun homeToAiDiagnosticToHome_returnsImmediatelyAndUpdatesTabIndicator() {
        launchApp(WindowWidthSizeClass.Compact)
        composeTestRule.onNodeWithTag("home_lazy_column").assertIsDisplayed()

        // Home -> AI Diagnostic center button
        composeTestRule.onNodeWithTag("bottom_nav_ai_diagnostic").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("engine_scanner_lazy_column").assertIsDisplayed()
        composeTestRule.onNodeWithTag("bottom_nav_ai_diagnostic").assertIsSelected()
        composeTestRule.onNodeWithTag("bottom_nav_home").assertIsNotSelected()

        // AI Diagnostic -> Home
        composeTestRule.onNodeWithTag("bottom_nav_home").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_lazy_column").assertIsDisplayed()
        composeTestRule.onNodeWithTag("bottom_nav_home").assertIsSelected()
        composeTestRule.onNodeWithTag("bottom_nav_ai_diagnostic").assertIsNotSelected()
    }

    @Test
    fun homeToPartsToHome_returnsImmediatelyAndUpdatesTabIndicator() {
        launchApp(WindowWidthSizeClass.Compact)
        composeTestRule.onNodeWithTag("home_lazy_column").assertIsDisplayed()

        // Home -> Parts
        composeTestRule.onNodeWithTag("home_lazy_column")
            .performScrollToNode(hasTestTag("quick_action_parts"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("quick_action_parts").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("spare_parts_lazy_column").assertIsDisplayed()
        composeTestRule.onNodeWithTag("parts_search_input").assertIsDisplayed()
        composeTestRule.onNodeWithTag("bottom_nav_home").assertIsNotSelected()

        // Parts -> Home
        composeTestRule.onNodeWithTag("bottom_nav_home").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_lazy_column").assertIsDisplayed()
        composeTestRule.onNodeWithTag("bottom_nav_home").assertIsSelected()
    }

    @Test
    fun homeToServicesToHome_returnsImmediatelyAndUpdatesTabIndicator() {
        launchApp(WindowWidthSizeClass.Compact)
        composeTestRule.onNodeWithTag("home_lazy_column").assertIsDisplayed()

        // Home -> Services
        composeTestRule.onNodeWithTag("bottom_nav_nearby").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("services_lazy_column").assertIsDisplayed()
        composeTestRule.onNodeWithTag("bottom_nav_nearby").assertIsSelected()
        composeTestRule.onNodeWithTag("bottom_nav_home").assertIsNotSelected()

        // Services -> Home
        composeTestRule.onNodeWithTag("bottom_nav_home").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_lazy_column").assertIsDisplayed()
        composeTestRule.onNodeWithTag("bottom_nav_home").assertIsSelected()
        composeTestRule.onNodeWithTag("bottom_nav_nearby").assertIsNotSelected()
    }

    @Test
    fun homeToServicesTabToHome_returnsImmediatelyAndUpdatesTabIndicator() {
        launchApp(WindowWidthSizeClass.Compact)
        composeTestRule.onNodeWithTag("home_lazy_column").assertIsDisplayed()

        // Home -> Services tab (5th tab: Home Repairs & Services)
        composeTestRule.onNodeWithTag("bottom_nav_services").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("services_lazy_column").assertIsDisplayed()
        composeTestRule.onNodeWithTag("bottom_nav_services").assertIsSelected()
        composeTestRule.onNodeWithTag("bottom_nav_nearby").assertIsNotSelected()
        composeTestRule.onNodeWithTag("bottom_nav_home").assertIsNotSelected()

        // Services tab -> Home
        composeTestRule.onNodeWithTag("bottom_nav_home").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_lazy_column").assertIsDisplayed()
        composeTestRule.onNodeWithTag("bottom_nav_home").assertIsSelected()
        composeTestRule.onNodeWithTag("bottom_nav_services").assertIsNotSelected()
    }

    @Test
    fun deepStackAndBackNavigation_returnsToHomeWithoutDuplicateHistory() {
        var backDispatcher: androidx.activity.OnBackPressedDispatcher? = null
        composeTestRule.setContent {
            backDispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
            TvaThemeProvider {
                AppNavigation(
                    widthSizeClass = WindowWidthSizeClass.Compact,
                    auth = auth,
                    bypassAuthGateForUiTest = true
                )
            }
        }
        composeTestRule.waitForIdle()

        // Deep chain: Home -> JCB Service Hub -> JCB Diagnostics -> AI Diagnostic -> Home
        composeTestRule.onNodeWithTag("home_lazy_column")
            .performScrollToNode(hasTestTag("quick_service_jcb"))
        composeTestRule.onNodeWithTag("quick_service_jcb").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("jcb_service_lazy_column").assertIsDisplayed()
        composeTestRule.onNodeWithTag("jcb_service_dtc_tile").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("diagnostics_lazy_column").assertIsDisplayed()
        composeTestRule.onNodeWithTag("global_ai_chat_fab").assertDoesNotExist()

        composeTestRule.onNodeWithTag("bottom_nav_ai_diagnostic").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("engine_scanner_lazy_column").assertIsDisplayed()

        composeTestRule.onNodeWithTag("bottom_nav_home").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_lazy_column").assertIsDisplayed()
        composeTestRule.onNodeWithTag("bottom_nav_home").assertIsSelected()

        // Navigating to Services then pressing Android Back returns directly to Home
        composeTestRule.onNodeWithTag("bottom_nav_nearby").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("services_lazy_column").assertIsDisplayed()

        composeTestRule.runOnUiThread {
            backDispatcher?.onBackPressed()
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_lazy_column").assertIsDisplayed()
        composeTestRule.onNodeWithTag("bottom_nav_home").assertIsSelected()
    }

    @Test
    fun expandedDesktopTabletLayout_navigationRailHomeButton_returnsToHomeFromAllTabs() {
        launchApp(WindowWidthSizeClass.Expanded)
        composeTestRule.onNodeWithTag("home_lazy_column").assertIsDisplayed()
        composeTestRule.onNodeWithTag("rail_nav_home").assertIsSelected()

        // Home -> AI Diagnostic -> Home
        composeTestRule.onNodeWithTag("rail_nav_ai_diagnostic").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("engine_scanner_lazy_column").assertIsDisplayed()
        composeTestRule.onNodeWithTag("rail_nav_ai_diagnostic").assertIsSelected()

        composeTestRule.onNodeWithTag("rail_nav_home").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_lazy_column").assertIsDisplayed()
        composeTestRule.onNodeWithTag("rail_nav_home").assertIsSelected()

        // Home -> Services -> Home
        composeTestRule.onNodeWithTag("rail_nav_nearby").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("services_lazy_column").assertIsDisplayed()

        composeTestRule.onNodeWithTag("rail_nav_home").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_lazy_column").assertIsDisplayed()
        composeTestRule.onNodeWithTag("rail_nav_home").assertIsSelected()

        // Home -> Services (5th rail item) -> Home
        composeTestRule.onNodeWithTag("rail_nav_services").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("services_lazy_column").assertIsDisplayed()

        composeTestRule.onNodeWithTag("rail_nav_home").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_lazy_column").assertIsDisplayed()
        composeTestRule.onNodeWithTag("rail_nav_home").assertIsSelected()
    }

    @Test
    fun expenseLog_hidesAppBottomNavForFullScreenExpenseUi_andRestoresOnBack() {
        launchApp(WindowWidthSizeClass.Compact)

        // Main app bottom nav is visible on Home; expense-only bottom tabs are absent
        composeTestRule.onNodeWithTag("tva_bottom_nav_bar").assertIsDisplayed()
        composeTestRule.onNodeWithTag("bottom_nav_home").assertIsDisplayed()
        composeTestRule.onNodeWithTag("expense_tab_HOME").assertDoesNotExist()

        // Open Kharcha Log / Expense Log
        composeTestRule.onNodeWithTag("home_lazy_column")
            .performScrollToNode(hasTestTag("quick_action_expense"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("quick_action_expense").performClick()
        composeTestRule.waitForIdle()

        // Main app bottom bar disappears; Expense Manager gets full screen with its own navigation
        composeTestRule.onNodeWithTag("vehicle_expense_manager_list").assertIsDisplayed()
        composeTestRule.onNodeWithTag("tva_bottom_nav_bar").assertDoesNotExist()
        composeTestRule.onNodeWithTag("bottom_nav_home").assertDoesNotExist()
        composeTestRule.onNodeWithTag("expense_tab_HOME").assertIsDisplayed()
        composeTestRule.onNodeWithTag("expense_tab_ACCOUNTS").assertIsDisplayed()
        composeTestRule.onNodeWithTag("expense_tab_OVERVIEW").assertIsDisplayed()
        composeTestRule.onNodeWithTag("expense_tab_BUDGETS").assertIsDisplayed()
        composeTestRule.onNodeWithTag("expense_tab_MORE").assertIsDisplayed()

        // Navigate back to Home -> main app bottom navigation returns, expense tabs disappear
        composeTestRule.onNodeWithTag("expense_back_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_lazy_column").assertIsDisplayed()
        composeTestRule.onNodeWithTag("tva_bottom_nav_bar").assertIsDisplayed()
        composeTestRule.onNodeWithTag("bottom_nav_home").assertIsSelected()
        composeTestRule.onNodeWithTag("expense_tab_HOME").assertDoesNotExist()
    }
}
