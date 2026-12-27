package com.example.features.audio

import com.example.core.model.GameSettings

/**
 * Clean audio control contract prepared for background music, SFX, and Mandarin TTS in Milestone 2.
 */
interface AudioController {
    fun applySettings(settings: GameSettings)
    fun speakMandarin(textZh: String, slow: Boolean = false)
    fun release()
}
