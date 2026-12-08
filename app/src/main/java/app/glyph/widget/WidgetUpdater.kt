package app.glyph.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.res.Configuration
import android.widget.RemoteViews
import app.glyph.R
import app.glyph.engine.scenes.NightRoadScene

/** Renders the frames of a widget and hands them to the launcher. Blocking: call it off the main thread. */
object WidgetUpdater {
    private const val DEFAULT_WIDTH_DP = 250
    private const val DEFAULT_HEIGHT_DP = 110

    fun update(context: Context, widgetIds: IntArray) {
        val manager = AppWidgetManager.getInstance(context)
        val library = WidgetLibrary(context)
        val bindings = WidgetBindings(context)
        val scene = NightRoadScene()

        for (id in widgetIds) {
            val (widthPx, heightPx) = sizeInPixels(context, manager, id)
            val plan = WidgetFrames.plan(context, widthPx, heightPx)
            val settings = bindings.designOf(id)?.let(library::get)?.settings ?: WidgetSettings()
            val frames = WidgetFrames.render(context, scene, settings, widthPx, heightPx, plan)

            val views = RemoteViews(context.packageName, flipperLayout(plan.intervalMs))
            frames.forEach { bitmap ->
                val frame = RemoteViews(context.packageName, R.layout.widget_frame)
                frame.setImageViewBitmap(R.id.frame, bitmap)
                views.addView(R.id.flipper, frame)
            }
            manager.updateAppWidget(id, views)
            frames.forEach { it.recycle() }
        }
    }

    /** Refreshes every home-screen widget that shows the saved widget [designId]. */
    fun updateDesign(context: Context, designId: String) {
        val ids = WidgetBindings(context).widgetsUsing(designId)
        if (ids.isNotEmpty()) update(context, ids)
    }

    private fun sizeInPixels(context: Context, manager: AppWidgetManager, id: Int): Pair<Int, Int> {
        val options = manager.getAppWidgetOptions(id)
        val portrait = context.resources.configuration.orientation != Configuration.ORIENTATION_LANDSCAPE
        val widthDp = options.getInt(
            if (portrait) AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH else AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH,
        ).takeIf { it > 0 } ?: DEFAULT_WIDTH_DP
        val heightDp = options.getInt(
            if (portrait) AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT else AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT,
        ).takeIf { it > 0 } ?: DEFAULT_HEIGHT_DP
        val density = context.resources.displayMetrics.density
        return (widthDp * density).toInt() to (heightDp * density).toInt()
    }

    private fun flipperLayout(intervalMs: Int): Int = when (intervalMs) {
        167 -> R.layout.widget_flipper_167
        250 -> R.layout.widget_flipper_250
        else -> R.layout.widget_flipper_333
    }
}
