package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import com.example.ui.theme.AppPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun RomanticBackdrop(
    modifier: Modifier = Modifier,
    nightMode: Boolean = false,
) {
    val palette = AppPalette
    val transition = rememberInfiniteTransition(label = "bokeh")
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "drift",
    )

    val topColor = if (nightMode) palette.nightSkyTop else palette.deepWine
    val bottomColor = if (nightMode) palette.nightSkyBottom else palette.wineMid

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(topColor, palette.wineSurface, bottomColor, topColor)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Soft romantic radial glows
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(palette.rosePink.copy(alpha = if (nightMode) 0.16f else 0.22f), Color.Transparent),
                    center = Offset(w * (0.2f + 0.06f * sin(drift)), h * (0.22f + 0.04f * cos(drift))),
                    radius = w * 0.65f,
                ),
                center = Offset(w * (0.2f + 0.06f * sin(drift)), h * (0.22f + 0.04f * cos(drift))),
                radius = w * 0.65f,
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(palette.lavender.copy(alpha = if (nightMode) 0.15f else 0.18f), Color.Transparent),
                    center = Offset(w * (0.85f + 0.05f * cos(drift)), h * (0.55f + 0.06f * sin(drift))),
                    radius = w * 0.58f,
                ),
                center = Offset(w * (0.85f + 0.05f * cos(drift)), h * (0.55f + 0.06f * sin(drift))),
                radius = w * 0.58f,
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(palette.softGold.copy(alpha = 0.13f), Color.Transparent),
                    center = Offset(w * 0.5f, h * (0.82f + 0.04f * cos(drift * 1.2f))),
                    radius = w * 0.55f,
                ),
                center = Offset(w * 0.5f, h * (0.82f + 0.04f * cos(drift * 1.2f))),
                radius = w * 0.55f,
            )

            // Floating bokeh rings/dots
            val bokehSeeds = listOf(
                Triple(0.12f, 0.18f, 18f),
                Triple(0.84f, 0.14f, 12f),
                Triple(0.28f, 0.72f, 24f),
                Triple(0.76f, 0.80f, 16f),
                Triple(0.62f, 0.28f, 10f),
                Triple(0.15f, 0.48f, 14f),
                Triple(0.90f, 0.44f, 20f),
                Triple(0.42f, 0.12f, 8f),
            )
            bokehSeeds.forEachIndexed { idx, (bx, by, r) ->
                val phase = drift + idx * 0.9f
                val ox = w * bx + sin(phase) * 18f
                val oy = h * by + cos(phase * 0.8f) * 22f
                val alpha = (0.06f + 0.04f * sin(phase * 1.6f)).coerceIn(0.02f, 0.12f)
                val tint = when (idx % 3) {
                    0 -> palette.softGold
                    1 -> palette.blushPink
                    else -> palette.lavender
                }
                drawCircle(color = tint.copy(alpha = alpha), radius = r * (w / 420f), center = Offset(ox, oy))
            }
        }
    }
}

private data class AmbientParticle(
    val xFrac: Float,
    val yOffset: Float,
    val speed: Float,
    val size: Float,
    val swayAmp: Float,
    val swayFreq: Float,
    val phase: Float,
    val kind: Int, // 0 = heart, 1 = sparkle, 2 = petal
    val colorSlot: Int,
)

