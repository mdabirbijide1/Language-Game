package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.local.db.AchievementEntity
import com.example.data.local.db.CharacterWritingEntity
import com.example.data.local.db.DialogueHistoryEntity
import com.example.data.local.db.EconomyDao
import com.example.data.local.db.GameDatabase
import com.example.data.local.db.GrammarLessonProgressEntity
import com.example.data.local.db.InventoryItemEntity
import com.example.data.local.db.LiteracyDao
import com.example.data.local.db.PlayerDao
import com.example.data.local.db.ProfileQueryDao
import com.example.data.local.db.ShopTransactionEntity
import com.example.data.local.db.WorldStateDao
import com.example.data.local.db.WorldStateEntity
import com.example.features.inventory.EconomyRepository
import com.example.features.inventory.ItemCatalog
import com.example.features.inventory.OwnedInventoryItem
import com.example.features.inventory.PurchaseResult
import com.example.features.inventory.ShopTransactionRecord
import com.example.features.language.CharacterWritingProgress
import com.example.features.language.GrammarLessonProgress
import com.example.features.language.LiteracyRepository
import com.example.features.world.DialogueHistoryRecord
import com.example.features.world.PersistentWorldState
import com.example.features.world.WorldStateRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class RoomEconomyRepository(
    private val database: GameDatabase,
    private val economyDao: EconomyDao,
    private val playerDao: PlayerDao,
    private val queryDao: ProfileQueryDao
) : EconomyRepository {

    override fun observeInventory(playerId: String): Flow<List<OwnedInventoryItem>> =
        economyDao.observeInventory(playerId).map { rows ->
            rows.map { OwnedInventoryItem(it.playerId, it.itemId, it.quantity, it.updatedAtMillis) }
        }

    override fun observeTransactions(playerId: String): Flow<List<ShopTransactionRecord>> =
        economyDao.observeTransactions(playerId).map { rows ->
            rows.map {
                ShopTransactionRecord(it.transactionId, it.playerId, it.itemId, it.quantity, it.coinsSpent, it.createdAtMillis)
            }
        }

    override fun observeAchievementIds(playerId: String): Flow<Set<String>> =
        economyDao.observeAchievements(playerId).map { rows -> rows.map { it.achievementId }.toSet() }

    /**
     * Atomic purchase transaction: checks balance, deducts coins, increments inventory, and records transaction.
     */
    override suspend fun purchaseItem(playerId: String, itemId: String, quantity: Int): PurchaseResult {
        val item = ItemCatalog.byId(itemId) ?: return PurchaseResult.InvalidItem(itemId)
        val safeQty = quantity.coerceAtLeast(1)
        val cost = item.buyPrice * safeQty
        if (cost <= 0) return PurchaseResult.InvalidItem(itemId)

        return database.withTransaction {
            val profile = queryDao.getProfileById(playerId)
                ?: return@withTransaction PurchaseResult.InsufficientFunds(needed = cost, current = 0)
            if (profile.coins < cost) {
                return@withTransaction PurchaseResult.InsufficientFunds(needed = cost, current = profile.coins)
            }
            val now = System.currentTimeMillis()
            val remainingCoins = profile.coins - cost
            playerDao.upsertProfile(profile.copy(coins = remainingCoins))

            val existing = economyDao.getItemOnce(playerId, itemId)
            val newQty = (existing?.quantity ?: 0) + safeQty
            economyDao.upsertItem(
                InventoryItemEntity(
                    playerId = playerId,
                    itemId = itemId,
                    quantity = newQty,
                    updatedAtMillis = now
                )
            )
            economyDao.insertTransaction(
                ShopTransactionEntity(
                    transactionId = UUID.randomUUID().toString(),
                    playerId = playerId,
                    itemId = itemId,
                    quantity = safeQty,
                    coinsSpent = cost,
                    createdAtMillis = now
                )
            )
            PurchaseResult.Success(remainingCoins = remainingCoins, newQuantity = newQty, item = item)
        }
    }

    override suspend fun consumeItem(playerId: String, itemId: String): Boolean {
        return database.withTransaction {
            val existing = economyDao.getItemOnce(playerId, itemId) ?: return@withTransaction false
            if (existing.quantity <= 0) return@withTransaction false
            if (existing.quantity == 1) {
                economyDao.deleteItem(playerId, itemId)
            } else {
                economyDao.upsertItem(existing.copy(quantity = existing.quantity - 1, updatedAtMillis = System.currentTimeMillis()))
            }
            true
        }
    }

    override suspend fun grantItem(playerId: String, itemId: String, quantity: Int) {
        val safeQty = quantity.coerceAtLeast(1)
        database.withTransaction {
            val existing = economyDao.getItemOnce(playerId, itemId)
            economyDao.upsertItem(
                InventoryItemEntity(
                    playerId = playerId,
                    itemId = itemId,
                    quantity = (existing?.quantity ?: 0) + safeQty,
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
        }
    }

    override suspend fun unlockAchievement(playerId: String, achievementId: String): Boolean {
        economyDao.insertAchievement(
            AchievementEntity(
                playerId = playerId,
                achievementId = achievementId,
                unlockedAtMillis = System.currentTimeMillis()
            )
        )
        return true
    }

    override suspend fun seedStarterInventory(playerId: String) {
        val existingPhrasebook = economyDao.getItemOnce(playerId, "item_travel_phrasebook")
        if (existingPhrasebook == null) {
            grantItem(playerId, "item_travel_phrasebook", 1)
            grantItem(playerId, "item_jasmine_tea", 1)
        }
    }
}

class RoomWorldStateRepository(
    private val dao: WorldStateDao
) : WorldStateRepository {
    override fun observeWorldState(playerId: String): Flow<PersistentWorldState?> =
        dao.observeWorldState(playerId).map { it?.toDomain() }

    override suspend fun getWorldStateOnce(playerId: String): PersistentWorldState? =
        dao.getWorldStateOnce(playerId)?.toDomain()

    override suspend fun upsertWorldState(state: PersistentWorldState) {
        dao.upsertWorldState(
            WorldStateEntity(
                playerId = state.playerId,
                currentLocationId = state.currentLocationId,
                playerX = state.playerX,
                playerY = state.playerY,
                unlockedLocationsCsv = state.unlockedLocationsCsv,
                collectedObjectIdsCsv = state.collectedObjectIdsCsv,
                updatedAtMillis = state.updatedAtMillis
            )
        )
    }

    override fun observeDialogueHistory(playerId: String): Flow<List<DialogueHistoryRecord>> =
        dao.observeDialogueHistory(playerId).map { rows ->
            rows.map { DialogueHistoryRecord(it.playerId, it.treeId, it.currentNodeId, it.completed, it.updatedAtMillis) }
        }

    override suspend fun upsertDialogueHistory(record: DialogueHistoryRecord) {
        dao.upsertDialogueHistory(
            DialogueHistoryEntity(
                playerId = record.playerId,
                treeId = record.treeId,
                currentNodeId = record.currentNodeId,
                completed = record.completed,
                updatedAtMillis = record.updatedAtMillis
            )
        )
    }

    private fun WorldStateEntity.toDomain() = PersistentWorldState(
        playerId = playerId,
        currentLocationId = currentLocationId,
        playerX = playerX,
        playerY = playerY,
        unlockedLocationsCsv = unlockedLocationsCsv,
        collectedObjectIdsCsv = collectedObjectIdsCsv,
        updatedAtMillis = updatedAtMillis
    )
}

class RoomLiteracyRepository(
    private val dao: LiteracyDao
) : LiteracyRepository {
    override fun observeWritingProgress(playerId: String): Flow<List<CharacterWritingProgress>> =
        dao.observeWritingProgress(playerId).map { rows ->
            rows.map {
                CharacterWritingProgress(it.playerId, it.hanzi, it.strokePracticeCount, it.bestAccuracyPercent, it.mastered, it.lastPracticedMillis)
            }
        }

    override suspend fun recordWritingPractice(playerId: String, hanzi: String, accuracyPercent: Int): CharacterWritingProgress {
        val now = System.currentTimeMillis()
        val prev = dao.getWritingOnce(playerId, hanzi)
        val count = (prev?.strokePracticeCount ?: 0) + 1
        val best = maxOf(prev?.bestAccuracyPercent ?: 0, accuracyPercent.coerceIn(0, 100))
        val mastered = (prev?.mastered == true) || (count >= 2 && best >= 65)
        val entity = CharacterWritingEntity(
            playerId = playerId,
            hanzi = hanzi,
            strokePracticeCount = count,
            bestAccuracyPercent = best,
            mastered = mastered,
            lastPracticedMillis = now
        )
        dao.upsertWriting(entity)
        return CharacterWritingProgress(entity.playerId, entity.hanzi, entity.strokePracticeCount, entity.bestAccuracyPercent, entity.mastered, entity.lastPracticedMillis)
    }

    override fun observeGrammarProgress(playerId: String): Flow<List<GrammarLessonProgress>> =
        dao.observeGrammarProgress(playerId).map { rows ->
            rows.map { GrammarLessonProgress(it.playerId, it.lessonId, it.completed, it.practiceAttempts, it.completedAtMillis) }
        }

    override suspend fun recordGrammarCompletion(playerId: String, lessonId: String, completed: Boolean): GrammarLessonProgress {
        val now = System.currentTimeMillis()
        val entity = GrammarLessonProgressEntity(
            playerId = playerId,
            lessonId = lessonId,
            completed = completed,
            practiceAttempts = 1,
            completedAtMillis = now
        )
        dao.upsertGrammar(entity)
        return GrammarLessonProgress(entity.playerId, entity.lessonId, entity.completed, entity.practiceAttempts, entity.completedAtMillis)
    }
}
