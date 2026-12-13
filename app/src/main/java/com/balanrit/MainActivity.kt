package com.balanrit

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.balanrit.data.Prefs
import com.balanrit.ui.screens.HabitEditScreen
import com.balanrit.ui.screens.HabitsScreen
import com.balanrit.ui.screens.HistoryScreen
import com.balanrit.ui.screens.OnboardingScreen
import com.balanrit.ui.screens.ProfileScreen
import com.balanrit.ui.screens.RemindersScreen
import com.balanrit.ui.screens.SettingsScreen
import com.balanrit.ui.screens.StatsScreen
import com.balanrit.ui.screens.TodayScreen
import com.balanrit.ui.theme.BalanRitTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val app = application as BalanRitApp
        val prefs = app.repository.prefs

        lifecycleScope.launch(Dispatchers.IO) {
            app.scheduler.scheduleAll(app.repository.habits())
        }

        setContent {
            var themePref by remember { mutableIntStateOf(prefs.theme) }

            val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
            LaunchedEffect(Unit) {
                if (Build.VERSION.SDK_INT >= 33 &&
                    ContextCompat.checkSelfPermission(this@MainActivity, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                ) {
                    launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }

            BalanRitTheme(themePref) {
                val nav = rememberNavController()
                val backStack by nav.currentBackStackEntryAsState()
                val route = backStack?.destination?.route
                val tabs = remember {
                    listOf(
                        AppTab("today", "Сегодня", Icons.Filled.Home),
                        AppTab("habits", "Привычки", Icons.Filled.List),
                        AppTab("reminders", "Напоминания", Icons.Filled.Notifications),
                        AppTab("stats", "Статистика", Icons.Filled.DateRange),
                        AppTab("settings", "Настройки", Icons.Filled.Settings)
                    )
                }
                val showTabs = tabs.any { it.route == route }

                BoxWithConstraints(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                    val wide = maxWidth >= 600.dp

                    if (wide && showTabs) {
                        // Планшет / ландшафт: боковая навигация и центрированная колонка.
                        Row(Modifier.fillMaxSize().systemBarsPadding()) {
                            NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                                tabs.forEach { tab ->
                                    NavigationRailItem(
                                        selected = route == tab.route,
                                        onClick = { nav.navigateTab(tab.route) },
                                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                                        label = { Text(tab.label, fontSize = 9.5.sp, maxLines = 1) },
                                        colors = railItemColors()
                                    )
                                }
                            }
                            Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.TopCenter) {
                                SharedTransitionLayout {
                                    AppNavHost(
                                        nav = nav,
                                        prefs = prefs,
                                        onThemeChanged = {
                                            prefs.theme = it
                                            themePref = it
                                        },
                                        sharedTransitionScope = this,
                                        modifier = Modifier.fillMaxSize().widthIn(max = 840.dp)
                                    )
                                }
                            }
                        }
                    } else {
                        Scaffold(
                            containerColor = MaterialTheme.colorScheme.background,
                            bottomBar = {
                                if (showTabs) {
                                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                                        tabs.forEach { tab ->
                                            NavigationBarItem(
                                                selected = route == tab.route,
                                                onClick = { nav.navigateTab(tab.route) },
                                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                                label = { Text(tab.label, fontSize = 9.5.sp, maxLines = 1) },
                                                colors = barItemColors()
                                            )
                                        }
                                    }
                                }
                            }
                        ) { padding ->
                            SharedTransitionLayout {
                                AppNavHost(
                                    nav = nav,
                                    prefs = prefs,
                                    onThemeChanged = {
                                        prefs.theme = it
                                        themePref = it
                                    },
                                    sharedTransitionScope = this,
                                    modifier = Modifier
                                        .padding(padding)
                                        .statusBarsPadding()
                                        .widthIn(max = 840.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    private fun NavHostController.navigateTab(route: String) {
        navigate(route) {
            popUpTo(graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }
}

@Composable
private fun railItemColors() = NavigationRailItemDefaults.colors(
    selectedIconColor = MaterialTheme.colorScheme.primary,
    selectedTextColor = MaterialTheme.colorScheme.primary,
    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
)

@Composable
private fun barItemColors() = NavigationBarItemDefaults.colors(
    selectedIconColor = MaterialTheme.colorScheme.primary,
    selectedTextColor = MaterialTheme.colorScheme.primary,
    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
)

private val topLevelRoutes = setOf("today", "habits", "reminders", "stats", "settings")

private fun AnimatedContentTransitionScope<NavBackStackEntry>.isTopLevel(): Boolean = initialState.destination.route in topLevelRoutes && targetState.destination.route in topLevelRoutes

private data class AppTab(val route: String, val label: String, val icon: ImageVector)

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun AppNavHost(
    nav: NavHostController,
    prefs: Prefs,
    onThemeChanged: (Int) -> Unit,
    sharedTransitionScope: androidx.compose.animation.SharedTransitionScope,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = nav,
        startDestination = if (prefs.onboardingDone) "today" else "onboarding",
        modifier = modifier,
        // Top-level: fade-through. Вложенные экраны: shared axis forward/back.
        enterTransition = {
            if (isTopLevel()) {
                fadeIn(tween(220, easing = LinearOutSlowInEasing)) +
                    scaleIn(tween(220, easing = LinearOutSlowInEasing), initialScale = 0.92f)
            } else {
                fadeIn(tween(240, easing = LinearOutSlowInEasing)) +
                    slideInHorizontally(tween(320, easing = LinearOutSlowInEasing)) { it / 5 }
            }
        },
        exitTransition = {
            if (isTopLevel()) {
                fadeOut(tween(90, easing = FastOutLinearInEasing)) +
                    scaleOut(tween(90, easing = FastOutLinearInEasing), targetScale = 0.98f)
            } else {
                fadeOut(tween(140, easing = FastOutLinearInEasing)) +
                    slideOutHorizontally(tween(280, easing = FastOutLinearInEasing)) { -it / 5 }
            }
        },
        popEnterTransition = {
            if (isTopLevel()) {
                fadeIn(tween(200, easing = LinearOutSlowInEasing)) +
                    scaleIn(tween(200, easing = LinearOutSlowInEasing), initialScale = 0.96f)
            } else {
                fadeIn(tween(220, easing = LinearOutSlowInEasing)) +
                    slideInHorizontally(tween(300, easing = LinearOutSlowInEasing)) { -it / 5 }
            }
        },
        popExitTransition = {
            if (isTopLevel()) {
                fadeOut(tween(90, easing = FastOutLinearInEasing)) +
                    scaleOut(tween(90, easing = FastOutLinearInEasing), targetScale = 0.98f)
            } else {
                fadeOut(tween(140, easing = FastOutLinearInEasing)) +
                    slideOutHorizontally(tween(280, easing = FastOutLinearInEasing)) { it / 5 }
            }
        }
    ) {
        composable("onboarding") {
            ScreenBackground {
                OnboardingScreen(onDone = {
                    nav.navigate("today") { popUpTo("onboarding") { inclusive = true } }
                })
            }
        }
        composable("today") {
            ScreenBackground {
                TodayScreen(
                    onEditHabit = { id -> nav.navigate("edit/$id") },
                    onReminders = { nav.navigate("reminders") },
                    onAllHabits = { nav.navigate("habits") }
                )
            }
        }
        composable("habits") {
            ScreenBackground { HabitsScreen(onEditHabit = { id -> nav.navigate("edit/$id") }) }
        }
        composable("edit/{id}") { entry ->
            val id = entry.arguments?.getString("id")?.toLongOrNull() ?: 0L
            ScreenBackground { HabitEditScreen(habitId = id, onBack = { nav.popBackStack() }) }
        }
        composable("reminders") {
            ScreenBackground { RemindersScreen(onEdit = { id -> nav.navigate("edit/$id") }) }
        }
        composable("stats") {
            ScreenBackground { StatsScreen(onHistory = { nav.navigate("history") }) }
        }
        composable("history") {
            ScreenBackground { HistoryScreen(onBack = { nav.popBackStack() }) }
        }
        composable("settings") {
            ScreenBackground {
                SettingsScreen(
                    onProfile = { nav.navigate("profile") },
                    onThemeChanged = onThemeChanged,
                    sharedScope = this,
                    sharedTransitionScope = sharedTransitionScope
                )
            }
        }
        composable("profile") {
            ScreenBackground {
                ProfileScreen(
                    onBack = { nav.popBackStack() },
                    sharedScope = this,
                    sharedTransitionScope = sharedTransitionScope
                )
            }
        }
    }
}

@Composable
private fun ScreenBackground(content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) { content() }
}
