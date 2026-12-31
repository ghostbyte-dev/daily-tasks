package com.daniebeler.dailytasks.settings

/** [tag] is the language tag, or null to follow the system. */
enum class AppLanguage(val tag: String?) {
    SYSTEM(null),
    ENGLISH("en"),
    GERMAN("de")
}
