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

class OnboardingViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = (app as BalanRitApp).repository
    private val scheduler = (app as BalanRitApp).scheduler

    data class UiState(
        val step: Int = 0,
        val name: String = "",
        val weight: Int = 70,
        val goal: Int = 2100,
        val error: String? = null,
        val saving: Boolean = false
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    fun next() {
        _state.value = _state.value.copy(step = (_state.value.step + 1).coerceAtMost(2))
    }

    fun back() {
        _state.value = _state.value.copy(step = (_state.value.step - 1).coerceAtLeast(0))
    }

    fun setName(value: String) {
        _state.value = _state.value.copy(name = value, error = null)
    }

    fun setGoal(value: Int) {
        _state.value = _state.value.copy(goal = value)
    }

    fun setWeight(value: Int) {
        val weight = value.coerceIn(30, 250)
        _state.value = _state.value.copy(weight = weight, goal = com.balanrit.logic.Health.waterNormMl(weight))
    }

    fun finish(onDone: () -> Unit) {
        val s = _state.value
        if (s.name.isBlank()) {
            _state.value = s.copy(error = "Как к тебе обращаться?")
            return
        }
        _state.value = s.copy(saving = true)
        viewModelScope.launch {
            repo.prefs.name = s.name
            repo.prefs.weightKg = s.weight
            repo.prefs.waterGoal = s.goal
            if (repo.habits().isEmpty()) addDemoHabits()
            repo.prefs.onboardingDone = true
            scheduler.scheduleAll(repo.habits())
            _state.value = _state.value.copy(saving = false)
            onDone()
        }
    }

    private suspend fun addDemoHabits() {
        val demo = listOf(
            Habit(name = "Зарядка", icon = "fitness", color = 0xFF6F8F6B, timeMinutes = 7 * 60 + 30),
            Habit(name = "Стакан воды", icon = "water", color = 0xFF7C9CBF, timeMinutes = 9 * 60),
            Habit(name = "Витамин D", icon = "pill", color = 0xFFE3B476, timeMinutes = 9 * 60 + 30),
            Habit(name = "Прогулка", icon = "walk", color = 0xFF5FA8A0, timeMinutes = 18 * 60),
            Habit(name = "Чтение 20 страниц", icon = "book", color = 0xFF9B8BB4, timeMinutes = 21 * 60)
        )
        demo.forEach { repo.save(it) }
    }
}
