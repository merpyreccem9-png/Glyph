package app.glyph.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import app.glyph.R
import app.glyph.engine.GlyphScene
import app.glyph.engine.GlyphStyle
import app.glyph.engine.SurfaceRenderer

private const val DEFAULT_FRAME_INTERVAL_NANOS = 33_000_000L

/** Live, animated view of a [GlyphScene] in the given style. Redraws at most once per [frameIntervalNanos]. */
@Composable
fun GlyphPreview(
    scene: GlyphScene,
    style: GlyphStyle,
    cellHeight: Dp,
    cornerRadius: Dp,
    modifier: Modifier = Modifier,
    frameIntervalNanos: Long = DEFAULT_FRAME_INTERVAL_NANOS,
) {
    val context = LocalContext.current
    val renderer = remember { SurfaceRenderer(context.resources.getFont(R.font.jetbrains_mono)) }
    val cellHeightPx = with(LocalDensity.current) { cellHeight.toPx() }
    val cornerPx = with(LocalDensity.current) { cornerRadius.toPx() }
    var timeSec by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        val start = withFrameNanos { it }
        var last = start
        while (true) {
            withFrameNanos { now ->
                if (now - last >= frameIntervalNanos) {
                    last = now
                    timeSec = (now - start) / 1_000_000_000f
                }
            }
        }
    }

    Canvas(modifier) {
        val time = timeSec
        drawIntoCanvas { canvas ->
            renderer.draw(canvas.nativeCanvas, scene, style, size.width, size.height, cellHeightPx, cornerPx, time)
        }
    }
}
