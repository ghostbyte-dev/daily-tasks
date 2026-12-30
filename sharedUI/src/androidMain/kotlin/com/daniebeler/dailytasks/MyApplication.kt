package com.daniebeler.dailytasks

import android.app.Application
import com.daniebeler.dailytasks.di.AndroidAppGraph
import com.daniebeler.dailytasks.reminder.AndroidReminderScheduler
import com.daniebeler.dailytasks.widget.WidgetUpdater
import dev.zacsweers.metro.createGraphFactory
import dev.zacsweers.metrox.android.MetroAppComponentProviders
import dev.zacsweers.metrox.android.MetroApplication


class MyApplication : Application(), MetroApplication {

    private val appGraph: AndroidAppGraph by lazy {
        createGraphFactory<AndroidAppGraph.Factory>().create(this)
    }

    override val appComponentProviders: MetroAppComponentProviders
        get() = appGraph

    val widgetUpdater: WidgetUpdater
        get() = appGraph.widgetUpdater

    val reminderScheduler: AndroidReminderScheduler
        get() = appGraph.reminderScheduler

    override fun onCreate() {
        super.onCreate()
        widgetUpdater.start()
        reminderScheduler.scheduleIfMissing()
    }
}
