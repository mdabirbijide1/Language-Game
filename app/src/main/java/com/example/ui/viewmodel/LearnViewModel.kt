package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.events.GameDomainEvent
import com.example.data.repository.PsychologyRepository
import com.example.features.audio.AndroidAudioController
import com.example.features.audio.AudioStatus
import com.example.features.audio.MandarinSpeechHelper
import com.example.features.audio.SpeechRecognitionUiState
import com.example.features.inventory.EconomyRepository
import com.example.features.language.LiteracyRepository
import com.example.features.language.VocabularyItem
import com.example.features.learning.LearningRecord
import com.example.features.learning.LearningRepository
import com.example.features.learning.ReviewQuality
import com.example.features.learning.SpacedRepetitionEngine
import com.example.features.psychology.SkillDimension
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * Focused ViewModel for Mandarin learning modes: SM-2 review, Listening, Speaking,
 * Reading, Character Writing Canvas, Grammar, and Audio/Speech integration.
 */
class LearnViewModel(
    private val learningRepository: LearningRepository,
    private val literacyRepository: LiteracyRepository,
    private val psychologyRepository: PsychologyRepository,
    private val economyRepository: EconomyRepository,
    private val sm2Engine: SpacedRepetitionEngine,
    private val audioController: AndroidAudioController,
    private val speechHelper: MandarinSpeechHelper
) : ViewModel() {

    val audioStatus: StateFlow<AudioStatus> = audioController.status
    val speechState: StateFlow<SpeechRecognitionUiState> = speechHelper.state

    fun speak(textZh: String, slow: Boolean = false) {
        audioController.speakMandarin(textZh, slow = slow)
    }

    fun replayLast(slow: Boolean = false) {
        audioController.replayLast(slow = slow)
    }

    fun startSpeechPractice(expectedPhraseZh: String) {
        speechHelper.startListening(expectedPhraseZh)
    }

    fun stopSpeechPractice() {
        speechHelper.stopListening()
    }

    fun resetSpeechState() {
        speechHelper.reset()
    }

    fun reviewVocab(
        playerId: String,
        vocab: VocabularyItem,
        existingRecord: LearningRecord?,
        quality: ReviewQuality,
        skillDimension: SkillDimension = SkillDimension.VOCAB_RECOGNITION,
        onEvent: (GameDomainEvent) -> Unit
    ) {
        val base = existingRecord ?: LearningRecord(
            vocabId = vocab.vocabId,
            playerId = playerId,
            introduced = true,
            recognizesCharacter = false,
            remembersMeaning = false,
            understandsSpoken = false,
            canUseInSentence = false,
            correctAttempts = 0,
            incorrectAttempts = 0,
            easeFactor = SpacedRepetitionEngine.DEFAULT_EASE_FACTOR,
            intervalDays = 0,
            lastReviewMillis = 0L,
            nextReviewMillis = 0L
        )
        val updated = sm2Engine.applyReview(base, quality)
        val succeeded = quality.score >= 3
        audioController.playSfx(positive = succeeded)
        viewModelScope.launch {
            learningRepository.upsertRecord(
                if (skillDimension == SkillDimension.LISTENING && succeeded) {
                    updated.copy(understandsSpoken = true)
                } else {
                    updated
                }
            )
            psychologyRepository.recordSkillAttempt(playerId, skillDimension, succeeded, quality == ReviewQuality.EASY)
            if (succeeded && skillDimension == SkillDimension.LISTENING) {
                onEvent(GameDomainEvent.ListeningPassed(vocab.vocabId))
            }
            onEvent(GameDomainEvent.VocabPracticed(vocab.vocabId, skillDimension.name, succeeded))
        }
    }

    fun recordSpeakingPractice(
        playerId: String,
        phraseZh: String,
        matched: Boolean,
        onEvent: (GameDomainEvent) -> Unit
    ) {
        audioController.playSfx(positive = matched)
        viewModelScope.launch {
            psychologyRepository.recordSkillAttempt(playerId, SkillDimension.SPEAKING, matched, matched)
            onEvent(GameDomainEvent.SpeakingAttempted(phraseZh, matched))
        }
    }

    fun recordReadingResult(
        playerId: String,
        passageId: String,
        succeeded: Boolean,
        onEvent: (GameDomainEvent) -> Unit
    ) {
        audioController.playSfx(positive = succeeded)
        viewModelScope.launch {
            psychologyRepository.recordSkillAttempt(playerId, SkillDimension.READING, succeeded, succeeded)
            if (succeeded) {
                onEvent(GameDomainEvent.ReadingPassed(passageId))
            }
        }
    }

    fun recordWritingPractice(
        playerId: String,
        hanzi: String,
        accuracyPercent: Int,
        onEvent: (GameDomainEvent) -> Unit
    ) {
        audioController.playSfx(positive = accuracyPercent >= 50)
        viewModelScope.launch {
            literacyRepository.recordWritingPractice(playerId, hanzi, accuracyPercent)
            psychologyRepository.recordSkillAttempt(playerId, SkillDimension.VOCAB_RECOGNITION, accuracyPercent >= 50, accuracyPercent >= 75)
            economyRepository.unlockAchievement(playerId, "ach_first_writing")
            onEvent(GameDomainEvent.CharacterWritten(hanzi, accuracyPercent))
        }
    }

    fun recordGrammarLesson(
        playerId: String,
        lessonId: String,
        succeeded: Boolean,
        onEvent: (GameDomainEvent) -> Unit
    ) {
        audioController.playSfx(positive = succeeded)
        viewModelScope.launch {
            if (succeeded) {
                literacyRepository.recordGrammarCompletion(playerId, lessonId, true)
                onEvent(GameDomainEvent.GrammarCompleted(lessonId))
            }
            psychologyRepository.recordSkillAttempt(playerId, SkillDimension.GRAMMAR, succeeded, succeeded)
        }
    }

    override fun onCleared() {
        super.onCleared()
        speechHelper.stopListening()
    }
}
