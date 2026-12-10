package com.techvehicle.app.data.model

import com.techvehicle.app.data.local.ExpenseEntity
import com.techvehicle.app.data.local.FuelEntryEntity
import com.techvehicle.app.data.local.VehicleEntity
import java.text.NumberFormat
import java.util.Locale

enum class ManagedVehicleType(
    val id: String,
    val labelEn: String,
    val labelHi: String,
    val shortLabelEn: String,
    val supportsEngineHours: Boolean
) {
    CAR("CAR", "Car", "कार", "Car", false),
    JCB(
        "JCB",
        "JCB / Backhoe Loader / Construction Equipment",
        "जेसीबी / बैकहो लोडर / निर्माण मशीन",
        "JCB / Equipment",
        true
    ),
    TWO_WHEELER("TWO_WHEELER", "Two-Wheeler", "दोपहिया वाहन", "2-Wheeler", false),
    OTHER("OTHER", "Other Vehicles", "अन्य वाहन", "Other", true);

    companion object {
        fun fromId(raw: String): ManagedVehicleType =
            entries.firstOrNull { it.id.equals(raw, ignoreCase = true) }
                ?: when (raw.trim().uppercase()) {
                    "ELECTRIC_VEHICLE" -> CAR
                    "TRUCK", "BUS", "TRACTOR", "COMMERCIAL_VEHICLE" -> OTHER
                    else -> CAR
                }
    }
}

enum class ManagedFuelType(
    val id: String,
    val labelEn: String,
    val labelHi: String,
    val defaultUnit: String,
    val mileageUnitLabel: String
) {
    PETROL("PETROL", "Petrol", "पेट्रोल", "L", "KM/L"),
    DIESEL("DIESEL", "Diesel", "डीज़ल", "L", "KM/L"),
    CNG("CNG", "CNG", "सीएनजी", "KG", "KM/kg"),
    ELECTRIC("ELECTRIC", "Electric", "इलेक्ट्रिक (EV)", "kWh", "kWh/100 KM"),
    HYBRID("HYBRID", "Hybrid", "हाइब्रिड", "L", "KM/L"),
    OTHER("OTHER", "Other", "अन्य", "L", "KM/L");

    companion object {
        fun fromId(raw: String): ManagedFuelType =
            entries.firstOrNull { it.id.equals(raw, ignoreCase = true) } ?: PETROL
    }
}

enum class ExpenseCategory(
    val labelEn: String,
    val labelHi: String,
    val isServiceGroup: Boolean = false
) {
    FUEL("Fuel", "ईंधन (Fuel)", false),
    BATTERY_CHARGING("Battery / Charging", "बैटरी / चार्जिंग", false),
    ENGINE_OIL("Engine Oil", "इंजन ऑयल", true),
    SERVICE_MAINTENANCE("Service & Maintenance", "सर्विस और मेंटेनेंस", true),
    SPARE_PARTS("Spare Parts", "स्पेयर पार्ट्स", true),
    TYRES("Tyres", "टायर", true),
    REPAIRS("Repairs", "मरम्मत (Repairs)", true),
    INSURANCE("Insurance", "बीमा (Insurance)", false),
    TOLL_CHARGES("Toll Charges", "टोल शुल्क", false),
    PARKING("Parking", "पार्किंग", false),
    DRIVER_OPERATOR("Driver / Operator Expenses", "ड्राइवर / ऑपरेटर खर्च", false),
    CLEANING("Cleaning", "सफ़ाई / धुलाई", false),
    REGISTRATION_TAX("Registration / Permit / Tax", "रजिस्ट्रेशन / परमिट / टैक्स", false),
    OTHER_EXPENSES("Other Expenses", "अन्य खर्च", false);

    companion object {
        fun fromLabel(raw: String): ExpenseCategory {
            val normalized = raw.trim()
            return entries.firstOrNull {
                it.labelEn.equals(normalized, ignoreCase = true) ||
                    it.name.equals(normalized, ignoreCase = true)
            } ?: when {
                normalized.contains("fuel", ignoreCase = true) ||
                    normalized.contains("diesel", ignoreCase = true) ||
                    normalized.contains("petrol", ignoreCase = true) -> FUEL
                normalized.contains("ev", ignoreCase = true) ||
                    normalized.contains("charg", ignoreCase = true) -> BATTERY_CHARGING
                normalized.contains("oil", ignoreCase = true) -> ENGINE_OIL
                normalized.contains("service", ignoreCase = true) ||
                    normalized.contains("maint", ignoreCase = true) -> SERVICE_MAINTENANCE
                normalized.contains("spare", ignoreCase = true) ||
                    normalized.contains("part", ignoreCase = true) -> SPARE_PARTS
                normalized.contains("tyre", ignoreCase = true) ||
                    normalized.contains("tire", ignoreCase = true) -> TYRES
                normalized.contains("repair", ignoreCase = true) -> REPAIRS
                normalized.contains("insur", ignoreCase = true) -> INSURANCE
                normalized.contains("toll", ignoreCase = true) -> TOLL_CHARGES
                normalized.contains("park", ignoreCase = true) -> PARKING
                normalized.contains("driver", ignoreCase = true) ||
                    normalized.contains("operator", ignoreCase = true) -> DRIVER_OPERATOR
                normalized.contains("clean", ignoreCase = true) -> CLEANING
                normalized.contains("tax", ignoreCase = true) ||
                    normalized.contains("permit", ignoreCase = true) ||
                    normalized.contains("reg", ignoreCase = true) -> REGISTRATION_TAX
                else -> OTHER_EXPENSES
            }
        }
    }
}

