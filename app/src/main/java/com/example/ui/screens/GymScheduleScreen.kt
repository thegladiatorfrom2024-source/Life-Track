package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.local.GymWorkoutEntity
import com.example.data.preferences.ReminderSettings
import com.example.notifications.ReminderCategory
import com.example.notifications.ReminderScheduler
import com.example.ui.LifeTrackUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.TestAlertButton
import com.example.ui.theme.GladiatorGold

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GymScheduleScreen(
    uiState: LifeTrackUiState,
    onToggleGymEnabled: (Boolean) -> Unit,
    onToggleGymHour: (Int) -> Unit,
    onSelectAllGymHours: () -> Unit,
    onAddWorkout: (title: String, focus: String, hour: Int, durationMin: Int) -> Unit,
    onToggleWorkout: (GymWorkoutEntity) -> Unit,
    onDeleteWorkout: (Int) -> Unit,
    onSendTestNotification: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var workoutTitle by remember { mutableStateOf("") }
    var focusArea by remember { mutableStateOf("Strength & Hypertrophy") }
    var durationText by remember { mutableStateOf("60") }
    var selectedHour by remember { mutableIntStateOf(6) }

    val morningSlots = listOf(5, 6, 7, 8, 9)
    val eveningSlots = listOf(16, 17, 18, 19, 20)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Gladiator Gym Schedule Hero
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, GladiatorGold.copy(alpha = 0.45f)),
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "THE GLADIATOR ARENA",
                                style = MaterialTheme.typography.labelMedium,
                                color = GladiatorGold,
                            )
                            Text(
                                text = "${uiState.settings.selectedGymHours.size} Active Alert Slots",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "\"${ReminderCategory.GYM.defaultBody}\"",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = uiState.settings.gymEnabled,
                            onCheckedChange = onToggleGymEnabled,
                            modifier = Modifier.testTag("gym_reminder_switch"),
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = { showAddDialog = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GladiatorGold,
                                contentColor = Color(0xFF1A1200),
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("add_gym_workout_button"),
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Log Session", fontWeight = FontWeight.Bold)
                        }
                        TestAlertButton(
                            label = "Test Alert",
                            accentColor = GladiatorGold,
                            testTag = "test_gym_alert_button",
                            onClick = onSendTestNotification,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        // Morning & Evening Selectable Gym Slots (10 total)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Select Gym Reminder Times",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        TextButton(
                            onClick = onSelectAllGymHours,
                            modifier = Modifier.testTag("select_all_gym_slots_button"),
                        ) {
                            Text("Enable All 10", color = GladiatorGold)
                        }
                    }

                    Text(
                        text = "Morning Sessions (5 AM – 9 AM)",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        morningSlots.forEach { hour ->
                            val selected = hour in uiState.settings.selectedGymHours
                            FilterChip(
                                selected = selected,
                                onClick = { onToggleGymHour(hour) },
                                label = { Text(ReminderScheduler.formatHour(hour)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GladiatorGold.copy(alpha = 0.22f),
                                    selectedLabelColor = GladiatorGold,
                                ),
                                modifier = Modifier.testTag("gym_slot_chip_$hour"),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Evening Sessions (4 PM – 8 PM)",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        eveningSlots.forEach { hour ->
                            val selected = hour in uiState.settings.selectedGymHours
                            FilterChip(
                                selected = selected,
                                onClick = { onToggleGymHour(hour) },
                                label = { Text(ReminderScheduler.formatHour(hour)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GladiatorGold.copy(alpha = 0.22f),
                                    selectedLabelColor = GladiatorGold,
                                ),
                                modifier = Modifier.testTag("gym_slot_chip_$hour"),
                            )
                        }
                    }
                }
            }
        }

        // Today's Workouts
        item {
            SectionHeader(title = "Today's Training Sessions")
        }

        if (uiState.gymWorkouts.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Filled.FitnessCenter,
                    title = "No Training Sessions Logged Today",
                    message = "Tap Log Session to schedule your Gladiator strength, boxing, or conditioning workout.",
                    accentColor = GladiatorGold,
                )
            }
        } else {
            items(uiState.gymWorkouts, key = { it.id }) { workout ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = if (workout.isCompleted) {
                        BorderStroke(1.dp, GladiatorGold.copy(alpha = 0.5f))
                    } else {
                        null
                    },
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(
                            checked = workout.isCompleted,
                            onCheckedChange = { onToggleWorkout(workout) },
                            colors = CheckboxDefaults.colors(checkedColor = GladiatorGold),
                            modifier = Modifier.testTag("gym_workout_checkbox_${workout.id}"),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${ReminderScheduler.formatHour(workout.scheduledHour)} • ${workout.focusArea}",
                                style = MaterialTheme.typography.labelMedium,
                                color = GladiatorGold,
                            )
                            Text(
                                text = workout.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                textDecoration = if (workout.isCompleted) TextDecoration.LineThrough else null,
                            )
                            Text(
                                text = "${workout.durationMinutes} min target",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(
                            onClick = { onDeleteWorkout(workout.id) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("delete_gym_workout_${workout.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = "Delete workout",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        val focusOptions = listOf(
            "Strength & Hypertrophy",
            "Boxing & Sports Conditioning",
            "Cardio & Agility",
            "Core & Mobility",
        )
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Log Gladiator Workout") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = workoutTitle,
                        onValueChange = { workoutTitle = it },
                        label = { Text("Workout Title") },
                        placeholder = { Text("e.g. Push Day + Heavy Bag") },
                        singleLine = true,
                        modifier = Modifier.testTag("gym_title_input"),
                    )
                    OutlinedTextField(
                        value = durationText,
                        onValueChange = { durationText = it.filter { c -> c.isDigit() } },
                        label = { Text("Duration (minutes)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                    )
                    Text("Focus Area", style = MaterialTheme.typography.labelLarge)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        focusOptions.forEach { area ->
                            FilterChip(
                                selected = focusArea == area,
                                onClick = { focusArea = area },
                                label = { Text(area) },
                            )
                        }
                    }
                    Text("Time Slot", style = MaterialTheme.typography.labelLarge)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        ReminderSettings.ALL_GYM_SLOT_HOURS.forEach { hr ->
                            FilterChip(
                                selected = selectedHour == hr,
                                onClick = { selectedHour = hr },
                                label = { Text("${if (hr > 12) hr - 12 else hr}${if (hr < 12) "A" else "P"}") },
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (workoutTitle.isNotBlank()) {
                            onAddWorkout(
                                workoutTitle,
                                focusArea,
                                selectedHour,
                                durationText.toIntOrNull() ?: 60,
                            )
                            workoutTitle = ""
                            showAddDialog = false
                        }
                    },
                    modifier = Modifier.testTag("confirm_add_workout_button"),
                ) {
                    Text("Save Workout")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel")
                }
            },
        )
    }
}
