package com.techvehicle.app

import android.content.Context
import android.location.Address
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.firestore.FirebaseFirestore
import com.techvehicle.app.data.catalog.MarketplaceAndLibraryData
import com.techvehicle.app.data.model.NearbyProviderType
import com.techvehicle.app.data.repository.TvaRepository
import com.techvehicle.app.location.DistanceCalculator
import com.techvehicle.app.location.LiveLocationService
import com.techvehicle.app.location.LiveLocationState
import com.techvehicle.app.location.LocationPermissionStatus
import com.techvehicle.app.ui.components.LocationHubDialog
import com.techvehicle.app.ui.screens.ServicesScreen
import com.techvehicle.app.ui.theme.TvaThemeProvider
import com.techvehicle.app.ui.viewmodel.TvaViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LocationAndNearbyProvidersTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var context: Context
    private lateinit var firestore: FirebaseFirestore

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
        val databaseId = context.getString(R.string.firestore_database_id)
        firestore = FirebaseFirestore.getInstance(app, databaseId)
    }

    @Test
    fun distanceCalculator_computesRealHaversineAndFormatsMetersAndKm() {
        // Same point = 0.0 km
        assertEquals(0.0, DistanceCalculator.calculateDistanceKm(19.0760, 72.8777, 19.0760, 72.8777), 0.01)

        // Mumbai Andheri East -> Kurla (~5-6 km)
        val km = DistanceCalculator.calculateDistanceKm(19.1136, 72.8697, 19.0868, 72.8886)
        assertTrue("Expected distance between 2km and 8km but got $km", km in 2.0..8.0)

        assertEquals("450 m", DistanceCalculator.formatDistance(0.45))
        assertEquals("50 m", DistanceCalculator.formatDistance(0.0))
        assertEquals("3.8 km", DistanceCalculator.formatDistance(3.84))
    }

    @Test
    fun reverseGeocodeBuilder_extractsCityAreaStatePinCodeAndFallback() {
        val address = Address(Locale.ENGLISH).apply {
            subLocality = "Chakan MIDC"
            locality = "Pune"
            adminArea = "Maharashtra"
            postalCode = "410501"
        }
        val parsed = LiveLocationService.buildGeoLocationFromAddress(
            latitude = 18.7606,
            longitude = 73.8636,
            accuracyMeters = 12f,
            address = address
        )
        assertEquals("Chakan MIDC", parsed.area)
        assertEquals("Pune", parsed.city)
        assertEquals("Maharashtra", parsed.state)
        assertEquals("410501", parsed.pinCode)
        assertEquals("Chakan MIDC, Pune, Maharashtra - 410501", parsed.formattedAddress)
        assertEquals("Chakan MIDC, Pune • 410501", parsed.shortLabel)

        val offlineFallback = LiveLocationService.buildGeoLocationFromAddress(
            latitude = 28.4089,
            longitude = 77.3178,
            accuracyMeters = null,
            address = null
        )
        assertTrue(offlineFallback.formattedAddress.contains("28.4089"))
        assertTrue(offlineFallback.formattedAddress.contains("77.3178"))
    }

    @Test
    fun viewModel_locationUpdate_recalculatesDistancesAndSortsMechanicsGaragesAndPartsShops() {
        val viewModel = TvaViewModel(
            repository = TvaRepository(firestore),
            currentUserId = TvaViewModel.GUEST_USER_ID,
            isGuestMode = true
        )

        // Move user to Pune Chakan MIDC
        viewModel.updateCoordinates(
            latitude = 18.7606,
            longitude = 73.8636,
            area = "Chakan MIDC",
            city = "Pune",
            state = "Maharashtra",
            pinCode = "410501",
            accuracyMeters = 8f
        )

        val chakanEngineers = viewModel.nearbyEngineers.value
        assertEquals("eng-3", chakanEngineers.first().id)
        assertTrue(chakanEngineers.zipWithNext().all { (a, b) -> a.distanceKm <= b.distanceKm })

        val chakanProviders = viewModel.nearbyProviders.value
        assertEquals("prov-mech-pune-3", chakanProviders.first().id)
        assertTrue(chakanProviders.zipWithNext().all { (a, b) -> a.distanceKm <= b.distanceKm })

        // Verify garages & spare-parts shops separately are sorted nearest-first to Chakan
        val chakanGarages = MarketplaceAndLibraryData.sortedProvidersForLocation(
            18.7606,
            73.8636,
            NearbyProviderType.GARAGE
        )
        assertEquals("prov-garage-pune-3", chakanGarages.first().id)

        val chakanParts = MarketplaceAndLibraryData.sortedProvidersForLocation(
            18.7606,
            73.8636,
            NearbyProviderType.SPARE_PARTS
        )
        assertEquals("prov-parts-pune-3", chakanParts.first().id)

        // Move user to Faridabad Delhi NCR -> closest engineer & providers update immediately
        viewModel.updateCoordinates(
            latitude = 28.4089,
            longitude = 77.3178,
            area = "Sector 24 NIT",
            city = "Faridabad",
            state = "Haryana",
            pinCode = "121005"
        )
        assertEquals("Sector 24 NIT, Faridabad • 121005", viewModel.activeLocationLabel.value)
        assertEquals("eng-4", viewModel.nearbyEngineers.value.first().id)
        assertEquals("prov-mech-delhi-4", viewModel.nearbyProviders.value.first().id)
    }

    @Test
    fun servicesScreen_displaysLiveAddressAndFiltersNearbyMechanicsGaragesAndSpareParts() {
        val sampleGeo = LiveLocationService.buildGeoLocationFromAddress(
            latitude = 18.7606,
            longitude = 73.8636,
            accuracyMeters = 10f,
            address = Address(Locale.ENGLISH).apply {
                subLocality = "Chakan MIDC"
                locality = "Pune"
                adminArea = "Maharashtra"
                postalCode = "410501"
            }
        )
        val liveState = LiveLocationState(
            permissionStatus = LocationPermissionStatus.GRANTED,
            isDetecting = false,
            isGpsEnabled = true,
            currentLocation = sampleGeo
        )
        val sortedEngineers = MarketplaceAndLibraryData.sortedEngineersForLocation(18.7606, 73.8636)
        val sortedProviders = MarketplaceAndLibraryData.sortedProvidersForLocation(18.7606, 73.8636)

        composeTestRule.setContent {
            TvaThemeProvider {
                ServicesScreen(
                    selectedLocationHub = sampleGeo.shortLabel,
                    bookings = emptyList(),
                    onCreateBooking = { _, _, _, _, _ -> },
                    onDeleteBooking = {},
                    liveLocationState = liveState,
                    nearbyEngineers = sortedEngineers,
                    nearbyProviders = sortedProviders
                )
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("services_live_location_card").assertIsDisplayed()
        composeTestRule.onNodeWithText("Chakan MIDC, Pune, Maharashtra - 410501").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_location_coordinates_text").assertIsDisplayed()
        composeTestRule.onNodeWithText("GPS: 18.7606° N, 73.8636° E (±10 m)").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_location_meta_line").assertDoesNotExist()
        composeTestRule.onNodeWithTag("live_location_change_hub_button").assertDoesNotExist()

        // Nearest provider card for Chakan is prov-mech-pune-3
        composeTestRule.onNodeWithTag("services_lazy_column")
            .performScrollToNode(hasTestTag("nearby_provider_card_prov-mech-pune-3"))
        composeTestRule.onNodeWithTag("nearby_provider_card_prov-mech-pune-3").assertIsDisplayed()

        // Filter to Garages
        composeTestRule.onNodeWithTag("services_lazy_column")
            .performScrollToNode(hasTestTag("nearby_filter_GARAGE"))
        composeTestRule.onNodeWithTag("nearby_filter_GARAGE").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("services_lazy_column")
            .performScrollToNode(hasTestTag("nearby_provider_card_prov-garage-pune-3"))
        composeTestRule.onNodeWithTag("nearby_provider_card_prov-garage-pune-3").assertIsDisplayed()

        // Filter to Spare Parts shops
        composeTestRule.onNodeWithTag("services_lazy_column")
            .performScrollToNode(hasTestTag("nearby_filter_SPARE_PARTS"))
        composeTestRule.onNodeWithTag("nearby_filter_SPARE_PARTS").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("services_lazy_column")
            .performScrollToNode(hasTestTag("nearby_provider_card_prov-parts-pune-3"))
        composeTestRule.onNodeWithTag("nearby_provider_card_prov-parts-pune-3").assertIsDisplayed()
    }

    @Test
    fun locationHubDialog_handlesPermissionDeniedAndRefreshGpsAction() {
        var gpsRequested = false
        val deniedState = LiveLocationState(
            permissionStatus = LocationPermissionStatus.DENIED,
            isDetecting = false,
            errorMessage = "Location permission required for live GPS"
        )

        composeTestRule.setContent {
            TvaThemeProvider {
                LocationHubDialog(
                    selectedHub = "Mumbai Central & Western Hub",
                    onSelectHub = {},
                    onDismiss = {},
                    liveLocationState = deniedState,
                    onRequestLiveLocation = { gpsRequested = true }
                )
            }
        }

        composeTestRule.onNodeWithTag("refresh_live_gps_button").assertIsDisplayed().performClick()
        assertTrue(gpsRequested)
    }
}
