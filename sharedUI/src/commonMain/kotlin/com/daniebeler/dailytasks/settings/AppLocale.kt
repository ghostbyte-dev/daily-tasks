package com.daniebeler.dailytasks.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf

private val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.SYSTEM }

/** Shows the string resources in [content] in the given [language]. */
@Composable
fun AppLocale(language: AppLanguage, content: @Composable () -> Unit) {
    val applyLanguage = rememberLanguageApplier()
    // Has to happen during composition, before the content looks up its strings
    remember(language, applyLanguage) { applyLanguage(language) }

    // The resources read the platform locale, which Compose doesn't observe. Changing a static
    // composition local recomposes all of the content without losing its state.
    CompositionLocalProvider(LocalAppLanguage provides language, content = content)
}

/** Returns a function that sets the locale of the app. */
@Composable
internal expect fun rememberLanguageApplier(): (AppLanguage) -> Unit
