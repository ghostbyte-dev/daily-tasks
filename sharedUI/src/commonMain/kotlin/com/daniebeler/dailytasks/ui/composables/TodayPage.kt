package com.daniebeler.dailytasks.ui.composables

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.daniebeler.dailytasks.resources.Res
import com.daniebeler.dailytasks.resources.nothing_planned
import org.jetbrains.compose.resources.stringResource
import sh.calvin.reorderable.rememberReorderableLazyListState

@Composable
fun TodayPage(
    viewModel: MainScreenViewModel,
    onNavigateToTomorrow: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenSheet: (MainSheet) -> Unit
) {
    val lazyListState = rememberLazyListState()
    val pagePadding = pagePadding()
    val tasks = viewModel.listToday

    val today = viewModel.currentDay
    val overdueTasks = viewModel.listOverdue

    val doneCount = tasks.count { it.isCompleted }

    val reorderableState = rememberReorderableLazyListState(
        lazyListState, scrollThresholdPadding = pagePadding
    ) { from, to ->
        viewModel.moveTask(from.key, to.key, isForToday = true)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = lazyListState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = pagePadding,
        ) {
            if (overdueTasks.isNotEmpty()) {
                item(key = "overdue") {
                    OverdueSection(
                        tasks = overdueTasks,
                        today = today,
                        viewModel = viewModel,
                        onOpenSheet = onOpenSheet,
                        modifier = Modifier
                            .padding(horizontal = 20.dp)
                            .padding(bottom = 12.dp)
                    )
                }
            }

            if (tasks.isNotEmpty()) {
                item {
                    TodayProgress(
                        done = doneCount,
                        total = tasks.size,
                        modifier = Modifier
                            .padding(horizontal = 20.dp)
                            .padding(bottom = 12.dp)
                    )
                }
            }

            if (tasks.isEmpty()) {
                item {
                    EmptyTasks(stringResource(Res.string.nothing_planned)) {
                        if (viewModel.isNewUser) {
                            HowItWorksLink(onClick = { onOpenSheet(MainSheet.HowItWorks) })
                        }
                    }
                }
            } else {
                itemsIndexed(
                    items = tasks, key = { _, task -> task.id }) { index, task ->
                    ReorderableTaskItem(
                        reorderableState = reorderableState,
                        task = task,
                        index = index,
                        isForToday = true,
                        viewModel = viewModel,
                        onEdit = { onOpenSheet(MainSheet.EditTask(task.id)) }
                    )
                }
            }
        }

        TodayHeader(
            date = today,
            onNewTask = { onOpenSheet(MainSheet.NewTask(today.toEpochDays())) },
            onOpenSettings = onOpenSettings
        )

        TodayFooter(
            onPlanTomorrow = onNavigateToTomorrow,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}
