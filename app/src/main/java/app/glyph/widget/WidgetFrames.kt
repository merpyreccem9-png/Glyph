package app.glyph.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Build
import app.glyph.R
import app.glyph.engine.GlyphScene
import app.glyph.engine.SurfaceRenderer
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/**
 * A widget cannot run code, so its animation is a loop of pre-rendered frames that the launcher flips through.
 * [count] frames shown [intervalMs] apart make up one scene loop.
 */
class FramePlan(val count: Int, val intervalMs: Int, val scale: Float)

object WidgetFrames {
    private const val BITMAP_BUDGET_SHARE = 0.8f
    private const val GOOD_ENOUGH_SCALE = 0.6f
    private const val FALLBACK_CORNER_DP = 28f

    /** Frame counts from smoothest to lightest; count * interval is always about 4 seconds. */
    private val options = listOf(24 to 167, 16 to 250, 12 to 333)

    /** The system limits all bitmaps of one widget update to roughly six bytes per screen pixel. */
    fun plan(context: Context, widthPx: Int, heightPx: Int): FramePlan {
        val screen = context.resources.displayMetrics
        val budget = 6f * screen.widthPixels * screen.heightPixels * BITMAP_BUDGET_SHARE
        var plan = FramePlan(options.first().first, options.first().second, 1f)
        for ((count, interval) in options) {
            val bytesPerFrame = budget / count
            val scale = min(1f, sqrt(bytesPerFrame / (4f * widthPx * heightPx)))
            plan = FramePlan(count, interval, scale)
            if (scale >= GOOD_ENOUGH_SCALE) break
        }
        return plan
    }

    fun render(
        context: Context,
        scene: GlyphScene,
        settings: WidgetSettings,
        widthPx: Int,
        heightPx: Int,
        plan: FramePlan,
    ): List<Bitmap> {
        val renderer = SurfaceRenderer(context.resources.getFont(R.font.jetbrains_mono))
        val density = context.resources.displayMetrics.density
        val width = max(1, (widthPx * plan.scale).toInt())
        val height = max(1, (heightPx * plan.scale).toInt())

        return List(plan.count) { index ->
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            renderer.draw(
                canvas = Canvas(bitmap),
                scene = scene,
                style = settings.style,
                width = width.toFloat(),
                height = height.toFloat(),
                cellHeight = settings.cellDp * density * plan.scale,
                cornerRadius = cornerRadius(context) * plan.scale,
                timeSec = index * scene.loopSeconds / plan.count,
            )
            bitmap
        }
    }

    private fun cornerRadius(context: Context): Float =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.resources.getDimension(android.R.dimen.system_app_widget_background_radius)
        } else {
            FALLBACK_CORNER_DP * context.resources.displayMetrics.density
        }
}
