package com.scripturepath.app.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.scripturepath.app.ui.screens.BibleBrowserScreen
import com.scripturepath.app.ui.screens.HeroesScreen
import com.scripturepath.app.ui.screens.MilestonesScreen
import com.scripturepath.app.ui.screens.StoryReaderScreen
import com.scripturepath.app.ui.screens.TodayScreen
import com.scripturepath.app.viewmodel.BibleViewModel
import com.scripturepath.app.viewmodel.MilestonesViewModel
import com.scripturepath.app.viewmodel.StoryViewModel
import com.scripturepath.app.viewmodel.TodayViewModel

sealed class TabRoute(val route: String, val label: String, val icon: ImageVector) {
    data object Today : TabRoute("today", "Today", Icons.Default.Today)
    data object Heroes : TabRoute("heroes", "Heroes", Icons.Default.Explore)
    data object Bible : TabRoute("bible", "Bible", Icons.Default.AutoStories)
    data object Milestones : TabRoute("milestones", "Milestones", Icons.Default.EmojiEvents)
}

@Composable
fun ScripturePathNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val tabs = listOf(TabRoute.Today, TabRoute.Heroes, TabRoute.Bible, TabRoute.Milestones)
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val showTabNav = tabs.any { it.route == currentDestination?.route }
    val isExpandedScreen = LocalConfiguration.current.screenWidthDp >= 600

    val todayViewModel: TodayViewModel = viewModel()
    val bibleViewModel: BibleViewModel = viewModel()
    val milestonesViewModel: MilestonesViewModel = viewModel()

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        modifier = modifier,
        bottomBar = {
            if (showTabNav && !isExpandedScreen) {
                NavigationBar {
                    tabs.forEach { tab ->
                        val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateToTab(tab.route) },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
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
            if (showTabNav && isExpandedScreen) {
                NavigationRail {
                    tabs.forEach { tab ->
                        val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                        NavigationRailItem(
                            selected = selected,
                            onClick = { navigateToTab(tab.route) },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }

            Box(
                modifier = Modifier.weight(1f).fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                NavHost(
                    navController = navController,
                    startDestination = TabRoute.Today.route,
                    modifier = if (isExpandedScreen) {
                        Modifier.widthIn(max = 860.dp).fillMaxSize()
                    } else {
                        Modifier.fillMaxSize()
                    }
                ) {
                    composable(TabRoute.Today.route) {
                        TodayScreen(
                            viewModel = todayViewModel,
                            onOpenCharacter = { id -> navController.navigate("story/$id") },
                            onOpenBible = { navigateToTab(TabRoute.Bible.route) }
                        )
                    }
                    composable(TabRoute.Heroes.route) {
                        HeroesScreen(
                            viewModel = todayViewModel,
                            onOpenCharacter = { id -> navController.navigate("story/$id") }
                        )
                    }
                    composable(TabRoute.Bible.route) {
                        BibleBrowserScreen(
                            viewModel = bibleViewModel,
                            onOpenCharacter = { id -> navController.navigate("story/$id") }
                        )
                    }
                    composable(TabRoute.Milestones.route) {
                        MilestonesScreen(viewModel = milestonesViewModel)
                    }
                    composable(
                        route = "story/{characterId}",
                        arguments = listOf(navArgument("characterId") { type = NavType.IntType })
                    ) { backStackEntry ->
                        val charId = backStackEntry.arguments?.getInt("characterId") ?: 1
                        val storyViewModel: StoryViewModel = viewModel()
                        StoryReaderScreen(
                            characterId = charId,
                            viewModel = storyViewModel,
                            onBack = { navController.popBackStack() },
                            onOpenNextCharacter = { nextId ->
                                navController.navigate("story/$nextId") {
                                    popUpTo("story/$charId") { inclusive = true }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
