package com.example.daywell.ui.screens.profile

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Unarchive
import androidx.compose.material.icons.outlined.CalendarViewWeek
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.Crop
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.LocalFlorist
import androidx.compose.material.icons.outlined.Nature
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Park
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.ZoomIn
import androidx.compose.material.icons.outlined.ZoomOut
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.daywell.domain.model.ActivityWithStats
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.daywell.ui.components.ReminderSettingsDialog
import com.example.daywell.util.ActivityIcons
import com.example.daywell.ui.theme.BotanicalTint
import com.example.daywell.ui.theme.CharcoalDark
import com.example.daywell.ui.theme.CharcoalMedium
import com.example.daywell.ui.theme.CharcoalMuted
import com.example.daywell.ui.theme.ErrorMuted
import com.example.daywell.ui.theme.OffWhiteBackground
import com.example.daywell.ui.theme.SagePrimary
import com.example.daywell.ui.theme.SubtleBorder
import com.example.daywell.ui.theme.WarmBeigeSurface
import com.example.daywell.ui.theme.WarmCardSurface
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale

private data class BotanicalPreset(
    val id: String,
    val name: String,
    val icon: ImageVector
)

private val BOTANICAL_PRESETS = listOf(
    BotanicalPreset("preset:sprout", "Sprout", Icons.Outlined.Spa),
    BotanicalPreset("preset:lotus", "Lotus", Icons.Outlined.LocalFlorist),
    BotanicalPreset("preset:leaf", "Leaf", Icons.Outlined.Nature),
    BotanicalPreset("preset:forest", "Forest", Icons.Outlined.Park),
    BotanicalPreset("preset:sun", "Sun", Icons.Outlined.WbSunny),
    BotanicalPreset("preset:droplet", "Droplet", Icons.Outlined.WaterDrop)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onLogout: () -> Unit = { },
    modifier: Modifier = Modifier
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val uiState by viewModel.uiState.collectAsState()
    val archivedActivities by viewModel.archivedActivities.collectAsState()
    var showLogoutConfirmDialog by remember { mutableStateOf(false) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showPhotoBottomSheet by remember { mutableStateOf(false) }
    var showCropDialog by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showArchivedSheet by remember { mutableStateOf(false) }
    var cropTargetFile by remember { mutableStateOf<File?>(null) }

    val cameraTempFile = remember { File(context.cacheDir, "camera_profile_temp.jpg") }
    val cameraUri = remember(cameraTempFile) {
        try {
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                cameraTempFile
            )
        } catch (_: Exception) {
            null
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && cameraTempFile.exists() && cameraTempFile.length() > 0) {
            coroutineScope.launch {
                val rawFile = File(context.filesDir, "user_profile_avatar_raw.jpg")
                cameraTempFile.copyTo(rawFile, overwrite = true)
                cropTargetFile = rawFile
                showPhotoBottomSheet = false
                showCropDialog = true
            }
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        uri?.let {
            coroutineScope.launch {
                val rawFile = viewModel.prepareRawImageForCrop(it)
                if (rawFile != null) {
                    cropTargetFile = rawFile
                    showPhotoBottomSheet = false
                    showCropDialog = true
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.logoutEvent.collect {
            onLogout()
        }
    }

    // Title-case the user's name cleanly
    val titleCasedName = remember(uiState.name) {
        val trimmed = uiState.name.trim()
        if (trimmed.isEmpty()) "Member"
        else trimmed.split("\\s+".toRegex()).joinToString(" ") { word ->
            word.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
        }
    }

    val initialLetter = titleCasedName.firstOrNull()?.uppercaseChar()?.toString() ?: "D"

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(OffWhiteBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Screen Header: Profile on left, three-line menu icon on top-right
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Profile",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = CharcoalDark,
                        fontSize = 22.sp
                    )
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Your identity and personal practices",
                    style = MaterialTheme.typography.bodySmall.copy(color = CharcoalMuted)
                )
            }

            IconButton(
                onClick = { showSettingsSheet = true },
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Menu,
                    contentDescription = "Settings Menu",
                    tint = CharcoalDark,
                    modifier = Modifier.size(26.dp)
                )
            }
        }

        // 1. Centered Profile Card (Identity & Streaks Only)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = WarmCardSurface),
            border = BorderStroke(1.dp, SubtleBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp, horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Interactive User Avatar Circle (72.dp, no camera badge)
                Surface(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .clickable { showPhotoBottomSheet = true },
                    shape = CircleShape,
                    color = BotanicalTint,
                    border = BorderStroke(2.dp, SagePrimary.copy(alpha = 0.5f))
                ) {
                    val avatarUri = uiState.avatarUri
                    val preset = BOTANICAL_PRESETS.find { it.id == avatarUri }

                    when {
                        preset != null -> {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = preset.icon,
                                    contentDescription = preset.name,
                                    tint = SagePrimary,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                        }
                        avatarUri.isNotBlank() && File(avatarUri).let { it.exists() && it.length() > 0L } -> {
                            AsyncImage(
                                model = File(avatarUri),
                                contentDescription = "Profile Picture",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        }
                        avatarUri.isBlank() && uiState.customPhotoUri != null && File(uiState.customPhotoUri!!).let { it.exists() && it.length() > 0L } -> {
                            AsyncImage(
                                model = File(uiState.customPhotoUri!!),
                                contentDescription = "Profile Picture",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        }
                        else -> {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = initialLetter,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = SagePrimary,
                                        fontSize = 26.sp
                                    )
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Bold Title-Cased Name
                Text(
                    text = titleCasedName,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = CharcoalDark,
                        fontSize = 20.sp
                    )
                )

                Spacer(modifier = Modifier.height(6.dp))

                // "Member since Nov 2026" soft sage pill
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = BotanicalTint,
                    border = BorderStroke(0.5.dp, SagePrimary.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = uiState.memberSinceText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Medium,
                            color = SagePrimary,
                            fontSize = 11.5.sp
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Clean "Edit Profile" outlined pill button
                OutlinedButton(
                    onClick = { viewModel.openEditProfile() },
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, SagePrimary),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = SagePrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = null,
                        tint = SagePrimary,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Edit Profile",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = SagePrimary,
                            fontSize = 13.sp
                        )
                    )
                }
            }
        }

        // 2. 3-Column Habit Snapshot Row (Current Streak, Completion, Total Check-ins)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SnapshotMetricCard(
                title = "Current Streak",
                value = "${uiState.currentStreak} ${if (uiState.currentStreak == 1) "Day" else "Days"}",
                icon = Icons.Outlined.LocalFireDepartment,
                modifier = Modifier.weight(1f)
            )
            SnapshotMetricCard(
                title = "Completion",
                value = "${uiState.completionRate}%",
                modifier = Modifier.weight(1f)
            )
            SnapshotMetricCard(
                title = "Total Check-ins",
                value = "${uiState.totalCheckins}",
                modifier = Modifier.weight(1f)
            )
        }

        // 3. Active Practices Section (Clean read-only list for friend/profile viewing)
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
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Active Practices",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = CharcoalDark,
                            fontSize = 15.sp
                        )
                    )

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = BotanicalTint
                    ) {
                        Text(
                            text = "${uiState.activePractices.size} habits",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = SagePrimary,
                                fontSize = 11.sp
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (uiState.activePractices.isEmpty()) {
                    Text(
                        text = "No active habits yet. Add habits on Today screen to start building streaks.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = CharcoalMuted,
                            fontSize = 12.5.sp
                        ),
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        uiState.activePractices.forEach { practice ->
                            val habit = practice.activity
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(WarmBeigeSurface)
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Habit Icon
                                Surface(
                                    modifier = Modifier.size(36.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    color = BotanicalTint
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = ActivityIcons.getIcon(habit.iconName),
                                            contentDescription = habit.name,
                                            tint = SagePrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = habit.name,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            color = CharcoalDark,
                                            fontSize = 13.5.sp
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${habit.category} • ${habit.targetDaysPerWeek}x / week",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = CharcoalMuted,
                                            fontSize = 11.5.sp
                                        )
                                    )
                                }

                                // Streak Badge
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (practice.currentStreak > 0) SagePrimary else BotanicalTint
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.LocalFireDepartment,
                                            contentDescription = null,
                                            tint = if (practice.currentStreak > 0) Color.White else SagePrimary,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = "${practice.currentStreak}d",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = if (practice.currentStreak > 0) Color.White else SagePrimary,
                                                fontSize = 11.sp
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }

    // THREE-LINE MENU SHEET (ModalBottomSheet with Account Info, Preferences, Data & Sync, Log Out)
    if (showSettingsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSettingsSheet = false },
            containerColor = WarmCardSurface,
            dragHandle = {
                Surface(
                    modifier = Modifier
                        .padding(vertical = 10.dp)
                        .size(width = 38.dp, height = 4.dp),
                    shape = RoundedCornerShape(2.dp),
                    color = CharcoalMuted.copy(alpha = 0.35f)
                ) {}
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Text(
                    text = "Settings & Account",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = CharcoalDark,
                        fontSize = 18.sp
                    )
                )

                // 1. Account Info Section
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = WarmBeigeSurface),
                    border = BorderStroke(1.dp, SubtleBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier.size(38.dp),
                            shape = CircleShape,
                            color = BotanicalTint
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Person,
                                    contentDescription = null,
                                    tint = SagePrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Account",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Medium,
                                    color = CharcoalMuted
                                )
                            )
                            Text(
                                text = if (uiState.isLoggedIn && uiState.email.isNotBlank()) {
                                    uiState.email
                                } else {
                                    uiState.name.ifBlank { "Signed-in Account" }
                                },
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = CharcoalDark,
                                    fontSize = 13.5.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                showSettingsSheet = false
                                viewModel.openEditProfile()
                            },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, SagePrimary),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = SagePrimary),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Edit",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold)
                            )
                        }
                    }
                }

                // 2. Preferences Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = WarmBeigeSurface),
                    border = BorderStroke(1.dp, SubtleBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Preferences",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = CharcoalDark,
                                fontSize = 13.sp
                            )
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Daily Reminder Notification time picker row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    showSettingsSheet = false
                                    viewModel.openReminderDialog()
                                }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                modifier = Modifier.size(34.dp),
                                shape = RoundedCornerShape(8.dp),
                                color = BotanicalTint
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.Notifications,
                                        contentDescription = null,
                                        tint = SagePrimary,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Daily Reminder Notification",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Medium,
                                        color = CharcoalDark,
                                        fontSize = 13.sp
                                    )
                                )
                                val reminderSummary = when {
                                    !uiState.reminderEnabled -> "Disabled"
                                    uiState.reminderMode == "1_TIME" -> "1 notification daily (8:00 PM)"
                                    else -> "3 notifications daily (8:30 AM, 2:00 PM, 8:00 PM)"
                                }
                                Text(
                                    text = reminderSummary,
                                    style = MaterialTheme.typography.labelSmall.copy(color = CharcoalMuted)
                                )
                            }

                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "Edit Time",
                                tint = CharcoalMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp),
                            color = SubtleBorder
                        )

                        // Haptic Feedback Toggle
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                modifier = Modifier.size(34.dp),
                                shape = RoundedCornerShape(8.dp),
                                color = BotanicalTint
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.Vibration,
                                        contentDescription = null,
                                        tint = SagePrimary,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Haptic Feedback",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Medium,
                                        color = CharcoalDark,
                                        fontSize = 13.sp
                                    )
                                )
                                Text(
                                    text = "Vibration when completing habits",
                                    style = MaterialTheme.typography.labelSmall.copy(color = CharcoalMuted)
                                )
                            }

                            Switch(
                                checked = uiState.hapticEnabled,
                                onCheckedChange = { viewModel.toggleHapticFeedback(it) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = SagePrimary,
                                    uncheckedTrackColor = SubtleBorder
                                )
                            )
                        }
                    }
                }

                // 3. Data & Sync Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = WarmBeigeSurface),
                    border = BorderStroke(1.dp, SubtleBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                modifier = Modifier.size(34.dp),
                                shape = RoundedCornerShape(8.dp),
                                color = BotanicalTint
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.CloudDone,
                                        contentDescription = null,
                                        tint = SagePrimary,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Cloud & Local Sync Active",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Medium,
                                        color = CharcoalDark,
                                        fontSize = 13.sp
                                    )
                                )
                                Text(
                                    text = uiState.lastBackup,
                                    style = MaterialTheme.typography.labelSmall.copy(color = SagePrimary)
                                )
                            }

                            OutlinedButton(
                                onClick = { viewModel.triggerBackup() },
                                enabled = !uiState.isSyncing,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, SagePrimary),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = SagePrimary),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = if (uiState.isSyncing) "Syncing..." else "Sync Now",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold)
                                )
                            }
                        }

                        if (uiState.backupSuccessMessage != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = uiState.backupSuccessMessage!!,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (uiState.backupIsError) ErrorMuted else SagePrimary,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 11.sp
                                )
                            )
                        }
                    }
                }

                // 3.5 Archived Practices Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = WarmBeigeSurface),
                    border = BorderStroke(1.dp, SubtleBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showSettingsSheet = false
                                showArchivedSheet = true
                            }
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                modifier = Modifier.size(34.dp),
                                shape = RoundedCornerShape(8.dp),
                                color = BotanicalTint
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Archive,
                                        contentDescription = null,
                                        tint = SagePrimary,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Column {
                                Text(
                                    text = "Archived Practices",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Medium,
                                        color = CharcoalDark,
                                        fontSize = 13.sp
                                    )
                                )
                                Text(
                                    text = "${archivedActivities.size} practices archived",
                                    style = MaterialTheme.typography.labelSmall.copy(color = CharcoalMuted)
                                )
                            }
                        }

                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "View Archived Practices",
                            tint = CharcoalMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // 3.7 Privacy & Data Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = WarmBeigeSurface),
                    border = BorderStroke(1.dp, SubtleBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showSettingsSheet = false
                                showPrivacyDialog = true
                            }
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                modifier = Modifier.size(34.dp),
                                shape = RoundedCornerShape(8.dp),
                                color = BotanicalTint
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.Shield,
                                        contentDescription = null,
                                        tint = SagePrimary,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Column {
                                Text(
                                    text = "Privacy & Data",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Medium,
                                        color = CharcoalDark,
                                        fontSize = 13.sp
                                    )
                                )
                                Text(
                                    text = "How your habits & photos are stored",
                                    style = MaterialTheme.typography.labelSmall.copy(color = CharcoalMuted)
                                )
                            }
                        }

                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "View Privacy & Data Policy",
                            tint = CharcoalMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // 4. Log Out row
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            showSettingsSheet = false
                            showLogoutConfirmDialog = true
                        },
                    shape = RoundedCornerShape(12.dp),
                    color = ErrorMuted.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, ErrorMuted.copy(alpha = 0.2f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Logout,
                            contentDescription = "Log Out",
                            tint = ErrorMuted,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Log Out",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = ErrorMuted,
                                fontSize = 13.5.sp
                            )
                        )
                    }
                }

                // 4.5 Delete Account row
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            showSettingsSheet = false
                            viewModel.clearDeleteAccountError()
                            showDeleteAccountDialog = true
                        },
                    shape = RoundedCornerShape(12.dp),
                    color = WarmBeigeSurface,
                    border = BorderStroke(1.dp, SubtleBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = "Delete Account",
                            tint = ErrorMuted.copy(alpha = 0.85f),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Delete Account",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Medium,
                                color = ErrorMuted.copy(alpha = 0.9f),
                                fontSize = 13.sp
                            )
                        )
                    }
                }

                // Footer: App Version
                val appVersion = remember(context) {
                    try {
                        context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.0.0"
                    } catch (_: Exception) {
                        "1.0.0"
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Daynox v$appVersion • Mindful Daily Practices",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = CharcoalMuted,
                            fontSize = 11.sp
                        )
                    )
                }
            }
        }
    }

    if (showArchivedSheet) {
        ArchivedPracticesSheet(
            archivedActivities = archivedActivities,
            onDismiss = { showArchivedSheet = false },
            onRestore = { id ->
                viewModel.unarchiveActivity(id)
                if (archivedActivities.size <= 1) {
                    showArchivedSheet = false
                }
            },
            onDelete = { id ->
                viewModel.deleteActivity(id)
                if (archivedActivities.size <= 1) {
                    showArchivedSheet = false
                }
            }
        )
    }

    // UPDATE PROFILE PHOTO BOTTOM SHEET
    if (showPhotoBottomSheet) {
        val hasCustomPhoto = uiState.customPhotoUri != null && File(uiState.customPhotoUri!!).exists()
        val isCustomPhotoActive = hasCustomPhoto && uiState.avatarUri == uiState.customPhotoUri

        ModalBottomSheet(
            onDismissRequest = { showPhotoBottomSheet = false },
            containerColor = WarmCardSurface,
            dragHandle = {
                Surface(
                    modifier = Modifier
                        .padding(vertical = 10.dp)
                        .size(width = 38.dp, height = 4.dp),
                    shape = RoundedCornerShape(2.dp),
                    color = CharcoalMuted.copy(alpha = 0.35f)
                ) {}
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Column {
                    Text(
                        text = "Update Profile Photo",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = CharcoalDark,
                            fontSize = 18.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Choose your custom photo, adjust its crop, or pick a botanical avatar",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = CharcoalMuted,
                            fontSize = 12.5.sp
                        )
                    )
                }

                // Top Card: Circular PFP on left (56.dp) and single 'Upload New' pill button on right
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = WarmBeigeSurface),
                    border = BorderStroke(1.dp, SubtleBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Active circular PFP avatar on the left (56.dp)
                        Surface(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape),
                            shape = CircleShape,
                            color = BotanicalTint,
                            border = BorderStroke(1.5.dp, SagePrimary.copy(alpha = 0.5f))
                        ) {
                            val avatarUri = uiState.avatarUri
                            val preset = BOTANICAL_PRESETS.find { it.id == avatarUri }
                            when {
                                preset != null -> {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = preset.icon,
                                            contentDescription = preset.name,
                                            tint = SagePrimary,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                }
                                avatarUri.isNotBlank() && File(avatarUri).exists() -> {
                                    AsyncImage(
                                        model = File(avatarUri),
                                        contentDescription = "Active Avatar",
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(CircleShape),
                                        contentScale = ContentScale.Fit
                                    )
                                }
                                hasCustomPhoto -> {
                                    AsyncImage(
                                        model = File(uiState.customPhotoUri!!),
                                        contentDescription = "Active Avatar",
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(CircleShape),
                                        contentScale = ContentScale.Fit
                                    )
                                }
                                else -> {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = initialLetter,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = SagePrimary,
                                                fontSize = 22.sp
                                            )
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.weight(1f))

                        // Single 'Upload New' sage-green pill button (#3D5A45) on right with maxLines = 1
                        Button(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SagePrimary),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.PhotoLibrary,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Upload New",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                    fontSize = 12.sp
                                ),
                                maxLines = 1
                            )
                        }
                    }
                }

                // Divider: OR PICK A BOTANICAL AVATAR
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HorizontalDivider(modifier = Modifier.weight(1f), color = SubtleBorder)
                    Text(
                        text = "OR PICK A BOTANICAL AVATAR",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = CharcoalMuted,
                            fontSize = 10.5.sp,
                            letterSpacing = 0.8.sp
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                    HorizontalDivider(modifier = Modifier.weight(1f), color = SubtleBorder)
                }

                // 2x3 Grid of 6 Minimalist Sage-and-Cream Botanical Avatars
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    val chunkedPresets = BOTANICAL_PRESETS.chunked(3)
                    chunkedPresets.forEach { rowPresets ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowPresets.forEach { preset ->
                                val isSelected = uiState.avatarUri == preset.id
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable {
                                            viewModel.setUserAvatar(preset.id)
                                            showPhotoBottomSheet = false
                                        },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isSelected) BotanicalTint else WarmBeigeSurface,
                                    border = BorderStroke(
                                        if (isSelected) 2.dp else 1.dp,
                                        if (isSelected) SagePrimary else SubtleBorder
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Surface(
                                                modifier = Modifier.size(46.dp),
                                                shape = CircleShape,
                                                color = BotanicalTint,
                                                border = BorderStroke(1.dp, SagePrimary.copy(alpha = 0.35f))
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = preset.icon,
                                                        contentDescription = preset.name,
                                                        tint = SagePrimary,
                                                        modifier = Modifier.size(24.dp)
                                                    )
                                                }
                                            }

                                            if (isSelected) {
                                                Surface(
                                                    modifier = Modifier
                                                        .size(16.dp)
                                                        .align(Alignment.TopEnd),
                                                    shape = CircleShape,
                                                    color = SagePrimary
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Icon(
                                                            imageVector = Icons.Default.Check,
                                                            contentDescription = null,
                                                            tint = Color.White,
                                                            modifier = Modifier.size(10.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(6.dp))

                                        Text(
                                            text = preset.name,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                                color = if (isSelected) SagePrimary else CharcoalDark,
                                                fontSize = 11.5.sp
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Option 4: Remove Photo (revert to initial letter)
                if (uiState.avatarUri.isNotBlank()) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                viewModel.removeAvatar()
                                showPhotoBottomSheet = false
                            },
                        shape = RoundedCornerShape(12.dp),
                        color = Color.Transparent
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = null,
                                tint = ErrorMuted,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Remove Photo & Use Initial",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Medium,
                                    color = ErrorMuted,
                                    fontSize = 13.sp
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    // AVATAR CROP DIALOG (Interactive drag, pinch, and zoom slider with circular viewport)
    if (showCropDialog && cropTargetFile != null && cropTargetFile!!.exists()) {
        AvatarCropDialog(
            sourceFile = cropTargetFile!!,
            onDismiss = { showCropDialog = false },
            onApplyCrop = { scale, panX, panY, viewportSizePx ->
                viewModel.cropAndSaveAvatar(cropTargetFile!!, scale, panX, panY, viewportSizePx)
                showCropDialog = false
            }
        )
    }

    // Edit Profile Dialog
    if (uiState.showEditDialog) {
        var editedName by remember(uiState.name) { mutableStateOf(uiState.name) }

        val textFieldColors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color(0xFF1E2420),
            unfocusedTextColor = Color(0xFF1E2420),
            focusedBorderColor = Color(0xFF3D5A45),
            unfocusedBorderColor = Color(0xFF8A948D),
            focusedLabelColor = Color(0xFF3D5A45),
            unfocusedLabelColor = Color(0xFF8A948D),
            cursorColor = Color(0xFF3D5A45)
        )
        val textStyle = MaterialTheme.typography.bodyMedium.copy(
            color = Color(0xFF1E2420),
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp
        )

        AlertDialog(
            onDismissRequest = { viewModel.closeEditProfile() },
            title = {
                Text(
                    text = "Edit Profile",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = CharcoalDark
                    )
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    // Centered Avatar & Change Photo Button
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .clickable {
                                    viewModel.closeEditProfile()
                                    showPhotoBottomSheet = true
                                },
                            shape = CircleShape,
                            color = BotanicalTint,
                            border = BorderStroke(2.dp, SagePrimary.copy(alpha = 0.5f))
                        ) {
                            val avatarUri = uiState.avatarUri
                            val preset = BOTANICAL_PRESETS.find { it.id == avatarUri }
                            when {
                                preset != null -> {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = preset.icon,
                                            contentDescription = preset.name,
                                            tint = SagePrimary,
                                            modifier = Modifier.size(36.dp)
                                        )
                                    }
                                }
                                avatarUri.isNotBlank() && File(avatarUri).exists() -> {
                                    AsyncImage(
                                        model = File(avatarUri),
                                        contentDescription = "Profile Picture",
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(CircleShape),
                                        contentScale = ContentScale.Fit
                                    )
                                }
                                else -> {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = initialLetter,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = SagePrimary,
                                                fontSize = 28.sp
                                            )
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Compact 'Change Photo' button directly beneath the avatar
                        OutlinedButton(
                            onClick = {
                                viewModel.closeEditProfile()
                                showPhotoBottomSheet = true
                            },
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, SagePrimary),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = SagePrimary),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.PhotoCamera,
                                contentDescription = null,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Change Photo",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.5.sp
                                ),
                                maxLines = 1
                            )
                        }
                    }

                    HorizontalDivider(color = SubtleBorder)

                    OutlinedTextField(
                        value = editedName,
                        onValueChange = { editedName = it },
                        label = { Text("Full Name") },
                        singleLine = true,
                        textStyle = textStyle,
                        colors = textFieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = uiState.email,
                        onValueChange = { },
                        label = { Text("Email Address") },
                        readOnly = true,
                        enabled = false,
                        supportingText = {
                            Text(
                                text = "Sign-in email is tied to your account and cannot be edited here",
                                color = CharcoalMuted,
                                fontSize = 11.sp
                            )
                        },
                        singleLine = true,
                        textStyle = textStyle.copy(color = CharcoalMuted),
                        colors = textFieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.saveProfile(editedName) },
                    enabled = editedName.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = SagePrimary)
                ) {
                    Text("Save", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.closeEditProfile() }) {
                    Text("Cancel", color = CharcoalMuted)
                }
            },
            containerColor = WarmCardSurface
        )
    }

    // Reminder Settings Dialog
    if (uiState.showReminderDialog) {
        ReminderSettingsDialog(
            initialEnabled = uiState.reminderEnabled,
            initialMode = uiState.reminderMode,
            onDismiss = { viewModel.closeReminderDialog() },
            onSave = { enabled, mode ->
                viewModel.setReminderSettings(enabled, mode)
            }
        )
    }

    // Logout Confirmation Dialog
    if (showLogoutConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirmDialog = false },
            title = {
                Text(
                    text = "Log Out",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = CharcoalDark
                    )
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to log out of Daynox? Your local streak records are safely preserved.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = CharcoalMedium)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutConfirmDialog = false
                        viewModel.logout()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorMuted)
                ) {
                    Text("Log Out", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirmDialog = false }) {
                    Text("Cancel", color = CharcoalMuted)
                }
            },
            containerColor = WarmCardSurface
        )
    }

    // Delete Account Confirmation Dialog
    if (showDeleteAccountDialog) {
        var confirmPassword by remember { mutableStateOf("") }
        var passwordVisible by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = {
                if (!uiState.isDeletingAccount) {
                    showDeleteAccountDialog = false
                }
            },
            title = {
                Text(
                    text = "Delete Account",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = CharcoalDark
                    )
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "This permanently deletes your Daynox account, cloud habits, and check-in history. This action cannot be undone.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = CharcoalMedium,
                            lineHeight = 18.sp
                        )
                    )
                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = {
                            confirmPassword = it
                            if (uiState.deleteAccountError != null) {
                                viewModel.clearDeleteAccountError()
                            }
                        },
                        label = { Text("Confirm Password") },
                        singleLine = true,
                        enabled = !uiState.isDeletingAccount,
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                    contentDescription = "Toggle password visibility",
                                    tint = CharcoalMuted
                                )
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = CharcoalDark,
                            unfocusedTextColor = CharcoalDark,
                            focusedBorderColor = ErrorMuted,
                            unfocusedBorderColor = SubtleBorder,
                            focusedLabelColor = ErrorMuted,
                            cursorColor = ErrorMuted
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (uiState.deleteAccountError != null) {
                        Text(
                            text = uiState.deleteAccountError!!,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = ErrorMuted,
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.deleteAccount(confirmPassword) },
                    enabled = confirmPassword.isNotEmpty() && !uiState.isDeletingAccount,
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorMuted)
                ) {
                    Text(
                        text = if (uiState.isDeletingAccount) "Deleting..." else "Delete Forever",
                        color = Color.White
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteAccountDialog = false },
                    enabled = !uiState.isDeletingAccount
                ) {
                    Text("Cancel", color = CharcoalMuted)
                }
            },
            containerColor = WarmCardSurface
        )
    }

    // Privacy & Data Dialog
    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = {
                Text(
                    text = "Privacy & Data",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = CharcoalDark
                    )
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "• Account & Habits: Your name, email, habits, and check-in history are synced securely with Firebase Authentication and Cloud Firestore so your progress stays backed up.",
                        style = MaterialTheme.typography.bodySmall.copy(color = CharcoalMedium, lineHeight = 18.sp)
                    )
                    Text(
                        text = "• Photos & Avatars: Profile photos and habit proof photos are stored privately on your device.",
                        style = MaterialTheme.typography.bodySmall.copy(color = CharcoalMedium, lineHeight = 18.sp)
                    )
                    Text(
                        text = "• Notifications: Daily reminders run locally on your device using Android WorkManager—no third-party push trackers are used.",
                        style = MaterialTheme.typography.bodySmall.copy(color = CharcoalMedium, lineHeight = 18.sp)
                    )
                    Text(
                        text = "• Your Control: You can permanently delete your account and all cloud/local data anytime from Settings → Delete Account.",
                        style = MaterialTheme.typography.bodySmall.copy(color = CharcoalMedium, lineHeight = 18.sp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showPrivacyDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = SagePrimary)
                ) {
                    Text("Got It", color = Color.White)
                }
            },
            containerColor = WarmCardSurface
        )
    }
}

