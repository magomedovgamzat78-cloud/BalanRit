package com.balanrit.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.balanrit.BalanRitApp
import com.balanrit.data.Habit
import com.balanrit.logic.Stats
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TodayViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = (app as BalanRitApp).repository

    data class UiState(
        val loading: Boolean = true,
        val habits: List<Habit> = emptyList(),
        val done: Set<Long> = emptySet(),
        val water: Int = 0,
        val goal: Int = 2000,
        val name: String = "",
        val avatar: String = "",
        val streak: Int = 0,
        val today: LocalDate = LocalDate.now()
    ) {
        val percent: Int get() = Stats.percent(done.size, habits.size)
        val daysDone: Int get() = done.size
        val waterPercent: Int get() = Stats.percent(water, goal)
    }

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            val today = LocalDate.now()
            val habits = repo.habitsFor(today)
            val done = repo.doneOn(today)
            val logs = repo.logs(today.minusDays(365), today)
            val streak = Stats.streak(logs.keys, today)
            _state.value = UiState(
                loading = false,
                habits = habits,
                done = done,
                water = repo.water(today),
                goal = repo.prefs.waterGoal,
                name = repo.prefs.name,
                avatar = repo.prefs.avatarPath,
                streak = streak,
                today = today
            )
        }
    }

    fun toggle(habitId: Long) {
        viewModelScope.launch {
            repo.toggle(habitId, LocalDate.now())
            refresh()
        }
    }

    fun addWater(delta: Int) {
        viewModelScope.launch {
            val today = LocalDate.now()
            repo.setWater(today, repo.water(today) + delta)
            _state.value = _state.value.copy(water = repo.water(today), goal = repo.prefs.waterGoal)
        }
    }
}
