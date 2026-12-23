package com.example.ui.game

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

data class GridMetrics(
    val cols: Int,
    val rows: Int,
    val cardSize: Dp,
    val gap: Dp
)

/**
 * Container-based grid solver that maximizes square card size across portrait
 * and landscape orientations (phones, tablets, foldables) with zero scrolling.
 */
fun computeOptimalGrid(availWidth: Dp, availHeight: Dp, cardCount: Int): GridMetrics {
    if (cardCount <= 0 || availWidth <= 0.dp || availHeight <= 0.dp) {
        return GridMetrics(cols = 2, rows = 2, cardSize = 120.dp, gap = 12.dp)
    }

    val widthVal = availWidth.value
    val heightVal = availHeight.value
    val gapVal = if (min(widthVal, heightVal) < 400f) 10f else 14f

    val candidates = mutableListOf<Pair<Int, Int>>()
    if (cardCount == 2) {
        candidates.add(2 to 1)
        candidates.add(1 to 2)
    } else {
        for (cols in 1..cardCount) {
            if (cardCount % cols == 0) {
                val rows = cardCount / cols
                if (max(cols, rows) <= 4 || cardCount > 12) {
                    candidates.add(cols to rows)
                }
            }
        }
        if (candidates.isEmpty()) {
            val c = ceil(sqrt(cardCount.toDouble())).toInt()
            val r = ceil(cardCount.toDouble() / c).toInt()
            candidates.add(c to r)
        }
    }

    var best: GridMetrics? = null
    for ((cols, rows) in candidates) {
        val w = widthVal - gapVal * (cols - 1)
        val h = heightVal - gapVal * (rows - 1)
        if (w <= 0f || h <= 0f) continue
        val size = floor(min(w / cols, h / rows)).coerceAtLeast(48f)
        if (best == null || size > best.cardSize.value) {
            best = GridMetrics(
                cols = cols,
                rows = rows,
                cardSize = size.dp,
                gap = gapVal.dp
            )
        }
    }

    return best ?: GridMetrics(cols = 2, rows = ceil(cardCount / 2.0).toInt(), cardSize = 96.dp, gap = gapVal.dp)
}
