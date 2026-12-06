package com.example.daywell.ui.screens.home

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Unarchive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.daywell.domain.model.ActivityWithStats
import com.example.daywell.ui.components.ActivityCard
import com.example.daywell.util.ActivityIcons
import com.example.daywell.ui.components.BottomNavTab
import com.example.daywell.ui.components.DaywellAddFab
import com.example.daywell.ui.components.DaywellBottomBar
import com.example.daywell.ui.components.ReminderSettingsDialog
import com.example.daywell.ui.components.WordOfTheDayCard
import com.example.daywell.ui.screens.insights.InsightsTab
import com.example.daywell.ui.screens.moments.MomentsTab
import com.example.daywell.ui.screens.profile.ProfileScreen
import com.example.daywell.ui.screens.profile.ProfileViewModel
import com.example.daywell.ui.theme.BotanicalTint
import com.example.daywell.ui.theme.CharcoalDark
import com.example.daywell.ui.theme.CharcoalMedium
import com.example.daywell.ui.theme.CharcoalMuted
import com.example.daywell.ui.theme.OffWhiteBackground
import com.example.daywell.ui.theme.SagePrimary
import com.example.daywell.ui.theme.SubtleBorder
import com.example.daywell.ui.theme.WarmBeigeSurface
import com.example.daywell.ui.theme.WarmCardSurface
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    profileViewModel: ProfileViewModel,
    onNavigateToDetail: (Int) -> Unit,
    onNavigateToAdd: () -> Unit,
    onLogout: () -> Unit = { },
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    var currentTab by remember { mutableStateOf(BottomNavTab.TODAY) }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var selectedHabitForAction by remember { mutableStateOf<ActivityWithStats?>(null) }
    var showDeleteConfirmationDialog by remember { mutableStateOf(false) }
    var pendingUncheckHabit by remember { mutableStateOf<ActivityWithStats?>(null) }

    var displayedOrder by remember { mutableStateOf<List<Int>>(emptyList()) }
    val coroutineScope = rememberCoroutineScope()
    var pendingReorderJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    var prevCompletionMap by remember { mutableStateOf<Map<Int, Boolean>>(emptyMap()) }

    LaunchedEffect(uiState.activities) {
        val currentActivities = uiState.activities
        val currentIds = currentActivities.map { it.activity.id }.toSet()
        val orderIds = displayedOrder.toSet()

        if (orderIds != currentIds || displayedOrder.isEmpty()) {
            displayedOrder = currentActivities.sortedBy { it.completedToday }.map { it.activity.id }
            prevCompletionMap = currentActivities.associate { it.activity.id to it.completedToday }
            return@LaunchedEffect
        }

        var hasNewlyCompleted = false
        var hasNewlyUncompleted = false

        for (act in currentActivities) {
            val prev = prevCompletionMap[act.activity.id]
            if (prev == false && act.completedToday) {
                hasNewlyCompleted = true
            } else if (prev == true && !act.completedToday) {
                hasNewlyUncompleted = true
            }
        }

        prevCompletionMap = currentActivities.associate { it.activity.id to it.completedToday }

        if (hasNewlyCompleted) {
            pendingReorderJob?.cancel()
            pendingReorderJob = coroutineScope.launch {
                kotlinx.coroutines.delay(650)
                displayedOrder = currentActivities.sortedBy { it.completedToday }.map { it.activity.id }
            }
        } else if (hasNewlyUncompleted) {
            pendingReorderJob?.cancel()
            displayedOrder = currentActivities.sortedBy { it.completedToday }.map { it.activity.id }
        }
    }

    val activityMap = remember(uiState.activities) { uiState.activities.associateBy { it.activity.id } }
    val orderedActivities = remember(displayedOrder, activityMap) {
        if (displayedOrder.isEmpty()) {
            uiState.activities.sortedBy { it.completedToday }
        } else {
            displayedOrder.mapNotNull { activityMap[it] }
        }
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = OffWhiteBackground
    ) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            containerColor = OffWhiteBackground,
            topBar = {
            if (currentTab == BottomNavTab.TODAY && selectedHabitForAction != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = OffWhiteBackground
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 8.dp)
                    ) {
                        ContextualHabitActionBar(
                            selectedHabit = selectedHabitForAction!!,
                            onClose = { selectedHabitForAction = null },
                            onArchive = {
                                selectedHabitForAction?.let {
                                    viewModel.archiveActivity(it.activity.id)
                                }
                                selectedHabitForAction = null
                            },
                            onDelete = {
                                showDeleteConfirmationDialog = true
                            }
                        )
                    }
                }
            }
        },
        bottomBar = {
            DaywellBottomBar(
                currentTab = currentTab,
                onTabSelected = { currentTab = it }
            )
        },
        floatingActionButton = {
            if (currentTab == BottomNavTab.TODAY) {
                DaywellAddFab(onClick = onNavigateToAdd)
            }
        }
    ) { innerPadding ->
        when (currentTab) {
            BottomNavTab.TODAY -> {
                if (uiState.isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = SagePrimary)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // 1. First-Name Greeting & Date Header
                        item {
                            HomeHeader(
                                fullName = uiState.userName,
                                today = uiState.today,
                                onOpenSettings = { viewModel.openReminderSettings() }
                            )
                        }

                        // 2. Interactive 7-Day Week Strip
                        item {
                            InteractiveWeekStrip(
                                selectedDate = selectedDate,
                                weekStartsOn = uiState.weekStartsOn,
                                onDateSelected = { selectedDate = it }
                            )
                        }

                        // 3. Daily Reflection Banner (Word of the Day - Above Daily Practices)
                        if (uiState.wordOfTheDay != null) {
                            item {
                                WordOfTheDayCard(wordOfTheDay = uiState.wordOfTheDay!!)
                            }
                        }

                        // 4. Daily Practices Section Header
                        item {
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Daily Practices",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Medium,
                                        color = CharcoalDark,
                                        fontSize = 17.5.sp
                                    )
                                )

                                val completedCount = uiState.activities.count { it.completedToday }
                                val totalCount = uiState.activities.size
                                if (totalCount > 0) {
                                    Text(
                                        text = "$completedCount of $totalCount completed",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = CharcoalMedium,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Normal
                                        )
                                    )
                                }
                            }
                        }

                        // 5. Daily Activities List
                        if (uiState.activities.isEmpty()) {
                            item {
                                ElegantEmptyState(onAddClick = onNavigateToAdd)
                            }
                        } else {
                            items(
                                items = orderedActivities,
                                key = { it.activity.id }
                            ) { item ->
                                val isToday = selectedDate == LocalDate.now()
                                val isSelected = selectedHabitForAction?.activity?.id == item.activity.id
                                ActivityCard(
                                    activityWithStats = item,
                                    isSelected = isSelected,
                                    onCardClick = {
                                        if (selectedHabitForAction != null) {
                                            selectedHabitForAction = if (isSelected) null else item
                                        } else {
                                            onNavigateToDetail(item.activity.id)
                                        }
                                    },
                                    onLongClick = {
                                        selectedHabitForAction = if (isSelected) null else item
                                    },
                                    onToggleCompletion = {
                                        if (isToday) {
                                            if (item.completedToday && item.todayRecord?.photoUri != null) {
                                                pendingUncheckHabit = item
                                            } else {
                                                viewModel.toggleActivityCompletion(item.activity.id)
                                            }
                                        }
                                    },
                                    isCheckInEnabled = isToday,
                                    modifier = Modifier.animateItem()
                                )
                            }
                        }
                    }
                }
            }

            BottomNavTab.INSIGHTS -> {
                InsightsTab(
                    activities = uiState.activities,
                    onNavigateToDetail = onNavigateToDetail,
                    modifier = Modifier.padding(innerPadding)
                )
            }

            BottomNavTab.CALENDAR -> {
                MomentsTab(
                    activities = uiState.activities,
                    onNavigateToDetail = onNavigateToDetail,
                    getMonthlyRecords = { id, ym -> viewModel.getMonthlyRecords(id, ym) },
                    onToggleDateCompletion = { id, date -> viewModel.toggleDateCompletion(id, date) },
                    onAttachPhotoProof = { id, date, uri -> viewModel.attachPhotoProof(id, date, uri) },
                    modifier = Modifier.padding(innerPadding)
                )
            }

            BottomNavTab.PROFILE -> {
                ProfileScreen(
                    viewModel = profileViewModel,
                    onLogout = onLogout,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }

        if (uiState.showReminderDialog) {
            ReminderSettingsDialog(
                initialEnabled = uiState.reminderEnabled,
                initialMode = uiState.reminderMode,
                onDismiss = { viewModel.closeReminderSettings() },
                onSave = { enabled, mode ->
                    viewModel.updateReminderSettings(enabled, mode)
                }
            )
        }

        if (showDeleteConfirmationDialog && selectedHabitForAction != null) {
            AlertDialog(
                onDismissRequest = { showDeleteConfirmationDialog = false },
                title = {
                    Text(
                        text = "Delete Practice",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = CharcoalDark
                        )
                    )
                },
                text = {
                    Text(
                        text = "Are you sure you want to permanently delete \"${selectedHabitForAction?.activity?.name}\"? All history and streak progress will be deleted.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = CharcoalMedium)
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            selectedHabitForAction?.let {
                                viewModel.deleteActivity(it.activity.id)
                            }
                            selectedHabitForAction = null
                            showDeleteConfirmationDialog = false
                        }
                    ) {
                        Text(
                            text = "Delete",
                            color = Color(0xFFBA1A1A),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteConfirmationDialog = false }) {
                        Text(
                            text = "Cancel",
                            color = CharcoalMedium
                        )
                    }
                },
                containerColor = Color.White,
                shape = RoundedCornerShape(16.dp)
            )
        }

        if (pendingUncheckHabit != null) {
            val habitToUncheck = pendingUncheckHabit!!
            AlertDialog(
                onDismissRequest = { pendingUncheckHabit = null },
                title = {
                    Text(
                        text = "Uncheck ${habitToUncheck.activity.name}?",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = CharcoalDark
                        )
                    )
                },
                text = {
                    Text(
                        text = "This check-in has a photo proof attached for today. Unchecking will mark it incomplete (your photo will be restored if you check it back on).",
                        style = MaterialTheme.typography.bodyMedium.copy(color = CharcoalMedium)
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            viewModel.toggleActivityCompletion(habitToUncheck.activity.id)
                            pendingUncheckHabit = null
                        }
                    ) {
                        Text(
                            text = "Uncheck",
                            color = Color(0xFFBA1A1A),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                },
                dismissButton = {
                    TextButton(onClick = { pendingUncheckHabit = null }) {
                        Text(
                            text = "Keep",
                            color = SagePrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                },
                containerColor = Color.White,
                shape = RoundedCornerShape(16.dp)
            )
        }
    }
    }
}

