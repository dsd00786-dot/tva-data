package com.techvehicle.app.ui.components.expense

import android.net.Uri
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.techvehicle.app.data.local.ExpenseBudgetEntity
import com.techvehicle.app.data.local.ExpenseEntity
import com.techvehicle.app.data.local.ExpenseReportEntity
import com.techvehicle.app.data.local.FuelEntryEntity
import com.techvehicle.app.data.local.VehicleEntity
import com.techvehicle.app.data.model.AccountBalanceSummary
import com.techvehicle.app.data.model.BudgetProgressItem
import com.techvehicle.app.data.model.FintechCategoryCatalog
import com.techvehicle.app.data.model.FintechCategoryIconKey
import com.techvehicle.app.data.model.FintechCategorySpec
import com.techvehicle.app.data.model.FintechTransactionType
import com.techvehicle.app.data.model.FuelEntryMetrics
import com.techvehicle.app.data.model.LedgerRecordItem
import com.techvehicle.app.data.model.ManagedFuelType
import com.techvehicle.app.data.model.SmartInsightItem
import com.techvehicle.app.data.model.VehicleComparisonSummary
import com.techvehicle.app.data.model.formatCurrencyDisplay
import com.techvehicle.app.data.model.formatInr
import com.techvehicle.app.data.model.formatQuantity
import com.techvehicle.app.data.model.formatSignedInr
import java.time.YearMonth
import java.util.Locale

@Composable
fun SpendeeAccountsTabContent(
    accounts: List<AccountBalanceSummary>,
    vehicles: List<VehicleEntity>,
    comparisons: List<VehicleComparisonSummary>,
    recentReports: List<ExpenseReportEntity>,
    isHindi: Boolean,
    onQuickTransfer: () -> Unit,
    onSelectAccountFilter: (String) -> Unit,
    onAddVehicle: () -> Unit,
    onSelectVehicleForDashboard: (VehicleEntity) -> Unit,
    onEditVehicle: (VehicleEntity) -> Unit,
    onDeleteVehicle: (VehicleEntity) -> Unit
) {
    val fc = rememberFintechColors()
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = fc.card),
            elevation = CardDefaults.cardElevation(defaultElevation = if (fc.isDark) 0.dp else 1.dp),
            border = if (fc.isDark) BorderStroke(1.dp, fc.border) else null,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("accounts_wallets_card")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isHindi) "वॉलेट और भुगतान खाते" else "Wallets & Payment Accounts",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = fc.inkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isHindi) "खाते के अनुसार शुद्ध कैश फ़्लो" else "Net flow across UPI, Cash, Card & Bank",
                            fontSize = 12.sp,
                            color = fc.inkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    OutlinedButton(
                        onClick = onQuickTransfer,
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier
                            .heightIn(min = 44.dp)
                            .testTag("accounts_quick_transfer_button")
                    ) {
                        Icon(Icons.Rounded.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isHindi) "ट्रांसफर" else "Transfer",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                accounts.forEach { acct ->
                    Surface(
                        color = fc.cardSubtle,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onSelectAccountFilter(acct.accountName) }
                            .testTag("wallet_card_${acct.accountName}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            FintechWalletIconBadge(accountName = acct.accountName, containerSize = 44.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = acct.accountName,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = fc.inkPrimary
                                )
                                Text(
                                    text = "+${formatInr(acct.inflowsInr, false)}  •  -${formatInr(acct.outflowsInr, false)} (${acct.transactionCount})",
                                    fontSize = 12.sp,
                                    color = fc.inkSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = formatSignedInr(acct.netBalanceInr),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = when {
                                    acct.netBalanceInr > 0.005 -> fc.emerald
                                    acct.netBalanceInr < -0.005 -> fc.coral
                                    else -> fc.inkPrimary
                                }
                            )
                        }
                    }
                }
            }
        }

        VehicleProfilesTabSection(
            vehicles = vehicles,
            comparisons = comparisons,
            recentReports = recentReports,
            isHindi = isHindi,
            onAddVehicle = onAddVehicle,
            onSelectForDashboard = onSelectVehicleForDashboard,
            onEditVehicle = onEditVehicle,
            onDeleteVehicle = onDeleteVehicle
        )
    }
}

