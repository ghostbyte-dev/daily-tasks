package com.daniebeler.dailytasks

import androidx.compose.ui.window.ComposeUIViewController
import com.daniebeler.dailytasks.di.IosAppGraph
import dev.zacsweers.metro.createGraph
import platform.UIKit.UIViewController

// One graph per process, so there is only ever one database instance
private val appGraph: IosAppGraph by lazy { createGraph<IosAppGraph>() }

/** [reloadWidgets] is called whenever something changes that the widget shows. */
fun MainViewController(reloadWidgets: () -> Unit): UIViewController {
    appGraph.widgetUpdater.start(reloadWidgets)
    return ComposeUIViewController {
        App(appGraph.metroViewModelFactory)
    }
}
