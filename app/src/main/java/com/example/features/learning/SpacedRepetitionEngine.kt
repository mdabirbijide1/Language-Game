package com.example.features.learning

import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Deterministic SM-2 spaced repetition engine.
 * - Uses easeFactor, intervalDays, lastReviewMillis, and nextReviewMillis.
 * - Re-queues missed items immediately (nextReviewMillis = now) instead of pushing them out.
 * - Never loses mastery state on a single slip; gently shrinks interval and easeFactor.
 */
enum class ReviewQuality(val score: Int, val label: String) {
    AGAIN(1, "Again"),
    HARD(3, "Hard"),
    GOOD(4, "Good"),
    EASY(5, "Easy")
}

class SpacedRepetitionEngine {
    companion object {
        const val DAY_MILLIS = 86_400_000L
        const val MIN_EASE_FACTOR = 1.3f
        const val DEFAULT_EASE_FACTOR = 2.5f
    }

    fun applyReview(
        record: LearningRecord,
        quality: ReviewQuality,
        nowMillis: Long = System.currentTimeMillis()
    ): LearningRecord {
        val q = quality.score
        val isSuccess = q >= 3

        val nextCorrect = record.correctAttempts + if (isSuccess) 1 else 0
        val nextIncorrect = record.incorrectAttempts + if (isSuccess) 0 else 1

        // Standard SM-2 easeFactor update
        val efDelta = 0.1f - (5 - q) * (0.08f + (5 - q) * 0.02f)
        val nextEase = (record.easeFactor.takeIf { it > 0f } ?: DEFAULT_EASE_FACTOR)
            .plus(efDelta)
            .coerceAtLeast(MIN_EASE_FACTOR)

        val nextIntervalDays: Int
        val nextReviewMillis: Long

        if (!isSuccess) {
            // Immediate re-queue for missed words
            nextIntervalDays = 0
            nextReviewMillis = nowMillis
        } else {
            val prevInterval = record.intervalDays.coerceAtLeast(0)
            nextIntervalDays = when {
                prevInterval == 0 -> if (quality == ReviewQuality.EASY) 4 else 1
                prevInterval == 1 -> if (quality == ReviewQuality.HARD) 2 else if (quality == ReviewQuality.EASY) 7 else 6
                else -> {
                    val multiplier = when (quality) {
                        ReviewQuality.HARD -> 1.2f
                        ReviewQuality.GOOD -> nextEase
                        ReviewQuality.EASY -> nextEase * 1.25f
                        ReviewQuality.AGAIN -> 1f
                    }
                    max(prevInterval + 1, (prevInterval * multiplier).roundToInt())
                }
            }
            nextReviewMillis = nowMillis + (nextIntervalDays.toLong() * DAY_MILLIS)
        }

        return record.copy(
            introduced = true,
            remembersMeaning = isSuccess || record.remembersMeaning,
            recognizesCharacter = isSuccess && quality.score >= 4 || record.recognizesCharacter,
            correctAttempts = nextCorrect,
            incorrectAttempts = nextIncorrect,
            easeFactor = nextEase,
            intervalDays = nextIntervalDays,
            lastReviewMillis = nowMillis,
            nextReviewMillis = nextReviewMillis
        )
    }

    /**
     * Due-review priority:
     * 1. Previously missed words with intervalDays == 0 (always first)
     * 2. Overdue words ordered by earliest nextReviewMillis
     * 3. Newly introduced unreviewed words
     */
    fun getDueRecords(
        records: List<LearningRecord>,
        nowMillis: Long = System.currentTimeMillis()
    ): List<LearningRecord> {
        return records
            .filter { it.introduced && it.nextReviewMillis <= nowMillis }
            .sortedWith(
                compareBy<LearningRecord>(
                    { if (it.incorrectAttempts > 0 && it.intervalDays == 0) 0 else if (it.nextReviewMillis < nowMillis) 1 else 2 },
                    { it.nextReviewMillis },
                    { -it.incorrectAttempts }
                )
            )
    }

    fun isMastered(record: LearningRecord): Boolean {
        return record.introduced &&
            record.intervalDays >= 6 &&
            record.correctAttempts >= 2 &&
            record.recognizesCharacter &&
            record.remembersMeaning
    }

    fun summarize(
        records: List<LearningRecord>,
        nowMillis: Long = System.currentTimeMillis()
    ): LearningSummary {
        val introduced = records.count { it.introduced }
        val mastered = records.count { isMastered(it) }
        val due = getDueRecords(records, nowMillis).size
        val totalAttempts = records.sumOf { it.correctAttempts + it.incorrectAttempts }
        val totalCorrect = records.sumOf { it.correctAttempts }
        val accuracy = if (totalAttempts == 0) 0 else ((totalCorrect.toFloat() / totalAttempts) * 100f).roundToInt()
        return LearningSummary(
            totalIntroduced = introduced,
            totalMastered = mastered,
            dueForReview = due,
            accuracyPercent = accuracy
        )
    }
}
