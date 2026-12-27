package com.example.features.audio

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed interface SpeechRecognitionUiState {
    data object Idle : SpeechRecognitionUiState
    data object Listening : SpeechRecognitionUiState
    data class Result(val transcript: String, val matchesTarget: Boolean) : SpeechRecognitionUiState
    data class Unavailable(val reason: String) : SpeechRecognitionUiState
    data class Error(val message: String) : SpeechRecognitionUiState
}

/**
 * Honest wrapper around Android SpeechRecognizer (zh-CN).
 * Does NOT fabricate tone-accuracy scores from plain speech transcription.
 * Requests microphone only when user explicitly triggers speaking practice.
 */
class MandarinSpeechHelper(private val context: Context) {
    private val appContext = context.applicationContext
    private var recognizer: SpeechRecognizer? = null

    private val _state = MutableStateFlow<SpeechRecognitionUiState>(SpeechRecognitionUiState.Idle)
    val state: StateFlow<SpeechRecognitionUiState> = _state.asStateFlow()

    fun isAvailable(): Boolean = try {
        SpeechRecognizer.isRecognitionAvailable(appContext)
    } catch (_: Throwable) {
        false
    }

    fun startListening(expectedPhraseZh: String) {
        if (!isAvailable()) {
            _state.value = SpeechRecognitionUiState.Unavailable(
                "Speech recognition service is unavailable on this device. You can still use audio playback and self-check mode."
            )
            return
        }
        stopListening()
        try {
            val sr = SpeechRecognizer.createSpeechRecognizer(appContext)
            recognizer = sr
            sr.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    _state.value = SpeechRecognitionUiState.Listening
                }
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {}
                override fun onError(error: Int) {
                    val msg = when (error) {
                        SpeechRecognizer.ERROR_NO_MATCH -> "No Mandarin speech matched. Try speaking clearly closer to the mic."
                        SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                            "Speech service needs a connection or offline zh-CN pack. Try audio self-check anytime."
                        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
                            "Microphone permission is needed to listen. Grant it to use live recognition."
                        SpeechRecognizer.ERROR_AUDIO -> "Audio recording issue occurred on this device."
                        else -> "Recognition could not finish (code $error). You can replay audio or try again."
                    }
                    _state.value = SpeechRecognitionUiState.Error(msg)
                }
                override fun onResults(results: Bundle?) {
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION).orEmpty()
                    val best = matches.firstOrNull().orEmpty().trim()
                    val normalizedExpected = expectedPhraseZh.replace(Regex("[\\s，。！？、,.!?]"), "")
                    val isMatch = matches.any { raw ->
                        val cleaned = raw.replace(Regex("[\\s，。！？、,.!?]"), "")
                        cleaned.contains(normalizedExpected) || normalizedExpected.contains(cleaned) && cleaned.isNotEmpty()
                    }
                    _state.value = SpeechRecognitionUiState.Result(
                        transcript = best.ifBlank { "(empty transcript)" },
                        matchesTarget = isMatch
                    )
                }
                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "zh-CN")
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "zh-CN")
                putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, false)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
            }
            _state.value = SpeechRecognitionUiState.Listening
            sr.startListening(intent)
        } catch (_: Throwable) {
            _state.value = SpeechRecognitionUiState.Unavailable(
                "Could not start speech recognizer on this device."
            )
        }
    }

    fun stopListening() {
        try {
            recognizer?.stopListening()
            recognizer?.cancel()
            recognizer?.destroy()
        } catch (_: Throwable) {
            // Ignore cleanup errors
        }
        recognizer = null
    }

    fun reset() {
        stopListening()
        _state.value = SpeechRecognitionUiState.Idle
    }
}
