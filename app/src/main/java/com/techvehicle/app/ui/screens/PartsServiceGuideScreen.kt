package com.techvehicle.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.techvehicle.app.data.catalog.GuideVehicleType
import com.techvehicle.app.data.catalog.PartsServiceGuideCatalog
import com.techvehicle.app.data.catalog.ServiceGuidePartItem
import com.techvehicle.app.ui.theme.DevanagariFamily
import com.techvehicle.app.ui.theme.InterFamily
import kotlinx.coroutines.launch

private val GuidePureWhite = Color(0xFFFFFFFF)
private val GuideSoftCardGrey = Color(0xFFF5F7FA)
private val GuideBorderSubtle = Color(0xFFE2E8F2)
private val GuidePrimaryBlue = Color(0xFF1A73E8)
private val GuideElectricCyan = Color(0xFF00B4D8)
private val GuideHudNavy = Color(0xFF0F172A)
private val GuideBlueSoft = Color(0xFFEFF6FF)
private val GuideBlueBorder = Color(0xFF93C5FD)
private val GuideTextPrimary = Color(0xFF0F172A)
private val GuideTextSecondary = Color(0xFF5F6368)

private val FuturisticAccentGradient = Brush.linearGradient(
    colors = listOf(GuidePrimaryBlue, GuideElectricCyan)
)

private val IosToggleSpring = spring<androidx.compose.ui.unit.Dp>(
    dampingRatio = 0.78f,
    stiffness = 430f
)

