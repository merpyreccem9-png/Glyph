package app.glyph.ui.widget

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import app.glyph.widget.WidgetLibrary
import app.glyph.widget.WidgetSettings

/** Shown when a widget is placed on the home screen: pick a saved widget or create a new one. */
@Composable
fun WidgetPickerScreen(
    library: WidgetLibrary,
    onPicked: (designId: String) -> Unit,
    onCancel: () -> Unit,
) {
    val widgets = remember { library.all() }
    var creating by remember { mutableStateOf(widgets.isEmpty()) }

    if (creating) {
        WidgetEditorScreen(
            title = "Новый виджет",
            initial = WidgetSettings(),
            saveLabel = "Добавить на экран",
            onSave = { settings -> onPicked(library.add(settings).id) },
            onDelete = null,
            onBack = { if (widgets.isEmpty()) onCancel() else creating = false },
        )
    } else {
        WidgetListScreen(
            title = "Выбери виджет",
            subtitle = "Он появится на рабочем столе",
            widgets = widgets,
            onOpen = { onPicked(it.id) },
            onCreate = { creating = true },
        )
    }
}
