package com.daniebeler.dailytasks.ui.composables

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.daniebeler.dailytasks.db.Task
import com.daniebeler.dailytasks.resources.Res
import com.daniebeler.dailytasks.resources.days_ago
import com.daniebeler.dailytasks.resources.ic_plus
import com.daniebeler.dailytasks.resources.move_to_today
import com.daniebeler.dailytasks.resources.overdue_move_all
import com.daniebeler.dailytasks.resources.overdue_title
import com.daniebeler.dailytasks.resources.show_all
import com.daniebeler.dailytasks.resources.show_less
import com.daniebeler.dailytasks.resources.yesterday
import com.daniebeler.dailytasks.ui.theme.warning
import com.daniebeler.dailytasks.ui.theme.warningContainer
import com.daniebeler.dailytasks.ui.theme.warningText
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** More tasks are hidden at first, so that they don't push today's tasks off the screen. */
private const val COLLAPSED_COUNT = 3

/** Unfinished tasks of earlier days, to check off, move to today or delete. */
@Composable
fun OverdueSection(
    tasks: List<Task>,
    today: LocalDate,
    viewModel: MainScreenViewModel,
    onOpenSheet: (MainSheet) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val visibleTasks = if (expanded) tasks else tasks.take(COLLAPSED_COUNT)

    val accent = MaterialTheme.colorScheme.warning

    OutlinedPanel(
        modifier = modifier,
        color = MaterialTheme.colorScheme.warningContainer,
        borderColor = accent
    ) {
        Column(
            modifier = Modifier
                .animateContentSize()
                .padding(vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    // The button brings its own spacing at the end
                    .padding(start = 20.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(Res.string.overdue_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = accent,
                    modifier = Modifier
                        .weight(1f)
                        .semantics { heading() }
                )
                if (tasks.count { !it.isCompleted } > 1) {
                    TextButton(
                        onClick = viewModel::moveAllToToday,
                        colors = ButtonDefaults.textButtonColors(contentColor = accent)
                    ) {
                        Text(stringResource(Res.string.overdue_move_all))
                    }
                }
            }

            visibleTasks.forEachIndexed { index, task ->
                key(task.id) {
                    if (index > 0) {
                        ListDivider(color = accent.copy(alpha = 0.25f))
                    }
                    OverdueRow(
                        task = task,
                        isRoutine = viewModel.isRoutine(task),
                        daysAgo = (today.toEpochDays() - task.date).toInt(),
                        onClick = { onOpenSheet(MainSheet.EditTask(task.id)) },
                        onMoveToToday = { viewModel.moveToToday(task.id, task.name) },
                        onCheckedChange = { viewModel.updateTask(task.id, it) }
                    )
                }
            }

            if (tasks.size > COLLAPSED_COUNT) {
                TextButton(
                    onClick = { expanded = !expanded },
                    colors = ButtonDefaults.textButtonColors(contentColor = accent),
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    Text(
                        if (expanded) stringResource(Res.string.show_less)
                        else stringResource(Res.string.show_all, tasks.size)
                    )
                }
            }
        }
    }
}

@Composable
private fun OverdueRow(
    task: Task,
    isRoutine: Boolean,
    daysAgo: Int,
    onClick: () -> Unit,
    onMoveToToday: () -> Unit,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            // The touch target of the checkbox adds another 10 dp at the end
            .padding(start = 20.dp, end = 10.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = task.name,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = if (task.isCompleted) colors.warning else colors.warningText,
                textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = if (daysAgo <= 1) stringResource(Res.string.yesterday)
                    else stringResource(Res.string.days_ago, daysAgo),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.warning
                )
                if (isRoutine) {
                    RoutineIcon(Modifier.size(14.dp), color = colors.warning)
                }
            }
        }
        if (!task.isCompleted) {
            IconButton(onClick = onMoveToToday) {
                Icon(
                    painter = painterResource(Res.drawable.ic_plus),
                    contentDescription = stringResource(Res.string.move_to_today),
                    tint = colors.warning,
                    modifier = Modifier.size(ButtonDefaults.IconSize)
                )
            }
        }
        TaskCheckbox(
            checked = task.isCompleted,
            onCheckedChange = onCheckedChange,
            uncheckedColor = colors.warning
        )
    }
}
