package app.glyph.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val GlyphColors = darkColorScheme(
    primary = AccentMint,
    secondary = AccentViolet,
    tertiary = AccentPink,
    background = Background,
    surface = Background,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
)

@Composable
fun GlyphTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GlyphColors,
        typography = GlyphTypography,
        content = content,
    )
}
