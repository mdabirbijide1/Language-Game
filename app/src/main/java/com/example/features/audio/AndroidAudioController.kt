package com.example.features.audio

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Bundle
import android.speech.tts.TextToSpeech
import com.example.core.model.GameSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

enum class TtsAvailability {
    INITIALIZING,
    READY,
    VOICE_MISSING,
    UNAVAILABLE
}

data class AudioStatus(
    val ttsAvailability: TtsAvailability = TtsAvailability.INITIALIZING,
    val lastMessage: String? = null,
    val musicVolume: Float = 0.7f,
    val sfxVolume: Float = 0.85f
)

/**
 * Offline-first AudioController backed by Android TextToSpeech (zh-CN) and light SFX feedback.
 * Honestly reports voice availability — never pretends Mandarin audio played if unavailable.
 */
class AndroidAudioController(context: Context) : AudioController {
    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private var settings: GameSettings = GameSettings()
    private var lastSpokenZh: String = ""
    private var released: Boolean = false

    private val _status = MutableStateFlow(AudioStatus())
    val status: StateFlow<AudioStatus> = _status.asStateFlow()

    init {
        try {
            tts = TextToSpeech(appContext) { initResult ->
                if (released) return@TextToSpeech
                if (initResult == TextToSpeech.SUCCESS) {
                    val langResult = tts?.setLanguage(Locale.SIMPLIFIED_CHINESE)
                    when (langResult) {
                        TextToSpeech.LANG_MISSING_DATA, TextToSpeech.LANG_NOT_SUPPORTED -> {
                            _status.value = _status.value.copy(
                                ttsAvailability = TtsAvailability.VOICE_MISSING,
                                lastMessage = "Mandarin (zh-CN) TTS voice data is not installed on this device."
                            )
                        }
                        else -> {
                            _status.value = _status.value.copy(
                                ttsAvailability = TtsAvailability.READY,
                                lastMessage = null
                            )
                        }
                    }
                } else {
                    _status.value = _status.value.copy(
                        ttsAvailability = TtsAvailability.UNAVAILABLE,
                        lastMessage = "Text-to-Speech engine is unavailable on this device."
                    )
                }
            }
        } catch (_: Throwable) {
            _status.value = _status.value.copy(
                ttsAvailability = TtsAvailability.UNAVAILABLE,
                lastMessage = "Text-to-Speech could not be initialized."
            )
        }
    }

    override fun applySettings(settings: GameSettings) {
        this.settings = settings
        _status.value = _status.value.copy(
            musicVolume = settings.musicVolume,
            sfxVolume = settings.sfxVolume
        )
    }

    override fun speakMandarin(textZh: String, slow: Boolean) {
        if (textZh.isBlank()) return
        lastSpokenZh = textZh
        val engine = tts
        if (engine == null || _status.value.ttsAvailability != TtsAvailability.READY) {
            return
        }
        try {
            engine.setSpeechRate(if (slow) 0.65f else 0.92f)
            val params = Bundle().apply {
                putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, settings.sfxVolume.coerceIn(0f, 1f))
            }
            engine.speak(textZh, TextToSpeech.QUEUE_FLUSH, params, "mandarin_${System.currentTimeMillis()}")
        } catch (_: Throwable) {
            _status.value = _status.value.copy(
                lastMessage = "Audio playback could not start on this device."
            )
        }
    }

    fun replayLast(slow: Boolean = false) {
        if (lastSpokenZh.isNotBlank()) {
            speakMandarin(lastSpokenZh, slow = slow)
        }
    }

    fun playSfx(positive: Boolean = true) {
        val vol = (settings.sfxVolume * 70f).toInt().coerceIn(0, 100)
        if (vol <= 0) return
        try {
            val toneGen = ToneGenerator(AudioManager.STREAM_MUSIC, vol)
            val tone = if (positive) ToneGenerator.TONE_PROP_BEEP else ToneGenerator.TONE_PROP_NACK
            toneGen.startTone(tone, 80)
            toneGen.release()
        } catch (_: Throwable) {
            // Silently ignore on headless/test devices without audio sink
        }
    }

    override fun release() {
        released = true
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Throwable) {
            // Ignore shutdown issues
        }
        tts = null
    }
}
