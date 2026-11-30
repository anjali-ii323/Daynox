package com.example.daywell.ui.screens.auth

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.daywell.R
import com.example.daywell.ui.theme.BotanicalTint
import com.example.daywell.ui.theme.CharcoalDark
import com.example.daywell.ui.theme.OffWhiteBackground
import com.example.daywell.ui.theme.SagePrimary
import com.example.daywell.ui.theme.StreakGold
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(
    onSplashFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    // 3D Motion Physics & State Animatable values
    val dropTranslationY = remember { Animatable(-340f) }
    val rotationX = remember { Animatable(58f) }
    val rotationY = remember { Animatable(-48f) }
    val rotationZ = remember { Animatable(14f) }
    val scale = remember { Animatable(0.35f) }
    val alpha = remember { Animatable(0f) }

    // Ground Shadow & Shockwave
    val shadowScale = remember { Animatable(0.2f) }
    val shadowAlpha = remember { Animatable(0f) }
    val shockwaveScale = remember { Animatable(0.5f) }
    val shockwaveAlpha = remember { Animatable(0f) }

    // Specular Sheen (Glint sweeping over logo)
    val sheenProgress = remember { Animatable(0f) }

    // Typography
    val titleAlpha = remember { Animatable(0f) }
    val titleOffsetY = remember { Animatable(32f) }
    val titleLetterSpacing = remember { Animatable(1f) }
    val taglineAlpha = remember { Animatable(0f) }
    val taglineOffsetY = remember { Animatable(22f) }

    // Subtle ambient breathing after landing
    val infiniteTransition = rememberInfiniteTransition(label = "AmbientHover")
    val hoverY by infiniteTransition.animateFloat(
        initialValue = -3.5f,
        targetValue = 3.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "HoverY"
    )
    val hoverRotY by infiniteTransition.animateFloat(
        initialValue = -4.5f,
        targetValue = 4.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "HoverRotY"
    )

    LaunchedEffect(Unit) {
        // --- PHASE 1: Dramatic 3D Drop from Space (0 - 650ms) ---
        launch { alpha.animateTo(1f, tween(250)) }
        launch {
            dropTranslationY.animateTo(
                targetValue = 0f,
                animationSpec = tween(650, easing = FastOutLinearInEasing)
            )
        }
        launch {
            scale.animateTo(
                targetValue = 1f,
                animationSpec = tween(650, easing = FastOutLinearInEasing)
            )
        }
        launch {
            shadowScale.animateTo(
                targetValue = 1f,
                animationSpec = tween(650, easing = FastOutLinearInEasing)
            )
        }
        launch {
            shadowAlpha.animateTo(
                targetValue = 0.55f,
                animationSpec = tween(650, easing = FastOutLinearInEasing)
            )
        }
        launch {
            rotationX.animateTo(
                targetValue = 0f,
                animationSpec = tween(850, easing = FastOutSlowInEasing)
            )
        }
        launch {
            rotationY.animateTo(
                targetValue = 0f,
                animationSpec = tween(950, easing = FastOutSlowInEasing)
            )
        }
        launch {
            rotationZ.animateTo(
                targetValue = 0f,
                animationSpec = tween(750, easing = FastOutSlowInEasing)
            )
        }

        // Wait until impact point (~650ms)
        delay(650)

        // --- PHASE 2: 3D Impact, Ground Shockwave & Rebound Bounce ---
        // Shockwave rings expand on floor
        launch {
            shockwaveAlpha.snapTo(0.85f)
            shockwaveScale.animateTo(
                targetValue = 2.4f,
                animationSpec = tween(650, easing = LinearOutSlowInEasing)
            )
        }
        launch {
            delay(150)
            shockwaveAlpha.animateTo(
                targetValue = 0f,
                animationSpec = tween(500, easing = LinearOutSlowInEasing)
            )
        }

        // Rebound Spring Squash & Stretch
        launch {
            scale.animateTo(
                targetValue = 1.08f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
            scale.animateTo(
                targetValue = 1.0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }

        // Sheen Gleam sweeps diagonally across the logo
        launch {
            sheenProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(750, easing = FastOutSlowInEasing)
            )
        }

        // --- PHASE 3: Typography Reveal ("DAYNOX" + "Own your day.") ---
        delay(200)
        launch {
            titleAlpha.animateTo(1f, tween(500, easing = FastOutSlowInEasing))
        }
        launch {
            titleOffsetY.animateTo(0f, tween(500, easing = FastOutSlowInEasing))
        }
        launch {
            titleLetterSpacing.animateTo(8f, tween(600, easing = FastOutSlowInEasing))
        }

        delay(300)
        launch {
            taglineAlpha.animateTo(1f, tween(500, easing = FastOutSlowInEasing))
        }
        launch {
            taglineOffsetY.animateTo(0f, tween(500, easing = FastOutSlowInEasing))
        }

        // --- PHASE 4: Hold showcase, then seamlessly enter app ---
        delay(1500)
        onSplashFinished()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(OffWhiteBackground),
        contentAlignment = Alignment.Center
    ) {
        // Atmospheric Ambient Radial Glow in the background
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        SagePrimary.copy(alpha = 0.12f),
                        BotanicalTint.copy(alpha = 0.06f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = size.minDimension * 0.75f
                )
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Container holding 3D Logo, Ground Shadow, and Impact Shockwaves
            Box(
                modifier = Modifier.size(240.dp),
                contentAlignment = Alignment.Center
            ) {
                // Ground Floor Shockwave Ring on Landing Impact
                Canvas(
                    modifier = Modifier
                        .size(220.dp)
                        .graphicsLayer {
                            this.scaleX = shockwaveScale.value
                            this.scaleY = shockwaveScale.value
                            this.alpha = shockwaveAlpha.value
                        }
                ) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(StreakGold.copy(alpha = 0.6f), SagePrimary, Color.Transparent)
                        ),
                        style = Stroke(width = 4.dp.toPx())
                    )
                }

                // Dynamic Ground Perspective Shadow
                Canvas(
                    modifier = Modifier
                        .size(width = 160.dp, height = 50.dp)
                        .align(Alignment.Center)
                        .graphicsLayer {
                            this.translationY = 90f
                            this.scaleX = shadowScale.value
                            this.scaleY = shadowScale.value * 0.85f
                            this.alpha = shadowAlpha.value
                        }
                ) {
                    drawOval(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                CharcoalDark.copy(alpha = 0.35f),
                                SagePrimary.copy(alpha = 0.15f),
                                Color.Transparent
                            )
                        )
                    )
                }

                // The 3D Emblem with Depth, Tilt, and Specular Sheen
                Surface(
                    modifier = Modifier
                        .size(150.dp)
                        .graphicsLayer {
                            this.translationY = dropTranslationY.value + if (dropTranslationY.value == 0f) hoverY else 0f
                            this.scaleX = scale.value
                            this.scaleY = scale.value
                            this.rotationX = rotationX.value
                            this.rotationY = rotationY.value + if (rotationY.value == 0f) hoverRotY else 0f
                            this.rotationZ = rotationZ.value
                            this.alpha = alpha.value
                            this.cameraDistance = 12f * density
                        }
                        .shadow(
                            elevation = 24.dp,
                            shape = RoundedCornerShape(38.dp),
                            spotColor = SagePrimary.copy(alpha = 0.5f),
                            ambientColor = CharcoalDark.copy(alpha = 0.25f)
                        ),
                    shape = RoundedCornerShape(38.dp),
                    color = Color.White,
                    border = BorderStroke(
                        2.dp,
                        Brush.linearGradient(
                            listOf(
                                SagePrimary.copy(alpha = 0.4f),
                                Color.White,
                                StreakGold.copy(alpha = 0.35f)
                            )
                        )
                    )
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        // Official Daynox App Logo
                        Image(
                            painter = painterResource(id = R.drawable.app_logo),
                            contentDescription = "Daynox Logo",
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(38.dp)),
                            contentScale = ContentScale.Crop
                        )

                        // 3D Specular Sheen Light Reflection Sweep
                        if (sheenProgress.value in 0.01f..0.99f) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val offsetPx = (sheenProgress.value * 2f - 0.5f) * size.width
                                drawRect(
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color.White.copy(alpha = 0.65f),
                                            Color.Transparent
                                        ),
                                        start = Offset(offsetPx - 60f, 0f),
                                        end = Offset(offsetPx + 60f, size.height)
                                    )
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 3D Typography Entrance: DAYNOX + "Own your day."
            Column(
                modifier = Modifier.graphicsLayer {
                    this.alpha = titleAlpha.value
                    this.translationY = titleOffsetY.value
                },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "DAYNOX",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = CharcoalDark,
                        letterSpacing = titleLetterSpacing.value.sp,
                        fontSize = 32.sp
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Official Tagline Badge: "Own your day."
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = BotanicalTint,
                    border = BorderStroke(1.dp, SagePrimary.copy(alpha = 0.25f)),
                    modifier = Modifier.graphicsLayer {
                        this.alpha = taglineAlpha.value
                        this.translationY = taglineOffsetY.value
                    }
                ) {
                    Text(
                        text = "Own your day.",
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = SagePrimary,
                            fontSize = 14.sp,
                            letterSpacing = 2.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}
