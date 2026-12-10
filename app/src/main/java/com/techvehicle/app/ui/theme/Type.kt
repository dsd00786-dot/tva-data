package com.techvehicle.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.techvehicle.app.R

// High-Tech Precision Automotive & JCB Industrial Display Typography
val RajdhaniFamily = FontFamily(
    Font(R.font.rajdhani, FontWeight.Normal),
    Font(R.font.rajdhani, FontWeight.Medium),
    Font(R.font.rajdhani, FontWeight.SemiBold),
    Font(R.font.rajdhani, FontWeight.Bold)
)

// Modern Precision UI & Body Typography (English & European)
val InterFamily = FontFamily(
    Font(R.font.inter, FontWeight.Normal),
    Font(R.font.inter, FontWeight.Medium),
    Font(R.font.inter, FontWeight.SemiBold),
    Font(R.font.inter, FontWeight.Bold)
)

val RobotoFamily = FontFamily(
    Font(R.font.roboto, FontWeight.Normal),
    Font(R.font.roboto, FontWeight.Medium),
    Font(R.font.roboto, FontWeight.SemiBold),
    Font(R.font.roboto, FontWeight.Bold)
)

// Monospace Telemetry, Pinouts & Fault Codes
val JetBrainsMonoFamily = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Normal),
    Font(R.font.jetbrains_mono, FontWeight.SemiBold),
    Font(R.font.jetbrains_mono, FontWeight.Bold)
)

// Script-specific local Noto Sans fonts (no Downloadable Fonts latency, offline-safe)
val DevanagariFamily = FontFamily(
    Font(R.font.noto_sans_devanagari, FontWeight.Normal),
    Font(R.font.noto_sans_devanagari, FontWeight.Medium),
    Font(R.font.noto_sans_devanagari, FontWeight.SemiBold),
    Font(R.font.noto_sans_devanagari, FontWeight.Bold)
)

val GujaratiFamily = FontFamily(
    Font(R.font.noto_sans_gujarati, FontWeight.Normal),
    Font(R.font.noto_sans_gujarati, FontWeight.Medium),
    Font(R.font.noto_sans_gujarati, FontWeight.SemiBold),
    Font(R.font.noto_sans_gujarati, FontWeight.Bold)
)

val BengaliFamily = FontFamily(
    Font(R.font.noto_sans_bengali, FontWeight.Normal),
    Font(R.font.noto_sans_bengali, FontWeight.Medium),
    Font(R.font.noto_sans_bengali, FontWeight.SemiBold),
    Font(R.font.noto_sans_bengali, FontWeight.Bold)
)

val GurmukhiFamily = FontFamily(
    Font(R.font.noto_sans_gurmukhi, FontWeight.Normal),
    Font(R.font.noto_sans_gurmukhi, FontWeight.Medium),
    Font(R.font.noto_sans_gurmukhi, FontWeight.SemiBold),
    Font(R.font.noto_sans_gurmukhi, FontWeight.Bold)
)

val TamilFamily = FontFamily(
    Font(R.font.noto_sans_tamil, FontWeight.Normal),
    Font(R.font.noto_sans_tamil, FontWeight.Medium),
    Font(R.font.noto_sans_tamil, FontWeight.SemiBold),
    Font(R.font.noto_sans_tamil, FontWeight.Bold)
)

val TeluguFamily = FontFamily(
    Font(R.font.noto_sans_telugu, FontWeight.Normal),
    Font(R.font.noto_sans_telugu, FontWeight.Medium),
    Font(R.font.noto_sans_telugu, FontWeight.SemiBold),
    Font(R.font.noto_sans_telugu, FontWeight.Bold)
)

val KannadaFamily = FontFamily(
    Font(R.font.noto_sans_kannada, FontWeight.Normal),
    Font(R.font.noto_sans_kannada, FontWeight.Medium),
    Font(R.font.noto_sans_kannada, FontWeight.SemiBold),
    Font(R.font.noto_sans_kannada, FontWeight.Bold)
)

val MalayalamFamily = FontFamily(
    Font(R.font.noto_sans_malayalam, FontWeight.Normal),
    Font(R.font.noto_sans_malayalam, FontWeight.Medium),
    Font(R.font.noto_sans_malayalam, FontWeight.SemiBold),
    Font(R.font.noto_sans_malayalam, FontWeight.Bold)
)

val UrduNastaliqFamily = FontFamily(
    Font(R.font.noto_nastaliq_urdu, FontWeight.Normal),
    Font(R.font.noto_nastaliq_urdu, FontWeight.Medium),
    Font(R.font.noto_nastaliq_urdu, FontWeight.SemiBold),
    Font(R.font.noto_nastaliq_urdu, FontWeight.Bold)
)

val ArabicFamily = FontFamily(
    Font(R.font.noto_sans_arabic, FontWeight.Normal),
    Font(R.font.noto_sans_arabic, FontWeight.Medium),
    Font(R.font.noto_sans_arabic, FontWeight.SemiBold),
    Font(R.font.noto_sans_arabic, FontWeight.Bold)
)

val ChineseFamily = FontFamily(
    Font(R.font.noto_sans_sc, FontWeight.Normal),
    Font(R.font.noto_sans_sc, FontWeight.Medium),
    Font(R.font.noto_sans_sc, FontWeight.SemiBold),
    Font(R.font.noto_sans_sc, FontWeight.Bold)
)

val JapaneseFamily = FontFamily(
    Font(R.font.noto_sans_jp, FontWeight.Normal),
    Font(R.font.noto_sans_jp, FontWeight.Medium),
    Font(R.font.noto_sans_jp, FontWeight.SemiBold),
    Font(R.font.noto_sans_jp, FontWeight.Bold)
)

