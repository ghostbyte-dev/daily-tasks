package com.daniebeler.dailytasks.ui.composables

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.daniebeler.dailytasks.resources.Res
import com.daniebeler.dailytasks.resources.routine
import org.jetbrains.compose.resources.stringResource

/** Subtle hint that a task was created by a routine. */
@Composable
fun RoutineIcon(modifier: Modifier = Modifier) {
    Icon(
        Icons.Rounded.Repeat,
        contentDescription = stringResource(Res.string.routine),
        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
        modifier = modifier
    )
}
