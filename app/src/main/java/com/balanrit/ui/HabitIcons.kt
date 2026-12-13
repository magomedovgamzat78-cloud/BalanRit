package com.balanrit.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.ui.graphics.vector.ImageVector

object HabitIcons {
    val all = listOf(
        "check", "fitness", "water", "pill", "book", "walk", "meditation",
        "food", "sleep", "sun", "mind", "target", "clean"
    )

    /** Legacy emoji values from early builds. */
    private val legacy = mapOf(
        "✅" to "check", "💪" to "fitness", "🏃" to "fitness", "💧" to "water",
        "💊" to "pill", "📚" to "book", "🚶" to "walk", "🧘" to "meditation",
        "🥗" to "food", "😴" to "sleep", "☀️" to "sun", "🧠" to "mind",
        "🎯" to "target", "🪥" to "clean"
    )

    fun keyOf(stored: String): String = legacy[stored] ?: stored

    fun vector(stored: String): ImageVector = when (keyOf(stored)) {
        "fitness" -> Icons.Filled.FitnessCenter
        "water" -> Icons.Filled.WaterDrop
        "pill" -> Icons.Filled.Medication
        "book" -> Icons.Filled.MenuBook
        "walk" -> Icons.Filled.DirectionsWalk
        "meditation" -> Icons.Filled.SelfImprovement
        "food" -> Icons.Filled.Restaurant
        "sleep" -> Icons.Filled.Bedtime
        "sun" -> Icons.Filled.WbSunny
        "mind" -> Icons.Filled.Psychology
        "target" -> Icons.Filled.Flag
        "clean" -> Icons.Filled.CleaningServices
        else -> Icons.Filled.CheckCircle
    }
}