private val IosPressSpring = spring<Float>(
    dampingRatio = 0.65f,
    stiffness = 500f
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PartsServiceGuideScreen(
    initialVehicleType: String = "CAR",
    onBack: () -> Unit,
    onOpenDtcCodes: (GuideVehicleType, ServiceGuidePartItem) -> Unit,
    onOpenSpareParts: (GuideVehicleType, ServiceGuidePartItem) -> Unit
) {
    BackHandler { onBack() }

    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var selectedVehicleName by rememberSaveable(initialVehicleType) {
        mutableStateOf(GuideVehicleType.fromId(initialVehicleType).name)
    }
    var isHindi by rememberSaveable { mutableStateOf(true) }

    val selectedVehicle = remember(selectedVehicleName) {
        GuideVehicleType.fromId(selectedVehicleName)
    }
    var activePart by remember { mutableStateOf<ServiceGuidePartItem?>(null) }

    // iOS-style background sheet depth recession (scale + rounded corner + subtle dim)
    val isSheetOpen = activePart != null
    val backdropScale by animateFloatAsState(
        targetValue = if (isSheetOpen) 0.95f else 1f,
        animationSpec = spring(dampingRatio = 0.84f, stiffness = 360f),
        label = "ios_sheet_backdrop_scale"
    )
    val backdropCorner by animateDpAsState(
        targetValue = if (isSheetOpen) 24.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.84f, stiffness = 360f),
        label = "ios_sheet_backdrop_corner"
    )
    val backdropAlpha by animateFloatAsState(
        targetValue = if (isSheetOpen) 0.90f else 1f,
        animationSpec = spring(dampingRatio = 0.88f, stiffness = 380f),
        label = "ios_sheet_backdrop_alpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A101F))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = backdropScale
                    scaleY = backdropScale
                    alpha = backdropAlpha
                    shape = RoundedCornerShape(backdropCorner)
                    clip = backdropCorner > 0.dp
                }
                .background(GuidePureWhite)
                .drawBehind {
                    // Subtle futuristic HUD telemetry aura & precision blueprint arcs
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x161A73E8), Color.Transparent),
                            center = Offset(size.width * 0.88f, size.height * 0.14f),
                            radius = size.width * 0.65f
                        ),
                        radius = size.width * 0.65f,
                        center = Offset(size.width * 0.88f, size.height * 0.14f)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x1200B4D8), Color.Transparent),
                            center = Offset(size.width * 0.12f, size.height * 0.85f),
                            radius = size.width * 0.55f
                        ),
                        radius = size.width * 0.55f,
                        center = Offset(size.width * 0.12f, size.height * 0.85f)
                    )
                    drawCircle(
                        color = Color(0x0D1A73E8),
                        radius = size.width * 0.44f,
                        center = Offset(size.width * 0.92f, size.height * 0.12f),
                        style = Stroke(width = 1.dp.toPx())
                    )
                }
                .navigationBarsPadding()
                .testTag("parts_service_guide_screen")
        ) {
            // Futuristic Frosted HUD Top Header
            Surface(
                color = GuidePureWhite.copy(alpha = 0.96f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("guide_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = GuideTextPrimary
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(FuturisticAccentGradient)
                                )
                                AnimatedContent(
                                    targetState = isHindi,
                                    transitionSpec = {
                                        (fadeIn(spring(stiffness = 450f)) + slideInVertically(
                                            animationSpec = spring(dampingRatio = 0.82f, stiffness = 450f)
                                        ) { it / 3 }) togetherWith
                                            (fadeOut(spring(stiffness = 500f)) + slideOutVertically { -it / 3 })
                                    },
                                    label = "header_title_lang"
                                ) { hindi ->
                                    Text(
                                        text = if (hindi) "पार्ट्स व सर्विस गाइड" else "Vehicle Parts & Service Guide",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = if (hindi) DevanagariFamily else InterFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp
                                        ),
                                        color = GuideTextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Text(
                                text = if (isHindi) "TVA स्मार्ट HUD • Car • Bike • JCB" else "TVA Assist • Car • Bike • JCB Intervals",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = if (isHindi) DevanagariFamily else InterFamily,
                                    fontSize = 11.5.sp
                                ),
                                color = GuideTextSecondary
                            )
                        }

                        GuideLanguagePill(
                            isHindi = isHindi,
                            compact = false,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                isHindi = !isHindi
                            },
                            modifier = Modifier.testTag("guide_language_toggle")
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.5.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color.Transparent,
                                        GuidePrimaryBlue.copy(alpha = 0.35f),
                                        GuideElectricCyan.copy(alpha = 0.35f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                }
            }

            // Responsive Centered 3-Column Grid
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 720.dp)
                        .testTag("guide_parts_grid")
                ) {
                    // Spring-Animated iOS Segmented Vehicle Pill Toggle
                    item(span = { GridItemSpan(3) }, key = "vehicle_segmented_toggle") {
                        VehicleSegmentedPillToggle(
                            selectedVehicle = selectedVehicle,
                            isHindi = isHindi,
                            onSelect = { vehicle ->
                                if (vehicle != selectedVehicle) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selectedVehicleName = vehicle.name
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // 3-Column Part Tiles
                    items(
                        items = PartsServiceGuideCatalog.allParts,
                        key = { it.id }
                    ) { part ->
                        val isJcbHighlighted = selectedVehicle == GuideVehicleType.JCB && part.isJcbHighlighted
                        ServicePartGridTile(
                            part = part,
                            selectedVehicle = selectedVehicle,
                            isHindi = isHindi,
                            isHighlighted = isJcbHighlighted,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                activePart = part
                            }
                        )
                    }
                }
            }
        }
    }

    // Futuristic Bottom Sheet Modal with fluid iOS-like transitions
    activePart?.let { part ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var sheetVehicleName by remember(part.id, selectedVehicle.name) {
            mutableStateOf(selectedVehicle.name)
        }
        val sheetVehicle = remember(sheetVehicleName) {
            GuideVehicleType.fromId(sheetVehicleName)
        }

        fun dismissSheetWithAnimation(afterHide: () -> Unit = {}) {
            scope.launch {
                sheetState.hide()
            }.invokeOnCompletion {
                activePart = null
                afterHide()
            }
        }

        ModalBottomSheet(
            onDismissRequest = { activePart = null },
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
            containerColor = GuidePureWhite,
            contentColor = GuideTextPrimary,
            scrimColor = Color(0x7A090F1E),
            dragHandle = {
                Box(
                    modifier = Modifier
                        .padding(top = 10.dp, bottom = 6.dp)
                        .width(42.dp)
                        .height(4.5.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(FuturisticAccentGradient)
                )
            },
            contentWindowInsets = { WindowInsets.navigationBars }
        ) {
            ServicePartDetailSheetContent(
                part = part,
                selectedVehicle = sheetVehicle,
                isHindi = isHindi,
                onToggleLanguage = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    isHindi = !isHindi
                },
                onSelectVehicle = { vehicle ->
                    if (vehicle != sheetVehicle) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        sheetVehicleName = vehicle.name
                    }
                },
                onDtcClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    dismissSheetWithAnimation {
                        onOpenDtcCodes(sheetVehicle, part)
                    }
                },
                onSparePartsClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    dismissSheetWithAnimation {
                        onOpenSpareParts(sheetVehicle, part)
                    }
                }
            )
        }
    }
}