@Composable
private fun ContextualHabitActionBar(
    selectedHabit: ActivityWithStats,
    onClose: () -> Unit,
    onArchive: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = BotanicalTint,
        border = BorderStroke(1.dp, Color(0xFFC7D6CC))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close Selection",
                        tint = SagePrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = selectedHabit.activity.name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = CharcoalDark,
                        fontSize = 17.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onArchive,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Archive,
                        contentDescription = "Archive Practice",
                        tint = SagePrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete Practice",
                        tint = Color(0xFFBA1A1A),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeHeader(
    fullName: String,
    today: LocalDate,
    onOpenSettings: () -> Unit
) {
    val greetingBase = when (LocalTime.now().hour) {
        in 5..11 -> "Good morning"
        in 12..16 -> "Good afternoon"
        else -> "Good evening"
    }

    // Extract and titlecase only the user's first name
    val firstName = fullName.trim()
        .split("\\s+".toRegex())
        .firstOrNull()
        ?.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
        .orEmpty()

    val greetingText = if (firstName.isNotBlank()) "$greetingBase, $firstName" else greetingBase
    val dateFormatter = DateTimeFormatter.ofPattern("EEEE, MMMM d", Locale.getDefault())
    val formattedDate = today.format(dateFormatter)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Column {
            Text(
                text = greetingText,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = CharcoalDark,
                    fontSize = 20.sp,
                    letterSpacing = (-0.3).sp
                )
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = formattedDate,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = CharcoalMuted,
                    fontSize = 13.sp
                )
            )
        }

        IconButton(
            onClick = onOpenSettings,
            modifier = Modifier.size(36.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Notifications,
                contentDescription = "Daily Reminders",
                tint = CharcoalMedium,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun InteractiveWeekStrip(
    selectedDate: LocalDate,
    weekStartsOn: String,
    onDateSelected: (LocalDate) -> Unit
) {
    val isSundayStart = weekStartsOn.equals("Sunday", ignoreCase = true)
    val dayOfWeek = selectedDate.dayOfWeek // Mon=1..Sun=7
    val daysFromStart = if (isSundayStart) {
        dayOfWeek.value % 7
    } else {
        dayOfWeek.value - 1
    }
    val startOfWeek = selectedDate.minusDays(daysFromStart.toLong())
    val today = LocalDate.now()
    val weekDays = (0..6).map { startOfWeek.plusDays(it.toLong()) }
    val dayLabels = if (isSundayStart) {
        listOf("S", "M", "T", "W", "T", "F", "S")
    } else {
        listOf("M", "T", "W", "T", "F", "S", "S")
    }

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
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            weekDays.forEachIndexed { index, date ->
                val isSelected = date == selectedDate
                val isToday = date == today

                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 2.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onDateSelected(date) },
                    shape = RoundedCornerShape(12.dp),
                    color = when {
                        isSelected -> SagePrimary
                        isToday -> BotanicalTint
                        else -> Color.Transparent
                    },
                    border = when {
                        isSelected -> null
                        isToday -> BorderStroke(1.dp, SagePrimary.copy(alpha = 0.4f))
                        else -> null
                    }
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = dayLabels[index],
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Medium,
                                color = when {
                                    isSelected -> Color.White
                                    isToday -> SagePrimary
                                    else -> CharcoalMuted
                                },
                                fontSize = 11.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${date.dayOfMonth}",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal,
                                color = when {
                                    isSelected -> Color.White
                                    isToday -> SagePrimary
                                    else -> CharcoalDark
                                },
                                fontSize = 13.5.sp
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ElegantEmptyState(onAddClick: () -> Unit) {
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
                .padding(vertical = 32.dp, horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = RoundedCornerShape(14.dp),
                color = BotanicalTint
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "🌱",
                        fontSize = 20.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "No practices scheduled yet",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = CharcoalDark,
                    fontSize = 16.sp
                )
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Begin building your quiet daily foundation with your first personal practice.",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = CharcoalMuted,
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp
                ),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )

            Spacer(modifier = Modifier.height(18.dp))

            Button(
                onClick = onAddClick,
                colors = ButtonDefaults.buttonColors(containerColor = SagePrimary),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "Add First Practice",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                )
            }
        }
    }
}
