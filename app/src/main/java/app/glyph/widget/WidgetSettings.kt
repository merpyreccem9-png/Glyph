package app.glyph.widget

import android.content.Context
import app.glyph.engine.GlyphStyle

data class WidgetSettings(
    val style: GlyphStyle = GlyphStyle.Glass,
    val cellDp: Float = DEFAULT_CELL_DP,
) {
    companion object {
        const val MIN_CELL_DP = 8f
        const val MAX_CELL_DP = 24f
        const val DEFAULT_CELL_DP = 12f
    }
}

/** Remembers the settings of every placed widget. */
class WidgetStore(context: Context) {
    private val prefs = context.getSharedPreferences("widgets", Context.MODE_PRIVATE)

    fun get(widgetId: Int): WidgetSettings {
        val style = prefs.getString("$widgetId.style", null)
            ?.let { name -> GlyphStyle.entries.firstOrNull { it.name == name } }
            ?: GlyphStyle.Glass
        val cellDp = prefs.getFloat("$widgetId.cell", WidgetSettings.DEFAULT_CELL_DP)
        return WidgetSettings(style, cellDp)
    }

    fun put(widgetId: Int, settings: WidgetSettings) {
        prefs.edit()
            .putString("$widgetId.style", settings.style.name)
            .putFloat("$widgetId.cell", settings.cellDp)
            .apply()
    }

    fun remove(widgetIds: IntArray) {
        val editor = prefs.edit()
        widgetIds.forEach { editor.remove("$it.style").remove("$it.cell") }
        editor.apply()
    }
}