@Composable
fun FloatingHeartsAndPetalsOverlay(
    modifier: Modifier = Modifier,
    includePetals: Boolean = true,
    includeHearts: Boolean = true,
    densityCount: Int = 28,
) {
    val palette = AppPalette
    val particles = remember(includePetals, includeHearts, densityCount) {
        val rng = Random(42)
        List(densityCount) { i ->
            val kind = when {
                includePetals && includeHearts -> i % 3
                includeHearts -> if (i % 2 == 0) 0 else 1
                includePetals -> if (i % 2 == 0) 2 else 1
                else -> 1
            }
            AmbientParticle(
                xFrac = rng.nextFloat(),
                yOffset = rng.nextFloat(),
                speed = 0.032f + rng.nextFloat() * 0.055f,
                size = 6f + rng.nextFloat() * 10f,
                swayAmp = 14f + rng.nextFloat() * 28f,
                swayFreq = 0.8f + rng.nextFloat() * 1.6f,
                phase = rng.nextFloat() * (2 * PI).toFloat(),
                kind = kind,
                colorSlot = i % 4,
            )
        }
    }

    var timeSec by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { nanos ->
                if (lastNanos != 0L) {
                    timeSec += ((nanos - lastNanos) / 1_000_000_000f).coerceAtMost(0.05f)
                }
                lastNanos = nanos
            }
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val density = this.density

        particles.forEach { p ->
            val color = when (p.colorSlot) {
                0 -> palette.rosePink
                1 -> palette.lavender
                2 -> palette.softGold
                else -> palette.blushPink
            }
            val progress = if (p.kind == 2) {
                (p.yOffset + timeSec * p.speed) % 1f
            } else if (p.kind == 0) {
                1f - ((p.yOffset + timeSec * p.speed) % 1f)
            } else {
                p.yOffset
            }
            val x = p.xFrac * w + sin(timeSec * p.swayFreq + p.phase) * p.swayAmp * (density / 2.5f)
            val y = progress * (h + 60f) - 30f
            val s = p.size * (density / 2.6f)

            when (p.kind) {
                0 -> {
                    val edgeFade = sin(progress * PI).toFloat().coerceIn(0f, 1f)
                    drawHeart(
                        center = Offset(x, y),
                        size = s * 1.15f,
                        color = color.copy(alpha = 0.52f * edgeFade),
                    )
                }
                1 -> {
                    val twinkle = (0.25f + 0.75f * (0.5f + 0.5f * sin(timeSec * 2.8f + p.phase)))
                    drawSparkle(
                        center = Offset(x, y),
                        radius = s * 0.9f * (0.6f + 0.4f * twinkle),
                        color = palette.softGold.copy(alpha = 0.72f * twinkle),
                    )
                }
                else -> {
                    val edgeFade = sin(progress * PI).toFloat().coerceIn(0f, 1f)
                    drawPetal(
                        center = Offset(x, y),
                        length = s * 1.5f,
                        angleDeg = (timeSec * 45f + p.phase * 57f) % 360f,
                        color = color.copy(alpha = 0.55f * edgeFade),
                    )
                }
            }
        }
    }
}

private data class ConfettiPiece(
    val x0: Float,
    val y0: Float,
    val vx: Float,
    val vy: Float,
    val rot0: Float,
    val rotSpeed: Float,
    val w: Float,
    val h: Float,
    val isHeart: Boolean,
    val colorSlot: Int,
)

