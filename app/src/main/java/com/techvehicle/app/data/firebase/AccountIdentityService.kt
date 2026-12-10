package com.techvehicle.app.data.firebase

import android.content.Context
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.techvehicle.app.R
import kotlinx.coroutines.tasks.await
import java.security.MessageDigest

data class PendingRegistrationData(
    val fullName: String,
    val mobileNumber: String,
    val email: String = "",
    val accountType: String = "Vehicle / Machine Owner",
    val termsAccepted: Boolean = true
)

class DuplicateIdentityException(message: String) : Exception(message)

data class RegistrationValidationResult(
    val isValid: Boolean,
    val errorMessage: String? = null
)

/**
 * Handles validation, SHA-256 identity hashing for duplicate prevention,
 * sequential VD-XXXXXX User ID allocation, and transactional Firestore profile updates.
 */
object AccountIdentityService {

    private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun formatPublicUserId(sequence: Long): String = "VD-$sequence"

    fun normalizeMobileDigits(raw: String): String {
        val digits = raw.filter { it.isDigit() }
        return when {
            digits.length == 12 && digits.startsWith("91") -> digits.drop(2)
            digits.length == 11 && digits.startsWith("0") -> digits.drop(1)
            digits.length > 10 -> digits.takeLast(10)
            else -> digits
        }
    }

    fun formatE164Phone(countryCode: String, rawPhone: String): String {
        val trimmed = rawPhone.trim()
        if (trimmed.isBlank()) return ""
        val normalizedDigits = normalizeMobileDigits(trimmed)
        if (normalizedDigits.isBlank()) return ""
        val cleanDial = if (countryCode.startsWith("+")) countryCode.trim() else "+${countryCode.trim()}"
        return "$cleanDial$normalizedDigits"
    }

    fun isValidTenDigitMobile(raw: String): Boolean = normalizeMobileDigits(raw).length == 10

    fun isValidEmail(email: String): Boolean {
        val trimmed = email.trim()
        return trimmed.isNotEmpty() && EMAIL_REGEX.matches(trimmed)
    }

    fun isStrongPassword(password: String): Boolean {
        return password.length >= 8 &&
            password.any { it.isLetter() } &&
            password.any { it.isDigit() }
    }

    fun validateRegistrationForm(
        fullName: String,
        mobileDigits: String,
        email: String,
        password: String,
        confirmPassword: String,
        termsAccepted: Boolean,
        requirePassword: Boolean = true
    ): RegistrationValidationResult {
        if (fullName.trim().length < 2) {
            return RegistrationValidationResult(
                isValid = false,
                errorMessage = "Please enter your full name (at least 2 characters)."
            )
        }
        if (!isValidTenDigitMobile(mobileDigits)) {
            return RegistrationValidationResult(
                isValid = false,
                errorMessage = "Please enter a valid 10-digit mobile number."
            )
        }
        val trimmedEmail = email.trim()
        if (requirePassword || trimmedEmail.isNotEmpty()) {
            if (!isValidEmail(trimmedEmail)) {
                return RegistrationValidationResult(
                    isValid = false,
                    errorMessage = "Please enter a valid Gmail or email address."
                )
            }
        }
        if (requirePassword || password.isNotEmpty() || confirmPassword.isNotEmpty()) {
            if (!isStrongPassword(password)) {
                return RegistrationValidationResult(
                    isValid = false,
                    errorMessage = "Password must be at least 8 characters and include letters and numbers."
                )
            }
            if (password != confirmPassword) {
                return RegistrationValidationResult(
                    isValid = false,
                    errorMessage = "Password and Confirm Password do not match."
                )
            }
        }
        if (!termsAccepted) {
            return RegistrationValidationResult(
                isValid = false,
                errorMessage = "Please accept the Terms & Conditions and Privacy Policy."
            )
        }
        return RegistrationValidationResult(isValid = true)
    }

    fun hashIdentityKey(kind: String, normalizedValue: String): String {
        val canonical = when (kind.uppercase()) {
            "EMAIL" -> normalizedValue.trim().lowercase()
            "PHONE" -> {
                val digits = normalizedValue.filter { it.isDigit() }
                if (digits.length >= 10) digits else normalizedValue.trim()
            }
            else -> normalizedValue.trim().lowercase()
        }
        val digest = MessageDigest.getInstance("SHA-256")
            .digest("${kind.uppercase()}:$canonical".toByteArray(Charsets.UTF_8))
        val hex = digest.joinToString("") { "%02x".format(it) }.take(32)
        val prefix = if (kind.equals("EMAIL", ignoreCase = true)) "em_" else "ph_"
        return "$prefix$hex"
    }

