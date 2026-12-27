package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.core.model.AssistanceMode
import com.example.core.model.GameSettings
import com.example.core.model.TextAssistancePreferences
import com.example.core.util.TextDisplayFormatter
import com.example.data.local.db.GameDatabase
import com.example.data.repository.RoomEconomyRepository
import com.example.data.repository.RoomPlayerRepository
import com.example.data.repository.RoomQuestRepository
import com.example.features.inventory.PurchaseResult
import com.example.features.language.CurriculumVocabulary
import com.example.features.learning.LearningRecord
import com.example.features.learning.ReviewQuality
import com.example.features.learning.SpacedRepetitionEngine
import com.example.features.progression.AdventureLevelFormula
import com.example.features.quests.QuestCatalog
import com.example.features.quests.QuestStatus
import com.example.features.world.QingheWorldCatalog
import com.example.features.world.WorldMovementEngine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class FullCompletionV3RobolectricTest {

    private lateinit var context: Context
    private lateinit var db: GameDatabase

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, GameDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun createMultipleProfilesDoesNotDeleteExistingProfiles() = runTest {
        val playerRepo = RoomPlayerRepository(db.playerDao(), db.profileQueryDao())
        val p1 = playerRepo.createNewPlayer("Alice", "jade_scout")
        val p2 = playerRepo.createNewPlayer("Wei", "lantern_scholar")

        val all = playerRepo.observeAllProfiles().first()
        assertEquals(2, all.size)
        assertTrue(all.any { it.playerId == p1.playerId })
        assertTrue(all.any { it.playerId == p2.playerId })
    }

    @Test
    fun atomicShopPurchaseValidatesBalanceAndPersistsTransaction() = runTest {
        val playerRepo = RoomPlayerRepository(db.playerDao(), db.profileQueryDao())
        val economyRepo = RoomEconomyRepository(db, db.economyDao(), db.playerDao(), db.profileQueryDao())
        val profile = playerRepo.createNewPlayer("Shopper", "jade_scout")
        // Starter coins = 60
        playerRepo.updateProfile(profile.copy(coins = 10))

        val tooExpensive = economyRepo.purchaseItem(profile.playerId, "item_noodles", 1) // 15 coins
        assertTrue(tooExpensive is PurchaseResult.InsufficientFunds)
        assertEquals(10, playerRepo.getProfileById(profile.playerId)!!.coins)

        val success = economyRepo.purchaseItem(profile.playerId, "item_apple", 1) // 6 coins
        assertTrue(success is PurchaseResult.Success)
        assertEquals(4, playerRepo.getProfileById(profile.playerId)!!.coins)
        val inv = economyRepo.observeInventory(profile.playerId).first()
        assertEquals(1, inv.find { it.itemId == "item_apple" }?.quantity)
        val txs = economyRepo.observeTransactions(profile.playerId).first()
        assertEquals(1, txs.size)
    }

    @Test
    fun questRewardsGrantOnceAtomicallyAndUnlockNextQuest() = runTest {
        val playerRepo = RoomPlayerRepository(db.playerDao(), db.profileQueryDao())
        val questRepo = RoomQuestRepository(db, db.questDao(), db.profileQueryDao(), db.playerDao(), db.economyDao())
        val economyRepo = RoomEconomyRepository(db, db.economyDao(), db.playerDao(), db.profileQueryDao())
        val profile = playerRepo.createNewPlayer("Hero", "lantern_scholar")
        questRepo.seedInitialQuests(profile.playerId)

        val firstGrant = questRepo.completeQuestOnce(
            playerId = profile.playerId,
            questId = "q_first_greeting",
            xpReward = 110,
            coinReward = 25,
            unlockQuestIds = listOf("q_meet_chen"),
            rewardItemId = "item_card_greetings"
        )
        assertTrue(firstGrant.granted)
        assertTrue(firstGrant.leveledUp)
        assertEquals(2, firstGrant.newLevel)
        assertEquals(85, playerRepo.getProfileById(profile.playerId)!!.coins)
        assertEquals(QuestStatus.ACTIVE, questRepo.getQuestOnce(profile.playerId, "q_meet_chen")!!.status)
        assertEquals(1, economyRepo.observeInventory(profile.playerId).first().find { it.itemId == "item_card_greetings" }?.quantity)

        // Calling again must NOT grant duplicate rewards
        val secondGrant = questRepo.completeQuestOnce(
            playerId = profile.playerId,
            questId = "q_first_greeting",
            xpReward = 110,
            coinReward = 25
        )
        assertFalse(secondGrant.granted)
        assertEquals(85, playerRepo.getProfileById(profile.playerId)!!.coins)
    }

    @Test
    fun curriculumIntegrityHas100PlusUniqueWordsAnd15PlusQuests() {
        val entries = CurriculumVocabulary.entries
        assertTrue("Expected >= 100 vocabulary items, got ${entries.size}", entries.size >= 100)
        assertEquals("Duplicate vocabId detected", entries.size, entries.map { it.vocabId }.toSet().size)
        assertEquals("Duplicate simplified word detected", entries.size, entries.map { it.simplified }.toSet().size)
        assertEquals("Expected 12 categories", 12, CurriculumVocabulary.categories.size)
        CurriculumVocabulary.categories.forEach { cat ->
            assertTrue("Missing entries for category $cat", entries.any { it.category == cat })
        }

        val quests = QuestCatalog.chapter1Quests
        assertTrue("Expected >= 15 quests, got ${quests.size}", quests.size >= 15)
        assertEquals("Duplicate questId detected", quests.size, quests.map { it.questId }.toSet().size)
    }

    @Test
    fun spacedRepetitionSm2SchedulesMissedFirstAndAdvancesRecalled() {
        val engine = SpacedRepetitionEngine()
        val now = 1_000_000_000L
        val base = LearningRecord("ni_hao", "p1", true, false, false, false, false, 0, 0, 2.5f, 0, 0L, now)

        val good1 = engine.applyReview(base, ReviewQuality.GOOD, now)
        assertEquals(1, good1.intervalDays)
        assertEquals(now + SpacedRepetitionEngine.DAY_MILLIS, good1.nextReviewMillis)

        val good2 = engine.applyReview(good1, ReviewQuality.GOOD, now + SpacedRepetitionEngine.DAY_MILLIS)
        assertEquals(6, good2.intervalDays)
        assertTrue(engine.isMastered(good2))

        val hard = engine.applyReview(good2, ReviewQuality.HARD, now)
        assertTrue(hard.intervalDays >= 7)

        val missed = engine.applyReview(base, ReviewQuality.AGAIN, now)
        assertEquals(0, missed.intervalDays)
        assertEquals(now, missed.nextReviewMillis)

        val due = engine.getDueRecords(listOf(good1, missed), now)
        assertEquals("Missed word must be prioritized first", "ni_hao", due.first().vocabId)
    }

    @Test
    fun textDisplayFormatterHandlesAllModesAndStripsToneMarks() {
        assertEquals("ni hao", TextDisplayFormatter.stripToneMarks("nǐ hǎo"))
        assertEquals("lvxing", TextDisplayFormatter.stripToneMarks("lǚxíng"))

        val base = GameSettings(textAssistance = TextAssistancePreferences(showPinyin = true, showEnglishTranslations = true, showToneMarks = false))
        val full = TextDisplayFormatter.resolvePolicy(base.copy(assistanceMode = AssistanceMode.FULL))
        assertTrue(full.showPinyin && full.showEnglish && !full.showToneMarks)

        val pinyinOnly = TextDisplayFormatter.resolvePolicy(base.copy(assistanceMode = AssistanceMode.PINYIN_ONLY))
        assertTrue(pinyinOnly.showPinyin && !pinyinOnly.showEnglish)

        val immersion = TextDisplayFormatter.resolvePolicy(base.copy(assistanceMode = AssistanceMode.IMMERSION))
        assertFalse(immersion.showPinyin || immersion.showEnglish)

        val autoAdvanced = TextDisplayFormatter.resolvePolicy(base.copy(assistanceMode = AssistanceMode.AUTO), adaptiveAverageMastery = 80)
        assertFalse(autoAdvanced.showPinyin || autoAdvanced.showEnglish)
    }

    @Test
    fun worldMovementRespectsCollisionsAndBoundariesAcross5Areas() {
        assertEquals(5, QingheWorldCatalog.areas.size)
        val square = QingheWorldCatalog.byId("qinghe_square")
        // Boundary clamp
        val (bx, by) = WorldMovementEngine.tryMove(square, 0, 3, -1, 0)
        assertEquals(0 to 3, bx to by)
        // Water collision (row 5, col 2 is WATER)
        val (wx, wy) = WorldMovementEngine.tryMove(square, 2, 4, 0, 1)
        assertEquals(2 to 4, wx to wy)
        // Bridge is walkable (row 5, col 4 is BRIDGE)
        val (brx, bry) = WorldMovementEngine.tryMove(square, 4, 4, 0, 1)
        assertEquals(4 to 5, brx to bry)
    }

    @Test
    fun adventureLevelFormulaIsDeterministic() {
        assertEquals(100, AdventureLevelFormula.xpRequiredForNextLevel(1))
        assertEquals(150, AdventureLevelFormula.xpRequiredForNextLevel(2))
        assertEquals(1, AdventureLevelFormula.computeLevelFromTotalXp(99))
        assertEquals(2, AdventureLevelFormula.computeLevelFromTotalXp(100))
        assertEquals(3, AdventureLevelFormula.computeLevelFromTotalXp(250))
    }
}
