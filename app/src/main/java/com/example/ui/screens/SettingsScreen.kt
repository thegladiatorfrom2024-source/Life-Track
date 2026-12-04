package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.notifications.ReminderCategory
import com.example.notifications.ReminderScheduler
import com.example.ui.LifeTrackUiState
import com.example.ui.components.SectionHeader
import com.example.ui.components.TestAlertButton
import com.example.ui.components.categoryColor
import com.example.ui.theme.GladiatorGold
import com.example.ui.theme.VitalityEmerald

@Composable
fun SettingsScreen(
    uiState: LifeTrackUiState,
    onRequestPermission: () -> Unit,
    onUpdateMasterEnabled: (Boolean) -> Unit,
    onUpdateWaterCutoffHour: (Int) -> Unit,
    onUpdateWaterGoalMl: (Int) -> Unit,
    onUpdateFeeAmount: (Int) -> Unit,
    onUpdateMemberName: (String) -> Unit,
    onToggleDarkTheme: (Boolean) -> Unit,
    onSendTestAlert: (ReminderCategory) -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var nameDraft by remember(uiState.settings.memberName) {
        mutableStateOf(uiState.settings.memberName)
    }
    var feeDraft by remember(uiState.settings.defaultFeeInr) {
        mutableStateOf(uiState.settings.defaultFeeInr.toString())
    }
    var waterGoalDraft by remember(uiState.settings.waterGoalMl) {
        mutableStateOf(uiState.settings.waterGoalMl.toString())
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Academy Branding & Profile Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, GladiatorGold.copy(alpha = 0.45f)),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.gladiator_logo),
                            contentDescription = "The Gladiator Multi Gym & Sports Academy logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .border(2.dp, GladiatorGold, CircleShape),
                        )
                        Column {
                            Text(
                                text = "THE GLADIATOR",
                                style = MaterialTheme.typography.headlineMedium,
                                color = GladiatorGold,
                            )
                            Text(
                                text = "Multi Gym & Sports Academy, Kuttichal",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = nameDraft,
                            onValueChange = { nameDraft = it },
                            label = { Text("Athlete Name") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("member_name_input"),
                        )
                        Button(
                            onClick = { onUpdateMemberName(nameDraft) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("save_member_name_button"),
                        ) {
                            Text("Save")
                        }
                    }
                }
            }
        }

        // Permission & Master Notification Toggle
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                imageVector = if (uiState.notificationPermissionGranted) {
                                    Icons.Filled.Verified
                                } else {
                                    Icons.Filled.NotificationsActive
                                },
                                contentDescription = null,
                                tint = if (uiState.notificationPermissionGranted) {
                                    VitalityEmerald
                                } else {
                                    MaterialTheme.colorScheme.error
                                },
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (uiState.notificationPermissionGranted) {
                                        "Notification Permission Granted"
                                    } else {
                                        "Notification Permission Needed"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "Remembers your alert preferences across sessions & reboots.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        if (!uiState.notificationPermissionGranted) {
                            Button(
                                onClick = onRequestPermission,
                                modifier = Modifier.testTag("settings_grant_permission_button"),
                            ) {
                                Text("Allow")
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Master Reminder Engine",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Controls all scheduled Water, Diet, Gym & Fee alarms",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = uiState.settings.masterNotificationsEnabled,
                            onCheckedChange = onUpdateMasterEnabled,
                            modifier = Modifier.testTag("master_notifications_switch"),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Gladiator Dark Arena Theme",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Switch between Arena Dark and Daylight mode",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = uiState.settings.darkThemeEnabled,
                            onCheckedChange = onToggleDarkTheme,
                            modifier = Modifier.testTag("dark_theme_switch"),
                        )
                    }
                }
            }
        }

        // Schedule Parameters
        item {
            SectionHeader(title = "Schedule Preferences")
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "Water Cutoff Time (Default 8:00 PM)",
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(19, 20, 21, 22).forEach { hr ->
                            FilterChip(
                                selected = uiState.settings.waterEndHour == hr,
                                onClick = { onUpdateWaterCutoffHour(hr) },
                                label = { Text(ReminderScheduler.formatHour(hr)) },
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = waterGoalDraft,
                            onValueChange = { waterGoalDraft = it.filter { c -> c.isDigit() } },
                            label = { Text("Daily Water Goal (ml)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        Button(
                            onClick = {
                                val goal = waterGoalDraft.toIntOrNull()?.coerceIn(1000, 6000) ?: 3000
                                onUpdateWaterGoalMl(goal)
                            },
                            modifier = Modifier.minimumInteractiveComponentSize(),
                        ) {
                            Text("Apply")
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = feeDraft,
                            onValueChange = { feeDraft = it.filter { c -> c.isDigit() } },
                            label = { Text("Monthly Gym Fee (₹)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        Button(
                            onClick = {
                                val fee = feeDraft.toIntOrNull()?.coerceAtLeast(100) ?: 1500
                                onUpdateFeeAmount(fee)
                            },
                            modifier = Modifier.minimumInteractiveComponentSize(),
                        ) {
                            Text("Apply")
                        }
                    }
                }
            }
        }

        // Test All Notification Channels
        item {
            SectionHeader(title = "Test Notification Channels")
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ReminderCategory.entries.forEach { cat ->
                    TestAlertButton(
                        label = "Send ${cat.channelName}",
                        accentColor = categoryColor(cat),
                        testTag = "settings_test_${cat.name.lowercase()}",
                        onClick = { onSendTestAlert(cat) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
                OutlinedButton(
                    onClick = onClearHistory,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("clear_notification_history_button"),
                ) {
                    Icon(Icons.Filled.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Clear Notification Activity Log")
                }
            }
        }
    }
}
