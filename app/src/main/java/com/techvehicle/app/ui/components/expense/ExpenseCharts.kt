package com.techvehicle.app.ui.components.expense

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.techvehicle.app.data.model.CategoryBreakdownSlice
import com.techvehicle.app.data.model.DailyChartPoint
import com.techvehicle.app.data.model.MileageChartPoint
import com.techvehicle.app.data.model.MonthlyComparisonPoint
import com.techvehicle.app.data.model.TrendComparisonPoint
import com.techvehicle.app.data.model.formatInr
import com.techvehicle.app.data.model.formatQuantity
import com.techvehicle.app.ui.theme.LocalTvaColors
import java.util.Locale
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.roundToInt

@Composable
fun ChartSectionCard(
    title: String,
    subtitle: String,
    testTag: String,
    headerAction: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (headerAction != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    headerAction()
                }
            }
            content()
        }
    }
}

@Composable
fun ChartEmptyPlaceholder(message: String) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.BarChart,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// Graph A: Daily Fuel Expense Bar Chart
@Composable
fun DailyFuelExpenseChartCard(
    points: List<DailyChartPoint>,
    isHindi: Boolean
) {
    val tvaColors = LocalTvaColors.current
    var selectedIdx by remember(points) { mutableIntStateOf((points.lastIndex).coerceAtLeast(0)) }

    ChartSectionCard(
        title = if (isHindi) "दैनिक ईंधन खर्च (Daily Fuel Expense)" else "Daily Fuel Expense",
        subtitle = if (isHindi) "किसी भी बार पर टैप करके विवरण देखें" else "Tap any bar to inspect daily fuel spend",
        testTag = "chart_daily_fuel_expense"
    ) {
        if (points.isEmpty()) {
            ChartEmptyPlaceholder(
                if (isHindi) "दैनिक ग्राफ़ देखने के लिए ईंधन प्रविष्टि जोड़ें।"
                else "Log fuel entries to view daily fuel expenditure."
            )
        } else {
            val active = points.getOrElse(selectedIdx) { points.last() }
            Surface(
                color = tvaColors.infoBlueSoft,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${active.date} • ${active.secondaryLabel}",
                        style = MaterialTheme.typography.labelMedium,
                        color = tvaColors.infoBlue
                    )
                    Text(
                        text = formatInr(active.value),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = tvaColors.infoBlue
                    )
                }
            }

            InteractiveBarChartCanvas(
                values = points.map { it.value.toFloat() },
                labels = points.map { it.label },
                barColor = tvaColors.infoBlue,
                selectedColor = tvaColors.accentAmber,
                selectedIndex = selectedIdx,
                onSelectIndex = { selectedIdx = it },
                maxFormatter = { formatInr(it.toDouble(), includeDecimalsIfFraction = false) }
            )
        }
    }
}

