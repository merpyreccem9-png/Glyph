package app.glyph.engine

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

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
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
        fillPaint.color = when (style) {
            GlyphStyle.Plain -> PLAIN_FILL
            GlyphStyle.Glass -> GLASS_TINT
            GlyphStyle.BlackGlass -> BLACK_GLASS_TINT
        }
        canvas.drawRect(bounds, fillPaint)
        painter.draw(canvas, frame)
        if (style != GlyphStyle.Plain) drawSheen(canvas, style, width, height)
        canvas.drawRoundRect(bounds, cornerRadius, cornerRadius, maskPaint)
        canvas.restoreToCount(layer)

        if (style != GlyphStyle.Plain) drawEdge(canvas, style, width, height, cornerRadius)
    }

    /** A faint translucent layer over the picture, brighter in the top-left corner like light on a pane. */
    private fun drawSheen(canvas: Canvas, style: GlyphStyle, width: Float, height: Float) {
        val start = if (style == GlyphStyle.Glass) SHEEN_START else BLACK_SHEEN_START
        val end = if (style == GlyphStyle.Glass) SHEEN_END else BLACK_SHEEN_END
        fillPaint.shader = LinearGradient(0f, 0f, width * 0.7f, height, start, end, Shader.TileMode.CLAMP)
        canvas.drawRect(bounds, fillPaint)
        fillPaint.shader = null
    }

    private fun drawEdge(canvas: Canvas, style: GlyphStyle, width: Float, height: Float, cornerRadius: Float) {
        val stroke = maxOf(1f, cornerRadius * EDGE_RATIO)
        val top = if (style == GlyphStyle.Glass) EDGE_TOP else BLACK_EDGE_TOP
        val bottom = if (style == GlyphStyle.Glass) EDGE_BOTTOM else BLACK_EDGE_BOTTOM
        borderPaint.strokeWidth = stroke
        borderPaint.shader = LinearGradient(0f, 0f, 0f, height, top, bottom, Shader.TileMode.CLAMP)
        val inset = stroke / 2f
        borderBounds.set(inset, inset, width - inset, height - inset)
        canvas.drawRoundRect(borderBounds, cornerRadius - inset, cornerRadius - inset, borderPaint)
    }

    private companion object {
        const val EDGE_RATIO = 0.05f
        val PLAIN_FILL = Color.argb(255, 6, 7, 11)
        val GLASS_TINT = Color.argb(46, 214, 226, 255)
        val BLACK_GLASS_TINT = Color.argb(150, 8, 9, 14)
        val SHEEN_START = Color.argb(46, 255, 255, 255)
        val SHEEN_END = Color.argb(8, 255, 255, 255)
        val BLACK_SHEEN_START = Color.argb(30, 255, 255, 255)
        val BLACK_SHEEN_END = Color.argb(4, 255, 255, 255)
        val EDGE_TOP = Color.argb(150, 255, 255, 255)
        val EDGE_BOTTOM = Color.argb(40, 255, 255, 255)
        val BLACK_EDGE_TOP = Color.argb(90, 255, 255, 255)
        val BLACK_EDGE_BOTTOM = Color.argb(22, 255, 255, 255)
    }
}
