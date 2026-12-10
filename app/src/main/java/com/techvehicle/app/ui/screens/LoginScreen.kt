package com.techvehicle.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.techvehicle.app.R
import com.techvehicle.app.data.firebase.PhoneAuthManager
import com.techvehicle.app.data.firebase.findActivity
import com.techvehicle.app.ui.components.TechVehicleLogo
import com.techvehicle.app.ui.components.ThemeSelectionDialog
import com.techvehicle.app.ui.theme.LocalIsDarkTheme
import com.techvehicle.app.ui.theme.LocalThemeController
import com.techvehicle.app.ui.theme.TvaAuthCardBottom
import com.techvehicle.app.ui.theme.TvaAuthCardTop
import com.techvehicle.app.ui.theme.TvaAuthDeepNavy
import com.techvehicle.app.ui.theme.TvaAuthElectricBlue
import com.techvehicle.app.ui.theme.TvaAuthGlowCyan
import com.techvehicle.app.ui.theme.TvaAuthInputBg
import com.techvehicle.app.ui.theme.TvaAuthLightSurface
import com.techvehicle.app.ui.theme.TvaAuthPillBg
import com.techvehicle.app.ui.theme.TvaAuthYellowBottom
import com.techvehicle.app.ui.theme.TvaAuthYellowSolid
import com.techvehicle.app.ui.theme.TvaAuthYellowTop
import com.techvehicle.app.ui.theme.TvaEmerald400
import com.techvehicle.app.ui.theme.TvaInk900
import com.techvehicle.app.ui.theme.TvaSlate200
import com.techvehicle.app.ui.theme.TvaSlate600
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class AuthPrimaryMode {
    LOGIN,
    CREATE_ACCOUNT
}

private data class CountryCodeOption(
    val country: String,
    val dialCode: String,
    val flag: String,
    val samplePlaceholder: String
)

private val COUNTRY_OPTIONS = listOf(
    CountryCodeOption("India", "+91", "\uD83C\uDDEE\uD83C\uDDF3", "Enter Mobile Number"),
    CountryCodeOption("United States", "+1", "\uD83C\uDDFA\uD83C\uDDF8", "Enter Mobile Number"),
    CountryCodeOption("United Arab Emirates", "+971", "\uD83C\uDDE6\uD83C\uDDEA", "Enter Mobile Number"),
    CountryCodeOption("United Kingdom", "+44", "\uD83C\uDDEC\uD83C\uDDE7", "Enter Mobile Number"),
    CountryCodeOption("Germany", "+49", "\uD83C\uDDE9\uD83C\uDDEA", "Enter Mobile Number"),
    CountryCodeOption("Australia", "+61", "\uD83C\uDDE6\uD83C\uDDFA", "Enter Mobile Number")
)

/**
 * Phone-Only Realistic Authentication Screen for Tech Vehicle Diagnostic:
 * - Single streamlined mobile-number + 6-digit Firebase SMS OTP verification flow
 * - Automatically signs in existing verified accounts or provisions a new VD-XXXXXX user account
 * - Hero showcase with TVA branding, electric car + JCB illustration, glowing Electric Blue card,
 *   unified country-code mobile input, glossy Bright Yellow CTA, and hexagonal security trust badges
 */
