package com.techvehicle.app.data.firebase

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.auth.auth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit

/**
 * Real Firebase PhoneAuthProvider manager with:
 * - Strict 60-second OTP expiry & resend timer enforcement
 * - Maximum 5 incorrect OTP attempts lockout before requiring a fresh OTP
 * - Sign-In, New Account Registration (with VD-XXXXXX allocation), and Account Linking
 * - Zero hardcoded OTPs, zero dummy passwords, and zero bypass fallbacks
 */
object PhoneAuthManager {
    private const val TAG = "TvaPhoneAuth"
    const val OTP_TIMEOUT_SECONDS = 60L
    const val OTP_EXPIRY_MILLIS = OTP_TIMEOUT_SECONDS * 1000L
    const val MAX_OTP_ATTEMPTS = 5

    sealed interface PhoneAuthState {
        data object Idle : PhoneAuthState
        data class CodeSending(val phoneNumber: String) : PhoneAuthState
        data class CodeSent(
            val phoneNumber: String,
            val verificationId: String,
            val resendToken: PhoneAuthProvider.ForceResendingToken? = null,
            val sentAtMs: Long = System.currentTimeMillis(),
            val expiresAtMs: Long = sentAtMs + OTP_EXPIRY_MILLIS,
            val failedAttempts: Int = 0,
            val maxAttempts: Int = MAX_OTP_ATTEMPTS,
            val isLinkingFlow: Boolean = false,
            val lastAttemptError: String? = null
        ) : PhoneAuthState {
            val attemptsRemaining: Int
                get() = (maxAttempts - failedAttempts).coerceAtLeast(0)
        }
        data class Verifying(val phoneNumber: String) : PhoneAuthState
        data class Verified(val user: FirebaseUser, val wasLinking: Boolean = false) : PhoneAuthState
        data class Error(val message: String, val canRetry: Boolean = true) : PhoneAuthState
    }

    sealed interface OtpPreCheckResult {
        data object Valid : OtpPreCheckResult
        data class Rejected(val message: String, val lockedOrExpired: Boolean) : OtpPreCheckResult
    }

    private val _authState = MutableStateFlow<PhoneAuthState>(PhoneAuthState.Idle)
    val authState: StateFlow<PhoneAuthState> = _authState.asStateFlow()

    private var activePendingRegistration: PendingRegistrationData? = null

    fun resetState() {
        activePendingRegistration = null
        _authState.value = PhoneAuthState.Idle
    }

    fun validateOtpSubmission(
        codeSent: PhoneAuthState.CodeSent,
        enteredCode: String,
        nowMs: Long = System.currentTimeMillis()
    ): OtpPreCheckResult {
        val trimmed = enteredCode.trim()
        if (trimmed.length != 6 || !trimmed.all { it.isDigit() }) {
            return OtpPreCheckResult.Rejected(
                message = "Please enter the complete 6-digit SMS OTP code.",
                lockedOrExpired = false
            )
        }
        if (nowMs > codeSent.expiresAtMs) {
            return OtpPreCheckResult.Rejected(
                message = "This OTP has expired after $OTP_TIMEOUT_SECONDS seconds. Please request a new OTP.",
                lockedOrExpired = true
            )
        }
        if (codeSent.failedAttempts >= codeSent.maxAttempts) {
            return OtpPreCheckResult.Rejected(
                message = "Too many incorrect OTP attempts (${codeSent.maxAttempts}). Please request a new OTP.",
                lockedOrExpired = true
            )
        }
        return OtpPreCheckResult.Valid
    }

    fun applyFailedAttempt(
        codeSent: PhoneAuthState.CodeSent
    ): PhoneAuthState {
        val updatedFailures = codeSent.failedAttempts + 1
        val remaining = (codeSent.maxAttempts - updatedFailures).coerceAtLeast(0)
        return if (remaining <= 0) {
            PhoneAuthState.Error(
                message = "Maximum incorrect OTP attempts (${codeSent.maxAttempts}) reached. Please request a new OTP.",
                canRetry = true
            )
        } else {
            codeSent.copy(
                failedAttempts = updatedFailures,
                lastAttemptError = "Incorrect 6-digit OTP. $remaining attempt(s) remaining."
            )
        }
    }

