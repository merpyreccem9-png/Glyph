package app.glyph.engine.scenes

import app.glyph.engine.CharRamp
import app.glyph.engine.GlyphGrid
import app.glyph.engine.GlyphScene
import app.glyph.engine.TAU
import app.glyph.engine.clamp01
import app.glyph.engine.fract
import app.glyph.engine.hash01
import app.glyph.engine.lerp
import app.glyph.engine.packColor
import app.glyph.engine.smoothstep
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.sin

/** A snowy night road at dusk: starry sky, pink horizon, lane dashes, a street lamp and falling snow. */
class NightRoadScene(private val ramp: CharRamp = CharRamp.Classic) : GlyphScene {

    private class Pixel {
        var r = 0f
        var g = 0f
        var b = 0f
        var glyph = NONE

        fun set(r: Float, g: Float, b: Float, glyph: Char = NONE) {
            this.r = r
            this.g = g
            this.b = b
            this.glyph = glyph
        }
    }

    private val px = Pixel()

    /** Size of one cell in normalized units. Thin details are kept at least this thick so they never vanish. */
    private var cellWidth = 0f
    private var cellHeight = 0f

    override val loopSeconds: Float = LOOP

    override fun render(grid: GlyphGrid, aspect: Float, timeSec: Float) {
        cellWidth = 1f / grid.cols
        cellHeight = 1f / grid.rows
        for (row in 0 until grid.rows) {
            val y = (row + 0.5f) / grid.rows
            for (col in 0 until grid.cols) {
                val x = (col + 0.5f) / grid.cols
                if (y < HORIZON) sky(x, y, col, row, timeSec) else ground(x, y, timeSec)
                lamp(x, y, aspect)
                emit(grid, col, row)
            }
        }
        snow(grid, timeSec)
    }

    private fun sky(x: Float, y: Float, col: Int, row: Int, t: Float) {
        val s = y / HORIZON
        val depth = smoothstep(0f, 0.7f, s)
        val glow = smoothstep(0.72f, 1f, s) * (0.45f + 0.55f * x)
        px.set(
            lerp(lerp(0.02f, 0.09f, depth), 0.98f, glow),
            lerp(lerp(0.02f, 0.10f, depth), 0.55f, glow),
            lerp(lerp(0.16f, 0.38f, depth), 0.55f, glow),
        )

        val h = hash01(col * 31 + 7, row * 17 + 3)
        if (s < 0.8f && h > 0.955f) {
            val cycles = 1 + ((h - 0.955f) / 0.045f * 2.99f).toInt()
            val twinkle = 0.55f + 0.45f * sin(TAU * cycles * t / LOOP + h * 60f)
            val strength = twinkle * (1f - s * 0.6f)
            if (strength > 0.45f) {
                val glyph = if (strength > 0.8f && h > 0.985f) '*' else '.'
                px.set(0.95f, 0.97f, 1f, glyph)
            }
        }

        if (y > HORIZON - maxOf(treeHeight(x), cellHeight)) px.set(0.05f, 0.07f, 0.2f, '^')
    }

    private fun ground(x: Float, y: Float, t: Float) {
        val d = (y - HORIZON) / (1f - HORIZON)
        val center = lerp(VANISH_X, 0.36f, d)
        val half = 0.015f + 0.62f * d
        val offset = x - center

        if (abs(offset) >= half) {
            val k = smoothstep(0f, 0.6f, d)
            px.set(lerp(0.14f, 0.05f, k), lerp(0.18f, 0.06f, k), lerp(0.42f, 0.18f, k))
            return
        }

        val sheen = (1f - d).pow(2) * smoothstep(-half, half, offset) * 0.55f
        px.set(0.06f + 0.9f * sheen, 0.05f + 0.45f * sheen, 0.13f + 0.5f * sheen)

        val lane = center - half * 0.55f
        if (abs(x - lane) < maxOf(0.012f + 0.03f * d, cellWidth * 0.55f)) {
            val z = 1f / (d + 0.05f)
            if (fract(z * 0.45f + DASH_CYCLES * t / LOOP) < 0.45f) px.set(1f, 0.55f, 0.1f, '#')
        }
    }

    private fun lamp(x: Float, y: Float, aspect: Float) {
        if (abs(x - LAMP_X) < maxOf(0.010f, cellWidth * 0.55f) && y in LAMP_TOP..LAMP_BOTTOM) {
            px.set(0.65f, 0.75f, 0.85f, '#')
        }
        if (y in LAMP_TOP..(LAMP_TOP + maxOf(0.02f, cellHeight * 1.05f)) && x in LAMP_HEAD_X..LAMP_X) {
            px.set(0.65f, 0.75f, 0.85f, '#')
        }

        val dist = hypot((x - LAMP_HEAD_X) * aspect, y - LAMP_HEAD_Y)
        val glow = exp(-(dist / 0.06f).pow(2))
        px.r += 1f * glow
        px.g += 0.8f * glow
        px.b += 0.45f * glow
        if (dist < maxOf(0.02f, cellHeight * 0.6f, cellWidth * aspect * 0.6f)) px.set(1f, 0.85f, 0.5f, '@')
    }

    private fun snow(grid: GlyphGrid, t: Float) {
        val cycle = t / LOOP
        for (i in 0 until FLAKES) {
            val size = hash01(i, 4)
            val fallsPerLoop = if (size > 0.7f) 2 else 1
            val x = fract(hash01(i, 1) + 0.03f * sin(TAU * cycle + i))
            val y = fract(hash01(i, 3) + fallsPerLoop * cycle)
            val col = (x * grid.cols).toInt().coerceIn(0, grid.cols - 1)
            val row = (y * grid.rows).toInt().coerceIn(0, grid.rows - 1)
            grid[col, row, if (size > 0.7f) '*' else '.'] = packColor(0.92f, 0.96f, 1f)
        }
    }

    private fun emit(grid: GlyphGrid, col: Int, row: Int) {
        val luma = clamp01(0.2126f * px.r + 0.7152f * px.g + 0.0722f * px.b)
        val glyph = if (px.glyph != NONE) px.glyph else ramp.pick(0.1f + 0.9f * luma.pow(0.65f))
        grid[col, row, glyph] = packColor(px.r * BOOST, px.g * BOOST, px.b * BOOST)
    }

    private fun treeHeight(x: Float): Float {
        val wave = 0.5f + 0.25f * sin(x * 37f) + 0.25f * sin(x * 91f + 2f)
        return 0.012f + 0.03f * wave
    }

    private companion object {
        const val NONE = '\u0000'
        const val LOOP = 4f
        const val DASH_CYCLES = 4f
        const val HORIZON = 0.6f
        const val VANISH_X = 0.58f
        const val LAMP_X = 0.8f
        const val LAMP_HEAD_X = 0.62f
        const val LAMP_HEAD_Y = 0.235f
        const val LAMP_TOP = 0.2f
        const val LAMP_BOTTOM = 0.72f
        const val FLAKES = 90
        const val BOOST = 1.5f
    }
}
