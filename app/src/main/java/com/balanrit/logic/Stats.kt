package com.balanrit.logic

import com.balanrit.data.Habit
import java.time.LocalDate
import java.time.YearMonth

object Stats {

    fun percent(done: Int, total: Int): Int = if (total <= 0) 0 else (done.toDouble() / total * 100).toInt().coerceIn(0, 100)

    /** Consecutive days with at least one check-in, ending today or yesterday. */
    fun streak(doneDays: Set<LocalDate>, today: LocalDate): Int {
        var day = if (today in doneDays) today else today.minusDays(1)
        var count = 0
        while (day in doneDays) {
            count++
            day = day.minusDays(1)
        }
        return count
    }

    fun week(
        habits: List<Habit>,
        logs: Map<LocalDate, Set<Long>>,
        end: LocalDate
    ): List<DayPercent> {
        val start = end.minusDays(6L)
        return (0..6).map { offset ->
            val date = start.plusDays(offset.toLong())
            val active = habits.filter { it.isActiveOn(date) }
            val done = active.count { it.id in (logs[date] ?: emptySet()) }
            DayPercent(date, percent(done, active.size), done, active.size)
        }
    }

    fun bestHabit(habits: List<Habit>, logs: Map<LocalDate, Set<Long>>): Pair<Habit, Int>? = habits.map { habit -> habit to logs.values.count { habit.id in it } }
        .maxByOrNull { it.second }
        ?.takeIf { it.second > 0 }

    fun waterTotal(water: Map<LocalDate, Int>, end: LocalDate, days: Int = 7): Int {
        val start = end.minusDays((days - 1).toLong())
        return water.filterKeys { !it.isBefore(start) && !it.isAfter(end) }.values.sum()
    }

    fun month(habits: List<Habit>, logs: Map<LocalDate, Set<Long>>, month: YearMonth, today: LocalDate): List<DayPercent> {
        val first = month.atDay(1)
        val last = month.atEndOfMonth()
        return generateSequence(first) { it.plusDays(1) }
            .takeWhile { !it.isAfter(last) }
            .map { date ->
                val active = habits.filter { it.isActiveOn(date) }
                val done = active.count { it.id in (logs[date] ?: emptySet()) }
                DayPercent(date, percent(done, active.size), done, active.size)
            }
            .filter { it.date.isBefore(today) || it.date == today }
            .toList()
    }

    data class DayPercent(val date: LocalDate, val percent: Int, val done: Int, val total: Int)
}
