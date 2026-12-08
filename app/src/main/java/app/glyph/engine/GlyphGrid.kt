package app.glyph.engine

/** A grid of colored symbols. Scenes write into it, the painter draws it. */
class GlyphGrid(val cols: Int, val rows: Int) {
    val chars = CharArray(cols * rows) { ' ' }
    val colors = IntArray(cols * rows)

    operator fun set(col: Int, row: Int, glyph: Char, color: Int) {
        val i = row * cols + col
        chars[i] = glyph
        colors[i] = color
    }
}

fun packColor(r: Float, g: Float, b: Float): Int {
    val ri = (clamp01(r) * 255f + 0.5f).toInt()
    val gi = (clamp01(g) * 255f + 0.5f).toInt()
    val bi = (clamp01(b) * 255f + 0.5f).toInt()
    return (0xFF shl 24) or (ri shl 16) or (gi shl 8) or bi
}
