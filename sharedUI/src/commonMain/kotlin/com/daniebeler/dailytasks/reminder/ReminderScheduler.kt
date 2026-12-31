package com.daniebeler.dailytasks.reminder

/** Schedules the evening reminder to plan the next day. */
interface ReminderScheduler {
    /** Call when the settings of the reminder, or the language, have changed. */
    fun update()
}
