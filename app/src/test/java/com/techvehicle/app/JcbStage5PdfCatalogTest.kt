package com.techvehicle.app

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import com.google.firebase.FirebaseApp
import com.techvehicle.app.data.catalog.DtcCatalogData
import com.techvehicle.app.data.catalog.DtcCodeType
import com.techvehicle.app.data.catalog.DtcSearchEngine
import com.techvehicle.app.data.catalog.DtcValidator
import com.techvehicle.app.data.catalog.JcbStage5DtcCatalog
import com.techvehicle.app.ui.screens.DiagnosticsHubScreen
import com.techvehicle.app.ui.theme.LanguagePreferences
import com.techvehicle.app.ui.theme.SupportedLanguage
import com.techvehicle.app.ui.theme.TvaThemeProvider
import com.techvehicle.app.ui.viewmodel.AiLoadState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h915dp")
class JcbStage5PdfCatalogTest {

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
    fun all914PdfStageVEntries_loadedWithUniqueIds_andIntegratedIntoVerifiedCatalog() {
        val stage5 = JcbStage5DtcCatalog.records
        assertEquals(914, stage5.size)
        assertEquals(stage5.size, stage5.map { it.id }.toSet().size)

        // First & last rows from pages 1 and 28 of the PDF
        assertEquals("B00B7-29", stage5.first().code)
        assertTrue(stage5.first().manufacturer.contains("MECU (0x27)"))
        assertEquals("Both Front and Rear seat switches active simultaneously", stage5.first().faultDescription)

        assertEquals("U2B21-87", stage5.last().code)
        assertTrue(stage5.last().manufacturer.contains("Engine (0x00)"))
        assertTrue(stage5.last().faultDescription.contains("JCBPM12"))

        // Verified catalog retains base records plus all Stage V PDF records
        assertTrue(DtcCatalogData.verifiedDtcRecords.size > 914)
        assertTrue(DtcCatalogData.verifiedDtcRecords.any { it.code == "P0400" })
        assertTrue(DtcCatalogData.verifiedDtcRecords.any { it.code == "JCB-2001" })
        assertTrue(DtcCatalogData.verifiedDtcRecords.any { it.code == "U2B21-87" })
    }

    @Test
    fun dtcValidatorAndSearchEngine_supportStageVHephenatedCodesMultiEcuAndEcuFiltering() {
        val codesToValidate = listOf("B00B7-29", "C1200-16", "P0001-13", "P2BA7-68", "U1900-16", "U2B21-87")
        codesToValidate.forEach { code ->
            val v = DtcValidator.validate(code)
            assertTrue("Expected $code to validate cleanly", v.isValid)
            assertEquals(DtcCodeType.HEAVY_MACHINERY_JCB, v.codeType)
        }

        // Duplicate code across multiple ECUs (P0116-86 appears on Front Cluster 0x21 and Display 0x28)
        val multiEcu = DtcSearchEngine.search("P0116-86")
        assertFalse(multiEcu.isDynamicRetrieval)
        assertEquals(2, multiEcu.records.size)
        assertTrue(multiEcu.records.any { it.manufacturer.contains("Front Cluster (0x21)") })
        assertTrue(multiEcu.records.any { it.manufacturer.contains("Display (0x28)") })

        // ECU filter restricts to specific ECU Source Address
        val livelinkOnly = DtcSearchEngine.search(query = "", selectedDomain = "JCB", selectedEcu = "Livelink (0x4A)")
        assertEquals(11, livelinkOnly.records.size)
        assertTrue(livelinkOnly.records.all { it.manufacturer.contains("Livelink (0x4A)") })

        // Prefix search for 5-char root finds hyphenated PDF code
        val imvPrefix = DtcSearchEngine.search("P0001")
        assertFalse(imvPrefix.isDynamicRetrieval)
        assertTrue(imvPrefix.records.any { it.code == "P0001-13" })
    }

    @Test
    fun diagnosticsHubScreen_showsStageVPdfCatalogCard_andFiltersPdfDtcsInUi() {
        composeTestRule.setContent {
            TvaThemeProvider {
                DiagnosticsHubScreen(
                    initialDomain = "ALL",
                    initialMode = "DASHBOARD",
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
        composeTestRule.onNodeWithTag("diagnostics_lazy_column")
            .performScrollToNode(hasTestTag("card_jcb_stage5_pdf_catalog"))
        composeTestRule.onNodeWithTag("card_jcb_stage5_pdf_catalog")
            .assertIsDisplayed()
            .performClick()
        composeTestRule.waitForIdle()

        // Search for PDF DTC B00B7-29 and verify ECU & description appear cleanly
        composeTestRule.onNodeWithTag("dtc_search_input").performTextReplacement("B00B7-29")
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("diagnostics_lazy_column")
            .performScrollToNode(hasTestTag("dtc_card_B00B7-29"))
        composeTestRule.onAllNodesWithTag("dtc_card_B00B7-29").onFirst().assertIsDisplayed()
        composeTestRule.onAllNodes(
            hasText("MECU (0x27)", substring = true) and hasAnyAncestor(hasTestTag("dtc_card_B00B7-29")),
            useUnmergedTree = true
        ).onFirst().assertIsDisplayed()
        composeTestRule.onNodeWithText(
            "Both Front and Rear seat switches active simultaneously",
            useUnmergedTree = true
        ).assertIsDisplayed()
    }
}
