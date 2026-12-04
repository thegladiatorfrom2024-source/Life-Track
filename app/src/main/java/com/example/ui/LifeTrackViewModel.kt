package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.LifeTrackApplication
import com.example.data.local.DietMealEntity
import com.example.data.local.FeeRecordEntity
import com.example.data.local.GymWorkoutEntity
import com.example.data.local.NotificationHistoryEntity
import com.example.data.local.WaterLogEntity
import com.example.data.preferences.ReminderSettings
import com.example.notifications.NotificationHelper
import com.example.notifications.ReminderCategory
import com.example.notifications.ReminderScheduler
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class NextReminderInfo(
    val category: ReminderCategory,
    val label: String,
    val formattedTime: String,
    val triggerAtMillis: Long,
)

data class LifeTrackUiState(
    val settings: ReminderSettings = ReminderSettings(),
    val waterLogs: List<WaterLogEntity> = emptyList(),
    val totalWaterMl: Int = 0,
    val dietMeals: List<DietMealEntity> = emptyList(),
    val gymWorkouts: List<GymWorkoutEntity> = emptyList(),
    val feeRecords: List<FeeRecordEntity> = emptyList(),
    val notificationHistory: List<NotificationHistoryEntity> = emptyList(),
    val notificationPermissionGranted: Boolean = false,
    val nextReminders: List<NextReminderInfo> = emptyList(),
    val isDayInFeeWindow: Boolean = false,
    val currentDayOfMonth: Int = 1,
    val isLoading: Boolean = true,
) {
    val currentMonthFee: FeeRecordEntity?
        get() = feeRecords.firstOrNull()

    val completedMealsCount: Int
        get() = dietMeals.count { it.isCompleted }

    val totalCaloriesCompleted: Int
        get() = dietMeals.filter { it.isCompleted }.sumOf { it.calories }

    val totalProteinCompleted: Int
        get() = dietMeals.filter { it.isCompleted }.sumOf { it.proteinGrams }

    val completedWorkoutsCount: Int
        get() = gymWorkouts.count { it.isCompleted }
}

