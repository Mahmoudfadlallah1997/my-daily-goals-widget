package com.mahmoud.dailygoals.widget

import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.util.TypedValue
import android.widget.RemoteViews
import android.widget.RemoteViewsService
import com.mahmoud.dailygoals.R
import com.mahmoud.dailygoals.ar
import com.mahmoud.dailygoals.data.DayEntry
import com.mahmoud.dailygoals.data.Settings
import com.mahmoud.dailygoals.repository
import kotlinx.coroutines.runBlocking

class GoalsWidgetService : RemoteViewsService() {
    override fun onGetViewFactory(intent: Intent): RemoteViewsFactory = Factory(applicationContext)

    private class Factory(private val context: Context) : RemoteViewsFactory {
        @Volatile private var items: List<DayEntry> = emptyList()

        override fun onCreate() = Unit
        override fun onDataSetChanged() {
            items = runBlocking { context.repository.sync() }
        }
        override fun onDestroy() = Unit
        override fun getCount() = items.size

        override fun getViewAt(position: Int): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.widget_goal_row)
            val item = items.getOrNull(position) ?: return views
            val size = floatArrayOf(12f, 14f, 16f)[Settings(context).textSize.coerceIn(0, 2)]
            views.setTextViewText(R.id.row_title, "${(position + 1).ar()}. ${item.title}")
            views.setTextViewTextSize(R.id.row_title, TypedValue.COMPLEX_UNIT_SP, size)
            views.setInt(
                R.id.row_title, "setPaintFlags",
                Paint.ANTI_ALIAS_FLAG or if (item.done) Paint.STRIKE_THRU_TEXT_FLAG else 0,
            )
            views.setImageViewResource(R.id.row_check, if (item.done) R.drawable.ic_check_on else R.drawable.ic_check_off)
            views.setContentDescription(R.id.row_check, if (item.done) "مكتمل" else "غير مكتمل")
            views.setOnClickFillInIntent(
                R.id.row_root,
                Intent().putExtra(EXTRA_GOAL_ID, item.goalId).putExtra(EXTRA_DATE, item.date),
            )
            return views
        }

        override fun getLoadingView(): RemoteViews? = null
        override fun getViewTypeCount() = 1
        override fun getItemId(position: Int) = items.getOrNull(position)?.goalId ?: position.toLong()
        override fun hasStableIds() = true
    }
}
