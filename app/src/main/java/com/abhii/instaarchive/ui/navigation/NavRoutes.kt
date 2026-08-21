package com.abhii.instaarchive.ui.navigation

sealed class Screen(val route: String) {
    // Primary 3 Tabs
    object Home : Screen("home")
    object Upload : Screen("upload")
    object Settings : Screen("settings")

    // Tool Screens
    object MergeBackup : Screen("tool/merge")
    object CompareBackup : Screen("tool/compare")
    object BackupValidator : Screen("tool/validator")
    object BackupCleaner : Screen("tool/cleaner")
    object BackupInfo : Screen("tool/info")
    object MappingViewer : Screen("tool/mapping")
    object JsonViewer : Screen("tool/json-viewer")
    object JsonFormatter : Screen("tool/json-formatter")
    object JsonCreator : Screen("tool/json-creator")
    object CompareMapping : Screen("tool/mapping-compare")

    // Info Screens
    object About : Screen("about")
    object Changelog : Screen("changelog")
}
