package com.techvehicle.app.data.analytics

import com.techvehicle.app.data.local.ExpenseBudgetEntity
import com.techvehicle.app.data.local.ExpenseEntity
import com.techvehicle.app.data.local.FuelEntryEntity
import com.techvehicle.app.data.local.VehicleEntity
import com.techvehicle.app.data.model.AccountBalanceSummary
import com.techvehicle.app.data.model.BudgetProgressItem
import com.techvehicle.app.data.model.CashFlowSummary
import com.techvehicle.app.data.model.CategoryBreakdownSlice
import com.techvehicle.app.data.model.DailyChartPoint
import com.techvehicle.app.data.model.DashboardKpiSummary
import com.techvehicle.app.data.model.DateGroupedTransactions
import com.techvehicle.app.data.model.ExpenseCategory
import com.techvehicle.app.data.model.ExpenseDateFilterPreset
import com.techvehicle.app.data.model.ExpenseDateWindow
import com.techvehicle.app.data.model.ExpenseSortOption
import com.techvehicle.app.data.model.FintechCategoryCatalog
import com.techvehicle.app.data.model.FuelEntryMetrics
import com.techvehicle.app.data.model.InsightTone
import com.techvehicle.app.data.model.LedgerRecordItem
import com.techvehicle.app.data.model.ManagedFuelType
import com.techvehicle.app.data.model.ManagedVehicleType
import com.techvehicle.app.data.model.MileageChartPoint
import com.techvehicle.app.data.model.MonthlyCashFlowBarPoint
import com.techvehicle.app.data.model.MonthlyComparisonPoint
import com.techvehicle.app.data.model.SmartInsightItem
import com.techvehicle.app.data.model.StatementPeriodTab
import com.techvehicle.app.data.model.StatementPeriodTotals
import com.techvehicle.app.data.model.TrendComparisonPoint
import com.techvehicle.app.data.model.VehicleComparisonSummary
import com.techvehicle.app.data.model.formatInr
import com.techvehicle.app.data.model.formatQuantity
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters
import java.util.Locale

data class ValidationResult(
    val isValid: Boolean,
    val errorMessage: String? = null
)

object ExpenseAnalyticsEngine {

    private val isoDateFormatter: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    fun parseLocalDateOrNull(raw: String?): LocalDate? {
        val text = raw?.trim().orEmpty()
        if (text.length < 10) return null
        return runCatching { LocalDate.parse(text.take(10), isoDateFormatter) }.getOrNull()
    }

    fun resolveDateWindow(
        preset: ExpenseDateFilterPreset,
        customStart: String = "",
        customEnd: String = "",
        today: LocalDate = LocalDate.now()
    ): ExpenseDateWindow {
        return when (preset) {
            ExpenseDateFilterPreset.TODAY -> {
                val d = today.format(isoDateFormatter)
                ExpenseDateWindow(preset, d, d, "Today ($d)")
            }
            ExpenseDateFilterPreset.LAST_7_DAYS -> {
                val start = today.minusDays(6).format(isoDateFormatter)
                val end = today.format(isoDateFormatter)
                ExpenseDateWindow(preset, start, end, "Last 7 Days")
            }
            ExpenseDateFilterPreset.LAST_30_DAYS -> {
                val start = today.minusDays(29).format(isoDateFormatter)
                val end = today.format(isoDateFormatter)
                ExpenseDateWindow(preset, start, end, "Last 30 Days")
            }
            ExpenseDateFilterPreset.THIS_MONTH -> {
                val ym = YearMonth.from(today)
                val start = ym.atDay(1).format(isoDateFormatter)
                val end = ym.atEndOfMonth().format(isoDateFormatter)
                ExpenseDateWindow(preset, start, end, "${ym.month.name.lowercase().replaceFirstChar { it.uppercase() }} ${ym.year}")
            }
            ExpenseDateFilterPreset.PREVIOUS_MONTH -> {
                val ym = YearMonth.from(today).minusMonths(1)
                val start = ym.atDay(1).format(isoDateFormatter)
                val end = ym.atEndOfMonth().format(isoDateFormatter)
                ExpenseDateWindow(preset, start, end, "${ym.month.name.lowercase().replaceFirstChar { it.uppercase() }} ${ym.year}")
            }
            ExpenseDateFilterPreset.CUSTOM -> {
                val start = parseLocalDateOrNull(customStart)?.format(isoDateFormatter)
                val end = parseLocalDateOrNull(customEnd)?.format(isoDateFormatter)
                val label = when {
                    start != null && end != null -> "$start to $end"
                    start != null -> "From $start"
                    end != null -> "Up to $end"
                    else -> "Custom Range"
                }
                ExpenseDateWindow(preset, start, end, label)
            }
            ExpenseDateFilterPreset.ALL_TIME -> {
                ExpenseDateWindow(preset, null, null, "All Time")
            }
        }
    }

    fun isDateInWindow(dateStr: String, window: ExpenseDateWindow): Boolean {
        val date = parseLocalDateOrNull(dateStr) ?: return window.preset == ExpenseDateFilterPreset.ALL_TIME
        val start = parseLocalDateOrNull(window.startDate)
        val end = parseLocalDateOrNull(window.endDate)
        if (start != null && date.isBefore(start)) return false
        if (end != null && date.isAfter(end)) return false
        return true
    }

    fun filterFuelEntries(
        entries: List<FuelEntryEntity>,
        selectedVehicleId: String?,
        window: ExpenseDateWindow
    ): List<FuelEntryEntity> {
        return entries.filter { entry ->
            (selectedVehicleId == null || entry.vehicleId == selectedVehicleId) &&
                isDateInWindow(entry.date, window)
        }
    }

    fun filterExpenses(
        expenses: List<ExpenseEntity>,
        selectedVehicle: VehicleEntity?,
        window: ExpenseDateWindow
    ): List<ExpenseEntity> {
        return expenses.filter { exp ->
            val matchesVehicle = if (selectedVehicle == null) {
                true
            } else {
                exp.vehicleId == selectedVehicle.id ||
                    (exp.vehicleId.isBlank() &&
                        (exp.vehicleName.equals(selectedVehicle.name, ignoreCase = true) ||
                            (selectedVehicle.registrationNumber.isNotBlank() &&
                                exp.vehicleName.contains(selectedVehicle.registrationNumber, ignoreCase = true))))
            }
            matchesVehicle && isDateInWindow(exp.date, window)
        }
    }

    fun validateVehicleInput(
        name: String,
        odometerKm: Double?,
        engineHours: Double?
    ): ValidationResult {
        if (name.trim().isEmpty()) {
            return ValidationResult(false, "Vehicle name is required.")
        }
        if (odometerKm != null && odometerKm < 0.0) {
            return ValidationResult(false, "Odometer reading cannot be negative.")
        }
        if (engineHours != null && engineHours < 0.0) {
            return ValidationResult(false, "Engine hours cannot be negative.")
        }
        return ValidationResult(true)
    }

