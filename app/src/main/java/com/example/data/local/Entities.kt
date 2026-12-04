package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "water_logs")
data class WaterLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val amountMl: Int,
    val dateKey: String,
    val timestampMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "diet_meals")
data class DietMealEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val mealSlotHour: Int,
    val calories: Int,
    val proteinGrams: Int,
    val notes: String = "",
    val isCompleted: Boolean = false,
    val dateKey: String,
    val timestampMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "gym_workouts")
data class GymWorkoutEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val focusArea: String,
    val scheduledHour: Int,
    val durationMinutes: Int,
    val isCompleted: Boolean = false,
    val dateKey: String,
    val timestampMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "fee_records")
data class FeeRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val monthKey: String,
    val monthLabel: String,
    val amountInr: Int,
    val isPaid: Boolean = false,
    val paidTimestampMillis: Long? = null,
    val notes: String = "Monthly Academy Membership (1st–5th)",
)

@Entity(tableName = "notification_history")
data class NotificationHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val category: String,
    val title: String,
    val message: String,
    val timestampMillis: Long = System.currentTimeMillis(),
)
