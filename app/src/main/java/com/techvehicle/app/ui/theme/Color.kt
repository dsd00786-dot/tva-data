package com.techvehicle.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Official TVA Brand Palette Specifications:
// 1. Primary Dark Obsidian: #020617 (Deep Slate / Android Status Bar)
val TvaDarkObsidian = Color(0xFF020617)
val TvaSlate950 = Color(0xFF020617)

// 2. Secondary Surface Dark: #0b1120 & #0f172a
val TvaDarkSurface = Color(0xFF0B1120)
val TvaSlate900 = Color(0xFF0F172A)
val TvaSlate800 = Color(0xFF1E293B)
val TvaSlate700 = Color(0xFF334155)
val TvaSlate600 = Color(0xFF475569)
val TvaSlate500 = Color(0xFF64748B)

// 4. Card Surface Light: #ffffff with crisp soft neutral backdrop #f4f6fa & deep ink #111827
val TvaLightBg = Color(0xFFF4F6FA)
val TvaGrayBorder = Color(0xFFE6EBF2)
val TvaInk900 = Color(0xFF111827)
val TvaInk800 = Color(0xFF1F2937)
val TvaSlate200 = Color(0xFFE2E8F0)
val TvaSlate100 = Color(0xFFF1F5F9)
val TvaSlate50 = Color(0xFFF8FAFC)

// 3. JCB Brand Safety Gold: #facc15 (Yellow 400) aur #eab308 (Yellow 500)
val TvaAmber400 = Color(0xFFFACC15) // JCB Brand Safety Gold 400
val TvaAmber500 = Color(0xFFEAB308) // JCB Brand Safety Gold 500
val TvaAmber600 = Color(0xFFD97706)
val TvaAmber100 = Color(0xFFFEF3C7)
val TvaAmber900 = Color(0xFF78350F)

// 5. Emerald Success Accent: #10b981 (Online status & verified badges)
val TvaEmerald400 = Color(0xFF34D399) // Emerald 400 pulsing GPS dot
val TvaEmerald500 = Color(0xFF10B981) // Emerald Success Accent
val TvaEmerald600 = Color(0xFF059669)
val TvaEmerald100 = Color(0xFFD1FAE5)
val TvaEmerald900 = Color(0xFF064E3B)

// 6. Cyan Tech Reticle: #0284c7 / #38bdf8
val TvaCyanReticle = Color(0xFF0284C7) // Cyan Tech Reticle 600
val TvaCyanLight = Color(0xFF38BDF8)   // Cyan Tech Reticle 400
val TvaCyan100 = Color(0xFFCFFAFE)
val TvaCyan600 = Color(0xFF0284C7)

val TvaBlue600 = Color(0xFF2563EB)
val TvaBlue500 = Color(0xFF3B82F6)
val TvaBlue100 = Color(0xFFDBEAFE)
val TvaBlue900 = Color(0xFF1E3A8A)

val TvaRose600 = Color(0xFFE11D48)
val TvaRose100 = Color(0xFFFFE4E6)
val TvaRose900 = Color(0xFF881337)

val TvaViolet600 = Color(0xFF7C3AED)
val TvaViolet100 = Color(0xFFEDE9FE)

// Phone-Only Automotive Diagnostic Login Palette
val TvaAuthDeepNavy = Color(0xFF020A1A)
val TvaAuthCardTop = Color(0xFF071B42)
val TvaAuthCardBottom = Color(0xFF030D22)
val TvaAuthInputBg = Color(0xFF041029)
val TvaAuthPillBg = Color(0xFF06132E)
val TvaAuthElectricBlue = Color(0xFF078BFF)
val TvaAuthGlowCyan = Color(0xFF28B5FF)
val TvaAuthYellowTop = Color(0xFFFFE347)
val TvaAuthYellowBottom = Color(0xFFFFC400)
val TvaAuthYellowSolid = Color(0xFFFFD600)
val TvaAuthLightSurface = Color(0xFFF1F6FC)

