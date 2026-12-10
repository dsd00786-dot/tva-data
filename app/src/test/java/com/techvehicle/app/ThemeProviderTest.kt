package com.techvehicle.app

import android.content.Context
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.techvehicle.app.data.firebase.PhoneAuthManager
import com.techvehicle.app.ui.components.ThemeSelectionDialog
import com.techvehicle.app.ui.components.TvaTopHeader
import com.techvehicle.app.ui.screens.HomeScreen
import com.techvehicle.app.ui.screens.LoginScreen
import com.techvehicle.app.ui.theme.AppThemeMode
import com.techvehicle.app.ui.theme.LocalIsDarkTheme
import com.techvehicle.app.ui.theme.LocalThemeController
import com.techvehicle.app.ui.theme.ThemePreferences
import com.techvehicle.app.ui.theme.TvaDarkObsidian
import com.techvehicle.app.ui.theme.TvaLightBg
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
@Config(sdk = [34])
class ThemeProviderTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences("tva_theme_preferences", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
        ThemePreferences.resetForTesting()
        PhoneAuthManager.resetState()
    }

    @Test
    fun tvaThemeProvider_togglesLightAndDarkAndUpdatesColorScheme() {
        ThemePreferences.setDynamicColor(context, false)
        ThemePreferences.setThemeMode(context, AppThemeMode.LIGHT)

        var observedDarkState = true
        var observedBackground = Color.Unspecified

        composeTestRule.setContent {
            TvaThemeProvider {
                val controller = LocalThemeController.current
                observedDarkState = LocalIsDarkTheme.current
                observedBackground = MaterialTheme.colorScheme.background

                TvaTopHeader(
                    locationLabel = "Mumbai Central"
                )
                Text(
                    text = if (controller.isDarkThemeActive) "DARK_ACTIVE" else "LIGHT_ACTIVE"
                )
            }
        }

        composeTestRule.waitForIdle()
        assertFalse(observedDarkState)
        assertEquals(TvaLightBg, observedBackground)
        composeTestRule.onNodeWithText("LIGHT_ACTIVE").assertIsDisplayed()

        // Tap top bar theme toggle button -> switches to Dark Mode
        composeTestRule.onNodeWithTag("top_bar_theme_button").performClick()
        composeTestRule.waitForIdle()

        assertTrue(observedDarkState)
        assertEquals(AppThemeMode.DARK, ThemePreferences.themeMode.value)
        assertEquals(TvaDarkObsidian, observedBackground)
        composeTestRule.onNodeWithText("DARK_ACTIVE").assertIsDisplayed()

        // Tap again -> switches back to Light Mode
        composeTestRule.onNodeWithTag("top_bar_theme_button").performClick()
        composeTestRule.waitForIdle()

        assertFalse(observedDarkState)
        assertEquals(AppThemeMode.LIGHT, ThemePreferences.themeMode.value)
        assertEquals(TvaLightBg, observedBackground)
        composeTestRule.onNodeWithText("LIGHT_ACTIVE").assertIsDisplayed()
    }

    @Test
    fun themeSelectionDialog_persistsSelectedModeAndDynamicColors() {
        ThemePreferences.setThemeMode(context, AppThemeMode.SYSTEM)
        var showDialog by mutableStateOf(true)

        composeTestRule.setContent {
            TvaThemeProvider {
                if (showDialog) {
                    ThemeSelectionDialog(onDismiss = { showDialog = false })
                }
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("theme_option_dark").performClick()
        composeTestRule.waitForIdle()
        assertEquals(AppThemeMode.DARK, ThemePreferences.themeMode.value)

        composeTestRule.onNodeWithTag("theme_option_light").performClick()
        composeTestRule.waitForIdle()
        assertEquals(AppThemeMode.LIGHT, ThemePreferences.themeMode.value)

        composeTestRule.onNodeWithTag("theme_option_system").performClick()
        composeTestRule.waitForIdle()
        assertEquals(AppThemeMode.SYSTEM, ThemePreferences.themeMode.value)

        composeTestRule.onNodeWithTag("theme_dialog_done_button").performClick()
        composeTestRule.waitForIdle()
        assertFalse(showDialog)
    }

    @Test
    fun loginScreen_respectsThemeProviderToggleAndSettingsDialog() {
        ThemePreferences.setDynamicColor(context, false)
        ThemePreferences.setThemeMode(context, AppThemeMode.LIGHT)

        var observedDark = true

        composeTestRule.setContent {
            TvaThemeProvider {
                observedDark = LocalIsDarkTheme.current
                LoginScreen(onAuthSuccess = {})
            }
        }

        composeTestRule.waitForIdle()
        assertFalse(observedDark)

        composeTestRule.onNodeWithTag("login_theme_toggle_button").performClick()
        composeTestRule.waitForIdle()
        assertTrue(observedDark)
        assertEquals(AppThemeMode.DARK, ThemePreferences.themeMode.value)

        // Open ThemeSelectionDialog from LoginScreen and switch to Light
        composeTestRule.onNodeWithTag("login_theme_settings_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("theme_option_light").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        assertFalse(observedDark)
        assertEquals(AppThemeMode.LIGHT, ThemePreferences.themeMode.value)
    }

    @Test
    fun homeScreen_exposesTopBarThemeButtonCallback() {
        var themeDialogOpened = false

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
                    onNavigateVideos = {},
                    onThemeClick = { themeDialogOpened = true }
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("top_bar_theme_button").assertDoesNotExist()
        composeTestRule.onNodeWithTag("top_bar_account_button").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("profile_menu_theme_button").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        assertTrue(themeDialogOpened)
    }
}