@Composable
fun ConfettiBurstOverlay(
    burstKey: Int,
    modifier: Modifier = Modifier,
    originYFrac: Float = 0.48f,
    pieceCount: Int = 90,
) {
    val palette = AppPalette
    var elapsed by remember { mutableFloatStateOf(10f) }

    val pieces = remember(burstKey) {
        if (burstKey == 0) emptyList()
        else {
            val rng = Random(burstKey * 1337 + 7)
            List(pieceCount) { i ->
                val angle = rng.nextFloat() * 2f * PI.toFloat()
                val speed = 220f + rng.nextFloat() * 680f
                ConfettiPiece(
                    x0 = 0.5f + (rng.nextFloat() - 0.5f) * 0.14f,
                    y0 = originYFrac + (rng.nextFloat() - 0.5f) * 0.08f,
                    vx = cos(angle) * speed * 0.75f,
                    vy = sin(angle) * speed - 440f,
                    rot0 = rng.nextFloat() * 360f,
                    rotSpeed = (rng.nextFloat() - 0.5f) * 520f,
                    w = 7f + rng.nextFloat() * 8f,
                    h = 11f + rng.nextFloat() * 11f,
                    isHeart = i % 5 == 0,
                    colorSlot = i % 5,
                )
            }
        }
    }

    LaunchedEffect(burstKey) {
        if (burstKey == 0) return@LaunchedEffect
        elapsed = 0f
        var lastNanos = 0L
        while (elapsed < 3.6f) {
            withFrameNanos { nanos ->
                if (lastNanos != 0L) {
                    elapsed += ((nanos - lastNanos) / 1_000_000_000f).coerceAtMost(0.05f)
                }
                lastNanos = nanos
            }
        }
    }

    if (burstKey == 0 || elapsed >= 3.6f) return

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val gravity = 640f
        val fade = (1f - ((elapsed - 2.1f) / 1.5f).coerceIn(0f, 1f))

        pieces.forEach { p ->
            val drag = (1f - (elapsed * 0.22f)).coerceAtLeast(0.38f)
            val px = p.x0 * w + p.vx * elapsed * drag
            val py = p.y0 * h + p.vy * elapsed + 0.5f * gravity * elapsed * elapsed
            val angle = p.rot0 + p.rotSpeed * elapsed
            val color = when (p.colorSlot) {
                0 -> palette.softGold
                1 -> palette.rosePink
                2 -> palette.lavender
                3 -> palette.cream
                else -> palette.blushPink
            }.copy(alpha = fade)

            if (p.isHeart) {
                withTransform({
                    translate(px, py)
                    rotate(angle * 0.25f, Offset.Zero)
                }) {
                    drawHeart(Offset.Zero, p.h * (density / 2.2f), color)
                }
            } else {
                rotate(degrees = angle, pivot = Offset(px, py)) {
                    val scaleX = cos((elapsed * 6f + p.rot0) * (PI / 180f)).toFloat().let { 0.35f + 0.65f * kotlin.math.abs(it) }
                    drawRect(
                        color = color,
                        topLeft = Offset(px - p.w * scaleX / 2f, py - p.h / 2f),
                        size = Size(p.w * scaleX * (density / 2.4f), p.h * (density / 2.4f)),
                    )
                }
            }
        }
    }
}

private data class FireworkBurst(
    val xFrac: Float,
    val yFrac: Float,
    val startTime: Float,
    val colorSlot: Int,
    val sparkAngles: List<Float>,
    val sparkSpeeds: List<Float>,
    val ringCount: Int,
)

