package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.model.AssistanceMode
import com.example.core.model.GameSettings
import com.example.core.model.OrientationPreference
import com.example.data.local.datastore.SettingsRepository
import com.example.features.audio.AudioController
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Focused ViewModel for audio, text-assistance, and display settings persisted via DataStore.
 */
class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val audioController: AudioController
) : ViewModel() {

    val settings: StateFlow<GameSettings> = settingsRepository.settingsFlow
        .onEach { audioController.applySettings(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), GameSettings())

    fun setMusicVolume(v: Float) {
        viewModelScope.launch { settingsRepository.updateMusicVolume(v) }
    }

    fun setSfxVolume(v: Float) {
        viewModelScope.launch { settingsRepository.updateSfxVolume(v) }
    }

    fun setShowPinyin(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.updateShowPinyin(enabled) }
    }

    fun setShowEnglish(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.updateShowEnglish(enabled) }
    }

    fun setShowToneMarks(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.updateShowToneMarks(enabled) }
    }

    fun setAssistanceMode(mode: AssistanceMode) {
        viewModelScope.launch { settingsRepository.updateAssistanceMode(mode) }
    }

    fun setOrientationPreference(pref: OrientationPreference) {
        viewModelScope.launch { settingsRepository.updateOrientationPreference(pref) }
    }

    fun resetDefaults() {
        viewModelScope.launch { settingsRepository.resetDefaults() }
    }
}
