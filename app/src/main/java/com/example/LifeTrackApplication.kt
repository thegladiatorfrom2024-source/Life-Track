package com.example

import android.app.Application
import com.example.data.local.LifeTrackDatabase
import com.example.data.preferences.ReminderPreferencesRepository
import com.example.data.repository.LifeTrackRepository
import com.example.notifications.NotificationHelper

class LifeTrackApplication : Application() {
    val database: LifeTrackDatabase by lazy { LifeTrackDatabase.getInstance(this) }
    val preferencesRepository: ReminderPreferencesRepository by lazy {
        ReminderPreferencesRepository(this)
    }
    val repository: LifeTrackRepository by lazy { LifeTrackRepository(database) }

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createNotificationChannels(this)
    }
}
