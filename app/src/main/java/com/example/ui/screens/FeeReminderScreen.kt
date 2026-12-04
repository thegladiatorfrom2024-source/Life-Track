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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import com.example.data.local.FeeRecordEntity
import com.example.notifications.ReminderCategory
import com.example.ui.LifeTrackUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.TestAlertButton
import com.example.ui.theme.ArenaCrimson
import com.example.ui.theme.GladiatorGold
import com.example.ui.theme.VitalityEmerald
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun FeeReminderScreen(
    uiState: LifeTrackUiState,
    onToggleFeePaid: (FeeRecordEntity) -> Unit,
    onAddFeeMonth: (monthKey: String, monthLabel: String, amount: Int, isPaid: Boolean, notes: String) -> Unit,
    onToggleFeeReminder: (Boolean) -> Unit,
    onSendTestNotification: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showAddDialog by remember { mutableStateOf(false) }
    val nextMonthCal = remember {
        Calendar.getInstance().apply { add(Calendar.MONTH, 1) }
    }
    var monthKeyInput by remember {
        mutableStateOf(SimpleDateFormat("yyyy-MM", Locale.US).format(nextMonthCal.time))
    }
    var monthLabelInput by remember {
        mutableStateOf(SimpleDateFormat("MMMM yyyy", Locale.US).format(nextMonthCal.time))
    }
    var amountInput by remember { mutableStateOf(uiState.settings.defaultFeeInr.toString()) }
    var notesInput by remember { mutableStateOf("The Gladiator Multi Gym — Monthly Fee") }

    val dateFormatter = SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.US)
    val currentFee = uiState.currentMonthFee

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Current Month Fee Status Card
        if (currentFee != null) {
            val statusColor = if (currentFee.isPaid) VitalityEmerald else ArenaCrimson
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.55f)),
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = "MONTHLY ACADEMY FEE",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = GladiatorGold,
                                )
                                Text(
                                    text = currentFee.monthLabel,
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = statusColor.copy(alpha = 0.16f),
                            ) {
                                Text(
                                    text = if (currentFee.isPaid) "PAID" else "DUE 1st–5th",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = statusColor,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "₹${currentFee.amountInr}",
                            style = MaterialTheme.typography.displayMedium,
                            color = statusColor,
                        )
                        Text(
                            text = currentFee.notes,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        if (currentFee.isPaid && currentFee.paidTimestampMillis != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Paid on ${dateFormatter.format(Date(currentFee.paidTimestampMillis))}",
                                style = MaterialTheme.typography.labelMedium,
                                color = VitalityEmerald,
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Button(
                                onClick = { onToggleFeePaid(currentFee) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (currentFee.isPaid) {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    } else {
                                        VitalityEmerald
                                    },
                                    contentColor = if (currentFee.isPaid) {
                                        MaterialTheme.colorScheme.onSurface
                                    } else {
                                        Color(0xFF042211)
                                    },
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("toggle_current_fee_paid_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (currentFee.isPaid) "Mark Unpaid" else "Mark as Paid",
                                    fontWeight = FontWeight.Bold,
                                )
                            }

                            TestAlertButton(
                                label = "Test Alert",
                                accentColor = ArenaCrimson,
                                testTag = "test_fee_alert_button",
                                onClick = onSendTestNotification,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }

        // 1st-5th Monthly Reminder Window Config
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
                            text = "1st–5th Auto Fee Alerts",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "\"${ReminderCategory.FEES.defaultBody}\" Automatically pauses once marked paid for the month.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = uiState.settings.feeEnabled,
                        onCheckedChange = onToggleFeeReminder,
                        modifier = Modifier.testTag("fee_reminder_switch"),
                    )
                }
            }
        }

        // Add Payment / Month Record Button
        item {
            SectionHeader(
                title = "Payment Ledger",
                actionLabel = "Add Month",
                onActionClick = { showAddDialog = true },
            )
        }

        if (uiState.feeRecords.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Filled.Payments,
                    title = "No Fee Records",
                    message = "Monthly fee records for The Gladiator Multi Gym will appear here.",
                    accentColor = ArenaCrimson,
                )
            }
        } else {
            items(uiState.feeRecords, key = { it.id }) { record ->
                val accent = if (record.isPaid) VitalityEmerald else ArenaCrimson
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                imageVector = if (record.isPaid) Icons.Filled.CheckCircle else Icons.Filled.Schedule,
                                contentDescription = if (record.isPaid) "Paid" else "Pending",
                                tint = accent,
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "${record.monthLabel} — ₹${record.amountInr}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = if (record.isPaid && record.paidTimestampMillis != null) {
                                        "Paid ${dateFormatter.format(Date(record.paidTimestampMillis))}"
                                    } else {
                                        "Due 1st–5th • ${record.notes}"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        OutlinedButton(
                            onClick = { onToggleFeePaid(record) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("fee_record_toggle_${record.id}"),
                        ) {
                            Text(if (record.isPaid) "Paid" else "Pay")
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Monthly Fee Record") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = monthLabelInput,
                        onValueChange = { monthLabelInput = it },
                        label = { Text("Month Label") },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = monthKeyInput,
                        onValueChange = { monthKeyInput = it },
                        label = { Text("Month Key (YYYY-MM)") },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = amountInput,
                        onValueChange = { amountInput = it.filter { c -> c.isDigit() } },
                        label = { Text("Amount (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = notesInput,
                        onValueChange = { notesInput = it },
                        label = { Text("Notes") },
                        singleLine = true,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (monthLabelInput.isNotBlank() && monthKeyInput.isNotBlank()) {
                            onAddFeeMonth(
                                monthKeyInput,
                                monthLabelInput,
                                amountInput.toIntOrNull() ?: uiState.settings.defaultFeeInr,
                                false,
                                notesInput,
                            )
                            showAddDialog = false
                        }
                    },
                    modifier = Modifier.testTag("confirm_add_fee_button"),
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Save Record")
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
