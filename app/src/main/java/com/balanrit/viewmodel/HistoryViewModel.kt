package com.balanrit.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.balanrit.BalanRitApp
import com.balanrit.logic.Stats
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HistoryViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = (app as BalanRitApp).repository
    private val today = LocalDate.now()

    data class UiState(
        val month: YearMonth = YearMonth.now(),
        val days: List<Stats.DayPercent> = emptyList(),
        val done: Int = 0,
        val planned: Int = 0
    ) {
        val percent: Int get() = Stats.percent(done, planned)
    }

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    init {
        load(YearMonth.now())
    }

    fun load(month: YearMonth) {
        viewModelScope.launch {
            val habits = repo.habits()
            val logs = repo.logs(month.atDay(1), month.atEndOfMonth().coerceAtMost(today))
            val days = Stats.month(habits, logs, month, today)
            _state.value = UiState(
                month = month,
                days = days,
                done = days.sumOf { it.done },
                planned = days.sumOf { it.total }
            )
        }
    }

    fun previous() = load(_state.value.month.minusMonths(1))

    fun next() {
        val next = _state.value.month.plusMonths(1)
        if (!next.isAfter(YearMonth.now())) load(next)
    }
}
