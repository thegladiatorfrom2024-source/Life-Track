package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        WaterLogEntity::class,
        DietMealEntity::class,
        GymWorkoutEntity::class,
        FeeRecordEntity::class,
        NotificationHistoryEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class LifeTrackDatabase : RoomDatabase() {
    abstract fun waterLogDao(): WaterLogDao
    abstract fun dietMealDao(): DietMealDao
    abstract fun gymWorkoutDao(): GymWorkoutDao
    abstract fun feeRecordDao(): FeeRecordDao
    abstract fun notificationHistoryDao(): NotificationHistoryDao

    companion object {
        @Volatile
        private var INSTANCE: LifeTrackDatabase? = null

        fun getInstance(context: Context): LifeTrackDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LifeTrackDatabase::class.java,
                    "lifetrack_gladiator.db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}
