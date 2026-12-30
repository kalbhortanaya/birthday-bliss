package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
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
import com.example.ui.components.FloatingHeartsAndPetalsOverlay
import com.example.ui.components.GlassPillButton
import com.example.ui.components.GlowingGoldButton
import com.example.ui.components.drawHeart
import com.example.ui.theme.AppPalette
import com.example.ui.theme.DancingScript
import com.example.ui.theme.EnvelopeInner
import com.example.ui.theme.EnvelopeOuter
import com.example.ui.theme.EnvelopeShadow
import com.example.ui.theme.PlayfairDisplay
import com.example.ui.theme.PolaroidInk
import com.example.ui.theme.PolaroidPaper
import com.example.ui.theme.WaxSealHighlight
import com.example.ui.theme.WaxSealWine
import kotlinx.coroutines.delay

@Composable
fun LetterScreen(
    recipientName: String,
    letterBody: String,
    senderSignOff: String,
    isEnvelopeOpen: Boolean,
    typingReplayToken: Int,
    showEditor: Boolean,
    onOpenEnvelope: () -> Unit,
    onReplayTyping: () -> Unit,
    onSetShowEditor: (Boolean) -> Unit,
    onSaveLetter: (body: String, signOff: String) -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = AppPalette
    val haptics = LocalHapticFeedback.current
    var visibleChars by remember(typingReplayToken, letterBody) { mutableIntStateOf(0) }
    val isTypingComplete = visibleChars >= letterBody.length

    LaunchedEffect(isEnvelopeOpen, typingReplayToken, letterBody) {
        if (!isEnvelopeOpen) {
            visibleChars = 0
            return@LaunchedEffect
        }
        visibleChars = 0
        delay(550) // Let flap open gracefully before typing starts
        while (visibleChars < letterBody.length) {
            val ch = letterBody[visibleChars]
            visibleChars += 1
            val stepDelay = when (ch) {
                '\n' -> 120L
                '.', '!', '?' -> 95L
                ',' -> 55L
                else -> 22L
            }
            delay(stepDelay)
        }
    }

    val flapAngle by animateFloatAsState(
        targetValue = if (isEnvelopeOpen) 168f else 0f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 120f),
        label = "flapAngle",
    )

    val pulse = rememberInfiniteTransition(label = "sealPulse")
    val sealScale by pulse.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "sealScale",
    )

    val envelopeCd = stringResource(R.string.cd_envelope)

    Box(modifier = modifier.fillMaxSize()) {
        FloatingHeartsAndPetalsOverlay(includePetals = true, includeHearts = false, densityCount = 18)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 580.dp)
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 22.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(54.dp))

            Text(
                text = stringResource(R.string.letter_title),
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontFamily = PlayfairDisplay,
                    fontSize = 31.sp,
                ),
                color = palette.cream,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (!isEnvelopeOpen) stringResource(R.string.letter_tap_envelope) else "Written specially for $recipientName",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.softGold.copy(alpha = 0.9f),
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(22.dp))

            // Animated Envelope (Closed state -> opens flap to reveal parchment letter!)
            if (!isEnvelopeOpen) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 340.dp)
                        .height(240.dp)
                        .semantics { contentDescription = envelopeCd }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onOpenEnvelope()
                            },
                        )
                        .testTag("envelope_tap_area"),
                    contentAlignment = Alignment.Center,
                ) {
                    // Envelope body
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .shadow(18.dp, RoundedCornerShape(16.dp), ambientColor = Color.Black.copy(alpha = 0.5f)),
                    ) {
                        val w = size.width
                        val h = size.height

                        // Back cream body
                        drawRoundRect(
                            color = EnvelopeOuter,
                            size = Size(w, h),
                            cornerRadius = CornerRadius(24f, 24f),
                        )
                        // Subtle inner fold lines
                        val leftFold = Path().apply {
                            moveTo(0f, 0f)
                            lineTo(w * 0.5f, h * 0.54f)
                            lineTo(0f, h)
                            close()
                        }
                        val rightFold = Path().apply {
                            moveTo(w, 0f)
                            lineTo(w * 0.5f, h * 0.54f)
                            lineTo(w, h)
                            close()
                        }
                        val bottomFold = Path().apply {
                            moveTo(0f, h)
                            lineTo(w * 0.5f, h * 0.48f)
                            lineTo(w, h)
                            close()
                        }
                        drawPath(leftFold, EnvelopeInner)
                        drawPath(rightFold, EnvelopeInner)
                        drawPath(bottomFold, EnvelopeShadow)
                        drawPath(
                            bottomFold,
                            brush = Brush.verticalGradient(
                                colors = listOf(EnvelopeOuter.copy(alpha = 0.6f), EnvelopeShadow),
                                startY = h * 0.48f,
                                endY = h,
                            ),
                        )
                    }

                    // Top flap rotating with 3D perspective
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                transformOrigin = TransformOrigin(0.5f, 0f)
                                rotationX = flapAngle
                                cameraDistance = 12f * density
                            },
                    ) {
                        val w = size.width
                        val h = size.height
                        val topFlap = Path().apply {
                            moveTo(0f, 0f)
                            lineTo(w, 0f)
                            lineTo(w * 0.5f, h * 0.56f)
                            close()
                        }
                        drawPath(
                            topFlap,
                            brush = Brush.verticalGradient(
                                colors = listOf(PolaroidPaper, EnvelopeOuter),
                                startY = 0f,
                                endY = h * 0.56f,
                            ),
                        )
                    }

                    // Pulsing burgundy wax seal with gold heart
                    Canvas(
                        modifier = Modifier
                            .size(64.dp)
                            .scale(sealScale),
                    ) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        drawCircle(color = Color.Black.copy(alpha = 0.25f), radius = cx * 0.96f, center = Offset(cx, cy + 4f))
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(WaxSealHighlight, WaxSealWine),
                                center = Offset(cx * 0.72f, cy * 0.72f),
                                radius = cx * 1.1f,
                            ),
                            radius = cx * 0.92f,
                        )
                        drawHeart(center = Offset(cx, cy + 2f), size = cx * 0.76f, color = palette.softGold)
                    }

                    // Addressed line on bottom of envelope
                    Text(
                        text = "For $recipientName",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = DancingScript,
                            fontSize = 24.sp,
                        ),
                        color = PolaroidInk.copy(alpha = 0.78f),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 18.dp),
                    )
                }
            } else {
                // Opened Parchment Letter Card sliding up with typewriter reveal
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn(tween(450)) + slideInVertically(spring(dampingRatio = 0.76f)) { 80 },
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = PolaroidPaper,
                        border = BorderStroke(1.5.dp, palette.softGold.copy(alpha = 0.55f)),
                        shadowElevation = 18.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("letter_parchment_card"),
                    ) {
                        Column(
                            modifier = Modifier
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(PolaroidPaper, Color(0xFFFDF2E9)),
                                    )
                                )
                                .padding(horizontal = 24.dp, vertical = 26.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Dearest $recipientName,",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFamily = DancingScript,
                                        fontSize = 27.sp,
                                    ),
                                    color = palette.wineMid,
                                )
                                // Tiny wax stamp badge
                                Canvas(modifier = Modifier.size(28.dp)) {
                                    drawCircle(color = WaxSealWine)
                                    drawHeart(center = center, size = size.minDimension * 0.48f, color = palette.softGold)
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            val shownText = letterBody.take(visibleChars) + if (!isTypingComplete) " ▎" else ""
                            Text(
                                text = shownText,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = PlayfairDisplay,
                                    fontSize = 15.5.sp,
                                    lineHeight = 25.sp,
                                ),
                                color = PolaroidInk,
                                modifier = Modifier.fillMaxWidth(),
                            )

                            Spacer(modifier = Modifier.height(22.dp))

                            AnimatedVisibility(visible = isTypingComplete, enter = fadeIn(tween(500))) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.End,
                                ) {
                                    Text(
                                        text = senderSignOff,
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontFamily = DancingScript,
                                            fontSize = 25.sp,
                                            fontStyle = FontStyle.Normal,
                                        ),
                                        color = palette.wineMid,
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Compact utility controls on the letter
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                TextButton(
                                    onClick = {
                                        if (!isTypingComplete) {
                                            visibleChars = letterBody.length
                                        } else {
                                            onReplayTyping()
                                        }
                                    },
                                    modifier = Modifier.testTag("letter_typing_control_button"),
                                ) {
                                    androidx.compose.material3.Icon(
                                        imageVector = if (!isTypingComplete) Icons.Rounded.FastForward else Icons.Rounded.Refresh,
                                        contentDescription = null,
                                        tint = palette.wineMid,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = if (!isTypingComplete) "  Skip typing" else "  Replay",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = palette.wineMid,
                                    )
                                }

                                TextButton(
                                    onClick = { onSetShowEditor(true) },
                                    modifier = Modifier.testTag("edit_letter_button"),
                                ) {
                                    androidx.compose.material3.Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = null,
                                        tint = palette.wineMid,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = "  ${stringResource(R.string.letter_edit)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = palette.wineMid,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (!isEnvelopeOpen) {
                    GlassPillButton(
                        text = stringResource(R.string.letter_edit),
                        leadingIcon = Icons.Rounded.Edit,
                        onClick = { onSetShowEditor(true) },
                        testTag = "edit_letter_before_open_button",
                    )
                }
                GlowingGoldButton(
                    text = if (!isEnvelopeOpen) "Open Envelope" else "Grand Finale",
                    leadingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
                    onClick = {
                        if (!isEnvelopeOpen) {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onOpenEnvelope()
                        } else {
                            onContinue()
                        }
                    },
                    testTag = "letter_continue_button",
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showEditor) {
        var draftBody by remember(letterBody, showEditor) { mutableStateOf(letterBody) }
        var draftSignOff by remember(senderSignOff, showEditor) { mutableStateOf(senderSignOff) }

        AlertDialog(
            onDismissRequest = { onSetShowEditor(false) },
            containerColor = palette.wineSurface,
            titleContentColor = palette.cream,
            title = {
                Text(
                    text = "Edit Birthday Letter",
                    style = MaterialTheme.typography.headlineMedium.copy(fontFamily = PlayfairDisplay),
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = draftBody,
                        onValueChange = { draftBody = it },
                        label = { Text("Your Message") },
                        minLines = 6,
                        maxLines = 10,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = palette.softGold,
                            unfocusedBorderColor = palette.lavender.copy(alpha = 0.45f),
                            focusedLabelColor = palette.softGold,
                            unfocusedLabelColor = palette.creamMuted,
                            focusedTextColor = palette.cream,
                            unfocusedTextColor = palette.cream,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("letter_body_input"),
                    )
                    OutlinedTextField(
                        value = draftSignOff,
                        onValueChange = { draftSignOff = it },
                        label = { Text("Sign-off") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = palette.softGold,
                            unfocusedBorderColor = palette.lavender.copy(alpha = 0.45f),
                            focusedLabelColor = palette.softGold,
                            unfocusedLabelColor = palette.creamMuted,
                            focusedTextColor = palette.cream,
                            unfocusedTextColor = palette.cream,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("letter_signoff_input"),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { onSaveLetter(draftBody, draftSignOff) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.softGold,
                        contentColor = palette.deepWine,
                    ),
                    modifier = Modifier.testTag("save_letter_button"),
                ) {
                    Text(stringResource(R.string.action_save))
                }
            },
            dismissButton = {
                TextButton(onClick = { onSetShowEditor(false) }) {
                    Text("Cancel", color = palette.creamMuted)
                }
            },
        )
    }
}
