package com.techvehicle.app.ui.screens

import com.techvehicle.app.ui.components.expense.CarMileageAndCostTrackerCard
import com.techvehicle.app.ui.components.expense.TireRotationReminderCard

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.techvehicle.app.R
import com.techvehicle.app.data.analytics.ExpenseAnalyticsEngine
import com.techvehicle.app.data.export.ExpensePdfGenerator
import com.techvehicle.app.data.export.PdfActionOutcome
import com.techvehicle.app.data.local.ExpenseBudgetEntity
import com.techvehicle.app.data.local.ExpenseEntity
import com.techvehicle.app.data.local.ExpenseReportEntity
import com.techvehicle.app.data.local.FuelEntryEntity
import com.techvehicle.app.data.local.VehicleEntity
import com.techvehicle.app.data.model.ExpenseDateFilterPreset
import com.techvehicle.app.data.model.FintechTransactionType
import com.techvehicle.app.data.model.InsightTone
import com.techvehicle.app.data.model.LedgerRecordItem
import com.techvehicle.app.data.model.PdfReportConfig
import com.techvehicle.app.ui.components.expense.AddEditBudgetDialog
import com.techvehicle.app.ui.components.expense.CashFlowSummaryHeroCard
import com.techvehicle.app.ui.components.expense.ConfirmDeleteDialog
import com.techvehicle.app.ui.components.expense.DailyFuelExpenseChartCard
import com.techvehicle.app.ui.components.expense.DailyVsMonthlyTrendChartCard
import com.techvehicle.app.ui.components.expense.ExpenseHistorySection
import com.techvehicle.app.ui.components.expense.ExpenseKpiGridSection
import com.techvehicle.app.ui.components.expense.ExpensesDonutOverviewCard
import com.techvehicle.app.ui.components.expense.FuelConsumptionChartCard
import com.techvehicle.app.ui.components.expense.FuelEntryFormDialog
import com.techvehicle.app.ui.components.expense.MileagePerformanceChartCard
import com.techvehicle.app.ui.components.expense.MonthlyCashFlowBarChartCard
import com.techvehicle.app.ui.components.expense.MonthlyExpenseComparisonChartCard
import com.techvehicle.app.ui.components.expense.OverviewCashFlowCard
import com.techvehicle.app.ui.components.expense.PdfExportConfigDialog
import com.techvehicle.app.ui.components.expense.SmartInsightsSection
import com.techvehicle.app.ui.components.expense.SpendeeAccountsTabContent
import com.techvehicle.app.ui.components.expense.SpendeeAddTransactionSheet
import com.techvehicle.app.ui.components.expense.SpendeeBudgetsTabContent
import com.techvehicle.app.ui.components.expense.SpendeeDateGroupHeader
import com.techvehicle.app.ui.components.expense.SpendeeEmptyFeedCard
import com.techvehicle.app.ui.components.expense.SpendeeMorePdfAndSettingsCard
import com.techvehicle.app.ui.components.expense.SpendeeNotificationsDialog
import com.techvehicle.app.ui.components.expense.SpendeeSearchAndFilterPanel
import com.techvehicle.app.ui.components.expense.SpendeeTransactionDetailDialog
import com.techvehicle.app.ui.components.expense.SpendeeTransactionRowCard
import com.techvehicle.app.ui.components.expense.VehicleComparisonSection
import com.techvehicle.app.ui.components.expense.VehicleProfileFormDialog
import com.techvehicle.app.ui.components.expense.rememberFintechColors
import com.techvehicle.app.ui.components.liquidGlassSurface
import com.techvehicle.app.ui.theme.LocalIsDarkTheme
import com.techvehicle.app.ui.theme.LocalLanguageController
import com.techvehicle.app.ui.theme.SupportedLanguage
import com.techvehicle.app.ui.theme.TvaAmber400
import com.techvehicle.app.ui.theme.TvaBlue600
import com.techvehicle.app.ui.theme.TvaCyanLight
import com.techvehicle.app.ui.theme.TvaSlate500
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

enum class ExpenseManagerTab(
    val labelEn: String,
    val labelHi: String,
    val icon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("Home", "होम", Icons.Rounded.Home, Icons.Outlined.Home),
    ACCOUNTS("Accounts", "खाते", Icons.Rounded.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet),
    OVERVIEW("Overview", "सारांश", Icons.Rounded.PieChart, Icons.Outlined.PieChart),
    BUDGETS("Budgets", "बजट", Icons.Rounded.Savings, Icons.Outlined.Savings),
    MORE("More", "अधिक", Icons.Rounded.GridView, Icons.Outlined.GridView)
}

private sealed interface PendingDeleteAction {
    data class VehicleDelete(val vehicle: VehicleEntity) : PendingDeleteAction
    data class FuelDelete(val entry: FuelEntryEntity) : PendingDeleteAction
    data class ExpenseDelete(val expense: ExpenseEntity) : PendingDeleteAction
    data class BudgetDelete(val budget: ExpenseBudgetEntity) : PendingDeleteAction
}

