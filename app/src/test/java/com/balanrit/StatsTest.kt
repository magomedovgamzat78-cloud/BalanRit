package com.balanrit

import com.balanrit.data.Habit
import com.balanrit.logic.Stats
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StatsTest {

    private val monday = LocalDate.of(2026, 12, 14)

    @Test
    fun `percent rounds down and clamps`() {
        assertEquals(0, Stats.percent(0, 5))
        assertEquals(33, Stats.percent(1, 3))
        assertEquals(100, Stats.percent(5, 5))
        assertEquals(0, Stats.percent(1, 0))
    }

    @Test
    fun `streak counts consecutive days ending today`() {
        val days = setOf(monday, monday.minusDays(1), monday.minusDays(2))
        assertEquals(3, Stats.streak(days, monday))
    }

    @Test
    fun `streak continues from yesterday when today is empty`() {
        val days = setOf(monday.minusDays(1), monday.minusDays(2), monday.minusDays(4))
        assertEquals(2, Stats.streak(days, monday))
    }

    @Test
    fun `streak is zero without activity`() {
        assertEquals(0, Stats.streak(emptySet(), monday))
    }

    @Test
    fun `week has seven days and respects schedule`() {
        val habit = Habit(id = 1, name = "Зарядка")
        val onlyMonday = Habit(id = 2, name = "Пн", daysMask = 0b0000001)
        val logs = mapOf(monday to setOf(1L, 2L))
        val week = Stats.week(listOf(habit, onlyMonday), logs, monday)
        assertEquals(7, week.size)
        assertEquals(2, week.last().total)
        assertEquals(100, week.last().percent)
        assertEquals(1, week.first().total)
    }

    @Test
    fun `best habit returns null when nothing done`() {
        assertNull(Stats.bestHabit(listOf(Habit(1, "A")), emptyMap()))
    }

    @Test
    fun `best habit picks most frequent`() {
        val a = Habit(1, "A")
        val b = Habit(2, "B")
        val logs = mapOf(
            monday to setOf(1L, 2L),
            monday.minusDays(1) to setOf(2L)
        )
        val best = Stats.bestHabit(listOf(a, b), logs)
        assertEquals("B", best?.first?.name)
        assertEquals(2, best?.second)
    }

    @Test
    fun `water total sums only range`() {
        val water = mapOf(
            monday to 2000,
            monday.minusDays(1) to 1500,
            monday.minusDays(10) to 3000
        )
        assertEquals(3500, Stats.waterTotal(water, monday))
    }

    @Test
    fun `month excludes future days`() {
        val days = Stats.month(emptyList(), emptyMap(), java.time.YearMonth.of(2026, 12), monday)
        assertEquals(14, days.size)
    }
}
