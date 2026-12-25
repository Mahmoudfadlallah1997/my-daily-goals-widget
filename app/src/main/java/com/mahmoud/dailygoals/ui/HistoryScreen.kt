package com.mahmoud.dailygoals.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mahmoud.dailygoals.ar
import com.mahmoud.dailygoals.arabicFullDate
import com.mahmoud.dailygoals.data.DayEntry
import com.mahmoud.dailygoals.data.DayMath
import java.time.LocalDate

@Composable
fun HistoryScreen(entries: List<DayEntry>) {
    var open by rememberSaveable { mutableStateOf<String?>(null) }
    val days = remember(entries) { entries.groupBy { it.date }.toList() }
    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(vertical = 16.dp),
    ) {
        item { Text("سجل الإنجاز", fontSize = 26.sp, fontWeight = FontWeight.Bold) }
        if (days.isEmpty()) item { Text("لا يوجد سجل بعد.") }
        items(days, key = { it.first }) { (date, list) ->
            val done = list.count { it.done }
            val percent = DayMath.percent(done, list.size)
            Card(Modifier.fillMaxWidth().clickable { open = if (open == date) null else date }) {
                Column(Modifier.padding(14.dp)) {
                    Text(LocalDate.parse(date).arabicFullDate(), fontWeight = FontWeight.Bold)
                    Text("${done.ar()} من ${list.size.ar()} — ${percent.ar()}٪")
                    LinearProgressIndicator(progress = { percent / 100f }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp))
                    if (open == date) {
                        for ((label, isDone) in listOf("المكتملة" to true, "غير المكتملة" to false)) {
                            val group = list.filter { it.done == isDone }
                            if (group.isNotEmpty()) {
                                Text(label, Modifier.padding(top = 10.dp), fontWeight = FontWeight.Bold)
                                group.forEach { Text((if (isDone) "✓ " else "○ ") + it.title) }
                            }
                        }
                    }
                }
            }
        }
    }
}