@Composable
private fun GuideLanguagePill(
    isHindi: Boolean,
    compact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = IosPressSpring,
        label = "lang_pill_scale"
    )
    val bgColor by animateColorAsState(
        targetValue = if (isHindi) GuideBlueSoft else GuideSoftCardGrey,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "lang_pill_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isHindi) GuidePrimaryBlue else GuideBorderSubtle,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "lang_pill_border"
    )

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(999.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        if (compact) {
            AnimatedContent(
                targetState = isHindi,
                transitionSpec = {
                    (fadeIn(spring(stiffness = 460f)) + scaleIn(
                        initialScale = 0.88f,
                        animationSpec = spring(dampingRatio = 0.72f, stiffness = 460f)
                    )) togetherWith (fadeOut(spring(stiffness = 460f)) + scaleOut(targetScale = 0.88f))
                },
                label = "sheet_lang_label"
            ) { hindi ->
                Text(
                    text = if (hindi) "हिं / EN" else "EN / हिं",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = DevanagariFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp
                    ),
                    color = GuidePrimaryBlue,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        } else {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Translate,
                    contentDescription = "Switch Hindi or English",
                    tint = GuidePrimaryBlue,
                    modifier = Modifier.size(15.dp)
                )
                AnimatedContent(
                    targetState = isHindi,
                    transitionSpec = {
                        (fadeIn(spring(stiffness = 460f)) + slideInVertically(
                            animationSpec = spring(dampingRatio = 0.78f, stiffness = 460f)
                        ) { it / 2 }) togetherWith
                            (fadeOut(spring(stiffness = 460f)) + slideOutVertically { -it / 2 })
                    },
                    label = "top_lang_label"
                ) { hindi ->
                    Text(
                        text = if (hindi) "हिन्दी" else "EN",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = if (hindi) DevanagariFamily else InterFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        ),
                        color = GuidePrimaryBlue
                    )
                }
            }
        }
    }
}