@Composable
fun VehicleExpenseManagerScreen(
    vehicles: List<VehicleEntity>,
    fuelEntries: List<FuelEntryEntity>,
    expenses: List<ExpenseEntity>,
    expenseReports: List<ExpenseReportEntity>,
    onSaveVehicle: (VehicleEntity) -> Unit,
    onDeleteVehicle: (String) -> Unit,
    onSaveFuelEntry: (FuelEntryEntity) -> Unit,
    onDeleteFuelEntry: (String) -> Unit,
    onSaveExpense: (ExpenseEntity) -> Unit,
    onDeleteExpense: (String) -> Unit,
    onRecordGeneratedReport: (ExpenseReportEntity) -> Unit,
    onBack: () -> Unit,
    onThemeClick: (() -> Unit)? = null,
    onSignOut: (() -> Unit)? = null,
    onSignIn: (() -> Unit)? = null,
    expenseBudgets: List<ExpenseBudgetEntity> = emptyList(),
    customCategories: List<String> = emptyList(),
    onSaveBudget: (ExpenseBudgetEntity) -> Unit = {},
    onDeleteBudget: (String) -> Unit = {},
    onAddCustomCategory: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val isHindi = LocalLanguageController.current.currentLanguage == SupportedLanguage.HINDI
    val fc = rememberFintechColors()

    var activeTab by rememberSaveable { mutableStateOf(ExpenseManagerTab.HOME) }
    var selectedVehicleId by rememberSaveable { mutableStateOf<String?>(null) }
    var datePreset by rememberSaveable { mutableStateOf(ExpenseDateFilterPreset.THIS_MONTH) }
    var customStartDate by rememberSaveable { mutableStateOf(LocalDate.now().withDayOfMonth(1).toString()) }
    var customEndDate by rememberSaveable { mutableStateOf(LocalDate.now().toString()) }
    var selectedConsumptionUnit by rememberSaveable { mutableStateOf<String?>(null) }

    // Home feed Search / Filter state
    var showSearchPanel by rememberSaveable { mutableStateOf(false) }
    var showFilterPanel by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedTypeFilter by rememberSaveable { mutableStateOf<FintechTransactionType?>(null) }
    var selectedAccountFilter by rememberSaveable { mutableStateOf<String?>(null) }

    // Modal & Dialog states
    var showAddTxSheet by remember { mutableStateOf(false) }
    var initialTxSheetType by remember { mutableStateOf(FintechTransactionType.EXPENSE) }
    var editingExpense by remember { mutableStateOf<ExpenseEntity?>(null) }
    var showVehicleDialog by remember { mutableStateOf(false) }
    var editingVehicle by remember { mutableStateOf<VehicleEntity?>(null) }
    var showFuelDialog by remember { mutableStateOf(false) }
    var editingFuel by remember { mutableStateOf<FuelEntryEntity?>(null) }
    var showBudgetDialog by remember { mutableStateOf(false) }
    var editingBudget by remember { mutableStateOf<ExpenseBudgetEntity?>(null) }
    var showPdfDialog by remember { mutableStateOf(false) }
    var isGeneratingPdf by remember { mutableStateOf(false) }
    var showNotificationsDialog by remember { mutableStateOf(false) }
    var detailRecordItem by remember { mutableStateOf<LedgerRecordItem?>(null) }
    var pendingDelete by remember { mutableStateOf<PendingDeleteAction?>(null) }

    BackHandler(enabled = activeTab != ExpenseManagerTab.HOME) {
        activeTab = ExpenseManagerTab.HOME
    }

    val selectedVehicle = remember(vehicles.size, vehicles, selectedVehicleId) {
        selectedVehicleId?.let { vid -> vehicles.firstOrNull { it.id == vid } }
    }
    val dateWindow = remember(datePreset, customStartDate, customEndDate) {
        ExpenseAnalyticsEngine.resolveDateWindow(datePreset, customStartDate, customEndDate)
    }

    val vehiclesList = vehicles.toList()
    val fuelList = fuelEntries.toList()
    val expensesList = expenses.toList()

    val filteredFuel = remember(fuelList, selectedVehicle, dateWindow) {
        ExpenseAnalyticsEngine.filterFuelEntries(fuelList, selectedVehicle?.id, dateWindow)
    }
    val filteredExpensesAllTypes = remember(expensesList, selectedVehicle, dateWindow) {
        ExpenseAnalyticsEngine.filterExpenses(expensesList, selectedVehicle, dateWindow)
    }
    val filteredExpensesOnly = remember(filteredExpensesAllTypes) {
        filteredExpensesAllTypes.filter { it.isExpenseTransaction }
    }

    val allMetricsMap = remember(fuelList) {
        ExpenseAnalyticsEngine.computeAllMetricsMap(fuelList)
    }

    val scopedAllFuel = remember(fuelList, selectedVehicle) {
        if (selectedVehicle == null) fuelList else fuelList.filter { it.vehicleId == selectedVehicle.id }
    }
    val scopedAllExpenses = remember(expensesList, selectedVehicle) {
        val allWindow = ExpenseAnalyticsEngine.resolveDateWindow(ExpenseDateFilterPreset.ALL_TIME)
        ExpenseAnalyticsEngine.filterExpenses(expensesList, selectedVehicle, allWindow)
    }

    val cashFlowSummary = remember(filteredFuel, filteredExpensesAllTypes, dateWindow, scopedAllFuel, scopedAllExpenses) {
        ExpenseAnalyticsEngine.computeCashFlowSummary(
            filteredFuelEntries = filteredFuel,
            filteredExpenses = filteredExpensesAllTypes,
            window = dateWindow,
            scopedAllFuel = scopedAllFuel,
            scopedAllExpenses = scopedAllExpenses
        )
    }
    val monthlyCashFlowSeries = remember(scopedAllFuel, scopedAllExpenses) {
        ExpenseAnalyticsEngine.buildMonthlyCashFlowSeries(scopedAllFuel, scopedAllExpenses)
    }

    val homeFeedRecords = remember(
        filteredFuel,
        filteredExpensesAllTypes,
        allMetricsMap,
        searchQuery,
        selectedTypeFilter,
        selectedAccountFilter
    ) {
        val baseRecords = ExpenseAnalyticsEngine.buildStatementRecords(
            fuelEntries = filteredFuel,
            expenses = filteredExpensesAllTypes,
            metricsMap = allMetricsMap,
            searchQuery = ""
        )
        val q = searchQuery.trim()
        baseRecords.filter { item ->
            val exp = (item as? LedgerRecordItem.ExpenseRecord)?.expense
            val itemType = when {
                item is LedgerRecordItem.FuelRecord -> FintechTransactionType.EXPENSE
                exp?.isIncomeTransaction == true -> FintechTransactionType.INCOME
                exp?.isTransferTransaction == true -> FintechTransactionType.TRANSFER
                else -> FintechTransactionType.EXPENSE
            }
            val matchesType = selectedTypeFilter == null || itemType == selectedTypeFilter
            val matchesAccount = selectedAccountFilter == null || when (item) {
                is LedgerRecordItem.FuelRecord -> item.entry.paymentMethod.equals(selectedAccountFilter, ignoreCase = true)
                is LedgerRecordItem.ExpenseRecord -> {
                    val fromAcct = item.expense.accountName.ifBlank { item.expense.paymentMethod }
                    fromAcct.equals(selectedAccountFilter, ignoreCase = true) ||
                        item.expense.toAccountName.equals(selectedAccountFilter, ignoreCase = true)
                }
            }
            val matchesQuery = q.isEmpty() ||
                item.description.contains(q, ignoreCase = true) ||
                item.category.contains(q, ignoreCase = true) ||
                item.vehicleName.contains(q, ignoreCase = true) ||
                item.paymentMethod.contains(q, ignoreCase = true) ||
                (exp != null && (
                    exp.notes.contains(q, ignoreCase = true) ||
                        exp.accountName.contains(q, ignoreCase = true) ||
                        exp.toAccountName.contains(q, ignoreCase = true) ||
                        exp.tags.any { tag -> tag.contains(q, ignoreCase = true) }
                    ))
            matchesType && matchesAccount && matchesQuery
        }
    }

    val homeGroupedFeed = remember(homeFeedRecords, isHindi) {
        ExpenseAnalyticsEngine.buildDateGroupedTransactions(
            records = homeFeedRecords,
            isHindi = isHindi
        )
    }

    val kpis = remember(selectedVehicle, vehiclesList, filteredFuel, filteredExpensesOnly, dateWindow) {
        ExpenseAnalyticsEngine.computeDashboardKpis(
            selectedVehicle = selectedVehicle,
            allVehicles = vehiclesList,
            filteredFuelEntries = filteredFuel,
            filteredExpenses = filteredExpensesOnly,
            window = dateWindow
        )
    }

    val dailyFuelSeries = remember(filteredFuel) {
        ExpenseAnalyticsEngine.buildDailyFuelExpenseSeries(filteredFuel)
    }
    val monthlyComparisonSeries = remember(scopedAllFuel, scopedAllExpenses) {
        ExpenseAnalyticsEngine.buildMonthlyComparisonSeries(scopedAllFuel, scopedAllExpenses)
    }
    val availableConsumptionUnits = remember(filteredFuel) {
        filteredFuel.map { it.unit }.distinct().ifEmpty { listOf("L") }
    }
    val (activeConsumptionUnit, fuelConsumptionSeries) = remember(filteredFuel, selectedConsumptionUnit) {
        ExpenseAnalyticsEngine.buildFuelConsumptionSeries(filteredFuel, selectedConsumptionUnit)
    }
    val (mileageUnitLabel, mileagePerformanceSeries) = remember(filteredFuel, scopedAllFuel) {
        ExpenseAnalyticsEngine.buildMileagePerformanceSeries(filteredFuel, scopedAllFuel)
    }
    val categoryDistribution = remember(filteredFuel, filteredExpensesOnly) {
        ExpenseAnalyticsEngine.buildCategoryDistribution(filteredFuel, filteredExpensesOnly)
    }
    val dailyTrend = remember(filteredFuel, filteredExpensesOnly) {
        ExpenseAnalyticsEngine.buildDailyTrendSeries(filteredFuel, filteredExpensesOnly)
    }
    val monthlyTrend = remember(scopedAllFuel, scopedAllExpenses) {
        ExpenseAnalyticsEngine.buildMonthlyTrendSeries(scopedAllFuel, scopedAllExpenses)
    }
    val smartInsights = remember(selectedVehicle, vehiclesList, fuelList, expensesList, filteredFuel, filteredExpensesOnly) {
        ExpenseAnalyticsEngine.generateSmartInsights(
            selectedVehicle = selectedVehicle,
            allVehicles = vehiclesList,
            allFuelEntries = fuelList,
            allExpenses = expensesList.filter { it.isExpenseTransaction },
            filteredFuelEntries = filteredFuel,
            filteredExpenses = filteredExpensesOnly
        )
    }
    val vehicleComparisons = remember(vehiclesList, filteredFuel, filteredExpensesOnly) {
        ExpenseAnalyticsEngine.computeVehicleComparisons(vehiclesList, filteredFuel, filteredExpensesOnly)
    }
    val accountBalances = remember(fuelList, expensesList) {
        ExpenseAnalyticsEngine.computeAccountBalances(fuelList, expensesList)
    }
    val budgetsList = expenseBudgets.toList()
    val budgetProgressItems = remember(budgetsList, fuelList, expensesList) {
        ExpenseAnalyticsEngine.computeBudgetProgress(budgetsList, fuelList, expensesList)
    }
    val hasAlertBadge = remember(budgetProgressItems, smartInsights) {
        budgetProgressItems.any { it.isOverBudget || it.progressRatio >= 0.8f } ||
            smartInsights.any { it.tone == InsightTone.WARNING }
    }

    fun openAddFuelOrPromptVehicle() {
        if (vehicles.isEmpty()) {
            editingVehicle = null
            showVehicleDialog = true
            scope.launch {
                snackbarHostState.showSnackbar(
                    if (isHindi) "ईंधन लॉग जोड़ने से पहले कम से कम एक वाहन जोड़ें।"
                    else "Add a vehicle profile first before logging detailed fuel."
                )
            }
        } else {
            editingFuel = null
            showFuelDialog = true
        }
    }

    fun triggerPdfAction(config: PdfReportConfig, shareAfterGenerate: Boolean) {
        if (isGeneratingPdf) return
        isGeneratingPdf = true
        scope.launch {
            val generationResult = withContext(Dispatchers.IO) {
                ExpensePdfGenerator.generateExpenseReportPdf(
                    context = context,
                    config = config,
                    vehicles = vehicles,
                    allFuelEntries = fuelEntries,
                    allExpenses = expenses
                )
            }
            isGeneratingPdf = false
            generationResult.onSuccess { generated ->
                showPdfDialog = false
                val vehicleTitle = config.vehicleId?.let { id ->
                    vehicles.firstOrNull { it.id == id }?.name
                } ?: "All Vehicles"
                onRecordGeneratedReport(
                    ExpenseReportEntity(
                        id = "",
                        userId = "",
                        vehicleId = config.vehicleId ?: "ALL",
                        vehicleLabel = vehicleTitle,
                        periodType = config.periodType.name,
                        startDate = config.startDate,
                        endDate = config.endDate,
                        totalAmountInr = generated.totalExpenditureInr,
                        fuelCount = generated.fuelCount,
                        expenseCount = generated.expenseCount,
                        fileName = generated.fileName
                    )
                )
                val outcome = if (shareAfterGenerate) {
                    ExpensePdfGenerator.sharePdfViaAndroidSheet(context, generated)
                } else {
                    withContext(Dispatchers.IO) {
                        ExpensePdfGenerator.savePdfToDownloads(context, generated)
                    }
                }
                val msg = when (outcome) {
                    is PdfActionOutcome.Success -> outcome.message
                    is PdfActionOutcome.Error -> outcome.message
                }
                snackbarHostState.showSnackbar(msg)
            }.onFailure { err ->
                snackbarHostState.showSnackbar(err.localizedMessage ?: "Failed to generate PDF report.")
            }
        }
    }

    val listState = rememberLazyListState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clipToBounds()
    ) {
        Scaffold(
            containerColor = fc.canvas,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                SpendeeTopHeaderBar(
                    title = stringResource(R.string.vehicle_expense_manager_title),
                    subtitle = selectedVehicle?.name ?: stringResource(R.string.vehicle_expense_manager_subtitle),
                    isFilterActive = showFilterPanel || selectedVehicleId != null || selectedTypeFilter != null || selectedAccountFilter != null,
                    isSearchActive = showSearchPanel || searchQuery.isNotBlank(),
                    hasNotificationBadge = hasAlertBadge,
                    onBack = onBack,
                    onToggleFilter = {
                        if (activeTab != ExpenseManagerTab.HOME) activeTab = ExpenseManagerTab.HOME
                        showFilterPanel = !showFilterPanel
                    },
                    onToggleSearch = {
                        if (activeTab != ExpenseManagerTab.HOME) activeTab = ExpenseManagerTab.HOME
                        showSearchPanel = !showSearchPanel
                    },
                    onOpenNotifications = { showNotificationsDialog = true }
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = {
                        editingExpense = null
                        initialTxSheetType = FintechTransactionType.EXPENSE
                        showAddTxSheet = true
                    },
                    shape = RoundedCornerShape(16.dp),
                    containerColor = fc.emerald,
                    contentColor = Color.White,
                    elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp),
                    modifier = Modifier.testTag("spendee_add_fab")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = if (isHindi) "नया लेन-देन जोड़ें" else "Add transaction",
                        modifier = Modifier.size(26.dp)
                    )
                }
            },
            bottomBar = {
                SpendeeBottomNavigationBar(
                    activeTab = activeTab,
                    isHindi = isHindi,
                    onSelectTab = { tab ->
                        if (activeTab != tab) {
                            activeTab = tab
                            scope.launch { listState.scrollToItem(0) }
                        }
                    }
                )
            }
        ) { innerPadding ->
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .clipToBounds()
            ) {
                val horizontalContentPad = if (maxWidth < 360.dp) 10.dp else 14.dp
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .clipToBounds()
                        .testTag("vehicle_expense_manager_list"),
                    contentPadding = PaddingValues(
                        start = horizontalContentPad,
                        end = horizontalContentPad,
                        top = 10.dp,
                        bottom = 88.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
            when (activeTab) {
                ExpenseManagerTab.HOME -> {
                    item(key = "home_search_filter") {
                        SpendeeSearchAndFilterPanel(
                            showSearch = showSearchPanel,
                            showFilters = showFilterPanel,
                            searchQuery = searchQuery,
                            onSearchChange = { searchQuery = it },
                            vehicles = vehicles,
                            selectedVehicleId = selectedVehicleId,
                            onSelectVehicle = { selectedVehicleId = it },
                            selectedTypeFilter = selectedTypeFilter,
                            onSelectTypeFilter = { selectedTypeFilter = it },
                            datePreset = datePreset,
                            customStartDate = customStartDate,
                            customEndDate = customEndDate,
                            onCustomStartChange = { customStartDate = it },
                            onCustomEndChange = { customEndDate = it },
                            onSelectDatePreset = { datePreset = it },
                            onOpenAddFuel = { openAddFuelOrPromptVehicle() },
                            onOpenExportPdf = { showPdfDialog = true },
                            isHindi = isHindi
                        )
                    }

                    if (selectedAccountFilter != null || selectedVehicle != null || selectedTypeFilter != null) {
                        item(key = "active_filter_banner") {
                            Surface(
                                color = fc.card,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, fc.border),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val filterParts = buildList {
                                        selectedVehicle?.let { add(it.name) }
                                        selectedTypeFilter?.let { add(if (isHindi) it.labelHi else it.labelEn) }
                                        selectedAccountFilter?.let { add(it) }
                                    }.joinToString(" • ")
                                    Text(
                                        text = if (isHindi) "फ़िल्टर: $filterParts" else "Filtered: $filterParts",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = fc.inkPrimary,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    TextButton(
                                        onClick = {
                                            selectedVehicleId = null
                                            selectedTypeFilter = null
                                            selectedAccountFilter = null
                                            searchQuery = ""
                                        }
                                    ) {
                                        Text(if (isHindi) "रीसेट" else "Clear", fontSize = 12.sp, color = fc.emerald)
                                    }
                                }
                            }
                        }
                    }

                    item(key = "cash_flow_hero") {
                        CashFlowSummaryHeroCard(
                            summary = cashFlowSummary,
                            periodLabel = if (isHindi) datePreset.labelHi else dateWindow.label.ifBlank { datePreset.labelEn },
                            isHindi = isHindi
                        )
                    }

                    item(key = "monthly_bar_chart") {
                        MonthlyCashFlowBarChartCard(
                            points = monthlyCashFlowSeries,
                            datePreset = datePreset,
                            dateWindow = dateWindow,
                            onSelectDatePreset = { datePreset = it },
                            isHindi = isHindi
                        )
                    }

                    item(key = "car_mileage_cost_tracker") {
                        CarMileageAndCostTrackerCard(
                            kpis = kpis,
                            isHindi = isHindi
                        )
                    }

                    item(key = "tire_rotation_reminder") {
                        TireRotationReminderCard(
                            kpis = kpis,
                            isHindi = isHindi,
                            onRecordTireRotation = {
                                // Record tire rotation action
                            }
                        )
                    }

                    if (fuelEntries.isEmpty() && expenses.isEmpty()) {
                        item(key = "empty_onboarding") {
                            SpendeeEmptyFeedCard(
                                isHindi = isHindi,
                                onAddTransaction = {
                                    editingExpense = null
                                    initialTxSheetType = FintechTransactionType.EXPENSE
                                    showAddTxSheet = true
                                },
                                onAddVehicle = {
                                    editingVehicle = null
                                    showVehicleDialog = true
                                }
                            )
                        }
                    } else if (homeGroupedFeed.isEmpty()) {
                        item(key = "empty_filtered_feed") {
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = fc.card),
                                border = BorderStroke(1.dp, fc.border),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = if (isHindi) "इस अवधि में कोई लेन-देन नहीं मिला" else "No transactions match this period or filter",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = fc.inkPrimary
                                    )
                                    TextButton(
                                        onClick = {
                                            datePreset = ExpenseDateFilterPreset.ALL_TIME
                                            selectedTypeFilter = null
                                            selectedAccountFilter = null
                                            selectedVehicleId = null
                                            searchQuery = ""
                                        }
                                    ) {
                                        Text(
                                            text = if (isHindi) "सभी अवधि दिखाएँ" else "Show All Time",
                                            color = fc.emerald,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        homeGroupedFeed.forEach { group ->
                            item(key = "date_hdr_${group.date}") {
                                SpendeeDateGroupHeader(group = group)
                            }
                            items(
                                items = group.items,
                                key = { "${if (it.isFuel) "f" else "e"}_${it.id}" }
                            ) { record ->
                                SpendeeTransactionRowCard(
                                    record = record,
                                    isHindi = isHindi,
                                    onClick = { detailRecordItem = record }
                                )
                            }
                        }
                    }
                }

                ExpenseManagerTab.ACCOUNTS -> {
                    item(key = "accounts_content") {
                        SpendeeAccountsTabContent(
                            accounts = accountBalances,
                            vehicles = vehicles,
                            comparisons = vehicleComparisons,
                            recentReports = expenseReports,
                            isHindi = isHindi,
                            onQuickTransfer = {
                                editingExpense = null
                                initialTxSheetType = FintechTransactionType.TRANSFER
                                showAddTxSheet = true
                            },
                            onSelectAccountFilter = { acctName ->
                                selectedAccountFilter = acctName
                                activeTab = ExpenseManagerTab.HOME
                            },
                            onAddVehicle = {
                                editingVehicle = null
                                showVehicleDialog = true
                            },
                            onSelectVehicleForDashboard = { v ->
                                selectedVehicleId = v.id
                                activeTab = ExpenseManagerTab.OVERVIEW
                            },
                            onEditVehicle = { v ->
                                editingVehicle = v
                                showVehicleDialog = true
                            },
                            onDeleteVehicle = { v ->
                                pendingDelete = PendingDeleteAction.VehicleDelete(v)
                            }
                        )
                    }
                }

                ExpenseManagerTab.OVERVIEW -> {
                    item(key = "overview_donut") {
                        ExpensesDonutOverviewCard(
                            slices = categoryDistribution,
                            cashFlowSummary = cashFlowSummary,
                            onOpenExpensesDrilldown = {
                                selectedTypeFilter = FintechTransactionType.EXPENSE
                                activeTab = ExpenseManagerTab.HOME
                            },
                            isHindi = isHindi
                        )
                    }
                    item(key = "overview_cash_flow") {
                        OverviewCashFlowCard(
                            summary = cashFlowSummary,
                            monthlySeries = monthlyCashFlowSeries,
                            isHindi = isHindi
                        )
                    }
                    item(key = "overview_kpi_grid") {
                        ExpenseKpiGridSection(kpis = kpis, isHindi = isHindi)
                    }
                    item(key = "chart_daily_fuel") {
                        DailyFuelExpenseChartCard(points = dailyFuelSeries, isHindi = isHindi)
                    }
                    item(key = "chart_monthly_cmp") {
                        MonthlyExpenseComparisonChartCard(points = monthlyComparisonSeries, isHindi = isHindi)
                    }
                    item(key = "chart_consumption") {
                        FuelConsumptionChartCard(
                            availableUnits = availableConsumptionUnits,
                            selectedUnit = activeConsumptionUnit,
                            onSelectUnit = { selectedConsumptionUnit = it },
                            points = fuelConsumptionSeries,
                            isHindi = isHindi
                        )
                    }
                    item(key = "chart_mileage") {
                        MileagePerformanceChartCard(
                            unitLabel = mileageUnitLabel,
                            points = mileagePerformanceSeries,
                            isHindi = isHindi
                        )
                    }
                    item(key = "chart_trend") {
                        DailyVsMonthlyTrendChartCard(
                            dailyTrend = dailyTrend,
                            monthlyTrend = monthlyTrend,
                            isHindi = isHindi
                        )
                    }
                    item(key = "overview_vehicle_compare") {
                        VehicleComparisonSection(comparisons = vehicleComparisons, isHindi = isHindi)
                    }
                }

                ExpenseManagerTab.BUDGETS -> {
                    item(key = "budgets_content") {
                        SpendeeBudgetsTabContent(
                            budgetItems = budgetProgressItems,
                            rawBudgets = expenseBudgets,
                            isHindi = isHindi,
                            onAddBudget = {
                                editingBudget = null
                                showBudgetDialog = true
                            },
                            onEditBudget = { b ->
                                editingBudget = b
                                showBudgetDialog = true
                            },
                            onDeleteBudget = { b ->
                                pendingDelete = PendingDeleteAction.BudgetDelete(b)
                            }
                        )
                    }
                }

                ExpenseManagerTab.MORE -> {
                    item(key = "more_pdf_card") {
                        SpendeeMorePdfAndSettingsCard(
                            expenseReports = expenseReports,
                            isHindi = isHindi,
                            onOpenExportPdf = { showPdfDialog = true },
                            onThemeClick = onThemeClick,
                            onSignOut = onSignOut,
                            onSignIn = onSignIn
                        )
                    }
                    item(key = "more_insights") {
                        SmartInsightsSection(insights = smartInsights, isHindi = isHindi)
                    }
                    item(key = "more_compare") {
                        VehicleComparisonSection(comparisons = vehicleComparisons, isHindi = isHindi)
                    }
                    item(key = "more_history") {
                        ExpenseHistorySection(
                            vehicles = vehiclesList,
                            filteredFuelEntries = filteredFuel,
                            filteredExpenses = filteredExpensesOnly,
                            allMetricsMap = allMetricsMap,
                            isHindi = isHindi,
                            onEditFuel = { entry ->
                                editingFuel = entry
                                showFuelDialog = true
                            },
                            onDeleteFuel = { entry ->
                                pendingDelete = PendingDeleteAction.FuelDelete(entry)
                            },
                            onEditExpense = { exp ->
                                editingExpense = exp
                                initialTxSheetType = FintechTransactionType.fromId(exp.transactionType)
                                showAddTxSheet = true
                            },
                            onDeleteExpense = { exp ->
                                pendingDelete = PendingDeleteAction.ExpenseDelete(exp)
                            }
                        )
                    }
                }
            }
        }
            }
        }

        if (showAddTxSheet) {
            SpendeeAddTransactionSheet(
                initialExpense = editingExpense,
                vehicles = vehicles,
                preselectedVehicleId = selectedVehicleId,
                customCategories = customCategories,
                onAddCustomCategory = onAddCustomCategory,
                onSwitchToFuelLog = {
                    showAddTxSheet = false
                    editingExpense = null
                    openAddFuelOrPromptVehicle()
                },
                onSave = { saved ->
                    onSaveExpense(saved)
                    showAddTxSheet = false
                    editingExpense = null
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            if (isHindi) "लेन-देन सहेजा गया" else "Transaction saved"
                        )
                    }
                },
                onDismiss = {
                    showAddTxSheet = false
                    editingExpense = null
                },
                isHindi = isHindi,
                initialTransactionType = initialTxSheetType
            )
        }
    }

    if (showVehicleDialog) {
        VehicleProfileFormDialog(
            initialVehicle = editingVehicle,
            isHindi = isHindi,
            onSave = { saved ->
                onSaveVehicle(saved)
                showVehicleDialog = false
                editingVehicle = null
                scope.launch {
                    snackbarHostState.showSnackbar(
                        if (isHindi) "वाहन प्रोफ़ाइल सहेजी गई" else "Vehicle profile saved"
                    )
                }
            },
            onDismiss = {
                showVehicleDialog = false
                editingVehicle = null
            }
        )
    }

    if (showFuelDialog) {
        val scopedFuelForValidation = remember(fuelEntries, editingFuel, selectedVehicle) {
            val vid = editingFuel?.vehicleId ?: selectedVehicle?.id ?: vehicles.firstOrNull()?.id
            fuelEntries.filter { it.vehicleId == vid }
        }
        FuelEntryFormDialog(
            initialEntry = editingFuel,
            vehicles = vehicles,
            preselectedVehicleId = selectedVehicleId,
            existingFuelEntries = scopedFuelForValidation,
            isHindi = isHindi,
            onSave = { saved ->
                onSaveFuelEntry(saved)
                showFuelDialog = false
                editingFuel = null
                scope.launch {
                    snackbarHostState.showSnackbar(
                        if (isHindi) "ईंधन लॉग सहेजा गया" else "Fuel entry saved"
                    )
                }
            },
            onDismiss = {
                showFuelDialog = false
                editingFuel = null
            }
        )
    }

    if (showBudgetDialog) {
        AddEditBudgetDialog(
            initialBudget = editingBudget,
            customCategories = customCategories,
            isHindi = isHindi,
            onSave = { saved ->
                onSaveBudget(saved)
                showBudgetDialog = false
                editingBudget = null
                scope.launch {
                    snackbarHostState.showSnackbar(
                        if (isHindi) "बजट सहेजा गया" else "Budget saved"
                    )
                }
            },
            onDismiss = {
                showBudgetDialog = false
                editingBudget = null
            }
        )
    }

    if (showPdfDialog) {
        PdfExportConfigDialog(
            vehicles = vehicles,
            initialVehicleId = selectedVehicleId,
            initialStartDate = dateWindow.startDate ?: LocalDate.now().withDayOfMonth(1).toString(),
            initialEndDate = dateWindow.endDate ?: LocalDate.now().toString(),
            isHindi = isHindi,
            isGenerating = isGeneratingPdf,
            onGenerateAndDownload = { config -> triggerPdfAction(config, shareAfterGenerate = false) },
            onGenerateAndShare = { config -> triggerPdfAction(config, shareAfterGenerate = true) },
            onDismiss = { showPdfDialog = false }
        )
    }

    if (showNotificationsDialog) {
        SpendeeNotificationsDialog(
            budgetItems = budgetProgressItems,
            insights = smartInsights,
            isHindi = isHindi,
            onOpenBudgets = { activeTab = ExpenseManagerTab.BUDGETS },
            onDismiss = { showNotificationsDialog = false }
        )
    }

    detailRecordItem?.let { record ->
        SpendeeTransactionDetailDialog(
            record = record,
            isHindi = isHindi,
            onEdit = {
                detailRecordItem = null
                when (record) {
                    is LedgerRecordItem.FuelRecord -> {
                        editingFuel = record.entry
                        showFuelDialog = true
                    }
                    is LedgerRecordItem.ExpenseRecord -> {
                        editingExpense = record.expense
                        initialTxSheetType = FintechTransactionType.fromId(record.expense.transactionType)
                        showAddTxSheet = true
                    }
                }
            },
            onDelete = {
                detailRecordItem = null
                pendingDelete = when (record) {
                    is LedgerRecordItem.FuelRecord -> PendingDeleteAction.FuelDelete(record.entry)
                    is LedgerRecordItem.ExpenseRecord -> PendingDeleteAction.ExpenseDelete(record.expense)
                }
            },
            onDismiss = { detailRecordItem = null }
        )
    }

    pendingDelete?.let { action ->
        val (title, message) = when (action) {
            is PendingDeleteAction.VehicleDelete -> (if (isHindi) "वाहन हटाएँ?" else "Delete Vehicle?") to
                "Remove '${action.vehicle.name}' from managed vehicles?"
            is PendingDeleteAction.FuelDelete -> (if (isHindi) "ईंधन लॉग हटाएँ?" else "Delete Fuel Entry?") to
                "Delete fuel entry on ${action.entry.date} for ${action.entry.vehicleName}?"
            is PendingDeleteAction.ExpenseDelete -> (if (isHindi) "लेन-देन हटाएँ?" else "Delete Transaction?") to
                "Delete '${action.expense.title.ifBlank { action.expense.category }}' (${action.expense.date})?"
            is PendingDeleteAction.BudgetDelete -> (if (isHindi) "बजट हटाएँ?" else "Delete Budget?") to
                "Remove monthly budget for '${action.budget.category}'?"
        }
        ConfirmDeleteDialog(
            title = title,
            message = message,
            isHindi = isHindi,
            onConfirm = {
                when (action) {
                    is PendingDeleteAction.VehicleDelete -> {
                        if (selectedVehicleId == action.vehicle.id) selectedVehicleId = null
                        onDeleteVehicle(action.vehicle.id)
                    }
                    is PendingDeleteAction.FuelDelete -> onDeleteFuelEntry(action.entry.id)
                    is PendingDeleteAction.ExpenseDelete -> onDeleteExpense(action.expense.id)
                    is PendingDeleteAction.BudgetDelete -> onDeleteBudget(action.budget.id)
                }
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null }
        )
    }
}

