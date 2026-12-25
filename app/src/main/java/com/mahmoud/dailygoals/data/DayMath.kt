package com.mahmoud.dailygoals.data

import java.time.LocalDate

object DayMath {
    const val MAX_BACKFILL_DAYS = 366L

    /** الهدف اليومي يبدأ من تاريخه، وهدف اليوم الواحد يظهر في تاريخه فقط. */
    fun appliesOn(repeatDaily: Boolean, goalDate: LocalDate, day: LocalDate): Boolean =
        if (repeatDaily) !day.isBefore(goalDate) else day == goalDate

    /** الأيام الواقعة بين آخر مزامنة واليوم (دون الطرفين). */
    fun missedDays(last: LocalDate, today: LocalDate): List<LocalDate> {
        var day = maxOf(last.plusDays(1), today.minusDays(MAX_BACKFILL_DAYS))
        val result = mutableListOf<LocalDate>()
        while (day.isBefore(today)) {
            result += day
            day = day.plusDays(1)
        }
        return result
    }

    fun percent(done: Int, total: Int): Int = if (total == 0) 0 else done * 100 / total
}
