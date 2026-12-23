package com.example.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.provider.OpenableColumns
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

/**
 * On-device privacy-first photo processor:
 * Center-crops uploaded/captured photos to 1:1 square, resizes to 400x400px,
 * compresses to JPEG (quality 82), and stores strictly inside app-private filesDir.
 */
object PhotoProcessor {
    private const val TARGET_SIZE = 400
    private const val JPEG_QUALITY = 82

    fun photosDir(context: Context): File =
        File(context.filesDir, "card_photos").apply { mkdirs() }

    fun createTempCameraCaptureUri(context: Context): Pair<Uri, File> {
        val dir = File(context.cacheDir, "captures").apply { mkdirs() }
        val file = File(dir, "capture_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        return uri to file
    }

    suspend fun processUriToPrivateSquareFile(context: Context, uri: Uri): String =
        withContext(Dispatchers.IO) {
            val resolver = context.contentResolver

            // 1. Read EXIF rotation first
            val rotationDegrees = resolver.openInputStream(uri)?.use { stream ->
                runCatching {
                    val exif = ExifInterface(stream)
                    when (
                        exif.getAttributeInt(
                            ExifInterface.TAG_ORIENTATION,
                            ExifInterface.ORIENTATION_NORMAL
                        )
                    ) {
                        ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                        ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                        ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                        else -> 0f
                    }
                }.getOrDefault(0f)
            } ?: 0f

            // 2. Measure bounds for memory-safe subsampling
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            }
            val srcW = bounds.outWidth
            val srcH = bounds.outHeight
            if (srcW <= 0 || srcH <= 0) {
                throw IllegalArgumentException("Unable to decode image bounds")
            }

            var sampleSize = 1
            while ((srcW / sampleSize) > TARGET_SIZE * 2 && (srcH / sampleSize) > TARGET_SIZE * 2) {
                sampleSize *= 2
            }

            // 3. Decode bitmap
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: throw IllegalArgumentException("Unable to decode selected image")

            // 4. Apply EXIF rotation if needed
            val oriented = if (rotationDegrees != 0f) {
                val matrix = Matrix().apply { postRotate(rotationDegrees) }
                Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
                    .also { if (it !== decoded) decoded.recycle() }
            } else {
                decoded
            }

            // 5. Center-crop to 1:1 square
            val side = minOf(oriented.width, oriented.height)
            val startX = ((oriented.width - side) / 2).coerceAtLeast(0)
            val startY = ((oriented.height - side) / 2).coerceAtLeast(0)
            val cropped = Bitmap.createBitmap(oriented, startX, startY, side, side)
            if (cropped !== oriented) oriented.recycle()

            // 6. Resize to 400x400px
            val scaled = Bitmap.createScaledBitmap(cropped, TARGET_SIZE, TARGET_SIZE, true)
            if (scaled !== cropped) cropped.recycle()

            // 7. Save compressed JPEG to private storage
            val outFile = File(photosDir(context), "card_${UUID.randomUUID()}.jpg")
            FileOutputStream(outFile).use { fos ->
                scaled.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, fos)
            }
            scaled.recycle()

            outFile.absolutePath
        }

    fun deriveLabelFromUri(context: Context, uri: Uri, fallbackIndex: Int): String {
        val rawName = runCatching {
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) cursor.getString(idx) else null
                } else {
                    null
                }
            }
        }.getOrNull() ?: uri.lastPathSegment.orEmpty()

        val cleaned = rawName
            .substringBeforeLast('.')
            .replace(Regex("[_-]+"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()

        if (cleaned.isBlank() || Regex("^(img|dsc|pxl|photo|image|capture|\\d+)", RegexOption.IGNORE_CASE).containsMatchIn(cleaned)) {
            return "Card $fallbackIndex"
        }
        return cleaned.replaceFirstChar { it.uppercaseChar() }.take(24)
    }
}
