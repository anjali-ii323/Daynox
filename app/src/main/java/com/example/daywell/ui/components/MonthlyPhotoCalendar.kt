package com.example.daywell.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.daywell.domain.model.ActivityRecord
import com.example.daywell.ui.theme.CharcoalDark
import com.example.daywell.ui.theme.CharcoalMuted
import com.example.daywell.ui.theme.SagePrimary
import com.example.daywell.ui.theme.SubtleBorder
import com.example.daywell.ui.theme.WarmBeigeSurface
import com.example.daywell.ui.theme.WarmCardSurface
import java.io.File
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun MonthlyPhotoCalendar(
    currentMonth: YearMonth,
    monthlyRecords: Map<LocalDate, ActivityRecord>,
    selectedDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = WarmCardSurface),
        border = BorderStroke(1.dp, SubtleBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 14.dp)
        ) {
            // Month Navigation Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onPreviousMonth,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "Previous Month",
                        tint = CharcoalDark
                    )
                }

                val monthTitle = "${currentMonth.month.getDisplayName(TextStyle.FULL, Locale.getDefault())} ${currentMonth.year}"
                Text(
                    text = monthTitle,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = CharcoalDark,
                        fontSize = 16.sp
                    )
                )

                IconButton(
                    onClick = onNextMonth,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Next Month",
                        tint = CharcoalDark
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Day of Week Header: Sun, Mon, Tue, Wed, Thu, Fri, Sat
            val daysOfWeek = listOf(
                DayOfWeek.SUNDAY,
                DayOfWeek.MONDAY,
                DayOfWeek.TUESDAY,
                DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY,
                DayOfWeek.FRIDAY,
                DayOfWeek.SATURDAY
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                daysOfWeek.forEach { dayOfWeek ->
                    Text(
                        text = dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Medium,
                            color = CharcoalMuted,
                            fontSize = 11.sp
                        ),
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Calendar Grid Calculations starting from Sunday
            val firstOfMonth = currentMonth.atDay(1)
            val daysInMonth = currentMonth.lengthOfMonth()
            val startDayOfWeek = firstOfMonth.dayOfWeek.value % 7
            val totalCells = ((startDayOfWeek + daysInMonth + 6) / 7) * 7

            Column(
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                var cellIndex = 0
                while (cellIndex < totalCells) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (i in 0 until 7) {
                            val dayNumber = cellIndex - startDayOfWeek + 1
                            if (dayNumber in 1..daysInMonth) {
                                val date = currentMonth.atDay(dayNumber)
                                val record = monthlyRecords[date]
                                val isCompleted = record != null
                                val photoUri = record?.photoUri
                                val isSelected = date == selectedDate
                                val isToday = date == LocalDate.now()

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CalendarPhotoDayCell(
                                        dayNumber = dayNumber,
                                        isCompleted = isCompleted,
                                        photoUri = photoUri,
                                        isSelected = isSelected,
                                        isToday = isToday,
                                        onClick = { onDateSelected(date) }
                                    )
                                }
                            } else {
                                // Previous or next month day placeholder (uniform 44.dp row height)
                                val placeholderDay = if (dayNumber <= 0) {
                                    val prevMonth = currentMonth.minusMonths(1)
                                    prevMonth.lengthOfMonth() + dayNumber
                                } else {
                                    dayNumber - daysInMonth
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "$placeholderDay",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = CharcoalMuted.copy(alpha = 0.35f),
                                            fontSize = 12.sp
                                        )
                                    )
                                }
                            }
                            cellIndex++
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CalendarPhotoDayCell(
    dayNumber: Int,
    isCompleted: Boolean,
    photoUri: String?,
    isSelected: Boolean,
    isToday: Boolean,
    onClick: () -> Unit
) {
    val hasValidPhoto = photoUri != null && File(photoUri).exists()
    val tileShape = RoundedCornerShape(10.dp)

    if (hasValidPhoto) {
        // Full-bleed rounded photo tile (38.dp x 44.dp, 10.dp radius, 1.5.dp #3D5A45 border)
        Box(
            modifier = Modifier
                .width(38.dp)
                .height(44.dp)
                .clip(tileShape)
                .border(
                    width = 1.5.dp,
                    color = SagePrimary,
                    shape = tileShape
                )
                .clickable(onClick = onClick)
        ) {
            AsyncImage(
                model = File(photoUri!!),
                contentDescription = "Day $dayNumber proof photo",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            // Subtle top scrim for crisp white date legibility
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(22.dp)
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.42f),
                                Color.Transparent
                            )
                        )
                    )
            )

            Text(
                text = "$dayNumber",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    fontSize = 12.sp
                ),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 3.dp)
            )
        }
    } else {
        Surface(
            modifier = Modifier
                .width(38.dp)
                .height(44.dp)
                .clip(tileShape)
                .clickable(onClick = onClick),
            shape = tileShape,
            color = if (isSelected) WarmBeigeSurface else Color.Transparent,
            border = when {
                isSelected -> BorderStroke(1.5.dp, SagePrimary)
                isToday -> BorderStroke(1.dp, SubtleBorder)
                else -> null
            }
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                if (isCompleted) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(SagePrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$dayNumber",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                fontSize = 12.sp
                            )
                        )
                    }
                } else {
                    Text(
                        text = "$dayNumber",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = if (isSelected || isToday) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (isToday) SagePrimary else CharcoalDark,
                            fontSize = 12.sp
                        )
                    )
                }
            }
        }
    }
}