@Composable
private fun SpendeeTopHeaderBar(
    title: String,
    subtitle: String,
    isFilterActive: Boolean,
    isSearchActive: Boolean,
    hasNotificationBadge: Boolean,
    onBack: () -> Unit,
    onToggleFilter: () -> Unit,
    onToggleSearch: () -> Unit,
    onOpenNotifications: () -> Unit
) {
    val fc = rememberFintechColors()
    Surface(
        color = fc.card,
        modifier = Modifier
            .fillMaxWidth()
            .clipToBounds()
            .testTag("expense_top_header")
    ) {
        Column(modifier = Modifier.statusBarsPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("expense_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = fc.inkPrimary
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 4.dp)
                ) {
                    Text(
                        text = title,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = fc.inkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = fc.inkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = onToggleFilter,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("expense_filter_toggle")
                ) {
                    Icon(
                        imageVector = if (isFilterActive) Icons.Rounded.Close else Icons.Rounded.FilterList,
                        contentDescription = "Filter transactions",
                        tint = if (isFilterActive) fc.emerald else fc.inkPrimary
                    )
                }

                IconButton(
                    onClick = onToggleSearch,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("expense_search_toggle")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search transactions",
                        tint = if (isSearchActive) fc.emerald else fc.inkPrimary
                    )
                }

                IconButton(
                    onClick = onOpenNotifications,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("expense_notifications_button")
                ) {
                    Box {
                        Icon(
                            imageVector = Icons.Rounded.Notifications,
                            contentDescription = "Spending alerts and notifications",
                            tint = fc.inkPrimary
                        )
                        if (hasNotificationBadge) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .align(Alignment.TopEnd)
                                    .offset(x = 1.dp, y = (-1).dp)
                                    .clip(CircleShape)
                                    .background(fc.coral)
                            )
                        }
                    }
                }
            }
            HorizontalDivider(color = fc.border)
        }
    }
}

