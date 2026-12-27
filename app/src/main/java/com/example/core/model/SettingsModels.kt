package com.example.core.model

enum class AssistanceMode(val label: String, val zhLabel: String, val description: String) {
    AUTO("Auto", "自动", "Adapts Pinyin and English hints as mastery grows."),
    FULL("Full Help", "完整", "Always shows Pinyin, tones, and English translations."),
    PINYIN_ONLY("Pinyin Only", "仅拼音", "Shows Pinyin and tone marks, hides English."),
    IMMERSION("Hanzi Focus", "沉浸", "Shows Simplified Chinese characters only.")
}

enum class OrientationPreference(val label: String) {
    SYSTEM("System"),
    PORTRAIT("Portrait"),
    LANDSCAPE("Landscape")
}

data class TextAssistancePreferences(
    val showPinyin: Boolean = true,
    val showEnglishTranslations: Boolean = true,
    val showToneMarks: Boolean = true
)

data class GameSettings(
    val musicVolume: Float = 0.7f,
    val sfxVolume: Float = 0.85f,
    val textAssistance: TextAssistancePreferences = TextAssistancePreferences(),
    val assistanceMode: AssistanceMode = AssistanceMode.AUTO,
    val orientationPreference: OrientationPreference = OrientationPreference.SYSTEM
)
