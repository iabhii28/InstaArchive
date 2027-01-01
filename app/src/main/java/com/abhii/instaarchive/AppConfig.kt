package com.abhii.instaarchive

/**
 * Editable app configuration preserved in classes.dex (minify disabled).
 * Language packs, contributors, and app links live under app/src/main/assets/resources/.
 */
object AppConfig {
    const val APP_NAME = "Insta Archive"
    const val DEVELOPER_NAME = "Abhii"

    /** Default theme on first launch: false = Light mode, true = Dark (AMOLED) mode */
    const val DEFAULT_DARK_MODE = false

    /** Light mode colors */
    const val LIGHT_BG_COLOR = "#F5F5F5"
    const val LIGHT_BAR_COLOR = "#FFFFFF"

    /** Dark (AMOLED) mode colors */
    const val DARK_BG_COLOR = "#000000"
    const val DARK_BAR_COLOR = "#121212"

    /** Bundled resource paths inside app/src/main/assets/ */
    const val RESOURCES_DIR = "resources"
    const val LANGUAGES_DIR = "resources/languages"
    const val CONTRIBUTORS_FILE = "resources/contributors.json"
    const val APP_CONFIG_FILE = "resources/app-config.json"
    const val DEVELOPER_AVATAR = "developer/abhii.jpg"
}
