package com.example.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import androidx.core.content.ContextCompat
import com.example.data.BuiltInDecks
import com.example.data.model.CardItem
import com.example.data.model.Deck
import com.example.data.model.SpeechLang
import java.io.File
import java.io.FileOutputStream
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.sin

/**
 * Generates a clean A4/Letter printable PDF via Android PrintManager with
 * 2 copies of every card, rounded dashed cutting guides, and an optional
 * patterned card-back sheet for DIY laminated toddler cards.
 */
object DeckPrintManager {

    fun printDeck(
        context: Context,
        deck: Deck,
        cards: List<CardItem>,
        showLabels: Boolean,
        includeBacks: Boolean,
        speechLang: SpeechLang
    ) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val jobName = "Little Pairs - ${deck.name}"
        val adapter = DeckPrintDocumentAdapter(
            context = context,
            deck = deck,
            cards = cards.sortedBy { it.sortOrder },
            showLabels = showLabels,
            includeBacks = includeBacks,
            speechLang = speechLang
        )
        val attributes = PrintAttributes.Builder()
            .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
            .setColorMode(PrintAttributes.COLOR_MODE_COLOR)
            .build()

        printManager.print(jobName, adapter, attributes)
    }

    private class DeckPrintDocumentAdapter(
        private val context: Context,
        private val deck: Deck,
        private val cards: List<CardItem>,
        private val showLabels: Boolean,
        private val includeBacks: Boolean,
        private val speechLang: SpeechLang
    ) : PrintDocumentAdapter() {

        // 2 copies of every card for matching pairs
        private val pairedCards: List<CardItem> = buildList {
            cards.forEach { card ->
                add(card)
                add(card)
            }
        }

        private val cols = 3
        private val rows = 4
        private val cardsPerPage = cols * rows
        private val frontPageCount = maxOf(1, ceil(pairedCards.size / cardsPerPage.toDouble()).toInt())
        private val totalPages = if (includeBacks) frontPageCount * 2 else frontPageCount

        // A4 in PostScript points (72 dpi): 595 x 842
        private val pageWidth = 595
        private val pageHeight = 842

        override fun onLayout(
            oldAttributes: PrintAttributes?,
            newAttributes: PrintAttributes,
            cancellationSignal: CancellationSignal?,
            callback: LayoutResultCallback,
            extras: Bundle?
        ) {
            if (cancellationSignal?.isCanceled == true) {
                callback.onLayoutCancelled()
                return
            }
            val info = PrintDocumentInfo.Builder("little-pairs-${deck.name}.pdf")
                .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                .setPageCount(totalPages)
                .build()
            callback.onLayoutFinished(info, true)
        }

        override fun onWrite(
            pages: Array<out PageRange>,
            destination: ParcelFileDescriptor,
            cancellationSignal: CancellationSignal?,
            callback: WriteResultCallback
        ) {
            val pdf = PdfDocument()
            try {
                // Draw front pages
                for (p in 0 until frontPageCount) {
                    if (cancellationSignal?.isCanceled == true) {
                        callback.onWriteCancelled()
                        return
                    }
                    val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, p + 1).create()
                    val page = pdf.startPage(pageInfo)
                    val startIdx = p * cardsPerPage
                    val slice = pairedCards.subList(startIdx, minOf(startIdx + cardsPerPage, pairedCards.size))
                    drawFrontPage(page.canvas, slice, p + 1)
                    pdf.finishPage(page)
                }

                // Optional card-back pages
                if (includeBacks) {
                    for (p in 0 until frontPageCount) {
                        if (cancellationSignal?.isCanceled == true) {
                            callback.onWriteCancelled()
                            return
                        }
                        val pageNumber = frontPageCount + p + 1
                        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                        val page = pdf.startPage(pageInfo)
                        val startIdx = p * cardsPerPage
                        val countOnPage = minOf(cardsPerPage, pairedCards.size - startIdx)
                        drawBackPage(page.canvas, countOnPage, p + 1)
                        pdf.finishPage(page)
                    }
                }

                FileOutputStream(destination.fileDescriptor).use { out ->
                    pdf.writeTo(out)
                }
                callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
            } catch (e: Exception) {
                callback.onWriteFailed(e.message)
            } finally {
                pdf.close()
            }
        }

        private fun drawFrontPage(canvas: Canvas, pageCards: List<CardItem>, pageNum: Int) {
            drawHeader(
                canvas,
                title = "Little Pairs — ${deck.name}",
                subtitle = "${cards.size} pairs (${pairedCards.size} cards) · Cut along dashed lines · Page $pageNum/$frontPageCount"
            )

            val marginX = 32f
            val topStart = 76f
            val gap = 14f
            val cellW = (pageWidth - marginX * 2 - gap * (cols - 1)) / cols
            val cellH = (pageHeight - topStart - 34f - gap * (rows - 1)) / rows

            val cutPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 1.6f
                color = Color.parseColor("#BFA896")
                pathEffect = DashPathEffect(floatArrayOf(6f, 5f), 0f)
            }
            val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#3E2C23")
                textAlign = Paint.Align.CENTER
                textSize = 13f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }

            pageCards.forEachIndexed { idx, card ->
                val r = idx / cols
                val c = idx % cols
                val left = marginX + c * (cellW + gap)
                val top = topStart + r * (cellH + gap)
                val outerRect = RectF(left, top, left + cellW, top + cellH)

                // White card & dashed cutting guide
                fillPaint.color = Color.WHITE
                canvas.drawRoundRect(outerRect, 16f, 16f, fillPaint)
                canvas.drawRoundRect(outerRect, 16f, 16f, cutPaint)

                // Inner pastel art box
                val pad = 8f
                val labelReserve = if (showLabels) 22f else 0f
                val innerRect = RectF(
                    left + pad,
                    top + pad,
                    left + cellW - pad,
                    top + cellH - pad - labelReserve
                )
                fillPaint.color = card.bgColorArgb.toInt()
                canvas.drawRoundRect(innerRect, 12f, 12f, fillPaint)

                // Draw photo or built-in vector art
                val photoFile = card.photoPath?.let { File(it) }
                if (photoFile != null && photoFile.exists()) {
                    val bmp: Bitmap? = BitmapFactory.decodeFile(photoFile.absolutePath)
                    if (bmp != null) {
                        val save = canvas.save()
                        val clipPath = Path().apply {
                            addRoundRect(
                                RectF(
                                    innerRect.left + 4f,
                                    innerRect.top + 4f,
                                    innerRect.right - 4f,
                                    innerRect.bottom - 4f
                                ),
                                9f,
                                9f,
                                Path.Direction.CW
                            )
                        }
                        canvas.clipPath(clipPath)
                        val side = minOf(innerRect.width() - 8f, innerRect.height() - 8f)
                        val dstLeft = innerRect.centerX() - side / 2f
                        val dstTop = innerRect.centerY() - side / 2f
                        canvas.drawBitmap(
                            bmp,
                            Rect(0, 0, bmp.width, bmp.height),
                            RectF(dstLeft, dstTop, dstLeft + side, dstTop + side),
                            Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
                        )
                        canvas.restoreToCount(save)
                        bmp.recycle()
                    }
                } else if (card.artKey != null) {
                    val drawable = ContextCompat.getDrawable(context, card.artKey.drawableRes())
                    if (drawable != null) {
                        val artSide = (minOf(innerRect.width(), innerRect.height()) * 0.84f).toInt()
                        val l = (innerRect.centerX() - artSide / 2f).toInt()
                        val t = (innerRect.centerY() - artSide / 2f).toInt()
                        drawable.setBounds(l, t, l + artSide, t + artSide)
                        drawable.draw(canvas)
                    }
                }

                if (showLabels) {
                    val label = BuiltInDecks.displayLabel(card, speechLang)
                    canvas.drawText(label, outerRect.centerX(), outerRect.bottom - 10f, textPaint)
                }
            }
        }

        private fun drawBackPage(canvas: Canvas, cardCount: Int, pageNum: Int) {
            drawHeader(
                canvas,
                title = "Little Pairs — Card Backs",
                subtitle = "Print double-sided or glue to card backs before laminating · Page $pageNum/$frontPageCount"
            )

            val marginX = 32f
            val topStart = 76f
            val gap = 14f
            val cellW = (pageWidth - marginX * 2 - gap * (cols - 1)) / cols
            val cellH = (pageHeight - topStart - 34f - gap * (rows - 1)) / rows

            val cutPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 1.6f
                color = Color.parseColor("#BFA896")
                pathEffect = DashPathEffect(floatArrayOf(6f, 5f), 0f)
            }
            val orangePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.FILL
                color = Color.parseColor("#FF8C42")
            }
            val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.FILL
                color = Color.argb(95, 255, 251, 242)
            }
            val innerDashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 2f
                color = Color.argb(185, 255, 255, 255)
                pathEffect = DashPathEffect(floatArrayOf(5f, 4f), 0f)
            }
            val starPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.FILL
                color = Color.parseColor("#FFF8DC")
            }

            for (idx in 0 until cardCount) {
                val r = idx / cols
                val c = idx % cols
                val left = marginX + c * (cellW + gap)
                val top = topStart + r * (cellH + gap)
                val outerRect = RectF(left, top, left + cellW, top + cellH)
                canvas.drawRoundRect(outerRect, 16f, 16f, cutPaint)

                val innerRect = RectF(left + 8f, top + 8f, left + cellW - 8f, top + cellH - 8f)
                canvas.drawRoundRect(innerRect, 12f, 12f, orangePaint)

                // Polka dots inside card back
                val save = canvas.save()
                canvas.clipPath(Path().apply { addRoundRect(innerRect, 12f, 12f, Path.Direction.CW) })
                var y = innerRect.top + 12f
                var rowIdx = 0
                while (y < innerRect.bottom) {
                    var x = innerRect.left + (if (rowIdx % 2 == 0) 12f else 24f)
                    while (x < innerRect.right) {
                        canvas.drawCircle(x, y, 2.5f, dotPaint)
                        x += 24f
                    }
                    y += 22f
                    rowIdx++
                }
                canvas.restoreToCount(save)

                val frameRect = RectF(
                    innerRect.left + 16f,
                    innerRect.top + 16f,
                    innerRect.right - 16f,
                    innerRect.bottom - 16f
                )
                canvas.drawRoundRect(frameRect, 10f, 10f, innerDashPaint)

                // Center star emblem
                val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(72, 255, 255, 255)
                }
                canvas.drawCircle(innerRect.centerX(), innerRect.centerY(), 24f, badgePaint)
                canvas.drawPath(buildStarPath(innerRect.centerX(), innerRect.centerY(), 16f, 7.5f), starPaint)
            }
        }

        private fun drawHeader(canvas: Canvas, title: String, subtitle: String) {
            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#3E2C23")
                textSize = 17f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#7A6457")
                textSize = 10.5f
            }
            val linePaint = Paint().apply {
                color = Color.parseColor("#E5D7C8")
                strokeWidth = 1f
            }
            canvas.drawText(title, 32f, 40f, titlePaint)
            canvas.drawText(subtitle, 32f, 56f, subPaint)
            canvas.drawLine(32f, 64f, pageWidth - 32f, 64f, linePaint)
        }

        private fun buildStarPath(cx: Float, cy: Float, outerR: Float, innerR: Float): Path {
            val path = Path()
            for (i in 0 until 10) {
                val angle = Math.toRadians((-90 + i * 36).toDouble())
                val r = if (i % 2 == 0) outerR else innerR
                val px = cx + (r * cos(angle)).toFloat()
                val py = cy + (r * sin(angle)).toFloat()
                if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
            }
            path.close()
            return path
        }
    }
}
