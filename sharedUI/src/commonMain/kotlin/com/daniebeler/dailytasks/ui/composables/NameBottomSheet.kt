package com.daniebeler.dailytasks.ui.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.daniebeler.dailytasks.resources.Res
import com.daniebeler.dailytasks.resources.delete
import com.daniebeler.dailytasks.resources.save
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

/** Additional button of a [NameBottomSheet]. [onClick] gets the name and runs once the sheet is closed. */
class SheetAction(val label: String, val icon: ImageVector, val onClick: (name: String) -> Unit)

/**
 * Sheet to create or edit something with a name. [content] is shown below the name.
 *
 * Has to be placed on top of the page. Without [onDelete] it is for something new, so it opens
 * the keyboard right away.
 */
@Composable
fun NameBottomSheet(
    title: String,
    placeholder: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
    initialName: String = "",
    onDelete: (() -> Unit)? = null,
    saveOnDone: Boolean = true,
    action: SheetAction? = null,
    content: (@Composable () -> Unit)? = null
) {
    val colors = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    var name by rememberSaveable { mutableStateOf(initialName) }
    var visible by remember { mutableStateOf(false) }
    // Ignores further taps while the sheet animates out
    var closing by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { visible = true }

    // Animates out first, then removes the sheet from the composition
    fun close(afterwards: () -> Unit = {}) {
        if (closing) return
        closing = true
        visible = false
        focusManager.clearFocus()
        scope.launch { delay(SHEET_EXIT_MILLIS.toLong()) }.invokeOnCompletion {
            afterwards()
            onDismiss()
        }
    }

    fun submit() {
        val trimmed = name.trim()
        if (trimmed.isEmpty() || closing) return
        onSave(trimmed)
        close()
    }

    SlidingSheet(visible = visible, onClose = { close() }) {
        if (onDelete == null) {
            // Right away, so that the keyboard and the sheet slide in together
            LaunchedEffect(Unit) { focusRequester.requestFocus() }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.semantics { heading() }
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester),
                placeholder = { Text(placeholder) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done
                ),
                // The default action closes the keyboard
                keyboardActions = if (saveOnDone) KeyboardActions(onDone = { submit() })
                else KeyboardActions.Default,
                shape = MaterialTheme.shapes.extraLarge,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = colors.surfaceContainerLow,
                    unfocusedContainerColor = colors.surfaceContainerLow,
                    unfocusedBorderColor = colors.outlineVariant
                )
            )

            content?.invoke()

            if (action != null) {
                PillButton(
                    onClick = {
                        val trimmed = name.trim()
                        close { action.onClick(trimmed) }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = name.isNotBlank()
                ) {
                    Text(action.label, style = MaterialTheme.typography.labelLarge)
                    Icon(
                        action.icon,
                        contentDescription = null,
                        modifier = Modifier.size(ButtonDefaults.IconSize)
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (onDelete != null) {
                    // Deleting removes the list item that shows this sheet, so close it first
                    PillButton(onClick = { close(onDelete) }, contentColor = colors.error) {
                        Icon(
                            Icons.Rounded.Delete,
                            contentDescription = null,
                            modifier = Modifier.size(ButtonDefaults.IconSize)
                        )
                        Text(
                            stringResource(Res.string.delete),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
                PillButton(
                    onClick = { submit() },
                    modifier = Modifier.weight(1f),
                    prominent = true,
                    enabled = name.isNotBlank()
                ) {
                    Text(
                        stringResource(Res.string.save),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
