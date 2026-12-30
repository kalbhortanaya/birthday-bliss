package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.MusicBoxPlayer
import com.example.data.BirthdayChapter
import com.example.data.BirthdayConfig
import com.example.data.BirthdayRepository
import com.example.data.MemoryItem
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BirthdayUiState(
    val config: BirthdayConfig = BirthdayConfig(),
    val currentChapter: BirthdayChapter = BirthdayChapter.GIFT,
    val isGiftOpened: Boolean = false,
    val giftBurstId: Int = 0,
    val litCandles: Set<Int> = setOf(0, 1, 2, 3, 4),
    val hasMadeWish: Boolean = false,
    val cakeBurstId: Int = 0,
    val poppedBalloons: Set<Int> = emptySet(),
    val lastRevealedBalloon: Int? = null,
    val isEnvelopeOpen: Boolean = false,
    val typedCharCount: Int = 0,
    val typingReplayToken: Int = 0,
    val isMusicOn: Boolean = false,
    val showCustomiseSheet: Boolean = false,
    val showLetterEditor: Boolean = false,
    val selectedMemoryId: String? = null,
    val isLoaded: Boolean = false,
)

class BirthdayViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = BirthdayRepository(application.applicationContext)
    private val musicPlayer = MusicBoxPlayer()

    private val _uiState = MutableStateFlow(BirthdayUiState())
    val uiState: StateFlow<BirthdayUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val saved = repository.loadConfig()
            _uiState.update { it.copy(config = saved, isLoaded = true) }
        }
    }

    fun navigateTo(chapter: BirthdayChapter) {
        _uiState.update { it.copy(currentChapter = chapter) }
    }

    fun nextChapter() {
        val all = BirthdayChapter.entries
        val nextIndex = (_uiState.value.currentChapter.ordinal + 1).coerceAtMost(all.lastIndex)
        _uiState.update { it.copy(currentChapter = all[nextIndex]) }
    }

    fun previousChapter() {
        val all = BirthdayChapter.entries
        val prevIndex = (_uiState.value.currentChapter.ordinal - 1).coerceAtLeast(0)
        _uiState.update { it.copy(currentChapter = all[prevIndex]) }
    }

    fun openGift() {
        if (_uiState.value.isGiftOpened) {
            nextChapter()
            return
        }
        _uiState.update {
            it.copy(
                isGiftOpened = true,
                giftBurstId = it.giftBurstId + 1,
            )
        }
        viewModelScope.launch {
            delay(1850)
            if (_uiState.value.currentChapter == BirthdayChapter.GIFT && _uiState.value.isGiftOpened) {
                _uiState.update { it.copy(currentChapter = BirthdayChapter.ANNOUNCEMENT) }
            }
        }
    }

    fun blowOutCandle(index: Int) {
        _uiState.update { state ->
            val updated = state.litCandles - index
            val wishedNow = updated.isEmpty() && !state.hasMadeWish
            state.copy(
                litCandles = updated,
                hasMadeWish = state.hasMadeWish || updated.isEmpty(),
                cakeBurstId = if (wishedNow) state.cakeBurstId + 1 else state.cakeBurstId,
            )
        }
    }

    fun makeWishBlowAll() {
        if (_uiState.value.litCandles.isEmpty()) return
        _uiState.update {
            it.copy(
                litCandles = emptySet(),
                hasMadeWish = true,
                cakeBurstId = it.cakeBurstId + 1,
            )
        }
    }

    fun relightCandles() {
        _uiState.update {
            it.copy(
                litCandles = setOf(0, 1, 2, 3, 4),
                hasMadeWish = false,
            )
        }
    }

    fun popBalloon(index: Int) {
        _uiState.update { state ->
            state.copy(
                poppedBalloons = state.poppedBalloons + index,
                lastRevealedBalloon = index,
            )
        }
    }

    fun dismissBalloonMessage() {
        _uiState.update { it.copy(lastRevealedBalloon = null) }
    }

    fun resetBalloons() {
        _uiState.update { it.copy(poppedBalloons = emptySet(), lastRevealedBalloon = null) }
    }

    fun openEnvelope() {
        if (_uiState.value.isEnvelopeOpen) return
        _uiState.update {
            it.copy(
                isEnvelopeOpen = true,
                typingReplayToken = it.typingReplayToken + 1,
            )
        }
    }

    fun replayTyping() {
        _uiState.update { it.copy(typingReplayToken = it.typingReplayToken + 1) }
    }

    fun toggleMusic() {
        val next = !_uiState.value.isMusicOn
        _uiState.update { it.copy(isMusicOn = next) }
        if (next) musicPlayer.start() else musicPlayer.stop()
    }

    fun onHostPause() {
        if (_uiState.value.isMusicOn) musicPlayer.stop()
    }

    fun onHostResume() {
        if (_uiState.value.isMusicOn) musicPlayer.start()
    }

    fun setShowCustomiseSheet(visible: Boolean) {
        _uiState.update { it.copy(showCustomiseSheet = visible) }
    }

    fun setShowLetterEditor(visible: Boolean) {
        _uiState.update { it.copy(showLetterEditor = visible) }
    }

    fun selectMemory(id: String?) {
        _uiState.update { it.copy(selectedMemoryId = id) }
    }

    fun updatePalette(paletteId: String) {
        updateConfig { it.copy(paletteId = paletteId) }
    }

    fun updateGeneralSettings(
        recipientName: String,
        senderSignOff: String,
        greetingNote: String,
        paletteId: String,
        letterBody: String,
        balloonMessages: List<String>,
    ) {
        val cleanedName = recipientName.trim().ifEmpty { "Hritik" }
        val cleanedSign = senderSignOff.trim().ifEmpty { "With all my heart" }
        val cleanedGreeting = greetingNote.trim().ifEmpty { BirthdayConfig().greetingNote }
        val cleanedLetter = letterBody.trim().ifEmpty { BirthdayConfig.defaultLetterBody }
        val cleanedBalloons = List(6) { idx ->
            balloonMessages.getOrNull(idx)?.trim().takeUnless { it.isNullOrEmpty() }
                ?: BirthdayConfig.defaultBalloonMessages[idx]
        }
        updateConfig {
            it.copy(
                recipientName = cleanedName,
                senderSignOff = cleanedSign,
                greetingNote = cleanedGreeting,
                paletteId = paletteId,
                letterBody = cleanedLetter,
                balloonMessages = cleanedBalloons,
            )
        }
        _uiState.update { it.copy(typingReplayToken = it.typingReplayToken + 1) }
    }

    fun updateLetter(letterBody: String, senderSignOff: String) {
        val cleanedLetter = letterBody.trim().ifEmpty { BirthdayConfig.defaultLetterBody }
        val cleanedSign = senderSignOff.trim().ifEmpty { "With all my heart" }
        updateConfig { it.copy(letterBody = cleanedLetter, senderSignOff = cleanedSign) }
        _uiState.update { it.copy(showLetterEditor = false, typingReplayToken = it.typingReplayToken + 1) }
    }

    fun addPhotoMemory(uri: Uri, caption: String, dateLabel: String) {
        viewModelScope.launch {
            val savedPath = repository.importPhotoToInternalStorage(uri) ?: return@launch
            val tiltOptions = listOf(-2.6f, 2.2f, -1.8f, 2.9f, -1.2f, 1.7f)
            val tilt = tiltOptions[_uiState.value.config.memories.size % tiltOptions.size]
            val item = MemoryItem(
                caption = caption.trim().ifEmpty { "A moment worth keeping" },
                dateLabel = dateLabel.trim().ifEmpty { "Special Day" },
                localPath = savedPath,
                rotationDeg = tilt,
            )
            updateConfig { it.copy(memories = it.memories + item) }
        }
    }

    fun updateMemoryDetails(id: String, caption: String, dateLabel: String) {
        updateConfig { cfg ->
            cfg.copy(
                memories = cfg.memories.map { mem ->
                    if (mem.id == id) {
                        mem.copy(
                            caption = caption.trim().ifEmpty { mem.caption },
                            dateLabel = dateLabel.trim().ifEmpty { mem.dateLabel },
                        )
                    } else mem
                }
            )
        }
    }

    fun deleteMemory(id: String) {
        val target = _uiState.value.config.memories.firstOrNull { it.id == id }
        _uiState.update { it.copy(selectedMemoryId = null) }
        updateConfig { cfg -> cfg.copy(memories = cfg.memories.filterNot { it.id == id }) }
        viewModelScope.launch {
            repository.deleteLocalPhoto(target?.localPath)
        }
    }

    fun replayExperience() {
        _uiState.update {
            it.copy(
                currentChapter = BirthdayChapter.GIFT,
                isGiftOpened = false,
                litCandles = setOf(0, 1, 2, 3, 4),
                hasMadeWish = false,
                poppedBalloons = emptySet(),
                lastRevealedBalloon = null,
                isEnvelopeOpen = false,
                selectedMemoryId = null,
            )
        }
    }

    private fun updateConfig(transform: (BirthdayConfig) -> BirthdayConfig) {
        val updated = transform(_uiState.value.config)
        _uiState.update { it.copy(config = updated) }
        viewModelScope.launch {
            repository.saveConfig(updated)
        }
    }

    override fun onCleared() {
        musicPlayer.stop()
        super.onCleared()
    }
}
