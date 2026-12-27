package com.example.core.util

import com.example.core.model.AssistanceMode
import com.example.core.model.GameSettings
import java.text.Normalizer

/**
 * Single source of truth for displaying Simplified Chinese, Pinyin (with or without tone marks),
 * and English hints consistently across dialogues, world signs, quests, and learning modes.
 */
object TextDisplayFormatter {

    data class DisplayPolicy(
        val showPinyin: Boolean,
        val showEnglish: Boolean,
        val showToneMarks: Boolean
    )

    fun resolvePolicy(settings: GameSettings, adaptiveAverageMastery: Int = 0): DisplayPolicy {
        val base = when (settings.assistanceMode) {
            AssistanceMode.FULL -> DisplayPolicy(showPinyin = true, showEnglish = true, showToneMarks = settings.textAssistance.showToneMarks)
            AssistanceMode.PINYIN_ONLY -> DisplayPolicy(showPinyin = true, showEnglish = false, showToneMarks = settings.textAssistance.showToneMarks)
            AssistanceMode.IMMERSION -> DisplayPolicy(showPinyin = false, showEnglish = false, showToneMarks = false)
            AssistanceMode.AUTO -> when {
                adaptiveAverageMastery >= 72 -> DisplayPolicy(showPinyin = false, showEnglish = false, showToneMarks = false)
                adaptiveAverageMastery >= 38 -> DisplayPolicy(showPinyin = settings.textAssistance.showPinyin, showEnglish = false, showToneMarks = settings.textAssistance.showToneMarks)
                else -> DisplayPolicy(
                    showPinyin = settings.textAssistance.showPinyin,
                    showEnglish = settings.textAssistance.showEnglishTranslations,
                    showToneMarks = settings.textAssistance.showToneMarks
                )
            }
        }
        return base
    }

    /**
     * Strips Mandarin tone diacritics while keeping plain letters (e.g., "nǐ hǎo" -> "ni hao", "lǜ" -> "lv").
     */
    fun stripToneMarks(pinyin: String): String {
        val preserveUmlaut = pinyin
            .replace("ǖ", "v").replace("ǘ", "v").replace("ǚ", "v").replace("ǜ", "v").replace("ü", "v")
            .replace("Ǖ", "V").replace("Ǘ", "V").replace("Ǚ", "V").replace("Ǜ", "V").replace("Ü", "V")
        val normalized = Normalizer.normalize(preserveUmlaut, Normalizer.Form.NFD)
        return normalized.replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
    }

    fun formatPinyin(pinyin: String, showToneMarks: Boolean): String {
        return if (showToneMarks) pinyin else stripToneMarks(pinyin)
    }
}
