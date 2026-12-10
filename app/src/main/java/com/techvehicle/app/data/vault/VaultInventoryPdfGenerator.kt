package com.techvehicle.app.data.vault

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
import com.techvehicle.app.data.local.DocumentEntity
import com.techvehicle.app.data.local.VehicleEntity
import com.techvehicle.app.data.model.ExpiryReminderTier
import com.techvehicle.app.data.model.VaultCategoryCatalog
import com.techvehicle.app.data.model.VaultExpiryEngine
import com.techvehicle.app.data.model.VaultSearchEngine
import com.techvehicle.app.data.model.VaultVehicleType
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

data class VaultInventoryPdfResult(
    val file: File,
    val contentUri: Uri,
    val fileName: String,
    val pageCount: Int,
    val documentCount: Int
)

object VaultInventoryPdfGenerator {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN_X = 36f
    private const val CONTENT_WIDTH = PAGE_WIDTH - MARGIN_X * 2f

    fun generateInventorySummaryPdf(
        context: Context,
        vehicles: List<VehicleEntity>,
        documents: List<DocumentEntity>,
        selectedVehicle: VehicleEntity? = null
    ): Result<VaultInventoryPdfResult> = runCatching {
        val scopedDocs = documents
            .filter { !it.isTrashed }
            .filter { doc ->
                selectedVehicle == null ||
                    doc.vehicleId == selectedVehicle.id ||
                    doc.vehicleNumber.equals(selectedVehicle.registrationNumber, ignoreCase = true)
            }
        val metrics = VaultSearchEngine.computeMetrics(
            vehicles = selectedVehicle?.let { listOf(it) } ?: vehicles,
            documents = scopedDocs
        )
        val generatedAt = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", Locale.US))
        val rowsPerPage = 16
        val chunks = if (scopedDocs.isEmpty()) listOf(emptyList()) else scopedDocs.chunked(rowsPerPage)
        val totalPages = chunks.size

        val pdfDoc = PdfDocument()
        chunks.forEachIndexed { idx, chunk ->
            val pageNum = idx + 1
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create()
            val page = pdfDoc.startPage(pageInfo)
            val canvas = page.canvas

            var y = drawHeader(
                canvas = canvas,
                scopeLabel = selectedVehicle?.let {
                    "${it.name} (${it.registrationNumber.ifBlank { VaultVehicleType.fromId(it.vehicleType).shortLabel }})"
                } ?: "All Vehicles (${metrics.totalVehicles})",
                generatedAt = generatedAt
            )

            if (idx == 0) {
                y = drawSummaryGrid(
                    canvas = canvas,
                    startY = y + 10f,
                    items = listOf(
                        "Total Documents" to "${metrics.totalDocuments}",
                        "Valid / Active" to "${metrics.activeValidDocuments}",
                        "Expiring Soon" to "${metrics.expiringSoonDocuments}",
                        "Expired" to "${metrics.expiredDocuments}"
                    )
                )
                if (selectedVehicle != null) {
                    y = drawVehicleProfileBox(canvas, y + 8f, selectedVehicle)
                }
            }

            y += 14f
            drawSectionBanner(canvas, y, "DOCUMENT INVENTORY SUMMARY (NO PRIVATE FILE CONTENTS EXPOSED)")
            y += 22f

            if (chunk.isEmpty()) {
                canvas.drawText(
                    "No active documents recorded for the selected vehicle filter.",
                    MARGIN_X,
                    y + 18f,
                    textPaint(10.5f, Color.parseColor("#64748B"))
                )
            } else {
                val hdrBg = Paint().apply { color = Color.parseColor("#0F172A") }
                canvas.drawRoundRect(RectF(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + 22f), 4f, 4f, hdrBg)
                val hdrTxt = textPaint(8.2f, Color.WHITE, bold = true)
                canvas.drawText("DOCUMENT", MARGIN_X + 6f, y + 14.5f, hdrTxt)
                canvas.drawText("CATEGORY", MARGIN_X + 146f, y + 14.5f, hdrTxt)
                canvas.drawText("VEHICLE REG", MARGIN_X + 264f, y + 14.5f, hdrTxt)
                canvas.drawText("EXPIRY", MARGIN_X + 356f, y + 14.5f, hdrTxt)
                canvas.drawText("STATUS", MARGIN_X + 432f, y + 14.5f, hdrTxt)
                y += 26f

                val rowTxt = textPaint(8.2f, Color.parseColor("#1E293B"))
                val rowBold = textPaint(8.3f, Color.parseColor("#0F172A"), bold = true)
                val stripePaint = Paint().apply { color = Color.parseColor("#F8FAFC") }
                val divider = Paint().apply { color = Color.parseColor("#E2E8F0"); strokeWidth = 0.7f }

                chunk.forEachIndexed { rowIdx, doc ->
                    if (rowIdx % 2 == 1) {
                        canvas.drawRect(MARGIN_X, y - 3f, PAGE_WIDTH - MARGIN_X, y + 26f, stripePaint)
                    }
                    val expiry = VaultExpiryEngine.evaluate(doc)
                    val statusColor = when {
                        expiry.tier == ExpiryReminderTier.EXPIRED -> Color.parseColor("#DC2626")
                        expiry.tier.isExpiringSoon -> Color.parseColor("#D97706")
                        else -> Color.parseColor("#059669")
                    }
                    val cat = VaultCategoryCatalog.resolveDisplayCategory(doc)
                    val expiryText = expiry.parsedExpiryDate?.toString() ?: doc.expiryStatus.ifBlank { "No Expiry" }
                    val subMeta = buildString {
                        if (doc.documentNumber.isNotBlank()) append("#${doc.documentNumber.take(16)}")
                        if (doc.fileExtension.isNotBlank()) {
                            if (isNotEmpty()) append(" • ")
                            append(doc.fileExtension.uppercase(Locale.US))
                        }
                    }

                    canvas.drawText(doc.title.take(24), MARGIN_X + 6f, y + 10f, rowBold)
                    if (subMeta.isNotBlank()) {
                        canvas.drawText(subMeta.take(28), MARGIN_X + 6f, y + 21f, textPaint(7.2f, Color.parseColor("#64748B")))
                    }
                    canvas.drawText(cat.take(20), MARGIN_X + 146f, y + 12f, rowTxt)
                    canvas.drawText(doc.vehicleNumber.ifBlank { "-" }.take(15), MARGIN_X + 264f, y + 12f, rowTxt)
                    canvas.drawText(expiryText.take(12), MARGIN_X + 356f, y + 12f, rowTxt)
                    canvas.drawText(expiry.badgeText.take(16), MARGIN_X + 432f, y + 12f, textPaint(8f, statusColor, bold = true))
                    canvas.drawLine(MARGIN_X, y + 26f, PAGE_WIDTH - MARGIN_X, y + 26f, divider)
                    y += 30f
                }
            }

            drawFooter(canvas, pageNum, totalPages, generatedAt)
            pdfDoc.finishPage(page)
        }

        val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
        val stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss", Locale.US))
        val slug = (selectedVehicle?.registrationNumber ?: "All_Vehicles")
            .replace(Regex("[^a-zA-Z0-9_-]"), "_")
            .take(24)
            .ifBlank { "Vault" }
        val fileName = "TVA_Document_Inventory_${slug}_$stamp.pdf"
        val outFile = File(reportsDir, fileName)
        FileOutputStream(outFile).use { stream ->
            pdfDoc.writeTo(stream)
        }
        pdfDoc.close()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
        VaultInventoryPdfResult(
            file = outFile,
            contentUri = uri,
            fileName = fileName,
            pageCount = totalPages,
            documentCount = scopedDocs.size
        )
    }

