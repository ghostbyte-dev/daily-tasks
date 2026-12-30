package com.daniebeler.dailytasks

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.daniebeler.dailytasks.reminder.ReminderTaps
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.android.ActivityKey
import dev.zacsweers.metrox.viewmodel.MetroViewModelFactory

@Inject
@ActivityKey
@ContributesIntoMap(AppScope::class, binding<Activity>())
class MainActivity(
    private val viewModelFactory: MetroViewModelFactory,
    private val reminderTaps: ReminderTaps
) : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Not again when the activity is recreated
        if (savedInstanceState == null) handle(intent)

        enableEdgeToEdge()

        setContent {
            App(viewModelFactory, reminderTaps)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handle(intent)
    }

    private fun handle(intent: Intent) {
        // Opening the app from the recent apps repeats the intent
        val isRepeated = intent.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY != 0
        if (intent.action == ACTION_PLAN_TOMORROW && !isRepeated) reminderTaps.onTap()
    }

    companion object {
        private const val ACTION_PLAN_TOMORROW = "com.daniebeler.dailytasks.PLAN_TOMORROW"

        /** Opens the page for tomorrow, in the activity that is already open if there is one. */
        fun planTomorrowIntent(context: Context): Intent =
            Intent(context, MainActivity::class.java)
                .setAction(ACTION_PLAN_TOMORROW)
                .addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or
                            Intent.FLAG_ACTIVITY_SINGLE_TOP
                )
    }
}