    fun isUserSessionVerified(user: FirebaseUser?): Boolean {
        if (user == null || user.isAnonymous) return false
        if (!user.phoneNumber.isNullOrBlank()) return true
        if (user.providerData.any { it.providerId == "phone" || it.providerId == "google.com" }) {
            return true
        }
        return user.isEmailVerified
    }

    suspend fun ensureVerifiedProfileAndClaimIdentities(
        context: Context,
        user: FirebaseUser,
        displayNameOverride: String? = null,
        emailOverride: String? = null,
        phoneOverride: String? = null,
        emailVerifiedFlag: Boolean? = null,
        mobileVerifiedFlag: Boolean? = null,
        termsAccepted: Boolean? = null,
        accountType: String? = null,
        selectedHub: String? = null
    ): String {
        val databaseId = context.getString(R.string.firestore_database_id)
        val db = FirebaseFirestore.getInstance(databaseId)
        return ensureVerifiedProfileAndClaimIdentities(
            db = db,
            user = user,
            displayNameOverride = displayNameOverride,
            emailOverride = emailOverride,
            phoneOverride = phoneOverride,
            emailVerifiedFlag = emailVerifiedFlag,
            mobileVerifiedFlag = mobileVerifiedFlag,
            termsAccepted = termsAccepted,
            accountType = accountType,
            selectedHub = selectedHub
        )
    }

