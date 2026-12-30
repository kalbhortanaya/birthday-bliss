package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Shared luxury accent hues & customizable romantic palettes
data class RomanticPalette(
    val id: String,
    val label: String,
    val deepWine: Color,
    val wineMid: Color,
    val wineSurface: Color,
    val rosePink: Color,
    val blushPink: Color,
    val lavender: Color,
    val cream: Color,
    val creamMuted: Color,
    val softGold: Color,
    val deepGold: Color,
    val nightSkyTop: Color,
    val nightSkyBottom: Color,
)

val VelvetWinePalette = RomanticPalette(
    id = "velvet_wine",
    label = "Velvet Wine",
    deepWine = Color(0xFF280A19),
    wineMid = Color(0xFF4B1230),
    wineSurface = Color(0xFF3A1025),
    rosePink = Color(0xFFEB7FA3),
    blushPink = Color(0xFFF7C3D4),
    lavender = Color(0xFFCBB6FF),
    cream = Color(0xFFFFF7EE),
    creamMuted = Color(0xFFEAD9CF),
    softGold = Color(0xFFF5CA7B),
    deepGold = Color(0xFFC99342),
    nightSkyTop = Color(0xFF190612),
    nightSkyBottom = Color(0xFF47122D),
)

val RoseQuartzPalette = RomanticPalette(
    id = "rose_quartz",
    label = "Rose Quartz",
    deepWine = Color(0xFF341221),
    wineMid = Color(0xFF61243E),
    wineSurface = Color(0xFF4A1B30),
    rosePink = Color(0xFFF59BB8),
    blushPink = Color(0xFFFDD6E2),
    lavender = Color(0xFFE0CCF7),
    cream = Color(0xFFFFFAF6),
    creamMuted = Color(0xFFF0DFE4),
    softGold = Color(0xFFF3D299),
    deepGold = Color(0xFFC79B5A),
    nightSkyTop = Color(0xFF210A15),
    nightSkyBottom = Color(0xFF5A213A),
)

val MidnightLavenderPalette = RomanticPalette(
    id = "midnight_lavender",
    label = "Midnight Lavender",
    deepWine = Color(0xFF1B102E),
    wineMid = Color(0xFF3B215E),
    wineSurface = Color(0xFF2B1847),
    rosePink = Color(0xFFE091EB),
    blushPink = Color(0xFFF2CCF7),
    lavender = Color(0xFFBEB0FF),
    cream = Color(0xFFFAF6FF),
    creamMuted = Color(0xFFE2D8F2),
    softGold = Color(0xFFF6D28B),
    deepGold = Color(0xFFC6994C),
    nightSkyTop = Color(0xFF100820),
    nightSkyBottom = Color(0xFF331A54),
)

val GoldenDuskPalette = RomanticPalette(
    id = "golden_dusk",
    label = "Golden Dusk",
    deepWine = Color(0xFF2A1116),
    wineMid = Color(0xFF582329),
    wineSurface = Color(0xFF40191F),
    rosePink = Color(0xFFF39386),
    blushPink = Color(0xFFFAC9C0),
    lavender = Color(0xFFD7B5CC),
    cream = Color(0xFFFFF6EB),
    creamMuted = Color(0xFFEEDACE),
    softGold = Color(0xFFF9C562),
    deepGold = Color(0xFFCA8C32),
    nightSkyTop = Color(0xFF1A090D),
    nightSkyBottom = Color(0xFF4C1C23),
)

val AllRomanticPalettes: List<RomanticPalette> = listOf(
    VelvetWinePalette,
    RoseQuartzPalette,
    MidnightLavenderPalette,
    GoldenDuskPalette,
)

fun paletteById(id: String): RomanticPalette =
    AllRomanticPalettes.firstOrNull { it.id == id } ?: VelvetWinePalette

// Paper & envelope utility tokens
val PolaroidPaper = Color(0xFFFFFBF5)
val PolaroidInk = Color(0xFF361926)
val EnvelopeOuter = Color(0xFFF5E6DE)
val EnvelopeInner = Color(0xFFEAD4CA)
val EnvelopeShadow = Color(0xFFD7B8AC)
val WaxSealWine = Color(0xFF8A1F43)
val WaxSealHighlight = Color(0xFFC84D76)
