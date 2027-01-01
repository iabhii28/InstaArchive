package com.abhii.instaarchive

import android.content.res.Configuration
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalConfiguration
import com.abhii.instaarchive.data.AppRoute
import com.abhii.instaarchive.data.SettingsStore
import com.abhii.instaarchive.data.ThemeMode
import com.abhii.instaarchive.ui.components.AppShell
import com.abhii.instaarchive.ui.components.LocalHapticEnabled
import com.abhii.instaarchive.ui.components.LocalTranslations
import com.abhii.instaarchive.ui.components.UpdatePopup
import com.abhii.instaarchive.ui.components.rememberAppNavController
import com.abhii.instaarchive.ui.components.rememberAppState
import com.abhii.instaarchive.ui.screens.AboutScreen
import com.abhii.instaarchive.ui.screens.ContributorsScreen
import com.abhii.instaarchive.ui.screens.ConvertScreen
import com.abhii.instaarchive.ui.screens.CreditsScreen
import com.abhii.instaarchive.ui.screens.DeveloperScreen
import com.abhii.instaarchive.ui.screens.HomeScreen
import com.abhii.instaarchive.ui.screens.SettingsScreen
import com.abhii.instaarchive.ui.screens.tools.AirToJsonScreen
import com.abhii.instaarchive.ui.screens.tools.CompareBackupScreen
import com.abhii.instaarchive.ui.screens.tools.CompareMappingScreen
import com.abhii.instaarchive.ui.screens.tools.Eclipse2ConverterScreen
import com.abhii.instaarchive.ui.screens.tools.FlagAnalyserScreen
import com.abhii.instaarchive.ui.screens.tools.IBackupToJsonScreen
import com.abhii.instaarchive.ui.screens.tools.ImproveBackupSizeScreen
import com.abhii.instaarchive.ui.screens.tools.JsonCreatorScreen
import com.abhii.instaarchive.ui.screens.tools.JsonToAirScreen
import com.abhii.instaarchive.ui.screens.tools.JsonToIBackupScreen
import com.abhii.instaarchive.ui.screens.tools.JsonToZipScreen
import com.abhii.instaarchive.ui.screens.tools.MergeBackupScreen
import com.abhii.instaarchive.ui.screens.tools.ZipToJsonScreen
import com.abhii.instaarchive.ui.theme.InstaArchiveTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val initialSettings = SettingsStore.load(this)
        val systemDarkAtStart =
            (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        applySystemBars(resolveIsDark(initialSettings.theme, systemDarkAtStart))

        setContent {
            val appState = rememberAppState(this)
            val navController = rememberAppNavController()
            val isWideScreen = LocalConfiguration.current.screenWidthDp >= 768
            val systemInDark = isSystemInDarkTheme()
            val effectiveDark = resolveIsDark(appState.settings.theme, systemInDark)

            LaunchedEffect(Unit) {
                appState.initialize()
            }

            LaunchedEffect(effectiveDark) {
                applySystemBars(effectiveDark)
            }

            CompositionLocalProvider(
                LocalHapticEnabled provides appState.settings.hapticFeedback,
                LocalTranslations provides appState.translations
            ) {
                InstaArchiveTheme(themeMode = appState.settings.theme) {
                    AppShell(
                        navController = navController,
                        t = appState.translations,
                        toasts = appState.toasts,
                        onDismissToast = { appState.dismissToast(it) },
                        onToggleTheme = { appState.toggleTheme(effectiveDark) },
                        hasSettingsBadge = appState.updateInfo?.hasNewUpdate == true
                    ) { route, settingsCategory ->
                        when (route) {
                            AppRoute.HOME -> HomeScreen(
                                t = appState.translations,
                                onNavigate = { navController.navigate(it) }
                            )

                            AppRoute.CONVERT -> ConvertScreen(
                                t = appState.translations,
                                onNavigate = { navController.navigate(it) },
                                isWideScreen = isWideScreen
                            )

                            AppRoute.SETTINGS -> SettingsScreen(
                                appState = appState,
                                categoryOverride = settingsCategory,
                                onSelectCategory = { navController.selectSettingsCategory(it) },
                                onNavigate = { navController.navigate(it) },
                                isWideScreen = isWideScreen
                            )

                            AppRoute.TOOL_MERGE -> MergeBackupScreen(appState = appState)
                            AppRoute.TOOL_COMPARE -> CompareBackupScreen(appState = appState)
                            AppRoute.TOOL_IMPROVE_SIZE -> ImproveBackupSizeScreen(appState = appState)
                            AppRoute.TOOL_FLAG_ANALYSER -> FlagAnalyserScreen(appState = appState)
                            AppRoute.TOOL_JSON_CREATOR -> JsonCreatorScreen(appState = appState)
                            AppRoute.TOOL_MAPPING_COMPARE -> CompareMappingScreen(appState = appState)
                            AppRoute.TOOL_JSON_TO_ZIP -> JsonToZipScreen(appState = appState)
                            AppRoute.TOOL_ZIP_TO_JSON -> ZipToJsonScreen(appState = appState)
                            AppRoute.TOOL_IBACKUP_TO_JSON -> IBackupToJsonScreen(appState = appState)
                            AppRoute.TOOL_JSON_TO_IBACKUP -> JsonToIBackupScreen(appState = appState)
                            AppRoute.TOOL_ECLIPSE_CONVERT -> Eclipse2ConverterScreen(appState = appState)
                            AppRoute.TOOL_JSON_TO_AIR -> JsonToAirScreen(appState = appState)
                            AppRoute.TOOL_AIR_TO_JSON -> AirToJsonScreen(appState = appState)

                            AppRoute.CREDITS -> CreditsScreen(appState = appState)
                            AppRoute.CONTRIBUTORS -> ContributorsScreen(appState = appState)
                            AppRoute.ABOUT -> AboutScreen(
                                appState = appState,
                                onNavigate = { navController.navigate(it) }
                            )
                            AppRoute.DEVELOPER -> DeveloperScreen(appState = appState)
                        }
                    }

                    UpdatePopup(appState = appState)
                }
            }
        }
    }

    private fun resolveIsDark(theme: ThemeMode, systemInDark: Boolean): Boolean = when (theme) {
        ThemeMode.SYSTEM -> systemInDark
        ThemeMode.BLACK -> true
        ThemeMode.WHITE -> false
    }

    private fun applySystemBars(isDark: Boolean) {
        if (isDark) {
            enableEdgeToEdge(
                statusBarStyle = SystemBarStyle.dark(Color.BLACK),
                navigationBarStyle = SystemBarStyle.dark(Color.BLACK)
            )
        } else {
            enableEdgeToEdge(
                statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
                navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
            )
        }
    }
}
