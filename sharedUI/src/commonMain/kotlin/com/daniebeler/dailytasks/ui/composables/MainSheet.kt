package com.daniebeler.dailytasks.ui.composables

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.saveable.Saver

/** The sheets that can be opened from the main screen. */
sealed interface MainSheet {
    data class NewTask(val isForToday: Boolean) : MainSheet
    data class EditTask(val id: Long) : MainSheet
    data object NewRoutine : MainSheet
    data class EditRoutine(val id: Long) : MainSheet

    companion object {
        /** Keeps the open sheet, for example when the screen is rotated. */
        val Saver: Saver<MainSheet?, String> = Saver(
            save = { sheet ->
                when (sheet) {
                    null -> ""
                    is NewTask -> "newTask:${sheet.isForToday}"
                    is EditTask -> "editTask:${sheet.id}"
                    NewRoutine -> "newRoutine:"
                    is EditRoutine -> "editRoutine:${sheet.id}"
                }
            },
            restore = { saved ->
                val value = saved.substringAfter(':')
                when (saved.substringBefore(':')) {
                    "newTask" -> NewTask(value.toBoolean())
                    "editTask" -> EditTask(value.toLong())
                    "newRoutine" -> NewRoutine
                    "editRoutine" -> EditRoutine(value.toLong())
                    else -> null
                }
            }
        )
    }
}

@Composable
fun MainSheetContent(sheet: MainSheet, viewModel: MainScreenViewModel, onDismiss: () -> Unit) {
    key(sheet) {
        when (sheet) {
            is MainSheet.NewTask -> NewTaskBottomSheet(
                isForToday = sheet.isForToday,
                onDismiss = onDismiss,
                onSave = { viewModel.addTask(it, sheet.isForToday) }
            )

            is MainSheet.EditTask -> {
                val today by viewModel.listToday
                val tomorrow by viewModel.listTomorrow
                val overdue by viewModel.listOverdue
                (today + tomorrow + overdue).firstOrNull { it.id == sheet.id }?.let { task ->
                    EditTaskBottomSheet(
                        initialName = task.name,
                        onDismiss = onDismiss,
                        onSave = { viewModel.updateTaskName(task.id, it) },
                        onDelete = { viewModel.deleteTask(task.id) },
                        onMoveToTomorrow = if (today.any { it.id == task.id }) {
                            { name -> viewModel.moveToTomorrow(task.id, name) }
                        } else null,
                        onMoveToToday = if (overdue.any { it.id == task.id && !it.isCompleted }) {
                            { name -> viewModel.moveToToday(task.id, name) }
                        } else null
                    )
                }
            }

            MainSheet.NewRoutine -> RoutineBottomSheet(
                onDismiss = onDismiss,
                onSave = { name, interval -> viewModel.addRoutine(name, interval) }
            )

            is MainSheet.EditRoutine -> {
                val routines by viewModel.routines
                routines.firstOrNull { it.id == sheet.id }?.let { routine ->
                    RoutineBottomSheet(
                        initialName = routine.name,
                        initialInterval = routine.intervalDays,
                        onDismiss = onDismiss,
                        onSave = { name, interval ->
                            viewModel.updateRoutine(routine.id, name, interval)
                        },
                        onDelete = { viewModel.deleteRoutine(routine.id) }
                    )
                }
            }
        }
    }
}
