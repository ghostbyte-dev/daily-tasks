package com.daniebeler.dailytasks.ui.composables

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.unit.dp
import com.daniebeler.dailytasks.resources.Res
import com.daniebeler.dailytasks.resources.day_names
import com.daniebeler.dailytasks.resources.month_names
import com.daniebeler.dailytasks.resources.settings
import com.daniebeler.dailytasks.resources.today
import com.daniebeler.dailytasks.resources.tomorrow
import com.daniebeler.dailytasks.utils.today
import com.daniebeler.dailytasks.utils.tomorrow
import kotlinx.datetime.LocalDate
import kotlinx.datetime.format.DayOfWeekNames
import kotlinx.datetime.format.MonthNames
import kotlinx.datetime.format.Padding
import kotlinx.datetime.format.char

@Composable
fun TodayHeader(onOpenSettings: () -> Unit, modifier: Modifier = Modifier) {
    DayHeader(
        title = stringResource(Res.string.today),
        date = today(),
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
    modifier: Modifier = Modifier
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

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge
            )

            Text(
                text = dateFormat.format(date),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        IconButton(onClick = onOpenSettings) {
            Icon(
                Icons.Rounded.Settings,
                contentDescription = stringResource(Res.string.settings)
            )
        }
    }
}
