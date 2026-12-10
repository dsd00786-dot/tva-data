package com.techvehicle.app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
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
import com.google.firebase.firestore.FirebaseFirestore
import com.techvehicle.app.data.firebase.AppCheckVerificationResult
import com.techvehicle.app.data.firebase.FirebaseAiConfig
import com.techvehicle.app.data.local.VisionScanHistoryEntity
import com.techvehicle.app.data.model.AiVisionStructuredReport
import com.techvehicle.app.data.model.RelatedCatalogBundle
import com.techvehicle.app.data.model.ScanVehicleType
import com.techvehicle.app.data.model.VisionAnalysisUiState
import com.techvehicle.app.data.model.VisionConfidence
import com.techvehicle.app.data.model.VisionFaultDetail
import com.techvehicle.app.data.model.VisionFollowUpTurn
import com.techvehicle.app.data.model.VisionScanMode
import com.techvehicle.app.data.model.VisionScanStage
import com.techvehicle.app.data.model.VisionSeverity
import com.techvehicle.app.data.repository.TvaRepository
import com.techvehicle.app.data.vision.CropAspectPreset
import com.techvehicle.app.data.vision.VisionCatalogMatcher
import com.techvehicle.app.data.vision.VisionHistoryMapper
import com.techvehicle.app.data.vision.VisionImageUtils
import com.techvehicle.app.data.vision.VisionLocalHistoryStore
import com.techvehicle.app.data.vision.VisionScanPdfGenerator
import com.techvehicle.app.network.FirebaseAiVisionService
import com.techvehicle.app.ui.screens.PhotoScannerScreen
import com.techvehicle.app.ui.theme.TvaThemeProvider
import com.techvehicle.app.ui.viewmodel.AiLoadState
import com.techvehicle.app.ui.viewmodel.TvaViewModel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import org.robolectric.util.ReflectionHelpers
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h915dp", shadows = [TestShadowPdfDocument::class])
class VisionScannerFeatureTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var context: Context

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
        FirebaseAuth.getInstance(app).signOut()
        clearFileProviderCache()
    }

    @After
    fun tearDown() {
        clearFileProviderCache()
    }

    private fun clearFileProviderCache() {
        runCatching {
            ReflectionHelpers.getStaticField<MutableMap<*, *>>(
                androidx.core.content.FileProvider::class.java,
                "sCache"
            )?.clear()
        }
    }

    private fun sampleBitmap(width: Int = 320, height: Int = 200): Bitmap {
        return Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.DKGRAY)
        }
    }

    private fun sampleReport(
        identification: String = "Engine Oil Pressure Warning Light",
        severity: VisionSeverity = VisionSeverity.CRITICAL,
        isAutomotiveRelated: Boolean = true,
        dtcCodes: List<String> = listOf("P0524", "JCB-2001")
    ): AiVisionStructuredReport {
        return AiVisionStructuredReport(
            identification = identification,
            technicalName = "Low Engine Oil Pressure Telltale",
            commonName = "Oil Can Warning Lamp",
            category = "Dashboard Warning",
            vehicleType = ScanVehicleType.JCB,
            confidence = VisionConfidence.HIGH,
            isAutomotiveRelated = isAutomotiveRelated,
            imageObservations = listOf("Red oil-can lamp illuminated on instrument cluster"),
            mainFunction = "Alerts the operator when engine lubricating oil pressure drops below safe operating threshold.",
            workingPrinciple = "Oil gallery pressure switch closes to ground when pressure falls under 0.5 bar.",
            location = "Main instrument cluster warning strip",
            possibleFaults = listOf(
                VisionFaultDetail(
                    title = "Critically low engine oil level or oil pump failure",
                    cause = "Oil leak at sump gasket, clogged oil pickup strainer, or worn oil pump.",
                    symptoms = "Metallic knocking, rising coolant temp, persistent red oil lamp.",
                    severity = VisionSeverity.CRITICAL
                )
            ),
            symptoms = listOf("Illuminated red oil lamp", "Engine rattle at idle"),
            inspectionSteps = listOf(
                "Shut off engine immediately and wait 3 minutes before pulling dipstick.",
                "Check underneath sump and oil filter housing for active leaks.",
                "Verify oil pressure sender wire continuity and mechanical gauge reading."
            ),
            repairRecommendations = listOf(
                "Top up with OEM-spec engine oil only if level is low and no external leak exists.",
                "If level is full and lamp remains on, tow or call a certified heavy-equipment technician."
            ),
            requiredTools = listOf("Digital Multimeter", "Mechanical Oil Pressure Gauge"),
            safetyWarnings = listOf("STOP operating immediately to prevent bearing seizure."),
            severity = severity,
            immediateAction = "STOP engine immediately. Do not drive or load hydraulics until oil pressure is verified.",
            relatedSystems = listOf("Engine Lubrication System", "Instrument Cluster"),
            relatedDtcCodes = dtcCodes,
            additionalInformation = "Inspect oil filter seal at every 250-hour service interval.",
            clarificationNeeded = "",
            scanMode = VisionScanMode.DASHBOARD_WARNING_SYMBOL,
            languageCode = "en",
            isLiveAi = true,
            modelUsed = FirebaseAiConfig.Models.GENERAL,
            createdAtIso = "2026-11-20T12:00:00Z"
        )
    }

    @Test
    fun parseVisionAnalysisJson_parsesMarkdownFencedJsonAndAllFields() {
        val rawJson = """
            ```json
            {
              "identification": "Turbocharger Charge Air Hose",
              "technicalName": "Intercooler Outlet Silicone Boot",
              "commonName": "Turbo Pipe",
              "category": "Turbo & Intake",
              "vehicleType": "JCB / Backhoe Loader",
              "confidence": "High",
              "isAutomotiveRelated": true,
              "imageObservations": ["Oil residue around worm-gear clamp", "Hairline split near bend"],
              "mainFunction": "Carries pressurized charge air from intercooler to intake manifold.",
              "workingPrinciple": "Maintains boost seal up to 2.2 bar under load.",
              "location": "Right side of engine bay between radiator stack and intake manifold",
              "possibleFaults": [
                {
                  "title": "Boost pressure leak",
                  "cause": "Rubber fatigue and clamp loosening",
                  "symptoms": "Black exhaust smoke, sluggish hydraulics under load",
                  "severity": "Caution"
                }
              ],
              "symptoms": ["Hissing noise on throttle", "Low boost power"],
              "inspectionSteps": ["Clean oil mist and inspect hose ribs while squeezing"],
              "repairRecommendations": ["Replace split silicone hose and torque T-bolt clamps"],
              "requiredTools": ["10mm Socket", "Boost Leak Tester"],
              "safetyWarnings": ["Allow turbocharger housing to cool before touching"],
              "severity": "Caution",
              "immediateAction": "Avoid heavy digging load and schedule hose replacement soon.",
              "relatedSystems": ["Turbocharger", "EGR & Intake"],
              "relatedDtcCodes": ["p0299", "P0299"],
              "additionalInformation": "Check crankcase breather filter to reduce oil mist in charge pipes.",
              "clarificationNeeded": ""
            }
            ```
        """.trimIndent()

        val report = FirebaseAiVisionService.parseVisionAnalysisJson(
            rawJson = rawJson,
            selectedVehicleType = ScanVehicleType.JCB,
            scanMode = VisionScanMode.COMPONENT_INSPECTION,
            languageCode = "en",
            modelUsed = FirebaseAiConfig.Models.GENERAL
        )

        assertTrue(report.isAutomotiveRelated)
        assertEquals("Turbocharger Charge Air Hose", report.identification)
        assertEquals("Intercooler Outlet Silicone Boot", report.technicalName)
        assertEquals("Turbo Pipe", report.commonName)
        assertEquals(VisionConfidence.HIGH, report.confidence)
        assertEquals(VisionSeverity.CAUTION, report.severity)
        assertEquals(56, report.visualHealthScore)
        assertEquals(1, report.possibleFaults.size)
        assertEquals(listOf("P0299"), report.relatedDtcCodes)
        assertEquals(2, report.requiredTools.size)
    }

    @Test
    fun parseVisionAnalysisJson_handlesNonAutomotiveImageSafely() {
        val rawJson = """
            {
              "identification": "Coffee Mug on Desk",
              "technicalName": "Non-Automotive Object",
              "commonName": "Mug",
              "category": "Non-Automotive",
              "vehicleType": "Car",
              "confidence": "Low",
              "isAutomotiveRelated": false,
              "imageObservations": ["Ceramic cup shown, no vehicle part visible"],
              "mainFunction": "",
              "workingPrinciple": "",
              "location": "",
              "possibleFaults": [],
              "symptoms": [],
              "inspectionSteps": [],
              "repairRecommendations": [],
              "requiredTools": [],
              "safetyWarnings": [],
              "severity": "Informational",
              "immediateAction": "",
              "relatedSystems": [],
              "relatedDtcCodes": [],
              "additionalInformation": "",
              "clarificationNeeded": "Please scan an engine component, wiring harness, tire, or dashboard warning symbol."
            }
        """.trimIndent()

        val report = FirebaseAiVisionService.parseVisionAnalysisJson(
            rawJson = rawJson,
            selectedVehicleType = ScanVehicleType.CAR,
            scanMode = VisionScanMode.COMPONENT_INSPECTION,
            languageCode = "en"
        )

        assertFalse(report.isAutomotiveRelated)
        assertEquals(VisionConfidence.LOW, report.confidence)
        assertEquals(0, report.visualHealthScore)
        assertTrue(report.clarificationNeeded.contains("dashboard", ignoreCase = true))
    }

    @Test
    fun visionImageUtils_rotationCropScalingThumbnailAndPrivateStorageWork() {
        val wideBitmap = sampleBitmap(width = 1600, height = 800)

        val rotated = VisionImageUtils.rotateBitmap90(wideBitmap, clockwise = true)
        assertEquals(800, rotated.width)
        assertEquals(1600, rotated.height)

        val square = VisionImageUtils.applyCropPreset(wideBitmap, CropAspectPreset.CENTER_SQUARE)
        assertEquals(800, square.width)
        assertEquals(800, square.height)

        val zoomed = VisionImageUtils.applyCropPreset(wideBitmap, CropAspectPreset.ZOOM_DETAIL)
        assertTrue(zoomed.width < wideBitmap.width)
        assertTrue(zoomed.height < wideBitmap.height)

        val prepared = VisionImageUtils.prepareBitmapForVision(wideBitmap).getOrThrow()
        assertTrue(prepared.width <= 1280)
        val compressedBytes = VisionImageUtils.compressUnderLimit(prepared, VisionImageUtils.MAX_UPLOAD_BYTES)
        assertTrue(compressedBytes.size <= VisionImageUtils.MAX_UPLOAD_BYTES)

        val thumbB64 = VisionImageUtils.encodeCompactThumbnailBase64(wideBitmap)
        assertTrue(thumbB64.isNotBlank())
        val decodedThumb = VisionImageUtils.decodeThumbnailBase64(thumbB64)
        assertNotNull(decodedThumb)

        val savedPath = VisionImageUtils.savePrivateScanImage(context, "test_scan_01", prepared)
        val savedFile = File(savedPath)
        assertTrue(savedFile.exists())
        assertTrue(savedPath.contains("vision_scans"))

        val reloaded = VisionImageUtils.loadPrivateScanImage(savedPath)
        assertNotNull(reloaded)

        VisionImageUtils.deletePrivateScanImage(savedPath)
        assertFalse(savedFile.exists())
    }

    @Test
    fun visionCatalogMatcher_matchesGenuineRecordsOnly() {
        val automotiveReport = sampleReport(
            identification = "Engine Oil Pressure Warning Light",
            dtcCodes = listOf("P0299", "JCB-2001")
        )
        val bundle = VisionCatalogMatcher.match(automotiveReport)
        assertTrue(bundle.matchingDtcs.any { it.code == "P0299" || it.code == "JCB-2001" })
        assertTrue(bundle.matchingWarningLights.isNotEmpty())

        val nonAutoReport = sampleReport(
            identification = "Banana",
            isAutomotiveRelated = false,
            dtcCodes = emptyList()
        )
        val emptyBundle = VisionCatalogMatcher.match(nonAutoReport)
        assertTrue(emptyBundle.isEmpty)
    }

    @Test
    fun visionHistoryMapper_roundTripsStructuredReportAndFollowUpTurns() {
        val originalReport = sampleReport()
        val turns = listOf(
            VisionFollowUpTurn(id = "t1", isUser = true, text = "Can I drive 2 km?", languageCode = "en"),
            VisionFollowUpTurn(id = "t2", isUser = false, text = "No. Stop immediately with red oil warning.", languageCode = "en")
        )

        val entity = VisionHistoryMapper.toEntity(
            scanId = "vscan_abc123",
            userId = "user_1",
            report = originalReport,
            userNotes = "Observed on 3DX machine #4",
            localImagePath = "/tmp/fake.jpg",
            thumbnailBase64 = "AA==",
            followUpTurns = turns
        )

        val restoredReport = VisionHistoryMapper.toReport(entity)
        val restoredTurns = VisionHistoryMapper.toFollowUpTurns(entity)

        assertEquals(originalReport.identification, restoredReport.identification)
        assertEquals(originalReport.technicalName, restoredReport.technicalName)
        assertEquals(originalReport.severity, restoredReport.severity)
        assertEquals(originalReport.confidence, restoredReport.confidence)
        assertEquals(originalReport.possibleFaults.size, restoredReport.possibleFaults.size)
        assertEquals(originalReport.relatedDtcCodes, restoredReport.relatedDtcCodes)
        assertEquals(2, restoredTurns.size)
        assertEquals("Can I drive 2 km?", restoredTurns[0].text)
    }

    @Test
    fun visionScanPdfGenerator_createsReadableMultiSectionPdf() {
        val report = sampleReport()
        val catalog = VisionCatalogMatcher.match(report)
        val bmp = sampleBitmap(240, 180)

        val result = VisionScanPdfGenerator.generateVisionReportPdf(
            context = context,
            report = report,
            relatedCatalog = catalog,
            userNotes = "Verified during field inspection",
            capturedBitmap = bmp
        ).getOrThrow()

        assertTrue(result.file.exists())
        val pdfBytes = result.file.readBytes()
        assertTrue(pdfBytes.size > 80)
        assertEquals("%PDF", String(pdfBytes.copyOfRange(0, 4)))
        assertTrue(result.pageCount >= 1)
        assertTrue(result.contentUri.toString().contains("fileprovider"))
        result.file.delete()
    }

    @Test
    fun viewModel_surfacesAppCheckErrorOnVisionScanAndRetriesWithForceRefresh() {
        val forceRefreshFlags = mutableListOf<Boolean>()
        val failingVisionService = FirebaseAiVisionService(
            appCheckVerifier = { forceRefresh ->
                forceRefreshFlags.add(forceRefresh)
                AppCheckVerificationResult.Unavailable(
                    reason = "Firebase App Check token is invalid.",
                    userMessage = "App verification failed in preview/dev mode (App Check token invalid). Tap Refresh & Retry.",
                    diagnosticDetails = "Check debug token in Firebase Console.",
                    isInvalidToken = true
                )
            }
        )
        val viewModel = TvaViewModel(
            repository = TvaRepository(
                db = FirebaseFirestore.getInstance(),
                firebaseAiVisionService = failingVisionService
            ),
            currentUserId = TvaViewModel.GUEST_USER_ID,
            isGuestMode = true
        )

        val bmp = sampleBitmap()
        viewModel.startVisionScan(
            bitmap = bmp,
            vehicleType = ScanVehicleType.JCB,
            scanMode = VisionScanMode.COMPONENT_INSPECTION,
            userDescription = "Leak near hydraulic pump",
            languageCode = "en",
            forceRefreshAppCheck = false
        )

        repeat(60) {
            Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
            if (viewModel.visionScanState.value is VisionAnalysisUiState.Error) return@repeat
            Thread.sleep(25)
        }

        val errState = viewModel.visionScanState.value as? VisionAnalysisUiState.Error
        assertNotNull(errState)
        assertTrue(errState!!.isAppCheckError)
        assertTrue(errState.canRetry)
        assertEquals(listOf(false), forceRefreshFlags)

        viewModel.startVisionScan(
            bitmap = bmp,
            vehicleType = ScanVehicleType.JCB,
            scanMode = VisionScanMode.COMPONENT_INSPECTION,
            userDescription = "Leak near hydraulic pump",
            languageCode = "en",
            forceRefreshAppCheck = true
        )

        repeat(60) {
            Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
            if (forceRefreshFlags.size >= 2 && viewModel.visionScanState.value is VisionAnalysisUiState.Error) return@repeat
            Thread.sleep(25)
        }

        assertEquals(listOf(false, true), forceRefreshFlags)
    }

    @Test
    fun photoScannerScreen_displaysControlsLoadingErrorAndStructuredReportWithHistory() {
        val report = sampleReport()
        val catalog = VisionCatalogMatcher.match(report)
        var activeState by mutableStateOf<VisionAnalysisUiState>(
            VisionAnalysisUiState.Loading(VisionScanStage.ANALYSING_VISUAL)
        )
        var cancelledClicked = false
        var savedNoteId = ""
        var savedNoteValue = ""
        var deletedId = ""
        var followUpAsked = ""

        val historyItem = VisionHistoryMapper.toEntity(
            scanId = "vscan_hist_1",
            userId = "guest_user",
            report = report,
            userNotes = "Yard tractor #7",
            localImagePath = "",
            thumbnailBase64 = "",
            followUpTurns = emptyList()
        )

        composeTestRule.setContent {
            TvaThemeProvider {
                PhotoScannerScreen(
                    photoScanState = AiLoadState.Idle,
                    bookmarks = emptyList(),
                    onAnalyzeEngineScan = { _, _, _, _ -> },
                    onClearScan = {},
                    onToggleBookmark = { _, _, _, _ -> },
                    onSaveRepairOrder = { _, _, _, _, _, _, _, _ -> },
                    onOpenDtc = {},
                    onFindPart = {},
                    onBack = {},
                    visionScanState = activeState,
                    visionFollowUpTurns = listOf(
                        VisionFollowUpTurn(
                            id = "turn_1",
                            isUser = false,
                            text = "Stop immediately whenever oil pressure warning turns solid red."
                        )
                    ),
                    visionScanHistory = listOf(historyItem),
                    onCancelVisionScan = { cancelledClicked = true },
                    onAskVisionFollowUp = { _, q, _, _ -> followUpAsked = q },
                    onUpdateSavedScanNotes = { id, notes ->
                        savedNoteId = id
                        savedNoteValue = notes
                    },
                    onDeleteSavedVisionScan = { id, _ -> deletedId = id }
                )
            }
        }

        // Top tabs, vehicle chips, and loading indicator
        composeTestRule.onNodeWithTag("vision_tab_new_scan").assertIsDisplayed()
        composeTestRule.onNodeWithTag("vision_tab_history").assertIsDisplayed()
        composeTestRule.onNodeWithTag("scanner_mode_CAMERA").assertIsDisplayed()
        composeTestRule.onNodeWithTag("scanner_mode_GALLERY").assertIsDisplayed()
        composeTestRule.onNodeWithTag("scanner_mode_PRESETS").assertIsDisplayed()

        composeTestRule.onNodeWithTag("engine_scanner_lazy_column")
            .performScrollToNode(hasTestTag("vision_loading_card"))
        composeTestRule.onNodeWithTag("vision_loading_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("vision_cancel_scan_button").performClick()
        assertTrue(cancelledClicked)

        // Transition to non-automotive Error state
        activeState = VisionAnalysisUiState.Error(
            userMessage = "No automotive part or dashboard warning symbol was recognized in this image.",
            troubleshootingHint = "Take a closer photo of an automotive component.",
            isNonAutomotive = true,
            canRetry = true
        )
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("engine_scanner_lazy_column")
            .performScrollToNode(hasTestTag("vision_error_card"))
        composeTestRule.onNodeWithTag("vision_error_card").assertIsDisplayed()
        composeTestRule.onNodeWithText("Non-Automotive Image").assertIsDisplayed()

        // Transition to Structured Success Report + Follow-up Chat
        activeState = VisionAnalysisUiState.Success(
            report = report,
            relatedCatalog = catalog,
            savedScanId = null
        )
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("engine_scanner_lazy_column")
            .performScrollToNode(hasTestTag("photo_analysis_result_card"))
        composeTestRule.onNodeWithTag("photo_analysis_result_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("vision_immediate_action_banner").assertIsDisplayed()

        composeTestRule.onNodeWithTag("engine_scanner_lazy_column")
            .performScrollToNode(hasTestTag("vision_followup_chat_card"))
        composeTestRule.onNodeWithTag("vision_followup_chat_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("vision_followup_input").performTextInput("Which oil grade fits 3DX?")
        composeTestRule.onNodeWithTag("vision_followup_send_button").performClick()
        assertEquals("Which oil grade fits 3DX?", followUpAsked)

        // Switch to History tab & test search / edit notes / delete
        composeTestRule.onNodeWithTag("vision_tab_history").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("vision_history_card_vscan_hist_1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("vision_history_edit_notes_vscan_hist_1").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("vision_edit_notes_dialog_input").performTextInput(" Checked")
        composeTestRule.onNodeWithTag("vision_edit_notes_save_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals("vscan_hist_1", savedNoteId)
        assertTrue(savedNoteValue.contains("Checked"))

        composeTestRule.onNodeWithTag("vision_history_delete_vscan_hist_1").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("vision_delete_confirm_button").performClick()
        assertEquals("vscan_hist_1", deletedId)
    }

    @Test
    fun photoScannerScreen_supportsAllSixVehiclesAndHindiDiagnosticSections() {
        val hindiReport = sampleReport(
            identification = "JCB हाइड्रोलिक बूम सिलेंडर सील रिसाव",
            severity = VisionSeverity.CAUTION
        ).copy(
            vehicleType = ScanVehicleType.EXCAVATOR,
            languageCode = "hi",
            immediateAction = "भारी लोड न उठाएं और पहले हाइड्रोलिक ऑयल स्तर जांचें।"
        )

        var activeState by mutableStateOf<VisionAnalysisUiState>(
            VisionAnalysisUiState.Success(
                report = hindiReport,
                relatedCatalog = VisionCatalogMatcher.match(hindiReport),
                savedScanId = null
            )
        )

        composeTestRule.setContent {
            TvaThemeProvider {
                PhotoScannerScreen(
                    photoScanState = AiLoadState.Idle,
                    bookmarks = emptyList(),
                    onAnalyzeEngineScan = { _, _, _, _ -> },
                    onClearScan = {},
                    onToggleBookmark = { _, _, _, _ -> },
                    onSaveRepairOrder = { _, _, _, _, _, _, _, _ -> },
                    onOpenDtc = {},
                    onFindPart = {},
                    onBack = {},
                    visionScanState = activeState
                )
            }
        }

        // All 6 requested vehicle types are present as interactive selectors
        listOf("JCB", "EXCAVATOR", "TRUCK_BUS", "CAR", "TWO_WHEELER", "TRACTOR").forEach { vtId ->
            composeTestRule.onNodeWithTag("engine_scanner_lazy_column")
                .performScrollToNode(hasTestTag("vision_vehicle_$vtId"))
            composeTestRule.onNodeWithTag("vision_vehicle_$vtId").assertIsDisplayed()
        }

        // Hindi sections for Problem, Causes, Severity, Solutions, and Safety Advice render properly
        composeTestRule.onNodeWithTag("engine_scanner_lazy_column")
            .performScrollToNode(hasTestTag("photo_analysis_result_card"))
        composeTestRule.onNodeWithText("समस्या व पहचान (Problem Overview)").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("संभावित कारण व दोष (1)").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("समाधान व मरम्मत (Solutions)").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("सुरक्षा सलाह व सावधानियाँ (Safety Advice)").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun localVisionHistoryStore_persistsScansAcrossRestarts() {
        val store = VisionLocalHistoryStore(context)
        val report = sampleReport(identification = "Tractor PTO Shaft Seal")
            .copy(vehicleType = ScanVehicleType.TRACTOR, languageCode = "hi")
        val entity = VisionHistoryMapper.toEntity(
            scanId = "vscan_local_trc_1",
            userId = TvaViewModel.GUEST_USER_ID,
            report = report,
            userNotes = "Farm tractor #2",
            localImagePath = "",
            thumbnailBase64 = "",
            followUpTurns = listOf(
                VisionFollowUpTurn(id = "t1", isUser = true, text = "क्या ट्रैक्टर चला सकते हैं?", languageCode = "hi")
            )
        )

        store.saveAll(listOf(entity))
        val reloaded = VisionLocalHistoryStore(context).loadAll()
        assertEquals(1, reloaded.size)
        assertEquals("TRACTOR", reloaded[0].vehicleType)
        assertEquals("hi", reloaded[0].languageCode)
        assertEquals("Tractor PTO Shaft Seal", reloaded[0].title)
        assertEquals(1, reloaded[0].followUpHistory.size)

        store.saveAll(emptyList())
        assertTrue(VisionLocalHistoryStore(context).loadAll().isEmpty())
    }
}