// Graph B: Monthly Expense Comparison (Fuel vs Service & Maintenance vs Other)
@Composable
fun MonthlyExpenseComparisonChartCard(
    points: List<MonthlyComparisonPoint>,
    isHindi: Boolean
) {
    val tvaColors = LocalTvaColors.current
    var selectedIdx by remember(points) { mutableIntStateOf((points.lastIndex).coerceAtLeast(0)) }

    ChartSectionCard(
        title = if (isHindi) "मासिक खर्च तुलना" else "Monthly Expense Comparison",
        subtitle = if (isHindi) "ईंधन बनाम सर्विस/मेंटेनेंस बनाम अन्य खर्च" else "Fuel vs Service & Maintenance vs Other Spend",
        testTag = "chart_monthly_comparison"
    ) {
        if (points.isEmpty()) {
            ChartEmptyPlaceholder(
                if (isHindi) "मासिक तुलना के लिए पर्याप्त रिकॉर्ड नहीं हैं।"
                else "Add fuel or service expenses to compare monthly totals."
            )
        } else {
            val active = points.getOrElse(selectedIdx) { points.last() }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ChartLegendItem(color = tvaColors.infoBlue, label = if (isHindi) "ईंधन" else "Fuel")
                ChartLegendItem(color = tvaColors.accentAmber, label = if (isHindi) "सर्विस" else "Service")
                ChartLegendItem(color = tvaColors.success, label = if (isHindi) "अन्य" else "Other")
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${active.label}: Fuel ${formatInr(active.fuelInr, false)} • Service ${formatInr(active.serviceInr, false)} • Other ${formatInr(active.otherInr, false)}",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = formatInr(active.totalInr, false),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            val gridColor = MaterialTheme.colorScheme.outlineVariant
            val maxVal = (points.maxOfOrNull { it.totalInr } ?: 1.0).coerceAtLeast(1.0).toFloat()

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .pointerInput(points) {
                            detectTapGestures { offset ->
                                if (points.isNotEmpty() && size.width > 0) {
                                    val idx = ((offset.x / size.width) * points.size)
                                        .toInt()
                                        .coerceIn(0, points.lastIndex)
                                    selectedIdx = idx
                                }
                            }
                        }
                ) {
                    val chartH = size.height - 16f
                    val groupW = size.width / points.size.coerceAtLeast(1)
                    val barW = (groupW * 0.56f).coerceIn(14f, 52f)

                    for (step in 1..3) {
                        val y = chartH * (1f - step / 3f)
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
                        )
                    }

                    points.forEachIndexed { index, pt ->
                        val left = index * groupW + (groupW - barW) / 2f
                        var currentBottom = chartH

                        val segments = listOf(
                            pt.fuelInr.toFloat() to tvaColors.infoBlue,
                            pt.serviceInr.toFloat() to tvaColors.accentAmber,
                            pt.otherInr.toFloat() to tvaColors.success
                        )
                        segments.forEach { (segVal, segColor) ->
                            if (segVal > 0f) {
                                val segH = (segVal / maxVal) * (chartH - 12f)
                                drawRoundRect(
                                    color = if (index == selectedIdx) segColor else segColor.copy(alpha = 0.78f),
                                    topLeft = Offset(left, currentBottom - segH),
                                    size = Size(barW, segH),
                                    cornerRadius = CornerRadius(4f, 4f)
                                )
                                currentBottom -= segH
                            }
                        }
                    }
                }

                AxisLabelsRow(labels = points.map { it.label })
            }
        }
    }
}

// Graph C: Fuel Consumption Chart (L / KG / kWh)
@Composable
fun FuelConsumptionChartCard(
    availableUnits: List<String>,
    selectedUnit: String,
    onSelectUnit: (String) -> Unit,
    points: List<DailyChartPoint>,
    isHindi: Boolean
) {
    val tvaColors = LocalTvaColors.current
    var selectedIdx by remember(points) { mutableIntStateOf((points.lastIndex).coerceAtLeast(0)) }

    ChartSectionCard(
        title = if (isHindi) "ईंधन खपत ($selectedUnit)" else "Fuel Consumption ($selectedUnit)",
        subtitle = if (isHindi) "दैनिक ईंधन/चार्जिंग मात्रा का विश्लेषण" else "Volume / energy consumed per day",
        testTag = "chart_fuel_consumption",
        headerAction = if (availableUnits.size > 1) {
            {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    availableUnits.forEach { unit ->
                        FilterChip(
                            selected = unit == selectedUnit,
                            onClick = { onSelectUnit(unit) },
                            label = { Text(unit, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
            }
        } else null
    ) {
        if (points.isEmpty()) {
            ChartEmptyPlaceholder(
                if (isHindi) "खपत देखने के लिए ईंधन या चार्जिंग लॉग जोड़ें।"
                else "Add fuel or EV charging logs to track consumption."
            )
        } else {
            val active = points.getOrElse(selectedIdx) { points.last() }
            Surface(
                color = tvaColors.successSoft,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${active.date} • ${active.secondaryLabel}",
                        style = MaterialTheme.typography.labelMedium,
                        color = tvaColors.success
                    )
                    Text(
                        text = "${formatQuantity(active.value)} $selectedUnit",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = tvaColors.success
                    )
                }
            }

            InteractiveBarChartCanvas(
                values = points.map { it.value.toFloat() },
                labels = points.map { it.label },
                barColor = tvaColors.success,
                selectedColor = MaterialTheme.colorScheme.secondary,
                selectedIndex = selectedIdx,
                onSelectIndex = { selectedIdx = it },
                maxFormatter = { "${formatQuantity(it.toDouble())} $selectedUnit" }
            )
        }
    }
}

// Graph D: Mileage Performance Line Chart
@Composable
fun MileagePerformanceChartCard(
    unitLabel: String,
    points: List<MileageChartPoint>,
    isHindi: Boolean
) {
    val tvaColors = LocalTvaColors.current
    var selectedIdx by remember(points) { mutableIntStateOf((points.lastIndex).coerceAtLeast(0)) }

    ChartSectionCard(
        title = if (isHindi) "माइलेज / दक्षता प्रदर्शन" else "Mileage & Efficiency Performance",
        subtitle = if (unitLabel.isNotBlank()) {
            "Unit: $unitLabel (full-tank / span verified)"
        } else {
            if (isHindi) "फुल-टैंक-टू-फुल-टैंक या इंजन घंटे के आधार पर" else "Calculated from full-tank pairs or engine hour spans"
        },
        testTag = "chart_mileage_performance"
    ) {
        if (points.isEmpty()) {
            ChartEmptyPlaceholder(
                if (isHindi) "माइलेज ग्राफ़ के लिए कम से कम 2 फुल-टैंक (या JCB घंटे) प्रविष्टियाँ ओडोमीटर के साथ जोड़ें।"
                else "Add at least 2 full-tank fuel entries with odometer readings (or 2 JCB hour logs) to plot real mileage."
            )
        } else {
            val active = points.getOrElse(selectedIdx) { points.last() }
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = active.date,
                        style = MaterialTheme.typography.labelMedium
                    )
                    Text(
                        text = "${String.format(Locale.US, "%.2f", active.value)} ${active.unit}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = tvaColors.accentAmber
                    )
                }
            }

            InteractiveLineChartCanvas(
                values = points.map { it.value.toFloat() },
                labels = points.map { it.label },
                lineColor = tvaColors.accentAmber,
                selectedIndex = selectedIdx,
                onSelectIndex = { selectedIdx = it },
                maxFormatter = { "${String.format(Locale.US, "%.1f", it)} $unitLabel" }
            )
        }
    }
}

