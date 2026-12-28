package com.daniebeler.dailytasks.ui.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.daniebeler.dailytasks.resources.Res
import com.daniebeler.dailytasks.resources.daily
import com.daniebeler.dailytasks.resources.decrease
import com.daniebeler.dailytasks.resources.delete
import com.daniebeler.dailytasks.resources.edit_routine
import com.daniebeler.dailytasks.resources.increase
import com.daniebeler.dailytasks.resources.new_routine
import com.daniebeler.dailytasks.resources.routine
import com.daniebeler.dailytasks.resources.save
import com.daniebeler.dailytasks.resources.weekly
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutineBottomSheet(
    initialName: String = "",
    initialInterval: Int = 1,
    onDismiss: () -> Unit,
    onSave: (name: String, intervalDays: Int) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    var name by rememberSaveable { mutableStateOf(initialName) }
    var interval by rememberSaveable { mutableIntStateOf(initialInterval) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                if (onDelete == null) stringResource(Res.string.new_routine) else stringResource(Res.string.edit_routine),
                style = MaterialTheme.typography.titleLarge
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(stringResource(Res.string.routine)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = interval == 1,
                    onClick = { interval = 1 },
                    label = { Text(stringResource(Res.string.daily)) })
                FilterChip(
                    selected = interval == 7,
                    onClick = { interval = 7 },
                    label = { Text(stringResource(Res.string.weekly)) })
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    intervalLabel(interval),
                    style = MaterialTheme.typography.bodyLarge
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { interval = (interval - 1).coerceAtLeast(1) },
                        enabled = interval > 1
                    ) { Icon(Icons.Rounded.Remove, stringResource(Res.string.decrease)) }
                    IconButton(
                        onClick = {
                            interval = (interval + 1).coerceAtMost(365)
                        }) { Icon(Icons.Rounded.Add, stringResource(Res.string.increase)) }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (onDelete != null) {
                    OutlinedButton(
                        onClick = {
                            onDelete()
                            onDismiss()
                        }, colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        ), modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            Icons.Rounded.Delete,
                            contentDescription = null,
                            modifier = Modifier.size(ButtonDefaults.IconSize)
                        )
                        Text(
                            stringResource(Res.string.delete),
                            modifier = Modifier.padding(start = ButtonDefaults.IconSpacing)
                        )
                    }
                }
                Button(
                    onClick = {
                        onSave(name.trim(), interval)
                        onDismiss()
                    }, enabled = name.isNotBlank(), modifier = Modifier.weight(1f)
                ) { Text(stringResource(Res.string.save)) }
            }
        }
    }
}