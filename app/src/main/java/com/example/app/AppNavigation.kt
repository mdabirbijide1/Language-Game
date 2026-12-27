package com.example.app

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.model.OrientationPreference
import com.example.features.player.PlayerCreationScreen
import com.example.ui.screens.CreditsScreen
import com.example.ui.screens.GameHubScreen
import com.example.ui.screens.LanguageProgressScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.NpcJournalScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.viewmodel.AppRoute
import com.example.ui.viewmodel.EconomyViewModel
import com.example.ui.viewmodel.FoundationViewModel
import com.example.ui.viewmodel.LearnViewModel
import com.example.ui.viewmodel.SettingsViewModel

@Composable
fun AppNavigation(
    viewModel: FoundationViewModel,
    learnViewModel: LearnViewModel,
    economyViewModel: EconomyViewModel,
    settingsViewModel: SettingsViewModel,
    onApplyOrientation: (OrientationPreference) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val audioStatus by learnViewModel.audioStatus.collectAsStateWithLifecycle()
    val speechState by learnViewModel.speechState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.settings.orientationPreference) {
        onApplyOrientation(state.settings.orientationPreference)
    }

    LaunchedEffect(state.feedbackMessage) {
        val msg = state.feedbackMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    BackHandler(enabled = state.currentRoute != AppRoute.MainMenu) {
        viewModel.navigateBack()
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        if (!state.isReady) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
            return@Scaffold
        }

        AnimatedContent(
            targetState = state.currentRoute,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "app_route_transition",
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) { route ->
            when (route) {
                AppRoute.MainMenu -> MainMenuScreen(
                    state = state,
                    onNewGame = { viewModel.navigateTo(AppRoute.NewGame) },
                    onContinue = { viewModel.continueSavedGame() },
                    onSelectProfile = { playerId -> viewModel.continueSavedGame(playerId) },
                    onSettings = { viewModel.navigateTo(AppRoute.Settings) },
                    onLanguageProgress = { viewModel.navigateTo(AppRoute.LanguageProgress) },
                    onCredits = { viewModel.navigateTo(AppRoute.Credits) }
                )
                AppRoute.NewGame -> PlayerCreationScreen(
                    hasExistingSave = state.hasSavedGame,
                    onCreateProfile = viewModel::createNewGame,
                    onBack = viewModel::navigateBack
                )
                AppRoute.GameHub -> GameHubScreen(
                    state = state,
                    audioStatus = audioStatus,
                    speechState = speechState,
                    onSelectTab = viewModel::selectTab,
                    onSelectLearnSubMode = viewModel::selectLearnSubMode,
                    onSaveNow = viewModel::saveCheckpointNow,
                    onOpenSettings = { viewModel.navigateTo(AppRoute.Settings) },
                    onOpenShop = { shopId -> viewModel.navigateTo(AppRoute.Shop(shopId)) },
                    onOpenNpcJournal = { viewModel.navigateTo(AppRoute.NpcJournal) },
                    onOpenLanguageProgress = { viewModel.navigateTo(AppRoute.LanguageProgress) },
                    onOpenCredits = { viewModel.navigateTo(AppRoute.Credits) },
                    onMoveStep = viewModel::movePlayer,
                    onEnterArea = viewModel::enterArea,
                    onOpenNpcDialogue = viewModel::openNpcDialogue,
                    onCloseDialogue = viewModel::closeNpcDialogue,
                    onSelectDialogueChoice = viewModel::selectDialogueChoice,
                    onDiscoverClue = viewModel::discoverClue,
                    onSpeak = learnViewModel::speak,
                    onReviewVocab = { vocab, rec, quality, dim ->
                        val pid = state.activeProfile?.playerId ?: return@GameHubScreen
                        learnViewModel.reviewVocab(pid, vocab, rec, quality, dim, viewModel::onDomainEvent)
                    },
                    onStartSpeech = learnViewModel::startSpeechPractice,
                    onStopSpeech = learnViewModel::stopSpeechPractice,
                    onRecordSpeaking = { phrase, matched ->
                        val pid = state.activeProfile?.playerId ?: return@GameHubScreen
                        learnViewModel.recordSpeakingPractice(pid, phrase, matched, viewModel::onDomainEvent)
                    },
                    onResetSpeech = learnViewModel::resetSpeechState,
                    onReadingResult = { passageId, ok ->
                        val pid = state.activeProfile?.playerId ?: return@GameHubScreen
                        learnViewModel.recordReadingResult(pid, passageId, ok, viewModel::onDomainEvent)
                    },
                    onWritingSave = { hanzi, acc ->
                        val pid = state.activeProfile?.playerId ?: return@GameHubScreen
                        learnViewModel.recordWritingPractice(pid, hanzi, acc, viewModel::onDomainEvent)
                    },
                    onGrammarResult = { lessonId, ok ->
                        val pid = state.activeProfile?.playerId ?: return@GameHubScreen
                        learnViewModel.recordGrammarLesson(pid, lessonId, ok, viewModel::onDomainEvent)
                    },
                    onUseItem = { itemId ->
                        val pid = state.activeProfile?.playerId ?: return@GameHubScreen
                        economyViewModel.useItem(pid, itemId, viewModel::postMessage)
                    },
                    onClearConstructiveFeedback = viewModel::clearConstructiveFeedback,
                    onPostMessage = viewModel::postMessage
                )
                is AppRoute.Shop -> ShopScreen(
                    shopId = route.shopId,
                    state = state,
                    onBuyItem = { sId, itemId ->
                        val pid = state.activeProfile?.playerId ?: return@ShopScreen
                        economyViewModel.buyItem(pid, sId, itemId, viewModel::postMessage, viewModel::onDomainEvent)
                    },
                    onSpeak = { learnViewModel.speak(it, false) },
                    onBack = viewModel::navigateBack
                )
                AppRoute.NpcJournal -> NpcJournalScreen(
                    state = state,
                    onSelectChoice = { npc, choice -> viewModel.selectDialogueChoice(npc.identity.id, choice) },
                    onClearCoaching = viewModel::clearConstructiveFeedback,
                    onBack = viewModel::navigateBack
                )
                AppRoute.Settings -> SettingsScreen(
                    settings = state.settings,
                    onMusicVolume = settingsViewModel::setMusicVolume,
                    onSfxVolume = settingsViewModel::setSfxVolume,
                    onTogglePinyin = settingsViewModel::setShowPinyin,
                    onToggleEnglish = settingsViewModel::setShowEnglish,
                    onToggleToneMarks = settingsViewModel::setShowToneMarks,
                    onSelectAssistanceMode = settingsViewModel::setAssistanceMode,
                    onSelectOrientation = settingsViewModel::setOrientationPreference,
                    onResetDefaults = settingsViewModel::resetDefaults,
                    onBack = viewModel::navigateBack
                )
                AppRoute.LanguageProgress -> LanguageProgressScreen(
                    state = state,
                    onSubmitCheckIn = viewModel::submitWellbeingCheckIn,
                    onBack = viewModel::navigateBack
                )
                AppRoute.Credits -> CreditsScreen(onBack = viewModel::navigateBack)
            }
        }
    }
}
