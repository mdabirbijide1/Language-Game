package com.example

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.db.DatabaseMigrations
import com.example.data.local.db.GameDatabase
import com.example.data.repository.RoomEmotionalNpcRepository
import com.example.data.repository.RoomPlayerRepository
import com.example.data.repository.RoomPsychologyRepository
import com.example.features.player.PlayerProfile
import com.example.features.psychology.AdaptiveDifficultyEngine
import com.example.features.psychology.AdaptiveTier
import com.example.features.psychology.SkillDimension
import com.example.features.psychology.SkillMasteryState
import com.example.ui.viewmodel.FoundationUiState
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
class PsychologyExpansionRobolectricTest {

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
    fun adaptiveDifficultySupportsStrugglingPlayersAndAdvancesSuccessfulOnes() {
        val engine = AdaptiveDifficultyEngine()
        var state = SkillMasteryState(dimension = SkillDimension.LISTENING, score = 40, tier = AdaptiveTier.BALANCED)

        state = engine.updateSkill(state, demonstratedSuccess = false)
        state = engine.updateSkill(state, demonstratedSuccess = false)
        assertEquals(AdaptiveTier.SUPPORTIVE, state.tier)
        assertTrue("Score should remain positive and non-punitive", state.score > 30)

        repeat(6) {
            state = engine.updateSkill(state, demonstratedSuccess = true, independentUsage = true)
        }
        assertEquals(AdaptiveTier.CHALLENGE, state.tier)
        assertTrue(state.score >= 70)

        val fb = engine.buildConstructiveFeedback(
            SkillDimension.LISTENING, false, "你好", "nǐ hǎo", "Hello",
            "Notice how the third tone dips low."
        )
        assertFalse(fb.headline.contains("Wrong", ignoreCase = true))
        assertTrue(fb.hintForRetry != null)
    }

    @Test
    fun emotionalNpcMemoryBlocksClickSpamTrustGrinding() = runTest {
        val playerRepo = RoomPlayerRepository(db.playerDao(), db.profileQueryDao())
        val npcRepo = RoomEmotionalNpcRepository(db.npcMemoryDao())
        val profile = playerRepo.createNewPlayer("Lan", "jade_scout")

        val firstMilestone = npcRepo.recordMeaningfulChoice(
            profile.playerId, "lin_xia", "moment_lin_xia_welcome", 20, "expressed_curiosity_to_lin_xia"
        )
        assertTrue(firstMilestone)

        val repeatedClick = npcRepo.recordMeaningfulChoice(
            profile.playerId, "lin_xia", "moment_lin_xia_welcome", 20, "expressed_curiosity_to_lin_xia"
        )
        assertFalse(repeatedClick)

        val memories = npcRepo.observeMemories(profile.playerId).first()
        assertEquals(1, memories.size)
        assertEquals(20, memories.first().trustScore)
        assertTrue("expressed_curiosity_to_lin_xia" in memories.first().rememberedTags)
    }

    @Test
    fun dualProgressionKeepsAdventureXpSeparateFromLanguageMastery() {
        val highXpProfile = PlayerProfile("p1", "Sora", "jade_scout", level = 12, experience = 5400, coins = 900, currentLocation = "Qinghe Village", createdAtMillis = 1L)
        val uiState = FoundationUiState(activeProfile = highXpProfile)

        assertEquals(5400, uiState.activeProfile?.experience)
        assertEquals(0, uiState.languageMasteryPercent)
    }

    @Test
    fun cluesAndWellbeingCheckInsPersistInRoom() = runTest {
        val playerRepo = RoomPlayerRepository(db.playerDao(), db.profileQueryDao())
        val psychRepo = RoomPsychologyRepository(db.psychologyDao(), AdaptiveDifficultyEngine())
        val profile = playerRepo.createNewPlayer("Bo", "river_nomad")

        psychRepo.markClueDiscovered(profile.playerId, "clue_bridge_plaque")
        psychRepo.submitWellbeingCheckIn(profile.playerId, 5, "Just Right", "Loved the calm pace.")

        val clues = psychRepo.observeDiscoveredClueIds(profile.playerId).first()
        val checkIns = psychRepo.observeCheckIns(profile.playerId).first()

        assertTrue("clue_bridge_plaque" in clues)
        assertEquals(1, checkIns.size)
        assertEquals(5, checkIns.first().satisfactionRating)
    }

    @Test
    fun migrations1To2And2To3PreserveExistingPlayerAndMemoryRows() {
        val factory = FrameworkSQLiteOpenHelperFactory()
        val config = SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(null)
            .callback(object : SupportSQLiteOpenHelper.Callback(1) {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    db.execSQL(
                        "CREATE TABLE IF NOT EXISTS `player_profiles` (`playerId` TEXT NOT NULL PRIMARY KEY, `playerName` TEXT NOT NULL, `characterId` TEXT NOT NULL, `level` INTEGER NOT NULL, `experience` INTEGER NOT NULL, `coins` INTEGER NOT NULL, `currentLocation` TEXT NOT NULL, `createdAtMillis` INTEGER NOT NULL)"
                    )
                    db.execSQL(
                        "INSERT INTO `player_profiles` VALUES ('legacy_1', 'Legacy Hero', 'jade_scout', 3, 250, 120, 'Qinghe Village', 1000)"
                    )
                }
                override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
            })
            .build()
        val helper = factory.create(config)
        try {
            val supportDb = helper.writableDatabase
            DatabaseMigrations.MIGRATION_1_2.migrate(supportDb)
            supportDb.execSQL(
                "INSERT INTO `npc_memories` VALUES ('legacy_1', 'lin_xia', 40, 'greeted_lin_xia', 'm1', 2000)"
            )
            DatabaseMigrations.MIGRATION_2_3.migrate(supportDb)

            // Verify legacy v1 profile row survived v1->v2->v3 intact
            supportDb.query("SELECT playerName, coins FROM player_profiles WHERE playerId='legacy_1'").use { c ->
                assertTrue(c.moveToFirst())
                assertEquals("Legacy Hero", c.getString(0))
                assertEquals(120, c.getInt(1))
            }
            // Verify v2 npc_memories row survived v2->v3 intact
            supportDb.query("SELECT trustScore FROM npc_memories WHERE playerId='legacy_1' AND npcId='lin_xia'").use { c ->
                assertTrue(c.moveToFirst())
                assertEquals(40, c.getInt(0))
            }
            // Verify all v3 tables exist
            listOf(
                "inventory_items", "shop_transactions", "character_writing_progress",
                "grammar_lesson_progress", "dialogue_history", "world_state", "achievements"
            ).forEach { table ->
                supportDb.query("SELECT name FROM sqlite_master WHERE type='table' AND name='$table'").use { c ->
                    assertTrue("Expected migrated v3 table $table", c.moveToFirst())
                }
            }
        } finally {
            helper.close()
        }
    }
}
