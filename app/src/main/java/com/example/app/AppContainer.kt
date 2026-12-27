package com.example.app

import android.content.Context
import com.example.data.local.datastore.DataStoreSettingsRepository
import com.example.data.local.datastore.SettingsRepository
import com.example.data.local.db.GameDatabase
import com.example.data.repository.PsychologyRepository
import com.example.data.repository.RoomEconomyRepository
import com.example.data.repository.RoomEmotionalNpcRepository
import com.example.data.repository.RoomLearningRepository
import com.example.data.repository.RoomLiteracyRepository
import com.example.data.repository.RoomPlayerRepository
import com.example.data.repository.RoomProgressionRepository
import com.example.data.repository.RoomPsychologyRepository
import com.example.data.repository.RoomQuestRepository
import com.example.data.repository.RoomVocabularyRepository
import com.example.data.repository.RoomWorldStateRepository
import com.example.features.audio.AndroidAudioController
import com.example.features.audio.MandarinSpeechHelper
import com.example.features.inventory.EconomyRepository
import com.example.features.language.LiteracyRepository
import com.example.features.language.VocabularyRepository
import com.example.features.learning.LearningRepository
import com.example.features.learning.SpacedRepetitionEngine
import com.example.features.npc.EmotionalNpcRepository
import com.example.features.player.PlayerRepository
import com.example.features.progression.ProgressionRepository
import com.example.features.psychology.AdaptiveDifficultyEngine
import com.example.features.quests.QuestRepository
import com.example.features.world.WorldStateRepository

interface AppContainer {
    val playerRepository: PlayerRepository
    val progressionRepository: ProgressionRepository
    val vocabularyRepository: VocabularyRepository
    val learningRepository: LearningRepository
    val questRepository: QuestRepository
    val settingsRepository: SettingsRepository
    val emotionalNpcRepository: EmotionalNpcRepository
    val psychologyRepository: PsychologyRepository
    val economyRepository: EconomyRepository
    val worldStateRepository: WorldStateRepository
    val literacyRepository: LiteracyRepository
    val adaptiveDifficultyEngine: AdaptiveDifficultyEngine
    val spacedRepetitionEngine: SpacedRepetitionEngine
    val audioController: AndroidAudioController
    val speechHelper: MandarinSpeechHelper
}

class DefaultAppContainer(context: Context) : AppContainer {
    private val appContext = context.applicationContext
    private val database: GameDatabase by lazy { GameDatabase.getInstance(appContext) }

    override val adaptiveDifficultyEngine: AdaptiveDifficultyEngine by lazy {
        AdaptiveDifficultyEngine()
    }
    override val spacedRepetitionEngine: SpacedRepetitionEngine by lazy {
        SpacedRepetitionEngine()
    }
    override val playerRepository: PlayerRepository by lazy {
        RoomPlayerRepository(database.playerDao(), database.profileQueryDao())
    }
    override val progressionRepository: ProgressionRepository by lazy {
        RoomProgressionRepository(database.progressionDao(), database.profileQueryDao())
    }
    override val vocabularyRepository: VocabularyRepository by lazy {
        RoomVocabularyRepository(database.vocabularyDao())
    }
    override val learningRepository: LearningRepository by lazy {
        RoomLearningRepository(database.learningDao())
    }
    override val questRepository: QuestRepository by lazy {
        RoomQuestRepository(
            database = database,
            dao = database.questDao(),
            queryDao = database.profileQueryDao(),
            playerDao = database.playerDao(),
            economyDao = database.economyDao()
        )
    }
    override val settingsRepository: SettingsRepository by lazy {
        DataStoreSettingsRepository(appContext)
    }
    override val emotionalNpcRepository: EmotionalNpcRepository by lazy {
        RoomEmotionalNpcRepository(database.npcMemoryDao())
    }
    override val psychologyRepository: PsychologyRepository by lazy {
        RoomPsychologyRepository(database.psychologyDao(), adaptiveDifficultyEngine)
    }
    override val economyRepository: EconomyRepository by lazy {
        RoomEconomyRepository(database, database.economyDao(), database.playerDao(), database.profileQueryDao())
    }
    override val worldStateRepository: WorldStateRepository by lazy {
        RoomWorldStateRepository(database.worldStateDao())
    }
    override val literacyRepository: LiteracyRepository by lazy {
        RoomLiteracyRepository(database.literacyDao())
    }
    override val audioController: AndroidAudioController by lazy {
        AndroidAudioController(appContext)
    }
    override val speechHelper: MandarinSpeechHelper by lazy {
        MandarinSpeechHelper(appContext)
    }
}
