package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.core.model.AssistanceMode
import com.example.core.model.OrientationPreference
import com.example.data.local.datastore.DataStoreSettingsRepository
import com.example.data.local.db.GameDatabase
import com.example.data.repository.RoomLearningRepository
import com.example.data.repository.RoomPlayerRepository
import com.example.data.repository.RoomProgressionRepository
import com.example.data.repository.RoomQuestRepository
import com.example.data.repository.RoomVocabularyRepository
import com.example.features.player.PlayerProfile
import com.example.features.progression.GameSave
import com.example.features.progression.PlayerProgress
import com.example.ui.screens.MainMenuScreen
import com.example.ui.theme.MandarinAdventureTheme
import com.example.ui.viewmodel.FoundationUiState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Milestone1RobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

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
    fun roomDatabasePersistsProfileSaveProgressVocabLearningAndQuests() = runTest {
        val playerRepo = RoomPlayerRepository(db.playerDao(), db.profileQueryDao())
        val progRepo = RoomProgressionRepository(db.progressionDao(), db.profileQueryDao())
        val vocabRepo = RoomVocabularyRepository(db.vocabularyDao())
        val learnRepo = RoomLearningRepository(db.learningDao())
        val questRepo = RoomQuestRepository(db, db.questDao(), db.profileQueryDao(), db.playerDao(), db.economyDao())

        assertFalse(progRepo.hasSavedGame())

        vocabRepo.seedInitialVocabularyIfEmpty()
        val seededVocab = vocabRepo.observeAllVocabulary().first()
        assertTrue("Expected 100+ curriculum vocabulary entries to be seeded", seededVocab.size >= 100)

        val profile = playerRepo.createNewPlayer("Mei Lin", "lantern_scholar")
        assertEquals("Mei Lin", profile.playerName)
        assertEquals("lantern_scholar", profile.characterId)
        assertEquals(1, profile.level)
        assertTrue(profile.playerId.isNotBlank())

        progRepo.upsertProgress(
            PlayerProgress(
                playerId = profile.playerId,
                currentChapter = 1,
                unlockedLocationsCsv = "qinghe_square,qinghe_market",
                totalPlayTimeSeconds = 0L,
                questsCompletedCount = 0,
                vocabMasteredCount = 0,
                lastUpdatedMillis = 123456L
            )
        )
        progRepo.saveGameSnapshot(
            GameSave(
                saveId = "save_1",
                playerId = profile.playerId,
                slotName = "Auto Save",
                locationId = "qinghe_square",
                positionX = 4f,
                positionY = 4f,
                snapshotVersion = 3,
                savedAtMillis = 123456L
            )
        )

        assertTrue(progRepo.hasSavedGame())
        val loadedSave = progRepo.getLatestSave()
        assertNotNull(loadedSave)
        assertEquals(profile.playerId, loadedSave!!.playerId)

        learnRepo.seedStarterRecords(profile.playerId)
        val records = learnRepo.observeRecords(profile.playerId).first()
        assertTrue("Expected starter learning records", records.size >= 2)

        questRepo.seedInitialQuests(profile.playerId)
        val quests = questRepo.observeQuests(profile.playerId).first()
        assertTrue("Expected 15+ Chapter 1 quests", quests.size >= 15)
    }

    @Test
    fun dataStorePersistsAllSettingsAcrossReads() = runTest {
        val repo = DataStoreSettingsRepository(context)
        repo.updateMusicVolume(0.35f)
        repo.updateSfxVolume(0.6f)
        repo.updateShowPinyin(false)
        repo.updateShowEnglish(false)
        repo.updateShowToneMarks(true)
        repo.updateAssistanceMode(AssistanceMode.IMMERSION)
        repo.updateOrientationPreference(OrientationPreference.LANDSCAPE)

        val saved = repo.settingsFlow.first()
        assertEquals(0.35f, saved.musicVolume, 0.01f)
        assertEquals(0.6f, saved.sfxVolume, 0.01f)
        assertFalse(saved.textAssistance.showPinyin)
        assertFalse(saved.textAssistance.showEnglishTranslations)
        assertTrue(saved.textAssistance.showToneMarks)
        assertEquals(AssistanceMode.IMMERSION, saved.assistanceMode)
        assertEquals(OrientationPreference.LANDSCAPE, saved.orientationPreference)
    }

    @Test
    fun mainMenuDisablesContinueWithoutSaveAndEnablesWithSave() {
        var newGameClicks = 0
        composeRule.setContent {
            MandarinAdventureTheme {
                MainMenuScreen(
                    state = FoundationUiState(isReady = true),
                    onNewGame = { newGameClicks++ },
                    onContinue = {},
                    onSettings = {},
                    onLanguageProgress = {},
                    onCredits = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Mandarin Adventure").assertIsDisplayed()
        composeRule.onNodeWithTag("menu_continue_button").assertIsNotEnabled()
        composeRule.onNodeWithTag("menu_new_game_button").assertIsEnabled().performClick()
        assertEquals(1, newGameClicks)
    }

    @Test
    fun mainMenuEnablesContinueWhenSaveExists() {
        var continueClicked = false
        val profile = PlayerProfile(
            playerId = "p1",
            playerName = "Kai",
            characterId = "jade_scout",
            level = 2,
            experience = 120,
            coins = 80,
            currentLocation = "Qinghe Village (清河村)",
            createdAtMillis = 1_000_000L
        )
        val save = GameSave("s1", "p1", "Auto Save", "qinghe_square", 4f, 4f, 3, 1_000_500L)
        composeRule.setContent {
            MandarinAdventureTheme {
                MainMenuScreen(
                    state = FoundationUiState(isReady = true, hasSavedGame = true, activeProfile = profile, latestSave = save),
                    onNewGame = {},
                    onContinue = { continueClicked = true },
                    onSettings = {},
                    onLanguageProgress = {},
                    onCredits = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("menu_continue_button").assertIsEnabled().performClick()
        assertTrue(continueClicked)
    }
}
