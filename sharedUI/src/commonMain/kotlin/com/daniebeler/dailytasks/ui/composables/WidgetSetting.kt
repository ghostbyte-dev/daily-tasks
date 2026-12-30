package com.daniebeler.dailytasks.ui.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.daniebeler.dailytasks.resources.Res
import com.daniebeler.dailytasks.resources.widget
import com.daniebeler.dailytasks.resources.widget_add
import com.daniebeler.dailytasks.resources.widget_manual
import com.daniebeler.dailytasks.resources.widget_setting_description
import com.daniebeler.dailytasks.resources.widget_setting_title
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** Section of the settings to add the home screen widget. Empty on platforms without a widget. */
@Composable
expect fun WidgetSetting()

/** Shows the [instructions] to add the widget by hand if there is no [onAdd]. */
@Composable
internal fun WidgetSettingContent(
    onAdd: (() -> Unit)?,
    instructions: StringResource = Res.string.widget_manual
) {
    Column {
        Text(
            text = stringResource(Res.string.widget),
            style = MaterialTheme.typography.titleMedium
        )

        OutlinedPanel(modifier = Modifier.padding(top = 8.dp)) {
            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(Res.string.widget_setting_title),
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = stringResource(
                            if (onAdd != null) Res.string.widget_setting_description
                            else instructions
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (onAdd != null) {
                    PillButton(onClick = onAdd, prominent = true) {
                        Text(
                            text = stringResource(Res.string.widget_add),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}
