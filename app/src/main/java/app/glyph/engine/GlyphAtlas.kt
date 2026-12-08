package app.glyph.engine

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface

/**
 * Every printable ASCII symbol drawn once, in white, into a single bitmap.
 * Drawing a frame then means picking tiles from here instead of rendering text thousands of times.
 */
internal class GlyphAtlas(typeface: Typeface, val tileWidth: Int, val tileHeight: Int) {
    val bitmap: Bitmap
    private val tiles = Array(GLYPH_COUNT) { Rect() }

    /** The empty tile, used for spaces and for symbols the atlas does not hold. */
    val blank: Rect get() = tiles[0]

    init {
        val rows = (GLYPH_COUNT + PER_ROW - 1) / PER_ROW
        bitmap = Bitmap.createBitmap(PER_ROW * tileWidth, rows * tileHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = typeface
            textAlign = Paint.Align.CENTER
            color = Color.WHITE
            textSize = tileWidth / ADVANCE_EM
        }
        val metrics = paint.fontMetrics
        val baseline = (tileHeight - (metrics.descent - metrics.ascent)) / 2f - metrics.ascent
        val glyph = CharArray(1)

        for (index in 0 until GLYPH_COUNT) {
            val left = (index % PER_ROW) * tileWidth
            val top = (index / PER_ROW) * tileHeight
            tiles[index].set(left, top, left + tileWidth, top + tileHeight)
            val symbol = FIRST_GLYPH + index
            if (symbol != ' ') {
                glyph[0] = symbol
                canvas.drawText(glyph, 0, 1, left + tileWidth / 2f, top + baseline, paint)
            }
        }
    }

    fun tileFor(symbol: Char): Rect {
        val index = symbol - FIRST_GLYPH
        return if (index in 0 until GLYPH_COUNT) tiles[index] else blank
    }

    private companion object {
        const val FIRST_GLYPH = ' '
        const val GLYPH_COUNT = 95
        const val PER_ROW = 16
        const val ADVANCE_EM = 0.6f
    }
}
