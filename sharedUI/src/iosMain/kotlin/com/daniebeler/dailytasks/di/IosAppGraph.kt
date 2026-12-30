package com.daniebeler.dailytasks.di

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.daniebeler.dailytasks.db.AppDatabase
import com.daniebeler.dailytasks.reminder.IosReminderScheduler
import com.daniebeler.dailytasks.reminder.ReminderDelegate
import com.daniebeler.dailytasks.reminder.ReminderTaps
import com.daniebeler.dailytasks.utils.databasePath
import com.daniebeler.dailytasks.widget.WidgetUpdater
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metrox.viewmodel.ViewModelGraph
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

@DependencyGraph(AppScope::class)
interface IosAppGraph : ViewModelGraph {

    val widgetUpdater: WidgetUpdater
    val reminderScheduler: IosReminderScheduler
    val reminderDelegate: ReminderDelegate
    val reminderTaps: ReminderTaps

    @SingleIn(AppScope::class)
    @Provides
    fun provideAppDatabase(): AppDatabase =
        Room.databaseBuilder<AppDatabase>(name = databasePath())
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
}
