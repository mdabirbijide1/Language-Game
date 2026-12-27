package com.example.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface PlayerDao {
    @Query("SELECT * FROM player_profiles ORDER BY createdAtMillis DESC LIMIT 1")
    fun observeActiveProfile(): Flow<PlayerProfileEntity?>

    @Query("SELECT * FROM player_profiles ORDER BY createdAtMillis DESC LIMIT 1")
    suspend fun getActiveProfileOnce(): PlayerProfileEntity?

    /**
     * Uses @Upsert (SQLite INSERT ... ON CONFLICT DO UPDATE) rather than REPLACE
     * so updating coins/XP/location NEVER triggers ON DELETE CASCADE on child tables.
     */
    @Upsert
    suspend fun upsertProfile(profile: PlayerProfileEntity)

    @Query("DELETE FROM player_profiles")
    suspend fun clearAllProfiles()
}

@Dao
interface ProgressionDao {
    @Query("SELECT * FROM game_saves ORDER BY savedAtMillis DESC LIMIT 1")
    fun observeLatestSave(): Flow<GameSaveEntity?>

    @Query("SELECT * FROM game_saves ORDER BY savedAtMillis DESC LIMIT 1")
    suspend fun getLatestSaveOnce(): GameSaveEntity?

    @Query("SELECT COUNT(*) FROM game_saves")
    suspend fun countSaves(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSave(save: GameSaveEntity)

    @Query("SELECT * FROM player_progress WHERE playerId = :playerId LIMIT 1")
    fun observeProgress(playerId: String): Flow<PlayerProgressEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(progress: PlayerProgressEntity)
}

@Dao
interface VocabularyDao {
    @Query("SELECT * FROM vocabulary_entries ORDER BY hskLevel ASC, chapter ASC, vocabId ASC")
    fun observeAll(): Flow<List<VocabularyEntity>>

    @Query("SELECT COUNT(*) FROM vocabulary_entries")
    fun observeCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM vocabulary_entries")
    suspend fun countOnce(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(entries: List<VocabularyEntity>)
}

@Dao
interface LearningDao {
    @Query("SELECT * FROM learning_records WHERE playerId = :playerId")
    fun observeForPlayer(playerId: String): Flow<List<LearningRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(record: LearningRecordEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(records: List<LearningRecordEntity>)
}

@Dao
interface QuestDao {
    @Query("SELECT * FROM quest_progress WHERE playerId = :playerId ORDER BY updatedAtMillis DESC")
    fun observeForPlayer(playerId: String): Flow<List<QuestProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(quest: QuestProgressEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(quests: List<QuestProgressEntity>)
}

@Dao
interface NpcMemoryDao {
    @Query("SELECT * FROM npc_memories WHERE playerId = :playerId")
    fun observeForPlayer(playerId: String): Flow<List<NpcMemoryEntity>>

    @Query("SELECT * FROM npc_memories WHERE playerId = :playerId AND npcId = :npcId LIMIT 1")
    suspend fun getOne(playerId: String, npcId: String): NpcMemoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(memory: NpcMemoryEntity)
}

@Dao
interface PsychologyDao {
    @Query("SELECT * FROM skill_mastery WHERE playerId = :playerId")
    fun observeSkills(playerId: String): Flow<List<SkillMasteryEntity>>

    @Query("SELECT * FROM skill_mastery WHERE playerId = :playerId AND dimension = :dimension LIMIT 1")
    suspend fun getSkill(playerId: String, dimension: String): SkillMasteryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSkill(skill: SkillMasteryEntity)

    @Query("SELECT * FROM discovery_clues WHERE playerId = :playerId")
    fun observeClues(playerId: String): Flow<List<DiscoveryClueEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertClue(clue: DiscoveryClueEntity)

