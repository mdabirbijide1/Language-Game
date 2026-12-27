package com.example.features.psychology

/**
 * Independent language skill dimensions tracked separately from Adventure XP/Level.
 */
enum class SkillDimension(val label: String, val zhLabel: String) {
    VOCAB_RECOGNITION("Vocabulary", "词汇"),
    READING("Reading", "阅读"),
    LISTENING("Listening", "听力"),
    SENTENCE_CONSTRUCTION("Sentences", "造句"),
    SPEAKING("Speaking", "口语"),
    GRAMMAR("Grammar", "语法")
}

/**
 * Flow-theory scaffolding tier derived strictly from demonstrated skill performance.
 */
enum class AdaptiveTier(val label: String, val hintPolicy: String) {
    SUPPORTIVE("Supportive Pace", "Extra context hints, Pinyin, and worked examples shown."),
    BALANCED("Steady Flow", "Balanced challenge with optional hints on tap."),
    CHALLENGE("Growing Fluency", "Longer sentences and reduced English scaffolding.")
}

data class SkillMasteryState(
    val dimension: SkillDimension,
    val score: Int = 0, // 0..100 strictly from demonstrated language performance
    val totalAttempts: Int = 0,
    val successfulAttempts: Int = 0,
    val recentStruggles: Int = 0,
    val tier: AdaptiveTier = AdaptiveTier.SUPPORTIVE
) {
    val accuracyPercent: Int
        get() = if (totalAttempts == 0) 0 else ((successfulAttempts.toFloat() / totalAttempts) * 100f).toInt()
}

/**
 * Psychologically safe feedback explaining *why* rather than shaming with "Wrong!".
 */
data class ConstructiveFeedback(
    val isSuccess: Boolean,
    val headline: String,
    val explanation: String,
    val extraExampleZh: String? = null,
    val extraExamplePinyin: String? = null,
    val extraExampleEn: String? = null,
    val hintForRetry: String? = null
)

/**
 * Curiosity-driven environmental storytelling clues connecting Chinese characters to mystery lore.
 */
data class DiscoveryClue(
    val id: String,
    val locationId: String,
    val title: String,
    val chineseInscription: String,
    val pinyin: String,
    val literalMeaning: String,
    val storyMeaning: String,
    val mysteryQuestion: String,
    val memoryTagGranted: String,
    val isDiscovered: Boolean = false
)

enum class PsychologicalLoopStage(val label: String) {
    CURIOSITY("Curiosity"),
    DISCOVERY("Discovery"),
    LEARNING("Learning"),
    APPLICATION("Application"),
    ACHIEVEMENT("Achievement"),
    SATISFACTION("Satisfaction"),
    FURTHER_EXPLORATION("Further Exploration")
}

/**
 * Voluntary learner wellbeing & satisfaction snapshot (no punitive streaks, no FOMO).
 */
data class WellbeingCheckIn(
    val id: String,
    val playerId: String,
    val satisfactionRating: Int, // 1..5
    val difficultyFeeling: String, // "Too Easy", "Just Right", "Challenging", "Frustrating"
    val optionalNote: String,
    val recordedAtMillis: Long
)

object InitialMysteryClues {
    val all: List<DiscoveryClue> = listOf(
        DiscoveryClue(
            id = "clue_bridge_plaque",
            locationId = "qinghe_square",
            title = "Weathered Bridge Plaque",
            chineseInscription = "水静心明",
            pinyin = "shuǐ jìng xīn míng",
            literalMeaning = "Water still, heart clear",
            storyMeaning = "An old village proverb carved on Qinghe Bridge. Master Chen says the founder inscribed it before sealing the Lantern Scroll.",
            mysteryQuestion = "Why did the village founder leave half the scroll's characters blank?",
            memoryTagGranted = "read_bridge_inscription"
        ),
        DiscoveryClue(
            id = "clue_lantern_seal",
            locationId = "qinghe_residential",
            title = "Cracked Paper Lantern Note",
            chineseInscription = "门开待归",
            pinyin = "mén kāi dài guī",
            literalMeaning = "Gate open, awaiting return",
            storyMeaning = "Tucked behind the southern lantern post — a note left for someone who journeyed to Jade City years ago.",
            mysteryQuestion = "Who is expected to return through the Jade Gate in autumn?",
            memoryTagGranted = "found_lantern_note"
        )
    )
}
