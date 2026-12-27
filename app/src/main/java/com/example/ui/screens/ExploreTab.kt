package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.window.Dialog
import com.example.core.util.TextDisplayFormatter
import com.example.features.npc.EmotionalChoice
import com.example.features.npc.EmotionalNpcCatalog
import com.example.features.psychology.InitialMysteryClues
import com.example.features.world.InteractableKind
import com.example.features.world.InteractiveWorldCanvas
import com.example.features.world.MovementDPad
import com.example.features.world.QingheWorldCatalog
import com.example.features.world.WorldCatalog
import com.example.ui.viewmodel.FoundationUiState
import com.example.ui.viewmodel.LearnSubMode

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExploreTab(
    state: FoundationUiState,
    onMoveStep: (Int, Int) -> Unit,
    onEnterArea: (String, Int, Int) -> Unit,
    onOpenNpcDialogue: (String) -> Unit,
    onCloseDialogue: () -> Unit,
    onSelectDialogueChoice: (String, EmotionalChoice) -> Unit,
    onOpenShop: (String) -> Unit,
    onDiscoverClue: (String) -> Unit,
    onOpenLearnMode: (LearnSubMode) -> Unit,
    onSpeak: (String, Boolean) -> Unit,
    onClearFeedback: () -> Unit,
    onShowLockedRegionMsg: (String) -> Unit
) {
    val area = remember(state.activeAreaId) { QingheWorldCatalog.byId(state.activeAreaId) }
    val nearby = remember(area.id, state.playerX, state.playerY) {
        area.nearbyInteractables(state.playerX, state.playerY, radius = 1)
    }
    var inspectingClueId by remember { mutableStateOf<String?>(null) }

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
        // Area quick-switch chips so players can travel smoothly or walk through portals
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            QingheWorldCatalog.areas.forEach { villageArea ->
                FilterChip(
                    selected = villageArea.id == area.id,
                    onClick = { onEnterArea(villageArea.id, 4, 4) },
                    label = { Text("${villageArea.zhName} ${villageArea.name}", style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.testTag("area_chip_${villageArea.id}")
                )
            }
        }

        // Interactive 2D Tilemap Canvas
        InteractiveWorldCanvas(
            area = area,
            playerX = state.playerX,
            playerY = state.playerY,
            characterId = state.activeProfile?.characterId ?: "jade_scout",
            discoveredClueIds = state.discoveredClueIds,
            onMoveStep = onMoveStep,
            modifier = Modifier.height(276.dp)
        )

        // Controls row: D-Pad + Contextual Nearby Interactions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MovementDPad(onMove = onMoveStep)
            Spacer(Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Nearby (${state.playerX}, ${state.playerY})",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Tap the map or D-pad to walk.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (nearby.isEmpty()) {
                    Text(
                        text = "Walk beside a glowing marker, NPC, shop, or doorway.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    nearby.forEach { item ->
                        Button(
                            onClick = {
                                when (item.kind) {
                                    InteractableKind.NPC -> onOpenNpcDialogue(item.targetId)
                                    InteractableKind.PORTAL -> onEnterArea(item.targetId, item.spawnX, item.spawnY)
                                    InteractableKind.CLUE -> {
                                        inspectingClueId = item.targetId
                                        onDiscoverClue(item.targetId)
                                    }
                                    InteractableKind.SHOP -> onOpenShop(item.targetId)
                                    InteractableKind.PRACTICE_DESK -> when (item.targetId) {
                                        "WRITING" -> onOpenLearnMode(LearnSubMode.WRITING)
                                        "GRAMMAR" -> onOpenLearnMode(LearnSubMode.GRAMMAR)
                                        else -> onOpenLearnMode(LearnSubMode.REVIEW)
                                    }
                                    InteractableKind.ROAD_SIGN -> {
                                        onShowLockedRegionMsg("Lantern Market (灯笼集市) unlocks after earning the Lantern Market Token in Chapter 1.")
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("interact_${item.id}")
                        ) {
                            Text("${item.zhLabel} · ${item.label}", maxLines = 1)
                        }
                    }
                }
            }
        }

        // Quick directory of this area's points of interest
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "${area.name} (${area.zhName})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(area.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    area.interactables.filter { it.kind != InteractableKind.PORTAL }.forEach { item ->
                        AssistChip(
                            onClick = {
                                when (item.kind) {
                                    InteractableKind.NPC -> onOpenNpcDialogue(item.targetId)
                                    InteractableKind.CLUE -> {
                                        inspectingClueId = item.targetId
                                        onDiscoverClue(item.targetId)
                                    }
                                    InteractableKind.SHOP -> onOpenShop(item.targetId)
                                    InteractableKind.PRACTICE_DESK -> when (item.targetId) {
                                        "WRITING" -> onOpenLearnMode(LearnSubMode.WRITING)
                                        "GRAMMAR" -> onOpenLearnMode(LearnSubMode.GRAMMAR)
                                        else -> onOpenLearnMode(LearnSubMode.VOCAB)
                                    }
                                    InteractableKind.ROAD_SIGN -> onShowLockedRegionMsg("Earn the Lantern Market Token to unlock Chapter 2.")
                                    else -> Unit
                                }
                            },
                            label = { Text("${item.zhLabel} ${item.label}") },
                            leadingIcon = {
                                Icon(
                                    imageVector = when (item.kind) {
                                        InteractableKind.SHOP -> Icons.Default.Storefront
                                        InteractableKind.CLUE -> Icons.Default.Place
                                        else -> Icons.Default.ShoppingBag
                                    },
                                    contentDescription = null
                                )
                            }
                        )
                    }
                }
            }
        }

        // World Roadmap Preview
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("World Map · 世界地图", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                WorldCatalog.regions.forEach { region ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Ch.${region.chapter}: ${region.name} (${region.zhName})", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                            Text(region.unlockRequirement, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (region.playableNow) {
                            Icon(Icons.Default.CheckCircle, contentDescription = "Unlocked", tint = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
            }
        }

        state.breakReminderMessage?.let { reminder ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = reminder,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    }

    // Active NPC Dialogue Dialog
    val npcId = state.activeDialogueNpcId
    if (npcId != null) {
        val npc = EmotionalNpcCatalog.byId(npcId)
        val memory = state.npcMemories.find { it.npcId == npcId }
        val node = npc?.dialogueTree?.nodeById(state.activeDialogueNodeId ?: npc.dialogueTree.startNodeId)
        if (npc != null) {
            Dialog(onDismissRequest = {
                onClearFeedback()
                onCloseDialogue()
            }) {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(18.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("${npc.identity.name} (${npc.identity.zhName})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    "${npc.identity.role} · ${memory?.tier?.label ?: "Stranger"} (${memory?.trustScore ?: 0}/100)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            IconButton(onClick = {
                                onClearFeedback()
                                onCloseDialogue()
                            }) {
                                Icon(Icons.Default.Close, contentDescription = "Close dialogue")
                            }
                        }

                        if (node != null) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(node.speakerZh, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                        IconButton(onClick = { onSpeak(node.speakerZh, false) }) {
                                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Play Mandarin audio")
                                        }
                                    }
                                    if (policy.showPinyin) {
                                        Text(
                                            TextDisplayFormatter.formatPinyin(node.speakerPinyin, policy.showToneMarks),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    if (policy.showEnglish) {
                                        Text(node.speakerEn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }

                            node.choices.forEach { choice ->
                                OutlinedButton(
                                    onClick = { onSelectDialogueChoice(npcId, choice) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 52.dp)
                                        .testTag("choice_${choice.id}"),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                                        Text(choice.zh, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                        if (policy.showPinyin) {
                                            Text(TextDisplayFormatter.formatPinyin(choice.pinyin, policy.showToneMarks), style = MaterialTheme.typography.labelSmall)
                                        }
                                        if (policy.showEnglish) {
                                            Text(choice.en, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                            }
                        } else {
                            Text("Conversation complete! Feel free to revisit anytime.", style = MaterialTheme.typography.bodyMedium)
                            Button(onClick = {
                                onClearFeedback()
                                onCloseDialogue()
                            }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                                Text("Continue Exploring")
                            }
                        }

                        state.activeConstructiveFeedback?.let { fb ->
                            Surface(
                                color = if (fb.isSuccess) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.tertiaryContainer,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(fb.headline, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                    Text(fb.explanation, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Clue inspection dialog
    val clueId = inspectingClueId
    if (clueId != null) {
        val clue = InitialMysteryClues.all.find { it.id == clueId }
        if (clue != null) {
            Dialog(onDismissRequest = { inspectingClueId = null }) {
                Card(shape = RoundedCornerShape(20.dp)) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(clue.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(clue.chineseInscription, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                        if (policy.showPinyin) {
                            Text(TextDisplayFormatter.formatPinyin(clue.pinyin, policy.showToneMarks), style = MaterialTheme.typography.bodyMedium)
                        }
                        if (policy.showEnglish) {
                            Text("Literal: ${clue.literalMeaning}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        }
                        Text(clue.storyMeaning, style = MaterialTheme.typography.bodySmall)
                        Text("Mystery: ${clue.mysteryQuestion}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(onClick = { onSpeak(clue.chineseInscription, true) }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                                Text("Listen")
                            }
                            Button(onClick = { inspectingClueId = null }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                                Text("Close")
                            }
                        }
                    }
                }
            }
        }
    }
}
