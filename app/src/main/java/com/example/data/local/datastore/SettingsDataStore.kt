package com.example.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.model.AssistanceMode
import com.example.core.model.GameSettings
import com.example.core.model.OrientationPreference
import com.example.core.model.TextAssistancePreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.mandarinSettingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "mandarin_adventure_settings"
)

interface SettingsRepository {
    val settingsFlow: Flow<GameSettings>
    val activePlayerIdFlow: Flow<String?>
    suspend fun setActivePlayerId(playerId: String?)
    suspend fun updateMusicVolume(volume: Float)
    suspend fun updateSfxVolume(volume: Float)
    suspend fun updateShowPinyin(enabled: Boolean)
    suspend fun updateShowEnglish(enabled: Boolean)
    suspend fun updateShowToneMarks(enabled: Boolean)
    suspend fun updateAssistanceMode(mode: AssistanceMode)
    suspend fun updateOrientationPreference(preference: OrientationPreference)
    suspend fun resetDefaults()
}

class DataStoreSettingsRepository(context: Context) : SettingsRepository {
    private val dataStore: DataStore<Preferences> = context.applicationContext.mandarinSettingsDataStore

    private object Keys {
        val ACTIVE_PLAYER_ID = stringPreferencesKey("active_player_id")
        val MUSIC_VOLUME = floatPreferencesKey("music_volume")
        val SFX_VOLUME = floatPreferencesKey("sfx_volume")
        val SHOW_PINYIN = booleanPreferencesKey("show_pinyin")
        val SHOW_ENGLISH = booleanPreferencesKey("show_english")
        val SHOW_TONE_MARKS = booleanPreferencesKey("show_tone_marks")
        val ASSISTANCE_MODE = stringPreferencesKey("assistance_mode")
        val ORIENTATION = stringPreferencesKey("orientation_preference")
    }

    override val activePlayerIdFlow: Flow<String?> = dataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { prefs -> prefs[Keys.ACTIVE_PLAYER_ID]?.takeIf { it.isNotBlank() } }

    override suspend fun setActivePlayerId(playerId: String?) {
        dataStore.edit { prefs ->
            if (playerId.isNullOrBlank()) prefs.remove(Keys.ACTIVE_PLAYER_ID)
            else prefs[Keys.ACTIVE_PLAYER_ID] = playerId
        }
    }

    override val settingsFlow: Flow<GameSettings> = dataStore.data
        .catch { e ->
            if (e is IOException) emit(emptyPreferences()) else throw e
        }
        .map { prefs ->
            val modeName = prefs[Keys.ASSISTANCE_MODE] ?: AssistanceMode.AUTO.name
            val orientName = prefs[Keys.ORIENTATION] ?: OrientationPreference.SYSTEM.name
            GameSettings(
                musicVolume = (prefs[Keys.MUSIC_VOLUME] ?: 0.7f).coerceIn(0f, 1f),
                sfxVolume = (prefs[Keys.SFX_VOLUME] ?: 0.85f).coerceIn(0f, 1f),
                textAssistance = TextAssistancePreferences(
                    showPinyin = prefs[Keys.SHOW_PINYIN] ?: true,
                    showEnglishTranslations = prefs[Keys.SHOW_ENGLISH] ?: true,
                    showToneMarks = prefs[Keys.SHOW_TONE_MARKS] ?: true
                ),
                assistanceMode = AssistanceMode.entries.find { it.name == modeName } ?: AssistanceMode.AUTO,
                orientationPreference = OrientationPreference.entries.find { it.name == orientName } ?: OrientationPreference.SYSTEM
            )
        }

    override suspend fun updateMusicVolume(volume: Float) {
        dataStore.edit { it[Keys.MUSIC_VOLUME] = volume.coerceIn(0f, 1f) }
    }

    override suspend fun updateSfxVolume(volume: Float) {
        dataStore.edit { it[Keys.SFX_VOLUME] = volume.coerceIn(0f, 1f) }
    }

    override suspend fun updateShowPinyin(enabled: Boolean) {
        dataStore.edit { it[Keys.SHOW_PINYIN] = enabled }
    }

    override suspend fun updateShowEnglish(enabled: Boolean) {
        dataStore.edit { it[Keys.SHOW_ENGLISH] = enabled }
    }

    override suspend fun updateShowToneMarks(enabled: Boolean) {
        dataStore.edit { it[Keys.SHOW_TONE_MARKS] = enabled }
    }

    override suspend fun updateAssistanceMode(mode: AssistanceMode) {
        dataStore.edit { it[Keys.ASSISTANCE_MODE] = mode.name }
    }

    override suspend fun updateOrientationPreference(preference: OrientationPreference) {
        dataStore.edit { it[Keys.ORIENTATION] = preference.name }
    }

    override suspend fun resetDefaults() {
        dataStore.edit { prefs ->
            val preservedPlayer = prefs[Keys.ACTIVE_PLAYER_ID]
            prefs.clear()
            if (!preservedPlayer.isNullOrBlank()) prefs[Keys.ACTIVE_PLAYER_ID] = preservedPlayer
        }
    }
}
