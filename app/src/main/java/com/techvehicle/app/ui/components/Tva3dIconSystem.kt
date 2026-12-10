package com.techvehicle.app.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import com.techvehicle.app.R
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Handyman
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.techvehicle.app.ui.theme.LocalIsDarkTheme
import com.techvehicle.app.ui.theme.TvaAmber400
import com.techvehicle.app.ui.theme.TvaAmber500
import com.techvehicle.app.ui.theme.TvaCyanLight
import com.techvehicle.app.ui.theme.TvaCyanReticle
import com.techvehicle.app.ui.theme.TvaDarkObsidian
import com.techvehicle.app.ui.theme.TvaDarkSurface
import com.techvehicle.app.ui.theme.TvaEmerald500
import com.techvehicle.app.ui.theme.TvaGrayBorder
import com.techvehicle.app.ui.theme.TvaSlate200
import com.techvehicle.app.ui.theme.TvaSlate700
import com.techvehicle.app.ui.theme.TvaSlate800
import com.techvehicle.app.ui.theme.TvaSlate900

enum class Tva3dAccentTone {
    YELLOW,
    BLUE,
    GREEN,
    STEEL
}

fun Tva3dAccentTone.highlightColor(): Color = when (this) {
    Tva3dAccentTone.YELLOW -> TvaAmber400
    Tva3dAccentTone.BLUE -> TvaCyanLight
    Tva3dAccentTone.GREEN -> TvaEmerald500
    Tva3dAccentTone.STEEL -> Color(0xFF94A3B8)
}

fun Tva3dAccentTone.deepGlowColor(): Color = when (this) {
    Tva3dAccentTone.YELLOW -> TvaAmber500
    Tva3dAccentTone.BLUE -> TvaCyanReticle
    Tva3dAccentTone.GREEN -> TvaEmerald500
    Tva3dAccentTone.STEEL -> TvaSlate700
}

/**
 * Renders TVA inside icons in an Apple iOS / CarPlay-inspired tactile 3D squircle style.
 * Flagship vehicles and tools (JCB, Car, Bike, Engine Scanner, Spare Parts) render as
 * high-craft studio 3D Apple squircle tiles; other icons retain crisp proportional rendering.
 */
@Composable
fun Tva3dAssetImage(
    @DrawableRes drawableRes: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 54.dp
) {
    val isVectorAsset = drawableRes == R.drawable.ic_3d_jcb_service ||
        drawableRes == R.drawable.ic_3d_car_service ||
        drawableRes == R.drawable.ic_3d_bike_service ||
        drawableRes == R.drawable.ic_3d_engine_scan ||
        drawableRes == R.drawable.ic_3d_spare_parts ||
        drawableRes == R.drawable.ic_3d_symptom_wizard ||
        drawableRes == R.drawable.ic_3d_schematics ||
        drawableRes == R.drawable.ic_3d_diagnostics ||
        drawableRes == R.drawable.ic_3d_field_techs ||
        drawableRes == R.drawable.ic_3d_fleet_spend ||
        drawableRes == R.drawable.ic_3d_home_repairs ||
        drawableRes == R.drawable.ic_3d_doc_locker ||
        drawableRes == R.drawable.ic_3d_masterclasses

    if (isVectorAsset) {
        val squircleShape = RoundedCornerShape(percent = 28)
        val (primaryColor, secondaryColor) = when (drawableRes) {
            R.drawable.ic_3d_jcb_service -> Color(0xFFFFB300) to Color(0xFFF57C00) // Rich Amber Gold / JCB Yellow
            R.drawable.ic_3d_car_service -> Color(0xFF2979FF) to Color(0xFF1565C0) // Apple Blue
            R.drawable.ic_3d_bike_service -> Color(0xFFFF5252) to Color(0xFFC62828) // Racing Red
            R.drawable.ic_3d_engine_scan -> Color(0xFF00E5FF) to Color(0xFF00838F) // Cyan Teal
            R.drawable.ic_3d_spare_parts -> Color(0xFF69F0AE) to Color(0xFF2E7D32) // Emerald Green
            R.drawable.ic_3d_symptom_wizard -> Color(0xFFE040FB) to Color(0xFF7B1FA2) // Purple AI
            R.drawable.ic_3d_schematics -> Color(0xFFFFAB40) to Color(0xFFE65100) // Orange
            R.drawable.ic_3d_diagnostics -> Color(0xFF448AFF) to Color(0xFF0D47A1) // Indigo
            R.drawable.ic_3d_field_techs -> Color(0xFF00E676) to Color(0xFF1B5E20) // Green Tech
            else -> Color(0xFF78909C) to Color(0xFF37474F)
        }

        Box(
            modifier = modifier
                .size(size)
                .shadow(
                    elevation = 8.dp,
                    shape = squircleShape,
                    ambientColor = primaryColor.copy(alpha = 0.30f),
                    spotColor = secondaryColor.copy(alpha = 0.45f)
                )
                .clip(squircleShape)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(primaryColor, secondaryColor)
                    ),
                    shape = squircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            // Inner frosted glass depth layer
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.22f),
                                Color.Transparent
                            )
                        )
                    )
            )
            Image(
                painter = painterResource(id = drawableRes),
                contentDescription = contentDescription,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(size * 0.78f)
            )
            // Apple iOS top specular glass highlight & crisp dual-tone rim border
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            0.0f to Color.White.copy(alpha = 0.38f),
                            0.35f to Color.White.copy(alpha = 0.06f),
                            0.36f to Color.Transparent,
                            1.0f to Color.Black.copy(alpha = 0.15f)
                        )
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.70f),
                                Color.White.copy(alpha = 0.15f)
                            )
                        ),
                        shape = squircleShape
                    )
            )
        }
    } else {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = contentDescription,
            contentScale = ContentScale.Fit,
            modifier = modifier.size(size)
        )
    }
}

