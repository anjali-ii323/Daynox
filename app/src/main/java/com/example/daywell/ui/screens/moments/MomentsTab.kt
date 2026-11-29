package com.example.daywell.ui.screens.moments

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.daywell.domain.model.ActivityRecord
import com.example.daywell.domain.model.ActivityWithStats
import com.example.daywell.ui.components.MonthlyPhotoCalendar
import com.example.daywell.ui.theme.BotanicalTint
import com.example.daywell.ui.theme.CharcoalDark
import com.example.daywell.ui.theme.CharcoalMedium
import com.example.daywell.ui.theme.CharcoalMuted
import com.example.daywell.ui.theme.CompletedGreen
import com.example.daywell.ui.theme.ErrorMuted
import com.example.daywell.ui.theme.SageContainer
import com.example.daywell.ui.theme.SagePrimary
import com.example.daywell.ui.theme.StreakGold
import com.example.daywell.ui.theme.SubtleBorder
import com.example.daywell.ui.theme.WarmBeigeSurface
import com.example.daywell.ui.theme.WarmCardSurface
import com.example.daywell.util.ActivityIcons
import kotlinx.coroutines.flow.Flow
import java.io.File
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun CalendarTab(
    activities: List<ActivityWithStats>,
    onNavigateToDetail: (Int) -> Unit,
    getMonthlyRecords: (Int, YearMonth) -> Flow<Map<LocalDate, ActivityRecord>>,
    onToggleDateCompletion: ((Int, LocalDate) -> Unit)? = null,
    onAttachPhotoProof: ((Int, LocalDate, Uri) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (activities.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = WarmCardSurface),
                border = BorderStroke(1.dp, SubtleBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 36.dp, horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        modifier = Modifier.size(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = BotanicalTint
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.CalendarMonth,
                                contentDescription = null,
                                tint = SagePrimary,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Calendar",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = CharcoalDark
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Create a practice to view its monthly calendar grid and photo check-in history.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = CharcoalMuted,
                            fontSize = 12.5.sp
                        ),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }
        return
    }

    val context = LocalContext.current
    var selectedIndex by remember { mutableIntStateOf(0) }
    val validIndex = selectedIndex.coerceIn(0, activities.size - 1)
    val activeActivity = activities[validIndex]

    var currentMonth by remember { mutableStateOf(YearMonth.now()) }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var fullscreenPhotoUri by remember { mutableStateOf<String?>(null) }

    val today = LocalDate.now()
    val isToday = selectedDate == today
    val isPast = selectedDate.isBefore(today)
    val isFuture = selectedDate.isAfter(today)

    val cameraTempFile = remember { File(context.cacheDir, "calendar_proof_camera_temp.jpg") }
    val cameraProofUri = remember(cameraTempFile) {
        try {
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", cameraTempFile)
        } catch (_: Exception) {
            null
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && cameraTempFile.exists() && cameraTempFile.length() > 0 && isToday) {
            onAttachPhotoProof?.invoke(activeActivity.activity.id, selectedDate, Uri.fromFile(cameraTempFile))
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null && isToday) {
            onAttachPhotoProof?.invoke(activeActivity.activity.id, selectedDate, uri)
        }
    }

    val monthlyRecordsFlow = remember(activeActivity.activity.id, currentMonth) {
        getMonthlyRecords(activeActivity.activity.id, currentMonth)
    }
    val monthlyRecords by monthlyRecordsFlow.collectAsState(initial = emptyMap())

    val selectedRecord = monthlyRecords[selectedDate]

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Header Row
        item {
            Column {
                Text(
                    text = "Calendar",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = CharcoalDark,
                        fontSize = 20.sp
                    )
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Monthly view with photo check-ins and completion records",
                    style = MaterialTheme.typography.bodySmall.copy(color = CharcoalMuted)
                )
            }
        }

        // 2. Habit Selector Chips (if user has multiple activities)
        if (activities.size > 1) {
            item {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(activities.indices.toList()) { idx ->
                        val item = activities[idx]
                        val isSelected = idx == validIndex
                        val displayName = item.activity.name.trim().replaceFirstChar {
                            if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString()
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) SagePrimary else WarmBeigeSurface,
                            border = BorderStroke(1.dp, if (isSelected) SagePrimary else SubtleBorder),
                            modifier = Modifier.clickable { selectedIndex = idx }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = ActivityIcons.getIcon(item.activity.iconName),
                                    contentDescription = null,
                                    tint = if (isSelected) Color.White else SagePrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = displayName,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                        color = if (isSelected) Color.White else CharcoalDark,
                                        fontSize = 12.sp
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. MONTHLY PHOTO CALENDAR GRID
        item {
            MonthlyPhotoCalendar(
                currentMonth = currentMonth,
                monthlyRecords = monthlyRecords,
                selectedDate = selectedDate,
                onDateSelected = { selectedDate = it },
                onPreviousMonth = { currentMonth = currentMonth.minusMonths(1) },
                onNextMonth = { currentMonth = currentMonth.plusMonths(1) }
            )
        }

        // 4. DIRECT DATE VIEW (No intermediate 'Details' button or summary gate)
        item {
            val isCompleted = selectedRecord != null
            val photoUri = selectedRecord?.photoUri
            val hasPhoto = photoUri != null && File(photoUri).exists()
            val formattedDate = selectedDate.format(DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", Locale.getDefault()))
            val habit = activeActivity.activity
            val displayName = habit.name.trim().replaceFirstChar {
                if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString()
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = WarmCardSurface),
                border = BorderStroke(1.dp, SubtleBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    // Header Row: Selected Date + Date Status Badge
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = formattedDate,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = CharcoalDark,
                                    fontSize = 16.sp
                                )
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = when {
                                    isToday -> "Today's Active Session"
                                    isPast -> "Past Record (Read-only)"
                                    else -> "Upcoming Schedule (Read-only)"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (isToday) SagePrimary else CharcoalMuted,
                                    fontSize = 11.5.sp
                                )
                            )
                        }

                        // Status Badge
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = when {
                                isCompleted -> BotanicalTint
                                isPast -> ErrorMuted.copy(alpha = 0.1f)
                                else -> WarmBeigeSurface
                            },
                            border = BorderStroke(
                                1.dp,
                                when {
                                    isCompleted -> SagePrimary.copy(alpha = 0.35f)
                                    isPast -> ErrorMuted.copy(alpha = 0.25f)
                                    else -> SubtleBorder
                                }
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isCompleted) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = SagePrimary,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                }
                                Text(
                                    text = when {
                                        isCompleted -> "Completed"
                                        isPast -> "Missed"
                                        isToday -> "Pending"
                                        else -> "Scheduled"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        color = when {
                                            isCompleted -> SagePrimary
                                            isPast -> ErrorMuted
                                            else -> CharcoalMedium
                                        },
                                        fontSize = 11.sp
                                    )
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Habit Information & Direct Check-In Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(WarmBeigeSurface)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Habit Icon
                        Surface(
                            modifier = Modifier.size(42.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = BotanicalTint
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = ActivityIcons.getIcon(habit.iconName),
                                    contentDescription = null,
                                    tint = SagePrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = displayName,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = CharcoalDark,
                                    fontSize = 14.5.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${habit.category} • ${habit.targetDaysPerWeek}x / week",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = CharcoalMuted,
                                    fontSize = 11.5.sp
                                )
                            )
                        }

                        // Check-in Circle Toggle (Active ONLY on Today; Disabled read-only on Past & Future)
                        Surface(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .clickable(enabled = isToday) {
                                    onToggleDateCompletion?.invoke(habit.id, selectedDate)
                                },
                            shape = CircleShape,
                            color = when {
                                isCompleted -> CompletedGreen
                                isToday -> Color.Transparent
                                else -> SubtleBorder.copy(alpha = 0.35f)
                            },
                            border = BorderStroke(
                                1.5.dp,
                                when {
                                    isCompleted -> CompletedGreen
                                    isToday -> SagePrimary
                                    else -> SubtleBorder
                                }
                            )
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

                    Spacer(modifier = Modifier.height(14.dp))

                    // Proof Photo & Direct Upload Controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (hasPhoto) {
                            // Display saved proof photo directly
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { fullscreenPhotoUri = photoUri }
                                    .background(BotanicalTint)
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(RoundedCornerShape(8.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    AsyncImage(
                                        model = File(photoUri!!),
                                        contentDescription = "Proof Photo",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                }

                                Spacer(modifier = Modifier.width(10.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Proof Photo Attached",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            color = CharcoalDark,
                                            fontSize = 12.5.sp
                                        )
                                    )
                                    Text(
                                        text = "Tap to view fullscreen",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = CharcoalMuted,
                                            fontSize = 11.sp
                                        )
                                    )
                                }
                            }
                        } else if (isToday) {
                            // Active Today Camera & Gallery Upload Controls
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        cameraProofUri?.let { cameraLauncher.launch(it) }
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, SagePrimary),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SagePrimary),
                                    contentPadding = PaddingValues(vertical = 8.dp, horizontal = 10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.PhotoCamera,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Camera", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }

                                OutlinedButton(
                                    onClick = {
                                        galleryLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, SubtleBorder),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CharcoalDark),
                                    contentPadding = PaddingValues(vertical = 8.dp, horizontal = 10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.PhotoLibrary,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Gallery", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                        } else {
                            // Past / Future dates without photo: clean read-only hint
                            Text(
                                text = if (isPast) "No photo proof recorded for this date." else "Photo proof can be added when this date arrives.",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = CharcoalMuted,
                                    fontSize = 12.sp
                                ),
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Weekly Streak Progress Directly Below
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(WarmBeigeSurface)
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = if (activeActivity.currentStreak > 0) StreakGold else CharcoalMuted,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Streak: ${activeActivity.currentStreak} ${if (activeActivity.currentStreak == 1) "day" else "days"}",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        color = CharcoalDark,
                                        fontSize = 12.5.sp
                                    )
                                )
                            }

                            Text(
                                text = "${activeActivity.weeklyCompletionCount}/${activeActivity.weeklyTarget} this week",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = SagePrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        LinearProgressIndicator(
                            progress = { activeActivity.completionRateThisWeek },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = SagePrimary,
                            trackColor = BotanicalTint
                        )
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(14.dp))
        }
    }

    // FULL SCREEN LIGHTBOX PHOTO VIEWER
    if (fullscreenPhotoUri != null) {
        val fullDateStr = selectedDate.format(DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.getDefault()))
        Dialog(
            onDismissRequest = { fullscreenPhotoUri = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.95f))
            ) {
                // Photo in center
                AsyncImage(
                    model = File(fullscreenPhotoUri!!),
                    contentDescription = "Full Screen Photo",
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp, vertical = 76.dp),
                    contentScale = ContentScale.Fit
                )

                // Top bar with close button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { fullscreenPhotoUri = null },
                        modifier = Modifier
                            .size(38.dp)
                            .background(Color.White.copy(alpha = 0.18f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Bottom caption overlay
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.7f))
                        .padding(horizontal = 22.dp, vertical = 16.dp)
                ) {
                    Text(
                        text = activeActivity.activity.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = fullDateStr,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 12.5.sp
                        )
                    )
                    if (!selectedRecord?.note.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "\"${selectedRecord!!.note!!}\"",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color.White.copy(alpha = 0.95f),
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                            )
                        )
                    }
                }
            }
        }
    }
}

// Backward-compatible alias for any callers
@Composable
fun MomentsTab(
    activities: List<ActivityWithStats>,
    onNavigateToDetail: (Int) -> Unit,
    getMonthlyRecords: (Int, YearMonth) -> Flow<Map<LocalDate, ActivityRecord>>,
    onToggleDateCompletion: ((Int, LocalDate) -> Unit)? = null,
    onAttachPhotoProof: ((Int, LocalDate, Uri) -> Unit)? = null,
    modifier: Modifier = Modifier
) = CalendarTab(
    activities = activities,
    onNavigateToDetail = onNavigateToDetail,
    getMonthlyRecords = getMonthlyRecords,
    onToggleDateCompletion = onToggleDateCompletion,
    onAttachPhotoProof = onAttachPhotoProof,
    modifier = modifier
)
