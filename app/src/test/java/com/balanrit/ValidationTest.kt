package com.balanrit

import com.balanrit.logic.Validation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ValidationTest {

    @Test
    fun `name validation`() {
        assertNotNull(Validation.validateHabitName(""))
        assertNotNull(Validation.validateHabitName(" я"))
        assertNull(Validation.validateHabitName("Зарядка"))
        assertNotNull(Validation.validateHabitName("а".repeat(61)))
    }

    @Test
    fun `days validation`() {
        assertNotNull(Validation.validateDays(0))
        assertNull(Validation.validateDays(0b1111111))
    }

    @Test
    fun `time formatting`() {
        assertEquals("09:05", Validation.formatTime(9 * 60 + 5))
        assertEquals("без напоминания", Validation.formatTime(null))
        assertEquals(545, Validation.parseTime("09:05"))
        assertNull(Validation.parseTime("25:00"))
    }

    @Test
    fun `liters formatting`() {
        assertEquals("2", Validation.formatLiters(2000))
        assertEquals("1,5", Validation.formatLiters(1500))
        assertEquals("0,25", Validation.formatLiters(250))
    }
}
