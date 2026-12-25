package com.mahmoud.dailygoals

import android.app.Application
import com.mahmoud.dailygoals.data.AppDatabase
import com.mahmoud.dailygoals.data.GoalRepository

class App : Application() {
    val repository by lazy { GoalRepository(AppDatabase.build(this)) }
}

val android.content.Context.repository: GoalRepository
    get() = (applicationContext as App).repository
