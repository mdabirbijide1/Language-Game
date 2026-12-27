package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.features.quests.QuestCatalog
import com.example.features.quests.QuestStatus
import com.example.ui.viewmodel.FoundationUiState

@Composable
fun QuestsTab(state: FoundationUiState) {
    var filter by remember { mutableStateOf("ALL") }
    val completedCount = state.quests.count { it.status == QuestStatus.COMPLETED }
    val filtered = remember(state.quests, filter) {
        val sorted = state.quests.sortedBy {
            when (it.status) {
                QuestStatus.ACTIVE -> 0
                QuestStatus.AVAILABLE -> 1
                QuestStatus.LOCKED -> 2
                QuestStatus.COMPLETED -> 3
            }
        }
        when (filter) {
            "ACTIVE" -> sorted.filter { it.status == QuestStatus.ACTIVE || it.status == QuestStatus.AVAILABLE }
            "COMPLETED" -> sorted.filter { it.status == QuestStatus.COMPLETED }
            "MYSTERY" -> sorted.filter { it.category == "Mystery" }
            else -> sorted
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Quest Log · 任务日志", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                "Chapter 1: Qinghe Village — $completedCount / ${state.quests.size} quests completed",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { if (state.quests.isEmpty()) 0f else completedCount.toFloat() / state.quests.size.toFloat() },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val filters = listOf("ALL" to "All (${state.quests.size})", "ACTIVE" to "Active", "MYSTERY" to "Mystery", "COMPLETED" to "Done ($completedCount)")
                items(filters) { (key, label) ->
                    FilterChip(
                        selected = filter == key,
                        onClick = { filter = key },
                        label = { Text(label) },
                        modifier = Modifier.testTag("quest_filter_$key")
                    )
                }
            }
        }

        items(filtered, key = { it.questId }) { qp ->
            val def = QuestCatalog.byId(qp.questId)
            val progress = if (qp.targetSteps <= 0) 0f else qp.currentStep.toFloat() / qp.targetSteps.toFloat()
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = when (qp.status) {
                        QuestStatus.COMPLETED -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                        QuestStatus.LOCKED -> MaterialTheme.colorScheme.surfaceContainerLow
                        else -> MaterialTheme.colorScheme.surfaceContainer
                    }
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = when (qp.status) {
                                    QuestStatus.COMPLETED -> Icons.Default.CheckCircle
                                    QuestStatus.LOCKED -> Icons.Default.Lock
                                    else -> Icons.Default.RadioButtonUnchecked
                                },
                                contentDescription = qp.status.name,
                                tint = when (qp.status) {
                                    QuestStatus.COMPLETED -> MaterialTheme.colorScheme.secondary
                                    QuestStatus.LOCKED -> MaterialTheme.colorScheme.outline
                                    else -> MaterialTheme.colorScheme.primary
                                }
                            )
                            Spacer(Modifier.padding(start = 8.dp))
                            Column {
                                Text("${qp.title} (${qp.titleZh})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text("${qp.category} · ${qp.status.name.lowercase().replaceFirstChar { it.uppercase() }}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        if (def != null) {
                            Text(
                                "+${def.xpReward} XP · ${def.coinReward}c",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    if (def != null) {
                        Text(def.description, style = MaterialTheme.typography.bodySmall)
                    }
                    LinearProgressIndicator(progress = { progress.coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
                    Text("Progress: ${qp.currentStep} / ${qp.targetSteps}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
