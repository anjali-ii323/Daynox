package com.example.daywell.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.daywell.domain.model.ActivityWithStats
import com.example.daywell.ui.theme.BotanicalTint
import com.example.daywell.ui.theme.CharcoalDark
import com.example.daywell.ui.theme.CharcoalMedium
import com.example.daywell.ui.theme.CharcoalMuted
import com.example.daywell.ui.theme.CompletedGreen
import com.example.daywell.ui.theme.SagePrimary
import com.example.daywell.ui.theme.StreakGold
import com.example.daywell.ui.theme.SubtleBorder
import com.example.daywell.ui.theme.WarmCardSurface
import com.example.daywell.util.ActivityIcons

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ActivityCard(
    activityWithStats: ActivityWithStats,
    onCardClick: () -> Unit,
    onToggleCompletion: () -> Unit,
    modifier: Modifier = Modifier,
    isCheckInEnabled: Boolean = true,
    isSelected: Boolean = false,
    onLongClick: (() -> Unit)? = null
) {
    val isCompleted = activityWithStats.completedToday
    val activity = activityWithStats.activity
    val displayName = com.example.daywell.util.HabitTitleFormatter.formatTitle(activity.name)

    val cardBgColor by animateColorAsState(
        targetValue = if (isCompleted) Color(0xFFF2F6F3) else WarmCardSurface,
        animationSpec = tween(durationMillis = 200),
        label = "cardBgColor"
    )

    val checkBgColor by animateColorAsState(
        targetValue = when {
            isCompleted -> CompletedGreen
            !isCheckInEnabled -> Color.Transparent
            else -> Color.Transparent
        },
        animationSpec = tween(durationMillis = 200),
        label = "checkBgColor"
    )
    val checkBorderColor by animateColorAsState(
        targetValue = when {
            isCompleted -> CompletedGreen
            !isCheckInEnabled -> SubtleBorder.copy(alpha = 0.5f)
            else -> SubtleBorder
        },
        animationSpec = tween(durationMillis = 200),
        label = "checkBorderColor"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .combinedClickable(
                onClick = onCardClick,
                onLongClick = onLongClick
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBgColor),
        border = if (isSelected) BorderStroke(2.dp, SagePrimary) else BorderStroke(1.dp, SubtleBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Activity Icon in rounded square Botanical Tint container
            Surface(
                modifier = Modifier.size(42.dp),
                shape = RoundedCornerShape(12.dp),
                color = BotanicalTint
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = ActivityIcons.getIcon(activity.iconName),
                        contentDescription = null,
                        tint = SagePrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(11.dp))

            // Activity Info: Clean Two-Line Alignment + Progress Bar
            Column(
                modifier = Modifier.weight(1f)
            ) {
                // Line 1: Title + Photo icon + Streak Badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = displayName,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Medium,
                                color = CharcoalDark,
                                fontSize = 15.5.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )

                        if (activityWithStats.todayRecord?.photoUri != null) {
                            Spacer(modifier = Modifier.width(5.dp))
                            Icon(
                                imageVector = Icons.Outlined.Image,
                                contentDescription = "Photo proof attached",
                                tint = SagePrimary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    // Polished Streak Badge
                    StreakBadge(streakDays = activityWithStats.currentStreak)
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Line 2: Unified Category & Streak Label (e.g. '0/7 weekly • Personal Growth')
                Text(
                    text = "${activityWithStats.weeklyCompletionCount}/${activityWithStats.weeklyTarget} weekly • ${activity.category}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color(0xFF4A5A50),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Clean, uninterrupted rounded pill progress bar (6.dp height)
                val progress = if (activityWithStats.weeklyTarget > 0) {
                    (activityWithStats.weeklyCompletionCount.toFloat() / activityWithStats.weeklyTarget).coerceIn(0f, 1f)
                } else 0f

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color(0xFFE8EFEA))
                ) {
                    if (progress > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fraction = progress)
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(Color(0xFF3D5A45))
                        )
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))
            }

            Spacer(modifier = Modifier.width(14.dp))

            // Completion Toggle Button (Strict Today-only lock)
            Surface(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .clickable(enabled = isCheckInEnabled, onClick = onToggleCompletion),
                shape = CircleShape,
                color = checkBgColor,
                border = BorderStroke(1.5.dp, checkBorderColor)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (isCompleted) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Completed",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StreakBadge(streakDays: Int) {
    val hasStreak = streakDays > 0
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (hasStreak) BotanicalTint else Color.Transparent,
        border = BorderStroke(1.dp, if (hasStreak) SagePrimary.copy(alpha = 0.35f) else SubtleBorder),
        modifier = Modifier.height(24.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.LocalFireDepartment,
                contentDescription = null,
                tint = if (hasStreak) Color(0xFFA66A00) else CharcoalMuted,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = "$streakDays",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = if (hasStreak) SagePrimary else CharcoalMuted,
                    fontSize = 11.sp
                )
            )
        }
    }
}
