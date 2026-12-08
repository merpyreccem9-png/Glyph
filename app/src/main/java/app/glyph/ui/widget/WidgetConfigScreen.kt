package app.glyph.ui.widget

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.glyph.ui.components.AuroraBackground
import app.glyph.ui.components.GlassButton
import app.glyph.widget.WidgetSettings

@Composable
fun WidgetConfigScreen(initial: WidgetSettings, onDone: (WidgetSettings) -> Unit) {
    var settings by remember { mutableStateOf(initial) }

    AuroraBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
        ) {
            Text(
                text = "Виджет",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(24.dp))
            WidgetEditor(settings = settings, onChange = { settings = it })
            Spacer(Modifier.height(24.dp))
            GlassButton(text = "Готово", onClick = { onDone(settings) })
        }
    }
}
