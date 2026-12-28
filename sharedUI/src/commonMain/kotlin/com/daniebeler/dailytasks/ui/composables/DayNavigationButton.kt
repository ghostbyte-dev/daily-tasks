package com.daniebeler.dailytasks.ui.composables

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.daniebeler.dailytasks.resources.Res
import com.daniebeler.dailytasks.resources.plan_tomorrow
import com.daniebeler.dailytasks.resources.today
import org.jetbrains.compose.resources.stringResource

@Composable
fun PlanTomorrowButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    DayNavigationButton(stringResource(Res.string.plan_tomorrow), forward = true, onClick = onClick, modifier = modifier)
}

@Composable
fun BackToTodayButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    DayNavigationButton(stringResource(Res.string.today), forward = false, onClick = onClick, modifier = modifier)
}

@Composable
private fun DayNavigationButton(
    label: String,
    forward: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    TextButton(onClick = onClick, modifier = modifier) {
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
