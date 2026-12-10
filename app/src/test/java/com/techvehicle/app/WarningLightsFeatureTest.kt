package com.techvehicle.app

import android.content.Context
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.techvehicle.app.data.catalog.WarningIndicatorColor
import com.techvehicle.app.data.catalog.WarningLightCategory
import com.techvehicle.app.data.catalog.WarningLightSeverity
import com.techvehicle.app.data.catalog.WarningLightsCatalog
import com.techvehicle.app.data.catalog.WarningLightsNoteStore
import com.techvehicle.app.ui.screens.WarningLightsScreen
import com.techvehicle.app.ui.theme.TvaThemeProvider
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
class WarningLightsFeatureTest {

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
        context.getSharedPreferences("tva_warning_light_notes", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
    }

    @Test
    fun catalog_containsAll20WarningLights_andOfflineNoteStorePersists() {
        val symbols = WarningLightsCatalog.allSymbols
        assertTrue("Expected at least 20 warning light symbols", symbols.size >= 20)

        val expectedIds = listOf(
            "oil_pressure", "coolant_temp", "battery_alternator", "brake_handbrake",
            "airbag_srs", "power_steering", "seatbelt", "door_open",
            "check_engine_mil", "abs", "tpms", "dpf_filter",
            "glow_plug", "low_fuel", "water_in_fuel", "traction_esp",
            "washer_fluid", "fog_light", "high_beam", "cruise_control"
        )
        expectedIds.forEach { id ->
            val found = symbols.firstOrNull { it.id == id }
            assertTrue("Missing warning light id=$id", found != null)
            assertTrue(found!!.englishName.isNotBlank())
            assertTrue(found.hindiName.isNotBlank())
            assertTrue(found.meaningEn.isNotBlank())
            assertTrue(found.meaningHi.isNotBlank())
            assertTrue(found.immediateActionEn.isNotBlank())
            assertTrue(found.immediateActionHi.isNotBlank())
            assertTrue(found.troubleshootingSteps.isNotEmpty())
        }

        val store = WarningLightsNoteStore(context)
        assertEquals("", store.getNote("oil_pressure"))
        store.saveNote("oil_pressure", "Replaced 5W-30 filter and pressure switch")
        assertEquals("Replaced 5W-30 filter and pressure switch", store.getNote("oil_pressure"))
        assertTrue(store.getAllNotedIds().contains("oil_pressure"))

        store.saveNote("oil_pressure", "   ")
        assertFalse(store.getAllNotedIds().contains("oil_pressure"))
    }

    @Test
    fun homeScreenCard_navigatesToWarningLightsGridScreen() {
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

        composeTestRule.onNodeWithTag("home_lazy_column")
            .performScrollToNode(hasTestTag("home_warning_lights_card"))
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("home_warning_lights_card").assertIsDisplayed()
        composeTestRule.onNodeWithText("Warning Lights of Car").assertIsDisplayed()
        composeTestRule.onNodeWithText("Tap to view all dashboard symbols & solutions").assertIsDisplayed()

        composeTestRule.onNodeWithTag("home_warning_lights_card").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("warning_lights_grid").assertIsDisplayed()
        composeTestRule.onNodeWithTag("warning_filter_ALL").assertIsDisplayed()
        composeTestRule.onNodeWithTag("warning_filter_RED").assertIsDisplayed()
        composeTestRule.onNodeWithTag("warning_filter_YELLOW").assertIsDisplayed()
        composeTestRule.onNodeWithTag("warning_filter_INFO").assertIsDisplayed()
    }

