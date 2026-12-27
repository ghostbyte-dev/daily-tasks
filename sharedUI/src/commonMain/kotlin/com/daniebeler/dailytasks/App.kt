package com.daniebeler.dailytasks

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import com.daniebeler.dailytasks.ui.composables.MyMainScreen
import com.daniebeler.dailytasks.ui.theme.DailyTasksTheme
import dev.zacsweers.metrox.viewmodel.LocalMetroViewModelFactory
import dev.zacsweers.metrox.viewmodel.MetroViewModelFactory

@Composable
fun App(viewModelFactory: MetroViewModelFactory) {
    CompositionLocalProvider(LocalMetroViewModelFactory provides viewModelFactory) {
        DailyTasksTheme {
            MyMainScreen()
        }
    }
}
