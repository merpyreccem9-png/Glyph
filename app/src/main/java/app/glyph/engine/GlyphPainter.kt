package app.glyph.engine

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface

/** Renders a [GlyphScene] onto an Android [Canvas]. Reuses its buffers between frames. */
class GlyphPainter(typeface: Typeface) {

    /** A scene rendered into a grid, together with the layout that fits it to the drawing area. */
    class Frame(val grid: GlyphGrid, val layout: GridLayout)

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.typeface = typeface
        textAlign = Paint.Align.CENTER
    }
    private val glyph = CharArray(1)
    private var grid: GlyphGrid? = null

    fun compose(
        scene: GlyphScene,
        width: Float,
        height: Float,
        cellHeight: Float,
        timeSec: Float,
    ): Frame {
        val layout = GridLayout.fit(width, height, cellHeight)
        val current = grid?.takeIf { it.cols == layout.cols && it.rows == layout.rows }
            ?: GlyphGrid(layout.cols, layout.rows).also { grid = it }
        scene.render(current, width / height, timeSec)
        return Frame(current, layout)
    }

    fun draw(canvas: Canvas, frame: Frame) {
        val grid = frame.grid
        val layout = frame.layout
        paint.textSize = layout.cellWidth / ADVANCE_EM
        val metrics = paint.fontMetrics
        val baseline = (layout.cellHeight - (metrics.descent - metrics.ascent)) / 2f - metrics.ascent

        for (row in 0 until grid.rows) {
            val y = row * layout.cellHeight + baseline
            for (col in 0 until grid.cols) {
                val i = row * grid.cols + col
                val ch = grid.chars[i]
                if (ch == ' ') continue
                glyph[0] = ch
                paint.color = grid.colors[i]
                canvas.drawText(glyph, 0, 1, (col + 0.5f) * layout.cellWidth, y, paint)
            }
        }
    }

    private companion object {
        const val ADVANCE_EM = 0.6f
    }
}