enum class PaymentMethodOption(val label: String) {
    UPI("UPI"),
    CASH("Cash"),
    CARD("Card"),
    OTHER("Other")
}

enum class ExpenseDateFilterPreset(val id: String, val labelEn: String, val labelHi: String) {
    TODAY("TODAY", "Today", "आज"),
    LAST_7_DAYS("LAST_7_DAYS", "Last 7 Days", "पिछले 7 दिन"),
    LAST_30_DAYS("LAST_30_DAYS", "Last 30 Days", "पिछले 30 दिन"),
    THIS_MONTH("THIS_MONTH", "This Month", "इस महीने"),
    PREVIOUS_MONTH("PREVIOUS_MONTH", "Prev Month", "पिछला महीना"),
    ALL_TIME("ALL_TIME", "All Time", "सभी तिथियाँ"),
    CUSTOM("CUSTOM", "Custom", "कस्टम तिथि")
}

enum class StatementPeriodTab(val labelEn: String, val labelHi: String) {
    DAILY("Daily", "दैनिक"),
    WEEKLY("Weekly", "साप्ताहिक"),
    MONTHLY("Monthly", "मासिक"),
    YEARLY("Yearly", "वार्षिक"),
    CUSTOM("Custom", "कस्टम")
}

enum class ExpenseSortOption(val labelEn: String, val labelHi: String) {
    DATE_DESC("Newest First", "नवीनतम पहले"),
    DATE_ASC("Oldest First", "सबसे पुराना पहले"),
    AMOUNT_DESC("Highest Amount", "सबसे अधिक राशि"),
    AMOUNT_ASC("Lowest Amount", "सबसे कम राशि")
}

data class ExpenseDateWindow(
    val preset: ExpenseDateFilterPreset,
    val startDate: String?,
    val endDate: String?,
    val label: String
)

data class DashboardKpiSummary(
    val totalExpenditureInr: Double,
    val totalFuelExpensesInr: Double,
    val fuelConsumedSummary: String,
    val totalFuelUnitsByType: Map<String, Double>,
    val totalOtherExpensesInr: Double,
    val averageMileageDisplay: String,
    val averageMileageNumeric: Double?,
    val mileageUnitLabel: String,
    val fuelCostPerKmDisplay: String,
    val fuelCostPerKmNumeric: Double?,
    val averageDailyExpenseInr: Double,
    val totalWorkingHours: Double,
    val workingHoursCostPerHour: Double?,
    val workingHoursFuelPerHour: Double?,
    val showWorkingHoursCard: Boolean
)

