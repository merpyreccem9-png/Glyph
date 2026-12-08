package app.glyph.engine

/** An animation that paints itself into a [GlyphGrid] of any size. */
interface GlyphScene {
    /** Length of one seamless loop. Rendering [loopSeconds] apart gives identical frames. */
    val loopSeconds: Float

    /**
     * Fills [grid] for the moment [timeSec].
     * [aspect] is the physical width / height of the drawing area, so scenes keep their proportions.
     * Scenes compose in normalized coordinates, so the picture fits any grid size.
     */
    fun render(grid: GlyphGrid, aspect: Float, timeSec: Float)
}
