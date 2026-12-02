package com.example.daywell.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.daywell.ui.theme.BotanicalTint
import com.example.daywell.ui.theme.CharcoalDark
import com.example.daywell.ui.theme.CharcoalMedium
import com.example.daywell.ui.theme.CharcoalMuted
import com.example.daywell.ui.theme.SagePrimary
import com.example.daywell.ui.theme.SubtleBorder
import com.example.daywell.ui.theme.WarmCardSurface

@Composable
fun ReminderSettingsDialog(
    initialEnabled: Boolean,
    initialMode: String = "3_TIMES",
    onDismiss: () -> Unit,
    onSave: (enabled: Boolean, mode: String) -> Unit
) {
    var enabled by remember { mutableStateOf(initialEnabled) }
    var mode by remember { mutableStateOf(if (initialMode == "1_TIME") "1_TIME" else "3_TIMES") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WarmCardSurface,
        shape = RoundedCornerShape(24.dp),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = BotanicalTint,
                    modifier = Modifier.size(38.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.NotificationsActive,
                        contentDescription = null,
                        tint = SagePrimary,
                        modifier = Modifier.padding(8.dp)
                    )
                }
                Text(
                    text = "Habit Reminders",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = CharcoalDark,
                        fontSize = 20.sp
                    )
                )
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Enable / Disable Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Daily Reminders",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = CharcoalDark
                            )
                        )
                        Text(
                            text = if (enabled) "Reminders are active" else "Notifications paused",
                            style = MaterialTheme.typography.bodySmall.copy(color = CharcoalMuted)
                        )
                    }
                    Switch(
                        checked = enabled,
                        onCheckedChange = { enabled = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = WarmCardSurface,
                            checkedTrackColor = SagePrimary,
                            uncheckedTrackColor = SubtleBorder
                        )
                    )
                }

                if (enabled) {
                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = "Frequency",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = CharcoalDark
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Option 1: 3 notifications a day
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { mode = "3_TIMES" },
                        shape = RoundedCornerShape(16.dp),
                        color = if (mode == "3_TIMES") BotanicalTint else WarmCardSurface,
                        border = BorderStroke(
                            1.5.dp,
                            if (mode == "3_TIMES") SagePrimary else SubtleBorder
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "3x Daily",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = CharcoalDark
                                        )
                                    )
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = SagePrimary
                                    ) {
                                        Text(
                                            text = "Recommended",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = Color.White,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Morning (8:30 AM), Midday (2:00 PM), and Evening (8:00 PM)",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = CharcoalMedium,
                                        fontSize = 12.sp,
                                        lineHeight = 16.sp
                                    )
                                )
                            }
                            if (mode == "3_TIMES") {
                                Icon(
                                    imageVector = Icons.Outlined.Check,
                                    contentDescription = null,
                                    tint = SagePrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Option 2: 1 notification a day
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { mode = "1_TIME" },
                        shape = RoundedCornerShape(16.dp),
                        color = if (mode == "1_TIME") BotanicalTint else WarmCardSurface,
                        border = BorderStroke(
                            1.5.dp,
                            if (mode == "1_TIME") SagePrimary else SubtleBorder
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "1x Daily (Mindful)",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = CharcoalDark
                                    )
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Evening streak check-in at 8:00 PM only",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = CharcoalMedium,
                                        fontSize = 12.sp
                                    )
                                )
                            }
                            if (mode == "1_TIME") {
                                Icon(
                                    imageVector = Icons.Outlined.Check,
                                    contentDescription = null,
                                    tint = SagePrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Smart Protection Note
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = BotanicalTint.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.SelfImprovement,
                                contentDescription = null,
                                tint = SagePrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Smart check: Automatically skips or congratulates you if your daily habits are already 100% completed.",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = CharcoalMedium,
                                    fontSize = 11.5.sp,
                                    lineHeight = 15.sp
                                )
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(enabled, mode) },
                colors = ButtonDefaults.buttonColors(containerColor = SagePrimary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Save", fontWeight = FontWeight.Bold, color = Color.White)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Cancel", color = CharcoalMedium)
            }
        }
    )
}