@Composable
fun SpendeeBudgetsTabContent(
    budgetItems: List<BudgetProgressItem>,
    rawBudgets: List<ExpenseBudgetEntity>,
    isHindi: Boolean,
    onAddBudget: () -> Unit,
    onEditBudget: (ExpenseBudgetEntity) -> Unit,
    onDeleteBudget: (ExpenseBudgetEntity) -> Unit
) {
    val fc = rememberFintechColors()
    val budgetById = remember(rawBudgets) { rawBudgets.associateBy { it.id } }
    val totalLimit = budgetItems.sumOf { it.limitInr }
    val totalSpent = budgetItems.sumOf { it.spentInr }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("budgets_section"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = fc.card),
            elevation = CardDefaults.cardElevation(defaultElevation = if (fc.isDark) 0.dp else 1.dp),
            border = if (fc.isDark) BorderStroke(1.dp, fc.border) else null,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isHindi) "मासिक बजट" else "Monthly Budgets",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = fc.inkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (budgetItems.isEmpty()) {
                                if (isHindi) "ईंधन और रखरखाव की सीमा तय करें" else "Set spending caps by category or total"
                            } else {
                                "${formatInr(totalSpent, false)} / ${formatInr(totalLimit, false)}"
                            },
                            fontSize = 13.sp,
                            color = fc.inkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Button(
                        onClick = onAddBudget,
                        colors = ButtonDefaults.buttonColors(containerColor = fc.emerald, contentColor = Color.White),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("add_budget_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isHindi) "बजट जोड़ें" else "Add Budget",
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                if (budgetItems.isNotEmpty() && totalLimit > 0.0) {
                    val ratio = (totalSpent / totalLimit).toFloat().coerceIn(0f, 1f)
                    val isOver = totalSpent > totalLimit
                    LinearProgressIndicator(
                        progress = { ratio },
                        color = if (isOver) fc.coral else fc.emerald,
                        trackColor = fc.cardSubtle,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(999.dp))
                    )
                }
            }
        }

        if (budgetItems.isEmpty()) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = fc.card),
                border = BorderStroke(1.dp, fc.border),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("empty_budgets_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(fc.emeraldSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccountBalanceWallet,
                            contentDescription = null,
                            tint = fc.emerald,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Text(
                        text = if (isHindi) "अभी कोई बजट सेट नहीं है" else "No budgets configured yet",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = fc.inkPrimary
                    )
                    Text(
                        text = if (isHindi)
                            "ईंधन, सर्विस या कुल मासिक खर्च के लिए बजट सीमा बनाएँ ताकि अधिक खर्च होने पर अलर्ट मिले।"
                        else
                            "Create a Fuel, Service, or All Categories budget to get real-time progress bars and overspend alerts.",
                        fontSize = 13.sp,
                        color = fc.inkSecondary
                    )
                }
            }
        } else {
            budgetItems.forEach { item ->
                val raw = budgetById[item.budgetId]
                val spec = if (item.category.equals("ALL", ignoreCase = true)) {
                    FintechCategorySpec("ALL", "All Categories", "सभी श्रेणियाँ", 0xFF00B87C, FintechCategoryIconKey.OTHER)
                } else {
                    FintechCategoryCatalog.resolveSpec(item.category, FintechTransactionType.EXPENSE)
                }
                val barColor = when {
                    item.isOverBudget -> fc.coral
                    item.progressRatio >= 0.8f -> fc.amber
                    else -> fc.emerald
                }

                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = fc.card),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (fc.isDark) 0.dp else 1.dp),
                    border = if (fc.isDark) BorderStroke(1.dp, fc.border) else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("budget_card_${item.budgetId}")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            FintechCategoryIconBadge(spec = spec, containerSize = 42.dp, iconSize = 20.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isHindi) spec.labelHi else spec.labelEn,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = fc.inkPrimary
                                )
                                Text(
                                    text = "${item.monthKey} • ${formatInr(item.spentInr, false)} / ${formatInr(item.limitInr, false)}",
                                    fontSize = 12.sp,
                                    color = fc.inkSecondary
                                )
                            }
                            Surface(
                                color = if (item.isOverBudget) fc.coralSoft else fc.emeraldSoft,
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    text = if (item.isOverBudget) {
                                        "Over ${formatInr(kotlin.math.abs(item.remainingInr), false)}"
                                    } else {
                                        "Left ${formatInr(item.remainingInr, false)}"
                                    },
                                    color = if (item.isOverBudget) fc.coral else fc.emerald,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }

                        LinearProgressIndicator(
                            progress = { item.progressRatio },
                            color = barColor,
                            trackColor = fc.cardSubtle,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(999.dp))
                        )

                        if (raw != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                IconButton(
                                    onClick = { onEditBudget(raw) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Edit budget", tint = fc.inkSecondary)
                                }
                                IconButton(
                                    onClick = { onDeleteBudget(raw) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete budget", tint = fc.coral)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddEditBudgetDialog(
    initialBudget: ExpenseBudgetEntity?,
    customCategories: List<String>,
    isHindi: Boolean,
    onSave: (ExpenseBudgetEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val fc = rememberFintechColors()
    val currentMonthKey = remember { YearMonth.now().toString() }
    var selectedCategory by rememberSaveable {
        mutableStateOf(initialBudget?.category?.ifBlank { "ALL" } ?: "ALL")
    }
    var limitInput by rememberSaveable {
        mutableStateOf(
            initialBudget?.monthlyLimitInr?.takeIf { it > 0.0 }?.let {
                if (kotlin.math.abs(it - it.toLong()) < 0.01) it.toLong().toString()
                else String.format(Locale.US, "%.2f", it)
            } ?: ""
        )
    }
    var monthScope by rememberSaveable {
        mutableStateOf(initialBudget?.monthKey?.ifBlank { "ALL" } ?: "ALL")
    }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val categories = remember(customCategories) {
        listOf("ALL") + FintechCategoryCatalog.expenseCategories.take(12).map { it.id } + customCategories
    }.distinct()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = fc.card,
            border = BorderStroke(1.dp, fc.border),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .widthIn(max = 520.dp)
                .heightIn(max = 640.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (initialBudget != null) {
                        if (isHindi) "बजट संपादित करें" else "Edit Monthly Budget"
                    } else {
                        if (isHindi) "नया बजट बनाएँ" else "Create Monthly Budget"
                    },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = fc.inkPrimary
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = limitInput,
                        onValueChange = {
                            limitInput = it
                            errorMsg = null
                        },
                        label = { Text(if (isHindi) "मासिक सीमा (₹)" else "Monthly Limit (INR)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("budget_limit_input")
                    )

                    Text(
                        text = if (isHindi) "अवधि" else "Applies To",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = monthScope == "ALL",
                            onClick = { monthScope = "ALL" },
                            label = { Text(if (isHindi) "हर महीने" else "Every Month") }
                        )
                        FilterChip(
                            selected = monthScope == currentMonthKey,
                            onClick = { monthScope = currentMonthKey },
                            label = { Text(currentMonthKey) }
                        )
                    }

                    Text(
                        text = if (isHindi) "श्रेणी चुनें" else "Category",
                        style = MaterialTheme.typography.labelLarge
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        categories.forEach { cat ->
                            val label = if (cat == "ALL") {
                                if (isHindi) "सभी श्रेणियाँ" else "All Categories"
                            } else {
                                val spec = FintechCategoryCatalog.resolveSpec(cat)
                                if (isHindi) spec.labelHi else spec.labelEn
                            }
                            FilterChip(
                                selected = selectedCategory.equals(cat, ignoreCase = true),
                                onClick = { selectedCategory = cat },
                                label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    if (errorMsg != null) {
                        Text(
                            text = errorMsg.orEmpty(),
                            color = fc.coral,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                HorizontalDivider(color = fc.border)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(if (isHindi) "रद्द करें" else "Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val limit = limitInput.trim().toDoubleOrNull()
                            if (limit == null || limit <= 0.0) {
                                errorMsg = if (isHindi) "कृपया 0 से अधिक बजट राशि दर्ज करें।" else "Enter a valid budget limit greater than 0."
                                return@Button
                            }
                            onSave(
                                (initialBudget ?: ExpenseBudgetEntity()).copy(
                                    category = selectedCategory,
                                    monthlyLimitInr = limit,
                                    monthKey = monthScope
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = fc.emerald, contentColor = Color.White),
                        modifier = Modifier.testTag("save_budget_button")
                    ) {
                        Text(if (isHindi) "सहेजें" else "Save Budget")
                    }
                }
            }
        }
    }
}

@Composable
fun SpendeeMorePdfAndSettingsCard(
    expenseReports: List<ExpenseReportEntity>,
    isHindi: Boolean,
    onOpenExportPdf: () -> Unit,
    onThemeClick: (() -> Unit)? = null,
    onSignOut: (() -> Unit)? = null,
    onSignIn: (() -> Unit)? = null
) {
    val fc = rememberFintechColors()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("more_section"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = fc.card),
            elevation = CardDefaults.cardElevation(defaultElevation = if (fc.isDark) 0.dp else 1.dp),
            border = if (fc.isDark) BorderStroke(1.dp, fc.border) else null,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(fc.emeraldSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PictureAsPdf,
                            contentDescription = null,
                            tint = fc.emerald
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isHindi) "4-पेज PDF खर्च रिपोर्ट" else "4-Page PDF Expense Report",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = fc.inkPrimary
                        )
                        Text(
                            text = if (isHindi)
                                "ईंधन लॉग, माइलेज, श्रेणी ग्राफ़ और बिल विवरण डाउनलोड या शेयर करें।"
                            else
                                "Export fuel logs, mileage efficiency, charts, and itemized expense statements.",
                            fontSize = 12.sp,
                            color = fc.inkSecondary
                        )
                    }
                }
                Button(
                    onClick = onOpenExportPdf,
                    colors = ButtonDefaults.buttonColors(containerColor = fc.emerald, contentColor = Color.White),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("open_pdf_export_button")
                ) {
                    Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isHindi) "PDF निर्यात / शेयर करें" else "Export / Share PDF", fontWeight = FontWeight.Bold)
                }

                if (expenseReports.isNotEmpty()) {
                    HorizontalDivider(color = fc.border)
                    Text(
                        text = if (isHindi) "हाल की PDF रिपोर्ट्स" else "Recent Generated Reports",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = fc.inkPrimary
                    )
                    expenseReports.take(3).forEach { report ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${report.vehicleLabel} (${report.startDate}..${report.endDate})",
                                fontSize = 12.sp,
                                color = fc.inkSecondary,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = formatInr(report.totalAmountInr, false),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = fc.inkPrimary
                            )
                        }
                    }
                }
            }
        }

        if (onThemeClick != null || onSignOut != null || onSignIn != null) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = fc.card),
                border = if (fc.isDark) BorderStroke(1.dp, fc.border) else null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (onThemeClick != null) {
                        OutlinedButton(
                            onClick = onThemeClick,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Rounded.Brightness6, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isHindi) "थीम" else "Theme")
                        }
                    }
                    if (onSignOut != null) {
                        OutlinedButton(
                            onClick = onSignOut,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isHindi) "साइन आउट" else "Sign Out")
                        }
                    } else if (onSignIn != null) {
                        OutlinedButton(
                            onClick = onSignIn,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Login, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isHindi) "साइन इन" else "Sign In")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SpendeeNotificationsDialog(
    budgetItems: List<BudgetProgressItem>,
    insights: List<SmartInsightItem>,
    isHindi: Boolean,
    onOpenBudgets: () -> Unit,
    onDismiss: () -> Unit
) {
    val fc = rememberFintechColors()
    val budgetAlerts = remember(budgetItems) {
        budgetItems.filter { it.isOverBudget || it.progressRatio >= 0.8f }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.NotificationsActive,
                contentDescription = null,
                tint = fc.emerald
            )
        },
        title = {
            Text(if (isHindi) "खर्च और बजट सूचनाएँ" else "Spending & Budget Alerts")
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (budgetAlerts.isEmpty() && insights.isEmpty()) {
                    Text(
                        text = if (isHindi) "सब कुछ संतुलित है! अभी कोई चेतावनी नहीं है।" else "Everything looks balanced! No active alerts right now.",
                        fontSize = 13.sp,
                        color = fc.inkSecondary
                    )
                } else {
                    budgetAlerts.forEach { b ->
                        Surface(
                            color = if (b.isOverBudget) fc.coralSoft else fc.amberSoft,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WarningAmber,
                                    contentDescription = null,
                                    tint = if (b.isOverBudget) fc.coral else fc.amber
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (b.category == "ALL") "Overall Budget" else b.category,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = fc.inkPrimary
                                    )
                                    Text(
                                        text = if (b.isOverBudget) {
                                            "Exceeded limit by ${formatInr(kotlin.math.abs(b.remainingInr), false)}"
                                        } else {
                                            "${(b.progressRatio * 100).toInt()}% of ${formatInr(b.limitInr, false)} used"
                                        },
                                        fontSize = 12.sp,
                                        color = fc.inkSecondary
                                    )
                                }
                            }
                        }
                    }

                    insights.take(4).forEach { insight ->
                        Surface(
                            color = fc.cardSubtle,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = if (isHindi) insight.titleHi else insight.title,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = fc.inkPrimary
                                )
                                Text(
                                    text = if (isHindi) insight.detailHi else insight.detail,
                                    fontSize = 12.sp,
                                    color = fc.inkSecondary
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onDismiss()
                    onOpenBudgets()
                },
                colors = ButtonDefaults.buttonColors(containerColor = fc.emerald, contentColor = Color.White)
            ) {
                Text(if (isHindi) "बजट देखें" else "Manage Budgets")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isHindi) "बंद करें" else "Close")
            }
        }
    )
}

