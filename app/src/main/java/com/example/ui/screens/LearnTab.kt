package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.util.TextDisplayFormatter
import com.example.features.audio.AudioStatus
import com.example.features.audio.SpeechRecognitionUiState
import com.example.features.language.CurriculumVocabulary
import com.example.features.language.VocabularyItem
import com.example.features.learning.LearningRecord
import com.example.features.learning.ReviewQuality
import com.example.features.learning.SpacedRepetitionEngine
import com.example.features.psychology.SkillDimension
import com.example.ui.viewmodel.FoundationUiState
import com.example.ui.viewmodel.LearnSubMode

@Composable
fun LearnTab(
    state: FoundationUiState,
    audioStatus: AudioStatus,
    speechState: SpeechRecognitionUiState,
    onSelectSubMode: (LearnSubMode) -> Unit,
    onSpeak: (String, Boolean) -> Unit,
    onReviewVocab: (VocabularyItem, LearningRecord?, ReviewQuality, SkillDimension) -> Unit,
    onStartSpeech: (String) -> Unit,
    onStopSpeech: () -> Unit,
    onRecordSpeaking: (String, Boolean) -> Unit,
    onResetSpeech: () -> Unit,
    onReadingResult: (String, Boolean) -> Unit,
    onWritingSave: (String, Int) -> Unit,
    onGrammarResult: (String, Boolean) -> Unit
) {
    val policy = remember(state.settings, state.languageMasteryPercent) {
        TextDisplayFormatter.resolvePolicy(state.settings, state.languageMasteryPercent)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Mandarin Studio · 汉语学堂", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(
            "${state.vocabularyCount} words · ${state.learningSummary.totalIntroduced} introduced · ${state.learningSummary.dueForReview} due for SM-2 review",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(LearnSubMode.entries) { mode ->
                FilterChip(
                    selected = state.learnSubMode == mode,
                    onClick = { onSelectSubMode(mode) },
                    label = { Text(mode.label) },
                    modifier = Modifier.testTag("learn_mode_${mode.name.lowercase()}")
                )
            }
        }

        when (state.learnSubMode) {
            LearnSubMode.VOCAB -> VocabularyBrowserPanel(
                vocabulary = state.vocabulary,
                records = state.learningRecords,
                policy = policy,
                onSpeak = onSpeak,
                onMarkLearned = { vocab, existing ->
                    onReviewVocab(vocab, existing, ReviewQuality.GOOD, SkillDimension.VOCAB_RECOGNITION)
                }
            )
            LearnSubMode.REVIEW -> Sm2ReviewPanel(
                vocabulary = state.vocabulary,
                records = state.learningRecords,
                policy = policy,
                onSpeak = onSpeak,
                onRate = { vocab, existing, quality ->
                    onReviewVocab(vocab, existing, quality, SkillDimension.VOCAB_RECOGNITION)
                }
            )
            LearnSubMode.LISTENING -> ListeningPracticePanel(
                vocabulary = state.vocabulary,
                audioStatus = audioStatus,
                onSpeak = onSpeak,
                onAnswer = { vocab, ok ->
                    val existing = state.learningRecords.find { it.vocabId == vocab.vocabId }
                    onReviewVocab(vocab, existing, if (ok) ReviewQuality.GOOD else ReviewQuality.AGAIN, SkillDimension.LISTENING)
                }
            )
            LearnSubMode.SPEAKING -> SpeakingPracticePanel(
                vocabulary = state.vocabulary,
                speechState = speechState,
                onSpeakModel = onSpeak,
                onStartListening = onStartSpeech,
                onStopListening = onStopSpeech,
                onRecordPractice = onRecordSpeaking,
                onResetSpeech = onResetSpeech
            )
            LearnSubMode.READING -> ReadingPracticePanel(
                policy = policy,
                onSpeak = { onSpeak(it, false) },
                onResult = onReadingResult
            )
            LearnSubMode.WRITING -> CharacterWritingPanel(
                writingProgress = state.writingProgress,
                onSpeak = { onSpeak(it, true) },
                onSavePractice = onWritingSave
            )
            LearnSubMode.GRAMMAR -> GrammarLessonsPanel(
                progress = state.grammarProgress,
                onSpeak = { onSpeak(it, false) },
                onQuizAttempt = onGrammarResult
            )
            LearnSubMode.PINYIN -> PinyinAndTonesPanel(onSpeak = onSpeak)
        }
    }
}

