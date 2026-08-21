package com.abhii.instaarchive.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.abhii.instaarchive.domain.model.AnimationSpeed
import com.abhii.instaarchive.domain.model.AppSettings
import com.abhii.instaarchive.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_settings")

class UserPreferencesRepository(private val context: Context) {

    private object PreferencesKeys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val HAPTIC_FEEDBACK = booleanPreferencesKey("haptic_feedback")
        val ANIMATIONS_ENABLED = booleanPreferencesKey("animations_enabled")
        val ANIMATION_SPEED = stringPreferencesKey("animation_speed")
        val COMPACT_MODE = booleanPreferencesKey("compact_mode")
        val AUTO_SAVE = booleanPreferencesKey("auto_save")
        val CONFIRM_BEFORE_DELETE = booleanPreferencesKey("confirm_before_delete")
        val AUTOMATIC_BACKUP = booleanPreferencesKey("automatic_backup")
        val AUTO_BACKUP_BEFORE_CHANGES = booleanPreferencesKey("auto_backup_before_changes")
        val MAX_BACKUP_HISTORY = intPreferencesKey("max_backup_history")
    }

    val appSettingsFlow: Flow<AppSettings> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            val themeStr = preferences[PreferencesKeys.THEME_MODE] ?: ThemeMode.BLACK.name
            val theme = try {
                ThemeMode.valueOf(themeStr)
            } catch (e: Exception) {
                ThemeMode.BLACK
            }

            val animSpeedStr = preferences[PreferencesKeys.ANIMATION_SPEED] ?: AnimationSpeed.NORMAL.name
            val animSpeed = try {
                AnimationSpeed.valueOf(animSpeedStr)
            } catch (e: Exception) {
                AnimationSpeed.NORMAL
            }

            AppSettings(
                theme = theme,
                hapticFeedback = preferences[PreferencesKeys.HAPTIC_FEEDBACK] ?: true,
                animationsEnabled = preferences[PreferencesKeys.ANIMATIONS_ENABLED] ?: true,
                animationSpeed = animSpeed,
                compactMode = preferences[PreferencesKeys.COMPACT_MODE] ?: false,
                autoSave = preferences[PreferencesKeys.AUTO_SAVE] ?: true,
                confirmBeforeDelete = preferences[PreferencesKeys.CONFIRM_BEFORE_DELETE] ?: true,
                automaticBackup = preferences[PreferencesKeys.AUTOMATIC_BACKUP] ?: false,
                autoBackupBeforeChanges = preferences[PreferencesKeys.AUTO_BACKUP_BEFORE_CHANGES] ?: true,
                maxBackupHistory = preferences[PreferencesKeys.MAX_BACKUP_HISTORY] ?: 10
            )
        }

    suspend fun updateTheme(themeMode: ThemeMode) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.THEME_MODE] = themeMode.name
        }
    }

    suspend fun updateHapticFeedback(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.HAPTIC_FEEDBACK] = enabled
        }
    }

    suspend fun updateAnimationsEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.ANIMATIONS_ENABLED] = enabled
        }
    }

    suspend fun updateAnimationSpeed(speed: AnimationSpeed) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.ANIMATION_SPEED] = speed.name
        }
    }

    suspend fun updateCompactMode(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.COMPACT_MODE] = enabled
        }
    }

    suspend fun updateAutoSave(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.AUTO_SAVE] = enabled
        }
    }

    suspend fun updateConfirmBeforeDelete(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.CONFIRM_BEFORE_DELETE] = enabled
        }
    }

    suspend fun updateAutomaticBackup(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.AUTOMATIC_BACKUP] = enabled
        }
    }

    suspend fun updateAutoBackupBeforeChanges(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.AUTO_BACKUP_BEFORE_CHANGES] = enabled
        }
    }

    suspend fun updateMaxBackupHistory(max: Int) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.MAX_BACKUP_HISTORY] = max
        }
    }
}
