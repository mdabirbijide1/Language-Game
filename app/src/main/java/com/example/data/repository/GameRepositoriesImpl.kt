package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.local.db.EconomyDao
import com.example.data.local.db.GameDatabase
import com.example.data.local.db.GameSaveEntity
import com.example.data.local.db.InventoryItemEntity
import com.example.data.local.db.LearningDao
import com.example.data.local.db.LearningRecordEntity
import com.example.data.local.db.PlayerDao
import com.example.data.local.db.PlayerProfileEntity
import com.example.data.local.db.PlayerProgressEntity
import com.example.data.local.db.ProfileQueryDao
import com.example.data.local.db.ProgressionDao
import com.example.data.local.db.QuestDao
import com.example.data.local.db.QuestProgressEntity
import com.example.data.local.db.VocabularyDao
import com.example.data.local.db.VocabularyEntity
import com.example.features.language.CurriculumVocabulary
import com.example.features.language.VocabularyItem
import com.example.features.language.VocabularyRepository
import com.example.features.learning.LearningRecord
import com.example.features.learning.LearningRepository
import com.example.features.player.PlayerProfile
import com.example.features.player.PlayerRepository
import com.example.features.progression.AdventureLevelFormula
import com.example.features.progression.GameSave
import com.example.features.progression.PlayerProgress
import com.example.features.progression.ProgressionRepository
import com.example.features.quests.QuestCatalog
import com.example.features.quests.QuestProgress
import com.example.features.quests.QuestRepository
import com.example.features.quests.QuestRewardGrantResult
import com.example.features.quests.QuestStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class RoomPlayerRepository(
    private val dao: PlayerDao,
    private val queryDao: ProfileQueryDao
) : PlayerRepository {
    override fun observeActiveProfile(): Flow<PlayerProfile?> =
        dao.observeActiveProfile().map { it?.toDomain() }

    override fun observeAllProfiles(): Flow<List<PlayerProfile>> =
        queryDao.observeAllProfiles().map { list -> list.map { it.toDomain() } }

    override fun observeProfileById(playerId: String): Flow<PlayerProfile?> =
        queryDao.observeProfileById(playerId).map { it?.toDomain() }

    override suspend fun getActiveProfile(): PlayerProfile? =
        dao.getActiveProfileOnce()?.toDomain()

    override suspend fun getProfileById(playerId: String): PlayerProfile? =
        queryDao.getProfileById(playerId)?.toDomain()

    /**
     * Safe multi-profile creation: NEVER deletes existing player profiles!
     */
    override suspend fun createNewPlayer(name: String, characterId: String): PlayerProfile {
        val now = System.currentTimeMillis()
        val entity = PlayerProfileEntity(
            playerId = UUID.randomUUID().toString(),
            playerName = name.trim().ifBlank { "Traveler" },
            characterId = characterId,
            level = 1,
            experience = 0,
            coins = 60,
            currentLocation = "Qinghe Village (清河村)",
            createdAtMillis = now
        )
        dao.upsertProfile(entity)
        return entity.toDomain()
    }

    override suspend fun updateProfile(profile: PlayerProfile) {
        dao.upsertProfile(profile.toEntity())
    }
}

class RoomProgressionRepository(
    private val dao: ProgressionDao,
    private val queryDao: ProfileQueryDao
) : ProgressionRepository {
    override fun observeLatestSave(): Flow<GameSave?> =
        dao.observeLatestSave().map { it?.toDomain() }

    override fun observeSaveForPlayer(playerId: String): Flow<GameSave?> =
        queryDao.observeSaveForPlayer(playerId).map { it?.toDomain() }

    override fun observeProgress(playerId: String): Flow<PlayerProgress?> =
        dao.observeProgress(playerId).map { it?.toDomain() }

    override suspend fun hasSavedGame(): Boolean = dao.countSaves() > 0

    override suspend fun getLatestSave(): GameSave? = dao.getLatestSaveOnce()?.toDomain()

    override suspend fun getSaveForPlayer(playerId: String): GameSave? =
        queryDao.getSaveForPlayerOnce(playerId)?.toDomain()

    override suspend fun saveGameSnapshot(save: GameSave) {
        dao.upsertSave(save.toEntity())
    }

    override suspend fun upsertProgress(progress: PlayerProgress) {
        dao.upsertProgress(progress.toEntity())
    }
}

