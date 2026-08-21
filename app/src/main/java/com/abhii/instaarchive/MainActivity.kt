package com.abhii.instaarchive

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.abhii.instaarchive.ui.MainViewModel
import com.abhii.instaarchive.ui.about.AboutScreen
import com.abhii.instaarchive.ui.about.ChangelogScreen
import com.abhii.instaarchive.ui.home.HomeScreen
import com.abhii.instaarchive.ui.navigation.BottomNavigationBar
import com.abhii.instaarchive.ui.navigation.Screen
import com.abhii.instaarchive.ui.settings.SettingsScreen
import com.abhii.instaarchive.ui.theme.InstaArchiveTheme
import com.abhii.instaarchive.ui.tools.cleaner.BackupCleanerScreen
import com.abhii.instaarchive.ui.tools.compare.CompareBackupScreen
import com.abhii.instaarchive.ui.tools.comparemapping.CompareMappingScreen
import com.abhii.instaarchive.ui.tools.creator.JsonCreatorScreen
import com.abhii.instaarchive.ui.tools.formatter.JsonFormatterScreen
import com.abhii.instaarchive.ui.tools.info.BackupInfoScreen
import com.abhii.instaarchive.ui.tools.jsonviewer.JsonViewerScreen
import com.abhii.instaarchive.ui.tools.mapping.MappingViewerScreen
import com.abhii.instaarchive.ui.tools.merge.MergeBackupScreen
import com.abhii.instaarchive.ui.tools.validator.BackupValidatorScreen
import com.abhii.instaarchive.ui.upload.UploadScreen

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            val settings by viewModel.settings.collectAsState()

            InstaArchiveTheme(settings = settings) {
                MainAppContent(viewModel = viewModel, settings = settings)
            }
        }
    }
}

@Composable
fun MainAppContent(viewModel: MainViewModel, settings: com.abhii.instaarchive.domain.model.AppSettings) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val isBottomBarVisible = currentRoute in listOf(
        Screen.Home.route,
        Screen.Upload.route,
        Screen.Settings.route
    )

    val duration = when (settings.animationSpeed) {
        com.abhii.instaarchive.domain.model.AnimationSpeed.SLOW -> 600
        com.abhii.instaarchive.domain.model.AnimationSpeed.NORMAL -> 300
        com.abhii.instaarchive.domain.model.AnimationSpeed.FAST -> 150
    }

    val enterTransition: AnimatedContentTransitionScope<androidx.navigation.NavBackStackEntry>.() -> EnterTransition = {
        if (settings.animationsEnabled) fadeIn(animationSpec = tween(duration)) else EnterTransition.None
    }
    val exitTransition: AnimatedContentTransitionScope<androidx.navigation.NavBackStackEntry>.() -> ExitTransition = {
        if (settings.animationsEnabled) fadeOut(animationSpec = tween(duration)) else ExitTransition.None
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (isBottomBarVisible) {
                BottomNavigationBar(
                    currentRoute = currentRoute,
                    onNavigate = { targetRoute ->
                        navController.navigate(targetRoute) {
                            popUpTo(Screen.Home.route) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding),
            enterTransition = enterTransition,
            exitTransition = exitTransition,
            popEnterTransition = enterTransition,
            popExitTransition = exitTransition
        ) {
            // Primary Tabs
            composable(Screen.Home.route) {
                HomeScreen(onNavigate = { route -> navController.navigate(route) })
            }
            composable(Screen.Upload.route) {
                UploadScreen(
                    viewModel = viewModel,
                    onNavigate = { route -> navController.navigate(route) }
                )
            }
            composable(Screen.Settings.route) {
                SettingsScreen(
                    viewModel = viewModel,
                    onNavigate = { route -> navController.navigate(route) }
                )
            }

            // Tools
            composable(Screen.MergeBackup.route) {
                MergeBackupScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
            }
            composable(Screen.CompareBackup.route) {
                CompareBackupScreen(onBack = { navController.popBackStack() })
            }
            composable(Screen.BackupValidator.route) {
                BackupValidatorScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
            }
            composable(Screen.BackupCleaner.route) {
                BackupCleanerScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
            }
            composable(Screen.BackupInfo.route) {
                BackupInfoScreen(onBack = { navController.popBackStack() })
            }
            composable(Screen.MappingViewer.route) {
                MappingViewerScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
            }
            composable(Screen.JsonViewer.route) {
                JsonViewerScreen(onBack = { navController.popBackStack() })
            }
            composable(Screen.JsonFormatter.route) {
                JsonFormatterScreen(onBack = { navController.popBackStack() })
            }
            composable(Screen.JsonCreator.route) {
                JsonCreatorScreen(onBack = { navController.popBackStack() })
            }
            composable(Screen.CompareMapping.route) {
                CompareMappingScreen(onBack = { navController.popBackStack() })
            }

            // About & Changelog
            composable(Screen.About.route) {
                AboutScreen(
                    onBack = { navController.popBackStack() },
                    onNavigate = { route -> navController.navigate(route) }
                )
            }
            composable(Screen.Changelog.route) {
                ChangelogScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}
