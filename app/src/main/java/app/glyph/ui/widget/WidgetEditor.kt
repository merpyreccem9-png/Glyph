package app.glyph.ui.widget

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import app.glyph.engine.GlyphStyle
import app.glyph.engine.scenes.NightRoadScene
import app.glyph.ui.components.GlassOptionList
import app.glyph.ui.components.GlassPanel
import app.glyph.ui.components.GlyphPreview
import app.glyph.ui.theme.AccentMint
import app.glyph.ui.theme.JetBrainsMono
import app.glyph.widget.WidgetSettings

private val styleOptions = listOf(
    GlyphStyle.Glass to "Стекло",
    GlyphStyle.BlackGlass to "Чёрное стекло",
    GlyphStyle.Plain to "Обычный",
)

/** Live preview of a widget with the controls that shape it. */
@Composable
fun WidgetEditor(
    settings: WidgetSettings,
    onChange: (WidgetSettings) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scene = remember { NightRoadScene() }

    Column(modifier, verticalArrangement = Arrangement.spacedBy(20.dp)) {
        GlyphPreview(
            scene = scene,
            style = settings.style,
            cellHeight = settings.cellDp.dp,
            cornerRadius = 28.dp,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(3f / 2f),
        )

        GlassPanel(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                GlassOptionList(
                    options = styleOptions,
                    selected = settings.style,
                    onSelect = { onChange(settings.copy(style = it)) },
                )
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Размер символов",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = "${settings.cellDp.toInt()}",
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMono),
                            color = AccentMint,
                        )
                    }
                    Slider(
                        value = settings.cellDp,
                        onValueChange = { onChange(settings.copy(cellDp = it)) },
                        valueRange = WidgetSettings.MIN_CELL_DP..WidgetSettings.MAX_CELL_DP,
                        colors = SliderDefaults.colors(
                            thumbColor = Color.White,
                            activeTrackColor = AccentMint,
                            inactiveTrackColor = Color.White.copy(alpha = 0.2f),
                        ),
                    )
                }
            }
        }
    }
}