@Composable
private fun VehicleSegmentedPillToggle(
    selectedVehicle: GuideVehicleType,
    isHindi: Boolean,
    onSelect: (GuideVehicleType) -> Unit,
    modifier: Modifier = Modifier
) {
    val entries = GuideVehicleType.entries
    val selectedIndex = entries.indexOf(selectedVehicle).coerceAtLeast(0)
    val segmentSpacing = 4.dp

    Surface(
        color = GuideSoftCardGrey,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, GuideBorderSubtle),
        modifier = modifier.height(50.dp)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp)
        ) {
            val totalSpacing = segmentSpacing * (entries.size - 1)
            val segmentWidth = (maxWidth - totalSpacing) / entries.size
            val targetOffset = (segmentWidth + segmentSpacing) * selectedIndex

            val indicatorOffset by animateDpAsState(
                targetValue = targetOffset,
                animationSpec = IosToggleSpring,
                label = "ios_segmented_indicator_offset"
            )

            // Sliding iOS-style gradient glass pill indicator
            Surface(
                color = Color.Transparent,
                shape = RoundedCornerShape(14.dp),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(segmentWidth)
                    .fillMaxHeight()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(FuturisticAccentGradient)
                        .drawBehind {
                            drawLine(
                                color = Color(0x4DFFFFFF),
                                start = Offset(12f, 1.5f),
                                end = Offset(size.width - 12f, 1.5f),
                                strokeWidth = 1.5f
                            )
                        }
                )
            }

            // Interactive segment labels layered above the sliding pill
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(segmentSpacing),
                verticalAlignment = Alignment.CenterVertically
            ) {
                entries.forEach { vehicle ->
                    val isSelected = vehicle == selectedVehicle
                    val interactionSource = remember { MutableInteractionSource() }
                    val isPressed by interactionSource.collectIsPressedAsState()

                    val pressScale by animateFloatAsState(
                        targetValue = if (isPressed) 0.94f else 1f,
                        animationSpec = IosPressSpring,
                        label = "segment_press_scale"
                    )
                    val fgColor by animateColorAsState(
                        targetValue = if (isSelected) GuidePureWhite else GuideTextSecondary,
                        animationSpec = spring(stiffness = 420f),
                        label = "toggle_fg"
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .graphicsLayer {
                                scaleX = pressScale
                                scaleY = pressScale
                            }
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null,
                                onClick = { onSelect(vehicle) }
                            )
                            .testTag("guide_vehicle_tab_${vehicle.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isHindi && vehicle != GuideVehicleType.JCB) {
                                "${vehicle.labelHi} • ${vehicle.label}"
                            } else {
                                vehicle.label
                            },
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = if (isHindi) DevanagariFamily else InterFamily,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                fontSize = 13.5.sp
                            ),
                            color = fgColor,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ServicePartGridTile(
    part: ServiceGuidePartItem,
    selectedVehicle: GuideVehicleType,
    isHindi: Boolean,
    isHighlighted: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = IosPressSpring,
        label = "tile_press_scale"
    )
    val cardBg by animateColorAsState(
        targetValue = if (isHighlighted) GuideBlueSoft else GuideSoftCardGrey,
        animationSpec = spring(stiffness = 380f),
        label = "tile_bg"
    )
    val tileElevation by animateDpAsState(
        targetValue = if (isHighlighted) 4.dp else 1.dp,
        animationSpec = spring(stiffness = 380f),
        label = "tile_elevation"
    )
    val pillBg by animateColorAsState(
        targetValue = if (isHighlighted) GuidePrimaryBlue else Color(0xFFEAF2FE),
        animationSpec = spring(stiffness = 380f),
        label = "tile_pill_bg"
    )
    val pillTextColor by animateColorAsState(
        targetValue = if (isHighlighted) GuidePureWhite else GuidePrimaryBlue,
        animationSpec = spring(stiffness = 380f),
        label = "tile_pill_fg"
    )

    val borderBrush = if (isHighlighted) {
        FuturisticAccentGradient
    } else {
        Brush.linearGradient(listOf(GuideBorderSubtle, Color(0xFFD9E3F0)))
    }
    val borderWidth = if (isHighlighted) 1.6.dp else 1.dp

    Surface(
        color = cardBg,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(borderWidth, borderBrush),
        shadowElevation = tileElevation,
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(20.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = GuidePrimaryBlue),
                onClick = onClick
            )
            .testTag("guide_part_tile_${part.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 7.dp, vertical = 9.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            // Futuristic Studio 3D Icon Stage with Precision HUD Halo
            Surface(
                color = GuidePureWhite,
                shape = RoundedCornerShape(15.dp),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isHighlighted) GuideBlueBorder else Color(0xFFEAEFF6)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.1f)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawBehind {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        if (isHighlighted) Color(0x221A73E8) else Color(0x1000B4D8),
                                        Color.Transparent
                                    ),
                                    center = center,
                                    radius = size.minDimension * 0.48f
                                ),
                                radius = size.minDimension * 0.48f,
                                center = center
                            )
                        }
                        .padding(6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = part.iconRes),
                        contentDescription = part.titleFor(isHindi),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                    androidx.compose.animation.AnimatedVisibility(
                        visible = isHighlighted,
                        enter = scaleIn(
                            initialScale = 0.6f,
                            animationSpec = spring(dampingRatio = 0.66f, stiffness = 460f)
                        ) + fadeIn(spring(stiffness = 460f)),
                        exit = scaleOut(targetScale = 0.7f) + fadeOut(),
                        modifier = Modifier.align(Alignment.TopEnd)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(FuturisticAccentGradient)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "JCB",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = InterFamily,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = GuidePureWhite
                            )
                        }
                    }
                }
            }

            // Crisp Bilingual Title
            Text(
                text = part.titleFor(isHindi),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = if (isHindi) DevanagariFamily else InterFamily,
                    fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.SemiBold,
                    fontSize = 11.8.sp,
                    lineHeight = 14.5.sp
                ),
                color = if (isHighlighted) GuidePrimaryBlue else GuideTextPrimary,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.height(30.dp)
            )

            // Spring-Animated Micro Service-Interval Pill
            Surface(
                color = pillBg,
                shape = RoundedCornerShape(999.dp)
            ) {
                AnimatedContent(
                    targetState = part.shortIntervalFor(selectedVehicle, isHindi),
                    transitionSpec = {
                        (fadeIn(spring(stiffness = 440f)) + slideInVertically(
                            animationSpec = spring(dampingRatio = 0.8f, stiffness = 440f)
                        ) { it / 2 }) togetherWith
                            (fadeOut(spring(stiffness = 440f)) + slideOutVertically { -it / 2 })
                    },
                    label = "tile_interval_swap"
                ) { intervalText ->
                    Text(
                        text = intervalText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = if (isHindi) DevanagariFamily else InterFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 9.5.sp
                        ),
                        color = pillTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ServicePartDetailSheetContent(
    part: ServiceGuidePartItem,
    selectedVehicle: GuideVehicleType,
    isHindi: Boolean,
    onToggleLanguage: () -> Unit,
    onSelectVehicle: (GuideVehicleType) -> Unit,
    onDtcClick: () -> Unit,
    onSparePartsClick: () -> Unit
) {
    val activeFont = if (isHindi) DevanagariFamily else InterFamily

    // Staggered spring entrance inside the sheet for fluid iOS feel
    val revealHeader = remember(part.id) { Animatable(0f) }
    val revealHero = remember(part.id) { Animatable(0f) }
    val revealDetails = remember(part.id) { Animatable(0f) }
    val revealActions = remember(part.id) { Animatable(0f) }

    LaunchedEffect(part.id) {
        launch {
            revealHeader.animateTo(1f, spring(dampingRatio = 0.80f, stiffness = 410f))
        }
        launch {
            kotlinx.coroutines.delay(35)
            revealHero.animateTo(1f, spring(dampingRatio = 0.78f, stiffness = 380f))
        }
        launch {
            kotlinx.coroutines.delay(70)
            revealDetails.animateTo(1f, spring(dampingRatio = 0.80f, stiffness = 360f))
        }
        launch {
            kotlinx.coroutines.delay(100)
            revealActions.animateTo(1f, spring(dampingRatio = 0.78f, stiffness = 350f))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp)
            .testTag("guide_part_bottom_sheet"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Sheet Header: 3D Icon in HUD Ring + Bilingual Name + Language Switch
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    val p = revealHeader.value
                    alpha = p.coerceIn(0f, 1f)
                    translationY = (1f - p) * 28f
                },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                color = GuidePureWhite,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.5.dp, FuturisticAccentGradient),
                modifier = Modifier.size(66.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = part.iconRes),
                        contentDescription = part.titleFor(isHindi),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = part.titleFor(isHindi),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = activeFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp
                    ),
                    color = GuideTextPrimary
                )
                Text(
                    text = if (isHindi) part.title else part.titleHi,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = if (isHindi) InterFamily else DevanagariFamily,
                        fontSize = 12.5.sp
                    ),
                    color = GuideTextSecondary
                )
            }

            GuideLanguagePill(
                isHindi = isHindi,
                compact = true,
                onClick = onToggleLanguage,
                modifier = Modifier.testTag("guide_sheet_lang_toggle")
            )
        }

        // 2. Quick Vehicle Tabs Inside Bottom Sheet
        VehicleSegmentedPillToggle(
            selectedVehicle = selectedVehicle,
            isHindi = isHindi,
            onSelect = onSelectVehicle,
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    val p = revealHeader.value
                    alpha = p.coerceIn(0f, 1f)
                    translationY = (1f - p) * 32f
                }
        )

        // 3. Futuristic Highlighted Service Period Telemetry Box
        Surface(
            color = GuideHudNavy,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.2.dp, FuturisticAccentGradient),
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    val p = revealHero.value
                    alpha = p.coerceIn(0f, 1f)
                    translationY = (1f - p) * 36f
                    val s = 0.96f + (p * 0.04f)
                    scaleX = s
                    scaleY = s
                }
                .testTag("guide_sheet_service_period")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .drawBehind {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0x3300B4D8), Color.Transparent),
                                center = Offset(size.width * 0.9f, size.height * 0.25f),
                                radius = size.width * 0.45f
                            ),
                            radius = size.width * 0.45f,
                            center = Offset(size.width * 0.9f, size.height * 0.25f)
                        )
                    }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(FuturisticAccentGradient),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = "Service Period",
                            tint = GuidePureWhite,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    AnimatedContent(
                        targetState = Pair(selectedVehicle, isHindi),
                        transitionSpec = {
                            (fadeIn(spring(stiffness = 420f)) + slideInVertically(
                                animationSpec = spring(dampingRatio = 0.8f, stiffness = 420f)
                            ) { it / 3 }) togetherWith
                                (fadeOut(spring(stiffness = 440f)) + slideOutVertically { -it / 3 })
                        },
                        label = "sheet_interval_transition"
                    ) { (vehicleState, hindiState) ->
                        val font = if (hindiState) DevanagariFamily else InterFamily
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = if (hindiState) {
                                    "सर्विस अंतराल (${vehicleState.labelHi} • ${vehicleState.label})"
                                } else {
                                    "SERVICE PERIOD • ${vehicleState.label.uppercase()}"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = font,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp
                                ),
                                color = Color(0xFF38BDF8)
                            )
                            Text(
                                text = part.intervalFor(vehicleState, hindiState),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = font,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp
                                ),
                                color = GuidePureWhite
                            )
                        }
                    }
                }

                // Quick Comparison Strip Across All 3 Vehicles with Spring Chip Focus
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    GuideVehicleType.entries.forEach { v ->
                        val active = v == selectedVehicle
                        val chipScale by animateFloatAsState(
                            targetValue = if (active) 1.03f else 1f,
                            animationSpec = spring(dampingRatio = 0.70f, stiffness = 460f),
                            label = "chip_scale_${v.name}"
                        )
                        val chipBg by animateColorAsState(
                            targetValue = if (active) Color(0x2E38BDF8) else Color(0x14FFFFFF),
                            animationSpec = spring(stiffness = 400f),
                            label = "chip_bg_${v.name}"
                        )
                        val chipBorder by animateColorAsState(
                            targetValue = if (active) Color(0xFF38BDF8) else Color(0x22FFFFFF),
                            animationSpec = spring(stiffness = 400f),
                            label = "chip_border_${v.name}"
                        )

                        Surface(
                            color = chipBg,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, chipBorder),
                            modifier = Modifier
                                .weight(1f)
                                .graphicsLayer {
                                    scaleX = chipScale
                                    scaleY = chipScale
                                }
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelectVehicle(v) }
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = if (isHindi && v != GuideVehicleType.JCB) v.labelHi else v.label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = activeFont,
                                        fontSize = 10.sp
                                    ),
                                    color = if (active) Color(0xFF7DD3FC) else Color(0xFF94A3B8)
                                )
                                Text(
                                    text = part.shortIntervalFor(v, isHindi),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = activeFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.5.sp
                                    ),
                                    color = GuidePureWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Basic Details Card (Hindi + English support with spring language crossfade)
        Surface(
            color = GuideSoftCardGrey,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, GuideBorderSubtle),
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    val p = revealDetails.value
                    alpha = p.coerceIn(0f, 1f)
                    translationY = (1f - p) * 36f
                }
        ) {
            AnimatedContent(
                targetState = isHindi,
                transitionSpec = {
                    fadeIn(spring(stiffness = 380f)) togetherWith fadeOut(spring(stiffness = 420f))
                },
                label = "sheet_details_lang"
            ) { hindiState ->
                val detailFont = if (hindiState) DevanagariFamily else InterFamily
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (hindiState) "मुख्य जानकारी (Basic Details)" else "Basic Details",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = detailFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp
                        ),
                        color = GuidePrimaryBlue
                    )
                    Text(
                        text = part.functionFor(hindiState),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = detailFont,
                            fontSize = 14.sp,
                            lineHeight = if (hindiState) 21.sp else 20.sp
                        ),
                        color = GuideTextPrimary
                    )

                    HorizontalDivider(color = GuideBorderSubtle)

                    Text(
                        text = if (hindiState) "खराबी के लक्षण (Warning Signs)" else "Wear & Warning Signs",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = detailFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp
                        ),
                        color = GuideTextPrimary
                    )

                    part.warningSignsFor(hindiState).take(2).forEach { sign ->
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 6.dp)
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(FuturisticAccentGradient)
                            )
                            Text(
                                text = sign,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = detailFont,
                                    fontSize = 13.5.sp,
                                    lineHeight = if (hindiState) 20.sp else 19.sp
                                ),
                                color = GuideTextPrimary
                            )
                        }
                    }

                    // Futuristic TVA Smart Pro-Tip Strip
                    Surface(
                        color = GuideBlueSoft,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, GuideBlueBorder.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = GuidePrimaryBlue,
                                modifier = Modifier
                                    .padding(top = 1.dp)
                                    .size(16.dp)
                            )
                            Text(
                                text = part.tipFor(hindiState),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = detailFont,
                                    fontSize = 12.5.sp,
                                    lineHeight = 18.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = GuideTextPrimary
                            )
                        }
                    }
                }
            }
        }

        // 5. Bottom Action Buttons with Spring Tactile Feedback
        val dtcInteraction = remember { MutableInteractionSource() }
        val dtcPressed by dtcInteraction.collectIsPressedAsState()
        val dtcScale by animateFloatAsState(
            targetValue = if (dtcPressed) 0.96f else 1f,
            animationSpec = IosPressSpring,
            label = "dtc_btn_scale"
        )

        val partsInteraction = remember { MutableInteractionSource() }
        val partsPressed by partsInteraction.collectIsPressedAsState()
        val partsScale by animateFloatAsState(
            targetValue = if (partsPressed) 0.96f else 1f,
            animationSpec = IosPressSpring,
            label = "parts_btn_scale"
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    val p = revealActions.value
                    alpha = p.coerceIn(0f, 1f)
                    translationY = (1f - p) * 28f
                },
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onDtcClick,
                interactionSource = dtcInteraction,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = GuidePureWhite
                ),
                contentPadding = PaddingValues(0.dp),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .graphicsLayer {
                        scaleX = dtcScale
                        scaleY = dtcScale
                    }
                    .clip(RoundedCornerShape(14.dp))
                    .background(FuturisticAccentGradient)
                    .testTag("guide_sheet_dtc_btn")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Code,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isHindi) "DTC कोड देखें" else "DTC Codes",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = activeFont,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            OutlinedButton(
                onClick = onSparePartsClick,
                interactionSource = partsInteraction,
                border = BorderStroke(1.2.dp, GuidePrimaryBlue),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = GuidePrimaryBlue
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .graphicsLayer {
                        scaleX = partsScale
                        scaleY = partsScale
                    }
                    .testTag("guide_sheet_parts_btn")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Build,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isHindi) "स्पेयर पार्ट्स" else "Spare Parts",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = activeFont,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}

