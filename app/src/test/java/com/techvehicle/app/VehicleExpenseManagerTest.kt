package com.techvehicle.app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.pdf.PdfDocument
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.techvehicle.app.data.analytics.ExpenseAnalyticsEngine
import com.techvehicle.app.data.export.ExpensePdfGenerator
import com.techvehicle.app.data.local.ExpenseBudgetEntity
import com.techvehicle.app.data.local.ExpenseEntity
import com.techvehicle.app.data.local.FuelEntryEntity
import com.techvehicle.app.data.local.VehicleEntity
import com.techvehicle.app.data.model.ExpenseCategory
import com.techvehicle.app.data.model.ExpenseDateFilterPreset
import com.techvehicle.app.data.model.FintechTransactionType
import com.techvehicle.app.data.model.LedgerRecordItem
import com.techvehicle.app.data.model.ManagedFuelType
import com.techvehicle.app.data.model.ManagedVehicleType
import com.techvehicle.app.data.model.PdfReportConfig
import com.techvehicle.app.ui.screens.VehicleExpenseManagerScreen
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.techvehicle.app.ui.theme.LanguagePreferences
import com.techvehicle.app.ui.theme.SupportedLanguage
import com.techvehicle.app.ui.theme.TvaThemeProvider
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements
import org.robolectric.util.ReflectionHelpers
import java.io.OutputStream

@Implements(PdfDocument::class)
class TestShadowPdfDocument {
    private val finishedPages = mutableListOf<PdfDocument.PageInfo>()

    @Implementation
    fun __constructor__() {
        // Bypass nativeCreateDocument() in JVM test environment
    }

    @Implementation
    fun startPage(pageInfo: PdfDocument.PageInfo): PdfDocument.Page {
        val bitmap = Bitmap.createBitmap(
            pageInfo.pageWidth.coerceAtLeast(1),
            pageInfo.pageHeight.coerceAtLeast(1),
            Bitmap.Config.ARGB_8888
        )
        val canvas = Canvas(bitmap)
        val ctor = PdfDocument.Page::class.java.getDeclaredConstructor(
            Canvas::class.java,
            PdfDocument.PageInfo::class.java
        )
        ctor.isAccessible = true
        return ctor.newInstance(canvas, pageInfo)
    }

    @Implementation
    fun finishPage(page: PdfDocument.Page) {
        finishedPages.add(page.info)
        ReflectionHelpers.setField(page, "mCanvas", null)
    }

    @Implementation
    fun writeTo(out: OutputStream) {
        val payload = buildString {
            append("%PDF-1.4\n")
            append("1 0 obj << /Type /Catalog /Pages 2 0 R >> endobj\n")
            append("2 0 obj << /Type /Pages /Count ${finishedPages.size} >> endobj\n")
            finishedPages.forEachIndexed { idx, info ->
                append("% Page ${idx + 1}: ${info.pageWidth}x${info.pageHeight} - Vehicle Expense Report\n")
            }
            append("%%EOF\n")
        }.toByteArray(Charsets.UTF_8)
        out.write(payload)
    }

