package com.techvehicle.app.ui.screens

import androidx.compose.runtime.Composable

/**
 * Legacy entry-point wrapper kept for backwards-compatible imports; delegates to unified [LoginScreen].
 */
@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    onEmailVerificationRequired: (email: String) -> Unit = {},
    startInRegistration: Boolean = false
) {
    LoginScreen(
        onAuthSuccess = onAuthSuccess,
        onEmailVerificationRequired = onEmailVerificationRequired,
        initialPrimaryMode = if (startInRegistration) AuthPrimaryMode.CREATE_ACCOUNT else AuthPrimaryMode.LOGIN
    )
}
