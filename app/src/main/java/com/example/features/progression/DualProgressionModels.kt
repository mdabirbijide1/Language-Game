package com.example.features.progression

import com.example.features.psychology.SkillDimension
import com.example.features.psychology.SkillMasteryState

/**
 * Dual Progression System separating Adventure RPG progress from genuine Language Mastery.
 * Adventure XP must NEVER be interpreted as evidence of Mandarin proficiency.
 */
data class AdventureProgressionSnapshot(
    val level: Int,
    val adventureXp: Int,
    val coins: Int,
    val currentChapter: Int,
    val questsCompleted: Int,
    val cluesDiscovered: Int,
    val trustedNpcCount: Int
)

data class LanguageProgressionSnapshot(
    val vocabIntroduced: Int,
    val vocabMastered: Int,
    val totalVocabSeeded: Int,
    val skills: Map<SkillDimension, SkillMasteryState>
) {
    val averageDemonstratedMastery: Int
        get() = if (skills.isEmpty()) 0 else skills.values.sumOf { it.score } / skills.size
}
