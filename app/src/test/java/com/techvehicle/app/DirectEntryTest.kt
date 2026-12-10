package com.techvehicle.app

import android.content.Context
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.techvehicle.app.data.repository.TvaRepository
import com.techvehicle.app.ui.theme.TvaThemeProvider
import com.techvehicle.app.ui.viewmodel.TvaViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DirectEntryTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var context: Context
    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        val app = if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(
                context,
                FirebaseOptions.Builder()
                    .setApplicationId("com.aistudio.applet.iyztfx")
                    .setProjectId("tech-vehicle-test")
                    .setApiKey("fake-test-api-key")
                    .build()
            )
        } else {
            FirebaseApp.getInstance()
        }
        auth = FirebaseAuth.getInstance(app)
        auth.signOut()
        val databaseId = context.getString(R.string.firestore_database_id)
        firestore = FirebaseFirestore.getInstance(app, databaseId)
    }

    @Test
    fun appNavigation_directEntry_opensHomeInterfaceWithoutLoginScreen() {
        composeTestRule.setContent {
            TvaThemeProvider {
                AppNavigation(
                    widthSizeClass = WindowWidthSizeClass.Compact,
                    auth = auth
                )
            }
        }

        composeTestRule.waitForIdle()

        // App launches directly into the main Home interface without a login gate
        composeTestRule.onNodeWithTag("home_lazy_column").assertIsDisplayed()
        composeTestRule.onNodeWithTag("tva_bottom_nav_bar").assertIsDisplayed()
        composeTestRule.onNodeWithTag("login_screen_root").assertDoesNotExist()
        composeTestRule.onNodeWithTag("verification_gate_screen").assertDoesNotExist()
    }

    @Test
    fun guestViewModel_handlesLocalCrudWithoutSyncErrors() {
        val viewModel = TvaViewModel(
            repository = TvaRepository(firestore),
            currentUserId = TvaViewModel.GUEST_USER_ID,
            isGuestMode = true
        )

        assertNull(viewModel.syncError.value)
        assertTrue(viewModel.expenses.value.isNotEmpty())
        assertTrue(viewModel.documents.value.isNotEmpty())
        assertTrue(viewModel.maintenanceLogs.value.isNotEmpty())

        viewModel.saveRepairOrder(
            vehicleModel = "JCB 3DX Super",
            machineType = "JCB",
            hoursOrKm = "3200 hrs",
            symptoms = "Low boom pressure",
            dtcs = "JCB-2001",
            confirmedFaults = "MRV wear",
            repairPlan = "Inspect MRV",
            severity = "HIGH"
        )
        viewModel.addDocument(
            title = "Site Fitness Cert",
            docType = "FITNESS_CERT",
            vehicleNumber = "MH-14-EA-9821",
            expiryStatus = "Valid 2027",
            imageUri = null
        )
        viewModel.selectLocationHub("Pune Chakan Industrial Hub")

        assertEquals("Pune Chakan Industrial Hub", viewModel.userProfile.value?.selectedHub)
        assertEquals(2, viewModel.documents.value.size)
        assertNull(viewModel.syncError.value)
    }
}
