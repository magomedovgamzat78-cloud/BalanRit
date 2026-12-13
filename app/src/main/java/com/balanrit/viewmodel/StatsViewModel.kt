package com.balanrit.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.balanrit.BalanRitApp
import com.balanrit.logic.Stats
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class StatsViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = (app as BalanRitApp).repository

    data class UiState(
        val loading: Boolean = true,
        val week: List<Stats.DayPercent> = emptyList(),
        val streak: Int = 0,
        val waterWeek: Int = 0,
        val waterGoalWeek: Int = 0,
        val bestName: String? = null,
        val bestDays: Int = 0,
        val doneTotal: Int = 0,
        val plannedTotal: Int = 0
    ) {
        val weekPercent: Int get() = Stats.percent(doneTotal, plannedTotal)
    }

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            val today = LocalDate.now()
            val habits = repo.habits()
            val logs = repo.logs(today.minusDays(27), today)
            val week = Stats.week(habits, logs, today)
            val water = repo.waterDays(today.minusDays(6), today)
            val best = Stats.bestHabit(habits, logs)
            _state.value = UiState(
                loading = false,
                week = week,
                streak = Stats.streak(logs.keys, today),
                waterWeek = Stats.waterTotal(water, today),
                waterGoalWeek = repo.prefs.waterGoal * 7,
                bestName = best?.first?.name,
                bestDays = best?.second ?: 0,
                doneTotal = week.sumOf { it.done },
                plannedTotal = week.sumOf { it.total }
            )
        }
    }
}
