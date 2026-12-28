package com.daniebeler.dailytasks.ui.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.daniebeler.dailytasks.resources.Res
import com.daniebeler.dailytasks.resources.daily
import com.daniebeler.dailytasks.resources.decrease
import com.daniebeler.dailytasks.resources.edit_routine
import com.daniebeler.dailytasks.resources.increase
import com.daniebeler.dailytasks.resources.new_routine
import com.daniebeler.dailytasks.resources.routine_placeholder
import com.daniebeler.dailytasks.resources.weekly
import org.jetbrains.compose.resources.stringResource

@Composable
fun RoutineBottomSheet(
    initialName: String = "",
    initialInterval: Int = 1,
    onDismiss: () -> Unit,
    onSave: (name: String, intervalDays: Int) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    var interval by rememberSaveable { mutableIntStateOf(initialInterval) }

    NameBottomSheet(
        title = stringResource(
            if (onDelete == null) Res.string.new_routine else Res.string.edit_routine
        ),
        placeholder = stringResource(Res.string.routine_placeholder),
        initialName = initialName,
        onDismiss = onDismiss,
        onSave = { name -> onSave(name, interval) },
        onDelete = onDelete,
        // The interval still has to be picked after typing the name
        saveOnDone = false
    ) {
        IntervalPicker(interval = interval, onIntervalChange = { interval = it })
    }
}

@Composable
private fun IntervalPicker(interval: Int, onIntervalChange: (Int) -> Unit) {
    OutlinedPanel {
        Column(
            modifier = Modifier.padding(start = 20.dp, end = 8.dp, top = 8.dp, bottom = 8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = intervalLabel(interval),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = { onIntervalChange((interval - 1).coerceAtLeast(1)) },
                    enabled = interval > 1
                ) {
                    Icon(Icons.Rounded.Remove, stringResource(Res.string.decrease))
                }
                IconButton(
                    onClick = { onIntervalChange((interval + 1).coerceAtMost(365)) },
                    enabled = interval < 365
                ) {
                    Icon(Icons.Rounded.Add, stringResource(Res.string.increase))
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = interval == 1,
                    onClick = { onIntervalChange(1) },
                    label = { Text(stringResource(Res.string.daily)) },
                    shape = CircleShape
                )
                FilterChip(
                    selected = interval == 7,
                    onClick = { onIntervalChange(7) },
                    label = { Text(stringResource(Res.string.weekly)) },
                    shape = CircleShape
                )
            }
        }
    }
}
