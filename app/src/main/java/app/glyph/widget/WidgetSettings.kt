package app.glyph.widget

import app.glyph.engine.GlyphStyle

/** Everything that defines how a widget looks. */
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

/** A widget the user created and saved in the app. */
data class SavedWidget(val id: String, val settings: WidgetSettings)
