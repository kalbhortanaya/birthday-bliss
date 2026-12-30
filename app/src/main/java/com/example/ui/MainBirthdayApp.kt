package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.BirthdayChapter
import com.example.ui.components.CustomiseSheet
import com.example.ui.components.RomanticBackdrop
import com.example.ui.components.TopChapterBar
import com.example.ui.screens.AnnouncementScreen
import com.example.ui.screens.BalloonsScreen
import com.example.ui.screens.CakeScreen
import com.example.ui.screens.FinaleScreen
import com.example.ui.screens.GiftOpeningScreen
import com.example.ui.screens.LetterScreen
import com.example.ui.screens.MemoriesScreen
import com.example.ui.theme.BirthdayBlissTheme
import com.example.ui.theme.paletteById

@Composable
fun MainBirthdayApp(
    viewModel: BirthdayViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    // Pause/resume synthesized music cleanly with app lifecycle
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> viewModel.onHostPause()
                Lifecycle.Event.ON_RESUME -> viewModel.onHostResume()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Intercept system back button inside sub-chapters to navigate smoothly backward
    BackHandler(enabled = state.currentChapter != BirthdayChapter.GIFT) {
        viewModel.previousChapter()
    }

    val activePalette = paletteById(state.config.paletteId)

    BirthdayBlissTheme(palette = activePalette) {
        Box(modifier = Modifier.fillMaxSize()) {
            RomanticBackdrop(
                nightMode = state.currentChapter == BirthdayChapter.FINALE,
            )

            AnimatedContent(
                targetState = state.currentChapter,
                transitionSpec = {
                    val forward = targetState.ordinal >= initialState.ordinal
                    if (forward) {
                        (fadeIn(tween(420)) + slideInHorizontally(tween(420)) { it / 6 }) togetherWith
                            (fadeOut(tween(260)) + slideOutHorizontally(tween(340)) { -it / 8 })
                    } else {
                        (fadeIn(tween(420)) + slideInHorizontally(tween(420)) { -it / 6 }) togetherWith
                            (fadeOut(tween(260)) + slideOutHorizontally(tween(340)) { it / 8 })
                    }
                },
                label = "chapterTransition",
                modifier = Modifier.fillMaxSize(),
            ) { chapter ->
                when (chapter) {
                    BirthdayChapter.GIFT -> GiftOpeningScreen(
                        recipientName = state.config.recipientName,
                        isOpened = state.isGiftOpened,
                        burstId = state.giftBurstId,
                        onOpenGift = viewModel::openGift,
                    )

                    BirthdayChapter.ANNOUNCEMENT -> AnnouncementScreen(
                        recipientName = state.config.recipientName,
                        greetingNote = state.config.greetingNote,
                        onContinue = viewModel::nextChapter,
                    )

                    BirthdayChapter.CAKE -> CakeScreen(
                        recipientName = state.config.recipientName,
                        litCandles = state.litCandles,
                        hasMadeWish = state.hasMadeWish,
                        burstId = state.cakeBurstId,
                        onBlowOutCandle = viewModel::blowOutCandle,
                        onMakeWish = viewModel::makeWishBlowAll,
                        onRelightCandles = viewModel::relightCandles,
                        onContinue = viewModel::nextChapter,
                    )

                    BirthdayChapter.BALLOONS -> BalloonsScreen(
                        messages = state.config.balloonMessages,
                        poppedBalloons = state.poppedBalloons,
                        lastRevealedBalloon = state.lastRevealedBalloon,
                        onPopBalloon = viewModel::popBalloon,
                        onDismissMessage = viewModel::dismissBalloonMessage,
                        onResetBalloons = viewModel::resetBalloons,
                        onContinue = viewModel::nextChapter,
                    )

                    BirthdayChapter.MEMORIES -> MemoriesScreen(
                        memories = state.config.memories,
                        selectedMemoryId = state.selectedMemoryId,
                        onSelectMemory = viewModel::selectMemory,
                        onAddPhoto = viewModel::addPhotoMemory,
                        onUpdateMemory = viewModel::updateMemoryDetails,
                        onDeleteMemory = viewModel::deleteMemory,
                        onContinue = viewModel::nextChapter,
                    )

                    BirthdayChapter.LETTER -> LetterScreen(
                        recipientName = state.config.recipientName,
                        letterBody = state.config.letterBody,
                        senderSignOff = state.config.senderSignOff,
                        isEnvelopeOpen = state.isEnvelopeOpen,
                        typingReplayToken = state.typingReplayToken,
                        showEditor = state.showLetterEditor,
                        onOpenEnvelope = viewModel::openEnvelope,
                        onReplayTyping = viewModel::replayTyping,
                        onSetShowEditor = viewModel::setShowLetterEditor,
                        onSaveLetter = viewModel::updateLetter,
                        onContinue = viewModel::nextChapter,
                    )

                    BirthdayChapter.FINALE -> FinaleScreen(
                        recipientName = state.config.recipientName,
                        senderSignOff = state.config.senderSignOff,
                        onReplay = viewModel::replayExperience,
                        onOpenCustomise = { viewModel.setShowCustomiseSheet(true) },
                    )
                }
            }

            // Floating translucent chapter progress & audio/customise chrome
            TopChapterBar(
                currentChapter = state.currentChapter,
                isMusicOn = state.isMusicOn,
                onBackClick = viewModel::previousChapter,
                onChapterSelect = viewModel::navigateTo,
                onToggleMusic = viewModel::toggleMusic,
                onOpenCustomise = { viewModel.setShowCustomiseSheet(true) },
                modifier = Modifier.align(Alignment.TopCenter),
            )

            if (state.showCustomiseSheet) {
                CustomiseSheet(
                    config = state.config,
                    onDismiss = { viewModel.setShowCustomiseSheet(false) },
                    onPreviewPalette = viewModel::updatePalette,
                    onSave = viewModel::updateGeneralSettings,
                )
            }
        }
    }
}
