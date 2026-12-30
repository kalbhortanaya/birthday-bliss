package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.ConfettiBurstOverlay
import com.example.ui.components.FloatingHeartsAndPetalsOverlay
import com.example.ui.components.GlowingGoldButton
import com.example.ui.components.drawHeart
import com.example.ui.components.drawSparkle
import com.example.ui.theme.AppPalette
import com.example.ui.theme.DancingScript
import com.example.ui.theme.PlayfairDisplay

@Composable
fun GiftOpeningScreen(
    recipientName: String,
    isOpened: Boolean,
    burstId: Int,
    onOpenGift: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = AppPalette
    val haptics = LocalHapticFeedback.current

    val infinite = rememberInfiniteTransition(label = "giftIdle")
    val bobY by infinite.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "bobY",
    )
    val glowPulse by infinite.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "glowPulse",
    )
    val wiggleDeg by infinite.animateFloat(
        initialValue = -1.8f,
        targetValue = 1.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "wiggle",
    )

    val lidProgress by animateFloatAsState(
        targetValue = if (isOpened) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 120f),
        label = "lidProgress",
    )
    val lightBeamAlpha by animateFloatAsState(
        targetValue = if (isOpened) 1f else 0f,
        animationSpec = tween(650),
        label = "lightBeam",
    )

    val triggerOpen = {
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        onOpenGift()
    }

    val giftCd = stringResource(R.string.cd_gift_box)

    Box(modifier = modifier.fillMaxSize()) {
        FloatingHeartsAndPetalsOverlay(includePetals = false, includeHearts = true, densityCount = 24)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .align(Alignment.Center)
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Spacer(modifier = Modifier.height(36.dp))

            Text(
                text = "For $recipientName",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = DancingScript,
                    fontSize = 28.sp,
                ),
                color = palette.softGold,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.opening_title),
                style = MaterialTheme.typography.displayMedium.copy(
                    fontFamily = PlayfairDisplay,
                    fontSize = 33.sp,
                    lineHeight = 40.sp,
                ),
                color = palette.cream,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Interactive animated 3D Gift Box
            Box(
                modifier = Modifier
                    .size(270.dp)
                    .semantics { contentDescription = giftCd }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = triggerOpen,
                    )
                    .testTag("gift_box_tap_area"),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val cx = w / 2f
                    val baseCenterY = h * 0.62f + if (!isOpened) bobY * 1.4f else 0f

                    // Ambient warm golden halo behind the gift
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                palette.softGold.copy(alpha = 0.28f * glowPulse),
                                palette.rosePink.copy(alpha = 0.16f * glowPulse),
                                Color.Transparent,
                            ),
                            center = Offset(cx, baseCenterY - 12f),
                            radius = w * 0.50f * glowPulse,
                        ),
                        center = Offset(cx, baseCenterY - 12f),
                        radius = w * 0.50f * glowPulse,
                    )

                    // Ground shadow
                    drawOval(
                        color = Color.Black.copy(alpha = 0.38f),
                        topLeft = Offset(cx - w * 0.28f, h * 0.85f),
                        size = Size(w * 0.56f, h * 0.08f),
                    )

                    // Golden light beam erupting upward when opened
                    if (lightBeamAlpha > 0.01f) {
                        val beamPath = Path().apply {
                            moveTo(cx - w * 0.20f, baseCenterY - h * 0.08f)
                            lineTo(cx - w * 0.44f, 0f)
                            lineTo(cx + w * 0.44f, 0f)
                            lineTo(cx + w * 0.20f, baseCenterY - h * 0.08f)
                            close()
                        }
                        drawPath(
                            path = beamPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    palette.softGold.copy(alpha = 0.38f * lightBeamAlpha),
                                    palette.cream.copy(alpha = 0.65f * lightBeamAlpha),
                                ),
                                startY = 0f,
                                endY = baseCenterY,
                            ),
                        )
                    }

                    val boxW = w * 0.54f
                    val boxH = h * 0.36f
                    val boxLeft = cx - boxW / 2f
                    val boxTop = baseCenterY - boxH * 0.32f
                    val ribbonW = boxW * 0.15f

                    val idleAngle = if (!isOpened) wiggleDeg else 0f

                    withTransform({
                        rotate(degrees = idleAngle, pivot = Offset(cx, baseCenterY))
                    }) {
                        // Box body (rich velvet blush-to-wine gradient)
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(palette.blushPink, palette.rosePink, palette.wineMid),
                                startY = boxTop,
                                endY = boxTop + boxH,
                            ),
                            topLeft = Offset(boxLeft, boxTop),
                            size = Size(boxW, boxH),
                            cornerRadius = CornerRadius(24f, 24f),
                        )

                        // Inner dark shadow when lid lifts
                        if (lidProgress > 0.05f) {
                            drawRoundRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        palette.softGold.copy(alpha = 0.72f * lidProgress),
                                        palette.deepWine.copy(alpha = 0.85f),
                                    ),
                                    startY = boxTop,
                                    endY = boxTop + 34f,
                                ),
                                topLeft = Offset(boxLeft + 8f, boxTop + 2f),
                                size = Size(boxW - 16f, 26f),
                                cornerRadius = CornerRadius(12f, 12f),
                            )
                        }

                        // Subtle right-side depth shading
                        drawRoundRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.18f)),
                                startX = cx,
                                endX = boxLeft + boxW,
                            ),
                            topLeft = Offset(cx, boxTop),
                            size = Size(boxW / 2f, boxH),
                            cornerRadius = CornerRadius(24f, 24f),
                        )

                        // Vertical golden satin ribbon on body
                        drawRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(palette.deepGold, palette.softGold, palette.cream, palette.softGold, palette.deepGold),
                                startX = cx - ribbonW / 2f,
                                endX = cx + ribbonW / 2f,
                            ),
                            topLeft = Offset(cx - ribbonW / 2f, boxTop),
                            size = Size(ribbonW, boxH),
                        )

                        // Subtle horizontal ribbon band on body
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(palette.deepGold, palette.softGold, palette.cream.copy(alpha = 0.85f), palette.deepGold),
                                startY = boxTop + boxH * 0.44f,
                                endY = boxTop + boxH * 0.44f + ribbonW * 0.72f,
                            ),
                            topLeft = Offset(boxLeft, boxTop + boxH * 0.44f),
                            size = Size(boxW, ribbonW * 0.72f),
                        )

                        // Floating heart popping out as box opens
                        if (lidProgress > 0.12f) {
                            val heartY = boxTop - lidProgress * h * 0.24f
                            drawHeart(
                                center = Offset(cx, heartY),
                                size = 48f * lidProgress.coerceAtMost(1f),
                                color = palette.rosePink.copy(alpha = lidProgress.coerceIn(0f, 1f)),
                            )
                            drawSparkle(
                                center = Offset(cx - 46f, heartY - 12f),
                                radius = 16f * lidProgress,
                                color = palette.softGold,
                            )
                            drawSparkle(
                                center = Offset(cx + 48f, heartY + 8f),
                                radius = 14f * lidProgress,
                                color = palette.cream,
                            )
                        }

                        // Lid + Bow (pops upward and rotates open!)
                        val lidW = boxW * 1.12f
                        val lidH = boxH * 0.28f
                        val lidLeft = cx - lidW / 2f
                        val lidTop = boxTop - lidH * 0.68f
                        val lidLiftY = -lidProgress * h * 0.30f
                        val lidShiftX = lidProgress * w * 0.14f
                        val lidTiltDeg = lidProgress * 28f

                        withTransform({
                            translate(left = lidShiftX, top = lidLiftY)
                            rotate(degrees = lidTiltDeg, pivot = Offset(cx, lidTop + lidH / 2f))
                        }) {
                            // Lid base
                            drawRoundRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(palette.cream, palette.blushPink, palette.rosePink),
                                    startY = lidTop,
                                    endY = lidTop + lidH,
                                ),
                                topLeft = Offset(lidLeft, lidTop),
                                size = Size(lidW, lidH),
                                cornerRadius = CornerRadius(20f, 20f),
                            )

                            // Lid center golden ribbon
                            drawRect(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(palette.deepGold, palette.softGold, palette.cream, palette.softGold, palette.deepGold),
                                    startX = cx - ribbonW / 2f,
                                    endX = cx + ribbonW / 2f,
                                ),
                                topLeft = Offset(cx - ribbonW / 2f, lidTop),
                                size = Size(ribbonW, lidH),
                            )

                            // Sculpted left & right bow loops
                            val bowBaseY = lidTop + 4f
                            val leftLoop = Path().apply {
                                moveTo(cx, bowBaseY)
                                cubicTo(cx - 88f, bowBaseY - 92f, cx - 108f, bowBaseY - 4f, cx - 6f, bowBaseY + 2f)
                                close()
                            }
                            val rightLoop = Path().apply {
                                moveTo(cx, bowBaseY)
                                cubicTo(cx + 88f, bowBaseY - 92f, cx + 108f, bowBaseY - 4f, cx + 6f, bowBaseY + 2f)
                                close()
                            }
                            drawPath(
                                path = leftLoop,
                                brush = Brush.linearGradient(
                                    colors = listOf(palette.softGold, palette.cream, palette.deepGold),
                                    start = Offset(cx - 95f, bowBaseY - 60f),
                                    end = Offset(cx, bowBaseY),
                                ),
                            )
                            drawPath(
                                path = rightLoop,
                                brush = Brush.linearGradient(
                                    colors = listOf(palette.cream, palette.softGold, palette.deepGold),
                                    start = Offset(cx + 95f, bowBaseY - 60f),
                                    end = Offset(cx, bowBaseY),
                                ),
                            )
                            // Center silk knot
                            drawRoundRect(
                                brush = Brush.verticalGradient(listOf(palette.cream, palette.softGold, palette.deepGold)),
                                topLeft = Offset(cx - 18f, bowBaseY - 18f),
                                size = Size(36f, 26f),
                                cornerRadius = CornerRadius(12f, 12f),
                            )
                        }
                    }

                    // Sparkle accents framing the box
                    drawSparkle(Offset(cx - w * 0.34f, baseCenterY - h * 0.24f), 11f * glowPulse, palette.softGold.copy(alpha = 0.85f))
                    drawSparkle(Offset(cx + w * 0.35f, baseCenterY - h * 0.16f), 14f * glowPulse, palette.cream.copy(alpha = 0.9f))
                    drawSparkle(Offset(cx - w * 0.30f, baseCenterY + h * 0.10f), 8f * glowPulse, palette.lavender.copy(alpha = 0.8f))
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            GlowingGoldButton(
                text = if (isOpened) stringResource(R.string.action_continue) else stringResource(R.string.opening_cta),
                leadingIcon = Icons.Rounded.CardGiftcard,
                onClick = triggerOpen,
                testTag = "open_surprise_button",
            )

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = if (isOpened) "Unwrapping your celebration…" else "Tap the ribbon or button to begin",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.creamMuted.copy(alpha = 0.78f),
                textAlign = TextAlign.Center,
            )
        }

        // Confetti & hearts burst on opening
        ConfettiBurstOverlay(burstKey = burstId, originYFrac = 0.50f, pieceCount = 100)
    }
}
