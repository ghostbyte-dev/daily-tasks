package com.daniebeler.dailytasks.di

import com.daniebeler.dailytasks.db.AppDatabase
import com.daniebeler.dailytasks.db.RoutineDao
import com.daniebeler.dailytasks.db.TaskDao
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides

/** Shared by all platform graphs. The platform graph has to provide the [AppDatabase]. */
@BindingContainer
@ContributesTo(AppScope::class)
object DatabaseBindings {

    @Provides
    fun provideTaskDao(db: AppDatabase): TaskDao = db.taskDao()

    @Provides
    fun provideRoutineDao(db: AppDatabase): RoutineDao = db.routineDao()
}
