package com.daniebeler.dailytasks.settings

import android.content.Context
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

internal const val SETTINGS_PREFERENCES = "settings"

@Inject
@ContributesBinding(AppScope::class)
class AndroidSettingsStore(context: Context) : SettingsStore {

    private val preferences = context.getSharedPreferences(SETTINGS_PREFERENCES, Context.MODE_PRIVATE)

    override fun getString(key: String): String? = preferences.getString(key, null)

    override fun putString(key: String, value: String) {
        preferences.edit().putString(key, value).apply()
    }
}
