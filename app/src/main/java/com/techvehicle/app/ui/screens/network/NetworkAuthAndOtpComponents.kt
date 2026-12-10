package com.techvehicle.app.ui.screens.network

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.techvehicle.app.data.firebase.AccountIdentityService
import com.techvehicle.app.data.firebase.PhoneAuthManager
import com.techvehicle.app.data.firebase.findActivity
import com.techvehicle.app.data.firebase.onGoogleSignInClicked
import com.techvehicle.app.data.network.VerificationStatus
import com.techvehicle.app.ui.theme.LocalTvaColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@Composable
fun VerificationStatusBadge(
    status: VerificationStatus,
    phoneVerified: Boolean,
    modifier: Modifier = Modifier
) {
    val tvaColors = LocalTvaColors.current
    val (label, bg, fg, icon) = when {
        status == VerificationStatus.ADMIN_REVIEWED -> Quad(
            "Admin Reviewed",
            tvaColors.successSoft,
            tvaColors.success,
            Icons.Default.AdminPanelSettings
        )
        status == VerificationStatus.ADDITIONAL_DOCS_PENDING -> Quad(
            "Additional Docs Pending",
            tvaColors.accentAmberSoft,
            tvaColors.warning,
            Icons.Default.Verified
        )
        phoneVerified && status == VerificationStatus.PROFILE_COMPLETE -> Quad(
            "Verified Phone • Complete",
            tvaColors.infoBlueSoft,
            tvaColors.infoBlue,
            Icons.Default.Verified
        )
        phoneVerified -> Quad(
            "Verified Phone",
            tvaColors.infoBlueSoft,
            tvaColors.infoBlue,
            Icons.Default.CheckCircle
        )
        else -> Quad(
            "Unverified",
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant,
            Icons.Default.Lock
        )
    }

    Surface(
        color = bg,
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(14.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = fg
            )
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
fun PhoneOtpVerificationWidget(
    phoneInput: String,
    onPhoneInputChange: (String) -> Unit,
    isPhoneVerified: Boolean,
    verifiedPhoneDisplay: String,
    isLinkingFlow: Boolean,
    onVerifiedSuccess: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val tvaColors = LocalTvaColors.current
    val authState by PhoneAuthManager.authState.collectAsStateWithLifecycle()

    var otpInput by rememberSaveable { mutableStateOf("") }
    var resendSeconds by remember { mutableIntStateOf(0) }
    var validationError by rememberSaveable { mutableStateOf<String?>(null) }

    val codeSentState = authState as? PhoneAuthManager.PhoneAuthState.CodeSent
    LaunchedEffect(codeSentState?.sentAtMs) {
        if (codeSentState != null) {
            while (true) {
                val rem = ((codeSentState.expiresAtMs - System.currentTimeMillis()) / 1000L).toInt().coerceAtLeast(0)
                resendSeconds = rem
                if (rem <= 0) break
                delay(1000L)
            }
        } else {
            resendSeconds = 0
        }
    }

    LaunchedEffect(authState) {
        val verified = authState as? PhoneAuthManager.PhoneAuthState.Verified
        if (verified != null) {
            scope.launch {
                runCatching { verified.user.getIdToken(true).await() }
                val phone = verified.user.phoneNumber
                    ?.takeIf { it.isNotBlank() }
                    ?: AccountIdentityService.formatE164Phone("+91", phoneInput)
                onVerifiedSuccess(phone)
                PhoneAuthManager.resetState()
            }
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (isPhoneVerified) {
            Surface(
                color = tvaColors.successSoft,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, tvaColors.success),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("phone_verified_badge")
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Verified, contentDescription = null, tint = tvaColors.success)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Verified Phone",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = tvaColors.success
                        )
                        Text(
                            text = verifiedPhoneDisplay.ifBlank { phoneInput },
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = phoneInput,
                    onValueChange = { raw ->
                        onPhoneInputChange(raw.filter { it.isDigit() }.take(10))
                        validationError = null
                    },
                    label = { Text("+91 Mobile (10 digits)") },
                    prefix = { Text("+91 ") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("onboarding_phone_input")
                )
                Button(
                    onClick = {
                        val digits = AccountIdentityService.normalizeMobileDigits(phoneInput)
                        if (digits.length != 10) {
                            validationError = "Enter a valid 10-digit Indian mobile number."
                            return@Button
                        }
                        validationError = null
                        val user = runCatching { Firebase.auth.currentUser }.getOrNull()
                        val link = isLinkingFlow && user != null && user.phoneNumber.isNullOrBlank()
                        PhoneAuthManager.sendVerificationCode(
                            activity = context.findActivity(),
                            context = context,
                            rawPhone = digits,
                            countryCode = "+91",
                            resendToken = codeSentState?.resendToken,
                            accountType = "Mechanic / Engineer Network",
                            isLinkingFlow = link,
                            scope = scope
                        )
                    },
                    enabled = authState !is PhoneAuthManager.PhoneAuthState.CodeSending &&
                        authState !is PhoneAuthManager.PhoneAuthState.Verifying &&
                        (codeSentState == null || resendSeconds == 0),
                    modifier = Modifier.testTag("onboarding_send_otp_button")
                ) {
                    when {
                        authState is PhoneAuthManager.PhoneAuthState.CodeSending -> {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        }
                        codeSentState != null && resendSeconds > 0 -> {
                            Text("${resendSeconds}s")
                        }
                        codeSentState != null -> Text("Resend")
                        else -> Text("Send OTP")
                    }
                }
            }

            if (codeSentState != null) {
                Text(
                    text = "Enter 6-digit SMS OTP sent to ${codeSentState.phoneNumber} (${codeSentState.attemptsRemaining} attempts left)",
                    style = MaterialTheme.typography.bodySmall,
                    color = tvaColors.infoBlue
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = otpInput,
                        onValueChange = { otpInput = it.filter { c -> c.isDigit() }.take(6) },
                        label = { Text("6-Digit OTP") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("onboarding_otp_input")
                    )
                    Button(
                        onClick = {
                            PhoneAuthManager.verifyCode(
                                verificationId = codeSentState.verificationId,
                                code = otpInput,
                                phoneNumber = codeSentState.phoneNumber,
                                isLinkingFlow = codeSentState.isLinkingFlow,
                                context = context,
                                scope = scope
                            )
                        },
                        enabled = otpInput.length == 6 && authState !is PhoneAuthManager.PhoneAuthState.Verifying,
                        modifier = Modifier.testTag("onboarding_confirm_otp_button")
                    ) {
                        if (authState is PhoneAuthManager.PhoneAuthState.Verifying) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        } else {
                            Text("Confirm")
                        }
                    }
                }
                if (!codeSentState.lastAttemptError.isNullOrBlank()) {
                    Text(
                        text = codeSentState.lastAttemptError,
                        style = MaterialTheme.typography.bodySmall,
                        color = tvaColors.danger
                    )
                }
            }

            val errText = validationError ?: (authState as? PhoneAuthManager.PhoneAuthState.Error)?.message
            if (!errText.isNullOrBlank()) {
                Text(
                    text = errText,
                    style = MaterialTheme.typography.bodySmall,
                    color = tvaColors.danger,
                    modifier = Modifier.testTag("otp_error_message")
                )
            }
        }
    }
}

