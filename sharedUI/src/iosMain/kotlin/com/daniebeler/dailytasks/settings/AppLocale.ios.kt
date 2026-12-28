package com.daniebeler.dailytasks.settings

import androidx.compose.runtime.Composable
import platform.Foundation.NSUserDefaults

private const val KEY_APPLE_LANGUAGES = "AppleLanguages"
private const val KEY_LANGUAGE_OVERRIDDEN = "language_overridden"

@Composable
internal actual fun rememberLanguageApplier(): (AppLanguage) -> Unit = ::applyLanguage

private fun applyLanguage(language: AppLanguage) {
    val defaults = NSUserDefaults.standardUserDefaults
    if (language.tag != null) {
        defaults.setObject(listOf(language.tag), forKey = KEY_APPLE_LANGUAGES)
        defaults.setBool(true, forKey = KEY_LANGUAGE_OVERRIDDEN)
    } else if (defaults.boolForKey(KEY_LANGUAGE_OVERRIDDEN)) {
        // Only undo our own override: iOS stores the language picked for this app in the
        // Settings app under the same key
        defaults.removeObjectForKey(KEY_APPLE_LANGUAGES)
        defaults.removeObjectForKey(KEY_LANGUAGE_OVERRIDDEN)
    }
}
