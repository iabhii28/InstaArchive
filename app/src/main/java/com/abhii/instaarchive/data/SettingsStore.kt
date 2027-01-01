package com.abhii.instaarchive.data

import android.content.Context

object SettingsStore {
    private const val PREFS_NAME = "insta_archive_settings"
    private const val KEY_THEME = "theme"
    private const val KEY_LANGUAGE = "language"
    private const val KEY_HAPTIC = "hapticFeedback"
    private const val KEY_CONFIRM_DELETE = "confirmBeforeDelete"
    private const val KEY_NOTIFICATIONS = "notificationsEnabled"
    private const val KEY_NOTIFY_TOOL = "notifyOnToolComplete"
    private const val KEY_AUTO_CHECK_UPDATES = "autoCheckUpdates"

    fun load(context: Context): AppSettings {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val rawTheme = prefs.getString(KEY_THEME, ThemeMode.SYSTEM.name)
        val theme = ThemeMode.entries.firstOrNull { it.name == rawTheme } ?: ThemeMode.SYSTEM
        val language = AppLanguage.fromCode(prefs.getString(KEY_LANGUAGE, "en"))
        return AppSettings(
            theme = theme,
            language = language,
            hapticFeedback = prefs.getBoolean(KEY_HAPTIC, true),
            confirmBeforeDelete = prefs.getBoolean(KEY_CONFIRM_DELETE, true),
            notificationsEnabled = prefs.getBoolean(KEY_NOTIFICATIONS, true),
            notifyOnToolComplete = prefs.getBoolean(KEY_NOTIFY_TOOL, true),
            autoCheckUpdates = prefs.getBoolean(KEY_AUTO_CHECK_UPDATES, true)
        )
    }

    fun save(context: Context, settings: AppSettings) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(KEY_THEME, settings.theme.name)
            .putString(KEY_LANGUAGE, settings.language.code)
            .putBoolean(KEY_HAPTIC, settings.hapticFeedback)
            .putBoolean(KEY_CONFIRM_DELETE, settings.confirmBeforeDelete)
            .putBoolean(KEY_NOTIFICATIONS, settings.notificationsEnabled)
            .putBoolean(KEY_NOTIFY_TOOL, settings.notifyOnToolComplete)
            .putBoolean(KEY_AUTO_CHECK_UPDATES, settings.autoCheckUpdates)
            .apply()
    }
}