@Composable
private fun SpendeeBottomNavigationBar(
    activeTab: ExpenseManagerTab,
    isHindi: Boolean,
    onSelectTab: (ExpenseManagerTab) -> Unit
) {
    val fc = rememberFintechColors()
    val isDark = LocalIsDarkTheme.current
    val activeBlue = if (isDark) Color(0xFF60A5FA) else TvaBlue600
    val inactiveColor = if (isDark) Color(0xFF94A3B8) else TvaSlate500
    val waterIndication = LocalIndication.current

    Surface(
        color = fc.navBarBg,
        shadowElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clipToBounds()
            .testTag("expense_bottom_nav_bar")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            HorizontalDivider(color = fc.border)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(66.dp)
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ExpenseManagerTab.entries.forEach { tab ->
                    val isSelected = activeTab == tab
                    val label = if (isHindi) tab.labelHi else tab.labelEn
                    val interactionSource = remember { MutableInteractionSource() }
                    val isPressed by interactionSource.collectIsPressedAsState()
                    val itemScale by animateFloatAsState(
                        targetValue = if (isPressed) 0.96f else 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "expense_nav_scale_${tab.name}"
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .height(66.dp)
                            .graphicsLayer {
                                scaleX = itemScale
                                scaleY = itemScale
                            }
                            .clip(RoundedCornerShape(14.dp))
                            .selectable(
                                selected = isSelected,
                                interactionSource = interactionSource,
                                indication = waterIndication,
                                role = Role.Tab,
                                onClick = { onSelectTab(tab) }
                            )
                            .padding(horizontal = 2.dp, vertical = 4.dp)
                            .testTag("expense_tab_${tab.name}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) activeBlue.copy(alpha = if (isDark) 0.24f else 0.14f)
                                    else Color.Transparent
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) activeBlue.copy(alpha = 0.35f) else Color.Transparent,
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isSelected) tab.icon else tab.unselectedIcon,
                                contentDescription = label,
                                tint = if (isSelected) activeBlue else inactiveColor,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = label,
                            fontSize = 11.sp,
                            lineHeight = 13.sp,
                            textAlign = TextAlign.Center,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                            color = if (isSelected) activeBlue else inactiveColor,
                            softWrap = false,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
