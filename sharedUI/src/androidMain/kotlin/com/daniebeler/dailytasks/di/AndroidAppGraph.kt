package com.daniebeler.dailytasks.di

import android.content.Context
import androidx.room.Room
import com.daniebeler.dailytasks.db.AppDatabase
import com.daniebeler.dailytasks.reminder.AndroidReminderScheduler
import com.daniebeler.dailytasks.utils.DB_NAME
import com.daniebeler.dailytasks.widget.WidgetUpdater
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metrox.android.MetroAppComponentProviders
import dev.zacsweers.metrox.viewmodel.ViewModelGraph

@DependencyGraph(AppScope::class)
interface AndroidAppGraph : MetroAppComponentProviders, ViewModelGraph {

    val widgetUpdater: WidgetUpdater
    val reminderScheduler: AndroidReminderScheduler

    /** [context] must be the application context, as it lives as long as the graph. */
    @DependencyGraph.Factory
    fun interface Factory {
        fun create(@Provides context: Context): AndroidAppGraph
    }

    @SingleIn(AppScope::class)
    @Provides
    fun provideAppDatabase(context: Context): AppDatabase =
        Room.databaseBuilder<AppDatabase>(context, DB_NAME).build()
}
