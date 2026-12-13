package com.balanrit.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.balanrit.BalanRitApp
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SettingsViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = (app as BalanRitApp).repository
    private val scheduler = (app as BalanRitApp).scheduler
    private val prefs = repo.prefs

    data class UiState(
        val name: String = "",
        val avatar: String = "",
        val goal: Int = 2000,
        val weight: Int = 70,
        val height: Int = 175,
        val norm: Int = 2100,
        val bmi: Double = 0.0,
        val theme: Int = 0,
        val notifications: Boolean = true,
        val quiet: Boolean = true,
        val vibration: Boolean = true,
        val quietStart: Int = 23 * 60,
        val quietEnd: Int = 7 * 60,
        val exactAlarms: Boolean = true
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        _state.value = UiState(
            name = prefs.name,
            avatar = prefs.avatarPath,
            goal = prefs.waterGoal,
            weight = prefs.weightKg,
            height = prefs.heightCm,
            norm = prefs.waterNorm,
            bmi = com.balanrit.logic.Health.bmi(prefs.weightKg, prefs.heightCm),
            theme = prefs.theme,
            notifications = prefs.notificationsEnabled,
            quiet = prefs.quietHoursEnabled,
            vibration = prefs.vibration,
            quietStart = prefs.quietStart,
            quietEnd = prefs.quietEnd,
            exactAlarms = scheduler.canScheduleExact()
        )
    }

    fun setName(value: String) {
        prefs.name = value
        refresh()
    }

    fun setAvatar(path: String) {
        prefs.avatarPath = path
        refresh()
    }

    fun clearAvatar() {
        prefs.avatarPath = ""
        refresh()
    }

    fun setGoal(value: Int) {
        prefs.waterGoal = value
        refresh()
    }

    fun setWeight(value: Int) {
        prefs.weightKg = value
        refresh()
    }

    fun setHeight(value: Int) {
        prefs.heightCm = value
        refresh()
    }

    fun goalByWeight() {
        prefs.waterGoal = prefs.waterNorm
        refresh()
    }

    fun setTheme(value: Int) {
        prefs.theme = value
        refresh()
    }

    fun setNotifications(value: Boolean) {
        prefs.notificationsEnabled = value
        refresh()
    }

    fun setQuiet(value: Boolean) {
        prefs.quietHoursEnabled = value
        refresh()
    }

    fun setVibration(value: Boolean) {
        prefs.vibration = value
        refresh()
    }

    fun setQuietStart(minutes: Int) {
        prefs.quietStart = minutes
        refresh()
    }

    fun setQuietEnd(minutes: Int) {
        prefs.quietEnd = minutes
        refresh()
    }

    /** Writes a CSV backup to cache and returns it for sharing. */
    suspend fun export(): File = withContext(Dispatchers.IO) {
        val dir = File(getApplication<Application>().cacheDir, "exports").apply { mkdirs() }
        File(dir, "ritual-backup.csv").apply { writeText(repo.exportCsv()) }
    }

    /** Test notification on a real habit so the action buttons work. */
    fun testNotification(context: android.content.Context) {
        viewModelScope.launch {
            val habit = repo.habits().firstOrNull()
            com.balanrit.notifications.Notifications.show(
                context,
                habit?.id ?: 0L,
                "BalanRit",
                "Привет, ${prefs.name.ifBlank { "друг" }}! Уведомления работают.",
                ignoreQuietHours = true
            )
        }
    }

    fun rescheduleAll() {
        viewModelScope.launch {
            val habits = repo.habits()
            scheduler.scheduleAll(habits)
        }
    }
}
