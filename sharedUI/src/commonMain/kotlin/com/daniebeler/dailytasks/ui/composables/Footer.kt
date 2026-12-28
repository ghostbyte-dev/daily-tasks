package com.daniebeler.dailytasks.ui.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.daniebeler.dailytasks.resources.Res
import com.daniebeler.dailytasks.resources.ic_plus
import com.daniebeler.dailytasks.resources.new_task
import com.daniebeler.dailytasks.resources.plan_tomorrow
import com.daniebeler.dailytasks.resources.today
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

internal val FooterHeight = 82.dp

@Composable
fun TodayFooter(onPlanTomorrow: () -> Unit, modifier: Modifier = Modifier) {
    PageFooter(modifier) {
        PillButton(onClick = onPlanTomorrow) {
            Text(stringResource(Res.string.plan_tomorrow), style = MaterialTheme.typography.labelLarge)
            Icon(
                Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                modifier = Modifier.size(ButtonDefaults.IconSize)
            )
        }
    }
}

@Composable
fun TomorrowFooter(
    onBackToToday: () -> Unit,
    onNewTask: () -> Unit,
    modifier: Modifier = Modifier
) {
    PageFooter(modifier) {
        PillButton(onClick = onBackToToday) {
            Icon(
                Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = null,
                modifier = Modifier.size(ButtonDefaults.IconSize)
            )
            Text(stringResource(Res.string.today), style = MaterialTheme.typography.labelLarge)
        }
        // Planning is what this page is for, so this is the main action
        PillButton(onClick = onNewTask, modifier = Modifier.weight(1f), prominent = true) {
            Icon(
                painterResource(Res.drawable.ic_plus),
                contentDescription = null,
                modifier = Modifier.size(22.dp)
            )
            Text(
                stringResource(Res.string.new_task),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

/** Counterpart of the header: the list fades out below the footer. */
@Composable
private fun PageFooter(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    val background = MaterialTheme.colorScheme.background

    Row(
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
            .height(FooterHeight)
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}