@Composable
fun SpendeeTransactionDetailDialog(
    record: LedgerRecordItem,
    isHindi: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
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

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            FintechCategoryIconBadge(
                spec = spec,
                containerSize = 48.dp,
                iconSize = 24.dp,
                isTransfer = txType == FintechTransactionType.TRANSFER
            )
        },
        title = {
            Text(
                text = when (txType) {
                    FintechTransactionType.INCOME -> "+${formatInr(record.amountInr, true)}"
                    FintechTransactionType.TRANSFER -> "⇄ ${formatInr(record.amountInr, true)}"
                    FintechTransactionType.EXPENSE -> "-${formatInr(record.amountInr, true)}"
                },
                fontWeight = FontWeight.ExtraBold,
                color = when (txType) {
                    FintechTransactionType.INCOME -> fc.emerald
                    FintechTransactionType.TRANSFER -> fc.transferBlue
                    FintechTransactionType.EXPENSE -> fc.coral
                }
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DetailPairRow(if (isHindi) "प्रकार" else "Type", if (isHindi) txType.labelHi else txType.labelEn)
                DetailPairRow(if (isHindi) "श्रेणी" else "Category", if (isHindi) spec.labelHi else spec.labelEn)
                DetailPairRow(if (isHindi) "तिथि" else "Date", record.date)
                if (record.vehicleName.isNotBlank()) {
                    DetailPairRow(if (isHindi) "वाहन" else "Vehicle", record.vehicleName)
                }

                when (record) {
                    is LedgerRecordItem.FuelRecord -> {
                        val e = record.entry
                        DetailPairRow("Account", e.paymentMethod.ifBlank { "UPI" })
                        DetailPairRow("Fuel Type", ManagedFuelType.fromId(e.fuelType).labelEn)
                        DetailPairRow("Quantity", "${formatQuantity(e.quantity)} ${e.unit}")
                        DetailPairRow("Price / ${e.unit}", formatInr(e.pricePerUnit))
                        e.odometerKm?.let { DetailPairRow("Odometer", "${formatQuantity(it)} KM") }
                        e.engineHours?.let { DetailPairRow("Engine Hours", "${formatQuantity(it)} Hrs") }
                        record.computedMileage?.let { DetailPairRow("Mileage", it) }
                        if (e.stationName.isNotBlank()) DetailPairRow("Station", e.stationName)
                        if (e.notes.isNotBlank()) DetailPairRow("Notes", e.notes)
                    }
                    is LedgerRecordItem.ExpenseRecord -> {
                        val ex = record.expense
                        if (ex.isTransferTransaction) {
                            DetailPairRow("From", ex.accountName.ifBlank { "UPI" })
                            DetailPairRow("To", ex.toAccountName.ifBlank { "Bank" })
                        } else {
                            DetailPairRow("Account", ex.accountName.ifBlank { ex.paymentMethod.ifBlank { "UPI" } })
                        }
                        if (!ex.currencyCode.equals("INR", ignoreCase = true)) {
                            DetailPairRow("Currency", "${ex.currencyCode} (${formatCurrencyDisplay(ex.effectiveAmountInr, "INR")})")
                        }
                        if (ex.title.isNotBlank()) DetailPairRow("Description", ex.title)
                        if (ex.tags.isNotEmpty()) DetailPairRow("Tags", ex.tags.joinToString(", "))
                        if (ex.vendor.isNotBlank()) DetailPairRow("Vendor", ex.vendor)
                        if (ex.invoiceNumber.isNotBlank()) DetailPairRow("Invoice No.", ex.invoiceNumber)
                        if (ex.notes.isNotBlank()) DetailPairRow("Notes", ex.notes)
                    }
                }

                if (record.receiptUri.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Receipt Image", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = fc.inkSecondary)
                    AsyncImage(
                        model = Uri.parse(record.receiptUri),
                        contentDescription = "Attached receipt image",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onEdit,
                colors = ButtonDefaults.buttonColors(containerColor = fc.emerald, contentColor = Color.White),
                modifier = Modifier.testTag("detail_modal_edit_button")
            ) {
                Text(if (isHindi) "संपादित करें" else "Edit")
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(onClick = onDelete, modifier = Modifier.testTag("detail_modal_delete_button")) {
                    Text(if (isHindi) "हटाएँ" else "Delete", color = fc.coral)
                }
                TextButton(onClick = onDismiss) {
                    Text(if (isHindi) "बंद करें" else "Close")
                }
            }
        }
    )
}

@Composable
private fun DetailPairRow(label: String, value: String) {
    val fc = rememberFintechColors()
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = fc.inkSecondary,
            modifier = Modifier.width(100.dp)
        )
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
            Text(
                text = value,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = fc.inkPrimary
            )
        }
    }
}
