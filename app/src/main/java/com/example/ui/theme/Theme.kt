package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.dp

val LocalRomanticPalette = compositionLocalOf { VelvetWinePalette }

val BirthdayShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

@Composable
fun BirthdayBlissTheme(
    palette: RomanticPalette = VelvetWinePalette,
    content: @Composable () -> Unit,
) {
    val animSpec = tween<androidx.compose.ui.graphics.Color>(durationMillis = 550)
    val deepWine by animateColorAsState(palette.deepWine, animSpec, label = "deepWine")
    val wineMid by animateColorAsState(palette.wineMid, animSpec, label = "wineMid")
    val wineSurface by animateColorAsState(palette.wineSurface, animSpec, label = "wineSurface")
    val rosePink by animateColorAsState(palette.rosePink, animSpec, label = "rosePink")
    val blushPink by animateColorAsState(palette.blushPink, animSpec, label = "blushPink")
    val lavender by animateColorAsState(palette.lavender, animSpec, label = "lavender")
    val cream by animateColorAsState(palette.cream, animSpec, label = "cream")
    val creamMuted by animateColorAsState(palette.creamMuted, animSpec, label = "creamMuted")
    val softGold by animateColorAsState(palette.softGold, animSpec, label = "softGold")
    val deepGold by animateColorAsState(palette.deepGold, animSpec, label = "deepGold")
    val nightSkyTop by animateColorAsState(palette.nightSkyTop, animSpec, label = "nightSkyTop")
    val nightSkyBottom by animateColorAsState(palette.nightSkyBottom, animSpec, label = "nightSkyBottom")

    val animatedPalette = RomanticPalette(
        id = palette.id,
        label = palette.label,
        deepWine = deepWine,
        wineMid = wineMid,
        wineSurface = wineSurface,
        rosePink = rosePink,
        blushPink = blushPink,
        lavender = lavender,
        cream = cream,
        creamMuted = creamMuted,
        softGold = softGold,
        deepGold = deepGold,
        nightSkyTop = nightSkyTop,
        nightSkyBottom = nightSkyBottom,
    )

    val colorScheme = darkColorScheme(
        primary = animatedPalette.rosePink,
        onPrimary = animatedPalette.deepWine,
        primaryContainer = animatedPalette.wineMid,
        onPrimaryContainer = animatedPalette.cream,
        secondary = animatedPalette.lavender,
        onSecondary = animatedPalette.deepWine,
        secondaryContainer = animatedPalette.wineSurface,
        onSecondaryContainer = animatedPalette.cream,
        tertiary = animatedPalette.softGold,
        onTertiary = animatedPalette.deepWine,
        background = animatedPalette.deepWine,
        onBackground = animatedPalette.cream,
        surface = animatedPalette.wineSurface,
        onSurface = animatedPalette.cream,
        surfaceVariant = animatedPalette.wineMid,
        onSurfaceVariant = animatedPalette.creamMuted,
        outline = animatedPalette.softGold.copy(alpha = 0.4f),
    )

    CompositionLocalProvider(LocalRomanticPalette provides animatedPalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = BirthdayTypography,
            shapes = BirthdayShapes,
            content = content,
        )
    }
}

val AppPalette: RomanticPalette
    @Composable
    @ReadOnlyComposable
    get() = LocalRomanticPalette.current
