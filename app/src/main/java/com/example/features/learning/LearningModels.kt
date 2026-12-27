package com.example.features.learning

import kotlinx.coroutines.flow.Flow

data class LearningRecord(
    val vocabId: String,
    val playerId: String,
    val introduced: Boolean,
    val recognizesCharacter: Boolean,
    val remembersMeaning: Boolean,
    val understandsSpoken: Boolean,
    val canUseInSentence: Boolean,
    val correctAttempts: Int,
    val incorrectAttempts: Int,
    val easeFactor: Float,
    val intervalDays: Int,
    val lastReviewMillis: Long,
    val nextReviewMillis: Long
)

data class LearningSummary(
    val totalIntroduced: Int = 0,
    val totalMastered: Int = 0,
    val dueForReview: Int = 0,
    val accuracyPercent: Int = 0
)

interface LearningRepository {
    fun observeRecords(playerId: String): Flow<List<LearningRecord>>
    suspend fun upsertRecord(record: LearningRecord)
    suspend fun seedStarterRecords(playerId: String)
}