    fun validateFuelEntryInput(
        vehicle: VehicleEntity?,
        date: String,
        dateTimeIso: String,
        quantity: Double?,
        totalCostInr: Double?,
        odometerKm: Double?,
        engineHours: Double?,
        existingEntriesForVehicle: List<FuelEntryEntity>,
        editingEntryId: String? = null
    ): ValidationResult {
        if (vehicle == null) {
            return ValidationResult(false, "Please select or add a vehicle first.")
        }
        if (parseLocalDateOrNull(date) == null) {
            return ValidationResult(false, "Enter a valid date (YYYY-MM-DD).")
        }
        if (quantity == null || quantity <= 0.0) {
            return ValidationResult(false, "Fuel quantity must be greater than 0.")
        }
        if (totalCostInr == null || totalCostInr < 0.0) {
            return ValidationResult(false, "Total fuel cost cannot be negative.")
        }
        if (odometerKm != null && odometerKm < 0.0) {
            return ValidationResult(false, "Odometer reading cannot be negative.")
        }
        if (engineHours != null && engineHours < 0.0) {
            return ValidationResult(false, "Engine hours cannot be negative.")
        }

        val otherChronological = existingEntriesForVehicle
            .filter { it.id != editingEntryId && it.vehicleId == vehicle.id }
            .sortedBy { it.dateTimeIso.ifBlank { it.date } }
        val currentSortKey = dateTimeIso.ifBlank { date }

        if (odometerKm != null) {
            val prevWithOdo = otherChronological
                .filter { it.dateTimeIso.ifBlank { it.date } <= currentSortKey && it.odometerKm != null }
                .maxByOrNull { it.dateTimeIso.ifBlank { it.date } }
            if (prevWithOdo?.odometerKm != null && odometerKm < prevWithOdo.odometerKm) {
                return ValidationResult(
                    false,
                    "Odometer (${formatQuantity(odometerKm)} KM) cannot be lower than previous reading (${formatQuantity(prevWithOdo.odometerKm)} KM on ${prevWithOdo.date})."
                )
            }
            val nextWithOdo = otherChronological
                .filter { it.dateTimeIso.ifBlank { it.date } > currentSortKey && it.odometerKm != null }
                .minByOrNull { it.dateTimeIso.ifBlank { it.date } }
            if (nextWithOdo?.odometerKm != null && odometerKm > nextWithOdo.odometerKm) {
                return ValidationResult(
                    false,
                    "Odometer (${formatQuantity(odometerKm)} KM) exceeds newer log (${formatQuantity(nextWithOdo.odometerKm)} KM on ${nextWithOdo.date})."
                )
            }
        }

        if (engineHours != null) {
            val prevWithHours = otherChronological
                .filter { it.dateTimeIso.ifBlank { it.date } <= currentSortKey && it.engineHours != null }
                .maxByOrNull { it.dateTimeIso.ifBlank { it.date } }
            if (prevWithHours?.engineHours != null && engineHours < prevWithHours.engineHours) {
                return ValidationResult(
                    false,
                    "Engine hours (${formatQuantity(engineHours)} hrs) cannot be lower than previous reading (${formatQuantity(prevWithHours.engineHours)} hrs on ${prevWithHours.date})."
                )
            }
            val nextWithHours = otherChronological
                .filter { it.dateTimeIso.ifBlank { it.date } > currentSortKey && it.engineHours != null }
                .minByOrNull { it.dateTimeIso.ifBlank { it.date } }
            if (nextWithHours?.engineHours != null && engineHours > nextWithHours.engineHours) {
                return ValidationResult(
                    false,
                    "Engine hours (${formatQuantity(engineHours)} hrs) exceed newer log (${formatQuantity(nextWithHours.engineHours)} hrs on ${nextWithHours.date})."
                )
            }
        }

        return ValidationResult(true)
    }

    fun validateExpenseInput(
        title: String,
        date: String,
        amountInr: Double?,
        vehicleName: String
    ): ValidationResult {
        if (title.trim().isEmpty()) {
            return ValidationResult(false, "Expense description is required.")
        }
        if (vehicleName.trim().isEmpty()) {
            return ValidationResult(false, "Please select a vehicle.")
        }
        if (parseLocalDateOrNull(date) == null) {
            return ValidationResult(false, "Enter a valid date (YYYY-MM-DD).")
        }
        if (amountInr == null || amountInr <= 0.0) {
            return ValidationResult(false, "Amount must be greater than ₹0.")
        }
        return ValidationResult(true)
    }

    /**
     * Computes per-entry efficiency using full-tank-to-full-tank for Petrol/Diesel/Hybrid/CNG,
     * kWh/100 KM for Electric vehicles, and L/Hour for JCB when engine hours are tracked.
     */
    fun computeEntryMetricsMap(
        vehicleEntriesChronological: List<FuelEntryEntity>
    ): Map<String, FuelEntryMetrics> {
        if (vehicleEntriesChronological.isEmpty()) return emptyMap()
        val sorted = vehicleEntriesChronological.sortedWith(
            compareBy<FuelEntryEntity> { it.dateTimeIso.ifBlank { it.date } }.thenBy { it.id }
        )
        val result = linkedMapOf<String, FuelEntryMetrics>()

        // Track full-tank anchor index for liquid/CNG vehicles
        var lastFullTankIndex: Int? = null
        // Track EV odometer anchor
        var lastEvAnchorIndex: Int? = null
        // Track JCB engine-hour anchor
        var lastHourAnchorIndex: Int? = null

        sorted.forEachIndexed { index, entry ->
            val vehicleType = ManagedVehicleType.fromId(entry.vehicleType)
            val fuelType = ManagedFuelType.fromId(entry.fuelType)

            var mileageValue: Double? = null
            var mileageUnit = fuelType.mileageUnitLabel
            var status = "Baseline log recorded"

            when {
                vehicleType == ManagedVehicleType.JCB && entry.engineHours != null -> {
                    val prevIdx = lastHourAnchorIndex
                    if (prevIdx != null) {
                        val prevEntry = sorted[prevIdx]
                        val deltaHours = (entry.engineHours - (prevEntry.engineHours ?: 0.0))
                        val fuelUsed = sorted.subList(prevIdx + 1, index + 1).sumOf { it.quantity }
                        if (deltaHours > 0.0 && fuelUsed > 0.0) {
                            mileageValue = fuelUsed / deltaHours
                            mileageUnit = "L/Hr"
                            status = "Calculated over ${formatQuantity(deltaHours)} working hrs"
                        } else {
                            status = "Need increasing engine hours"
                        }
                    } else {
                        status = "First engine-hour baseline"
                    }
                    lastHourAnchorIndex = index
                }
                fuelType == ManagedFuelType.ELECTRIC -> {
                    mileageUnit = "kWh/100 KM"
                    if (entry.odometerKm != null) {
                        val prevIdx = lastEvAnchorIndex
                        if (prevIdx != null) {
                            val prevEntry = sorted[prevIdx]
                            val deltaKm = entry.odometerKm - (prevEntry.odometerKm ?: 0.0)
                            val kwhUsed = sorted.subList(prevIdx + 1, index + 1).sumOf { it.quantity }
                            if (deltaKm > 0.0 && kwhUsed > 0.0) {
                                mileageValue = (kwhUsed / deltaKm) * 100.0
                                status = "Calculated over ${formatQuantity(deltaKm)} KM"
                            } else {
                                status = "Need increasing odometer"
                            }
                        } else {
                            status = "EV odometer baseline"
                        }
                        lastEvAnchorIndex = index
                    } else {
                        status = "Add odometer for kWh/100 KM"
                    }
                }
                else -> {
                    mileageUnit = fuelType.mileageUnitLabel
                    if (entry.isFullTank && entry.odometerKm != null) {
                        val prevFullIdx = lastFullTankIndex
                        if (prevFullIdx != null) {
                            val prevEntry = sorted[prevFullIdx]
                            val prevOdo = prevEntry.odometerKm
                            if (prevOdo != null) {
                                val deltaKm = entry.odometerKm - prevOdo
                                val fuelUsed = sorted.subList(prevFullIdx + 1, index + 1).sumOf { it.quantity }
                                if (deltaKm > 0.0 && fuelUsed > 0.0) {
                                    mileageValue = deltaKm / fuelUsed
                                    status = "Full-tank-to-full-tank (${formatQuantity(deltaKm)} KM)"
                                } else {
                                    status = "Need increasing odometer"
                                }
                            }
                        } else {
                            status = "Full-tank baseline set"
                        }
                        lastFullTankIndex = index
                    } else if (!entry.isFullTank) {
                        status = "Partial refill (included in next full tank)"
                    } else {
                        status = "Odometer needed for mileage"
                    }
                }
            }

            result[entry.id] = FuelEntryMetrics(
                entry = entry,
                mileageValue = mileageValue,
                mileageUnit = mileageUnit,
                efficiencyStatus = status
            )
        }
        return result
    }

    fun computeAllMetricsMap(allFuelEntries: List<FuelEntryEntity>): Map<String, FuelEntryMetrics> {
        return allFuelEntries
            .groupBy { it.vehicleId }
            .values
            .flatMap { vehicleLogs -> computeEntryMetricsMap(vehicleLogs).entries }
            .associate { it.key to it.value }
    }

