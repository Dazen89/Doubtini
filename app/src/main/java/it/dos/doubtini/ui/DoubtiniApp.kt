package it.dos.doubtini.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import it.dos.doubtini.DoubtiniApplication
import it.dos.doubtini.R
import it.dos.doubtini.data.storage.PrivatePhotoStorage
import it.dos.doubtini.domain.DiaryRepository
import it.dos.doubtini.ui.components.ScreenContent
import it.dos.doubtini.ui.diary.*
import it.dos.doubtini.ui.experience.*
import it.dos.doubtini.ui.home.HomeScreen
import it.dos.doubtini.ui.navigation.Destination
import it.dos.doubtini.ui.products.ProductsScreen
import it.dos.doubtini.ui.settings.SettingsScreen
import it.dos.doubtini.ui.theme.DoubtiniTheme
import it.dos.doubtini.ui.theme.ThemeMode
import it.dos.doubtini.ui.venues.VenuesScreen
import kotlinx.coroutines.launch

private const val DETAIL = "experience/{id}"
private const val EDIT = "experience/{id}/edit"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoubtiniApp(
    onDarkThemeChanged: (Boolean) -> Unit = {},
    repository: DiaryRepository? = null,
    photos: PrivatePhotoStorage? = null,
) {
    val application = LocalContext.current.applicationContext as DoubtiniApplication
    val diaryRepository = repository ?: application.repository
    val photoStorage = photos ?: application.photoStorage
    val diaryModel: DiaryViewModel = viewModel(factory = viewModelFactory {
        initializer { DiaryViewModel(diaryRepository) }
    })
    val diaryState by diaryModel.state.collectAsStateWithLifecycle()
    // Theme persistence remains scheduled for phase 6.
    var themeMode by rememberSaveable { mutableStateOf(ThemeMode.SYSTEM) }
    val darkTheme = themeMode.isDark(isSystemInDarkTheme())
    LaunchedEffect(darkTheme) { onDarkThemeChanged(darkTheme) }

    DoubtiniTheme(darkTheme = darkTheme) {
        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val route = backStackEntry?.destination?.route ?: Destination.HOME.route
        val destination = Destination.entries.firstOrNull { it.route == route }
        val isMainDestination = destination in Destination.main
        val isEditor = route == EDIT || destination == Destination.NEW_EXPERIENCE
        var editorBack by remember { mutableStateOf<(() -> Unit)?>(null) }
        val snackbar = remember { SnackbarHostState() }
        // A previous success message must not cover the editor's fixed Save/Cancel actions.
        LaunchedEffect(isEditor) { if (isEditor) snackbar.currentSnackbarData?.dismiss() }
        val scope = rememberCoroutineScope()
        val savedMessage = stringResource(R.string.saved_message)
        val deletedMessage = stringResource(R.string.deleted_message)
        val cleanupMessage = stringResource(R.string.cleanup_pending_message)
        val notify: (String, Boolean) -> Unit = { message, pending ->
            scope.launch { snackbar.showSnackbar(if (pending) cleanupMessage else message) }
        }
        val registerEditorBack: ((() -> Unit) -> (() -> Unit)) = { handler ->
            editorBack = handler
            val unregister: () -> Unit = { if (editorBack === handler) editorBack = null }
            unregister
        }
        val navigateToMain: (Destination) -> Unit = { target ->
            navController.navigate(target.route) {
                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
        val openDiary = { navigateToMain(Destination.DIARY) }
        val title = when (route) {
            DETAIL -> R.string.experience_detail_title
            EDIT -> R.string.edit_experience_title
            Destination.HOME.route -> R.string.app_name
            else -> destination?.title ?: R.string.app_name
        }
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { if (!isEditor) SnackbarHost(snackbar) },
            topBar = {
                TopAppBar(
                    title = { Text(stringResource(title)) },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                    navigationIcon = {
                        if (!isMainDestination) IconButton(onClick = {
                            if (isEditor || route == DETAIL) editorBack?.invoke() else navController.popBackStack()
                        }) {
                            Icon(painterResource(R.drawable.ic_back), stringResource(R.string.navigate_back))
                        }
                    },
                    actions = {
                        if (destination == Destination.HOME) IconButton(onClick = {
                            navController.navigate(Destination.SETTINGS.route) { launchSingleTop = true }
                        }) {
                            Icon(painterResource(R.drawable.ic_settings), stringResource(R.string.settings_title))
                        }
                    },
                )
            },
            bottomBar = {
                if (isMainDestination) NavigationBar(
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
            },
            floatingActionButton = {
                if (isMainDestination) ExtendedFloatingActionButton(
                    onClick = { navController.navigate(Destination.NEW_EXPERIENCE.route) { launchSingleTop = true } },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    icon = { Icon(painterResource(R.drawable.ic_add), stringResource(R.string.new_experience)) },
                    text = { Text(stringResource(R.string.new_experience)) },
                )
            },
        ) { innerPadding ->
            NavHost(navController, startDestination = Destination.HOME.route,
                modifier = Modifier.padding(innerPadding).consumeWindowInsets(innerPadding)) {
                composable(Destination.HOME.route) {
                    MainLoadState(diaryState, diaryModel::retry) {
                        HomeScreen(
                            onOpenProducts = { navigateToMain(Destination.PRODUCTS) },
                            onOpenVenues = { navigateToMain(Destination.VENUES) },
                            hasExperiences = diaryState.entries.isNotEmpty(), onOpenDiary = openDiary,
                        )
                    }
                }
                composable(Destination.PRODUCTS.route) {
                    MainLoadState(diaryState, diaryModel::retry) {
                        ProductsScreen(diaryState.products.isNotEmpty(), openDiary)
                    }
                }
                composable(Destination.VENUES.route) {
                    MainLoadState(diaryState, diaryModel::retry) {
                        VenuesScreen(diaryState.venues.isNotEmpty(), openDiary)
                    }
                }
                composable(Destination.DIARY.route) {
                    MainLoadState(diaryState, diaryModel::retry) {
                        DiaryScreen(diaryState) { navController.navigate("experience/$it") }
                    }
                }
                composable(Destination.SETTINGS.route) {
                    SettingsScreen(themeMode, onThemeModeChange = { themeMode = it })
                }
                composable(Destination.NEW_EXPERIENCE.route) { entry ->
                    val model: ExperienceEditorViewModel = viewModel(viewModelStoreOwner = entry,
                        factory = viewModelFactory { initializer {
                            ExperienceEditorViewModel(diaryRepository, photoStorage, createSavedStateHandle())
                        } })
                    ExperienceEditorScreen(model, registerEditorBack,
                        onSaved = { id, pending ->
                            navController.navigate("experience/$id") {
                                popUpTo(entry.destination.id) { inclusive = true }
                                launchSingleTop = true
                            }
                            notify(savedMessage, pending)
                        },
                        onDiscarded = { pending ->
                            navController.popBackStack()
                            if (pending) notify(cleanupMessage, true)
                        })
                }
                composable(DETAIL, arguments = listOf(navArgument("id") { type = NavType.StringType })) { entry ->
                    val id = requireNotNull(entry.arguments?.getString("id"))
                    val model: ExperienceDetailViewModel = viewModel(viewModelStoreOwner = entry,
                        factory = viewModelFactory { initializer {
                            ExperienceDetailViewModel(diaryRepository, photoStorage, id)
                        } })
                    ExperienceDetailScreen(model, registerEditorBack, onBack = { navController.popBackStack() },
                        onEdit = { navController.navigate("experience/$id/edit") { launchSingleTop = true } },
                        onDeleted = { pending ->
                            navController.popBackStack()
                            notify(deletedMessage, pending)
                        })
                }
                composable(EDIT, arguments = listOf(navArgument("id") { type = NavType.StringType })) { entry ->
                    val id = requireNotNull(entry.arguments?.getString("id"))
                    val model: ExperienceEditorViewModel = viewModel(viewModelStoreOwner = entry,
                        factory = viewModelFactory { initializer {
                            ExperienceEditorViewModel(diaryRepository, photoStorage, createSavedStateHandle(), id)
                        } })
                    ExperienceEditorScreen(model, registerEditorBack,
                        onSaved = { _, pending -> navController.popBackStack(); notify(savedMessage, pending) },
                        onDiscarded = { pending ->
                            navController.popBackStack()
                            if (pending) notify(cleanupMessage, true)
                        })
                }
            }
        }
    }
}

@Composable
private fun MainLoadState(state: DiaryUiState, retry: () -> Unit, content: @Composable () -> Unit) {
    when {
        state.loading -> ScreenContent { LinearProgressIndicator(Modifier.fillMaxWidth()) }
        state.error -> ScreenContent {
            Text(stringResource(R.string.error_load), color = MaterialTheme.colorScheme.error)
            TextButton(onClick = retry) { Text(stringResource(R.string.retry_action)) }
        }
        else -> content()
    }
}

@Preview(name = "Chiaro", showBackground = true)
@Preview(name = "Scuro", showBackground = true, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DoubtiniAppPreview() {
    DoubtiniTheme { HomeScreen({}, {}) }
}
