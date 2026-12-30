package com.daniebeler.dailytasks.utils

import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSURL
import platform.Foundation.NSUserDomainMask

/** Shared with the widget. Also in the entitlements of both targets and in TaskStore.swift. */
internal const val APP_GROUP = "group.com.daniebeler.dailytasks"

/** Path of the database in the app group, so that the widget can open it as well. */
@OptIn(ExperimentalForeignApi::class)
internal fun databasePath(): String {
    val fileManager = NSFileManager.defaultManager
    val applicationSupport = requireNotNull(
        fileManager.URLForDirectory(
            directory = NSApplicationSupportDirectory,
            inDomain = NSUserDomainMask,
            appropriateForURL = null,
            create = true, // iOS doesn't create this directory by itself
            error = null
        )
    ) { "Application Support directory is not available" }
    // Null if the app was signed without the app group
    val group = fileManager.containerURLForSecurityApplicationGroupIdentifier(APP_GROUP)
        ?: return applicationSupport.pathOf(DB_NAME)

    moveDatabase(from = applicationSupport, to = group)
    return group.pathOf(DB_NAME)
}

/** Earlier versions had the database in the app's own directory. */
@OptIn(ExperimentalForeignApi::class)
private fun moveDatabase(from: NSURL, to: NSURL) {
    val fileManager = NSFileManager.defaultManager
    if (fileManager.fileExistsAtPath(to.pathOf(DB_NAME))) return
    // The database itself comes last, so that an interrupted move is continued next time
    listOf("$DB_NAME-wal", "$DB_NAME-shm", DB_NAME).forEach { file ->
        if (fileManager.fileExistsAtPath(from.pathOf(file))) {
            fileManager.moveItemAtPath(from.pathOf(file), toPath = to.pathOf(file), error = null)
        }
    }
}

private fun NSURL.pathOf(file: String): String = "$path/$file"
