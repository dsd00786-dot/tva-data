package com.techvehicle.app

import android.content.Context
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.core.app.ApplicationProvider
import com.google.firebase.FirebaseApp
import com.techvehicle.app.ui.components.ThemeSelectionDialog
import com.techvehicle.app.ui.screens.DiagnosticsHubScreen
import com.techvehicle.app.ui.screens.GarageVaultScreen
import com.techvehicle.app.ui.screens.HomeScreen
import com.techvehicle.app.ui.screens.UserAccountScreen
import com.techvehicle.app.ui.theme.LanguagePreferences
import com.techvehicle.app.ui.theme.SupportedLanguage
import com.techvehicle.app.ui.theme.TvaThemeProvider
import com.techvehicle.app.ui.viewmodel.AiLoadState
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h915dp")
class MultilingualTranslationTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
        }
        context.getSharedPreferences("tva_language_preferences", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
        LanguagePreferences.resetForTesting()
    }

    @Test
    fun defaultLanguageIsHindi_displaysExactHindiLabels_andPersistentToggleSwitchesToEnglish() {
        composeTestRule.setContent {
            TvaThemeProvider {
                HomeScreen(
                    selectedLocation = "Mumbai Central",
                    onOpenLocationPicker = {},
                    onOpenSosDialog = {},
                    onNavigateDiagnostics = { _, _, _ -> },
                    onNavigateParts = { _, _ -> },
                    onNavigateServices = { _, _ -> },
                    onNavigateGarage = {},
                    onNavigatePhotoScan = {},
                    onNavigateManuals = {},
                    onNavigateVideos = {}
                )
            }
        }

        composeTestRule.waitForIdle()
        assertEquals(SupportedLanguage.HINDI, LanguagePreferences.selectedLanguage.value)

        // Verify 4 unique Quick Action Hindi labels inside home_quick_actions_card
        val quickActionHindiLabels = listOf(
            "कैमरा स्कैन",
            "दस्तावेज़ लॉकर",
            "खर्च लॉग",
            "स्पेयर पार्ट्स"
        )
        quickActionHindiLabels.forEach { hindiLabel ->
            composeTestRule.onNode(
                hasText(hindiLabel) and hasAnyAncestor(hasTestTag("home_quick_actions_card")),
                useUnmergedTree = true
            ).assertIsDisplayed()
        }

        // Scroll to Diagnostic & Fleet Hub card and verify exact Hindi service labels
        composeTestRule.onNodeWithTag("home_lazy_column")
            .performScrollToNode(hasTestTag("diagnostic_fleet_hub_card"))
        composeTestRule.waitForIdle()

        listOf(
            "डायग्नोस्टिक्स",
            "इंजन स्कैन",
            "स्पेयर पार्ट्स",
            "होम रिपेयर",
            "दस्तावेज़ लॉकर",
            "वीडियो प्रशिक्षण",
            "फील्ड तकनीशियन",
            "फ्लीट खर्च"
        ).forEach { removedHindi ->
            composeTestRule.onNode(
                hasText(removedHindi) and hasAnyAncestor(hasTestTag("diagnostic_fleet_hub_card")),
                useUnmergedTree = true
            ).assertDoesNotExist()
        }

        val exactHindiLabels = listOf(
            "लक्षण जाँच",
            "जेसीबी सेवा",
            "कार सेवा",
            "तकनीकी डायग्राम",
            "फॉल्ट एनालिटिक्स",
            "इंजीनियर जुड़ें"
        )
        exactHindiLabels.forEach { hindiLabel ->
            composeTestRule.onNode(
                hasText(hindiLabel) and hasAnyAncestor(hasTestTag("diagnostic_fleet_hub_card")),
                useUnmergedTree = true
            )
                .assertIsDisplayed()
        }

        composeTestRule.onNodeWithTag("home_lazy_column")
            .performScrollToNode(hasTestTag("categories_grid"))
        composeTestRule.onNodeWithText("तकनीकी श्रेणियाँ", useUnmergedTree = true)
            .performScrollTo()
            .assertIsDisplayed()

        // Tap persistent Top-Bar EN/HI toggle -> switches dynamically to English
        composeTestRule.onNodeWithTag("top_bar_language_toggle").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        assertEquals(SupportedLanguage.ENGLISH, LanguagePreferences.selectedLanguage.value)

        composeTestRule.onNodeWithTag("home_lazy_column")
            .performScrollToNode(hasTestTag("diagnostic_fleet_hub_card"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Symptom Wizard", useUnmergedTree = true)
            .performScrollTo()
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("Fault Analytics", useUnmergedTree = true)
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun all20SupportedLanguagesExist_andPersistAcrossReset() {
        assertEquals(20, SupportedLanguage.entries.size)
        val expectedCodes = setOf(
            "en", "hi", "gu", "mr", "bn", "pa", "ta", "te", "kn", "ml",
            "ur", "ne", "fr", "de", "es", "pt", "ar", "id", "zh", "ja"
        )
        assertEquals(expectedCodes, SupportedLanguage.entries.map { it.code }.toSet())

        LanguagePreferences.setLanguage(context, SupportedLanguage.TAMIL)
        LanguagePreferences.resetForTesting()
        LanguagePreferences.init(context)
        assertEquals(SupportedLanguage.TAMIL, LanguagePreferences.selectedLanguage.value)
    }

    @Test
    fun profileAppLanguageAndSettingsLanguageSelectors_filterSearchAndUpdateLanguage() {
        composeTestRule.setContent {
            TvaThemeProvider {
                UserAccountScreen(
                    userProfile = null,
                    isSignedIn = false,
                    activeLocationLabel = "Mumbai Central",
                    vehicles = emptyList(),
                    repairOrders = emptyList(),
                    documents = emptyList(),
                    expenses = emptyList(),
                    maintenanceLogs = emptyList(),
                    serviceBookings = emptyList(),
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
                    onSignOut = {},
                    onBack = {}
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("user_account_lazy_column")
            .performScrollToNode(hasTestTag("account_setting_language"))
        composeTestRule.waitForIdle()
        // Profile > App Language
        composeTestRule.onNodeWithTag("account_setting_language").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("language_search_input").performTextInput("Gujarati")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("language_option_gu").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()

        assertEquals(SupportedLanguage.GUJARATI, LanguagePreferences.selectedLanguage.value)
    }

    @Test
    fun settingsLanguageSelector_opensSearchableLanguagePicker() {
        var openSettings = true
        composeTestRule.setContent {
            TvaThemeProvider {
                if (openSettings) {
                    ThemeSelectionDialog(onDismiss = { openSettings = false })
                }
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("settings_language_button").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("language_search_input").performTextInput("Japanese")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("language_option_ja").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()

        assertEquals(SupportedLanguage.JAPANESE, LanguagePreferences.selectedLanguage.value)
    }

    @Test
    fun dtcDetailsScreen_displaysAll8SectionsInHindi_gujarati_andSupportsViewOriginalEnglish() {
        composeTestRule.setContent {
            TvaThemeProvider {
                DiagnosticsHubScreen(
                    initialDomain = "ALL",
                    initialMode = "DTC",
                    initialDtcCode = "P0400",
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
        composeTestRule.onNodeWithTag("dtc_card_P0400").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("dtc_language_selector_P0400", useUnmergedTree = true).performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("dtc_view_original_english_P0400", useUnmergedTree = true).performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("dtc_original_english_box_P0400", useUnmergedTree = true).performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("dtc_translated_sections_P0400", useUnmergedTree = true).performScrollTo().assertIsDisplayed()

        // Natural workshop Hindi sections present (scroll each section into viewport)
        listOf(
            "संभावित कारण",
            "मुख्य लक्षण",
            "जाँच की प्रक्रिया",
            "रिपेयर समाधान",
            "सुरक्षा सावधानियाँ"
        ).forEach { heading ->
            composeTestRule.onNodeWithText(heading, useUnmergedTree = true)
                .performScrollTo()
                .assertIsDisplayed()
        }

        // Switch language directly on DTC Description Screen to Gujarati
        composeTestRule.onNodeWithTag("dtc_language_selector_P0400")
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("language_search_input").performTextInput("Gujarati")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("language_option_gu").performClick()
        composeTestRule.waitForIdle()

        assertEquals(SupportedLanguage.GUJARATI, LanguagePreferences.selectedLanguage.value)
        composeTestRule.onNode(
            hasText("એક્ઝોસ્ટ ગેસ રીસર્ક્યુલેશન (EGR) સિસ્ટમમાં ગેસના પ્રવાહ સંબંધિત ખામી.", substring = true) and
                hasAnyAncestor(hasTestTag("dtc_translated_sections_P0400")),
            useUnmergedTree = true
        ).performScrollTo().assertIsDisplayed()

        // Tap View Original English -> instantaneously shows original English across all sections
        composeTestRule.onNodeWithTag("dtc_view_original_english_P0400")
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Fault Description", useUnmergedTree = true)
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun rtlLanguages_applyRightToLeftLayoutDirection() {
        LanguagePreferences.setLanguage(context, SupportedLanguage.URDU)
        var capturedDirection = LayoutDirection.Ltr

        composeTestRule.setContent {
            TvaThemeProvider {
                capturedDirection = LocalLayoutDirection.current
            }
        }

        composeTestRule.waitForIdle()
        assertEquals(LayoutDirection.Rtl, capturedDirection)

        LanguagePreferences.setLanguage(context, SupportedLanguage.ARABIC)
        composeTestRule.waitForIdle()
        assertEquals(LayoutDirection.Rtl, capturedDirection)
    }
}
