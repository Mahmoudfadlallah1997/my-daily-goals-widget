package com.mahmoud.dailygoals

import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.ParcelFileDescriptor
import android.view.View
import android.view.ViewGroup
import android.widget.GridView
import android.widget.TextView
import androidx.room.Room
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mahmoud.dailygoals.data.AppDatabase
import com.mahmoud.dailygoals.data.GoalRepository
import com.mahmoud.dailygoals.ui.MainActivity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class GoalsTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext

    @Test
    fun rolloverKeepsHistoryAndResetsChecks() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        var today = LocalDate.of(2026, 12, 30)
        val repo = GoalRepository(db) { today }
        val daily = repo.add("يومي", true)
        repo.add("مرة واحدة", false)
        repo.add("للغد", false, today.plusDays(1))
        repo.toggle(daily, today.toString())
        assertEquals(2, repo.sync().size)

        today = today.plusDays(3)
        repo.toggle(daily, "2026-12-30") // ضغطة من ويدجت قديم: تُتجاهل
        val now = repo.sync()
        assertEquals(listOf("يومي"), now.map { it.title })
        assertFalse(now.single().done)

        val history = repo.observeEntries().first().groupBy { it.date }
        assertEquals(4, history.size)
        assertEquals(setOf("يومي", "للغد"), history.getValue("2026-12-31").map { it.title }.toSet())
        assertTrue(history.getValue("2026-12-30").first { it.goalId == daily }.done)
        assertEquals(1, repo.observeGoals().first().size)

        repo.delete(daily)
        assertTrue(repo.sync().isEmpty())
        assertEquals(3, repo.observeEntries().first().map { it.date }.distinct().size)
        db.close()
    }

    @Test
    fun widgetShowsGoalsAndCheckboxWorks() {
        shell("appwidget grantbind --package ${context.packageName} --user 0")
        val repo = context.repository
        runBlocking {
            listOf("صلاة الفجر في وقتها", "ورد القرآن", "المذاكرة ساعتين", "الرياضة", "أذكار المساء")
                .forEach { repo.add(it, true) }
        }

        ActivityScenario.launch(WidgetHostActivity::class.java).use { scenario ->
            var grid: GridView? = null
            waitFor("widget rows") {
                scenario.onActivity { grid = it.widget.findViewById(R.id.goal_grid) }
                grid?.let { g -> g.childCount > 0 && g.getChildAt(0).findViewById<TextView>(R.id.row_title) != null } == true
            }
            scenario.onActivity {
                val row = (grid!!.getChildAt(0) as ViewGroup).findViewById<View>(R.id.row_root)
                assertTrue("row is not clickable", row.performClick())
            }
            waitFor("goal checked from widget") { runBlocking { repo.sync().first().done } }
            Thread.sleep(2000)
            scenario.onActivity { save(it.widget, "widget.png") }

            scenario.onActivity {
                val row = (it.widget.findViewById<GridView>(R.id.goal_grid).getChildAt(0) as ViewGroup)
                    .findViewById<View>(R.id.row_root)
                row.performClick()
            }
            waitFor("goal unchecked from widget") { runBlocking { !repo.sync().first().done } }
        }

        ActivityScenario.launch(MainActivity::class.java).use {
            Thread.sleep(4000)
            write(instrumentation.uiAutomation.takeScreenshot(), "app.png")
        }
    }

    private fun save(view: View, name: String) {
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        write(bitmap, name)
    }

    private fun write(bitmap: Bitmap, name: String) {
        val dir = InstrumentationRegistry.getArguments().getString("additionalTestOutputDir") ?: return
        File(dir, name).outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun shell(command: String) {
        ParcelFileDescriptor.AutoCloseInputStream(instrumentation.uiAutomation.executeShellCommand(command))
            .use { it.readBytes() }
    }

    private fun waitFor(what: String, condition: () -> Boolean) {
        repeat(100) {
            if (condition()) return
            Thread.sleep(200)
        }
        fail("Timed out waiting for $what")
    }
}