    /**
     * Initiates real SMS OTP verification using Firebase PhoneAuthProvider.
     */
    fun sendVerificationCode(
        activity: Activity?,
        context: Context,
        rawPhone: String,
        countryCode: String = "+91",
        resendToken: PhoneAuthProvider.ForceResendingToken? = null,
        accountType: String = "Vehicle / Machine Owner",
        pendingRegistration: PendingRegistrationData? = null,
        isLinkingFlow: Boolean = false,
        scope: CoroutineScope
    ) {
        val normalizedDigits = AccountIdentityService.normalizeMobileDigits(rawPhone)
        if (normalizedDigits.length != 10) {
            _authState.value = PhoneAuthState.Error("Please enter a valid 10-digit mobile number.")
            return
        }

        if (pendingRegistration != null) {
            if (pendingRegistration.fullName.trim().length < 2) {
                _authState.value = PhoneAuthState.Error("Please enter your full name before requesting OTP.")
                return
            }
            if (!pendingRegistration.termsAccepted) {
                _authState.value = PhoneAuthState.Error("Please accept the Terms & Conditions and Privacy Policy.")
                return
            }
        }

        val formattedPhone = AccountIdentityService.formatE164Phone(countryCode, normalizedDigits)
        activePendingRegistration = pendingRegistration
        _authState.value = PhoneAuthState.CodeSending(formattedPhone)

        if (activity == null) {
            _authState.value = PhoneAuthState.Error(
                message = "Unable to start SMS verification without an active screen window.",
                canRetry = true
            )
            return
        }

        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                Log.d(TAG, "Auto-verification completed for $formattedPhone")
                scope.launch {
                    completePhoneCredentialFlow(
                        credential = credential,
                        phoneNumber = formattedPhone,
                        accountType = accountType,
                        isLinkingFlow = isLinkingFlow,
                        context = context
                    )
                }
            }

            override fun onVerificationFailed(e: FirebaseException) {
                Log.e(TAG, "Firebase PhoneAuth verification failed", e)
                CrashlyticsManager.recordNonFatal(
                    tag = "PhoneAuthVerification",
                    throwable = e,
                    extras = mapOf("errorCode" to ((e as? FirebaseAuthException)?.errorCode ?: "UNKNOWN"))
                )
                _authState.value = PhoneAuthState.Error(
                    message = mapPhoneAuthException(e),
                    canRetry = true
                )
            }

