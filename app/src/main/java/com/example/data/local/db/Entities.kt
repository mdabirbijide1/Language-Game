package com.example.data.local.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "player_profiles")
data class PlayerProfileEntity(
    @PrimaryKey val playerId: String,
    val playerName: String,
    val characterId: String,
    val level: Int = 1,
    val experience: Int = 0,
    val coins: Int = 50,
    val currentLocation: String = "Qinghe Village (清河村)",
    val createdAtMillis: Long
)

@Entity(
    tableName = "player_progress",
    foreignKeys = [
        ForeignKey(
            entity = PlayerProfileEntity::class,
            parentColumns = ["playerId"],
            childColumns = ["playerId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("playerId")]
)
data class PlayerProgressEntity(
    @PrimaryKey val playerId: String,
    val currentChapter: Int = 1,
    val unlockedLocationsCsv: String = "qinghe_square,qinghe_market,qinghe_restaurant,qinghe_residential,qinghe_training",
    val totalPlayTimeSeconds: Long = 0L,
    val questsCompletedCount: Int = 0,
    val vocabMasteredCount: Int = 0,
    val lastUpdatedMillis: Long
)

@Entity(
    tableName = "game_saves",
    foreignKeys = [
        ForeignKey(
            entity = PlayerProfileEntity::class,
            parentColumns = ["playerId"],
            childColumns = ["playerId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("playerId"), Index("savedAtMillis")]
)
data class GameSaveEntity(
    @PrimaryKey val saveId: String,
    val playerId: String,
    val slotName: String,
    val locationId: String,
    val positionX: Float,
    val positionY: Float,
    val snapshotVersion: Int = 1,
    val savedAtMillis: Long
)

@Entity(
    tableName = "vocabulary_entries",
    indices = [Index("hskLevel"), Index("chapter")]
)
data class VocabularyEntity(
    @PrimaryKey val vocabId: String,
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

@Entity(
    tableName = "learning_records",
    primaryKeys = ["playerId", "vocabId"],
    foreignKeys = [
        ForeignKey(
            entity = PlayerProfileEntity::class,
            parentColumns = ["playerId"],
            childColumns = ["playerId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = VocabularyEntity::class,
            parentColumns = ["vocabId"],
            childColumns = ["vocabId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("vocabId"), Index("nextReviewMillis")]
)
data class LearningRecordEntity(
    val playerId: String,
    val vocabId: String,
    val introduced: Boolean = false,
    val recognizesCharacter: Boolean = false,
    val remembersMeaning: Boolean = false,
    val understandsSpoken: Boolean = false,
    val canUseInSentence: Boolean = false,
    val correctAttempts: Int = 0,
    val incorrectAttempts: Int = 0,
    val easeFactor: Float = 2.5f,
    val intervalDays: Int = 0,
    val lastReviewMillis: Long = 0L,
    val nextReviewMillis: Long = 0L
)

@Entity(
    tableName = "quest_progress",
    primaryKeys = ["playerId", "questId"],
    foreignKeys = [
        ForeignKey(
            entity = PlayerProfileEntity::class,
            parentColumns = ["playerId"],
            childColumns = ["playerId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("playerId"), Index("status")]
)
data class QuestProgressEntity(
    val playerId: String,
    val questId: String,
    val title: String,
    val titleZh: String,
    val category: String,
    val status: String,
    val currentStep: Int = 0,
    val targetSteps: Int = 1,
    val updatedAtMillis: Long
)

// --- v2 Psychology & Emotional NPC Expansion Entities ---

@Entity(
    tableName = "npc_memories",
    primaryKeys = ["playerId", "npcId"],
    foreignKeys = [
        ForeignKey(
            entity = PlayerProfileEntity::class,
            parentColumns = ["playerId"],
            childColumns = ["playerId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("playerId")]
)
data class NpcMemoryEntity(
    val playerId: String,
    val npcId: String,
    val trustScore: Int = 0,
    val rememberedTagsCsv: String = "",
    val completedMomentIdsCsv: String = "",
    val lastMeaningfulInteractionMillis: Long = 0L
)

@Entity(
    tableName = "skill_mastery",
    primaryKeys = ["playerId", "dimension"],
    foreignKeys = [
        ForeignKey(
            entity = PlayerProfileEntity::class,
            parentColumns = ["playerId"],
            childColumns = ["playerId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("playerId")]
)
data class SkillMasteryEntity(
    val playerId: String,
    val dimension: String,
    val score: Int = 0,
    val totalAttempts: Int = 0,
    val successfulAttempts: Int = 0,
    val recentStruggles: Int = 0,
    val tier: String = "SUPPORTIVE"
)

@Entity(
    tableName = "discovery_clues",
    primaryKeys = ["playerId", "clueId"],
    foreignKeys = [
        ForeignKey(
            entity = PlayerProfileEntity::class,
            parentColumns = ["playerId"],
            childColumns = ["playerId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("playerId")]
)
data class DiscoveryClueEntity(
    val playerId: String,
    val clueId: String,
    val discoveredAtMillis: Long
)

@Entity(
    tableName = "wellbeing_feedback",
    foreignKeys = [
        ForeignKey(
            entity = PlayerProfileEntity::class,
            parentColumns = ["playerId"],
            childColumns = ["playerId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("playerId")]
)
data class WellbeingFeedbackEntity(
    @PrimaryKey val id: String,
    val playerId: String,
    val satisfactionRating: Int,
    val difficultyFeeling: String,
    val optionalNote: String,
    val recordedAtMillis: Long
)

// --- v3 Full RPG Systems Expansion Entities ---

@Entity(
    tableName = "inventory_items",
    primaryKeys = ["playerId", "itemId"],
    foreignKeys = [
        ForeignKey(
            entity = PlayerProfileEntity::class,
            parentColumns = ["playerId"],
            childColumns = ["playerId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("playerId")]
)
data class InventoryItemEntity(
    val playerId: String,
    val itemId: String,
    val quantity: Int,
    val updatedAtMillis: Long
)

@Entity(
    tableName = "shop_transactions",
    foreignKeys = [
        ForeignKey(
            entity = PlayerProfileEntity::class,
            parentColumns = ["playerId"],
            childColumns = ["playerId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("playerId")]
)
data class ShopTransactionEntity(
    @PrimaryKey val transactionId: String,
    val playerId: String,
    val itemId: String,
    val quantity: Int,
    val coinsSpent: Int,
    val createdAtMillis: Long
)

@Entity(
    tableName = "character_writing_progress",
    primaryKeys = ["playerId", "hanzi"],
    foreignKeys = [
        ForeignKey(
            entity = PlayerProfileEntity::class,
            parentColumns = ["playerId"],
            childColumns = ["playerId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("playerId")]
)
data class CharacterWritingEntity(
    val playerId: String,
    val hanzi: String,
    val strokePracticeCount: Int,
    val bestAccuracyPercent: Int,
    val mastered: Boolean,
    val lastPracticedMillis: Long
)

@Entity(
    tableName = "grammar_lesson_progress",
    primaryKeys = ["playerId", "lessonId"],
    foreignKeys = [
        ForeignKey(
            entity = PlayerProfileEntity::class,
            parentColumns = ["playerId"],
            childColumns = ["playerId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("playerId")]
)
data class GrammarLessonProgressEntity(
    val playerId: String,
    val lessonId: String,
    val completed: Boolean,
    val practiceAttempts: Int,
    val completedAtMillis: Long
)

@Entity(
    tableName = "dialogue_history",
    primaryKeys = ["playerId", "treeId"],
    foreignKeys = [
        ForeignKey(
            entity = PlayerProfileEntity::class,
            parentColumns = ["playerId"],
            childColumns = ["playerId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("playerId")]
)
data class DialogueHistoryEntity(
    val playerId: String,
    val treeId: String,
    val currentNodeId: String,
    val completed: Boolean,
    val updatedAtMillis: Long
)

@Entity(
    tableName = "world_state",
    foreignKeys = [
        ForeignKey(
            entity = PlayerProfileEntity::class,
            parentColumns = ["playerId"],
            childColumns = ["playerId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("playerId")]
)
data class WorldStateEntity(
    @PrimaryKey val playerId: String,
    val currentLocationId: String,
    val playerX: Int,
    val playerY: Int,
    val unlockedLocationsCsv: String,
    val collectedObjectIdsCsv: String,
    val updatedAtMillis: Long
)

@Entity(
    tableName = "achievements",
    primaryKeys = ["playerId", "achievementId"],
    foreignKeys = [
        ForeignKey(
            entity = PlayerProfileEntity::class,
            parentColumns = ["playerId"],
            childColumns = ["playerId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("playerId")]
)
data class AchievementEntity(
    val playerId: String,
    val achievementId: String,
    val unlockedAtMillis: Long
)