class RoomVocabularyRepository(private val dao: VocabularyDao) : VocabularyRepository {
    override fun observeAllVocabulary(): Flow<List<VocabularyItem>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeVocabularyCount(): Flow<Int> = dao.observeCount()

    override suspend fun seedInitialVocabularyIfEmpty() {
        // Non-destructive IGNORE insert ensures upgrades from v1/v2 (16 words) safely receive all 108 entries.
        dao.insertAll(CurriculumVocabulary.entries.map { it.toEntity() })
    }
}

class RoomLearningRepository(private val dao: LearningDao) : LearningRepository {
    override fun observeRecords(playerId: String): Flow<List<LearningRecord>> =
        dao.observeForPlayer(playerId).map { list -> list.map { it.toDomain() } }

    override suspend fun upsertRecord(record: LearningRecord) {
        dao.upsert(record.toEntity())
    }

    override suspend fun seedStarterRecords(playerId: String) {
        val now = System.currentTimeMillis()
        dao.insertAll(
            listOf("ni_hao", "nin_hao", "xiexie", "bu_keqi", "zaijian", "wo", "ni", "cha").map { id ->
                LearningRecordEntity(
                    playerId = playerId,
                    vocabId = id,
                    introduced = true,
                    lastReviewMillis = now,
                    nextReviewMillis = now
                )
            }
        )
    }
}

class RoomQuestRepository(
    private val database: GameDatabase,
    private val dao: QuestDao,
    private val queryDao: ProfileQueryDao,
    private val playerDao: PlayerDao,
    private val economyDao: EconomyDao
) : QuestRepository {
    override fun observeQuests(playerId: String): Flow<List<QuestProgress>> =
        dao.observeForPlayer(playerId).map { list -> list.map { it.toDomain() } }

    override suspend fun getQuestOnce(playerId: String, questId: String): QuestProgress? =
        queryDao.getQuestOnce(playerId, questId)?.toDomain()

    override suspend fun upsertQuest(quest: QuestProgress) {
        dao.upsert(quest.toEntity())
    }

    override suspend fun seedInitialQuests(playerId: String) {
        val now = System.currentTimeMillis()
        dao.insertAll(
            QuestCatalog.chapter1Quests.map { def ->
                QuestProgressEntity(
                    playerId = playerId,
                    questId = def.questId,
                    title = def.title,
                    titleZh = def.titleZh,
                    category = def.category,
                    status = def.initialStatus.name,
                    currentStep = 0,
                    targetSteps = def.targetSteps,
                    updatedAtMillis = now
                )
            }
        )
    }

    /**
     * Atomically marks a quest COMPLETED and grants XP, coins, unlock chains, and optional item reward
     * ONCE only. Calling this again for an already completed quest returns granted = false.
     */
    override suspend fun completeQuestOnce(
        playerId: String,
        questId: String,
        xpReward: Int,
        coinReward: Int,
        unlockQuestIds: List<String>,
        rewardItemId: String?,
        rewardItemQty: Int
    ): QuestRewardGrantResult {
        return database.withTransaction {
            val now = System.currentTimeMillis()
            val existing = queryDao.getQuestOnce(playerId, questId) ?: return@withTransaction QuestRewardGrantResult(false)
            if (existing.status == QuestStatus.COMPLETED.name) {
                return@withTransaction QuestRewardGrantResult(false)
            }

            dao.upsert(
                existing.copy(
                    status = QuestStatus.COMPLETED.name,
                    currentStep = existing.targetSteps,
                    updatedAtMillis = now
                )
            )

            unlockQuestIds.forEach { unlockId ->
                val locked = queryDao.getQuestOnce(playerId, unlockId)
                if (locked != null && locked.status == QuestStatus.LOCKED.name) {
                    dao.upsert(locked.copy(status = QuestStatus.ACTIVE.name, updatedAtMillis = now))
                }
            }

            val profile = queryDao.getProfileById(playerId)
            var newLevel = 1
            var leveledUp = false
            if (profile != null) {
                val updatedXp = (profile.experience + xpReward).coerceAtLeast(0)
                val updatedCoins = (profile.coins + coinReward).coerceAtLeast(0)
                newLevel = AdventureLevelFormula.computeLevelFromTotalXp(updatedXp)
                leveledUp = newLevel > profile.level
                playerDao.upsertProfile(
                    profile.copy(
                        experience = updatedXp,
                        coins = updatedCoins,
                        level = newLevel
                    )
                )
            }

            if (!rewardItemId.isNullOrBlank() && rewardItemQty > 0) {
                val owned = economyDao.getItemOnce(playerId, rewardItemId)
                economyDao.upsertItem(
                    InventoryItemEntity(
                        playerId = playerId,
                        itemId = rewardItemId,
                        quantity = (owned?.quantity ?: 0) + rewardItemQty,
                        updatedAtMillis = now
                    )
                )
            }

            QuestRewardGrantResult(granted = true, newLevel = newLevel, leveledUp = leveledUp)
        }
    }
}

