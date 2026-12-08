package it.dos.doubtini.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import it.dos.doubtini.R
import it.dos.doubtini.ui.diary.DiaryScreen
import it.dos.doubtini.ui.experience.NewExperienceScreen
import it.dos.doubtini.ui.home.HomeScreen
import it.dos.doubtini.ui.navigation.Destination
import it.dos.doubtini.ui.products.ProductsScreen
import it.dos.doubtini.ui.settings.SettingsScreen
import it.dos.doubtini.ui.theme.DoubtiniTheme
import it.dos.doubtini.ui.theme.ThemeMode
import it.dos.doubtini.ui.venues.VenuesScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoubtiniApp(onDarkThemeChanged: (Boolean) -> Unit = {}) {
    // UI-only preference for phase 1; DataStore persistence belongs to phase 6.
    var themeMode by rememberSaveable { mutableStateOf(ThemeMode.SYSTEM) }
    val darkTheme = themeMode.isDark(isSystemInDarkTheme())
    LaunchedEffect(darkTheme) { onDarkThemeChanged(darkTheme) }

    DoubtiniTheme(darkTheme = darkTheme) {
        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val destination = Destination.entries.firstOrNull {
            it.route == backStackEntry?.destination?.route
        } ?: Destination.HOME
        val isMainDestination = destination in Destination.main
        val navigateToMain: (Destination) -> Unit = { target ->
            navController.navigate(target.route) {
                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                TopAppBar(
                    title = {
                        Text(stringResource(
                            if (destination == Destination.HOME) R.string.app_name
                            else destination.title,
                        ))
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                    ),
                    navigationIcon = {
                        if (!isMainDestination) {
                            IconButton(onClick = { navController.popBackStack() }) {
                                Icon(
                                    painterResource(R.drawable.ic_back),
                                    stringResource(R.string.navigate_back),
                                )
                            }
                        }
                    },
                    actions = {
                        if (destination == Destination.HOME) {
                            IconButton(onClick = {
                                navController.navigate(Destination.SETTINGS.route) {
                                    launchSingleTop = true
                                }
                            }) {
                                Icon(
                                    painterResource(R.drawable.ic_settings),
                                    stringResource(R.string.settings_title),
                                )
                            }
                        }
                    },
                )
            },
            bottomBar = {
                if (isMainDestination) {
                    NavigationBar(
                        modifier = Modifier.testTag("bottom_navigation"),
                        containerColor = MaterialTheme.colorScheme.surface,
                    ) {
                        Destination.main.forEach { item ->
                            NavigationBarItem(
                                modifier = Modifier.testTag("navigation_${item.route}"),
                                selected = item == destination,
                                onClick = { navigateToMain(item) },
                                icon = { Icon(painterResource(item.icon), contentDescription = null) },
                                label = { Text(stringResource(item.title)) },
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                if (isMainDestination) {
                    ExtendedFloatingActionButton(
                        onClick = {
                            navController.navigate(Destination.NEW_EXPERIENCE.route) {
                                launchSingleTop = true
                            }
                        },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        icon = {
                            Icon(
                                painterResource(R.drawable.ic_add),
                                contentDescription = stringResource(R.string.new_experience),
                            )
                        },
                        text = { Text(stringResource(R.string.new_experience)) },
                    )
                }
            },
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Destination.HOME.route,
                modifier = Modifier.padding(innerPadding),
            ) {
                composable(Destination.HOME.route) {
                    HomeScreen(
                        onOpenProducts = { navigateToMain(Destination.PRODUCTS) },
                        onOpenVenues = { navigateToMain(Destination.VENUES) },
                    )
                }
                composable(Destination.PRODUCTS.route) { ProductsScreen() }
                composable(Destination.VENUES.route) { VenuesScreen() }
                composable(Destination.DIARY.route) { DiaryScreen() }
                composable(Destination.SETTINGS.route) {
                    SettingsScreen(themeMode = themeMode, onThemeModeChange = { themeMode = it })
                }
                composable(Destination.NEW_EXPERIENCE.route) {
                    NewExperienceScreen(onBack = { navController.popBackStack() })
                }
            }
        }
    }
}

@Preview(name = "Chiaro", showBackground = true)
@Preview(name = "Scuro", showBackground = true, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DoubtiniAppPreview() {
    DoubtiniApp()
}
