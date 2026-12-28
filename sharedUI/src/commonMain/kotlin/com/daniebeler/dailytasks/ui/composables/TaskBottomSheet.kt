package com.daniebeler.dailytasks.ui.composables

import androidx.compose.runtime.Composable
import com.daniebeler.dailytasks.resources.Res
import com.daniebeler.dailytasks.resources.edit_task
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

@Composable
fun EditTaskBottomSheet(
    initialName: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
    onDelete: () -> Unit
) {
    NameBottomSheet(
        title = stringResource(Res.string.edit_task),
        initialName = initialName,
        placeholder = stringResource(Res.string.task_placeholder),
        onDismiss = onDismiss,
        onSave = onSave,
        onDelete = onDelete
    )
}
