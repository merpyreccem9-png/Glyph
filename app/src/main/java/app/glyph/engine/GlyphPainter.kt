package app.glyph.engine

import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Shader
import android.graphics.Typeface
import kotlin.math.ceil
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Renders a [GlyphScene] onto an Android [Canvas].
 *
 * Symbols come from a pre-drawn [GlyphAtlas] and are drawn as textured quads, thousands per call,
 * each tinted by its own vertex color. This is far faster than drawing text cell by cell.
 */
class GlyphPainter(private val typeface: Typeface) {

    /** A scene rendered into a grid, together with the layout that fits it to the drawing area. */
    class Frame(val grid: GlyphGrid, val layout: GridLayout)

    private val paint = Paint()
    private var grid: GlyphGrid? = null
    private var atlas: GlyphAtlas? = null

    private var capacity = 0
    private var positions = FloatArray(0)
    private var texCoords = FloatArray(0)
    private var colors = IntArray(0)
    private var indices = ShortArray(0)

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

    /** Draws every symbol of [frame]. [alpha] fades the symbols. */
    fun draw(canvas: Canvas, frame: Frame, alpha: Float = 1f) {
        val grid = frame.grid
        val layout = frame.layout
        val atlas = atlasFor(layout)
        ensureCapacity(min(grid.cols * grid.rows, MAX_BATCH))

        val alphaBits = (clamp01(alpha) * 255f + 0.5f).toInt() shl 24
        val tileWidth = atlas.tileWidth.toFloat()
        val tileHeight = atlas.tileHeight.toFloat()
        var batch = 0

        for (row in 0 until grid.rows) {
            val top = (row * layout.cellHeight + (layout.cellHeight - tileHeight) / 2f).roundToInt().toFloat()
            for (col in 0 until grid.cols) {
                val index = row * grid.cols + col
                val symbol = grid.chars[index]
                if (symbol == ' ') continue

                val left = (col * layout.cellWidth + (layout.cellWidth - tileWidth) / 2f).roundToInt().toFloat()
                val tile = atlas.tileFor(symbol)
                writeQuad(batch, left, top, left + tileWidth, top + tileHeight, tile.left, tile.top, tile.right, tile.bottom)
                val color = (grid.colors[index] and 0x00FFFFFF) or alphaBits
                colors.fill(color, batch * 4, batch * 4 + 4)

                batch++
                if (batch == MAX_BATCH) {
                    flush(canvas, batch)
                    batch = 0
                }
            }
        }
        if (batch > 0) flush(canvas, batch)
    }

    private fun writeQuad(
        quad: Int,
        x0: Float, y0: Float, x1: Float, y1: Float,
        u0: Int, v0: Int, u1: Int, v1: Int,
    ) {
        val base = quad * 8
        positions[base] = x0; positions[base + 1] = y0
        positions[base + 2] = x1; positions[base + 3] = y0
        positions[base + 4] = x0; positions[base + 5] = y1
        positions[base + 6] = x1; positions[base + 7] = y1
        texCoords[base] = u0.toFloat(); texCoords[base + 1] = v0.toFloat()
        texCoords[base + 2] = u1.toFloat(); texCoords[base + 3] = v0.toFloat()
        texCoords[base + 4] = u0.toFloat(); texCoords[base + 5] = v1.toFloat()
        texCoords[base + 6] = u1.toFloat(); texCoords[base + 7] = v1.toFloat()
    }

    private fun flush(canvas: Canvas, quads: Int) {
        canvas.drawVertices(
            Canvas.VertexMode.TRIANGLES,
            quads * 4, positions, 0,
            texCoords, 0,
            colors, 0,
            indices, 0, quads * 6,
            paint,
        )
    }

    private fun atlasFor(layout: GridLayout): GlyphAtlas {
        val tileWidth = ceil(layout.cellWidth).toInt()
        val tileHeight = ceil(layout.cellHeight).toInt()
        atlas?.takeIf { it.tileWidth == tileWidth && it.tileHeight == tileHeight }?.let { return it }

        val fresh = GlyphAtlas(typeface, tileWidth, tileHeight)
        paint.shader = BitmapShader(fresh.bitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
        atlas = fresh
        return fresh
    }

    private fun ensureCapacity(quads: Int) {
        if (quads <= capacity) return
        capacity = quads
        positions = FloatArray(quads * 8)
        texCoords = FloatArray(quads * 8)
        colors = IntArray(quads * 4)
        indices = ShortArray(quads * 6)
        for (quad in 0 until quads) {
            val vertex = quad * 4
            val at = quad * 6
            indices[at] = vertex.toShort()
            indices[at + 1] = (vertex + 1).toShort()
            indices[at + 2] = (vertex + 2).toShort()
            indices[at + 3] = (vertex + 2).toShort()
            indices[at + 4] = (vertex + 1).toShort()
            indices[at + 5] = (vertex + 3).toShort()
        }
    }

    private companion object {
        /** Keeps vertex indices within what a 16-bit index can address. */
        const val MAX_BATCH = 10_000
    }
}
