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

class ReminderActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getLongExtra(Notifications.EXTRA_HABIT_ID, 0)
        if (id == 0L) return
        val app = context.applicationContext as BalanRitApp
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                when (intent.action) {
                    Notifications.ACTION_DONE -> {
                        app.repository.setDone(id, LocalDate.now(), true)
                        Notifications.cancel(context, id)
                    }

                    Notifications.ACTION_SNOOZE -> {
                        app.repository.habit(id)?.let { app.scheduler.schedule(it, 15) }
                        Notifications.cancel(context, id)
                    }
                }
            } finally {
                pending.finish()
            }
        }
    }
}
