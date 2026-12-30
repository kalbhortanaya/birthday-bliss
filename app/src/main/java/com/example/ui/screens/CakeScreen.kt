package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.ConfettiBurstOverlay
import com.example.ui.components.GlassPillButton
import com.example.ui.components.GlowingGoldButton
import com.example.ui.theme.AppPalette
import com.example.ui.theme.DancingScript
import com.example.ui.theme.PlayfairDisplay
import kotlin.math.sin

@Composable
fun CakeScreen(
    recipientName: String,
    litCandles: Set<Int>,
    hasMadeWish: Boolean,
    burstId: Int,
    onBlowOutCandle: (Int) -> Unit,
    onMakeWish: () -> Unit,
    onRelightCandles: () -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = AppPalette
    val haptics = LocalHapticFeedback.current
    val allBlownOut = litCandles.isEmpty()

    val infinite = rememberInfiniteTransition(label = "flame")
    val flickerPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "flickerPhase",
    )
    val warmRoomGlow by animateFloatAsState(
        targetValue = if (allBlownOut) 0.08f else 0.40f,
        animationSpec = tween(700),
        label = "warmRoomGlow",
    )

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_birthday_cake)
    } else null

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 540.dp)
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(52.dp))

            Text(
                text = if (allBlownOut) "Wish made!" else "Close your eyes, $recipientName",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = DancingScript,
                    fontSize = 26.sp,
                ),
                color = palette.softGold,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (allBlownOut) stringResource(R.string.cake_wished_banner) else "Blow out the candles",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontFamily = PlayfairDisplay,
                    fontSize = 29.sp,
                ),
                color = palette.cream,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Hero 3D Cake Card with interactive overlaid candles
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 360.dp)
                    .aspectRatio(3f / 4f)
                    .clip(RoundedCornerShape(32.dp))
                    .background(Color(0xFF230815))
            ) {
                AsyncImage(
                    model = R.drawable.img_birthday_cake,
                    contentDescription = stringResource(R.string.cd_birthday_cake),
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )

                // Soft vignette edges blending cake seamlessly into wine theme
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to palette.deepWine.copy(alpha = 0.45f),
                                0.35f to Color.Transparent,
                                0.78f to Color.Transparent,
                                1f to palette.deepWine.copy(alpha = 0.62f),
                            )
                        )
                )

                // Warm golden glow cast by lit candles above the cake
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFFFCF73).copy(alpha = warmRoomGlow),
                                Color(0xFFFF8F66).copy(alpha = warmRoomGlow * 0.4f),
                                Color.Transparent,
                            ),
                            center = Offset(size.width * 0.50f, size.height * 0.25f),
                            radius = size.width * 0.52f,
                        ),
                        center = Offset(size.width * 0.50f, size.height * 0.25f),
                        radius = size.width * 0.52f,
                    )
                }

                // 5 Interactive Candles positioned gracefully on the top tier floral crown
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val containerW = maxWidth
                    val containerH = maxHeight
                    val candleSpecs = listOf(
                        Triple(0.39f, 0.275f, 0.90f),
                        Triple(0.445f, 0.26f, 0.98f),
                        Triple(0.50f, 0.248f, 1.06f),
                        Triple(0.555f, 0.26f, 0.98f),
                        Triple(0.61f, 0.275f, 0.90f),
                    )
                    candleSpecs.forEachIndexed { idx, (xFrac, yBottomFrac, heightScale) ->
                        val isLit = idx in litCandles
                        val candleW = 48.dp // 48.dp tap zone for easy touch accessibility!
                        val candleH = 92.dp
                        Box(
                            modifier = Modifier
                                .offset(
                                    x = containerW * xFrac - candleW / 2,
                                    y = containerH * yBottomFrac - candleH + 26.dp,
                                )
                                .size(width = candleW, height = candleH)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = {
                                        if (isLit) {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onBlowOutCandle(idx)
                                        }
                                    },
                                )
                                .testTag("candle_$idx"),
                        ) {
                            CandleWithFlame(
                                isLit = isLit,
                                phase = flickerPhase + idx * 1.15f,
                                heightScale = heightScale,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            AnimatedVisibility(
                visible = hasMadeWish,
                enter = fadeIn(tween(500)),
                exit = fadeOut(tween(250)),
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = palette.softGold.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, palette.softGold.copy(alpha = 0.42f)),
                    modifier = Modifier.padding(bottom = 14.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = palette.softGold,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "May every secret wish come true this year.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.cream,
                        )
                    }
                }
            }

            if (!allBlownOut) {
                GlowingGoldButton(
                    text = stringResource(R.string.cake_cta_wish),
                    leadingIcon = Icons.Rounded.LocalFireDepartment,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onMakeWish()
                    },
                    testTag = "make_a_wish_button",
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Tap individual flames or press Make a Wish",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.creamMuted.copy(alpha = 0.72f),
                    textAlign = TextAlign.Center,
                )
            } else {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    GlassPillButton(
                        text = stringResource(R.string.cake_cta_relight),
                        leadingIcon = Icons.Rounded.Refresh,
                        onClick = onRelightCandles,
                        testTag = "relight_candles_button",
                    )
                    GlowingGoldButton(
                        text = "Pop Balloons",
                        leadingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
                        onClick = onContinue,
                        testTag = "cake_continue_button",
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
        }

        // Confetti burst when candles blow out!
        ConfettiBurstOverlay(burstKey = burstId, originYFrac = 0.34f, pieceCount = 110)
    }
}

