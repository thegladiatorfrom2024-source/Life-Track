package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import com.example.data.local.DietMealEntity
import com.example.notifications.ReminderCategory
import com.example.notifications.ReminderScheduler
import com.example.ui.LifeTrackUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.TestAlertButton
import com.example.ui.theme.VitalityEmerald

@Composable
fun DietTrackerScreen(
    uiState: LifeTrackUiState,
    onToggleMeal: (DietMealEntity) -> Unit,
    onAddMeal: (title: String, hour: Int, calories: Int, protein: Int, notes: String) -> Unit,
    onDeleteMeal: (Int) -> Unit,
    onToggleDietReminder: (Boolean) -> Unit,
    onSendTestNotification: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var mealTitle by remember { mutableStateOf("") }
    var mealCalories by remember { mutableStateOf("350") }
    var mealProtein by remember { mutableStateOf("25") }
    var mealNotes by remember { mutableStateOf("") }
    var selectedHour by remember { mutableIntStateOf(13) }

    val dietSlots = remember(uiState.settings.dietStartHour, uiState.settings.dietEndHour) {
        ReminderScheduler.dietSlotHours(uiState.settings)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Nutrition Overview Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, VitalityEmerald.copy(alpha = 0.4f)),
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "DAILY NUTRITION",
                                style = MaterialTheme.typography.labelMedium,
                                color = VitalityEmerald,
                            )
                            Text(
                                text = "${uiState.completedMealsCount} of ${uiState.dietMeals.size} Meals Done",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = VitalityEmerald.copy(alpha = 0.16f),
                        ) {
                            Text(
                                text = "7 AM – 7 PM",
                                style = MaterialTheme.typography.labelMedium,
                                color = VitalityEmerald,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.weight(1f),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "${uiState.totalCaloriesCompleted} kcal",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "Calories Consumed",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.weight(1f),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "${uiState.totalProteinCompleted} g",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = VitalityEmerald,
                                )
                                Text(
                                    text = "Protein Intake",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = { showAddDialog = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VitalityEmerald,
                                contentColor = Color(0xFF042211),
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("add_diet_meal_button"),
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add Meal", fontWeight = FontWeight.Bold)
                        }
                        TestAlertButton(
                            label = "Test Alert",
                            accentColor = VitalityEmerald,
                            testTag = "test_diet_alert_button",
                            onClick = onSendTestNotification,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        // Diet Reminder Control Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Every 2 Hours Diet Alerts",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "\"${ReminderCategory.DIET.defaultBody}\" (${dietSlots.joinToString(", ") { ReminderScheduler.formatHour(it) }})",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = uiState.settings.dietEnabled,
                        onCheckedChange = onToggleDietReminder,
                        modifier = Modifier.testTag("diet_reminder_switch"),
                    )
                }
            }
        }

        // Scheduled Meals List
        item {
            SectionHeader(title = "Today's Meal Schedule")
        }

        if (uiState.dietMeals.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Filled.Restaurant,
                    title = "No Meals Scheduled",
                    message = "Tap Add Meal above to plan your 2-hour nutrition targets.",
                    accentColor = VitalityEmerald,
                )
            }
        } else {
            items(uiState.dietMeals, key = { it.id }) { meal ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = if (meal.isCompleted) {
                        BorderStroke(1.dp, VitalityEmerald.copy(alpha = 0.5f))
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
                            checked = meal.isCompleted,
                            onCheckedChange = { onToggleMeal(meal) },
                            colors = CheckboxDefaults.colors(checkedColor = VitalityEmerald),
                            modifier = Modifier.testTag("diet_meal_checkbox_${meal.id}"),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = ReminderScheduler.formatHour(meal.mealSlotHour),
                                style = MaterialTheme.typography.labelMedium,
                                color = VitalityEmerald,
                            )
                            Text(
                                text = meal.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                textDecoration = if (meal.isCompleted) TextDecoration.LineThrough else null,
                            )
                            Text(
                                text = "${meal.calories} kcal • ${meal.proteinGrams}g protein" +
                                    if (meal.notes.isNotBlank()) " • ${meal.notes}" else "",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(
                            onClick = { onDeleteMeal(meal.id) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("delete_diet_meal_${meal.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = "Delete meal",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Diet Meal") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = mealTitle,
                        onValueChange = { mealTitle = it },
                        label = { Text("Meal Name") },
                        placeholder = { Text("e.g. Grilled Chicken Bowl") },
                        singleLine = true,
                        modifier = Modifier.testTag("diet_title_input"),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = mealCalories,
                            onValueChange = { mealCalories = it.filter { c -> c.isDigit() } },
                            label = { Text("Calories") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = mealProtein,
                            onValueChange = { mealProtein = it.filter { c -> c.isDigit() } },
                            label = { Text("Protein (g)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    OutlinedTextField(
                        value = mealNotes,
                        onValueChange = { mealNotes = it },
                        label = { Text("Notes (optional)") },
                        singleLine = true,
                    )
                    Text(
                        text = "Reminder Slot",
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(7, 11, 13, 17, 19).forEach { hr ->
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
                        if (mealTitle.isNotBlank()) {
                            onAddMeal(
                                mealTitle,
                                selectedHour,
                                mealCalories.toIntOrNull() ?: 300,
                                mealProtein.toIntOrNull() ?: 20,
                                mealNotes,
                            )
                            mealTitle = ""
                            mealNotes = ""
                            showAddDialog = false
                        }
                    },
                    modifier = Modifier.testTag("confirm_add_meal_button"),
                ) {
                    Text("Save Meal")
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