data class FuelEntryMetrics(
    val entry: FuelEntryEntity,
    val mileageValue: Double?,
    val mileageUnit: String,
    val efficiencyStatus: String
)

data class DailyChartPoint(
    val date: String,
    val label: String,
    val value: Double,
    val unit: String = "₹",
    val secondaryLabel: String = ""
)

data class MonthlyComparisonPoint(
    val monthKey: String,
    val label: String,
    val fuelInr: Double,
    val serviceInr: Double,
    val otherInr: Double
) {
    val totalInr: Double get() = fuelInr + serviceInr + otherInr
}

data class MileageChartPoint(
    val label: String,
    val date: String,
    val value: Double,
    val unit: String
)

data class CategoryBreakdownSlice(
    val category: String,
    val labelHi: String,
    val amountInr: Double,
    val percentage: Double,
    val count: Int
)

data class TrendComparisonPoint(
    val label: String,
    val totalInr: Double,
    val fuelInr: Double,
    val otherInr: Double
)

enum class InsightTone {
    POSITIVE, WARNING, INFO
}

data class SmartInsightItem(
    val id: String,
    val title: String,
    val titleHi: String,
    val detail: String,
    val detailHi: String,
    val tone: InsightTone
)

data class VehicleComparisonSummary(
    val vehicle: VehicleEntity,
    val totalExpenditureInr: Double,
    val fuelExpensesInr: Double,
    val maintenanceAndOtherInr: Double,
    val fuelConsumedDisplay: String,
    val fuelConsumedNumeric: Double,
    val fuelUnit: String,
    val mileageDisplay: String,
    val mileageNumeric: Double?,
    val mileageUnit: String,
    val costPerKmDisplay: String,
    val costPerKmNumeric: Double?,
    val workingHours: Double,
    val costPerWorkingHourDisplay: String?
)

sealed interface LedgerRecordItem {
    val id: String
    val date: String
    val sortTimestamp: String
    val vehicleId: String
    val vehicleName: String
    val category: String
    val description: String
    val amountInr: Double
    val paymentMethod: String
    val receiptUri: String
    val isFuel: Boolean

    data class FuelRecord(
        val entry: FuelEntryEntity,
        val computedMileage: String?
    ) : LedgerRecordItem {
        override val id: String get() = entry.id
        override val date: String get() = entry.date
        override val sortTimestamp: String get() = entry.dateTimeIso.ifBlank { entry.date }
        override val vehicleId: String get() = entry.vehicleId
        override val vehicleName: String get() = entry.vehicleName
        override val category: String get() = "Fuel"
        override val description: String
            get() = buildString {
                append("${ManagedFuelType.fromId(entry.fuelType).labelEn} • ${formatQuantity(entry.quantity)} ${entry.unit}")
                if (entry.stationName.isNotBlank()) append(" @ ${entry.stationName}")
            }
        override val amountInr: Double get() = entry.totalCostInr
        override val paymentMethod: String get() = entry.paymentMethod
        override val receiptUri: String get() = entry.receiptUri
        override val isFuel: Boolean get() = true
    }

    data class ExpenseRecord(
        val expense: ExpenseEntity
    ) : LedgerRecordItem {
        override val id: String get() = expense.id
        override val date: String get() = expense.date
        override val sortTimestamp: String get() = expense.date
        override val vehicleId: String get() = expense.vehicleId
        override val vehicleName: String get() = expense.vehicleName
        override val category: String get() = expense.category
        override val description: String get() = expense.title
        override val amountInr: Double get() = expense.effectiveAmountInr
        override val paymentMethod: String get() = expense.paymentMethod
        override val receiptUri: String get() = expense.receiptUri
        override val isFuel: Boolean get() = expense.isExpenseTransaction && ExpenseCategory.fromLabel(expense.category) == ExpenseCategory.FUEL
    }
}

enum class FintechTransactionType(val id: String, val labelEn: String, val labelHi: String) {
    EXPENSE("EXPENSE", "Expenses", "खर्च"),
    INCOME("INCOME", "Income", "आय"),
    TRANSFER("TRANSFER", "Transfer", "ट्रांसफर");

