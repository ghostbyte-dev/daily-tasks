package com.daniebeler.dailytasks.ui.composables

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.daniebeler.dailytasks.resources.Res
import com.daniebeler.dailytasks.resources.how_it_works
import com.daniebeler.dailytasks.resources.how_it_works_about
import com.daniebeler.dailytasks.resources.how_it_works_focus_text
import com.daniebeler.dailytasks.resources.how_it_works_focus_title
import com.daniebeler.dailytasks.resources.how_it_works_learn_more
import com.daniebeler.dailytasks.resources.how_it_works_move_text
import com.daniebeler.dailytasks.resources.how_it_works_move_title
import com.daniebeler.dailytasks.resources.how_it_works_order_text
import com.daniebeler.dailytasks.resources.how_it_works_order_title
import com.daniebeler.dailytasks.resources.how_it_works_plan_text
import com.daniebeler.dailytasks.resources.how_it_works_plan_title
import com.daniebeler.dailytasks.resources.how_it_works_setting_description
import com.daniebeler.dailytasks.utils.IVY_LEE_BLOG_POST_URL
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

private val steps = listOf(
    Res.string.how_it_works_plan_title to Res.string.how_it_works_plan_text,
    Res.string.how_it_works_order_title to Res.string.how_it_works_order_text,
    Res.string.how_it_works_focus_title to Res.string.how_it_works_focus_text,
    Res.string.how_it_works_move_title to Res.string.how_it_works_move_text
)

/** Row in the settings that opens the [HowItWorksSheet]. */
@Composable
fun HowItWorksSetting(onClick: () -> Unit) {
    OutlinedPanel {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClick = onClick)
                .padding(20.dp)
        ) {
            Text(
                text = stringResource(Res.string.how_it_works),
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = stringResource(Res.string.how_it_works_setting_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/** Shown to new users on the empty pages. Opens the [HowItWorksSheet]. */
@Composable
fun HowItWorksLink(onClick: () -> Unit) {
    TextButton(onClick = onClick) {
        Text(stringResource(Res.string.how_it_works))
    }
}

/** Explains the method behind the app. Has to be placed on top of the page. */
@Composable
fun HowItWorksSheet(onDismiss: () -> Unit) {
    val scope = rememberCoroutineScope()
    val uriHandler = LocalUriHandler.current
    var visible by remember { mutableStateOf(false) }
    var closing by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { visible = true }

    // Animates out first, then removes the sheet from the composition
    fun close() {
        if (closing) return
        closing = true
        visible = false
        scope.launch { delay(SHEET_EXIT_MILLIS.toLong()) }.invokeOnCompletion { onDismiss() }
    }

    SlidingSheet(visible = visible, onClose = { close() }) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text(
                text = stringResource(Res.string.how_it_works),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.semantics { heading() }
            )

            steps.forEachIndexed { index, (title, text) ->
                Row(
                    modifier = Modifier.semantics(mergeDescendants = true) {},
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "${index + 1}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        // The digits differ in width, but the texts should line up
                        modifier = Modifier.widthIn(min = 12.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(title),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = stringResource(text),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Text(
                text = stringResource(Res.string.how_it_works_about),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            PillButton(
                onClick = {
                    try {
                        uriHandler.openUri(IVY_LEE_BLOG_POST_URL)
                    } catch (_: IllegalArgumentException) {
                        // Android throws this if there is no browser
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(Res.string.how_it_works_learn_more),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}
