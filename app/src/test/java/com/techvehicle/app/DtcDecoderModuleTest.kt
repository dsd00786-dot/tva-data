package com.techvehicle.app

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import com.google.firebase.FirebaseApp
import com.techvehicle.app.data.catalog.DtcCodeType
import com.techvehicle.app.data.catalog.DtcDecoderRepository
import com.techvehicle.app.data.catalog.DtcValidator
import com.techvehicle.app.data.catalog.OfflineDtcDatasetLoader
import com.techvehicle.app.data.model.DtcClassification
import com.techvehicle.app.data.network.DtcApiService
import com.techvehicle.app.ui.screens.DiagnosticsHubScreen
import com.techvehicle.app.ui.theme.LanguagePreferences
import com.techvehicle.app.ui.theme.SupportedLanguage
import com.techvehicle.app.ui.theme.TvaThemeProvider
import com.techvehicle.app.ui.viewmodel.AiLoadState
import kotlinx.coroutines.runBlocking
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
@Config(sdk = [34], qualifiers = "w411dp-h915dp")
class DtcDecoderModuleTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
        }
        LanguagePreferences.resetForTesting()
        LanguagePreferences.setLanguage(context, SupportedLanguage.ENGLISH)
    }

    @Test
    fun offlineJsonDataset_loadsAllCoreCodesAnd13Manufacturers() {
        val loaded = OfflineDtcDatasetLoader.loadRecords(context)
        assertTrue("Expected bundled genericDtcDataset.json records to load", loaded.size >= 16)

        val requiredCodes = listOf("P0299", "P0AA6", "B0001", "C0035", "U0100", "SPN-3251")
        requiredCodes.forEach { code ->
            val rec = loaded.firstOrNull { it.code.equals(code, ignoreCase = true) }
            assertNotNull("Expected $code in bundled dataset", rec)
            assertTrue(rec!!.descriptionEn.isNotBlank())
            assertTrue(rec.descriptionHi.isNotBlank())
            assertTrue(rec.diagnosticProcedure.isNotEmpty())
            assertTrue(rec.possibleCauses.isNotEmpty())
            assertTrue(rec.requiredTools.isNotEmpty())
            assertTrue(rec.wiringHarnessChecks.isNotEmpty())
            assertTrue(rec.postRepairVerification.isNotEmpty())
        }

        val repo = DtcDecoderRepository(context)
        val requiredManufacturers = listOf(
            "Generic", "JCB", "Maruti Suzuki", "Tata", "Mahindra",
            "Hyundai", "Kia", "Toyota", "Honda", "VW", "BMW", "Mercedes-Benz", "MG"
        )
        requiredManufacturers.forEach { mfg ->
            val res = repo.searchOffline(query = "", manufacturer = mfg)
            assertTrue("Expected records for manufacturer $mfg", res.records.isNotEmpty())
        }
    }

    @Test
    fun uds3ByteAndSpaceSeparatedSpnJcbCodes_decodeCorrectly() {
        val udsRaw = DtcValidator.validate("029913")
        assertTrue(udsRaw.isValid)
        assertEquals(DtcCodeType.OBD2_POWERTRAIN, udsRaw.codeType)
        assertTrue(udsRaw.standardLabel.contains("UDS Failure Type Byte"))
        assertEquals("P0299-13", udsRaw.normalizedCode)

        val udsPrefixed = DtcValidator.validate("0x029913")
        assertTrue(udsPrefixed.isValid)
        assertEquals("P0299-13", udsPrefixed.normalizedCode)

        val uds7Char = DtcValidator.validate("P029913")
        assertTrue(uds7Char.isValid)
        assertEquals("P0299-13", uds7Char.normalizedCode)

        val spnSpaced = DtcValidator.validate("SPN 3251")
        assertTrue(spnSpaced.isValid)
        assertEquals("SPN-3251", spnSpaced.normalizedCode)

        val jcbSpaced = DtcValidator.validate("JCB 2001")
        assertTrue(jcbSpaced.isValid)
        assertEquals("JCB-2001", jcbSpaced.normalizedCode)

        val repo = DtcDecoderRepository(context)
        val decodedUds = repo.searchOffline("029913")
        assertTrue(decodedUds.records.any { it.code.startsWith("P0299") })

        val spnResult = repo.searchOffline("SPN 3251")
        assertFalse(spnResult.isDynamicRetrieval)
        assertTrue(spnResult.records.any { it.code == "SPN-3251" })
    }

    @Test
    fun repository_filtersByCategoryAndClassification_andProvidesStatsFallback() = runBlocking {
        val repo = DtcDecoderRepository(context)

        assertEquals(
            "https://ais-pre-2e2b5ufxnfsqntrdgk6qhe-92909419036.asia-northeast1.run.app/",
            DtcApiService.defaultBaseUrl()
        )

        val genericRes = repo.searchOffline(
            query = "",
            classification = DtcClassification.GENERIC_OBD2
        )
        assertTrue(genericRes.records.isNotEmpty())
        assertTrue(genericRes.records.all { it.classification == DtcClassification.GENERIC_OBD2 })

        val udsRes = repo.searchOffline(
            query = "",
            classification = DtcClassification.UDS_FAILURE_BYTE
        )
        assertTrue(udsRes.records.isNotEmpty())
        assertTrue(udsRes.records.all { it.classification == DtcClassification.UDS_FAILURE_BYTE })

        val networkRes = repo.searchOffline(query = "", category = "U")
        assertTrue(networkRes.records.isNotEmpty())
        assertTrue(networkRes.records.all { it.category == "U" })

        val stats = repo.fetchStatsWithFallback()
        assertTrue(stats.resolvedTotalCodes() > 900)
    }

    @Test
    fun diagnosticsHubDtcUi_filtersAndOpensFullDossierWithHindiToggleAndRelatedNavigation() {
        composeTestRule.setContent {
            TvaThemeProvider {
                DiagnosticsHubScreen(
                    initialDomain = "ALL",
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
                    onRequestMechanic = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("dtc_industrial_banner").assertIsDisplayed()

        // Search P0299 and open its Full Dossier Screen
        composeTestRule.onNodeWithTag("dtc_search_input").performTextReplacement("P0299")
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("diagnostics_lazy_column")
            .performScrollToNode(hasTestTag("dtc_card_P0299"))
        composeTestRule.onNodeWithTag("dtc_card_P0299").assertIsDisplayed()
        composeTestRule.onNodeWithTag("dtc_verification_P0299", useUnmergedTree = true)
            .assertIsDisplayed()

        composeTestRule.onNodeWithTag("dtc_card_P0299").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("dtc_full_dossier_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("dossier_code_header").assertIsDisplayed()
        composeTestRule.onNodeWithTag("dossier_verification_badge").assertIsDisplayed()

        // Toggle EN / HI language button
        composeTestRule.onNodeWithTag("dossier_language_toggle").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("dossier_description_hi").assertIsDisplayed()
        composeTestRule.onNodeWithTag("dossier_description_en").assertIsDisplayed()

        // Scroll to Related Codes and tap P0400 to switch dossier
        composeTestRule.onNodeWithTag("dossier_lazy_column")
            .performScrollToNode(hasTestTag("dossier_related_code_P0400"))
        composeTestRule.onNodeWithTag("dossier_related_code_P0400").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNode(hasTestTag("dossier_code_header") and hasText("P0400")).assertIsDisplayed()

        // Back button closes dossier back to search list (preserving scroll position)
        composeTestRule.onNodeWithTag("dossier_back_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("dtc_card_P0299").assertIsDisplayed()
        composeTestRule.onNodeWithTag("diagnostics_lazy_column")
            .performScrollToNode(hasTestTag("dtc_industrial_banner"))
        composeTestRule.onNodeWithTag("dtc_industrial_banner").assertIsDisplayed()
    }
}