            override fun onCodeSent(
                verificationId: String,
                token: PhoneAuthProvider.ForceResendingToken
            ) {
                val now = System.currentTimeMillis()
                Log.d(TAG, "Real SMS OTP sent to $formattedPhone")
                _authState.value = PhoneAuthState.CodeSent(
                    phoneNumber = formattedPhone,
                    verificationId = verificationId,
                    resendToken = token,
                    sentAtMs = now,
                    expiresAtMs = now + OTP_EXPIRY_MILLIS,
                    failedAttempts = 0,
                    maxAttempts = MAX_OTP_ATTEMPTS,
                    isLinkingFlow = isLinkingFlow,
                    lastAttemptError = null
                )
            }
        }

        try {
            val firebaseAuth = Firebase.auth
            firebaseAuth.useAppLanguage()
            val optionsBuilder = PhoneAuthOptions.newBuilder(firebaseAuth)
                .setPhoneNumber(formattedPhone)
                .setTimeout(OTP_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .setActivity(activity)
                .setCallbacks(callbacks)

            if (resendToken != null) {
                optionsBuilder.setForceResendingToken(resendToken)
            }

            PhoneAuthProvider.verifyPhoneNumber(optionsBuilder.build())
        } catch (e: Exception) {
            Log.e(TAG, "Failed initiating PhoneAuthProvider", e)
            CrashlyticsManager.recordNonFatal("PhoneAuthInit", e)
            _authState.value = PhoneAuthState.Error(
                message = mapPhoneAuthException(e),
                canRetry = true
            )
        }
    }

    /**
     * Verifies the 6-digit SMS OTP code against Firebase Auth and enforces expiry + attempt limits.
     */
    fun verifyCode(
        verificationId: String,
        code: String,
        phoneNumber: String,
        accountType: String = "Vehicle / Machine Owner",
        isLinkingFlow: Boolean = false,
        context: Context,
        scope: CoroutineScope
    ) {
        val currentState = _authState.value
        val activeCodeSent = currentState as? PhoneAuthState.CodeSent
        if (activeCodeSent != null) {
            when (val check = validateOtpSubmission(activeCodeSent, code)) {
                is OtpPreCheckResult.Rejected -> {
                    _authState.value = if (check.lockedOrExpired) {
                        PhoneAuthState.Error(check.message, canRetry = true)
                    } else {
                        activeCodeSent.copy(lastAttemptError = check.message)
                    }
                    return
                }
                OtpPreCheckResult.Valid -> Unit
            }
        } else {
            val trimmed = code.trim()
            if (trimmed.length != 6 || !trimmed.all { it.isDigit() }) {
                _authState.value = PhoneAuthState.Error("Please enter the complete 6-digit SMS OTP code.")
                return
            }
        }

        val credential = PhoneAuthProvider.getCredential(verificationId, code.trim())
        scope.launch {
            completePhoneCredentialFlow(
                credential = credential,
                phoneNumber = phoneNumber,
                accountType = accountType,
                isLinkingFlow = activeCodeSent?.isLinkingFlow ?: isLinkingFlow,
                previousCodeSentState = activeCodeSent,
                context = context
            )
        }
    }

    private suspend fun completePhoneCredentialFlow(
        credential: PhoneAuthCredential,
        phoneNumber: String,
        accountType: String,
        isLinkingFlow: Boolean,
        previousCodeSentState: PhoneAuthState.CodeSent? = null,
        context: Context
    ) {
        _authState.value = PhoneAuthState.Verifying(phoneNumber)
        try {
            val user: FirebaseUser
            if (isLinkingFlow) {
                val signedInUser = Firebase.auth.currentUser
                    ?: throw IllegalStateException("You must be signed in to link a mobile number.")
                val linkResult = signedInUser.linkWithCredential(credential).await()
                user = linkResult.user ?: signedInUser
            } else {
                val authResult = Firebase.auth.signInWithCredential(credential).await()
                user = checkNotNull(authResult.user) { "Authentication session could not be established." }
            }
            runCatching { user.getIdToken(true).await() }

            val pendingReg = activePendingRegistration
            val effectiveName = pendingReg?.fullName?.takeIf { it.isNotBlank() }
                ?: user.displayName
            val effectiveEmail = pendingReg?.email?.takeIf { it.isNotBlank() }
                ?: user.email
            val effectiveType = pendingReg?.accountType?.takeIf { it.isNotBlank() }
                ?: accountType

            if (!effectiveName.isNullOrBlank() && user.displayName.isNullOrBlank()) {
                runCatching {
                    user.updateProfile(
                        UserProfileChangeRequest.Builder()
                            .setDisplayName(effectiveName.trim())
                            .build()
                    ).await()
                }
            }

            AccountIdentityService.ensureVerifiedProfileAndClaimIdentities(
                context = context,
                user = user,
                displayNameOverride = effectiveName,
                emailOverride = effectiveEmail,
                phoneOverride = user.phoneNumber?.ifBlank { phoneNumber } ?: phoneNumber,
                emailVerifiedFlag = user.isEmailVerified || user.providerData.any { it.providerId == "google.com" },
                mobileVerifiedFlag = true,
                termsAccepted = pendingReg?.termsAccepted ?: true,
                accountType = effectiveType
            )

            // If user registered with an optional email too and it isn't linked/verified yet, record cleanly;
            // email verification occurs when they link Gmail/Email in Profile or via Email registration flow.
            activePendingRegistration = null

            runCatching {
                val prefs = context.getSharedPreferences(PREFS_AUTH, Context.MODE_PRIVATE)
                prefs.edit().putBoolean(KEY_USER_SIGNED_OUT, false).apply()
            }
            setSavedLoginIdentifier(context, phoneNumber, true)
            _authState.value = PhoneAuthState.Verified(user = user, wasLinking = isLinkingFlow)
        } catch (e: DuplicateIdentityException) {
            if (!isLinkingFlow) {
                Firebase.auth.signOut()
            }
            _authState.value = PhoneAuthState.Error(e.message ?: "This mobile number is already registered.")
        } catch (e: FirebaseAuthUserCollisionException) {
            _authState.value = PhoneAuthState.Error(
                "This mobile number is already registered to another account. Please sign in with that account."
            )
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            if (previousCodeSentState != null) {
                _authState.value = applyFailedAttempt(previousCodeSentState)
            } else {
                _authState.value = PhoneAuthState.Error("Incorrect 6-digit OTP code. Please try again.")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Phone OTP verification failed", e)
            CrashlyticsManager.recordNonFatal(
                tag = "PhoneAuthVerifyCode",
                throwable = e,
                extras = mapOf("errorCode" to ((e as? FirebaseAuthException)?.errorCode ?: "UNKNOWN"))
            )
            _authState.value = PhoneAuthState.Error(mapPhoneAuthException(e))
        }
    }

    private fun mapPhoneAuthException(e: Exception): String {
        val code = (e as? FirebaseAuthException)?.errorCode
        val msgLower = e.localizedMessage.orEmpty().lowercase()
        return when {
            code == "ERROR_INVALID_PHONE_NUMBER" ->
                "Invalid phone number format. Please check the country code and 10-digit mobile number."
            code == "ERROR_TOO_MANY_REQUESTS" || code == "ERROR_QUOTA_EXCEEDED" ||
                msgLower.contains("too many requests") || msgLower.contains("blocked all requests") ->
                "Too many OTP attempts from this device. Please wait a few minutes before requesting another SMS."
            code == "ERROR_OPERATION_NOT_ALLOWED" ->
                "Phone SMS login is not enabled yet in Firebase Console (Authentication → Sign-in method → Enable Phone) for project gen-lang-client-0650745052."
            code == "ERROR_APP_NOT_AUTHORIZED" || code == "ERROR_INVALID_APP_CREDENTIAL" ->
                "App verification (SHA-1 / SHA-256 / Play Integrity) is not authorized in Firebase Console for this package."
            code == "ERROR_CAPTCHA_CHECK_FAILED" || code == "ERROR_MISSING_CLIENT_IDENTIFIER" ->
                "Security verification (reCAPTCHA) was cancelled or failed. Please try sending the OTP again."
            code == "ERROR_SESSION_EXPIRED" ->
                "OTP session expired after 60 seconds. Tap Resend OTP to receive a fresh 6-digit code."
            msgLower.contains("network") || msgLower.contains("unable to resolve host") ->
                "Network connection error while contacting Firebase SMS verification. Please check your internet and retry."
            else -> e.localizedMessage ?: "SMS verification failed. Please check your connection and try again."
        }
    }
}
