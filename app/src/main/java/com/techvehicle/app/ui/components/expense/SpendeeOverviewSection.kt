package com.techvehicle.app.ui.components.expense

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.techvehicle.app.data.model.CashFlowSummary
import com.techvehicle.app.data.model.CategoryBreakdownSlice
import com.techvehicle.app.data.model.FintechCategoryCatalog
import com.techvehicle.app.data.model.FintechTransactionType
import com.techvehicle.app.data.model.MonthlyCashFlowBarPoint
import com.techvehicle.app.data.model.formatInr
import com.techvehicle.app.data.model.formatSignedInr
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.max

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExpensesDonutOverviewCard(
    slices: List<CategoryBreakdownSlice>,
    cashFlowSummary: CashFlowSummary,
    onOpenExpensesDrilldown: () -> Unit,
    isHindi: Boolean,
    modifier: Modifier = Modifier
) {
    val fc = rememberFintechColors()
    var selectedSliceIndex by remember(slices) { mutableIntStateOf(0) }
    val safeIndex = selectedSliceIndex.coerceIn(0, (slices.size - 1).coerceAtLeast(0))
    val activeSlice = slices.getOrNull(safeIndex)

    val comparisonText = remember(cashFlowSummary, isHindi) {
        val pct = cashFlowSummary.expenseChangePercent
        when {
            pct == null -> if (isHindi) "पिछली अवधि का डेटा नहीं" else "No previous period"
            pct > 0.5 -> {
                val p = String.format(Locale.US, "%.1f", pct)
                if (isHindi) "पिछली अवधि से ↑ $p% अधिक" else "↑ $p% vs previous period"
            }
            pct < -0.5 -> {
                val p = String.format(Locale.US, "%.1f", kotlin.math.abs(pct))
                if (isHindi) "पिछली अवधि से ↓ $p% कम" else "↓ $p% vs previous period"
            }
            else -> if (isHindi) "पिछली अवधि के बराबर" else "Same as previous period"
        }
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = fc.card),
        elevation = CardDefaults.cardElevation(defaultElevation = if (fc.isDark) 0.dp else 1.dp),
        border = if (fc.isDark) BorderStroke(1.dp, fc.border) else null,
        modifier = modifier
            .fillMaxWidth()
            .testTag("overview_expenses_donut_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onOpenExpensesDrilldown)
                    .padding(vertical = 2.dp)
                    .testTag("overview_expenses_header"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (isHindi) "खर्च" else "Expenses",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = fc.inkPrimary
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "View expenses breakdown",
                            tint = fc.inkSecondary
                        )
                    }
                    Text(
                        text = formatInr(cashFlowSummary.totalExpenseInr, includeDecimalsIfFraction = false),
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = fc.inkPrimary
                    )
                    Text(
                        text = comparisonText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = fc.inkSecondary
                    )
                }
            }

            if (slices.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isHindi) "इस अवधि में कोई खर्च दर्ज नहीं है।" else "No expenses recorded in this period.",
                        color = fc.inkSecondary,
                        fontSize = 13.sp
                    )
                }
            } else {
                val sliceSpecs = remember(slices) {
                    slices.map { FintechCategoryCatalog.resolveSpec(it.category, FintechTransactionType.EXPENSE) }
                }
                val sliceAngles = remember(slices) {
                    var start = -90f
                    slices.map { slice ->
                        val sweep = ((slice.percentage / 100.0) * 360.0).toFloat().coerceAtLeast(3f)
                        val range = start to sweep
                        start += sweep
                        range
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(
                        modifier = Modifier
                            .size(174.dp)
                            .pointerInput(sliceAngles) {
                                detectTapGestures { offset ->
                                    val cx = size.width / 2f
                                    val cy = size.height / 2f
                                    val dx = offset.x - cx
                                    val dy = offset.y - cy
                                    val dist = hypot(dx, dy)
                                    if (dist >= size.width * 0.18f && dist <= size.width * 0.55f) {
                                        var angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                                        // Normalize relative to -90 start
                                        if (angle < -90f) angle += 360f
                                        val tappedIdx = sliceAngles.indexOfFirst { (start, sweep) ->
                                            angle >= start && angle <= start + sweep
                                        }
                                        if (tappedIdx >= 0) selectedSliceIndex = tappedIdx
                                    }
                                }
                            }
                    ) {
                        val strokeWidth = 34.dp.toPx()
                        val diameter = size.minDimension - strokeWidth
                        val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
                        val arcSize = Size(diameter, diameter)

                        sliceAngles.forEachIndexed { idx, (startAngle, sweepAngle) ->
                            val color = Color(sliceSpecs[idx].accentHex)
                            val isActive = idx == safeIndex
                            val gap = if (slices.size > 1) 2.5f else 0f
                            drawArc(
                                color = color.copy(alpha = if (isActive) 1f else 0.72f),
                                startAngle = startAngle,
                                sweepAngle = (sweepAngle - gap).coerceAtLeast(1.5f),
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(
                                    width = if (isActive) strokeWidth + 4.dp.toPx() else strokeWidth,
                                    cap = StrokeCap.Butt
                                )
                            )
                        }
                    }

                    activeSlice?.let { slice ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${String.format(Locale.US, "%.0f", slice.percentage)}%",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = fc.inkPrimary
                            )
                            Text(
                                text = if (isHindi) slice.labelHi else slice.category,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = fc.inkSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                activeSlice?.let { slice ->
                    val spec = sliceSpecs[safeIndex]
                    Surface(
                        color = fc.cardSubtle,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            FintechCategoryIconBadge(spec = spec, containerSize = 40.dp, iconSize = 20.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isHindi) slice.labelHi else slice.category,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = fc.inkPrimary
                                )
                                Text(
                                    text = "${slice.count} ${if (isHindi) "प्रविष्टि" else "tx"} • ${String.format(Locale.US, "%.1f", slice.percentage)}%",
                                    fontSize = 12.sp,
                                    color = fc.inkSecondary
                                )
                            }
                            Text(
                                text = formatInr(slice.amountInr, includeDecimalsIfFraction = false),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = fc.inkPrimary
                            )
                        }
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    slices.forEachIndexed { idx, slice ->
                        val spec = sliceSpecs[idx]
                        val dotColor = Color(spec.accentHex)
                        val isActive = idx == safeIndex
                        Surface(
                            color = if (isActive) dotColor.copy(alpha = 0.14f) else fc.cardSubtle,
                            shape = RoundedCornerShape(999.dp),
                            border = if (isActive) BorderStroke(1.dp, dotColor) else null,
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { selectedSliceIndex = idx }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(dotColor)
                                )
                                Text(
                                    text = "${if (isHindi) spec.labelHi else slice.category} (${String.format(Locale.US, "%.0f", slice.percentage)}%)",
                                    fontSize = 11.sp,
                                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                    color = fc.inkPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OverviewCashFlowCard(
    summary: CashFlowSummary,
    monthlySeries: List<MonthlyCashFlowBarPoint>,
    isHindi: Boolean,
    modifier: Modifier = Modifier
) {
    val fc = rememberFintechColors()
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = fc.card),
        elevation = CardDefaults.cardElevation(defaultElevation = if (fc.isDark) 0.dp else 1.dp),
        border = if (fc.isDark) BorderStroke(1.dp, fc.border) else null,
        modifier = modifier
            .fillMaxWidth()
            .testTag("overview_cash_flow_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isHindi) "कैश फ़्लो सारांश" else "Cash Flow",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = fc.inkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = formatSignedInr(summary.netCashFlowInr),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (summary.netCashFlowInr >= 0) fc.emerald else fc.inkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(color = fc.emeraldSoft, shape = RoundedCornerShape(999.dp)) {
                        Text(
                            text = "+${formatInr(summary.totalIncomeInr, false)}",
                            color = fc.emerald,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }
                    Surface(color = fc.coralSoft, shape = RoundedCornerShape(999.dp)) {
                        Text(
                            text = "-${formatInr(summary.totalExpenseInr, false)}",
                            color = fc.coral,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            HorizontalDivider(color = fc.border)

            val maxAbsNet = remember(monthlySeries) {
                max(100.0, monthlySeries.maxOfOrNull { kotlin.math.abs(it.netInr) } ?: 100.0)
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
            ) {
                val zeroY = size.height / 2f
                drawLine(
                    color = fc.border,
                    start = Offset(0f, zeroY),
                    end = Offset(size.width, zeroY),
                    strokeWidth = 2f
                )
                if (monthlySeries.isNotEmpty()) {
                    val slotW = size.width / monthlySeries.size
                    val barW = (slotW * 0.36f).coerceIn(14f, 34f)
                    val halfH = (size.height / 2f - 8f).coerceAtLeast(12f)
                    monthlySeries.forEachIndexed { idx, pt ->
                        val x = slotW * idx + (slotW - barW) / 2f
                        val net = pt.netInr
                        val mag = ((kotlin.math.abs(net) / maxAbsNet).toFloat() * halfH).coerceAtLeast(4f)
                        if (net >= 0.0) {
                            drawRoundRect(
                                color = fc.emerald,
                                topLeft = Offset(x, zeroY - mag),
                                size = Size(barW, mag),
                                cornerRadius = CornerRadius(barW / 3f, barW / 3f)
                            )
                        } else {
                            drawRoundRect(
                                color = fc.coral,
                                topLeft = Offset(x, zeroY),
                                size = Size(barW, mag),
                                cornerRadius = CornerRadius(barW / 3f, barW / 3f)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                monthlySeries.forEach { pt ->
                    Text(
                        text = pt.label,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = fc.inkSecondary
                    )
                }
            }
        }
    }
}
