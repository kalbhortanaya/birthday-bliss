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
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.ConfettiBurstOverlay
import com.example.ui.components.FloatingHeartsAndPetalsOverlay
import com.example.ui.components.GlassPillButton
import com.example.ui.components.GlowingGoldButton
import com.example.ui.components.drawSparkle
import com.example.ui.theme.AppPalette
import com.example.ui.theme.DancingScript
import com.example.ui.theme.PlayfairDisplay
import kotlin.math.PI
import kotlin.math.sin

private data class BalloonSpec(
    val xFrac: Float,
    val yFrac: Float,
    val tint: Color,
    val highlight: Color,
    val phaseOffset: Float,
    val label: String,
)

@Composable
fun BalloonsScreen(
    messages: List<String>,
    poppedBalloons: Set<Int>,
    lastRevealedBalloon: Int?,
    onPopBalloon: (Int) -> Unit,
    onDismissMessage: () -> Unit,
    onResetBalloons: () -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = AppPalette
    val haptics = LocalHapticFeedback.current
    var allPoppedBurst by remember { mutableIntStateOf(0) }

    LaunchedEffect(poppedBalloons.size) {
        if (poppedBalloons.size == 6) {
            allPoppedBurst += 1
        }
    }

    val balloonSpecs = remember(palette) {
        listOf(
            BalloonSpec(0.20f, 0.20f, palette.rosePink, palette.blushPink, 0.0f, "Joy"),
            BalloonSpec(0.76f, 0.16f, palette.lavender, Color(0xFFF3ECFF), 1.2f, "Dream"),
            BalloonSpec(0.49f, 0.34f, palette.softGold, palette.cream, 2.3f, "Warmth"),
            BalloonSpec(0.18f, 0.56f, Color(0xFFD65E8A), palette.blushPink, 3.1f, "Love"),
            BalloonSpec(0.80f, 0.52f, Color(0xFFA78BFA), palette.cream, 4.2f, "Magic"),
            BalloonSpec(0.48f, 0.72f, palette.blushPink, palette.cream, 5.0f, "Always"),
        )
    }

    val infinite = rememberInfiniteTransition(label = "balloonsFloat")
    val floatPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "floatPhase",
    )

    Box(modifier = modifier.fillMaxSize()) {
        FloatingHeartsAndPetalsOverlay(includePetals = false, includeHearts = false, densityCount = 20)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.Center)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(52.dp))

            Text(
                text = stringResource(R.string.balloons_title),
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontFamily = PlayfairDisplay,
                    fontSize = 31.sp,
                ),
                color = palette.cream,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.balloons_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = palette.creamMuted.copy(alpha = 0.82f),
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(10.dp))

            // Progress badge
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = palette.wineSurface.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, palette.softGold.copy(alpha = 0.35f)),
            ) {
                Text(
                    text = "${poppedBalloons.size} / ${balloonSpecs.size} notes unlocked",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.softGold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                )
            }

            // Interactive floating balloon sky
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 8.dp),
            ) {
                val skyW = maxWidth
                val skyH = maxHeight

                balloonSpecs.forEachIndexed { idx, spec ->
                    val isPopped = idx in poppedBalloons
                    val bobOffset = (sin(floatPhase + spec.phaseOffset) * 10f).dp
                    val balloonW = 92.dp
                    val balloonH = 128.dp

                    Box(
                        modifier = Modifier
                            .offset(
                                x = skyW * spec.xFrac - balloonW / 2,
                                y = skyH * spec.yFrac - balloonH / 2 + bobOffset,
                            )
                            .size(width = balloonW, height = balloonH)
                            .semantics { contentDescription = "Balloon ${idx + 1}: ${spec.label}" }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                enabled = !isPopped,
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onPopBalloon(idx)
                                },
                            )
                            .testTag("balloon_$idx"),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (!isPopped) {
                            BalloonGraphic(
                                baseColor = spec.tint,
                                highlightColor = spec.highlight,
                                sway = sin(floatPhase + spec.phaseOffset * 1.3f),
                                modifier = Modifier.fillMaxSize(),
                            )
                            Text(
                                text = "${idx + 1}",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = DancingScript,
                                    fontSize = 24.sp,
                                ),
                                color = palette.deepWine.copy(alpha = 0.72f),
                                modifier = Modifier.offset(y = (-14).dp),
                            )
                        } else {
                            // Soft popped sparkle marker that can still be tapped to re-read message!
                            Surface(
                                shape = CircleShape,
                                color = spec.tint.copy(alpha = 0.22f),
                                border = BorderStroke(1.dp, spec.tint.copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .size(48.dp)
                                    .clickable { onPopBalloon(idx) },
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Favorite,
                                        contentDescription = "Read note ${idx + 1}",
                                        tint = spec.tint,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                // Floating popped message keepsake card
                this@BoxWithConstraints.let {
                    androidx.compose.animation.AnimatedVisibility(
                        visible = lastRevealedBalloon != null,
                        enter = fadeIn(tween(260)) + scaleIn(spring(dampingRatio = 0.72f), initialScale = 0.85f) + slideInVertically { 40 },
                        exit = fadeOut(tween(180)),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 6.dp),
                    ) {
                        val revealedIndex = lastRevealedBalloon ?: 0
                        val msg = messages.getOrElse(revealedIndex) { "" }
                        val accent = balloonSpecs.getOrElse(revealedIndex) { balloonSpecs.first() }.tint
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = palette.cream,
                            border = BorderStroke(2.dp, accent),
                            shadowElevation = 12.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp)
                                .testTag("balloon_message_card"),
                        ) {
                            Box(modifier = Modifier.padding(start = 20.dp, end = 8.dp, top = 14.dp, bottom = 18.dp)) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(end = 36.dp),
                                ) {
                                    Text(
                                        text = "Note #${revealedIndex + 1} · ${balloonSpecs.getOrElse(revealedIndex) { balloonSpecs.first() }.label}",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontFamily = DancingScript,
                                            fontSize = 22.sp,
                                        ),
                                        color = palette.wineMid,
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "“$msg”",
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontFamily = PlayfairDisplay,
                                            fontStyle = FontStyle.Italic,
                                            fontSize = 16.sp,
                                            lineHeight = 24.sp,
                                        ),
                                        color = palette.deepWine,
                                    )
                                }
                                IconButton(
                                    onClick = onDismissMessage,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .testTag("dismiss_balloon_message"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Close note",
                                        tint = palette.wineMid,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Controls
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 6.dp, bottom = 8.dp),
            ) {
                if (poppedBalloons.isNotEmpty()) {
                    GlassPillButton(
                        text = stringResource(R.string.balloons_reset),
                        leadingIcon = Icons.Rounded.Refresh,
                        onClick = onResetBalloons,
                        testTag = "reset_balloons_button",
                    )
                }
                GlowingGoldButton(
                    text = "Memories",
                    leadingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
                    onClick = onContinue,
                    testTag = "balloons_continue_button",
                )
            }
        }

        ConfettiBurstOverlay(burstKey = allPoppedBurst, originYFrac = 0.44f, pieceCount = 95)
    }
}

