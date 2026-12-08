package app.glyph.widget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import app.glyph.ui.theme.GlyphTheme
import app.glyph.ui.widget.WidgetConfigScreen
import kotlin.concurrent.thread

/** Opens when a widget is placed or reconfigured. */
class WidgetConfigActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setResult(Activity.RESULT_CANCELED)

        val widgetId = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
        if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        val store = WidgetStore(this)
        setContent {
            GlyphTheme {
                WidgetConfigScreen(
                    initial = store.get(widgetId),
                    onDone = { settings -> save(store, widgetId, settings) },
                )
            }
        }
    }

    private fun save(store: WidgetStore, widgetId: Int, settings: WidgetSettings) {
        store.put(widgetId, settings)
        val appContext = applicationContext
        thread { WidgetUpdater.update(appContext, intArrayOf(widgetId)) }
        setResult(Activity.RESULT_OK, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId))
        finish()
    }
}
