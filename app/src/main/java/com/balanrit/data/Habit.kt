package com.balanrit.data

import java.time.DayOfWeek
import java.time.LocalDate

data class Habit(
    val id: Long = 0,
    val name: String,
    val icon: String = "✅",
    val color: Long = 0xFF6F8F6B,
    val timeMinutes: Int? = null,
    val daysMask: Int = 0b1111111,
    val createdAt: Long = System.currentTimeMillis()
) {
    val hasReminder: Boolean get() = timeMinutes != null

    fun days(): List<DayOfWeek> = DayOfWeek.entries.filter { daysMask and (1 shl (it.value - 1)) != 0 }

    fun isActiveOn(date: LocalDate): Boolean = daysMask and (1 shl (date.dayOfWeek.value - 1)) != 0
}