@Composable
fun AvatarCropDialog(
    sourceFile: File,
    onDismiss: () -> Unit,
    onApplyCrop: (scale: Float, panX: Float, panY: Float, viewportSizePx: Float) -> Unit
) {
    val density = LocalDensity.current
    val viewportSizeDp = 270.dp
    val viewportSizePx = remember(density) { with(density) { viewportSizeDp.toPx() } }

    var scale by remember { mutableFloatStateOf(1.0f) }
    var panX by remember { mutableFloatStateOf(0f) }
    var panY by remember { mutableFloatStateOf(0f) }

    // Read bitmap dimensions to clamp pan boundaries
    val bitmapDimensions = remember(sourceFile.absolutePath) {
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(sourceFile.absolutePath, options)
        var w = options.outWidth.toFloat()
        var h = options.outHeight.toFloat()
        try {
            val exif = ExifInterface(sourceFile.absolutePath)
            val orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
            if (orientation == ExifInterface.ORIENTATION_ROTATE_90 || orientation == ExifInterface.ORIENTATION_ROTATE_270) {
                val temp = w
                w = h
                h = temp
            }
        } catch (_: Exception) {}
        Pair(maxOf(w, 1f), maxOf(h, 1f))
    }

    val (imgW, imgH) = bitmapDimensions
    val baseScale = minOf(viewportSizePx / imgW, viewportSizePx / imgH)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            color = WarmCardSurface,
            border = BorderStroke(1.dp, SubtleBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Dialog Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Crop Profile Picture",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = CharcoalDark,
                                fontSize = 17.5.sp
                            )
                        )
                        Text(
                            text = "Position your photo inside the circle",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = CharcoalMuted,
                                fontSize = 12.sp
                            )
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Cancel",
                            tint = CharcoalMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Interactive Crop Viewport Box (with dark #141816 backdrop)
                Box(
                    modifier = Modifier
                        .size(viewportSizeDp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF141816))
                        .pointerInput(viewportSizePx) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                scale = (scale * zoom).coerceIn(0.85f, 3.5f)
                                val currTotalScale = baseScale * scale
                                val currMaxPanX = maxOf(viewportSizePx * 0.35f, (imgW * currTotalScale - viewportSizePx * 0.4f) / 2f)
                                val currMaxPanY = maxOf(viewportSizePx * 0.35f, (imgH * currTotalScale - viewportSizePx * 0.4f) / 2f)
                                panX = (panX + pan.x).coerceIn(-currMaxPanX, currMaxPanX)
                                panY = (panY + pan.y).coerceIn(-currMaxPanY, currMaxPanY)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    // Preview Image Layer with Pan and Scale transforms (ContentScale.Fit)
                    AsyncImage(
                        model = sourceFile,
                        contentDescription = "Crop Preview",
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                                translationX = panX
                                translationY = panY
                            },
                        contentScale = ContentScale.Fit
                    )

                    // Circular Crop Mask & Guidelines Overlay
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val radius = size.minDimension / 2f
                        val center = Offset(size.width / 2f, size.height / 2f)

                        // Scrim masking outside the circle
                        val maskPath = Path().apply {
                            addRect(Rect(0f, 0f, size.width, size.height))
                            addOval(Rect(center.x - radius, center.y - radius, center.x + radius, center.y + radius))
                            fillType = PathFillType.EvenOdd
                        }
                        drawPath(maskPath, color = Color.Black.copy(alpha = 0.55f))

                        // Circular Border Guide
                        drawCircle(
                            color = Color.White.copy(alpha = 0.9f),
                            radius = radius,
                            center = center,
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }
                }

                // Standard Material 3 Zoom Slider between Zoom icons
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ZoomOut,
                            contentDescription = "Zoom Out",
                            tint = CharcoalMuted,
                            modifier = Modifier.size(20.dp)
                        )
                        Slider(
                            value = scale,
                            onValueChange = { newScale ->
                                scale = newScale
                                val currTotalScale = baseScale * scale
                                val currMaxPanX = maxOf(viewportSizePx * 0.35f, (imgW * currTotalScale - viewportSizePx * 0.4f) / 2f)
                                val currMaxPanY = maxOf(viewportSizePx * 0.35f, (imgH * currTotalScale - viewportSizePx * 0.4f) / 2f)
                                panX = panX.coerceIn(-currMaxPanX, currMaxPanX)
                                panY = panY.coerceIn(-currMaxPanY, currMaxPanY)
                            },
                            valueRange = 0.85f..3.0f,
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 8.dp),
                            colors = SliderDefaults.colors(
                                thumbColor = SagePrimary,
                                activeTrackColor = SagePrimary,
                                inactiveTrackColor = BotanicalTint
                            )
                        )
                        Icon(
                            imageVector = Icons.Outlined.ZoomIn,
                            contentDescription = "Zoom In",
                            tint = CharcoalMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Text(
                        text = "Drag image to pan • Pinch or use slider to zoom",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = CharcoalMuted,
                            fontSize = 11.sp
                        )
                    )
                }

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, SubtleBorder),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CharcoalDark)
                    ) {
                        Text("Cancel", style = MaterialTheme.typography.labelMedium)
                    }

                    Button(
                        onClick = { onApplyCrop(scale, panX, panY, viewportSizePx) },
                        modifier = Modifier.weight(1.3f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SagePrimary)
                    ) {
                        Text("Set Photo", style = MaterialTheme.typography.labelMedium.copy(color = Color.White))
                    }
                }
            }
        }
    }
}

