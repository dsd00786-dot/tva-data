package com.techvehicle.app.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlin.math.hypot
import com.techvehicle.app.R
import com.techvehicle.app.location.LiveLocationService
import com.techvehicle.app.location.LiveLocationState
import com.techvehicle.app.location.LocationPermissionStatus
import com.techvehicle.app.ui.theme.DevanagariFamily
import com.techvehicle.app.ui.theme.LocalIsDarkTheme
import com.techvehicle.app.ui.theme.LocalLanguageController
import com.techvehicle.app.ui.theme.LocalThemeController
import com.techvehicle.app.ui.theme.LocalTvaColors
import com.techvehicle.app.ui.theme.SupportedLanguage
import com.techvehicle.app.ui.theme.TvaAmber400
import com.techvehicle.app.ui.theme.TvaAmber500
import com.techvehicle.app.ui.theme.TvaBlue100
import com.techvehicle.app.ui.theme.TvaBlue600
import com.techvehicle.app.ui.theme.TvaBlue900
import com.techvehicle.app.ui.theme.TvaDarkObsidian
import com.techvehicle.app.ui.theme.TvaDarkSurface
import com.techvehicle.app.ui.theme.TvaEmerald100
import com.techvehicle.app.ui.theme.TvaEmerald400
import com.techvehicle.app.ui.theme.TvaEmerald500
import com.techvehicle.app.ui.theme.TvaEmerald600
import com.techvehicle.app.ui.theme.TvaEmerald900
import com.techvehicle.app.ui.theme.TvaSlate100
import com.techvehicle.app.ui.theme.TvaSlate200
import com.techvehicle.app.ui.theme.TvaSlate50
import com.techvehicle.app.ui.theme.TvaSlate600
import com.techvehicle.app.ui.theme.TvaSlate700
import com.techvehicle.app.ui.theme.TvaSlate800
import com.techvehicle.app.ui.theme.TvaSlate900

fun openExternalUrl(context: Context, url: String) {
    runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}

fun openGoogleMapsDirections(
    context: Context,
    latitude: Double,
    longitude: Double,
    label: String
) {
    val encodedLabel = Uri.encode(label)
    val uri = "https://www.google.com/maps/dir/?api=1&destination=$latitude,$longitude&destination_place_id=&travelmode=driving&query=$encodedLabel"
    openExternalUrl(context, uri)
}

fun dialPhoneNumber(context: Context, phoneNumber: String) {
    runCatching {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phoneNumber")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}

/**
 * Apple-inspired Liquid Glass water-droplet ripple indication for tactile press feedback.
 * Expands concentric specular rings and a soft caustic glow from the exact tap coordinates.
 */
@Composable
fun rememberLiquidGlassWaterIndication(
    color: Color = LocalTvaColors.current.glassRipple
): IndicationNodeFactory {
    return remember(color) { LiquidGlassWaterIndication(color) }
}

private class LiquidGlassWaterIndication(
    private val color: Color
) : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode {
        return LiquidGlassWaterRippleNode(interactionSource, color)
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is LiquidGlassWaterIndication) return false
        return color == other.color
    }

    override fun hashCode(): Int = color.hashCode()
}

private class WaterRipplePulse(
    val origin: Offset,
    val progress: Animatable<Float, *> = Animatable(0f)
)

