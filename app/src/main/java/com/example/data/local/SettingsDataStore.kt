package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.BuiltInDecks
import com.example.data.model.GameSettings
import com.example.data.model.GridSize
import com.example.data.model.PlayMode
import com.example.data.model.SpeechLang
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.littlePairsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "little_pairs_settings"
)

class SettingsDataStore(private val context: Context) {
    private object Keys {
        val ACTIVE_DECK_ID = stringPreferencesKey("active_deck_id")
        val GRID_SIZE = intPreferencesKey("grid_size")
        val PLAY_MODE = stringPreferencesKey("play_mode")
        val QUICK_PEEK = booleanPreferencesKey("quick_peek")
        val SHOW_LABELS = booleanPreferencesKey("show_labels")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val VOICE_ENABLED = booleanPreferencesKey("voice_enabled")
        val SPEECH_LANG = stringPreferencesKey("speech_lang")
    }

    val settingsFlow: Flow<GameSettings> = context.littlePairsDataStore.data.map { prefs ->
        GameSettings(
            activeDeckId = prefs[Keys.ACTIVE_DECK_ID] ?: BuiltInDecks.ANIMALS_DECK_ID,
            gridSize = GridSize.fromCount(prefs[Keys.GRID_SIZE] ?: GridSize.SIX.cardCount),
            playMode = PlayMode.fromName(prefs[Keys.PLAY_MODE]),
            quickPeek = prefs[Keys.QUICK_PEEK] ?: true,
            showLabels = prefs[Keys.SHOW_LABELS] ?: false,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            voiceEnabled = prefs[Keys.VOICE_ENABLED] ?: false,
            speechLang = SpeechLang.fromCode(prefs[Keys.SPEECH_LANG])
        )
    }

    suspend fun update(transform: (GameSettings) -> GameSettings) {
        context.littlePairsDataStore.edit { prefs ->
            val current = GameSettings(
                activeDeckId = prefs[Keys.ACTIVE_DECK_ID] ?: BuiltInDecks.ANIMALS_DECK_ID,
                gridSize = GridSize.fromCount(prefs[Keys.GRID_SIZE] ?: GridSize.SIX.cardCount),
                playMode = PlayMode.fromName(prefs[Keys.PLAY_MODE]),
                quickPeek = prefs[Keys.QUICK_PEEK] ?: true,
                showLabels = prefs[Keys.SHOW_LABELS] ?: false,
                soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
                voiceEnabled = prefs[Keys.VOICE_ENABLED] ?: false,
                speechLang = SpeechLang.fromCode(prefs[Keys.SPEECH_LANG])
            )
            val updated = transform(current)
            prefs[Keys.ACTIVE_DECK_ID] = updated.activeDeckId
            prefs[Keys.GRID_SIZE] = updated.gridSize.cardCount
            prefs[Keys.PLAY_MODE] = updated.playMode.name
            prefs[Keys.QUICK_PEEK] = updated.quickPeek
            prefs[Keys.SHOW_LABELS] = updated.showLabels
            prefs[Keys.SOUND_ENABLED] = updated.soundEnabled
            prefs[Keys.VOICE_ENABLED] = updated.voiceEnabled
            prefs[Keys.SPEECH_LANG] = updated.speechLang.code
        }
    }
}
