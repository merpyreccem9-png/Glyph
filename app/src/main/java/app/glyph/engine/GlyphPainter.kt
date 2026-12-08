package app.glyph.engine

import android.graphics.BlendMode
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RSXform
import android.graphics.Rect
import android.graphics.Typeface
import kotlin.math.ceil
import kotlin.math.roundToInt

/** Renders a [GlyphScene] onto an Android [Canvas]. Reuses its buffers between frames. */
class GlyphPainter(private val typeface: Typeface) {

    /** A scene rendered into a grid, together with the layout that fits it to the drawing area. */
    class Frame(val grid: GlyphGrid, val layout: GridLayout)

    private val paint = Paint()
    private var grid: GlyphGrid? = null
    private var atlas: GlyphAtlas? = null
    private var transforms = emptyArray<RSXform>()
    private var tiles = emptyArray<Rect>()
    private var colors = IntArray(0)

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

    /** Draws every cell of [frame] as one batch of sprites. [alpha] fades the symbols. */
    fun draw(canvas: Canvas, frame: Frame, alpha: Float = 1f) {
        val grid = frame.grid
        val layout = frame.layout
        val atlas = atlasFor(layout)
        prepareBuffers(grid.cols * grid.rows, atlas)

        val alphaBits = (clamp01(alpha) * 255f + 0.5f).toInt() shl 24
        var index = 0
        for (row in 0 until grid.rows) {
            val y = (row * layout.cellHeight + (layout.cellHeight - atlas.tileHeight) / 2f).roundToInt().toFloat()
            for (col in 0 until grid.cols) {
                val x = (col * layout.cellWidth + (layout.cellWidth - atlas.tileWidth) / 2f).roundToInt().toFloat()
                transforms[index].set(1f, 0f, x, y)
                tiles[index] = atlas.tileFor(grid.chars[index])
                colors[index] = (grid.colors[index] and 0x00FFFFFF) or alphaBits
                index++
            }
        }
        canvas.drawAtlas(atlas.bitmap, transforms, tiles, colors, BlendMode.MODULATE, null, paint)
    }

    private fun atlasFor(layout: GridLayout): GlyphAtlas {
        val tileWidth = ceil(layout.cellWidth).toInt()
        val tileHeight = ceil(layout.cellHeight).toInt()
        return atlas?.takeIf { it.tileWidth == tileWidth && it.tileHeight == tileHeight }
            ?: GlyphAtlas(typeface, tileWidth, tileHeight).also { atlas = it }
    }

    private fun prepareBuffers(count: Int, atlas: GlyphAtlas) {
        if (transforms.size == count) return
        transforms = Array(count) { RSXform.obtain(1f, 0f, 0f, 0f) }
        tiles = Array(count) { atlas.blank }
        colors = IntArray(count)
    }
}