@Composable
private fun CandleWithFlame(
    isLit: Boolean,
    phase: Float,
    heightScale: Float,
    modifier: Modifier = Modifier,
) {
    val palette = AppPalette
    val flameScale by animateFloatAsState(
        targetValue = if (isLit) 1f else 0f,
        animationSpec = tween(durationMillis = 320),
        label = "flameScale",
    )
    val smokeAlpha by animateFloatAsState(
        targetValue = if (!isLit) 1f else 0f,
        animationSpec = tween(durationMillis = 900),
        label = "smokeAlpha",
    )

    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val bodyW = 10.dp.toPx()
        val bodyH = (38.dp.toPx() * heightScale)
        val bodyBottom = size.height - 8.dp.toPx()
        val bodyTop = bodyBottom - bodyH

        // Cream & gold spiral candle body
        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(Color(0xFFE7CEB6), Color(0xFFFFF8F0), palette.softGold),
                startX = cx - bodyW / 2f,
                endX = cx + bodyW / 2f,
            ),
            topLeft = Offset(cx - bodyW / 2f, bodyTop),
            size = Size(bodyW, bodyH),
            cornerRadius = CornerRadius(4f, 4f),
        )

        // Diagonal rose-gold stripes
        val stripeCount = 4
        for (i in 0 until stripeCount) {
            val sy = bodyTop + 10f + i * (bodyH / (stripeCount + 0.5f))
            drawLine(
                color = palette.rosePink.copy(alpha = 0.65f),
                start = Offset(cx - bodyW / 2f + 1f, sy + 5f),
                end = Offset(cx + bodyW / 2f - 1f, sy),
                strokeWidth = 3f,
                cap = StrokeCap.Round,
            )
        }

        // Wick
        drawLine(
            color = Color(0xFF2B1B1B),
            start = Offset(cx, bodyTop),
            end = Offset(cx, bodyTop - 7.dp.toPx()),
            strokeWidth = 2.4f,
            cap = StrokeCap.Round,
        )

        val wickTipY = bodyTop - 7.dp.toPx()

        // Flickering multi-layered flame
        if (flameScale > 0.01f) {
            val swayX = sin(phase * 2.1f) * 2.8f
            val stretch = 1f + 0.14f * sin(phase * 3.4f)
            val fw = 10.dp.toPx() * flameScale
            val fh = 22.dp.toPx() * flameScale * stretch

            // Soft outer halo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFC857).copy(alpha = 0.55f * flameScale), Color.Transparent),
                    center = Offset(cx + swayX * 0.5f, wickTipY - fh * 0.45f),
                    radius = 22.dp.toPx() * flameScale,
                ),
                center = Offset(cx + swayX * 0.5f, wickTipY - fh * 0.45f),
                radius = 22.dp.toPx() * flameScale,
            )

            // Outer amber teardrop
            val outerFlame = Path().apply {
                moveTo(cx, wickTipY + 2f)
                cubicTo(cx - fw, wickTipY - fh * 0.35f, cx - fw * 0.55f, wickTipY - fh * 0.85f, cx + swayX, wickTipY - fh)
                cubicTo(cx + fw * 0.55f, wickTipY - fh * 0.85f, cx + fw, wickTipY - fh * 0.35f, cx, wickTipY + 2f)
                close()
            }
            drawPath(
                path = outerFlame,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFF3B0), Color(0xFFFFB703), Color(0xFFFF6B35)),
                    startY = wickTipY - fh,
                    endY = wickTipY,
                ),
            )

            // Bright white inner core
            drawOval(
                color = Color(0xFFFFFBE8).copy(alpha = 0.92f),
                topLeft = Offset(cx - fw * 0.28f + swayX * 0.2f, wickTipY - fh * 0.48f),
                size = Size(fw * 0.56f, fh * 0.44f),
            )
        }

        // Delicate curling smoke wisp after blowing out
        if (smokeAlpha > 0.04f) {
            val drift = sin(phase * 0.9f) * 8f
            val smokePath = Path().apply {
                moveTo(cx, wickTipY)
                cubicTo(cx + drift, wickTipY - 14.dp.toPx(), cx - drift, wickTipY - 28.dp.toPx(), cx + drift * 0.6f, wickTipY - 40.dp.toPx())
            }
            drawPath(
                path = smokePath,
                color = palette.lavender.copy(alpha = 0.42f * smokeAlpha),
                style = Stroke(width = 3.2f, cap = StrokeCap.Round),
            )
        }
    }
}
