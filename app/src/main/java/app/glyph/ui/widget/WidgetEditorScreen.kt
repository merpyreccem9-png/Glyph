package app.glyph.ui.widget

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.glyph.ui.components.AuroraBackground
import app.glyph.ui.components.GlassButton
import app.glyph.ui.theme.AccentPink
import app.glyph.widget.WidgetSettings

/** Shapes one widget. [onDelete] is null for a widget that has not been saved yet. */
@Composable
fun WidgetEditorScreen(
    title: String,
    initial: WidgetSettings,
    saveLabel: String,
    onSave: (WidgetSettings) -> Unit,
    onDelete: (() -> Unit)?,
    onBack: () -> Unit,
) {
    var settings by remember { mutableStateOf(initial) }
    BackHandler(onBack = onBack)

    AuroraBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(24.dp))
            WidgetEditor(settings = settings, onChange = { settings = it })
            Spacer(Modifier.height(24.dp))
            GlassButton(text = saveLabel, onClick = { onSave(settings) })
            if (onDelete != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onDelete)
                        .padding(vertical = 20.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Удалить виджет",
                        style = MaterialTheme.typography.titleMedium,
                        color = AccentPink,
                    )
                }
            }
        }
    }
}