@Composable
fun FireworksCanvas(
    modifier: Modifier = Modifier,
) {
    val palette = AppPalette
    var timeSec by remember { mutableFloatStateOf(0f) }

    val cycleDuration = 5.4f
    val bursts = remember {
        val rng = Random(2026)
        val specs = listOf(
            Triple(0.24f, 0.24f, 0.1f),
            Triple(0.76f, 0.20f, 1.0f),
            Triple(0.50f, 0.16f, 1.9f),
            Triple(0.22f, 0.42f, 2.8f),
            Triple(0.78f, 0.38f, 3.6f),
            Triple(0.42f, 0.28f, 4.4f),
        )
        specs.mapIndexed { idx, (xf, yf, st) ->
            val count = 34
            val angles = List(count) { i -> (i.toFloat() / count) * 2f * PI.toFloat() + (rng.nextFloat() - 0.5f) * 0.14f }
            val speeds = List(count) { i -> if (i % 3 == 0) 95f + rng.nextFloat() * 45f else 170f + rng.nextFloat() * 110f }
            FireworkBurst(xf, yf, st, idx % 4, angles, speeds, count)
        }
    }

    LaunchedEffect(Unit) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { nanos ->
                if (lastNanos != 0L) {
                    timeSec += ((nanos - lastNanos) / 1_000_000_000f).coerceAtMost(0.05f)
                }
                lastNanos = nanos
            }
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val localCycle = timeSec % cycleDuration

        bursts.forEach { b ->
            val rawAge = localCycle - b.startTime
            val age = if (rawAge < 0f) rawAge + cycleDuration else rawAge
            val baseColor = when (b.colorSlot) {
                0 -> palette.softGold
                1 -> palette.rosePink
                2 -> palette.lavender
                else -> palette.cream
            }

            if (age in 0f..0.45f) {
                // Rising rocket trail
                val t = age / 0.45f
                val eased = 1f - (1f - t) * (1f - t)
                val rx = b.xFrac * w
                val ry = h * 0.88f + (b.yFrac * h - h * 0.88f) * eased
                drawCircle(
                    color = palette.softGold.copy(alpha = 0.9f),
                    radius = 4.5f,
                    center = Offset(rx, ry),
                )
                drawLine(
                    brush = Brush.verticalGradient(
                        colors = listOf(palette.softGold.copy(alpha = 0.7f), Color.Transparent),
                        startY = ry,
                        endY = ry + 60f,
                    ),
                    start = Offset(rx, ry),
                    end = Offset(rx, ry + 60f),
                    strokeWidth = 3f,
                )
            } else if (age in 0.45f..2.25f) {
                val ex = age - 0.45f
                val norm = (ex / 1.8f).coerceIn(0f, 1f)
                val fade = (1f - norm * norm).coerceIn(0f, 1f)
                val cx = b.xFrac * w
                val cy = b.yFrac * h
                val scale = w / 390f

                // Core flash
                if (ex < 0.25f) {
                    val flashAlpha = (1f - ex / 0.25f) * 0.5f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(baseColor.copy(alpha = flashAlpha), Color.Transparent),
                            center = Offset(cx, cy),
                            radius = 120f * scale,
                        ),
                        radius = 120f * scale,
                        center = Offset(cx, cy),
                    )
                }

                // Sparks + fading trail tail
                for (i in 0 until b.ringCount) {
                    val ang = b.sparkAngles[i]
                    val spd = b.sparkSpeeds[i] * scale
                    val sx = cx + cos(ang) * spd * ex * 0.78f
                    val sy = cy + sin(ang) * spd * ex * 0.78f + 52f * ex * ex * scale
                    val tx = cx + cos(ang) * spd * (ex - 0.14f).coerceAtLeast(0f) * 0.78f
                    val ty = cy + sin(ang) * spd * (ex - 0.14f).coerceAtLeast(0f) * 0.78f + 52f * ((ex - 0.14f).coerceAtLeast(0f)).let { it * it } * scale

                    drawLine(
                        color = baseColor.copy(alpha = fade * 0.65f),
                        start = Offset(tx, ty),
                        end = Offset(sx, sy),
                        strokeWidth = 2.6f * scale,
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = fade * 0.85f),
                        radius = (2.8f + 1.4f * (1f - norm)) * scale,
                        center = Offset(sx, sy),
                    )
                }
            }
        }
    }
}

fun DrawScope.drawHeart(center: Offset, size: Float, color: Color) {
    val path = Path().apply {
        val s = size * 0.5f
        moveTo(center.x, center.y + s * 0.85f)
        cubicTo(
            center.x - s * 1.35f, center.y + s * 0.05f,
            center.x - s * 0.95f, center.y - s * 1.05f,
            center.x, center.y - s * 0.35f,
        )
        cubicTo(
            center.x + s * 0.95f, center.y - s * 1.05f,
            center.x + s * 1.35f, center.y + s * 0.05f,
            center.x, center.y + s * 0.85f,
        )
        close()
    }
    drawPath(path = path, color = color)
}

fun DrawScope.drawSparkle(center: Offset, radius: Float, color: Color) {
    val inner = radius * 0.24f
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        lineTo(center.x + inner, center.y - inner)
        lineTo(center.x + radius, center.y)
        lineTo(center.x + inner, center.y + inner)
        lineTo(center.x, center.y + radius)
        lineTo(center.x - inner, center.y + inner)
        lineTo(center.x - radius, center.y)
        lineTo(center.x - inner, center.y - inner)
        close()
    }
    drawPath(path = path, color = color)
}

private fun DrawScope.drawPetal(center: Offset, length: Float, angleDeg: Float, color: Color) {
    rotate(degrees = angleDeg, pivot = center) {
        drawOval(
            color = color,
            topLeft = Offset(center.x - length * 0.32f, center.y - length * 0.5f),
            size = Size(length * 0.64f, length),
        )
    }
}
