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
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import com.google.firebase.FirebaseApp
import com.techvehicle.app.data.catalog.DtcCodeType
import com.techvehicle.app.data.catalog.DtcDecoderRepository
import com.techvehicle.app.data.catalog.DtcValidator
import com.techvehicle.app.data.catalog.OfflineDtcDataJsonLoader
import com.techvehicle.app.ui.screens.DiagnosticsHubScreen
import com.techvehicle.app.ui.theme.AppThemeMode
import com.techvehicle.app.ui.theme.LanguagePreferences
import com.techvehicle.app.ui.theme.SupportedLanguage
import com.techvehicle.app.ui.theme.ThemePreferences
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
class OfflineDtcDataJsonTest {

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
    fun bundledDtcDataJson_loadsAll910EntriesAndSearchesBySpnFmiDtcAndEcuOffline() {
        val entries = OfflineDtcDataJsonLoader.loadEntries(context)
        assertEquals(910, entries.size)

        val repo = DtcDecoderRepository(context)

        // 1. Search by bare SPN number
        val spnBare = repo.searchOffline("27")
        assertTrue(spnBare.validation.isValid)
        assertEquals(DtcCodeType.HEAVY_MACHINERY_SPN, spnBare.validation.codeType)
        assertTrue(spnBare.records.any { it.code == "P046C-24" && it.spn == 27 && it.fmi == 0 })
        assertTrue(spnBare.records.any { it.code == "P046C-23" && it.spn == 27 && it.fmi == 1 })

        // 2. Search by SPN + FMI pair
        val spnFmi = repo.searchOffline("SPN 84 FMI 2")
        assertTrue(spnFmi.validation.isValid)
        assertFalse(spnFmi.isDynamicRetrieval)
        assertTrue(spnFmi.records.any { it.code == "P0721-29" && it.spn == 84 && it.fmi == 2 && it.ecuName == "MECU (0x27)" })

        // 3. Search by standalone FMI
        val fmiOnly = repo.searchOffline("FMI 19")
        assertTrue(fmiOnly.validation.isValid)
        assertTrue(fmiOnly.records.isNotEmpty())
        assertTrue(fmiOnly.records.all { it.fmi == 19 })
        assertTrue(fmiOnly.records.any { it.code == "U2B0C-87" && it.spn == 81 })

        // 4. Search by full DTC code & base DTC prefix
        val fullDtc = repo.searchOffline("P046C-24")
        assertTrue(fullDtc.records.any {
            it.code == "P046C-24" &&
                it.spn == 27 &&
                it.fmi == 0 &&
                it.ecuName == "Engine (0x00)" &&
                it.descriptionEn.contains("EGR High Pressure System")
        })
        val baseDtc = repo.searchOffline("P046C")
        assertEquals(2, baseDtc.records.count { it.baseCode == "P046C" })

        // 5. Search by ECU name or hex address
        val byEcuName = repo.searchOffline("DCU (0x3D)")
        assertTrue(byEcuName.validation.isValid)
        assertTrue(byEcuName.records.isNotEmpty())
        assertTrue(byEcuName.records.any { it.ecuName == "DCU (0x3D)" && it.spn == 81 })

        val byRotary = repo.searchOffline("Rotary Encoder")
        assertTrue(byRotary.validation.isValid)
        assertTrue(byRotary.records.isNotEmpty())
        assertEquals("Rotary Encoder (0x68)", byRotary.records.first().ecuName)

        val exactRotaryEcu = repo.searchOffline("Rotary Encoder (0x68)")
        assertTrue(exactRotaryEcu.validation.isValid)
        assertTrue(exactRotaryEcu.records.isNotEmpty())
        assertTrue(exactRotaryEcu.records.all { it.ecuName == "Rotary Encoder (0x68)" })

        // Invalid format remains invalid
        assertEquals(DtcCodeType.INVALID_FORMAT, DtcValidator.validate("INVALID999").codeType)
    }

