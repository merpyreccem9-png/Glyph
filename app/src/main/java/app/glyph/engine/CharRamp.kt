package app.glyph.engine

/** Symbols ordered from the faintest to the densest. */
class CharRamp(private val symbols: String) {
    fun pick(level: Float): Char =
        symbols[(clamp01(level) * (symbols.length - 1) + 0.5f).toInt()]

    companion object {
        val Classic = CharRamp(" .:-=+*#%@")
    }
}