// Graph E: Expense Category Distribution Donut Chart
@Composable
fun CategoryDistributionChartCard(
    slices: List<CategoryBreakdownSlice>,
    isHindi: Boolean
) {
    val palette = listOf(
        MaterialTheme.colorScheme.secondary,
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.tertiary,
        MaterialTheme.colorScheme.error,
        LocalTvaColors.current.infoBlue,
        LocalTvaColors.current.accentAmber,
        LocalTvaColors.current.success,
        LocalTvaColors.current.warning
    )
    var selectedSliceIdx by remember(slices) { mutableIntStateOf(0) }

    ChartSectionCard(
        title = if (isHindi) "श्रेणी अनुसार खर्च वितरण" else "Expense Category Distribution",
        subtitle = if (isHindi) "प्रत्येक श्रेणी का कुल खर्च में हिस्सा" else "Category share of selected period expenditure",
        testTag = "chart_category_distribution"
    ) {
        if (slices.isEmpty()) {
            ChartEmptyPlaceholder(
                if (isHindi) "श्रेणी चार्ट देखने के लिए कोई खर्च दर्ज करें।"
                else "Record fuel or maintenance expenses to view category breakdown."
            )
        } else {
            val total = slices.sumOf { it.amountInr }
            val activeSlice = slices.getOrElse(selectedSliceIdx) { slices.first() }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(144.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(
                        modifier = Modifier
                            .size(144.dp)
                            .pointerInput(slices) {
                                detectTapGestures { offset ->
                                    val cx = size.width / 2f
                                    val cy = size.height / 2f
                                    val dx = offset.x - cx
                                    val dy = offset.y - cy
                                    val dist = hypot(dx.toDouble(), dy.toDouble())
                                    if (dist >= size.width * 0.2f) {
                                        var angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                                        angle = (angle + 90f + 360f) % 360f
                                        var accum = 0f
                                        slices.forEachIndexed { idx, s ->
                                            val sweep = (s.percentage.toFloat() / 100f) * 360f
                                            if (angle in accum..(accum + sweep)) {
                                                selectedSliceIdx = idx
                                                return@detectTapGestures
                                            }
                                            accum += sweep
                                        }
                                    }
                                }
                            }
                    ) {
                        val strokePx = 24.dp.toPx()
                        val diameter = size.minDimension - strokePx
                        val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
                        var startAngle = -90f
                        slices.forEachIndexed { idx, slice ->
                            val sweep = ((slice.percentage / 100.0) * 360.0).toFloat().coerceAtLeast(3f)
                            val color = palette[idx % palette.size]
                            drawArc(
                                color = if (idx == selectedSliceIdx) color else color.copy(alpha = 0.82f),
                                startAngle = startAngle,
                                sweepAngle = (sweep - 2f).coerceAtLeast(1f),
                                useCenter = false,
                                topLeft = topLeft,
                                size = Size(diameter, diameter),
                                style = Stroke(width = if (idx == selectedSliceIdx) strokePx * 1.15f else strokePx)
                            )
                            startAngle += sweep
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = formatInr(total, false),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${slices.size} cats",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    slices.take(6).forEachIndexed { idx, slice ->
                        val color = palette[idx % palette.size]
                        val isSelected = idx == selectedSliceIdx
                        Surface(
                            color = if (isSelected) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent,
                            shape = RoundedCornerShape(8.dp),
                            onClick = { selectedSliceIdx = idx }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 6.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(color)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isHindi) slice.labelHi else slice.category,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = "${slice.percentage.roundToInt()}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isHindi) activeSlice.labelHi else activeSlice.category,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${formatInr(activeSlice.amountInr)} (${String.format(Locale.US, "%.1f", activeSlice.percentage)}%)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// Graph F: Daily vs Monthly Expense Trend
@Composable
fun DailyVsMonthlyTrendChartCard(
    dailyTrend: List<TrendComparisonPoint>,
    monthlyTrend: List<TrendComparisonPoint>,
    isHindi: Boolean
) {
    val tvaColors = LocalTvaColors.current
    var showMonthly by rememberSaveable { mutableStateOf(false) }
    val activeSeries = if (showMonthly) monthlyTrend else dailyTrend
    var selectedIdx by remember(activeSeries) { mutableIntStateOf((activeSeries.lastIndex).coerceAtLeast(0)) }

    ChartSectionCard(
        title = if (isHindi) "दैनिक बनाम मासिक खर्च ट्रेंड" else "Daily vs Monthly Expense Trend",
        subtitle = if (showMonthly) "Monthly total expenditure trajectory" else "Daily total expenditure trajectory",
        testTag = "chart_daily_vs_monthly_trend",
        headerAction = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(
                    selected = !showMonthly,
                    onClick = { showMonthly = false },
                    label = { Text(if (isHindi) "दैनिक" else "Daily", style = MaterialTheme.typography.labelSmall) }
                )
                FilterChip(
                    selected = showMonthly,
                    onClick = { showMonthly = true },
                    label = { Text(if (isHindi) "मासिक" else "Monthly", style = MaterialTheme.typography.labelSmall) }
                )
            }
        }
    ) {
        if (activeSeries.isEmpty()) {
            ChartEmptyPlaceholder(
                if (isHindi) "ट्रेंड चार्ट के लिए अभी कोई डेटा नहीं है।"
                else "No expense trend points recorded for the selected period."
            )
        } else {
            val active = activeSeries.getOrElse(selectedIdx) { activeSeries.last() }
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${active.label} • Fuel ${formatInr(active.fuelInr, false)} | Other ${formatInr(active.otherInr, false)}",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = formatInr(active.totalInr),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            InteractiveLineChartCanvas(
                values = activeSeries.map { it.totalInr.toFloat() },
                labels = activeSeries.map { it.label },
                lineColor = tvaColors.infoBlue,
                selectedIndex = selectedIdx,
                onSelectIndex = { selectedIdx = it },
                maxFormatter = { formatInr(it.toDouble(), includeDecimalsIfFraction = false) }
            )
        }
    }
}

@Composable
private fun InteractiveBarChartCanvas(
    values: List<Float>,
    labels: List<String>,
    barColor: Color,
    selectedColor: Color,
    selectedIndex: Int,
    onSelectIndex: (Int) -> Unit,
    maxFormatter: (Float) -> String
) {
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val maxVal = (values.maxOrNull() ?: 1f).coerceAtLeast(1f)

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Text(
                text = "Peak: ${maxFormatter(maxVal)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .pointerInput(values) {
                    detectTapGestures { offset ->
                        if (values.isNotEmpty() && size.width > 0) {
                            val idx = ((offset.x / size.width) * values.size)
                                .toInt()
                                .coerceIn(0, values.lastIndex)
                            onSelectIndex(idx)
                        }
                    }
                }
        ) {
            val chartH = size.height - 12f
            val groupW = size.width / values.size.coerceAtLeast(1)
            val barW = (groupW * 0.58f).coerceIn(10f, 44f)

            for (step in 1..3) {
                val y = chartH * (1f - step / 3f)
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
                )
            }

            values.forEachIndexed { idx, v ->
                val h = ((v / maxVal) * (chartH - 8f)).coerceAtLeast(4f)
                val x = idx * groupW + (groupW - barW) / 2f
                val y = chartH - h
                drawRoundRect(
                    color = if (idx == selectedIndex) selectedColor else barColor.copy(alpha = 0.85f),
                    topLeft = Offset(x, y),
                    size = Size(barW, h),
                    cornerRadius = CornerRadius(6f, 6f)
                )
            }
        }
        AxisLabelsRow(labels = labels)
    }
}