// Compatibility aliases
val SpaceGroteskFamily = RajdhaniFamily
val PlusJakartaSansFamily = InterFamily

val TvaDtcCodeStyle = TextStyle(
    fontFamily = RobotoFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 22.sp,
    lineHeight = 28.sp,
    letterSpacing = 0.4.sp
)

fun fontFamilyForLanguage(language: SupportedLanguage): FontFamily = when (language) {
    SupportedLanguage.HINDI,
    SupportedLanguage.MARATHI,
    SupportedLanguage.NEPALI -> DevanagariFamily
    SupportedLanguage.GUJARATI -> GujaratiFamily
    SupportedLanguage.BENGALI -> BengaliFamily
    SupportedLanguage.PUNJABI -> GurmukhiFamily
    SupportedLanguage.TAMIL -> TamilFamily
    SupportedLanguage.TELUGU -> TeluguFamily
    SupportedLanguage.KANNADA -> KannadaFamily
    SupportedLanguage.MALAYALAM -> MalayalamFamily
    SupportedLanguage.URDU -> UrduNastaliqFamily
    SupportedLanguage.ARABIC -> ArabicFamily
    SupportedLanguage.CHINESE -> ChineseFamily
    SupportedLanguage.JAPANESE -> JapaneseFamily
    SupportedLanguage.ENGLISH,
    SupportedLanguage.FRENCH,
    SupportedLanguage.GERMAN,
    SupportedLanguage.SPANISH,
    SupportedLanguage.PORTUGUESE,
    SupportedLanguage.INDONESIAN -> InterFamily
}

fun isIndicOrComplexScript(language: SupportedLanguage): Boolean = when (language) {
    SupportedLanguage.HINDI,
    SupportedLanguage.GUJARATI,
    SupportedLanguage.MARATHI,
    SupportedLanguage.BENGALI,
    SupportedLanguage.PUNJABI,
    SupportedLanguage.TAMIL,
    SupportedLanguage.TELUGU,
    SupportedLanguage.KANNADA,
    SupportedLanguage.MALAYALAM,
    SupportedLanguage.URDU,
    SupportedLanguage.NEPALI,
    SupportedLanguage.ARABIC -> true
    else -> false
}

fun tvaTypographyForLanguage(language: SupportedLanguage): Typography {
    val scriptFamily = fontFamilyForLanguage(language)
    val isComplex = isIndicOrComplexScript(language)
    val displayFamily = if (isComplex) scriptFamily else InterFamily

    // Apply balanced line-height for Hindi & Indian/RTL scripts so matras never clip or collide
    val titleLargeLineHeight = if (language == SupportedLanguage.URDU) 30.sp else if (isComplex) 26.sp else 24.sp
    val headingLineHeight = if (language == SupportedLanguage.URDU) 33.sp else if (isComplex) 29.sp else 27.sp
    val mainServiceLineHeight = if (language == SupportedLanguage.URDU) 25.sp else if (isComplex) 22.5.sp else 21.sp
    val compactTitleLineHeight = if (language == SupportedLanguage.URDU) 23.sp else if (isComplex) 20.5.sp else 19.sp
    val bodyLineHeight = if (language == SupportedLanguage.URDU) 24.sp else if (isComplex) 21.5.sp else 19.5.sp
    val smallLineHeight = if (language == SupportedLanguage.URDU) 21.sp else if (isComplex) 18.5.sp else 16.5.sp

    return Typography(
        headlineLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 23.sp,
            lineHeight = 30.sp,
            letterSpacing = (-0.2).sp
        ),
        // Primary screen heading: 20.5sp / Bold
        headlineMedium = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.5.sp,
            lineHeight = headingLineHeight,
            letterSpacing = (-0.15).sp
        ),
        // Section heading: 18.5sp / Bold
        headlineSmall = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.5.sp,
            lineHeight = titleLargeLineHeight,
            letterSpacing = (-0.1).sp
        ),
        // Card group & dialog title: 17.5sp / Bold
        titleLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 17.5.sp,
            lineHeight = titleLargeLineHeight,
            letterSpacing = (-0.1).sp
        ),
        // Main service card & list title: 15.5sp / SemiBold
        titleMedium = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.5.sp,
            lineHeight = mainServiceLineHeight,
            letterSpacing = 0.sp
        ),
        // Compact card title & row header: 14sp / SemiBold
        titleSmall = TextStyle(
            fontFamily = scriptFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            lineHeight = compactTitleLineHeight,
            letterSpacing = 0.sp
        ),
        // Primary body text: 14.5sp / Regular
        bodyLarge = TextStyle(
            fontFamily = scriptFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 14.5.sp,
            lineHeight = bodyLineHeight,
            letterSpacing = 0.sp
        ),
        // Standard supporting text: 13.5sp / Regular
        bodyMedium = TextStyle(
            fontFamily = scriptFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 13.5.sp,
            lineHeight = bodyLineHeight,
            letterSpacing = 0.sp
        ),
        // Secondary caption & metadata: 12sp / Regular
        bodySmall = TextStyle(
            fontFamily = scriptFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = smallLineHeight,
            letterSpacing = 0.sp
        ),
        // Action buttons & primary labels: 13.5sp / SemiBold
        labelLarge = TextStyle(
            fontFamily = scriptFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.5.sp,
            lineHeight = 18.sp,
            letterSpacing = 0.sp
        ),
        // Filter chips & medium badges: 12sp / Medium
        labelMedium = TextStyle(
            fontFamily = scriptFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.sp
        ),
        // Compact pill tags, IDs & micro badges: 11sp / Medium
        labelSmall = TextStyle(
            fontFamily = scriptFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 14.5.sp,
            letterSpacing = 0.sp
        )
    )
}

val TvaTypography = tvaTypographyForLanguage(SupportedLanguage.ENGLISH)
