package com.techvehicle.app.data.firebase

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.auth.auth
import com.techvehicle.app.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private const val AUTH_TAG = "Auth"

internal fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        trySend(firebaseAuth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

internal tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

internal const val PREFS_AUTH = "tva_auth_prefs"
internal const val KEY_USER_SIGNED_OUT = "user_signed_out"
private const val KEY_REMEMBER_LOGIN = "remember_login_id"

fun getSavedLoginIdentifier(context: Context): String {
    return try {
        context.getSharedPreferences(PREFS_AUTH, Context.MODE_PRIVATE)
            .getString(KEY_REMEMBER_LOGIN, "") ?: ""
    } catch (_: Exception) {
        ""
    }
}

fun setSavedLoginIdentifier(context: Context, identifier: String, remember: Boolean) {
    try {
        val prefs = context.getSharedPreferences(PREFS_AUTH, Context.MODE_PRIVATE)
        if (remember && identifier.isNotBlank()) {
            prefs.edit().putString(KEY_REMEMBER_LOGIN, identifier.trim()).apply()
        } else {
            prefs.edit().remove(KEY_REMEMBER_LOGIN).apply()
        }
    } catch (_: Exception) {}
}

private fun markSignedIn(context: Context) {
    runCatching {
        context.getSharedPreferences(PREFS_AUTH, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_USER_SIGNED_OUT, false)
            .apply()
    }
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
) {
    val isSignedOut = runCatching {
        context.getSharedPreferences(PREFS_AUTH, Context.MODE_PRIVATE)
            .getBoolean(KEY_USER_SIGNED_OUT, false)
    }.getOrDefault(false)
    if (isSignedOut) {
        onUnauthenticated()
        return
    }

    val existingUser = Firebase.auth.currentUser
    if (existingUser != null) {
        if (AccountIdentityService.isUserSessionVerified(existingUser)) {
            onAuthSuccess()
        } else {
            onUnauthenticated()
        }
        return
    }

    val clientId = runCatching { context.getString(R.string.default_web_client_id) }.getOrNull()
    if (clientId.isNullOrBlank()) {
        onUnauthenticated()
        return
    }

    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()

    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    scope.launch {
        try {
            val activityContext = context.findActivity() ?: context
            val result = credentialManager.getCredential(activityContext, request)
            val credential = result.credential
            if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleIdToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
                val authCredential = GoogleAuthProvider.getCredential(googleIdToken, null)
                val authResult = Firebase.auth.signInWithCredential(authCredential).await()
                val signedInUser = authResult.user
                if (signedInUser != null) {
                    AccountIdentityService.ensureVerifiedProfileAndClaimIdentities(
                        context = context,
                        user = signedInUser,
                        emailVerifiedFlag = true,
                        termsAccepted = true
                    )
                    markSignedIn(context)
                    onAuthSuccess()
                } else {
                    onUnauthenticated()
                }
            } else {
                onUnauthenticated()
            }
        } catch (_: Exception) {
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    accountType: String = "Vehicle / Machine Owner",
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onAuthError("Google Sign-In configuration missing: default_web_client_id not found.")
        return
    }

    val activity = context.findActivity()
    if (activity == null) {
        onAuthError("Unable to launch Google Sign-In dialog from non-Activity context.")
        return
    }

    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()

    scope.launch {
        try {
            val result = credentialManager.getCredential(activity, request)
            val credential = result.credential
            if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleIdToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
                val authCredential = GoogleAuthProvider.getCredential(googleIdToken, null)
                val authResult = Firebase.auth.signInWithCredential(authCredential).await()
                val user = checkNotNull(authResult.user) { "Google authentication failed to return user." }

                AccountIdentityService.ensureVerifiedProfileAndClaimIdentities(
                    context = context,
                    user = user,
                    emailVerifiedFlag = true,
                    termsAccepted = true,
                    accountType = accountType
                )
                markSignedIn(context)
                onAuthSuccess()
            } else {
                onAuthError("Unexpected credential type received from Google Sign-In.")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w(AUTH_TAG, "Google Sign-In cancelled: ${e.message}")
            onAuthCancelled()
        } catch (e: DuplicateIdentityException) {
            Firebase.auth.signOut()
            onAuthError(e.message ?: "This Gmail account is already linked to another VD user.")
        } catch (e: Exception) {
            Log.e(AUTH_TAG, "Google Sign-In failed", e)
            CrashlyticsManager.recordNonFatal("GoogleSignIn", e)
            onAuthError(e.localizedMessage ?: "Sign in with Google failed.")
        }
    }
}

fun linkGoogleAccountToCurrentUser(
    context: Context,
    credentialManager: CredentialManager,
    onSuccess: (String) -> Unit,
    onError: (String) -> Unit,
    scope: CoroutineScope,
    onCancelled: () -> Unit = {}
) {
    val currentUser = Firebase.auth.currentUser
    if (currentUser == null) {
        onError("You must be signed in to link a Gmail account.")
        return
    }
    val clientId = runCatching { context.getString(R.string.default_web_client_id) }.getOrNull()
    if (clientId.isNullOrBlank()) {
        onError("Google Sign-In configuration missing.")
        return
    }
    val activity = context.findActivity()
    if (activity == null) {
        onError("Active screen required to link Google account.")
        return
    }

    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()

    scope.launch {
        try {
            val result = credentialManager.getCredential(activity, request)
            val credential = result.credential
            if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleIdToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
                val authCredential = GoogleAuthProvider.getCredential(googleIdToken, null)
                val linkedResult = currentUser.linkWithCredential(authCredential).await()
                val updatedUser = linkedResult.user ?: currentUser
                val googleEmail = updatedUser.providerData
                    .firstOrNull { it.providerId == "google.com" }?.email
                    ?: updatedUser.email.orEmpty()

                AccountIdentityService.ensureVerifiedProfileAndClaimIdentities(
                    context = context,
                    user = updatedUser,
                    emailOverride = googleEmail,
                    emailVerifiedFlag = true
                )
                onSuccess("Verified Gmail ($googleEmail) linked to your VD account.")
            } else {
                onError("Unexpected credential type received.")
            }
        } catch (_: GetCredentialCancellationException) {
            onCancelled()
        } catch (e: FirebaseAuthUserCollisionException) {
            onError("This Gmail account is already registered to another VD account.")
        } catch (e: DuplicateIdentityException) {
            onError(e.message ?: "This Gmail account is already registered to another VD account.")
        } catch (e: Exception) {
            Log.e(AUTH_TAG, "Link Google failed", e)
            onError(e.localizedMessage ?: "Failed to link Gmail account.")
        }
    }
}

