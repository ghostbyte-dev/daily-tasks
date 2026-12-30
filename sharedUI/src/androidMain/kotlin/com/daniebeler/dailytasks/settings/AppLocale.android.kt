package com.daniebeler.dailytasks.settings

import android.content.res.Configuration
import android.content.res.Resources
import android.os.LocaleList
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

@Composable
internal actual fun rememberLanguageApplier(): (AppLanguage) -> Unit {
    val resources = LocalContext.current.resources
    return remember(resources) { { language -> applyLanguage(resources, language) } }
}

/** Makes the string resources use [language], also outside of the app's UI. */
internal fun setDefaultLocales(language: AppLanguage): LocaleList {
    // The system resources aren't affected by the override below
    val locales = language.tag?.let { LocaleList.forLanguageTags(it) }
        ?: Resources.getSystem().configuration.locales
    LocaleList.setDefault(locales)
    return locales
}

private fun applyLanguage(resources: Resources, language: AppLanguage) {
    val locales = setDefaultLocales(language)

    // For texts that come from Android resources, such as those of the Material components
    val configuration = Configuration(resources.configuration).apply { setLocales(locales) }
    @Suppress("DEPRECATION")
    resources.updateConfiguration(configuration, resources.displayMetrics)
}
