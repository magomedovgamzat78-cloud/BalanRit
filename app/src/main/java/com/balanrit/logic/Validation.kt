package com.balanrit.logic

import java.util.Locale

object Validation {

    const val MAX_NAME = 60

    fun validateHabitName(raw: String): String? {
        val name = raw.trim()
        return when {
            name.isEmpty() -> "Введите название привычки"
            name.length < 2 -> "Слишком короткое название"
            name.length > MAX_NAME -> "Не больше $MAX_NAME символов"
            else -> null
        }
    }

    fun validateDays(mask: Int): String? = if (mask == 0) "Выберите хотя бы один день" else null

    fun validateWaterGoal(ml: Int): String? = if (ml !in 500..6000) "Норма — от 0,5 до 6 литров" else null

    fun formatTime(minutes: Int?): String {
        if (minutes == null) return "без напоминания"
        val h = (minutes / 60) % 24
        val m = minutes % 60
        return String.format(Locale.ROOT, "%02d:%02d", h, m)
    }

    fun formatLiters(ml: Int): String {
        val liters = ml / 1000.0
        return when {
            liters % 1.0 == 0.0 -> liters.toInt().toString()
            liters * 10 % 1.0 == 0.0 -> String.format(Locale.ROOT, "%.1f", liters).replace('.', ',')
            else -> String.format(Locale.ROOT, "%.2f", liters).replace('.', ',').trimEnd('0').trimEnd(',')
        }
    }

    /** One decimal place for weekly totals. */
    fun formatLiters1(ml: Int): String = String.format(Locale.ROOT, "%.1f", ml / 1000.0).replace('.', ',')

    fun parseTime(text: String): Int? {
        val parts = text.split(":")
        if (parts.size != 2) return null
        val h = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        return if (h in 0..23 && m in 0..59) h * 60 + m else null
    }

    fun daysLabel(mask: Int): String = when (mask) {
        0b1111111 -> "Каждый день"

        0b0011111 -> "По будням"

        0b1100000 -> "По выходным"

        else -> com.balanrit.data.Habit(0, "", daysMask = mask).days()
            .joinToString(", ") { dayShort(it.value) }
    }

    fun dayShort(value: Int): String = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")[(value - 1).coerceIn(0, 6)]
}
