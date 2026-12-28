package com.daniebeler.dailytasks.ui.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.unit.dp
import com.daniebeler.dailytasks.resources.Res
import com.daniebeler.dailytasks.resources.day_names
import com.daniebeler.dailytasks.resources.month_names
import com.daniebeler.dailytasks.resources.today
import com.daniebeler.dailytasks.resources.tomorrow
import com.daniebeler.dailytasks.utils.today
import com.daniebeler.dailytasks.utils.tomorrow
import kotlinx.datetime.LocalDate
import kotlinx.datetime.format.DayOfWeekNames
import kotlinx.datetime.format.MonthNames
import kotlinx.datetime.format.Padding
import kotlinx.datetime.format.char

private val HeaderHeight = 120.dp

/** Space that the header and footer cover. Lists need it as padding, as they scroll below both. */
@Composable
fun pagePadding(): PaddingValues = PaddingValues(
    top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + HeaderHeight,
    bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + FooterHeight
)

@Composable
fun TodayHeader(
    onNewTask: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    DayHeader(
        title = stringResource(Res.string.today),
        date = today(),
        onNewTask = onNewTask,
        onOpenSettings = onOpenSettings,
        modifier = modifier
    )
}

@Composable
fun TomorrowHeader(onOpenSettings: () -> Unit, modifier: Modifier = Modifier) {
    DayHeader(
        title = stringResource(Res.string.tomorrow),
        date = tomorrow(),
        onOpenSettings = onOpenSettings,
        modifier = modifier
    )
}

@Composable
private fun DayHeader(
    title: String,
    date: LocalDate,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
    onNewTask: (() -> Unit)? = null
) {
    val dayNames = stringArrayResource(Res.array.day_names)
    val monthNames = stringArrayResource(Res.array.month_names)
    val dateFormat = remember(dayNames, monthNames) {
        // e.g. "Sunday, December 27"
        LocalDate.Format {
            dayOfWeek(DayOfWeekNames(dayNames))
            chars(", ")
            monthName(MonthNames(monthNames))
            char(' ')
            day(padding = Padding.NONE)
        }
    }

    val background = MaterialTheme.colorScheme.background

    Box(
        modifier = modifier
            .fillMaxWidth()
            // The list fades out below the header
            .background(
                Brush.verticalGradient(
                    0f to background,
                    0.55f to background.copy(alpha = 0.9f),
                    1f to background.copy(alpha = 0f)
                )
            )
            .padding(bottom = 24.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(HeaderHeight)
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.semantics { heading() }
                )

                Text(
                    text = dateFormat.format(date),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (onNewTask != null) {
                NewTaskButton(onClick = onNewTask)
            }
            SettingsButton(onClick = onOpenSettings)
        }
    }
}
