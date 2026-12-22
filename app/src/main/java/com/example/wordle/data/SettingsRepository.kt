package com.example.wordle.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.example.wordle.model.GameSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val HARD_MODE = booleanPreferencesKey("hard_mode")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val COLOR_BLIND = booleanPreferencesKey("color_blind")
        val HELP_SEEN = booleanPreferencesKey("help_seen")
    }

    val settings: Flow<GameSettings> = context.dataStore.data.map { prefs ->
        GameSettings(
            hardMode = prefs[Keys.HARD_MODE] ?: false,
            darkTheme = prefs[Keys.DARK_THEME],
            colorBlind = prefs[Keys.COLOR_BLIND] ?: false,
            helpSeen = prefs[Keys.HELP_SEEN] ?: false
        )
    }

    suspend fun setHardMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HARD_MODE] = enabled }
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_THEME] = enabled }
    }

    suspend fun setColorBlind(enabled: Boolean) {
        context.dataStore.edit { it[Keys.COLOR_BLIND] = enabled }
    }

    suspend fun setHelpSeen() {
        context.dataStore.edit { it[Keys.HELP_SEEN] = true }
    }
}