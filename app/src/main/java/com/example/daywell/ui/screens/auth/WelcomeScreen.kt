package com.example.daywell.ui.screens.auth

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.daywell.R
import com.example.daywell.ui.theme.BotanicalTint
import com.example.daywell.ui.theme.CharcoalDark
import com.example.daywell.ui.theme.CharcoalMedium
import com.example.daywell.ui.theme.CharcoalMuted
import com.example.daywell.ui.theme.OffWhiteBackground
import com.example.daywell.ui.theme.SagePrimary
import com.example.daywell.ui.theme.SubtleBorder
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val WelcomeEaseOut = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

@Composable
fun WelcomeScreen(
    onGetStarted: () -> Unit,
    onNavigateToRegister: () -> Unit = {},
    onNavigateToLogin: () -> Unit = {},
    onContinueAsGuest: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    // Staggered editorial entrance animations
    val heroAlpha = remember { Animatable(0f) }
    val heroScale = remember { Animatable(0.93f) }
    val heroOffsetY = remember { Animatable(14f) }

    val textAlpha = remember { Animatable(0f) }
    val textOffsetY = remember { Animatable(14f) }
    val ruleWidth = remember { Animatable(0f) }

    val actionsAlpha = remember { Animatable(0f) }
    val actionsOffsetY = remember { Animatable(20f) }

    LaunchedEffect(Unit) {
        launch {
            heroAlpha.animateTo(1f, tween(500, easing = FastOutSlowInEasing))
        }
        launch {
            heroScale.animateTo(1f, tween(650, easing = WelcomeEaseOut))
        }
        launch {
            heroOffsetY.animateTo(0f, tween(650, easing = WelcomeEaseOut))
        }

        delay(120)
        launch {
            textAlpha.animateTo(1f, tween(500, easing = WelcomeEaseOut))
        }
        launch {
            textOffsetY.animateTo(0f, tween(550, easing = WelcomeEaseOut))
        }
        launch {
            ruleWidth.animateTo(32f, tween(450, easing = WelcomeEaseOut))
        }

        delay(140)
        launch {
            actionsAlpha.animateTo(1f, tween(500, easing = WelcomeEaseOut))
        }
        launch {
            actionsOffsetY.animateTo(0f, tween(550, easing = WelcomeEaseOut))
        }
    }

    // Subtle, poised radial halo breath behind the static logo mark
    val infiniteTransition = rememberInfiniteTransition(label = "AmbientHalo")
    val haloAlpha by infiniteTransition.animateFloat(
        initialValue = 0.06f,
        targetValue = 0.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(3600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "HaloAlpha"
    )

    Surface(
        modifier = modifier.fillMaxSize(),
        color = OffWhiteBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(OffWhiteBackground)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 28.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Center Brand Identity + Clean Unboxed Tagline
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.size(164.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Ambient botanical glow & subtle guide ring
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    SagePrimary.copy(alpha = haloAlpha),
                                    BotanicalTint.copy(alpha = haloAlpha * 1.4f),
                                    Color.Transparent
                                )
                            )
                        )
                        drawCircle(
                            color = SagePrimary.copy(alpha = 0.12f),
                            radius = size.minDimension * 0.45f,
                            style = Stroke(width = 1.dp.toPx())
                        )
                    }

                    Surface(
                        modifier = Modifier
                            .size(116.dp)
                            .graphicsLayer {
                                this.alpha = heroAlpha.value
                                this.scaleX = heroScale.value
                                this.scaleY = heroScale.value
                                this.translationY = heroOffsetY.value
                            }
                            .shadow(
                                elevation = 12.dp,
                                shape = RoundedCornerShape(30.dp),
                                spotColor = CharcoalDark.copy(alpha = 0.15f),
                                ambientColor = SagePrimary.copy(alpha = 0.08f)
                            ),
                        shape = RoundedCornerShape(30.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, SubtleBorder)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.app_logo),
                            contentDescription = "Daynox App Logo",
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(30.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.graphicsLayer {
                        this.alpha = textAlpha.value
                        this.translationY = textOffsetY.value
                    }
                ) {
                    Text(
                        text = "DAYNOX",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = CharcoalDark,
                            letterSpacing = 5.sp,
                            fontSize = 30.sp
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Box(
                        modifier = Modifier
                            .width(ruleWidth.value.dp)
                            .height(1.5.dp)
                            .background(SagePrimary.copy(alpha = 0.45f))
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Clean, unboxed tagline directly on the canvas
                    Text(
                        text = "Own your day.",
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = SagePrimary,
                            fontSize = 14.sp,
                            letterSpacing = 2.4.sp,
                            fontWeight = FontWeight.Medium
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Quiet daily consistency, built around your own rhythm.",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = CharcoalMuted,
                            fontSize = 13.5.sp,
                            lineHeight = 20.sp
                        ),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            // Primary Actions
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        this.alpha = actionsAlpha.value
                        this.translationY = actionsOffsetY.value
                    },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Button(
                    onClick = onGetStarted,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SagePrimary),
                    shape = RoundedCornerShape(16.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp, pressedElevation = 0.dp)
                ) {
                    Text(
                        text = "Get Started",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFFAF9F6),
                            fontSize = 16.sp,
                            letterSpacing = 0.4.sp
                        )
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Already have an account?",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = CharcoalMedium,
                            fontSize = 14.sp
                        )
                    )
                    TextButton(
                        onClick = onNavigateToLogin,
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Text(
                            text = "Sign In",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = SagePrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                TextButton(onClick = onContinueAsGuest) {
                    Text(
                        text = "Continue as Guest",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = CharcoalMuted,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
            }
        }
    }
}
