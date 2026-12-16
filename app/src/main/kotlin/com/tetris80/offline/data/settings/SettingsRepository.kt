package com.tetris80.offline.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.tetris80.offline.engine.ClassicRules
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "tetris_settings"
)

data class UserSettings(
    val hapticsEnabled: Boolean = true,
    val ghostPieceEnabled: Boolean = true,
    val hardDropEnabled: Boolean = false,
    val lastStartLevel: Int = 0
)

class SettingsRepository(private val context: Context) {

    val settingsFlow: Flow<UserSettings> = context.settingsDataStore.data.map { prefs ->
        UserSettings(
            hapticsEnabled = prefs[KEY_HAPTICS] ?: true,
            ghostPieceEnabled = prefs[KEY_GHOST] ?: true,
            hardDropEnabled = prefs[KEY_HARD_DROP] ?: false,
            lastStartLevel = (prefs[KEY_LAST_START_LEVEL] ?: 0).coerceIn(
                ClassicRules.MIN_START_LEVEL,
                ClassicRules.MAX_START_LEVEL
            )
        )
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[KEY_HAPTICS] = enabled }
    }

    suspend fun setGhostPieceEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[KEY_GHOST] = enabled }
    }

    suspend fun setHardDropEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[KEY_HARD_DROP] = enabled }
    }

    suspend fun setLastStartLevel(level: Int) {
        val clamped = level.coerceIn(ClassicRules.MIN_START_LEVEL, ClassicRules.MAX_START_LEVEL)
        context.settingsDataStore.edit { it[KEY_LAST_START_LEVEL] = clamped }
    }

    companion object {
        private val KEY_HAPTICS = booleanPreferencesKey("haptics_enabled")
        private val KEY_GHOST = booleanPreferencesKey("ghost_piece_enabled")
        private val KEY_HARD_DROP = booleanPreferencesKey("hard_drop_enabled")
        private val KEY_LAST_START_LEVEL = intPreferencesKey("last_start_level")
    }
}
