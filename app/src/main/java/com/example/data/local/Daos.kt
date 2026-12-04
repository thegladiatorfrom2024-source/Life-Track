package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface WaterLogDao {
    @Query("SELECT * FROM water_logs WHERE dateKey = :dateKey ORDER BY timestampMillis DESC")
    fun observeLogsForDate(dateKey: String): Flow<List<WaterLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: WaterLogEntity)

    @Query("DELETE FROM water_logs WHERE id = :id")
    suspend fun deleteLogById(id: Int)
}

@Dao
interface DietMealDao {
    @Query("SELECT * FROM diet_meals WHERE dateKey = :dateKey ORDER BY mealSlotHour ASC, id ASC")
    fun observeMealsForDate(dateKey: String): Flow<List<DietMealEntity>>

    @Query("SELECT COUNT(*) FROM diet_meals WHERE dateKey = :dateKey")
    suspend fun countMealsForDate(dateKey: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeal(meal: DietMealEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeals(meals: List<DietMealEntity>)

    @Update
    suspend fun updateMeal(meal: DietMealEntity)

    @Query("DELETE FROM diet_meals WHERE id = :id")
    suspend fun deleteMealById(id: Int)
}

@Dao
interface GymWorkoutDao {
    @Query("SELECT * FROM gym_workouts WHERE dateKey = :dateKey ORDER BY scheduledHour ASC, id ASC")
    fun observeWorkoutsForDate(dateKey: String): Flow<List<GymWorkoutEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkout(workout: GymWorkoutEntity)

    @Update
    suspend fun updateWorkout(workout: GymWorkoutEntity)

    @Query("DELETE FROM gym_workouts WHERE id = :id")
    suspend fun deleteWorkoutById(id: Int)
}

@Dao
interface FeeRecordDao {
    @Query("SELECT * FROM fee_records ORDER BY monthKey DESC")
    fun observeAllFees(): Flow<List<FeeRecordEntity>>

    @Query("SELECT * FROM fee_records WHERE monthKey = :monthKey LIMIT 1")
    suspend fun getFeeForMonth(monthKey: String): FeeRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFee(fee: FeeRecordEntity)

    @Update
    suspend fun updateFee(fee: FeeRecordEntity)
}

@Dao
interface NotificationHistoryDao {
    @Query("SELECT * FROM notification_history ORDER BY timestampMillis DESC LIMIT 40")
    fun observeRecentHistory(): Flow<List<NotificationHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(entry: NotificationHistoryEntity)

    @Query("DELETE FROM notification_history")
    suspend fun clearHistory()
}