private class LiquidGlassWaterRippleNode(
    private val interactionSource: InteractionSource,
    private val rippleColor: Color
) : Modifier.Node(), DrawModifierNode {
    private val activePulses = mutableListOf<WaterRipplePulse>()

    override fun onAttach() {
        coroutineScope.launch {
            interactionSource.interactions.collect { interaction ->
                if (interaction is PressInteraction.Press) {
                    val pulse = WaterRipplePulse(origin = interaction.pressPosition)
                    if (activePulses.size >= 4) {
                        activePulses.removeAt(0)
                    }
                    activePulses.add(pulse)
                    invalidateDraw()
                    coroutineScope.launch {
                        try {
                            pulse.progress.animateTo(
                                targetValue = 1f,
                                animationSpec = tween(durationMillis = 560, easing = FastOutSlowInEasing)
                            ) {
                                invalidateDraw()
                            }
                        } finally {
                            activePulses.remove(pulse)
                            invalidateDraw()
                        }
                    }
                }
            }
        }
    }

    override fun ContentDrawScope.draw() {
        drawContent()
        if (activePulses.isEmpty()) return

        val maxRadius = hypot(size.width, size.height).coerceAtLeast(48f) * 0.78f
        val baseStroke = 2.2.dp.toPx()
        val innerStroke = 1.15.dp.toPx()

        for (index in activePulses.indices) {
            val pulse = activePulses[index]
            val t = pulse.progress.value.coerceIn(0f, 1f)
            val fade = (1f - t) * (1f - t)
            if (fade <= 0.01f) continue

            val radius = (maxRadius * t).coerceAtLeast(2f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        rippleColor.copy(alpha = 0.03f * fade),
                        rippleColor.copy(alpha = 0.28f * fade),
                        Color.Transparent
                    ),
                    center = pulse.origin,
                    radius = radius
                ),
                radius = radius,
                center = pulse.origin
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.56f * fade),
                radius = radius,
                center = pulse.origin,
                style = Stroke(width = (baseStroke * (1f - 0.35f * t)).coerceAtLeast(0.8f))
            )
            if (t > 0.12f) {
                val trailingRadius = (radius * 0.60f).coerceAtLeast(1.5f)
                drawCircle(
                    color = rippleColor.copy(alpha = 0.46f * fade),
                    radius = trailingRadius,
                    center = pulse.origin,
                    style = Stroke(width = innerStroke)
                )
            }
        }
    }
}

/**
 * Applies translucent Apple-inspired Liquid Glass styling:
 * - Translucent multi-stop glass fill
 * - Soft top-left optical reflection sheen
 * - Subtle glowing gradient rim border
 */
fun Modifier.liquidGlassSurface(
    shape: Shape = RoundedCornerShape(20.dp),
    accentGlow: Color? = null,
    borderWidth: Dp = 1.dp,
    reflectionStrength: Float = 1f
): Modifier = composed {
    val tvaColors = LocalTvaColors.current
    val isDark = LocalIsDarkTheme.current

    val topGlass = if (accentGlow != null) {
        Color(
            red = tvaColors.glassSurfaceTop.red * 0.84f + accentGlow.red * 0.16f,
            green = tvaColors.glassSurfaceTop.green * 0.84f + accentGlow.green * 0.16f,
            blue = tvaColors.glassSurfaceTop.blue * 0.84f + accentGlow.blue * 0.16f,
            alpha = (tvaColors.glassSurfaceTop.alpha + 0.06f).coerceAtMost(0.86f)
        )
    } else {
        tvaColors.glassSurfaceTop
    }

    val bottomGlass = if (accentGlow != null) {
        Color(
            red = tvaColors.glassSurfaceBottom.red * 0.90f + accentGlow.red * 0.10f,
            green = tvaColors.glassSurfaceBottom.green * 0.90f + accentGlow.green * 0.10f,
            blue = tvaColors.glassSurfaceBottom.blue * 0.90f + accentGlow.blue * 0.10f,
            alpha = tvaColors.glassSurfaceBottom.alpha
        )
    } else {
        tvaColors.glassSurfaceBottom
    }

    val rimHighlight = accentGlow?.copy(alpha = if (isDark) 0.56f else 0.48f) ?: tvaColors.glassBorderTop
    val rimMid = (accentGlow ?: tvaColors.cyanLight).copy(alpha = if (isDark) 0.22f else 0.24f)
    val rimBottom = tvaColors.glassBorderBottom
    val reflectionColor = tvaColors.glassReflection.copy(
        alpha = (tvaColors.glassReflection.alpha * reflectionStrength).coerceIn(0f, 0.7f)
    )

    this
        .clip(shape)
        .background(
            brush = Brush.verticalGradient(colors = listOf(topGlass, bottomGlass)),
            shape = shape
        )
        .drawWithContent {
            drawContent()
            // Soft diagonal optical specular reflection across upper-left lens face
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        reflectionColor,
                        reflectionColor.copy(alpha = reflectionColor.alpha * 0.25f),
                        Color.Transparent
                    ),
                    start = Offset.Zero,
                    end = Offset(size.width * 0.65f, size.height * 0.50f)
                )
            )
            // Crisp top specular edge highlight
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = if (isDark) 0.32f else 0.75f),
                        Color.Transparent
                    )
                ),
                start = Offset(size.width * 0.08f, 1.dp.toPx()),
                end = Offset(size.width * 0.92f, 1.dp.toPx()),
                strokeWidth = 1.1.dp.toPx()
            )
        }
        .border(
            width = borderWidth,
            brush = Brush.linearGradient(colors = listOf(rimHighlight, rimMid, rimBottom)),
            shape = shape
        )
}

