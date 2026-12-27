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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.features.npc.EmotionalNpcCatalog
import com.example.features.player.CharacterRoster
import com.example.features.progression.AchievementCatalog
import com.example.features.progression.AdventureLevelFormula
import com.example.features.psychology.SkillDimension
import com.example.ui.viewmodel.FoundationUiState

@Composable
fun CharacterTab(
    state: FoundationUiState,
    onOpenNpcJournal: () -> Unit,
    onOpenLanguageProgress: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenCredits: () -> Unit
) {
    val profile = state.activeProfile
    val character = CharacterRoster.byId(profile?.characterId ?: "jade_scout")
    val totalXp = profile?.experience ?: 0
    val level = AdventureLevelFormula.computeLevelFromTotalXp(totalXp)
    val intoLevel = AdventureLevelFormula.xpIntoCurrentLevel(totalXp)
    val needed = AdventureLevelFormula.xpRequiredForNextLevel(level)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.primary) {
                        Text(
                            character.hanziBadge,
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(profile?.playerName ?: "Traveler", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Text("${character.title} · ${character.zhTitle}", style = MaterialTheme.typography.bodySmall)
                        Text("${profile?.coins ?: 0} coins · ${profile?.currentLocation ?: "Qinghe Village"}", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        // Dual Progression: Strictly Separate Tracks
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Adventure Progression · 冒险等级", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Level $level · $intoLevel / $needed XP to next level (Formula: 50 + Level × 50)", style = MaterialTheme.typography.bodySmall)
                    LinearProgressIndicator(
                        progress = { AdventureLevelFormula.progressFraction(totalXp) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Language Skills · 四项核心能力 (${state.languageMasteryPercent}% avg)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        "Tracked strictly from demonstrated Mandarin performance — Adventure XP never inflates mastery.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    listOf(
                        SkillDimension.LISTENING,
                        SkillDimension.SPEAKING,
                        SkillDimension.READING,
                        SkillDimension.VOCAB_RECOGNITION
                    ).forEach { dim ->
                        val skill = state.skills[dim]
                        val score = skill?.score ?: 0
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${dim.label} (${dim.zhLabel})", style = MaterialTheme.typography.bodyMedium)
                            Text("$score% · ${skill?.tier?.label ?: "Supportive Pace"}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                        }
                        LinearProgressIndicator(progress = { score / 100f }, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = onOpenNpcJournal, modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("char_open_npcs")) {
                    Icon(Icons.Default.People, contentDescription = null)
                    Text(" NPCs")
                }
                OutlinedButton(onClick = onOpenLanguageProgress, modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("char_open_progress")) {
                    Icon(Icons.Default.School, contentDescription = null)
                    Text(" Report")
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = onOpenSettings, modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("char_open_settings")) {
                    Icon(Icons.Default.Settings, contentDescription = null)
                    Text(" Settings")
                }
                OutlinedButton(onClick = onOpenCredits, modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("char_open_credits")) {
                    Text("Credits")
                }
            }
        }

        item {
            Text("Bonds · 人物关系", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        items(EmotionalNpcCatalog.profiles, key = { it.identity.id }) { npc ->
            val mem = state.npcMemories.find { it.npcId == npc.identity.id }
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("${npc.identity.name} (${npc.identity.zhName})", style = MaterialTheme.typography.bodyMedium)
                Text("${mem?.tier?.label ?: "Stranger"} · ${mem?.trustScore ?: 0}/100", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
            }
        }

        item {
            Spacer(Modifier.height(6.dp))
            Text(
                "Achievements · 成就 (${state.unlockedAchievementIds.size}/${AchievementCatalog.all.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        items(AchievementCatalog.all, key = { it.id }) { ach ->
            val unlocked = ach.id in state.unlockedAchievementIds
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (unlocked) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerLow
                )
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        Icons.Default.EmojiEvents,
                        contentDescription = null,
                        tint = if (unlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${ach.title} (${ach.zhTitle})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(ach.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(if (unlocked) "✓" else "Locked", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}