fun linkEmailPasswordToCurrentUser(
    context: Context,
    email: String,
    password: String,
    onVerificationSent: (String) -> Unit,
    onError: (String) -> Unit,
    scope: CoroutineScope
) {
    val currentUser = Firebase.auth.currentUser
    if (currentUser == null) {
        onError("Please sign in first to link an email address.")
        return
    }
    val cleanEmail = email.trim()
    if (!AccountIdentityService.isValidEmail(cleanEmail)) {
        onError("Please enter a valid Gmail or email address.")
        return
    }
    if (!AccountIdentityService.isStrongPassword(password)) {
        onError("Password must be at least 8 characters and include both letters and numbers.")
        return
    }

    scope.launch {
        try {
            val emailCred = EmailAuthProvider.getCredential(cleanEmail, password)
            val linkedResult = currentUser.linkWithCredential(emailCred).await()
            val updatedUser = linkedResult.user ?: currentUser
            runCatching { updatedUser.sendEmailVerification().await() }

            AccountIdentityService.ensureVerifiedProfileAndClaimIdentities(
                context = context,
                user = updatedUser,
                emailOverride = cleanEmail,
                emailVerifiedFlag = updatedUser.isEmailVerified
            )
            onVerificationSent(
                "Email linked! Open the verification link sent to $cleanEmail and then tap Verify Status."
            )
        } catch (_: FirebaseAuthUserCollisionException) {
            onError("This Gmail/email is already associated with another account.")
        } catch (e: FirebaseAuthWeakPasswordException) {
            onError(e.localizedMessage ?: "Please choose a stronger password.")
        } catch (e: Exception) {
            Log.e(AUTH_TAG, "Link email failed", e)
            onError(e.localizedMessage ?: "Unable to link email address.")
        }
    }
}

