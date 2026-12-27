package com.example.features.progression

/**
 * Documented Adventure XP level-up formula (strictly separate from Language Mastery).
 * Level 1 -> 2: 100 XP
 * Level 2 -> 3: 150 XP
 * Level N -> N+1: 50 + (N * 50) XP
 */
object AdventureLevelFormula {
    fun xpRequiredForNextLevel(level: Int): Int = 50 + (level.coerceAtLeast(1) * 50)

    fun totalXpForLevel(targetLevel: Int): Int {
        var total = 0
        for (lv in 1 until targetLevel.coerceAtLeast(1)) {
            total += xpRequiredForNextLevel(lv)
        }
        return total
    }

    fun computeLevelFromTotalXp(totalXp: Int): Int {
        val safeXp = totalXp.coerceAtLeast(0)
        var level = 1
        var remaining = safeXp
        while (remaining >= xpRequiredForNextLevel(level)) {
            remaining -= xpRequiredForNextLevel(level)
            level++
        }
        return level
    }

    fun xpIntoCurrentLevel(totalXp: Int): Int {
        val safeXp = totalXp.coerceAtLeast(0)
        var level = 1
        var remaining = safeXp
        while (remaining >= xpRequiredForNextLevel(level)) {
            remaining -= xpRequiredForNextLevel(level)
            level++
        }
        return remaining
    }

    fun progressFraction(totalXp: Int): Float {
        val level = computeLevelFromTotalXp(totalXp)
        val into = xpIntoCurrentLevel(totalXp)
        val needed = xpRequiredForNextLevel(level).coerceAtLeast(1)
        return (into.toFloat() / needed.toFloat()).coerceIn(0f, 1f)
    }
}

enum class AchievementCategory(val label: String) {
    ADVENTURE("Adventure"),
    LANGUAGE("Mandarin"),
    RELATIONSHIP("Friendship"),
    EXPLORATION("Discovery")
}

data class AchievementDefinition(
    val id: String,
    val title: String,
    val zhTitle: String,
    val description: String,
    val category: AchievementCategory,
    val glyph: String
)

object AchievementCatalog {
    val all: List<AchievementDefinition> = listOf(
        AchievementDefinition("ach_first_step", "First Steps in Qinghe", "初入清河", "Complete your first conversation quest in Qinghe Village.", AchievementCategory.ADVENTURE, "行"),
        AchievementDefinition("ach_first_purchase", "Polite Shopper", "礼貌买物", "Purchase an item at the Market or Noodle House.", AchievementCategory.ADVENTURE, "币"),
        AchievementDefinition("ach_vocab_10", "Growing Notebook", "词海初航", "Introduce and practice 10 Mandarin words.", AchievementCategory.LANGUAGE, "词"),
        AchievementDefinition("ach_vocab_25", "Village Speaker", "初露锋芒", "Practice 25 Mandarin words across everyday topics.", AchievementCategory.LANGUAGE, "言"),
        AchievementDefinition("ach_first_writing", "Ink & Paper", "初试笔锋", "Complete your first Hanzi writing practice on the canvas.", AchievementCategory.LANGUAGE, "写"),
        AchievementDefinition("ach_grammar_3", "Sentence Weaver", "句法入门", "Complete 3 structured Mandarin grammar lessons.", AchievementCategory.LANGUAGE, "文"),
        AchievementDefinition("ach_friend_lin_xia", "A Bridge of Trust", "知心之友", "Reach Friend tier or higher with Lin Xia (林夏).", AchievementCategory.RELATIONSHIP, "友"),
        AchievementDefinition("ach_clue_hunter", "Keeper of Inscriptions", "铭文探秘", "Discover 2 environmental inscriptions around Qinghe Village.", AchievementCategory.EXPLORATION, "铭"),
        AchievementDefinition("ach_lantern_token", "Road to the Lantern Market", "集市启程", "Earn the Lantern Market Token to prepare for Chapter 2.", AchievementCategory.EXPLORATION, "灯")
    )
}
