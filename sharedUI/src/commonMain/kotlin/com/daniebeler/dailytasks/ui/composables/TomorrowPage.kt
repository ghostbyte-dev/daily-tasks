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
import com.daniebeler.dailytasks.resources.nothing_planned_tomorrow
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.plus
import org.jetbrains.compose.resources.stringResource
import sh.calvin.reorderable.rememberReorderableLazyListState

@Composable
fun TomorrowPage(
    viewModel: MainScreenViewModel,
    onNavigateToToday: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenSheet: (MainSheet) -> Unit
) {
    val lazyListState = rememberLazyListState()
    val pagePadding = pagePadding()
    val tomorrow = viewModel.currentDay.plus(1, DateTimeUnit.DAY)
    val tasks = viewModel.listTomorrow
    val reorderableState = rememberReorderableLazyListState(
        lazyListState, scrollThresholdPadding = pagePadding
    ) { from, to ->
        viewModel.moveTask(from.key, to.key, isForToday = false)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = lazyListState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = pagePadding,
        ) {
            item {
                RoutinesSection(
                    viewModel = viewModel,
                    onOpenSheet = onOpenSheet,
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 12.dp)
                )
            }

            if (tasks.isEmpty()) {
                item {
                    EmptyTasks(stringResource(Res.string.nothing_planned_tomorrow)) {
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
                        isForToday = false,
                        viewModel = viewModel,
                        onEdit = { onOpenSheet(MainSheet.EditTask(task.id)) }
                    )
                }
            }
        }

        TomorrowHeader(
            date = tomorrow,
            onOpenSettings = onOpenSettings
        )

        TomorrowFooter(
            onBackToToday = onNavigateToToday,
            onNewTask = { onOpenSheet(MainSheet.NewTask(tomorrow.toEpochDays())) },
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}
