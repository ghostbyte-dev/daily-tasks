package com.daniebeler.dailytasks.ui.composables

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.daniebeler.dailytasks.db.Routine
import com.daniebeler.dailytasks.resources.Res
import com.daniebeler.dailytasks.resources.every_day
import com.daniebeler.dailytasks.resources.every_n_days
import com.daniebeler.dailytasks.resources.new_routine
import com.daniebeler.dailytasks.resources.routines
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun intervalLabel(intervalDays: Int): String =
    if (intervalDays == 1) stringResource(Res.string.every_day)
    else stringResource(Res.string.every_n_days, intervalDays)

@Composable
fun RoutinesSection(viewModel: MainScreenViewModel, modifier: Modifier = Modifier) {
    val routines by viewModel.routines
    var editing by remember { mutableStateOf<Routine?>(null) }
    var showNew by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            stringResource(Res.string.routines),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
        )

        routines.forEachIndexed { index, routine ->
            if (index > 0) {
                ListDivider()
            }
            ListItem(
                modifier = Modifier
                    .clickable { editing = routine }
                    // Together with the padding of the ListItem, this lines up with the tasks
                    .padding(horizontal = 4.dp),
                colors = ListItemDefaults.colors(
                    containerColor = Color.Transparent
                ),
                leadingContent = { Icon(Icons.Rounded.Repeat, contentDescription = null) },
                headlineContent = { Text(routine.name) },
                supportingContent = { Text(intervalLabel(routine.intervalDays)) }
            )
        }

        TextButton(
            onClick = { showNew = true },
            modifier = Modifier.padding(horizontal = 8.dp)
        ) {
            Icon(
                Icons.Rounded.Add,
                contentDescription = null,
                modifier = Modifier.size(ButtonDefaults.IconSize)
            )
            Text(stringResource(Res.string.new_routine), modifier = Modifier.padding(start = ButtonDefaults.IconSpacing))
        }
    }

    if (showNew) {
        RoutineBottomSheet(
            onDismiss = { showNew = false },
            onSave = { name, interval -> viewModel.addRoutine(name, interval) }
        )
    }

    editing?.let { routine ->
        RoutineBottomSheet(
            initialName = routine.name,
            initialInterval = routine.intervalDays,
            onDismiss = { editing = null },
            onSave = { name, interval -> viewModel.updateRoutine(routine.id, name, interval) },
            onDelete = { viewModel.deleteRoutine(routine.id) }
        )
    }
}