package com.techvehicle.app.ui.components.expense

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.techvehicle.app.data.model.InsightTone
import com.techvehicle.app.data.model.ManagedVehicleType
import com.techvehicle.app.data.model.SmartInsightItem
import com.techvehicle.app.data.model.VehicleComparisonSummary
import com.techvehicle.app.data.model.formatInr
import com.techvehicle.app.data.model.formatQuantity
import com.techvehicle.app.ui.theme.LocalTvaColors

@Composable
fun SmartInsightsSection(
    insights: List<SmartInsightItem>,
    isHindi: Boolean,
    modifier: Modifier = Modifier
) {
    val tvaColors = LocalTvaColors.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("smart_insights_section"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoGraph,
                contentDescription = null,
                tint = tvaColors.infoBlue
            )
            Text(
                text = if (isHindi) "स्मार्ट विश्लेषण और सुझाव" else "Smart Insights & Analysis",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        insights.forEach { insight ->
            val (bg, fg, icon) = when (insight.tone) {
                InsightTone.POSITIVE -> Triple(
                    tvaColors.successSoft,
                    tvaColors.success,
                    Icons.Rounded.TrendingUp
                )
                InsightTone.WARNING -> Triple(
                    tvaColors.warningSoft,
                    tvaColors.warning,
                    Icons.Rounded.WarningAmber
                )
                InsightTone.INFO -> Triple(
                    tvaColors.infoBlueSoft,
                    tvaColors.infoBlue,
                    Icons.Rounded.Info
                )
            }
            Surface(
                color = bg.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, fg.copy(alpha = 0.25f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = fg,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (isHindi) insight.titleHi else insight.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = fg
                        )
                        Text(
                            text = if (isHindi) insight.detailHi else insight.detail,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun VehicleComparisonSection(
    comparisons: List<VehicleComparisonSummary>,
    isHindi: Boolean,
    modifier: Modifier = Modifier
) {
    val tvaColors = LocalTvaColors.current
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("vehicle_comparison_section")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.DirectionsCar,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary
                )
                Column {
                    Text(
                        text = if (isHindi) "वाहन-वार तुलना (Vehicle Comparison)" else "Vehicle-Wise Comparison",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isHindi) "मासिक खर्च, ईंधन, माइलेज, मेंटेनेंस व प्रति किमी लागत"
                        else "Total expenditure, fuel consumption, mileage, maintenance & ₹/KM across vehicles",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (comparisons.isEmpty()) {
                ChartEmptyPlaceholder(
                    if (isHindi) "तुलना करने के लिए कम से कम एक वाहन जोड़ें।"
                    else "Add vehicles in the Vehicles tab to compare fuel, mileage, and cost side-by-side."
                )
            } else {
                // Visual comparison bar chart (Fuel vs Maintenance/Other per Vehicle)
                val maxSpend = (comparisons.maxOfOrNull { it.totalExpenditureInr } ?: 1.0)
                    .coerceAtLeast(1.0)
                    .toFloat()

                comparisons.forEachIndexed { idx, row ->
                    if (idx > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = row.vehicle.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = buildString {
                                        append(ManagedVehicleType.fromId(row.vehicle.vehicleType).shortLabelEn)
                                        if (row.vehicle.registrationNumber.isNotBlank()) {
                                            append(" • ${row.vehicle.registrationNumber}")
                                        }
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = formatInr(row.totalExpenditureInr),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        // Horizontal proportional fuel vs service/other bar
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                        ) {
                            drawRoundRect(
                                color = tvaColors.infoBlueSoft,
                                topLeft = Offset.Zero,
                                size = size,
                                cornerRadius = CornerRadius(6f, 6f)
                            )
                            val fuelW = (row.fuelExpensesInr.toFloat() / maxSpend) * size.width
                            val otherW = (row.maintenanceAndOtherInr.toFloat() / maxSpend) * size.width
                            if (fuelW > 0f) {
                                drawRoundRect(
                                    color = tvaColors.infoBlue,
                                    topLeft = Offset.Zero,
                                    size = Size(fuelW, size.height),
                                    cornerRadius = CornerRadius(6f, 6f)
                                )
                            }
                            if (otherW > 0f) {
                                drawRoundRect(
                                    color = tvaColors.accentAmber,
                                    topLeft = Offset(fuelW, 0f),
                                    size = Size(otherW.coerceAtMost((size.width - fuelW).coerceAtLeast(0f)), size.height),
                                    cornerRadius = CornerRadius(6f, 6f)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ComparisonMiniMetric(
                                label = "Fuel",
                                value = "${formatInr(row.fuelExpensesInr, false)} (${row.fuelConsumedDisplay})",
                                modifier = Modifier.weight(1f)
                            )
                            ComparisonMiniMetric(
                                label = "Maint/Other",
                                value = formatInr(row.maintenanceAndOtherInr, false),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ComparisonMiniMetric(
                                label = "Mileage",
                                value = row.mileageDisplay,
                                modifier = Modifier.weight(1f)
                            )
                            ComparisonMiniMetric(
                                label = if (row.costPerWorkingHourDisplay != null) "Cost/Hr" else "Cost/KM",
                                value = row.costPerWorkingHourDisplay
                                    ?: if (row.workingHours > 0.0) "${formatQuantity(row.workingHours)} hrs" else row.costPerKmDisplay,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ComparisonMiniMetric(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
