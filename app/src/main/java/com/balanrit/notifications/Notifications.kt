package com.balanrit.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.balanrit.MainActivity
import com.balanrit.R
import com.balanrit.data.Prefs

object Notifications {

    const val CHANNEL_LOUD = "balanrit_reminders"
    const val CHANNEL_SILENT = "balanrit_reminders_silent"
    const val ACTION_DONE = "com.balanrit.ACTION_DONE"
    const val ACTION_SNOOZE = "com.balanrit.ACTION_SNOOZE"
    const val EXTRA_HABIT_ID = "habit_id"

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java)
        val loud = NotificationChannel(CHANNEL_LOUD, "Напоминания", NotificationManager.IMPORTANCE_HIGH).apply {
            description = "Напоминания о привычках и приёме воды"
            enableVibration(true)
        }
        val silent = NotificationChannel(CHANNEL_SILENT, "Тихие напоминания", NotificationManager.IMPORTANCE_DEFAULT).apply {
            description = "Напоминания без звука"
            enableVibration(false)
            setSound(null, null)
        }
        manager.createNotificationChannels(listOf(loud, silent))
    }

    fun show(
        context: Context,
        habitId: Long,
        title: String,
        text: String,
        snoozed: Boolean = false,
        ignoreQuietHours: Boolean = false
    ) {
        if (!Prefs(context).notificationsEnabled) return
        if (!ignoreQuietHours && Prefs(context).isQuietNow()) return
        val open = PendingIntent.getActivity(
            context,
            habitId.toInt(),
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        fun action(action: String, label: String, code: Int): PendingIntent {
            val intent = Intent(context, ReminderActionReceiver::class.java).apply {
                this.action = action
                putExtra(EXTRA_HABIT_ID, habitId)
            }
            return PendingIntent.getBroadcast(
                context,
                habitId.toInt() * 10 + code,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }
        val channel = if (Prefs(context).vibration) CHANNEL_LOUD else CHANNEL_SILENT
        val notification = NotificationCompat.Builder(context, channel)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(if (snoozed) "$title · повторно" else title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(open)
            .addAction(0, "Выполнено", action(ACTION_DONE, "done", 1))
            .addAction(0, "Отложить 15 мин", action(ACTION_SNOOZE, "snooze", 2))
            .build()
        context.getSystemService(NotificationManager::class.java)
            .notify(habitId.toInt(), notification)
    }

    fun cancel(context: Context, habitId: Long) {
        context.getSystemService(NotificationManager::class.java).cancel(habitId.toInt())
    }
}
