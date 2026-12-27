package com.example.features.language

import kotlinx.coroutines.flow.Flow

data class VocabularyItem(
    val vocabId: String,
    val simplified: String,
    val pinyin: String,
    val english: String,
    val hskLevel: Int,
    val category: String,
    val chapter: Int,
    val exampleSentenceZh: String,
    val exampleSentencePinyin: String,
    val exampleSentenceEn: String
)

data class HskLevelSummary(
    val hskLevel: Int,
    val totalWords: Int,
    val learnedWords: Int
)

interface VocabularyRepository {
    fun observeAllVocabulary(): Flow<List<VocabularyItem>>
    fun observeVocabularyCount(): Flow<Int>
    suspend fun seedInitialVocabularyIfEmpty()
}

object InitialVocabularySeed {
    val entries: List<VocabularyItem>
        get() = CurriculumVocabulary.entries
}