fun signInWithEmail(
    context: Context,
    identifier: String,
    password: String,
    rememberMe: Boolean,
    onAuthSuccess: () -> Unit,
    onEmailVerificationRequired: (String) -> Unit = {},
    onAuthError: (String) -> Unit,
    scope: CoroutineScope
) {
    val cleanEmail = identifier.trim()
    if (cleanEmail.isBlank() || !AccountIdentityService.isValidEmail(cleanEmail)) {
        onAuthError("Please enter a valid registered Gmail / email address (or use Mobile OTP for phone numbers).")
        return
    }
    if (password.isBlank()) {
        onAuthError("Please enter your password.")
        return
    }

    setSavedLoginIdentifier(context, cleanEmail, rememberMe)

    scope.launch {
        try {
            val result = Firebase.auth.signInWithEmailAndPassword(cleanEmail, password).await()
            val user = checkNotNull(result.user) { "Authentication session unavailable." }
            runCatching { user.reload().await() }

            if (!AccountIdentityService.isUserSessionVerified(user)) {
                runCatching { user.sendEmailVerification().await() }
                onEmailVerificationRequired(user.email ?: cleanEmail)
                return@launch
            }

            AccountIdentityService.ensureVerifiedProfileAndClaimIdentities(
                context = context,
                user = user,
                emailOverride = cleanEmail,
                emailVerifiedFlag = user.isEmailVerified
            )
            markSignedIn(context)
            onAuthSuccess()
        } catch (_: FirebaseAuthInvalidUserException) {
            onAuthError("No account found for this email. Please create a new account.")
        } catch (_: FirebaseAuthInvalidCredentialsException) {
            onAuthError("Incorrect email or password. Please verify and try again.")
        } catch (e: FirebaseAuthException) {
            Log.e(AUTH_TAG, "Email login failed", e)
            val msg = if (e.errorCode == "ERROR_OPERATION_NOT_ALLOWED") {
                "Email/Password sign-in is not enabled in Firebase Console (Authentication -> Sign-in method -> Email/Password). Use 'Continue with Google (Gmail)' to sign in immediately."
            } else {
                e.localizedMessage ?: "Login failed. Check your credentials and internet connection."
            }
            onAuthError(msg)
        } catch (e: Exception) {
            Log.e(AUTH_TAG, "Email login failed", e)
            onAuthError(e.localizedMessage ?: "Login failed. Check your credentials and internet connection.")
        }
    }
}

fun signUpWithEmail(
    context: Context,
    fullName: String,
    mobileNumber: String,
    email: String,
    password: String,
    confirmPassword: String,
    termsAccepted: Boolean,
    accountType: String,
    onEmailVerificationRequired: (email: String) -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope
) {
    val validation = AccountIdentityService.validateRegistrationForm(
        fullName = fullName,
        mobileDigits = mobileNumber,
        email = email,
        password = password,
        confirmPassword = confirmPassword,
        termsAccepted = termsAccepted,
        requirePassword = true
    )
    if (!validation.isValid) {
        onAuthError(validation.errorMessage ?: "Please check all registration fields.")
        return
    }

    val cleanName = fullName.trim()
    val cleanMobile = AccountIdentityService.formatE164Phone("+91", mobileNumber)
    val cleanEmail = email.trim()

    scope.launch {
        try {
            val result = Firebase.auth.createUserWithEmailAndPassword(cleanEmail, password).await()
            val user = checkNotNull(result.user) { "Failed to create account." }

            runCatching {
                user.updateProfile(
                    UserProfileChangeRequest.Builder()
                        .setDisplayName(cleanName)
                        .build()
                ).await()
            }

            // Send mandatory verification email before granting dashboard access
            user.sendEmailVerification().await()

            // Allocate VD-XXXXXX & persist unverified initial profile (emailVerified = false, mobileVerified = false)
            AccountIdentityService.ensureVerifiedProfileAndClaimIdentities(
                context = context,
                user = user,
                displayNameOverride = cleanName,
                emailOverride = cleanEmail,
                phoneOverride = cleanMobile,
                emailVerifiedFlag = false,
                mobileVerifiedFlag = false,
                termsAccepted = true,
                accountType = accountType
            )

            onEmailVerificationRequired(cleanEmail)
        } catch (_: FirebaseAuthWeakPasswordException) {
            onAuthError("Password is too weak. Use at least 8 characters with letters and numbers.")
        } catch (_: FirebaseAuthUserCollisionException) {
            onAuthError("An account with this Gmail/email already exists. Please log in instead.")
        } catch (_: FirebaseAuthInvalidCredentialsException) {
            onAuthError("Invalid email address format.")
        } catch (e: FirebaseAuthException) {
            Log.e(AUTH_TAG, "Sign up failed", e)
            val msg = if (e.errorCode == "ERROR_OPERATION_NOT_ALLOWED") {
                "Email/Password registration is not enabled in Firebase Console (Authentication -> Sign-in method -> Email/Password). Use 'Quick Register with Google' to create your account immediately."
            } else {
                e.localizedMessage ?: "Registration failed. Please check your network and try again."
            }
            onAuthError(msg)
        } catch (e: Exception) {
            Log.e(AUTH_TAG, "Sign up failed", e)
            onAuthError(e.localizedMessage ?: "Registration failed. Please check your network and try again.")
        }
    }
}

