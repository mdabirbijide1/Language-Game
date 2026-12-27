package com.example.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.features.audio.AudioStatus
import com.example.features.audio.SpeechRecognitionUiState
import com.example.features.learning.LearningRecord
import com.example.features.learning.ReviewQuality
import com.example.features.npc.EmotionalChoice
import com.example.features.psychology.SkillDimension
import com.example.features.world.QingheWorldCatalog
import com.example.ui.viewmodel.FoundationUiState
import com.example.ui.viewmodel.GameplayTab
import com.example.ui.viewmodel.LearnSubMode

@Composable
fun GameHubScreen(
    state: FoundationUiState,
    audioStatus: AudioStatus,
    speechState: SpeechRecognitionUiState,
    onSelectTab: (GameplayTab) -> Unit,
    onSelectLearnSubMode: (LearnSubMode) -> Unit,
    onSaveNow: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenShop: (String) -> Unit,
    onOpenNpcJournal: () -> Unit,
    onOpenLanguageProgress: () -> Unit,
    onOpenCredits: () -> Unit,
    onMoveStep: (Int, Int) -> Unit,
    onEnterArea: (String, Int, Int) -> Unit,
    onOpenNpcDialogue: (String) -> Unit,
    onCloseDialogue: () -> Unit,
    onSelectDialogueChoice: (String, EmotionalChoice) -> Unit,
    onDiscoverClue: (String) -> Unit,
    onSpeak: (String, Boolean) -> Unit,
    onReviewVocab: (com.example.features.language.VocabularyItem, LearningRecord?, ReviewQuality, SkillDimension) -> Unit,
    onStartSpeech: (String) -> Unit,
    onStopSpeech: () -> Unit,
    onRecordSpeaking: (String, Boolean) -> Unit,
    onResetSpeech: () -> Unit,
    onReadingResult: (String, Boolean) -> Unit,
    onWritingSave: (String, Int) -> Unit,
    onGrammarResult: (String, Boolean) -> Unit,
    onUseItem: (String) -> Unit,
    onClearConstructiveFeedback: () -> Unit,
    onPostMessage: (String) -> Unit
) {
    val area = QingheWorldCatalog.byId(state.activeAreaId)
    val profile = state.activeProfile

    Scaffold(
        topBar = {
            Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, shadowElevation = 1.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${area.zhName} · ${area.name}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Lv.${profile?.level ?: 1} • ${profile?.coins ?: 0} coins • ${state.learningSummary.totalIntroduced} words",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onSaveNow, modifier = Modifier.testTag("hub_save_btn")) {
                        Icon(Icons.Default.Save, contentDescription = "Save game")
                    }
                    Spacer(Modifier.width(2.dp))
                    IconButton(onClick = onOpenSettings, modifier = Modifier.testTag("hub_settings_btn")) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar {
                GameplayTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = state.activeTab == tab,
                        onClick = { onSelectTab(tab) },
                        icon = {
                            Icon(
                                imageVector = when (tab) {
                                    GameplayTab.EXPLORE -> Icons.Default.Explore
                                    GameplayTab.QUESTS -> Icons.AutoMirrored.Filled.Assignment
                                    GameplayTab.LEARN -> Icons.Default.MenuBook
                                    GameplayTab.INVENTORY -> Icons.Default.Backpack
                                    GameplayTab.CHARACTER -> Icons.Default.Person
                                },
                                contentDescription = tab.label
                            )
                        },
                        label = { Text(tab.label, maxLines = 1) },
                        modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                    )
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (state.activeTab) {
                GameplayTab.EXPLORE -> ExploreTab(
                    state = state,
                    onMoveStep = onMoveStep,
                    onEnterArea = onEnterArea,
                    onOpenNpcDialogue = onOpenNpcDialogue,
                    onCloseDialogue = onCloseDialogue,
                    onSelectDialogueChoice = onSelectDialogueChoice,
                    onOpenShop = onOpenShop,
                    onDiscoverClue = onDiscoverClue,
                    onOpenLearnMode = { mode ->
                        onSelectLearnSubMode(mode)
                        onSelectTab(GameplayTab.LEARN)
                    },
                    onSpeak = onSpeak,
                    onClearFeedback = onClearConstructiveFeedback,
                    onShowLockedRegionMsg = onPostMessage
                )
                GameplayTab.QUESTS -> QuestsTab(state = state)
                GameplayTab.LEARN -> LearnTab(
                    state = state,
                    audioStatus = audioStatus,
                    speechState = speechState,
                    onSelectSubMode = onSelectLearnSubMode,
                    onSpeak = onSpeak,
                    onReviewVocab = onReviewVocab,
                    onStartSpeech = onStartSpeech,
                    onStopSpeech = onStopSpeech,
                    onRecordSpeaking = onRecordSpeaking,
                    onResetSpeech = onResetSpeech,
                    onReadingResult = onReadingResult,
                    onWritingSave = onWritingSave,
                    onGrammarResult = onGrammarResult
                )
                GameplayTab.INVENTORY -> InventoryTab(
                    state = state,
                    onUseItem = onUseItem,
                    onOpenShop = onOpenShop
                )
                GameplayTab.CHARACTER -> CharacterTab(
                    state = state,
                    onOpenNpcJournal = onOpenNpcJournal,
                    onOpenLanguageProgress = onOpenLanguageProgress,
                    onOpenSettings = onOpenSettings,
                    onOpenCredits = onOpenCredits
                )
            }
        }
    }
}
