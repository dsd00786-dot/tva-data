package com.techvehicle.app.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.techvehicle.app.R
import com.techvehicle.app.data.catalog.DtcCatalogData
import com.techvehicle.app.data.catalog.DtcHindiExplainer
import com.techvehicle.app.data.local.DocumentEntity
import com.techvehicle.app.data.local.ExpenseEntity
import com.techvehicle.app.data.local.MaintenanceEntity
import com.techvehicle.app.data.local.RepairOrderEntity
import com.techvehicle.app.data.local.ServiceBookingEntity
import com.techvehicle.app.ui.theme.DevanagariFamily
import com.techvehicle.app.ui.theme.LocalLanguageController
import com.techvehicle.app.ui.theme.LocalTvaColors
import com.techvehicle.app.ui.theme.SupportedLanguage
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.min

@Composable
fun FleetReadinessHeroCard(
    readinessScore: Int,
    trackedFleetCount: Int,
    openOrdersCount: Int,
    pendingMaintenanceCount: Int,
    onQuickScanClick: () -> Unit,
    onWizardClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tvaColors = LocalTvaColors.current
    val animatedProgress by animateFloatAsState(
        targetValue = (readinessScore.coerceIn(0, 100) / 100f),
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "readiness_gauge_progress"
    )
    val gaugeColor = when {
        readinessScore >= 80 -> tvaColors.success
        readinessScore >= 55 -> tvaColors.accentAmber
        else -> tvaColors.danger
    }

    Card(
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("fleet_readiness_hero_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            tvaColors.headerBg,
                            tvaColors.headerBg.copy(alpha = 0.90f)
                        )
                    )
                )
                .padding(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = tvaColors.accentAmber,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.dashboard_readiness_badge),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = tvaColors.onAccentAmber,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = stringResource(R.string.dashboard_readiness_title),
                            style = MaterialTheme.typography.headlineMedium,
                            color = tvaColors.headerContent
                        )
                        Text(
                            text = "$trackedFleetCount tracked machines • $openOrdersCount open faults • $pendingMaintenanceCount due PMs",
                            style = MaterialTheme.typography.bodySmall,
                            color = tvaColors.headerSubtle
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Box(
                        modifier = Modifier.size(92.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val trackColor = tvaColors.headerSubtle.copy(alpha = 0.25f)
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokePx = 9.dp.toPx()
                            val diameter = min(size.width, size.height) - strokePx
                            val topLeft = Offset(
                                (size.width - diameter) / 2f,
                                (size.height - diameter) / 2f
                            )
                            drawArc(
                                color = trackColor,
                                startAngle = 135f,
                                sweepAngle = 270f,
                                useCenter = false,
                                topLeft = topLeft,
                                size = Size(diameter, diameter),
                                style = Stroke(width = strokePx, cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = gaugeColor,
                                startAngle = 135f,
                                sweepAngle = 270f * animatedProgress,
                                useCenter = false,
                                topLeft = topLeft,
                                size = Size(diameter, diameter),
                                style = Stroke(width = strokePx, cap = StrokeCap.Round)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$readinessScore%",
                                style = MaterialTheme.typography.titleLarge,
                                color = tvaColors.headerContent
                            )
                            Text(
                                text = "READY",
                                style = MaterialTheme.typography.labelSmall,
                                color = gaugeColor
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onQuickScanClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = tvaColors.accentAmber,
                            contentColor = tvaColors.onAccentAmber
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("dashboard_hero_scan_button")
                    ) {
                        Tva3dAssetImage(
                            drawableRes = R.drawable.ic_3d_engine_scan,
                            contentDescription = null,
                            size = 20.dp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("AI Engine Scan", style = MaterialTheme.typography.labelLarge)
                    }

                    Button(
                        onClick = onWizardClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = tvaColors.infoBlue,
                            contentColor = tvaColors.headerContent
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("dashboard_hero_wizard_button")
                    ) {
                        Tva3dAssetImage(
                            drawableRes = R.drawable.ic_3d_symptom_wizard,
                            contentDescription = null,
                            size = 20.dp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Symptom Wizard", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
fun FleetStatusSummaryCard(
    trackedFleetCount: Int,
    documents: List<DocumentEntity>,
    maintenanceLogs: List<MaintenanceEntity>,
    expenses: List<ExpenseEntity>,
    serviceBookings: List<ServiceBookingEntity>,
    onToggleMaintenance: (MaintenanceEntity) -> Unit,
    onOpenGarageSection: (String) -> Unit,
    onOpenServices: () -> Unit,
    onOpenExpenseManager: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val tvaColors = LocalTvaColors.current
    val currencyFormatter = NumberFormat.getNumberInstance(Locale("en", "IN"))
    val pendingLogs = maintenanceLogs.filter { !it.isCompleted }
    val totalSpendInr = expenses.filter { it.isExpenseTransaction }.sumOf { it.amountInr }
    val activeBookings = serviceBookings.count { it.status == "CONFIRMED" }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(20.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("fleet_status_summary_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Tva3dRoundedIconContainer(
                        drawableRes = R.drawable.ic_3d_shield_verified,
                        contentDescription = null,
                        accentTone = Tva3dAccentTone.GREEN,
                        containerSize = 44.dp,
                        iconSize = 30.dp,
                        cornerRadius = 13.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.dashboard_fleet_card_title),
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = stringResource(R.string.dashboard_fleet_card_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                TextButton(
                    onClick = { onOpenGarageSection("DOCUMENTS") },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("fleet_card_open_vault_button")
                ) {
                    Text("Vault")
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Open Garage Vault",
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FleetMetricTile(
                    label = "Active Units",
                    value = "$trackedFleetCount",
                    iconRes = R.drawable.ic_3d_car_obd,
                    accentTone = Tva3dAccentTone.BLUE,
                    onClick = { onOpenGarageSection("DOCUMENTS") },
                    testTag = "fleet_metric_units",
                    modifier = Modifier.weight(1f)
                )
                FleetMetricTile(
                    label = "Due PMs",
                    value = "${pendingLogs.size}",
                    iconRes = R.drawable.ic_3d_diagnostics,
                    accentTone = if (pendingLogs.isNotEmpty()) Tva3dAccentTone.YELLOW else Tva3dAccentTone.GREEN,
                    onClick = { onOpenGarageSection("MAINTENANCE") },
                    testTag = "fleet_metric_pm",
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FleetMetricTile(
                    label = "Vault Docs",
                    value = "${documents.size}",
                    iconRes = R.drawable.ic_3d_doc_locker,
                    accentTone = Tva3dAccentTone.BLUE,
                    onClick = { onOpenGarageSection("DOCUMENTS") },
                    testTag = "fleet_metric_docs",
                    modifier = Modifier.weight(1f)
                )
                FleetMetricTile(
                    label = "Fleet Spend",
                    value = "₹${currencyFormatter.format(totalSpendInr)}",
                    iconRes = R.drawable.ic_3d_fleet_spend,
                    accentTone = Tva3dAccentTone.YELLOW,
                    onClick = { onOpenExpenseManager?.invoke() ?: onOpenGarageSection("EXPENSES") },
                    testTag = "fleet_metric_spend",
                    modifier = Modifier.weight(1f)
                )
            }

            val nextMaintenance = pendingLogs.firstOrNull()
            if (nextMaintenance != null) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "NEXT DUE PM • ${nextMaintenance.dueSchedule.uppercase()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = tvaColors.warning
                            )
                            Text(
                                text = nextMaintenance.taskTitle,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${nextMaintenance.vehicleName} • ${nextMaintenance.intervalHoursOrKm}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = { onToggleMaintenance(nextMaintenance) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("dashboard_complete_pm_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CheckCircle,
                                contentDescription = "Mark maintenance task completed",
                                tint = tvaColors.success
                            )
                        }
                    }
                }
            } else {
                Surface(
                    color = tvaColors.successSoft,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = tvaColors.success,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "All scheduled preventive maintenance intervals are up to date.",
                            style = MaterialTheme.typography.bodySmall,
                            color = tvaColors.success
                        )
                    }
                }
            }

            if (activeBookings > 0) {
                Surface(
                    color = tvaColors.infoBlueSoft,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenServices)
                        .testTag("fleet_active_dispatch_banner")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Tva3dAssetImage(
                                drawableRes = R.drawable.ic_3d_field_techs,
                                contentDescription = null,
                                size = 20.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "$activeBookings active field technician dispatch(es)",
                                style = MaterialTheme.typography.labelLarge,
                                color = tvaColors.infoBlue
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "View field bookings",
                            tint = tvaColors.infoBlue,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FleetMetricTile(
    label: String,
    value: String,
    @DrawableRes iconRes: Int,
    accentTone: Tva3dAccentTone,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()
    val tileScale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "fleet_metric_scale"
    )

    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .graphicsLayer {
                scaleX = tileScale
                scaleY = tileScale
            }
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(bounded = true),
                onClick = onClick
            )
            .heightIn(min = 66.dp)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Tva3dRoundedIconContainer(
                drawableRes = iconRes,
                contentDescription = null,
                accentTone = accentTone,
                containerSize = 40.dp,
                iconSize = 28.dp,
                cornerRadius = 12.dp,
                isPressed = isPressed,
                isHovered = isHovered
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun ActiveDiagnosticsSummaryCard(
    repairOrders: List<RepairOrderEntity>,
    onResolveOrder: (String) -> Unit,
    onOpenDiagnosticsHub: (domain: String, mode: String, dtcCode: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val tvaColors = LocalTvaColors.current
    val openOrders = repairOrders.filter { it.status == "OPEN" }
    val resolvedOrdersCount = repairOrders.count { it.status == "RESOLVED" }
    val urgentCount = openOrders.count {
        it.severity.equals("CRITICAL", ignoreCase = true) ||
            it.severity.equals("HIGH", ignoreCase = true)
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(20.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("active_diagnostics_summary_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Tva3dRoundedIconContainer(
                        drawableRes = R.drawable.ic_3d_nav_diagnose,
                        contentDescription = null,
                        accentTone = if (urgentCount > 0) Tva3dAccentTone.YELLOW else Tva3dAccentTone.BLUE,
                        containerSize = 44.dp,
                        iconSize = 30.dp,
                        cornerRadius = 13.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.dashboard_diagnostics_card_title),
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = stringResource(R.string.dashboard_diagnostics_card_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                TextButton(
                    onClick = {
                        onOpenDiagnosticsHub(
                            "ALL",
                            if (openOrders.isNotEmpty()) "RECORDS" else "DTC",
                            ""
                        )
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("diagnostics_card_open_hub_button")
                ) {
                    Text("Hub")
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Open Diagnostics Hub",
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DiagCounterChip(
                    count = openOrders.size,
                    label = "Open Orders",
                    bg = tvaColors.infoBlueSoft,
                    fg = tvaColors.infoBlue,
                    modifier = Modifier.weight(1f)
                )
                DiagCounterChip(
                    count = urgentCount,
                    label = "Critical / High",
                    bg = if (urgentCount > 0) tvaColors.dangerSoft else MaterialTheme.colorScheme.surfaceVariant,
                    fg = if (urgentCount > 0) tvaColors.danger else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                DiagCounterChip(
                    count = resolvedOrdersCount,
                    label = "Resolved",
                    bg = tvaColors.successSoft,
                    fg = tvaColors.success,
                    modifier = Modifier.weight(1f)
                )
            }

            if (openOrders.isNotEmpty()) {
                openOrders.take(2).forEachIndexed { idx, order ->
                    if (idx > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    val primaryCode = order.dtcCodes
                        .split(",")
                        .map { it.trim() }
                        .firstOrNull { it.isNotEmpty() }
                        .orEmpty()

                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                if (primaryCode.isNotEmpty()) {
                                    onOpenDiagnosticsHub("ALL", "DTC", primaryCode)
                                } else {
                                    onOpenDiagnosticsHub("ALL", "RECORDS", "")
                                }
                            }
                            .testTag("dashboard_open_order_${order.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Tva3dAssetImage(
                                        drawableRes = R.drawable.ic_3d_jcb_service,
                                        contentDescription = null,
                                        size = 18.dp
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = order.vehicleModel,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                SeverityBadge(severity = order.severity)
                            }

                            Text(
                                text = order.confirmedFaults,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (primaryCode.isNotBlank()) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = primaryCode,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = tvaColors.infoBlue,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                } else {
                                    Spacer(modifier = Modifier.width(4.dp))
                                }

                                OutlinedButton(
                                    onClick = { onResolveOrder(order.id) },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("dashboard_resolve_order_${order.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = tvaColors.success,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Mark Resolved", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            } else {
                Text(
                    text = "No open repair orders • Quick-inspect frequent field DTCs:",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                val activeLang = LocalLanguageController.current.currentLanguage
                val featuredDtcs = DtcCatalogData.verifiedDtcRecords.take(4)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    featuredDtcs.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            pair.forEach { dtc ->
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            onOpenDiagnosticsHub(dtc.domain, "DTC", dtc.code)
                                        }
                                        .heightIn(min = 52.dp)
                                        .testTag("dashboard_quick_dtc_${dtc.code}")
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = dtc.code,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = tvaColors.infoBlue
                                            )
                                            Text(
                                                text = dtc.domain,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        val isHindi = activeLang == SupportedLanguage.HINDI
                                        Text(
                                            text = if (isHindi) DtcHindiExplainer.resolveRecordHindi(dtc) else dtc.faultDescription,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontFamily = if (isHindi) DevanagariFamily else androidx.compose.ui.text.font.FontFamily.Default,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DiagCounterChip(
    count: Int,
    label: String,
    bg: androidx.compose.ui.graphics.Color,
    fg: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = bg,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "$count",
                style = MaterialTheme.typography.titleLarge,
                color = fg
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
