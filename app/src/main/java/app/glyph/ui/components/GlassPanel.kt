package app.glyph.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import app.glyph.ui.theme.GlassEdgeBottom
import app.glyph.ui.theme.GlassEdgeTop
import app.glyph.ui.theme.GlassFillBottom
import app.glyph.ui.theme.GlassFillTop

val GlassShape = RoundedCornerShape(28.dp)

@Composable
fun GlassPanel(
    modifier: Modifier = Modifier,
    shape: Shape = GlassShape,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(Brush.verticalGradient(listOf(GlassFillTop, GlassFillBottom)))
            .border(1.dp, Brush.verticalGradient(listOf(GlassEdgeTop, GlassEdgeBottom)), shape),
        content = content,
    )
}
