package com.example.features.language

import kotlinx.coroutines.flow.Flow

data class CharacterWritingProgress(
    val playerId: String,
    val hanzi: String,
    val strokePracticeCount: Int,
    val bestAccuracyPercent: Int,
    val mastered: Boolean,
    val lastPracticedMillis: Long
)

data class GrammarLessonProgress(
    val playerId: String,
    val lessonId: String,
    val completed: Boolean,
    val practiceAttempts: Int,
    val completedAtMillis: Long
)

interface LiteracyRepository {
    fun observeWritingProgress(playerId: String): Flow<List<CharacterWritingProgress>>
    suspend fun recordWritingPractice(playerId: String, hanzi: String, accuracyPercent: Int): CharacterWritingProgress
    fun observeGrammarProgress(playerId: String): Flow<List<GrammarLessonProgress>>
    suspend fun recordGrammarCompletion(playerId: String, lessonId: String, completed: Boolean): GrammarLessonProgress
}
