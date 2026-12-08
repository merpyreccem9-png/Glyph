package app.glyph.engine

import kotlin.math.max
import kotlin.math.roundToInt

/** How many symbols fit an area and how big each cell is. The grid always fills the area exactly. */
data class GridLayout(val cols: Int, val rows: Int, val cellWidth: Float, val cellHeight: Float) {
    companion object {
        /** Monospace advance (0.6 em) divided by a 1.2 em line height. */
        const val CELL_ASPECT = 0.5f

        fun fit(widthPx: Float, heightPx: Float, cellHeightPx: Float): GridLayout {
            val nominalWidth = cellHeightPx * CELL_ASPECT
            val cols = max(1, (widthPx / nominalWidth).roundToInt())
            val rows = max(1, (heightPx / cellHeightPx).roundToInt())
            return GridLayout(cols, rows, widthPx / cols, heightPx / rows)
        }
    }
}