    companion object {
        fun fromId(raw: String): FintechTransactionType =
            entries.firstOrNull { it.id.equals(raw.trim(), ignoreCase = true) } ?: EXPENSE
    }
}

enum class FintechCurrencyOption(
    val code: String,
    val symbol: String,
    val label: String,
    val inrRate: Double
) {
    INR("INR", "₹", "Indian Rupee (₹)", 1.0),
    USD("USD", "$", "US Dollar ($)", 84.0),
    EUR("EUR", "€", "Euro (€)", 91.0),
    AED("AED", "د.إ", "UAE Dirham (AED)", 22.8),
    GBP("GBP", "£", "British Pound (£)", 106.0);

    companion object {
        fun fromCode(raw: String): FintechCurrencyOption =
            entries.firstOrNull { it.code.equals(raw.trim(), ignoreCase = true) } ?: INR
    }
}

enum class FintechCategoryIconKey {
    FOOD_DRINK, SHOPPING, TRANSPORT, HOME, BILLS_FEES, ENTERTAINMENT,
    CAR, TRAVEL, FAMILY, HEALTHCARE, EDUCATION, GROCERIES,
    FUEL, BATTERY, ENGINE_OIL, SERVICE, SPARE_PARTS, TYRES, REPAIRS, INSURANCE, TOLL, PARKING, CLEANING,
    SALARY, BUSINESS, GIFTS, EXTRA_INCOME, LOAN, PARENTAL_LEAVE, RECONCILIATION, OTHER
}

data class FintechCategorySpec(
    val id: String,
    val labelEn: String,
    val labelHi: String,
    val accentHex: Long,
    val iconKey: FintechCategoryIconKey,
    val isIncome: Boolean = false
)

object FintechCategoryCatalog {
    val expenseCategories: List<FintechCategorySpec> = listOf(
        FintechCategorySpec("Fuel", "Fuel", "ईंधन", 0xFFEA580C, FintechCategoryIconKey.FUEL),
        FintechCategorySpec("Food & Drink", "Food & Drink", "भोजन व पेय", 0xFFF59E0B, FintechCategoryIconKey.FOOD_DRINK),
        FintechCategorySpec("Shopping", "Shopping", "खरीदारी", 0xFFEC4899, FintechCategoryIconKey.SHOPPING),
        FintechCategorySpec("Transport", "Transport", "परिवहन", 0xFF0EA5E9, FintechCategoryIconKey.TRANSPORT),
        FintechCategorySpec("Home", "Home", "घर", 0xFF8B5CF6, FintechCategoryIconKey.HOME),
        FintechCategorySpec("Bills & Fees", "Bills & Fees", "बिल और शुल्क", 0xFF14B8A6, FintechCategoryIconKey.BILLS_FEES),
        FintechCategorySpec("Entertainment", "Entertainment", "मनोरंजन", 0xFFA855F7, FintechCategoryIconKey.ENTERTAINMENT),
        FintechCategorySpec("Car", "Car", "कार", 0xFF2563EB, FintechCategoryIconKey.CAR),
        FintechCategorySpec("Travel", "Travel", "यात्रा", 0xFF06B6D4, FintechCategoryIconKey.TRAVEL),
        FintechCategorySpec("Family", "Family", "परिवार", 0xFFF97316, FintechCategoryIconKey.FAMILY),
        FintechCategorySpec("Healthcare", "Healthcare", "स्वास्थ्य", 0xFFEF4444, FintechCategoryIconKey.HEALTHCARE),
        FintechCategorySpec("Education", "Education", "शिक्षा", 0xFF3B82F6, FintechCategoryIconKey.EDUCATION),
        FintechCategorySpec("Groceries", "Groceries", "किराना", 0xFF22C55E, FintechCategoryIconKey.GROCERIES),
        FintechCategorySpec("Service & Maintenance", "Service", "सर्विस", 0xFF0284C7, FintechCategoryIconKey.SERVICE),
        FintechCategorySpec("Spare Parts", "Spare Parts", "स्पेयर पार्ट्स", 0xFF6366F1, FintechCategoryIconKey.SPARE_PARTS),
        FintechCategorySpec("Tyres", "Tyres", "टायर", 0xFF475569, FintechCategoryIconKey.TYRES),
        FintechCategorySpec("Engine Oil", "Engine Oil", "इंजन ऑयल", 0xFFD97706, FintechCategoryIconKey.ENGINE_OIL),
        FintechCategorySpec("Toll Charges", "Toll & Parking", "टोल व पार्किंग", 0xFF0D9488, FintechCategoryIconKey.TOLL),
        FintechCategorySpec("Insurance", "Insurance", "बीमा", 0xFF10B981, FintechCategoryIconKey.INSURANCE),
        FintechCategorySpec("Other Expenses", "Other", "अन्य", 0xFF64748B, FintechCategoryIconKey.OTHER)
    )

