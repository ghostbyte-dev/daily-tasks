package com.daniebeler.dailytasks.reminder

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Tells the UI that the reminder was tapped, so that it opens the page for tomorrow. */
@Inject
@SingleIn(AppScope::class)
class ReminderTaps {
    private val _pending = MutableStateFlow(false)
    val pending: StateFlow<Boolean> = _pending.asStateFlow()

    fun onTap() {
        _pending.value = true
    }

    fun onHandled() {
        _pending.value = false
    }
}
