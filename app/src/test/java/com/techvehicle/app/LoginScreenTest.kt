package com.techvehicle.app

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.techvehicle.app.data.firebase.PhoneAuthManager
import com.techvehicle.app.ui.screens.LoginScreen
import com.techvehicle.app.ui.theme.TvaThemeProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h915dp")
class LoginScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Before
    fun setUp() {
        PhoneAuthManager.resetState()
    }

    @Test
    fun phoneOnlyLogin_rendersHeroCardInputAndValidatesTenDigitNumber() {
        composeTestRule.setContent {
            TvaThemeProvider {
                LoginScreen(onAuthSuccess = {})
            }
        }

        composeTestRule.waitForIdle()

        // Core Phone-Only Login UI elements
        composeTestRule.onNodeWithTag("login_screen_root").assertIsDisplayed()
        composeTestRule.onNodeWithTag("tva_brand_logo").assertIsDisplayed()
        composeTestRule.onNodeWithTag("phone_auth_main_card").assertExists()
        composeTestRule.onNodeWithTag("country_code_selector").assertExists()
        composeTestRule.onNodeWithTag("login_phone_number_input").assertExists()
        composeTestRule.onNodeWithTag("send_otp_button").assertExists()

        // Obsolete Email, Registration, Google Sign-In, and Demo elements must NOT exist
        composeTestRule.onNodeWithTag("auth_mode_login").assertDoesNotExist()
        composeTestRule.onNodeWithTag("auth_mode_register").assertDoesNotExist()
        composeTestRule.onNodeWithTag("tab_google_email").assertDoesNotExist()
        composeTestRule.onNodeWithTag("google_signin_button").assertDoesNotExist()
        composeTestRule.onNodeWithTag("login_email_input").assertDoesNotExist()
        composeTestRule.onNodeWithTag("login_password_input").assertDoesNotExist()
        composeTestRule.onNodeWithTag("tab_instant_demo").assertDoesNotExist()
        composeTestRule.onNodeWithTag("quick_fill_9876543210").assertDoesNotExist()

        // Send OTP button requires exactly 10 digits
        composeTestRule.onNodeWithTag("send_otp_button").performScrollTo().assertIsNotEnabled()

        composeTestRule.onNodeWithTag("login_phone_number_input")
            .performScrollTo()
            .performClick()
            .performTextInput("98765")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("send_otp_button").performScrollTo().assertIsNotEnabled()

        composeTestRule.onNodeWithTag("login_phone_number_input")
            .performTextInput("43210")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("send_otp_button").performScrollTo().assertIsEnabled()
    }

    @Test
    fun countryCodeSelector_switchesDialCodeCorrectly() {
        composeTestRule.setContent {
            TvaThemeProvider {
                LoginScreen(onAuthSuccess = {})
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("+91").assertIsDisplayed()
        composeTestRule.onNodeWithTag("country_code_selector").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("United States (+1)", substring = true).performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("+1").assertIsDisplayed()
    }

    @Test
    fun phoneAuthErrorState_displaysErrorBannerInsideCard() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        composeTestRule.setContent {
            TvaThemeProvider {
                LoginScreen(onAuthSuccess = {})
            }
        }

        composeTestRule.waitForIdle()
        // Trigger clean PhoneAuthState.Error without invoking live network calls
        PhoneAuthManager.sendVerificationCode(
            activity = null,
            context = context,
            rawPhone = "9876543210",
            countryCode = "+91",
            scope = CoroutineScope(Dispatchers.Unconfined)
        )
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("phone_auth_error_banner").performScrollTo().assertIsDisplayed()
    }
}
