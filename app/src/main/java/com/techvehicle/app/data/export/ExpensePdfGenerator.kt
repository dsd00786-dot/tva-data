package com.techvehicle.app.data.export

import android.content.ActivityNotFoundException
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.techvehicle.app.data.analytics.ExpenseAnalyticsEngine
import com.techvehicle.app.data.local.ExpenseEntity
import com.techvehicle.app.data.local.FuelEntryEntity
import com.techvehicle.app.data.local.VehicleEntity
import com.techvehicle.app.data.model.ExpenseDateFilterPreset
import com.techvehicle.app.data.model.ExpenseDateWindow
import com.techvehicle.app.data.model.ManagedFuelType
import com.techvehicle.app.data.model.ManagedVehicleType
import com.techvehicle.app.data.model.PdfReportConfig
import com.techvehicle.app.data.model.formatInr
import com.techvehicle.app.data.model.formatQuantity
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.max
import kotlin.math.min

data class GeneratedPdfResult(
    val file: File,
    val contentUri: Uri,
    val fileName: String,
    val pageCount: Int,
    val totalExpenditureInr: Double,
    val fuelCount: Int,
    val expenseCount: Int
)

sealed interface PdfActionOutcome {
    data class Success(val message: String) : PdfActionOutcome
    data class Error(val message: String) : PdfActionOutcome
}

object ExpensePdfGenerator {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN_X = 36f
    private const val CONTENT_WIDTH = PAGE_WIDTH - MARGIN_X * 2f

    private val paletteColors = intArrayOf(
        Color.parseColor("#0284C7"),
        Color.parseColor("#F59E0B"),
        Color.parseColor("#10B981"),
        Color.parseColor("#E11D48"),
        Color.parseColor("#6366F1"),
        Color.parseColor("#0D9488"),
        Color.parseColor("#EA580C"),
        Color.parseColor("#64748B")
    )

