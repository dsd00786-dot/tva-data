package com.techvehicle.app.ui.components.expense

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.techvehicle.app.data.local.VehicleEntity
import com.techvehicle.app.data.model.CashFlowSummary
import com.techvehicle.app.data.model.DateGroupedTransactions
import com.techvehicle.app.data.model.ExpenseDateFilterPreset
import com.techvehicle.app.data.model.ExpenseDateWindow
import com.techvehicle.app.data.model.FintechCategoryCatalog
import com.techvehicle.app.data.model.FintechTransactionType
import com.techvehicle.app.data.model.LedgerRecordItem
import com.techvehicle.app.data.model.MonthlyCashFlowBarPoint
import com.techvehicle.app.data.model.formatCurrencyDisplay
import com.techvehicle.app.data.model.formatInr
import com.techvehicle.app.data.model.formatSignedInr
import kotlin.math.max

@Composable
fun CashFlowSummaryHeroCard(
    summary: CashFlowSummary,
    periodLabel: String,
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
            .testTag("cash_flow_hero_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = formatSignedInr(summary.netCashFlowInr),
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = fc.inkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("cash_flow_net_total")
                )
                Text(
                    text = if (isHindi) "कैश फ़्लो • $periodLabel" else "Cash Flow • $periodLabel",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = fc.inkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    color = fc.emeraldSoft,
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier.testTag("cash_flow_income_pill")
                ) {
                    Text(
                        text = "+${formatInr(summary.totalIncomeInr, includeDecimalsIfFraction = false)}",
                        color = fc.emerald,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
                Surface(
                    color = fc.coralSoft,
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier.testTag("cash_flow_expense_pill")
                ) {
                    Text(
                        text = "-${formatInr(summary.totalExpenseInr, includeDecimalsIfFraction = false)}",
                        color = fc.coral,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun MonthlyCashFlowBarChartCard(
    points: List<MonthlyCashFlowBarPoint>,
    datePreset: ExpenseDateFilterPreset,
    dateWindow: ExpenseDateWindow,
    onSelectDatePreset: (ExpenseDateFilterPreset) -> Unit,
    isHindi: Boolean,
    modifier: Modifier = Modifier
) {
    val fc = rememberFintechColors()
    var showPeriodMenu by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = fc.card),
        elevation = CardDefaults.cardElevation(defaultElevation = if (fc.isDark) 0.dp else 1.dp),
        border = if (fc.isDark) BorderStroke(1.dp, fc.border) else null,
        modifier = modifier
            .fillMaxWidth()
            .testTag("monthly_cash_flow_chart_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isHindi) "मासिक आय बनाम खर्च" else "Monthly Cash Flow",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = fc.inkPrimary
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LegendDotText(color = fc.emerald, label = if (isHindi) "आय" else "Income", ink = fc.inkSecondary)
                    LegendDotText(color = fc.coral, label = if (isHindi) "खर्च" else "Expense", ink = fc.inkSecondary)
                }
            }

            val maxVal = remember(points) {
                max(100.0, points.maxOfOrNull { max(it.incomeInr, it.expenseInr) } ?: 100.0)
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
                    .padding(horizontal = 4.dp)
            ) {
                val baselineY = size.height - 8f
                val chartHeight = (size.height - 20f).coerceAtLeast(24f)
                drawLine(
                    color = fc.border,
                    start = Offset(0f, baselineY),
                    end = Offset(size.width, baselineY),
                    strokeWidth = 2f
                )
                if (points.isNotEmpty()) {
                    val slotWidth = size.width / points.size
                    val barWidth = (slotWidth * 0.24f).coerceIn(10f, 26f)
                    val gap = (barWidth * 0.3f).coerceAtLeast(4f)
                    points.forEachIndexed { idx, pt ->
                        val centerX = slotWidth * idx + slotWidth / 2f
                        val incH = ((pt.incomeInr / maxVal).toFloat() * chartHeight).coerceAtLeast(
                            if (pt.incomeInr > 0.0) 6f else 3f
                        )
                        val expH = ((pt.expenseInr / maxVal).toFloat() * chartHeight).coerceAtLeast(
                            if (pt.expenseInr > 0.0) 6f else 3f
                        )
                        drawRoundRect(
                            color = if (pt.incomeInr > 0.0) fc.emerald else fc.emerald.copy(alpha = 0.2f),
                            topLeft = Offset(centerX - barWidth - gap / 2f, baselineY - incH),
                            size = Size(barWidth, incH),
                            cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                        )
                        drawRoundRect(
                            color = if (pt.expenseInr > 0.0) fc.coral else fc.coral.copy(alpha = 0.2f),
                            topLeft = Offset(centerX + gap / 2f, baselineY - expH),
                            size = Size(barWidth, expH),
                            cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                points.forEach { pt ->
                    Text(
                        text = pt.label,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = fc.inkSecondary
                    )
                }
            }

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Box {
                    Surface(
                        color = fc.cardSubtle,
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { showPeriodMenu = true }
                            .heightIn(min = 38.dp)
                            .testTag("home_period_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = if (isHindi) datePreset.labelHi else dateWindow.label.ifBlank { datePreset.labelEn },
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = fc.inkPrimary
                            )
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = "Select time period",
                                tint = fc.inkSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = showPeriodMenu,
                        onDismissRequest = { showPeriodMenu = false }
                    ) {
                        ExpenseDateFilterPreset.entries.forEach { preset ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = if (isHindi) preset.labelHi else preset.labelEn,
                                        fontWeight = if (preset == datePreset) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                onClick = {
                                    onSelectDatePreset(preset)
                                    showPeriodMenu = false
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDotText(color: Color, label: String, ink: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(text = label, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = ink)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SpendeeSearchAndFilterPanel(
    showSearch: Boolean,
    showFilters: Boolean,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    vehicles: List<VehicleEntity>,
    selectedVehicleId: String?,
    onSelectVehicle: (String?) -> Unit,
    selectedTypeFilter: FintechTransactionType?,
    onSelectTypeFilter: (FintechTransactionType?) -> Unit,
    datePreset: ExpenseDateFilterPreset,
    customStartDate: String,
    customEndDate: String,
    onCustomStartChange: (String) -> Unit,
    onCustomEndChange: (String) -> Unit,
    onSelectDatePreset: (ExpenseDateFilterPreset) -> Unit,
    onOpenAddFuel: () -> Unit,
    onOpenExportPdf: () -> Unit,
    isHindi: Boolean
) {
    val fc = rememberFintechColors()
    AnimatedVisibility(visible = showSearch || showFilters) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = fc.card),
            border = BorderStroke(1.dp, fc.border),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("home_search_filter_panel")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (showSearch) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchChange,
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        placeholder = {
                            Text(if (isHindi) "श्रेणी, वाहन, नोट या टैग खोजें…" else "Search category, vehicle, tag, note…")
                        },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchChange("") }) {
                                    Icon(Icons.Rounded.Clear, contentDescription = "Clear search")
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_feed_search_input")
                    )
                }

                if (showFilters) {
                    Text(
                        text = if (isHindi) "प्रकार और वाहन फ़िल्टर" else "Type & Vehicle Scope",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = fc.inkSecondary
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        FilterChip(
                            selected = selectedTypeFilter == null,
                            onClick = { onSelectTypeFilter(null) },
                            label = { Text(if (isHindi) "सभी" else "All Types") }
                        )
                        FintechTransactionType.entries.forEach { type ->
                            FilterChip(
                                selected = selectedTypeFilter == type,
                                onClick = { onSelectTypeFilter(if (selectedTypeFilter == type) null else type) },
                                label = { Text(if (isHindi) type.labelHi else type.labelEn) }
                            )
                        }
                    }

                    if (vehicles.isNotEmpty()) {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            FilterChip(
                                selected = selectedVehicleId == null,
                                onClick = { onSelectVehicle(null) },
                                label = { Text(if (isHindi) "सभी वाहन" else "All Vehicles") }
                            )
                            vehicles.forEach { v ->
                                FilterChip(
                                    selected = selectedVehicleId == v.id,
                                    onClick = { onSelectVehicle(v.id) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.DirectionsCar,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    label = { Text(v.name, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                                )
                            }
                        }
                    }

                    if (datePreset == ExpenseDateFilterPreset.CUSTOM) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = customStartDate,
                                onValueChange = onCustomStartChange,
                                label = { Text("From (YYYY-MM-DD)") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = customEndDate,
                                onValueChange = onCustomEndChange,
                                label = { Text("To (YYYY-MM-DD)") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onOpenAddFuel,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.heightIn(min = 44.dp)
                        ) {
                            Icon(Icons.Rounded.LocalGasStation, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isHindi) "+ ईंधन (ओडो/लीटर)" else "+ Detailed Fuel Log")
                        }
                        OutlinedButton(
                            onClick = onOpenExportPdf,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .heightIn(min = 44.dp)
                                .testTag("home_quick_pdf_button")
                        ) {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isHindi) "PDF रिपोर्ट" else "Export PDF")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SpendeeDateGroupHeader(
    group: DateGroupedTransactions,
    modifier: Modifier = Modifier
) {
    val fc = rememberFintechColors()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = group.headerLabel,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = fc.inkSecondary
        )
        Text(
            text = formatSignedInr(group.dailyNetInr),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = when {
                group.dailyNetInr > 0.005 -> fc.emerald
                group.dailyNetInr < -0.005 -> fc.inkPrimary
                else -> fc.inkSecondary
            }
        )
    }
}

@Composable
fun SpendeeTransactionRowCard(
    record: LedgerRecordItem,
    isHindi: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fc = rememberFintechColors()
    val expense = (record as? LedgerRecordItem.ExpenseRecord)?.expense
    val txType = when {
        record is LedgerRecordItem.FuelRecord -> FintechTransactionType.EXPENSE
        expense?.isIncomeTransaction == true -> FintechTransactionType.INCOME
        expense?.isTransferTransaction == true -> FintechTransactionType.TRANSFER
        else -> FintechTransactionType.EXPENSE
    }
    val spec = FintechCategoryCatalog.resolveSpec(record.category, txType)

    val titleText = when {
        record is LedgerRecordItem.FuelRecord -> if (isHindi) "ईंधन (Fuel)" else "Fuel"
        txType == FintechTransactionType.TRANSFER -> if (isHindi) "ट्रांसफर" else "Transfer"
        else -> if (isHindi) spec.labelHi else spec.labelEn.ifBlank { record.category }
    }

    val subtitleText = buildString {
        if (txType == FintechTransactionType.TRANSFER && expense != null) {
            val from = expense.accountName.ifBlank { expense.paymentMethod.ifBlank { "UPI" } }
            val to = expense.toAccountName.ifBlank { "Bank" }
            append("$from → $to")
            if (expense.title.isNotBlank() && !expense.title.equals("Transfer", ignoreCase = true)) {
                append(" • ${expense.title}")
            }
        } else {
            if (record.description.isNotBlank()) append(record.description)
            if (record.vehicleName.isNotBlank() && !record.vehicleName.equals("Personal", ignoreCase = true)) {
                if (isNotEmpty()) append(" • ")
                append(record.vehicleName)
            }
            if (record is LedgerRecordItem.FuelRecord && !record.computedMileage.isNullOrBlank()) {
                if (isNotEmpty()) append(" • ")
                append(record.computedMileage)
            }
            if (expense != null && expense.tags.isNotEmpty()) {
                if (isNotEmpty()) append(" • ")
                append(expense.tags.take(2).joinToString(" "))
            }
        }
    }.ifBlank { record.paymentMethod.ifBlank { "UPI" } }

    val amountText = when (txType) {
        FintechTransactionType.INCOME -> {
            if (expense != null && !expense.currencyCode.equals("INR", ignoreCase = true)) {
                "+${formatCurrencyDisplay(record.amountInr, "INR")} (${expense.currencyCode})"
            } else {
                "+${formatInr(record.amountInr, includeDecimalsIfFraction = false)}"
            }
        }
        FintechTransactionType.TRANSFER -> "⇄ ${formatInr(record.amountInr, includeDecimalsIfFraction = false)}"
        FintechTransactionType.EXPENSE -> "-${formatInr(record.amountInr, includeDecimalsIfFraction = false)}"
    }

    val amountColor = when (txType) {
        FintechTransactionType.INCOME -> fc.emerald
        FintechTransactionType.TRANSFER -> fc.transferBlue
        FintechTransactionType.EXPENSE -> fc.coral
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = fc.card),
        elevation = CardDefaults.cardElevation(defaultElevation = if (fc.isDark) 0.dp else 1.dp),
        border = if (fc.isDark) BorderStroke(1.dp, fc.border) else null,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("tx_card_${record.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FintechCategoryIconBadge(
                spec = spec,
                containerSize = 44.dp,
                iconSize = 22.dp,
                isTransfer = txType == FintechTransactionType.TRANSFER
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = titleText,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = fc.inkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitleText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                    color = fc.inkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = amountText,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = amountColor,
                    maxLines = 1
                )
                val acctLabel = expense?.accountName?.ifBlank { record.paymentMethod } ?: record.paymentMethod
                if (acctLabel.isNotBlank()) {
                    Text(
                        text = acctLabel,
                        fontSize = 11.sp,
                        color = fc.inkSecondary,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun SpendeeEmptyFeedCard(
    isHindi: Boolean,
    onAddTransaction: () -> Unit,
    onAddVehicle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fc = rememberFintechColors()
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = fc.card),
        border = BorderStroke(1.dp, fc.border),
        modifier = modifier
            .fillMaxWidth()
            .testTag("expense_empty_onboarding_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (isHindi) "अपना कैश फ़्लो और वाहन खर्च ट्रैक करें" else "Start tracking cash flow & vehicle costs",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = fc.inkPrimary
            )
            Text(
                text = if (isHindi)
                    "नीचे + बटन से तुरंत खर्च, आय या ट्रांसफर जोड़ें, या वाहन प्रोफ़ाइल जोड़कर ईंधन व माइलेज ट्रैक करें।"
                else
                    "Tap + to add an expense, income, or transfer in seconds—or add a vehicle profile for full mileage & PDF analytics.",
                fontSize = 13.sp,
                color = fc.inkSecondary
            )
            HorizontalDivider(color = fc.border)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onAddTransaction,
                    colors = ButtonDefaults.buttonColors(containerColor = fc.emerald, contentColor = Color.White),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("empty_add_expense_cta")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isHindi) "लेन-देन जोड़ें" else "Add Entry",
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = onAddVehicle,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("empty_add_vehicle_cta")
                ) {
                    Icon(Icons.Rounded.DirectionsCar, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isHindi) "वाहन जोड़ें" else "Add Vehicle",
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