    @Implementation
    fun close() {
        finishedPages.clear()
    }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h915dp", shadows = [TestShadowPdfDocument::class])
class VehicleExpenseManagerTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        LanguagePreferences.resetForTesting()
        LanguagePreferences.setLanguage(context, SupportedLanguage.ENGLISH)
        clearFileProviderCache()
    }

    @After
    fun tearDown() {
        clearFileProviderCache()
    }

    private fun clearFileProviderCache() {
        runCatching {
            ReflectionHelpers.getStaticField<MutableMap<*, *>>(
                androidx.core.content.FileProvider::class.java,
                "sCache"
            )?.clear()
        }
    }

    @Test
    fun fullTankMileage_handlesPartialRefillsAccurately() {
        val car = VehicleEntity(
            id = "car_1",
            userId = "u1",
            vehicleType = ManagedVehicleType.CAR.id,
            name = "Swift Dzire",
            fuelType = ManagedFuelType.PETROL.id,
            registrationNumber = "MH-12-AB-1001"
        )
        // Baseline full tank at 10,000 KM, partial refill +10L at 10,180 KM, next full tank +20L at 10,450 KM
        // Distance since baseline full = 450 KM; cumulative fuel = 10L + 20L = 30L -> 15.0 KM/L
        val entries = listOf(
            FuelEntryEntity(
                id = "f1",
                vehicleId = "car_1",
                vehicleName = car.name,
                vehicleType = car.vehicleType,
                fuelType = ManagedFuelType.PETROL.id,
                dateTimeIso = "2026-10-01 09:00",
                date = "2026-10-01",
                quantity = 35.0,
                unit = "L",
                totalCostInr = 3500.0,
                odometerKm = 10000.0,
                isFullTank = true
            ),
            FuelEntryEntity(
                id = "f2",
                vehicleId = "car_1",
                vehicleName = car.name,
                vehicleType = car.vehicleType,
                fuelType = ManagedFuelType.PETROL.id,
                dateTimeIso = "2026-10-05 14:00",
                date = "2026-10-05",
                quantity = 10.0,
                unit = "L",
                totalCostInr = 1000.0,
                odometerKm = 10180.0,
                isFullTank = false
            ),
            FuelEntryEntity(
                id = "f3",
                vehicleId = "car_1",
                vehicleName = car.name,
                vehicleType = car.vehicleType,
                fuelType = ManagedFuelType.PETROL.id,
                dateTimeIso = "2026-10-10 18:00",
                date = "2026-10-10",
                quantity = 20.0,
                unit = "L",
                totalCostInr = 2000.0,
                odometerKm = 10450.0,
                isFullTank = true
            )
        )

        val metrics = ExpenseAnalyticsEngine.computeAllMetricsMap(entries)
        val f3Metric = metrics["f3"]
        assertNotNull(f3Metric)
        assertEquals(15.0, f3Metric?.mileageValue ?: 0.0, 0.01)
        assertEquals("KM/L", f3Metric?.mileageUnit)

        val kpis = ExpenseAnalyticsEngine.computeDashboardKpis(
            selectedVehicle = car,
            allVehicles = listOf(car),
            filteredFuelEntries = entries,
            filteredExpenses = emptyList(),
            window = ExpenseAnalyticsEngine.resolveDateWindow(ExpenseDateFilterPreset.ALL_TIME)
        )
        assertEquals(15.0, kpis.averageMileageNumeric ?: 0.0, 0.01)
        // Cost over span (10000->10450 = 450 km; subsequent fuel cost = 1000 + 2000 = 3000) -> Rs 6.67/km
        assertEquals(3000.0 / 450.0, kpis.fuelCostPerKmNumeric ?: 0.0, 0.01)
    }

    @Test
    fun evAndJcbCalculations_computeKwhPer100Km_and_LitersPerHour() {
        val ev = VehicleEntity(
            id = "ev_1",
            vehicleType = ManagedVehicleType.CAR.id,
            name = "Nexon EV",
            fuelType = ManagedFuelType.ELECTRIC.id
        )
        val evLogs = listOf(
            FuelEntryEntity(
                id = "e1", vehicleId = "ev_1", vehicleName = "Nexon EV",
                vehicleType = ev.vehicleType, fuelType = ManagedFuelType.ELECTRIC.id,
                dateTimeIso = "2026-10-01 08:00", date = "2026-10-01",
                quantity = 20.0, unit = "kWh", totalCostInr = 240.0, odometerKm = 5000.0, isFullTank = true
            ),
            FuelEntryEntity(
                id = "e2", vehicleId = "ev_1", vehicleName = "Nexon EV",
                vehicleType = ev.vehicleType, fuelType = ManagedFuelType.ELECTRIC.id,
                dateTimeIso = "2026-10-04 09:00", date = "2026-10-04",
                quantity = 30.0, unit = "kWh", totalCostInr = 360.0, odometerKm = 5200.0, isFullTank = true
            )
        )
        val evKpis = ExpenseAnalyticsEngine.computeDashboardKpis(
            selectedVehicle = ev,
            allVehicles = listOf(ev),
            filteredFuelEntries = evLogs,
            filteredExpenses = emptyList(),
            window = ExpenseAnalyticsEngine.resolveDateWindow(ExpenseDateFilterPreset.ALL_TIME)
        )
        // 30 kWh for 200 KM => 15.0 kWh/100 KM; Cost/km = 360 / 200 = Rs 1.80/km
        assertEquals(15.0, evKpis.averageMileageNumeric ?: 0.0, 0.01)
        assertEquals(1.8, evKpis.fuelCostPerKmNumeric ?: 0.0, 0.01)

        val jcb = VehicleEntity(
            id = "jcb_1",
            vehicleType = ManagedVehicleType.JCB.id,
            name = "JCB 3DX Super",
            fuelType = ManagedFuelType.DIESEL.id
        )
        val jcbLogs = listOf(
            FuelEntryEntity(
                id = "j1", vehicleId = "jcb_1", vehicleName = "JCB 3DX Super",
                vehicleType = jcb.vehicleType, fuelType = ManagedFuelType.DIESEL.id,
                dateTimeIso = "2026-10-01 07:00", date = "2026-10-01",
                quantity = 40.0, unit = "L", totalCostInr = 3600.0, engineHours = 1200.0, isFullTank = true
            ),
            FuelEntryEntity(
                id = "j2", vehicleId = "jcb_1", vehicleName = "JCB 3DX Super",
                vehicleType = jcb.vehicleType, fuelType = ManagedFuelType.DIESEL.id,
                dateTimeIso = "2026-10-02 18:00", date = "2026-10-02",
                quantity = 50.0, unit = "L", totalCostInr = 4500.0, engineHours = 1210.0, isFullTank = true
            )
        )
        val jcbKpis = ExpenseAnalyticsEngine.computeDashboardKpis(
            selectedVehicle = jcb,
            allVehicles = listOf(jcb),
            filteredFuelEntries = jcbLogs,
            filteredExpenses = emptyList(),
            window = ExpenseAnalyticsEngine.resolveDateWindow(ExpenseDateFilterPreset.ALL_TIME)
        )
        assertTrue(jcbKpis.showWorkingHoursCard)
        assertEquals(10.0, jcbKpis.totalWorkingHours, 0.01)
        assertEquals(5.0, jcbKpis.workingHoursFuelPerHour ?: 0.0, 0.01)
        assertEquals(450.0, jcbKpis.workingHoursCostPerHour ?: 0.0, 0.01)
    }

    @Test
    fun chronologicalValidation_rejectsDecreasingOdometerOrEngineHours() {
        val car = VehicleEntity(id = "v1", vehicleType = ManagedVehicleType.CAR.id, name = "Car")
        val existing = listOf(
            FuelEntryEntity(
                id = "f1",
                vehicleId = "v1",
                dateTimeIso = "2026-10-10 10:00",
                date = "2026-10-10",
                odometerKm = 12000.0,
                engineHours = 500.0
            )
        )
        val badOdo = ExpenseAnalyticsEngine.validateFuelEntryInput(
            vehicle = car,
            date = "2026-10-12",
            dateTimeIso = "2026-10-12 09:00",
            quantity = 15.0,
            totalCostInr = 1500.0,
            odometerKm = 11900.0,
            engineHours = null,
            existingEntriesForVehicle = existing,
            editingEntryId = null
        )
        assertFalse(badOdo.isValid)

        val badHours = ExpenseAnalyticsEngine.validateFuelEntryInput(
            vehicle = car,
            date = "2026-10-12",
            dateTimeIso = "2026-10-12 09:00",
            quantity = 15.0,
            totalCostInr = 1500.0,
            odometerKm = 12200.0,
            engineHours = 490.0,
            existingEntriesForVehicle = existing,
            editingEntryId = null
        )
        assertFalse(badHours.isValid)
    }

    @Test
    fun smartInsights_reportsInsufficientDataHonestlyWhenEmpty_andGeneratesPdf4Pages() {
        val emptyInsights = ExpenseAnalyticsEngine.generateSmartInsights(
            selectedVehicle = null,
            allVehicles = emptyList(),
            allFuelEntries = emptyList(),
            allExpenses = emptyList(),
            filteredFuelEntries = emptyList(),
            filteredExpenses = emptyList()
        )
        assertTrue(emptyInsights.any { it.id == "no_data" })

        val car = VehicleEntity(
            id = "c1",
            vehicleType = ManagedVehicleType.CAR.id,
            name = "Creta Diesel",
            registrationNumber = "MH-14-ZZ-9999",
            fuelType = ManagedFuelType.DIESEL.id
        )
        val fuel = listOf(
            FuelEntryEntity(
                id = "f1", vehicleId = "c1", vehicleName = car.name, vehicleType = car.vehicleType,
                fuelType = ManagedFuelType.DIESEL.id, dateTimeIso = "2026-11-01 10:00", date = "2026-11-01",
                quantity = 30.0, unit = "L", totalCostInr = 2700.0, pricePerUnit = 90.0,
                odometerKm = 20000.0, stationName = "IndianOil", isFullTank = true
            ),
            FuelEntryEntity(
                id = "f2", vehicleId = "c1", vehicleName = car.name, vehicleType = car.vehicleType,
                fuelType = ManagedFuelType.DIESEL.id, dateTimeIso = "2026-11-10 10:00", date = "2026-11-10",
                quantity = 25.0, unit = "L", totalCostInr = 2250.0, pricePerUnit = 90.0,
                odometerKm = 20450.0, stationName = "HPCL", isFullTank = true
            )
        )
        val expenses = listOf(
            ExpenseEntity(
                id = "ex1", vehicleId = "c1", vehicleName = car.name,
                title = "Engine Oil Change", category = ExpenseCategory.ENGINE_OIL.labelEn,
                amountInr = 3200L, exactAmountInr = 3200.0, date = "2026-11-08", vendor = "Hyundai Service"
            )
        )

        val result = ExpensePdfGenerator.generateExpenseReportPdf(
            context = context,
            config = PdfReportConfig(
                vehicleId = "c1",
                startDate = "2026-11-01",
                endDate = "2026-11-30"
            ),
            vehicles = listOf(car),
            allFuelEntries = fuel,
            allExpenses = expenses
        )
        assertTrue(
            "PDF generation failed: ${result.exceptionOrNull()?.stackTraceToString()}",
            result.isSuccess
        )
        val generated = result.getOrThrow()
        assertTrue(generated.pageCount >= 4)
        assertTrue(generated.file.exists())
        val bytes = generated.file.readBytes()
        assertTrue(bytes.size > 100)
        assertEquals("%PDF", String(bytes.copyOfRange(0, 4)))
        assertEquals(8150.0, generated.totalExpenditureInr, 0.01)
    }

    @Test
    fun fintechCashFlow_andBudgets_doNotInflateVehicleExpenditure() {
        val today = java.time.LocalDate.now().toString()
        val monthKey = today.take(7)
        val car = VehicleEntity(id = "c1", vehicleType = ManagedVehicleType.CAR.id, name = "Swift")
        val expenses = listOf(
            ExpenseEntity(
                id = "ex_1",
                vehicleId = "c1",
                vehicleName = "Swift",
                title = "Highway Toll",
                category = "Toll Charges",
                amountInr = 400L,
                exactAmountInr = 400.0,
                date = today,
                transactionType = "EXPENSE",
                accountName = "UPI"
            ),
            ExpenseEntity(
                id = "in_1",
                title = "Monthly Salary",
                category = "Salary",
                amountInr = 5000L,
                exactAmountInr = 5000.0,
                date = today,
                transactionType = "INCOME",
                accountName = "Bank"
            ),
            ExpenseEntity(
                id = "tr_1",
                title = "Topup UPI",
                category = "Transfer",
                amountInr = 1000L,
                exactAmountInr = 1000.0,
                date = today,
                transactionType = "TRANSFER",
                accountName = "Bank",
                toAccountName = "UPI"
            )
        )

        val window = ExpenseAnalyticsEngine.resolveDateWindow(ExpenseDateFilterPreset.THIS_MONTH)
        val kpis = ExpenseAnalyticsEngine.computeDashboardKpis(
            selectedVehicle = null,
            allVehicles = listOf(car),
            filteredFuelEntries = emptyList(),
            filteredExpenses = expenses,
            window = window
        )
        // Income (5000) and Transfer (1000) must NOT inflate vehicle expenditure (only 400 expense counts)
        assertEquals(400.0, kpis.totalExpenditureInr, 0.01)

        val cashFlow = ExpenseAnalyticsEngine.computeCashFlowSummary(
            filteredFuelEntries = emptyList(),
            filteredExpenses = expenses,
            window = window,
            scopedAllFuel = emptyList(),
            scopedAllExpenses = expenses
        )
        assertEquals(5000.0, cashFlow.totalIncomeInr, 0.01)
        assertEquals(400.0, cashFlow.totalExpenseInr, 0.01)
        assertEquals(4600.0, cashFlow.netCashFlowInr, 0.01)

        val accounts = ExpenseAnalyticsEngine.computeAccountBalances(emptyList(), expenses)
        val bank = accounts.first { it.accountName == "Bank" }
        val upi = accounts.first { it.accountName == "UPI" }
        // Bank: +5000 salary -1000 transfer = 4000; UPI: +1000 transfer -400 expense = 600
        assertEquals(4000.0, bank.netBalanceInr, 0.01)
        assertEquals(600.0, upi.netBalanceInr, 0.01)

        val budgets = listOf(
            ExpenseBudgetEntity(id = "b1", category = "Toll Charges", monthlyLimitInr = 300.0, monthKey = monthKey)
        )
        val progress = ExpenseAnalyticsEngine.computeBudgetProgress(budgets, emptyList(), expenses, monthKey)
        assertEquals(1, progress.size)
        assertTrue(progress.first().isOverBudget)
        assertEquals(-100.0, progress.first().remainingInr, 0.01)

        val grouped = ExpenseAnalyticsEngine.buildDateGroupedTransactions(
            records = expenses.map { LedgerRecordItem.ExpenseRecord(it) },
            isHindi = false
        )
        assertEquals(1, grouped.size)
        assertEquals("Today", grouped.first().headerLabel)
        assertEquals(4600.0, grouped.first().dailyNetInr, 0.01)
    }

    @Test
    fun vehicleExpenseManagerScreen_rendersAll5SpendeeTabs_andOpensVehicleBudgetAndPdfDialogs() {
        var savedVehicle: VehicleEntity? = null
        var savedBudget: ExpenseBudgetEntity? = null
        composeTestRule.setContent {
            TvaThemeProvider {
                VehicleExpenseManagerScreen(
                    vehicles = emptyList(),
                    fuelEntries = emptyList(),
                    expenses = emptyList(),
                    expenseReports = emptyList(),
                    onSaveVehicle = { savedVehicle = it },
                    onDeleteVehicle = {},
                    onSaveFuelEntry = {},
                    onDeleteFuelEntry = {},
                    onSaveExpense = {},
                    onDeleteExpense = {},
                    onRecordGeneratedReport = {},
                    onBack = {},
                    onSaveBudget = { savedBudget = it }
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Car Expense Manager").assertIsDisplayed()
        composeTestRule.onNodeWithTag("expense_bottom_nav_bar").assertIsDisplayed()
        composeTestRule.onNodeWithTag("expense_tab_HOME").assertIsDisplayed()
        composeTestRule.onNodeWithTag("cash_flow_hero_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("car_mileage_cost_tracker_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("vehicle_expense_manager_list").performScrollToNode(hasTestTag("expense_empty_onboarding_card"))
        composeTestRule.onNodeWithTag("expense_empty_onboarding_card").assertIsDisplayed()

        // Open Add Vehicle dialog from onboarding CTA, create a JCB vehicle, and save
        composeTestRule.onNodeWithTag("empty_add_vehicle_cta").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("vehicle_type_chip_JCB").performClick()
        composeTestRule.onNodeWithTag("vehicle_name_input").performTextInput("JCB 3DX Site 4")
        composeTestRule.onNodeWithTag("save_vehicle_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals("JCB 3DX Site 4", savedVehicle?.name)
        assertEquals("JCB", savedVehicle?.vehicleType)

        // Accounts tab: Wallets + Vehicles section
        composeTestRule.onNodeWithTag("expense_tab_ACCOUNTS").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("expense_tab_ACCOUNTS").assertIsSelected()
        composeTestRule.onNodeWithTag("accounts_wallets_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("vehicle_expense_manager_list")
            .performScrollToNode(hasTestTag("vehicle_profiles_section"))
        composeTestRule.onNodeWithTag("vehicle_profiles_section").assertIsDisplayed()

        // Overview tab: Expenses Donut + Cash Flow + Vehicle Charts
        composeTestRule.onNodeWithTag("expense_tab_OVERVIEW").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("expense_tab_OVERVIEW").assertIsSelected()
        composeTestRule.onNodeWithTag("overview_expenses_donut_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("vehicle_expense_manager_list")
            .performScrollToNode(hasTestTag("chart_daily_fuel_expense"))
        composeTestRule.onNodeWithTag("chart_daily_fuel_expense").assertIsDisplayed()

        // Budgets tab: Add Budget modal
        composeTestRule.onNodeWithTag("expense_tab_BUDGETS").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("expense_tab_BUDGETS").assertIsSelected()
        composeTestRule.onNodeWithTag("add_budget_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("budget_limit_input").performTextInput("5000")
        composeTestRule.onNodeWithTag("save_budget_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals(5000.0, savedBudget?.monthlyLimitInr ?: 0.0, 0.01)

        // More tab: Statement explorer & 4-page PDF export modal
        composeTestRule.onNodeWithTag("expense_tab_MORE").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("expense_tab_MORE").assertIsSelected()
        composeTestRule.onNodeWithTag("vehicle_expense_manager_list")
            .performScrollToNode(hasTestTag("statement_totals_card"))
        composeTestRule.onNodeWithTag("statement_totals_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("vehicle_expense_manager_list").performScrollToNode(hasTestTag("open_pdf_export_button"))
        composeTestRule.onNodeWithTag("open_pdf_export_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("pdf_download_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("pdf_share_button").assertIsDisplayed()
    }

    @Test
    fun spendeeAddTransactionSheet_savesIncomeAndExpense_andUpdatesHomeCashFlow() {
        var savedList by mutableStateOf<List<ExpenseEntity>>(emptyList())
        composeTestRule.setContent {
            TvaThemeProvider {
                VehicleExpenseManagerScreen(
                    vehicles = emptyList(),
                    fuelEntries = emptyList(),
                    expenses = savedList,
                    expenseReports = emptyList(),
                    onSaveVehicle = {},
                    onDeleteVehicle = {},
                    onSaveFuelEntry = {},
                    onDeleteFuelEntry = {},
                    onSaveExpense = { saved ->
                        val id = saved.id.ifBlank { "tx_${savedList.size + 1}" }
                        savedList = savedList + saved.copy(id = id)
                    },
                    onDeleteExpense = {},
                    onRecordGeneratedReport = {},
                    onBack = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        // Open full-screen Spendee Add modal via + FAB and verify Transfer toggle works
        composeTestRule.onNodeWithTag("spendee_add_fab").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("spendee_add_transaction_sheet").assertIsDisplayed()
        composeTestRule.onNodeWithTag("tx_type_TRANSFER").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("tx_transfer_card").assertIsDisplayed()

        // Switch to Income, enter 2500, and save
        composeTestRule.onNodeWithTag("tx_type_${FintechTransactionType.INCOME.id}").performClick()
        composeTestRule.onNodeWithTag("tx_amount_input").performTextInput("2500")
        composeTestRule.onNodeWithTag("tx_description_input").performTextInput("Trip Bonus")
        composeTestRule.onNodeWithTag("save_tx_button").performClick()
        composeTestRule.waitForIdle()

        assertEquals(1, savedList.size)
        assertEquals("INCOME", savedList.first().transactionType)
        composeTestRule.onNodeWithTag("vehicle_expense_manager_list")
            .performScrollToNode(hasTestTag("tx_card_tx_1"))
        composeTestRule.onNodeWithTag("tx_card_tx_1").assertIsDisplayed()
        composeTestRule.onNodeWithText("Today").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w320dp-h520dp")
    fun spendeeAddTransactionSheet_adaptsCleanlyToCompactScreenAndLargeAmount() {
        var savedExpense: ExpenseEntity? = null
        composeTestRule.setContent {
            TvaThemeProvider {
                com.techvehicle.app.ui.components.expense.SpendeeAddTransactionSheet(
                    initialExpense = null,
                    vehicles = emptyList(),
                    preselectedVehicleId = null,
                    customCategories = emptyList(),
                    onAddCustomCategory = {},
                    onSwitchToFuelLog = {},
                    onSave = { savedExpense = it },
                    onDismiss = {},
                    isHindi = false
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("spendee_add_transaction_sheet").assertIsDisplayed()
        composeTestRule.onNodeWithTag("tx_amount_input").assertIsDisplayed()
        composeTestRule.onNodeWithTag("tx_currency_selector").assertIsDisplayed()
        composeTestRule.onNodeWithTag("tx_type_EXPENSE").assertIsDisplayed()
        composeTestRule.onNodeWithTag("tx_type_INCOME").assertIsDisplayed()
        composeTestRule.onNodeWithTag("tx_type_TRANSFER").assertIsDisplayed()
        composeTestRule.onNodeWithTag("save_tx_button").assertIsDisplayed()

        composeTestRule.onNodeWithTag("tx_amount_input").performTextInput("125450")
        composeTestRule.onNodeWithTag("save_tx_button").performClick()
        composeTestRule.waitForIdle()

        assertNotNull(savedExpense)
        assertEquals(125450L, savedExpense?.amountInr)
    }

    @Test
    @Config(qualifiers = "w320dp-h568dp")
    fun expenseManager_hindiFullScreenAndZeroShift_acrossAllTabsAndTransactionTypes() {
        LanguagePreferences.setLanguage(context, SupportedLanguage.HINDI)
        composeTestRule.setContent {
            TvaThemeProvider {
                VehicleExpenseManagerScreen(
                    vehicles = emptyList(),
                    fuelEntries = emptyList(),
                    expenses = emptyList(),
                    expenseReports = emptyList(),
                    onSaveVehicle = {},
                    onDeleteVehicle = {},
                    onSaveFuelEntry = {},
                    onDeleteFuelEntry = {},
                    onSaveExpense = {},
                    onDeleteExpense = {},
                    onRecordGeneratedReport = {},
                    onBack = {},
                    onSaveBudget = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        val rootBounds = composeTestRule.onRoot().getUnclippedBoundsInRoot()
        val initialHeaderBounds = composeTestRule.onNodeWithTag("expense_top_header").getUnclippedBoundsInRoot()
        val initialNavBounds = composeTestRule.onNodeWithTag("expense_bottom_nav_bar").getUnclippedBoundsInRoot()

        // Full-width flush header & bottom bar with zero outer horizontal frame
        assertEquals(0f, initialHeaderBounds.left.value, 0.5f)
        assertEquals(rootBounds.right.value, initialHeaderBounds.right.value, 0.5f)
        assertEquals(0f, initialNavBounds.left.value, 0.5f)
        assertEquals(rootBounds.right.value, initialNavBounds.right.value, 0.5f)
        assertEquals(rootBounds.bottom.value, initialNavBounds.bottom.value, 0.5f)

        // Switching across all 5 Expense Manager tabs never shifts header or bottom bar
        listOf(
            "expense_tab_ACCOUNTS",
            "expense_tab_OVERVIEW",
            "expense_tab_BUDGETS",
            "expense_tab_MORE",
            "expense_tab_HOME"
        ).forEach { tabTag ->
            composeTestRule.onNodeWithTag(tabTag).performClick()
            composeTestRule.waitForIdle()
            val headerNow = composeTestRule.onNodeWithTag("expense_top_header").getUnclippedBoundsInRoot()
            val navNow = composeTestRule.onNodeWithTag("expense_bottom_nav_bar").getUnclippedBoundsInRoot()
            assertEquals("Header left shifted on $tabTag", initialHeaderBounds.left.value, headerNow.left.value, 0.5f)
            assertEquals("Header right shifted on $tabTag", initialHeaderBounds.right.value, headerNow.right.value, 0.5f)
            assertEquals("Nav left shifted on $tabTag", initialNavBounds.left.value, navNow.left.value, 0.5f)
            assertEquals("Nav right shifted on $tabTag", initialNavBounds.right.value, navNow.right.value, 0.5f)
            assertEquals("Nav bottom shifted on $tabTag", initialNavBounds.bottom.value, navNow.bottom.value, 0.5f)
        }

        // Open full-screen Transaction screen and verify Hindi labels + zero shift across खर्च / आय / ट्रांसफर
        composeTestRule.onNodeWithTag("spendee_add_fab").performClick()
        composeTestRule.waitForIdle()

        val sheetBounds = composeTestRule.onNodeWithTag("spendee_add_transaction_sheet").getUnclippedBoundsInRoot()
        assertEquals(0f, sheetBounds.left.value, 0.5f)
        assertEquals(0f, sheetBounds.top.value, 0.5f)
        assertEquals(rootBounds.right.value, sheetBounds.right.value, 0.5f)
        assertEquals(rootBounds.bottom.value, sheetBounds.bottom.value, 0.5f)

        composeTestRule.onNodeWithTag("tx_type_EXPENSE")
            .assertIsDisplayed()
            .assertTextContains("खर्च")
        composeTestRule.onNodeWithTag("tx_type_INCOME")
            .assertIsDisplayed()
            .assertTextContains("आय")
        composeTestRule.onNodeWithTag("tx_type_TRANSFER")
            .assertIsDisplayed()
            .assertTextContains("ट्रांसफर")

        val txHeaderBefore = composeTestRule.onNodeWithTag("tx_top_header").getUnclippedBoundsInRoot()
        val txBottomNavBefore = composeTestRule.onNodeWithTag("tx_bottom_nav_bar").getUnclippedBoundsInRoot()
        val expenseTabBefore = composeTestRule.onNodeWithTag("tx_type_EXPENSE").getUnclippedBoundsInRoot()
        val incomeTabBefore = composeTestRule.onNodeWithTag("tx_type_INCOME").getUnclippedBoundsInRoot()
        val transferTabBefore = composeTestRule.onNodeWithTag("tx_type_TRANSFER").getUnclippedBoundsInRoot()
        val saveBtnBefore = composeTestRule.onNodeWithTag("save_tx_button").getUnclippedBoundsInRoot()
        val currencyBefore = composeTestRule.onNodeWithTag("tx_currency_selector").getUnclippedBoundsInRoot()

        // All bottom nav items and save button stay strictly inside viewport
        assertTrue(expenseTabBefore.left.value >= 0f && transferTabBefore.right.value <= rootBounds.right.value + 0.5f)
        assertTrue(saveBtnBefore.right.value <= rootBounds.right.value + 0.5f)
        assertTrue(currencyBefore.right.value <= rootBounds.right.value + 0.5f)

        // Switching between खर्च -> आय -> ट्रांसफर -> खर्च keeps header, bottom nav, tabs, and save CTA rock-steady
        listOf("tx_type_INCOME", "tx_type_TRANSFER", "tx_type_EXPENSE").forEach { typeTag ->
            composeTestRule.onNodeWithTag(typeTag).performClick()
            composeTestRule.waitForIdle()

            val txHeaderNow = composeTestRule.onNodeWithTag("tx_top_header").getUnclippedBoundsInRoot()
            val txBottomNavNow = composeTestRule.onNodeWithTag("tx_bottom_nav_bar").getUnclippedBoundsInRoot()
            val expNow = composeTestRule.onNodeWithTag("tx_type_EXPENSE").getUnclippedBoundsInRoot()
            val incNow = composeTestRule.onNodeWithTag("tx_type_INCOME").getUnclippedBoundsInRoot()
            val trNow = composeTestRule.onNodeWithTag("tx_type_TRANSFER").getUnclippedBoundsInRoot()
            val saveNow = composeTestRule.onNodeWithTag("save_tx_button").getUnclippedBoundsInRoot()

            assertEquals("Header shifted on $typeTag", txHeaderBefore.left.value, txHeaderNow.left.value, 0.5f)
            assertEquals("Header right shifted on $typeTag", txHeaderBefore.right.value, txHeaderNow.right.value, 0.5f)
            assertEquals("Bottom nav left shifted on $typeTag", txBottomNavBefore.left.value, txBottomNavNow.left.value, 0.5f)
            assertEquals("Bottom nav top shifted on $typeTag", txBottomNavBefore.top.value, txBottomNavNow.top.value, 0.5f)
            assertEquals("Expense tab shifted on $typeTag", expenseTabBefore.left.value, expNow.left.value, 0.5f)
            assertEquals("Expense tab width shifted on $typeTag", expenseTabBefore.right.value, expNow.right.value, 0.5f)
            assertEquals("Income tab shifted on $typeTag", incomeTabBefore.left.value, incNow.left.value, 0.5f)
            assertEquals("Income tab width shifted on $typeTag", incomeTabBefore.right.value, incNow.right.value, 0.5f)
            assertEquals("Transfer tab shifted on $typeTag", transferTabBefore.left.value, trNow.left.value, 0.5f)
            assertEquals("Transfer tab width shifted on $typeTag", transferTabBefore.right.value, trNow.right.value, 0.5f)
            assertEquals("Save button shifted on $typeTag", saveBtnBefore.left.value, saveNow.left.value, 0.5f)
            assertEquals("Save button right shifted on $typeTag", saveBtnBefore.right.value, saveNow.right.value, 0.5f)
        }

        // Typing a large amount never shifts the currency selector or overflows horizontally
        composeTestRule.onNodeWithTag("tx_amount_input").performTextInput("987654.50")
        composeTestRule.waitForIdle()
        val currencyAfterTyping = composeTestRule.onNodeWithTag("tx_currency_selector").getUnclippedBoundsInRoot()
        assertEquals(currencyBefore.left.value, currencyAfterTyping.left.value, 0.5f)
        assertEquals(currencyBefore.right.value, currencyAfterTyping.right.value, 0.5f)
        assertTrue(currencyAfterTyping.right.value <= rootBounds.right.value + 0.5f)
    }

    @Test
    @Config(qualifiers = "w360dp-h740dp")
    fun spendeeTransactionSheet_standardMobileWidth_fillsScreenWithoutCenterFrame() {
        LanguagePreferences.setLanguage(context, SupportedLanguage.HINDI)
        composeTestRule.setContent {
            TvaThemeProvider {
                com.techvehicle.app.ui.components.expense.SpendeeAddTransactionSheet(
                    initialExpense = null,
                    vehicles = emptyList(),
                    preselectedVehicleId = null,
                    customCategories = emptyList(),
                    onAddCustomCategory = {},
                    onSwitchToFuelLog = {},
                    onSave = {},
                    onDismiss = {},
                    isHindi = true
                )
            }
        }
        composeTestRule.waitForIdle()

        val rootBounds = composeTestRule.onRoot().getUnclippedBoundsInRoot()
        val sheetBounds = composeTestRule.onNodeWithTag("spendee_add_transaction_sheet").getUnclippedBoundsInRoot()
        assertEquals(0f, sheetBounds.left.value, 0.5f)
        assertEquals(rootBounds.right.value, sheetBounds.right.value, 0.5f)
        assertEquals(rootBounds.bottom.value, sheetBounds.bottom.value, 0.5f)
        assertTrue((sheetBounds.right - sheetBounds.left) >= 359.dp)
    }
}
