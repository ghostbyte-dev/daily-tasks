package com.daniebeler.dailytasks.ui.composables

import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.saveable.Saver

/** The sheets that can be opened from the main screen. */
sealed interface MainSheet {
    /** [day] is an epoch day, so that it stays the same when a new day starts meanwhile. */
    data class NewTask(val day: Long) : MainSheet
    data class EditTask(val id: Long) : MainSheet
    data object NewRoutine : MainSheet
    data class EditRoutine(val id: Long) : MainSheet
    data object HowItWorks : MainSheet

    companion object {
        /** Keeps the open sheet, for example when the screen is rotated. */
        val Saver: Saver<MainSheet?, String> = Saver(
            save = { sheet ->
                when (sheet) {
                    null -> ""
                    is NewTask -> "newTask:${sheet.day}"
                    is EditTask -> "editTask:${sheet.id}"
                    NewRoutine -> "newRoutine:"
                    is EditRoutine -> "editRoutine:${sheet.id}"
                    HowItWorks -> "howItWorks:"
                }
            },
            restore = { saved ->
                val value = saved.substringAfter(':')
                when (saved.substringBefore(':')) {
                    "newTask" -> NewTask(value.toLong())
                    "editTask" -> EditTask(value.toLong())
                    "newRoutine" -> NewRoutine
                    "editRoutine" -> EditRoutine(value.toLong())
                    "howItWorks" -> HowItWorks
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
                isForToday = sheet.day <= viewModel.currentDay.toEpochDays(),
                onDismiss = onDismiss,
                onSave = { viewModel.addTask(it, sheet.day) }
            )

            is MainSheet.EditTask -> {
                val today = viewModel.listToday
                val tomorrow = viewModel.listTomorrow
                val overdue = viewModel.listOverdue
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

            MainSheet.HowItWorks -> HowItWorksSheet(onDismiss = onDismiss)

            MainSheet.NewRoutine -> RoutineBottomSheet(
                onDismiss = onDismiss,
                onSave = { name, interval -> viewModel.addRoutine(name, interval) }
            )

            is MainSheet.EditRoutine -> {
                val routines = viewModel.routines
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
