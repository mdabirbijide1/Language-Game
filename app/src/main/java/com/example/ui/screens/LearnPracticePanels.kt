package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.core.util.TextDisplayFormatter
import com.example.features.audio.AudioStatus
import com.example.features.audio.SpeechRecognitionUiState
import com.example.features.audio.TtsAvailability
import com.example.features.language.GrammarAndPronunciationCatalog
import com.example.features.language.GrammarLessonProgress
import com.example.features.language.ReadingPassagesCatalog
import com.example.features.language.VocabularyItem

@Composable
fun ListeningPracticePanel(
    vocabulary: List<VocabularyItem>,
    audioStatus: AudioStatus,
    onSpeak: (String, Boolean) -> Unit,
    onAnswer: (VocabularyItem, Boolean) -> Unit
) {
    val pool = remember(vocabulary) { vocabulary.take(24) }
    var index by remember { mutableIntStateOf(0) }
    var feedback by remember { mutableStateOf<String?>(null) }
    val target = pool.getOrNull(index % pool.size.coerceAtLeast(1)) ?: return
    val options = remember(index, pool.size) {
        val distractors = pool.filter { it.vocabId != target.vocabId }.shuffled(java.util.Random(index.toLong() + 17L)).take(2)
        (distractors + target).shuffled(java.util.Random(index.toLong() + 31L))
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Listening Practice · 听力辨词", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        if (audioStatus.ttsAvailability != TtsAvailability.READY) {
            Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.tertiaryContainer, modifier = Modifier.fillMaxWidth()) {
                Text(
                    audioStatus.lastMessage ?: "Mandarin TTS is initializing or voice data is not installed. You can still practice by reading Pinyin hints below.",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Listen carefully and pick the matching meaning:", style = MaterialTheme.typography.bodyMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { onSpeak(target.simplified, false) }, modifier = Modifier.heightIn(min = 48.dp).testTag("listen_play_normal")) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null)
                        Text(" Play Audio")
                    }
                    OutlinedButton(onClick = { onSpeak(target.simplified, true) }, modifier = Modifier.heightIn(min = 48.dp).testTag("listen_play_slow")) {
                        Text("Slow 0.65×")
                    }
                }
                if (audioStatus.ttsAvailability != TtsAvailability.READY) {
                    Text("Fallback cue: ${target.pinyin}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
        options.forEach { option ->
            OutlinedButton(
                onClick = {
                    val ok = option.vocabId == target.vocabId
                    onAnswer(target, ok)
                    feedback = if (ok) "Well heard! ${target.simplified} (${target.pinyin}) means '${target.english}'." else "Not quite — that sound was ${target.simplified} (${target.pinyin}) = '${target.english}'. Try the next one!"
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("listen_opt_${option.vocabId}")
            ) {
                Text(option.english)
            }
        }
        feedback?.let {
            Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.secondaryContainer, modifier = Modifier.fillMaxWidth()) {
                Text(it, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(10.dp))
            }
            Button(onClick = { index++; feedback = null }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Text("Next Listening Phrase")
            }
        }
    }
}

@Composable
fun SpeakingPracticePanel(
    vocabulary: List<VocabularyItem>,
    speechState: SpeechRecognitionUiState,
    onSpeakModel: (String, Boolean) -> Unit,
    onStartListening: (String) -> Unit,
    onStopListening: () -> Unit,
    onRecordPractice: (phraseZh: String, matched: Boolean) -> Unit,
    onResetSpeech: () -> Unit
) {
    val context = LocalContext.current
    val pool = remember(vocabulary) { vocabulary.take(15) }
    var index by remember { mutableIntStateOf(0) }
    var permissionDeniedMsg by remember { mutableStateOf<String?>(null) }
    val target = pool.getOrNull(index % pool.size.coerceAtLeast(1)) ?: return

    val micLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            permissionDeniedMsg = null
            onStartListening(target.simplified)
        } else {
            permissionDeniedMsg = "Microphone permission was declined. You can still listen to the model phrase and mark your self-practice honestly below."
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Speaking Practice · 口语跟读", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(
            "Honest notice: Android transcription matches spoken Mandarin characters only and does not claim tone-pitch scoring.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(target.simplified, style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.primary)
                Text(target.pinyin, style = MaterialTheme.typography.titleMedium)
                Text(target.english, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { onSpeakModel(target.simplified, false) }, modifier = Modifier.heightIn(min = 48.dp)) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null)
                        Text(" Model")
                    }
                    if (speechState is SpeechRecognitionUiState.Listening) {
                        Button(onClick = onStopListening, modifier = Modifier.heightIn(min = 48.dp)) {
                            Icon(Icons.Default.Stop, contentDescription = null)
                            Text(" Stop")
                        }
                    } else {
                        Button(
                            onClick = {
                                val hasPerm = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                                if (hasPerm) {
                                    onStartListening(target.simplified)
                                } else {
                                    micLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            },
                            modifier = Modifier.heightIn(min = 48.dp).testTag("speaking_mic_btn")
                        ) {
                            Icon(Icons.Default.Mic, contentDescription = null)
                            Text(" Speak")
                        }
                    }
                }
            }
        }

        permissionDeniedMsg?.let { msg ->
            Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.tertiaryContainer, modifier = Modifier.fillMaxWidth()) {
                Text(msg, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(10.dp))
            }
        }

        when (speechState) {
            SpeechRecognitionUiState.Idle -> Unit
            SpeechRecognitionUiState.Listening -> Text("Listening for Mandarin (zh-CN)…", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
            is SpeechRecognitionUiState.Result -> {
                Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.secondaryContainer, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Heard: \"${speechState.transcript}\"", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        Text(if (speechState.matchesTarget) "Characters matched the target phrase!" else "Didn't match exactly — listen to the model and try again anytime.", style = MaterialTheme.typography.bodySmall)
                        Button(onClick = { onRecordPractice(target.simplified, speechState.matchesTarget); onResetSpeech(); index++ }, modifier = Modifier.heightIn(min = 48.dp)) {
                            Text("Save & Next Phrase")
                        }
                    }
                }
            }
            is SpeechRecognitionUiState.Unavailable -> Text(speechState.reason, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            is SpeechRecognitionUiState.Error -> Text(speechState.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { onRecordPractice(target.simplified, true); onResetSpeech(); index++ },
                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("speaking_self_ok")
            ) {
                Text("I Said It Clearly")
            }
            OutlinedButton(
                onClick = { onResetSpeech(); index++ },
                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
            ) {
                Text("Skip")
            }
        }
    }
}