    fun generateExpenseReportPdf(
        context: Context,
        config: PdfReportConfig,
        vehicles: List<VehicleEntity>,
        allFuelEntries: List<FuelEntryEntity>,
        allExpenses: List<ExpenseEntity>
    ): Result<GeneratedPdfResult> = runCatching {
        val selectedVehicle = config.vehicleId?.let { vid -> vehicles.firstOrNull { it.id == vid } }
        val window = ExpenseDateWindow(
            preset = ExpenseDateFilterPreset.CUSTOM,
            startDate = config.startDate.ifBlank { null },
            endDate = config.endDate.ifBlank { null },
            label = "${config.startDate.ifBlank { "Start" }} to ${config.endDate.ifBlank { "Today" }}"
        )

        val scopedFuel = ExpenseAnalyticsEngine.filterFuelEntries(
            entries = allFuelEntries,
            selectedVehicleId = selectedVehicle?.id,
            window = window
        ).sortedByDescending { it.dateTimeIso.ifBlank { it.date } }

        val scopedExpenses = ExpenseAnalyticsEngine.filterExpenses(
            expenses = allExpenses,
            selectedVehicle = selectedVehicle,
            window = window
        ).filter { it.isExpenseTransaction }.sortedByDescending { it.date }

        val kpis = ExpenseAnalyticsEngine.computeDashboardKpis(
            selectedVehicle = selectedVehicle,
            allVehicles = vehicles,
            filteredFuelEntries = scopedFuel,
            filteredExpenses = scopedExpenses,
            window = window
        )

        val allVehicleFuel = if (selectedVehicle == null) {
            allFuelEntries
        } else {
            allFuelEntries.filter { it.vehicleId == selectedVehicle.id }
        }
        val allVehicleExpenses = if (selectedVehicle == null) {
            allExpenses
        } else {
            ExpenseAnalyticsEngine.filterExpenses(
                allExpenses,
                selectedVehicle,
                ExpenseDateWindow(ExpenseDateFilterPreset.ALL_TIME, null, null, "All")
            )
        }

        val dailyFuelSeries = ExpenseAnalyticsEngine.buildDailyFuelExpenseSeries(scopedFuel)
        val categorySlices = ExpenseAnalyticsEngine.buildCategoryDistribution(scopedFuel, scopedExpenses)
        val trendSeries = ExpenseAnalyticsEngine.buildDailyTrendSeries(scopedFuel, scopedExpenses)
        val insights = ExpenseAnalyticsEngine.generateSmartInsights(
            selectedVehicle = selectedVehicle,
            allVehicles = vehicles,
            allFuelEntries = allFuelEntries,
            allExpenses = allExpenses,
            filteredFuelEntries = scopedFuel,
            filteredExpenses = scopedExpenses
        )

        val fuelRows = if (config.includeFuelDetails) scopedFuel else emptyList()
        val expenseRows = if (config.includeOtherExpenses) scopedExpenses else emptyList()
        val statementPagesCount = calculateStatementPageCount(fuelRows.size, expenseRows.size)
        val totalPages = 3 + statementPagesCount // Page 1 (Summary) + Page 2 (Graphs) + Statement Pages + Final Summary Page

        val generatedTimestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", Locale.US))
        val vehicleLabel = selectedVehicle?.let {
            if (it.registrationNumber.isNotBlank()) "${it.name} (${it.registrationNumber})" else it.name
        } ?: "All Vehicles (${vehicles.size})"

        val pdfDoc = PdfDocument()
        var currentPageNum = 1

        // ================= PAGE 1: SUMMARY =================
        run {
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, currentPageNum).create()
            val page = pdfDoc.startPage(pageInfo)
            val canvas = page.canvas

            var y = drawBrandHeader(
                canvas = canvas,
                title = "Vehicle Expense Report",
                subtitle = "$vehicleLabel • ${config.periodType.labelEn} (${window.label})",
                generatedAt = generatedTimestamp
            )

            // Vehicle Profile Box
            y += 12f
            drawSectionBanner(canvas, y, "VEHICLE / FLEET PROFILE SUMMARY")
            y += 24f
            y = drawKeyValueGrid(
                canvas = canvas,
                startY = y,
                pairs = listOf(
                    "Scope" to vehicleLabel,
                    "Report Period" to "${config.periodType.labelEn} (${window.label})",
                    "Vehicle Type" to (selectedVehicle?.let { ManagedVehicleType.fromId(it.vehicleType).labelEn } ?: "Multi-Vehicle Fleet"),
                    "Fuel Type" to (selectedVehicle?.let { ManagedFuelType.fromId(it.fuelType).labelEn } ?: "Mixed"),
                    "Odometer / Hours" to (selectedVehicle?.let {
                        "${formatQuantity(it.currentOdometerKm)} KM | ${formatQuantity(it.currentEngineHours)} Hrs"
                    } ?: "${scopedFuel.size} fuel logs | ${scopedExpenses.size} expense items"),
                    "Generated On" to generatedTimestamp
                )
            )

            y += 16f
            drawSectionBanner(canvas, y, "KEY PERFORMANCE & EXPENSE SUMMARY")
            y += 24f
            y = drawKpiGrid(
                canvas = canvas,
                startY = y,
                items = listOf(
                    "Total Expenditure" to formatInr(kpis.totalExpenditureInr),
                    "Total Fuel Spend" to formatInr(kpis.totalFuelExpensesInr),
                    "Fuel Consumed" to kpis.fuelConsumedSummary,
                    "Other Expenses" to formatInr(kpis.totalOtherExpensesInr),
                    "Average Mileage" to kpis.averageMileageDisplay,
                    "Fuel Cost / KM" to kpis.fuelCostPerKmDisplay,
                    "Avg Daily Spend" to formatInr(kpis.averageDailyExpenseInr),
                    if (kpis.showWorkingHoursCard) {
                        "Working Hours" to "${formatQuantity(kpis.totalWorkingHours)} Hrs"
                    } else {
                        "Records Count" to "${scopedFuel.size + scopedExpenses.size} Entries"
                    }
                )
            )

            y += 16f
            drawSectionBanner(canvas, y, "SMART INSIGHTS & HIGHLIGHTS")
            y += 22f
            val bodyPaint = textPaint(9.5f, Color.parseColor("#1E293B"))
            val titlePaint = textPaint(10f, Color.parseColor("#0F172A"), bold = true)
            insights.take(4).forEach { insight ->
                if (y < PAGE_HEIGHT - 80f) {
                    canvas.drawText("• ${insight.title}", MARGIN_X + 4f, y, titlePaint)
                    y += 13f
                    y = drawWrappedText(canvas, insight.detail, MARGIN_X + 12f, y, CONTENT_WIDTH - 16f, bodyPaint, 12f)
                    y += 6f
                }
            }

            drawFooter(canvas, currentPageNum, totalPages, generatedTimestamp)
            pdfDoc.finishPage(page)
            currentPageNum++
        }

        // ================= PAGE 2: GRAPHS & ANALYSIS =================
        run {
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, currentPageNum).create()
            val page = pdfDoc.startPage(pageInfo)
            val canvas = page.canvas

            var y = drawCompactHeader(canvas, "Graphs & Mileage Analysis", vehicleLabel)

