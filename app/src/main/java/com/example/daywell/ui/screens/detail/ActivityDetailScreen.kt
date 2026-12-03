package com.example.daywell.ui.screens.detail

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.daywell.domain.model.ActivityRecord
import com.example.daywell.domain.model.ActivityWithStats
import com.example.daywell.ui.components.MonthlyPhotoCalendar
import com.example.daywell.ui.theme.BotanicalTint
import com.example.daywell.ui.theme.CharcoalDark
import com.example.daywell.ui.theme.CharcoalMedium
import com.example.daywell.ui.theme.CharcoalMuted
import com.example.daywell.ui.theme.CompletedGreen
import com.example.daywell.ui.theme.OffWhiteBackground
import com.example.daywell.ui.theme.SageContainer
import com.example.daywell.ui.theme.SagePrimary
import com.example.daywell.ui.theme.SubtleBorder
import com.example.daywell.ui.theme.WarmBeigeSurface
import com.example.daywell.ui.theme.WarmCardSurface
import com.example.daywell.util.ActivityIcons
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivityDetailScreen(
    viewModel: ActivityDetailViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    var showOptionsSheet by remember { mutableStateOf(false) }
    val optionsSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val context = LocalContext.current
    val proofCameraTempFile = remember { File(context.cacheDir, "proof_camera_temp.jpg") }
    val proofCameraUri = remember(proofCameraTempFile) {
        try {
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", proofCameraTempFile)
        } catch (_: Exception) {
            null
        }
    }

    val cameraProofLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && proofCameraTempFile.exists() && proofCameraTempFile.length() > 0) {
            viewModel.attachPhotoProof(uiState.selectedDate, Uri.fromFile(proofCameraTempFile))
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.attachPhotoProof(uiState.selectedDate, uri)
        }
    }

    LaunchedEffect(uiState.isArchivedOrDeleted) {
        if (uiState.isArchivedOrDeleted) {
            onNavigateBack()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = OffWhiteBackground,
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = CharcoalDark
                        )
                    }
                },
                actions = {
                    // Top-right ☰ menu button opening options ModalBottomSheet
                    IconButton(onClick = { showOptionsSheet = true }) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Activity Options",
                            tint = CharcoalDark
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = OffWhiteBackground)
            )
        }
    ) { innerPadding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )
        } else {
            val stats = uiState.activityWithStats
            if (stats != null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 6.dp)
                ) {
                    // 1. ACTIVITY HEADER (Matching Image 3)
                    ActivityDetailHeader(stats = stats)

                    Spacer(modifier = Modifier.height(16.dp))

                    // 2. MONTHLY PHOTO CALENDAR (Immediately below header)
                    MonthlyPhotoCalendar(
                        currentMonth = uiState.currentMonth,
                        monthlyRecords = uiState.monthlyRecords,
                        selectedDate = uiState.selectedDate,
                        onDateSelected = { date -> viewModel.onDateSelected(date) },
                        onPreviousMonth = { viewModel.previousMonth() },
                        onNextMonth = { viewModel.nextMonth() },
                        precomputedWeeks = uiState.calendarWeeks
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // 3. Selected Date Action Card (Matching Image 3)
                    SelectedDateCard(
                        selectedDate = uiState.selectedDate,
                        record = uiState.monthlyRecords[uiState.selectedDate],
                        validPhotoUri = uiState.selectedDateValidPhotoUri,
                        onToggleCompletion = { viewModel.toggleDateCompletion(uiState.selectedDate) },
                        onLaunchCamera = {
                            proofCameraUri?.let { cameraProofLauncher.launch(it) }
                        },
                        onLaunchGallery = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        onViewPhoto = { photoPath ->
                            viewModel.viewPhoto(photoPath, uiState.selectedDate)
                        }
                    )

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }

        // Top-right ☰ Menu ModalBottomSheet
        if (showOptionsSheet) {
            ModalBottomSheet(
                onDismissRequest = { showOptionsSheet = false },
                sheetState = optionsSheetState,
                containerColor = WarmCardSurface,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 22.dp)
                ) {
                    Text(
                        text = "Activity Options",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = CharcoalMuted,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp
                        ),
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = OffWhiteBackground),
                        border = BorderStroke(1.dp, SubtleBorder),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            DetailOptionRow(
                                icon = Icons.Outlined.CalendarMonth,
                                title = "Weekly Plan",
                                onClick = {
                                    showOptionsSheet = false
                                    viewModel.showDialog(DetailDialog.WEEKLY_PLAN)
                                }
                            )

                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                color = SubtleBorder,
                                content = { Box(modifier = Modifier.height(0.5.dp)) }
                            )

                            DetailOptionRow(
                                icon = Icons.Outlined.BarChart,
                                title = "Streak Insights",
                                onClick = {
                                    showOptionsSheet = false
                                    viewModel.showDialog(DetailDialog.STREAK_INSIGHTS)
                                }
                            )

                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                color = SubtleBorder,
                                content = { Box(modifier = Modifier.height(0.5.dp)) }
                            )

                            DetailOptionRow(
                                icon = Icons.Outlined.Edit,
                                title = "Edit Activity",
                                onClick = {
                                    showOptionsSheet = false
                                    viewModel.showDialog(DetailDialog.EDIT_ACTIVITY)
                                }
                            )
                        }
                    }
                }
            }
        }

        // Dialogs
        when (uiState.activeDialog) {
            DetailDialog.WEEKLY_PLAN -> {
                uiState.activityWithStats?.activity?.let { activity ->
                    WeeklyPlanDialog(
                        activity = activity,
                        onDismiss = { viewModel.dismissDialog() },
                        onSave = { target, scheduled ->
                            viewModel.updateWeeklyPlan(target, scheduled)
                        }
                    )
                }
            }
            DetailDialog.STREAK_INSIGHTS -> {
                StreakInsightsDialog(
                    insights = uiState.streakInsights,
                    onDismiss = { viewModel.dismissDialog() }
                )
            }
            DetailDialog.EDIT_ACTIVITY -> {
                uiState.activityWithStats?.activity?.let { activity ->
                    EditActivityDialog(
                        activity = activity,
                        onDismiss = { viewModel.dismissDialog() },
                        onSave = { name, desc, cat ->
                            viewModel.updateActivity(name, desc, cat)
                        },
                        onArchive = { viewModel.archiveActivity() },
                        onDelete = { viewModel.deleteActivity() }
                    )
                }
            }
            DetailDialog.VIEW_PHOTO -> {
                PhotoPreviewDialog(
                    photoPath = uiState.selectedPhotoPath,
                    date = uiState.selectedDate,
                    onDismiss = { viewModel.dismissDialog() },
                    onRemovePhoto = { viewModel.removePhotoProof(uiState.selectedDate) }
                )
            }
            else -> { }
        }
    }
}

