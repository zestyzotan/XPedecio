package hu.bme.aut.android.xpedicio.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import hu.bme.aut.android.xpedicio.ui.detail.HabitDetailScreen
import hu.bme.aut.android.xpedicio.ui.detail.QuickActionDetailScreen
import hu.bme.aut.android.xpedicio.ui.edit.HabitEditScreen
import hu.bme.aut.android.xpedicio.ui.edit.QuickActionEditScreen
import hu.bme.aut.android.xpedicio.ui.levelup.LevelUpOverlay
import hu.bme.aut.android.xpedicio.ui.navigation.BottomTab
import hu.bme.aut.android.xpedicio.ui.navigation.NavTransitions
import hu.bme.aut.android.xpedicio.ui.navigation.Routes
import hu.bme.aut.android.xpedicio.ui.profile.ProfileScreen
import hu.bme.aut.android.xpedicio.ui.settings.SettingsScreen
import hu.bme.aut.android.xpedicio.ui.today.TodayScreen

/**
 * The app's main screen: bottom navigation between Today, Profile and Settings, the other
 * screens on top, and the level-up overlay over everything.
 */
@Composable
fun XPedicioApp() {
    val context = LocalContext.current
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val showBottomBar = BottomTab.entries.any { tab ->
        currentDestination?.hierarchy?.any { it.route == tab.route } == true
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            bottomBar = {
                if (showBottomBar) {
                    NavigationBar {
                        BottomTab.entries.forEach { tab ->
                            val selected =
                                currentDestination?.hierarchy?.any { it.route == tab.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(tab.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = { Icon(tab.icon, contentDescription = null) },
                                label = { Text(stringResource(tab.labelRes)) },
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Routes.TODAY,
                modifier = Modifier.padding(innerPadding),
                enterTransition = NavTransitions.enter,
                exitTransition = NavTransitions.exit,
                popEnterTransition = NavTransitions.enter,
                popExitTransition = NavTransitions.exit,
                predictivePopEnterTransition = { NavTransitions.enter(this) },
                predictivePopExitTransition = { NavTransitions.exit(this) },
            ) {
                composable(Routes.TODAY) {
                    TodayScreen(
                        onAddHabit = { navController.navigate(Routes.habitEdit(null)) },
                        onOpenHabit = { id -> navController.navigate(Routes.habitDetail(id)) },
                        onEditHabit = { id -> navController.navigate(Routes.habitEdit(id)) },
                        onAddAction = { navController.navigate(Routes.actionEdit(null)) },
                        onEditAction = { id -> navController.navigate(Routes.actionEdit(id)) },
                        onOpenAction = { id -> navController.navigate(Routes.actionDetail(id)) },
                    )
                }
                composable(Routes.PROFILE) {
                    ProfileScreen()
                }
                composable(Routes.SETTINGS) {
                    SettingsScreen()
                }
                composable(
                    route = Routes.HABIT_EDIT,
                    arguments = listOf(
                        navArgument(Routes.ARG_HABIT_ID) {
                            type = NavType.LongType
                            defaultValue = Routes.NO_HABIT_ID
                        },
                    ),
                ) {
                    HabitEditScreen(onDone = { navController.popBackStack() })
                }
                composable(
                    route = Routes.ACTION_EDIT,
                    arguments = listOf(
                        navArgument(Routes.ARG_ACTION_ID) {
                            type = NavType.LongType
                            defaultValue = Routes.NO_ACTION_ID
                        },
                    ),
                ) {
                    QuickActionEditScreen(onDone = { navController.popBackStack() })
                }
                composable(
                    route = Routes.HABIT_DETAIL,
                    arguments = listOf(
                        navArgument(Routes.ARG_HABIT_ID) { type = NavType.LongType },
                    ),
                ) {
                    HabitDetailScreen(
                        onBack = { navController.popBackStack() },
                        onEdit = { id -> navController.navigate(Routes.habitEdit(id)) },
                    )
                }
                composable(
                    route = Routes.ACTION_DETAIL,
                    arguments = listOf(
                        navArgument(Routes.ARG_ACTION_ID) { type = NavType.LongType },
                    ),
                ) {
                    QuickActionDetailScreen(
                        onBack = { navController.popBackStack() },
                        onEdit = { id -> navController.navigate(Routes.actionEdit(id)) },
                    )
                }
            }
        }
        LevelUpOverlay()
    }
}