@Composable
private fun SnapshotMetricCard(
    title: String,
    value: String,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.height(80.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = WarmCardSurface),
        border = BorderStroke(1.dp, SubtleBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = SagePrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                }
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = CharcoalDark,
                        fontSize = 15.sp
                    )
                )
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = CharcoalMuted,
                    fontSize = 11.sp
                )
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ArchivedPracticesSheet(
    archivedActivities: List<ActivityWithStats>,
    onDismiss: () -> Unit,
    onRestore: (Int) -> Unit,
    onDelete: (Int) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = WarmCardSurface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
            Text(
                text = "Archived Practices",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = CharcoalDark,
                    fontSize = 19.sp
                )
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Hidden from daily view. All streak and calendar records are preserved.",
                style = MaterialTheme.typography.bodySmall.copy(color = CharcoalMuted)
            )
            Spacer(modifier = Modifier.height(16.dp))

            if (archivedActivities.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No archived practices",
                        style = MaterialTheme.typography.bodyMedium.copy(color = CharcoalMuted)
                    )
                }
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    archivedActivities.forEach { item ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFFFAF9F6),
                            border = BorderStroke(1.dp, SubtleBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Surface(
                                        modifier = Modifier.size(38.dp),
                                        shape = RoundedCornerShape(10.dp),
                                        color = BotanicalTint
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = ActivityIcons.getIcon(item.activity.iconName),
                                                contentDescription = null,
                                                tint = SagePrimary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = item.activity.name,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.SemiBold,
                                                color = CharcoalDark,
                                                fontSize = 15.sp
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${item.totalCompletions} total completions • ${item.longestStreak}d best streak",
                                            style = MaterialTheme.typography.labelSmall.copy(color = CharcoalMuted)
                                        )
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    TextButton(
                                        onClick = { onRestore(item.activity.id) },
                                        colors = ButtonDefaults.textButtonColors(contentColor = SagePrimary)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Unarchive,
                                            contentDescription = "Restore",
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Restore",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold)
                                        )
                                    }

                                    IconButton(
                                        onClick = { onDelete(item.activity.id) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Delete Permanently",
                                            tint = Color(0xFFBA1A1A),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}