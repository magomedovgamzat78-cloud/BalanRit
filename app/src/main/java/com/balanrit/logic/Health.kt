package com.balanrit.logic

import kotlin.math.roundToInt

object Health {

    fun waterNormMl(weightKg: Int): Int {
        if (weightKg <= 0) return 2000
        return ((weightKg * 30) / 50.0).roundToInt() * 50
    }

    fun waterPercent(drunkMl: Int, normMl: Int): Int = Stats.percent(drunkMl, normMl)

    fun bmi(weightKg: Int, heightCm: Int): Double {
        if (weightKg <= 0 || heightCm <= 0) return 0.0
        val meters = heightCm / 100.0
        return weightKg / (meters * meters)
    }

    fun bmiLabel(bmi: Double): String = when {
        bmi <= 0.0 -> "—"
        bmi < 18.5 -> "недостаточный вес"
        bmi < 25.0 -> "норма"
        bmi < 30.0 -> "избыточный вес"
        else -> "ожирение"
    }

    fun formatBmi(bmi: Double): String = if (bmi <= 0.0) "—" else String.format(java.util.Locale.ROOT, "%.1f", bmi).replace('.', ',')
}
