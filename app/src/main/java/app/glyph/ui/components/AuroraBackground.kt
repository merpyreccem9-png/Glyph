package app.glyph.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import app.glyph.ui.theme.AccentMint
import app.glyph.ui.theme.AccentPink
import app.glyph.ui.theme.AccentViolet
import app.glyph.ui.theme.Background

/** Dark backdrop with soft colored glows, so glass panels have something to refract. */
@Composable
fun AuroraBackground(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Background)
            .drawBehind {
                glow(AccentViolet, Offset(size.width * 0.15f, size.height * 0.12f), size.width * 0.85f)
                glow(AccentMint, Offset(size.width * 0.95f, size.height * 0.45f), size.width * 0.75f)
                glow(AccentPink, Offset(size.width * 0.1f, size.height * 0.92f), size.width * 0.8f)
            },
        content = content,
    )
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.glow(color: Color, center: Offset, radius: Float) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(color.copy(alpha = 0.28f), Color.Transparent),
            center = center,
            radius = radius,
        ),
        radius = radius,
        center = center,
    )
}
