package com.techvehicle.app.data.vision

import android.content.ActivityNotFoundException
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.techvehicle.app.data.export.PdfActionOutcome
import com.techvehicle.app.data.model.AiVisionStructuredReport
import com.techvehicle.app.data.model.RelatedCatalogBundle
import com.techvehicle.app.data.model.VisionSeverity
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

data class GeneratedVisionPdfResult(
    val file: File,
    val contentUri: Uri,
    val fileName: String,
    val pageCount: Int
)

object VisionScanPdfGenerator {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN_X = 36f
    private const val CONTENT_WIDTH = PAGE_WIDTH - MARGIN_X * 2f
    private const val BOTTOM_LIMIT = PAGE_HEIGHT - 56f

    fun generateVisionReportPdf(
        context: Context,
        report: AiVisionStructuredReport,
        relatedCatalog: RelatedCatalogBundle,
        userNotes: String = "",
        capturedBitmap: Bitmap? = null
    ): Result<GeneratedVisionPdfResult> = runCatching {
        val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
        val safeTitleSlug = report.identification
            .replace(Regex("[^a-zA-Z0-9_-]"), "_")
            .take(28)
            .ifBlank { "vehicle_scan" }
        val timestampSlug = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss", Locale.US))
        val generatedAt = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", Locale.US))
        val fileName = "TVA_AI_Vision_${safeTitleSlug}_$timestampSlug.pdf"
        val outFile = File(reportsDir, fileName)

        val pdfDoc = PdfDocument()
        var pageIndex = 1
        var page = pdfDoc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageIndex).create())
        var canvas = page.canvas

        fun newPage() {
            pdfDoc.finishPage(page)
            pageIndex += 1
            page = pdfDoc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageIndex).create())
            canvas = page.canvas
        }

        fun ensureSpace(neededHeight: Float, currentY: Float): Float {
            return if (currentY + neededHeight > BOTTOM_LIMIT) {
                newPage()
                drawContinuationHeader(canvas, report.identification, generatedAt)
            } else {
                currentY
            }
        }

        // Page 1 Header
        var y = drawBrandHeader(
            canvas = canvas,
            title = "TVA AI Vision Diagnostic Report",
            subtitle = "${report.vehicleType.displayName} • ${report.scanMode.label} • $generatedAt"
        )

        // Hero Preview + Summary
        val previewBoxHeight = if (capturedBitmap != null) 118f else 84f
        y = ensureSpace(previewBoxHeight + 12f, y)

        val heroBg = Paint().apply { color = Color.parseColor("#F8FAFC") }
        val heroBorder = Paint().apply {
            color = Color.parseColor("#CBD5E1")
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        canvas.drawRoundRect(RectF(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + previewBoxHeight), 10f, 10f, heroBg)
        canvas.drawRoundRect(RectF(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + previewBoxHeight), 10f, 10f, heroBorder)

        var textStartX = MARGIN_X + 12f
        var textWidth = CONTENT_WIDTH - 24f
        if (capturedBitmap != null && !capturedBitmap.isRecycled) {
            val imgRect = RectF(MARGIN_X + 10f, y + 10f, MARGIN_X + 126f, y + previewBoxHeight - 10f)
            val srcRect = Rect(0, 0, capturedBitmap.width, capturedBitmap.height)
            canvas.drawBitmap(capturedBitmap, srcRect, imgRect, null)
            textStartX = MARGIN_X + 138f
            textWidth = PAGE_WIDTH - MARGIN_X - 12f - textStartX
        }

        var heroY = y + 20f
        heroY = drawWrappedText(
            canvas = canvas,
            text = report.identification,
            x = textStartX,
            startY = heroY,
            maxWidth = textWidth,
            paint = textPaint(13f, Color.parseColor("#0F172A"), bold = true),
            lineHeight = 16f
        )
        if (report.technicalName.isNotBlank() && report.technicalName != report.identification) {
            heroY = drawWrappedText(
                canvas = canvas,
                text = "Technical: ${report.technicalName} | Common: ${report.commonName}",
                x = textStartX,
                startY = heroY + 2f,
                maxWidth = textWidth,
                paint = textPaint(8.8f, Color.parseColor("#475569")),
                lineHeight = 12f
            )
        }
        heroY = drawWrappedText(
            canvas = canvas,
            text = "Category: ${report.category} • Confidence: ${report.confidence.label} • Severity: ${report.severity.label}",
            x = textStartX,
            startY = heroY + 4f,
            maxWidth = textWidth,
            paint = textPaint(8.8f, severityColorInt(report.severity), bold = true),
            lineHeight = 12f
        )
        y += previewBoxHeight + 14f

        // Immediate Action Box
        if (report.immediateAction.isNotBlank()) {
            val linesEst = estimateLines(report.immediateAction, CONTENT_WIDTH - 24f, textPaint(9.5f, Color.BLACK))
            val boxH = (linesEst * 13f + 30f).coerceAtLeast(48f)
            y = ensureSpace(boxH + 10f, y)
            val alertBg = Paint().apply {
                color = when (report.severity) {
                    VisionSeverity.CRITICAL -> Color.parseColor("#FEF2F2")
                    VisionSeverity.CAUTION -> Color.parseColor("#FFFBEB")
                    VisionSeverity.INFORMATIONAL -> Color.parseColor("#EFF6FF")
                }
            }
            val alertBorder = Paint().apply {
                color = severityColorInt(report.severity)
                style = Paint.Style.STROKE
                strokeWidth = 1.2f
            }
            canvas.drawRoundRect(RectF(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + boxH), 8f, 8f, alertBg)
            canvas.drawRoundRect(RectF(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + boxH), 8f, 8f, alertBorder)
            canvas.drawText(
                "IMMEDIATE ACTION",
                MARGIN_X + 12f,
                y + 16f,
                textPaint(8.5f, severityColorInt(report.severity), bold = true)
            )
            drawWrappedText(
                canvas = canvas,
                text = report.immediateAction,
                x = MARGIN_X + 12f,
                startY = y + 30f,
                maxWidth = CONTENT_WIDTH - 24f,
                paint = textPaint(9.5f, Color.parseColor("#0F172A"), bold = true),
                lineHeight = 13f
            )
            y += boxH + 14f
        }

        fun drawSectionTitle(title: String) {
            y = ensureSpace(28f, y)
            val accent = Paint().apply { color = Color.parseColor("#0284C7") }
            canvas.drawRect(MARGIN_X, y, MARGIN_X + 4f, y + 14f, accent)
            canvas.drawText(title, MARGIN_X + 10f, y + 11f, textPaint(10.5f, Color.parseColor("#0F172A"), bold = true))
            y += 20f
        }

        fun drawBulletOrParagraph(text: String, bold: Boolean = false) {
            val paint = textPaint(9f, Color.parseColor("#1E293B"), bold = bold)
            val needed = estimateLines(text, CONTENT_WIDTH - 14f, paint) * 12.5f + 6f
            y = ensureSpace(needed, y)
            y = drawWrappedText(
                canvas = canvas,
                text = text,
                x = MARGIN_X + 10f,
                startY = y,
                maxWidth = CONTENT_WIDTH - 14f,
                paint = paint,
                lineHeight = 12.5f
            )
            y += 4f
        }

        drawSectionTitle("1. Quick Overview & Location")
        if (report.mainFunction.isNotBlank()) drawBulletOrParagraph("Function: ${report.mainFunction}")
        if (report.location.isNotBlank()) drawBulletOrParagraph("Typical Location: ${report.location}")
        if (report.workingPrinciple.isNotBlank()) drawBulletOrParagraph("How It Works: ${report.workingPrinciple}")
        report.imageObservations.forEach { obs ->
            drawBulletOrParagraph("• Observed in photo: $obs")
        }

        if (report.possibleFaults.isNotEmpty()) {
            drawSectionTitle("2. Possible Faults & Causes")
            report.possibleFaults.forEachIndexed { idx, fault ->
                drawBulletOrParagraph("${idx + 1}. ${fault.title} [${fault.severity.label}]", bold = true)
                if (fault.cause.isNotBlank()) drawBulletOrParagraph("   Cause: ${fault.cause}")
                if (fault.symptoms.isNotBlank()) drawBulletOrParagraph("   Symptoms: ${fault.symptoms}")
            }
        }

        if (report.inspectionSteps.isNotEmpty()) {
            drawSectionTitle("3. Diagnosis & Inspection Steps")
            report.inspectionSteps.forEachIndexed { idx, step ->
                drawBulletOrParagraph("${idx + 1}. $step")
            }
        }

        if (report.repairRecommendations.isNotEmpty() || report.requiredTools.isNotEmpty()) {
            drawSectionTitle("4. Repair Recommendations & Tools")
            report.repairRecommendations.forEachIndexed { idx, rec ->
                drawBulletOrParagraph("${idx + 1}. $rec")
            }
            if (report.requiredTools.isNotEmpty()) {
                drawBulletOrParagraph("Required Tools: ${report.requiredTools.joinToString(", ")}", bold = true)
            }
        }

        if (report.safetyWarnings.isNotEmpty()) {
            drawSectionTitle("5. Safety Warnings")
            report.safetyWarnings.forEach { warn ->
                drawBulletOrParagraph("⚠ $warn")
            }
        }

        if (!relatedCatalog.isEmpty || report.relatedDtcCodes.isNotEmpty() || report.additionalInformation.isNotBlank() || userNotes.isNotBlank()) {
            drawSectionTitle("6. Related Technical Reference & Notes")
            if (report.relatedDtcCodes.isNotEmpty()) {
                drawBulletOrParagraph("Related Fault Codes: ${report.relatedDtcCodes.joinToString(", ")}", bold = true)
            }
            if (relatedCatalog.matchingDtcs.isNotEmpty()) {
                drawBulletOrParagraph("Verified Catalog DTCs: ${relatedCatalog.matchingDtcs.joinToString { "${it.code} (${it.faultDescription.take(48)})" }}")
            }
            if (relatedCatalog.matchingParts.isNotEmpty()) {
                drawBulletOrParagraph("Relevant OEM Parts: ${relatedCatalog.matchingParts.joinToString { "${it.partNumber} - ${it.name}" }}")
            }
            if (report.additionalInformation.isNotBlank()) {
                drawBulletOrParagraph(report.additionalInformation)
            }
            if (userNotes.isNotBlank()) {
                drawBulletOrParagraph("Technician Notes: $userNotes", bold = true)
            }
        }

        y = ensureSpace(36f, y)
        y += 8f
        drawWrappedText(
            canvas = canvas,
            text = "Disclaimer: Visual AI analysis assists field triage only. Verify physical voltages, pressures, clearances, and OEM service manuals before teardown or driving.",
            x = MARGIN_X,
            startY = y,
            maxWidth = CONTENT_WIDTH,
            paint = textPaint(8f, Color.parseColor("#64748B")),
            lineHeight = 11f
        )

        pdfDoc.finishPage(page)

        FileOutputStream(outFile).use { stream ->
            pdfDoc.writeTo(stream)
        }
        pdfDoc.close()

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            outFile
        )

        GeneratedVisionPdfResult(
            file = outFile,
            contentUri = uri,
            fileName = fileName,
            pageCount = pageIndex
        )
    }

    fun savePdfToDownloads(context: Context, generated: GeneratedVisionPdfResult): PdfActionOutcome {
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
                    ?: return PdfActionOutcome.Error("Unable to create PDF file in Downloads.")
                resolver.openOutputStream(destUri)?.use { out ->
                    generated.file.inputStream().use { input -> input.copyTo(out) }
                } ?: return PdfActionOutcome.Error("Unable to open Downloads output stream.")
                values.clear()
                values.put(MediaStore.Downloads.IS_PENDING, 0)
                resolver.update(destUri, values, null, null)
                PdfActionOutcome.Success("Saved PDF to Downloads/TechVehicleReports/${generated.fileName}")
            } else {
                val fallbackDir = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "TechVehicleReports").apply { mkdirs() }
                val dest = File(fallbackDir, generated.fileName)
                generated.file.copyTo(dest, overwrite = true)
                PdfActionOutcome.Success("Saved PDF to ${dest.absolutePath}")
            }
        } catch (e: Exception) {
            PdfActionOutcome.Error(e.localizedMessage ?: "Failed to save PDF report.")
        }
    }

    fun sharePdfViaAndroidSheet(
        context: Context,
        generated: GeneratedVisionPdfResult,
        summaryTitle: String
    ): PdfActionOutcome {
        return try {
            val baseIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, generated.contentUri)
                putExtra(Intent.EXTRA_SUBJECT, "TVA AI Vision Report - $summaryTitle")
                putExtra(Intent.EXTRA_TEXT, "TVA AI Vision diagnostic report for $summaryTitle (${generated.pageCount} page PDF).")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(baseIntent, "Share AI Vision Report PDF").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            PdfActionOutcome.Success("Opened share options for ${generated.fileName}.")
        } catch (_: ActivityNotFoundException) {
            PdfActionOutcome.Error("No compatible app found on this device to share the PDF.")
        } catch (e: Exception) {
            PdfActionOutcome.Error(e.localizedMessage ?: "Unable to share PDF report.")
        }
    }

    private fun severityColorInt(severity: VisionSeverity): Int = when (severity) {
        VisionSeverity.CRITICAL -> Color.parseColor("#DC2626")
        VisionSeverity.CAUTION -> Color.parseColor("#D97706")
        VisionSeverity.INFORMATIONAL -> Color.parseColor("#0284C7")
    }

    private fun drawBrandHeader(canvas: Canvas, title: String, subtitle: String): Float {
        val bgPaint = Paint().apply { color = Color.parseColor("#0F172A") }
        canvas.drawRoundRect(RectF(MARGIN_X, 28f, PAGE_WIDTH - MARGIN_X, 94f), 10f, 10f, bgPaint)
        val badgePaint = Paint().apply { color = Color.parseColor("#FACC15") }
        canvas.drawRoundRect(RectF(MARGIN_X + 14f, 42f, MARGIN_X + 54f, 80f), 8f, 8f, badgePaint)
        canvas.drawText("TVA", MARGIN_X + 20f, 66f, textPaint(14f, Color.parseColor("#0F172A"), bold = true))
        canvas.drawText("TECH VEHICLE • SMART VISION SCANNER", MARGIN_X + 66f, 48f, textPaint(9f, Color.parseColor("#FACC15"), bold = true))
        canvas.drawText(title, MARGIN_X + 66f, 67f, textPaint(15f, Color.WHITE, bold = true))
        canvas.drawText(subtitle.take(78), MARGIN_X + 66f, 83f, textPaint(8.5f, Color.parseColor("#CBD5E1")))
        return 108f
    }

    private fun drawContinuationHeader(canvas: Canvas, title: String, generatedAt: String): Float {
        val bgPaint = Paint().apply { color = Color.parseColor("#0F172A") }
        canvas.drawRoundRect(RectF(MARGIN_X, 24f, PAGE_WIDTH - MARGIN_X, 64f), 8f, 8f, bgPaint)
        canvas.drawText("TVA AI Vision • ${title.take(45)}", MARGIN_X + 14f, 42f, textPaint(11f, Color.WHITE, bold = true))
        canvas.drawText("Continued • Generated $generatedAt", MARGIN_X + 14f, 56f, textPaint(8.5f, Color.parseColor("#94A3B8")))
        return 80f
    }

    private fun estimateLines(text: String, maxWidth: Float, paint: Paint): Int {
        if (text.isBlank()) return 1
        var lines = 1
        val line = StringBuilder()
        for (word in text.split(" ")) {
            val candidate = if (line.isEmpty()) word else "$line $word"
            if (paint.measureText(candidate) > maxWidth && line.isNotEmpty()) {
                lines++
                line.clear()
                line.append(word)
            } else {
                line.clear()
                line.append(candidate)
            }
        }
        return lines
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
        val line = StringBuilder()
        for (word in text.split(" ")) {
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

    private fun textPaint(sizeSp: Float, colorInt: Int, bold: Boolean = false): Paint = Paint().apply {
        color = colorInt
        textSize = sizeSp
        isAntiAlias = true
        typeface = if (bold) Typeface.create(Typeface.DEFAULT, Typeface.BOLD) else Typeface.DEFAULT
    }
}
