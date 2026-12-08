package app.glyph.ui.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import app.glyph.ui.widget.WidgetEditorScreen
import app.glyph.ui.widget.WidgetListScreen
import app.glyph.widget.SavedWidget
import app.glyph.widget.WidgetLibrary
import app.glyph.widget.WidgetSettings
import app.glyph.widget.WidgetUpdater
import kotlin.concurrent.thread

private sealed interface Screen {
    data object List : Screen

    /** [widgetId] is null while a new widget is being created. */
    data class Edit(val widgetId: String?) : Screen
}

@Composable
fun HomeScreen() {
    val appContext = LocalContext.current.applicationContext
    val library = remember { WidgetLibrary(appContext) }
    var widgets by remember { mutableStateOf(library.all()) }
    var screen by remember { mutableStateOf<Screen>(Screen.List) }

    fun showList() {
        widgets = library.all()
        screen = Screen.List
    }

    when (val current = screen) {
        Screen.List -> WidgetListScreen(
            title = "Glyph",
            subtitle = "Мои виджеты",
            widgets = widgets,
            onOpen = { screen = Screen.Edit(it.id) },
            onCreate = { screen = Screen.Edit(null) },
        )

        is Screen.Edit -> {
            val existing: SavedWidget? = widgets.firstOrNull { it.id == current.widgetId }
            WidgetEditorScreen(
                title = if (existing == null) "Новый виджет" else "Виджет",
                initial = existing?.settings ?: WidgetSettings(),
                saveLabel = "Сохранить",
                onSave = { settings ->
                    if (existing == null) {
                        library.add(settings)
                    } else {
                        library.update(existing.copy(settings = settings))
                        thread { WidgetUpdater.updateDesign(appContext, existing.id) }
                    }
                    showList()
                },
                onDelete = existing?.let { widget ->
                    {
                        library.delete(widget.id)
                        showList()
                    }
                },
                onBack = ::showList,
            )
        }
    }
}