    fun downloadInventoryPdf(context: Context, pdf: VaultInventoryPdfResult): VaultFileActionOutcome {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, pdf.fileName)
                    put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/TechVehicleVault")
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val destUri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    ?: return VaultFileActionOutcome.Error("Unable to create file in Downloads.")
                resolver.openOutputStream(destUri)?.use { out ->
                    pdf.file.inputStream().use { it.copyTo(out) }
                }
                values.clear()
                values.put(MediaStore.Downloads.IS_PENDING, 0)
                resolver.update(destUri, values, null, null)
                VaultFileActionOutcome.Success("Saved ${pdf.fileName} to Downloads/TechVehicleVault")
            } else {
                val dir = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "TechVehicleVault").apply { mkdirs() }
                val dest = File(dir, pdf.fileName)
                pdf.file.copyTo(dest, overwrite = true)
                VaultFileActionOutcome.Success("Saved to ${dest.absolutePath}")
            }
        } catch (e: Exception) {
            VaultFileActionOutcome.Error(e.localizedMessage ?: "Failed to save inventory PDF.")
        }
    }

    fun shareInventoryPdf(context: Context, pdf: VaultInventoryPdfResult): VaultFileActionOutcome {
        return try {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, pdf.contentUri)
                putExtra(Intent.EXTRA_SUBJECT, "TVA Smart Document Vault Inventory (${pdf.documentCount} Docs)")
                putExtra(Intent.EXTRA_TEXT, "Vehicle document inventory summary (${pdf.documentCount} records).")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Share Document Inventory PDF").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            })
            VaultFileActionOutcome.Success("Opened Share Sheet for ${pdf.fileName}.")
        } catch (_: ActivityNotFoundException) {
            VaultFileActionOutcome.Error("No compatible app found to share PDF.")
        } catch (e: Exception) {
            VaultFileActionOutcome.Error(e.localizedMessage ?: "Unable to share inventory PDF.")
        }
    }

    private fun drawHeader(canvas: Canvas, scopeLabel: String, generatedAt: String): Float {
        val bg = Paint().apply { color = Color.parseColor("#0F172A") }
        canvas.drawRoundRect(RectF(MARGIN_X, 26f, PAGE_WIDTH - MARGIN_X, 90f), 10f, 10f, bg)
        val badge = Paint().apply { color = Color.parseColor("#FACC15") }
        canvas.drawRoundRect(RectF(MARGIN_X + 12f, 38f, MARGIN_X + 48f, 76f), 8f, 8f, badge)
        canvas.drawText("TVA", MARGIN_X + 17f, 62f, textPaint(12f, Color.parseColor("#0F172A"), bold = true))

        canvas.drawText("TVA SMART DOCUMENT VAULT", MARGIN_X + 60f, 46f, textPaint(9.5f, Color.parseColor("#FACC15"), bold = true))
        canvas.drawText("Vehicle Document Inventory Summary", MARGIN_X + 60f, 65f, textPaint(15f, Color.WHITE, bold = true))
        canvas.drawText("Scope: $scopeLabel • $generatedAt", MARGIN_X + 60f, 80f, textPaint(8.5f, Color.parseColor("#CBD5E1")))
        return 94f
    }

    private fun drawSummaryGrid(canvas: Canvas, startY: Float, items: List<Pair<String, String>>): Float {
        val colW = (CONTENT_WIDTH - 18f) / 4f
        val bg = Paint().apply { color = Color.parseColor("#EFF6FF") }
        val border = Paint().apply { color = Color.parseColor("#BFDBFE"); style = Paint.Style.STROKE; strokeWidth = 1f }
        items.forEachIndexed { idx, (label, value) ->
            val x = MARGIN_X + idx * (colW + 6f)
            val rect = RectF(x, startY, x + colW, startY + 46f)
            canvas.drawRoundRect(rect, 8f, 8f, bg)
            canvas.drawRoundRect(rect, 8f, 8f, border)
            canvas.drawText(label, x + 8f, startY + 15f, textPaint(7.8f, Color.parseColor("#1E40AF"), bold = true))
            canvas.drawText(value, x + 8f, startY + 36f, textPaint(15f, Color.parseColor("#0F172A"), bold = true))
        }
        return startY + 50f
    }

    private fun drawVehicleProfileBox(canvas: Canvas, startY: Float, vehicle: VehicleEntity): Float {
        val bg = Paint().apply { color = Color.parseColor("#F8FAFC") }
        val border = Paint().apply { color = Color.parseColor("#CBD5E1"); style = Paint.Style.STROKE; strokeWidth = 1f }
        val rect = RectF(MARGIN_X, startY, PAGE_WIDTH - MARGIN_X, startY + 42f)
        canvas.drawRoundRect(rect, 8f, 8f, bg)
        canvas.drawRoundRect(rect, 8f, 8f, border)
        val typeLabel = VaultVehicleType.fromId(vehicle.vehicleType).labelEn
        canvas.drawText(
            "${vehicle.name} • ${vehicle.brand} ${vehicle.model}".trim(),
            MARGIN_X + 10f,
            startY + 16f,
            textPaint(10f, Color.parseColor("#0F172A"), bold = true)
        )
        canvas.drawText(
            "Type: $typeLabel | Reg: ${vehicle.registrationNumber.ifBlank { "N/A" }} | Fuel: ${vehicle.fuelType} | Year: ${vehicle.registrationYear.ifBlank { "N/A" }}",
            MARGIN_X + 10f,
            startY + 32f,
            textPaint(8.5f, Color.parseColor("#475569"))
        )
        return startY + 46f
    }

    private fun drawSectionBanner(canvas: Canvas, y: Float, label: String) {
        val bar = Paint().apply { color = Color.parseColor("#0284C7") }
        canvas.drawRect(MARGIN_X, y, MARGIN_X + 4f, y + 14f, bar)
        canvas.drawText(label, MARGIN_X + 10f, y + 11f, textPaint(9.5f, Color.parseColor("#0F172A"), bold = true))
    }

    private fun drawFooter(canvas: Canvas, pageNum: Int, totalPages: Int, generatedAt: String) {
        val div = Paint().apply { color = Color.parseColor("#E2E8F0"); strokeWidth = 1f }
        canvas.drawLine(MARGIN_X, PAGE_HEIGHT - 36f, PAGE_WIDTH - MARGIN_X, PAGE_HEIGHT - 36f, div)
        val p = textPaint(8.5f, Color.parseColor("#64748B"))
        canvas.drawText("TVA Smart Document Vault • Generated $generatedAt", MARGIN_X, PAGE_HEIGHT - 20f, p)
        canvas.drawText("Page $pageNum of $totalPages", PAGE_WIDTH - MARGIN_X - 58f, PAGE_HEIGHT - 20f, p)
    }

    private fun textPaint(sizeSp: Float, colorInt: Int, bold: Boolean = false): Paint = Paint().apply {
        color = colorInt
        textSize = sizeSp
        isAntiAlias = true
        typeface = if (bold) Typeface.create(Typeface.DEFAULT, Typeface.BOLD) else Typeface.DEFAULT
    }
}
