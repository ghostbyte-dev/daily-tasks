package com.daniebeler.dailytasks.ui.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.daniebeler.dailytasks.resources.Res
import com.daniebeler.dailytasks.resources.back
import com.daniebeler.dailytasks.resources.colors
import com.daniebeler.dailytasks.resources.colors_material
import com.daniebeler.dailytasks.resources.colors_neutral
import com.daniebeler.dailytasks.resources.colors_pink
import com.daniebeler.dailytasks.resources.language
import com.daniebeler.dailytasks.resources.settings
import com.daniebeler.dailytasks.resources.system_default
import com.daniebeler.dailytasks.resources.theme
import com.daniebeler.dailytasks.resources.theme_dark
import com.daniebeler.dailytasks.resources.theme_light
import com.daniebeler.dailytasks.settings.AppColors
import com.daniebeler.dailytasks.settings.AppLanguage
import com.daniebeler.dailytasks.settings.ThemeMode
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
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.settings)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(Res.string.back)
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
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

            ChoiceSetting(
                title = stringResource(Res.string.colors),
                options = AppColors.entries,
                selected = colors,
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
        }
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