fun checkEmailVerificationAndFinalize(
    context: Context,
    onVerified: () -> Unit,
    onNotYetVerified: (String) -> Unit,
    scope: CoroutineScope
) {
    val user = Firebase.auth.currentUser
    if (user == null) {
        onNotYetVerified("No active session found. Please log in again.")
        return
    }

    scope.launch {
        try {
            user.reload().await()
            val refreshed = Firebase.auth.currentUser ?: user
            if (AccountIdentityService.isUserSessionVerified(refreshed)) {
                AccountIdentityService.ensureVerifiedProfileAndClaimIdentities(
                    context = context,
                    user = refreshed,
                    emailVerifiedFlag = refreshed.isEmailVerified
                )
                markSignedIn(context)
                onVerified()
            } else {
                onNotYetVerified(
                    "Verification link has not been confirmed yet for ${refreshed.email ?: "your email"}. " +
                        "Please open the email inbox (and Spam folder), click the link, then tap Check Again."
                )
            }
        } catch (e: DuplicateIdentityException) {
            Firebase.auth.signOut()
            onNotYetVerified(e.message ?: "This email is already claimed by another account.")
        } catch (e: Exception) {
            Log.e(AUTH_TAG, "Email verification reload failed", e)
            onNotYetVerified(e.localizedMessage ?: "Unable to verify status right now. Please try again.")
        }
    }
}

fun resendVerificationEmail(
    onSent: (String) -> Unit,
    onError: (String) -> Unit,
    scope: CoroutineScope
) {
    val user = Firebase.auth.currentUser
    if (user == null) {
        onError("No active account session.")
        return
    }
    scope.launch {
        try {
            user.sendEmailVerification().await()
            onSent("Verification link resent to ${user.email ?: "your email"}.")
        } catch (e: Exception) {
            onError(e.localizedMessage ?: "Please wait a moment before resending verification email.")
        }
    }
}

fun sendPasswordReset(
    email: String,
    onSuccess: () -> Unit,
    onError: (String) -> Unit,
    scope: CoroutineScope
) {
    val cleanEmail = email.trim()
    if (!AccountIdentityService.isValidEmail(cleanEmail)) {
        onError("Please enter a valid registered email address to receive a password reset link.")
        return
    }

    scope.launch {
        try {
            Firebase.auth.sendPasswordResetEmail(cleanEmail).await()
            onSuccess()
        } catch (_: FirebaseAuthInvalidUserException) {
            onError("No account found with this email address.")
        } catch (e: Exception) {
            Log.e(AUTH_TAG, "Password reset failed", e)
            onError(e.localizedMessage ?: "Failed to send password reset email. Please try again.")
        }
    }
}

fun updateCurrentUserPassword(
    newPassword: String,
    confirmPassword: String,
    onSuccess: (String) -> Unit,
    onError: (String) -> Unit,
    scope: CoroutineScope
) {
    val user = Firebase.auth.currentUser
    if (user == null) {
        onError("You must be signed in to update your password.")
        return
    }
    if (!AccountIdentityService.isStrongPassword(newPassword)) {
        onError("Password must be at least 8 characters and include letters and numbers.")
        return
    }
    if (newPassword != confirmPassword) {
        onError("New password and confirm password do not match.")
        return
    }

    scope.launch {
        try {
            user.updatePassword(newPassword).await()
            onSuccess("Password updated securely.")
        } catch (_: FirebaseAuthRecentLoginRequiredException) {
            onError("For your security, please sign out and log back in recently before changing your password.")
        } catch (e: Exception) {
            onError(e.localizedMessage ?: "Failed to update password.")
        }
    }
}

fun signOutUser(
    context: Context? = null,
    credentialManager: CredentialManager,
    onSignOutComplete: () -> Unit = {},
    scope: CoroutineScope
) {
    if (context != null) {
        runCatching {
            context.getSharedPreferences(PREFS_AUTH, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_USER_SIGNED_OUT, true)
                .apply()
        }
    }
    PhoneAuthManager.resetState()
    CrashlyticsManager.setPublicUserId(null)
    scope.launch {
        try {
            withContext(NonCancellable) {
                runCatching { credentialManager.clearCredentialState(ClearCredentialStateRequest()) }
                    .onFailure { Log.w(AUTH_TAG, "Failed to clear credential state", it) }
            }
        } finally {
            Firebase.auth.signOut()
            onSignOutComplete()
        }
    }
}