    fun computeVehicleDistanceAndFuelSpan(
        vehicleEntriesChronological: List<FuelEntryEntity>
    ): VehicleSpanStats {
        val sorted = vehicleEntriesChronological.sortedWith(
            compareBy<FuelEntryEntity> { it.dateTimeIso.ifBlank { it.date } }.thenBy { it.id }
        )
        val odoEntries = sorted.filter { it.odometerKm != null }
        val spanKm = if (odoEntries.size >= 2) {
            ((odoEntries.last().odometerKm ?: 0.0) - (odoEntries.first().odometerKm ?: 0.0)).coerceAtLeast(0.0)
        } else {
            0.0
        }
        // Fuel & cost consumed between first odometer entry and last odometer entry
        val firstOdoIdx = sorted.indexOfFirst { it.odometerKm != null }
        val lastOdoIdx = sorted.indexOfLast { it.odometerKm != null }
        val fuelCostInOdoSpan = if (firstOdoIdx in 0 until lastOdoIdx) {
            sorted.subList(firstOdoIdx + 1, lastOdoIdx + 1).sumOf { it.totalCostInr }
        } else {
            0.0
        }
        val fuelQtyInOdoSpan = if (firstOdoIdx in 0 until lastOdoIdx) {
            sorted.subList(firstOdoIdx + 1, lastOdoIdx + 1).sumOf { it.quantity }
        } else {
            0.0
        }

        // Full-tank-to-full-tank aggregate mileage
        val fullTankOdoEntries = sorted.filter { it.isFullTank && it.odometerKm != null }
        var totalFullTankKm = 0.0
        var totalFullTankFuel = 0.0
        if (fullTankOdoEntries.size >= 2) {
            val firstFullIdx = sorted.indexOfFirst { it.isFullTank && it.odometerKm != null }
            val lastFullIdx = sorted.indexOfLast { it.isFullTank && it.odometerKm != null }
            val km = (sorted[lastFullIdx].odometerKm ?: 0.0) - (sorted[firstFullIdx].odometerKm ?: 0.0)
            val qty = sorted.subList(firstFullIdx + 1, lastFullIdx + 1).sumOf { it.quantity }
            if (km > 0.0 && qty > 0.0) {
                totalFullTankKm = km
                totalFullTankFuel = qty
            }
        }

        // Engine hours span (for JCB / heavy equipment)
        val hourEntries = sorted.filter { it.engineHours != null }
        val workingHours = if (hourEntries.size >= 2) {
            ((hourEntries.last().engineHours ?: 0.0) - (hourEntries.first().engineHours ?: 0.0)).coerceAtLeast(0.0)
        } else {
            0.0
        }
        val firstHrIdx = sorted.indexOfFirst { it.engineHours != null }
        val lastHrIdx = sorted.indexOfLast { it.engineHours != null }
        val fuelUsedInHoursSpan = if (firstHrIdx in 0 until lastHrIdx) {
            sorted.subList(firstHrIdx + 1, lastHrIdx + 1).sumOf { it.quantity }
        } else {
            0.0
        }
        val fuelCostInHoursSpan = if (firstHrIdx in 0 until lastHrIdx) {
            sorted.subList(firstHrIdx + 1, lastHrIdx + 1).sumOf { it.totalCostInr }
        } else {
            0.0
        }

        return VehicleSpanStats(
            spanKm = spanKm,
            fuelCostInOdoSpan = fuelCostInOdoSpan,
            fuelQtyInOdoSpan = fuelQtyInOdoSpan,
            fullTankKm = totalFullTankKm,
            fullTankFuel = totalFullTankFuel,
            workingHours = workingHours,
            fuelUsedInHoursSpan = fuelUsedInHoursSpan,
            fuelCostInHoursSpan = fuelCostInHoursSpan
        )
    }

    fun computeDashboardKpis(
        selectedVehicle: VehicleEntity?,
        allVehicles: List<VehicleEntity>,
        filteredFuelEntries: List<FuelEntryEntity>,
        filteredExpenses: List<ExpenseEntity>,
        window: ExpenseDateWindow
    ): DashboardKpiSummary {
        val expenseOnlyRecords = filteredExpenses.filter { it.isExpenseTransaction }
        val manualFuelExpenses = expenseOnlyRecords.filter {
            ExpenseCategory.fromLabel(it.category) == ExpenseCategory.FUEL
        }
        val nonFuelExpenses = expenseOnlyRecords.filter {
            ExpenseCategory.fromLabel(it.category) != ExpenseCategory.FUEL
        }

        val totalFuelExpenses = filteredFuelEntries.sumOf { it.totalCostInr } +
            manualFuelExpenses.sumOf { it.effectiveAmountInr }
        val totalOtherExpenses = nonFuelExpenses.sumOf { it.effectiveAmountInr }
        val totalExpenditure = totalFuelExpenses + totalOtherExpenses

        val fuelUnitsMap = linkedMapOf<String, Double>()
        filteredFuelEntries.forEach { entry ->
            fuelUnitsMap[entry.unit] = (fuelUnitsMap[entry.unit] ?: 0.0) + entry.quantity
        }
        val fuelConsumedSummary = if (fuelUnitsMap.isEmpty()) {
            "0 L"
        } else {
            fuelUnitsMap.entries.joinToString(" • ") { (unit, qty) ->
                "${formatQuantity(qty)} $unit"
            }
        }

        // Group fuel entries by vehicleId so spans never mix across vehicles
        val entriesByVehicle = filteredFuelEntries.groupBy { it.vehicleId }
        val spanByVehicle = entriesByVehicle.mapValues { (_, list) ->
            computeVehicleDistanceAndFuelSpan(list)
        }

        // Mileage summary (unit-pure!)
        val activeFuelTypes = if (selectedVehicle != null) {
            setOf(ManagedFuelType.fromId(selectedVehicle.fuelType))
        } else {
            filteredFuelEntries.map { ManagedFuelType.fromId(it.fuelType) }.toSet()
        }
        val isSingleFuelUnitClass = activeFuelTypes.map { it.mileageUnitLabel }.distinct().size <= 1
        val isJcbOnly = selectedVehicle?.let { ManagedVehicleType.fromId(it.vehicleType) == ManagedVehicleType.JCB }
            ?: (allVehicles.isNotEmpty() && allVehicles.all { ManagedVehicleType.fromId(it.vehicleType) == ManagedVehicleType.JCB })

        var mileageDisplay = "Need 2 full tanks"
        var averageMileageNumeric: Double? = null
        var mileageUnitLabel = ""

        if (isJcbOnly) {
            val totalHrs = spanByVehicle.values.sumOf { it.workingHours }
            val totalL = spanByVehicle.values.sumOf { it.fuelUsedInHoursSpan }
            mileageUnitLabel = "L/Hr"
            if (totalHrs > 0.0 && totalL > 0.0) {
                val lPerHr = totalL / totalHrs
                averageMileageNumeric = lPerHr
                mileageDisplay = "${String.format(Locale.US, "%.2f", lPerHr)} L/Hr"
            } else {
                mileageDisplay = "Need 2 hour logs"
            }
        } else if (activeFuelTypes == setOf(ManagedFuelType.ELECTRIC)) {
            val km = spanByVehicle.values.sumOf { it.spanKm }
            val kwh = spanByVehicle.values.sumOf { it.fuelQtyInOdoSpan }
            mileageUnitLabel = "kWh/100 KM"
            if (km > 0.0 && kwh > 0.0) {
                val efficiency = (kwh / km) * 100.0
                averageMileageNumeric = efficiency
                mileageDisplay = "${String.format(Locale.US, "%.1f", efficiency)} kWh/100km"
            } else {
                mileageDisplay = "Need 2 EV logs"
            }
        } else if (isSingleFuelUnitClass) {
            val unit = activeFuelTypes.firstOrNull()?.mileageUnitLabel ?: "KM/L"
            mileageUnitLabel = unit
            val ftKm = spanByVehicle.values.sumOf { it.fullTankKm }
            val ftFuel = spanByVehicle.values.sumOf { it.fullTankFuel }
            if (ftKm > 0.0 && ftFuel > 0.0) {
                val avg = ftKm / ftFuel
                averageMileageNumeric = avg
                mileageDisplay = "${String.format(Locale.US, "%.2f", avg)} $unit"
            } else {
                mileageDisplay = "Need 2 full tanks"
            }
        } else {
            mileageDisplay = "Mixed units (select vehicle)"
        }

        // Fuel cost per KM (sum distance spans across vehicles with valid odo spans)
        val totalSpanKm = spanByVehicle.values.sumOf { it.spanKm }
        val totalSpanFuelCost = spanByVehicle.values.sumOf { it.fuelCostInOdoSpan }
        val fuelCostPerKmNumeric = if (totalSpanKm > 0.0 && totalSpanFuelCost > 0.0) {
            totalSpanFuelCost / totalSpanKm
        } else {
            null
        }
        val fuelCostPerKmDisplay = if (fuelCostPerKmNumeric != null) {
            "${formatInr(fuelCostPerKmNumeric)}/km"
        } else {
            "Insufficient odo"
        }

        // Average daily expense over active window days (or active span of dates)
        val dayCount = computeEffectiveDayCount(filteredFuelEntries, filteredExpenses, window)
        val avgDaily = if (dayCount > 0 && totalExpenditure > 0.0) {
            totalExpenditure / dayCount
        } else {
            0.0
        }

        val totalWorkingHours = spanByVehicle.values.sumOf { it.workingHours }
        val totalHoursFuelCost = spanByVehicle.values.sumOf { it.fuelCostInHoursSpan }
        val totalHoursFuelUsed = spanByVehicle.values.sumOf { it.fuelUsedInHoursSpan }
        val workingHoursCostPerHour = if (totalWorkingHours > 0.0 && totalHoursFuelCost > 0.0) {
            totalHoursFuelCost / totalWorkingHours
        } else {
            null
        }
        val workingHoursFuelPerHour = if (totalWorkingHours > 0.0 && totalHoursFuelUsed > 0.0) {
            totalHoursFuelUsed / totalWorkingHours
        } else {
            null
        }
        val hasJcb = (selectedVehicle != null &&
            ManagedVehicleType.fromId(selectedVehicle.vehicleType) == ManagedVehicleType.JCB) ||
            (selectedVehicle == null && allVehicles.any {
                ManagedVehicleType.fromId(it.vehicleType) == ManagedVehicleType.JCB
            }) ||
            totalWorkingHours > 0.0

        return DashboardKpiSummary(
            totalExpenditureInr = totalExpenditure,
            totalFuelExpensesInr = totalFuelExpenses,
            fuelConsumedSummary = fuelConsumedSummary,
            totalFuelUnitsByType = fuelUnitsMap,
            totalOtherExpensesInr = totalOtherExpenses,
            averageMileageDisplay = mileageDisplay,
            averageMileageNumeric = averageMileageNumeric,
            mileageUnitLabel = mileageUnitLabel,
            fuelCostPerKmDisplay = fuelCostPerKmDisplay,
            fuelCostPerKmNumeric = fuelCostPerKmNumeric,
            averageDailyExpenseInr = avgDaily,
            totalWorkingHours = totalWorkingHours,
            workingHoursCostPerHour = workingHoursCostPerHour,
            workingHoursFuelPerHour = workingHoursFuelPerHour,
            showWorkingHoursCard = hasJcb
        )
    }

