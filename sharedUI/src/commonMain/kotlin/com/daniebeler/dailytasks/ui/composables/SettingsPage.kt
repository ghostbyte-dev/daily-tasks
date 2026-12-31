package com.daniebeler.dailytasks.ui.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.daniebeler.dailytasks.resources.Res
import com.daniebeler.dailytasks.resources.colors
import com.daniebeler.dailytasks.resources.colors_material
import com.daniebeler.dailytasks.resources.colors_neutral
import com.daniebeler.dailytasks.resources.colors_pink
import com.daniebeler.dailytasks.resources.language
import com.daniebeler.dailytasks.resources.system_default
import com.daniebeler.dailytasks.resources.theme
import com.daniebeler.dailytasks.resources.theme_dark
import com.daniebeler.dailytasks.resources.theme_light
import com.daniebeler.dailytasks.settings.AppColors
import com.daniebeler.dailytasks.settings.AppLanguage
import com.daniebeler.dailytasks.settings.ThemeMode
import com.daniebeler.dailytasks.ui.theme.dynamicColorScheme
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsPage(
    themeMode: ThemeMode,
    onSelectThemeMode: (ThemeMode) -> Unit,
    colors: AppColors,
    onSelectColors: (AppColors) -> Unit,
    language: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    isReminderEnabled: Boolean,
    onEnableReminder: (Boolean) -> Unit,
    reminderTime: LocalTime,
    onSelectReminderTime: (LocalTime) -> Unit,
    onBack: () -> Unit
) {
    var showHowItWorks by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        // Screen readers shouldn't reach the page behind the open sheet
        modifier = if (showHowItWorks) Modifier.clearAndSetSemantics {} else Modifier,
        // The page draws behind the status and navigation bar itself
        contentWindowInsets = ScaffoldDefaults.contentWindowInsets
            .only(WindowInsetsSides.Horizontal)
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(top = headerHeight())
                    .navigationBarsPadding()
                    .padding(start = 20.dp, end = 20.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                HowItWorksSetting(onClick = { showHowItWorks = true })

                ChoiceSetting(
                    title = stringResource(Res.string.theme),
                    options = ThemeMode.entries,
                    selected = themeMode,
                    label = { mode ->
                        when (mode) {
                            ThemeMode.SYSTEM -> stringResource(Res.string.system_default)
                            ThemeMode.LIGHT -> stringResource(Res.string.theme_light)
                            ThemeMode.DARK -> stringResource(Res.string.theme_dark)
                        }
                    },
                    onSelect = onSelectThemeMode
                )

                // Without dynamic colors, Material would be the same as Neutral
                val hasDynamicColors = dynamicColorScheme(darkTheme = false) != null
                ChoiceSetting(
                    title = stringResource(Res.string.colors),
                    options = if (hasDynamicColors) AppColors.entries
                    else AppColors.entries - AppColors.MATERIAL,
                    selected = if (!hasDynamicColors && colors == AppColors.MATERIAL) {
                        AppColors.NEUTRAL
                    } else colors,
                    label = { option ->
                        when (option) {
                            AppColors.MATERIAL -> stringResource(Res.string.colors_material)
                            AppColors.NEUTRAL -> stringResource(Res.string.colors_neutral)
                            AppColors.PINK -> stringResource(Res.string.colors_pink)
                        }
                    },
                    onSelect = onSelectColors
                )

                ChoiceSetting(
                    title = stringResource(Res.string.language),
                    options = AppLanguage.entries,
                    selected = language,
                    label = { option ->
                        when (option) {
                            AppLanguage.SYSTEM -> stringResource(Res.string.system_default)
                            // Always in their own language, so they can be found from any other
                            AppLanguage.ENGLISH -> "English"
                            AppLanguage.GERMAN -> "Deutsch"
                        }
                    },
                    onSelect = onSelectLanguage
                )

                ReminderSetting(
                    enabled = isReminderEnabled,
                    onEnabledChange = onEnableReminder,
                    time = reminderTime,
                    onTimeChange = onSelectReminderTime
                )

                WidgetSetting()

                // Keeps the version at the bottom of the screen if there is space left
                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = "v${appVersionName()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }

            SettingsHeader(onBack = onBack)
        }
    }

    if (showHowItWorks) {
        HowItWorksSheet(onDismiss = { showHowItWorks = false })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> ChoiceSetting(
    title: String,
    options: List<T>,
    selected: T,
    label: @Composable (T) -> String,
    onSelect: (T) -> Unit
) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium
        )

        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        ) {
            options.forEachIndexed { index, option ->
                SegmentedButton(
                    selected = option == selected,
                    onClick = { onSelect(option) },
                    shape = SegmentedButtonDefaults.itemShape(index, options.size),
                    // No check mark, so that the options fit next to each other
                    icon = {}
                ) {
                    Text(label(option), maxLines = 1)
                }
            }
        }
    }
}
