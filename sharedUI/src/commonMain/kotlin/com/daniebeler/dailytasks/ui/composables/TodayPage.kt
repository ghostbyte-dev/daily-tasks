package com.daniebeler.dailytasks.ui.composables

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.daniebeler.dailytasks.resources.Res
import com.daniebeler.dailytasks.resources.nothing_planned
import org.jetbrains.compose.resources.stringResource
import sh.calvin.reorderable.rememberReorderableLazyListState

@Composable
fun TodayPage(
    viewModel: MainScreenViewModel,
    onNavigateToTomorrow: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val lazyListState = rememberLazyListState()
    val pagePadding = pagePadding()
    val tasks by viewModel.listToday

    val doneCount = tasks.count { it.isCompleted }

    val reorderableState = rememberReorderableLazyListState(
        lazyListState, scrollThresholdPadding = pagePadding
    ) { from, to ->
        viewModel.moveTask(from.key, to.key, isForToday = true)
    }

    var showNewTask by rememberSaveable { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = lazyListState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = pagePadding,
        ) {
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
                    Column(
                        modifier = Modifier
                            .padding(horizontal = 20.dp, vertical = 56.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(Res.string.nothing_planned),
                            textAlign = TextAlign.Center
                        )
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
                        viewModel = viewModel
                    )
                }
            }
        }

        TodayHeader(
            onNewTask = { showNewTask = true },
            onOpenSettings = onOpenSettings
        )

        TodayFooter(
            onClick = onNavigateToTomorrow,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

    if (showNewTask) {
        NewTaskBottomSheet(
            isForToday = true,
            onDismiss = { showNewTask = false },
            onSave = { viewModel.addTask(it, isForToday = true) })
    }
}