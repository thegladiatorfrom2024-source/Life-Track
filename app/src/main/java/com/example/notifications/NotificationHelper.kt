package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

enum class ReminderCategory(
    val channelId: String,
    val channelName: String,
    val channelDescription: String,
    val requestCode: Int,
    val targetRoute: String,
    val defaultTitle: String,
    val defaultBody: String,
) {
    WATER(
        channelId = "lifetrack_water_channel",
        channelName = "Water Reminders",
        channelDescription = "Hydration alerts every 30 minutes until 8:00 PM",
        requestCode = 1001,
        targetRoute = "water",
        defaultTitle = "Hydration Check — LifeTrack",
        defaultBody = "Time to drink some water! Stay hydrated for peak Gladiator performance.",
    ),
    DIET(
        channelId = "lifetrack_diet_channel",
        channelName = "Diet Reminders",
        channelDescription = "Meal & nutrition reminders every 2 hours from 7:00 AM to 7:00 PM",
        requestCode = 1002,
        targetRoute = "diet",
        defaultTitle = "Nutrition Window — LifeTrack",
        defaultBody = "It's time for your diet! Fuel up with your scheduled meal.",
    ),
    GYM(
        channelId = "lifetrack_gym_channel",
        channelName = "Gladiator Gym Schedule",
        channelDescription = "Training reminders for The Gladiator Multi Gym & Sports Academy",
        requestCode = 1003,
        targetRoute = "gym",
        defaultTitle = "The Gladiator Multi Gym",
        defaultBody = "Time for gym! Step into the arena and crush your session.",
    ),
    FEES(
        channelId = "lifetrack_fees_channel",
        channelName = "Monthly Fee Reminders",
        channelDescription = "Academy membership reminders from the 1st to 5th of every month",
        requestCode = 1004,
        targetRoute = "fees",
        defaultTitle = "Academy Membership Fee",
        defaultBody = "Don't forget to pay your monthly fees! Due between 1st and 5th.",
    ),
}

object NotificationHelper {
    const val EXTRA_TARGET_ROUTE = "extra_target_route"

    fun createNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            ReminderCategory.entries.forEach { category ->
                val importance = if (category == ReminderCategory.FEES || category == ReminderCategory.GYM) {
                    NotificationManager.IMPORTANCE_HIGH
                } else {
                    NotificationManager.IMPORTANCE_DEFAULT
                }
                val channel = NotificationChannel(
                    category.channelId,
                    category.channelName,
                    importance,
                ).apply {
                    description = category.channelDescription
                    enableVibration(true)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showReminderNotification(
        context: Context,
        category: ReminderCategory,
        customTitle: String? = null,
        customBody: String? = null,
    ): Boolean {
        createNotificationChannels(context)
        if (!hasNotificationPermission(context)) {
            return false
        }

        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_TARGET_ROUTE, category.targetRoute)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            category.requestCode,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val title = customTitle ?: category.defaultTitle
        val body = customBody ?: category.defaultBody

        val notification = NotificationCompat.Builder(context, category.channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(
                if (category == ReminderCategory.FEES || category == ReminderCategory.GYM) {
                    NotificationCompat.PRIORITY_HIGH
                } else {
                    NotificationCompat.PRIORITY_DEFAULT
                }
            )
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        return try {
            NotificationManagerCompat.from(context).notify(
                category.requestCode + (System.currentTimeMillis() % 1000).toInt(),
                notification,
            )
            true
        } catch (_: SecurityException) {
            false
        }
    }
}
