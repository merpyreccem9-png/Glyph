package app.glyph.engine

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface

/** Draws a scene on a rounded surface in a given [GlyphStyle]. Used by both widgets and in-app previews. */
class SurfaceRenderer(typeface: Typeface) {

    private class Look(val base: Shader?, val sheen: Shader?, val rim: Shader?)

    private data class LookKey(val style: GlyphStyle, val width: Float, val height: Float)

    private val painter = GlyphPainter(typeface)
    private val bounds = RectF()
    private val rimBounds = RectF()
    private val outside = Path()

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val clearPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
    }
    private val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }

    private var lookKey: LookKey? = null
    private var look = Look(null, null, null)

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
        val look = lookFor(LookKey(style, width, height))

        val layer = canvas.saveLayer(bounds, null)
        drawBase(canvas, style, look)
        painter.draw(canvas, frame, if (style == GlyphStyle.Glass) GLASS_SYMBOL_ALPHA else 1f)
        look.sheen?.let { fill(canvas, it) }
        clipToRoundedRect(canvas, cornerRadius)
        canvas.restoreToCount(layer)

        look.rim?.let { drawRim(canvas, it, width, height, cornerRadius) }
    }

    private fun drawBase(canvas: Canvas, style: GlyphStyle, look: Look) {
        if (style == GlyphStyle.Plain) {
            fillPaint.color = PLAIN_FILL
            canvas.drawRect(bounds, fillPaint)
        } else {
            fill(canvas, look.base)
        }
    }

    private fun fill(canvas: Canvas, shader: Shader?) {
        fillPaint.shader = shader
        canvas.drawRect(bounds, fillPaint)
        fillPaint.shader = null
    }

    /** Erases everything outside the rounded rectangle, leaving smooth corners. */
    private fun clipToRoundedRect(canvas: Canvas, cornerRadius: Float) {
        outside.reset()
        outside.addRoundRect(bounds, cornerRadius, cornerRadius, Path.Direction.CW)
        outside.fillType = Path.FillType.INVERSE_WINDING
        canvas.drawPath(outside, clearPaint)
    }

    private fun drawRim(canvas: Canvas, shader: Shader, width: Float, height: Float, cornerRadius: Float) {
        val stroke = maxOf(1f, cornerRadius * RIM_RATIO)
        rimPaint.strokeWidth = stroke
        rimPaint.shader = shader
        val inset = stroke / 2f
        rimBounds.set(inset, inset, width - inset, height - inset)
        canvas.drawRoundRect(rimBounds, cornerRadius - inset, cornerRadius - inset, rimPaint)
    }

    private fun lookFor(key: LookKey): Look {
        if (key == lookKey) return look
        lookKey = key
        look = when (key.style) {
            GlyphStyle.Plain -> Look(null, null, null)
            GlyphStyle.Glass -> buildLook(
                key,
                baseTop = Color.argb(72, 236, 241, 255),
                baseBottom = Color.argb(30, 226, 233, 255),
                sheenStrength = 64,
                rimTop = Color.argb(190, 255, 255, 255),
                rimBottom = Color.argb(50, 255, 255, 255),
            )
            GlyphStyle.BlackGlass -> buildLook(
                key,
                baseTop = Color.argb(150, 10, 11, 16),
                baseBottom = Color.argb(178, 6, 7, 10),
                sheenStrength = 36,
                rimTop = Color.argb(110, 255, 255, 255),
                rimBottom = Color.argb(24, 255, 255, 255),
            )
        }
        return look
    }

    private fun buildLook(
        key: LookKey,
        baseTop: Int,
        baseBottom: Int,
        sheenStrength: Int,
        rimTop: Int,
        rimBottom: Int,
    ): Look {
        val base = LinearGradient(0f, 0f, 0f, key.height, baseTop, baseBottom, Shader.TileMode.CLAMP)
        val sheen = LinearGradient(
            0f, 0f, key.width, key.height,
            intArrayOf(
                Color.argb(sheenStrength, 255, 255, 255),
                Color.argb(sheenStrength * 2 / 7, 255, 255, 255),
                Color.argb(0, 255, 255, 255),
                Color.argb(sheenStrength / 6, 255, 255, 255),
            ),
            floatArrayOf(0f, 0.32f, 0.6f, 1f),
            Shader.TileMode.CLAMP,
        )
        val rim = LinearGradient(0f, 0f, 0f, key.height, rimTop, rimBottom, Shader.TileMode.CLAMP)
        return Look(base, sheen, rim)
    }

    private companion object {
        const val RIM_RATIO = 0.05f
        const val GLASS_SYMBOL_ALPHA = 0.9f
        val PLAIN_FILL = Color.argb(255, 6, 7, 11)
    }
}
