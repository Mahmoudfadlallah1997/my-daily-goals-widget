package com.mahmoud.dailygoals.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.sp
import com.mahmoud.dailygoals.data.Settings
import com.mahmoud.dailygoals.repository
import com.mahmoud.dailygoals.widget.WidgetUpdater
import kotlinx.coroutines.launch
import java.time.LocalDate

@Composable
fun MainScreen(today: LocalDate) {
    val context = LocalContext.current.applicationContext
    val repo = context.repository
    val scope = rememberCoroutineScope()
    val settings = remember { Settings(context) }
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var ornaments by remember { mutableStateOf(settings.ornaments) }
    val goals by remember { repo.observeGoals() }.collectAsState(emptyList())
    val entries by remember { repo.observeEntries() }.collectAsState(emptyList())

    // كل تعديل من الشاشة يحدّث الويدجت فورًا
    val act: (suspend () -> Unit) -> Unit = { block ->
        scope.launch {
            block()
            WidgetUpdater.refresh(context)
        }
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                listOf("✓" to "الأهداف", "▤" to "السجل", "⚙" to "الإعدادات").forEachIndexed { index, (icon, label) ->
                    NavigationBarItem(
                        selected = tab == index,
                        onClick = { tab = index },
                        icon = { Text(icon, fontSize = 20.sp) },
                        label = { Text(label) },
                    )
                }
            }
        },
        containerColor = Cream,
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            if (ornaments) Ornaments(Modifier.fillMaxSize())
            Surface(color = Color.Transparent, contentColor = Brown) {
                when (tab) {
                    0 -> GoalsScreen(today, goals, entries.filter { it.date == today.toString() }, repo, act)
                    1 -> HistoryScreen(entries.filter { it.date <= today.toString() })
                    else -> SettingsScreen(settings, ornaments, onOrnaments = {
                        settings.ornaments = it
                        ornaments = it
                        act {}
                    }, onChanged = { act {} })
                }
            }
        }
    }
}
