package com.daniebeler.dailytasks.widget

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.glance.color.ColorProvider
import androidx.glance.unit.ColorProvider
import com.daniebeler.dailytasks.db.Task
import com.daniebeler.dailytasks.resources.Res
import com.daniebeler.dailytasks.resources.mark_done
import com.daniebeler.dailytasks.resources.mark_not_done
import com.daniebeler.dailytasks.resources.nothing_planned
import com.daniebeler.dailytasks.resources.overdue_count
import com.daniebeler.dailytasks.resources.progress_count
import com.daniebeler.dailytasks.resources.today
import com.daniebeler.dailytasks.ui.theme.success
import org.jetbrains.compose.resources.getString

internal class WidgetState(
    val tasks: List<Task>,
    val colors: WidgetColors,
    val texts: WidgetTexts
)

/** Colors of the app that follow the system's dark mode, unless both schemes are the same. */
internal class WidgetColors(private val light: ColorScheme, private val dark: ColorScheme) {
    val background = provider { it.background }
    val text = provider { it.onSurface }
    val mutedText = provider { it.onSurfaceVariant }
    val primary = provider { it.primary }
    val success = provider { it.success }
    val checkboxBorder = provider { it.outline }
    val track = provider { it.surfaceContainerHighest }
    val divider = provider { it.outlineVariant.copy(alpha = 0.5f) }

    private fun provider(color: (ColorScheme) -> Color): ColorProvider =
        ColorProvider(day = color(light), night = color(dark))
}

/** The string resources can't be read while the widget is composed, so they are loaded before. */
internal class WidgetTexts(
    val title: String,
    val progress: String,
    val empty: String,
    /** Null if nothing is overdue. */
    val overdue: String?,
    /** Describes the checkbox of each task, by the id of the task. */
    val checkboxes: Map<Long, String>
) {
    companion object {
        suspend fun load(tasks: List<Task>, overdueCount: Int) = WidgetTexts(
            title = getString(Res.string.today),
            progress = getString(
                Res.string.progress_count, tasks.count { it.isCompleted }, tasks.size
            ),
            empty = getString(Res.string.nothing_planned),
            overdue = if (overdueCount == 0) null
            else getString(Res.string.overdue_count, overdueCount),
            checkboxes = tasks.associate { task ->
                task.id to getString(
                    if (task.isCompleted) Res.string.mark_not_done else Res.string.mark_done,
                    task.name
                )
            }
        )
    }
}
