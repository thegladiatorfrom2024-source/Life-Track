package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "lifetrack_prefs")

data class ReminderSettings(
    val masterNotificationsEnabled: Boolean = true,
    val waterEnabled: Boolean = true,
    val waterIntervalMinutes: Int = 30,
    val waterStartHour: Int = 7,
    val waterEndHour: Int = 20, // 8:00 PM
    val waterGoalMl: Int = 3000,
    val dietEnabled: Boolean = true,
    val dietIntervalHours: Int = 2,
    val dietStartHour: Int = 7, // 7:00 AM
    val dietEndHour: Int = 19, // 7:00 PM
    val gymEnabled: Boolean = true,
    val selectedGymHours: Set<Int> = DEFAULT_GYM_HOURS,
    val feeEnabled: Boolean = true,
    val feeReminderHour: Int = 9,
    val defaultFeeInr: Int = 1500,
    val memberName: String = "Gladiator Athlete",
    val darkThemeEnabled: Boolean = true,
) {
    companion object {
        val DEFAULT_GYM_HOURS: Set<Int> = setOf(5, 6, 7, 8, 9, 16, 17, 18, 19, 20)
        val ALL_GYM_SLOT_HOURS: List<Int> = listOf(5, 6, 7, 8, 9, 16, 17, 18, 19, 20)
    }
}

class ReminderPreferencesRepository(private val context: Context) {

    private object Keys {
        val MASTER_ENABLED = booleanPreferencesKey("master_notifications_enabled")
        val WATER_ENABLED = booleanPreferencesKey("water_enabled")
        val WATER_INTERVAL_MINUTES = intPreferencesKey("water_interval_minutes")
        val WATER_START_HOUR = intPreferencesKey("water_start_hour")
        val WATER_END_HOUR = intPreferencesKey("water_end_hour")
        val WATER_GOAL_ML = intPreferencesKey("water_goal_ml")
        val DIET_ENABLED = booleanPreferencesKey("diet_enabled")
        val DIET_INTERVAL_HOURS = intPreferencesKey("diet_interval_hours")
        val DIET_START_HOUR = intPreferencesKey("diet_start_hour")
        val DIET_END_HOUR = intPreferencesKey("diet_end_hour")
        val GYM_ENABLED = booleanPreferencesKey("gym_enabled")
        val GYM_HOURS = stringSetPreferencesKey("gym_hours")
        val FEE_ENABLED = booleanPreferencesKey("fee_enabled")
        val FEE_REMINDER_HOUR = intPreferencesKey("fee_reminder_hour")
        val DEFAULT_FEE_INR = intPreferencesKey("default_fee_inr")
        val MEMBER_NAME = stringPreferencesKey("member_name")
        val DARK_THEME = booleanPreferencesKey("dark_theme_enabled")
    }

    val settingsFlow: Flow<ReminderSettings> = context.dataStore.data.map { prefs ->
        val rawGymHours = prefs[Keys.GYM_HOURS]
        val parsedGymHours = rawGymHours
            ?.mapNotNull { it.toIntOrNull() }
            ?.toSet()
            ?: ReminderSettings.DEFAULT_GYM_HOURS

        ReminderSettings(
            masterNotificationsEnabled = prefs[Keys.MASTER_ENABLED] ?: true,
            waterEnabled = prefs[Keys.WATER_ENABLED] ?: true,
            waterIntervalMinutes = prefs[Keys.WATER_INTERVAL_MINUTES] ?: 30,
            waterStartHour = prefs[Keys.WATER_START_HOUR] ?: 7,
            waterEndHour = prefs[Keys.WATER_END_HOUR] ?: 20,
            waterGoalMl = prefs[Keys.WATER_GOAL_ML] ?: 3000,
            dietEnabled = prefs[Keys.DIET_ENABLED] ?: true,
            dietIntervalHours = prefs[Keys.DIET_INTERVAL_HOURS] ?: 2,
            dietStartHour = prefs[Keys.DIET_START_HOUR] ?: 7,
            dietEndHour = prefs[Keys.DIET_END_HOUR] ?: 19,
            gymEnabled = prefs[Keys.GYM_ENABLED] ?: true,
            selectedGymHours = parsedGymHours,
            feeEnabled = prefs[Keys.FEE_ENABLED] ?: true,
            feeReminderHour = prefs[Keys.FEE_REMINDER_HOUR] ?: 9,
            defaultFeeInr = prefs[Keys.DEFAULT_FEE_INR] ?: 1500,
            memberName = prefs[Keys.MEMBER_NAME] ?: "Gladiator Athlete",
            darkThemeEnabled = prefs[Keys.DARK_THEME] ?: true,
        )
    }

    suspend fun updateMasterEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.MASTER_ENABLED] = enabled }
    }

    suspend fun updateWaterSettings(
        enabled: Boolean? = null,
        intervalMinutes: Int? = null,
        endHour: Int? = null,
        goalMl: Int? = null,
    ) {
        context.dataStore.edit { prefs ->
            enabled?.let { prefs[Keys.WATER_ENABLED] = it }
            intervalMinutes?.let { prefs[Keys.WATER_INTERVAL_MINUTES] = it }
            endHour?.let { prefs[Keys.WATER_END_HOUR] = it }
            goalMl?.let { prefs[Keys.WATER_GOAL_ML] = it }
        }
    }

    suspend fun updateDietSettings(
        enabled: Boolean? = null,
        startHour: Int? = null,
        endHour: Int? = null,
    ) {
        context.dataStore.edit { prefs ->
            enabled?.let { prefs[Keys.DIET_ENABLED] = it }
            startHour?.let { prefs[Keys.DIET_START_HOUR] = it }
            endHour?.let { prefs[Keys.DIET_END_HOUR] = it }
        }
    }

    suspend fun updateGymEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.GYM_ENABLED] = enabled }
    }

    suspend fun toggleGymHour(hour: Int) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.GYM_HOURS]
                ?.mapNotNull { it.toIntOrNull() }
                ?.toMutableSet()
                ?: ReminderSettings.DEFAULT_GYM_HOURS.toMutableSet()
            if (hour in current) {
                current.remove(hour)
            } else {
                current.add(hour)
            }
            prefs[Keys.GYM_HOURS] = current.map { it.toString() }.toSet()
        }
    }

    suspend fun setGymHours(hours: Set<Int>) {
        context.dataStore.edit { prefs ->
            prefs[Keys.GYM_HOURS] = hours.map { it.toString() }.toSet()
        }
    }

    suspend fun updateFeeSettings(
        enabled: Boolean? = null,
        reminderHour: Int? = null,
        defaultAmountInr: Int? = null,
    ) {
        context.dataStore.edit { prefs ->
            enabled?.let { prefs[Keys.FEE_ENABLED] = it }
            reminderHour?.let { prefs[Keys.FEE_REMINDER_HOUR] = it }
            defaultAmountInr?.let { prefs[Keys.DEFAULT_FEE_INR] = it }
        }
    }

    suspend fun updateMemberName(name: String) {
        context.dataStore.edit { it[Keys.MEMBER_NAME] = name.ifBlank { "Gladiator Athlete" } }
    }

    suspend fun updateDarkTheme(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_THEME] = enabled }
    }
}
