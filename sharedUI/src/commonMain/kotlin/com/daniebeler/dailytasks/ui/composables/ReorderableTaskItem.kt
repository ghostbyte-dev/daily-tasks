package com.daniebeler.dailytasks.ui.composables

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.daniebeler.dailytasks.db.Task
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.ReorderableLazyListState

@Composable
fun LazyItemScope.ReorderableTaskItem(
    reorderableState: ReorderableLazyListState,
    task: Task,
    index: Int,
    isForToday: Boolean,
    viewModel: MainScreenViewModel,
    onEdit: () -> Unit
) {
    val haptic = LocalHapticFeedback.current

    ReorderableItem(reorderableState, key = task.id) { isDragging ->
        Column {
            if (index > 0) {
                // Stays in the layout while dragging, so that the row keeps its height
                ListDivider(Modifier.alpha(if (isDragging) 0f else 1f))
            }
            Surface(
                tonalElevation = if (isDragging) 4.dp else 0.dp,
                shadowElevation = if (isDragging) 8.dp else 0.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .longPressDraggableHandle(
                        onDragStarted = { haptic.performHapticFeedback(HapticFeedbackType.LongPress) },
                        onDragStopped = { viewModel.saveOrder(isForToday) })
            ) {
                IvyLeeTaskItem(
                    name = task.name,
                    isCompleted = task.isCompleted,
                    isRoutine = viewModel.isRoutine(task),
                    onClick = onEdit,
                    // Tasks of tomorrow are only planned, not done yet
                    onCheckedChange = if (isForToday) {
                        { viewModel.updateTask(task.id, it) }
                    } else null
                )
            }
        }
    }
}
