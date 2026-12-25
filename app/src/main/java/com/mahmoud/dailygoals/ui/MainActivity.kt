package com.mahmoud.dailygoals.ui

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.lifecycleScope
import com.mahmoud.dailygoals.widget.WidgetUpdater
import kotlinx.coroutines.launch
import java.util.Locale

class MainActivity : ComponentActivity() {
    private val dayState = androidx.compose.runtime.mutableStateOf(java.time.LocalDate.now())

    override fun attachBaseContext(base: Context) {
        val config = Configuration(base.resources.configuration)
        config.setLocale(Locale("ar"))
        config.setLayoutDirection(Locale("ar"))
        super.attachBaseContext(base.createConfigurationContext(config))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                GoalsTheme { MainScreen(today = dayState.value) }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        dayState.value = java.time.LocalDate.now()
        lifecycleScope.launch { WidgetUpdater.refresh(applicationContext) }
    }
}
