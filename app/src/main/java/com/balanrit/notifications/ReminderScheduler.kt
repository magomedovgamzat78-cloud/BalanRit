package com.balanrit.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.balanrit.data.Habit
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

class ReminderScheduler(private val context: Context) {

    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    fun scheduleAll(habits: List<Habit>) {
        habits.filter { it.hasReminder }.forEach { schedule(it) }
    }

    fun schedule(habit: Habit, offsetMinutes: Int = 0) {
        habit.timeMinutes ?: return
        val next = nextTrigger(habit, LocalDateTime.now(), offsetMinutes) ?: return
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_REMIND
            putExtra(EXTRA_HABIT_ID, habit.id)
            putExtra(EXTRA_SNOOZED, offsetMinutes > 0)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode(habit.id, offsetMinutes > 0),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val millis = next.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        if (canScheduleExact()) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pi)
        } else {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pi)
        }
    }

    fun cancel(habitId: Long) {
        listOf(0, ACTION_SNOOZE_MINUTES).forEach { offset ->
            val intent = Intent(context, ReminderReceiver::class.java).apply {
                action = ACTION_REMIND
                putExtra(EXTRA_HABIT_ID, habitId)
            }
            val pi = PendingIntent.getBroadcast(
                context,
                requestCode(habitId, offset > 0),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager.cancel(pi)
        }
    }

    fun canScheduleExact(): Boolean = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) alarmManager.canScheduleExactAlarms() else true

    /** Next trigger for the selected weekdays. */
    fun nextTrigger(habit: Habit, now: LocalDateTime, offsetMinutes: Int = 0): LocalDateTime? {
        val time = habit.timeMinutes ?: return null
        if (offsetMinutes > 0) return now.plusMinutes(offsetMinutes.toLong())
        repeat(8) { offset ->
            val date = LocalDate.now().plusDays(offset.toLong())
            if (!habit.isActiveOn(date)) return@repeat
            val candidate = date.atStartOfDay().plusMinutes(time.toLong())
            if (candidate.isAfter(now)) return candidate
        }
        return null
    }

    private fun requestCode(id: Long, snooze: Boolean): Int = (id.toInt() * 2 + if (snooze) 1 else 0)

    companion object {
        const val ACTION_REMIND = "com.balanrit.REMIND"
        const val EXTRA_HABIT_ID = "habit_id"
        const val EXTRA_SNOOZED = "snoozed"
        const val ACTION_SNOOZE_MINUTES = 15
    }
}