@Composable
private fun BalloonGraphic(
    baseColor: Color,
    highlightColor: Color,
    sway: Float,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val bodyW = w * 0.80f
        val bodyH = h * 0.64f
        val bodyTop = h * 0.04f

        // Curly string below balloon
        val stringPath = Path().apply {
            moveTo(cx, bodyTop + bodyH + 6f)
            cubicTo(
                cx + sway * 16f, bodyTop + bodyH + h * 0.14f,
                cx - sway * 14f, bodyTop + bodyH + h * 0.24f,
                cx + sway * 6f, h * 0.96f,
            )
        }
        drawPath(
            path = stringPath,
            color = Color.White.copy(alpha = 0.55f),
            style = Stroke(width = 2.2f, cap = StrokeCap.Round),
        )

        // Knot triangle
        val knot = Path().apply {
            moveTo(cx - 8f, bodyTop + bodyH + 8f)
            lineTo(cx, bodyTop + bodyH - 2f)
            lineTo(cx + 8f, bodyTop + bodyH + 8f)
            close()
        }
        drawPath(path = knot, color = baseColor.copy(alpha = 0.92f))

        // Glossy 3D balloon body
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(highlightColor, baseColor, baseColor.copy(alpha = 0.78f)),
                center = Offset(cx - bodyW * 0.22f, bodyTop + bodyH * 0.28f),
                radius = bodyW * 0.82f,
            ),
            topLeft = Offset(cx - bodyW / 2f, bodyTop),
            size = Size(bodyW, bodyH),
        )

        // Specular reflection crescent
        drawOval(
            color = Color.White.copy(alpha = 0.45f),
            topLeft = Offset(cx - bodyW * 0.30f, bodyTop + bodyH * 0.16f),
            size = Size(bodyW * 0.18f, bodyH * 0.26f),
        )
        drawSparkle(
            center = Offset(cx - bodyW * 0.14f, bodyTop + bodyH * 0.12f),
            radius = 5.5f,
            color = Color.White.copy(alpha = 0.7f),
        )
    }
}
