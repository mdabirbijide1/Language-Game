package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.features.progression.AdventureLevelFormula
import com.example.features.psychology.InitialMysteryClues
import com.example.features.psychology.SkillDimension
import com.example.features.quests.QuestStatus
import com.example.ui.components.ScrollCard
import com.example.ui.viewmodel.FoundationUiState

@Composable
fun LanguageProgressScreen(
    state: FoundationUiState,
    onSubmitCheckIn: (rating: Int, feeling: String, note: String) -> Unit,
    onBack: () -> Unit
) {
    val profile = state.activeProfile
    val totalXp = profile?.experience ?: 0
    val level = AdventureLevelFormula.computeLevelFromTotalXp(totalXp)
    val trustedNpcCount = state.npcMemories.count { it.trustScore >= 35 }

    var rating by remember { mutableIntStateOf(4) }
    var selectedFeeling by remember { mutableStateOf("Just Right") }
    var note by remember { mutableStateOf("") }
    val feelings = listOf("Too Easy", "Just Right", "Challenging", "Frustrating")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 580.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("progress_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Column {
                    Text("Dual Progression", style = MaterialTheme.typography.headlineMedium)
                    Text("冒险与语言 · Adventure XP never inflates language mastery", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            // 1. Adventure Progression (independent of Mandarin mastery)
            ScrollCard {
                Text("1. Adventure Progression", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MiniStat("Level", "$level", Modifier.weight(1f))
                    MiniStat("XP", "$totalXp", Modifier.weight(1f))
                    MiniStat("Clues", "${state.discoveredClueIds.size}/${InitialMysteryClues.all.size}", Modifier.weight(1f))
                    MiniStat("Friends", "$trustedNpcCount", Modifier.weight(1f))
                }
            }

            // 2. Language Mastery (strictly demonstrated performance)
            ScrollCard {
                Text("2. Demonstrated Language Mastery", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.secondary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Core 4-skill average: ${state.languageMasteryPercent}% · Vocab introduced: ${state.learningSummary.totalIntroduced}/${state.vocabularyCount} · Mastered: ${state.learningSummary.totalMastered}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                SkillDimension.entries.forEach { dim ->
                    val skill = state.skills[dim]
                    val score = skill?.score ?: 0
                    Column(modifier = Modifier.padding(vertical = 5.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${dim.label} (${dim.zhLabel})", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text("$score% · ${skill?.tier?.label ?: "Supportive Pace"}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        LinearProgressIndicator(
                            progress = { score / 100f },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
                            color = MaterialTheme.colorScheme.secondary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                }
            }

            // HSK Breakdown
            ScrollCard {
                Text("HSK Vocabulary Foundation", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(8.dp))
                state.hskSummaries.forEach { hsk ->
                    val frac = if (hsk.totalWords == 0) 0f else hsk.learnedWords.toFloat() / hsk.totalWords
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("HSK Level ${hsk.hskLevel}", style = MaterialTheme.typography.bodyMedium)
                            Text("${hsk.learnedWords} / ${hsk.totalWords} introduced", style = MaterialTheme.typography.labelSmall)
                        }
                        LinearProgressIndicator(
                            progress = { frac },
                            modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(4.dp)),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                }
            }

            // Quest Summary
            if (state.quests.isNotEmpty()) {
                val done = state.quests.count { it.status == QuestStatus.COMPLETED }
                ScrollCard {
                    Text("Chapter 1 Quests ($done/${state.quests.size})", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(6.dp))
                    state.quests.take(8).forEach { q ->
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${q.title} (${q.titleZh})", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                            Text(q.status.name.lowercase().replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
            }

            // Optional Learner Wellbeing & Difficulty Check-In
            ScrollCard {
                Text("Optional Pace Check-In", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "How is the pace feeling? Totally optional — helps validate learning comfort with zero streak pressure.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("Satisfaction: $rating / 5", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (1..5).forEach { value ->
                        FilterChip(
                            selected = rating == value,
                            onClick = { rating = value },
                            label = { Text("$value") }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    feelings.forEach { label ->
                        FilterChip(
                            selected = selectedFeeling == label,
                            onClick = { selectedFeeling = label },
                            label = { Text(label) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it.take(160) },
                    label = { Text("Optional reflection") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        onSubmitCheckIn(rating, selectedFeeling, note)
                        note = ""
                    },
                    enabled = state.activeProfile != null,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("submit_checkin_button")
                ) {
                    Text(if (state.activeProfile != null) "Save Check-In (${state.wellbeingCheckIns.size} logged)" else "Create Profile to Save Check-In")
                }
            }
        }
    }
}

@Composable
private fun MiniStat(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
