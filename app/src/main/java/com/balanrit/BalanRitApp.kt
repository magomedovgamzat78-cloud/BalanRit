package com.balanrit

import android.app.Application
import com.balanrit.data.HabitRepository
import com.balanrit.notifications.Notifications
import com.balanrit.notifications.ReminderScheduler

class BalanRitApp : Application() {

    lateinit var repository: HabitRepository
        private set

    lateinit var scheduler: ReminderScheduler
        private set

    override fun onCreate() {
        super.onCreate()
        repository = HabitRepository(this)
        scheduler = ReminderScheduler(this)
        Notifications.createChannels(this)
    }
}