    @Query("SELECT * FROM wellbeing_feedback WHERE playerId = :playerId ORDER BY recordedAtMillis DESC LIMIT 10")
    fun observeCheckIns(playerId: String): Flow<List<WellbeingFeedbackEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCheckIn(entry: WellbeingFeedbackEntity)
}

@Dao
interface ProfileQueryDao {
    @Query("SELECT * FROM player_profiles ORDER BY createdAtMillis DESC")
    fun observeAllProfiles(): Flow<List<PlayerProfileEntity>>

    @Query("SELECT * FROM player_profiles WHERE playerId = :playerId LIMIT 1")
    fun observeProfileById(playerId: String): Flow<PlayerProfileEntity?>

    @Query("SELECT * FROM player_profiles WHERE playerId = :playerId LIMIT 1")
    suspend fun getProfileById(playerId: String): PlayerProfileEntity?

    @Query("SELECT * FROM game_saves WHERE playerId = :playerId ORDER BY savedAtMillis DESC LIMIT 1")
    fun observeSaveForPlayer(playerId: String): Flow<GameSaveEntity?>

    @Query("SELECT * FROM game_saves WHERE playerId = :playerId ORDER BY savedAtMillis DESC LIMIT 1")
    suspend fun getSaveForPlayerOnce(playerId: String): GameSaveEntity?

    @Query("SELECT * FROM quest_progress WHERE playerId = :playerId AND questId = :questId LIMIT 1")
    suspend fun getQuestOnce(playerId: String, questId: String): QuestProgressEntity?

    @Query("SELECT * FROM learning_records WHERE playerId = :playerId AND vocabId = :vocabId LIMIT 1")
    suspend fun getLearningRecordOnce(playerId: String, vocabId: String): LearningRecordEntity?
}

@Dao
interface EconomyDao {
    @Query("SELECT * FROM inventory_items WHERE playerId = :playerId")
    fun observeInventory(playerId: String): Flow<List<InventoryItemEntity>>

    @Query("SELECT * FROM inventory_items WHERE playerId = :playerId AND itemId = :itemId LIMIT 1")
    suspend fun getItemOnce(playerId: String, itemId: String): InventoryItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertItem(item: InventoryItemEntity)

    @Query("DELETE FROM inventory_items WHERE playerId = :playerId AND itemId = :itemId")
    suspend fun deleteItem(playerId: String, itemId: String)

    @Query("SELECT * FROM shop_transactions WHERE playerId = :playerId ORDER BY createdAtMillis DESC LIMIT 30")
    fun observeTransactions(playerId: String): Flow<List<ShopTransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(tx: ShopTransactionEntity)

    @Query("SELECT * FROM achievements WHERE playerId = :playerId")
    fun observeAchievements(playerId: String): Flow<List<AchievementEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAchievement(achievement: AchievementEntity)
}

@Dao
interface WorldStateDao {
    @Query("SELECT * FROM world_state WHERE playerId = :playerId LIMIT 1")
    fun observeWorldState(playerId: String): Flow<WorldStateEntity?>

    @Query("SELECT * FROM world_state WHERE playerId = :playerId LIMIT 1")
    suspend fun getWorldStateOnce(playerId: String): WorldStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWorldState(state: WorldStateEntity)

    @Query("SELECT * FROM dialogue_history WHERE playerId = :playerId")
    fun observeDialogueHistory(playerId: String): Flow<List<DialogueHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDialogueHistory(entry: DialogueHistoryEntity)
}

@Dao
interface LiteracyDao {
    @Query("SELECT * FROM character_writing_progress WHERE playerId = :playerId")
    fun observeWritingProgress(playerId: String): Flow<List<CharacterWritingEntity>>

    @Query("SELECT * FROM character_writing_progress WHERE playerId = :playerId AND hanzi = :hanzi LIMIT 1")
    suspend fun getWritingOnce(playerId: String, hanzi: String): CharacterWritingEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWriting(entry: CharacterWritingEntity)

    @Query("SELECT * FROM grammar_lesson_progress WHERE playerId = :playerId")
    fun observeGrammarProgress(playerId: String): Flow<List<GrammarLessonProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGrammar(entry: GrammarLessonProgressEntity)
}


