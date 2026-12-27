package com.daniebeler.dailytasks.di

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.daniebeler.dailytasks.db.AppDatabase
import com.daniebeler.dailytasks.utils.DB_NAME
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metrox.viewmodel.ViewModelGraph
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

@DependencyGraph(AppScope::class)
interface IosAppGraph : ViewModelGraph {

    @SingleIn(AppScope::class)
    @Provides
    fun provideAppDatabase(): AppDatabase =
        Room.databaseBuilder<AppDatabase>(name = "${applicationSupportPath()}/$DB_NAME")
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
}

@OptIn(ExperimentalForeignApi::class)
private fun applicationSupportPath(): String {
    val directory = NSFileManager.defaultManager.URLForDirectory(
        directory = NSApplicationSupportDirectory,
        inDomain = NSUserDomainMask,
        appropriateForURL = null,
        create = true, // iOS doesn't create this directory by itself
        error = null
    )
    return requireNotNull(directory?.path) { "Application Support directory is not available" }
}
