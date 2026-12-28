package com.daniebeler.dailytasks.ui.composables

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.daniebeler.dailytasks.resources.Res
import com.daniebeler.dailytasks.resources.plan_tomorrow
import com.daniebeler.dailytasks.resources.today
import org.jetbrains.compose.resources.stringResource

internal val FooterHeight = 82.dp

@Composable
fun TodayFooter(onClick: () -> Unit, modifier: Modifier = Modifier) {
    DayFooter(stringResource(Res.string.plan_tomorrow), forward = true, onClick = onClick, modifier = modifier)
}

@Composable
fun TomorrowFooter(onClick: () -> Unit, modifier: Modifier = Modifier) {
    DayFooter(stringResource(Res.string.today), forward = false, onClick = onClick, modifier = modifier)
}

@Composable
private fun DayFooter(
    label: String,
    forward: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val background = MaterialTheme.colorScheme.background

    // Counterpart of the header: the list fades out below the footer
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    0f to background.copy(alpha = 0f),
                    0.45f to background.copy(alpha = 0.9f),
                    1f to background
                )
            )
            .padding(top = 24.dp)
            .navigationBarsPadding()
            .height(FooterHeight),
        contentAlignment = Alignment.Center
    ) {
        // Same look as the round buttons in the header
        Surface(
            onClick = onClick,
            modifier = Modifier.height(50.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            contentColor = MaterialTheme.colorScheme.onSurface,
            border = BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!forward) {
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = null,
                        modifier = Modifier.size(ButtonDefaults.IconSize)
                    )
                    Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                }
                Text(label, style = MaterialTheme.typography.labelLarge)
                if (forward) {
                    Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(ButtonDefaults.IconSize)
                    )
                }
            }
        }
    }
}
