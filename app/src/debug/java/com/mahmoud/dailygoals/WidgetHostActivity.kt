package com.mahmoud.dailygoals

import android.app.Activity
import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Bundle
import android.widget.FrameLayout
import com.mahmoud.dailygoals.widget.GoalsWidgetProvider

class WidgetHostActivity : Activity() {
    private lateinit var host: AppWidgetHost
    lateinit var widget: AppWidgetHostView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val manager = AppWidgetManager.getInstance(this)
        host = AppWidgetHost(applicationContext, 7)
        host.deleteHost()
        val id = host.allocateAppWidgetId()
        check(manager.bindAppWidgetIdIfAllowed(id, ComponentName(this, GoalsWidgetProvider::class.java)))
        widget = host.createView(applicationContext, id, manager.getAppWidgetInfo(id))
        val density = resources.displayMetrics.density
        val root = FrameLayout(this)
        root.addView(widget, FrameLayout.LayoutParams((370 * density).toInt(), (180 * density).toInt()))
        setContentView(root)
        host.startListening()
    }

    override fun onDestroy() {
        host.stopListening()
        host.deleteHost()
        super.onDestroy()
    }
}