@Composable
private fun VocabularyBrowserPanel(
    vocabulary: List<VocabularyItem>,
    records: List<LearningRecord>,
    policy: TextDisplayFormatter.DisplayPolicy,
    onSpeak: (String, Boolean) -> Unit,
    onMarkLearned: (VocabularyItem, LearningRecord?) -> Unit
) {
    var selectedCategory by remember { mutableStateOf("All") }
    val filtered = remember(vocabulary, selectedCategory) {
        if (selectedCategory == "All") vocabulary else vocabulary.filter { it.category == selectedCategory }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(listOf("All") + CurriculumVocabulary.categories) { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat) }
                )
            }
        }
        filtered.take(25).forEach { item ->
            val rec = records.find { it.vocabId == item.vocabId }
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${item.simplified}  ${if (rec?.introduced == true) "✓" else ""}", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                            if (policy.showPinyin) {
                                Text(TextDisplayFormatter.formatPinyin(item.pinyin, policy.showToneMarks), style = MaterialTheme.typography.bodyMedium)
                            }
                            if (policy.showEnglish) {
                                Text(item.english, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        IconButton(onClick = { onSpeak(item.simplified, false) }) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Listen to ${item.simplified}")
                        }
                    }
                    Text("${item.exampleSentenceZh}  (${item.exampleSentenceEn})", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedButton(onClick = { onMarkLearned(item, rec) }, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text(if (rec?.introduced == true) "Practice Again" else "Add to SM-2 Review")
                    }
                }
            }
        }
        if (filtered.size > 25) {
            Text("Showing first 25 of ${filtered.size} words. Pick a category above to focus on all entries.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun Sm2ReviewPanel(
    vocabulary: List<VocabularyItem>,
    records: List<LearningRecord>,
    policy: TextDisplayFormatter.DisplayPolicy,
    onSpeak: (String, Boolean) -> Unit,
    onRate: (VocabularyItem, LearningRecord?, ReviewQuality) -> Unit
) {
    val engine = remember { SpacedRepetitionEngine() }
    val due = remember(records) { engine.getDueRecords(records) }
    var revealAnswer by remember { mutableStateOf(false) }
    var fallbackIndex by remember { mutableIntStateOf(0) }

    val activeRecord = due.firstOrNull()
    val vocab = if (activeRecord != null) {
        vocabulary.find { it.vocabId == activeRecord.vocabId }
    } else {
        vocabulary.getOrNull(fallbackIndex % vocabulary.size.coerceAtLeast(1))
    } ?: return

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            if (due.isNotEmpty()) "${due.size} word(s) due right now" else "All caught up! Practicing ahead freely.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.secondary
        )
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
            Column(modifier = Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(vocab.simplified, style = MaterialTheme.typography.displayMedium, color = MaterialTheme.colorScheme.primary)
                if (policy.showPinyin && revealAnswer) {
                    Text(TextDisplayFormatter.formatPinyin(vocab.pinyin, policy.showToneMarks), style = MaterialTheme.typography.titleMedium)
                }
                if (revealAnswer) {
                    Text(vocab.english, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    Text(vocab.exampleSentenceZh, style = MaterialTheme.typography.bodyMedium)
                    Text(vocab.exampleSentenceEn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                OutlinedButton(onClick = { onSpeak(vocab.simplified, false) }, modifier = Modifier.heightIn(min = 48.dp)) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null)
                    Text(" Listen")
                }
            }
        }
        if (!revealAnswer) {
            Button(onClick = { revealAnswer = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("sm2_reveal_btn")) {
                Text("Show Meaning & Example")
            }
        } else {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ReviewQuality.entries.forEach { q ->
                    OutlinedButton(
                        onClick = {
                            onRate(vocab, activeRecord, q)
                            revealAnswer = false
                            if (activeRecord == null) fallbackIndex++
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("sm2_rate_${q.name.lowercase()}")
                    ) {
                        Text(q.label, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
            Spacer(Modifier.height(2.dp))
            Text("Again re-queues immediately • Good/Easy lengthen SM-2 intervals.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