    private fun computeEffectiveDayCount(
        fuelEntries: List<FuelEntryEntity>,
        expenses: List<ExpenseEntity>,
        window: ExpenseDateWindow
    ): Int {
        val start = parseLocalDateOrNull(window.startDate)
        val end = parseLocalDateOrNull(window.endDate)
        if (start != null && end != null && !end.isBefore(start)) {
            val today = LocalDate.now()
            val cappedEnd = if (end.isAfter(today)) today else end
            val effectiveDays = if (!cappedEnd.isBefore(start)) {
                ChronoUnit.DAYS.between(start, cappedEnd).toInt() + 1
            } else {
                ChronoUnit.DAYS.between(start, end).toInt() + 1
            }
            return effectiveDays.coerceAtLeast(1)
        }
        val allDates = (fuelEntries.mapNotNull { parseLocalDateOrNull(it.date) } +
            expenses.mapNotNull { parseLocalDateOrNull(it.date) })
        if (allDates.isEmpty()) return 0
        val minDate = allDates.minOrNull()!!
        val maxDate = allDates.maxOrNull()!!
        return (ChronoUnit.DAYS.between(minDate, maxDate).toInt() + 1).coerceAtLeast(1)
    }

    // Graph A: Daily Fuel Expense Chart
    fun buildDailyFuelExpenseSeries(
        filteredFuelEntries: List<FuelEntryEntity>
    ): List<DailyChartPoint> {
        return filteredFuelEntries
            .groupBy { it.date }
            .toSortedMap()
            .map { (date, list) ->
                val shortDate = date.takeLast(5) // MM-DD
                val totalQty = list.sumOf { it.quantity }
                val unit = list.map { it.unit }.distinct().singleOrNull() ?: ""
                DailyChartPoint(
                    date = date,
                    label = shortDate,
                    value = list.sumOf { it.totalCostInr },
                    unit = "₹",
                    secondaryLabel = if (unit.isNotEmpty()) "${formatQuantity(totalQty)} $unit" else "${list.size} logs"
                )
            }
    }

    // Graph B: Monthly Expense Comparison (Fuel vs Service & Maintenance vs Other)
    fun buildMonthlyComparisonSeries(
        allFuelForVehicle: List<FuelEntryEntity>,
        allExpensesForVehicle: List<ExpenseEntity>
    ): List<MonthlyComparisonPoint> {
        val onlyExpenses = allExpensesForVehicle.filter { it.isExpenseTransaction }
        val months = sortedSetOf<String>()
        allFuelForVehicle.forEach { if (it.date.length >= 7) months.add(it.date.take(7)) }
        onlyExpenses.forEach { if (it.date.length >= 7) months.add(it.date.take(7)) }

        return months.toList().takeLast(6).map { ym ->
            val fuelSum = allFuelForVehicle.filter { it.date.startsWith(ym) }.sumOf { it.totalCostInr }
            val monthExpenses = onlyExpenses.filter { it.date.startsWith(ym) }
            val manualFuel = monthExpenses
                .filter { ExpenseCategory.fromLabel(it.category) == ExpenseCategory.FUEL }
                .sumOf { it.effectiveAmountInr }
            val serviceSum = monthExpenses
                .filter { ExpenseCategory.fromLabel(it.category).isServiceGroup }
                .sumOf { it.effectiveAmountInr }
            val otherSum = monthExpenses
                .filter {
                    val c = ExpenseCategory.fromLabel(it.category)
                    c != ExpenseCategory.FUEL && !c.isServiceGroup
                }
                .sumOf { it.effectiveAmountInr }

            MonthlyComparisonPoint(
                monthKey = ym,
                label = formatYearMonthLabel(ym),
                fuelInr = fuelSum + manualFuel,
                serviceInr = serviceSum,
                otherInr = otherSum
            )
        }
    }

    // Graph C: Fuel Consumption Chart (L/KG/kWh) - returns unit & points cleanly
    fun buildFuelConsumptionSeries(
        filteredFuelEntries: List<FuelEntryEntity>,
        preferredUnit: String? = null
    ): Pair<String, List<DailyChartPoint>> {
        val availableUnits = filteredFuelEntries.map { it.unit }.distinct()
        if (availableUnits.isEmpty()) return "L" to emptyList()
        val targetUnit = preferredUnit?.takeIf { it in availableUnits } ?: availableUnits.first()
        val points = filteredFuelEntries
            .filter { it.unit == targetUnit }
            .groupBy { it.date }
            .toSortedMap()
            .map { (date, list) ->
                DailyChartPoint(
                    date = date,
                    label = date.takeLast(5),
                    value = list.sumOf { it.quantity },
                    unit = targetUnit,
                    secondaryLabel = formatInr(list.sumOf { it.totalCostInr })
                )
            }
        return targetUnit to points
    }

    // Graph D: Mileage Performance Chart (KM/L, KM/kg, kWh/100 KM, L/Hr - never mixing incompatible units)
    fun buildMileagePerformanceSeries(
        filteredFuelEntries: List<FuelEntryEntity>,
        allVehicleFuelEntries: List<FuelEntryEntity>
    ): Pair<String, List<MileageChartPoint>> {
        val metricsById = computeAllMetricsMap(allVehicleFuelEntries)
        val validPoints = filteredFuelEntries
            .sortedBy { it.dateTimeIso.ifBlank { it.date } }
            .mapNotNull { entry ->
                val metric = metricsById[entry.id] ?: return@mapNotNull null
                val valNum = metric.mileageValue ?: return@mapNotNull null
                MileageChartPoint(
                    label = entry.date.takeLast(5),
                    date = entry.date,
                    value = valNum,
                    unit = metric.mileageUnit
                )
            }
        if (validPoints.isEmpty()) return "" to emptyList()
        val primaryUnit = validPoints.first().unit
        // Keep series unit-pure
        return primaryUnit to validPoints.filter { it.unit == primaryUnit }
    }

    // Graph E: Expense Category Distribution
    fun buildCategoryDistribution(
        filteredFuelEntries: List<FuelEntryEntity>,
        filteredExpenses: List<ExpenseEntity>
    ): List<CategoryBreakdownSlice> {
        val onlyExpenses = filteredExpenses.filter { it.isExpenseTransaction }
        val totals = linkedMapOf<String, Pair<Double, Int>>()

        if (filteredFuelEntries.isNotEmpty()) {
            val sum = filteredFuelEntries.sumOf { it.totalCostInr }
            totals["Fuel"] = sum to filteredFuelEntries.size
        }

        onlyExpenses.forEach { exp ->
            val key = exp.category.trim().ifBlank { "Other Expenses" }
            val prev = totals[key] ?: (0.0 to 0)
            totals[key] = (prev.first + exp.effectiveAmountInr) to (prev.second + 1)
        }

        val grandTotal = totals.values.sumOf { it.first }
        if (grandTotal <= 0.0) return emptyList()

        return totals.entries
            .sortedByDescending { it.value.first }
            .map { (catLabel, pair) ->
                val spec = FintechCategoryCatalog.resolveSpec(catLabel)
                CategoryBreakdownSlice(
                    category = spec.id,
                    labelHi = spec.labelHi,
                    amountInr = pair.first,
                    percentage = (pair.first / grandTotal) * 100.0,
                    count = pair.second
                )
            }
    }

