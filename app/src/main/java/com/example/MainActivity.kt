package com.example

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.webkit.WebView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.auth.AuthScreen
import com.example.auth.attemptAutoSignIn
import com.example.auth.signOut
import com.example.data.local.LocalUserSettings
import com.example.data.local.PreferencesManager
import com.example.data.model.DefaultSeedData
import com.example.data.model.Institution
import com.example.data.model.UiState
import com.example.data.remote.FreeStudyRepository
import com.example.ui.components.FreeStudyDrawerContent
import com.example.ui.components.PreStudyTelegramScreen
import com.example.ui.components.WhatsAppChannelDialog
import com.example.ui.components.localizedStrings
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.AllInstitutionsScreen
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.FavoritesTopBar
import com.example.ui.screens.FreeStudyTopBar
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InstitutionWebViewScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.NotificationsTopBar
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SettingsTopBar
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.CardCream
import com.example.ui.theme.FreeStudyTheme
import com.example.ui.theme.PrimaryCoffee
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SoftTan
import com.example.ui.viewmodel.FreeStudyViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

object Routes {
    const val HOME = "home"
    const val FAVORITES = "favorites"
    const val UPDATES = "updates"
    const val SETTINGS = "settings"
    const val ALL_INSTITUTIONS = "all_institutions"
    const val CATEGORIES = "categories"
    const val ABOUT = "about"
    const val PRE_STUDY = "pre_study/{institutionId}"
    const val WEBVIEW = "webview/{institutionId}"

    fun preStudy(id: String) = "pre_study/${Uri.encode(id)}"
    fun webView(id: String) = "webview/${Uri.encode(id)}"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FreeStudyRootApp()
        }
    }
}

