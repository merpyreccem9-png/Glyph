package app.glyph.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.os.Bundle
import kotlin.concurrent.thread

class GlyphWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        refresh(context, appWidgetIds)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        manager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle,
    ) {
        refresh(context, intArrayOf(appWidgetId))
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        WidgetBindings(context).unbind(appWidgetIds)
    }

    private fun refresh(context: Context, ids: IntArray) {
        val pending = goAsync()
        val appContext = context.applicationContext
        thread {
            try {
                WidgetUpdater.update(appContext, ids)
            } finally {
                pending.finish()
            }
        }
    }
}
