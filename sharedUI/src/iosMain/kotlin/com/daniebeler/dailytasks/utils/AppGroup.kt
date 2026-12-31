package com.daniebeler.dailytasks.utils

import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

/** Shared with the widget. Also in the entitlements of both targets and in TaskStore.swift. */
internal const val APP_GROUP = "group.com.daniebeler.dailytasks"

/** Path of the database in the app group, so that the widget can open it as well. */
@OptIn(ExperimentalForeignApi::class)
internal fun databasePath(): String {
    val fileManager = NSFileManager.defaultManager
    val directory = fileManager.containerURLForSecurityApplicationGroupIdentifier(APP_GROUP)
        // The app was signed without the app group. It works, but the widget stays empty
        ?: fileManager.URLForDirectory(
            directory = NSApplicationSupportDirectory,
            inDomain = NSUserDomainMask,
            appropriateForURL = null,
            create = true, // iOS doesn't create this directory by itself
            error = null
        )
    return requireNotNull(directory?.path) { "No directory for the database" } + "/$DB_NAME"
}
