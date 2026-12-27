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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.model.AssistanceMode
import com.example.core.model.GameSettings
import com.example.core.model.OrientationPreference
import com.example.ui.components.RpgSecondaryButton
import com.example.ui.components.ScrollCard

@Composable
fun SettingsScreen(
    settings: GameSettings,
    onMusicVolume: (Float) -> Unit,
    onSfxVolume: (Float) -> Unit,
    onTogglePinyin: (Boolean) -> Unit,
    onToggleEnglish: (Boolean) -> Unit,
    onToggleToneMarks: (Boolean) -> Unit,
    onSelectAssistanceMode: (AssistanceMode) -> Unit,
    onSelectOrientation: (OrientationPreference) -> Unit,
    onResetDefaults: () -> Unit,
    onBack: () -> Unit
) {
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
                IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Column {
                    Text("Settings", style = MaterialTheme.typography.headlineMedium)
                    Text("设置 · Persisted automatically with DataStore", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            // Audio Section
            ScrollCard {
                Text("Audio Levels", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(10.dp))
                Text("Music Volume · ${(settings.musicVolume * 100).toInt()}%", style = MaterialTheme.typography.bodyMedium)
                Slider(
                    value = settings.musicVolume,
                    onValueChange = onMusicVolume,
                    valueRange = 0f..1f,
                    modifier = Modifier.testTag("slider_music_volume")
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text("Sound Effects Volume · ${(settings.sfxVolume * 100).toInt()}%", style = MaterialTheme.typography.bodyMedium)
                Slider(
                    value = settings.sfxVolume,
                    onValueChange = onSfxVolume,
                    valueRange = 0f..1f,
                    modifier = Modifier.testTag("slider_sfx_volume")
                )
            }

            // Text Assistance Preferences
            ScrollCard {
                Text("Text Assistance Preferences", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(6.dp))
                SettingsToggleRow(
                    title = "Show Pinyin",
                    subtitle = "Display phonetic spelling above Hanzi",
                    checked = settings.textAssistance.showPinyin,
                    onCheckedChange = onTogglePinyin,
                    tag = "switch_show_pinyin"
                )
                SettingsToggleRow(
                    title = "Show English Translations",
                    subtitle = "Display helper meanings beneath Chinese text",
                    checked = settings.textAssistance.showEnglishTranslations,
                    onCheckedChange = onToggleEnglish,
                    tag = "switch_show_english"
                )
                SettingsToggleRow(
                    title = "Show Tone Marks",
                    subtitle = "Include diacritic tone guides (nǐ hǎo)",
                    checked = settings.textAssistance.showToneMarks,
                    onCheckedChange = onToggleToneMarks,
                    tag = "switch_show_tones"
                )
            }

            // Language Assistance Mode
            ScrollCard {
                Text("Language Assistance Mode", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    settings.assistanceMode.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AssistanceMode.entries.forEach { mode ->
                        FilterChip(
                            selected = settings.assistanceMode == mode,
                            onClick = { onSelectAssistanceMode(mode) },
                            label = { Text(mode.label) },
                            modifier = Modifier.testTag("chip_assistance_${mode.name.lowercase()}")
                        )
                    }
                }
            }

            // Screen Orientation Preference
            ScrollCard {
                Text("Screen Orientation", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Applies to the game window where supported by the device.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OrientationPreference.entries.forEach { pref ->
                        FilterChip(
                            selected = settings.orientationPreference == pref,
                            onClick = { onSelectOrientation(pref) },
                            label = { Text(pref.label) },
                            modifier = Modifier.testTag("chip_orientation_${pref.name.lowercase()}")
                        )
                    }
                }
            }

            RpgSecondaryButton(
                text = "Restore Default Settings",
                icon = Icons.Default.Restore,
                onClick = onResetDefaults,
                tag = "settings_reset_button"
            )
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(tag)
        )
    }
}
