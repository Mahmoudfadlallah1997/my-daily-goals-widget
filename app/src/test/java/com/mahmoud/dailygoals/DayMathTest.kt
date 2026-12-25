package com.mahmoud.dailygoals

import com.mahmoud.dailygoals.data.DayMath
import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class DayMathTest {
    private val day = LocalDate.of(2026, 12, 31)

    @Test fun dailyGoalContinuesAcrossYears() {
        assertTrue(DayMath.appliesOn(true, day, day.plusDays(1)))
        assertFalse(DayMath.appliesOn(true, day, day.minusDays(1)))
    }

    @Test fun oneDayGoalOnlyOnItsDate() {
        assertTrue(DayMath.appliesOn(false, day, day))
        assertFalse(DayMath.appliesOn(false, day, day.plusDays(1)))
    }

    @Test fun missedDaysExcludeBothEnds() {
        assertEquals(listOf(day.plusDays(1)), DayMath.missedDays(day, day.plusDays(2)))
        assertTrue(DayMath.missedDays(day, day).isEmpty())
        assertTrue(DayMath.missedDays(day, day.minusDays(3)).isEmpty())
    }
}
