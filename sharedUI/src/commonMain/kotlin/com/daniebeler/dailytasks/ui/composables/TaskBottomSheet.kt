package com.daniebeler.dailytasks.ui.composables

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.runtime.Composable
import com.daniebeler.dailytasks.resources.Res
import com.daniebeler.dailytasks.resources.edit_task
import com.daniebeler.dailytasks.resources.move_to_today
import com.daniebeler.dailytasks.resources.move_to_tomorrow
import com.daniebeler.dailytasks.resources.new_task_for_today
import com.daniebeler.dailytasks.resources.new_task_for_tomorrow
import com.daniebeler.dailytasks.resources.task_placeholder
import org.jetbrains.compose.resources.stringResource

@Composable
fun NewTaskBottomSheet(
    isForToday: Boolean,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    NameBottomSheet(
        title = stringResource(
            if (isForToday) Res.string.new_task_for_today
            else Res.string.new_task_for_tomorrow
        ),
        placeholder = stringResource(Res.string.task_placeholder),
        onDismiss = onDismiss,
        onSave = onSave
    )
}

/** Offers to move the task if there is [onMoveToTomorrow] or [onMoveToToday]. */
@Composable
fun EditTaskBottomSheet(
    initialName: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
    onDelete: () -> Unit,
    onMoveToTomorrow: ((String) -> Unit)? = null,
    onMoveToToday: ((String) -> Unit)? = null
) {
    NameBottomSheet(
        title = stringResource(Res.string.edit_task),
        initialName = initialName,
        placeholder = stringResource(Res.string.task_placeholder),
        onDismiss = onDismiss,
        onSave = onSave,
        onDelete = onDelete,
        action = onMoveToTomorrow?.let {
            SheetAction(
                label = stringResource(Res.string.move_to_tomorrow),
                icon = Icons.AutoMirrored.Rounded.ArrowForward,
                onClick = it
            )
        } ?: onMoveToToday?.let {
            SheetAction(
                label = stringResource(Res.string.move_to_today),
                icon = Icons.AutoMirrored.Rounded.ArrowForward,
                onClick = it
            )
        }
    )
}
