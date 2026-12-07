package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.edgetts.TtsOptions
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.edgeVoiceDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "edge_voice_prefs"
)

data class StoredStudioSettings(
    val selectedVoiceShortName: String = TtsOptions.DEFAULT_VOICE,
    val ratePercent: Int = 0,
    val pitchHz: Int = 0,
    val volumePercent: Int = 0,
    val favoriteVoices: Set<String> = EdgeVoicePreferences.DEFAULT_FAVORITES,
    val isDarkMode: Boolean = false
)

class EdgeVoicePreferences(context: Context) {
    private val dataStore = context.applicationContext.edgeVoiceDataStore

    private object Keys {
        val VOICE = stringPreferencesKey("selected_voice")
        val RATE = intPreferencesKey("rate_percent")
        val PITCH = intPreferencesKey("pitch_hz")
        val VOLUME = intPreferencesKey("volume_percent")
        val FAVORITES = stringSetPreferencesKey("favorite_voices")
        val DARK_MODE = booleanPreferencesKey("is_dark_mode")
    }

    val settingsFlow: Flow<StoredStudioSettings> = dataStore.data.map { prefs ->
        StoredStudioSettings(
            selectedVoiceShortName = prefs[Keys.VOICE] ?: TtsOptions.DEFAULT_VOICE,
            ratePercent = prefs[Keys.RATE] ?: 0,
            pitchHz = prefs[Keys.PITCH] ?: 0,
            volumePercent = prefs[Keys.VOLUME] ?: 0,
            favoriteVoices = prefs[Keys.FAVORITES] ?: DEFAULT_FAVORITES,
            isDarkMode = prefs[Keys.DARK_MODE] ?: false
        )
    }

    suspend fun saveSelectedVoice(shortName: String) {
        dataStore.edit { it[Keys.VOICE] = shortName }
    }

    suspend fun saveProsody(ratePercent: Int, pitchHz: Int, volumePercent: Int) {
        dataStore.edit { prefs ->
            prefs[Keys.RATE] = ratePercent
            prefs[Keys.PITCH] = pitchHz
            prefs[Keys.VOLUME] = volumePercent
        }
    }

    suspend fun toggleFavorite(shortName: String) {
        dataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITES] ?: DEFAULT_FAVORITES
            prefs[Keys.FAVORITES] = if (shortName in current) {
                current - shortName
            } else {
                current + shortName
            }
        }
    }

    suspend fun saveDarkMode(isDark: Boolean) {
        dataStore.edit { it[Keys.DARK_MODE] = isDark }
    }

    companion object {
        val DEFAULT_FAVORITES: Set<String> = setOf(
            "en-US-AriaNeural",
            "hi-IN-SwaraNeural",
            "en-GB-SoniaNeural"
        )
    }
}
