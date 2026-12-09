package it.dos.doubtini.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.background
import it.dos.doubtini.ui.components.*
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
import it.dos.doubtini.domain.HistoryScope
import it.dos.doubtini.domain.LocationGateway
import it.dos.doubtini.domain.RecognitionPreferences
import it.dos.doubtini.ui.location.*
import it.dos.doubtini.ui.browse.*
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
import kotlinx.coroutines.flow.map

private const val DETAIL = "experience/{id}"
private const val EDIT = "experience/{id}/edit"
private const val PRODUCT = "product/{id}"
private const val VENUE = "venue/{id}"
private const val HISTORY = "history?productId={productId}&venueId={venueId}&withoutVenue={withoutVenue}"
private const val NEW = "new_experience?productId={productId}&venueId={venueId}&suggested={suggested}"

private fun historyRoute(scope: HistoryScope): String = "history?" + listOfNotNull(
    scope.productId?.let { "productId=$it" }, scope.venueId?.let { "venueId=$it" },
    "withoutVenue=${scope.withoutVenue}").joinToString("&")

private fun newExperienceRoute(productId: String? = null, venueId: String? = null, suggested: Boolean = false): String =
    "new_experience" + listOfNotNull(productId?.let { "productId=$it" }, venueId?.let { "venueId=$it" },
        "suggested=true".takeIf { suggested })
        .joinToString("&").let { if (it.isEmpty()) "" else "?$it" }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoubtiniApp(
    onDarkThemeChanged: (Boolean) -> Unit = {},
    repository: DiaryRepository? = null,
    photos: PrivatePhotoStorage? = null,
    locationGateway: LocationGateway? = null,
    recognitionPreferences: RecognitionPreferences? = null,
) {
    val application = LocalContext.current.applicationContext as DoubtiniApplication
    val diaryRepository = repository ?: application.repository
    val photoStorage = photos ?: application.photoStorage
    val diaryModel: BrowseViewModel = viewModel(factory = viewModelFactory {
        initializer { BrowseViewModel(diaryRepository, photoStorage) }
    })
    val diaryState by diaryModel.state.collectAsStateWithLifecycle()
    val geolocation: GeolocationViewModel = viewModel(factory = viewModelFactory { initializer {
        GeolocationViewModel(locationGateway ?: application.locationGateway,
            recognitionPreferences ?: application.recognitionPreferences, diaryModel.state.map { it.index.snapshot.venues })
    } })
    val geoState by geolocation.state.collectAsStateWithLifecycle()
    BindForegroundLocation(geolocation)
    val requestLocationPermission = rememberLocationPermissionRequest { geolocation.permissionsChanged() }
    // Theme persistence remains scheduled for phase 6.
    var themeMode by rememberSaveable { mutableStateOf(ThemeMode.SYSTEM) }
    val darkTheme = themeMode.isDark(isSystemInDarkTheme())
    LaunchedEffect(darkTheme) { onDarkThemeChanged(darkTheme) }

    DoubtiniTheme(darkTheme = darkTheme) {
        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val route = backStackEntry?.destination?.route ?: Destination.HOME.route
        val destination = if (route == NEW) Destination.NEW_EXPERIENCE else Destination.entries.firstOrNull { it.route == route }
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
        val venueDeletedMessage = stringResource(R.string.venue_deleted)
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
        val openProduct: (String) -> Unit = { navController.navigate("product/$it") { launchSingleTop = true } }
        val openVenue: (String) -> Unit = { navController.navigate("venue/$it") { launchSingleTop = true } }
        val openExperience: (String) -> Unit = { navController.navigate("experience/$it") { launchSingleTop = true } }
        val openHistory: (HistoryScope) -> Unit = { navController.navigate(historyRoute(it)) { launchSingleTop = true } }
        val title = when (route) {
            DETAIL -> R.string.experience_detail_title
            EDIT -> R.string.edit_experience_title
            PRODUCT -> R.string.product_detail_title
            VENUE -> R.string.venue_detail_title
            HISTORY -> R.string.history_title
            Destination.HOME.route -> R.string.app_name
            else -> destination?.title ?: R.string.app_name
        }
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                Column {
                TopAppBar(
                    title = {
                        if (destination == Destination.HOME) BrandLogo(Modifier.width(172.dp).height(40.dp))
                        else Text(stringResource(title), style = MaterialTheme.typography.titleLarge)
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                    navigationIcon = {
                        if (!isMainDestination) IconButton(onClick = {
                            val handler = editorBack
                            if ((isEditor || route in setOf(DETAIL, PRODUCT, VENUE)) && handler != null) handler()
                            else navController.popBackStack()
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
                // Reserve measured space for messages so rapid navigation cannot put a card or action under one.
                if (!isEditor) SnackbarHost(snackbar)
                }
            },
            bottomBar = {
                if (isMainDestination) Column {
                    Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
                        AmberButton(onClick = {
                            val suggested = if (destination == Destination.HOME) geolocation.suggestedVenueId() else null
                            navController.navigate(newExperienceRoute(venueId = suggested, suggested = suggested != null)) { launchSingleTop = true }
                        }, modifier = Modifier.widthIn(max = 608.dp).fillMaxWidth()) {
                            Icon(painterResource(R.drawable.ic_add), stringResource(R.string.new_experience))
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.new_experience))
                        }
                    }
                    NavigationBar(
                    modifier = Modifier.testTag("bottom_navigation"),
                    containerColor = MaterialTheme.colorScheme.surface,
                ) {
                    Destination.main.forEach { item ->
                        NavigationBarItem(
                            modifier = Modifier.testTag("navigation_${item.route}"),
                            selected = item == destination,
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                indicatorColor = Color.Transparent,
                            ),
                            onClick = { navigateToMain(item) },
                            icon = {
                                Box(Modifier.size(28.dp, 32.dp), contentAlignment = Alignment.TopCenter) {
                                    Icon(painterResource(item.icon), contentDescription = null)
                                    if (item == destination) Box(Modifier.align(Alignment.BottomCenter).size(16.dp, 2.dp)
                                        .background(MaterialTheme.colorScheme.primary))
                                }
                            },
                            label = { Text(stringResource(item.title)) },
                        )
                    }
                    }
                }
            },
        ) { innerPadding ->
            NavHost(navController, startDestination = Destination.HOME.route,
                modifier = Modifier.padding(innerPadding).consumeWindowInsets(innerPadding)) {
                composable(Destination.HOME.route) {
                    MainLoadState(diaryState, diaryModel::retry) {
                        HomeScreen(
                            diaryState, diaryModel,
                            onOpenProducts = { navigateToMain(Destination.PRODUCTS) },
                            onOpenVenues = { navigateToMain(Destination.VENUES) },
                            onOpenDiary = openDiary, onProduct = openProduct, onVenue = openVenue, onExperience = openExperience,
                            geolocation = geolocation, onPermission = requestLocationPermission,
                            onSettings = { navController.navigate(Destination.SETTINGS.route) },
                            onNewAtVenue = { id -> if (geolocation.suggestedVenueId() == id)
                                navController.navigate(newExperienceRoute(venueId = id, suggested = true)) },
                        )
                    }
                }
                composable(Destination.PRODUCTS.route) {
                    MainLoadState(diaryState, diaryModel::retry) {
                        ProductsScreen(diaryState, diaryModel, openProduct)
                    }
                }
                composable(Destination.VENUES.route) {
                    MainLoadState(diaryState, diaryModel::retry) {
                        VenuesScreen(diaryState, diaryModel, openVenue, geoState.candidates.map { it.venueId }.toSet())
                    }
                }
                composable(Destination.DIARY.route) {
                    MainLoadState(diaryState, diaryModel::retry) {
                        DiaryScreen(diaryState.index, diaryState.criteria.diary, diaryState.diary, diaryModel,
                            diaryModel::changeDiary, openExperience)
                    }
                }
                composable(Destination.SETTINGS.route) {
                    SettingsScreen(themeMode, onThemeModeChange = { themeMode = it }, geoState = geoState,
                        onRecognitionChange = geolocation::setEnabled, onPermission = requestLocationPermission,
                        onRetryPreferences = geolocation::retryPreferences)
                }
                composable(NEW, arguments = listOf(
                    navArgument("productId") { type = NavType.StringType; nullable = true; defaultValue = null },
                    navArgument("venueId") { type = NavType.StringType; nullable = true; defaultValue = null },
                    navArgument("suggested") { type = NavType.BoolType; defaultValue = false },
                )) { entry ->
                    val model: ExperienceEditorViewModel = viewModel(viewModelStoreOwner = entry,
                        factory = viewModelFactory { initializer {
                            ExperienceEditorViewModel(diaryRepository, photoStorage, createSavedStateHandle(),
                                initialProductId = entry.arguments?.getString("productId"), initialVenueId = entry.arguments?.getString("venueId"),
                                initialVenueSuggested = entry.arguments?.getBoolean("suggested") == true)
                        } })
                    ExperienceEditorScreen(model, registerEditorBack, geolocation = geolocation,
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
                    ExperienceEditorScreen(model, registerEditorBack, geolocation = geolocation,
                        onSaved = { _, pending -> navController.popBackStack(); notify(savedMessage, pending) },
                        onDiscarded = { pending ->
                            navController.popBackStack()
                            if (pending) notify(cleanupMessage, true)
                        })
                }
                composable(PRODUCT, arguments = listOf(navArgument("id") { type = NavType.StringType })) { entry ->
                    val id = requireNotNull(entry.arguments?.getString("id"))
                    val management: CatalogManagementViewModel = viewModel(viewModelStoreOwner = entry,
                        factory = viewModelFactory { initializer { CatalogManagementViewModel(diaryRepository, id, true) } })
                    MainLoadState(diaryState, diaryModel::retry) {
                        ProductDetailScreen(diaryState, diaryModel, management, registerEditorBack,
                            onBack = { navController.popBackStack() }, onHistory = openHistory,
                            onNew = { navController.navigate(newExperienceRoute(productId = id)) })
                    }
                }
                composable(VENUE, arguments = listOf(navArgument("id") { type = NavType.StringType })) { entry ->
                    val id = requireNotNull(entry.arguments?.getString("id"))
                    val management: CatalogManagementViewModel = viewModel(viewModelStoreOwner = entry,
                        factory = viewModelFactory { initializer { CatalogManagementViewModel(diaryRepository, id, false) } })
                    MainLoadState(diaryState, diaryModel::retry) {
                        VenueDetailScreen(diaryState, diaryModel, management, registerEditorBack,
                            onBack = { navController.popBackStack() }, onHistory = openHistory,
                            onNew = { navController.navigate(newExperienceRoute(venueId = id)) },
                            onExperience = openExperience, onProduct = openProduct,
                            onDeleted = { pending -> navController.popBackStack(); notify(venueDeletedMessage, pending) })
                    }
                }
                composable(HISTORY, arguments = listOf(
                    navArgument("productId") { type = NavType.StringType; nullable = true; defaultValue = null },
                    navArgument("venueId") { type = NavType.StringType; nullable = true; defaultValue = null },
                    navArgument("withoutVenue") { type = NavType.BoolType; defaultValue = false },
                )) { entry ->
                    val scope = HistoryScope(entry.arguments?.getString("productId"), entry.arguments?.getString("venueId"),
                        entry.arguments?.getBoolean("withoutVenue") == true)
                    val history: HistoryViewModel = viewModel(viewModelStoreOwner = entry,
                        factory = viewModelFactory { initializer { HistoryViewModel(diaryModel.state, scope) } })
                    val state by history.state.collectAsStateWithLifecycle()
                    MainLoadState(diaryState, diaryModel::retry) {
                        DiaryScreen(diaryState.index, state.filter, state.results, diaryModel, history::change, openExperience, scope)
                    }
                }
            }
        }
    }
}

@Composable
private fun MainLoadState(state: BrowseState, retry: () -> Unit, content: @Composable () -> Unit) {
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
    DoubtiniTheme { ScreenContent { Text(stringResource(R.string.home_headline)) } }
}
