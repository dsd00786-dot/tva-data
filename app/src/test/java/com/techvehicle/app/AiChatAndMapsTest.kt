package com.techvehicle.app

import android.content.Context
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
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
import android.content.Intent
import com.google.firebase.firestore.FirebaseFirestore
import com.techvehicle.app.data.firebase.AppCheckVerificationResult
import com.techvehicle.app.data.firebase.FirebaseAiConfig
import com.techvehicle.app.data.firebase.classifyFirebaseAiError
import com.techvehicle.app.data.firebase.configureAppCheck
import com.techvehicle.app.data.model.MapsGroundedPlace
import com.techvehicle.app.data.model.MapsLookupState
import com.techvehicle.app.data.model.MapsSearchResult
import com.techvehicle.app.data.repository.TvaRepository
import com.techvehicle.app.network.FirebaseAiWorkshopService
import com.techvehicle.app.ui.screens.ServicesScreen
import com.techvehicle.app.ui.theme.TvaThemeProvider
import com.techvehicle.app.ui.viewmodel.TvaViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AiChatAndMapsTest {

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
    fun configuredGeminiModels_useCentralizedSupportedAllowlist() {
        assertTrue(FirebaseAiConfig.Models.allConfiguredModels.contains(FirebaseAiConfig.Models.MAPS_GROUNDING))
        assertTrue(FirebaseAiConfig.Models.allConfiguredModels.contains(FirebaseAiConfig.Models.FAST_LOOKUP))
        assertTrue(FirebaseAiConfig.Models.allConfiguredModels.contains(FirebaseAiConfig.Models.TRANSLATION))

        FirebaseAiConfig.Models.allConfiguredModels.forEach { modelId ->
            assertTrue("Expected supported Gemini model ID: $modelId", FirebaseAiConfig.Models.isSupportedModelId(modelId))
        }
        assertFalse(FirebaseAiConfig.Models.isSupportedModelId("gemini-4-hydrogen"))
        assertFalse(FirebaseAiConfig.Models.isSupportedModelId("gemini-4-carbon"))
        assertFalse(FirebaseAiConfig.Models.isSupportedModelId("gemini-1.5-flash"))
    }

    @Test
    fun configureAppCheck_persistsDebugTokenFromIntentSynchronously() {
        val testDebugToken = "test-debug-token-1234-5678"
        val launchIntent = Intent().putExtra(
            FirebaseAiConfig.AppCheck.DEBUG_TOKEN_EXTRA,
            testDebugToken
        )

        configureAppCheck(context, launchIntent)

        val persistenceKey = FirebaseApp.getInstance().persistenceKey
        val prefs = context.getSharedPreferences(
            "${FirebaseAiConfig.AppCheck.DEBUG_STORE_PREFIX}$persistenceKey",
            Context.MODE_PRIVATE
        )
        assertEquals(
            testDebugToken,
            prefs.getString(FirebaseAiConfig.AppCheck.DEBUG_SECRET_KEY, null)
        )
    }

    @Test
    fun classifyFirebaseAiError_detectsInvalidAppCheckTokenAndFormatsFriendlyMessage() {
        val wrappedError = RuntimeException(
            "Model request failed",
            IllegalStateException("Firebase App Check token is invalid.")
        )

        val diagnostics = classifyFirebaseAiError(
            error = wrappedError,
            modelName = FirebaseAiConfig.Models.GENERAL,
            isDebugBuild = true
        )

        assertTrue(diagnostics.isAppCheckError)
        assertTrue(diagnostics.isRetryable)
        assertTrue(diagnostics.userMessage.contains("App Check", ignoreCase = true))
        assertTrue(diagnostics.userMessage.contains("Retry", ignoreCase = true))
        assertTrue(diagnostics.logSummary.contains(FirebaseAiConfig.Models.GENERAL))
        assertTrue(diagnostics.troubleshootingHint.contains(FirebaseAiConfig.AppCheck.DEBUG_TOKEN_EXTRA))
    }

    @Test
    fun viewModel_surfacesFriendlyAppCheckErrorDuringMapsLookup() {
        val failingService = FirebaseAiWorkshopService(
            appCheckVerifier = {
                AppCheckVerificationResult.Unavailable(
                    reason = "Firebase App Check token is invalid.",
                    userMessage = "App verification failed in preview/dev mode (Firebase App Check token invalid). Tap Retry.",
                    diagnosticDetails = "Register debug token in Firebase Console -> App Check",
                    isInvalidToken = true
                )
            }
        )
        val viewModel = TvaViewModel(
            repository = TvaRepository(
                db = FirebaseFirestore.getInstance(),
                firebaseAiService = failingService
            ),
            currentUserId = TvaViewModel.GUEST_USER_ID,
            isGuestMode = true
        )

        viewModel.searchNearbyMapsGrounding("JCB Hydraulic Workshop")
        repeat(60) {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            if (viewModel.mapsLookupState.value is MapsLookupState.Error) return@repeat
            Thread.sleep(25)
        }

        val err = viewModel.mapsLookupState.value as? MapsLookupState.Error
        assertNotNull(err)
        assertTrue(err!!.message.contains("App Check", ignoreCase = true))
    }

    @Test
    fun classifyFirebaseAiError_handlesTimeoutGracefullyWithRetryGuidance() {
        val timeoutErr = kotlinx.coroutines.TimeoutCancellationException::class.java
        val diagnostics = classifyFirebaseAiError(
            error = RuntimeException(
                "Stream timed out",
                java.net.SocketTimeoutException("Read timed out")
            ),
            modelName = FirebaseAiConfig.Models.GENERAL,
            isDebugBuild = true
        )

        assertFalse(diagnostics.isAppCheckError)
        assertTrue(diagnostics.isRetryable)
        assertTrue(diagnostics.userMessage.contains("Retry", ignoreCase = true))
        assertTrue(diagnostics.logSummary.contains(FirebaseAiConfig.Models.GENERAL))
        assertNotNull(timeoutErr)
    }

    @Test
    fun servicesScreen_rendersGoogleMapsGroundingCardAndPlaces() {
        var lastSearchedQuery = ""
        val lookupSuccess = MapsLookupState.Success(
            MapsSearchResult(
                query = "EV Fast Chargers",
                summaryText = "Verified CCS2 DC fast chargers near Pune Chakan Auto Belt.",
                places = listOf(
                    MapsGroundedPlace(
                        title = "Tata Power EZ Charge 60kW Chakan",
                        uri = "https://maps.google.com/?cid=999",
                        placeId = "ev_1"
                    )
                ),
                hubLabel = "Pune Chakan Auto & Earthmover Belt"
            )
        )

        composeTestRule.setContent {
            TvaThemeProvider {
                ServicesScreen(
                    selectedLocationHub = "Pune Chakan Auto & Earthmover Belt",
                    bookings = emptyList(),
                    onCreateBooking = { _, _, _, _, _ -> },
                    onDeleteBooking = {},
                    mapsLookupState = lookupSuccess,
                    onSearchMapsGrounding = { lastSearchedQuery = it },
                    onClearMapsGrounding = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("maps_grounding_card").assertIsDisplayed()
        composeTestRule.onNodeWithText("Verified CCS2 DC fast chargers near Pune Chakan Auto Belt.")
            .performScrollTo()
            .assertIsDisplayed()
        composeTestRule.onNodeWithTag("maps_result_place_0").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("maps_quick_chip_0").performScrollTo().performClick()
        assertEquals("JCB Hydraulic Workshop", lastSearchedQuery)
    }

    @Test
    fun appNavigation_doesNotDisplayRemovedCopilotFab() {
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
        composeTestRule.onNodeWithTag("global_ai_chat_fab").assertDoesNotExist()
        composeTestRule.onNodeWithTag("ai_chat_screen_root").assertDoesNotExist()
    }
}
