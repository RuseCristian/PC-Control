package com.example.pccontrol

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.pccontrol.network.ConnectionHealthChecker
import com.example.pccontrol.repository.ConnectionRepository
import com.example.pccontrol.repository.ControlLayoutRepository
import com.example.pccontrol.repository.SettingsRepository
import com.example.pccontrol.ui.components.LocalAnimatedBackgroundEnabled
import com.example.pccontrol.ui.components.LocalAnimatedBackgroundStyle
import com.example.pccontrol.ui.screens.AddConnectionScreen
import com.example.pccontrol.ui.screens.ControlScreen
import com.example.pccontrol.ui.screens.DashboardScreen
import com.example.pccontrol.ui.screens.EditConnectionScreen
import com.example.pccontrol.ui.screens.FileBrowserScreen
import com.example.pccontrol.ui.screens.InteractiveTerminalScreen
import com.example.pccontrol.ui.screens.ProcessViewerScreen
import com.example.pccontrol.ui.screens.SETTINGS_SCREEN_ROUTE
import com.example.pccontrol.ui.screens.SettingsScreen
import com.example.pccontrol.ui.theme.PcControlTheme
import com.example.pccontrol.viewmodel.ConnectionFormViewModel
import com.example.pccontrol.viewmodel.DashboardViewModel
import com.example.pccontrol.viewmodel.SettingsViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settingsRepository = remember { SettingsRepository(applicationContext) }
            val settingsViewModel = remember { SettingsViewModel(settingsRepository) }
            val settingsState by settingsViewModel.settingsState.collectAsState()

            PcControlTheme(
                themeMode = settingsState.themeMode,
                accentColor = settingsState.accentColor
            ) {
                CompositionLocalProvider(
                    LocalAnimatedBackgroundEnabled provides settingsState.isAnimatedBackgroundEnabled,
                    LocalAnimatedBackgroundStyle provides settingsState.animatedBackgroundStyle
                ) {
                    PcControlApp(settingsViewModel = settingsViewModel)
                }
            }
        }
    }
}

@Composable
fun PcControlApp(
    settingsViewModel: SettingsViewModel = remember { SettingsViewModel() }
) {
    val context = LocalContext.current.applicationContext
    val navController = rememberNavController()
    val repository = remember { ConnectionRepository(context) }
    val layoutRepository = remember { ControlLayoutRepository(context) }
    val healthChecker = remember { ConnectionHealthChecker(repository) }

    DisposableEffect(healthChecker) {
        healthChecker.startMonitoring()
        onDispose {
            healthChecker.stopMonitoring()
        }
    }

    val settingsState by settingsViewModel.settingsState.collectAsState()
    val dashboardViewModel = remember { DashboardViewModel(repository, healthChecker) }
    val formViewModel: ConnectionFormViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = "dashboard"
    ) {
        composable("dashboard") {
            DashboardScreen(
                viewModel = dashboardViewModel,
                cardOpacity = settingsState.cardOpacity,
                showAccentGlow = settingsState.isCardAccentGlowEnabled,
                onNavigateToAdd = {
                    navController.navigate("add_connection")
                },
                onNavigateToEdit = { connectionId ->
                    navController.navigate("edit_connection/$connectionId")
                },
                onNavigateToSettings = {
                    navController.navigate(SETTINGS_SCREEN_ROUTE)
                },
                onNavigateToControl = { connectionId ->
                    navController.navigate("control_screen/$connectionId")
                }
            )
        }

        composable(SETTINGS_SCREEN_ROUTE) {
            SettingsScreen(
                viewModel = settingsViewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable("add_connection") {
            AddConnectionScreen(
                viewModel = formViewModel,
                repository = repository,
                healthChecker = healthChecker,
                cardOpacity = settingsState.cardOpacity,
                showAccentGlow = settingsState.isCardAccentGlowEnabled,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = "edit_connection/{connectionId}",
            arguments = listOf(
                navArgument("connectionId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val connectionId = backStackEntry.arguments?.getString("connectionId") ?: ""
            EditConnectionScreen(
                connectionId = connectionId,
                viewModel = formViewModel,
                repository = repository,
                healthChecker = healthChecker,
                cardOpacity = settingsState.cardOpacity,
                showAccentGlow = settingsState.isCardAccentGlowEnabled,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = "control_screen/{connectionId}",
            arguments = listOf(
                navArgument("connectionId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val connectionId = backStackEntry.arguments?.getString("connectionId") ?: ""
            ControlScreen(
                connectionId = connectionId,
                repository = repository,
                layoutRepository = layoutRepository,
                healthChecker = healthChecker,
                cardOpacity = settingsState.cardOpacity,
                showAccentGlow = settingsState.isCardAccentGlowEnabled,
                onNavigateToFileBrowser = { id ->
                    navController.navigate("file_browser/$id")
                },
                onNavigateToProcessViewer = { id ->
                    navController.navigate("process_viewer/$id")
                },
                onNavigateToInteractiveTerminal = { id ->
                    navController.navigate("interactive_terminal/$id")
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = "file_browser/{connectionId}",
            arguments = listOf(
                navArgument("connectionId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val connectionId = backStackEntry.arguments?.getString("connectionId") ?: ""
            FileBrowserScreen(
                connectionId = connectionId,
                repository = repository,
                cardOpacity = settingsState.cardOpacity,
                showAccentGlow = settingsState.isCardAccentGlowEnabled,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = "process_viewer/{connectionId}",
            arguments = listOf(
                navArgument("connectionId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val connectionId = backStackEntry.arguments?.getString("connectionId") ?: ""
            ProcessViewerScreen(
                connectionId = connectionId,
                repository = repository,
                cardOpacity = settingsState.cardOpacity,
                showAccentGlow = settingsState.isCardAccentGlowEnabled,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = "interactive_terminal/{connectionId}",
            arguments = listOf(
                navArgument("connectionId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val connectionId = backStackEntry.arguments?.getString("connectionId") ?: ""
            InteractiveTerminalScreen(
                connectionId = connectionId,
                repository = repository,
                cardOpacity = settingsState.cardOpacity,
                showAccentGlow = settingsState.isCardAccentGlowEnabled,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}

@Preview(name = "Dashboard Screen", showBackground = true, backgroundColor = 0xFF101010, widthDp = 412, heightDp = 915)
@Composable
fun DashboardScreenPreview() {
    val repo = remember {
        ConnectionRepository().apply {
            updateOnlineStatus("1", true)
            updateOnlineStatus("2", true)
        }
    }
    PcControlTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            DashboardScreen(
                viewModel = remember { DashboardViewModel(repo) },
                onNavigateToAdd = {},
                onNavigateToEdit = {},
                onNavigateToSettings = {}
            )
        }
    }
}

@Preview(name = "Add Connection Screen", showBackground = true, backgroundColor = 0xFF101010, widthDp = 412, heightDp = 915)
@Composable
fun AddConnectionScreenPreview() {
    PcControlTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            AddConnectionScreen(
                viewModel = remember { ConnectionFormViewModel() },
                repository = remember { ConnectionRepository() },
                onNavigateBack = {}
            )
        }
    }
}