/**
 * Clean, elevated Apple-style rounded-square icon plinth displaying TVA icons at high clarity
 * with soft ambient depth, frosted glass top sheen, and spring press/hover feedback.
 */
@Composable
fun Tva3dRoundedIconContainer(
    @DrawableRes drawableRes: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    accentTone: Tva3dAccentTone = Tva3dAccentTone.STEEL,
    containerSize: Dp = 68.dp,
    iconSize: Dp = 54.dp,
    cornerRadius: Dp = 18.dp,
    isSelected: Boolean = false,
    isPressed: Boolean = false,
    isHovered: Boolean = false
) {
    val isDark = LocalIsDarkTheme.current
    val shape = RoundedCornerShape(cornerRadius)
    val accent = accentTone.highlightColor()
    val deepGlow = accentTone.deepGlowColor()

    val targetScale = when {
        isPressed -> 0.94f
        isHovered -> 1.05f
        isSelected -> 1.02f
        else -> 1.0f
    }
    val scale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "tva3d_container_scale"
    )
    val shadowElevation by animateDpAsState(
        targetValue = when {
            isPressed -> 1.dp
            isSelected || isHovered -> 7.dp
            else -> 3.dp
        },
        label = "tva3d_container_shadow"
    )
    val rimColor by animateColorAsState(
        targetValue = when {
            isSelected -> accent.copy(alpha = 0.85f)
            isHovered || isPressed -> accent.copy(alpha = 0.60f)
            accentTone != Tva3dAccentTone.STEEL -> accent.copy(alpha = if (isDark) 0.36f else 0.28f)
            else -> if (isDark) Color.White.copy(alpha = 0.14f) else TvaGrayBorder
        },
        label = "tva3d_container_rim"
    )

    val containerBrush = if (isDark) {
        val topHighlight = when {
            isSelected -> deepGlow.copy(alpha = 0.32f)
            accentTone != Tva3dAccentTone.STEEL -> deepGlow.copy(alpha = 0.16f)
            else -> TvaSlate800
        }
        Brush.linearGradient(
            colors = listOf(
                topHighlight.compositeOverFallback(TvaSlate800).copy(alpha = 0.88f),
                TvaSlate900.copy(alpha = 0.86f),
                TvaDarkObsidian.copy(alpha = 0.82f)
            )
        )
    } else {
        val topLight = when {
            isSelected -> deepGlow.copy(alpha = 0.12f).compositeOverFallback(Color.White)
            accentTone != Tva3dAccentTone.STEEL -> deepGlow.copy(alpha = 0.05f).compositeOverFallback(Color.White)
            else -> Color.White
        }
        Brush.linearGradient(colors = listOf(topLight, Color.White, Color(0xFFF8FAFC)))
    }

    Box(
        modifier = modifier
            .size(containerSize)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = shadowElevation,
                shape = shape,
                ambientColor = if (isDark) Color.Black else Color(0x1A0F172A),
                spotColor = if (isSelected) deepGlow.copy(alpha = 0.35f) else Color(0x180F172A)
            )
            .clip(shape)
            .background(brush = containerBrush, shape = shape)
            .border(
                border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, rimColor),
                shape = shape
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(containerSize * 0.88f)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accent.copy(alpha = if (isSelected) 0.18f else if (isDark) 0.12f else 0.08f),
                            Color.Transparent
                        )
                    )
                )
        )
        Tva3dAssetImage(
            drawableRes = drawableRes,
            contentDescription = contentDescription,
            size = iconSize
        )
    }
}

