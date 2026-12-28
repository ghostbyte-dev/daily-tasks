package com.daniebeler.dailytasks.settings

/** Small persistent key-value store. Reads are synchronous, so settings apply from the first frame. */
interface SettingsStore {
    fun getString(key: String): String?
    fun putString(key: String, value: String)
}
