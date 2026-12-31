package com.example.core

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.media.AudioManager
import android.media.ExifInterface
import android.media.ToneGenerator
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max

object MediaExportHelper {

    fun createTryOnCameraUri(context: Context): Pair<Uri, File> {
        val dir = File(context.cacheDir, "tryon").apply { mkdirs() }
        val file = File(dir, "capture_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        return uri to file
    }

    fun clearTryOnCache(context: Context): Int {
        val dir = File(context.cacheDir, "tryon")
        if (!dir.exists()) return 0
        var deleted = 0
        dir.listFiles()?.forEach { file ->
            if (file.delete()) deleted++
        }
        return deleted
    }

    suspend fun decodeScaledBitmap(context: Context, uri: Uri, maxDimension: Int = 1024): Bitmap? =
        withContext(Dispatchers.IO) {
            try {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, bounds)
                }
                val maxSide = max(bounds.outWidth, bounds.outHeight)
                var sampleSize = 1
                while (maxSide / sampleSize > maxDimension * 2) {
                    sampleSize *= 2
                }
                val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                val raw = context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, opts)
                } ?: return@withContext null

                val rotation = try {
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        val exif = ExifInterface(input)
                        when (exif.getAttributeInt(
                            ExifInterface.TAG_ORIENTATION,
                            ExifInterface.ORIENTATION_NORMAL
                        )) {
                            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                            else -> 0f
                        }
                    } ?: 0f
                } catch (_: Exception) {
                    0f
                }

                val matrix = Matrix()
                if (rotation != 0f) matrix.postRotate(rotation)
                val currentMax = max(raw.width, raw.height)
                if (currentMax > maxDimension) {
                    val scale = maxDimension.toFloat() / currentMax.toFloat()
                    matrix.postScale(scale, scale)
                }
                if (!matrix.isIdentity) {
                    val transformed = Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true)
                    if (transformed != raw) raw.recycle()
                    transformed
                } else {
                    raw
                }
            } catch (_: Exception) {
                null
            }
        }

    suspend fun saveBitmapToGallery(
        context: Context,
        bitmap: Bitmap,
        displayName: String
    ): Result<Uri> = withContext(Dispatchers.IO) {
        try {
            val filename = "${displayName}_${System.currentTimeMillis()}.png"
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/SHEERAZ")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
            }
            val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: return@withContext Result.failure(IllegalStateException("Unable to create gallery entry"))
            context.contentResolver.openOutputStream(uri)?.use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                context.contentResolver.update(uri, values, null, null)
            }
            Result.success(uri)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun exportCardAsPdf(
        context: Context,
        bitmap: Bitmap,
        title: String
    ): Result<File> = withContext(Dispatchers.IO) {
        try {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val pdfFile = File(exportDir, "${title.replace(Regex("[^a-zA-Z0-9_]"), "_")}_${System.currentTimeMillis()}.pdf")
            val document = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(bitmap.width, bitmap.height, 1).create()
            val page = document.startPage(pageInfo)
            page.canvas.drawBitmap(bitmap, 0f, 0f, null)
            document.finishPage(page)
            FileOutputStream(pdfFile).use { document.writeTo(it) }
            document.close()
            Result.success(pdfFile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun saveExportPngFile(
        context: Context,
        bitmap: Bitmap,
        name: String
    ): Result<File> = withContext(Dispatchers.IO) {
        try {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val pngFile = File(exportDir, "${name.replace(Regex("[^a-zA-Z0-9_]"), "_")}_${System.currentTimeMillis()}.png")
            FileOutputStream(pngFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            Result.success(pngFile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun shareFile(context: Context, file: File, mimeType: String, caption: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, caption)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share via"))
    }

    fun shareText(context: Context, title: String, body: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, body)
        }
        context.startActivity(Intent.createChooser(intent, "Share"))
    }

    fun renderStyledCardBitmap(
        width: Int = 1080,
        height: Int = 1440,
        backgroundHex: String,
        accentHex: String,
        header: String,
        primaryNames: String,
        message: String,
        metaLine: String,
        footer: String,
        photoOverlay: Bitmap? = null,
        isLightBackground: Boolean = false
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val bgColor = runCatching { AndroidColor.parseColor(backgroundHex) }.getOrDefault(AndroidColor.parseColor("#0D2331"))
        val accentColor = runCatching { AndroidColor.parseColor(accentHex) }.getOrDefault(AndroidColor.parseColor("#D4AF37"))
        val textColor = if (isLightBackground) AndroidColor.parseColor("#182230") else AndroidColor.parseColor("#FAF6EE")
        val subTextColor = if (isLightBackground) AndroidColor.parseColor("#4B5563") else AndroidColor.parseColor("#CBD5E1")

        canvas.drawColor(bgColor)

        // Decorative outer & inner gold borders
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = accentColor
            strokeWidth = 6f
        }
        canvas.drawRoundRect(RectF(44f, 44f, width - 44f, height - 44f), 32f, 32f, borderPaint)
        borderPaint.strokeWidth = 2f
        canvas.drawRoundRect(RectF(68f, 68f, width - 68f, height - 68f), 22f, 22f, borderPaint)

        // Corner diamond accents
        val diamondPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentColor }
        listOf(68f to 68f, width - 68f to 68f, 68f to height - 68f, width - 68f to height - 68f).forEach { (cx, cy) ->
            canvas.save()
            canvas.rotate(45f, cx, cy)
            canvas.drawRect(cx - 10f, cy - 10f, cx + 10f, cy + 10f, diamondPaint)
            canvas.restore()
        }

        var cursorY = 170f

        // Header
        val headerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            textSize = 44f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(header.uppercase(), width / 2f, cursorY, headerPaint)
        cursorY += 70f

        // Optional personal photo circle
        if (photoOverlay != null) {
            val size = 240f
            val dest = RectF((width - size) / 2f, cursorY, (width + size) / 2f, cursorY + size)
            val clipPath = android.graphics.Path().apply { addOval(dest, android.graphics.Path.Direction.CW) }
            canvas.save()
            canvas.clipPath(clipPath)
            canvas.drawBitmap(photoOverlay, null, dest, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
            canvas.restore()
            canvas.drawOval(dest, borderPaint.apply { strokeWidth = 5f })
            cursorY += size + 70f
        } else {
            // Ornamental divider line
            val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accentColor
                strokeWidth = 3f
            }
            canvas.drawLine(width * 0.25f, cursorY, width * 0.75f, cursorY, linePaint)
            cursorY += 90f
        }

        // Primary names
        val namesPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColor
            textSize = 68f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val namesLayout = StaticLayout.Builder.obtain(
            primaryNames, 0, primaryNames.length, namesPaint, width - 200
        ).setAlignment(Layout.Alignment.ALIGN_CENTER).build()
        canvas.save()
        canvas.translate(100f, cursorY)
        namesLayout.draw(canvas)
        canvas.restore()
        cursorY += namesLayout.height + 64f

        // Message body
        val msgPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = subTextColor
            textSize = 40f
            typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
        }
        val msgLayout = StaticLayout.Builder.obtain(
            message, 0, message.length, msgPaint, width - 200
        ).setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(12f, 1.15f)
            .build()
        canvas.save()
        canvas.translate(100f, cursorY)
        msgLayout.draw(canvas)
        canvas.restore()
        cursorY += msgLayout.height + 64f

        // Meta line (Date / Time / Venue)
        if (metaLine.isNotBlank()) {
            val metaPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accentColor
                textSize = 34f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val metaLayout = StaticLayout.Builder.obtain(
                metaLine, 0, metaLine.length, metaPaint, width - 220
            ).setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setLineSpacing(8f, 1.1f)
                .build()
            canvas.save()
            canvas.translate(110f, cursorY)
            metaLayout.draw(canvas)
            canvas.restore()
        }

        // Footer watermark
        val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            textSize = 28f
            typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
            alpha = 200
        }
        canvas.drawText(footer, width / 2f, height - 110f, footerPaint)

        return bitmap
    }

    suspend fun playCelebrationChime(isNewYear: Boolean = false) = withContext(Dispatchers.Default) {
        var toneGen: ToneGenerator? = null
        try {
            toneGen = ToneGenerator(AudioManager.STREAM_MUSIC, 65)
            val notes = if (isNewYear) {
                listOf(
                    ToneGenerator.TONE_DTMF_1 to 140,
                    ToneGenerator.TONE_DTMF_5 to 140,
                    ToneGenerator.TONE_DTMF_9 to 180,
                    ToneGenerator.TONE_DTMF_D to 320
                )
            } else {
                listOf(
                    ToneGenerator.TONE_DTMF_1 to 160,
                    ToneGenerator.TONE_DTMF_3 to 160,
                    ToneGenerator.TONE_DTMF_5 to 160,
                    ToneGenerator.TONE_DTMF_8 to 280
                )
            }
            for ((tone, ms) in notes) {
                toneGen.startTone(tone, ms)
                delay((ms + 60).toLong())
            }
        } catch (_: Exception) {
            // Audio unavailable on headless environment; ignore safely.
        } finally {
            try { toneGen?.release() } catch (_: Exception) {}
        }
    }
}
