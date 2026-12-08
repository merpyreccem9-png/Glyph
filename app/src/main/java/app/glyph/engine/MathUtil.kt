package app.glyph.engine

import kotlin.math.floor

internal fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t

internal fun clamp01(x: Float): Float = if (x < 0f) 0f else if (x > 1f) 1f else x

internal fun smoothstep(edge0: Float, edge1: Float, x: Float): Float {
    val t = clamp01((x - edge0) / (edge1 - edge0))
    return t * t * (3f - 2f * t)
}

internal fun fract(x: Float): Float = x - floor(x)

/** Deterministic hash of an integer into [0, 1). */
internal fun hash01(n: Int): Float {
    var h = n * -1640531535
    h = h xor (h ushr 15)
    h *= -2048144789
    h = h xor (h ushr 13)
    h *= -1028477387
    h = h xor (h ushr 16)
    return (h ushr 8) / 16777216f
}

internal fun hash01(x: Int, y: Int): Float = hash01(x * 73856093 xor y * 19349663)

internal const val TAU = 6.2831855f
