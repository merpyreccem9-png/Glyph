package app.glyph.widget

import android.content.Context
import app.glyph.engine.GlyphStyle
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/** The widgets the user has created, kept between launches. */
class WidgetLibrary(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("library", Context.MODE_PRIVATE)

    fun all(): List<SavedWidget> {
        val array = JSONArray(prefs.getString(KEY, "[]"))
        return List(array.length()) { parse(array.getJSONObject(it)) }
    }

    fun get(id: String): SavedWidget? = all().firstOrNull { it.id == id }

    fun add(settings: WidgetSettings): SavedWidget {
        val widget = SavedWidget(UUID.randomUUID().toString(), settings)
        write(all() + widget)
        return widget
    }

    fun update(widget: SavedWidget) {
        write(all().map { if (it.id == widget.id) widget else it })
    }

    fun delete(id: String) {
        write(all().filterNot { it.id == id })
    }

    private fun write(widgets: List<SavedWidget>) {
        val array = JSONArray()
        widgets.forEach { widget ->
            array.put(
                JSONObject()
                    .put("id", widget.id)
                    .put("style", widget.settings.style.name)
                    .put("cell", widget.settings.cellDp.toDouble()),
            )
        }
        prefs.edit().putString(KEY, array.toString()).apply()
    }

    private fun parse(json: JSONObject): SavedWidget {
        val style = GlyphStyle.entries.firstOrNull { it.name == json.optString("style") } ?: GlyphStyle.Glass
        val cellDp = json.optDouble("cell", WidgetSettings.DEFAULT_CELL_DP.toDouble()).toFloat()
        return SavedWidget(json.getString("id"), WidgetSettings(style, cellDp))
    }

    private companion object {
        const val KEY = "widgets"
    }
}

/** Remembers which saved widget each widget on the home screen shows. */
class WidgetBindings(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("bindings", Context.MODE_PRIVATE)

    fun designOf(appWidgetId: Int): String? = prefs.getString(appWidgetId.toString(), null)

    fun bind(appWidgetId: Int, designId: String) {
        prefs.edit().putString(appWidgetId.toString(), designId).apply()
    }

    fun unbind(appWidgetIds: IntArray) {
        val editor = prefs.edit()
        appWidgetIds.forEach { editor.remove(it.toString()) }
        editor.apply()
    }

    fun widgetsUsing(designId: String): IntArray =
        prefs.all.filterValues { it == designId }.keys.mapNotNull { it.toIntOrNull() }.toIntArray()
}
