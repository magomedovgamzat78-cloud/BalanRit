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

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val app = context.applicationContext as BalanRitApp
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                app.scheduler.scheduleAll(app.repository.habits())
            } finally {
                pending.finish()
            }
        }
    }
}
