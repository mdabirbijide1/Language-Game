package com.example

import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.app.AppNavigation
import com.example.app.MandarinAdventureApp
import com.example.core.model.OrientationPreference
import com.example.ui.theme.MandarinAdventureTheme
import com.example.ui.viewmodel.EconomyViewModel
import com.example.ui.viewmodel.FoundationViewModel
import com.example.ui.viewmodel.LearnViewModel
import com.example.ui.viewmodel.SettingsViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appContainer = (application as MandarinAdventureApp).container

        setContent {
            MandarinAdventureTheme {
                val foundationViewModel: FoundationViewModel = viewModel(
                    factory = FoundationViewModel.factory(appContainer)
                )
                val learnViewModel: LearnViewModel = viewModel(
                    factory = viewModelFactory {
                        initializer {
                            LearnViewModel(
                                learningRepository = appContainer.learningRepository,
                                literacyRepository = appContainer.literacyRepository,
                                psychologyRepository = appContainer.psychologyRepository,
                                economyRepository = appContainer.economyRepository,
                                sm2Engine = appContainer.spacedRepetitionEngine,
                                audioController = appContainer.audioController,
                                speechHelper = appContainer.speechHelper
                            )
                        }
                    }
                )
                val economyViewModel: EconomyViewModel = viewModel(
                    factory = viewModelFactory {
                        initializer {
                            EconomyViewModel(
                                economyRepository = appContainer.economyRepository,
                                audioController = appContainer.audioController
                            )
                        }
                    }
                )
                val settingsViewModel: SettingsViewModel = viewModel(
                    factory = viewModelFactory {
                        initializer {
                            SettingsViewModel(
                                settingsRepository = appContainer.settingsRepository,
                                audioController = appContainer.audioController
                            )
                        }
                    }
                )
                AppNavigation(
                    viewModel = foundationViewModel,
                    learnViewModel = learnViewModel,
                    economyViewModel = economyViewModel,
                    settingsViewModel = settingsViewModel,
                    onApplyOrientation = ::applyOrientationPreference
                )
            }
        }
    }

    private fun applyOrientationPreference(preference: OrientationPreference) {
        val target = when (preference) {
            OrientationPreference.SYSTEM -> ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            OrientationPreference.PORTRAIT -> ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            OrientationPreference.LANDSCAPE -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        }
        if (requestedOrientation != target) {
            requestedOrientation = target
        }
    }
}
