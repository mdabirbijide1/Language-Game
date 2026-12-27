package com.example.features.psychology

/**
 * Pure Flow-theory adaptive difficulty engine.
 * Adjusts scaffolding strictly from demonstrated performance in each language skill dimension.
 * Never punishes slow learning and never treats Adventure XP as language mastery.
 */
class AdaptiveDifficultyEngine {

    fun updateSkill(
        current: SkillMasteryState,
        demonstratedSuccess: Boolean,
        independentUsage: Boolean = false
    ): SkillMasteryState {
        val nextAttempts = current.totalAttempts + 1
        val nextSuccesses = current.successfulAttempts + if (demonstratedSuccess) 1 else 0
        val nextStruggles = if (demonstratedSuccess) {
            (current.recentStruggles - 1).coerceAtLeast(0)
        } else {
            current.recentStruggles + 1
        }

        // Gentle score adjustment: never wipes progress harshly on a single mistake.
        val delta = when {
            demonstratedSuccess && independentUsage -> 12
            demonstratedSuccess -> 8
            else -> -2
        }
        val nextScore = (current.score + delta).coerceIn(0, 100)

        val nextTier = when {
            nextStruggles >= 2 || nextScore < 35 -> AdaptiveTier.SUPPORTIVE
            nextScore >= 70 && nextStruggles == 0 -> AdaptiveTier.CHALLENGE
            else -> AdaptiveTier.BALANCED
        }

        return current.copy(
            score = nextScore,
            totalAttempts = nextAttempts,
            successfulAttempts = nextSuccesses,
            recentStruggles = nextStruggles,
            tier = nextTier
        )
    }

    fun buildConstructiveFeedback(
        dimension: SkillDimension,
        succeeded: Boolean,
        targetPhraseZh: String,
        targetPinyin: String,
        targetMeaning: String,
        customCoaching: String
    ): ConstructiveFeedback {
        return if (succeeded) {
            ConstructiveFeedback(
                isSuccess = true,
                headline = "Meaningful progress in ${dimension.label}!",
                explanation = customCoaching,
                extraExampleZh = targetPhraseZh,
                extraExamplePinyin = targetPinyin,
                extraExampleEn = targetMeaning
            )
        } else {
            ConstructiveFeedback(
                isSuccess = false,
                headline = "Good try — let's look closer together",
                explanation = customCoaching,
                extraExampleZh = targetPhraseZh,
                extraExamplePinyin = targetPinyin,
                extraExampleEn = targetMeaning,
                hintForRetry = "Take your time. There is no penalty — tap to review the tone or meaning and try again whenever you feel ready."
            )
        }
    }

    fun recommendBreakMessage(sessionActionsCount: Int): String? {
        return if (sessionActionsCount >= 12) {
            "You've explored deeply this session. This is a natural stopping point whenever you'd like to rest — your progress is safely saved."
        } else {
            null
        }
    }
}