    @Test
    fun warningLightsGrid_filtersSearchesOpensDetailSavesNoteAndReturns() {
        composeTestRule.setContent {
            TvaThemeProvider {
                WarningLightsScreen(onBack = {})
            }
        }
        composeTestRule.waitForIdle()

        // 1. Filter Red (Critical)
        composeTestRule.onNodeWithTag("warning_filter_RED").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("warning_light_card_oil_pressure").assertIsDisplayed()
        composeTestRule.onNodeWithTag("warning_light_card_dpf_filter").assertDoesNotExist()

        // 2. Filter Green/Blue (Info)
        composeTestRule.onNodeWithTag("warning_filter_INFO").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("warning_light_card_high_beam").assertIsDisplayed()
        composeTestRule.onNodeWithTag("warning_light_card_oil_pressure").assertDoesNotExist()

        // 3. Reset to All & Search for DPF
        composeTestRule.onNodeWithTag("warning_filter_ALL").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("warning_lights_search_input").performTextReplacement("DPF")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("warning_light_card_dpf_filter").assertIsDisplayed()
        composeTestRule.onNodeWithTag("warning_light_card_high_beam").assertDoesNotExist()

        // 4. Open DPF Detail View
        composeTestRule.onNodeWithTag("warning_light_card_dpf_filter").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("warning_detail_screen").assertIsDisplayed()
        composeTestRule.onNodeWithText(WarningLightSeverity.WARNING_YELLOW.badgeText).assertIsDisplayed()
        composeTestRule.onNodeWithText("DPF (Diesel Particulate Filter)").assertIsDisplayed()

        // Scroll to verify all sections & Save Note
        composeTestRule.onNodeWithTag("warning_detail_lazy_column")
            .performScrollToNode(hasTestTag("warning_detail_meaning"))
        composeTestRule.onNodeWithText("1. Meaning (Iska Matlab)").assertIsDisplayed()

        composeTestRule.onNodeWithTag("warning_detail_lazy_column")
            .performScrollToNode(hasTestTag("warning_detail_action"))
        composeTestRule.onNodeWithText("2. Immediate Action (Kya Karein)").assertIsDisplayed()

        composeTestRule.onNodeWithTag("warning_detail_lazy_column")
            .performScrollToNode(hasTestTag("warning_detail_steps"))
        composeTestRule.onNodeWithText("3. Step-by-Step Solution (Theek Karne ka Tarika)").assertIsDisplayed()

        composeTestRule.onNodeWithTag("warning_detail_lazy_column")
            .performScrollToNode(hasTestTag("warning_detail_note_input"))
        composeTestRule.onNodeWithTag("warning_detail_note_input")
            .performTextInput("Scorpio-N BS6 soot cleared after 25 min highway regen")
        composeTestRule.onNodeWithTag("warning_detail_save_note_btn").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("warning_detail_note_saved_banner").assertIsDisplayed()
        assertEquals(
            "Scorpio-N BS6 soot cleared after 25 min highway regen",
            WarningLightsNoteStore(context).getNote("dpf_filter")
        )

        // 5. Return to Symbols Grid via Back to Symbols
        composeTestRule.onNodeWithTag("warning_detail_back_to_symbols_btn").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("warning_lights_grid").assertIsDisplayed()

        // 6. Reopen DPF and verify saved note pre-fills
        composeTestRule.onNodeWithTag("warning_light_card_dpf_filter").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("warning_detail_lazy_column")
            .performScrollToNode(hasText("Scorpio-N BS6 soot cleared after 25 min highway regen"))
        composeTestRule.onNodeWithText("Scorpio-N BS6 soot cleared after 25 min highway regen")
            .assertIsDisplayed()
    }

