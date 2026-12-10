package com.techvehicle.app.data.vision

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.util.Base64
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

enum class CropAspectPreset(
    val id: String,
    val label: String
) {
    FULL("FULL", "Full Frame"),
    CENTER_SQUARE("CENTER_SQUARE", "Center Focus (1:1)"),
    ZOOM_DETAIL("ZOOM_DETAIL", "Close-Up Crop")
}

object VisionImageUtils {
    const val MAX_UPLOAD_BYTES = 4_500_000
    private const val MAX_EDGE_PX = 1280
    private const val THUMB_MAX_EDGE_PX = 180
    private const val SCANS_SUBDIR = "vision_scans"

    fun rotateBitmap90(source: Bitmap, clockwise: Boolean = true): Bitmap {
        val matrix = Matrix().apply {
            postRotate(if (clockwise) 90f else -90f)
        }
        return Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
    }

    fun applyCropPreset(source: Bitmap, preset: CropAspectPreset): Bitmap {
        return when (preset) {
            CropAspectPreset.FULL -> source
            CropAspectPreset.CENTER_SQUARE -> {
                val side = min(source.width, source.height)
                val x = ((source.width - side) / 2).coerceAtLeast(0)
                val y = ((source.height - side) / 2).coerceAtLeast(0)
                Bitmap.createBitmap(source, x, y, side, side)
            }
            CropAspectPreset.ZOOM_DETAIL -> {
                cropNormalized(source, 0.16f, 0.16f, 0.84f, 0.84f)
            }
        }
    }

    fun cropNormalized(
        source: Bitmap,
        leftFraction: Float,
        topFraction: Float,
        rightFraction: Float,
        bottomFraction: Float
    ): Bitmap {
        val safeLeft = leftFraction.coerceIn(0f, 0.9f)
        val safeTop = topFraction.coerceIn(0f, 0.9f)
        val safeRight = rightFraction.coerceIn(safeLeft + 0.1f, 1f)
        val safeBottom = bottomFraction.coerceIn(safeTop + 0.1f, 1f)

        val x = (source.width * safeLeft).roundToInt().coerceIn(0, source.width - 1)
        val y = (source.height * safeTop).roundToInt().coerceIn(0, source.height - 1)
        val w = (source.width * (safeRight - safeLeft)).roundToInt().coerceIn(1, source.width - x)
        val h = (source.height * (safeBottom - safeTop)).roundToInt().coerceIn(1, source.height - y)
        return Bitmap.createBitmap(source, x, y, w, h)
    }

    fun prepareBitmapForVision(source: Bitmap): Result<Bitmap> = runCatching {
        require(!source.isRecycled && source.width >= 32 && source.height >= 32) {
            "Image is too small or unreadable. Please select a clearer photo."
        }
        val scaled = downscaleIfNeeded(source, MAX_EDGE_PX)
        val jpegBytes = compressUnderLimit(scaled, MAX_UPLOAD_BYTES)
        require(jpegBytes.size <= MAX_UPLOAD_BYTES) {
            "Image exceeds 4.5 MB limit even after optimization. Please crop closer or choose a smaller photo."
        }
        scaled
    }

    fun downscaleIfNeeded(source: Bitmap, maxEdgePx: Int = MAX_EDGE_PX): Bitmap {
        val maxDim = max(source.width, source.height)
        if (maxDim <= maxEdgePx) return source
        val scale = maxEdgePx.toFloat() / maxDim.toFloat()
        val targetW = (source.width * scale).roundToInt().coerceAtLeast(1)
        val targetH = (source.height * scale).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(source, targetW, targetH, true)
    }

    fun compressUnderLimit(bitmap: Bitmap, maxBytes: Int = MAX_UPLOAD_BYTES): ByteArray {
        var quality = 85
        var bytes = encodeJpeg(bitmap, quality)
        while (bytes.size > maxBytes && quality > 45) {
            quality -= 10
            bytes = encodeJpeg(bitmap, quality)
        }
        return bytes
    }

    fun encodeJpeg(bitmap: Bitmap, quality: Int): ByteArray {
        val baos = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality.coerceIn(25, 95), baos)
        return baos.toByteArray()
    }

    fun encodeCompactThumbnailBase64(bitmap: Bitmap, maxBytes: Int = 60_000): String {
        val thumb = downscaleIfNeeded(bitmap, THUMB_MAX_EDGE_PX)
        var quality = 65
        var jpeg = encodeJpeg(thumb, quality)
        while (jpeg.size > maxBytes && quality > 30) {
            quality -= 10
            jpeg = encodeJpeg(thumb, quality)
        }
        return if (jpeg.size <= maxBytes) {
            Base64.encodeToString(jpeg, Base64.NO_WRAP)
        } else {
            ""
        }
    }

    fun decodeThumbnailBase64(base64: String): Bitmap? {
        if (base64.isBlank()) return null
        return runCatching {
            val bytes = Base64.decode(base64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        }.getOrNull()
    }

    fun savePrivateScanImage(context: Context, scanId: String, bitmap: Bitmap): String {
        val dir = File(context.filesDir, SCANS_SUBDIR).apply { mkdirs() }
        val safeId = scanId.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(64).ifBlank { "scan" }
        val file = File(dir, "$safeId.jpg")
        val bytes = compressUnderLimit(downscaleIfNeeded(bitmap, MAX_EDGE_PX), MAX_UPLOAD_BYTES)
        FileOutputStream(file).use { out ->
            out.write(bytes)
        }
        return file.absolutePath
    }

    fun loadPrivateScanImage(localPath: String): Bitmap? {
        if (localPath.isBlank()) return null
        val file = File(localPath)
        if (!file.exists() || !file.isFile) return null
        return runCatching { BitmapFactory.decodeFile(file.absolutePath) }.getOrNull()
    }

    fun deletePrivateScanImage(localPath: String) {
        if (localPath.isBlank()) return
        runCatching {
            val file = File(localPath)
            if (file.exists() && file.isFile) {
                file.delete()
            }
        }
    }
}
