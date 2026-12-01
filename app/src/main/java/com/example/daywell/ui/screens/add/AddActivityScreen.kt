package com.example.daywell.ui.screens.add

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.daywell.ui.theme.BotanicalTint
import com.example.daywell.ui.theme.CharcoalDark
import com.example.daywell.ui.theme.CharcoalMedium
import com.example.daywell.ui.theme.CharcoalMuted
import com.example.daywell.ui.theme.ErrorMuted
import com.example.daywell.ui.theme.OffWhiteBackground
import com.example.daywell.ui.theme.PlaceholderMuted
import com.example.daywell.ui.theme.SagePrimary
import com.example.daywell.ui.theme.SubtleBorder
import com.example.daywell.ui.theme.WarmBeigeSurface
import com.example.daywell.ui.theme.WarmCardSurface
import com.example.daywell.util.ActivityIcons
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddActivityScreen(
    viewModel: AddActivityViewModel,
    onNavigateBack: () -> Unit,
    onActivityCreated: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    var showIconPickerSheet by remember { mutableStateOf(false) }
    var showPresetsSheet by remember { mutableStateOf(false) }
    var showNoteInput by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val presetsSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val suggestionsListState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        viewModel.onSuccess.collect { newId ->
            onActivityCreated(newId)
        }
    }

    val suggestedActivities = listOf(
        "Morning Meditation" to "meditation",
        "Deep Work" to "work",
        "Daily Reading" to "reading",
        "Physical Training" to "workout",
        "Journaling" to "journal",
        "Hydrate & Water" to "water",
        "Evening Walk" to "walk",
        "Healthy Sleep" to "sleep",
        "Nutritious Meal" to "nutrition"
    )

    val categorizedPresets = listOf(
        "Mind & Focus" to listOf(
            "Morning Meditation" to "meditation",
            "Deep Work" to "work",
            "Journaling" to "journal",
            "Breathwork" to "meditation"
        ),
        "Health & Body" to listOf(
            "Physical Training" to "workout",
            "Hydrate & Water" to "water",
            "Evening Walk" to "walk",
            "Healthy Sleep" to "sleep",
            "Nutritious Meal" to "nutrition"
        ),
        "Growth & Learning" to listOf(
            "Daily Reading" to "reading",
            "Language Practice" to "study",
            "Creative Project" to "routine"
        )
    )

    val daysMap = listOf(
        1 to "Mon",
        2 to "Tue",
        3 to "Wed",
        4 to "Thu",
        5 to "Fri",
        6 to "Sat",
        7 to "Sun"
    )

    Surface(
        modifier = modifier.fillMaxSize(),
        color = OffWhiteBackground
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = OffWhiteBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "New Activity",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = CharcoalDark,
                            fontSize = 18.sp
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = CharcoalDark
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = OffWhiteBackground)
            )
        },
        bottomBar = {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding(),
                color = OffWhiteBackground
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    Button(
                        onClick = { viewModel.saveActivity() },
                        enabled = !uiState.isSaving,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SagePrimary),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        if (uiState.isSaving) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                        } else {
                            Text(
                                text = "Create Activity",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                    fontSize = 15.sp
                                )
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(vertical = 8.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                // 1. Inline Icon Picker Button + Activity Name Input
                Text(
                    text = "Activity Name",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = CharcoalDark,
                        fontSize = 13.sp
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Inline Icon Picker Button (shows selected/auto-detected icon with smooth AnimatedContent)
                    Surface(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { showIconPickerSheet = true },
                        shape = RoundedCornerShape(14.dp),
                        color = BotanicalTint,
                        border = BorderStroke(1.5.dp, SagePrimary)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            AnimatedContent(
                                targetState = uiState.iconName,
                                transitionSpec = {
                                    fadeIn(animationSpec = androidx.compose.animation.core.tween(220)) togetherWith
                                    fadeOut(animationSpec = androidx.compose.animation.core.tween(180))
                                },
                                label = "HabitIconAnimation"
                            ) { targetIconKey ->
                                Icon(
                                    imageVector = ActivityIcons.getIcon(targetIconKey),
                                    contentDescription = "Select Icon",
                                    tint = SagePrimary,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    // Activity Name Text Field
                    OutlinedTextField(
                        value = uiState.name,
                        onValueChange = { viewModel.onNameChange(it) },
                        placeholder = {
                            Text(
                                text = "e.g. Daily Reading",
                                style = MaterialTheme.typography.bodyMedium.copy(color = PlaceholderMuted)
                            )
                        },
                        singleLine = true,
                        isError = uiState.errorMessage != null,
                        shape = RoundedCornerShape(14.dp),
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            color = Color(0xFF1E2420),
                            fontWeight = FontWeight.Medium,
                            fontSize = 15.sp
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color(0xFF1E2420),
                            unfocusedTextColor = Color(0xFF1E2420),
                            focusedBorderColor = SagePrimary,
                            unfocusedBorderColor = SubtleBorder,
                            focusedContainerColor = WarmCardSurface,
                            unfocusedContainerColor = WarmCardSurface,
                            cursorColor = SagePrimary
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }

                if (uiState.errorMessage != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = uiState.errorMessage!!,
                        style = MaterialTheme.typography.bodySmall.copy(color = ErrorMuted)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 2. Header Cue & 'View All' Option Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Quick Suggestions",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = CharcoalMuted,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Swipe →",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = CharcoalMuted.copy(alpha = 0.7f),
                                fontSize = 11.sp
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "See all",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = SagePrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { showPresetsSheet = true }
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Edge-Bleed Horizontal Scroll Row with subtle right-edge fade gradient & chevron button
            Box(
                modifier = Modifier.fillMaxWidth()
            ) {
                LazyRow(
                    state = suggestionsListState,
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(start = 20.dp, end = 52.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(suggestedActivities) { (name, icon) ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = WarmBeigeSurface,
                            border = BorderStroke(1.dp, SubtleBorder),
                            modifier = Modifier.clickable {
                                viewModel.onNameChange(name)
                                viewModel.onIconChange(icon)
                            }
                        ) {
                            Text(
                                text = name,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = CharcoalMedium,
                                    fontWeight = FontWeight.Medium
                                ),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                // Right edge cream fade gradient
                Box(
                    modifier = Modifier
                        .width(42.dp)
                        .height(34.dp)
                        .align(Alignment.CenterEnd)
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(Color.Transparent, OffWhiteBackground)
                            )
                        )
                )

                // Small tappable chevron (>) scroll button
                Surface(
                    modifier = Modifier
                        .padding(end = 12.dp)
                        .size(26.dp)
                        .align(Alignment.CenterEnd),
                    shape = CircleShape,
                    color = WarmCardSurface,
                    border = BorderStroke(1.dp, SubtleBorder),
                    shadowElevation = 2.dp,
                    onClick = {
                        coroutineScope.launch {
                            val nextIndex = (suggestionsListState.firstVisibleItemIndex + 2)
                                .coerceAtMost(suggestedActivities.size - 1)
                            suggestionsListState.animateScrollToItem(nextIndex)
                        }
                    }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Scroll more suggestions",
                            tint = SagePrimary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Spacer(modifier = Modifier.height(22.dp))

                // 3. Progressive Disclosure for Description / Note
                if (!showNoteInput && uiState.description.isEmpty()) {
                    TextButton(
                        onClick = { showNoteInput = true },
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = SagePrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Add a note (optional)",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = SagePrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                } else {
                    AnimatedVisibility(
                        visible = showNoteInput || uiState.description.isNotEmpty(),
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Column {
                            Text(
                                text = "Note / Target Description",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = CharcoalDark
                                )
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = uiState.description,
                                onValueChange = { viewModel.onDescriptionChange(it) },
                                placeholder = {
                                    Text(
                                        text = "e.g. 20 pages of non-fiction book",
                                        style = MaterialTheme.typography.bodySmall.copy(color = PlaceholderMuted)
                                    )
                                },
                                maxLines = 2,
                                shape = RoundedCornerShape(14.dp),
                                textStyle = MaterialTheme.typography.bodySmall.copy(
                                    color = Color(0xFF1E2420),
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 13.5.sp
                                ),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color(0xFF1E2420),
                                    unfocusedTextColor = Color(0xFF1E2420),
                                    focusedBorderColor = SagePrimary,
                                    unfocusedBorderColor = SubtleBorder,
                                    focusedContainerColor = WarmCardSurface,
                                    unfocusedContainerColor = WarmCardSurface,
                                    cursorColor = SagePrimary
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                // 4. Unified Schedule & Goal (Active Days • Dynamic Frequency)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Active Schedule",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = CharcoalDark,
                            fontSize = 13.5.sp
                        )
                    )

                    val freqText = when (uiState.scheduledDays.size) {
                        7 -> "Everyday • 7x / week"
                        else -> "${uiState.scheduledDays.size}x / week"
                    }

                    Text(
                        text = freqText,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = SagePrimary,
                            fontSize = 13.sp
                        )
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Day Selection Pills (Mon - Sun)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    daysMap.forEach { (dayVal, dayLabel) ->
                        val isSelected = uiState.scheduledDays.contains(dayVal)
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 2.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { viewModel.toggleDay(dayVal) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) SagePrimary else WarmBeigeSurface,
                            border = BorderStroke(1.dp, if (isSelected) SagePrimary else SubtleBorder)
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = dayLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                        color = if (isSelected) Color.White else CharcoalMedium,
                                        fontSize = 11.5.sp
                                    )
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(30.dp))
            }
        }
    }

    // Modal Bottom Sheet for Icon Selection
    if (showIconPickerSheet) {
        ModalBottomSheet(
            onDismissRequest = { showIconPickerSheet = false },
            sheetState = sheetState,
            containerColor = WarmCardSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "Select Practice Icon",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = CharcoalDark,
                        fontSize = 18.sp
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Choose an understated icon that represents your daily habit.",
                    style = MaterialTheme.typography.bodySmall.copy(color = CharcoalMuted)
                )

                Spacer(modifier = Modifier.height(16.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(ActivityIcons.allIcons) { iconItem ->
                        val isSelected = uiState.iconName == iconItem.id
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    viewModel.onIconChange(iconItem.id)
                                    showIconPickerSheet = false
                                },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) BotanicalTint else WarmBeigeSurface,
                            border = BorderStroke(1.5.dp, if (isSelected) SagePrimary else SubtleBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = iconItem.icon,
                                    contentDescription = iconItem.label,
                                    tint = if (isSelected) SagePrimary else CharcoalMedium,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = iconItem.label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        color = if (isSelected) SagePrimary else CharcoalMuted
                                    ),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal Bottom Sheet for All Categorized Presets
    if (showPresetsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPresetsSheet = false },
            sheetState = presetsSheetState,
            containerColor = WarmCardSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "Habit Presets",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = CharcoalDark,
                        fontSize = 18.sp
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Pick a pre-configured practice to start right away.",
                    style = MaterialTheme.typography.bodySmall.copy(color = CharcoalMuted)
                )

                Spacer(modifier = Modifier.height(16.dp))

                categorizedPresets.forEach { (categoryName, presets) ->
                    Text(
                        text = categoryName,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = SagePrimary,
                            fontSize = 13.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        presets.forEach { (name, icon) ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        viewModel.onNameChange(name)
                                        viewModel.onIconChange(icon)
                                        viewModel.onCategoryChange(categoryName)
                                        showPresetsSheet = false
                                    },
                                shape = RoundedCornerShape(12.dp),
                                color = WarmBeigeSurface,
                                border = BorderStroke(1.dp, SubtleBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = ActivityIcons.getIcon(icon),
                                        contentDescription = null,
                                        tint = SagePrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = name,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.Medium,
                                            color = CharcoalDark
                                        )
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
    }
}
