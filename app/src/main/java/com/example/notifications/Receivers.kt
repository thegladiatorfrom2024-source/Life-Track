package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.LifeTrackApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val categoryName = intent.getStringExtra(ReminderScheduler.EXTRA_CATEGORY_NAME) ?: return
        val category = ReminderCategory.entries.firstOrNull { it.name == categoryName } ?: return

        val pendingResult = goAsync()
        val app = context.applicationContext as LifeTrackApplication

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val settings = app.preferencesRepository.settingsFlow.first()
                val isFeePaid = app.repository.isCurrentMonthFeePaid()

                val shouldNotify = settings.masterNotificationsEnabled && when (category) {
                    ReminderCategory.WATER -> settings.waterEnabled
                    ReminderCategory.DIET -> settings.dietEnabled
                    ReminderCategory.GYM -> settings.gymEnabled
                    ReminderCategory.FEES -> settings.feeEnabled && !isFeePaid
                }

                if (shouldNotify) {
                    NotificationHelper.showReminderNotification(context, category)
                    app.repository.recordNotification(
                        category = category.name,
                        title = category.defaultTitle,
                        message = category.defaultBody,
                    )
                }

                ReminderScheduler.rescheduleAll(context, settings, isFeePaid)
            } finally {
                pendingResult.finish()
            }
        }
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        val pendingResult = goAsync()
        val app = context.applicationContext as LifeTrackApplication

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val settings = app.preferencesRepository.settingsFlow.first()
                val isFeePaid = app.repository.isCurrentMonthFeePaid()
                ReminderScheduler.rescheduleAll(context, settings, isFeePaid)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
