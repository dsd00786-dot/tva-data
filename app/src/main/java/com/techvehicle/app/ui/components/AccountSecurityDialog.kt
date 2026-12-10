package com.techvehicle.app.ui.components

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.techvehicle.app.data.firebase.PhoneAuthManager
import com.techvehicle.app.data.firebase.findActivity
import com.techvehicle.app.data.firebase.linkEmailPasswordToCurrentUser
import com.techvehicle.app.data.firebase.linkGoogleAccountToCurrentUser
import com.techvehicle.app.data.firebase.updateCurrentUserPassword
import com.techvehicle.app.data.local.UserProfileEntity
import com.techvehicle.app.ui.screens.OtpVerificationCard
import com.techvehicle.app.ui.theme.LocalTvaColors
import kotlinx.coroutines.delay

@Composable
fun AccountSecurityAndLinkingDialog(
    userProfile: UserProfileEntity?,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val tvaColors = LocalTvaColors.current
    val currentUser = Firebase.auth.currentUser
    val phoneAuthState by PhoneAuthManager.authState.collectAsStateWithLifecycle()

    var mobileInput by rememberSaveable { mutableStateOf("") }
    var otpDigits by rememberSaveable { mutableStateOf("") }
    var countdownSeconds by rememberSaveable { mutableIntStateOf(60) }

    var linkEmailInput by rememberSaveable { mutableStateOf("") }
    var linkPasswordInput by rememberSaveable { mutableStateOf("") }

    var newPasswordInput by rememberSaveable { mutableStateOf("") }
    var confirmPasswordInput by rememberSaveable { mutableStateOf("") }

    var isBusy by rememberSaveable { mutableStateOf(false) }
    var statusMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var isError by rememberSaveable { mutableStateOf(false) }

    val codeSentState = (phoneAuthState as? PhoneAuthManager.PhoneAuthState.CodeSent)
        ?.takeIf { it.isLinkingFlow }
    val isOtpSending = phoneAuthState is PhoneAuthManager.PhoneAuthState.CodeSending
    val isOtpVerifying = phoneAuthState is PhoneAuthManager.PhoneAuthState.Verifying

    LaunchedEffect(phoneAuthState) {
        when (val state = phoneAuthState) {
            is PhoneAuthManager.PhoneAuthState.Verified -> {
                if (state.wasLinking) {
                    isError = false
                    statusMessage = "Mobile number verified & linked to your VD account."
                    mobileInput = ""
                    otpDigits = ""
                    PhoneAuthManager.resetState()
                }
            }
            is PhoneAuthManager.PhoneAuthState.Error -> {
                isError = true
                statusMessage = state.message
            }
            else -> Unit
        }
    }

    LaunchedEffect(codeSentState?.verificationId) {
        if (codeSentState != null) {
            otpDigits = ""
            val rem = (codeSentState.expiresAtMs - System.currentTimeMillis()).coerceAtLeast(0L)
            countdownSeconds = (rem / 1000L).toInt().coerceAtLeast(1)
            while (countdownSeconds > 0) {
                delay(1000L)
                countdownSeconds--
            }
        }
    }

    val resolvedPublicId = userProfile?.publicUserId?.ifBlank { "Pending ID" } ?: "Pending ID"
    val resolvedPhone = userProfile?.phoneNumber?.ifBlank { currentUser?.phoneNumber } ?: currentUser?.phoneNumber ?: ""
    val resolvedEmail = userProfile?.email?.ifBlank { currentUser?.email } ?: currentUser?.email ?: ""
    val hasPhoneLinked = userProfile?.mobileVerified == true || !currentUser?.phoneNumber.isNullOrBlank()
    val hasGoogleOrEmailLinked = userProfile?.emailVerified == true ||
        currentUser?.isEmailVerified == true ||
        (currentUser?.providerData?.any { it.providerId == "google.com" } == true)

    AlertDialog(
        onDismissRequest = {
            PhoneAuthManager.resetState()
            onDismiss()
        },
        icon = {
            Icon(
                imageVector = Icons.Default.Security,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = { Text("Account Security & Linking", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = tvaColors.infoBlueSoft,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "User ID: $resolvedPublicId",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = tvaColors.infoBlue
                        )
                        Text(
                            text = "Mobile: ${resolvedPhone.ifBlank { "Not linked" }} ${if (hasPhoneLinked) "(Verified)" else ""}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = "Email: ${resolvedEmail.ifBlank { "Not linked" }} ${if (hasGoogleOrEmailLinked) "(Verified)" else ""}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                if (!statusMessage.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isError) MaterialTheme.colorScheme.errorContainer else tvaColors.successSoft,
                        border = BorderStroke(1.dp, if (isError) MaterialTheme.colorScheme.error else tvaColors.success),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (isError) Icons.Default.Warning else Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = if (isError) MaterialTheme.colorScheme.error else tvaColors.success,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = statusMessage.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // 1. Link Mobile Number
                if (!hasPhoneLinked) {
                    Text(
                        text = "Link 10-Digit Mobile Number (SMS OTP)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    if (codeSentState == null) {
                        OutlinedTextField(
                            value = mobileInput,
                            onValueChange = { mobileInput = it.filter { c -> c.isDigit() }.take(10) },
                            label = { Text("Mobile Number (+91)") },
                            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                statusMessage = null
                                PhoneAuthManager.sendVerificationCode(
                                    activity = activity,
                                    context = context,
                                    rawPhone = mobileInput,
                                    countryCode = "+91",
                                    isLinkingFlow = true,
                                    scope = scope
                                )
                            },
                            enabled = mobileInput.length == 10 && !isOtpSending && !isBusy,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (isOtpSending) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                Text("Send Link OTP")
                            }
                        }
                    } else {
                        OtpVerificationCard(
                            codeSent = codeSentState,
                            otpDigits = otpDigits,
                            onOtpDigitsChange = { otpDigits = it },
                            countdownSeconds = countdownSeconds,
                            isVerifying = isOtpVerifying,
                            onVerifyClick = {
                                PhoneAuthManager.verifyCode(
                                    verificationId = codeSentState.verificationId,
                                    code = otpDigits,
                                    phoneNumber = codeSentState.phoneNumber,
                                    isLinkingFlow = true,
                                    context = context,
                                    scope = scope
                                )
                            },
                            onResendClick = {
                                PhoneAuthManager.sendVerificationCode(
                                    activity = activity,
                                    context = context,
                                    rawPhone = mobileInput,
                                    countryCode = "+91",
                                    resendToken = codeSentState.resendToken,
                                    isLinkingFlow = true,
                                    scope = scope
                                )
                            },
                            onChangeNumberClick = {
                                otpDigits = ""
                                PhoneAuthManager.resetState()
                            },
                            submitButtonText = "Verify & Link Mobile"
                        )
                    }
                    HorizontalDivider()
                }

                // 2. Link Google / Gmail
                if (currentUser?.providerData?.none { it.providerId == "google.com" } == true) {
                    Text(
                        text = "Link Google Account (Gmail)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedButton(
                        onClick = {
                            isBusy = true
                            statusMessage = null
                            linkGoogleAccountToCurrentUser(
                                context = context,
                                credentialManager = credentialManager,
                                onSuccess = { msg ->
                                    isBusy = false
                                    isError = false
                                    statusMessage = msg
                                },
                                onError = { err ->
                                    isBusy = false
                                    isError = true
                                    statusMessage = err
                                },
                                scope = scope,
                                onCancelled = { isBusy = false }
                            )
                        },
                        enabled = !isBusy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dialog_link_google_button")
                    ) {
                        Icon(Icons.Default.Link, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Link Google (Gmail)")
                    }
                    HorizontalDivider()
                }

                // 3. Link Email & Password
                if (currentUser?.providerData?.none { it.providerId == "password" } == true) {
                    Text(
                        text = "Add Email & Password Sign-In",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedTextField(
                        value = linkEmailInput,
                        onValueChange = { linkEmailInput = it },
                        label = { Text("Email Address") },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = linkPasswordInput,
                        onValueChange = { linkPasswordInput = it },
                        label = { Text("Create Password") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedButton(
                        onClick = {
                            isBusy = true
                            statusMessage = null
                            linkEmailPasswordToCurrentUser(
                                context = context,
                                email = linkEmailInput,
                                password = linkPasswordInput,
                                onVerificationSent = { msg ->
                                    isBusy = false
                                    isError = false
                                    statusMessage = msg
                                },
                                onError = { err ->
                                    isBusy = false
                                    isError = true
                                    statusMessage = err
                                },
                                scope = scope
                            )
                        },
                        enabled = !isBusy && linkEmailInput.isNotBlank() && linkPasswordInput.isNotBlank(),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Link Email & Send Verification")
                    }
                    HorizontalDivider()
                }

                // 4. Update Password
                if (currentUser?.providerData?.any { it.providerId == "password" } == true) {
                    Text(
                        text = "Change Password",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedTextField(
                        value = newPasswordInput,
                        onValueChange = { newPasswordInput = it },
                        label = { Text("New Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = confirmPasswordInput,
                        onValueChange = { confirmPasswordInput = it },
                        label = { Text("Confirm New Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            isBusy = true
                            statusMessage = null
                            updateCurrentUserPassword(
                                newPassword = newPasswordInput,
                                confirmPassword = confirmPasswordInput,
                                onSuccess = { msg ->
                                    isBusy = false
                                    isError = false
                                    statusMessage = msg
                                    newPasswordInput = ""
                                    confirmPasswordInput = ""
                                },
                                onError = { err ->
                                    isBusy = false
                                    isError = true
                                    statusMessage = err
                                },
                                scope = scope
                            )
                        },
                        enabled = !isBusy && newPasswordInput.isNotBlank() && confirmPasswordInput.isNotBlank(),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Update Password")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    PhoneAuthManager.resetState()
                    onDismiss()
                }
            ) {
                Text("Done")
            }
        }
    )
}
