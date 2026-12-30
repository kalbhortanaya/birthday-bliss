package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.FloatingHeartsAndPetalsOverlay
import com.example.ui.components.GlowingGoldButton
import com.example.ui.theme.AppPalette
import com.example.ui.theme.DancingScript
import com.example.ui.theme.PlayfairDisplay
import kotlinx.coroutines.delay

@Composable
fun AnnouncementScreen(
    recipientName: String,
    greetingNote: String,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = AppPalette
    var stage by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        stage = 1
        delay(220)
        stage = 2
        delay(260)
        stage = 3
    }

    val pulse = rememberInfiniteTransition(label = "crestPulse")
    val crestScale by pulse.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "crestScale",
    )

    Box(modifier = modifier.fillMaxSize()) {
        // Floating hearts, sparkles, and softly tumbling rose/lavender petals
        FloatingHeartsAndPetalsOverlay(
            includePetals = true,
            includeHearts = true,
            densityCount = 34,
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 580.dp)
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Spacer(modifier = Modifier.height(52.dp))

            AnimatedVisibility(
                visible = stage >= 1,
                enter = fadeIn(tween(550)) + slideInVertically(spring(dampingRatio = 0.72f)) { -28 },
            ) {
                Surface(
                    shape = CircleShape,
                    color = palette.softGold.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, palette.softGold.copy(alpha = 0.5f)),
                    modifier = Modifier.scale(crestScale),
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
                            text = "A CELEBRATION OF YOU",
                            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.8.sp),
                            color = palette.softGold,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            AnimatedVisibility(
                visible = stage >= 1,
                enter = fadeIn(tween(700)) + slideInVertically(spring(dampingRatio = 0.78f)) { 36 },
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(R.string.announcement_headline),
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontFamily = PlayfairDisplay,
                            fontSize = 38.sp,
                            lineHeight = 45.sp,
                            brush = Brush.linearGradient(
                                colors = listOf(palette.cream, palette.softGold, palette.blushPink, palette.cream),
                                start = Offset(0f, 0f),
                                end = Offset(800f, 220f),
                            ),
                        ),
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Happy Birthday, $recipientName",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = DancingScript,
                            fontSize = 34.sp,
                            lineHeight = 40.sp,
                        ),
                        color = palette.rosePink,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            // Delicate floral / heart divider
            AnimatedVisibility(
                visible = stage >= 2,
                enter = fadeIn(tween(600)),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .width(64.dp)
                            .height(1.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(palette.softGold.copy(alpha = 0f), palette.softGold.copy(alpha = 0.7f))
                                )
                            )
                    )
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = null,
                        tint = palette.blushPink,
                        modifier = Modifier
                            .padding(horizontal = 12.dp)
                            .size(16.dp),
                    )
                    Box(
                        modifier = Modifier
                            .width(64.dp)
                            .height(1.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(palette.softGold.copy(alpha = 0.7f), palette.softGold.copy(alpha = 0f))
                                )
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Frosted romantic greeting card
            AnimatedVisibility(
                visible = stage >= 2,
                enter = fadeIn(tween(650)) + slideInVertically(spring(dampingRatio = 0.78f)) { 40 },
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = palette.wineSurface.copy(alpha = 0.62f),
                    border = BorderStroke(1.dp, palette.softGold.copy(alpha = 0.30f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        palette.lavender.copy(alpha = 0.10f),
                                        palette.rosePink.copy(alpha = 0.06f),
                                        palette.softGold.copy(alpha = 0.08f),
                                    )
                                )
                            )
                            .clip(RoundedCornerShape(28.dp))
                            .padding(horizontal = 24.dp, vertical = 26.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "“$greetingNote”",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = PlayfairDisplay,
                                fontStyle = FontStyle.Italic,
                                fontSize = 18.sp,
                                lineHeight = 29.sp,
                            ),
                            color = palette.cream,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "— Made with love, just for you",
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
                            color = palette.lavender,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(34.dp))

            AnimatedVisibility(
                visible = stage >= 3,
                enter = fadeIn(tween(550)) + slideInVertically { 24 },
            ) {
                GlowingGoldButton(
                    text = "See Your Cake",
                    leadingIcon = Icons.Rounded.Cake,
                    onClick = onContinue,
                    testTag = "announcement_continue_button",
                )
            }
        }
    }
}
