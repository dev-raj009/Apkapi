package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.SoundEffectsPlayer
import com.example.ui.theme.CardCream
import com.example.ui.theme.DarkCoffee
import com.example.ui.theme.DeepBrown
import com.example.ui.theme.GoldenAccent
import com.example.ui.theme.PrimaryCoffee
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.WarmCream
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(
    soundEnabled: Boolean,
    tagline: String = "LEARN • PREPARE • GROW",
    onSplashComplete: () -> Unit
) {
    val context = LocalContext.current
    val soundPlayer = remember(context) { SoundEffectsPlayer(context) }

    val glowAlpha = remember { Animatable(0f) }
    val paperUnfold = remember { Animatable(0f) }
    val capDropY = remember { Animatable(-72f) }
    val logoAlpha = remember { Animatable(0f) }
    val titleAlpha = remember { Animatable(0f) }
    val taglineAlpha = remember { Animatable(0f) }
    val exitExpand = remember { Animatable(1f) }
    val exitAlpha = remember { Animatable(1f) }

    val infiniteTransition = rememberInfiniteTransition(label = "splash_float")
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float"
    )

    LaunchedEffect(Unit) {
        // Phase 1: Golden center glow & floating paper hints
        glowAlpha.animateTo(1f, tween(350, easing = FastOutSlowInEasing))

        // Phase 2: Cream paper unfolds from center
        soundPlayer.playPaperUnfold(soundEnabled)
        paperUnfold.animateTo(1f, tween(480, easing = FastOutSlowInEasing))

        // Phase 3: Open book + graduation cap drops cleanly
        launch { logoAlpha.animateTo(1f, tween(380)) }
        capDropY.animateTo(0f, tween(420, easing = FastOutSlowInEasing))

        // Phase 4: Reveal FREE STUDY typography
        soundPlayer.playSoftWhoosh(soundEnabled)
        titleAlpha.animateTo(1f, tween(360, easing = FastOutSlowInEasing))

        // Phase 5: Reveal tagline & Powered by Free Study
        taglineAlpha.animateTo(1f, tween(320))
        delay(550)

        // Phase 6: Smooth fold/expand exit
        launch { exitExpand.animateTo(1.12f, tween(300, easing = LinearEasing)) }
        exitAlpha.animateTo(0f, tween(280))
        onSplashComplete()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DeepBrown, DarkCoffee, Color(0xFF1A0D08))
                )
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onSplashComplete
            )
            .systemBarsPadding()
            .scale(exitExpand.value)
            .alpha(exitAlpha.value),
        contentAlignment = Alignment.Center
    ) {
        // Phase 1: Warm golden light in center + subtle decorative floating icons
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height * 0.44f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        GoldenAccent.copy(alpha = 0.28f * glowAlpha.value),
                        PrimaryCoffee.copy(alpha = 0.14f * glowAlpha.value),
                        Color.Transparent
                    ),
                    center = center,
                    radius = size.minDimension * 0.65f
                ),
                center = center,
                radius = size.minDimension * 0.65f
            )
        }

        // Subtle floating paper illustrations in background
        Image(
            painter = painterResource(R.drawable.ic_3d_open_book),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 24.dp, top = 76.dp)
                .size(54.dp)
                .offset(y = floatOffset.dp)
                .rotate(-14f)
                .alpha(0.32f * glowAlpha.value)
        )
        Image(
            painter = painterResource(R.drawable.ic_3d_scroll),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 28.dp, top = 96.dp)
                .size(52.dp)
                .offset(y = (-floatOffset).dp)
                .rotate(12f)
                .alpha(0.28f * glowAlpha.value)
        )
        Image(
            painter = painterResource(R.drawable.ic_3d_paper_plane),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 36.dp, bottom = 128.dp)
                .size(46.dp)
                .offset(y = floatOffset.dp)
                .alpha(0.35f * glowAlpha.value)
        )

        // Phase 2-4: Unfolding Torn Cream Parchment Paper Card
        Box(
            modifier = Modifier
                .fillMaxWidth(0.86f)
                .padding(horizontal = 8.dp)
                .scale(
                    scaleX = 0.72f + 0.28f * paperUnfold.value,
                    scaleY = 0.12f + 0.88f * paperUnfold.value
                )
                .alpha(paperUnfold.value),
            contentAlignment = Alignment.Center
        ) {
            // Torn parchment background canvas
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp)
                    .rotate(-2.2f)
            ) {
                val w = size.width
                val h = size.height
                val paperPath = Path().apply {
                    moveTo(14f, 22f)
                    lineTo(w * 0.22f, 8f)
                    lineTo(w * 0.45f, 16f)
                    lineTo(w * 0.72f, 5f)
                    lineTo(w - 16f, 20f)
                    lineTo(w - 6f, h * 0.35f)
                    lineTo(w - 18f, h * 0.65f)
                    lineTo(w - 8f, h - 22f)
                    lineTo(w * 0.76f, h - 8f)
                    lineTo(w * 0.48f, h - 18f)
                    lineTo(w * 0.20f, h - 6f)
                    lineTo(12f, h - 20f)
                    lineTo(4f, h * 0.66f)
                    lineTo(15f, h * 0.33f)
                    close()
                }
                // Soft realistic drop shadow
                drawPath(
                    path = paperPath,
                    color = Color.Black.copy(alpha = 0.35f),
                    style = Stroke(width = 14f)
                )
                drawPath(
                    path = paperPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(CardCream, WarmCream, Color(0xFFF6E6CF))
                    )
                )
                drawPath(
                    path = paperPath,
                    color = Color(0xFFE3CBB0),
                    style = Stroke(width = 3f)
                )
            }

            // Center Brand Logo + Typography on Parchment
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Phase 3: Cropped Logo + Graduation Cap drop animation
                Box(
                    modifier = Modifier
                        .size(134.dp)
                        .offset(y = capDropY.value.dp)
                        .alpha(logoAlpha.value),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.logo_free_study),
                        contentDescription = "Free Study Logo",
                        modifier = Modifier
                            .size(130.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Phase 4: FREE (cream/white with dark coffee contrast) + STUDY (golden yellow)
                Row(
                    modifier = Modifier.alpha(titleAlpha.value),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "FREE ",
                        style = MaterialTheme.typography.displayLarge,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = PrimaryCoffee
                    )
                    Text(
                        text = "STUDY",
                        style = MaterialTheme.typography.displayLarge,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFE59A0E)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Phase 5: Tagline
                Text(
                    text = tagline,
                    style = MaterialTheme.typography.labelLarge,
                    color = SecondaryText,
                    letterSpacing = 1.6.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.alpha(taglineAlpha.value)
                )
            }
        }

        // Bottom loading ring + Powered by Free Study
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp)
                .alpha(taglineAlpha.value),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(28.dp),
                color = GoldenAccent,
                trackColor = Color.White.copy(alpha = 0.2f),
                strokeWidth = 2.8.dp
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_3d_badge),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Powered by Free Study",
                    style = MaterialTheme.typography.labelMedium,
                    color = WarmCream.copy(alpha = 0.88f),
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
