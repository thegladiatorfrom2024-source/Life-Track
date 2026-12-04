package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.notifications.ReminderCategory
import com.example.ui.LifeTrackUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PermissionBannerCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.categoryColor
import com.example.ui.components.categoryIcon
import com.example.ui.theme.ArenaCrimson
import com.example.ui.theme.GladiatorGold
import com.example.ui.theme.HydrationCyan
import com.example.ui.theme.VitalityEmerald
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    uiState: LifeTrackUiState,
    onRequestNotificationPermission: () -> Unit,
    onQuickAddWater: (Int) -> Unit,
    onNavigateToRoute: (String) -> Unit,
    onSendTestAlert: (ReminderCategory) -> Unit,
    modifier: Modifier = Modifier,
) {
    val timeFormat = SimpleDateFormat("h:mm a", Locale.US)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (!uiState.notificationPermissionGranted) {
            item {
                PermissionBannerCard(onRequestPermission = onRequestNotificationPermission)
            }
        }

        // Academy Branded Hero Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, GladiatorGold.copy(alpha = 0.45f)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFF0E131D),
                                    Color(0xFF1F1808),
                                )
                            )
                        )
                        .padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.gladiator_logo),
                            contentDescription = "The Gladiator Multi Gym & Sports Academy Kuttichal Crest",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(84.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .border(2.dp, GladiatorGold, RoundedCornerShape(16.dp)),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "THE GLADIATOR",
                                style = MaterialTheme.typography.headlineLarge,
                                color = GladiatorGold,
                            )
                            Text(
                                text = "MULTI GYM & SPORTS ACADEMY • KUTTICHAL",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Welcome, ${uiState.settings.memberName}",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                            )
                            Text(
                                text = if (uiState.settings.masterNotificationsEnabled) {
                                    "All daily & monthly schedules armed"
                                } else {
                                    "Master reminders paused"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (uiState.settings.masterNotificationsEnabled) {
                                    VitalityEmerald
                                } else {
                                    ArenaCrimson
                                },
                            )
                        }
                    }
                }
            }
        }

        // Monthly Fee Due Alert Banner (1st - 5th or unpaid)
        val currentFee = uiState.currentMonthFee
        if (currentFee != null && !currentFee.isPaid) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateToRoute("fees") }
                        .testTag("dashboard_fee_alert_card"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = ArenaCrimson.copy(alpha = 0.14f),
                    ),
                    border = BorderStroke(1.dp, ArenaCrimson.copy(alpha = 0.5f)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Warning,
                            contentDescription = "Monthly fee due",
                            tint = ArenaCrimson,
                            modifier = Modifier.size(28.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (uiState.isDayInFeeWindow) {
                                    "Fee Reminder Window Active (1st–5th)"
                                } else {
                                    "${currentFee.monthLabel} Fee Pending"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "₹${currentFee.amountInr} • Tap to review or mark as paid",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Surface(
                            color = ArenaCrimson,
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Text(
                                text = "PAY",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }
        }

        // Today's 4 Routine Pillar Summary Grid
        item {
            SectionHeader(title = "Today's Routine")
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                RoutineMetricCard(
                    title = "Water",
                    metric = "${uiState.totalWaterMl} ml",
                    subtitle = "Goal ${uiState.settings.waterGoalMl} ml • Every ${uiState.settings.waterIntervalMinutes}m",
                    progress = uiState.totalWaterMl.toFloat() / uiState.settings.waterGoalMl.coerceAtLeast(1),
                    accentColor = HydrationCyan,
                    icon = categoryIcon(ReminderCategory.WATER),
                    testTag = "card_water_summary",
                    onClick = { onNavigateToRoute("water") },
                    modifier = Modifier.weight(1f),
                )
                RoutineMetricCard(
                    title = "Diet",
                    metric = "${uiState.completedMealsCount}/${uiState.dietMeals.size}",
                    subtitle = "${uiState.totalCaloriesCompleted} kcal • 7AM–7PM",
                    progress = if (uiState.dietMeals.isEmpty()) 0f else {
                        uiState.completedMealsCount.toFloat() / uiState.dietMeals.size
                    },
                    accentColor = VitalityEmerald,
                    icon = categoryIcon(ReminderCategory.DIET),
                    testTag = "card_diet_summary",
                    onClick = { onNavigateToRoute("diet") },
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                RoutineMetricCard(
                    title = "Gym",
                    metric = "${uiState.settings.selectedGymHours.size} slots",
                    subtitle = "${uiState.completedWorkoutsCount} logged today",
                    progress = if (uiState.gymWorkouts.isEmpty()) 0f else {
                        uiState.completedWorkoutsCount.toFloat() / uiState.gymWorkouts.size
                    },
                    accentColor = GladiatorGold,
                    icon = categoryIcon(ReminderCategory.GYM),
                    testTag = "card_gym_summary",
                    onClick = { onNavigateToRoute("gym") },
                    modifier = Modifier.weight(1f),
                )
                RoutineMetricCard(
                    title = "Fees",
                    metric = if (currentFee?.isPaid == true) "PAID" else "DUE",
                    subtitle = "1st–5th monthly alert",
                    progress = if (currentFee?.isPaid == true) 1f else 0.2f,
                    accentColor = if (currentFee?.isPaid == true) VitalityEmerald else ArenaCrimson,
                    icon = categoryIcon(ReminderCategory.FEES),
                    testTag = "card_fee_summary",
                    onClick = { onNavigateToRoute("fees") },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Quick Actions Strip
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Quick Hydration Log",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Water alerts stop at 8:00 PM",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilledTonalButton(
                            onClick = { onQuickAddWater(250) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("dashboard_quick_water_250"),
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("250ml")
                        }
                        Button(
                            onClick = { onQuickAddWater(500) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = HydrationCyan,
                                contentColor = Color(0xFF041C21),
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("dashboard_quick_water_500"),
                        ) {
                            Text("500ml", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Upcoming Schedule Queue
        item {
            SectionHeader(
                title = "Next Scheduled Alerts",
                actionLabel = "Configure",
                onActionClick = { onNavigateToRoute("settings") },
            )
        }

        if (uiState.nextReminders.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Filled.Schedule,
                    title = "No Active Reminders",
                    message = "Enable master or category notifications in Settings to arm your daily schedule.",
                    accentColor = GladiatorGold,
                )
            }
        } else {
            items(uiState.nextReminders, key = { it.category.name }) { reminder ->
                val accent = categoryColor(reminder.category)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateToRoute(reminder.category.targetRoute) }
                        .testTag("upcoming_reminder_${reminder.category.name.lowercase()}"),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(accent.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = categoryIcon(reminder.category),
                                contentDescription = reminder.label,
                                tint = accent,
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = reminder.label,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = reminder.category.defaultBody,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = reminder.formattedTime,
                                style = MaterialTheme.typography.labelMedium,
                                color = accent,
                                fontWeight = FontWeight.Bold,
                            )
                            androidx.compose.material3.TextButton(
                                onClick = { onSendTestAlert(reminder.category) },
                                modifier = Modifier.testTag("test_alert_${reminder.category.name.lowercase()}"),
                            ) {
                                Text("Test", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }

        // Recent Notification Activity Feed
        item {
            SectionHeader(title = "Recent Notification Log")
        }

        if (uiState.notificationHistory.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Filled.Notifications,
                    title = "No Alerts Dispatched Yet",
                    message = "Tap any Test button or wait for your next scheduled reminder to see live delivery logs here.",
                    accentColor = HydrationCyan,
                )
            }
        } else {
            items(uiState.notificationHistory.take(8), key = { it.id }) { entry ->
                val cat = ReminderCategory.entries.firstOrNull { it.name == entry.category }
                    ?: ReminderCategory.WATER
                val accent = categoryColor(cat)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(20.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = entry.title,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = entry.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Text(
                            text = timeFormat.format(Date(entry.timestampMillis)),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RoutineMetricCard(
    title: String,
    metric: String,
    subtitle: String,
    progress: Float,
    accentColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = metric,
                style = MaterialTheme.typography.headlineLarge,
                color = accentColor,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                color = accentColor,
                trackColor = accentColor.copy(alpha = 0.16f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
            )
        }
    }
}
