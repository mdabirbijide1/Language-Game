package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.util.FormatUtils
import com.example.ui.components.OrnamentalSealBadge
import com.example.ui.components.RpgPrimaryButton
import com.example.ui.components.RpgSecondaryButton
import com.example.ui.viewmodel.FoundationUiState

@Composable
fun MainMenuScreen(
    state: FoundationUiState,
    onNewGame: () -> Unit,
    onContinue: () -> Unit,
    onSelectProfile: (String) -> Unit = { onContinue() },
    onSettings: () -> Unit,
    onLanguageProgress: () -> Unit,
    onCredits: () -> Unit
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_banner)
    } else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding(),
        contentAlignment = Alignment.Center
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWide = maxWidth >= 700.dp

            if (isWide) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HeroBannerCard(
                        previewPainter = previewPainter,
                        modifier = Modifier.weight(1.1f)
                    )
                    Column(
                        modifier = Modifier
                            .weight(0.9f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MenuActionDeck(
                            state = state,
                            onNewGame = onNewGame,
                            onContinue = onContinue,
                            onSelectProfile = onSelectProfile,
                            onSettings = onSettings,
                            onLanguageProgress = onLanguageProgress,
                            onCredits = onCredits
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    HeroBannerCard(
                        previewPainter = previewPainter,
                        modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp)
                    )
                    Column(
                        modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MenuActionDeck(
                            state = state,
                            onNewGame = onNewGame,
                            onContinue = onContinue,
                            onSelectProfile = onSelectProfile,
                            onSettings = onSettings,
                            onLanguageProgress = onLanguageProgress,
                            onCredits = onCredits
                        )
                    }
                    Text(
                        text = "Chapter 1 · Qinghe Village (清河村)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroBannerCard(
    previewPainter: androidx.compose.ui.graphics.painter.Painter?,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
        shadowElevation = 4.dp
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            AsyncImage(
                model = R.drawable.img_hero_banner,
                contentDescription = "Qinghe Village anime RPG illustration",
                placeholder = previewPainter,
                error = previewPainter,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f),
                contentScale = ContentScale.Crop
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                OrnamentalSealBadge(zhText = "汉语冒险", label = "Anime Mandarin RPG")
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Mandarin Adventure",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Step into a living world inspired by classical Chinese villages and learn Simplified Mandarin through story and exploration.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun MenuActionDeck(
    state: FoundationUiState,
    onNewGame: () -> Unit,
    onContinue: () -> Unit,
    onSelectProfile: (String) -> Unit,
    onSettings: () -> Unit,
    onLanguageProgress: () -> Unit,
    onCredits: () -> Unit
) {
    if (state.hasSavedGame && state.activeProfile != null) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.secondaryContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth().testTag("save_summary_banner")
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Saved: ${state.activeProfile.playerName} · Lv.${state.activeProfile.level}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${state.activeProfile.currentLocation} · Last saved ${FormatUtils.formatDateTime(state.latestSave?.savedAtMillis ?: 0L)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                if (state.allProfiles.size > 1) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        state.allProfiles.take(3).forEach { profile ->
                            androidx.compose.material3.FilterChip(
                                selected = profile.playerId == state.activeProfile.playerId,
                                onClick = { onSelectProfile(profile.playerId) },
                                label = { Text("${profile.playerName} (Lv.${profile.level})", style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.testTag("save_slot_${profile.playerId}")
                            )
                        }
                    }
                }
            }
        }
    }

    RpgPrimaryButton(
        text = "Continue",
        icon = Icons.Default.PlayArrow,
        enabled = state.hasSavedGame,
        onClick = onContinue,
        containerColor = MaterialTheme.colorScheme.secondary,
        tag = "menu_continue_button"
    )

    RpgPrimaryButton(
        text = "New Game",
        icon = Icons.Default.AddCircle,
        onClick = onNewGame,
        containerColor = MaterialTheme.colorScheme.primary,
        tag = "menu_new_game_button"
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        RpgSecondaryButton(
            text = "Progress",
            icon = Icons.Default.School,
            onClick = onLanguageProgress,
            modifier = Modifier.weight(1f),
            tag = "menu_progress_button"
        )
        RpgSecondaryButton(
            text = "Settings",
            icon = Icons.Default.Settings,
            onClick = onSettings,
            modifier = Modifier.weight(1f),
            tag = "menu_settings_button"
        )
    }

    RpgSecondaryButton(
        text = "Credits",
        icon = Icons.Default.Info,
        onClick = onCredits,
        tag = "menu_credits_button"
    )
}
