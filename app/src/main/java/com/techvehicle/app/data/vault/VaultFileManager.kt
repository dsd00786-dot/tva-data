package com.techvehicle.app.data.vault

import android.content.ActivityNotFoundException
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.provider.MediaStore
import android.provider.OpenableColumns
import androidx.core.content.FileProvider
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageMetadata
import com.techvehicle.app.data.local.DocumentEntity
import com.techvehicle.app.data.model.VaultSearchEngine
import com.techvehicle.app.data.vision.VisionImageUtils
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.math.min

data class VaultPreparedFile(
    val localFilePath: String,
    val fileName: String,
    val mimeType: String,
    val fileExtension: String,
    val fileSizeBytes: Long,
    val pageCount: Int,
    val contentHash: String,
    val thumbnailBase64: String
)

sealed interface VaultFileActionOutcome {
    data class Success(val message: String, val outputPath: String = "") : VaultFileActionOutcome
    data class Error(val message: String) : VaultFileActionOutcome
}

object VaultFileManager {

    private const val VAULT_ROOT_DIR = "document_vault"
    private val allowedExtensions = setOf("pdf", "jpg", "jpeg", "png", "webp", "heic", "doc", "docx", "txt")

    fun userVaultDir(context: Context, userId: String): File {
        val safeUid = userId.replace(Regex("[^a-zA-Z0-9_-]"), "_").ifBlank { "guest_local" }
        return File(context.filesDir, "$VAULT_ROOT_DIR/$safeUid").apply { mkdirs() }
    }

    fun prepareImportedUri(
        context: Context,
        userId: String,
        docId: String,
        sourceUri: Uri,
        onProgress: (Float) -> Unit = {}
    ): Result<VaultPreparedFile> = runCatching {
        onProgress(0.15f)
        val resolver = context.contentResolver
        val rawName = queryDisplayName(context, sourceUri)
        val detectedMime = (resolver.getType(sourceUri) ?: guessMimeFromName(rawName)).lowercase(Locale.US)
        val ext = resolveExtension(rawName, detectedMime)

        require(ext in allowedExtensions) {
            "Unsupported file type '.$ext'. Supported formats: PDF, JPG, PNG, WEBP, DOC, DOCX, TXT."
        }

        val stream = resolver.openInputStream(sourceUri)
            ?: throw IllegalStateException("Unable to read selected file from device storage.")

        val baos = ByteArrayOutputStream()
        val buffer = ByteArray(16 * 1024)
        var totalRead = 0L
        stream.use { input ->
            while (true) {
                val count = input.read(buffer)
                if (count <= 0) break
                totalRead += count
                if (totalRead > VaultSearchEngine.MAX_UPLOAD_SIZE_BYTES) {
                    throw IllegalArgumentException("File exceeds the 20 MB vault size limit.")
                }
                baos.write(buffer, 0, count)
            }
        }
        onProgress(0.55f)

        val rawBytes = baos.toByteArray()
        require(rawBytes.isNotEmpty()) { "Selected file is empty (0 bytes)." }

        val dir = userVaultDir(context, userId)
        val safeDocId = docId.replace(Regex("[^a-zA-Z0-9_-]"), "_").ifBlank { "doc_${System.currentTimeMillis()}" }
        val cleanName = sanitizeFileName(rawName.ifBlank { "${safeDocId}.$ext" }, ext)
        val outFile = File(dir, "${safeDocId}_$cleanName")

        FileOutputStream(outFile).use { out ->
            out.write(rawBytes)
        }
        onProgress(0.8f)

        val hash = sha256Hex(rawBytes)
        val pageCount = if (ext == "pdf") countPdfPages(outFile) else 1
        val thumbBase64 = if (detectedMime.startsWith("image/") || ext in setOf("jpg", "jpeg", "png", "webp")) {
            val decoded = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size)
            if (decoded != null) VisionImageUtils.encodeCompactThumbnailBase64(decoded) else ""
        } else {
            ""
        }

