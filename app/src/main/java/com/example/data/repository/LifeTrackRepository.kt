package com.example.data.repository

import com.example.data.local.DietMealDao
import com.example.data.local.DietMealEntity
import com.example.data.local.FeeRecordDao
import com.example.data.local.FeeRecordEntity
import com.example.data.local.GymWorkoutDao
import com.example.data.local.GymWorkoutEntity
import com.example.data.local.LifeTrackDatabase
import com.example.data.local.NotificationHistoryDao
import com.example.data.local.NotificationHistoryEntity
import com.example.data.local.WaterLogDao
import com.example.data.local.WaterLogEntity
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class LifeTrackRepository(database: LifeTrackDatabase) {
    private val waterLogDao: WaterLogDao = database.waterLogDao()
    private val dietMealDao: DietMealDao = database.dietMealDao()
    private val gymWorkoutDao: GymWorkoutDao = database.gymWorkoutDao()
    private val feeRecordDao: FeeRecordDao = database.feeRecordDao()
    private val historyDao: NotificationHistoryDao = database.notificationHistoryDao()

    fun todayDateKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Calendar.getInstance().time)

    fun currentMonthKey(): String =
        SimpleDateFormat("yyyy-MM", Locale.US).format(Calendar.getInstance().time)

    fun currentMonthLabel(): String =
        SimpleDateFormat("MMMM yyyy", Locale.US).format(Calendar.getInstance().time)

    fun observeWaterLogs(dateKey: String = todayDateKey()): Flow<List<WaterLogEntity>> =
        waterLogDao.observeLogsForDate(dateKey)

    fun observeDietMeals(dateKey: String = todayDateKey()): Flow<List<DietMealEntity>> =
        dietMealDao.observeMealsForDate(dateKey)

    fun observeGymWorkouts(dateKey: String = todayDateKey()): Flow<List<GymWorkoutEntity>> =
        gymWorkoutDao.observeWorkoutsForDate(dateKey)

    fun observeFeeRecords(): Flow<List<FeeRecordEntity>> =
        feeRecordDao.observeAllFees()

    fun observeNotificationHistory(): Flow<List<NotificationHistoryEntity>> =
        historyDao.observeRecentHistory()

    suspend fun ensureDailyAndMonthlyBaseline(defaultFeeInr: Int) {
        val today = todayDateKey()
        if (dietMealDao.countMealsForDate(today) == 0) {
            val defaultMeals = listOf(
                DietMealEntity(
                    title = "Early Morning Breakfast",
                    mealSlotHour = 7,
                    calories = 420,
                    proteinGrams = 28,
                    notes = "Oats, eggs or sprouts + fruit",
                    dateKey = today,
                ),
                DietMealEntity(
                    title = "Mid-Morning Fuel",
                    mealSlotHour = 9,
                    calories = 220,
                    proteinGrams = 14,
                    notes = "Almonds, whey or Greek yogurt",
                    dateKey = today,
                ),
                DietMealEntity(
                    title = "Pre-Lunch Clean Snack",
                    mealSlotHour = 11,
                    calories = 180,
                    proteinGrams = 10,
                    notes = "Seasonal fruit & seeds",
                    dateKey = today,
                ),
                DietMealEntity(
                    title = "Power Lunch",
                    mealSlotHour = 13,
                    calories = 620,
                    proteinGrams = 42,
                    notes = "Lean protein, complex carbs & greens",
                    dateKey = today,
                ),
                DietMealEntity(
                    title = "Afternoon Nutrition",
                    mealSlotHour = 15,
                    calories = 240,
                    proteinGrams = 18,
                    notes = "Protein shake or boiled eggs",
                    dateKey = today,
                ),
                DietMealEntity(
                    title = "Pre-Workout Energy",
                    mealSlotHour = 17,
                    calories = 260,
                    proteinGrams = 12,
                    notes = "Banana, black coffee or oats",
                    dateKey = today,
                ),
                DietMealEntity(
                    title = "Recovery Dinner",
                    mealSlotHour = 19,
                    calories = 520,
                    proteinGrams = 38,
                    notes = "Grilled protein & steamed vegetables",
                    dateKey = today,
                ),
            )
            dietMealDao.insertMeals(defaultMeals)
        }

        val monthKey = currentMonthKey()
        if (feeRecordDao.getFeeForMonth(monthKey) == null) {
            feeRecordDao.insertFee(
                FeeRecordEntity(
                    monthKey = monthKey,
                    monthLabel = currentMonthLabel(),
                    amountInr = defaultFeeInr,
                    isPaid = false,
                    notes = "The Gladiator Multi Gym & Sports Academy — Due 1st–5th",
                )
            )
        }
    }

    suspend fun addWater(amountMl: Int) {
        waterLogDao.insertLog(
            WaterLogEntity(
                amountMl = amountMl,
                dateKey = todayDateKey(),
            )
        )
    }

    suspend fun deleteWaterLog(id: Int) {
        waterLogDao.deleteLogById(id)
    }

    suspend fun addDietMeal(
        title: String,
        mealSlotHour: Int,
        calories: Int,
        proteinGrams: Int,
        notes: String,
    ) {
        dietMealDao.insertMeal(
            DietMealEntity(
                title = title,
                mealSlotHour = mealSlotHour,
                calories = calories,
                proteinGrams = proteinGrams,
                notes = notes,
                dateKey = todayDateKey(),
            )
        )
    }

    suspend fun toggleDietMealCompleted(meal: DietMealEntity) {
        dietMealDao.updateMeal(meal.copy(isCompleted = !meal.isCompleted))
    }

    suspend fun deleteDietMeal(id: Int) {
        dietMealDao.deleteMealById(id)
    }

    suspend fun addGymWorkout(
        title: String,
        focusArea: String,
        scheduledHour: Int,
        durationMinutes: Int,
    ) {
        gymWorkoutDao.insertWorkout(
            GymWorkoutEntity(
                title = title,
                focusArea = focusArea,
                scheduledHour = scheduledHour,
                durationMinutes = durationMinutes,
                dateKey = todayDateKey(),
            )
        )
    }

    suspend fun toggleGymWorkoutCompleted(workout: GymWorkoutEntity) {
        gymWorkoutDao.updateWorkout(workout.copy(isCompleted = !workout.isCompleted))
    }

    suspend fun deleteGymWorkout(id: Int) {
        gymWorkoutDao.deleteWorkoutById(id)
    }

    suspend fun toggleFeePaid(record: FeeRecordEntity) {
        val nowPaid = !record.isPaid
        feeRecordDao.updateFee(
            record.copy(
                isPaid = nowPaid,
                paidTimestampMillis = if (nowPaid) System.currentTimeMillis() else null,
            )
        )
    }

    suspend fun addFeeMonthRecord(
        monthKey: String,
        monthLabel: String,
        amountInr: Int,
        isPaid: Boolean,
        notes: String,
    ) {
        feeRecordDao.insertFee(
            FeeRecordEntity(
                monthKey = monthKey,
                monthLabel = monthLabel,
                amountInr = amountInr,
                isPaid = isPaid,
                paidTimestampMillis = if (isPaid) System.currentTimeMillis() else null,
                notes = notes,
            )
        )
    }

    suspend fun updateCurrentMonthFeeAmount(amountInr: Int) {
        val current = feeRecordDao.getFeeForMonth(currentMonthKey()) ?: return
        feeRecordDao.updateFee(current.copy(amountInr = amountInr))
    }

    suspend fun isCurrentMonthFeePaid(): Boolean {
        return feeRecordDao.getFeeForMonth(currentMonthKey())?.isPaid ?: false
    }

    suspend fun recordNotification(category: String, title: String, message: String) {
        historyDao.insertHistory(
            NotificationHistoryEntity(
                category = category,
                title = title,
                message = message,
            )
        )
    }

    suspend fun clearNotificationHistory() {
        historyDao.clearHistory()
    }
}
