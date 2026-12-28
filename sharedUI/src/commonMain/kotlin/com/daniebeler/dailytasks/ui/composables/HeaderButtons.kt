package com.daniebeler.dailytasks.ui.composables

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.daniebeler.dailytasks.resources.Res
import com.daniebeler.dailytasks.resources.back
import com.daniebeler.dailytasks.resources.ic_back
import com.daniebeler.dailytasks.resources.ic_plus
import com.daniebeler.dailytasks.resources.ic_settings
import com.daniebeler.dailytasks.resources.new_task
import com.daniebeler.dailytasks.resources.settings
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun SettingsButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    HeaderButton(Res.drawable.ic_settings, stringResource(Res.string.settings), onClick, modifier)
}

@Composable
fun NewTaskButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    HeaderButton(Res.drawable.ic_plus, stringResource(Res.string.new_task), onClick, modifier)
}

@Composable
fun BackButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    HeaderButton(Res.drawable.ic_back, stringResource(Res.string.back), onClick, modifier)
}

@Composable
private fun HeaderButton(
    icon: DrawableResource,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.size(50.dp),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        )
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(icon),
                contentDescription = contentDescription,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
