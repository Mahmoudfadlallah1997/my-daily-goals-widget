package com.mahmoud.dailygoals.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.View
import android.widget.RemoteViews
import com.mahmoud.dailygoals.R
import com.mahmoud.dailygoals.ar
import com.mahmoud.dailygoals.arabicDate
import com.mahmoud.dailygoals.data.DayMath
import com.mahmoud.dailygoals.data.Settings
import com.mahmoud.dailygoals.repository
import com.mahmoud.dailygoals.ui.MainActivity
import java.time.LocalDate
import java.time.ZoneId

object WidgetUpdater {

    suspend fun refresh(context: Context) {
        val entries = context.repository.sync()
        val manager = AppWidgetManager.getInstance(context)
        val ids = manager.getAppWidgetIds(ComponentName(context, GoalsWidgetProvider::class.java))
        if (ids.isEmpty()) return
        val done = entries.count { it.done }
        for (id in ids) {
            manager.updateAppWidget(id, build(context, manager, id, done, entries.size))
        }
        @Suppress("DEPRECATION")
        manager.notifyAppWidgetViewDataChanged(ids, R.id.goal_grid)
        scheduleMidnight(context)
    }

    private fun build(context: Context, manager: AppWidgetManager, id: Int, done: Int, total: Int): RemoteViews {
        val settings = Settings(context)
        val width = manager.getAppWidgetOptions(id).getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 320)
        val layout = if (!settings.singleColumn && width >= 300) R.layout.widget_two_columns else R.layout.widget_one_column
        val views = RemoteViews(context.packageName, layout)

        views.setTextViewText(R.id.widget_date, context.repository.today().arabicDate())
        views.setTextViewText(R.id.widget_count, "${done.ar()} / ${total.ar()}")
        views.setProgressBar(R.id.widget_progress, 100, DayMath.percent(done, total), false)
        val visibility = if (settings.ornaments) View.VISIBLE else View.GONE
        views.setViewVisibility(R.id.ornament_top, visibility)
        views.setViewVisibility(R.id.ornament_bottom, visibility)

        val open = PendingIntent.getActivity(
            context, 0, Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        views.setOnClickPendingIntent(R.id.widget_header, open)
        views.setOnClickPendingIntent(R.id.widget_empty, open)

        val adapter = Intent(context, GoalsWidgetService::class.java)
            .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
        adapter.data = Uri.parse(adapter.toUri(Intent.URI_INTENT_SCHEME))
        @Suppress("DEPRECATION")
        views.setRemoteAdapter(R.id.goal_grid, adapter)
        views.setEmptyView(R.id.goal_grid, R.id.widget_empty)

        // القالب يجب أن يكون MUTABLE حتى تُدمج فيه بيانات كل صف
        val mutable = if (android.os.Build.VERSION.SDK_INT >= 31) PendingIntent.FLAG_MUTABLE else 0
        val toggle = PendingIntent.getBroadcast(
            context, 1, Intent(context, ToggleReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or mutable,
        )
        views.setPendingIntentTemplate(R.id.goal_grid, toggle)
        return views
    }

    /** منبه غير دقيق بعد منتصف الليل؛ لا يحتاج إذنًا ولا يوقظ الجهاز. */
    private fun scheduleMidnight(context: Context) {
        val next = LocalDate.now().plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli() + 1_000
        val intent = PendingIntent.getBroadcast(
            context, 2, Intent(context, SystemReceiver::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        context.getSystemService(AlarmManager::class.java).setAndAllowWhileIdle(AlarmManager.RTC, next, intent)
    }
}
