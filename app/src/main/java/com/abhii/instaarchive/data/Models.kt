package com.abhii.instaarchive.data

const val APP_VERSION: String = "2.1"

enum class ThemeMode {
    SYSTEM,
    BLACK,
    WHITE
}

enum class AppLanguage(val code: String, val label: String) {
    EN("en", "English"),
    PT_BR("pt-BR", "Português (Brasil)"),
    ES("es", "Español"),
    TR("tr", "Türkçe"),
    FR("fr", "Français");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: EN
    }
}

enum class SettingsCategory {
    APPEARANCE,
    BEHAVIOUR,
    NOTIFICATION,
    UPDATES,
    ABOUT
}

enum class AppRoute(val path: String) {
    HOME("home"),
    CONVERT("convert"),
    SETTINGS("settings"),
    TOOL_MERGE("tool/merge"),
    TOOL_COMPARE("tool/compare"),
    TOOL_IMPROVE_SIZE("tool/improve-size"),
    TOOL_FLAG_ANALYSER("tool/flag-analyser"),
    TOOL_JSON_CREATOR("tool/json-creator"),
    TOOL_MAPPING_COMPARE("tool/mapping-compare"),
    TOOL_JSON_TO_ZIP("tool/json-to-zip"),
    TOOL_ZIP_TO_JSON("tool/zip-to-json"),
    TOOL_IBACKUP_TO_JSON("tool/ibackup-to-json"),
    TOOL_JSON_TO_IBACKUP("tool/json-to-ibackup"),
    TOOL_ECLIPSE_CONVERT("tool/eclipse-convert"),
    TOOL_JSON_TO_AIR("tool/json-to-air"),
    TOOL_AIR_TO_JSON("tool/air-to-json"),
    CREDITS("credits"),
    CONTRIBUTORS("contributors"),
    ABOUT("about"),
    DEVELOPER("developer");

    val tabIndex: Int
        get() = when (this) {
            CONVERT,
            TOOL_JSON_TO_ZIP,
            TOOL_ZIP_TO_JSON,
            TOOL_IBACKUP_TO_JSON,
            TOOL_JSON_TO_IBACKUP,
            TOOL_ECLIPSE_CONVERT,
            TOOL_JSON_TO_AIR,
            TOOL_AIR_TO_JSON -> 1

            SETTINGS,
            ABOUT,
            CREDITS,
            CONTRIBUTORS,
            DEVELOPER -> 2

            else -> 0
        }

    val isTopLevelTab: Boolean
        get() = this == HOME || this == CONVERT || this == SETTINGS
}

enum class NavDirection {
    FORWARD,
    BACKWARD
}

data class AppSettings(
    val theme: ThemeMode = ThemeMode.SYSTEM,
    val language: AppLanguage = AppLanguage.EN,
    val hapticFeedback: Boolean = true,
    val confirmBeforeDelete: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val notifyOnToolComplete: Boolean = true,
    val autoCheckUpdates: Boolean = true
)

enum class ToastVariant {
    INFO,
    SUCCESS,
    ERROR
}

data class ToastItem(
    val id: Long,
    val message: String,
    val variant: ToastVariant = ToastVariant.INFO
)
