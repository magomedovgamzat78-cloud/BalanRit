package com.balanrit

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.balanrit.data.DbHelper
import com.balanrit.data.Habit
import com.balanrit.data.HabitRepository
import java.time.LocalDate
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DbTest {

    @Test
    fun habit_can_be_created_and_completed() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        context.deleteDatabase("balanrit-test.db")
        val repo = HabitRepository(context, "balanrit-test.db")
        val id = repo.save(Habit(name = "Тест", icon = "✅"))
        val today = LocalDate.now()

        repo.setDone(id, today, true)
        assertEquals(setOf(id), repo.doneOn(today))

        repo.setDone(id, today, false)
        assertEquals(emptySet<Long>(), repo.doneOn(today))

        repo.setWater(today, 750)
        assertEquals(750, repo.water(today))

        repo.delete(id)
        assertEquals(0, repo.habits().size)
    }
}
