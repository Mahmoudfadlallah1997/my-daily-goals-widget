package com.mahmoud.dailygoals.data

import androidx.room.withTransaction
import java.time.LocalDate

class GoalRepository(
    private val db: AppDatabase,
    private val clock: () -> LocalDate = { LocalDate.now() },
) {
    private val dao = db.dao()

    fun today(): LocalDate = clock()
    fun observeGoals() = dao.observeGoals()
    fun observeEntries() = dao.observeEntries()

    /** يهيئ سجل اليوم (ويملأ الأيام الفائتة). آمن للاستدعاء المتكرر. */
    suspend fun sync(): List<DayEntry> = db.withTransaction {
        val today = today()
        val goals = dao.goals()
        dao.meta(LAST_SYNC)?.let(LocalDate::parse)?.let { last ->
            for (day in DayMath.missedDays(last, today)) {
                goals.filter { it.appliesOn(day) }
                    .forEach { dao.insertIfMissing(it.entry(day, done = false)) }
            }
        }
        val existing = dao.entries(today.toString()).associateBy { it.goalId }
        val applicable = goals.filter { it.appliesOn(today) }
        applicable.forEach { goal ->
            val wanted = goal.entry(today, existing[goal.id]?.done ?: false)
            if (existing[goal.id] != wanted) dao.upsert(wanted)
        }
        val ids = applicable.map { it.id }.toSet()
        existing.keys.filterNot { it in ids }.forEach { dao.deleteEntry(today.toString(), it) }
        dao.deleteExpired(today.toString())
        dao.setMeta(Meta(LAST_SYNC, today.toString()))
        dao.entries(today.toString())
    }

    // كل تعديل يبدأ بمزامنة حتى تُسجَّل الأيام الماضية بالأهداف التي كانت فيها فعلًا
    private suspend fun <T> change(block: suspend () -> T): T = db.withTransaction {
        sync()
        val result = block()
        sync()
        result
    }

    suspend fun add(title: String, repeatDaily: Boolean, date: LocalDate = today()): Long = change {
        val day = if (repeatDaily) today() else maxOf(date, today())
        dao.insert(Goal(title = title.trim(), repeatDaily = repeatDaily, date = day.toString(), position = dao.maxPosition() + 1))
    }

    suspend fun edit(id: Long, title: String, repeatDaily: Boolean, date: LocalDate = today()) = change {
        val old = dao.goal(id) ?: return@change
        val day = when {
            !repeatDaily -> maxOf(date, today()).toString()
            old.repeatDaily -> old.date
            else -> today().toString()
        }
        dao.update(old.copy(title = title.trim(), repeatDaily = repeatDaily, date = day))
    }

    suspend fun delete(id: Long) = change { dao.delete(id) }

    /** offset = -1 لأعلى، و +1 لأسفل. */
    suspend fun move(id: Long, offset: Int) = change {
        val list = dao.goals().toMutableList()
        val from = list.indexOfFirst { it.id == id }
        val to = from + offset
        if (from < 0 || to !in list.indices) return@change
        list.add(to, list.removeAt(from))
        list.forEachIndexed { index, goal -> dao.update(goal.copy(position = index + 1)) }
    }

    /** يتجاهل الضغطة إذا جاءت من ويدجت ما زال يعرض يومًا سابقًا. */
    suspend fun toggle(goalId: Long, date: String) = db.withTransaction {
        sync()
        if (date == today().toString()) dao.toggle(date, goalId)
    }

    private fun Goal.appliesOn(day: LocalDate) =
        DayMath.appliesOn(repeatDaily, LocalDate.parse(date), day)

    private fun Goal.entry(day: LocalDate, done: Boolean) =
        DayEntry(day.toString(), id, title, position, done)

    private companion object {
        const val LAST_SYNC = "last_sync"
    }
}
