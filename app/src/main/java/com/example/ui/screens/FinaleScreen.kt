package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.ConfettiBurstOverlay
import com.example.ui.components.FireworksCanvas
import com.example.ui.components.FloatingHeartsAndPetalsOverlay
import com.example.ui.components.GlassPillButton
import com.example.ui.components.GlowingGoldButton
import com.example.ui.theme.AppPalette
import com.example.ui.theme.DancingScript
import com.example.ui.theme.PlayfairDisplay

@Composable
fun FinaleScreen(
    recipientName: String,
    senderSignOff: String,
    onReplay: () -> Unit,
    onOpenCustomise: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = AppPalette
    val haptics = LocalHapticFeedback.current
    var confettiBurst by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        confettiBurst = 1
    }

    val pulse = rememberInfiniteTransition(label = "finalePulse")
    val glowScale by pulse.animateFloat(
        initialValue = 0.98f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(2100, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "glowScale",
    )

    Box(modifier = modifier.fillMaxSize()) {
        // Real rising fireworks explosions across the deep wine night sky
        FireworksCanvas()
        // Floating hearts & sparkling stars layered gently on top
        FloatingHeartsAndPetalsOverlay(includePetals = false, includeHearts = true, densityCount = 26)
        // Joyful confetti cannon on arrival
        ConfettiBurstOverlay(burstKey = confettiBurst, originYFrac = 0.45f, pieceCount = 120)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 580.dp)
                .align(Alignment.Center)
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Surface(
                shape = CircleShape,
                color = palette.softGold.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, palette.softGold.copy(alpha = 0.55f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = palette.softGold,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "CHEERS TO YOU",
                        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.sp),
                        color = palette.softGold,
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "HAPPY BIRTHDAY\n${recipientName.uppercase()}!",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontFamily = PlayfairDisplay,
                    fontWeight = FontWeight.Bold,
                    fontSize = 42.sp,
                    lineHeight = 50.sp,
                    letterSpacing = 1.2.sp,
                    brush = Brush.linearGradient(
                        colors = listOf(palette.cream, palette.softGold, palette.rosePink, palette.lavender, palette.softGold),
                        start = Offset(0f, 0f),
                        end = Offset(720f, 360f),
                    ),
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.scale(glowScale),
            )

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Box(
                    modifier = Modifier
                        .width(68.dp)
                        .height(1.dp)
                        .background(Brush.horizontalGradient(listOf(palette.softGold.copy(alpha = 0f), palette.softGold)))
                )
                Icon(
                    imageVector = Icons.Rounded.Favorite,
                    contentDescription = null,
                    tint = palette.rosePink,
                    modifier = Modifier
                        .padding(horizontal = 14.dp)
                        .size(20.dp),
                )
                Box(
                    modifier = Modifier
                        .width(68.dp)
                        .height(1.dp)
                        .background(Brush.horizontalGradient(listOf(palette.softGold, palette.softGold.copy(alpha = 0f))))
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Wishing you a year as bright, warm, and unforgettable as your heart.",
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp, lineHeight = 25.sp),
                color = palette.cream.copy(alpha = 0.92f),
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 360.dp),
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = senderSignOff,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = DancingScript,
                    fontSize = 28.sp,
                ),
                color = palette.blushPink,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(36.dp))

            GlowingGoldButton(
                text = stringResource(R.string.finale_replay),
                leadingIcon = Icons.Rounded.Replay,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onReplay()
                },
                testTag = "replay_experience_button",
            )

            Spacer(modifier = Modifier.height(12.dp))

            GlassPillButton(
                text = "Customise Gift",
                leadingIcon = Icons.Rounded.Palette,
                onClick = onOpenCustomise,
                testTag = "finale_customise_button",
            )
        }
    }
}