@Composable
fun FreeStudyRootApp() {
    val context = LocalContext.current
    val preferencesManager = remember(context) { PreferencesManager(context) }
    val localSettings by preferencesManager.settingsFlow.collectAsStateWithLifecycle(
        initialValue = LocalUserSettings()
    )

    var showSplash by remember { mutableStateOf(true) }
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        if (Firebase.auth.currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = { currentUser = Firebase.auth.currentUser },
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    FreeStudyTheme(appearanceMode = localSettings.appearanceMode) {
        if (showSplash) {
            SplashScreen(
                soundEnabled = localSettings.soundEnabled,
                onSplashComplete = { showSplash = false }
            )
        } else {
            val user = currentUser
            if (user == null) {
                AuthScreen(
                    onAuthSuccess = { currentUser = Firebase.auth.currentUser }
                )
            } else {
                val uid = user.uid
                key(uid) {
                    val viewModel: FreeStudyViewModel = viewModel(
                        key = uid,
                        factory = viewModelFactory {
                            initializer {
                                val app = checkNotNull(this[APPLICATION_KEY])
                                val databaseId = app.getString(R.string.firestore_database_id)
                                val db = com.google.firebase.firestore.FirebaseFirestore.getInstance(databaseId)
                                FreeStudyViewModel(
                                    repository = FreeStudyRepository(db),
                                    preferencesManager = PreferencesManager(app),
                                    currentUserId = uid
                                )
                            }
                        }
                    )
                    FreeStudyAuthenticatedApp(
                        viewModel = viewModel,
                        userDisplayName = user.displayName ?: "Free Study Learner",
                        userEmail = user.email ?: "",
                        onSignOut = {
                            signOut(
                                credentialManager = credentialManager,
                                scope = scope,
                                onSignOutComplete = { currentUser = null }
                            )
                        }
                    )
                }
            }
        }
    }
}

private data class BottomNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
fun FreeStudyAuthenticatedApp(
    viewModel: FreeStudyViewModel,
    userDisplayName: String,
    userEmail: String,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val institutionsState by viewModel.institutionsState.collectAsStateWithLifecycle()
    val categoriesState by viewModel.categoriesState.collectAsStateWithLifecycle()
    val favoritesState by viewModel.favoritesState.collectAsStateWithLifecycle()
    val notificationsState by viewModel.mergedNotificationsState.collectAsStateWithLifecycle()
    val unreadCount by viewModel.unreadNotificationCount.collectAsStateWithLifecycle()
    val appSettings by viewModel.appSettings.collectAsStateWithLifecycle()
    val whatsappPopup by viewModel.whatsappPopup.collectAsStateWithLifecycle()
    val telegramPopup by viewModel.telegramPopup.collectAsStateWithLifecycle()
    val localSettings by viewModel.localSettings.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategoryId by viewModel.selectedCategoryId.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val strings = remember(localSettings.language) { localizedStrings(localSettings.language) }

    val allInstitutions = remember(institutionsState) {
        when (val st = institutionsState) {
            is UiState.Success -> st.data
            else -> DefaultSeedData.defaultInstitutions
        }
    }
    val allCategories = remember(categoriesState) {
        when (val st = categoriesState) {
            is UiState.Success -> st.data
            else -> DefaultSeedData.defaultCategories
        }
    }
    val favoriteIds = remember(favoritesState) {
        when (val st = favoritesState) {
            is UiState.Success -> st.data.map { it.institutionId }.toSet()
            else -> emptySet()
        }
    }

    var searchFavVisible by remember { mutableStateOf(false) }
    var showWhatsAppModal by remember { mutableStateOf(false) }
    var whatsAppEvaluated by remember { mutableStateOf(false) }
    var infoDialogTitle by remember { mutableStateOf<String?>(null) }
    var infoDialogBody by remember { mutableStateOf("") }

    // Evaluate WhatsApp first-launch popup once per session cleanly
    LaunchedEffect(whatsappPopup, localSettings.whatsappPopupDismissed) {
        if (!whatsAppEvaluated) {
            whatsAppEvaluated = true
            val shouldShow = whatsappPopup.enabled && when (whatsappPopup.frequency) {
                "always", "every_session" -> true
                else -> !localSettings.whatsappPopupDismissed
            }
            if (shouldShow) {
                showWhatsAppModal = true
            }
        }
    }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Routes.HOME

    val mainTabRoutes = setOf(Routes.HOME, Routes.FAVORITES, Routes.UPDATES, Routes.SETTINGS)
    val showBottomBar = currentRoute in mainTabRoutes

    val navItems = remember(strings) {
        listOf(
            BottomNavItem(Routes.HOME, strings.home, Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
            BottomNavItem(Routes.FAVORITES, strings.favorites, Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder, "nav_favorites"),
            BottomNavItem(Routes.UPDATES, strings.updates, Icons.Filled.Notifications, Icons.Outlined.Notifications, "nav_updates"),
            BottomNavItem(Routes.SETTINGS, strings.settings, Icons.Filled.Settings, Icons.Outlined.Settings, "nav_settings")
        )
    }

    fun openExternalDestination(url: String, fallbackLabel: String) {
        val target = url.trim().ifBlank { "https://freestudy.codxraj.site" }
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(target)))
        } catch (_: Exception) {
            viewModel.showMessage("Could not open $fallbackLabel link")
        }
    }

    fun openContactEmail(email: String) {
        val safeEmail = email.ifBlank { "support@freestudy.codxraj.site" }
        try {
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:$safeEmail")
                putExtra(Intent.EXTRA_SUBJECT, "Free Study App Support")
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            infoDialogTitle = strings.contactUs
            infoDialogBody = "Reach our team anytime at:\n$safeEmail"
        }
    }

    fun shareInstitution(inst: Institution) {
        val shareText = "Check out ${inst.customTitle.ifBlank { inst.name }} on Free Study!\n${inst.websiteUrl}"
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        context.startActivity(Intent.createChooser(sendIntent, "Share via"))
    }

    fun openStudyFlow(institution: Institution) {
        if (telegramPopup.enabled) {
            navController.navigate(Routes.preStudy(institution.id))
        } else {
            navController.navigate(Routes.webView(institution.id))
        }
    }

    fun navigateToRoute(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    if (showWhatsAppModal) {
        WhatsAppChannelDialog(
            popup = whatsappPopup,
            onJoinWhatsApp = { url ->
                showWhatsAppModal = false
                viewModel.dismissWhatsAppPopup()
                openExternalDestination(
                    url.ifBlank { appSettings.whatsappUrl },
                    "WhatsApp"
                )
            },
            onDismiss = {
                showWhatsAppModal = false
                viewModel.dismissWhatsAppPopup()
            }
        )
    }

    if (infoDialogTitle != null) {
        AlertDialog(
            onDismissRequest = { infoDialogTitle = null },
            title = { Text(infoDialogTitle!!, fontWeight = FontWeight.Bold) },
            text = { Text(infoDialogBody) },
            confirmButton = {
                TextButton(onClick = { infoDialogTitle = null }) {
                    Text("Close", color = PrimaryCoffee)
                }
            }
        )
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = showBottomBar,
        drawerContent = {
            FreeStudyDrawerContent(
                currentRoute = currentRoute,
                strings = strings,
                onNavigate = { targetRoute ->
                    scope.launch { drawerState.close() }
                    when (targetRoute) {
                        in mainTabRoutes -> navigateToRoute(targetRoute)
                        else -> navController.navigate(targetRoute) { launchSingleTop = true }
                    }
                },
                onJoinTelegram = {
                    scope.launch { drawerState.close() }
                    openExternalDestination(appSettings.telegramUrl, "Telegram")
                },
                onJoinWhatsApp = {
                    scope.launch { drawerState.close() }
                    openExternalDestination(appSettings.whatsappUrl, "WhatsApp")
                },
                onContactUs = {
                    scope.launch { drawerState.close() }
                    openContactEmail(appSettings.contactEmail)
                },
                onPrivacyPolicy = {
                    scope.launch { drawerState.close() }
                    if (appSettings.privacyPolicyUrl.startsWith("https://")) {
                        openExternalDestination(appSettings.privacyPolicyUrl, "Privacy Policy")
                    } else {
                        infoDialogTitle = strings.privacyPolicy
                        infoDialogBody = "Free Study collects only your Google profile identifier to synchronize Favorites and app preferences securely in Firebase."
                    }
                }
            )
        }
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 600.dp && showBottomBar

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    when (currentRoute) {
                        Routes.HOME -> FreeStudyTopBar(
                            onOpenDrawer = { scope.launch { drawerState.open() } },
                            onFavoritesClick = { navigateToRoute(Routes.FAVORITES) }
                        )
                        Routes.FAVORITES -> FavoritesTopBar(
                            title = strings.favorites,
                            searchActive = searchFavVisible,
                            onToggleSearch = { searchFavVisible = !searchFavVisible }
                        )
                        Routes.UPDATES -> NotificationsTopBar(
                            title = strings.notificationsTitle,
                            markAllLabel = strings.markAllRead,
                            hasUnread = unreadCount > 0,
                            onBack = { navigateToRoute(Routes.HOME) },
                            onMarkAllRead = {
                                val items = (notificationsState as? UiState.Success)?.data ?: emptyList()
                                viewModel.markAllNotificationsRead(items)
                            }
                        )
                        Routes.SETTINGS -> SettingsTopBar(
                            title = strings.settings,
                            onBack = { navigateToRoute(Routes.HOME) }
                        )
                    }
                },
                bottomBar = {
                    if (showBottomBar && !useNavigationRail) {
                        NavigationBar(
                            containerColor = CardCream,
                            tonalElevation = 4.dp
                        ) {
                            navItems.forEach { item ->
                                val selected = currentRoute == item.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateToRoute(item.route) },
                                    modifier = Modifier.testTag(item.testTag),
                                    icon = {
                                        val iconVector = if (selected) item.selectedIcon else item.unselectedIcon
                                        if (item.route == Routes.UPDATES && unreadCount > 0 && localSettings.notificationsEnabled) {
                                            BadgedBox(
                                                badge = {
                                                    Badge(containerColor = Color(0xFFDC2626)) {
                                                        Text(
                                                            text = unreadCount.coerceAtMost(99).toString(),
                                                            color = Color.White
                                                        )
                                                    }
                                                }
                                            ) {
                                                Icon(iconVector, contentDescription = item.label)
                                            }
                                        } else {
                                            Icon(iconVector, contentDescription = item.label)
                                        }
                                    },
                                    label = {
                                        Text(
                                            text = item.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = PrimaryCoffee,
                                        selectedTextColor = PrimaryCoffee,
                                        indicatorColor = SoftTan,
                                        unselectedIconColor = SecondaryText,
                                        unselectedTextColor = SecondaryText
                                    )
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
                    if (useNavigationRail) {
                        NavigationRail(
                            containerColor = CardCream,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            navItems.forEach { item ->
                                val selected = currentRoute == item.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateToRoute(item.route) },
                                    icon = {
                                        val iconVector = if (selected) item.selectedIcon else item.unselectedIcon
                                        if (item.route == Routes.UPDATES && unreadCount > 0 && localSettings.notificationsEnabled) {
                                            BadgedBox(
                                                badge = {
                                                    Badge(containerColor = Color(0xFFDC2626)) {
                                                        Text(unreadCount.coerceAtMost(99).toString(), color = Color.White)
                                                    }
                                                }
                                            ) {
                                                Icon(iconVector, contentDescription = item.label)
                                            }
                                        } else {
                                            Icon(iconVector, contentDescription = item.label)
                                        }
                                    },
                                    label = { Text(item.label) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = PrimaryCoffee,
                                        selectedTextColor = PrimaryCoffee,
                                        indicatorColor = SoftTan,
                                        unselectedIconColor = SecondaryText,
                                        unselectedTextColor = SecondaryText
                                    )
                                )
                            }
                        }
                    }

                    NavHost(
                        navController = navController,
                        startDestination = Routes.HOME,
                        modifier = Modifier.weight(1f)
                    ) {
                        composable(Routes.HOME) {
                            HomeScreen(
                                institutionsState = institutionsState,
                                favoriteIds = favoriteIds,
                                searchQuery = searchQuery,
                                searchHistory = localSettings.searchHistory,
                                appSettings = appSettings,
                                strings = strings,
                                onSearchQueryChange = viewModel::onSearchQueryChange,
                                onSearchSubmit = viewModel::submitSearch,
                                onRemoveSearchHistory = viewModel::removeSearchHistoryItem,
                                onClearSearchHistory = viewModel::clearSearchHistory,
                                onStudyInstitution = { openStudyFlow(it) },
                                onToggleFavorite = viewModel::toggleFavorite,
                                onSeeAllInstitutions = {
                                    viewModel.selectCategory("all")
                                    navController.navigate(Routes.ALL_INSTITUTIONS)
                                },
                                onBannerExplore = { categoryId ->
                                    viewModel.selectCategory(categoryId)
                                    navController.navigate(Routes.ALL_INSTITUTIONS)
                                }
                            )
                        }

                        composable(Routes.FAVORITES) {
                            FavoritesScreen(
                                favoritesState = favoritesState,
                                allInstitutions = allInstitutions,
                                searchVisible = searchFavVisible,
                                strings = strings,
                                onOpenInstitution = { openStudyFlow(it) },
                                onRemoveFavorite = { inst ->
                                    viewModel.toggleFavorite(inst, currentlyFavorite = true)
                                }
                            )
                        }

                        composable(Routes.UPDATES) {
                            NotificationsScreen(
                                notificationsState = notificationsState,
                                strings = strings,
                                onNotificationClick = { merged ->
                                    viewModel.markNotificationRead(merged.item.id)
                                    val linkedInst = allInstitutions.find { it.id == merged.item.institutionId }
                                    when {
                                        linkedInst != null -> openStudyFlow(linkedInst)
                                        merged.item.destinationUrl.startsWith("https://") ->
                                            openExternalDestination(merged.item.destinationUrl, "Update")
                                    }
                                },
                                onDeleteNotification = viewModel::dismissNotification,
                                onJoinTelegram = {
                                    openExternalDestination(appSettings.telegramUrl, "Telegram")
                                }
                            )
                        }

                        composable(Routes.SETTINGS) {
                            SettingsScreen(
                                userName = userDisplayName,
                                userEmail = userEmail,
                                localSettings = localSettings,
                                appSettings = appSettings,
                                strings = strings,
                                onAppearanceChange = viewModel::updateAppearanceMode,
                                onSoundToggle = viewModel::updateSoundEnabled,
                                onNotificationsToggle = viewModel::updateNotificationsEnabled,
                                onLanguageChange = viewModel::updateLanguage,
                                onClearCache = {
                                    clearAppWebCache(context)
                                    viewModel.clearSearchHistory()
                                    viewModel.showMessage("Cache cleared successfully")
                                },
                                onOpenAbout = { navController.navigate(Routes.ABOUT) },
                                onContactUs = { openContactEmail(appSettings.contactEmail) },
                                onPrivacyPolicy = {
                                    if (appSettings.privacyPolicyUrl.startsWith("https://")) {
                                        openExternalDestination(appSettings.privacyPolicyUrl, "Privacy Policy")
                                    } else {
                                        infoDialogTitle = strings.privacyPolicy
                                        infoDialogBody = "Your data is protected with Firebase Authentication and strict per-user Firestore Security Rules."
                                    }
                                },
                                onTerms = {
                                    if (appSettings.termsUrl.startsWith("https://")) {
                                        openExternalDestination(appSettings.termsUrl, "Terms & Conditions")
                                    } else {
                                        infoDialogTitle = strings.termsAndConditions
                                        infoDialogBody = "Free Study provides curated access to official educational portals for student learning."
                                    }
                                },
                                onJoinWhatsApp = { openExternalDestination(appSettings.whatsappUrl, "WhatsApp") },
                                onJoinTelegram = { openExternalDestination(appSettings.telegramUrl, "Telegram") },
                                onSignOut = onSignOut
                            )
                        }

                        composable(Routes.ALL_INSTITUTIONS) {
                            AllInstitutionsScreen(
                                institutions = allInstitutions,
                                categories = allCategories,
                                selectedCategoryId = selectedCategoryId,
                                favoriteIds = favoriteIds,
                                strings = strings,
                                onSelectCategory = viewModel::selectCategory,
                                onStudyInstitution = { openStudyFlow(it) },
                                onToggleFavorite = viewModel::toggleFavorite,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(Routes.CATEGORIES) {
                            CategoriesScreen(
                                categories = allCategories,
                                institutions = allInstitutions,
                                strings = strings,
                                onCategorySelected = { category ->
                                    viewModel.selectCategory(category.id)
                                    navController.navigate(Routes.ALL_INSTITUTIONS)
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(Routes.ABOUT) {
                            AboutScreen(
                                appSettings = appSettings,
                                strings = strings,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(
                            route = Routes.PRE_STUDY,
                            arguments = listOf(navArgument("institutionId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val instId = Uri.decode(backStackEntry.arguments?.getString("institutionId") ?: "")
                            val inst = allInstitutions.find { it.id == instId }
                                ?: DefaultSeedData.defaultInstitutions.first()
                            PreStudyTelegramScreen(
                                institution = inst,
                                telegramPopup = telegramPopup,
                                onBack = { navController.popBackStack() },
                                onShare = { shareInstitution(inst) },
                                onJoinTelegram = { url ->
                                    openExternalDestination(
                                        url.ifBlank { appSettings.telegramUrl },
                                        "Telegram"
                                    )
                                },
                                onContinueToWebView = {
                                    navController.navigate(Routes.webView(inst.id)) {
                                        popUpTo(Routes.PRE_STUDY) { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable(
                            route = Routes.WEBVIEW,
                            arguments = listOf(navArgument("institutionId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val instId = Uri.decode(backStackEntry.arguments?.getString("institutionId") ?: "")
                            val inst = allInstitutions.find { it.id == instId }
                                ?: DefaultSeedData.defaultInstitutions.first()
                            InstitutionWebViewScreen(
                                institution = inst,
                                onBack = { navController.popBackStack() },
                                onShare = { shareInstitution(inst) }
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun clearAppWebCache(context: Context) {
    try {
        WebView(context).apply {
            clearCache(true)
            clearHistory()
            destroy()
        }
        context.cacheDir.deleteRecursively()
    } catch (_: Exception) {
    }
}