    val incomeCategories: List<FintechCategorySpec> = listOf(
        FintechCategorySpec("Salary", "Salary", "वेतन", 0xFF00B87C, FintechCategoryIconKey.SALARY, isIncome = true),
        FintechCategorySpec("Business", "Business", "व्यापार", 0xFF0EA5E9, FintechCategoryIconKey.BUSINESS, isIncome = true),
        FintechCategorySpec("Gifts", "Gifts", "उपहार", 0xFFEC4899, FintechCategoryIconKey.GIFTS, isIncome = true),
        FintechCategorySpec("Extra Income", "Extra Income", "अतिरिक्त आय", 0xFF10B981, FintechCategoryIconKey.EXTRA_INCOME, isIncome = true),
        FintechCategorySpec("Loan", "Loan", "ऋण", 0xFFF59E0B, FintechCategoryIconKey.LOAN, isIncome = true),
        FintechCategorySpec("Parental Leave", "Parental Leave", "अवकाश लाभ", 0xFF8B5CF6, FintechCategoryIconKey.PARENTAL_LEAVE, isIncome = true),
        FintechCategorySpec("Insurance Payout", "Insurance", "बीमा दावा", 0xFF14B8A6, FintechCategoryIconKey.INSURANCE, isIncome = true),
        FintechCategorySpec("Reconciliation", "Reconcile", "समायोजन", 0xFF6366F1, FintechCategoryIconKey.RECONCILIATION, isIncome = true),
        FintechCategorySpec("Other Income", "Other", "अन्य आय", 0xFF64748B, FintechCategoryIconKey.OTHER, isIncome = true)
    )

    val quickTags: List<String> = listOf(
        "Coffee ☕",
        "Wants",
        "Vacation 🏖️",
        "Fuel ⛽",
        "Service 🔧",
        "Toll 🛣️"
    )

    val walletAccounts: List<String> = listOf("UPI", "Cash", "Card", "Bank")

    fun resolveSpec(categoryLabel: String, type: FintechTransactionType = FintechTransactionType.EXPENSE): FintechCategorySpec {
        val trimmed = categoryLabel.trim()
        val pool = if (type == FintechTransactionType.INCOME) incomeCategories else expenseCategories
        pool.firstOrNull {
            it.id.equals(trimmed, ignoreCase = true) || it.labelEn.equals(trimmed, ignoreCase = true)
        }?.let { return it }

        (expenseCategories + incomeCategories).firstOrNull {
            it.id.equals(trimmed, ignoreCase = true) || it.labelEn.equals(trimmed, ignoreCase = true)
        }?.let { return it }

        val mapped = ExpenseCategory.fromLabel(trimmed)
        if (mapped != ExpenseCategory.OTHER_EXPENSES || trimmed.equals("Other Expenses", ignoreCase = true)) {
            expenseCategories.firstOrNull { it.id.equals(mapped.labelEn, ignoreCase = true) }?.let { return it }
        }
        return FintechCategorySpec(
            id = trimmed.ifBlank { "Other Expenses" },
            labelEn = trimmed.ifBlank { "Other" },
            labelHi = trimmed.ifBlank { "अन्य" },
            accentHex = if (type == FintechTransactionType.INCOME) 0xFF00B87C else 0xFF6366F1,
            iconKey = FintechCategoryIconKey.OTHER,
            isIncome = type == FintechTransactionType.INCOME
        )
    }
}