    suspend fun ensureVerifiedProfileAndClaimIdentities(
        db: FirebaseFirestore,
        user: FirebaseUser,
        displayNameOverride: String? = null,
        emailOverride: String? = null,
        phoneOverride: String? = null,
        emailVerifiedFlag: Boolean? = null,
        mobileVerifiedFlag: Boolean? = null,
        termsAccepted: Boolean? = null,
        accountType: String? = null,
        selectedHub: String? = null
    ): String {
        val uid = user.uid
        val userRef = db.collection("users").document(uid)
        val counterRef = db.collection("counters").document("user_ids")

        val googleEmail = user.providerData
            .firstOrNull { it.providerId == "google.com" }?.email
            ?.takeIf { it.isNotBlank() }

        val candidateEmail = (emailOverride?.takeIf { it.isNotBlank() }
            ?: user.email?.takeIf { it.isNotBlank() }
            ?: googleEmail
            ?: "").trim().take(120)

        val candidatePhone = (phoneOverride?.takeIf { it.isNotBlank() }
            ?: user.phoneNumber?.takeIf { it.isNotBlank() }
            ?: "").trim().take(40)

        val emailVerifiedNow = emailVerifiedFlag
            ?: (user.isEmailVerified || user.providerData.any { it.providerId == "google.com" })
        val mobileVerifiedNow = mobileVerifiedFlag
            ?: (!user.phoneNumber.isNullOrBlank() || user.providerData.any { it.providerId == "phone" })

        val emailEntryId = if (emailVerifiedNow && candidateEmail.isNotBlank()) {
            hashIdentityKey("EMAIL", candidateEmail)
        } else null
        val phoneEntryId = if (mobileVerifiedNow && candidatePhone.isNotBlank()) {
            hashIdentityKey("PHONE", candidatePhone)
        } else null

        val emailRegRef = emailEntryId?.let { db.collection("identity_registry").document(it) }
        val phoneRegRef = phoneEntryId?.let { db.collection("identity_registry").document(it) }

        return db.runTransaction { tx ->
            // All reads MUST execute before any writes in Firestore transactions
            val userSnap = tx.get(userRef)
            val existingPublicId = userSnap.getString("publicUserId").orEmpty()
            val counterSnap = if (existingPublicId.isBlank()) tx.get(counterRef) else null
            val emailRegSnap = emailRegRef?.let { tx.get(it) }
            val phoneRegSnap = phoneRegRef?.let { tx.get(it) }

            if (emailRegSnap != null && emailRegSnap.exists()) {
                val ownerUid = emailRegSnap.getString("userId").orEmpty()
                if (ownerUid.isNotBlank() && ownerUid != uid) {
                    throw DuplicateIdentityException(
                        "This Gmail/email address is already linked to another VD account."
                    )
                }
            }
            if (phoneRegSnap != null && phoneRegSnap.exists()) {
                val ownerUid = phoneRegSnap.getString("userId").orEmpty()
                if (ownerUid.isNotBlank() && ownerUid != uid) {
                    throw DuplicateIdentityException(
                        "This mobile number is already linked to another VD account."
                    )
                }
            }

            val resolvedPublicId = if (existingPublicId.isNotBlank()) {
                existingPublicId
            } else {
                val nextSeq = if (counterSnap != null && counterSnap.exists()) {
                    (counterSnap.getLong("lastSequence") ?: 100000L) + 1L
                } else {
                    100001L
                }
                if (counterSnap != null && counterSnap.exists()) {
                    tx.update(
                        counterRef,
                        mapOf(
                            "lastSequence" to nextSeq,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                } else {
                    tx.set(
                        counterRef,
                        mapOf(
                            "lastSequence" to nextSeq,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                formatPublicUserId(nextSeq)
            }

            val existingName = userSnap.getString("displayName").orEmpty()
            val resolvedName = (displayNameOverride?.takeIf { it.isNotBlank() }
                ?: existingName.takeIf { it.isNotBlank() }
                ?: user.displayName?.takeIf { it.isNotBlank() }
                ?: "TVA Field Technician").trim().take(100)

            val existingEmail = userSnap.getString("email").orEmpty()
            val finalEmail = when {
                emailVerifiedNow && candidateEmail.isNotBlank() -> candidateEmail
                existingEmail.isNotBlank() -> existingEmail
                else -> candidateEmail
            }.take(120)

            val existingPhone = userSnap.getString("phoneNumber").orEmpty()
            val finalPhone = when {
                mobileVerifiedNow && candidatePhone.isNotBlank() -> candidatePhone
                existingPhone.isNotBlank() -> existingPhone
                else -> candidatePhone
            }.take(40)

            val finalEmailVerified = emailVerifiedNow || (userSnap.getBoolean("emailVerified") == true)
            val finalMobileVerified = mobileVerifiedNow || (userSnap.getBoolean("mobileVerified") == true)
            val finalTermsAccepted = termsAccepted ?: (userSnap.getBoolean("termsAccepted") ?: true)
            val finalAccountType = (accountType?.takeIf { it.isNotBlank() }
                ?: userSnap.getString("accountType")?.takeIf { it.isNotBlank() }
                ?: "Vehicle / Machine Owner").trim().take(80)
            val finalHub = (selectedHub?.takeIf { it.isNotBlank() }
                ?: userSnap.getString("selectedHub")?.takeIf { it.isNotBlank() }
                ?: "Mumbai Central & Western Hub").trim().take(120)

            val providerSet = linkedSetOf<String>()
            (userSnap.get("linkedProviders") as? List<*>)
                ?.filterIsInstance<String>()
                ?.forEach { if (it.isNotBlank()) providerSet.add(it) }
            user.providerData
                .mapNotNull { it.providerId }
                .filter { it.isNotBlank() && it != "firebase" }
                .forEach { providerSet.add(it) }
            val finalProviders = providerSet.take(10)

            var score = 20
            if (resolvedName.isNotBlank()) score += 20
            if (finalEmailVerified) score += 20 else if (finalEmail.isNotBlank()) score += 10
            if (finalMobileVerified) score += 20 else if (finalPhone.isNotBlank()) score += 10
            if (finalHub.isNotBlank()) score += 20
            val completion = score.coerceIn(20, 100)

            if (!userSnap.exists()) {
                val createPayload = mapOf(
                    "userId" to uid,
                    "publicUserId" to resolvedPublicId,
                    "displayName" to resolvedName,
                    "email" to finalEmail,
                    "phoneNumber" to finalPhone,
                    "emailVerified" to finalEmailVerified,
                    "mobileVerified" to finalMobileVerified,
                    "termsAccepted" to finalTermsAccepted,
                    "linkedProviders" to finalProviders,
                    "accountType" to finalAccountType,
                    "selectedHub" to finalHub,
                    "profileCompletedPercentage" to completion,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                tx.set(userRef, createPayload)
            } else {
                val updatePayload = mapOf(
                    "publicUserId" to resolvedPublicId,
                    "displayName" to resolvedName,
                    "email" to finalEmail,
                    "phoneNumber" to finalPhone,
                    "emailVerified" to finalEmailVerified,
                    "mobileVerified" to finalMobileVerified,
                    "termsAccepted" to finalTermsAccepted,
                    "linkedProviders" to finalProviders,
                    "accountType" to finalAccountType,
                    "selectedHub" to finalHub,
                    "profileCompletedPercentage" to completion,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                tx.update(userRef, updatePayload)
            }

            if (emailRegRef != null && (emailRegSnap == null || !emailRegSnap.exists())) {
                tx.set(
                    emailRegRef,
                    mapOf(
                        "userId" to uid,
                        "kind" to "EMAIL",
                        "publicUserId" to resolvedPublicId,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            if (phoneRegRef != null && (phoneRegSnap == null || !phoneRegSnap.exists())) {
                tx.set(
                    phoneRegRef,
                    mapOf(
                        "userId" to uid,
                        "kind" to "PHONE",
                        "publicUserId" to resolvedPublicId,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            resolvedPublicId
        }.await()
    }
}