    @Test
    fun catalog_hasNoDuplicates_coversAll18CategoriesAndAllRichBilingualFields() {
        val symbols = WarningLightsCatalog.allSymbols
        assertEquals(50, symbols.size)

        // Zero duplicate IDs or English names
        assertEquals(symbols.size, symbols.map { it.id }.toSet().size)
        assertEquals(symbols.size, symbols.map { it.englishName.lowercase() }.toSet().size)

        // Every one of the 18 categories is represented
        val coveredCategories = symbols.map { it.category }.toSet()
        assertEquals(WarningLightCategory.entries.toSet(), coveredCategories)

        // Every symbol has complete bilingual data & non-empty lists
        symbols.forEach { sym ->
            assertTrue("officialName blank for ${sym.id}", sym.officialName.isNotBlank())
            assertTrue("whyAppearsEn blank for ${sym.id}", sym.whyAppearsEn.isNotBlank())
            assertTrue("whyAppearsHi blank for ${sym.id}", sym.whyAppearsHi.isNotBlank())
            assertTrue("possibleCausesEn empty for ${sym.id}", sym.possibleCausesEn.isNotEmpty())
            assertTrue("possibleCausesHi empty for ${sym.id}", sym.possibleCausesHi.isNotEmpty())
            assertTrue("driveabilitySummaryEn blank for ${sym.id}", sym.driveabilitySummaryEn.isNotBlank())
            assertTrue("driveabilitySummaryHi blank for ${sym.id}", sym.driveabilitySummaryHi.isNotBlank())
            assertTrue("troubleshootingStepsHi empty for ${sym.id}", sym.troubleshootingStepsHi.isNotEmpty())
            assertTrue("preventionTipsEn empty for ${sym.id}", sym.preventionTipsEn.isNotEmpty())
            assertTrue("preventionTipsHi empty for ${sym.id}", sym.preventionTipsHi.isNotEmpty())
            assertTrue("manufacturerNoteEn blank for ${sym.id}", sym.manufacturerNoteEn.isNotBlank())
            assertTrue("manufacturerNoteHi blank for ${sym.id}", sym.manufacturerNoteHi.isNotBlank())
            assertTrue("vehicleTypes empty for ${sym.id}", sym.vehicleTypes.isNotEmpty())
        }

        // All indicator colors including White are represented
        assertTrue(symbols.any { it.indicatorColor == WarningIndicatorColor.WHITE })
        assertTrue(symbols.any { it.indicatorColor == WarningIndicatorColor.BLUE })
        assertTrue(symbols.any { it.indicatorColor == WarningIndicatorColor.GREEN })
    }

    @Test
    fun warningLightsUi_supportsHindiAbbreviationSearch_secondaryFilters_andExpandedDetail() {
        composeTestRule.setContent {
            TvaThemeProvider {
                WarningLightsScreen(onBack = {})
            }
        }
        composeTestRule.waitForIdle()

        // 1. Open secondary filter drawer and filter by JCB / Machinery
        composeTestRule.onNodeWithTag("warning_more_filters_toggle").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("warning_vehicle_filter_JCB").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("warning_lights_grid")
            .performScrollToNode(hasTestTag("warning_light_card_jcb_stabilizer_boom_lock"))
        composeTestRule.onNodeWithTag("warning_light_card_jcb_stabilizer_boom_lock").assertIsDisplayed()
        composeTestRule.onNodeWithTag("warning_light_card_jcb_4wd_engaged").assertIsDisplayed()
        composeTestRule.onNodeWithTag("warning_light_card_rear_seatbelt").assertDoesNotExist()

        // 2. Filter White indicator color inside JCB -> shows 4WD Engaged
        composeTestRule.onNodeWithTag("warning_color_filter_WHITE").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("warning_light_card_jcb_4wd_engaged").assertIsDisplayed()
        composeTestRule.onNodeWithTag("warning_light_card_jcb_stabilizer_boom_lock").assertDoesNotExist()

        // 3. Reset all filters and search by Hindi & Abbreviation ("DEF" / "गियरबॉक्स")
        composeTestRule.onNodeWithTag("warning_reset_all_filters").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("warning_lights_search_input").performTextReplacement("DEF")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("warning_light_card_adblue_level_low").assertIsDisplayed()
        composeTestRule.onNodeWithTag("warning_light_card_adblue_scr_fault").assertIsDisplayed()

        // Search by Hindi keyword
        composeTestRule.onNodeWithTag("warning_lights_search_input").performTextReplacement("गियरबॉक्स")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("warning_light_card_transmission_overheat").assertIsDisplayed()

        // 4. Open Transmission Overheat detail and verify all expanded fields
        composeTestRule.onNodeWithTag("warning_light_card_transmission_overheat").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("warning_detail_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("warning_detail_metadata_pills").assertIsDisplayed()
        composeTestRule.onNodeWithTag("warning_detail_vehicles").assertIsDisplayed()

        composeTestRule.onNodeWithTag("warning_detail_lazy_column")
            .performScrollToNode(hasTestTag("warning_detail_causes"))
        composeTestRule.onNodeWithTag("warning_detail_causes").assertIsDisplayed()

        composeTestRule.onNodeWithTag("warning_detail_lazy_column")
            .performScrollToNode(hasTestTag("warning_detail_prevention"))
        composeTestRule.onNodeWithTag("warning_detail_prevention").assertIsDisplayed()
    }
}
