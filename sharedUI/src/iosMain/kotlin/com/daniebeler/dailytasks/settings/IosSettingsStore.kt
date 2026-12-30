package com.daniebeler.dailytasks.settings

import com.daniebeler.dailytasks.utils.APP_GROUP
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import platform.Foundation.NSUserDefaults

@Inject
@ContributesBinding(AppScope::class)
class IosSettingsStore : SettingsStore {

    private val standard = NSUserDefaults.standardUserDefaults

    /** The widget reads the settings from here. */
    private val defaults = NSUserDefaults(suiteName = APP_GROUP)

    // Earlier versions stored the settings in the standard defaults
    override fun getString(key: String): String? =
        defaults.stringForKey(key) ?: standard.stringForKey(key)

    override fun putString(key: String, value: String) {
        defaults.setObject(value, forKey = key)
    }
}
