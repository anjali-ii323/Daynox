package com.example.daywell.ui.screens.auth

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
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
import com.example.daywell.ui.theme.SageSecondary
import com.example.daywell.ui.theme.SubtleBorder
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val EditorialEaseOut = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

@Composable
fun SplashScreen(
    onSplashFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Emblem entrance state
    val logoAlpha = remember { Animatable(0f) }
    val logoScale = remember { Animatable(0.88f) }
    val logoOffsetY = remember { Animatable(18f) }

    // Precision orbital ring & subtle ambient halo
    val ringSweep = remember { Animatable(0f) }
    val ringAlpha = remember { Animatable(0f) }
    val auraScale = remember { Animatable(0.75f) }
    val auraAlpha = remember { Animatable(0f) }

    // Subtle specular sheen pass
    val sheenProgress = remember { Animatable(0f) }

    // Typography reveal state
    val titleAlpha = remember { Animatable(0f) }
    val titleOffsetY = remember { Animatable(16f) }
    val titleSpacing = remember { Animatable(7.5f) }
    val dividerWidth = remember { Animatable(0f) }
    val taglineAlpha = remember { Animatable(0f) }
    val taglineOffsetY = remember { Animatable(12f) }

    LaunchedEffect(Unit) {
        // Phase 1: Composed emblem + orbital ring reveal
        launch {
            auraAlpha.animateTo(1f, tween(500, easing = FastOutSlowInEasing))
        }
        launch {
            auraScale.animateTo(1f, tween(950, easing = EditorialEaseOut))
        }
        launch {
            logoAlpha.animateTo(1f, tween(450, easing = FastOutSlowInEasing))
        }
        launch {
            logoScale.animateTo(1f, tween(700, easing = EditorialEaseOut))
        }
        launch {
            logoOffsetY.animateTo(0f, tween(700, easing = EditorialEaseOut))
        }
        launch {
            ringAlpha.animateTo(0.85f, tween(250))
            ringSweep.animateTo(360f, tween(850, easing = EditorialEaseOut))
            ringAlpha.animateTo(0.18f, tween(450, easing = FastOutSlowInEasing))
        }

        // Phase 2: Editorial typography stagger ("DAYNOX" -> hairline rule -> "Own your day.")
        delay(280)
        launch {
            titleAlpha.animateTo(1f, tween(500, easing = EditorialEaseOut))
        }
        launch {
            titleOffsetY.animateTo(0f, tween(550, easing = EditorialEaseOut))
        }
        launch {
            titleSpacing.animateTo(5f, tween(600, easing = EditorialEaseOut))
        }

        delay(140)
        launch {
            dividerWidth.animateTo(32f, tween(420, easing = EditorialEaseOut))
        }
        launch {
            sheenProgress.animateTo(1f, tween(650, easing = FastOutSlowInEasing))
        }

        delay(120)
        launch {
            taglineAlpha.animateTo(1f, tween(480, easing = EditorialEaseOut))
        }
        launch {
            taglineOffsetY.animateTo(0f, tween(480, easing = EditorialEaseOut))
        }

        // Phase 3: Brief poised hold before crossfading into app
        delay(1150)
        onSplashFinished()
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = OffWhiteBackground
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(OffWhiteBackground),
            contentAlignment = Alignment.Center
        ) {
            // Soft ambient botanical glow
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        this.scaleX = auraScale.value
                        this.scaleY = auraScale.value
                        this.alpha = auraAlpha.value
                    }
            ) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            SagePrimary.copy(alpha = 0.09f),
                            BotanicalTint.copy(alpha = 0.14f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = size.minDimension * 0.58f
                    )
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Logo Mark with Precision Orbital Ring
                Box(
                    modifier = Modifier.size(154.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { this.alpha = ringAlpha.value }
                    ) {
                        val strokePx = 1.6.dp.toPx()
                        val inset = strokePx / 2f
                        val arcSize = Size(size.width - strokePx, size.height - strokePx)

                        // Faint base guide track
                        drawCircle(
                            color = SagePrimary.copy(alpha = 0.12f),
                            radius = (size.minDimension - strokePx) / 2f,
                            style = Stroke(width = 1.dp.toPx())
                        )

                        // Smooth orbital sweep arc
                        drawArc(
                            brush = Brush.sweepGradient(
                                colors = listOf(
                                    SagePrimary.copy(alpha = 0.25f),
                                    SageSecondary,
                                    SagePrimary
                                )
                            ),
                            startAngle = -90f,
                            sweepAngle = ringSweep.value,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )
                    }

                    Surface(
                        modifier = Modifier
                            .size(116.dp)
                            .graphicsLayer {
                                this.scaleX = logoScale.value
                                this.scaleY = logoScale.value
                                this.translationY = logoOffsetY.value
                                this.alpha = logoAlpha.value
                            }
                            .shadow(
                                elevation = 14.dp,
                                shape = RoundedCornerShape(30.dp),
                                spotColor = CharcoalDark.copy(alpha = 0.16f),
                                ambientColor = SagePrimary.copy(alpha = 0.10f)
                            ),
                        shape = RoundedCornerShape(30.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, SubtleBorder)
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Image(
                                painter = painterResource(id = R.drawable.app_logo),
                                contentDescription = "Daynox Logo",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(30.dp)),
                                contentScale = ContentScale.Crop
                            )

                            // Subtle diagonal light highlight pass
                            if (sheenProgress.value in 0.01f..0.99f) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val offsetPx = (sheenProgress.value * 2f - 0.5f) * size.width
                                    drawRect(
                                        brush = Brush.linearGradient(
                                            colors = listOf(
                                                Color.Transparent,
                                                Color.White.copy(alpha = 0.26f),
                                                Color.Transparent
                                            ),
                                            start = Offset(offsetPx - 48f, 0f),
                                            end = Offset(offsetPx + 48f, size.height)
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(26.dp))

                // Wordmark: DAYNOX
                Text(
                    text = "DAYNOX",
                    modifier = Modifier.graphicsLayer {
                        this.alpha = titleAlpha.value
                        this.translationY = titleOffsetY.value
                    },
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = CharcoalDark,
                        letterSpacing = titleSpacing.value.sp,
                        fontSize = 30.sp
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Hairline accent rule
                Box(
                    modifier = Modifier
                        .width(dividerWidth.value.dp)
                        .height(1.5.dp)
                        .background(SagePrimary.copy(alpha = 0.45f))
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Clean unboxed tagline
                Text(
                    text = "Own your day.",
                    modifier = Modifier.graphicsLayer {
                        this.alpha = taglineAlpha.value
                        this.translationY = taglineOffsetY.value
                    },
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = SagePrimary,
                        fontSize = 14.sp,
                        letterSpacing = 2.4.sp,
                        fontWeight = FontWeight.Medium
                    )
                )
            }
        }
    }
}
