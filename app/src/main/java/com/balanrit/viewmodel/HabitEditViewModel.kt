package com.balanrit.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.balanrit.BalanRitApp
import com.balanrit.data.Habit
import com.balanrit.logic.Validation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HabitEditViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = (app as BalanRitApp).repository
    private val scheduler = (app as BalanRitApp).scheduler

    data class UiState(
        val id: Long = 0,
        val name: String = "",
        val icon: String = "check",
        val color: Long = 0xFF6F8F6B,
        val time: Int? = null,
        val mask: Int = 0b1111111,
        val error: String? = null,
        val saving: Boolean = false
    ) {
        fun toHabit() = Habit(id = id, name = name, icon = icon, color = color, timeMinutes = time, daysMask = mask)
    }

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    fun load(id: Long) {
        if (id <= 0L) return
        viewModelScope.launch {
            repo.habit(id)?.let { h ->
                _state.value = UiState(h.id, h.name, h.icon, h.color, h.timeMinutes, h.daysMask)
            }
        }
    }

    fun edit(transform: (UiState) -> UiState) {
        _state.value = transform(_state.value).copy(error = null)
    }

    fun toggleDay(day: Int) {
        val mask = _state.value.mask xor (1 shl day)
        _state.value = _state.value.copy(mask = mask, error = null)
    }

    fun save(onSaved: () -> Unit) {
        val s = _state.value
        val error = Validation.validateHabitName(s.name) ?: Validation.validateDays(s.mask)
        if (error != null) {
            _state.value = s.copy(error = error)
            return
        }
        _state.value = s.copy(saving = true)
        viewModelScope.launch {
            val habit = s.toHabit().copy(name = s.name.trim())
            val savedId = repo.save(habit)
            val saved = habit.copy(id = savedId)
            scheduler.cancel(savedId)
            if (saved.hasReminder) scheduler.schedule(saved)
            _state.value = _state.value.copy(saving = false)
            onSaved()
        }
    }

    fun delete(onDeleted: () -> Unit) {
        val id = _state.value.id
        if (id == 0L) {
            onDeleted()
            return
        }
        viewModelScope.launch {
            repo.delete(id)
            scheduler.cancel(id)
            onDeleted()
        }
    }

    companion object {
        val icons = com.balanrit.ui.HabitIcons.all
        val colors = listOf(0xFF6F8F6B, 0xFFE3B476, 0xFF7C9CBF, 0xFFC98B7A, 0xFF9B8BB4, 0xFF5FA8A0)
    }
}
