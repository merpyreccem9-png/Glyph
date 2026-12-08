package app.glyph.engine

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface

/** Draws a scene on a rounded surface in a given [GlyphStyle]. Used by both widgets and in-app previews. */
class SurfaceRenderer(typeface: Typeface) {
    private val painter = GlyphPainter(typeface)
    private val bounds = RectF()
    private val borderBounds = RectF()
    private var backdrop: Bitmap? = null

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val backdropPaint = Paint(Paint.FILTER_BITMAP_FLAG).apply { alpha = BACKDROP_ALPHA }
    private val maskPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_IN)
    }
    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }

    fun draw(
        canvas: Canvas,
        scene: GlyphScene,
        style: GlyphStyle,
        width: Float,
        height: Float,
        cellHeight: Float,
        cornerRadius: Float,
        timeSec: Float,
    ) {
        bounds.set(0f, 0f, width, height)
        val frame = painter.compose(scene, width, height, cellHeight, timeSec)

        val layer = canvas.saveLayer(bounds, null)
        when (style) {
            GlyphStyle.Plain -> {
                fillPaint.color = PLAIN_FILL
                canvas.drawRect(bounds, fillPaint)
            }
            GlyphStyle.Glass -> drawGlassBackdrop(canvas, frame.grid, height)
        }
        painter.draw(canvas, frame)
        canvas.drawRoundRect(bounds, cornerRadius, cornerRadius, maskPaint)
        canvas.restoreToCount(layer)

        if (style == GlyphStyle.Glass) drawBorder(canvas, width, height, cornerRadius)
    }

    /** The grid's own colors, stretched with smoothing, act as a blurred copy of the picture. */
    private fun drawGlassBackdrop(canvas: Canvas, grid: GlyphGrid, height: Float) {
        val bitmap = backdrop?.takeIf { it.width == grid.cols && it.height == grid.rows }
            ?: Bitmap.createBitmap(grid.cols, grid.rows, Bitmap.Config.ARGB_8888).also { backdrop = it }
        bitmap.setPixels(grid.colors, 0, grid.cols, 0, 0, grid.cols, grid.rows)
        canvas.drawBitmap(bitmap, null, bounds, backdropPaint)

        fillPaint.shader = LinearGradient(0f, 0f, 0f, height, FROST_TOP, FROST_BOTTOM, Shader.TileMode.CLAMP)
        canvas.drawRect(bounds, fillPaint)
        fillPaint.shader = null
    }

    private fun drawBorder(canvas: Canvas, width: Float, height: Float, cornerRadius: Float) {
        val stroke = maxOf(1f, cornerRadius * BORDER_RATIO)
        borderPaint.strokeWidth = stroke
        borderPaint.shader = LinearGradient(0f, 0f, 0f, height, BORDER_TOP, BORDER_BOTTOM, Shader.TileMode.CLAMP)
        val inset = stroke / 2f
        borderBounds.set(inset, inset, width - inset, height - inset)
        canvas.drawRoundRect(borderBounds, cornerRadius - inset, cornerRadius - inset, borderPaint)
    }

    private companion object {
        const val BACKDROP_ALPHA = 150
        const val BORDER_RATIO = 0.05f
        val PLAIN_FILL = Color.argb(255, 6, 7, 11)
        val FROST_TOP = Color.argb(52, 255, 255, 255)
        val FROST_BOTTOM = Color.argb(15, 255, 255, 255)
        val BORDER_TOP = Color.argb(110, 255, 255, 255)
        val BORDER_BOTTOM = Color.argb(20, 255, 255, 255)
    }
}