@Composable
private fun InteractiveLineChartCanvas(
    values: List<Float>,
    labels: List<String>,
    lineColor: Color,
    selectedIndex: Int,
    onSelectIndex: (Int) -> Unit,
    maxFormatter: (Float) -> String
) {
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val maxVal = (values.maxOrNull() ?: 1f).coerceAtLeast(1f)
    val minVal = (values.minOrNull() ?: 0f).coerceAtMost(maxVal)
    val range = (maxVal - minVal).takeIf { it > 0.01f } ?: maxVal.coerceAtLeast(1f)

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                text = "Min: ${maxFormatter(minVal)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Max: ${maxFormatter(maxVal)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .pointerInput(values) {
                    detectTapGestures { offset ->
                        if (values.isNotEmpty() && size.width > 0) {
                            val idx = ((offset.x / size.width) * values.size)
                                .toInt()
                                .coerceIn(0, values.lastIndex)
                            onSelectIndex(idx)
                        }
                    }
                }
        ) {
            val padX = 16.dp.toPx()
            val chartW = (size.width - padX * 2f).coerceAtLeast(1f)
            val chartH = (size.height - 20.dp.toPx()).coerceAtLeast(1f)

            for (step in 1..3) {
                val y = chartH * (1f - step / 3f) + 8.dp.toPx()
                drawLine(
                    color = gridColor,
                    start = Offset(padX, y),
                    end = Offset(size.width - padX, y),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
                )
            }

            val coords = values.mapIndexed { idx, v ->
                val x = if (values.size == 1) {
                    size.width / 2f
                } else {
                    padX + (idx.toFloat() / (values.size - 1)) * chartW
                }
                val norm = ((v - minVal) / range).coerceIn(0f, 1f)
                val y = 8.dp.toPx() + chartH * (1f - norm)
                Offset(x, y)
            }

            if (coords.size >= 2) {
                val linePath = Path().apply {
                    moveTo(coords.first().x, coords.first().y)
                    for (i in 1 until coords.size) {
                        lineTo(coords[i].x, coords[i].y)
                    }
                }
                val areaPath = Path().apply {
                    addPath(linePath)
                    lineTo(coords.last().x, chartH + 8.dp.toPx())
                    lineTo(coords.first().x, chartH + 8.dp.toPx())
                    close()
                }
                drawPath(
                    path = areaPath,
                    brush = Brush.verticalGradient(
                        listOf(lineColor.copy(alpha = 0.25f), lineColor.copy(alpha = 0.02f))
                    )
                )
                drawPath(
                    path = linePath,
                    color = lineColor,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }

            coords.forEachIndexed { idx, pt ->
                val isSel = idx == selectedIndex
                drawCircle(
                    color = if (isSel) lineColor else lineColor.copy(alpha = 0.7f),
                    radius = if (isSel) 6.dp.toPx() else 4.dp.toPx(),
                    center = pt
                )
                if (isSel) {
                    drawCircle(
                        color = Color.White,
                        radius = 2.5.dp.toPx(),
                        center = pt
                    )
                }
            }
        }
        AxisLabelsRow(labels = labels)
    }
}

@Composable
private fun AxisLabelsRow(labels: List<String>) {
    if (labels.isEmpty()) return
    val visibleIndices = when {
        labels.size <= 5 -> labels.indices.toList()
        else -> listOf(0, labels.size / 2, labels.lastIndex).distinct()
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        visibleIndices.forEach { idx ->
            Text(
                text = labels[idx],
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ChartLegendItem(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