/**
 * Premium native Android service category card displaying an existing icon prominently
 * above a crisp, centered title on a clean white (or refined dark) elevated surface.
 *
 * - Large main cards (`isLarge = true`): 64-80dp icon (default 72dp), 17-19sp SemiBold title, 18dp corners.
 * - Compact cards (`isLarge = false`): 48-60dp icon (default 52dp), 15-17sp Medium/SemiBold title, 16dp corners.
 */
@Composable
fun TvaServiceCategoryCard(
    label: String,
    @DrawableRes drawableRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    accentTone: Tva3dAccentTone = Tva3dAccentTone.STEEL,
    isLarge: Boolean = true,
    isSelected: Boolean = false,
    iconSizeOverride: Dp? = null
) {
    val isDark = LocalIsDarkTheme.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()

    val cornerRadius = if (isLarge) 22.dp else 18.dp
    val shape = RoundedCornerShape(cornerRadius)
    val accent = accentTone.highlightColor()
    val deepGlow = accentTone.deepGlowColor()

    val iconSize = iconSizeOverride ?: if (isLarge) 74.dp else 54.dp
    val haloSize = iconSize + if (isLarge) 10.dp else 6.dp

    val tileScale by animateFloatAsState(
        targetValue = when {
            isPressed -> 0.94f
            isHovered -> 1.03f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "service_card_scale"
    )

    val cardElevation by animateDpAsState(
        targetValue = when {
            isPressed -> 1.dp
            isSelected || isHovered -> if (isLarge) 7.dp else 5.dp
            else -> if (isLarge) 4.dp else 3.dp
        },
        label = "service_card_elevation"
    )

    val cardBrush = if (isDark) {
        val topTintAlpha = when {
            isSelected -> 0.22f
            isLarge && (accentTone == Tva3dAccentTone.YELLOW || accentTone == Tva3dAccentTone.BLUE) -> 0.14f
            accentTone != Tva3dAccentTone.STEEL -> 0.08f
            else -> 0f
        }
        val topSurface = if (topTintAlpha > 0f) {
            deepGlow.copy(alpha = topTintAlpha).compositeOverFallback(TvaDarkSurface)
        } else {
            TvaDarkSurface
        }
        val bottomSurface = if (isLarge && topTintAlpha > 0f) {
            deepGlow.copy(alpha = 0.04f).compositeOverFallback(TvaDarkSurface)
        } else {
            TvaDarkSurface
        }
        Brush.verticalGradient(colors = listOf(topSurface, bottomSurface))
    } else {
        val topLight = if (isLarge && (accentTone == Tva3dAccentTone.YELLOW || accentTone == Tva3dAccentTone.BLUE)) {
            accent.copy(alpha = 0.07f).compositeOverFallback(Color.White)
        } else {
            Color.White
        }
        Brush.verticalGradient(colors = listOf(topLight, Color.White))
    }

    val borderBrush = when {
        isSelected -> Brush.linearGradient(
            listOf(accent.copy(alpha = 0.90f), deepGlow.copy(alpha = 0.55f))
        )
        isLarge && (accentTone == Tva3dAccentTone.YELLOW || accentTone == Tva3dAccentTone.BLUE) -> Brush.linearGradient(
            listOf(
                accent.copy(alpha = if (isDark) 0.52f else 0.45f),
                deepGlow.copy(alpha = if (isDark) 0.20f else 0.18f)
            )
        )
        isDark -> Brush.linearGradient(listOf(TvaSlate800, TvaSlate800))
        else -> Brush.linearGradient(listOf(TvaGrayBorder, TvaGrayBorder))
    }

    val titleBaseStyle = if (isLarge) {
        MaterialTheme.typography.titleMedium.copy(
            fontSize = 15.5.sp,
            lineHeight = 19.sp,
            fontWeight = FontWeight.Bold
        )
    } else {
        MaterialTheme.typography.titleSmall.copy(
            fontSize = 11.5.sp,
            lineHeight = 14.5.sp,
            fontWeight = FontWeight.SemiBold
        )
    }

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = if (isLarge) 152.dp else 112.dp)
            .heightIn(min = if (isLarge) 152.dp else 112.dp)
            .graphicsLayer {
                scaleX = tileScale
                scaleY = tileScale
            }
            .shadow(
                elevation = if (isLarge && !isPressed) 6.dp else cardElevation,
                shape = shape,
                ambientColor = if (isLarge) deepGlow.copy(alpha = if (isDark) 0.28f else 0.14f) else Color.Black,
                spotColor = if (isLarge) accent.copy(alpha = if (isDark) 0.40f else 0.20f) else Color(0x180F172A)
            )
            .clip(shape)
            .background(brush = cardBrush, shape = shape)
            .border(
                width = when {
                    isSelected -> 1.5.dp
                    isLarge -> 1.15.dp
                    else -> 1.dp
                },
                brush = borderBrush,
                shape = shape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                role = Role.Button,
                onClick = onClick
            )
            .padding(
                horizontal = if (isLarge) 12.dp else 6.dp,
                vertical = if (isLarge) 14.dp else 10.dp
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            val isAppleBitmap = drawableRes == R.drawable.ic_3d_jcb_service ||
                drawableRes == R.drawable.ic_3d_car_service ||
                drawableRes == R.drawable.ic_3d_bike_service ||
                drawableRes == R.drawable.ic_3d_engine_scan ||
                drawableRes == R.drawable.ic_3d_spare_parts
            val squircleShape = RoundedCornerShape(percent = 24)
            Box(
                modifier = Modifier.size(haloSize),
                contentAlignment = Alignment.Center
            ) {
                if (isAppleBitmap) {
                    Box(
                        modifier = Modifier
                            .size(haloSize)
                            .background(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        accent.copy(alpha = if (isDark) 0.24f else 0.14f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                    Tva3dAssetImage(
                        drawableRes = drawableRes,
                        contentDescription = label,
                        size = iconSize
                    )
                } else {
                    // Apple iOS frosted tinted squircle pod for crisp 3D vector icons
                    val podTop = if (isDark) {
                        deepGlow.copy(alpha = 0.22f).compositeOverFallback(Color(0xFF283548))
                    } else {
                        accent.copy(alpha = 0.14f).compositeOverFallback(Color(0xFFFCFDFF))
                    }
                    val podBottom = if (isDark) {
                        Color(0xFF151E2E)
                    } else {
                        accent.copy(alpha = 0.22f).compositeOverFallback(Color(0xFFF1F5F9))
                    }
                    Box(
                        modifier = Modifier
                            .size(iconSize)
                            .shadow(
                                elevation = if (isDark) 4.dp else 5.dp,
                                shape = squircleShape,
                                ambientColor = accent.copy(alpha = 0.18f),
                                spotColor = deepGlow.copy(alpha = 0.28f)
                            )
                            .clip(squircleShape)
                            .background(
                                brush = Brush.verticalGradient(colors = listOf(podTop, podBottom)),
                                shape = squircleShape
                            )
                            .border(
                                width = 0.9.dp,
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = if (isDark) 0.28f else 0.85f),
                                        accent.copy(alpha = if (isDark) 0.30f else 0.28f)
                                    )
                                ),
                                shape = squircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        // Subtle Apple top glass gloss highlight
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    brush = Brush.verticalGradient(
                                        0.0f to Color.White.copy(alpha = if (isDark) 0.12f else 0.35f),
                                        0.42f to Color.Transparent,
                                        1.0f to Color.Transparent
                                    )
                                )
                        )
                        Tva3dAssetImage(
                            drawableRes = drawableRes,
                            contentDescription = label,
                            size = iconSize * 0.78f
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(if (isLarge) 10.dp else 7.dp))
            AutoFitCardTitle(
                text = label,
                style = titleBaseStyle,
                minFontSize = if (isLarge) 12.sp else 9.5.sp,
                maxLines = 2,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(3.dp))
                AutoFitCardTitle(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 11.5.sp,
                        lineHeight = 14.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    minFontSize = 9.5.sp,
                    maxLines = 1,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Renders crisp card titles at the exact target font size and steps down smoothly ONLY if
 * a long word or narrow viewport would otherwise cause clipping or ellipsis.
 */
@Composable
private fun AutoFitCardTitle(
    text: String,
    style: TextStyle,
    minFontSize: TextUnit,
    maxLines: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    var currentSize by remember(text, style.fontSize) { mutableStateOf(style.fontSize) }
    val scaleRatio = if (style.fontSize.value > 0f) currentSize.value / style.fontSize.value else 1f
    val computedLineHeight = if (style.lineHeight != TextUnit.Unspecified) {
        (style.lineHeight.value * scaleRatio).sp
    } else {
        TextUnit.Unspecified
    }

    Text(
        text = text,
        style = style.copy(
            fontSize = currentSize,
            lineHeight = computedLineHeight
        ),
        color = color,
        textAlign = TextAlign.Center,
        softWrap = maxLines > 1,
        maxLines = maxLines,
        overflow = TextOverflow.Clip,
        onTextLayout = { result ->
            if ((result.hasVisualOverflow || result.didOverflowHeight || result.didOverflowWidth) &&
                currentSize.value > minFontSize.value
            ) {
                val nextSize = (currentSize.value - 0.5f).coerceAtLeast(minFontSize.value)
                if (nextSize < currentSize.value) {
                    currentSize = nextSize.sp
                }
            }
        },
        modifier = modifier.fillMaxWidth()
    )
}

/**
 * Data descriptor for [TvaServiceCategoryGrid].
 */
data class TvaServiceGridItem(
    val id: String,
    val label: String,
    @DrawableRes val iconRes: Int,
    val accentTone: Tva3dAccentTone = Tva3dAccentTone.STEEL,
    val subtitle: String? = null,
    val testTag: String,
    val isSelected: Boolean = false,
    val onClick: () -> Unit
)

/**
 * Responsive native Android service category grid matching the reference layout:
 * - First [largeRows] rows: 2 large elevated white cards per row (64-80dp icons, 18sp SemiBold titles)
 * - Remaining rows: 4 compact elevated white cards per row (48-60dp icons, 15sp Medium/SemiBold titles)
 * - Equal card heights per row via IntrinsicSize.Max + fillMaxHeight()
 */
@Composable
fun TvaServiceCategoryGrid(
    items: List<TvaServiceGridItem>,
    modifier: Modifier = Modifier,
    largeRows: Int = 2,
    compactColumns: Int = 4
) {
    val largeCount = (largeRows * 2).coerceAtMost(items.size)
    val largeItems = items.take(largeCount)
    val compactItems = items.drop(largeCount)

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val largeIconSize = when {
            maxWidth >= 400.dp -> 74.dp
            maxWidth >= 350.dp -> 70.dp
            else -> 64.dp
        }
        val compactIconSize = when {
            maxWidth >= 420.dp -> 56.dp
            maxWidth >= 370.dp -> 52.dp
            else -> 48.dp
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // First 1-2 rows: 2 large cards per row
            largeItems.chunked(2).forEach { rowItems ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEach { item ->
                        TvaServiceCategoryCard(
                            label = item.label,
                            subtitle = item.subtitle,
                            drawableRes = item.iconRes,
                            accentTone = item.accentTone,
                            isLarge = true,
                            isSelected = item.isSelected,
                            iconSizeOverride = largeIconSize,
                            onClick = item.onClick,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag(item.testTag)
                        )
                    }
                    if (rowItems.size < 2) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            // Remaining rows: 4 compact cards per row
            if (compactItems.isNotEmpty()) {
                compactItems.chunked(compactColumns).forEach { rowItems ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { item ->
                            TvaServiceCategoryCard(
                                label = item.label,
                                subtitle = item.subtitle,
                                drawableRes = item.iconRes,
                                accentTone = item.accentTone,
                                isLarge = false,
                                isSelected = item.isSelected,
                                iconSizeOverride = compactIconSize,
                                onClick = item.onClick,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .testTag(item.testTag)
                            )
                        }
                        val remainder = compactColumns - rowItems.size
                        if (remainder > 0) {
                            repeat(remainder) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Interactive 3D dashboard tile preserved for backwards compatibility across existing screens,
 * upgraded with clean card elevation, larger crisp icons, and legible typography.
 */
@Composable
fun Tva3dInteractiveTile(
    label: String,
    @DrawableRes drawableRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentTone: Tva3dAccentTone = Tva3dAccentTone.STEEL,
    isSelected: Boolean = false,
    containerSize: Dp = 64.dp,
    iconSize: Dp = 52.dp
) {
    val effectiveIconSize = iconSize.coerceAtLeast(48.dp)
    TvaServiceCategoryCard(
        label = label,
        drawableRes = drawableRes,
        onClick = onClick,
        modifier = modifier,
        accentTone = accentTone,
        isLarge = containerSize >= 72.dp,
        isSelected = isSelected,
        iconSizeOverride = effectiveIconSize
    )
}

private fun Color.compositeOverFallback(background: Color): Color {
    val a = this.alpha
    val invA = 1f - a
    return Color(
        red = this.red * a + background.red * invA,
        green = this.green * a + background.green * invA,
        blue = this.blue * a + background.blue * invA,
        alpha = 1f
    )
}
