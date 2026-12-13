package com.balanrit

import com.balanrit.logic.Health
import org.junit.Assert.assertEquals
import org.junit.Test

class HealthTest {

    @Test
    fun `water norm is 30 ml per kg rounded to 50`() {
        assertEquals(2100, Health.waterNormMl(70))
        assertEquals(2550, Health.waterNormMl(85))
        assertEquals(1800, Health.waterNormMl(60))
    }

    @Test
    fun `bmi is calculated correctly`() {
        assertEquals(22.9, Health.bmi(70, 175), 0.05)
        assertEquals(0.0, Health.bmi(0, 175), 0.0)
    }

    @Test
    fun `bmi labels`() {
        assertEquals("недостаточный вес", Health.bmiLabel(17.0))
        assertEquals("норма", Health.bmiLabel(22.0))
        assertEquals("избыточный вес", Health.bmiLabel(27.0))
        assertEquals("ожирение", Health.bmiLabel(31.0))
    }

    @Test
    fun `water percent`() {
        assertEquals(75, Health.waterPercent(1500, 2000))
        assertEquals(100, Health.waterPercent(2500, 2000))
    }
}