@Composable
fun NetworkAuthGateDialog(
    reason: String,
    onDismiss: () -> Unit,
    onAuthenticated: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var phoneDigits by rememberSaveable { mutableStateOf("") }
    var authError by rememberSaveable { mutableStateOf<String?>(null) }
    var isGoogleLoading by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Verify Account to Continue", fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = reason,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Button(
                    onClick = {
                        isGoogleLoading = true
                        authError = null
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            accountType = "Mechanic / Vehicle Owner",
                            onAuthSuccess = {
                                isGoogleLoading = false
                                onAuthenticated()
                            },
                            onAuthError = { msg ->
                                isGoogleLoading = false
                                authError = msg
                            },
                            onAuthCancelled = {
                                isGoogleLoading = false
                            },
                            scope = scope
                        )
                    },
                    enabled = !isGoogleLoading,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("network_auth_google_btn")
                ) {
                    if (isGoogleLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text("Continue with Google")
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HorizontalDivider(modifier = Modifier.weight(1f))
                    Text(
                        text = "  OR +91 MOBILE OTP  ",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    HorizontalDivider(modifier = Modifier.weight(1f))
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.PhoneAndroid, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text("Firebase SMS OTP", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                        PhoneOtpVerificationWidget(
                            phoneInput = phoneDigits,
                            onPhoneInputChange = { phoneDigits = it },
                            isPhoneVerified = false,
                            verifiedPhoneDisplay = "",
                            isLinkingFlow = false,
                            onVerifiedSuccess = { onAuthenticated() }
                        )
                    }
                }

                if (!authError.isNullOrBlank()) {
                    Text(
                        text = authError ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
