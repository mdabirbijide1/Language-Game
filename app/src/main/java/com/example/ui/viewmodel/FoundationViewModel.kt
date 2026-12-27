package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.app.AppContainer
import com.example.core.events.GameDomainEvent
import com.example.core.model.AssistanceMode
import com.example.core.model.OrientationPreference
import com.example.features.language.HskLevelSummary
import com.example.features.npc.EmotionalChoice
import com.example.features.npc.EmotionalNpcCatalog
import com.example.features.progression.GameSave
import com.example.features.progression.PlayerProgress
import com.example.features.psychology.InitialMysteryClues
import com.example.features.psychology.SkillDimension
import com.example.features.quests.QuestCatalog
import com.example.features.quests.QuestEventMatcher
import com.example.features.quests.QuestStatus
import com.example.features.world.PersistentWorldState
import com.example.features.world.QingheWorldCatalog
import com.example.features.world.WorldMovementEngine
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

/**
 * Slim coordinator ViewModel for navigation, multi-profile save/restore, world exploration,
 * NPC dialogue progression, and quest event dispatching.
 * Settings, Learning, and Economy mutations live in dedicated ViewModels.
 */
class FoundationViewModel(
    private val container: AppContainer
) : ViewModel() {

    private val _uiState = MutableStateFlow(FoundationUiState())
    val uiState: StateFlow<FoundationUiState> = _uiState.asStateFlow()

    private var playerScopedJob: Job? = null
    private var observedPlayerId: String? = null
    private val backStack = ArrayDeque<AppRoute>()

    init {
        bootstrap()
    }

    private fun bootstrap() {
        viewModelScope.launch {
            container.vocabularyRepository.seedInitialVocabularyIfEmpty()
            val hasSave = container.progressionRepository.hasSavedGame()
            _uiState.update { it.copy(hasSavedGame = hasSave, isReady = true) }
        }
        viewModelScope.launch {
            container.settingsRepository.settingsFlow.collectLatest { settings ->
                container.audioController.applySettings(settings)
                _uiState.update { it.copy(settings = settings) }
            }
        }
        viewModelScope.launch {
            container.vocabularyRepository.observeAllVocabulary().collectLatest { vocab ->
                _uiState.update { current ->
                    current.copy(
                        vocabulary = vocab,
                        vocabularyCount = vocab.size,
                        hskSummaries = computeHskSummaries(vocab, current.learningRecords)
                    )
                }
            }
        }
        viewModelScope.launch {
            container.playerRepository.observeAllProfiles().collectLatest { profiles ->
                _uiState.update { it.copy(allProfiles = profiles) }
            }
        }
        viewModelScope.launch {
            container.progressionRepository.observeLatestSave().collectLatest { latest ->
                _uiState.update { it.copy(latestSave = latest, hasSavedGame = latest != null) }
            }
        }
        viewModelScope.launch {
            container.settingsRepository.activePlayerIdFlow.collectLatest { savedId ->
                val targetId = savedId ?: container.playerRepository.getActiveProfile()?.playerId
                if (!targetId.isNullOrBlank() && targetId != observedPlayerId) {
                    val exists = container.playerRepository.getProfileById(targetId)
                    if (exists != null) {
                        attachPlayerObservers(exists.playerId)
                    }
                }
            }
        }
    }

    private fun attachPlayerObservers(playerId: String) {
        observedPlayerId = playerId
        playerScopedJob?.cancel()
        playerScopedJob = viewModelScope.launch {
            // Ensure v1/v2 upgraded profiles receive newly added quests and starter world state safely
            container.questRepository.seedInitialQuests(playerId)
            container.economyRepository.seedStarterInventory(playerId)

            launch {
                container.playerRepository.observeProfileById(playerId).collectLatest { profile ->
                    _uiState.update { it.copy(activeProfile = profile) }
                }
            }
            launch {
                container.progressionRepository.observeProgress(playerId).collectLatest { prog ->
                    _uiState.update { it.copy(progress = prog) }
                }
            }
            launch {
                container.worldStateRepository.observeWorldState(playerId).collectLatest { ws ->
                    _uiState.update { it.copy(worldState = ws) }
                }
            }
            launch {
                container.worldStateRepository.observeDialogueHistory(playerId).collectLatest { dh ->
                    _uiState.update { it.copy(dialogueHistory = dh) }
                }
            }
            launch {
                container.learningRepository.observeRecords(playerId).collectLatest { records ->
                    _uiState.update { current ->
                        val summary = container.spacedRepetitionEngine.summarize(records)
                        current.copy(
                            learningRecords = records,
                            learningSummary = summary,
                            hskSummaries = computeHskSummaries(current.vocabulary, records)
                        )
                    }
                }
            }
            launch {
                container.questRepository.observeQuests(playerId).collectLatest { quests ->
                    _uiState.update { it.copy(quests = quests) }
                }
            }
            launch {
                container.emotionalNpcRepository.observeMemories(playerId).collectLatest { memories ->
                    _uiState.update { it.copy(npcMemories = memories) }
                }
            }
            launch {
                container.psychologyRepository.observeSkills(playerId).collectLatest { skills ->
                    _uiState.update { it.copy(skills = skills) }
                }
            }
            launch {
                container.psychologyRepository.observeDiscoveredClueIds(playerId).collectLatest { clues ->
                    _uiState.update { it.copy(discoveredClueIds = clues) }
                }
            }
            launch {
                container.psychologyRepository.observeCheckIns(playerId).collectLatest { checkIns ->
                    _uiState.update { it.copy(wellbeingCheckIns = checkIns) }
                }
            }
            launch {
                container.economyRepository.observeInventory(playerId).collectLatest { inv ->
                    _uiState.update { it.copy(inventory = inv) }
                }
            }
            launch {
                container.economyRepository.observeTransactions(playerId).collectLatest { txs ->
                    _uiState.update { it.copy(shopTransactions = txs) }
                }
            }
            launch {
                container.economyRepository.observeAchievementIds(playerId).collectLatest { achs ->
                    _uiState.update { it.copy(unlockedAchievementIds = achs) }
                }
            }
            launch {
                container.literacyRepository.observeWritingProgress(playerId).collectLatest { wp ->
                    _uiState.update { it.copy(writingProgress = wp) }
                }
            }
            launch {
                container.literacyRepository.observeGrammarProgress(playerId).collectLatest { gp ->
                    _uiState.update { it.copy(grammarProgress = gp) }
                }
            }
        }
    }

    private fun computeHskSummaries(
        vocab: List<com.example.features.language.VocabularyItem>,
        records: List<com.example.features.learning.LearningRecord>
    ): List<HskLevelSummary> {
        val learnedIds = records.filter { it.introduced }.map { it.vocabId }.toSet()
        return listOf(1, 2).map { level ->
            val levelWords = vocab.filter { it.hskLevel == level }
            HskLevelSummary(
                hskLevel = level,
                totalWords = levelWords.size,
                learnedWords = levelWords.count { it.vocabId in learnedIds }
            )
        }
    }

    // --- Navigation ---
    fun navigateTo(route: AppRoute) {
        val current = _uiState.value.currentRoute
        if (current != route) {
            backStack.addLast(current)
            _uiState.update { it.copy(currentRoute = route) }
        }
    }

    fun selectTab(tab: GameplayTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun selectLearnSubMode(mode: LearnSubMode) {
        _uiState.update { it.copy(learnSubMode = mode) }
    }

    fun navigateBack() {
        val previous = backStack.removeLastOrNull() ?: AppRoute.MainMenu
        _uiState.update { it.copy(currentRoute = previous, activeDialogueNpcId = null) }
    }

    // --- Multi-profile & Save Restoration ---
    fun createNewGame(name: String, characterId: String) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val profile = container.playerRepository.createNewPlayer(name, characterId)
            container.settingsRepository.setActivePlayerId(profile.playerId)
            container.progressionRepository.upsertProgress(
                PlayerProgress(
                    playerId = profile.playerId,
                    currentChapter = 1,
                    unlockedLocationsCsv = "qinghe_square,qinghe_market,qinghe_restaurant,qinghe_residential,qinghe_training",
                    totalPlayTimeSeconds = 0L,
                    questsCompletedCount = 0,
                    vocabMasteredCount = 0,
                    lastUpdatedMillis = now
                )
            )
            container.worldStateRepository.upsertWorldState(
                PersistentWorldState(
                    playerId = profile.playerId,
                    currentLocationId = "qinghe_square",
                    playerX = 4,
                    playerY = 4,
                    unlockedLocationsCsv = "qinghe_square,qinghe_market,qinghe_restaurant,qinghe_residential,qinghe_training",
                    collectedObjectIdsCsv = "",
                    updatedAtMillis = now
                )
            )
            container.progressionRepository.saveGameSnapshot(
                GameSave(
                    saveId = UUID.randomUUID().toString(),
                    playerId = profile.playerId,
                    slotName = "${profile.playerName} • Chapter 1",
                    locationId = "qinghe_square",
                    positionX = 4f,
                    positionY = 4f,
                    snapshotVersion = 3,
                    savedAtMillis = now
                )
            )
            container.learningRepository.seedStarterRecords(profile.playerId)
            container.questRepository.seedInitialQuests(profile.playerId)
            container.economyRepository.seedStarterInventory(profile.playerId)

            attachPlayerObservers(profile.playerId)
            backStack.clear()
            backStack.addLast(AppRoute.MainMenu)
            _uiState.update {
                it.copy(
                    currentRoute = AppRoute.GameHub,
                    activeTab = GameplayTab.EXPLORE,
                    hasSavedGame = true,
                    feedbackMessage = "Welcome to Qinghe Village (清河村), ${profile.playerName}!"
                )
            }
        }
    }

    fun continueSavedGame(playerId: String? = null) {
        viewModelScope.launch {
            val targetId = playerId
                ?: _uiState.value.activeProfile?.playerId
                ?: container.progressionRepository.getLatestSave()?.playerId
                ?: return@launch
            val profile = container.playerRepository.getProfileById(targetId) ?: return@launch
            container.settingsRepository.setActivePlayerId(profile.playerId)
            attachPlayerObservers(profile.playerId)
            backStack.clear()
            backStack.addLast(AppRoute.MainMenu)
            _uiState.update {
                it.copy(
                    currentRoute = AppRoute.GameHub,
                    activeTab = GameplayTab.EXPLORE,
                    feedbackMessage = "Welcome back, ${profile.playerName}!"
                )
            }
        }
    }

    fun saveCheckpointNow() {
        val state = _uiState.value
        val profile = state.activeProfile ?: return
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            container.progressionRepository.saveGameSnapshot(
                GameSave(
                    saveId = UUID.randomUUID().toString(),
                    playerId = profile.playerId,
                    slotName = "${profile.playerName} • ${QingheWorldCatalog.byId(state.activeAreaId).name}",
                    locationId = state.activeAreaId,
                    positionX = state.playerX.toFloat(),
                    positionY = state.playerY.toFloat(),
                    snapshotVersion = 3,
                    savedAtMillis = now
                )
            )
            _uiState.update { it.copy(feedbackMessage = "Progress saved safely at ${QingheWorldCatalog.byId(state.activeAreaId).name}.") }
        }
    }

    // --- Interactive 2D World ---
    fun movePlayer(dx: Int, dy: Int) {
        val state = _uiState.value
        val profile = state.activeProfile ?: return
        val area = QingheWorldCatalog.byId(state.activeAreaId)
        val (nx, ny) = WorldMovementEngine.tryMove(area, state.playerX, state.playerY, dx, dy)
        if (nx == state.playerX && ny == state.playerY) return

        viewModelScope.launch {
            val ws = state.worldState ?: PersistentWorldState(
                playerId = profile.playerId,
                currentLocationId = area.id,
                playerX = nx,
                playerY = ny,
                unlockedLocationsCsv = "qinghe_square,qinghe_market,qinghe_restaurant,qinghe_residential,qinghe_training",
                collectedObjectIdsCsv = "",
                updatedAtMillis = System.currentTimeMillis()
            )
            container.worldStateRepository.upsertWorldState(
                ws.copy(playerX = nx, playerY = ny, updatedAtMillis = System.currentTimeMillis())
            )
        }
    }

    fun enterArea(targetAreaId: String, spawnX: Int = 4, spawnY: Int = 4) {
        val state = _uiState.value
        val profile = state.activeProfile ?: return
        val area = QingheWorldCatalog.byId(targetAreaId)
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val ws = (state.worldState ?: PersistentWorldState(
                playerId = profile.playerId,
                currentLocationId = area.id,
                playerX = spawnX,
                playerY = spawnY,
                unlockedLocationsCsv = "qinghe_square,qinghe_market,qinghe_restaurant,qinghe_residential,qinghe_training",
                collectedObjectIdsCsv = "",
                updatedAtMillis = now
            )).copy(currentLocationId = area.id, playerX = spawnX, playerY = spawnY, updatedAtMillis = now)
            container.worldStateRepository.upsertWorldState(ws)
            container.playerRepository.updateProfile(profile.copy(currentLocation = "${area.name} (${area.zhName})"))
            onDomainEvent(GameDomainEvent.LocationEntered(area.id))
            postMessage("Entered ${area.name} (${area.zhName}).")
        }
    }

    fun openNpcDialogue(npcId: String) {
        val npc = EmotionalNpcCatalog.byId(npcId) ?: return
        _uiState.update {
            it.copy(
                activeDialogueNpcId = npcId,
                activeDialogueNodeId = npc.dialogueTree.startNodeId
            )
        }
        container.audioController.speakMandarin(npc.dialogueTree.nodes.firstOrNull()?.speakerZh.orEmpty())
    }

    fun closeNpcDialogue() {
        _uiState.update { it.copy(activeDialogueNpcId = null, activeDialogueNodeId = null) }
    }

    fun selectDialogueChoice(npcId: String, choice: EmotionalChoice) {
        val profile = _uiState.value.activeProfile ?: return
        val npc = EmotionalNpcCatalog.byId(npcId) ?: return
        viewModelScope.launch {
            val isNew = container.emotionalNpcRepository.recordMeaningfulChoice(
                playerId = profile.playerId,
                npcId = npcId,
                momentId = choice.id,
                trustDelta = choice.trustDelta,
                memoryTag = choice.memoryTagToRecord
            )
            container.psychologyRepository.recordSkillAttempt(
                playerId = profile.playerId,
                dimension = SkillDimension.SENTENCE_CONSTRUCTION,
                succeeded = choice.isLanguageMatch,
                independentUsage = choice.isLanguageMatch
            )
            container.audioController.playSfx(positive = choice.isLanguageMatch)
            val feedback = container.adaptiveDifficultyEngine.buildConstructiveFeedback(
                dimension = SkillDimension.SENTENCE_CONSTRUCTION,
                succeeded = choice.isLanguageMatch,
                targetPhraseZh = choice.zh,
                targetPinyin = choice.pinyin,
                targetMeaning = choice.en,
                customCoaching = if (!isNew && choice.trustDelta > 0) {
                    "${npc.identity.name} already remembers this moment. ${choice.feedbackCoaching}"
                } else {
                    choice.feedbackCoaching
                }
            )
            if (!choice.questEventId.isNullOrBlank()) {
                onDomainEvent(GameDomainEvent.DialogueChoiceRecorded(npcId, choice.questEventId))
            }
            if (choice.nextNodeId == null && choice.isLanguageMatch) {
                onDomainEvent(GameDomainEvent.ConversationCompleted(npcId, npc.dialogueTree.treeId, 1))
                container.worldStateRepository.upsertDialogueHistory(
                    com.example.features.world.DialogueHistoryRecord(
                        playerId = profile.playerId,
                        treeId = npc.dialogueTree.treeId,
                        currentNodeId = "done",
                        completed = true,
                        updatedAtMillis = System.currentTimeMillis()
                    )
                )
            }
            val nextMemoryTrust = (_uiState.value.npcMemories.find { it.npcId == npcId }?.trustScore ?: 0) +
                if (isNew) choice.trustDelta else 0
            if (npcId == "lin_xia" && nextMemoryTrust >= 35) {
                container.economyRepository.unlockAchievement(profile.playerId, "ach_friend_lin_xia")
            }
            recordSessionAction()
            _uiState.update {
                it.copy(
                    activeConstructiveFeedback = feedback,
                    activeDialogueNodeId = choice.nextNodeId
                )
            }
        }
    }

    fun selectNpcMomentChoice(npcId: String, momentId: String, choiceId: String) {
        val npc = EmotionalNpcCatalog.byId(npcId) ?: return
        val choice = npc.moment.choices.find { it.id == choiceId } ?: return
        selectDialogueChoice(npcId, choice)
    }

    fun discoverClue(clueId: String) {
        val profile = _uiState.value.activeProfile ?: return
        val clue = InitialMysteryClues.all.find { it.id == clueId } ?: return
        viewModelScope.launch {
            container.psychologyRepository.markClueDiscovered(profile.playerId, clueId)
            container.audioController.playSfx(positive = true)
            container.audioController.speakMandarin(clue.chineseInscription)
            onDomainEvent(GameDomainEvent.ClueRead(clueId, clue.locationId))
            val discoveredCount = (_uiState.value.discoveredClueIds + clueId).size
            if (discoveredCount >= 2) {
                container.economyRepository.unlockAchievement(profile.playerId, "ach_clue_hunter")
            }
            recordSessionAction()
            postMessage("Inscription decoded: ${clue.chineseInscription} — ${clue.literalMeaning}")
        }
    }

    // --- Event-Driven Quest Engine ---
    fun onDomainEvent(event: GameDomainEvent) {
        val profile = _uiState.value.activeProfile ?: return
        viewModelScope.launch {
            val currentQuests = _uiState.value.quests
            for (def in QuestCatalog.chapter1Quests) {
                val qp = currentQuests.find { it.questId == def.questId } ?: continue
                if (qp.status == QuestStatus.COMPLETED) continue
                if (!QuestEventMatcher.matches(def, event)) continue

                // Auto-activate available quest on first matching action
                val nextStep = (qp.currentStep + 1).coerceAtMost(qp.targetSteps)
                if (nextStep >= qp.targetSteps) {
                    val result = container.questRepository.completeQuestOnce(
                        playerId = profile.playerId,
                        questId = def.questId,
                        xpReward = def.xpReward,
                        coinReward = def.coinReward,
                        unlockQuestIds = def.unlockOnCompleteIds,
                        rewardItemId = def.rewardItemId,
                        rewardItemQty = def.rewardItemQty
                    )
                    if (result.granted) {
                        if (def.questId == "q_first_greeting") {
                            container.economyRepository.unlockAchievement(profile.playerId, "ach_first_step")
                        }
                        if (def.questId == "q_lantern_market_token") {
                            container.economyRepository.unlockAchievement(profile.playerId, "ach_lantern_token")
                        }
                        val levelText = if (result.leveledUp) " Level Up → Lv.${result.newLevel}!" else ""
                        postMessage("Quest Complete: ${def.title} (+${def.xpReward} XP, +${def.coinReward} coins)$levelText")
                    }
                } else {
                    container.questRepository.upsertQuest(
                        qp.copy(
                            status = QuestStatus.ACTIVE,
                            currentStep = nextStep,
                            updatedAtMillis = System.currentTimeMillis()
                        )
                    )
                }
            }
            if (event is GameDomainEvent.VocabPracticed) {
                val introduced = _uiState.value.learningRecords.count { it.introduced }
                if (introduced >= 10) container.economyRepository.unlockAchievement(profile.playerId, "ach_vocab_10")
                if (introduced >= 25) container.economyRepository.unlockAchievement(profile.playerId, "ach_vocab_25")
            }
            if (event is GameDomainEvent.GrammarCompleted) {
                val doneCount = _uiState.value.grammarProgress.count { it.completed }
                if (doneCount >= 3) container.economyRepository.unlockAchievement(profile.playerId, "ach_grammar_3")
            }
        }
    }

    fun submitWellbeingCheckIn(rating: Int, feeling: String, note: String) {
        val profile = _uiState.value.activeProfile ?: return
        viewModelScope.launch {
            container.psychologyRepository.submitWellbeingCheckIn(profile.playerId, rating, feeling, note)
            postMessage("Thank you for reflecting! There is no pressure — learn at your own calm pace.")
        }
    }

    fun clearConstructiveFeedback() {
        _uiState.update { it.copy(activeConstructiveFeedback = null) }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(feedbackMessage = null) }
    }

    fun postMessage(message: String) {
        _uiState.update { it.copy(feedbackMessage = message) }
    }

    private fun recordSessionAction() {
        val nextCount = _uiState.value.sessionActionsCount + 1
        val reminder = container.adaptiveDifficultyEngine.recommendBreakMessage(nextCount)
        _uiState.update { it.copy(sessionActionsCount = nextCount, breakReminderMessage = reminder) }
    }

    // Settings pass-throughs for convenience inside simple screens
    fun setMusicVolume(v: Float) { viewModelScope.launch { container.settingsRepository.updateMusicVolume(v) } }
    fun setSfxVolume(v: Float) { viewModelScope.launch { container.settingsRepository.updateSfxVolume(v) } }
    fun setShowPinyin(b: Boolean) { viewModelScope.launch { container.settingsRepository.updateShowPinyin(b) } }
    fun setShowEnglish(b: Boolean) { viewModelScope.launch { container.settingsRepository.updateShowEnglish(b) } }
    fun setShowToneMarks(b: Boolean) { viewModelScope.launch { container.settingsRepository.updateShowToneMarks(b) } }
    fun setAssistanceMode(m: AssistanceMode) { viewModelScope.launch { container.settingsRepository.updateAssistanceMode(m) } }
    fun setOrientationPreference(p: OrientationPreference) { viewModelScope.launch { container.settingsRepository.updateOrientationPreference(p) } }
    fun resetSettingsToDefault() { viewModelScope.launch { container.settingsRepository.resetDefaults() } }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return FoundationViewModel(container) as T
                }
            }
    }
}
