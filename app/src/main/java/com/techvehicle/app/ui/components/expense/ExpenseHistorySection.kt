package com.techvehicle.app.ui.components.expense

import android.net.Uri
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.techvehicle.app.data.analytics.ExpenseAnalyticsEngine
import com.techvehicle.app.data.local.ExpenseEntity
import com.techvehicle.app.data.local.FuelEntryEntity
import com.techvehicle.app.data.local.VehicleEntity
import com.techvehicle.app.data.model.ExpenseCategory
import com.techvehicle.app.data.model.ExpenseSortOption
import com.techvehicle.app.data.model.LedgerRecordItem
import com.techvehicle.app.data.model.ManagedFuelType
import com.techvehicle.app.data.model.StatementPeriodTab
import com.techvehicle.app.data.model.formatInr
import com.techvehicle.app.data.model.formatQuantity
import com.techvehicle.app.ui.theme.LocalTvaColors
import java.time.LocalDate

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExpenseHistorySection(
    vehicles: List<VehicleEntity>,
    filteredFuelEntries: List<FuelEntryEntity>,
    filteredExpenses: List<ExpenseEntity>,
    allMetricsMap: Map<String, com.techvehicle.app.data.model.FuelEntryMetrics>,
    isHindi: Boolean,
    onEditFuel: (FuelEntryEntity) -> Unit,
    onDeleteFuel: (FuelEntryEntity) -> Unit,
    onEditExpense: (ExpenseEntity) -> Unit,
    onDeleteExpense: (ExpenseEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val tvaColors = LocalTvaColors.current
    var periodTab by rememberSaveable { mutableStateOf(StatementPeriodTab.MONTHLY) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var vehicleFilterId by rememberSaveable { mutableStateOf<String?>(null) }
    var categoryFilter by rememberSaveable { mutableStateOf("ALL") }
    var sortOption by rememberSaveable { mutableStateOf(ExpenseSortOption.DATE_DESC) }
    var customStartDate by rememberSaveable { mutableStateOf(LocalDate.now().withDayOfMonth(1).toString()) }
    var customEndDate by rememberSaveable { mutableStateOf(LocalDate.now().toString()) }
    var selectedDetailItem by remember { mutableStateOf<LedgerRecordItem?>(null) }

    // Apply statement-level period narrowing when Custom or Daily/Weekly tab is chosen
    val periodScopedFuel = remember(filteredFuelEntries, periodTab, customStartDate, customEndDate) {
        if (periodTab == StatementPeriodTab.CUSTOM) {
            val start = ExpenseAnalyticsEngine.parseLocalDateOrNull(customStartDate)
            val end = ExpenseAnalyticsEngine.parseLocalDateOrNull(customEndDate)
            filteredFuelEntries.filter { f ->
                val d = ExpenseAnalyticsEngine.parseLocalDateOrNull(f.date) ?: return@filter true
                (start == null || !d.isBefore(start)) && (end == null || !d.isAfter(end))
            }
        } else {
            filteredFuelEntries
        }
    }

    val periodScopedExpenses = remember(filteredExpenses, periodTab, customStartDate, customEndDate) {
        if (periodTab == StatementPeriodTab.CUSTOM) {
            val start = ExpenseAnalyticsEngine.parseLocalDateOrNull(customStartDate)
            val end = ExpenseAnalyticsEngine.parseLocalDateOrNull(customEndDate)
            filteredExpenses.filter { e ->
                val d = ExpenseAnalyticsEngine.parseLocalDateOrNull(e.date) ?: return@filter true
                (start == null || !d.isBefore(start)) && (end == null || !d.isAfter(end))
            }
        } else {
            filteredExpenses
        }
    }

    val records = remember(
        periodScopedFuel,
        periodScopedExpenses,
        allMetricsMap,
        searchQuery,
        vehicleFilterId,
        categoryFilter,
        sortOption
    ) {
        ExpenseAnalyticsEngine.buildStatementRecords(
            fuelEntries = periodScopedFuel,
            expenses = periodScopedExpenses,
            metricsMap = allMetricsMap,
            searchQuery = searchQuery,
            vehicleIdFilter = vehicleFilterId,
            categoryFilter = categoryFilter,
            sortOption = sortOption
        )
    }

    val totals = remember(records, periodTab) {
        ExpenseAnalyticsEngine.computeStatementTotals(records, periodTab)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("expense_history_section"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Statement Period Grouping Tabs
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            StatementPeriodTab.entries.forEachIndexed { idx, tab ->
                SegmentedButton(
                    selected = periodTab == tab,
                    onClick = { periodTab = tab },
                    shape = SegmentedButtonDefaults.itemShape(index = idx, count = StatementPeriodTab.entries.size),
                    modifier = Modifier.testTag("statement_tab_${tab.name}")
                ) {
                    Text(
                        text = if (isHindi) tab.labelHi else tab.labelEn,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (periodTab == StatementPeriodTab.CUSTOM) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = customStartDate,
                    onValueChange = { customStartDate = it },
                    label = { Text("From (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = customEndDate,
                    onValueChange = { customEndDate = it },
                    label = { Text("To (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = {
                Text(
                    if (isHindi) "ईंधन, वाहन, दुकान, श्रेणी या नोट से खोजें..."
                    else "Search by station, vendor, category, invoice, or vehicle..."
                )
            },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Rounded.Clear, contentDescription = "Clear history search")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("history_search_input")
        )

        // Vehicle Filter Row (if multiple vehicles exist)
        if (vehicles.isNotEmpty()) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    FilterChip(
                        selected = vehicleFilterId == null,
                        onClick = { vehicleFilterId = null },
                        label = { Text(if (isHindi) "सभी वाहन" else "All Vehicles", style = MaterialTheme.typography.labelSmall) }
                    )
                }
                items(vehicles, key = { it.id }) { v ->
                    FilterChip(
                        selected = vehicleFilterId == v.id,
                        onClick = { vehicleFilterId = if (vehicleFilterId == v.id) null else v.id },
                        label = { Text(v.name, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }
        }

        // Category Filter Chips
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            item {
                FilterChip(
                    selected = categoryFilter == "ALL",
                    onClick = { categoryFilter = "ALL" },
                    label = { Text(if (isHindi) "सभी श्रेणियाँ" else "All Categories", style = MaterialTheme.typography.labelSmall) }
                )
            }
            items(ExpenseCategory.entries, key = { it.name }) { cat ->
                FilterChip(
                    selected = categoryFilter.equals(cat.labelEn, ignoreCase = true),
                    onClick = {
                        categoryFilter = if (categoryFilter.equals(cat.labelEn, ignoreCase = true)) "ALL" else cat.labelEn
                    },
                    label = { Text(if (isHindi) cat.labelHi else cat.labelEn, style = MaterialTheme.typography.labelSmall) }
                )
            }
        }

        // Sort Chips
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ExpenseSortOption.entries.forEach { option ->
                FilterChip(
                    selected = sortOption == option,
                    onClick = { sortOption = option },
                    label = { Text(if (isHindi) option.labelHi else option.labelEn, style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.testTag("history_sort_${option.name}")
                )
            }
        }

        // Statement Totals Summary Card
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("statement_totals_card")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isHindi) "विवरण सारांश (${totals.totalCount} प्रविष्टियाँ)"
                        else "Statement Totals (${totals.totalCount} records)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = formatInr(totals.grandTotalInr),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = tvaColors.infoBlueSoft,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                            Text("Fuel Total", style = MaterialTheme.typography.labelSmall, color = tvaColors.infoBlue)
                            Text(
                                text = formatInr(totals.fuelTotalInr),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = tvaColors.infoBlue
                            )
                        }
                    }
                    Surface(
                        color = tvaColors.accentAmberSoft,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                            Text("Non-Fuel Total", style = MaterialTheme.typography.labelSmall, color = tvaColors.warning)
                            Text(
                                text = formatInr(totals.nonFuelTotalInr),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = tvaColors.warning
                            )
                        }
                    }
                }

                if (totals.groupedTotals.isNotEmpty()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    totals.groupedTotals.take(6).forEach { (periodLabel, sum) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = periodLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = formatInr(sum),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        // Statement Record List
        if (records.isEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ReceiptLong,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(32.dp)
                    )
                    Text(
                        text = if (isHindi) "कोई ईंधन या खर्च रिकॉर्ड नहीं मिला" else "No matching fuel or expense records",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isHindi) "नया ईंधन या खर्च जोड़ें या फ़िल्टर बदलें।" else "Log fuel refills or expenses above, or clear active filters.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            records.forEach { record ->
                LedgerRecordCard(
                    record = record,
                    onClick = { selectedDetailItem = record },
                    onEdit = {
                        when (record) {
                            is LedgerRecordItem.FuelRecord -> onEditFuel(record.entry)
                            is LedgerRecordItem.ExpenseRecord -> onEditExpense(record.expense)
                        }
                    },
                    onDelete = {
                        when (record) {
                            is LedgerRecordItem.FuelRecord -> onDeleteFuel(record.entry)
                            is LedgerRecordItem.ExpenseRecord -> onDeleteExpense(record.expense)
                        }
                    }
                )
            }
        }
    }

    selectedDetailItem?.let { detailItem ->
        RecordDetailModalDialog(
            record = detailItem,
            isHindi = isHindi,
            onEdit = {
                selectedDetailItem = null
                when (detailItem) {
                    is LedgerRecordItem.FuelRecord -> onEditFuel(detailItem.entry)
                    is LedgerRecordItem.ExpenseRecord -> onEditExpense(detailItem.expense)
                }
            },
            onDelete = {
                selectedDetailItem = null
                when (detailItem) {
                    is LedgerRecordItem.FuelRecord -> onDeleteFuel(detailItem.entry)
                    is LedgerRecordItem.ExpenseRecord -> onDeleteExpense(detailItem.expense)
                }
            },
            onDismiss = { selectedDetailItem = null }
        )
    }
}

@Composable
private fun LedgerRecordCard(
    record: LedgerRecordItem,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val tvaColors = LocalTvaColors.current
    val badgeBg = if (record.isFuel) tvaColors.infoBlueSoft else tvaColors.accentAmberSoft
    val badgeFg = if (record.isFuel) tvaColors.infoBlue else tvaColors.warning

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("history_record_${record.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(color = badgeBg, shape = RoundedCornerShape(6.dp)) {
                        Text(
                            text = record.category,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = badgeFg,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = record.date,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (record.receiptUri.isNotBlank()) {
                        Icon(
                            imageVector = Icons.Rounded.ReceiptLong,
                            contentDescription = "Receipt attached",
                            tint = tvaColors.success,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                Text(
                    text = formatInr(record.amountInr),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Text(
                text = record.description,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = buildString {
                            append(record.vehicleName)
                            if (record.paymentMethod.isNotBlank()) append(" • ${record.paymentMethod}")
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (record is LedgerRecordItem.FuelRecord) {
                        val metricsText = buildList {
                            record.entry.odometerKm?.let { add("${formatQuantity(it)} KM") }
                            record.entry.engineHours?.let { add("${formatQuantity(it)} Hrs") }
                            record.computedMileage?.let { add("Mileage: $it") }
                        }.joinToString(" • ")
                        if (metricsText.isNotEmpty()) {
                            Text(
                                text = metricsText,
                                style = MaterialTheme.typography.labelSmall,
                                color = tvaColors.success,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Row {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("edit_record_${record.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Edit record",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("delete_record_${record.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = "Delete record",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RecordDetailModalDialog(
    record: LedgerRecordItem,
    isHindi: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = if (record.isFuel) Icons.Rounded.LocalGasStation else Icons.Rounded.ReceiptLong,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = { Text(if (isHindi) "प्रविष्टि विवरण" else "Record Details") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DetailFieldRow("Vehicle", record.vehicleName)
                DetailFieldRow("Category", record.category)
                DetailFieldRow("Date", record.date)
                DetailFieldRow("Amount", formatInr(record.amountInr))
                DetailFieldRow("Payment", record.paymentMethod.ifBlank { "—" })

                when (record) {
                    is LedgerRecordItem.FuelRecord -> {
                        val e = record.entry
                        DetailFieldRow("Fuel Type", ManagedFuelType.fromId(e.fuelType).labelEn)
                        DetailFieldRow("Quantity", "${formatQuantity(e.quantity)} ${e.unit}")
                        DetailFieldRow("Price / ${e.unit}", formatInr(e.pricePerUnit))
                        DetailFieldRow("Tank Fill", if (e.isFullTank) "Full Tank / 100%" else "Partial Refill")
                        e.odometerKm?.let { DetailFieldRow("Odometer", "${formatQuantity(it)} KM") }
                        e.engineHours?.let { DetailFieldRow("Engine Hours", "${formatQuantity(it)} Hrs") }
                        record.computedMileage?.let { DetailFieldRow("Mileage", it) }
                        if (e.stationName.isNotBlank()) DetailFieldRow("Station", e.stationName)
                        if (e.notes.isNotBlank()) DetailFieldRow("Notes", e.notes)
                    }
                    is LedgerRecordItem.ExpenseRecord -> {
                        val ex = record.expense
                        DetailFieldRow("Description", ex.title)
                        if (ex.vendor.isNotBlank()) DetailFieldRow("Vendor", ex.vendor)
                        if (ex.invoiceNumber.isNotBlank()) DetailFieldRow("Invoice No.", ex.invoiceNumber)
                        if (ex.notes.isNotBlank()) DetailFieldRow("Remarks", ex.notes)
                    }
                }

                if (record.receiptUri.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Receipt Image", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    AsyncImage(
                        model = Uri.parse(record.receiptUri),
                        contentDescription = "Attached receipt photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = onEdit, modifier = Modifier.testTag("detail_modal_edit_button")) {
                Text(if (isHindi) "संपादित करें" else "Edit")
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(onClick = onDelete, modifier = Modifier.testTag("detail_modal_delete_button")) {
                    Text(if (isHindi) "हटाएँ" else "Delete", color = MaterialTheme.colorScheme.error)
                }
                TextButton(onClick = onDismiss) {
                    Text(if (isHindi) "बंद करें" else "Close")
                }
            }
        }
    )
}

@Composable
private fun DetailFieldRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(108.dp)
        )
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
