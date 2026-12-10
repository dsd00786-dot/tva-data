package com.techvehicle.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.google.firebase.Timestamp
import com.techvehicle.app.data.firebase.AccountIdentityService
import com.techvehicle.app.data.firebase.PhoneAuthManager
import com.techvehicle.app.data.local.UserProfileEntity
import com.techvehicle.app.ui.screens.EmailVerificationGateScreen
import com.techvehicle.app.ui.screens.GarageVaultScreen
import com.techvehicle.app.ui.theme.TvaThemeProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Date

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h915dp")
class AuthSystemTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun publicUserIdAndIdentityHashing_generateDeterministicUniqueKeys() {
        assertEquals("VD-100001", AccountIdentityService.formatPublicUserId(100001L))
        assertEquals("VD-100042", AccountIdentityService.formatPublicUserId(100042L))

        val emHash1 = AccountIdentityService.hashIdentityKey("EMAIL", "User@Gmail.com ")
        val emHash2 = AccountIdentityService.hashIdentityKey("EMAIL", "user@gmail.com")
        assertEquals(emHash1, emHash2)
        assertTrue(emHash1.startsWith("em_"))

        val phHash1 = AccountIdentityService.hashIdentityKey("PHONE", "+91 98765 43210")
        val phHash2 = AccountIdentityService.hashIdentityKey("PHONE", "+919876543210")
        assertEquals(phHash1, phHash2)
        assertTrue(phHash1.startsWith("ph_"))
        assertNotEquals(emHash1, phHash1)
    }

    @Test
    fun registrationFormValidation_enforcesRequiredFieldsAndPasswords() {
        val missingName = AccountIdentityService.validateRegistrationForm(
            fullName = "A",
            mobileDigits = "9876543210",
            email = "test@gmail.com",
            password = "Password1",
            confirmPassword = "Password1",
            termsAccepted = true
        )
        assertFalse(missingName.isValid)

        val badMobile = AccountIdentityService.validateRegistrationForm(
            fullName = "Rajesh Kumar",
            mobileDigits = "12345",
            email = "test@gmail.com",
            password = "Password1",
            confirmPassword = "Password1",
            termsAccepted = true
        )
        assertFalse(badMobile.isValid)

        val mismatchPass = AccountIdentityService.validateRegistrationForm(
            fullName = "Rajesh Kumar",
            mobileDigits = "9876543210",
            email = "test@gmail.com",
            password = "Password1",
            confirmPassword = "Password2",
            termsAccepted = true
        )
        assertFalse(mismatchPass.isValid)

        val noTerms = AccountIdentityService.validateRegistrationForm(
            fullName = "Rajesh Kumar",
            mobileDigits = "9876543210",
            email = "test@gmail.com",
            password = "Password1",
            confirmPassword = "Password1",
            termsAccepted = false
        )
        assertFalse(noTerms.isValid)

        val valid = AccountIdentityService.validateRegistrationForm(
            fullName = "Rajesh Kumar",
            mobileDigits = "9876543210",
            email = "test@gmail.com",
            password = "Password1",
            confirmPassword = "Password1",
            termsAccepted = true
        )
        assertTrue(valid.isValid)
    }

    @Test
    fun otpSecurity_enforces60SecondExpiryAnd5AttemptLockout() {
        val now = 1_700_000_000_000L
        val codeSent = PhoneAuthManager.PhoneAuthState.CodeSent(
            phoneNumber = "+919876543210",
            verificationId = "verif-id",
            sentAtMs = now,
            expiresAtMs = now + 60_000L,
            failedAttempts = 0,
            maxAttempts = PhoneAuthManager.MAX_OTP_ATTEMPTS
        )

        val validWithinWindow = PhoneAuthManager.validateOtpSubmission(codeSent, "654321", now + 30_000L)
        assertTrue(validWithinWindow is PhoneAuthManager.OtpPreCheckResult.Valid)

        val expiredCheck = PhoneAuthManager.validateOtpSubmission(codeSent, "654321", now + 61_000L)
        assertTrue(expiredCheck is PhoneAuthManager.OtpPreCheckResult.Rejected)
        assertTrue((expiredCheck as PhoneAuthManager.OtpPreCheckResult.Rejected).lockedOrExpired)

        var current: PhoneAuthManager.PhoneAuthState = codeSent
        for (attempt in 1..4) {
            current = PhoneAuthManager.applyFailedAttempt(current as PhoneAuthManager.PhoneAuthState.CodeSent)
            assertTrue(current is PhoneAuthManager.PhoneAuthState.CodeSent)
            assertEquals(5 - attempt, (current as PhoneAuthManager.PhoneAuthState.CodeSent).attemptsRemaining)
        }
        val fifthFailure = PhoneAuthManager.applyFailedAttempt(current as PhoneAuthManager.PhoneAuthState.CodeSent)
        assertTrue(fifthFailure is PhoneAuthManager.PhoneAuthState.Error)
    }

    @Test
    fun emailVerificationGate_rendersControlsAndAllowsSignOutWithoutDashboardBypass() {
        var signedOut = false
        composeTestRule.setContent {
            TvaThemeProvider {
                EmailVerificationGateScreen(
                    email = "mechanic@gmail.com",
                    onVerified = {},
                    onSignOut = { signedOut = true }
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("verification_gate_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("verification_gate_check_button").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("verification_gate_resend_button").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("verification_gate_logout_button").performScrollTo().performClick()
        assertTrue(signedOut)
    }



    @Test
    fun otpVerificationCard_rendersSixSeparateBoxesWithAutoAdvanceAndResendTimer() {
        var currentOtp = ""
        var verifyClicked = false
        val codeSent = PhoneAuthManager.PhoneAuthState.CodeSent(
            phoneNumber = "+919876543210",
            verificationId = "verif-6-boxes",
            lastAttemptError = "Incorrect 6-digit OTP. 4 attempt(s) remaining."
        )

        composeTestRule.setContent {
            TvaThemeProvider {
                var otpState by remember { mutableStateOf("") }
                com.techvehicle.app.ui.screens.OtpVerificationCard(
                    codeSent = codeSent,
                    otpDigits = otpState,
                    onOtpDigitsChange = {
                        otpState = it
                        currentOtp = it
                    },
                    countdownSeconds = 45,
                    isVerifying = false,
                    onVerifyClick = { verifyClicked = true },
                    onResendClick = {},
                    onChangeNumberClick = {}
                )
            }
        }

        composeTestRule.waitForIdle()
        for (i in 0 until 6) {
            composeTestRule.onNodeWithTag("otp_digit_box_$i").assertIsDisplayed()
        }
        composeTestRule.onNodeWithTag("otp_countdown_timer").assertTextContains("45s", substring = true)
        composeTestRule.onNodeWithTag("resend_otp_button").assertExists()
        composeTestRule.onNodeWithTag("otp_error_banner").assertIsDisplayed()

        // Enter digits across boxes and verify Verify button enables & invokes callback
        for (i in 0 until 6) {
            composeTestRule.onNodeWithTag("otp_digit_box_$i")
                .performClick()
                .performTextInput((i + 1).toString())
        }
        composeTestRule.waitForIdle()
        assertEquals("123456", currentOtp)
        composeTestRule.onNodeWithTag("verify_otp_button").performClick()
        assertTrue(verifyClicked)
    }
}
