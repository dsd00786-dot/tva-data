package com.techvehicle.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.techvehicle.app.data.firebase.PhoneAuthManager
import com.techvehicle.app.data.firebase.checkEmailVerificationAndFinalize
import com.techvehicle.app.data.firebase.resendVerificationEmail
import com.techvehicle.app.data.firebase.sendPasswordReset
import com.techvehicle.app.ui.components.liquidGlassSurface
import com.techvehicle.app.ui.theme.LocalIsDarkTheme
import com.techvehicle.app.ui.theme.LocalTvaColors
import com.techvehicle.app.ui.theme.TvaAuthDeepNavy
import com.techvehicle.app.ui.theme.TvaAuthElectricBlue
import com.techvehicle.app.ui.theme.TvaAuthGlowCyan
import com.techvehicle.app.ui.theme.TvaAuthInputBg
import com.techvehicle.app.ui.theme.TvaAuthYellowBottom
import com.techvehicle.app.ui.theme.TvaAuthYellowSolid
import com.techvehicle.app.ui.theme.TvaAuthYellowTop

@Composable
fun OtpVerificationCard(
    codeSent: PhoneAuthManager.PhoneAuthState.CodeSent,
    otpDigits: String,
    onOtpDigitsChange: (String) -> Unit,
    countdownSeconds: Int,
    isVerifying: Boolean,
    onVerifyClick: () -> Unit,
    onResendClick: () -> Unit,
    onChangeNumberClick: () -> Unit,
    submitButtonText: String = "Verify & Continue"
) {
    val tvaColors = LocalTvaColors.current
    val isDark = LocalIsDarkTheme.current
    val focusManager = LocalFocusManager.current
    val canResend = countdownSeconds <= 0 && !isVerifying
    val focusRequesters = remember { List(6) { FocusRequester() } }
    var focusedIndex by remember { mutableStateOf(0) }

    LaunchedEffect(codeSent.verificationId) {
        runCatching { focusRequesters[0].requestFocus() }
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("otp_verification_card")
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = TvaAuthElectricBlue.copy(alpha = if (isDark) 0.14f else 0.10f),
            border = BorderStroke(1.dp, TvaAuthElectricBlue.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Sms,
                    contentDescription = null,
                    tint = TvaAuthGlowCyan,
                    modifier = Modifier.size(20.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "6-Digit SMS OTP Sent",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) Color.White else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Enter the verification code sent to ${codeSent.phoneNumber}",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isDark) Color.White.copy(alpha = 0.72f) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 6 separate OTP digit boxes with automatic cursor/focus movement
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("otp_code_input"),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val digitsArray = CharArray(6) { idx -> otpDigits.getOrNull(idx) ?: ' ' }

            for (index in 0 until 6) {
                val boxChar = digitsArray[index]
                val boxValue = if (boxChar == ' ') "" else boxChar.toString()
                val isFocused = focusedIndex == index
                val hasError = !codeSent.lastAttemptError.isNullOrBlank()
                val borderColor = when {
                    hasError -> MaterialTheme.colorScheme.error
                    isFocused -> TvaAuthGlowCyan
                    boxValue.isNotEmpty() -> TvaAuthYellowSolid.copy(alpha = 0.90f)
                    else -> TvaAuthElectricBlue.copy(alpha = 0.40f)
                }

                BasicTextField(
                    value = boxValue,
                    onValueChange = { incoming ->
                        val cleaned = incoming.filter { it.isDigit() }
                        if (cleaned.length >= 6) {
                            // Full 6-digit OTP pasted into any box
                            val pasted = cleaned.take(6)
                            onOtpDigitsChange(pasted)
                            focusManager.clearFocus()
                        } else if (cleaned.isNotEmpty()) {
                            // Single digit entered (or replaced) -> fill current index and jump next
                            val charEntered = cleaned.last()
                            val nextChars = digitsArray.copyOf()
                            nextChars[index] = charEntered
                            val updated = String(nextChars).trimEnd()
                                .replace(" ", "")
                                .take(6)
                            onOtpDigitsChange(updated)
                            if (index < 5) {
                                runCatching { focusRequesters[index + 1].requestFocus() }
                            } else {
                                focusManager.clearFocus()
                            }
                        } else {
                            // Cleared current digit -> update string and move back if already empty
                            val nextChars = digitsArray.copyOf()
                            nextChars[index] = ' '
                            val updated = String(nextChars).replace(" ", "")
                            onOtpDigitsChange(updated)
                            if (boxValue.isEmpty() && index > 0) {
                                runCatching { focusRequesters[index - 1].requestFocus() }
                            }
                        }
                    },
                    enabled = !isVerifying,
                    singleLine = true,
                    textStyle = TextStyle(
                        fontSize = 21.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isDark) Color.White else MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    ),
                    cursorBrush = SolidColor(TvaAuthGlowCyan),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.NumberPassword,
                        imeAction = if (index == 5) ImeAction.Done else ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = {
                            if (index < 5) {
                                runCatching { focusRequesters[index + 1].requestFocus() }
                            }
                        },
                        onDone = {
                            focusManager.clearFocus()
                            if (otpDigits.length == 6 && !isVerifying) onVerifyClick()
                        }
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .focusRequester(focusRequesters[index])
                        .onFocusChanged { state ->
                            if (state.isFocused) focusedIndex = index
                        }
                        .onPreviewKeyEvent { keyEvent ->
                            if (keyEvent.type == KeyEventType.KeyDown &&
                                keyEvent.key == Key.Backspace &&
                                boxValue.isEmpty() &&
                                index > 0
                            ) {
                                val nextChars = digitsArray.copyOf()
                                nextChars[index - 1] = ' '
                                onOtpDigitsChange(String(nextChars).replace(" ", ""))
                                runCatching { focusRequesters[index - 1].requestFocus() }
                                true
                            } else {
                                false
                            }
                        }
                        .testTag("otp_digit_box_$index"),
                    decorationBox = { innerTextField ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    when {
                                        isFocused -> TvaAuthElectricBlue.copy(alpha = 0.16f)
                                        isDark -> TvaAuthInputBg
                                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                                    }
                                )
                                .border(
                                    width = if (isFocused) 2.dp else 1.2.dp,
                                    color = borderColor,
                                    shape = RoundedCornerShape(12.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            innerTextField()
                        }
                    }
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Timer,
                    contentDescription = null,
                    tint = if (countdownSeconds > 0) TvaAuthGlowCyan else TvaAuthYellowSolid,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = if (countdownSeconds > 0) {
                        "Expires in ${countdownSeconds}s"
                    } else {
                        "OTP expired — resend available"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (countdownSeconds > 0) {
                        if (isDark) Color.White.copy(alpha = 0.72f) else MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        TvaAuthYellowSolid
                    },
                    modifier = Modifier.testTag("otp_countdown_timer")
                )
            }

            Text(
                text = "Attempts left: ${codeSent.attemptsRemaining}/${codeSent.maxAttempts}",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = when {
                    codeSent.attemptsRemaining <= 2 -> MaterialTheme.colorScheme.error
                    isDark -> Color.White.copy(alpha = 0.72f)
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.testTag("otp_attempts_remaining")
            )
        }

        if (!codeSent.lastAttemptError.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.errorContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("otp_error_banner")
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = codeSent.lastAttemptError,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        }

        val isVerifyEnabled = otpDigits.length == 6 && !isVerifying
        Button(
            onClick = onVerifyClick,
            enabled = isVerifyEnabled,
            shape = RoundedCornerShape(50),
            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                containerColor = TvaAuthYellowSolid,
                contentColor = TvaAuthDeepNavy,
                disabledContainerColor = TvaAuthYellowSolid.copy(alpha = 0.42f),
                disabledContentColor = TvaAuthDeepNavy.copy(alpha = 0.58f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .background(
                    brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                        colors = if (isVerifyEnabled) {
                            listOf(TvaAuthYellowTop, TvaAuthYellowBottom)
                        } else {
                            listOf(
                                TvaAuthYellowTop.copy(alpha = 0.42f),
                                TvaAuthYellowBottom.copy(alpha = 0.42f)
                            )
                        }
                    ),
                    shape = RoundedCornerShape(50)
                )
                .testTag("verify_otp_button")
        ) {
            if (isVerifying) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = TvaAuthDeepNavy,
                    strokeWidth = 2.dp
                )
            } else {
                Text(submitButtonText, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = onChangeNumberClick,
                enabled = !isVerifying,
                modifier = Modifier.testTag("change_phone_button")
            ) {
                Text(
                    text = "Change Number",
                    color = TvaAuthGlowCyan,
                    fontWeight = FontWeight.SemiBold
                )
            }

            TextButton(
                onClick = onResendClick,
                enabled = canResend,
                modifier = Modifier.testTag("resend_otp_button")
            ) {
                Text(
                    text = if (canResend) "Resend OTP" else "Resend (${countdownSeconds}s)",
                    fontWeight = FontWeight.Bold,
                    color = if (canResend) TvaAuthYellowSolid else Color.Gray
                )
            }
        }
    }
}

