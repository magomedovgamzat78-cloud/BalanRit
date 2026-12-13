package com.balanrit.data

import android.content.ContentValues
import android.content.Context
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class HabitRepository(context: Context, dbName: String = "balanrit.db") {

    private val db = DbHelper(context.applicationContext, dbName)
    val prefs = Prefs(context.applicationContext)

    suspend fun habits(): List<Habit> = io {
        db.readableDatabase.query("habits", null, null, null, null, null, "time_minutes IS NULL, time_minutes, id")
            .use { c ->
                buildList {
                    while (c.moveToNext()) add(c.toHabit())
                }
            }
    }

    suspend fun habitsFor(date: LocalDate): List<Habit> = habits().filter { it.isActiveOn(date) }

    suspend fun habit(id: Long): Habit? = io {
        db.readableDatabase.query("habits", null, "id = ?", arrayOf(id.toString()), null, null, null)
            .use { c -> if (c.moveToFirst()) c.toHabit() else null }
    }

    suspend fun save(habit: Habit): Long = io {
        val values = ContentValues().apply {
            put("name", habit.name.trim())
            put("icon", habit.icon)
            put("color", habit.color)
            if (habit.timeMinutes == null) putNull("time_minutes") else put("time_minutes", habit.timeMinutes)
            put("days_mask", habit.daysMask)
            put("created_at", habit.createdAt)
        }
        if (habit.id == 0L) {
            db.writableDatabase.insert("habits", null, values)
        } else {
            db.writableDatabase.update("habits", values, "id = ?", arrayOf(habit.id.toString()))
            habit.id
        }
    }

    suspend fun delete(id: Long) = io {
        db.writableDatabase.delete("habits", "id = ?", arrayOf(id.toString()))
        Unit
    }

    suspend fun logs(from: LocalDate, to: LocalDate): Map<LocalDate, Set<Long>> = io {
        db.readableDatabase.query(
            "habit_logs",
            arrayOf("habit_id", "day"),
            "day BETWEEN ? AND ?",
            arrayOf(from.toString(), to.toString()),
            null,
            null,
            null
        ).use { c ->
            val map = mutableMapOf<LocalDate, MutableSet<Long>>()
            while (c.moveToNext()) {
                val day = LocalDate.parse(c.getString(1))
                map.getOrPut(day) { mutableSetOf() }.add(c.getLong(0))
            }
            map
        }
    }

    suspend fun doneOn(date: LocalDate): Set<Long> = logs(date, date)[date] ?: emptySet()

    suspend fun setDone(habitId: Long, date: LocalDate, done: Boolean) = io {
        if (done) {
            val v = ContentValues().apply {
                put("habit_id", habitId)
                put("day", date.toString())
            }
            db.writableDatabase.insertWithOnConflict("habit_logs", null, v, android.database.sqlite.SQLiteDatabase.CONFLICT_IGNORE)
        } else {
            db.writableDatabase.delete(
                "habit_logs",
                "habit_id = ? AND day = ?",
                arrayOf(habitId.toString(), date.toString())
            )
        }
        Unit
    }

    suspend fun toggle(habitId: Long, date: LocalDate): Boolean {
        val done = habitId in doneOn(date)
        setDone(habitId, date, !done)
        return !done
    }

    suspend fun water(date: LocalDate): Int = io {
        db.readableDatabase.query("water", null, "day = ?", arrayOf(date.toString()), null, null, null)
            .use { c -> if (c.moveToFirst()) c.getInt(c.getColumnIndexOrThrow("ml")) else 0 }
    }

    suspend fun setWater(date: LocalDate, ml: Int) = io {
        val v = ContentValues().apply {
            put("day", date.toString())
            put("ml", ml.coerceAtLeast(0))
        }
        db.writableDatabase.insertWithOnConflict("water", null, v, android.database.sqlite.SQLiteDatabase.CONFLICT_REPLACE)
        Unit
    }

    suspend fun waterDays(from: LocalDate, to: LocalDate): Map<LocalDate, Int> = io {
        db.readableDatabase.query(
            "water",
            arrayOf("day", "ml"),
            "day BETWEEN ? AND ?",
            arrayOf(from.toString(), to.toString()),
            null,
            null,
            null
        ).use { c ->
            val map = mutableMapOf<LocalDate, Int>()
            while (c.moveToNext()) map[LocalDate.parse(c.getString(0))] = c.getInt(1)
            map
        }
    }

    suspend fun exportCsv(): String {
        val habits = habits()
        val logs = logs(LocalDate.now().minusYears(1), LocalDate.now())
        val water = waterDays(LocalDate.now().minusYears(1), LocalDate.now())
        return buildString {
            appendLine("habits")
            appendLine("id,name,icon,time,days")
            habits.forEach {
                appendLine("${it.id},\"${it.name.replace("\"", "\"\"")}\",${it.icon},${it.timeMinutes ?: ""},${it.daysMask}")
            }
            appendLine("logs")
            appendLine("day,habit_id")
            logs.forEach { (day, ids) -> ids.forEach { appendLine("$day,$it") } }
            appendLine("water")
            appendLine("day,ml")
            water.forEach { (day, ml) -> appendLine("$day,$ml") }
        }
    }

    private suspend fun <T> io(block: () -> T): T = withContext(Dispatchers.IO) { block() }
}

private fun android.database.Cursor.toHabit() = Habit(
    id = getLong(getColumnIndexOrThrow("id")),
    name = getString(getColumnIndexOrThrow("name")),
    icon = getString(getColumnIndexOrThrow("icon")),
    color = getLong(getColumnIndexOrThrow("color")),
    timeMinutes = getColumnIndexOrThrow("time_minutes").let { if (isNull(it)) null else getInt(it) },
    daysMask = getInt(getColumnIndexOrThrow("days_mask")),
    createdAt = getLong(getColumnIndexOrThrow("created_at"))
)
