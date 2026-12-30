package com.daniebeler.dailytasks.ui.composables

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daniebeler.dailytasks.ui.theme.success

/** Without [onCheckedChange] the task can't be checked off, and there is no checkbox. */
@Composable
fun IvyLeeTaskItem(
    name: String,
    isCompleted: Boolean,
    isRoutine: Boolean,
    onClick: () -> Unit,
    onCheckedChange: ((Boolean) -> Unit)?
) {
    val colors = MaterialTheme.colorScheme
    // Fades along with the checkbox
    val nameColor by animateColorAsState(
        targetValue = if (isCompleted) colors.success else colors.onSurface,
        animationSpec = tween(150),
        label = "name"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(
                start = 20.dp,
                // The touch target of the checkbox adds another 10 dp
                end = if (onCheckedChange != null) 10.dp else 20.dp,
                top = 12.dp,
                bottom = 12.dp
            )
            // As high as with a checkbox
            .heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = name,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleLarge,
            fontSize = 20.sp,
            lineHeight = 26.sp,
            fontWeight = FontWeight.SemiBold,
            color = nameColor,
            textDecoration = if (isCompleted) TextDecoration.LineThrough else null
        )
        if (isRoutine) {
            RoutineIcon(Modifier.size(18.dp))
        }
        if (onCheckedChange != null) {
            TaskCheckbox(checked = isCompleted, onCheckedChange = onCheckedChange)
        }
    }
}