            if (config.includeExpenseGraphs) {
                drawSectionBanner(canvas, y, "VISUAL EXPENSE ANALYTICS")
                y += 22f

                // Left: Category Donut Chart, Right: Daily Fuel Bar Chart
                val halfW = (CONTENT_WIDTH - 12f) / 2f
                drawPdfCategoryChart(canvas, MARGIN_X, y, halfW, 185f, categorySlices)
                drawPdfBarChart(
                    canvas = canvas,
                    left = MARGIN_X + halfW + 12f,
                    top = y,
                    width = halfW,
                    height = 185f,
                    title = "Daily Fuel Expense (INR)",
                    labels = dailyFuelSeries.takeLast(8).map { it.label },
                    values = dailyFuelSeries.takeLast(8).map { it.value.toFloat() },
                    barColor = Color.parseColor("#0284C7")
                )
                y += 198f

                // Full width Trend Line Chart
                val trendMonthly = ExpenseAnalyticsEngine.buildMonthlyComparisonSeries(allVehicleFuel, allVehicleExpenses)
                val trendLabels = if (trendSeries.isNotEmpty()) trendSeries.takeLast(10).map { it.label } else trendMonthly.map { it.label }
                val trendValues = if (trendSeries.isNotEmpty()) trendSeries.takeLast(10).map { it.totalInr.toFloat() } else trendMonthly.map { it.totalInr.toFloat() }
                drawPdfLineChart(
                    canvas = canvas,
                    left = MARGIN_X,
                    top = y,
                    width = CONTENT_WIDTH,
                    height = 155f,
                    title = "Expenditure Trend Trajectory (INR)",
                    labels = trendLabels,
                    values = trendValues,
                    lineColor = Color.parseColor("#10B981")
                )
                y += 170f
            } else {
                val p = textPaint(10f, Color.parseColor("#64748B"))
                canvas.drawText("Expense graphs omitted per report configuration.", MARGIN_X, y + 16f, p)
                y += 36f
            }

            if (config.includeMileageAnalysis) {
                drawSectionBanner(canvas, y, "MILEAGE, EFFICIENCY & COST ANALYSIS")
                y += 22f
                y = drawKeyValueGrid(
                    canvas = canvas,
                    startY = y,
                    pairs = listOf(
                        "Average Mileage / Efficiency" to kpis.averageMileageDisplay,
                        "Fuel Cost Per KM" to kpis.fuelCostPerKmDisplay,
                        "Total Fuel Volume" to kpis.fuelConsumedSummary,
                        "Total Fuel Spend" to formatInr(kpis.totalFuelExpensesInr),
                        "JCB Working Hours" to if (kpis.totalWorkingHours > 0.0) "${formatQuantity(kpis.totalWorkingHours)} Hrs" else "N/A",
                        "Cost / Fuel Per Hour" to (
                            if (kpis.workingHoursCostPerHour != null) {
                                "${formatInr(kpis.workingHoursCostPerHour)}/hr (${formatQuantity(kpis.workingHoursFuelPerHour ?: 0.0)} L/hr)"
                            } else "N/A"
                            )
                    )
                )
            }