@Composable
fun TvaTopHeader(
    title: String? = null,
    subtitle: String? = null,
    locationLabel: String? = null,
    showLocationBar: Boolean = false,
    isDetectingLocation: Boolean = false,
    hasLiveGpsFix: Boolean = false,
    onBack: (() -> Unit)? = null,
    onMenuClick: (() -> Unit)? = null,
    onLocationClick: (() -> Unit)? = null,
    onSosClick: (() -> Unit)? = null,
    onMicClick: (() -> Unit)? = null,
    onThemeClick: (() -> Unit)? = null,
    onSignOutClick: (() -> Unit)? = null,
    onSignInClick: (() -> Unit)? = null,
    onNotificationsClick: (() -> Unit)? = null,
    onAccountClick: (() -> Unit)? = null,
    accountInitials: String? = null,
    isAccountSignedIn: Boolean = false,
    declutterHomeHeader: Boolean = false,
    brandTitle: String = stringResource(R.string.app_name)
) {
    val tvaColors = LocalTvaColors.current
    val themeController = LocalThemeController.current
    val languageController = LocalLanguageController.current
    val isDark = LocalIsDarkTheme.current
    var showVoiceDialog by rememberSaveable { mutableStateOf(false) }
    var showNotificationsDialog by rememberSaveable { mutableStateOf(false) }

    val headerContainerColor = if (isDark) TvaDarkSurface else Color.White
    val statusBarStripColor = if (isDark) TvaDarkObsidian else Color.White
    val headerContentColor = if (isDark) Color.White else TvaSlate900
    val headerSubtleText = if (isDark) Color(0xFF94A3B8) else TvaSlate600
    val actionChipBg = if (isDark) TvaSlate800 else TvaSlate100
    val actionChipBorder = if (isDark) TvaSlate700 else TvaSlate200
    val actionIconTint = if (isDark) Color(0xFFCBD5E1) else TvaSlate700
    val dividerColor = if (isDark) TvaSlate800 else TvaSlate200

    Surface(
        color = headerContainerColor,
        contentColor = headerContentColor,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Edge-to-edge Android Status Bar safe area matching header surface
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(statusBarStripColor)
                    .windowInsetsPadding(WindowInsets.statusBars)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left: App Logo & Full App Name / Back Navigation
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    if (onBack != null) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("top_bar_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Navigate back",
                                tint = headerContentColor
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title ?: "Back",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = headerContentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (subtitle != null) {
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = headerSubtleText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    } else {
                        if (onMenuClick != null) {
                            IconButton(
                                onClick = onMenuClick,
                                modifier = Modifier.testTag("top_bar_menu_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Menu,
                                    contentDescription = "Open Settings Menu",
                                    tint = headerContentColor
                                )
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                        TechVehicleLogo(
                            size = 34.dp,
                            modifier = Modifier.testTag("top_bar_tva_logo")
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        var brandFontSize by remember(brandTitle) { mutableStateOf(16.sp) }
                        Text(
                            text = brandTitle,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = brandFontSize,
                            letterSpacing = (-0.2).sp,
                            color = headerContentColor,
                            softWrap = false,
                            maxLines = 1,
                            overflow = TextOverflow.Clip,
                            onTextLayout = { result ->
                                if ((result.hasVisualOverflow || result.didOverflowWidth) && brandFontSize.value > 12.5f) {
                                    brandFontSize = (brandFontSize.value - 0.5f).coerceAtLeast(12.5f).sp
                                }
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                // Right: Decluttered Home Actions (हि | EN, SOS, Profile Avatar) or Standard Actions
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(if (declutterHomeHeader) 6.dp else 4.dp)
                ) {
                    if (!declutterHomeHeader) {
                        // Notification Bell Icon
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(actionChipBg)
                                .border(1.dp, actionChipBorder, CircleShape)
                                .clickable {
                                    if (onNotificationsClick != null) {
                                        onNotificationsClick()
                                    } else {
                                        showNotificationsDialog = true
                                    }
                                }
                                .testTag("top_bar_notifications_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Notifications,
                                contentDescription = stringResource(R.string.notifications_title),
                                tint = if (isDark) Color(0xFF60A5FA) else TvaBlue600,
                                modifier = Modifier.size(17.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 7.dp, end = 7.dp)
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(TvaBlue600)
                            )
                        }
                    }

                    val activeLang = languageController.currentLanguage
                    val langBadgeText = when (activeLang) {
                        SupportedLanguage.HINDI -> "हि | EN"
                        SupportedLanguage.ENGLISH -> "EN | हि"
                        else -> "${activeLang.countryBadge} | हि"
                    }

                    Surface(
                        color = actionChipBg,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, actionChipBorder),
                        modifier = Modifier
                            .height(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { languageController.onToggleEnglishHindi() }
                            .testTag("top_bar_language_toggle")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Translate,
                                contentDescription = stringResource(R.string.app_language_label),
                                tint = if (isDark) Color(0xFF60A5FA) else TvaBlue600,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = langBadgeText,
                                fontFamily = DevanagariFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp,
                                color = headerContentColor,
                                softWrap = false,
                                maxLines = 1
                            )
                        }
                    }

                    if (!declutterHomeHeader) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(actionChipBg)
                                .border(1.dp, actionChipBorder, CircleShape)
                                .clickable {
                                    if (onMicClick != null) {
                                        onMicClick()
                                    } else {
                                        showVoiceDialog = true
                                    }
                                }
                                .testTag("voice_assistant_mic_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = "Live Voice Assistant",
                                tint = if (isDark) TvaAmber400 else TvaBlue600,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    if (onSosClick != null) {
                        Button(
                            onClick = onSosClick,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = tvaColors.danger,
                                contentColor = Color.White
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .height(34.dp)
                                .testTag("sos_emergency_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Call,
                                contentDescription = "SOS Emergency Call",
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "SOS",
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp,
                                color = Color.White,
                                softWrap = false,
                                maxLines = 1
                            )
                        }
                    }

                    if (!declutterHomeHeader) {
                        IconButton(
                            onClick = {
                                if (onThemeClick != null) {
                                    onThemeClick()
                                } else {
                                    themeController.onToggleTheme()
                                }
                            },
                            modifier = Modifier
                                .size(34.dp)
                                .testTag("top_bar_theme_button")
                        ) {
                            Icon(
                                imageVector = if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = if (isDark) "Switch to Light Mode" else "Switch to Dark Mode",
                                tint = if (isDark) TvaAmber400 else actionIconTint,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    if (onAccountClick != null || declutterHomeHeader) {
                        val accountCd = stringResource(R.string.user_account_open_cd)
                        val cleanInitials = accountInitials?.trim().orEmpty().take(2)
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isDark) TvaBlue600.copy(alpha = 0.25f) else TvaBlue100
                                )
                                .border(
                                    width = 1.2.dp,
                                    color = if (isAccountSignedIn) TvaEmerald500 else if (isDark) Color(0xFF60A5FA) else TvaBlue600,
                                    shape = CircleShape
                                )
                                .clickable { onAccountClick?.invoke() }
                                .semantics { contentDescription = accountCd }
                                .testTag("top_bar_account_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (cleanInitials.isNotBlank()) {
                                Text(
                                    text = cleanInitials,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp,
                                    color = if (isDark) Color(0xFF93C5FD) else TvaBlue600,
                                    maxLines = 1
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = accountCd,
                                    tint = if (isDark) Color(0xFF93C5FD) else TvaBlue600,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(bottom = 2.dp, end = 2.dp)
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (isAccountSignedIn) TvaEmerald500 else TvaAmber400)
                                    .border(1.dp, headerContainerColor, CircleShape)
                            )
                        }
                    } else if (onSignOutClick != null) {
                        IconButton(
                            onClick = onSignOutClick,
                            modifier = Modifier
                                .size(34.dp)
                                .testTag("sign_out_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = "Sign out",
                                tint = actionIconTint,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    } else if (onSignInClick != null) {
                        IconButton(
                            onClick = onSignInClick,
                            modifier = Modifier
                                .size(34.dp)
                                .testTag("sign_in_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Login,
                                contentDescription = "Sign in for cloud sync",
                                tint = if (isDark) Color(0xFF60A5FA) else TvaBlue600,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }
            }
            if (showLocationBar && onLocationClick != null) {
                val buttonText = when {
                    isDetectingLocation -> stringResource(R.string.detecting_current_location)
                    hasLiveGpsFix && !locationLabel.isNullOrBlank() -> locationLabel
                    else -> stringResource(R.string.use_current_location_cta)
                }
                val locBg = if (isDark) TvaSlate800 else TvaBlue100.copy(alpha = 0.55f)
                val locBorder = when {
                    hasLiveGpsFix -> TvaEmerald500.copy(alpha = 0.5f)
                    isDark -> TvaSlate700
                    else -> TvaBlue600.copy(alpha = 0.22f)
                }
                val locTint = when {
                    hasLiveGpsFix -> TvaEmerald500
                    isDark -> Color(0xFF60A5FA)
                    else -> TvaBlue600
                }
                Surface(
                    color = locBg,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(width = 1.dp, color = locBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 10.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .minimumInteractiveComponentSize()
                        .clickable(
                            enabled = !isDetectingLocation,
                            onClickLabel = stringResource(R.string.use_current_location_cta),
                            onClick = onLocationClick
                        )
                        .testTag("location_selector_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        if (isDetectingLocation) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(15.dp),
                                strokeWidth = 2.dp,
                                color = locTint
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.MyLocation,
                                contentDescription = null,
                                tint = locTint,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        var locFontSize by remember(buttonText) { mutableStateOf(12.5.sp) }
                        Text(
                            text = buttonText,
                            fontSize = locFontSize,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isDark) Color.White else TvaBlue900,
                            maxLines = 1,
                            overflow = TextOverflow.Clip,
                            onTextLayout = { result ->
                                if (result.didOverflowWidth && locFontSize.value > 10f) {
                                    locFontSize = (locFontSize.value - 0.5f).coerceAtLeast(10f).sp
                                }
                            }
                        )
                    }
                }
            }
            HorizontalDivider(thickness = 1.dp, color = dividerColor)
        }
    }

    if (showVoiceDialog) {
        VoiceDiagnosticsAssistantDialog(
            onDismiss = { showVoiceDialog = false }
        )
    }

    if (showNotificationsDialog) {
        WorkshopNotificationsDialog(
            onDismiss = { showNotificationsDialog = false }
        )
    }
}

@Composable
fun WorkshopNotificationsDialog(
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.Notifications,
                contentDescription = null,
                tint = TvaBlue600
            )
        },
        title = {
            Text(
                text = stringResource(R.string.notifications_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = stringResource(R.string.notif_item_1_title),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = stringResource(R.string.notif_item_1_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = stringResource(R.string.notif_item_2_title),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = stringResource(R.string.notif_item_2_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                modifier = Modifier.testTag("notifications_close_button")
            ) {
                Text(stringResource(R.string.notifications_empty_cta))
            }
        }
    )
}

@Composable
fun VoiceDiagnosticsAssistantDialog(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val tvaColors = LocalTvaColors.current
    val isHindi = LocalLanguageController.current.currentLanguage == SupportedLanguage.HINDI
    var isListening by remember { mutableStateOf(false) }
    var selectedResult by remember { mutableStateOf<String?>(null) }

    val infiniteTransition = rememberInfiniteTransition(label = "waveform")
    val waveScale1 by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(400), RepeatMode.Reverse),
        label = "w1"
    )
    val waveScale2 by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 0.2f,
        animationSpec = infiniteRepeatable(tween(550), RepeatMode.Reverse),
        label = "w2"
    )
    val waveScale3 by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(tween(350), RepeatMode.Reverse),
        label = "w3"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .border(1.dp, tvaColors.accentAmber, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.GraphicEq,
                        contentDescription = null,
                        tint = tvaColors.warning,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column {
                    Text(
                        text = stringResource(R.string.voice_dialog_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.voice_dialog_subtitle),
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.height(48.dp)
                        ) {
                            val heights = listOf(waveScale1, waveScale2, waveScale3, waveScale1, waveScale2)
                            heights.forEach { h ->
                                Box(
                                    modifier = Modifier
                                        .width(6.dp)
                                        .height((40 * h).coerceAtLeast(8f).dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(if (isListening) tvaColors.accentAmber else tvaColors.infoBlue)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(
                                if (isListening) R.string.voice_dialog_prompt_listening else R.string.voice_dialog_prompt_idle
                            ),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (isListening) tvaColors.warning else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Text(
                    text = stringResource(R.string.voice_dialog_queries_heading),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                val queries = if (isHindi) {
                    listOf(
                        "4-सिलेंडर इंजन नॉक आवाज़ स्कैन करें",
                        "JCB 3DX हाइड्रोलिक झटका जांचें (DTC 2001)",
                        "BMS 400V हाई सेल रेसिस्टेंस अलर्ट",
                        "P0400 EGR फ्लो खराबी की जांच"
                    )
                } else {
                    listOf(
                        "Scan 4-cylinder engine knock sound",
                        "Diagnose JCB 3DX hydraulic jerk (DTC 2001)",
                        "BMS 400V high cell resistance alert",
                        "Troubleshoot P0400 EGR flow malfunction"
                    )
                }

                queries.forEachIndexed { index, query ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                isListening = true
                                selectedResult = if (isHindi) {
                                    when (index) {
                                        0 -> "ध्वनि विश्लेषण: सिलेंडर #3 में रॉड बेयरिंग क्लियरेंस घिसाव की प्रबल संभावना (89%)। ऑयल प्रेशर और पैन जांचें।"
                                        1 -> "JCB हाइड्रोलिक सिस्टम: DTC 2001 मेन रिलीफ वाल्व प्रेशर स्पाइक (280 बार) दर्शाता है। पायलट फ़िल्टर और सॉलेनॉइड जांचें।"
                                        2 -> "EV हाई वोल्टेज: सेल ब्लॉक #14 डेल्टा-V 110mV से अधिक है। कूलिंग लूप सामान्य है; बैलेंसिंग साइकिल आवश्यक है।"
                                        else -> "EGR फ्लो अपर्याप्त: EGR मार्ग में कार्बन जमाव या वैक्यूम सॉलेनॉइड जाम। सेंसर बदलने से पहले वाल्व बॉडी साफ करें।"
                                    }
                                } else {
                                    when (index) {
                                        0 -> "Acoustic Analysis: High probability (89%) of Rod Bearing Clearance Wear at cylinder #3. Recommend oil pressure check & pan drop."
                                        1 -> "JCB Hydraulic System: DTC 2001 indicates Main Relief Valve pressure spike (280 bar). Check pilot filter & proportional solenoid."
                                        2 -> "EV High Voltage: Cell block #14 delta-V exceeds 110mV. Cooling loop temperature nominal. Balance cycle needed."
                                        else -> "EGR Flow Insufficient: Carbon deposit buildup in EGR passage or stuck vacuum solenoid. Clean valve body before replacing sensor."
                                    }
                                }
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.RecordVoiceOver,
                                contentDescription = null,
                                tint = tvaColors.warning,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = query,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                if (selectedResult != null) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = tvaColors.successSoft),
                        border = BorderStroke(1.dp, tvaColors.success),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(tvaColors.success)
                                )
                                Text(
                                    text = stringResource(R.string.voice_dialog_result_heading),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = tvaColors.success
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = selectedResult ?: "",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    dialPhoneNumber(context, "1800-209-5321")
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = tvaColors.accentAmber,
                    contentColor = tvaColors.onAccentAmber
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Call,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.voice_dialog_call_support), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.voice_dialog_close), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(20.dp)
    )
}

@Composable
fun SeverityBadge(severity: String) {
    val tvaColors = LocalTvaColors.current
    val (bg, fg) = when (severity.uppercase()) {
        "CRITICAL", "CRITICAL_HAZARD" -> tvaColors.dangerSoft to tvaColors.danger
        "HIGH" -> tvaColors.warningSoft to tvaColors.warning
        "MEDIUM" -> tvaColors.infoBlueSoft to tvaColors.infoBlue
        else -> tvaColors.successSoft to tvaColors.success
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = severity.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    tip: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .liquidGlassSurface(shape = RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(40.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = tip,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun SosEmergencyDialog(
    currentHub: String,
    onDismiss: () -> Unit,
    onDispatchSos: () -> Unit
) {
    val context = LocalContext.current
    val tvaColors = LocalTvaColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = tvaColors.danger,
                modifier = Modifier.size(32.dp)
            )
        },
        title = {
            Text(
                text = "Emergency Breakdown SOS",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Active Zone: $currentHub",
                    style = MaterialTheme.typography.labelLarge,
                    color = tvaColors.infoBlue
                )
                Text(
                    text = "Connect immediately with 24/7 TVA Heavy Equipment & EV High-Voltage Field Recovery Desk or log a priority mobile technician dispatch.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    dialPhoneNumber(context, "+919876543210")
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = tvaColors.danger),
                modifier = Modifier.testTag("sos_call_hotline_button")
            ) {
                Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Call 24/7 Desk")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = {
                    onDispatchSos()
                    onDismiss()
                },
                modifier = Modifier.testTag("sos_dispatch_engineer_button")
            ) {
                Text("Dispatch Van")
            }
        }
    )
}

@Composable
fun LiveGoogleLocationBanner(
    liveLocationState: LiveLocationState,
    selectedHub: String,
    onOpenRadarMap: () -> Unit,
    onLocationInfoClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val detected = liveLocationState.currentLocation
    val hasPermission = liveLocationState.permissionStatus == LocationPermissionStatus.GRANTED

    val infiniteTransition = rememberInfiniteTransition(label = "google_location_radar_pulse")
    val radarScale by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.65f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar_scale"
    )
    val radarAlpha by infiniteTransition.animateFloat(
        initialValue = 0.7f,
        targetValue = 0.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar_alpha"
    )

    val containerColor = if (isDark) {
        TvaEmerald900.copy(alpha = 0.48f)
    } else {
        Color(0xFFECFDF5)
    }
    val borderColor = if (isDark) {
        TvaEmerald400.copy(alpha = 0.35f)
    } else {
        Color(0xFFA7F3D0)
    }
    val primaryDotColor = if (isDark) TvaEmerald400 else TvaEmerald500
    val labelGreenColor = if (isDark) TvaEmerald400 else Color(0xFF047857)
    val titleColor = if (isDark) Color(0xFFF8FAFC) else Color(0xFF064E3B)
    val badgeBgColor = if (isDark) Color(0xFF065F46) else TvaEmerald100
    val radarActionBg = if (isDark) Color(0xFF064E3B).copy(alpha = 0.85f) else Color.White.copy(alpha = 0.88f)
    val radarActionColor = if (isDark) TvaEmerald400 else TvaEmerald600

    val cityStateText = remember(detected, liveLocationState.isDetecting, hasPermission, selectedHub) {
        when {
            liveLocationState.isDetecting -> "Detecting GPS..."
            detected != null -> {
                val cityState = listOf(detected.city, detected.state)
                    .filter { it.isNotBlank() }
                    .distinct()
                    .joinToString(", ")
                cityState.ifBlank {
                    detected.shortLabel.ifBlank {
                        detected.formattedAddress.ifBlank { selectedHub }
                    }
                }
            }
            else -> selectedHub
        }
    }

    val accuracyBadge = detected?.accuracyMeters?.let { "±${it.toInt()}m" }

    Surface(
        color = containerColor,
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = if (isDark) 0.dp else 1.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(20.dp))
                    .clickable(
                        onClickLabel = "Location details and hub selector",
                        onClick = onLocationInfoClick
                    )
                    .padding(vertical = 2.dp)
                    .testTag("home_live_location_info_button")
            ) {
                // Pulsing green radar dot
                Box(
                    modifier = Modifier.size(18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .graphicsLayer {
                                scaleX = radarScale
                                scaleY = radarScale
                                alpha = radarAlpha
                            }
                            .clip(CircleShape)
                            .background(primaryDotColor)
                    )
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(primaryDotColor)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "LIVE GOOGLE LOCATION",
                            color = labelGreenColor,
                            fontSize = 10.sp,
                            lineHeight = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.6.sp,
                            maxLines = 1
                        )
                        if (accuracyBadge != null) {
                            Surface(
                                color = badgeBgColor,
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    text = accuracyBadge,
                                    color = labelGreenColor,
                                    fontSize = 9.sp,
                                    lineHeight = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .padding(horizontal = 6.dp, vertical = 1.dp)
                                        .testTag("home_live_location_accuracy_badge")
                                )
                            }
                        }
                    }
                    Text(
                        text = cityStateText,
                        color = titleColor,
                        fontSize = 14.sp,
                        lineHeight = 18.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("home_live_location_city_state")
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                color = radarActionBg,
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(1.dp, borderColor),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(999.dp))
                    .clickable(
                        onClickLabel = "Open nearby mechanics radar map",
                        onClick = onOpenRadarMap
                    )
                    .testTag("home_radar_action_link")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Radar",
                        color = radarActionColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "Open nearby mechanics radar",
                        tint = radarActionColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun LiveLocationSummaryCard(
    liveLocationState: LiveLocationState,
    selectedHub: String,
    onRequestLiveLocation: () -> Unit,
    onOpenHubPicker: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val tvaColors = LocalTvaColors.current
    val detected = liveLocationState.currentLocation
    val hasPermission = liveLocationState.permissionStatus == LocationPermissionStatus.GRANTED
    val isLive = detected != null && detected.isLiveGps

    val coordsText = remember(detected) {
        if (detected != null) {
            val baseCoords = LiveLocationService.formatCoordinateString(detected.latitude, detected.longitude)
            val accuracySuffix = detected.accuracyMeters?.let { " (±${it.toInt()} m)" }.orEmpty()
            "$baseCoords$accuracySuffix"
        } else {
            ""
        }
    }

    val primaryAddressText = when {
        liveLocationState.isDetecting -> stringResource(R.string.live_gps_detecting)
        detected != null -> {
            val rawCoords = LiveLocationService.formatCoordinateString(detected.latitude, detected.longitude)
            if (detected.formattedAddress.isNotBlank() && detected.formattedAddress != rawCoords) {
                detected.formattedAddress
            } else {
                selectedHub.ifBlank { stringResource(R.string.live_gps_badge) }
            }
        }
        !hasPermission -> stringResource(R.string.live_gps_permission_title)
        else -> selectedHub
    }

    val secondaryCoordinatesText = when {
        detected != null -> coordsText
        else -> liveLocationState.errorMessage ?: stringResource(R.string.live_gps_permission_desc)
    }

    Surface(
        color = tvaColors.headerBg,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (isLive) tvaColors.success.copy(alpha = 0.45f) else Color(0xFF334155)
        ),
        shadowElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onOpenHubPicker != null) {
                    Modifier.clickable(
                        onClickLabel = "Change location hub",
                        onClick = onOpenHubPicker
                    )
                } else {
                    Modifier
                }
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = primaryAddressText,
                    color = Color.White,
                    fontSize = 14.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("live_location_address_text")
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = secondaryCoordinatesText,
                    color = Color(0xFF94A3B8),
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("live_location_coordinates_text")
                )
            }

            IconButton(
                onClick = onRequestLiveLocation,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("live_location_action_button")
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF1E293B)),
                    contentAlignment = Alignment.Center
                ) {
                    if (liveLocationState.isDetecting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = tvaColors.accentAmber
                        )
                    } else {
                        Icon(
                            imageVector = if (isLive) Icons.Default.GpsFixed else Icons.Default.MyLocation,
                            contentDescription = if (hasPermission && isLive) {
                                stringResource(R.string.live_gps_refresh_cta)
                            } else {
                                stringResource(R.string.live_gps_enable_cta)
                            },
                            tint = if (isLive) tvaColors.success else tvaColors.accentAmber,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LocationHubDialog(
    selectedHub: String,
    onSelectHub: (String) -> Unit,
    onDismiss: () -> Unit,
    liveLocationState: LiveLocationState = LiveLocationState(),
    onRequestLiveLocation: () -> Unit = {}
) {
    val tvaColors = LocalTvaColors.current
    val hubs = listOf(
        "Mumbai Central & Western Hub",
        "Navi Mumbai & Panvel MIDC Industrial",
        "Pune Chakan Auto & Earthmover Belt",
        "Delhi NCR & Faridabad Heavy Spares Zone",
        "Bengaluru Peenya EV & CNC Corridor"
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.live_gps_dialog_title)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, tvaColors.success.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.GpsFixed,
                                contentDescription = null,
                                tint = tvaColors.success,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = stringResource(R.string.live_gps_badge),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = tvaColors.success
                            )
                        }

                        val detected = liveLocationState.currentLocation
                        if (detected != null) {
                            Text(
                                text = detected.formattedAddress,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.testTag("dialog_detected_address")
                            )
                            Text(
                                text = LiveLocationService.formatCoordinateString(detected.latitude, detected.longitude),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Text(
                                text = if (liveLocationState.isDetecting) {
                                    stringResource(R.string.live_gps_detecting)
                                } else {
                                    liveLocationState.errorMessage ?: stringResource(R.string.live_gps_permission_desc)
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Button(
                            onClick = onRequestLiveLocation,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = tvaColors.accentAmber,
                                contentColor = tvaColors.onAccentAmber
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("refresh_live_gps_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.MyLocation,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (liveLocationState.permissionStatus == LocationPermissionStatus.GRANTED) {
                                    stringResource(R.string.live_gps_refresh_cta)
                                } else {
                                    stringResource(R.string.live_gps_enable_cta)
                                },
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                HorizontalDivider()

                Text(
                    text = stringResource(R.string.live_gps_manual_hubs_title),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                hubs.forEach { hub ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSelectHub(hub)
                                onDismiss()
                            }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedHub == hub,
                            onClick = {
                                onSelectHub(hub)
                                onDismiss()
                            }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = hub, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}