@Immutable
data class TvaExtendedColors(
    val headerBg: Color,
    val headerContent: Color,
    val headerSubtle: Color,
    val accentAmber: Color,
    val onAccentAmber: Color,
    val accentAmberSoft: Color,
    val success: Color,
    val successSoft: Color,
    val warning: Color,
    val warningSoft: Color,
    val danger: Color,
    val dangerSoft: Color,
    val infoBlue: Color,
    val infoBlueSoft: Color,
    val cyanReticle: Color,
    val cyanLight: Color,
    val violet: Color,
    val violetSoft: Color,
    val cardBorder: Color,
    val glassSurfaceTop: Color,
    val glassSurfaceBottom: Color,
    val glassBorderTop: Color,
    val glassBorderBottom: Color,
    val glassReflection: Color,
    val glassRipple: Color
)

val LightTvaExtendedColors = TvaExtendedColors(
    headerBg = TvaSlate900,
    headerContent = Color(0xFFFFFFFF),
    headerSubtle = Color(0xFF94A3B8),
    accentAmber = TvaAmber400,
    onAccentAmber = TvaSlate950,
    accentAmberSoft = TvaAmber100,
    success = TvaEmerald500, // #10b981 Emerald Success
    successSoft = TvaEmerald100,
    warning = TvaAmber500,   // #eab308 JCB Brand Safety Gold
    warningSoft = TvaAmber100,
    danger = TvaRose600,
    dangerSoft = TvaRose100,
    infoBlue = TvaCyanReticle, // #0284c7 Cyan Tech Reticle
    infoBlueSoft = TvaCyan100,
    cyanReticle = TvaCyanReticle,
    cyanLight = TvaCyanLight,
    violet = TvaViolet600,
    violetSoft = TvaViolet100,
    cardBorder = TvaGrayBorder,
    glassSurfaceTop = Color.White,
    glassSurfaceBottom = Color(0xFFFCFDFE),
    glassBorderTop = Color(0xFFE6EBF2),
    glassBorderBottom = Color(0xFFDCE4EF),
    glassReflection = Color.White.copy(alpha = 0.25f),
    glassRipple = Color(0xFF38BDF8).copy(alpha = 0.36f)
)

val DarkTvaExtendedColors = TvaExtendedColors(
    headerBg = TvaDarkObsidian, // #020617 Deep Slate / Android Status Bar
    headerContent = Color(0xFFF8FAFC),
    headerSubtle = Color(0xFF94A3B8),
    accentAmber = TvaAmber400,   // #facc15 JCB Brand Safety Gold 400
    onAccentAmber = TvaSlate950,
    accentAmberSoft = Color(0xFF451A03),
    success = TvaEmerald500,     // #10b981 Emerald Success Accent
    successSoft = Color(0xFF064E3B),
    warning = TvaAmber500,       // #eab308 JCB Brand Safety Gold 500
    warningSoft = Color(0xFF451A03),
    danger = Color(0xFFFB7185),
    dangerSoft = Color(0xFF4C0519),
    infoBlue = TvaCyanLight,     // #38bdf8 Cyan Tech Reticle
    infoBlueSoft = Color(0xFF082F49),
    cyanReticle = TvaCyanReticle,
    cyanLight = TvaCyanLight,
    violet = Color(0xFFA78BFA),
    violetSoft = Color(0xFF2E1065),
    cardBorder = TvaSlate800,    // #1e293b
    glassSurfaceTop = Color(0xFF162238).copy(alpha = 0.66f),
    glassSurfaceBottom = Color(0xFF0B1120).copy(alpha = 0.50f),
    glassBorderTop = Color.White.copy(alpha = 0.30f),
    glassBorderBottom = TvaCyanLight.copy(alpha = 0.16f),
    glassReflection = Color.White.copy(alpha = 0.12f),
    glassRipple = Color(0xFF7DD3FC).copy(alpha = 0.50f)
)

val LocalTvaColors = staticCompositionLocalOf { LightTvaExtendedColors }
