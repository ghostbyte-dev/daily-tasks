package com.daniebeler.dailytasks.ui.composables

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.daniebeler.dailytasks.db.Routine
import com.daniebeler.dailytasks.resources.Res
import com.daniebeler.dailytasks.resources.every_day
import com.daniebeler.dailytasks.resources.every_n_days
import com.daniebeler.dailytasks.resources.ic_plus
import com.daniebeler.dailytasks.resources.new_routine
import com.daniebeler.dailytasks.resources.routines
import com.daniebeler.dailytasks.resources.routines_empty
import org.jetbrains.compose.resources.painterResource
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

    OutlinedPanel(modifier = modifier) {
        Column(modifier = Modifier.padding(vertical = 8.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    // The button brings its own spacing at the end
                    .padding(start = 20.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(Res.string.routines),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .weight(1f)
                        .semantics { heading() }
                )
                TextButton(onClick = { showNew = true }) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_plus),
                        contentDescription = null,
                        modifier = Modifier.size(ButtonDefaults.IconSize)
                    )
                    Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                    Text(stringResource(Res.string.new_routine))
                }
            }

            if (routines.isEmpty()) {
                Text(
                    text = stringResource(Res.string.routines_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 12.dp)
                )
            }

            routines.forEachIndexed { index, routine ->
                if (index > 0) {
                    ListDivider()
                }
                RoutineRow(routine = routine, onClick = { editing = routine })
            }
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

@Composable
private fun RoutineRow(routine: Routine, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = routine.name,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = intervalLabel(routine.intervalDays),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
