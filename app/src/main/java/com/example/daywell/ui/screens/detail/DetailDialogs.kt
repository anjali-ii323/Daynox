package com.example.daywell.ui.screens.detail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.OpenInFull
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.daywell.domain.model.ActivityItem
import com.example.daywell.domain.model.StreakInsights
import com.example.daywell.ui.components.FullscreenPhotoViewer
import com.example.daywell.ui.theme.BotanicalTint
import com.example.daywell.ui.theme.CharcoalDark
import com.example.daywell.ui.theme.CharcoalMedium
import com.example.daywell.ui.theme.CharcoalMuted
import com.example.daywell.ui.theme.ErrorMuted
import com.example.daywell.ui.theme.SageContainer
import com.example.daywell.ui.theme.SagePrimary
import com.example.daywell.ui.theme.StreakGold
import com.example.daywell.ui.theme.SubtleBorder
import com.example.daywell.ui.theme.WarmBeigeSurface
import com.example.daywell.ui.theme.WarmCardSurface
import java.io.File
import java.time.LocalDate

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WeeklyPlanDialog(
    activity: ActivityItem,
    onDismiss: () -> Unit,
    onSave: (targetDays: Int, scheduledDays: Set<Int>) -> Unit
) {
    var targetDays by remember { mutableFloatStateOf(activity.targetDaysPerWeek.toFloat()) }
    var scheduledDays by remember { mutableStateOf(activity.scheduledDaysOfWeek) }

    val daysMap = listOf(
        1 to "Mon",
        2 to "Tue",
        3 to "Wed",
        4 to "Thu",
        5 to "Fri",
        6 to "Sat",
        7 to "Sun"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WarmCardSurface,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = "Weekly Plan",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = CharcoalDark
                )
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Weekly Target: ${targetDays.toInt()} days / week",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium,
                        color = SagePrimary
                    )
                )

                Slider(
                    value = targetDays,
                    onValueChange = { targetDays = it },
                    valueRange = 1f..7f,
                    steps = 5,
                    colors = SliderDefaults.colors(
                        thumbColor = SagePrimary,
                        activeTrackColor = SagePrimary,
                        inactiveTrackColor = SageContainer
                    )
                )

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Scheduled Days",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = CharcoalDark
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    daysMap.forEach { (dayVal, dayLabel) ->
                        val isSelected = scheduledDays.contains(dayVal)
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) SagePrimary else WarmBeigeSurface,
                            border = BorderStroke(1.dp, if (isSelected) SagePrimary else SubtleBorder),
                            modifier = Modifier.clickable {
                                scheduledDays = if (isSelected) {
                                    if (scheduledDays.size > 1) scheduledDays - dayVal else scheduledDays
                                } else {
                                    scheduledDays + dayVal
                                }
                            }
                        ) {
                            Text(
                                text = dayLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Medium,
                                    color = if (isSelected) Color.White else CharcoalMedium
                                ),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(targetDays.toInt(), scheduledDays) },
                colors = ButtonDefaults.buttonColors(containerColor = SagePrimary),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Save Plan", color = Color.White)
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

@Composable
fun StreakInsightsDialog(
    insights: StreakInsights?,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WarmCardSurface,
        shape = RoundedCornerShape(22.dp),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Streak Insights",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = CharcoalDark,
                        fontSize = 18.sp
                    )
                )
                IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = CharcoalMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        },
        text = {
            if (insights == null) {
                Text("No data available yet.", style = MaterialTheme.typography.bodyMedium)
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // 1. Hero Streak Cards (Side-by-side in soft-tinted cards)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HeroStatCard(
                            title = "Current Streak",
                            value = "${insights.currentStreak} ${if (insights.currentStreak == 1) "day" else "days"}",
                            icon = Icons.Outlined.LocalFireDepartment,
                            iconTint = SagePrimary,
                            modifier = Modifier.weight(1f)
                        )
                        HeroStatCard(
                            title = "Longest Streak",
                            value = "${insights.longestStreak} ${if (insights.longestStreak == 1) "day" else "days"}",
                            icon = Icons.Outlined.EmojiEvents,
                            iconTint = StreakGold,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // 2. Visual Progress Bars for Rates
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = WarmBeigeSurface),
                        border = BorderStroke(1.dp, SubtleBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            val weeklyPct = (insights.weeklyCompletionRate * 100).toInt().coerceIn(0, 100)
                            RateProgressBar(label = "Weekly Consistency", percent = weeklyPct)

                            val monthlyPct = (insights.monthlyCompletionRate * 100).toInt().coerceIn(0, 100)
                            RateProgressBar(label = "Monthly Consistency", percent = monthlyPct)
                        }
                    }

                    // 3. Total Completions + Day Rhythm (Mini 7-day dot indicator)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = WarmBeigeSurface),
                        border = BorderStroke(1.dp, SubtleBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Total Check-ins",
                                        style = MaterialTheme.typography.labelSmall.copy(color = CharcoalMuted)
                                    )
                                    Text(
                                        text = "${insights.totalCompletions} times",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = CharcoalDark,
                                            fontSize = 15.sp
                                        )
                                    )
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "Most Active Day",
                                        style = MaterialTheme.typography.labelSmall.copy(color = CharcoalMuted)
                                    )
                                    Text(
                                        text = insights.bestDayOfWeek,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            color = SagePrimary,
                                            fontSize = 14.sp
                                        )
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Mini 7-day rhythm dots (M T W T F S S)
                            MiniWeekRhythmRow(bestDay = insights.bestDayOfWeek)
                        }
                    }

                    // 4. Milestone Progress Footer Callout
                    val nextMilestone = when {
                        insights.currentStreak < 7 -> 7
                        insights.currentStreak < 14 -> 14
                        insights.currentStreak < 21 -> 21
                        insights.currentStreak < 30 -> 30
                        insights.currentStreak < 60 -> 60
                        insights.currentStreak < 100 -> 100
                        else -> ((insights.currentStreak / 50) + 1) * 50
                    }
                    val daysRemaining = (nextMilestone - insights.currentStreak).coerceAtLeast(1)

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = BotanicalTint,
                        border = BorderStroke(1.dp, SagePrimary.copy(alpha = 0.25f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.TrendingUp,
                                contentDescription = null,
                                tint = SagePrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "$daysRemaining more ${if (daysRemaining == 1) "day" else "days"} to unlock your $nextMilestone-Day Streak milestone",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = SagePrimary,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 11.5.sp
                                )
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            // Close Button with High-Contrast White Text (#FFFFFF) against SagePrimary
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = SagePrimary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
            ) {
                Text(
                    text = "Close",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }
        }
    )
}

