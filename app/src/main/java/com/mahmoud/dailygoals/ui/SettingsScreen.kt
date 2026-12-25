package com.mahmoud.dailygoals.ui

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mahmoud.dailygoals.data.Settings
import com.mahmoud.dailygoals.widget.GoalsWidgetProvider

@Composable
fun SettingsScreen(settings: Settings, ornaments: Boolean, onOrnaments: (Boolean) -> Unit, onChanged: () -> Unit) {
    val context = LocalContext.current
    var textSize by remember { mutableIntStateOf(settings.textSize) }
    var single by remember { mutableStateOf(settings.singleColumn) }
    val manager = remember { AppWidgetManager.getInstance(context) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("الإعدادات", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("الزخارف الإسلامية", Modifier.weight(1f))
            Switch(ornaments, onOrnaments)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("عمود واحد في الويدجت", Modifier.weight(1f))
            Switch(single, { single = it; settings.singleColumn = it; onChanged() })
        }
        Text("حجم خط الأهداف في الويدجت")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("صغير", "متوسط", "كبير").forEachIndexed { index, label ->
                FilterChip(textSize == index, { textSize = index; settings.textSize = index; onChanged() }, label = { Text(label) })
            }
        }
        if (manager.isRequestPinAppWidgetSupported) {
            Button(onClick = {
                manager.requestPinAppWidget(ComponentName(context, GoalsWidgetProvider::class.java), null, null)
            }) { Text("إضافة الويدجت إلى الشاشة الرئيسية") }
        }
        Text("أو يدويًا: اضغط مطولًا على مساحة فارغة في الشاشة الرئيسية ← الأدوات (Widgets) ← أهدافي اليومية ← اسحب «أهداف اليوم».")
    }
}