data class CashFlowSummary(
    val totalIncomeInr: Double,
    val totalExpenseInr: Double,
    val netCashFlowInr: Double,
    val previousPeriodExpenseInr: Double,
    val expenseChangePercent: Double?,
    val transactionCount: Int
)

data class MonthlyCashFlowBarPoint(
    val monthKey: String,
    val label: String,
    val incomeInr: Double,
    val expenseInr: Double
) {
    val netInr: Double get() = incomeInr - expenseInr
}

data class DateGroupedTransactions(
    val date: String,
    val headerLabel: String,
    val dailyNetInr: Double,
    val items: List<LedgerRecordItem>
)

data class AccountBalanceSummary(
    val accountName: String,
    val inflowsInr: Double,
    val outflowsInr: Double,
    val netBalanceInr: Double,
    val transactionCount: Int
)

data class BudgetProgressItem(
    val budgetId: String,
    val category: String,
    val monthKey: String,
    val limitInr: Double,
    val spentInr: Double,
    val remainingInr: Double,
    val progressRatio: Float,
    val isOverBudget: Boolean
)

data class StatementPeriodTotals(
    val totalCount: Int,
    val grandTotalInr: Double,
    val fuelTotalInr: Double,
    val nonFuelTotalInr: Double,
    val groupedTotals: List<Pair<String, Double>>
)

data class PdfReportConfig(
    val vehicleId: String?, // null = All Vehicles
    val periodType: StatementPeriodTab = StatementPeriodTab.MONTHLY,
    val startDate: String,
    val endDate: String,
    val includeFuelDetails: Boolean = true,
    val includeOtherExpenses: Boolean = true,
    val includeMileageAnalysis: Boolean = true,
    val includeExpenseGraphs: Boolean = true,
    val includeCategorySummary: Boolean = true,
    val includeReceiptInfo: Boolean = true
)

fun formatInr(amount: Double, includeDecimalsIfFraction: Boolean = true): String {
    val formatter = NumberFormat.getNumberInstance(Locale("en", "IN"))
    val absVal = kotlin.math.abs(amount)
    val hasFraction = kotlin.math.abs(absVal - absVal.toLong()) >= 0.01
    if (includeDecimalsIfFraction && hasFraction) {
        formatter.minimumFractionDigits = 2
        formatter.maximumFractionDigits = 2
    } else {
        formatter.maximumFractionDigits = 0
    }
    val prefix = if (amount < -0.005) "-₹" else "₹"
    return "$prefix${formatter.format(absVal)}"
}

fun formatSignedInr(amount: Double, includeDecimalsIfFraction: Boolean = false): String {
    return when {
        amount > 0.005 -> "+${formatInr(amount, includeDecimalsIfFraction)}"
        amount < -0.005 -> formatInr(amount, includeDecimalsIfFraction)
        else -> formatInr(0.0, includeDecimalsIfFraction)
    }
}

fun formatCurrencyDisplay(amount: Double, currencyCode: String = "INR"): String {
    val option = FintechCurrencyOption.fromCode(currencyCode)
    val formatter = NumberFormat.getNumberInstance(
        if (option == FintechCurrencyOption.INR) Locale("en", "IN") else Locale.US
    )
    val absVal = kotlin.math.abs(amount)
    val hasFraction = kotlin.math.abs(absVal - absVal.toLong()) >= 0.01
    if (hasFraction) {
        formatter.minimumFractionDigits = 2
        formatter.maximumFractionDigits = 2
    } else {
        formatter.maximumFractionDigits = 0
    }
    val sign = if (amount < -0.005) "-" else ""
    return "$sign${option.symbol}${formatter.format(absVal)}"
}

fun formatQuantity(value: Double): String {
    val hasFraction = kotlin.math.abs(value - value.toLong()) >= 0.01
    return if (hasFraction) String.format(Locale.US, "%.2f", value) else value.toLong().toString()
}