// --- Mappers ---
private fun PlayerProfileEntity.toDomain() = PlayerProfile(
    playerId, playerName, characterId, level, experience, coins, currentLocation, createdAtMillis
)

private fun PlayerProfile.toEntity() = PlayerProfileEntity(
    playerId, playerName, characterId, level, experience, coins, currentLocation, createdAtMillis
)

private fun GameSaveEntity.toDomain() = GameSave(
    saveId, playerId, slotName, locationId, positionX, positionY, snapshotVersion, savedAtMillis
)

private fun GameSave.toEntity() = GameSaveEntity(
    saveId, playerId, slotName, locationId, positionX, positionY, snapshotVersion, savedAtMillis
)

private fun PlayerProgressEntity.toDomain() = PlayerProgress(
    playerId, currentChapter, unlockedLocationsCsv, totalPlayTimeSeconds, questsCompletedCount, vocabMasteredCount, lastUpdatedMillis
)

private fun PlayerProgress.toEntity() = PlayerProgressEntity(
    playerId, currentChapter, unlockedLocationsCsv, totalPlayTimeSeconds, questsCompletedCount, vocabMasteredCount, lastUpdatedMillis
)

private fun VocabularyEntity.toDomain() = VocabularyItem(
    vocabId, simplified, pinyin, english, hskLevel, category, chapter, exampleSentenceZh, exampleSentencePinyin, exampleSentenceEn
)

private fun VocabularyItem.toEntity() = VocabularyEntity(
    vocabId, simplified, pinyin, english, hskLevel, category, chapter, exampleSentenceZh, exampleSentencePinyin, exampleSentenceEn
)

private fun LearningRecordEntity.toDomain() = LearningRecord(
    vocabId, playerId, introduced, recognizesCharacter, remembersMeaning, understandsSpoken, canUseInSentence,
    correctAttempts, incorrectAttempts, easeFactor, intervalDays, lastReviewMillis, nextReviewMillis
)

private fun LearningRecord.toEntity() = LearningRecordEntity(
    playerId, vocabId, introduced, recognizesCharacter, remembersMeaning, understandsSpoken, canUseInSentence,
    correctAttempts, incorrectAttempts, easeFactor, intervalDays, lastReviewMillis, nextReviewMillis
)

private fun QuestProgressEntity.toDomain() = QuestProgress(
    questId, playerId, title, titleZh, category,
    QuestStatus.entries.find { it.name == status } ?: QuestStatus.AVAILABLE,
    currentStep, targetSteps, updatedAtMillis
)

private fun QuestProgress.toEntity() = QuestProgressEntity(
    playerId, questId, title, titleZh, category, status.name, currentStep, targetSteps, updatedAtMillis
)
