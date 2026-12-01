package com.example.daywell.ui.screens.auth

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.daywell.R
import com.example.daywell.ui.theme.CharcoalDark
import com.example.daywell.ui.theme.OffWhiteBackground
import com.example.daywell.ui.theme.SagePrimary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(
    onSplashFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val risePx = with(LocalDensity.current) { 8.dp.toPx() }

    // Circular sage ring sweep around the seamless Bunny + Checkmark foreground
    val ringSweep = remember { Animatable(0f) }

    // Typography ("DAYNOX" & "Own your day.") fade + 8.dp -> 0.dp rise
    val textAlpha = remember { Animatable(0f) }
    val textOffsetY = remember { Animatable(risePx) }

    LaunchedEffect(Unit) {
        // 1. Circular sage ring (#3D5A45) sweeps in smoothly around icon (350ms FastOutSlowInEasing)
        val ringJob = launch {
            ringSweep.animateTo(
                targetValue = 360f,
                animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing)
            )
        }

        // 2. Followed by 'DAYNOX' and 'Own your day.' fading and rising (8.dp -> 0.dp) smoothly beneath it
        delay(220)
        val textFadeJob = launch {
            textAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)
            )
        }
        val textRiseJob = launch {
            textOffsetY.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)
            )
        }

        ringJob.join()
        textFadeJob.join()
        textRiseJob.join()

        // 3. Brisk 450ms static hold (~1.0s total) before crossfading into Today / Welcome screen
        delay(450)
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
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Clean Bunny + Checkmark foreground + sweeping circular sage ring (#3D5A45)
                Box(
                    modifier = Modifier.size(164.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokePx = 2.dp.toPx()
                        val inset = strokePx / 2f
                        val arcSize = Size(size.width - strokePx, size.height - strokePx)

                        drawCircle(
                            color = SagePrimary.copy(alpha = 0.12f),
                            radius = (size.minDimension - strokePx) / 2f,
                            style = Stroke(width = 1.dp.toPx())
                        )

                        drawArc(
                            color = SagePrimary,
                            startAngle = -90f,
                            sweepAngle = ringSweep.value,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )
                    }

                    Image(
                        painter = painterResource(id = R.drawable.splash_bunny_foreground),
                        contentDescription = "Daynox Logo",
                        modifier = Modifier.size(156.dp),
                        contentScale = ContentScale.Fit
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                // 'DAYNOX' and unboxed 'Own your day.' fading + rising smoothly
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.graphicsLayer {
                        this.alpha = textAlpha.value
                        this.translationY = textOffsetY.value
                    }
                ) {
                    Text(
                        text = "DAYNOX",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = CharcoalDark,
                            letterSpacing = 5.sp,
                            fontSize = 30.sp
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Box(
                        modifier = Modifier
                            .width(32.dp)
                            .height(1.5.dp)
                            .background(SagePrimary.copy(alpha = 0.45f))
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Own your day.",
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
}