        onProgress(1f)
        VaultPreparedFile(
            localFilePath = outFile.absolutePath,
            fileName = cleanName,
            mimeType = detectedMime,
            fileExtension = ext,
            fileSizeBytes = outFile.length(),
            pageCount = pageCount,
            contentHash = hash,
            thumbnailBase64 = thumbBase64
        )
    }

    fun prepareSingleBitmapFile(
        context: Context,
        userId: String,
        docId: String,
        bitmap: Bitmap,
        preferredName: String = "",
        enhanceScan: Boolean = false,
        onProgress: (Float) -> Unit = {}
    ): Result<VaultPreparedFile> = runCatching {
        onProgress(0.2f)
        require(!bitmap.isRecycled && bitmap.width >= 32 && bitmap.height >= 32) {
            "Captured image is invalid or too small."
        }
        val processed = if (enhanceScan) applyDocumentEnhance(bitmap) else bitmap
        val downscaled = VisionImageUtils.downscaleIfNeeded(processed, 1920)
        val jpegBytes = VisionImageUtils.compressUnderLimit(downscaled, 6_000_000)
        onProgress(0.6f)

        val dir = userVaultDir(context, userId)
        val safeDocId = docId.replace(Regex("[^a-zA-Z0-9_-]"), "_").ifBlank { "scan_${System.currentTimeMillis()}" }
        val fileName = sanitizeFileName(preferredName.ifBlank { "${safeDocId}.jpg" }, "jpg")
        val outFile = File(dir, "${safeDocId}_$fileName")
        FileOutputStream(outFile).use { it.write(jpegBytes) }

        val hash = sha256Hex(jpegBytes)
        val thumb = VisionImageUtils.encodeCompactThumbnailBase64(downscaled)
        onProgress(1f)

        VaultPreparedFile(
            localFilePath = outFile.absolutePath,
            fileName = fileName,
            mimeType = "image/jpeg",
            fileExtension = "jpg",
            fileSizeBytes = outFile.length(),
            pageCount = 1,
            contentHash = hash,
            thumbnailBase64 = thumb
        )
    }

    fun buildMultiPagePdfFromBitmaps(
        context: Context,
        userId: String,
        docId: String,
        pages: List<Bitmap>,
        preferredTitle: String,
        enhancePages: Boolean = false,
        onProgress: (Float) -> Unit = {}
    ): Result<VaultPreparedFile> = runCatching {
        require(pages.isNotEmpty()) { "Add at least one scanned page to create a PDF document." }
        onProgress(0.15f)

        val pdfDocument = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        val margin = 24f
        val printableW = pageWidth - margin * 2f
        val printableH = pageHeight - margin * 2f

        pages.forEachIndexed { index, rawBitmap ->
            val src = if (enhancePages) applyDocumentEnhance(rawBitmap) else rawBitmap
            val scaled = VisionImageUtils.downscaleIfNeeded(src, 1600)
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, index + 1).create()
            val page = pdfDocument.startPage(pageInfo)
            val canvas = page.canvas
            canvas.drawColor(Color.WHITE)

            val scale = min(printableW / scaled.width.toFloat(), printableH / scaled.height.toFloat())
            val drawW = scaled.width * scale
            val drawH = scaled.height * scale
            val left = margin + (printableW - drawW) / 2f
            val top = margin + (printableH - drawH) / 2f
            val destRect = RectF(left, top, left + drawW, top + drawH)
            canvas.drawBitmap(scaled, null, destRect, Paint(Paint.FILTER_BITMAP_FLAG))

            val footerPaint = Paint().apply {
                color = Color.parseColor("#64748B")
                textSize = 9f
                isAntiAlias = true
            }
            canvas.drawText(
                "Page ${index + 1} of ${pages.size} • TVA Smart Document Vault",
                margin,
                pageHeight - 10f,
                footerPaint
            )
            pdfDocument.finishPage(page)
            onProgress(0.2f + 0.55f * ((index + 1).toFloat() / pages.size.toFloat()))
        }

        val dir = userVaultDir(context, userId)
        val safeDocId = docId.replace(Regex("[^a-zA-Z0-9_-]"), "_").ifBlank { "scan_${System.currentTimeMillis()}" }
        val baseSlug = preferredTitle.ifBlank { "Scanned_Document" }.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(32)
        val fileName = "${baseSlug}_${pages.size}p.pdf"
        val outFile = File(dir, "${safeDocId}_$fileName")

        FileOutputStream(outFile).use { stream ->
            pdfDocument.writeTo(stream)
        }
        pdfDocument.close()

        val bytes = outFile.readBytes()
        require(bytes.size <= VaultSearchEngine.MAX_UPLOAD_SIZE_BYTES) {
            "Combined multi-page PDF exceeds the 20 MB limit."
        }
        val hash = sha256Hex(bytes)
        val firstThumb = VisionImageUtils.encodeCompactThumbnailBase64(pages.first())
        onProgress(1f)

        VaultPreparedFile(
            localFilePath = outFile.absolutePath,
            fileName = fileName,
            mimeType = "application/pdf",
            fileExtension = "pdf",
            fileSizeBytes = outFile.length(),
            pageCount = pages.size,
            contentHash = hash,
            thumbnailBase64 = firstThumb
        )
    }

    fun applyDocumentEnhance(source: Bitmap): Bitmap {
        val result = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(result)
        val paint = Paint().apply {
            colorFilter = android.graphics.ColorMatrixColorFilter(
                android.graphics.ColorMatrix().apply {
                    // Mild contrast + crispness boost without distorting original document legibility
                    val contrast = 1.18f
                    val translate = (-0.5f * contrast + 0.5f) * 255f
                    set(
                        floatArrayOf(
                            contrast, 0f, 0f, 0f, translate,
                            0f, contrast, 0f, 0f, translate,
                            0f, 0f, contrast, 0f, translate,
                            0f, 0f, 0f, 1f, 0f
                        )
                    )
                }
            )
        }
        canvas.drawBitmap(source, 0f, 0f, paint)
        return result
    }

    fun countPdfPages(file: File): Int {
        if (!file.exists() || !file.isFile) return 1
        return runCatching {
            ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                PdfRenderer(pfd).use { renderer ->
                    renderer.pageCount.coerceAtLeast(1)
                }
            }
        }.getOrDefault(1)
    }

    fun renderPdfPage(file: File, pageIndex: Int, targetWidthPx: Int = 1080): Pair<Bitmap?, Int> {
        if (!file.exists() || !file.isFile) return null to 0
        return runCatching {
            ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                PdfRenderer(pfd).use { renderer ->
                    val count = renderer.pageCount
                    if (count <= 0) return null to 0
                    val safeIndex = pageIndex.coerceIn(0, count - 1)
                    renderer.openPage(safeIndex).use { page ->
                        val aspect = page.height.toFloat() / page.width.toFloat().coerceAtLeast(1f)
                        val w = targetWidthPx.coerceIn(360, 1800)
                        val h = (w * aspect).toInt().coerceIn(360, 2600)
                        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                        bmp.eraseColor(Color.WHITE)
                        page.render(bmp, Rect(0, 0, w, h), null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        bmp to count
                    }
                }
            }
        }.getOrElse { null to 0 }
    }

    fun loadBitmapForPreview(context: Context, doc: DocumentEntity): Bitmap? {
        if (doc.localFilePath.isNotBlank()) {
            val file = File(doc.localFilePath)
            if (file.exists() && file.isFile) {
                BitmapFactory.decodeFile(file.absolutePath)?.let { return it }
            }
        }
        if (doc.imageUri.isNotBlank()) {
            runCatching {
                val parsed = Uri.parse(doc.imageUri)
                if (parsed.scheme == "file" && parsed.path != null) {
                    BitmapFactory.decodeFile(parsed.path)?.let { return it }
                }
                context.contentResolver.openInputStream(parsed)?.use { stream ->
                    BitmapFactory.decodeStream(stream)?.let { return it }
                }
            }
        }
        return VisionImageUtils.decodeThumbnailBase64(doc.thumbnailBase64)
    }

    suspend fun uploadToCloudIfAvailable(
        localFile: File,
        userId: String,
        docId: String,
        mimeType: String,
        onProgress: (Float) -> Unit = {}
    ): Result<String> {
        if (userId.isBlank() || userId == "guest_local" || !localFile.exists() || !localFile.isFile) {
            return Result.failure(IllegalStateException("Cloud upload skipped in local mode."))
        }
        return try {
            val storage = FirebaseStorage.getInstance()
            val safeName = sanitizeFileName(localFile.name, resolveExtension(localFile.name, mimeType))
            val ref = storage.reference.child("users/$userId/vault_documents/$docId/$safeName")
            val metadata = StorageMetadata.Builder()
                .setContentType(mimeType.ifBlank { "application/octet-stream" })
                .build()
            val task = ref.putFile(Uri.fromFile(localFile), metadata)
            task.addOnProgressListener { snap ->
                if (snap.totalByteCount > 0L) {
                    val fraction = (snap.bytesTransferred.toFloat() / snap.totalByteCount.toFloat()).coerceIn(0f, 1f)
                    onProgress(0.55f + fraction * 0.35f)
                }
            }
            task.await()
            val url = ref.downloadUrl.await().toString()
            if (url.length <= 1000) Result.success(url) else Result.failure(IllegalStateException("Cloud URL too long"))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun ensureLocalFileAvailable(context: Context, userId: String, doc: DocumentEntity): File? {
        resolveDocumentFile(doc)?.let { return it }
        val remoteUrl = doc.imageUri.trim()
        if (!remoteUrl.startsWith("https://", ignoreCase = true) && !remoteUrl.startsWith("http://", ignoreCase = true)) {
            return null
        }
        return runCatching {
            val ext = doc.fileExtension.ifBlank { if (VaultSearchEngine.inferFileKind(doc).name == "PDF") "pdf" else "jpg" }
            val safeName = sanitizeFileName(doc.fileName.ifBlank { doc.title }, ext)
            val target = File(userVaultDir(context, userId.ifBlank { doc.userId }), "${doc.id.ifBlank { "doc" }}_$safeName")
            if (target.exists() && target.length() > 0L) return@runCatching target
            val conn = (URL(remoteUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 10_000
                readTimeout = 20_000
                instanceFollowRedirects = true
            }
            try {
                if (conn.responseCode in 200..299) {
                    conn.inputStream.use { input ->
                        FileOutputStream(target).use { output ->
                            input.copyTo(output)
                        }
                    }
                    if (target.exists() && target.length() > 0L) target else null
                } else {
                    null
                }
            } finally {
                conn.disconnect()
            }
        }.getOrNull()
    }

    fun resolveDocumentFile(doc: DocumentEntity): File? {
        if (doc.localFilePath.isNotBlank()) {
            val f = File(doc.localFilePath)
            if (f.exists() && f.isFile) return f
        }
        if (doc.imageUri.startsWith("file://")) {
            val f = File(Uri.parse(doc.imageUri).path ?: "")
            if (f.exists() && f.isFile) return f
        }
        return null
    }

    fun downloadSingleDocument(
        context: Context,
        doc: DocumentEntity,
        userId: String = "guest_local"
    ): VaultFileActionOutcome {
        val sourceFile = ensureLocalFileAvailable(context, userId, doc)
        val uriFallback = doc.imageUri.takeIf {
            it.isNotBlank() && !it.startsWith("http://", ignoreCase = true) && !it.startsWith("https://", ignoreCase = true)
        }?.let { runCatching { Uri.parse(it) }.getOrNull() }
        if (sourceFile == null && uriFallback == null) {
            return VaultFileActionOutcome.Error("No stored file is attached to '${doc.title}'. Attach a PDF or photo first.")
        }

        val fileName = sanitizeFileName(
            doc.fileName.ifBlank { "${doc.title}_${doc.vehicleNumber}" },
            doc.fileExtension.ifBlank { if (VaultSearchEngine.inferFileKind(doc).name == "PDF") "pdf" else "jpg" }
        )
        val mime = doc.mimeType.ifBlank { guessMimeFromName(fileName) }

        return try {
            val bytes = if (sourceFile != null) {
                sourceFile.readBytes()
            } else {
                context.contentResolver.openInputStream(uriFallback!!)?.use { it.readBytes() }
                    ?: return VaultFileActionOutcome.Error("Unable to open stored document file.")
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, mime)
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/TechVehicleVault")
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val destUri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    ?: return VaultFileActionOutcome.Error("Unable to create file in Downloads.")
                resolver.openOutputStream(destUri)?.use { it.write(bytes) }
                    ?: return VaultFileActionOutcome.Error("Unable to write to Downloads.")
                values.clear()
                values.put(MediaStore.Downloads.IS_PENDING, 0)
                resolver.update(destUri, values, null, null)
                VaultFileActionOutcome.Success(
                    message = "Downloaded $fileName to Downloads/TechVehicleVault",
                    outputPath = "Downloads/TechVehicleVault/$fileName"
                )
            } else {
                val destDir = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "TechVehicleVault").apply { mkdirs() }
                val destFile = File(destDir, fileName)
                FileOutputStream(destFile).use { it.write(bytes) }
                VaultFileActionOutcome.Success(
                    message = "Downloaded $fileName to ${destFile.absolutePath}",
                    outputPath = destFile.absolutePath
                )
            }
        } catch (e: Exception) {
            VaultFileActionOutcome.Error(e.localizedMessage ?: "Failed to download document.")
        }
    }

    fun batchDownloadAsZip(context: Context, docs: List<DocumentEntity>): VaultFileActionOutcome {
        val docsWithFiles = docs.mapNotNull { doc ->
            val file = resolveDocumentFile(doc)
            val fallbackUri = doc.imageUri.takeIf { it.isNotBlank() }?.let { runCatching { Uri.parse(it) }.getOrNull() }
            if (file != null || fallbackUri != null) Triple(doc, file, fallbackUri) else null
        }
        if (docsWithFiles.isEmpty()) {
            return VaultFileActionOutcome.Error("Selected documents do not have downloadable files attached.")
        }

        val timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss", Locale.US))
        val zipName = "TVA_Vault_Batch_${timestamp}.zip"
        val cacheZip = File(File(context.cacheDir, "reports").apply { mkdirs() }, zipName)

        return try {
            val usedNames = mutableSetOf<String>()
            ZipOutputStream(FileOutputStream(cacheZip)).use { zos ->
                docsWithFiles.forEach { (doc, file, uri) ->
                    val ext = doc.fileExtension.ifBlank { if (doc.mimeType == "application/pdf") "pdf" else "jpg" }
                    var entryName = sanitizeFileName(doc.fileName.ifBlank { doc.title }, ext)
                    var counter = 1
                    while (entryName in usedNames) {
                        val dotIdx = entryName.lastIndexOf('.')
                        entryName = if (dotIdx > 0) {
                            "${entryName.substring(0, dotIdx)}_${counter}${entryName.substring(dotIdx)}"
                        } else {
                            "${entryName}_$counter"
                        }
                        counter++
                    }
                    usedNames.add(entryName)

                    val bytes = when {
                        file != null -> file.readBytes()
                        uri != null -> context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                        else -> null
                    }
                    if (bytes != null) {
                        zos.putNextEntry(ZipEntry(entryName))
                        zos.write(bytes)
                        zos.closeEntry()
                    }
                }
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, zipName)
                    put(MediaStore.Downloads.MIME_TYPE, "application/zip")
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/TechVehicleVault")
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val destUri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    ?: return VaultFileActionOutcome.Error("Unable to save ZIP archive to Downloads.")
                resolver.openOutputStream(destUri)?.use { out ->
                    FileInputStream(cacheZip).use { it.copyTo(out) }
                }
                values.clear()
                values.put(MediaStore.Downloads.IS_PENDING, 0)
                resolver.update(destUri, values, null, null)
                VaultFileActionOutcome.Success(
                    message = "Batch downloaded ${usedNames.size} file(s) to Downloads/TechVehicleVault/$zipName",
                    outputPath = "Downloads/TechVehicleVault/$zipName"
                )
            } else {
                val destDir = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "TechVehicleVault").apply { mkdirs() }
                val destFile = File(destDir, zipName)
                cacheZip.copyTo(destFile, overwrite = true)
                VaultFileActionOutcome.Success(
                    message = "Batch saved ${usedNames.size} file(s) to ${destFile.absolutePath}",
                    outputPath = destFile.absolutePath
                )
            }
        } catch (e: Exception) {
            VaultFileActionOutcome.Error(e.localizedMessage ?: "Failed to create batch download archive.")
        }
    }

    fun shareSingleDocument(
        context: Context,
        doc: DocumentEntity,
        userId: String = "guest_local"
    ): VaultFileActionOutcome {
        // Strictly scoped to this single document file ONLY — never shares folder contents
        val localFile = resolveDocumentFile(doc) ?: ensureLocalFileAvailable(context, userId, doc)
        val shareUri: Uri? = when {
            localFile != null -> runCatching {
                FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", localFile)
            }.getOrNull()
            doc.imageUri.isNotBlank() -> runCatching { Uri.parse(doc.imageUri) }.getOrNull()
            else -> null
        }

        if (shareUri == null) {
            return VaultFileActionOutcome.Error("No shareable file attached to '${doc.title}'.")
        }

        val mime = doc.mimeType.ifBlank {
            if (doc.fileExtension.equals("pdf", ignoreCase = true)) "application/pdf" else "image/*"
        }

        return try {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = mime
                putExtra(Intent.EXTRA_STREAM, shareUri)
                putExtra(Intent.EXTRA_SUBJECT, "${doc.title} (${doc.vehicleNumber})")
                putExtra(
                    Intent.EXTRA_TEXT,
                    "Document: ${doc.title}\nVehicle: ${doc.vehicleNumber}\nValidity: ${doc.expiryStatus}"
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(intent, "Share ${doc.title}").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            VaultFileActionOutcome.Success("Opened system Share Sheet for ${doc.fileName.ifBlank { doc.title }}.")
        } catch (_: ActivityNotFoundException) {
            VaultFileActionOutcome.Error("No compatible app found on this device to share this file.")
        } catch (e: Exception) {
            VaultFileActionOutcome.Error(e.localizedMessage ?: "Unable to share this document.")
        }
    }

    fun deleteLocalFile(path: String) {
        if (path.isBlank()) return
        runCatching {
            val file = File(path)
            if (file.exists() && file.isFile) {
                file.delete()
            }
        }
    }

    fun computeDuplicateCandidate(
        docs: List<DocumentEntity>,
        contentHash: String,
        excludeDocId: String = ""
    ): DocumentEntity? {
        if (contentHash.isBlank()) return null
        return docs.firstOrNull {
            !it.isTrashed && it.id != excludeDocId && it.contentHash == contentHash
        }
    }

    fun computeFolderDuplicateCandidate(
        folderDocs: List<DocumentEntity>,
        contentHash: String,
        fileName: String = "",
        excludeDocId: String = ""
    ): DocumentEntity? {
        if (contentHash.isNotBlank()) {
            folderDocs.firstOrNull {
                !it.isTrashed && it.id != excludeDocId && it.contentHash == contentHash
            }?.let { return it }
        }
        if (fileName.isNotBlank()) {
            return folderDocs.firstOrNull {
                !it.isTrashed && it.id != excludeDocId &&
                    it.fileName.equals(fileName, ignoreCase = true)
            }
        }
        return null
    }

    fun sha256Hex(bytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        return digest.joinToString("") { "%02x".format(it) }
    }

    private fun queryDisplayName(context: Context, uri: Uri): String {
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) cursor.getString(idx) else ""
                } else ""
            } ?: ""
        }.getOrDefault("")
    }

    private fun guessMimeFromName(name: String): String {
        val lower = name.lowercase(Locale.US)
        return when {
            lower.endsWith(".pdf") -> "application/pdf"
            lower.endsWith(".png") -> "image/png"
            lower.endsWith(".webp") -> "image/webp"
            lower.endsWith(".heic") -> "image/heic"
            lower.endsWith(".jpg") || lower.endsWith(".jpeg") -> "image/jpeg"
            lower.endsWith(".docx") -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
            lower.endsWith(".doc") -> "application/msword"
            lower.endsWith(".txt") -> "text/plain"
            else -> "application/octet-stream"
        }
    }

    private fun resolveExtension(fileName: String, mimeType: String): String {
        val fromName = fileName.substringAfterLast('.', "").trim().lowercase(Locale.US)
        if (fromName.isNotBlank() && fromName.length <= 6) return fromName
        return when (mimeType.lowercase(Locale.US)) {
            "application/pdf" -> "pdf"
            "image/jpeg", "image/jpg" -> "jpg"
            "image/png" -> "png"
            "image/webp" -> "webp"
            "image/heic" -> "heic"
            "application/msword" -> "doc"
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document" -> "docx"
            "text/plain" -> "txt"
            else -> "bin"
        }
    }

    private fun sanitizeFileName(raw: String, ext: String): String {
        val base = raw.substringBeforeLast('.')
            .replace(Regex("[^a-zA-Z0-9._-]"), "_")
            .trim('_')
            .take(56)
            .ifBlank { "document" }
        return "$base.$ext"
    }
}
