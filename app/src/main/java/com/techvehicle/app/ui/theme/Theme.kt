package com.techvehicle.app.ui.theme

import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import android.content.res.Resources
import android.graphics.Color as AndroidColor
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.techvehicle.app.data.firebase.findActivity
import com.techvehicle.app.ui.components.rememberLiquidGlassWaterIndication
import java.util.Locale

val LocalIsDarkTheme = staticCompositionLocalOf { false }

private class LocalizedResourcesContextWrapper(
    base: Context,
    private val localizedResources: Resources
) : ContextWrapper(base) {
    override fun getResources(): Resources = localizedResources
}

private val LightColors = lightColorScheme(
    primary = TvaBlue600,
    onPrimary = Color.White,
    primaryContainer = TvaBlue100,
    onPrimaryContainer = TvaBlue900,
    secondary = TvaCyanReticle, // #0284c7 Cyan Tech Reticle
    onSecondary = Color.White,
    secondaryContainer = TvaCyan100,
    onSecondaryContainer = Color(0xFF0C4A6E),
    tertiary = TvaEmerald500, // #10b981 Emerald Success Accent
    onTertiary = Color.White,
    tertiaryContainer = TvaEmerald100,
    onTertiaryContainer = TvaEmerald900,
    background = TvaLightBg,
    onBackground = TvaInk900,
    surface = Color.White, // #ffffff Card Surface Light
    onSurface = TvaInk900,
    surfaceVariant = TvaSlate100,
    onSurfaceVariant = TvaSlate600,
    outline = TvaGrayBorder, // #e5e7eb crisp subtle border
    outlineVariant = TvaSlate200,
    error = TvaRose600,
    onError = Color.White,
    errorContainer = TvaRose100,
    onErrorContainer = TvaRose900
)

private val DarkColors = darkColorScheme(
    primary = TvaAmber400, // #facc15 JCB Safety Gold 400
    onPrimary = TvaDarkObsidian, // #020617 Primary Dark Obsidian
    primaryContainer = TvaSlate900, // #0f172a Secondary Surface Dark
    onPrimaryContainer = TvaAmber400,
    secondary = TvaCyanLight, // #38bdf8 Cyan Tech Reticle
    onSecondary = TvaDarkObsidian,
    secondaryContainer = Color(0xFF082F49),
    onSecondaryContainer = TvaCyan100,
    tertiary = TvaEmerald500, // #10b981 Emerald Success Accent
    onTertiary = TvaDarkObsidian,
    tertiaryContainer = TvaEmerald900,
    onTertiaryContainer = TvaEmerald100,
    background = TvaDarkObsidian, // #020617 Primary Dark Obsidian
    onBackground = TvaSlate50,
    surface = TvaDarkSurface, // #0b1120 Secondary Surface Dark
    onSurface = TvaSlate50,
    surfaceVariant = TvaSlate900, // #0f172a Secondary Surface Dark
    onSurfaceVariant = Color(0xFFCBD5E1),
    outline = TvaSlate800, // #1e293b
    outlineVariant = TvaSlate700,
    error = Color(0xFFFB7185),
    onError = TvaSlate950,
    errorContainer = TvaRose900,
    onErrorContainer = TvaRose100
)

val TvaShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

/**
 * TvaThemeProvider: Centralized Material 3 Theme & Multilingual Locale Provider.
 * Exposes [ThemeController] via [LocalThemeController] and [LanguageController] via
 * [LocalLanguageController], dynamically applying localized string resources, script fonts,
 * and RTL layout direction across the entire Compose hierarchy while preserving the underlying
 * ComponentActivity in ContextWrapper chains.
 */
@Composable
fun TvaThemeProvider(
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val baseConfiguration = LocalConfiguration.current
    ThemePreferences.init(context)
    LanguagePreferences.init(context)

    val themeMode by ThemePreferences.themeMode.collectAsStateWithLifecycle()
    val dynamicColor by ThemePreferences.dynamicColor.collectAsStateWithLifecycle()
    val selectedLanguage by LanguagePreferences.selectedLanguage.collectAsStateWithLifecycle()
    val systemDark = isSystemInDarkTheme()

    val isDarkThemeActive = when (themeMode) {
        AppThemeMode.SYSTEM -> systemDark
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }

    val activity = remember(context) { context.findActivity() as? ComponentActivity }
    DisposableEffect(activity, isDarkThemeActive) {
        if (activity != null) {
            val statusBarStyle = if (isDarkThemeActive) {
                SystemBarStyle.dark(AndroidColor.TRANSPARENT)
            } else {
                SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
            }
            val navBarStyle = if (isDarkThemeActive) {
                SystemBarStyle.dark(AndroidColor.TRANSPARENT)
            } else {
                SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
            }
            activity.enableEdgeToEdge(
                statusBarStyle = statusBarStyle,
                navigationBarStyle = navBarStyle
            )
        }
        onDispose {}
    }

    val localizedConfiguration = remember(baseConfiguration, selectedLanguage) {
        val locale = Locale.forLanguageTag(selectedLanguage.androidLocaleTag)
        Locale.setDefault(locale)
        Configuration(baseConfiguration).apply {
            setLocale(locale)
            setLayoutDirection(locale)
        }
    }

    val localizedContext = remember(context, localizedConfiguration) {
        val configCtx = context.createConfigurationContext(localizedConfiguration)
        LocalizedResourcesContextWrapper(context, configCtx.resources)
    }

    val layoutDirection = if (selectedLanguage.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    val themeController = remember(context, themeMode, dynamicColor, isDarkThemeActive) {
        ThemeController(
            currentThemeMode = themeMode,
            isDynamicColor = dynamicColor,
            isDarkThemeActive = isDarkThemeActive,
            onThemeModeChange = { mode -> ThemePreferences.setThemeMode(context, mode) },
            onDynamicColorChange = { enabled -> ThemePreferences.setDynamicColor(context, enabled) },
            onToggleTheme = { ThemePreferences.toggleTheme(context, isDarkThemeActive) }
        )
    }

    val languageController = remember(context, selectedLanguage) {
        LanguageController(
            currentLanguage = selectedLanguage,
            onLanguageChange = { lang -> LanguagePreferences.setLanguage(context, lang) },
            onToggleEnglishHindi = { LanguagePreferences.toggleEnglishHindi(context) }
        )
    }

    CompositionLocalProvider(
        LocalThemeController provides themeController,
        LocalLanguageController provides languageController,
        LocalConfiguration provides localizedConfiguration,
        LocalContext provides localizedContext,
        LocalLayoutDirection provides layoutDirection
    ) {
        TechVehicleTheme(
            darkTheme = isDarkThemeActive,
            dynamicColor = dynamicColor,
            language = selectedLanguage,
            content = content
        )
    }
}

@Composable
fun TechVehicleTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    language: SupportedLanguage = SupportedLanguage.ENGLISH,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }
    val extendedColors = if (darkTheme) DarkTvaExtendedColors else LightTvaExtendedColors
    val typography = remember(language) { tvaTypographyForLanguage(language) }

    CompositionLocalProvider(
        LocalTvaColors provides extendedColors,
        LocalIsDarkTheme provides darkTheme
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = TvaShapes
        ) {
            val waterIndication = rememberLiquidGlassWaterIndication(color = extendedColors.glassRipple)
            CompositionLocalProvider(
                LocalIndication provides waterIndication,
                content = content
            )
        }
    }
}