            drawFooter(canvas, currentPageNum, totalPages, generatedTimestamp)
            pdfDoc.finishPage(page)
            currentPageNum++
        }

        // ================= PAGE 3+: DETAILED STATEMENT =================
        run {
            data class StatementLine(
                val date: String,
                val typeAndCategory: String,
                val vehicle: String,
                val details: String,
                val qtyOrReceipt: String,
                val amount: String
            )

            val lines = mutableListOf<StatementLine>()
            fuelRows.forEach { f ->
                val qtyStr = "${formatQuantity(f.quantity)} ${f.unit}"
                val odoStr = f.odometerKm?.let { "${formatQuantity(it)}km" }
                    ?: f.engineHours?.let { "${formatQuantity(it)}hr" } ?: "-"
                val receiptTag = if (config.includeReceiptInfo && f.receiptUri.isNotBlank()) " • Bill" else ""
                lines += StatementLine(
                    date = f.date,
                    typeAndCategory = "Fuel (${ManagedFuelType.fromId(f.fuelType).labelEn})",
                    vehicle = f.vehicleName.take(18),
                    details = "${f.stationName.ifBlank { "Fuel Station" }} ($odoStr)$receiptTag",
                    qtyOrReceipt = "$qtyStr | ${f.paymentMethod}",
                    amount = formatInr(f.totalCostInr)
                )
            }
            expenseRows.forEach { e ->
                val receiptTag = if (config.includeReceiptInfo && e.receiptUri.isNotBlank()) " • Bill" else ""
                val invTag = if (e.invoiceNumber.isNotBlank()) " #${e.invoiceNumber}" else ""
                lines += StatementLine(
                    date = e.date,
                    typeAndCategory = e.category.take(20),
                    vehicle = e.vehicleName.take(18),
                    details = "${e.title}$invTag (${e.vendor})$receiptTag",
                    qtyOrReceipt = e.paymentMethod,
                    amount = formatInr(e.effectiveAmountInr)
                )
            }

            val rowsPerPage = 24
            val chunks = if (lines.isEmpty()) listOf(emptyList()) else lines.chunked(rowsPerPage)

            chunks.forEachIndexed { chunkIdx, chunk ->
                val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, currentPageNum).create()
                val page = pdfDoc.startPage(pageInfo)
                val canvas = page.canvas

                var y = drawCompactHeader(
                    canvas,
                    if (chunkIdx == 0) "Detailed Expense Statement" else "Detailed Statement (Continued)",
                    "$vehicleLabel • ${lines.size} records"
                )

                if (chunk.isEmpty()) {
                    val emptyP = textPaint(11f, Color.parseColor("#64748B"))
                    canvas.drawText("No fuel or expense records match the selected period & options.", MARGIN_X, y + 24f, emptyP)
                } else {
                    // Table Header
                    val hdrBg = Paint().apply { color = Color.parseColor("#0F172A") }
                    canvas.drawRoundRect(RectF(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + 22f), 4f, 4f, hdrBg)
                    val hdrTxt = textPaint(8.5f, Color.WHITE, bold = true)
                    canvas.drawText("DATE", MARGIN_X + 6f, y + 14.5f, hdrTxt)
                    canvas.drawText("CATEGORY", MARGIN_X + 68f, y + 14.5f, hdrTxt)
                    canvas.drawText("VEHICLE", MARGIN_X + 162f, y + 14.5f, hdrTxt)
                    canvas.drawText("DETAILS / VENDOR", MARGIN_X + 248f, y + 14.5f, hdrTxt)
                    canvas.drawText("MODE/QTY", MARGIN_X + 404f, y + 14.5f, hdrTxt)
                    canvas.drawText("AMOUNT", MARGIN_X + 474f, y + 14.5f, hdrTxt)
                    y += 26f

                    val rowTxt = textPaint(8.2f, Color.parseColor("#1E293B"))
                    val rowBold = textPaint(8.5f, Color.parseColor("#0F172A"), bold = true)
                    val stripePaint = Paint().apply { color = Color.parseColor("#F8FAFC") }
                    val dividerPaint = Paint().apply { color = Color.parseColor("#E2E8F0"); strokeWidth = 0.7f }

                    chunk.forEachIndexed { rowIdx, item ->
                        if (rowIdx % 2 == 1) {
                            canvas.drawRect(MARGIN_X, y - 3f, PAGE_WIDTH - MARGIN_X, y + 20f, stripePaint)
                        }
                        canvas.drawText(item.date.take(10), MARGIN_X + 6f, y + 11f, rowTxt)
                        canvas.drawText(item.typeAndCategory.take(18), MARGIN_X + 68f, y + 11f, rowBold)
                        canvas.drawText(item.vehicle.take(16), MARGIN_X + 162f, y + 11f, rowTxt)
                        canvas.drawText(item.details.take(30), MARGIN_X + 248f, y + 11f, rowTxt)
                        canvas.drawText(item.qtyOrReceipt.take(14), MARGIN_X + 404f, y + 11f, rowTxt)
                        canvas.drawText(item.amount, MARGIN_X + 474f, y + 11f, rowBold)
                        canvas.drawLine(MARGIN_X, y + 20f, PAGE_WIDTH - MARGIN_X, y + 20f, dividerPaint)
                        y += 24f
                    }
                }

                drawFooter(canvas, currentPageNum, totalPages, generatedTimestamp)
                pdfDoc.finishPage(page)
                currentPageNum++
            }
        }

        // ================= FINAL PAGE: CATEGORY TOTALS & REMARKS =================
        run {
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, currentPageNum).create()
            val page = pdfDoc.startPage(pageInfo)
            val canvas = page.canvas

            var y = drawCompactHeader(canvas, "Final Summary & Remarks", vehicleLabel)

            if (config.includeCategorySummary) {
                drawSectionBanner(canvas, y, "CATEGORY-WISE EXPENDITURE BREAKDOWN")
                y += 22f

                if (categorySlices.isEmpty()) {
                    canvas.drawText("No categorized expenditure recorded.", MARGIN_X, y + 14f, textPaint(10f, Color.parseColor("#64748B")))
                    y += 30f
                } else {
                    val hdrBg = Paint().apply { color = Color.parseColor("#1E293B") }
                    canvas.drawRoundRect(RectF(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + 20f), 4f, 4f, hdrBg)
                    val hPaint = textPaint(8.5f, Color.WHITE, bold = true)
                    canvas.drawText("CATEGORY", MARGIN_X + 8f, y + 13.5f, hPaint)
                    canvas.drawText("RECORDS", MARGIN_X + 250f, y + 13.5f, hPaint)
                    canvas.drawText("SHARE %", MARGIN_X + 340f, y + 13.5f, hPaint)
                    canvas.drawText("TOTAL (INR)", MARGIN_X + 430f, y + 13.5f, hPaint)
                    y += 24f

                    val rPaint = textPaint(9.5f, Color.parseColor("#1E293B"))
                    val rBold = textPaint(9.5f, Color.parseColor("#0F172A"), bold = true)
                    categorySlices.take(14).forEach { slice ->
                        canvas.drawText(slice.category, MARGIN_X + 8f, y + 12f, rPaint)
                        canvas.drawText("${slice.count}", MARGIN_X + 250f, y + 12f, rPaint)
                        canvas.drawText("${String.format(Locale.US, "%.1f", slice.percentage)}%", MARGIN_X + 340f, y + 12f, rPaint)
                        canvas.drawText(formatInr(slice.amountInr), MARGIN_X + 430f, y + 12f, rBold)
                        y += 20f
                    }
                    y += 10f
                }
            }

            drawSectionBanner(canvas, y, "GRAND FINANCIAL SUMMARY")
            y += 22f
            y = drawKeyValueGrid(
                canvas = canvas,
                startY = y,
                pairs = listOf(
                    "Total Fuel Expenditure" to formatInr(kpis.totalFuelExpensesInr),
                    "Total Non-Fuel Expenditure" to formatInr(kpis.totalOtherExpensesInr),
                    "Grand Total Expenditure" to formatInr(kpis.totalExpenditureInr),
                    "Receipts Attached" to "${scopedFuel.count { it.receiptUri.isNotBlank() } + scopedExpenses.count { it.receiptUri.isNotBlank() }} file(s)"
                )
            )

            y += 18f
            drawSectionBanner(canvas, y, "NOTES & VERIFICATION REMARKS")
            y += 22f
            val remarkPaint = textPaint(9.5f, Color.parseColor("#334155"))
            val notesText = selectedVehicle?.notes?.takeIf { it.isNotBlank() }
                ?: "All mileage figures above are strictly calculated from full-tank pairs and verified odometer or JCB engine-hour intervals recorded in Vehicle Expense Manager."
            y = drawWrappedText(canvas, notesText, MARGIN_X + 4f, y, CONTENT_WIDTH - 8f, remarkPaint, 13f)

            y += 26f
            val boxPaint = Paint().apply {
                color = Color.parseColor("#F8FAFC")
                style = Paint.Style.FILL
            }
            val borderPaint = Paint().apply {
                color = Color.parseColor("#CBD5E1")
                style = Paint.Style.STROKE
                strokeWidth = 1f
            }
            val sigRect = RectF(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, min(y + 64f, PAGE_HEIGHT - 60f))
            canvas.drawRoundRect(sigRect, 8f, 8f, boxPaint)
            canvas.drawRoundRect(sigRect, 8f, 8f, borderPaint)
            canvas.drawText("Tech Vehicle • Vehicle Expense Manager Official Statement", MARGIN_X + 12f, y + 22f, textPaint(10f, Color.parseColor("#0F172A"), bold = true))
            canvas.drawText("Currency: INR (₹) • Generated: $generatedTimestamp", MARGIN_X + 12f, y + 40f, textPaint(9f, Color.parseColor("#475569")))

            drawFooter(canvas, currentPageNum, totalPages, generatedTimestamp)
            pdfDoc.finishPage(page)
        }

        val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
        val safeVehicleSlug = (selectedVehicle?.name ?: "fleet")
            .replace(Regex("[^a-zA-Z0-9_-]"), "_")
            .take(24)
            .ifBlank { "vehicle" }
        val timestampSlug = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss", Locale.US))
        val fileName = "Expense_Report_${safeVehicleSlug}_$timestampSlug.pdf"
        val outFile = File(reportsDir, fileName)
        FileOutputStream(outFile).use { stream ->
            pdfDoc.writeTo(stream)
        }
        pdfDoc.close()

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            outFile
        )

        GeneratedPdfResult(
            file = outFile,
            contentUri = uri,
            fileName = fileName,
            pageCount = totalPages,
            totalExpenditureInr = kpis.totalExpenditureInr,
            fuelCount = scopedFuel.size,
            expenseCount = scopedExpenses.size
        )
    }

    fun savePdfToDownloads(context: Context, generated: GeneratedPdfResult): PdfActionOutcome {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, generated.fileName)
                    put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/TechVehicleReports")
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val destUri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    ?: return PdfActionOutcome.Error("Unable to create file in Downloads.")
                resolver.openOutputStream(destUri)?.use { out ->
                    generated.file.inputStream().use { input -> input.copyTo(out) }
                } ?: return PdfActionOutcome.Error("Unable to open Downloads output stream.")
                values.clear()
                values.put(MediaStore.Downloads.IS_PENDING, 0)
                resolver.update(destUri, values, null, null)
                PdfActionOutcome.Success("Saved to Downloads/TechVehicleReports/${generated.fileName}")
            } else {
                val fallbackDir = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "TechVehicleReports").apply { mkdirs() }
                val dest = File(fallbackDir, generated.fileName)
                generated.file.copyTo(dest, overwrite = true)
                PdfActionOutcome.Success("Saved to ${dest.absolutePath}")
            }
        } catch (e: Exception) {
            PdfActionOutcome.Error(e.localizedMessage ?: "Failed to save PDF to device storage.")
        }
    }

    fun sharePdfViaAndroidSheet(
        context: Context,
        generated: GeneratedPdfResult,
        targetPackage: String? = null
    ): PdfActionOutcome {
        return try {
            val baseIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, generated.contentUri)
                putExtra(Intent.EXTRA_SUBJECT, "Vehicle Expense Report - ${generated.fileName}")
                putExtra(
                    Intent.EXTRA_TEXT,
                    "Vehicle Expense Report (${generated.pageCount} pages) • Total: ${formatInr(generated.totalExpenditureInr)}"
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                if (targetPackage != null) {
                    setPackage(targetPackage)
                }
            }
            val chooser = if (targetPackage == null) {
                Intent.createChooser(baseIntent, "Share Expense Report PDF").apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            } else {
                baseIntent.apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
            }
            context.startActivity(chooser)
            PdfActionOutcome.Success("Opened share options for ${generated.fileName}.")
        } catch (e: ActivityNotFoundException) {
            if (targetPackage != null) {
                sharePdfViaAndroidSheet(context, generated, targetPackage = null)
            } else {
                PdfActionOutcome.Error("No compatible app found on this device to share PDF.")
            }
        } catch (e: Exception) {
            PdfActionOutcome.Error(e.localizedMessage ?: "Unable to share PDF.")
        }
    }

    private fun calculateStatementPageCount(fuelCount: Int, expenseCount: Int): Int {
        val total = fuelCount + expenseCount
        if (total == 0) return 1
        return ((total - 1) / 24) + 1
    }

    private fun drawBrandHeader(
        canvas: Canvas,
        title: String,
        subtitle: String,
        generatedAt: String
    ): Float {
        val bgPaint = Paint().apply { color = Color.parseColor("#0F172A") }
        canvas.drawRoundRect(RectF(MARGIN_X, 28f, PAGE_WIDTH - MARGIN_X, 96f), 10f, 10f, bgPaint)

        // Emblem badge
        val badgePaint = Paint().apply { color = Color.parseColor("#FACC15") }
        canvas.drawRoundRect(RectF(MARGIN_X + 14f, 42f, MARGIN_X + 54f, 82f), 8f, 8f, badgePaint)
        val logoPaint = textPaint(14f, Color.parseColor("#0F172A"), bold = true)
        canvas.drawText("TVA", MARGIN_X + 20f, 67f, logoPaint)

        val brandTxt = textPaint(9.5f, Color.parseColor("#FACC15"), bold = true)
        canvas.drawText("TECH VEHICLE • VEHICLE EXPENSE MANAGER", MARGIN_X + 66f, 48f, brandTxt)
        val titleTxt = textPaint(16f, Color.WHITE, bold = true)
        canvas.drawText(title, MARGIN_X + 66f, 68f, titleTxt)
        val subTxt = textPaint(9f, Color.parseColor("#CBD5E1"))
        canvas.drawText(subtitle.take(78), MARGIN_X + 66f, 84f, subTxt)

        return 104f
    }

    private fun drawCompactHeader(canvas: Canvas, title: String, subtitle: String): Float {
        val bgPaint = Paint().apply { color = Color.parseColor("#0F172A") }
        canvas.drawRoundRect(RectF(MARGIN_X, 24f, PAGE_WIDTH - MARGIN_X, 68f), 8f, 8f, bgPaint)
        canvas.drawText("TECH VEHICLE • $title", MARGIN_X + 14f, 44f, textPaint(12f, Color.WHITE, bold = true))
        canvas.drawText(subtitle.take(80), MARGIN_X + 14f, 59f, textPaint(8.5f, Color.parseColor("#94A3B8")))
        return 80f
    }

    private fun drawSectionBanner(canvas: Canvas, y: Float, label: String) {
        val accent = Paint().apply { color = Color.parseColor("#0284C7") }
        canvas.drawRect(MARGIN_X, y, MARGIN_X + 4f, y + 14f, accent)
        canvas.drawText(label, MARGIN_X + 10f, y + 11f, textPaint(10.5f, Color.parseColor("#0F172A"), bold = true))
    }

    private fun drawKeyValueGrid(canvas: Canvas, startY: Float, pairs: List<Pair<String, String>>): Float {
        var y = startY
        val cardBg = Paint().apply { color = Color.parseColor("#F8FAFC") }
        val cardBorder = Paint().apply { color = Color.parseColor("#E2E8F0"); style = Paint.Style.STROKE; strokeWidth = 1f }
        val colW = (CONTENT_WIDTH - 10f) / 2f
        val kPaint = textPaint(8f, Color.parseColor("#64748B"), bold = true)
        val vPaint = textPaint(9.5f, Color.parseColor("#0F172A"), bold = true)

        pairs.chunked(2).forEach { row ->
            row.forEachIndexed { idx, (k, v) ->
                val x = MARGIN_X + idx * (colW + 10f)
                val rect = RectF(x, y, x + colW, y + 36f)
                canvas.drawRoundRect(rect, 6f, 6f, cardBg)
                canvas.drawRoundRect(rect, 6f, 6f, cardBorder)
                canvas.drawText(k.uppercase(), x + 8f, y + 13f, kPaint)
                canvas.drawText(v.take(36), x + 8f, y + 28f, vPaint)
            }
            y += 42f
        }
        return y
    }

    private fun drawKpiGrid(canvas: Canvas, startY: Float, items: List<Pair<String, String>>): Float {
        var y = startY
        val colW = (CONTENT_WIDTH - 12f) / 2f
        val bg = Paint().apply { color = Color.parseColor("#EFF6FF") }
        val border = Paint().apply { color = Color.parseColor("#BFDBFE"); style = Paint.Style.STROKE; strokeWidth = 1f }
        val labelPaint = textPaint(8.5f, Color.parseColor("#1E40AF"), bold = true)
        val valPaint = textPaint(12f, Color.parseColor("#0F172A"), bold = true)

        items.chunked(2).forEach { row ->
            row.forEachIndexed { idx, (k, v) ->
                val x = MARGIN_X + idx * (colW + 12f)
                val rect = RectF(x, y, x + colW, y + 44f)
                canvas.drawRoundRect(rect, 8f, 8f, bg)
                canvas.drawRoundRect(rect, 8f, 8f, border)
                canvas.drawText(k, x + 10f, y + 15f, labelPaint)
                canvas.drawText(v.take(28), x + 10f, y + 34f, valPaint)
            }
            y += 50f
        }
        return y
    }

    private fun drawPdfCategoryChart(
        canvas: Canvas,
        left: Float,
        top: Float,
        width: Float,
        height: Float,
        slices: List<com.techvehicle.app.data.model.CategoryBreakdownSlice>
    ) {
        val border = Paint().apply { color = Color.parseColor("#E2E8F0"); style = Paint.Style.STROKE; strokeWidth = 1f }
        canvas.drawRoundRect(RectF(left, top, left + width, top + height), 8f, 8f, border)
        canvas.drawText("Category Distribution", left + 10f, top + 16f, textPaint(9.5f, Color.parseColor("#0F172A"), bold = true))

        if (slices.isEmpty()) {
            canvas.drawText("No category data in period.", left + 12f, top + 90f, textPaint(9f, Color.parseColor("#64748B")))
            return
        }

        val centerX = left + 56f
        val centerY = top + 96f
        val radius = 38f
        val oval = RectF(centerX - radius, centerY - radius, centerX + radius, centerY + radius)
        var startAngle = -90f
        slices.forEachIndexed { idx, slice ->
            val sweep = max(4f, (slice.percentage.toFloat() / 100f) * 360f)
            val arcPaint = Paint().apply {
                color = paletteColors[idx % paletteColors.size]
                style = Paint.Style.STROKE
                strokeWidth = 16f
                isAntiAlias = true
            }
            canvas.drawArc(oval, startAngle, sweep - 1.5f, false, arcPaint)
            startAngle += sweep
        }

        var ly = top + 40f
        val legendPaint = textPaint(8f, Color.parseColor("#1E293B"))
        slices.take(6).forEachIndexed { idx, slice ->
            val dot = Paint().apply { color = paletteColors[idx % paletteColors.size] }
            canvas.drawCircle(left + 114f, ly - 3f, 3.5f, dot)
            canvas.drawText(
                "${slice.category.take(14)} ${slice.percentage.toInt()}%",
                left + 122f,
                ly,
                legendPaint
            )
            ly += 18f
        }
    }

    private fun drawPdfBarChart(
        canvas: Canvas,
        left: Float,
        top: Float,
        width: Float,
        height: Float,
        title: String,
        labels: List<String>,
        values: List<Float>,
        barColor: Int
    ) {
        val border = Paint().apply { color = Color.parseColor("#E2E8F0"); style = Paint.Style.STROKE; strokeWidth = 1f }
        canvas.drawRoundRect(RectF(left, top, left + width, top + height), 8f, 8f, border)
        canvas.drawText(title, left + 10f, top + 16f, textPaint(9.5f, Color.parseColor("#0F172A"), bold = true))

        if (values.isEmpty()) {
            canvas.drawText("No fuel spend logs in period.", left + 12f, top + 90f, textPaint(9f, Color.parseColor("#64748B")))
            return
        }

        val maxV = max(1f, values.maxOrNull() ?: 1f)
        val plotLeft = left + 14f
        val plotW = width - 28f
        val plotBottom = top + height - 26f
        val plotH = height - 60f
        val slotW = plotW / values.size.coerceAtLeast(1)
        val barW = min(20f, slotW * 0.58f)
        val fillPaint = Paint().apply { color = barColor }
        val lblPaint = textPaint(7f, Color.parseColor("#64748B"))

        values.forEachIndexed { idx, v ->
            val h = max(3f, (v / maxV) * plotH)
            val x = plotLeft + idx * slotW + (slotW - barW) / 2f
            canvas.drawRoundRect(RectF(x, plotBottom - h, x + barW, plotBottom), 3f, 3f, fillPaint)
            canvas.drawText(labels[idx].takeLast(5), x - 2f, plotBottom + 12f, lblPaint)
        }
    }

    private fun drawPdfLineChart(
        canvas: Canvas,
        left: Float,
        top: Float,
        width: Float,
        height: Float,
        title: String,
        labels: List<String>,
        values: List<Float>,
        lineColor: Int
    ) {
        val border = Paint().apply { color = Color.parseColor("#E2E8F0"); style = Paint.Style.STROKE; strokeWidth = 1f }
        canvas.drawRoundRect(RectF(left, top, left + width, top + height), 8f, 8f, border)
        canvas.drawText(title, left + 10f, top + 16f, textPaint(9.5f, Color.parseColor("#0F172A"), bold = true))

        if (values.isEmpty()) {
            canvas.drawText("No trend entries recorded in period.", left + 12f, top + 76f, textPaint(9f, Color.parseColor("#64748B")))
            return
        }

        val maxV = max(1f, values.maxOrNull() ?: 1f)
        val minV = min(maxV, values.minOrNull() ?: 0f)
        val range = if (maxV - minV > 1f) maxV - minV else maxV
        val plotLeft = left + 24f
        val plotW = width - 48f
        val plotTop = top + 34f
        val plotH = height - 66f

        val linePaint = Paint().apply {
            color = lineColor
            strokeWidth = 2.2f
            style = Paint.Style.STROKE
            isAntiAlias = true
        }
        val dotPaint = Paint().apply { color = lineColor; isAntiAlias = true }
        val lblPaint = textPaint(7.5f, Color.parseColor("#64748B"))

        var prevX = 0f
        var prevY = 0f
        values.forEachIndexed { idx, v ->
            val x = if (values.size == 1) plotLeft + plotW / 2f else plotLeft + (idx.toFloat() / (values.size - 1)) * plotW
            val y = plotTop + plotH * (1f - ((v - minV) / range).coerceIn(0f, 1f))
            if (idx > 0) {
                canvas.drawLine(prevX, prevY, x, y, linePaint)
            }
            canvas.drawCircle(x, y, 3.5f, dotPaint)
            if (values.size <= 8 || idx == 0 || idx == values.lastIndex || idx % 2 == 0) {
                canvas.drawText(labels[idx], x - 12f, plotTop + plotH + 14f, lblPaint)
            }
            prevX = x
            prevY = y
        }
    }

    private fun drawWrappedText(
        canvas: Canvas,
        text: String,
        x: Float,
        startY: Float,
        maxWidth: Float,
        paint: Paint,
        lineHeight: Float
    ): Float {
        var y = startY
        val words = text.split(" ")
        val line = StringBuilder()
        for (word in words) {
            val candidate = if (line.isEmpty()) word else "$line $word"
            if (paint.measureText(candidate) > maxWidth && line.isNotEmpty()) {
                canvas.drawText(line.toString(), x, y, paint)
                y += lineHeight
                line.clear()
                line.append(word)
            } else {
                line.clear()
                line.append(candidate)
            }
        }
        if (line.isNotEmpty()) {
            canvas.drawText(line.toString(), x, y, paint)
            y += lineHeight
        }
        return y
    }

    private fun drawFooter(canvas: Canvas, pageNum: Int, totalPages: Int, generatedAt: String) {
        val divider = Paint().apply { color = Color.parseColor("#E2E8F0"); strokeWidth = 1f }
        canvas.drawLine(MARGIN_X, PAGE_HEIGHT - 36f, PAGE_WIDTH - MARGIN_X, PAGE_HEIGHT - 36f, divider)
        val fPaint = textPaint(8.5f, Color.parseColor("#64748B"))
        canvas.drawText("Tech Vehicle • Generated $generatedAt", MARGIN_X, PAGE_HEIGHT - 20f, fPaint)
        canvas.drawText("Page $pageNum of $totalPages", PAGE_WIDTH - MARGIN_X - 58f, PAGE_HEIGHT - 20f, fPaint)
    }

    private fun textPaint(sizeSp: Float, colorInt: Int, bold: Boolean = false): Paint = Paint().apply {
        color = colorInt
        textSize = sizeSp
        isAntiAlias = true
        typeface = if (bold) Typeface.create(Typeface.DEFAULT, Typeface.BOLD) else Typeface.DEFAULT
    }
}
