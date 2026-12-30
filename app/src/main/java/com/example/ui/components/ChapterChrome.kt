package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BirthdayChapter
import com.example.ui.theme.AppPalette

@Composable
fun TopChapterBar(
    currentChapter: BirthdayChapter,
    isMusicOn: Boolean,
    onBackClick: () -> Unit,
    onChapterSelect: (BirthdayChapter) -> Unit,
    onToggleMusic: () -> Unit,
    onOpenCustomise: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = AppPalette
    val showBack = currentChapter != BirthdayChapter.GIFT

    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        // Left: Back button or spacer to keep dots centered
        if (showBack) {
            Surface(
                shape = CircleShape,
                color = palette.wineSurface.copy(alpha = 0.58f),
                border = BorderStroke(1.dp, palette.softGold.copy(alpha = 0.25f)),
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.testTag("nav_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_go_back),
                        tint = palette.cream,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        } else {
            Spacer(modifier = Modifier.size(48.dp))
        }

        // Center: Sleek interactive progress dots
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = palette.wineSurface.copy(alpha = 0.52f),
            border = BorderStroke(1.dp, palette.softGold.copy(alpha = 0.22f)),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                BirthdayChapter.entries.forEach { chapter ->
                    val isActive = chapter == currentChapter
                    val isPast = chapter.ordinal < currentChapter.ordinal
                    val dotWidth by animateDpAsState(
                        targetValue = if (isActive) 18.dp else 7.dp,
                        animationSpec = spring(dampingRatio = 0.7f, stiffness = 420f),
                        label = "dotWidth",
                    )
                    val dotColor by animateColorAsState(
                        targetValue = when {
                            isActive -> palette.softGold
                            isPast -> palette.rosePink.copy(alpha = 0.85f)
                            else -> palette.cream.copy(alpha = 0.28f)
                        },
                        animationSpec = tween(250),
                        label = "dotColor",
                    )
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(
                                role = Role.Tab,
                                onClick = { onChapterSelect(chapter) },
                            )
                            .padding(horizontal = 4.dp, vertical = 14.dp)
                            .testTag("chapter_dot_${chapter.name.lowercase()}"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .width(dotWidth)
                                .size(height = 7.dp, width = dotWidth)
                                .clip(RoundedCornerShape(999.dp))
                                .background(dotColor)
                        )
                    }
                }
            }
        }

        // Right: Music + Customise buttons
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val musicPulseTransition = rememberInfiniteTransition(label = "musicPulse")
            val musicScale by musicPulseTransition.animateFloat(
                initialValue = 1f,
                targetValue = if (isMusicOn) 1.12f else 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(850, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse,
                ),
                label = "musicScale",
            )
            Surface(
                shape = CircleShape,
                color = if (isMusicOn) palette.softGold.copy(alpha = 0.22f) else palette.wineSurface.copy(alpha = 0.58f),
                border = BorderStroke(
                    1.dp,
                    if (isMusicOn) palette.softGold.copy(alpha = 0.7f) else palette.softGold.copy(alpha = 0.25f),
                ),
            ) {
                IconButton(
                    onClick = onToggleMusic,
                    modifier = Modifier.testTag("music_toggle_button"),
                ) {
                    Icon(
                        imageVector = if (isMusicOn) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
                        contentDescription = stringResource(R.string.cd_toggle_music),
                        tint = if (isMusicOn) palette.softGold else palette.cream.copy(alpha = 0.8f),
                        modifier = Modifier
                            .size(20.dp)
                            .scale(musicScale),
                    )
                }
            }
            Surface(
                shape = CircleShape,
                color = palette.wineSurface.copy(alpha = 0.58f),
                border = BorderStroke(1.dp, palette.softGold.copy(alpha = 0.25f)),
            ) {
                IconButton(
                    onClick = onOpenCustomise,
                    modifier = Modifier.testTag("customise_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Palette,
                        contentDescription = stringResource(R.string.cd_open_customise),
                        tint = palette.cream,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun GlowingGoldButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    testTag: String = "primary_cta_button",
) {
    val palette = AppPalette
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 500f),
        label = "btnScale",
    )

    val shimmerTransition = rememberInfiniteTransition(label = "btnShimmer")
    val shimmer by shimmerTransition.animateFloat(
        initialValue = -0.5f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "shimmer",
    )

    Box(
        modifier = modifier
            .scale(scale)
            .shadow(
                elevation = 16.dp,
                shape = RoundedCornerShape(999.dp),
                ambientColor = palette.softGold.copy(alpha = 0.65f),
                spotColor = palette.rosePink.copy(alpha = 0.65f),
            )
            .clip(RoundedCornerShape(999.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(palette.softGold, palette.blushPink, palette.softGold),
                    start = Offset(0f, 0f),
                    end = Offset(600f * shimmer.coerceAtLeast(0.4f), 120f),
                )
            )
            .border(
                width = 1.2.dp,
                color = palette.cream.copy(alpha = 0.65f),
                shape = RoundedCornerShape(999.dp),
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = palette.deepWine.copy(alpha = 0.2f)),
                role = Role.Button,
                onClick = onClick,
            )
            .height(52.dp)
            .padding(horizontal = 28.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = palette.deepWine,
                    modifier = Modifier.size(19.dp),
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = palette.deepWine,
            )
        }
    }
}

@Composable
fun GlassPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    testTag: String = "secondary_cta_button",
) {
    val palette = AppPalette
    Surface(
        modifier = modifier
            .height(48.dp)
            .testTag(testTag),
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        color = palette.wineSurface.copy(alpha = 0.62f),
        border = BorderStroke(1.dp, palette.softGold.copy(alpha = 0.38f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = palette.softGold,
                    modifier = Modifier.size(18.dp),
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = palette.cream,
            )
        }
    }
}
