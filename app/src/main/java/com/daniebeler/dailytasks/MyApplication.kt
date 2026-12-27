package com.daniebeler.dailytasks

import android.app.Application
import androidx.work.Configuration
import com.daniebeler.dailytasks.di.AppGraph
import dev.zacsweers.metro.createGraphFactory
import dev.zacsweers.metrox.android.MetroAppComponentProviders
import dev.zacsweers.metrox.android.MetroApplication


class MyApplication : Application(), MetroApplication, Configuration.Provider {

    private val appGraph: AppGraph by lazy {
        createGraphFactory<AppGraph.Factory>().create(this)
    }

    override val appComponentProviders: MetroAppComponentProviders
        get() = appGraph

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().build()
}