@Composable
fun EmailVerificationGateScreen(
    email: String,
    onVerified: () -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val tvaColors = LocalTvaColors.current

    var isChecking by rememberSaveable { mutableStateOf(false) }
    var isResending by rememberSaveable { mutableStateOf(false) }
    var statusMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var isError by rememberSaveable { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("verification_gate_screen"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 500.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(tvaColors.infoBlueSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.MarkEmailRead,
                    contentDescription = "Email Verification Required",
                    tint = tvaColors.infoBlue,
                    modifier = Modifier.size(36.dp)
                )
            }

            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlassSurface(shape = RoundedCornerShape(22.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Verify Your Email Address",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = if (email.isNotBlank()) {
                            "A verification link has been sent to $email. Please open your inbox (or Spam folder), confirm the link, and tap Check Verification Status."
                        } else {
                            "Please verify your email address before accessing the Tech Vehicle dashboard."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    if (!statusMessage.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isError) {
                                MaterialTheme.colorScheme.errorContainer
                            } else {
                                tvaColors.successSoft
                            },
                            border = BorderStroke(
                                1.dp,
                                if (isError) MaterialTheme.colorScheme.error else tvaColors.success
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (isError) Icons.Default.Warning else Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = if (isError) MaterialTheme.colorScheme.error else tvaColors.success,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = statusMessage.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Button(
                        onClick = {
                            isChecking = true
                            statusMessage = null
                            checkEmailVerificationAndFinalize(
                                context = context,
                                onVerified = {
                                    isChecking = false
                                    onVerified()
                                },
                                onNotYetVerified = { msg ->
                                    isChecking = false
                                    isError = true
                                    statusMessage = msg
                                },
                                scope = scope
                            )
                        },
                        enabled = !isChecking && !isResending,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("verification_gate_check_button")
                    ) {
                        if (isChecking) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Default.VerifiedUser, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("I Verified My Email • Check Status", fontWeight = FontWeight.Bold)
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            isResending = true
                            statusMessage = null
                            resendVerificationEmail(
                                onSent = { msg ->
                                    isResending = false
                                    isError = false
                                    statusMessage = msg
                                },
                                onError = { err ->
                                    isResending = false
                                    isError = true
                                    statusMessage = err
                                },
                                scope = scope
                            )
                        },
                        enabled = !isChecking && !isResending,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("verification_gate_resend_button")
                    ) {
                        if (isResending) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Resend Verification Email", fontWeight = FontWeight.SemiBold)
                        }
                    }

                    OutlinedButton(
                        onClick = onSignOut,
                        enabled = !isChecking && !isResending,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("verification_gate_logout_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Sign Out",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Sign Out & Use Another Account",
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ForgotPasswordRecoveryDialog(
    initialEmail: String,
    onDismiss: () -> Unit,
    onRecoverWithPhoneOtp: () -> Unit,
    onResetEmailSent: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var emailInput by rememberSaveable(initialEmail) { mutableStateOf(initialEmail) }
    var isSending by rememberSaveable { mutableStateOf(false) }
    var errorMsg by rememberSaveable { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.LockReset,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = { Text("Account Recovery & Reset Password", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Enter your registered email to receive a password reset link, or sign back in directly using Mobile OTP.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = emailInput,
                    onValueChange = {
                        emailInput = it
                        errorMsg = null
                    },
                    label = { Text("Registered Gmail / Email") },
                    placeholder = { Text("name@gmail.com") },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Done
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("forgot_password_email_input")
                )

                if (!errorMsg.isNullOrBlank()) {
                    Text(
                        text = errorMsg.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onRecoverWithPhoneOtp()
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("recover_via_mobile_otp_button")
                ) {
                    Icon(Icons.Default.Sms, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Recover Using Mobile SMS OTP")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    isSending = true
                    errorMsg = null
                    sendPasswordReset(
                        email = emailInput,
                        onSuccess = {
                            isSending = false
                            onResetEmailSent("Password reset link sent to ${emailInput.trim()}.")
                            onDismiss()
                        },
                        onError = { err ->
                            isSending = false
                            errorMsg = err
                        },
                        scope = scope
                    )
                },
                enabled = !isSending
            ) {
                if (isSending) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Send Reset Link")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun TermsAndPrivacyDialog(
    onAccept: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Terms & Privacy Policy", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "1. Account Identity & Verification",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Every verified Tech Vehicle Diagnostic account is issued a unique immutable User ID (VD-XXXXXX). Duplicate accounts for the same verified mobile number or Gmail address are prevented.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "2. Data Privacy & Security",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Your vehicle records, diagnostic dossiers, expense logs, and documents are strictly isolated to your authenticated Firebase UID under zero-trust security rules.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "3. Diagnostic Safety Notice",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Diagnostic guidance supports field maintenance and inspections. Always follow OEM hydraulic lockouts, electrical isolation, and workshop safety procedures.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onAccept()
                    onDismiss()
                }
            ) {
                Text("Accept & Continue")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}
