package com.example.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.data.preferences.ReminderSettings
import java.util.Calendar

object ReminderScheduler {
    const val EXTRA_CATEGORY_NAME = "extra_category_name"

    fun rescheduleAll(
        context: Context,
        settings: ReminderSettings,
        isCurrentMonthFeePaid: Boolean,
    ) {
        ReminderCategory.entries.forEach { category ->
            cancelCategory(context, category)
        }

        if (!settings.masterNotificationsEnabled) return

        val now = Calendar.getInstance()
        if (settings.waterEnabled) {
            nextWaterTriggerMillis(now, settings)?.let { triggerAt ->
                scheduleSingle(context, ReminderCategory.WATER, triggerAt)
            }
        }
        if (settings.dietEnabled) {
            nextDietTriggerMillis(now, settings)?.let { triggerAt ->
                scheduleSingle(context, ReminderCategory.DIET, triggerAt)
            }
        }
        if (settings.gymEnabled && settings.selectedGymHours.isNotEmpty()) {
            nextGymTriggerMillis(now, settings)?.let { triggerAt ->
                scheduleSingle(context, ReminderCategory.GYM, triggerAt)
            }
        }
        if (settings.feeEnabled) {
            nextFeeTriggerMillis(now, settings, isCurrentMonthFeePaid)?.let { triggerAt ->
                scheduleSingle(context, ReminderCategory.FEES, triggerAt)
            }
        }
    }

    fun scheduleSingle(context: Context, category: ReminderCategory, triggerAtMillis: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pendingIntent = buildPendingIntent(context, category)
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerAtMillis,
            pendingIntent,
        )
    }

    fun cancelCategory(context: Context, category: ReminderCategory) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(buildPendingIntent(context, category))
    }

    private fun buildPendingIntent(context: Context, category: ReminderCategory): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_CATEGORY_NAME, category.name)
        }
        return PendingIntent.getBroadcast(
            context,
            category.requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    fun nextWaterTriggerMillis(now: Calendar, settings: ReminderSettings): Long? {
        val interval = settings.waterIntervalMinutes.coerceAtLeast(15)
        val startMinutes = settings.waterStartHour * 60
        val endMinutes = settings.waterEndHour * 60
        val currentMinutes = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)

        val candidate = Calendar.getInstance().apply {
            timeInMillis = now.timeInMillis
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        if (currentMinutes < startMinutes) {
            candidate.set(Calendar.HOUR_OF_DAY, settings.waterStartHour)
            candidate.set(Calendar.MINUTE, 0)
            return candidate.timeInMillis
        }

        var nextSlot = startMinutes
        while (nextSlot <= endMinutes) {
            if (nextSlot > currentMinutes) {
                candidate.set(Calendar.HOUR_OF_DAY, nextSlot / 60)
                candidate.set(Calendar.MINUTE, nextSlot % 60)
                return candidate.timeInMillis
            }
            nextSlot += interval
        }

        // Tomorrow at waterStartHour
        candidate.add(Calendar.DAY_OF_YEAR, 1)
        candidate.set(Calendar.HOUR_OF_DAY, settings.waterStartHour)
        candidate.set(Calendar.MINUTE, 0)
        return candidate.timeInMillis
    }

    fun nextDietTriggerMillis(now: Calendar, settings: ReminderSettings): Long? {
        val slots = dietSlotHours(settings)
        if (slots.isEmpty()) return null
        val currentHour = now.get(Calendar.HOUR_OF_DAY)
        val candidate = Calendar.getInstance().apply {
            timeInMillis = now.timeInMillis
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val nextToday = slots.firstOrNull { it > currentHour }
        if (nextToday != null) {
            candidate.set(Calendar.HOUR_OF_DAY, nextToday)
            return candidate.timeInMillis
        }

        candidate.add(Calendar.DAY_OF_YEAR, 1)
        candidate.set(Calendar.HOUR_OF_DAY, slots.first())
        return candidate.timeInMillis
    }

    fun nextGymTriggerMillis(now: Calendar, settings: ReminderSettings): Long? {
        val sortedHours = settings.selectedGymHours.sorted()
        if (sortedHours.isEmpty()) return null
        val currentHour = now.get(Calendar.HOUR_OF_DAY)
        val candidate = Calendar.getInstance().apply {
            timeInMillis = now.timeInMillis
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val nextToday = sortedHours.firstOrNull { it > currentHour }
        if (nextToday != null) {
            candidate.set(Calendar.HOUR_OF_DAY, nextToday)
            return candidate.timeInMillis
        }

        candidate.add(Calendar.DAY_OF_YEAR, 1)
        candidate.set(Calendar.HOUR_OF_DAY, sortedHours.first())
        return candidate.timeInMillis
    }

    fun nextFeeTriggerMillis(
        now: Calendar,
        settings: ReminderSettings,
        isCurrentMonthFeePaid: Boolean,
    ): Long? {
        val currentDay = now.get(Calendar.DAY_OF_MONTH)
        val currentHour = now.get(Calendar.HOUR_OF_DAY)
        val reminderHour = settings.feeReminderHour

        val candidate = Calendar.getInstance().apply {
            timeInMillis = now.timeInMillis
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        if (!isCurrentMonthFeePaid && currentDay in 1..5) {
            if (currentHour < reminderHour) {
                candidate.set(Calendar.HOUR_OF_DAY, reminderHour)
                return candidate.timeInMillis
            } else if (currentDay < 5) {
                candidate.add(Calendar.DAY_OF_MONTH, 1)
                candidate.set(Calendar.HOUR_OF_DAY, reminderHour)
                return candidate.timeInMillis
            }
        }

        // Next month on the 1st
        candidate.add(Calendar.MONTH, 1)
        candidate.set(Calendar.DAY_OF_MONTH, 1)
        candidate.set(Calendar.HOUR_OF_DAY, reminderHour)
        return candidate.timeInMillis
    }

    fun dietSlotHours(settings: ReminderSettings): List<Int> {
        val step = settings.dietIntervalHours.coerceAtLeast(1)
        val hours = mutableListOf<Int>()
        var h = settings.dietStartHour
        while (h <= settings.dietEndHour) {
            hours.add(h)
            h += step
        }
        return hours
    }

    fun waterSlotLabels(settings: ReminderSettings): List<String> {
        val interval = settings.waterIntervalMinutes.coerceAtLeast(15)
        val startMin = settings.waterStartHour * 60
        val endMin = settings.waterEndHour * 60
        val result = mutableListOf<String>()
        var m = startMin
        while (m <= endMin) {
            result.add(formatTimeMinutes(m))
            m += interval
        }
        return result
    }

    fun formatHour(hour24: Int): String {
        val suffix = if (hour24 < 12) "AM" else "PM"
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        return "$hour12:00 $suffix"
    }

    fun formatTimeMinutes(totalMinutes: Int): String {
        val h24 = (totalMinutes / 60) % 24
        val min = totalMinutes % 60
        val suffix = if (h24 < 12) "AM" else "PM"
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        return String.format("%d:%02d %s", h12, min, suffix)
    }
}