@Suppress("UNUSED_PARAMETER")
@Composable
fun LoginScreen(
    onAuthSuccess: () -> Unit,
    onEmailVerificationRequired: (email: String) -> Unit = {},
    initialPrimaryMode: AuthPrimaryMode = AuthPrimaryMode.LOGIN,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val themeController = LocalThemeController.current
    val isDark = LocalIsDarkTheme.current

    val phoneAuthState by PhoneAuthManager.authState.collectAsStateWithLifecycle()

    var selectedCountry by rememberSaveable { mutableStateOf(COUNTRY_OPTIONS[0].dialCode) }
    var showCountryMenu by remember { mutableStateOf(false) }
    var loginMobileInput by rememberSaveable { mutableStateOf("") }
    var otpDigits by rememberSaveable { mutableStateOf("") }
    var countdownSeconds by rememberSaveable { mutableIntStateOf(60) }
    var isPhoneFocused by remember { mutableStateOf(false) }
    var showThemeDialog by rememberSaveable { mutableStateOf(false) }

    val currentCountry = COUNTRY_OPTIONS.firstOrNull { it.dialCode == selectedCountry } ?: COUNTRY_OPTIONS[0]
    val codeSentState = phoneAuthState as? PhoneAuthManager.PhoneAuthState.CodeSent
    val isOtpSending = phoneAuthState is PhoneAuthManager.PhoneAuthState.CodeSending
    val isOtpVerifying = phoneAuthState is PhoneAuthManager.PhoneAuthState.Verifying
    val isAnyBusy = isOtpSending || isOtpVerifying

    LaunchedEffect(phoneAuthState) {
        if (phoneAuthState is PhoneAuthManager.PhoneAuthState.Verified) {
            onAuthSuccess()
        }
    }

    LaunchedEffect(codeSentState?.verificationId) {
        if (codeSentState != null) {
            otpDigits = ""
            val remainingMs = (codeSentState.expiresAtMs - System.currentTimeMillis()).coerceAtLeast(0L)
            countdownSeconds = (remainingMs / 1000L).toInt().coerceAtLeast(1)
            while (countdownSeconds > 0) {
                delay(1000L)
                countdownSeconds--
            }
        }
    }

    val screenBg = if (isDark) TvaAuthDeepNavy else TvaAuthLightSurface

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(screenBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .testTag("login_screen_root")
    ) {
        val maxContentWidth = if (maxWidth >= 680.dp) 520.dp else 460.dp

        // Ambient Automotive Electric-Blue Glow & Bottom Swooshes
        PhoneAuthBackdrop(isDark = isDark)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Hero Banner Section (Logo + Title + Vehicles Illustration)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(TvaAuthDeepNavy)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Compact Top-Right Theme Controls + Centered Brand Emblem
                    Box(
                        modifier = Modifier
                            .widthIn(max = maxContentWidth)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Row(
                            modifier = Modifier.align(Alignment.TopEnd),
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { showThemeDialog = true },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("login_theme_settings_button")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(TvaAuthPillBg.copy(alpha = 0.85f))
                                        .border(1.dp, TvaAuthElectricBlue.copy(alpha = 0.45f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Palette,
                                        contentDescription = "Appearance Settings",
                                        tint = TvaAuthGlowCyan,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            IconButton(
                                onClick = { themeController.onToggleTheme() },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("login_theme_toggle_button")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(TvaAuthPillBg.copy(alpha = 0.85f))
                                        .border(1.dp, TvaAuthYellowSolid.copy(alpha = 0.45f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                                        contentDescription = if (isDark) "Switch to Light Mode" else "Switch to Dark Mode",
                                        tint = TvaAuthYellowSolid,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        TechVehicleLogo(
                            size = 76.dp,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .shadow(
                                    elevation = 16.dp,
                                    shape = RoundedCornerShape(16.dp),
                                    ambientColor = TvaAuthElectricBlue,
                                    spotColor = TvaAuthElectricBlue
                                )
                                .testTag("tva_brand_logo")
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.Black)) {
                                append("Tech Vehicle ")
                            }
                            withStyle(
                                SpanStyle(
                                    color = TvaAuthYellowSolid,
                                    fontWeight = FontWeight.Black,
                                    fontStyle = FontStyle.Italic
                                )
                            ) {
                                append("Diagnostic")
                            }
                        },
                        fontSize = 24.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = "Scan  •  Diagnose  •  Repair  •  Drive Better",
                        fontSize = 12.sp,
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFDCE8FF),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Hero Car + JCB Illustration with seamless top/bottom dark-navy fade
                    Box(
                        modifier = Modifier
                            .widthIn(max = 560.dp)
                            .fillMaxWidth()
                            .height(136.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_login_vehicles_hero),
                            contentDescription = "Tech Vehicle Car and Heavy Machinery Diagnostic Showcase",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        // Subtle top fade so header text transition is razor clean
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(20.dp)
                                .align(Alignment.TopCenter)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(TvaAuthDeepNavy, Color.Transparent)
                                    )
                                )
                        )
                        // Bottom glow swoosh transition into the card container
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(24.dp)
                                .align(Alignment.BottomCenter)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, screenBg)
                                    )
                                )
                        )
                        // Subtle yellow + electric blue diagnostic accent underline
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp)
                                .align(Alignment.BottomCenter)
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            TvaAuthYellowSolid.copy(alpha = 0.85f),
                                            TvaAuthElectricBlue,
                                            TvaAuthYellowSolid.copy(alpha = 0.85f)
                                        )
                                    )
                                )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Main Glowing Electric-Blue Secure Phone Login Card
            val cardShape = RoundedCornerShape(24.dp)
            val cardBrush = if (isDark) {
                Brush.verticalGradient(colors = listOf(TvaAuthCardTop, TvaAuthCardBottom))
            } else {
                Brush.verticalGradient(colors = listOf(Color.White, Color(0xFFF6F9FF)))
            }
            val cardBorderColor = if (isDark) TvaAuthElectricBlue.copy(alpha = 0.78f) else TvaAuthElectricBlue.copy(alpha = 0.45f)

            Box(
                modifier = Modifier
                    .widthIn(max = maxContentWidth)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .shadow(
                        elevation = if (isDark) 22.dp else 10.dp,
                        shape = cardShape,
                        ambientColor = TvaAuthElectricBlue,
                        spotColor = TvaAuthElectricBlue
                    )
                    .clip(cardShape)
                    .background(cardBrush, cardShape)
                    .border(BorderStroke(1.4.dp, cardBorderColor), cardShape)
                    .testTag("phone_auth_main_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    AnimatedContent(
                        targetState = codeSentState,
                        transitionSpec = {
                            fadeIn(tween(220)) togetherWith fadeOut(tween(180))
                        },
                        label = "PhoneToOtpStepTransition"
                    ) { activeCodeSent ->
                        if (activeCodeSent == null) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                // Card Header: Glowing Shield Lock + "Secure Login"
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier.size(36.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Shield,
                                            contentDescription = null,
                                            tint = TvaAuthElectricBlue,
                                            modifier = Modifier.size(34.dp)
                                        )
                                        Icon(
                                            imageVector = Icons.Default.Lock,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Text(
                                        text = buildAnnotatedString {
                                            withStyle(
                                                SpanStyle(
                                                    color = if (isDark) Color.White else TvaInk900,
                                                    fontWeight = FontWeight.Black
                                                )
                                            ) {
                                                append("Secure ")
                                            }
                                            withStyle(
                                                SpanStyle(
                                                    color = if (isDark) TvaAuthYellowSolid else TvaAuthElectricBlue,
                                                    fontWeight = FontWeight.Black,
                                                    fontStyle = FontStyle.Italic
                                                )
                                            ) {
                                                append("Login")
                                            }
                                        },
                                        fontSize = 23.sp
                                    )
                                }

                                Text(
                                    text = "Enter your mobile number to get OTP",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isDark) Color(0xFFD5E3FF) else TvaSlate600,
                                    textAlign = TextAlign.Center
                                )

                                // Unified Country + Phone Number Input Pill (matches mockup)
                                val inputBorderColor = when {
                                    isPhoneFocused -> TvaAuthGlowCyan
                                    isDark -> TvaAuthElectricBlue.copy(alpha = 0.45f)
                                    else -> TvaSlate200
                                }
                                val inputBg = if (isDark) TvaAuthInputBg else Color(0xFFF3F6FB)
                                val inputFg = if (isDark) Color.White else TvaInk900
                                val placeholderColor = if (isDark) Color(0xFF94A6C8) else TvaSlate600

                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = inputBg,
                                    border = BorderStroke(
                                        width = if (isPhoneFocused) 1.6.dp else 1.1.dp,
                                        color = inputBorderColor
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(56.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Phone,
                                            contentDescription = null,
                                            tint = if (isDark) Color.White.copy(alpha = 0.90f) else TvaAuthElectricBlue,
                                            modifier = Modifier.size(20.dp)
                                        )

                                        Spacer(modifier = Modifier.width(8.dp))

                                        Box {
                                            Row(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .clickable(enabled = !isAnyBusy) {
                                                        showCountryMenu = !showCountryMenu
                                                    }
                                                    .padding(horizontal = 4.dp, vertical = 6.dp)
                                                    .testTag("country_code_selector"),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(text = currentCountry.flag, fontSize = 18.sp)
                                                Text(
                                                    text = currentCountry.dialCode,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp,
                                                    color = inputFg
                                                )
                                                Icon(
                                                    imageVector = Icons.Default.ArrowDropDown,
                                                    contentDescription = "Select Country Code",
                                                    tint = if (isDark) Color.White.copy(alpha = 0.8f) else TvaSlate600,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }

                                            DropdownMenu(
                                                expanded = showCountryMenu,
                                                onDismissRequest = { showCountryMenu = false },
                                                modifier = Modifier.background(
                                                    if (isDark) TvaAuthCardTop else Color.White
                                                )
                                            ) {
                                                COUNTRY_OPTIONS.forEach { option ->
                                                    DropdownMenuItem(
                                                        text = {
                                                            Text(
                                                                text = "${option.flag}  ${option.country} (${option.dialCode})",
                                                                color = inputFg
                                                            )
                                                        },
                                                        onClick = {
                                                            selectedCountry = option.dialCode
                                                            showCountryMenu = false
                                                        }
                                                    )
                                                }
                                            }
                                        }

                                        VerticalDivider(
                                            modifier = Modifier
                                                .height(26.dp)
                                                .padding(horizontal = 8.dp),
                                            color = if (isDark) Color.White.copy(alpha = 0.22f) else TvaSlate200
                                        )

                                        Box(
                                            modifier = Modifier.weight(1f),
                                            contentAlignment = Alignment.CenterStart
                                        ) {
                                            if (loginMobileInput.isEmpty()) {
                                                Text(
                                                    text = currentCountry.samplePlaceholder,
                                                    color = placeholderColor,
                                                    fontSize = 15.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            BasicTextField(
                                                value = loginMobileInput,
                                                onValueChange = { raw ->
                                                    loginMobileInput = raw.filter { it.isDigit() }.take(10)
                                                    if (phoneAuthState is PhoneAuthManager.PhoneAuthState.Error) {
                                                        PhoneAuthManager.resetState()
                                                    }
                                                },
                                                singleLine = true,
                                                enabled = !isAnyBusy,
                                                textStyle = TextStyle(
                                                    color = inputFg,
                                                    fontSize = 16.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    letterSpacing = 0.8.sp
                                                ),
                                                cursorBrush = SolidColor(TvaAuthGlowCyan),
                                                keyboardOptions = KeyboardOptions(
                                                    keyboardType = KeyboardType.Phone,
                                                    imeAction = ImeAction.Done
                                                ),
                                                keyboardActions = KeyboardActions(
                                                    onDone = {
                                                        if (loginMobileInput.length == 10 && !isAnyBusy) {
                                                            focusManager.clearFocus()
                                                            PhoneAuthManager.sendVerificationCode(
                                                                activity = activity,
                                                                context = context,
                                                                rawPhone = loginMobileInput,
                                                                countryCode = selectedCountry,
                                                                isLinkingFlow = false,
                                                                scope = scope
                                                            )
                                                        }
                                                    }
                                                ),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .onFocusChanged { isPhoneFocused = it.isFocused }
                                                    .testTag("login_phone_number_input")
                                            )
                                        }

                                        if (loginMobileInput.isNotEmpty()) {
                                            IconButton(
                                                onClick = {
                                                    loginMobileInput = ""
                                                    if (phoneAuthState is PhoneAuthManager.PhoneAuthState.Error) {
                                                        PhoneAuthManager.resetState()
                                                    }
                                                },
                                                enabled = !isAnyBusy,
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Clear,
                                                    contentDescription = "Clear mobile number",
                                                    tint = placeholderColor,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                // Bright Glossy Yellow CTA Button: "Send 6-Digit OTP"
                                val isSendEnabled = loginMobileInput.length == 10 && !isAnyBusy
                                val sendShape = RoundedCornerShape(50)
                                Button(
                                    onClick = {
                                        if (isAnyBusy) return@Button
                                        focusManager.clearFocus()
                                        PhoneAuthManager.sendVerificationCode(
                                            activity = activity,
                                            context = context,
                                            rawPhone = loginMobileInput,
                                            countryCode = selectedCountry,
                                            isLinkingFlow = false,
                                            scope = scope
                                        )
                                    },
                                    enabled = isSendEnabled,
                                    shape = sendShape,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.Transparent,
                                        contentColor = TvaAuthDeepNavy,
                                        disabledContainerColor = Color.Transparent,
                                        disabledContentColor = TvaAuthDeepNavy.copy(alpha = 0.62f)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(54.dp)
                                        .shadow(
                                            elevation = if (isSendEnabled) 12.dp else 0.dp,
                                            shape = sendShape,
                                            ambientColor = TvaAuthYellowSolid,
                                            spotColor = TvaAuthYellowSolid
                                        )
                                        .background(
                                            brush = Brush.verticalGradient(
                                                colors = if (isSendEnabled) {
                                                    listOf(TvaAuthYellowTop, TvaAuthYellowBottom)
                                                } else {
                                                    listOf(
                                                        TvaAuthYellowTop.copy(alpha = 0.55f),
                                                        TvaAuthYellowBottom.copy(alpha = 0.55f)
                                                    )
                                                }
                                            ),
                                            shape = sendShape
                                        )
                                        .testTag("send_otp_button")
                                ) {
                                    if (isOtpSending) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(22.dp),
                                            color = TvaAuthDeepNavy,
                                            strokeWidth = 2.5.dp
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Send,
                                            contentDescription = null,
                                            tint = TvaAuthDeepNavy,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = "Send 6-Digit OTP",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = TvaAuthDeepNavy
                                        )
                                    }
                                }

                                // Subtle Divider + 3 Glowing Hexagonal Feature Trust Badges
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    HorizontalDivider(
                                        modifier = Modifier.weight(1f),
                                        color = if (isDark) Color.White.copy(alpha = 0.16f) else TvaSlate200
                                    )
                                    Text(
                                        text = "SECURE OTP",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp,
                                        color = if (isDark) Color(0xFFB4C6E7) else TvaSlate600
                                    )
                                    HorizontalDivider(
                                        modifier = Modifier.weight(1f),
                                        color = if (isDark) Color.White.copy(alpha = 0.16f) else TvaSlate200
                                    )
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    HexTrustBadge(
                                        icon = Icons.Default.VerifiedUser,
                                        iconTint = TvaEmerald400,
                                        label = "Your Data\nis Secure",
                                        isDark = isDark,
                                        modifier = Modifier.weight(1f)
                                    )
                                    HexTrustBadge(
                                        icon = Icons.Default.Bolt,
                                        iconTint = TvaAuthYellowSolid,
                                        label = "Fast & Easy\nLogin",
                                        isDark = isDark,
                                        modifier = Modifier.weight(1f)
                                    )
                                    HexTrustBadge(
                                        icon = Icons.Default.DirectionsCar,
                                        iconTint = TvaAuthYellowSolid,
                                        label = "Smart Vehicle\nSupport",
                                        isDark = isDark,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        } else {
                            // Step 2: Realistic 6-Digit SMS OTP Verification View
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier.size(34.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Shield,
                                            contentDescription = null,
                                            tint = TvaAuthElectricBlue,
                                            modifier = Modifier.size(32.dp)
                                        )
                                        Icon(
                                            imageVector = Icons.Default.Lock,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                    Text(
                                        text = buildAnnotatedString {
                                            withStyle(
                                                SpanStyle(
                                                    color = if (isDark) Color.White else TvaInk900,
                                                    fontWeight = FontWeight.Black
                                                )
                                            ) {
                                                append("Verify ")
                                            }
                                            withStyle(
                                                SpanStyle(
                                                    color = if (isDark) TvaAuthYellowSolid else TvaAuthElectricBlue,
                                                    fontWeight = FontWeight.Black,
                                                    fontStyle = FontStyle.Italic
                                                )
                                            ) {
                                                append("OTP")
                                            }
                                        },
                                        fontSize = 22.sp
                                    )
                                }

                                OtpVerificationCard(
                                    codeSent = activeCodeSent,
                                    otpDigits = otpDigits,
                                    onOtpDigitsChange = { otpDigits = it },
                                    countdownSeconds = countdownSeconds,
                                    isVerifying = isOtpVerifying,
                                    onVerifyClick = {
                                        if (isAnyBusy) return@OtpVerificationCard
                                        focusManager.clearFocus()
                                        PhoneAuthManager.verifyCode(
                                            verificationId = activeCodeSent.verificationId,
                                            code = otpDigits,
                                            phoneNumber = activeCodeSent.phoneNumber,
                                            context = context,
                                            scope = scope
                                        )
                                    },
                                    onResendClick = {
                                        if (isAnyBusy) return@OtpVerificationCard
                                        PhoneAuthManager.sendVerificationCode(
                                            activity = activity,
                                            context = context,
                                            rawPhone = loginMobileInput,
                                            countryCode = selectedCountry,
                                            resendToken = activeCodeSent.resendToken,
                                            scope = scope
                                        )
                                    },
                                    onChangeNumberClick = {
                                        otpDigits = ""
                                        PhoneAuthManager.resetState()
                                    },
                                    submitButtonText = "Verify & Login"
                                )
                            }
                        }
                    }

                    // Error Banner for Firebase PhoneAuth errors
                    val phoneErrorMessage = (phoneAuthState as? PhoneAuthManager.PhoneAuthState.Error)?.message
                    AnimatedVisibility(visible = phoneErrorMessage != null) {
                        if (phoneErrorMessage != null) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.errorContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("phone_auth_error_banner")
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = phoneErrorMessage,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        lineHeight = 17.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Bottom Trust Pill (matches mockup footer pill)
            Surface(
                shape = RoundedCornerShape(50),
                color = if (isDark) TvaAuthPillBg.copy(alpha = 0.92f) else Color.White,
                border = BorderStroke(
                    1.dp,
                    if (isDark) TvaAuthElectricBlue.copy(alpha = 0.28f) else TvaSlate200
                ),
                modifier = Modifier
                    .widthIn(max = maxContentWidth)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.VerifiedUser,
                        contentDescription = null,
                        tint = TvaEmerald400,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Trusted by Vehicle Owners & Fleet Technicians",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isDark) Color(0xFFD5E3FF) else TvaInk900,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
        }
    }

    if (showThemeDialog) {
        ThemeSelectionDialog(onDismiss = { showThemeDialog = false })
    }
}

@Composable
private fun PhoneAuthBackdrop(isDark: Boolean) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    TvaAuthElectricBlue.copy(alpha = if (isDark) 0.20f else 0.10f),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.5f, size.height * 0.55f),
                radius = size.maxDimension * 0.55f
            ),
            radius = size.maxDimension * 0.55f,
            center = Offset(size.width * 0.5f, size.height * 0.55f)
        )

        // Subtle curved bottom swoosh ribbons inspired by the reference design
        drawLine(
            color = TvaAuthYellowSolid.copy(alpha = if (isDark) 0.35f else 0.22f),
            start = Offset(0f, size.height * 0.94f),
            end = Offset(size.width * 0.26f, size.height),
            strokeWidth = 3.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = TvaAuthYellowSolid.copy(alpha = if (isDark) 0.35f else 0.22f),
            start = Offset(size.width * 0.74f, size.height),
            end = Offset(size.width, size.height * 0.94f),
            strokeWidth = 3.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun HexTrustBadge(
    icon: ImageVector,
    iconTint: Color,
    label: String,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier.size(52.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val r = size.minDimension * 0.45f
                val cx = size.width / 2f
                val cy = size.height / 2f
                val hexPath = Path().apply {
                    for (i in 0 until 6) {
                        val angleRad = (PI / 180.0) * (60.0 * i - 30.0)
                        val px = cx + (r * cos(angleRad)).toFloat()
                        val py = cy + (r * sin(angleRad)).toFloat()
                        if (i == 0) moveTo(px, py) else lineTo(px, py)
                    }
                    close()
                }
                drawPath(
                    path = hexPath,
                    color = if (isDark) TvaAuthInputBg else Color(0xFFEEF5FF)
                )
                drawPath(
                    path = hexPath,
                    color = TvaAuthElectricBlue.copy(alpha = if (isDark) 0.85f else 0.60f),
                    style = Stroke(width = 1.6.dp.toPx(), join = StrokeJoin.Round)
                )
            }
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(22.dp)
            )
        }

        Text(
            text = label,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            fontWeight = FontWeight.Medium,
            color = if (isDark) Color(0xFFD5E3FF) else TvaSlate600,
            textAlign = TextAlign.Center
        )
    }
}