class LifeTrackViewModel @JvmOverloads constructor(
    application: Application,
) : AndroidViewModel(application) {

    private val app = application as LifeTrackApplication
    private val repository = app.repository
    private val preferences = app.preferencesRepository

    private val _permissionGranted = MutableStateFlow(
        NotificationHelper.hasNotificationPermission(application)
    )
    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    private val timeFormatter = SimpleDateFormat("h:mm a", Locale.US)
    private val dateTimeFormatter = SimpleDateFormat("MMM d, h:mm a", Locale.US)

    val uiState: StateFlow<LifeTrackUiState> = combine(
        preferences.settingsFlow,
        repository.observeWaterLogs(),
        repository.observeDietMeals(),
        repository.observeGymWorkouts(),
        repository.observeFeeRecords(),
        repository.observeNotificationHistory(),
        _permissionGranted,
    ) { values ->
        val settings = values[0] as ReminderSettings
        @Suppress("UNCHECKED_CAST")
        val waterLogs = values[1] as List<WaterLogEntity>
        @Suppress("UNCHECKED_CAST")
        val dietMeals = values[2] as List<DietMealEntity>
        @Suppress("UNCHECKED_CAST")
        val gymWorkouts = values[3] as List<GymWorkoutEntity>
        @Suppress("UNCHECKED_CAST")
        val feeRecords = values[4] as List<FeeRecordEntity>
        @Suppress("UNCHECKED_CAST")
        val history = values[5] as List<NotificationHistoryEntity>
        val hasPermission = values[6] as Boolean

        val now = Calendar.getInstance()
        val currentDay = now.get(Calendar.DAY_OF_MONTH)
        val currentMonthKey = repository.currentMonthKey()
        val currentFeePaid = feeRecords.firstOrNull { it.monthKey == currentMonthKey }?.isPaid ?: false

        val upcoming = buildNextReminders(now, settings, currentFeePaid)

        LifeTrackUiState(
            settings = settings,
            waterLogs = waterLogs,
            totalWaterMl = waterLogs.sumOf { it.amountMl },
            dietMeals = dietMeals,
            gymWorkouts = gymWorkouts,
            feeRecords = feeRecords,
            notificationHistory = history,
            notificationPermissionGranted = hasPermission,
            nextReminders = upcoming,
            isDayInFeeWindow = currentDay in 1..5,
            currentDayOfMonth = currentDay,
            isLoading = false,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LifeTrackUiState(),
    )

    init {
        viewModelScope.launch {
            val initialSettings = preferences.settingsFlow.first()
            repository.ensureDailyAndMonthlyBaseline(initialSettings.defaultFeeInr)
            syncAlarms()
        }
    }

    fun refreshPermissionStatus() {
        _permissionGranted.value = NotificationHelper.hasNotificationPermission(app)
    }

    private fun buildNextReminders(
        now: Calendar,
        settings: ReminderSettings,
        isCurrentMonthFeePaid: Boolean,
    ): List<NextReminderInfo> {
        if (!settings.masterNotificationsEnabled) return emptyList()
        val items = mutableListOf<NextReminderInfo>()

        if (settings.waterEnabled) {
            ReminderScheduler.nextWaterTriggerMillis(now, settings)?.let { ts ->
                items.add(
                    NextReminderInfo(
                        category = ReminderCategory.WATER,
                        label = "Drink Water",
                        formattedTime = timeFormatter.format(Date(ts)),
                        triggerAtMillis = ts,
                    )
                )
            }
        }
        if (settings.dietEnabled) {
            ReminderScheduler.nextDietTriggerMillis(now, settings)?.let { ts ->
                items.add(
                    NextReminderInfo(
                        category = ReminderCategory.DIET,
                        label = "Diet Meal",
                        formattedTime = timeFormatter.format(Date(ts)),
                        triggerAtMillis = ts,
                    )
                )
            }
        }
        if (settings.gymEnabled && settings.selectedGymHours.isNotEmpty()) {
            ReminderScheduler.nextGymTriggerMillis(now, settings)?.let { ts ->
                items.add(
                    NextReminderInfo(
                        category = ReminderCategory.GYM,
                        label = "Gladiator Gym",
                        formattedTime = timeFormatter.format(Date(ts)),
                        triggerAtMillis = ts,
                    )
                )
            }
        }
        if (settings.feeEnabled) {
            ReminderScheduler.nextFeeTriggerMillis(now, settings, isCurrentMonthFeePaid)?.let { ts ->
                items.add(
                    NextReminderInfo(
                        category = ReminderCategory.FEES,
                        label = if (isCurrentMonthFeePaid) "Next Month Fee" else "Monthly Fee Due",
                        formattedTime = dateTimeFormatter.format(Date(ts)),
                        triggerAtMillis = ts,
                    )
                )
            }
        }

        return items.sortedBy { it.triggerAtMillis }
    }

    private suspend fun syncAlarms() {
        val settings = preferences.settingsFlow.first()
        val isFeePaid = repository.isCurrentMonthFeePaid()
        ReminderScheduler.rescheduleAll(app, settings, isFeePaid)
    }

    fun addWater(amountMl: Int) {
        viewModelScope.launch {
            repository.addWater(amountMl)
            _snackbarEvents.tryEmit("+${amountMl} ml logged to hydration")
        }
    }

    fun deleteWaterLog(id: Int) {
        viewModelScope.launch {
            repository.deleteWaterLog(id)
        }
    }

    fun toggleDietMeal(meal: DietMealEntity) {
        viewModelScope.launch {
            repository.toggleDietMealCompleted(meal)
        }
    }

    fun addDietMeal(
        title: String,
        mealSlotHour: Int,
        calories: Int,
        proteinGrams: Int,
        notes: String,
    ) {
        viewModelScope.launch {
            repository.addDietMeal(
                title = title.trim(),
                mealSlotHour = mealSlotHour,
                calories = calories.coerceAtLeast(0),
                proteinGrams = proteinGrams.coerceAtLeast(0),
                notes = notes.trim(),
            )
            _snackbarEvents.tryEmit("Meal added to today's diet plan")
        }
    }

    fun deleteDietMeal(id: Int) {
        viewModelScope.launch {
            repository.deleteDietMeal(id)
        }
    }

    fun addGymWorkout(
        title: String,
        focusArea: String,
        scheduledHour: Int,
        durationMinutes: Int,
    ) {
        viewModelScope.launch {
            repository.addGymWorkout(
                title = title.trim(),
                focusArea = focusArea,
                scheduledHour = scheduledHour,
                durationMinutes = durationMinutes.coerceIn(10, 240),
            )
            _snackbarEvents.tryEmit("Gladiator session scheduled")
        }
    }

    fun toggleGymWorkout(workout: GymWorkoutEntity) {
        viewModelScope.launch {
            repository.toggleGymWorkoutCompleted(workout)
        }
    }

    fun deleteGymWorkout(id: Int) {
        viewModelScope.launch {
            repository.deleteGymWorkout(id)
        }
    }

    fun toggleFeePaid(record: FeeRecordEntity) {
        viewModelScope.launch {
            repository.toggleFeePaid(record)
            syncAlarms()
            val message = if (!record.isPaid) {
                "${record.monthLabel} fee marked as PAID"
            } else {
                "${record.monthLabel} fee marked pending"
            }
            _snackbarEvents.tryEmit(message)
        }
    }

    fun addFeeMonth(
        monthKey: String,
        monthLabel: String,
        amountInr: Int,
        isPaid: Boolean,
        notes: String,
    ) {
        viewModelScope.launch {
            repository.addFeeMonthRecord(
                monthKey = monthKey.trim(),
                monthLabel = monthLabel.trim(),
                amountInr = amountInr.coerceAtLeast(100),
                isPaid = isPaid,
                notes = notes.trim(),
            )
            syncAlarms()
            _snackbarEvents.tryEmit("Fee record saved")
        }
    }

    fun setMasterNotifications(enabled: Boolean) {
        viewModelScope.launch {
            preferences.updateMasterEnabled(enabled)
            syncAlarms()
        }
    }

    fun updateWaterSettings(
        enabled: Boolean? = null,
        intervalMinutes: Int? = null,
        endHour: Int? = null,
        goalMl: Int? = null,
    ) {
        viewModelScope.launch {
            preferences.updateWaterSettings(enabled, intervalMinutes, endHour, goalMl)
            syncAlarms()
        }
    }

    fun updateDietSettings(
        enabled: Boolean? = null,
        startHour: Int? = null,
        endHour: Int? = null,
    ) {
        viewModelScope.launch {
            preferences.updateDietSettings(enabled, startHour, endHour)
            syncAlarms()
        }
    }

    fun updateGymEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferences.updateGymEnabled(enabled)
            syncAlarms()
        }
    }

    fun toggleGymHour(hour: Int) {
        viewModelScope.launch {
            preferences.toggleGymHour(hour)
            syncAlarms()
        }
    }

    fun selectAllGymHours() {
        viewModelScope.launch {
            preferences.setGymHours(ReminderSettings.DEFAULT_GYM_HOURS)
            syncAlarms()
        }
    }

    fun updateFeeSettings(
        enabled: Boolean? = null,
        reminderHour: Int? = null,
        defaultAmountInr: Int? = null,
    ) {
        viewModelScope.launch {
            preferences.updateFeeSettings(enabled, reminderHour, defaultAmountInr)
            if (defaultAmountInr != null) {
                repository.updateCurrentMonthFeeAmount(defaultAmountInr)
            }
            syncAlarms()
        }
    }

    fun updateMemberName(name: String) {
        viewModelScope.launch {
            preferences.updateMemberName(name)
        }
    }

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch {
            preferences.updateDarkTheme(enabled)
        }
    }

    fun sendTestNotification(category: ReminderCategory) {
        viewModelScope.launch {
            val dispatched = NotificationHelper.showReminderNotification(app, category)
            repository.recordNotification(
                category = category.name,
                title = category.defaultTitle,
                message = category.defaultBody,
            )
            if (dispatched) {
                _snackbarEvents.tryEmit("Sent ${category.channelName} notification")
            } else {
                _snackbarEvents.tryEmit("Grant notification permission to display system alerts")
            }
        }
    }

    fun clearNotificationHistory() {
        viewModelScope.launch {
            repository.clearNotificationHistory()
            _snackbarEvents.tryEmit("Notification feed cleared")
        }
    }
}
