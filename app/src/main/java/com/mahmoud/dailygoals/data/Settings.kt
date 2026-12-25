package com.mahmoud.dailygoals.data

import android.content.Context

class Settings(context: Context) {
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    var ornaments: Boolean
        get() = prefs.getBoolean("ornaments", true)
        set(value) = prefs.edit().putBoolean("ornaments", value).apply()

    /** 0 صغير، 1 متوسط، 2 كبير */
    var textSize: Int
        get() = prefs.getInt("textSize", 1)
        set(value) = prefs.edit().putInt("textSize", value).apply()

    var singleColumn: Boolean
        get() = prefs.getBoolean("singleColumn", false)
        set(value) = prefs.edit().putBoolean("singleColumn", value).apply()
}
