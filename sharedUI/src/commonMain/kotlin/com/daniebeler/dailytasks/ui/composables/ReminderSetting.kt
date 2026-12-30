package com.daniebeler.dailytasks.ui.composables

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDialog
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.daniebeler.dailytasks.resources.Res
import com.daniebeler.dailytasks.resources.cancel
import com.daniebeler.dailytasks.resources.reminder
import com.daniebeler.dailytasks.resources.reminder_allow
import com.daniebeler.dailytasks.resources.reminder_not_allowed
import com.daniebeler.dailytasks.resources.reminder_setting_description
import com.daniebeler.dailytasks.resources.reminder_setting_title
import com.daniebeler.dailytasks.resources.reminder_time
import com.daniebeler.dailytasks.resources.save
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.stringResource

/** Section of the settings for the evening reminder. */
@Composable
fun ReminderSetting(
    enabled: Boolean,
    onEnabledChange: (Boolean) -> Unit,
    time: LocalTime,
    onTimeChange: (LocalTime) -> Unit
) {
    val permission = rememberNotificationPermission()
    var showTimePicker by rememberSaveable { mutableStateOf(false) }

    Column {
        Text(
            text = stringResource(Res.string.reminder),
            style = MaterialTheme.typography.titleMedium
        )

        OutlinedPanel(modifier = Modifier.padding(top = 8.dp)) {
            Column {
                Row(
                    modifier = Modifier
                        .toggleable(value = enabled, role = Role.Switch) {
                            onEnabledChange(it)
                            if (it && permission.isGranted != true) permission.request()
                        }
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(Res.string.reminder_setting_title),
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = stringResource(Res.string.reminder_setting_description),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    // The whole row is clickable
                    Switch(checked = enabled, onCheckedChange = null)
                }

                if (enabled) {
                    ListDivider()
                    TimeRow(time = time, onClick = { showTimePicker = true })
                }

                if (enabled && permission.isGranted == false) {
                    ListDivider()
                    NotAllowedRow(onAllow = permission.openSettings)
                }
            }
        }
    }

    if (showTimePicker) {
        ReminderTimeDialog(
            time = time,
            onDismiss = { showTimePicker = false },
            onSave = {
                showTimePicker = false
                onTimeChange(it)
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimeRow(time: LocalTime, onClick: () -> Unit) {
    // Knows whether the system uses the 24-hour format
    val is24Hour = rememberTimePickerState().is24hour

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(20.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(Res.string.reminder_time),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = time.format(is24Hour),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun NotAllowedRow(onAllow: () -> Unit) {
    Row(
        // The button brings its own spacing at the end
        modifier = Modifier.padding(start = 20.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(Res.string.reminder_not_allowed),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.weight(1f)
        )
        TextButton(onClick = onAllow) {
            Text(stringResource(Res.string.reminder_allow))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReminderTimeDialog(
    time: LocalTime,
    onDismiss: () -> Unit,
    onSave: (LocalTime) -> Unit
) {
    val state = rememberTimePickerState(initialHour = time.hour, initialMinute = time.minute)

    TimePickerDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(Res.string.reminder_time),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        },
        confirmButton = {
            TextButton(onClick = { onSave(LocalTime(state.hour, state.minute)) }) {
                Text(stringResource(Res.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(Res.string.cancel)) }
        }
    ) {
        TimePicker(state = state)
    }
}

/** For example "20:00" or "8:00 PM". */
private fun LocalTime.format(is24Hour: Boolean): String {
    val minutes = minute.toString().padStart(2, '0')
    if (is24Hour) return "${hour.toString().padStart(2, '0')}:$minutes"
    return "${(hour + 11) % 12 + 1}:$minutes ${if (hour < 12) "AM" else "PM"}"
}
