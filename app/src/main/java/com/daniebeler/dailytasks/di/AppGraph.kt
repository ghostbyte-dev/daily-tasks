package com.daniebeler.dailytasks.di

import android.content.Context
import androidx.room.Room
import com.daniebeler.dailytasks.db.AppDatabase
import com.daniebeler.dailytasks.db.MIGRATION_2_3
import com.daniebeler.dailytasks.db.MIGRATION_3_4
import com.daniebeler.dailytasks.db.RoutineDao
import com.daniebeler.dailytasks.db.TaskDao
import com.daniebeler.dailytasks.utils.DB_NAME
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metrox.android.MetroAppComponentProviders
import dev.zacsweers.metrox.viewmodel.ViewModelGraph

@DependencyGraph(AppScope::class)
interface AppGraph : MetroAppComponentProviders, ViewModelGraph {

    /** [context] must be the application context, as it lives as long as the graph. */
    @DependencyGraph.Factory
    fun interface Factory {
        fun create(@Provides context: Context): AppGraph
    }

    @SingleIn(AppScope::class)
    @Provides
    fun provideAppDatabase(context: Context): AppDatabase =
        Room.databaseBuilder(
            context, AppDatabase::class.java, DB_NAME
        ).addMigrations(MIGRATION_2_3, MIGRATION_3_4).build()

    @Provides
    fun provideTaskDao(db: AppDatabase): TaskDao = db.taskDao()

    @Provides
    fun provideRoutineDao(db: AppDatabase): RoutineDao = db.routineDao()
}
