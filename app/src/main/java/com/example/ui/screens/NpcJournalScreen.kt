package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.features.npc.EmotionalChoice
import com.example.features.npc.EmotionalNpcCatalog
import com.example.features.npc.RichNpcProfile
import com.example.ui.components.ScrollCard
import com.example.ui.viewmodel.FoundationUiState

@Composable
fun NpcJournalScreen(
    state: FoundationUiState,
    onSelectChoice: (RichNpcProfile, EmotionalChoice) -> Unit,
    onClearCoaching: () -> Unit,
    onBack: () -> Unit
) {
    var expandedNpcId by remember { mutableStateOf<String?>("lin_xia") }
    var showHint by remember { mutableStateOf(false) }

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
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("npc_journal_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Column {
                    Text("Village Souls", style = MaterialTheme.typography.headlineMedium)
                    Text("村民志 · Relationships grow from meaningful choices", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            // Constructive, non-shaming coaching feedback banner
            state.activeConstructiveFeedback?.let { fb ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (fb.isSuccess) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.tertiaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth().clickable { onClearCoaching() }
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(fb.headline, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(fb.explanation, style = MaterialTheme.typography.bodySmall)
                        fb.hintForRetry?.let {
                            Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (fb.extraExampleZh != null) {
                            Text(
                                "${fb.extraExampleZh} (${fb.extraExamplePinyin}) — ${fb.extraExampleEn}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            EmotionalNpcCatalog.profiles.forEach { npc ->
                val memory = state.npcMemories.find { it.npcId == npc.identity.id }
                val trust = memory?.trustScore ?: 0
                val isCompleted = memory?.completedMomentIds?.contains(npc.moment.id) == true
                val expanded = expandedNpcId == npc.identity.id

                val portraitRes = when (npc.portraitKey) {
                    "lin_mei" -> R.drawable.img_npc_lin_mei
                    "chen" -> R.drawable.img_npc_chen
                    else -> null
                }
                val previewPainter = if (LocalInspectionMode.current && portraitRes != null) {
                    painterResource(portraitRes)
                } else null

                ScrollCard(
                    modifier = Modifier
                        .clickable {
                            expandedNpcId = if (expanded) null else npc.identity.id
                            showHint = false
                        }
                        .testTag("npc_journal_card_${npc.identity.id}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (portraitRes != null) {
                            AsyncImage(
                                model = portraitRes,
                                contentDescription = npc.identity.name,
                                placeholder = previewPainter,
                                error = previewPainter,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(Color(npc.robeColorHex)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(npc.identity.zhName.take(1), color = Color.White, style = MaterialTheme.typography.headlineMedium)
                            }
                        }

                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("${npc.identity.name} · ${npc.identity.zhName}", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${npc.identity.role} · ${memory?.tier?.label ?: "New Acquaintance"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Default.Favorite, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                                LinearProgressIndicator(
                                    progress = { trust / 100f },
                                    modifier = Modifier.weight(1f).height(5.dp).clip(RoundedCornerShape(4.dp)),
                                    color = MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                                Text("$trust", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }

                    if (expanded) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Personality: ${npc.personality}", style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Speech Style: ${npc.speechPattern}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("History: ${npc.personalHistory}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Motivation: ${npc.storyMotivation}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)

                        if (memory != null && memory.rememberedTags.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Remembered: ${memory.rememberedTags.joinToString { it.replace('_', ' ') }}",
                                    modifier = Modifier.padding(8.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }

                        // Special memory-reactive bridge clue remark
                        if ("clue_bridge_plaque" in state.discoveredClueIds && npc.identity.id == "master_chen") {
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Special Memory: Master Chen notices you read 水静心明 on the bridge plaque — \"Few travelers pause long enough to read those four characters.\"",
                                    modifier = Modifier.padding(10.dp),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = if (isCompleted) "${npc.moment.title} (Milestone Remembered)" else "Meaningful Moment · ${npc.moment.title}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(npc.moment.contextNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(npc.moment.promptZh, style = MaterialTheme.typography.titleMedium)
                                if (state.settings.textAssistance.showPinyin || showHint) {
                                    Text(npc.moment.promptPinyin, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                }
                                if (state.settings.textAssistance.showEnglishTranslations || showHint) {
                                    Text(npc.moment.promptEn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (!state.settings.textAssistance.showEnglishTranslations && !showHint) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.clickable { showHint = true }.padding(vertical = 4.dp),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Default.Lightbulb, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.tertiary)
                                        Text("Optional hint (no penalty)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
                                    }
                                }

                                npc.moment.choices.forEach { choice ->
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { onSelectChoice(npc, choice) }
                                            .testTag("npc_choice_${choice.id}"),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text(choice.zh, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                            if (state.settings.textAssistance.showPinyin || showHint) {
                                                Text(choice.pinyin, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                            }
                                            if (state.settings.textAssistance.showEnglishTranslations || showHint) {
                                                Text(choice.en, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
