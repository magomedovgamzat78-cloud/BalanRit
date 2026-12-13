package com.balanrit.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.balanrit.BalanRitApp
import com.balanrit.data.Habit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HabitsViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = (app as BalanRitApp).repository
    private val scheduler = (app as BalanRitApp).scheduler

    enum class Filter { ALL, WITH_REMINDER }

    data class UiState(
        val habits: List<Habit> = emptyList(),
        val query: String = "",
        val filter: Filter = Filter.ALL,
        val done: Set<Long> = emptySet()
    ) {
        val visible: List<Habit>
            get() = habits.filter { habit ->
                (filter == Filter.ALL || habit.hasReminder) &&
                    (query.isBlank() || habit.name.contains(query, ignoreCase = true))
            }
    }

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                habits = repo.habits(),
                done = repo.doneOn(java.time.LocalDate.now())
            )
        }
    }

    fun toggle(id: Long) {
        viewModelScope.launch {
            repo.toggle(id, java.time.LocalDate.now())
            refresh()
        }
    }

    fun search(query: String) {
        _state.value = _state.value.copy(query = query)
    }

    fun filter(filter: Filter) {
        _state.value = _state.value.copy(filter = filter)
    }

    fun delete(habit: Habit) {
        viewModelScope.launch {
            repo.delete(habit.id)
            scheduler.cancel(habit.id)
            refresh()
        }
    }
}
