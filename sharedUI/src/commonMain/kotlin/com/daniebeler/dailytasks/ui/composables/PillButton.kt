package com.daniebeler.dailytasks.ui.composables

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** Looks like the round buttons in the header, or is filled if it is [prominent]. */
@Composable
fun PillButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    prominent: Boolean = false,
    enabled: Boolean = true,
    contentColor: Color = if (prominent) MaterialTheme.colorScheme.onPrimary
    else MaterialTheme.colorScheme.onSurface,
    content: @Composable RowScope.() -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Surface(
        onClick = onClick,
        modifier = modifier.height(50.dp),
        enabled = enabled,
        shape = CircleShape,
        color = when {
            !enabled -> colors.onSurface.copy(alpha = 0.12f)
            prominent -> colors.primary
            else -> colors.surfaceContainerLow
        },
        contentColor = if (enabled) contentColor else colors.onSurface.copy(alpha = 0.38f),
        border = if (prominent) null
        else BorderStroke(width = 1.dp, color = colors.outlineVariant.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}
