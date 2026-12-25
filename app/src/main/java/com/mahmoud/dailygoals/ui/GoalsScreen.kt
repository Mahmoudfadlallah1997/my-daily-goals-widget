package com.mahmoud.dailygoals.ui

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mahmoud.dailygoals.ar
import com.mahmoud.dailygoals.arabicDate
import com.mahmoud.dailygoals.data.DayEntry
import com.mahmoud.dailygoals.data.DayMath
import com.mahmoud.dailygoals.data.Goal
import com.mahmoud.dailygoals.data.GoalRepository
import java.time.LocalDate
import java.time.ZoneId

@Composable
fun GoalsScreen(
    today: LocalDate,
    goals: List<Goal>,
    todayEntries: List<DayEntry>,
    repo: GoalRepository,
    act: (suspend () -> Unit) -> Unit,
) {
    var editing by remember { mutableStateOf<Goal?>(null) }
    var adding by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<Goal?>(null) }
    val done = todayEntries.count { it.done }
    val doneById = todayEntries.associate { it.goalId to it.done }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 96.dp),
        ) {
            item {
                Text("أهداف اليوم", fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Text(today.arabicDate())
                Spacer(Modifier.height(10.dp))
                Text("أنجزت ${done.ar()} من ${todayEntries.size.ar()} (${DayMath.percent(done, todayEntries.size).ar()}٪)")
                LinearProgressIndicator(
                    progress = { DayMath.percent(done, todayEntries.size) / 100f },
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                )
            }
            if (goals.isEmpty()) item { Text("لا توجد أهداف بعد. اضغط «إضافة هدف».") }
            itemsIndexed(goals, key = { _, goal -> goal.id }) { index, goal ->
                val checked = doneById[goal.id]
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = checked == true,
                                enabled = checked != null,
                                onCheckedChange = { act { repo.toggle(goal.id, today.toString()) } },
                            )
                            Text(
                                "${(index + 1).ar()}. ${goal.title}",
                                Modifier.weight(1f),
                                fontSize = 17.sp,
                                textDecoration = if (checked == true) TextDecoration.LineThrough else null,
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Switch(
                                checked = goal.repeatDaily,
                                onCheckedChange = { repeat -> act { repo.edit(goal.id, goal.title, repeat) } },
                                modifier = Modifier.padding(start = 8.dp).scale(0.75f),
                            )
                            Text(
                                if (goal.repeatDaily) "يومي"
                                else LocalDate.parse(goal.date).let { if (it == today) "اليوم فقط" else it.arabicDate() },
                                Modifier.weight(1f), fontSize = 12.sp,
                            )
                            SmallAction("▲", index > 0) { act { repo.move(goal.id, -1) } }
                            SmallAction("▼", index < goals.lastIndex) { act { repo.move(goal.id, 1) } }
                            SmallAction("تعديل") { editing = goal }
                            SmallAction("حذف") { deleting = goal }
                        }
                    }
                }
            }
        }
        ExtendedFloatingActionButton(
            onClick = { adding = true },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
        ) { Text("＋ إضافة هدف") }
    }

    if (adding) {
        GoalDialog(today, null, onDismiss = { adding = false }) { title, repeat, date ->
            adding = false
            act { repo.add(title, repeat, date) }
        }
    }
    editing?.let { goal ->
        GoalDialog(today, goal, onDismiss = { editing = null }) { title, repeat, date ->
            editing = null
            act { repo.edit(goal.id, title, repeat, date) }
        }
    }
    deleting?.let { goal ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("حذف الهدف؟") },
            text = { Text("«${goal.title}» سيُحذف من اليوم والأيام القادمة. سجل الأيام الماضية يبقى كما هو.") },
            confirmButton = { TextButton(onClick = { deleting = null; act { repo.delete(goal.id) } }) { Text("حذف") } },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("إلغاء") } },
        )
    }
}

@Composable
private fun SmallAction(label: String, enabled: Boolean = true, onClick: () -> Unit) =
    TextButton(
        onClick = onClick,
        enabled = enabled,
        contentPadding = PaddingValues(horizontal = 6.dp),
        modifier = Modifier.defaultMinSize(minWidth = 40.dp),
    ) { Text(label) }

@Composable
private fun GoalDialog(
    today: LocalDate,
    goal: Goal?,
    onDismiss: () -> Unit,
    onSave: (String, Boolean, LocalDate) -> Unit,
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf(goal?.title.orEmpty()) }
    var repeat by remember { mutableStateOf(goal?.repeatDaily ?: true) }
    var date by remember {
        mutableStateOf(goal?.takeUnless { it.repeatDaily }?.let { LocalDate.parse(it.date) } ?: today)
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (goal == null) "هدف جديد" else "تعديل الهدف") },
        text = {
            Column {
                OutlinedTextField(title, { title = it }, label = { Text("الهدف") }, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 12.dp)) {
                    Text("يتكرر يوميًا", Modifier.weight(1f))
                    Switch(repeat, { repeat = it })
                }
                if (!repeat) {
                    OutlinedButton(onClick = {
                        DatePickerDialog(
                            context,
                            { _, y, m, d -> date = LocalDate.of(y, m + 1, d) },
                            date.year, date.monthValue - 1, date.dayOfMonth,
                        ).apply {
                            datePicker.minDate = today.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
                        }.show()
                    }) { Text("اليوم المحدد: ${date.arabicDate()}") }
                }
            }
        },
        confirmButton = { TextButton(enabled = title.isNotBlank(), onClick = { onSave(title, repeat, date) }) { Text("حفظ") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } },
    )
}