    // Graph F: Daily vs Monthly Expense Trend
    fun buildDailyTrendSeries(
        filteredFuelEntries: List<FuelEntryEntity>,
        filteredExpenses: List<ExpenseEntity>
    ): List<TrendComparisonPoint> {
        val onlyExpenses = filteredExpenses.filter { it.isExpenseTransaction }
        val dates = sortedSetOf<String>()
        filteredFuelEntries.forEach { if (it.date.isNotBlank()) dates.add(it.date) }
        onlyExpenses.forEach { if (it.date.isNotBlank()) dates.add(it.date) }

        return dates.map { date ->
            val fuelSum = filteredFuelEntries.filter { it.date == date }.sumOf { it.totalCostInr } +
                onlyExpenses.filter {
                    it.date == date && ExpenseCategory.fromLabel(it.category) == ExpenseCategory.FUEL
                }.sumOf { it.effectiveAmountInr }
            val otherSum = onlyExpenses.filter {
                it.date == date && ExpenseCategory.fromLabel(it.category) != ExpenseCategory.FUEL
            }.sumOf { it.effectiveAmountInr }
            TrendComparisonPoint(
                label = date.takeLast(5),
                totalInr = fuelSum + otherSum,
                fuelInr = fuelSum,
                otherInr = otherSum
            )
        }
    }

    fun buildMonthlyTrendSeries(
        allFuelForVehicle: List<FuelEntryEntity>,
        allExpensesForVehicle: List<ExpenseEntity>
    ): List<TrendComparisonPoint> {
        return buildMonthlyComparisonSeries(allFuelForVehicle, allExpensesForVehicle).map { m ->
            TrendComparisonPoint(
                label = m.label,
                totalInr = m.totalInr,
                fuelInr = m.fuelInr,
                otherInr = m.serviceInr + m.otherInr
            )
        }
    }

