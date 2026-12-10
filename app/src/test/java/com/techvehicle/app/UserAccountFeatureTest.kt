package com.techvehicle.app

import android.content.Context
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.techvehicle.app.data.local.DocumentEntity
import com.techvehicle.app.data.local.ExpenseEntity
import com.techvehicle.app.data.local.MaintenanceEntity
import com.techvehicle.app.data.local.RepairOrderEntity
import com.techvehicle.app.data.local.ServiceBookingEntity
import com.techvehicle.app.data.local.UserProfileEntity
import com.techvehicle.app.data.local.VehicleEntity
import com.techvehicle.app.ui.screens.UserAccountScreen
import com.techvehicle.app.ui.screens.computeAccountInitials
import com.techvehicle.app.ui.theme.TvaThemeProvider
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
class UserAccountFeatureTest {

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

    @Test
    fun computeAccountInitials_handlesVariousNames() {
        assertEquals("RK", computeAccountInitials("Rajesh Kumar"))
        assertEquals("TV", computeAccountInitials("TVA"))
        assertEquals("", computeAccountInitials("   "))
        assertEquals("", computeAccountInitials(null))
    }

    @Test
    fun homeHeaderAccountButton_opensUserAccountScreenAndReturnsBack() {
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

        composeTestRule.onNodeWithTag("top_bar_account_button")
            .assertIsDisplayed()
            .performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("profile_quick_menu_sheet").assertIsDisplayed()
        composeTestRule.onNodeWithTag("profile_menu_open_account_btn")
            .assertIsDisplayed()
            .performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("account_hero_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("top_bar_back_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("home_lazy_column").assertIsDisplayed()
    }

    @Test
    fun userAccountScreen_signedInDisplaysMemberPassFleetAndStats() {
        var signOutTriggered = false
        val profile = UserProfileEntity(
            userId = "uid_123",
            publicUserId = "VD-104521",
            displayName = "Rajesh Kumar",
            email = "rajesh@tvaassist.in",
            phoneNumber = "+919876543210",
            emailVerified = true,
            mobileVerified = true,
            accountType = "JCB & Fleet Operator",
            selectedHub = "Pune Chakan Auto & Earthmover Belt",
            profileCompletedPercentage = 100
        )
        val sampleVehicles = listOf(
            VehicleEntity(
                id = "v1",
                vehicleType = "JCB",
                name = "JCB 3DX Super",
                registrationNumber = "MH12AB4521",
                fuelType = "DIESEL",
                currentEngineHours = 1420.0
            )
        )
        val sampleRepairs = listOf(
            RepairOrderEntity(id = "r1", vehicleModel = "JCB 3DX", status = "OPEN")
        )
        val sampleDocs = listOf(
            DocumentEntity(id = "d1", title = "RC Book", isTrashed = false)
        )
        val sampleExpenses = listOf(
            ExpenseEntity(id = "e1", title = "Hydraulic Oil", exactAmountInr = 4500.0)
        )
        val sampleMaintenance = listOf(
            MaintenanceEntity(id = "m1")
        )
        val sampleBookings = listOf(
            ServiceBookingEntity(id = "b1", machineOrCategory = "JCB 3DX")
        )

        composeTestRule.setContent {
            TvaThemeProvider {
                UserAccountScreen(
                    userProfile = profile,
                    isSignedIn = true,
                    activeLocationLabel = "Pune Chakan Auto & Earthmover Belt",
                    vehicles = sampleVehicles,
                    repairOrders = sampleRepairs,
                    documents = sampleDocs,
                    expenses = sampleExpenses,
                    maintenanceLogs = sampleMaintenance,
                    serviceBookings = sampleBookings,
                    bookmarks = emptyList(),
                    visionScanHistory = emptyList(),
                    onUpdateProfile = { _, _, _, _, _, onSuccess, _ -> onSuccess() },
                    onOpenLocationPicker = {},
                    onOpenThemePicker = {},
                    onOpenVehicles = {},
                    onOpenDiagnosticsRecords = {},
                    onOpenDocLocker = {},
                    onOpenExpenses = {},
                    onOpenBookings = {},
                    onOpenAiScanner = {},
                    onOpenMaintenance = {},
                    onOpenEngineerOnboarding = {},
                    onSignOut = { signOutTriggered = true },
                    onBack = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("account_display_name")
            .assertIsDisplayed()
            .assertTextContains("Rajesh Kumar")
        composeTestRule.onNodeWithTag("account_public_id_badge")
            .assertIsDisplayed()
            .assertTextContains("VD-104521")
        composeTestRule.onNodeWithTag("account_role_badge")
            .assertIsDisplayed()
            .assertTextContains("JCB & Fleet Operator")

        composeTestRule.onNodeWithTag("user_account_lazy_column")
            .performScrollToNode(hasTestTag("account_fleet_preview_card"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("JCB 3DX Super").assertIsDisplayed()

        composeTestRule.onNodeWithTag("user_account_lazy_column")
            .performScrollToNode(hasTestTag("account_sign_out_button"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("account_sign_out_button").performClick()
        assertTrue(signOutTriggered)
    }

    @Test
    fun userAccountScreen_editProfileSavesUpdatedNameAndRole() {
        var savedName = ""
        var savedRole = ""

        composeTestRule.setContent {
            TvaThemeProvider {
                UserAccountScreen(
                    userProfile = UserProfileEntity(
                        userId = "local_guest_user",
                        displayName = "TVA Member",
                        accountType = "Vehicle / Machine Owner",
                        selectedHub = "Mumbai Central & Western Hub"
                    ),
                    isSignedIn = false,
                    activeLocationLabel = "Mumbai Central & Western Hub",
                    vehicles = emptyList(),
                    repairOrders = emptyList(),
                    documents = emptyList(),
                    expenses = emptyList(),
                    maintenanceLogs = emptyList(),
                    serviceBookings = emptyList(),
                    bookmarks = emptyList(),
                    visionScanHistory = emptyList(),
                    onUpdateProfile = { name, _, _, role, _, onSuccess, _ ->
                        savedName = name
                        savedRole = role
                        onSuccess()
                    },
                    onOpenLocationPicker = {},
                    onOpenThemePicker = {},
                    onOpenVehicles = {},
                    onOpenDiagnosticsRecords = {},
                    onOpenDocLocker = {},
                    onOpenExpenses = {},
                    onOpenBookings = {},
                    onOpenAiScanner = {},
                    onOpenMaintenance = {},
                    onOpenEngineerOnboarding = {},
                    onSignIn = {},
                    onBack = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("account_sign_in_cta").assertIsDisplayed()
        composeTestRule.onNodeWithTag("account_edit_profile_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("account_edit_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("account_edit_name_input").performTextClearance()
        composeTestRule.onNodeWithTag("account_edit_name_input").performTextInput("Vikram Singh")
        composeTestRule.onNodeWithTag("account_role_chip_car_ev_technician").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("account_save_profile_button").performClick()
        composeTestRule.waitForIdle()

        assertEquals("Vikram Singh", savedName)
        assertEquals("Car & EV Technician", savedRole)
        composeTestRule.onNodeWithTag("account_status_banner").assertIsDisplayed()
    }
}
