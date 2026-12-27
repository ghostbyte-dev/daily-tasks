package com.daniebeler.dailytasks

import androidx.compose.ui.window.ComposeUIViewController
import com.daniebeler.dailytasks.di.IosAppGraph
import dev.zacsweers.metro.createGraph
import platform.UIKit.UIViewController

// One graph per process, so there is only ever one database instance
private val appGraph: IosAppGraph by lazy { createGraph<IosAppGraph>() }

fun MainViewController(): UIViewController = ComposeUIViewController {
    App(appGraph.metroViewModelFactory)
}