@Composable
private fun ActivityDetailHeader(stats: ActivityWithStats) {
    val activity = stats.activity
    val displayName = activity.name.trim().replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Activity Icon in rounded square sage container (Matching Image 3)
        Surface(
            modifier = Modifier.size(56.dp),
            shape = RoundedCornerShape(16.dp),
            color = SageContainer
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = ActivityIcons.getIcon(activity.iconName),
                    contentDescription = null,
                    tint = SagePrimary,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Title and Streak counters in 2 columns (Lighter typography matching Today screen)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = displayName,
                style = MaterialTheme.typography.headlineMedium.copy(
                    color = CharcoalDark,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 20.sp
                )
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Current Streak",
                        style = MaterialTheme.typography.labelSmall.copy(color = CharcoalMuted, fontSize = 11.sp)
                    )
                    Text(
                        text = "${stats.currentStreak} ${if (stats.currentStreak == 1) "day" else "days"}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Medium,
                            color = CharcoalDark,
                            fontSize = 15.sp
                        )
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))
                Box(
                    modifier = Modifier
                        .height(28.dp)
                        .width(1.dp)
                        .background(SubtleBorder)
                )
                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        text = "Longest Streak",
                        style = MaterialTheme.typography.labelSmall.copy(color = CharcoalMuted, fontSize = 11.sp)
                    )
                    Text(
                        text = "${stats.longestStreak} ${if (stats.longestStreak == 1) "day" else "days"}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Medium,
                            color = CharcoalDark,
                            fontSize = 15.sp
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun SelectedDateCard(
    selectedDate: LocalDate,
    record: ActivityRecord?,
    validPhotoUri: String?,
    onToggleCompletion: () -> Unit,
    onLaunchCamera: () -> Unit,
    onLaunchGallery: () -> Unit,
    onViewPhoto: (String) -> Unit
) {
    val context = LocalContext.current
    val isCompleted = record != null
    val hasValidPhoto = validPhotoUri != null
    val dateFormatter = remember { DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.getDefault()) }
    val formattedDate = remember(selectedDate) { selectedDate.format(dateFormatter) }
    val today = remember { LocalDate.now() }
    val isToday = selectedDate == today
    val isPast = selectedDate.isBefore(today)
    val isFuture = selectedDate.isAfter(today)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = WarmCardSurface),
        border = BorderStroke(1.dp, SubtleBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Photo thumbnail preview or Camera (primary) + Gallery (side) actions
            if (hasValidPhoto) {
                val thumbRequest = remember(validPhotoUri, context) {
                    ImageRequest.Builder(context)
                        .data(File(validPhotoUri!!))
                        .size(120)
                        .crossfade(false)
                        .build()
                }
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(BotanicalTint)
                        .clickable { onViewPhoto(validPhotoUri!!) },
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = thumbRequest,
                        contentDescription = "Photo Proof Preview",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        filterQuality = FilterQuality.Low
                    )
                }
            } else if (isToday) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Primary Camera button: snaps proof
                    Surface(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onLaunchCamera),
                        shape = RoundedCornerShape(10.dp),
                        color = BotanicalTint,
                        border = BorderStroke(1.dp, SagePrimary.copy(alpha = 0.35f))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.PhotoCamera,
                                contentDescription = "Take Photo Proof with Camera",
                                tint = SagePrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    // Side icon: upload from gallery
                    Surface(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onLaunchGallery),
                        shape = RoundedCornerShape(8.dp),
                        color = WarmBeigeSurface,
                        border = BorderStroke(1.dp, SubtleBorder)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.PhotoLibrary,
                                contentDescription = "Upload from Gallery",
                                tint = CharcoalMedium,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            } else {
                // Past or Future without photo: Clean subtle placeholder icon (no photo upload controls)
                Surface(
                    modifier = Modifier.size(46.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = WarmBeigeSurface,
                    border = BorderStroke(1.dp, SubtleBorder)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isCompleted) Icons.Default.Check else Icons.Outlined.Image,
                            contentDescription = null,
                            tint = if (isCompleted) CompletedGreen else CharcoalMuted.copy(alpha = 0.5f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Date and Note/Status
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = formattedDate,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = CharcoalDark,
                        fontSize = 14.sp
                    )
                )
                Spacer(modifier = Modifier.height(2.dp))
                val statusText = when {
                    isCompleted -> "Completed"
                    isToday -> "Pending today"
                    isPast -> "Missed"
                    else -> "Upcoming"
                }
                Text(
                    text = statusText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = when {
                            isCompleted -> CompletedGreen
                            isToday -> SagePrimary
                            else -> CharcoalMuted
                        },
                        fontSize = 12.sp
                    )
                )
            }

            // Action Button: Compact View Photo pill / Mark toggle / Read-only badge
            if (hasValidPhoto) {
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { onViewPhoto(validPhotoUri!!) },
                    shape = RoundedCornerShape(50),
                    color = BotanicalTint
                ) {
                    Text(
                        text = "View Photo",
                        maxLines = 1,
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = SagePrimary,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            } else if (isToday) {
                Button(
                    onClick = onToggleCompletion,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isCompleted) SagePrimary else WarmBeigeSurface,
                        contentColor = if (isCompleted) Color.White else CharcoalDark
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    if (isCompleted) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Done", fontSize = 12.sp)
                    } else {
                        Text("Mark Done", fontSize = 12.sp)
                    }
                }
            } else {
                // Read-only indicator badge for Past / Future dates (No interactive toggle)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isCompleted) BotanicalTint else WarmBeigeSurface,
                    border = BorderStroke(1.dp, if (isCompleted) SagePrimary.copy(alpha = 0.3f) else SubtleBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isCompleted) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = SagePrimary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                        Text(
                            text = when {
                                isCompleted -> "Completed"
                                isPast -> "Missed"
                                else -> "Upcoming"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Medium,
                                color = if (isCompleted) SagePrimary else CharcoalMuted,
                                fontSize = 11.5.sp
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailOptionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = CharcoalDark,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                    color = CharcoalDark,
                    fontSize = 14.sp
                )
            )
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = CharcoalMuted,
            modifier = Modifier.size(18.dp)
        )
    }
}
