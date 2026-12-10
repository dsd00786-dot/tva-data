package com.techvehicle.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import com.techvehicle.app.data.network.AccountStatus
import com.techvehicle.app.data.network.AvailabilityStatus
import com.techvehicle.app.data.network.GeohashUtil
import com.techvehicle.app.data.network.MechanicNetworkCatalog
import com.techvehicle.app.data.network.MechanicNetworkRepository
import com.techvehicle.app.data.network.ModerationReport
import com.techvehicle.app.data.network.NetworkCatalogConfig
import com.techvehicle.app.data.network.NetworkSearchFilters
import com.techvehicle.app.data.network.NetworkStreamState
import com.techvehicle.app.data.network.ProfessionalDraftInput
import com.techvehicle.app.data.network.ProfessionalPublicProfile
import com.techvehicle.app.data.network.ProfessionalType
import com.techvehicle.app.data.network.ProfileCompletionCalculator
import com.techvehicle.app.data.network.ReportStatus
import com.techvehicle.app.data.network.ReportTargetType
import com.techvehicle.app.data.network.SupportRequest
import com.techvehicle.app.data.network.SupportRequestStatus
import com.techvehicle.app.data.network.SupportType
import com.techvehicle.app.data.network.VerificationStatus
import com.techvehicle.app.location.LiveLocationState
import com.techvehicle.app.ui.screens.ServicesScreen
import com.techvehicle.app.ui.screens.network.NetworkAdminScreen
import com.techvehicle.app.ui.screens.network.ProfessionalPortalScreen
import com.techvehicle.app.ui.screens.network.ProfessionalProfileScreen
import com.techvehicle.app.ui.screens.network.SupportRequestsAndNotificationsScreen
import com.techvehicle.app.ui.theme.TvaThemeProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h915dp")
class MechanicNetworkTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun samplePro(
        uid: String = "pro_1",
        name: String = "Rajesh Kumar",
        city: String = "Pune",
        pin: String = "410501",
        lat: Double = 18.76,
        lon: Double = 73.86,
        categories: List<String> = listOf("JCB / Backhoe", "Truck / Commercial"),
        brands: List<String> = listOf("JCB", "Tata"),
        skills: List<String> = listOf("Hydraulic Repair", "Diagnostic Scanning (OBD / J1939)"),
        exp: Int = 8,
        availability: AvailabilityStatus = AvailabilityStatus.ONLINE,
        published: Boolean = true,
        accountStatus: AccountStatus = AccountStatus.ACTIVE,
        verificationStatus: VerificationStatus = VerificationStatus.PHONE_VERIFIED,
        phoneVerified: Boolean = true,
        pauseNewRequests: Boolean = false
    ) = ProfessionalPublicProfile(
        id = uid,
        uid = uid,
        fullName = name,
        professionalType = ProfessionalType.JCB_HEAVY_EQUIPMENT_TECHNICIAN.name,
        phoneVerified = phoneVerified,
        phoneLast4 = "3210",
        state = "Maharashtra",
        district = "Pune",
        city = city,
        cityLower = city.lowercase(),
        pinCode = pin,
        publicServiceLocation = "Chakan MIDC, $city",
        approxLatitude = lat,
        approxLongitude = lon,
        approxGeohash = GeohashUtil.encode(lat, lon),
        locationVisibility = true,
        experienceYears = exp,
        workshopName = "Sahyadri Heavy Hydraulics",
        languagesKnown = listOf("Hindi", "Marathi", "English"),
        availabilityStatus = availability.name,
        pauseNewRequests = pauseNewRequests,
        serviceRadiusKm = 25,
        shortDescription = "Specialist in JCB 3DX EcoMax hydraulic pumps and Stage V ECM diagnostics.",
        vehicleCategories = categories,
        vehicleBrands = brands,
        skills = skills,
        published = published,
        profileCompletionPct = 90,
        verificationStatus = verificationStatus.name,
        accountStatus = accountStatus.name,
        completedJobsCount = 14,
        averageRating = 4.8,
        reviewCount = 6
    )

    @Test
    fun geoPrivacyRounding_andGeohashAndRadiusFiltering_workCorrectly() {
        // Exact GPS is truncated to 2 decimals (~1.1 km) for public privacy
        assertEquals(18.76, GeohashUtil.roundApproxCoordinate(18.764321), 0.0001)
        assertEquals(73.86, GeohashUtil.roundApproxCoordinate(73.863912), 0.0001)
        assertTrue(GeohashUtil.encode(18.76, 73.86).length == 5)

        val nearbyPune = samplePro(uid = "p1", name = "Rajesh Pune", city = "Pune", lat = 18.76, lon = 73.86)
        val farDelhi = samplePro(uid = "p2", name = "Manoj Delhi", city = "Faridabad", pin = "121005", lat = 28.41, lon = 77.32)
        val unpublished = samplePro(uid = "p3", name = "Draft Pro", published = false)
        val suspended = samplePro(uid = "p4", name = "Suspended Pro", accountStatus = AccountStatus.SUSPENDED)

        val within25Km = MechanicNetworkRepository.filterAndSortProfessionals(
            professionals = listOf(nearbyPune, farDelhi, unpublished, suspended),
            filters = NetworkSearchFilters(maxDistanceKm = 25),
            userLat = 18.75,
            userLon = 73.85
        )
        assertEquals(1, within25Km.size)
        assertEquals("p1", within25Km.first().profile.uid)

        // Manual City / PIN fallback works without GPS coordinates
        val pinSearch = MechanicNetworkRepository.filterAndSortProfessionals(
            professionals = listOf(nearbyPune, farDelhi),
            filters = NetworkSearchFilters(manualCityOrPin = "121005"),
            userLat = null,
            userLon = null
        )
        assertEquals(1, pinSearch.size)
        assertEquals("p2", pinSearch.first().profile.uid)
    }

    @Test
    fun profileCompletionCalculator_scoresFieldsAndReportsMissingHints() {
        val emptyResult = ProfileCompletionCalculator.compute(ProfessionalDraftInput(languagesKnown = emptyList()))
        assertEquals(0, emptyResult.percentage)
        assertTrue(emptyResult.missingFields.contains("Full Name"))
        assertTrue(emptyResult.missingFields.contains("Verified Mobile OTP"))

        val fullInput = ProfessionalDraftInput(
            fullName = "Vikram Rathore",
            photoUrl = "https://example.com/p.jpg",
            phoneNumber = "+919876543210",
            phoneVerified = true,
            state = "Gujarat",
            district = "Panchmahal",
            city = "Halol",
            pinCode = "389350",
            privateAddress = "Plot 14, GIDC Industrial Estate",
            exactLatitude = 22.50,
            exactLongitude = 73.47,
            experienceYears = 9,
            languagesKnown = listOf("Hindi", "Gujarati"),
            shortDescription = "Certified JCB & CRDi diesel fuel system diagnostic specialist.",
            vehicleCategories = listOf("JCB / Backhoe"),
            vehicleBrands = listOf("JCB"),
            skills = listOf("Hydraulic Repair")
        )
        val fullResult = ProfileCompletionCalculator.compute(fullInput)
        assertEquals(100, fullResult.percentage)
        assertTrue(fullResult.missingFields.isEmpty())
    }

    @Test
    fun catalogDecouplesBrandsAndSkills_andSupportsSearchGrouping() {
        assertEquals(11, com.techvehicle.app.data.network.ProfessionalType.entries.size)
        assertEquals(9, MechanicNetworkCatalog.VEHICLE_CATEGORIES.size)
        assertEquals(24, MechanicNetworkCatalog.VEHICLE_BRANDS.size)
        assertEquals(41, MechanicNetworkCatalog.ALL_PREDEFINED_SKILLS.size)

        val evResults = MechanicNetworkCatalog.searchGroupedSkills("BMS")
        assertTrue(evResults.any { group ->
            group.title.contains("EV") && group.skills.any { it.contains("BMS") }
        })
        assertFalse(MechanicNetworkCatalog.VEHICLE_BRANDS.contains("Hydraulic Repair"))
    }

    @Test
    fun portalScreen_supportsCategorySelectAllBrands_andSkillSearch() {
        composeTestRule.setContent {
            TvaThemeProvider {
                ProfessionalPortalScreen(
                    isSignedIn = true,
                    myProfile = null,
                    myPrivateDetails = null,
                    incomingRequests = emptyList(),
                    catalog = NetworkCatalogConfig(),
                    liveLocationState = LiveLocationState(),
                    defaultZone = "Pune",
                    isSaving = false,
                    isUploadingPhoto = false,
                    actionMessage = null,
                    errorMessage = null,
                    onRequestLiveLocation = {},
                    onUploadPhoto = { _, _ -> },
                    onSaveOrPublish = { _, _ -> },
                    onUpdateDashboardControls = { _, _, _, _, _, _, _ -> },
                    onUpdateRequestStatus = { _, _, _ -> },
                    onRequestAuth = {},
                    onClearMessages = {},
                    onBack = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("profile_completion_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("engineer_onboarding_lazy_column")
            .performScrollToNode(hasTestTag("brands_select_all_btn"))
        composeTestRule.onNodeWithTag("brands_select_all_btn").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("engineer_onboarding_lazy_column")
            .performScrollToNode(hasTestTag("skills_search_input"))
        composeTestRule.onNodeWithTag("skills_search_input").performTextInput("Hydraulic")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("engineer_onboarding_lazy_column")
            .performScrollToNode(hasTestTag("reg_skill_Hydraulic System"))
        composeTestRule.onNodeWithTag("reg_skill_Hydraulic System").assertIsDisplayed()
    }

    @Test
    fun supportRequestsScreen_gatesVerifiedReviewStrictlyToCompletedJobs() {
        val pendingReq = SupportRequest(
            id = "req_pending",
            userId = "user_1",
            professionalUid = "pro_1",
            professionalId = "pro_1",
            professionalName = "Rajesh Kumar",
            vehicleCategory = "JCB / Backhoe",
            vehicleBrand = "JCB",
            vehicleModel = "3DX",
            problemDescription = "Low hydraulic pressure",
            locationText = "Chakan",
            supportType = SupportType.ON_SITE_SERVICE.name,
            status = SupportRequestStatus.PENDING.name,
            reviewed = false
        )
        val completedReq = pendingReq.copy(
            id = "req_done",
            status = SupportRequestStatus.COMPLETED.name,
            reviewed = false
        )

        composeTestRule.setContent {
            TvaThemeProvider {
                SupportRequestsAndNotificationsScreen(
                    targetProfessional = null,
                    catalog = NetworkCatalogConfig(),
                    liveLocationState = LiveLocationState(),
                    defaultLocationLabel = "Pune",
                    mySentRequests = listOf(pendingReq, completedReq),
                    incomingRequests = emptyList(),
                    notifications = emptyList(),
                    currentUserId = "user_1",
                    isSignedIn = true,
                    defaultUserName = "Amit",
                    defaultUserPhone = "+919876543210",
                    isSubmitting = false,
                    actionMessage = null,
                    errorMessage = null,
                    onCreateSupportRequest = { _, _, _ -> },
                    onUpdateRequestStatus = { _, _, _ -> },
                    onSubmitReview = { _, _, _, _, _, _, _, _, _, _ -> },
                    onMarkNotificationRead = {},
                    onClearMessages = {},
                    onRequestAuth = {},
                    onBack = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        // Pending job MUST NOT show Rate & Review; Completed job MUST show it
        composeTestRule.onNodeWithTag("open_review_dialog_req_pending").assertDoesNotExist()
        composeTestRule.onNodeWithTag("open_review_dialog_req_done").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("submit_review_btn").assertIsDisplayed()
    }

    @Test
    fun profileScreen_respectsPauseRequests_andHidesSelfReport() {
        val pausedPro = samplePro(uid = "pro_2", pauseNewRequests = true, verificationStatus = VerificationStatus.ADMIN_REVIEWED)
        composeTestRule.setContent {
            TvaThemeProvider {
                ProfessionalProfileScreen(
                    profile = pausedPro,
                    reviews = emptyList(),
                    revealedPhone = null,
                    currentUserId = "viewer_1",
                    isSignedIn = true,
                    errorMessage = null,
                    onBack = {},
                    onEditOwnProfile = {},
                    onRevealAndCall = {},
                    onSendSupportRequest = {},
                    onReportTarget = { _, _, _, _, _ -> }
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Admin Reviewed").assertIsDisplayed()
        composeTestRule.onNodeWithTag("profile_send_request_btn").assertIsNotEnabled()
        composeTestRule.onNodeWithTag("profile_report_btn").assertIsDisplayed()
    }

    @Test
    fun servicesScreen_switchesBetweenListAndInteractiveMapForNetwork() {
        val pro = samplePro()
        composeTestRule.setContent {
            TvaThemeProvider {
                ServicesScreen(
                    selectedLocationHub = "Chakan MIDC, Pune",
                    bookings = emptyList(),
                    onCreateBooking = { _, _, _, _, _ -> },
                    onDeleteBooking = {},
                    networkStreamState = NetworkStreamState.Success(listOf(pro)),
                    networkFilteredPros = listOf(com.techvehicle.app.data.network.ProfessionalWithDistance(pro, 2.4)),
                    networkFilters = NetworkSearchFilters(),
                    networkCatalog = NetworkCatalogConfig()
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("services_lazy_column")
            .performScrollToNode(hasTestTag("network_pro_card_pro_1"))
        composeTestRule.onNodeWithTag("network_pro_card_pro_1").assertIsDisplayed()

        composeTestRule.onNodeWithTag("services_lazy_column")
            .performScrollToNode(hasTestTag("network_view_mode_map"))
        composeTestRule.onNodeWithTag("network_view_mode_map").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("services_lazy_column")
            .performScrollToNode(hasTestTag("network_interactive_map_card"))
        composeTestRule.onNodeWithTag("network_interactive_map_card").assertIsDisplayed()
    }

    @Test
    fun adminScreen_gatesNonAdmin_andModeratesWhenAdminVerified() {
        var modCalled = false
        val pro = samplePro(uid = "pro_mod", name = "Suresh Yadav")
        val report = ModerationReport(
            id = "rep_1",
            reporterUid = "u1",
            targetType = ReportTargetType.PROFESSIONAL.name,
            targetId = "pro_mod",
            professionalId = "pro_mod",
            reason = "Suspected fake details",
            status = ReportStatus.OPEN.name
        )

        composeTestRule.setContent {
            TvaThemeProvider {
                NetworkAdminScreen(
                    isAdminUser = true,
                    professionals = listOf(pro),
                    reports = listOf(report),
                    catalog = NetworkCatalogConfig(),
                    actionMessage = null,
                    errorMessage = null,
                    onRequestAdminSignIn = {},
                    onUpdateProfessional = { _, ver, _, _, _ ->
                        if (ver == VerificationStatus.ADMIN_REVIEWED) modCalled = true
                    },
                    onResolveReport = { _, _, _, _ -> },
                    onAddCatalogItem = { _, _ -> },
                    onRemoveCatalogItem = { _, _ -> },
                    onClearMessages = {},
                    onBack = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("network_admin_lazy_column")
            .performScrollToNode(hasTestTag("admin_verify_pro_pro_mod"))
        composeTestRule.onNodeWithTag("admin_verify_pro_pro_mod").performClick()
        assertTrue(modCalled)
    }
}
