package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.model.GameType
import com.example.ui.screens.DailyChallengeScreen
import com.example.ui.screens.GamePlayScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LevelSelectScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.StatsAndProfileScreen
import com.example.ui.theme.EspritLogikTheme
import com.example.ui.viewmodel.GamePlayViewModel
import com.example.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val mainViewModel: MainViewModel = viewModel()
            val themeMode by mainViewModel.themeMode.collectAsStateWithLifecycle()
            val isProfileLoaded by mainViewModel.isProfileLoaded.collectAsStateWithLifecycle()
            val profile by mainViewModel.playerProfile.collectAsStateWithLifecycle()

            EspritLogikTheme(themeMode = themeMode) {
                if (!isProfileLoaded) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                    )
                } else if (profile == null) {
                    OnboardingScreen(
                        onComplete = { name, age ->
                            mainViewModel.saveProfile(name, age)
                        }
                    )
                } else {
                    EspritLogikAppShell(mainViewModel = mainViewModel)
                }
            }
        }
    }
}

private enum class TopTab(
    val route: String,
    val labelFr: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("home", "Jeux", Icons.Filled.GridView, Icons.Outlined.GridView),
    DAILY("daily", "Défis", Icons.Filled.Bolt, Icons.Outlined.Bolt),
    PROFILE("profile", "Profil & stats", Icons.Filled.Psychology, Icons.Outlined.Psychology)
}

@Composable
private fun EspritLogikAppShell(mainViewModel: MainViewModel) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentRoute = currentDestination?.route

    val profile by mainViewModel.playerProfile.collectAsStateWithLifecycle()
    val themeMode by mainViewModel.themeMode.collectAsStateWithLifecycle()
    val iqEstimate by mainViewModel.iqEstimate.collectAsStateWithLifecycle()
    val progressByGame by mainViewModel.progressByGame.collectAsStateWithLifecycle()
    val todayDaily by mainViewModel.todayDaily.collectAsStateWithLifecycle()
    val recentHistory by mainViewModel.recentHistory.collectAsStateWithLifecycle()

    val showTopLevelChrome = currentRoute in TopTab.entries.map { it.route }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        val navigateToTab: (TopTab) -> Unit = { tab ->
            navController.navigate(tab.route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        Scaffold(
            contentWindowInsets = if (showTopLevelChrome) WindowInsets.safeDrawing else WindowInsets(0),
            bottomBar = {
                if (showTopLevelChrome && !useNavRail) {
                    NavigationBar(windowInsets = WindowInsets.navigationBars) {
                        TopTab.entries.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.labelFr
                                    )
                                },
                                label = { Text(tab.labelFr) },
                                modifier = Modifier.testTag("nav_${tab.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showTopLevelChrome && useNavRail) {
                    NavigationRail {
                        TopTab.entries.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.labelFr
                                    )
                                },
                                label = { Text(tab.labelFr) }
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = TopTab.HOME.route,
                    modifier = Modifier.weight(1f).fillMaxSize()
                ) {
                    composable(TopTab.HOME.route) {
                        HomeScreen(
                            profile = profile,
                            iqEstimate = iqEstimate,
                            progressByGame = progressByGame,
                            todayDaily = todayDaily,
                            themeMode = themeMode,
                            onToggleTheme = { mainViewModel.cycleThemeMode() },
                            onOpenGame = { game -> navController.navigate("levels/${game.id}") },
                            onOpenDailyTab = { navigateToTab(TopTab.DAILY) },
                            onOpenProfileTab = { navigateToTab(TopTab.PROFILE) }
                        )
                    }

                    composable(TopTab.DAILY.route) {
                        DailyChallengeScreen(
                            daily = todayDaily,
                            dailyStreak = iqEstimate.dailyStreak,
                            levelForSlot = { slot -> mainViewModel.dailyLevelForSlot(slot) },
                            onStartDailyGame = { gameType, level, slotIndex ->
                                navController.navigate("play/${gameType.id}/$level?daily=true&slot=$slotIndex")
                            }
                        )
                    }

                    composable(TopTab.PROFILE.route) {
                        StatsAndProfileScreen(
                            profile = profile,
                            iqEstimate = iqEstimate,
                            recentHistory = recentHistory,
                            themeMode = themeMode,
                            onSetThemeMode = { mainViewModel.setThemeMode(it) },
                            onUpdateProfile = { name, age -> mainViewModel.saveProfile(name, age) }
                        )
                    }

                    composable(
                        route = "levels/{gameId}",
                        arguments = listOf(navArgument("gameId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val gameId = backStackEntry.arguments?.getString("gameId") ?: GameType.SUDOKU.id
                        val gameType = GameType.fromId(gameId) ?: GameType.SUDOKU
                        LevelSelectScreen(
                            gameType = gameType,
                            progressList = progressByGame[gameType.id] ?: emptyList(),
                            onBack = { navController.popBackStack() },
                            onSelectLevel = { level ->
                                navController.navigate("play/${gameType.id}/$level?daily=false&slot=-1")
                            }
                        )
                    }

                    composable(
                        route = "play/{gameId}/{level}?daily={daily}&slot={slot}",
                        arguments = listOf(
                            navArgument("gameId") { type = NavType.StringType },
                            navArgument("level") { type = NavType.IntType },
                            navArgument("daily") { type = NavType.BoolType; defaultValue = false },
                            navArgument("slot") { type = NavType.IntType; defaultValue = -1 }
                        )
                    ) { backStackEntry ->
                        val gameId = backStackEntry.arguments?.getString("gameId") ?: GameType.SUDOKU.id
                        val level = backStackEntry.arguments?.getInt("level") ?: 1
                        val isDaily = backStackEntry.arguments?.getBoolean("daily") ?: false
                        val slot = backStackEntry.arguments?.getInt("slot") ?: -1
                        val gameType = GameType.fromId(gameId) ?: GameType.SUDOKU
                        val seedOffset = if (isDaily) mainViewModel.dailySeedOffset() else 0

                        val factory = object : ViewModelProvider.Factory {
                            @Suppress("UNCHECKED_CAST")
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                return GamePlayViewModel(
                                    repository = mainViewModel.repository,
                                    gameType = gameType,
                                    level = level,
                                    isDailyChallenge = isDaily,
                                    dailySlotIndex = slot,
                                    seedOffset = seedOffset
                                ) as T
                            }
                        }
                        val gameViewModel: GamePlayViewModel = viewModel(
                            key = "play_${gameType.id}_${level}_${isDaily}_$slot",
                            factory = factory
                        )

                        GamePlayScreen(
                            viewModel = gameViewModel,
                            onBack = { navController.popBackStack() },
                            onNextLevel = { nextLevel ->
                                navController.navigate("play/${gameType.id}/$nextLevel?daily=false&slot=-1") {
                                    popUpTo("play/${gameType.id}/$level?daily=$isDaily&slot=$slot") {
                                        inclusive = true
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