    @Test
    fun diagnosticsHubUi_searchBySpnAndEcu_opensFullDescriptionOffline() {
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

        // Search by SPN 27
        composeTestRule.onNodeWithTag("dtc_search_input").performTextReplacement("SPN 27")
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("diagnostics_lazy_column")
            .performScrollToNode(hasTestTag("dtc_card_P046C-24"))
        composeTestRule.onAllNodesWithTag("dtc_card_P046C-24").onFirst().assertIsDisplayed()
        composeTestRule.onAllNodesWithTag("dtc_spn_badge_P046C-24", useUnmergedTree = true).onFirst().assertIsDisplayed()
        composeTestRule.onAllNodesWithTag("dtc_ecu_badge_P046C-24", useUnmergedTree = true).onFirst().assertIsDisplayed()

        // Tap card to view full description & SPN/FMI/ECU dossier offline
        composeTestRule.onAllNodesWithTag("dtc_card_P046C-24").onFirst().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("dtc_full_dossier_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("dossier_spn_fmi_ecu_card").assertIsDisplayed()
        composeTestRule.onNode(
            hasText("EGR High Pressure System - EGR valve position feedback signal high error - (Valve, feedback sensor or SC2V)") and
                hasAnyAncestor(hasTestTag("dossier_description_en")),
            useUnmergedTree = true
        ).assertIsDisplayed()
        composeTestRule.onNode(
            hasText("SPN: 27") and hasAnyAncestor(hasTestTag("dossier_spn_chip")),
            useUnmergedTree = true
        ).assertIsDisplayed()
        composeTestRule.onNode(
            hasText("FMI: 0") and hasAnyAncestor(hasTestTag("dossier_fmi_chip")),
            useUnmergedTree = true
        ).assertIsDisplayed()
        composeTestRule.onNode(
            hasText("ECU: Engine (0x00)") and hasAnyAncestor(hasTestTag("dossier_ecu_chip")),
            useUnmergedTree = true
        ).assertIsDisplayed()
    }

    @Test
    fun offlineSearch_isCaseInsensitiveAndTrimmed_acrossDtcSpnFmiDescriptionDomainEcuAndBrand() {
        val repo = DtcDecoderRepository(context)

        // Whitespace-padded & mixed-case queries across all 6 dimensions
        val byDtc = repo.searchOffline("  p046c-24  ")
        assertTrue(byDtc.records.any { it.code == "P046C-24" })

        val bySpn = repo.searchOffline("  spn  27  ")
        assertTrue(bySpn.records.any { it.spn == 27 })

        val byFmi = repo.searchOffline("  fmi 19  ")
        assertTrue(byFmi.records.isNotEmpty() && byFmi.records.all { it.fmi == 19 })

        val byDesc = repo.searchOffline("  egr high pressure system  ")
        assertTrue(byDesc.records.any { it.descriptionEn.contains("EGR High Pressure System", ignoreCase = true) })

        val byDomain = repo.searchOffline("  jcb  ")
        assertTrue(byDomain.records.any { it.domain.equals("JCB", ignoreCase = true) })

        val byEcu = repo.searchOffline("  dcu (0x3d)  ")
        assertTrue(byEcu.records.any { it.ecuName.equals("DCU (0x3D)", ignoreCase = true) })

        val byBrand = repo.searchOffline("  tata  ")
        assertTrue(
            byBrand.records.any {
                it.manufacturer.contains("Tata", ignoreCase = true) ||
                    it.compatibleModels.any { m -> m.contains("Tata", ignoreCase = true) }
            }
        )
    }

    @Test
    fun diagnosticsHubUi_hasOnly4CategoryFilters_friendlyLabels_countAndReset() {
        ThemePreferences.setThemeMode(context, AppThemeMode.DARK)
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

        // 1. Primary category filter row shows ONLY ALL, P (Powertrain), C (Chassis), U (Network)
        composeTestRule.onNodeWithTag("filter_family_ALL").assertIsDisplayed()
        composeTestRule.onNodeWithTag("filter_family_P").assertIsDisplayed()
        composeTestRule.onNodeWithTag("filter_family_C").assertIsDisplayed()
        composeTestRule.onNodeWithTag("filter_family_U").assertIsDisplayed()
        assertEquals(0, composeTestRule.onAllNodesWithTag("filter_family_B").fetchSemanticsNodes().size)
        assertEquals(0, composeTestRule.onAllNodes(hasText("B Body", substring = true, ignoreCase = true)).fetchSemanticsNodes().size)
        assertEquals(0, composeTestRule.onAllNodes(hasText("B (Body)", substring = true, ignoreCase = true)).fetchSemanticsNodes().size)

        // 2. Matching count badge is clearly visible
        composeTestRule.onNodeWithTag("dtc_results_count_badge").assertIsDisplayed()

        // 3. Open Domain & ECU drawer and verify friendly labels instead of raw uppercase underscores
        composeTestRule.onNodeWithTag("filter_more_toggle").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("filter_classification_GENERIC_OBD2").assertIsDisplayed()
        composeTestRule.onNode(
            hasText("Generic OBD-II") and hasAnyAncestor(hasTestTag("filter_classification_GENERIC_OBD2")),
            useUnmergedTree = true
        ).assertIsDisplayed()
        assertEquals(0, composeTestRule.onAllNodes(hasText("GENERIC_OBD2")).fetchSemanticsNodes().size)
        assertEquals(0, composeTestRule.onAllNodes(hasText("MANUFACTURER_SPECIFIC")).fetchSemanticsNodes().size)
        assertEquals(0, composeTestRule.onAllNodes(hasText("UDS_FAILURE_BYTE")).fetchSemanticsNodes().size)
        assertEquals(0, composeTestRule.onAllNodes(hasText("HEAVY_EQUIPMENT_SPN_FMI")).fetchSemanticsNodes().size)

        // 4. Filter by P (Powertrain) & search with whitespace; verify Reset restores defaults
        composeTestRule.onNodeWithTag("filter_family_P").performClick()
        composeTestRule.onNodeWithTag("dtc_search_input").performTextReplacement("  27  ")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("dtc_reset_filters_button").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        assertEquals(0, composeTestRule.onAllNodesWithTag("dtc_reset_filters_button").fetchSemanticsNodes().size)
    }
}
