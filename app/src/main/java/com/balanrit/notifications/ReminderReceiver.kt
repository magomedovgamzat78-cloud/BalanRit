package com.balanrit.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.balanrit.BalanRitApp
import com.balanrit.logic.Validation
import java.time.LocalDate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getLongExtra(ReminderScheduler.EXTRA_HABIT_ID, 0)
        if (id == 0L) return
        val app = context.applicationContext as BalanRitApp
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val habit = app.repository.habit(id) ?: return@launch
                Notifications.show(
                    context,
                    habit.id,
                    habit.name,
                    "Пора выполнить привычку · ${Validation.formatTime(habit.timeMinutes)}",
                    intent.getBooleanExtra(ReminderScheduler.EXTRA_SNOOZED, false)
                )
                if (!intent.getBooleanExtra(ReminderScheduler.EXTRA_SNOOZED, false)) {
                    app.scheduler.schedule(habit)
                }
            } finally {
                pending.finish()
            }
        }
    }
}
