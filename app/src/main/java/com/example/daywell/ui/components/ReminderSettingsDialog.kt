package com.example.daywell.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.daywell.ui.theme.CharcoalDark
import com.example.daywell.ui.theme.CharcoalMedium
import com.example.daywell.ui.theme.SageContainer
import com.example.daywell.ui.theme.SagePrimary
import com.example.daywell.ui.theme.SubtleBorder
import com.example.daywell.ui.theme.WarmCardSurface

@Composable
fun ReminderSettingsDialog(
    initialEnabled: Boolean,
    initialHour: Int,
    initialMinute: Int,
    onDismiss: () -> Unit,
    onSave: (enabled: Boolean, hour: Int, minute: Int) -> Unit
) {
    var enabled by remember { mutableStateOf(initialEnabled) }
    var selectedHour by remember { mutableFloatStateOf(initialHour.toFloat()) }
    var selectedMinute by remember { mutableFloatStateOf(initialMinute.toFloat()) }

    val formattedTime = String.format("%02d:%02d", selectedHour.toInt(), selectedMinute.toInt())

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WarmCardSurface,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = "Daily Reminders",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = CharcoalDark
                )
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Enable Reminders",
                        style = MaterialTheme.typography.bodyMedium.copy(color = CharcoalDark)
                    )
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
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Reminder Time: $formattedTime",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Medium,
                            color = SagePrimary
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Hour: ${selectedHour.toInt()}:00",
                        style = MaterialTheme.typography.labelSmall.copy(color = CharcoalMedium)
                    )
                    Slider(
                        value = selectedHour,
                        onValueChange = { selectedHour = it },
                        valueRange = 0f..23f,
                        steps = 22,
                        colors = SliderDefaults.colors(
                            thumbColor = SagePrimary,
                            activeTrackColor = SagePrimary,
                            inactiveTrackColor = SageContainer
                        )
                    )

                    Text(
                        text = "Minute: ${selectedMinute.toInt()}",
                        style = MaterialTheme.typography.labelSmall.copy(color = CharcoalMedium)
                    )
                    Slider(
                        value = selectedMinute,
                        onValueChange = { selectedMinute = it },
                        valueRange = 0f..55f,
                        steps = 10,
                        colors = SliderDefaults.colors(
                            thumbColor = SagePrimary,
                            activeTrackColor = SagePrimary,
                            inactiveTrackColor = SageContainer
                        )
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(enabled, selectedHour.toInt(), selectedMinute.toInt())
                },
                colors = ButtonDefaults.buttonColors(containerColor = SagePrimary),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Cancel", color = CharcoalMedium)
            }
        }
    )
}
