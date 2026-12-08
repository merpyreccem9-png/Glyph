package app.glyph.ui.widget

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.glyph.engine.scenes.NightRoadScene
import app.glyph.ui.components.AuroraBackground
import app.glyph.ui.components.GlassButton
import app.glyph.ui.components.GlassPanel
import app.glyph.ui.components.GlyphPreview
import app.glyph.ui.theme.TextSecondary
import app.glyph.widget.SavedWidget

private const val CARD_FRAME_INTERVAL_NANOS = 83_000_000L

/** The user's saved widgets as live cards, with a button to create another. */
@Composable
fun WidgetListScreen(
    title: String,
    subtitle: String,
    widgets: List<SavedWidget>,
    onOpen: (SavedWidget) -> Unit,
    onCreate: () -> Unit,
) {
    val scene = remember { NightRoadScene() }

    AuroraBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 24.dp, vertical = 20.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )
            Spacer(Modifier.height(24.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                if (widgets.isEmpty()) {
                    item { EmptyState() }
                }
                items(widgets, key = { it.id }) { widget ->
                    GlyphPreview(
                        scene = scene,
                        style = widget.settings.style,
                        cellHeight = widget.settings.cellDp.dp,
                        cornerRadius = 28.dp,
                        frameIntervalNanos = CARD_FRAME_INTERVAL_NANOS,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(2f)
                            .clickable { onOpen(widget) },
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            GlassButton(text = "Создать виджет", onClick = onCreate)
        }
    }
}

@Composable
private fun EmptyState() {
    GlassPanel(Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "Пока пусто",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = "Создай свой первый виджет",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )
        }
    }
}