    // Section 7: Smart Insights & Analysis (strictly grounded in actual recorded data)
    fun generateSmartInsights(
        selectedVehicle: VehicleEntity?,
        allVehicles: List<VehicleEntity>,
        allFuelEntries: List<FuelEntryEntity>,
        allExpenses: List<ExpenseEntity>,
        filteredFuelEntries: List<FuelEntryEntity>,
        filteredExpenses: List<ExpenseEntity>,
        today: LocalDate = LocalDate.now()
    ): List<SmartInsightItem> {
        val scopedFuel = if (selectedVehicle == null) allFuelEntries else allFuelEntries.filter { it.vehicleId == selectedVehicle.id }
        val scopedExpenses = (if (selectedVehicle == null) allExpenses else filterExpenses(allExpenses, selectedVehicle, ExpenseDateWindow(ExpenseDateFilterPreset.ALL_TIME, null, null, "All"))).filter { it.isExpenseTransaction }
        val expenseOnlyFiltered = filteredExpenses.filter { it.isExpenseTransaction }

        if (scopedFuel.isEmpty() && scopedExpenses.isEmpty() && filteredFuelEntries.isEmpty() && expenseOnlyFiltered.isEmpty()) {
            return listOf(
                SmartInsightItem(
                    id = "no_data",
                    title = "Not enough data yet for smart insights",
                    titleHi = "स्मार्ट विश्लेषण के लिए अभी पर्याप्त डेटा नहीं है",
                    detail = "Add your vehicle and log fuel or service expenses to unlock real mileage, ₹/KM, and spend trend analysis.",
                    detailHi = "सही माइलेज, प्रति किमी लागत और खर्च विश्लेषण देखने के लिए वाहन जोड़ें व ईंधन/खर्च दर्ज करें।",
                    tone = InsightTone.INFO
                )
            )
        }

        val insights = mutableListOf<SmartInsightItem>()
        val thisYm = YearMonth.from(today)
        val prevYm = thisYm.minusMonths(1)
        val thisPrefix = thisYm.toString()
        val prevPrefix = prevYm.toString()
        val thisLabel = formatYearMonthLabel(thisPrefix)
        val prevLabel = formatYearMonthLabel(prevPrefix)

        val thisFuelSpend = scopedFuel.filter { it.date.startsWith(thisPrefix) }.sumOf { it.totalCostInr } +
            scopedExpenses.filter { it.date.startsWith(thisPrefix) && ExpenseCategory.fromLabel(it.category) == ExpenseCategory.FUEL }.sumOf { it.effectiveAmountInr }
        val prevFuelSpend = scopedFuel.filter { it.date.startsWith(prevPrefix) }.sumOf { it.totalCostInr } +
            scopedExpenses.filter { it.date.startsWith(prevPrefix) && ExpenseCategory.fromLabel(it.category) == ExpenseCategory.FUEL }.sumOf { it.effectiveAmountInr }

        val thisTotalSpend = thisFuelSpend + scopedExpenses.filter {
            it.date.startsWith(thisPrefix) && ExpenseCategory.fromLabel(it.category) != ExpenseCategory.FUEL
        }.sumOf { it.effectiveAmountInr }
        val prevTotalSpend = prevFuelSpend + scopedExpenses.filter {
            it.date.startsWith(prevPrefix) && ExpenseCategory.fromLabel(it.category) != ExpenseCategory.FUEL
        }.sumOf { it.effectiveAmountInr }

        // 1. Month-over-Month total spend comparison
        if (prevTotalSpend > 0.0 && thisTotalSpend > 0.0) {
            val pct = ((thisTotalSpend - prevTotalSpend) / prevTotalSpend) * 100.0
            val absPct = String.format(Locale.US, "%.1f", kotlin.math.abs(pct))
            val directionEn = if (pct >= 0) "increased by $absPct%" else "decreased by $absPct%"
            val directionHi = if (pct >= 0) "$absPct% बढ़ा" else "$absPct% घटा"
            insights += SmartInsightItem(
                id = "mom_total",
                title = "Monthly Spend ($thisLabel vs $prevLabel)",
                titleHi = "मासिक खर्च ($thisLabel बनाम $prevLabel)",
                detail = "Total expenditure $directionEn (${formatInr(thisTotalSpend)} vs ${formatInr(prevTotalSpend)} in $prevLabel).",
                detailHi = "कुल खर्च $directionHi (${formatInr(thisTotalSpend)} बनाम $prevLabel में ${formatInr(prevTotalSpend)})।",
                tone = if (pct > 15.0) InsightTone.WARNING else InsightTone.POSITIVE
            )
        } else {
            insights += SmartInsightItem(
                id = "mom_total_insufficient",
                title = "Monthly Comparison ($thisLabel vs $prevLabel)",
                titleHi = "मासिक तुलना ($thisLabel बनाम $prevLabel)",
                detail = "Insufficient data in $prevLabel or $thisLabel for month-over-month spend comparison.",
                detailHi = "महीना-दर-महीना खर्च तुलना के लिए $prevLabel या $thisLabel में पर्याप्त डेटा उपलब्ध नहीं है।",
                tone = InsightTone.INFO
            )
        }

        // 2. Fuel cost change & Average daily fuel cost
        if (prevFuelSpend > 0.0 && thisFuelSpend > 0.0) {
            val pct = ((thisFuelSpend - prevFuelSpend) / prevFuelSpend) * 100.0
            val absPct = String.format(Locale.US, "%.1f", kotlin.math.abs(pct))
            val dir = if (pct >= 0) "up $absPct%" else "down $absPct%"
            insights += SmartInsightItem(
                id = "mom_fuel",
                title = "Fuel Expenditure Trend ($thisLabel vs $prevLabel)",
                titleHi = "ईंधन खर्च ट्रेंड ($thisLabel बनाम $prevLabel)",
                detail = "Fuel spend is $dir (${formatInr(thisFuelSpend)} vs ${formatInr(prevFuelSpend)}).",
                detailHi = "ईंधन खर्च $dir रहा (${formatInr(thisFuelSpend)} बनाम ${formatInr(prevFuelSpend)})।",
                tone = if (pct > 12.0) InsightTone.WARNING else InsightTone.POSITIVE
            )
        }

        val activeFuelDays = filteredFuelEntries.mapNotNull { parseLocalDateOrNull(it.date) }
        val filteredFuelSum = filteredFuelEntries.sumOf { it.totalCostInr }
        if (activeFuelDays.isNotEmpty() && filteredFuelSum > 0.0) {
            val minD = activeFuelDays.minOrNull()!!
            val maxD = activeFuelDays.maxOrNull()!!
            val spanDays = (ChronoUnit.DAYS.between(minD, maxD).toInt() + 1).coerceAtLeast(1)
            val avgDailyFuel = filteredFuelSum / spanDays
            insights += SmartInsightItem(
                id = "avg_daily_fuel",
                title = "Average Daily Fuel Cost",
                titleHi = "औसत दैनिक ईंधन खर्च",
                detail = "${formatInr(avgDailyFuel)}/day across $spanDays day(s) in the selected period.",
                detailHi = "चयनित अवधि के $spanDays दिनों में औसतन ${formatInr(avgDailyFuel)} प्रतिदिन।",
                tone = InsightTone.INFO
            )
        }

        // 3. Highest Expense Category
        val categoryDist = buildCategoryDistribution(filteredFuelEntries, filteredExpenses)
        categoryDist.firstOrNull()?.let { top ->
            insights += SmartInsightItem(
                id = "top_category",
                title = "Highest Expense Category",
                titleHi = "सबसे अधिक खर्च श्रेणी",
                detail = "${top.category} accounts for ${String.format(Locale.US, "%.1f", top.percentage)}% (${formatInr(top.amountInr)}) across ${top.count} record(s).",
                detailHi = "${top.labelHi} का कुल खर्च में ${String.format(Locale.US, "%.1f", top.percentage)}% (${formatInr(top.amountInr)}) योगदान रहा।",
                tone = InsightTone.INFO
            )
        }

        // 4. Highest Spending Day
        val dailyTrend = buildDailyTrendSeries(filteredFuelEntries, filteredExpenses)
        val peakDay = dailyTrend.maxByOrNull { it.totalInr }
        if (peakDay != null && peakDay.totalInr > 0.0) {
            insights += SmartInsightItem(
                id = "peak_day",
                title = "Highest Spending Day",
                titleHi = "सबसे अधिक खर्च वाला दिन",
                detail = "${peakDay.label} recorded ${formatInr(peakDay.totalInr)} (Fuel ${formatInr(peakDay.fuelInr)} + Other ${formatInr(peakDay.otherInr)}).",
                detailHi = "${peakDay.label} को सर्वाधिक ${formatInr(peakDay.totalInr)} खर्च हुआ।",
                tone = InsightTone.INFO
            )
        }

        // 5. Mileage improvement/reduction & Cost per KM trend
        val (_, mileageSeries) = buildMileagePerformanceSeries(filteredFuelEntries, scopedFuel)
        if (mileageSeries.size >= 2) {
            val firstM = mileageSeries.first()
            val lastM = mileageSeries.last()
            val diff = lastM.value - firstM.value
            val unit = lastM.unit
            // For L/Hr and kWh/100 KM lower is better; for KM/L and KM/kg higher is better
            val lowerIsBetter = unit == "L/Hr" || unit == "kWh/100 KM"
            val improved = if (lowerIsBetter) diff < 0 else diff > 0
            val diffStr = String.format(Locale.US, "%.2f", kotlin.math.abs(diff))
            insights += SmartInsightItem(
                id = "mileage_trend",
                title = "Efficiency Performance (${lastM.unit})",
                titleHi = "माइलेज / दक्षता प्रदर्शन (${lastM.unit})",
                detail = "Changed from ${String.format(Locale.US, "%.2f", firstM.value)} to ${String.format(Locale.US, "%.2f", lastM.value)} $unit (${if (improved) "improved" else "dropped"} by $diffStr $unit).",
                detailHi = "${String.format(Locale.US, "%.2f", firstM.value)} से ${String.format(Locale.US, "%.2f", lastM.value)} $unit (${if (improved) "सुधार" else "कमी"}: $diffStr $unit)।",
                tone = if (improved) InsightTone.POSITIVE else InsightTone.WARNING
            )
        }

        // 6. Unusual Expense Spikes (> 2x average when >= 3 daily or expense records exist)
        val combinedCosts = filteredFuelEntries.map { it.date to it.totalCostInr } +
            expenseOnlyFiltered.map { it.date to it.effectiveAmountInr }
        if (combinedCosts.size >= 3) {
            val avgCost = combinedCosts.map { it.second }.average()
            val spike = combinedCosts.filter { it.second > avgCost * 2.0 }.maxByOrNull { it.second }
            if (spike != null && avgCost > 0.0) {
                insights += SmartInsightItem(
                    id = "spike_alert",
                    title = "Unusual Expense Spike Detected",
                    titleHi = "असामान्य खर्च उछाल",
                    detail = "Entry of ${formatInr(spike.second)} on ${spike.first} is more than 2x your period entry average (${formatInr(avgCost)}).",
                    detailHi = "${spike.first} को ${formatInr(spike.second)} का खर्च आपके औसत (${formatInr(avgCost)}) से दोगुने से अधिक है।",
                    tone = InsightTone.WARNING
                )
            }
        }

        // 7. Highest Spending Vehicle (when All Vehicles selected and >= 2 vehicles exist)
        if (selectedVehicle == null && allVehicles.size >= 2) {
            val comparisons = computeVehicleComparisons(
                vehicles = allVehicles,
                fuelEntries = filteredFuelEntries,
                expenses = filteredExpenses
            )
            comparisons.maxByOrNull { it.totalExpenditureInr }?.takeIf { it.totalExpenditureInr > 0.0 }?.let { topV ->
                insights += SmartInsightItem(
                    id = "top_vehicle",
                    title = "Highest Spending Vehicle",
                    titleHi = "सर्वाधिक खर्च वाला वाहन",
                    detail = "${topV.vehicle.name} (${topV.vehicle.registrationNumber.ifBlank { topV.vehicle.vehicleType }}) spent ${formatInr(topV.totalExpenditureInr)} in this period.",
                    detailHi = "${topV.vehicle.name} पर इस अवधि में सर्वाधिक ${formatInr(topV.totalExpenditureInr)} खर्च हुए।",
                    tone = InsightTone.INFO
                )
            }
        }

        return insights
    }

    fun computeVehicleComparisons(
        vehicles: List<VehicleEntity>,
        fuelEntries: List<FuelEntryEntity>,
        expenses: List<ExpenseEntity>
    ): List<VehicleComparisonSummary> {
        return vehicles.map { vehicle ->
            val vFuel = fuelEntries.filter { it.vehicleId == vehicle.id }
            val vExpenses = expenses.filter {
                it.isExpenseTransaction && (
                    it.vehicleId == vehicle.id ||
                        (it.vehicleId.isBlank() && it.vehicleName.equals(vehicle.name, ignoreCase = true))
                    )
            }
            val manualFuel = vExpenses.filter { ExpenseCategory.fromLabel(it.category) == ExpenseCategory.FUEL }
                .sumOf { it.effectiveAmountInr }
            val fuelCost = vFuel.sumOf { it.totalCostInr } + manualFuel
            val otherCost = vExpenses.filter { ExpenseCategory.fromLabel(it.category) != ExpenseCategory.FUEL }
                .sumOf { it.effectiveAmountInr }
            val totalCost = fuelCost + otherCost

            val fuelType = ManagedFuelType.fromId(vehicle.fuelType)
            val vehicleType = ManagedVehicleType.fromId(vehicle.vehicleType)
            val totalQty = vFuel.sumOf { it.quantity }
            val unit = vFuel.firstOrNull()?.unit ?: fuelType.defaultUnit
            val span = computeVehicleDistanceAndFuelSpan(vFuel)

            val (mileageNumeric, mileageUnit, mileageDisplay) = when {
                vehicleType == ManagedVehicleType.JCB -> {
                    if (span.workingHours > 0.0 && span.fuelUsedInHoursSpan > 0.0) {
                        val lHr = span.fuelUsedInHoursSpan / span.workingHours
                        Triple(lHr, "L/Hr", "${String.format(Locale.US, "%.2f", lHr)} L/Hr")
                    } else {
                        Triple(null, "L/Hr", "Need 2 hour logs")
                    }
                }
                fuelType == ManagedFuelType.ELECTRIC -> {
                    if (span.spanKm > 0.0 && span.fuelQtyInOdoSpan > 0.0) {
                        val eff = (span.fuelQtyInOdoSpan / span.spanKm) * 100.0
                        Triple(eff, "kWh/100 KM", "${String.format(Locale.US, "%.1f", eff)} kWh/100km")
                    } else {
                        Triple(null, "kWh/100 KM", "Need 2 EV logs")
                    }
                }
                else -> {
                    if (span.fullTankKm > 0.0 && span.fullTankFuel > 0.0) {
                        val avg = span.fullTankKm / span.fullTankFuel
                        Triple(avg, fuelType.mileageUnitLabel, "${String.format(Locale.US, "%.2f", avg)} ${fuelType.mileageUnitLabel}")
                    } else {
                        Triple(null, fuelType.mileageUnitLabel, "Need 2 full tanks")
                    }
                }
            }

            val costPerKm = if (span.spanKm > 0.0 && span.fuelCostInOdoSpan > 0.0) {
                span.fuelCostInOdoSpan / span.spanKm
            } else {
                null
            }
            val costPerKmDisplay = costPerKm?.let { "${formatInr(it)}/km" } ?: "N/A"
            val costPerHrDisplay = if (span.workingHours > 0.0 && span.fuelCostInHoursSpan > 0.0) {
                "${formatInr(span.fuelCostInHoursSpan / span.workingHours)}/hr"
            } else {
                null
            }

            VehicleComparisonSummary(
                vehicle = vehicle,
                totalExpenditureInr = totalCost,
                fuelExpensesInr = fuelCost,
                maintenanceAndOtherInr = otherCost,
                fuelConsumedDisplay = "${formatQuantity(totalQty)} $unit",
                fuelConsumedNumeric = totalQty,
                fuelUnit = unit,
                mileageDisplay = mileageDisplay,
                mileageNumeric = mileageNumeric,
                mileageUnit = mileageUnit,
                costPerKmDisplay = costPerKmDisplay,
                costPerKmNumeric = costPerKm,
                workingHours = span.workingHours,
                costPerWorkingHourDisplay = costPerHrDisplay
            )
        }.sortedByDescending { it.totalExpenditureInr }
    }