@Composable
private fun HeroStatCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = BotanicalTint),
        border = BorderStroke(1.dp, SagePrimary.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = CharcoalDark,
                    fontSize = 15.sp
                )
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = CharcoalMuted,
                    fontSize = 10.5.sp
                )
            )
        }
    }
}

@Composable
private fun RateProgressBar(label: String, percent: Int) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = CharcoalMedium,
                    fontSize = 12.sp
                )
            )
            Text(
                text = "$percent%",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = SagePrimary,
                    fontSize = 12.sp
                )
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { percent / 100f },
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = SagePrimary,
            trackColor = BotanicalTint
        )
    }
}

@Composable
private fun MiniWeekRhythmRow(bestDay: String) {
    val days = listOf("M", "T", "W", "T", "F", "S", "S")
    val fullDays = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        days.forEachIndexed { i, label ->
            val isMostActive = fullDays[i].equals(bestDay, ignoreCase = true)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        color = if (isMostActive) SagePrimary else CharcoalMuted,
                        fontWeight = if (isMostActive) FontWeight.Bold else FontWeight.Normal
                    )
                )
                Spacer(modifier = Modifier.height(3.dp))
                Box(
                    modifier = Modifier
                        .size(if (isMostActive) 10.dp else 8.dp)
                        .clip(CircleShape)
                        .background(if (isMostActive) SagePrimary else SubtleBorder)
                )
            }
        }
    }
}

@Composable
fun EditActivityDialog(
    activity: ActivityItem,
    onDismiss: () -> Unit,
    onSave: (name: String, description: String, category: String) -> Unit,
    onArchive: () -> Unit,
    onDelete: () -> Unit
) {
    var name by remember {
        mutableStateOf(activity.name.trim().replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() })
    }
    var description by remember { mutableStateOf(activity.description) }
    var category by remember { mutableStateOf(activity.category) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WarmCardSurface,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = "Edit Activity",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = CharcoalDark
                )
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Activity Name") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SagePrimary,
                        unfocusedBorderColor = SubtleBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description (Optional)") },
                    maxLines = 2,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SagePrimary,
                        unfocusedBorderColor = SubtleBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SagePrimary,
                        unfocusedBorderColor = SubtleBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedButton(
                        onClick = onArchive,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CharcoalMedium)
                    ) {
                        Icon(Icons.Outlined.Archive, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Archive", fontSize = 12.sp)
                    }

                    OutlinedButton(
                        onClick = onDelete,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorMuted),
                        border = BorderStroke(1.dp, ErrorMuted.copy(alpha = 0.5f))
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Delete", fontSize = 12.sp)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        val formattedName = name.trim().replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
                        onSave(formattedName, description.trim(), category.trim())
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = SagePrimary),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Save Changes", color = Color.White)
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

@Composable
fun PhotoPreviewDialog(
    photoPath: String?,
    date: LocalDate,
    onDismiss: () -> Unit,
    onRemovePhoto: () -> Unit
) {
    var showFullscreenLightbox by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WarmCardSurface,
        shape = RoundedCornerShape(20.dp),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Proof: $date",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = CharcoalDark
                    )
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = CharcoalMedium)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (photoPath != null && File(photoPath).exists()) {
                    // Uncropped photo container using ContentScale.Fit with corner expand button
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(BotanicalTint)
                            .clickable { showFullscreenLightbox = true },
                        contentAlignment = Alignment.Center
                    ) {
                        AsyncImage(
                            model = File(photoPath),
                            contentDescription = "Photo Proof",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit
                        )

                        // Translucent corner expand button
                        Surface(
                            modifier = Modifier
                                .padding(8.dp)
                                .size(32.dp)
                                .align(Alignment.TopEnd),
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.5f)
                        ) {
                            IconButton(
                                onClick = { showFullscreenLightbox = true },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.OpenInFull,
                                    contentDescription = "Fullscreen Lightbox",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(WarmBeigeSurface),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Photo could not be loaded", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        },
        confirmButton = {
            OutlinedButton(
                onClick = onRemovePhoto,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorMuted),
                border = BorderStroke(1.dp, ErrorMuted.copy(alpha = 0.5f))
            ) {
                Text("Remove Photo")
            }
        },
        dismissButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = SagePrimary),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Done", color = Color.White)
            }
        }
    )

    if (showFullscreenLightbox && photoPath != null) {
        FullscreenPhotoViewer(
            photoUri = photoPath,
            title = "Proof Check-in",
            subtitle = date.toString(),
            onDismiss = { showFullscreenLightbox = false }
        )
    }
}
