package com.example.ui.viewmodel

import com.example.core.model.GameSettings
import com.example.features.inventory.OwnedInventoryItem
import com.example.features.inventory.ShopTransactionRecord
import com.example.features.language.CharacterWritingProgress
import com.example.features.language.GrammarLessonProgress
import com.example.features.language.HskLevelSummary
import com.example.features.language.VocabularyItem
import com.example.features.learning.LearningRecord
import com.example.features.learning.LearningSummary
import com.example.features.npc.NpcMemoryState
import com.example.features.player.PlayerProfile
import com.example.features.progression.GameSave
import com.example.features.progression.PlayerProgress
import com.example.features.psychology.ConstructiveFeedback
import com.example.features.psychology.SkillDimension
import com.example.features.psychology.SkillMasteryState
import com.example.features.psychology.WellbeingCheckIn
import com.example.features.quests.QuestProgress
import com.example.features.world.DialogueHistoryRecord
import com.example.features.world.PersistentWorldState

sealed class AppRoute {
    data object MainMenu : AppRoute()
    data object NewGame : AppRoute()
    data object GameHub : AppRoute()
    data object NpcJournal : AppRoute()
    data class Shop(val shopId: String) : AppRoute()
    data object Settings : AppRoute()
    data object LanguageProgress : AppRoute()
    data object Credits : AppRoute()

    companion object {
        // Legacy alias for any existing references
        val GameFoundation: AppRoute get() = GameHub
    }
}

enum class GameplayTab(val label: String, val zhLabel: String) {
    EXPLORE("Explore", "探索"),
    QUESTS("Quests", "任务"),
    LEARN("Learn", "学习"),
    INVENTORY("Inventory", "背包"),
    CHARACTER("Character", "角色")
}

enum class LearnSubMode(val label: String, val zhLabel: String) {
    VOCAB("Vocab", "生词"),
    REVIEW("SM-2 Review", "复习"),
    LISTENING("Listening", "听力"),
    SPEAKING("Speaking", "口语"),
    READING("Reading", "阅读"),
    WRITING("Writing", "写字"),
    GRAMMAR("Grammar", "语法"),
    PINYIN("Pinyin & Tones", "拼音声调")
}

data class FoundationUiState(
    val isReady: Boolean = false,
    val currentRoute: AppRoute = AppRoute.MainMenu,
    val activeTab: GameplayTab = GameplayTab.EXPLORE,
    val learnSubMode: LearnSubMode = LearnSubMode.VOCAB,
    val hasSavedGame: Boolean = false,
    val allProfiles: List<PlayerProfile> = emptyList(),
    val activeProfile: PlayerProfile? = null,
    val latestSave: GameSave? = null,
    val progress: PlayerProgress? = null,
    val worldState: PersistentWorldState? = null,
    val settings: GameSettings = GameSettings(),
    val vocabulary: List<VocabularyItem> = emptyList(),
    val vocabularyCount: Int = 0,
    val learningRecords: List<LearningRecord> = emptyList(),
    val learningSummary: LearningSummary = LearningSummary(),
    val hskSummaries: List<HskLevelSummary> = emptyList(),
    val quests: List<QuestProgress> = emptyList(),
    val npcMemories: List<NpcMemoryState> = emptyList(),
    val dialogueHistory: List<DialogueHistoryRecord> = emptyList(),
    val skills: Map<SkillDimension, SkillMasteryState> = emptyMap(),
    val discoveredClueIds: Set<String> = emptySet(),
    val wellbeingCheckIns: List<WellbeingCheckIn> = emptyList(),
    val inventory: List<OwnedInventoryItem> = emptyList(),
    val shopTransactions: List<ShopTransactionRecord> = emptyList(),
    val unlockedAchievementIds: Set<String> = emptySet(),
    val writingProgress: List<CharacterWritingProgress> = emptyList(),
    val grammarProgress: List<GrammarLessonProgress> = emptyList(),
    val activeDialogueNpcId: String? = null,
    val activeDialogueNodeId: String? = null,
    val activeConstructiveFeedback: ConstructiveFeedback? = null,
    val sessionActionsCount: Int = 0,
    val breakReminderMessage: String? = null,
    val feedbackMessage: String? = null
) {
    val activeAreaId: String get() = worldState?.currentLocationId ?: "qinghe_square"
    val playerX: Int get() = worldState?.playerX ?: 4
    val playerY: Int get() = worldState?.playerY ?: 4

    /**
     * Average of the 4 core language skills (Listening, Speaking, Reading, Writing/Vocabulary)
     * strictly independent of Adventure XP/Level.
     */
    val languageMasteryPercent: Int
        get() {
            val core = listOf(
                skills[SkillDimension.LISTENING]?.score ?: 0,
                skills[SkillDimension.SPEAKING]?.score ?: 0,
                skills[SkillDimension.READING]?.score ?: 0,
                skills[SkillDimension.VOCAB_RECOGNITION]?.score ?: 0
            )
            return core.average().toInt()
        }
}