    fun buildStatementRecords(
        fuelEntries: List<FuelEntryEntity>,
        expenses: List<ExpenseEntity>,
        metricsMap: Map<String, FuelEntryMetrics>,
        searchQuery: String = "",
        vehicleIdFilter: String? = null,
        categoryFilter: String = "ALL",
        sortOption: ExpenseSortOption = ExpenseSortOption.DATE_DESC
    ): List<LedgerRecordItem> {
        val fuelItems = fuelEntries.map { entry ->
            val metric = metricsMap[entry.id]
            val computedMileage = metric?.mileageValue?.let {
                "${String.format(Locale.US, "%.2f", it)} ${metric.mileageUnit}"
            }
            LedgerRecordItem.FuelRecord(entry, computedMileage)
        }
        val expenseItems = expenses.map { LedgerRecordItem.ExpenseRecord(it) }
        val combined = fuelItems + expenseItems

        val trimmedQuery = searchQuery.trim()
        val filtered = combined.filter { item ->
            val matchesVehicle = vehicleIdFilter == null || item.vehicleId == vehicleIdFilter ||
                (item is LedgerRecordItem.ExpenseRecord && item.expense.vehicleId.isBlank() && vehicleIdFilter.isBlank())
            val matchesCategory = categoryFilter == "ALL" ||
                item.category.equals(categoryFilter, ignoreCase = true) ||
                ExpenseCategory.fromLabel(item.category).labelEn.equals(categoryFilter, ignoreCase = true)
            val matchesQuery = trimmedQuery.isEmpty() ||
                item.description.contains(trimmedQuery, ignoreCase = true) ||
                item.category.contains(trimmedQuery, ignoreCase = true) ||
                item.vehicleName.contains(trimmedQuery, ignoreCase = true) ||
                item.paymentMethod.contains(trimmedQuery, ignoreCase = true) ||
                (item is LedgerRecordItem.ExpenseRecord && (
                    item.expense.vendor.contains(trimmedQuery, ignoreCase = true) ||
                        item.expense.invoiceNumber.contains(trimmedQuery, ignoreCase = true) ||
                        item.expense.notes.contains(trimmedQuery, ignoreCase = true)
                    )) ||
                (item is LedgerRecordItem.FuelRecord && (
                    item.entry.stationName.contains(trimmedQuery, ignoreCase = true) ||
                        item.entry.notes.contains(trimmedQuery, ignoreCase = true)
                    ))
            matchesVehicle && matchesCategory && matchesQuery
        }

        return when (sortOption) {
            ExpenseSortOption.DATE_DESC -> filtered.sortedByDescending { it.sortTimestamp }
            ExpenseSortOption.DATE_ASC -> filtered.sortedBy { it.sortTimestamp }
            ExpenseSortOption.AMOUNT_DESC -> filtered.sortedByDescending { it.amountInr }
            ExpenseSortOption.AMOUNT_ASC -> filtered.sortedBy { it.amountInr }
        }
    }

    fun computeStatementTotals(
        records: List<LedgerRecordItem>,
        periodTab: StatementPeriodTab
    ): StatementPeriodTotals {
        val fuelTotal = records.filter { it.isFuel }.sumOf { it.amountInr }
        val nonFuelTotal = records.filter { !it.isFuel }.sumOf { it.amountInr }
        val grandTotal = fuelTotal + nonFuelTotal

        val grouped = records.groupBy { item ->
            val date = parseLocalDateOrNull(item.date)
            when (periodTab) {
                StatementPeriodTab.DAILY -> item.date
                StatementPeriodTab.WEEKLY -> {
                    if (date != null) {
                        val weekStart = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                        "Week of ${weekStart.format(isoDateFormatter)}"
                    } else {
                        item.date
                    }
                }
                StatementPeriodTab.MONTHLY -> {
                    if (date != null) formatYearMonthLabel(item.date.take(7)) else item.date
                }
                StatementPeriodTab.YEARLY -> {
                    date?.year?.toString() ?: item.date.take(4)
                }
                StatementPeriodTab.CUSTOM -> {
                    if (date != null) formatYearMonthLabel(item.date.take(7)) else item.date
                }
            }
        }.mapValues { (_, items) -> items.sumOf { it.amountInr } }
            .entries
            .map { it.key to it.value }

        return StatementPeriodTotals(
            totalCount = records.size,
            grandTotalInr = grandTotal,
            fuelTotalInr = fuelTotal,
            nonFuelTotalInr = nonFuelTotal,
            groupedTotals = grouped
        )
    }

    fun computeCashFlowSummary(
        filteredFuelEntries: List<FuelEntryEntity>,
        filteredExpenses: List<ExpenseEntity>,
        window: ExpenseDateWindow,
        scopedAllFuel: List<FuelEntryEntity>,
        scopedAllExpenses: List<ExpenseEntity>,
        today: LocalDate = LocalDate.now()
    ): CashFlowSummary {
        val totalIncome = filteredExpenses.filter { it.isIncomeTransaction }.sumOf { it.effectiveAmountInr }
        val totalExpense = filteredFuelEntries.sumOf { it.totalCostInr } +
            filteredExpenses.filter { it.isExpenseTransaction }.sumOf { it.effectiveAmountInr }

        val prevWindow = when (window.preset) {
            ExpenseDateFilterPreset.TODAY -> {
                val yesterday = today.minusDays(1).format(isoDateFormatter)
                ExpenseDateWindow(ExpenseDateFilterPreset.CUSTOM, yesterday, yesterday, "Yesterday")
            }
            ExpenseDateFilterPreset.LAST_7_DAYS -> {
                val start = today.minusDays(13).format(isoDateFormatter)
                val end = today.minusDays(7).format(isoDateFormatter)
                ExpenseDateWindow(ExpenseDateFilterPreset.CUSTOM, start, end, "Prev 7d")
            }
            ExpenseDateFilterPreset.LAST_30_DAYS -> {
                val start = today.minusDays(59).format(isoDateFormatter)
                val end = today.minusDays(30).format(isoDateFormatter)
                ExpenseDateWindow(ExpenseDateFilterPreset.CUSTOM, start, end, "Prev 30d")
            }
            ExpenseDateFilterPreset.THIS_MONTH -> {
                resolveDateWindow(ExpenseDateFilterPreset.PREVIOUS_MONTH, today = today)
            }
            ExpenseDateFilterPreset.PREVIOUS_MONTH -> {
                val ym = YearMonth.from(today).minusMonths(2)
                ExpenseDateWindow(
                    ExpenseDateFilterPreset.CUSTOM,
                    ym.atDay(1).format(isoDateFormatter),
                    ym.atEndOfMonth().format(isoDateFormatter),
                    ym.toString()
                )
            }
            else -> null
        }

        val prevExpense = if (prevWindow != null) {
            scopedAllFuel.filter { isDateInWindow(it.date, prevWindow) }.sumOf { it.totalCostInr } +
                scopedAllExpenses.filter { it.isExpenseTransaction && isDateInWindow(it.date, prevWindow) }
                    .sumOf { it.effectiveAmountInr }
        } else {
            0.0
        }

        val changePct = if (prevExpense > 0.0) {
            ((totalExpense - prevExpense) / prevExpense) * 100.0
        } else {
            null
        }

        return CashFlowSummary(
            totalIncomeInr = totalIncome,
            totalExpenseInr = totalExpense,
            netCashFlowInr = totalIncome - totalExpense,
            previousPeriodExpenseInr = prevExpense,
            expenseChangePercent = changePct,
            transactionCount = filteredFuelEntries.size + filteredExpenses.size
        )
    }

