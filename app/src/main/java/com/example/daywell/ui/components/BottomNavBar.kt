package com.example.daywell.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoGraph
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.AutoGraph
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.daywell.ui.theme.CharcoalMuted
import com.example.daywell.ui.theme.NavBorder
import com.example.daywell.ui.theme.OffWhiteBackground
import com.example.daywell.ui.theme.SagePrimary

enum class BottomNavTab(val label: String) {
    TODAY("Today"),
    INSIGHTS("Insights"),
    CALENDAR("Calendar"),
    PROFILE("Profile");

    companion object {
        val MOMENTS = CALENDAR
    }
}

@Composable
fun DaywellBottomBar(
    currentTab: BottomNavTab,
    onTabSelected: (BottomNavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = OffWhiteBackground,
        border = BorderStroke(1.dp, NavBorder),
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BottomNavItem(
                    tab = BottomNavTab.TODAY,
                    label = "Today",
                    filledIcon = Icons.Filled.DateRange,
                    outlinedIcon = Icons.Outlined.DateRange,
                    isSelected = currentTab == BottomNavTab.TODAY,
                    onClick = { onTabSelected(BottomNavTab.TODAY) },
                    modifier = Modifier.weight(1f)
                )

                BottomNavItem(
                    tab = BottomNavTab.INSIGHTS,
                    label = "Insights",
                    filledIcon = Icons.Filled.AutoGraph,
                    outlinedIcon = Icons.Outlined.AutoGraph,
                    isSelected = currentTab == BottomNavTab.INSIGHTS,
                    onClick = { onTabSelected(BottomNavTab.INSIGHTS) },
                    modifier = Modifier.weight(1f)
                )

                BottomNavItem(
                    tab = BottomNavTab.CALENDAR,
                    label = "Calendar",
                    filledIcon = Icons.Filled.CalendarMonth,
                    outlinedIcon = Icons.Outlined.CalendarMonth,
                    isSelected = currentTab == BottomNavTab.CALENDAR,
                    onClick = { onTabSelected(BottomNavTab.CALENDAR) },
                    modifier = Modifier.weight(1f)
                )

                BottomNavItem(
                    tab = BottomNavTab.PROFILE,
                    label = "Profile",
                    filledIcon = Icons.Filled.Person,
                    outlinedIcon = Icons.Outlined.Person,
                    isSelected = currentTab == BottomNavTab.PROFILE,
                    onClick = { onTabSelected(BottomNavTab.PROFILE) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun BottomNavItem(
    tab: BottomNavTab,
    label: String,
    filledIcon: ImageVector,
    outlinedIcon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }

    Column(
        modifier = modifier
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = if (isSelected) filledIcon else outlinedIcon,
            contentDescription = label,
            tint = if (isSelected) SagePrimary else CharcoalMuted,
            modifier = Modifier.size(22.dp)
        )

        Spacer(modifier = Modifier.height(3.dp))

        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (isSelected) SagePrimary else CharcoalMuted,
                fontSize = 11.sp
            )
        )
    }
}

@Composable
fun DaywellAddFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = tween(durationMillis = 100),
        label = "fabScale"
    )

    FloatingActionButton(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = CircleShape,
        containerColor = SagePrimary,
        contentColor = Color.White,
        elevation = FloatingActionButtonDefaults.elevation(
            defaultElevation = 4.dp,
            pressedElevation = 8.dp
        ),
        modifier = modifier
            .size(56.dp)
            .scale(scale)
    ) {
        Icon(
            imageVector = Icons.Filled.Add,
            contentDescription = "Create Activity",
            modifier = Modifier.size(26.dp)
        )
    }
}
