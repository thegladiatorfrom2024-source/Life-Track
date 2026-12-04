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
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.notifications.ReminderCategory
import com.example.notifications.ReminderScheduler
import com.example.ui.LifeTrackUiState
import com.example.ui.components.ArcProgressGauge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.TestAlertButton
import com.example.ui.theme.HydrationCyan
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WaterTrackerScreen(
    uiState: LifeTrackUiState,
    onAddWater: (Int) -> Unit,
    onDeleteLog: (Int) -> Unit,
    onToggleWaterReminder: (Boolean) -> Unit,
    onSelectIntervalMinutes: (Int) -> Unit,
    onSendTestNotification: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showCustomDialog by remember { mutableStateOf(false) }
    var customAmountText by remember { mutableStateOf("350") }
    val timeFormatter = SimpleDateFormat("h:mm a", Locale.US)

    val goal = uiState.settings.waterGoalMl.coerceAtLeast(500)
    val progress = uiState.totalWaterMl.toFloat() / goal
    val slotLabels = remember(
        uiState.settings.waterIntervalMinutes,
        uiState.settings.waterStartHour,
        uiState.settings.waterEndHour,
    ) {
        ReminderScheduler.waterSlotLabels(uiState.settings)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Hydration Progress Hero
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, HydrationCyan.copy(alpha = 0.4f)),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    ArcProgressGauge(
                        progress = progress,
                        color = HydrationCyan,
                        trackColor = HydrationCyan.copy(alpha = 0.15f),
                        centerValue = "${uiState.totalWaterMl}",
                        centerLabel = "of $goal ml",
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Reminders every ${uiState.settings.waterIntervalMinutes} min • Stops at ${ReminderScheduler.formatHour(uiState.settings.waterEndHour)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = HydrationCyan,
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf(250, 500, 750).forEach { amount ->
                            Button(
                                onClick = { onAddWater(amount) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = HydrationCyan,
                                    contentColor = Color(0xFF041C21),
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("add_water_$amount"),
                            ) {
                                Text("+${amount}ml", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = { showCustomDialog = true },
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("add_water_custom_button"),
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Custom ml")
                        }
                        TestAlertButton(
                            label = "Test Alert",
                            accentColor = HydrationCyan,
                            testTag = "test_water_alert_button",
                            onClick = onSendTestNotification,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        // Reminder Schedule Config
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Water Push Alerts",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "\"${ReminderCategory.WATER.defaultBody}\"",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = uiState.settings.waterEnabled,
                            onCheckedChange = onToggleWaterReminder,
                            modifier = Modifier.testTag("water_reminder_switch"),
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Interval Frequency",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(30, 45, 60).forEach { mins ->
                            val selected = uiState.settings.waterIntervalMinutes == mins
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectIntervalMinutes(mins) },
                                label = { Text("Every $mins min") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = HydrationCyan.copy(alpha = 0.2f),
                                    selectedLabelColor = HydrationCyan,
                                ),
                                modifier = Modifier.testTag("water_interval_${mins}_chip"),
                            )
                        }
                    }
                }
            }
        }

        // Daily Reminder Windows Until 8 PM
        item {
            SectionHeader(title = "Today's Alert Slots (${slotLabels.size})")
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                slotLabels.forEach { slot ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                    ) {
                        Text(
                            text = slot,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                }
            }
        }

        // Logged Hydration Entries
        item {
            SectionHeader(title = "Today's Water Logs (${uiState.waterLogs.size})")
        }

        if (uiState.waterLogs.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Filled.WaterDrop,
                    title = "No Water Logged Yet Today",
                    message = "Tap +250ml or +500ml above to start tracking your daily hydration.",
                    accentColor = HydrationCyan,
                )
            }
        } else {
            items(uiState.waterLogs, key = { it.id }) { log ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.WaterDrop,
                                contentDescription = null,
                                tint = HydrationCyan,
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "${log.amountMl} ml",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = timeFormatter.format(Date(log.timestampMillis)),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        IconButton(
                            onClick = { onDeleteLog(log.id) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("delete_water_log_${log.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = "Delete water entry",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCustomDialog) {
        AlertDialog(
            onDismissRequest = { showCustomDialog = false },
            title = { Text("Add Custom Water") },
            text = {
                OutlinedTextField(
                    value = customAmountText,
                    onValueChange = { customAmountText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Amount (ml)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.testTag("custom_water_input"),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val ml = customAmountText.toIntOrNull()?.coerceIn(50, 3000) ?: 250
                        onAddWater(ml)
                        showCustomDialog = false
                    },
                    modifier = Modifier.testTag("confirm_custom_water_button"),
                ) {
                    Text("Log Water")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomDialog = false }) {
                    Text("Cancel")
                }
            },
        )
    }
}