@Composable
fun ReadingPracticePanel(
    policy: TextDisplayFormatter.DisplayPolicy,
    onSpeak: (String) -> Unit,
    onResult: (passageId: String, succeeded: Boolean) -> Unit
) {
    var index by remember { mutableIntStateOf(0) }
    var feedback by remember { mutableStateOf<String?>(null) }
    val passages = ReadingPassagesCatalog.all
    val passage = passages[index % passages.size]

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Reading Practice · 短文阅读", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("${passage.title} (${passage.zhTitle}) · ${passage.kind}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    OutlinedButton(onClick = { onSpeak(passage.bodyZh) }, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text("Listen")
                    }
                }
                Text(passage.bodyZh, style = MaterialTheme.typography.titleLarge)
                if (policy.showPinyin) {
                    Text(TextDisplayFormatter.formatPinyin(passage.bodyPinyin, policy.showToneMarks), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
                if (policy.showEnglish) {
                    Text(passage.bodyEn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        Text(passage.question.promptEn, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        passage.question.options.forEachIndexed { i, opt ->
            OutlinedButton(
                onClick = {
                    val ok = i == passage.question.correctIndex
                    onResult(passage.id, ok)
                    feedback = if (ok) "Correct! ${passage.question.explanation}" else "Good try — ${passage.question.explanation}"
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("read_opt_$i")
            ) {
                Text(opt)
            }
        }
        feedback?.let {
            Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.secondaryContainer, modifier = Modifier.fillMaxWidth()) {
                Text(it, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(10.dp))
            }
            Button(onClick = { index++; feedback = null }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Text("Next Passage (${(index + 1) % passages.size + 1}/${passages.size})")
            }
        }
    }
}

@Composable
fun GrammarLessonsPanel(
    progress: List<GrammarLessonProgress>,
    onSpeak: (String) -> Unit,
    onQuizAttempt: (lessonId: String, succeeded: Boolean) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Grammar Lessons · 基础语法", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        GrammarAndPronunciationCatalog.grammarLessons.forEach { lesson ->
            val completed = progress.any { it.lessonId == lesson.id && it.completed }
            var feedback by remember(lesson.id) { mutableStateOf<String?>(null) }
            Card(
                colors = CardDefaults.cardColors(containerColor = if (completed) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${lesson.title} (${lesson.zhTitle}) ${if (completed) "✓" else ""}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text("Pattern: ${lesson.pattern}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Text(lesson.explanation, style = MaterialTheme.typography.bodySmall)
                    lesson.examples.forEach { ex ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ex.zh, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Text("${ex.pinyin} — ${ex.en}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            OutlinedButton(onClick = { onSpeak(ex.zh) }, modifier = Modifier.heightIn(min = 48.dp)) { Text("▶") }
                        }
                    }
                    Text(lesson.quizPromptEn, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    lesson.quizOptionsZh.forEachIndexed { idx, opt ->
                        OutlinedButton(
                            onClick = {
                                val ok = idx == lesson.correctOptionIndex
                                onQuizAttempt(lesson.id, ok)
                                feedback = if (ok) "Great! ${lesson.quizFeedback}" else "Almost! ${lesson.quizFeedback}"
                            },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("gram_${lesson.id}_opt_$idx")
                        ) {
                            Text(opt)
                        }
                    }
                    feedback?.let {
                        Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                    }
                }
            }
        }
    }
}

@Composable
fun PinyinAndTonesPanel(onSpeak: (String, Boolean) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Pinyin, Tones & Sandhi · 拼音与声调", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Initials (声母)", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Text(GrammarAndPronunciationCatalog.pinyinInitials.joinToString("  |  "), style = MaterialTheme.typography.bodyMedium)
                Text("Finals (韵母)", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Text(GrammarAndPronunciationCatalog.pinyinFinals.joinToString("  |  "), style = MaterialTheme.typography.bodyMedium)
            }
        }
        GrammarAndPronunciationCatalog.toneGuides.forEach { tone ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("${tone.name}  [${tone.markSample}]", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("Contour: ${tone.contour}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Text(tone.tip, style = MaterialTheme.typography.bodySmall)
                        Text("Example: ${tone.exampleZh} (${tone.examplePinyin}) = ${tone.exampleEn}", style = MaterialTheme.typography.labelSmall)
                    }
                    OutlinedButton(onClick = { onSpeak(tone.exampleZh, true) }, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text("Hear")
                    }
                }
            }
        }
        Text("Tone Sandhi Rules (变调)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        GrammarAndPronunciationCatalog.sandhiRules.forEach { rule ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(rule.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text(rule.ruleSummary, style = MaterialTheme.typography.bodySmall)
                    Text(rule.examples.joinToString("  •  "), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}
