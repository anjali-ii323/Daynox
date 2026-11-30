package com.example.daywell.ui.screens.auth

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.daywell.R
import com.example.daywell.ui.theme.BotanicalTint
import com.example.daywell.ui.theme.CharcoalDark
import com.example.daywell.ui.theme.CharcoalMuted
import com.example.daywell.ui.theme.OffWhiteBackground
import com.example.daywell.ui.theme.SagePrimary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(
    onSplashFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    // 3D Entrance Animatable values
    val scale = remember { Animatable(0.2f) }
    val rotationX = remember { Animatable(35f) }
    val rotationY = remember { Animatable(-30f) }
    val alpha = remember { Animatable(0f) }
    val elevation = remember { Animatable(0f) }
    val textAlpha = remember { Animatable(0f) }
    val textOffsetY = remember { Animatable(40f) }

    LaunchedEffect(Unit) {
        // Step 1: 3D logo zoom, tilt and glow emergence
        launch {
            scale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        launch {
            alpha.animateTo(1f, animationSpec = tween(600, easing = LinearOutSlowInEasing))
        }
        launch {
            rotationX.animateTo(0f, animationSpec = tween(1200, easing = FastOutSlowInEasing))
        }
        launch {
            rotationY.animateTo(0f, animationSpec = tween(1400, easing = FastOutSlowInEasing))
        }
        launch {
            elevation.animateTo(24f, animationSpec = tween(1000, easing = FastOutSlowInEasing))
        }

        // Step 2: Animate app title & botanical tagline
        delay(400)
        launch {
            textAlpha.animateTo(1f, animationSpec = tween(800, easing = FastOutSlowInEasing))
        }
        launch {
            textOffsetY.animateTo(0f, animationSpec = tween(800, easing = FastOutSlowInEasing))
        }

        // Step 3: Hold 3D logo showcase, then navigate forward smoothly
        delay(1800)
        onSplashFinished()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(OffWhiteBackground),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // 3D Animated Card with official App Logo
            Surface(
                modifier = Modifier
                    .size(150.dp)
                    .graphicsLayer {
                        this.scaleX = scale.value
                        this.scaleY = scale.value
                        this.rotationX = rotationX.value
                        this.rotationY = rotationY.value
                        this.alpha = alpha.value
                        this.cameraDistance = 18f * density
                    }
                    .shadow(
                        elevation = elevation.value.dp,
                        shape = RoundedCornerShape(38.dp),
                        spotColor = SagePrimary.copy(alpha = 0.5f),
                        ambientColor = CharcoalDark.copy(alpha = 0.2f)
                    ),
                shape = RoundedCornerShape(38.dp),
                color = Color.White
            ) {
                Image(
                    painter = painterResource(id = R.drawable.app_logo),
                    contentDescription = "Daynox Logo",
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(38.dp)),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // 3D Floating Typography
            Column(
                modifier = Modifier.graphicsLayer {
                    this.alpha = textAlpha.value
                    this.translationY = textOffsetY.value
                },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "DAYNOX",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = CharcoalDark,
                        letterSpacing = 6.sp,
                        fontSize = 32.sp
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Mindful Daily Consistency",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = CharcoalMuted,
                        fontSize = 14.sp,
                        letterSpacing = 1.sp
                    )
                )
            }
        }
    }
}
