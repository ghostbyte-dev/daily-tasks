package com.daniebeler.dailytasks.ui.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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

@Composable
fun TodayHeader(onNavigate: () -> Unit, modifier: Modifier = Modifier) {
    DayHeader(
        title = stringResource(Res.string.today),
        date = today(),
        navLabel = "Plan tomorrow",
        navForward = true,
        onNavigate = onNavigate,
        modifier = modifier
    )
}

@Composable
fun TomorrowHeader(onNavigate: () -> Unit, modifier: Modifier = Modifier) {
    DayHeader(
        title = stringResource(Res.string.tomorrow),
        date = tomorrow(),
        navLabel = "Today",
        navForward = false,
        onNavigate = onNavigate,
        modifier = modifier
    )
}

@Composable
private fun DayHeader(
    title: String,
    date: LocalDate,
    navLabel: String,
    navForward: Boolean,
    onNavigate: () -> Unit,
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
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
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

        TextButton(onClick = onNavigate) {
            if (!navForward) {
                Icon(
                    Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = null,
                    modifier = Modifier.size(ButtonDefaults.IconSize)
                )
                Spacer(Modifier.size(ButtonDefaults.IconSpacing))
            }
            Text(navLabel, style = MaterialTheme.typography.labelLarge)
            if (navForward) {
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