    fun buildMonthlyCashFlowSeries(
        scopedAllFuel: List<FuelEntryEntity>,
        scopedAllExpenses: List<ExpenseEntity>,
        today: LocalDate = LocalDate.now()
    ): List<MonthlyCashFlowBarPoint> {
        val currentYm = YearMonth.from(today)
        val defaultMonths = (4 downTo 0).map { currentYm.minusMonths(it.toLong()).toString() }
        val activeMonths = sortedSetOf<String>().apply {
            addAll(defaultMonths)
            scopedAllFuel.forEach { if (it.date.length >= 7) add(it.date.take(7)) }
            scopedAllExpenses.forEach { if (it.date.length >= 7) add(it.date.take(7)) }
        }
        return activeMonths.toList().takeLast(6).map { ym ->
            val monthFuel = scopedAllFuel.filter { it.date.startsWith(ym) }.sumOf { it.totalCostInr }
            val monthExpenses = scopedAllExpenses.filter { it.date.startsWith(ym) }
            val expenseSum = monthFuel + monthExpenses.filter { it.isExpenseTransaction }.sumOf { it.effectiveAmountInr }
            val incomeSum = monthExpenses.filter { it.isIncomeTransaction }.sumOf { it.effectiveAmountInr }
            MonthlyCashFlowBarPoint(
                monthKey = ym,
                label = formatYearMonthShort(ym),
                incomeInr = incomeSum,
                expenseInr = expenseSum
            )
        }
    }

    fun buildDateGroupedTransactions(
        records: List<LedgerRecordItem>,
        today: LocalDate = LocalDate.now(),
        isHindi: Boolean = false
    ): List<DateGroupedTransactions> {
        val displayFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH)
        return records
            .groupBy { it.date.ifBlank { today.format(isoDateFormatter) } }
            .entries
            .sortedByDescending { it.key }
            .map { (dateStr, items) ->
                val parsed = parseLocalDateOrNull(dateStr)
                val header = when {
                    parsed == today -> if (isHindi) "आज" else "Today"
                    parsed == today.minusDays(1) -> if (isHindi) "कल" else "Yesterday"
                    parsed != null -> parsed.format(displayFormatter)
                    else -> dateStr
                }
                val dailyNet = items.sumOf { item ->
                    when (item) {
                        is LedgerRecordItem.FuelRecord -> -item.amountInr
                        is LedgerRecordItem.ExpenseRecord -> when {
                            item.expense.isIncomeTransaction -> item.amountInr
                            item.expense.isTransferTransaction -> 0.0
                            else -> -item.amountInr
                        }
                    }
                }
                DateGroupedTransactions(
                    date = dateStr,
                    headerLabel = header,
                    dailyNetInr = dailyNet,
                    items = items.sortedByDescending { it.sortTimestamp }
                )
            }
    }

    fun computeAccountBalances(
        allFuelEntries: List<FuelEntryEntity>,
        allExpenses: List<ExpenseEntity>
    ): List<AccountBalanceSummary> {
        val baseAccounts = FintechCategoryCatalog.walletAccounts
        val discovered = (allFuelEntries.map { it.paymentMethod } +
            allExpenses.flatMap { listOf(it.accountName.ifBlank { it.paymentMethod }, it.toAccountName) })
            .map { it.trim() }
            .filter { it.isNotBlank() }
        val accountNames = (baseAccounts + discovered).distinct()

        return accountNames.map { account ->
            var inflow = 0.0
            var outflow = 0.0
            var count = 0

            allFuelEntries.forEach { entry ->
                val acct = entry.paymentMethod.trim().ifBlank { "UPI" }
                if (acct.equals(account, ignoreCase = true)) {
                    outflow += entry.totalCostInr
                    count++
                }
            }

            allExpenses.forEach { exp ->
                val fromAcct = exp.accountName.trim().ifBlank { exp.paymentMethod.trim().ifBlank { "UPI" } }
                val toAcct = exp.toAccountName.trim()
                val amount = exp.effectiveAmountInr
                when {
                    exp.isIncomeTransaction && fromAcct.equals(account, ignoreCase = true) -> {
                        inflow += amount
                        count++
                    }
                    exp.isTransferTransaction -> {
                        if (fromAcct.equals(account, ignoreCase = true)) {
                            outflow += amount
                            count++
                        }
                        if (toAcct.isNotBlank() && toAcct.equals(account, ignoreCase = true)) {
                            inflow += amount
                            count++
                        }
                    }
                    exp.isExpenseTransaction && fromAcct.equals(account, ignoreCase = true) -> {
                        outflow += amount
                        count++
                    }
                }
            }

            AccountBalanceSummary(
                accountName = account,
                inflowsInr = inflow,
                outflowsInr = outflow,
                netBalanceInr = inflow - outflow,
                transactionCount = count
            )
        }
    }

    fun computeBudgetProgress(
        budgets: List<ExpenseBudgetEntity>,
        allFuelEntries: List<FuelEntryEntity>,
        allExpenses: List<ExpenseEntity>,
        activeMonthKey: String = YearMonth.now().toString()
    ): List<BudgetProgressItem> {
        return budgets.map { budget ->
            val targetMonth = if (budget.monthKey.equals("ALL", ignoreCase = true)) activeMonthKey else budget.monthKey
            val monthFuel = allFuelEntries.filter { it.date.startsWith(targetMonth) }
            val monthExpenses = allExpenses.filter { it.isExpenseTransaction && it.date.startsWith(targetMonth) }

            val spent = if (budget.category.equals("ALL", ignoreCase = true)) {
                monthFuel.sumOf { it.totalCostInr } + monthExpenses.sumOf { it.effectiveAmountInr }
            } else {
                val isFuelCat = budget.category.equals("Fuel", ignoreCase = true)
                val fuelSpend = if (isFuelCat) monthFuel.sumOf { it.totalCostInr } else 0.0
                val expSpend = monthExpenses.filter {
                    it.category.equals(budget.category, ignoreCase = true) ||
                        FintechCategoryCatalog.resolveSpec(it.category).labelEn.equals(budget.category, ignoreCase = true)
                }.sumOf { it.effectiveAmountInr }
                fuelSpend + expSpend
            }

            val limit = budget.monthlyLimitInr.coerceAtLeast(1.0)
            val remaining = budget.monthlyLimitInr - spent
            val ratio = (spent / limit).toFloat().coerceAtLeast(0f)

            BudgetProgressItem(
                budgetId = budget.id,
                category = budget.category,
                monthKey = targetMonth,
                limitInr = budget.monthlyLimitInr,
                spentInr = spent,
                remainingInr = remaining,
                progressRatio = ratio.coerceIn(0f, 1f),
                isOverBudget = spent > budget.monthlyLimitInr
            )
        }
    }

    private fun formatYearMonthShort(ymStr: String): String {
        return runCatching {
            val ym = YearMonth.parse(ymStr)
            ym.month.name.take(3).lowercase().replaceFirstChar { it.uppercase() }
        }.getOrElse { ymStr }
    }

    fun formatYearMonthLabel(ymStr: String): String {
        return runCatching {
            val ym = YearMonth.parse(ymStr)
            val m = ym.month.name.take(3).lowercase().replaceFirstChar { it.uppercase() }
            "$m ${ym.year}"
        }.getOrElse { ymStr }
    }

    data class VehicleSpanStats(
        val spanKm: Double,
        val fuelCostInOdoSpan: Double,
        val fuelQtyInOdoSpan: Double,
        val fullTankKm: Double,
        val fullTankFuel: Double,
        val workingHours: Double,
        val fuelUsedInHoursSpan: Double,
        val fuelCostInHoursSpan: Double
    )
}
