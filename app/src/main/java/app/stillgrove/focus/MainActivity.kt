package app.stillgrove.focus

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import app.stillgrove.focus.blocking.BlockedNotifier
import app.stillgrove.focus.ui.AppViewModel
import app.stillgrove.focus.ui.blocking.AppListsScreen
import app.stillgrove.focus.ui.blocking.TimeGuardScreen
import app.stillgrove.focus.ui.focus.FocusScreen
import app.stillgrove.focus.ui.grove.AchievementsScreen
import app.stillgrove.focus.ui.grove.GroveScreen
import app.stillgrove.focus.ui.journey.TreeJourneyScreen
import app.stillgrove.focus.ui.mindful.MindfulScreen
import app.stillgrove.focus.ui.onboarding.OnboardingScreen
import app.stillgrove.focus.ui.profile.ImpactScreen
import app.stillgrove.focus.ui.profile.PrivacyScreen
import app.stillgrove.focus.ui.profile.ProfileScreen
import app.stillgrove.focus.ui.profile.WalletScreen
import app.stillgrove.focus.ui.stats.StatsScreen
import app.stillgrove.focus.ui.theme.StillGroveTheme
import app.stillgrove.focus.ui.update.UpdateDialog

class MainActivity : ComponentActivity() {
    private val model: AppViewModel by lazy { androidx.lifecycle.ViewModelProvider(this)[AppViewModel::class.java] }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (intent.getBooleanExtra("check_updates", false)) model.checkForUpdates(manual = true)
        setContent {
            val model = this.model
            val state by model.state.collectAsStateWithLifecycle()
            StillGroveTheme(darkTheme = state.settings.darkTheme) {
                if (state.settings.onboardingComplete) StillGroveRoot(model) else OnboardingScreen(model::completeOnboarding)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        BlockedNotifier.dismiss(this)
        model.onResume()
    }
}

private data class Tab(val route: String, val label: String, val icon: ImageVector)
private val tabs = listOf(
    Tab("focus", "Focus", Icons.Default.Timer),
    Tab("grove", "Grove", Icons.Default.Park),
    Tab("journey", "Journey", Icons.Default.Route),
    Tab("stats", "Stats", Icons.Default.BarChart),
    Tab("profile", "Profile", Icons.Default.AccountCircle),
)

@Composable
private fun StillGroveRoot(model: AppViewModel) {
    val navController = rememberNavController()
    val state by model.state.collectAsStateWithLifecycle()
    val updateState by model.updateState.collectAsStateWithLifecycle()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(Unit) { model.events.collect { snackbar.showSnackbar(it) } }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            if (tabs.any { it.route == currentRoute }) {
                NavigationBar {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { androidx.compose.material3.Text(tab.label) },
                        )
                    }
                }
            }
        },
    ) { padding ->
        NavHost(navController, startDestination = "focus", modifier = Modifier.fillMaxSize().padding(padding)) {
            composable("focus") {
                FocusScreen(state.activeSession, state.settings, state.selectedTree, state.balance, model::startFocus, model::abandonFocus, model::setDeepFocus, { navController.navigate("grove") }, { navController.navigate("mindful") }, model::addTag)
            }
            composable("grove") {
                GroveScreen(state.plantedTrees, state.ownedSpecies, state.selectedTree, state.balance, model::selectTree, model::unlockTree, { navController.navigate("achievements") }, reducedMotion = state.settings.reducedMotion)
            }
            composable("journey") { TreeJourneyScreen(state.sessions, state.ownedSpecies, { navController.navigate("species") }) }
            composable("species") { GroveScreen(state.plantedTrees, state.ownedSpecies, state.selectedTree, state.balance, model::selectTree, model::unlockTree, { navController.navigate("achievements") }, initialShowCollection = false, reducedMotion = state.settings.reducedMotion) }
            composable("stats") { StatsScreen(state.sessions, state.plantedTrees, state.settings.reducedMotion) }
            composable("profile") {
                ProfileScreen(
                    settings = state.settings,
                    balance = state.balance,
                    onUserName = model::setUserName,
                    onNotifications = model::setNotifications,
                    onReminderEnabled = model::setReminderEnabled,
                    onReminderHour = model::setReminderHour,
                    onSound = model::setSound,
                    onReducedMotion = model::setReducedMotion,
                    onDarkTheme = model::setDarkTheme,
                    onOpenApps = { navController.navigate("apps") },
                    onOpenTimeGuard = { navController.navigate("time_guard") },
                    onOpenMindful = { navController.navigate("mindful") },
                    onOpenImpact = { navController.navigate("impact") },
                    onOpenWallet = { navController.navigate("wallet") },
                    onOpenPrivacy = { navController.navigate("privacy") },
                    onExport = model::exportData,
                    onDeleteAll = model::deleteAllData,
                    updateMessage = updateState.message,
                    updateChecking = updateState.checking,
                    onCheckUpdates = { model.checkForUpdates(manual = true) },
                )
            }
            composable("apps") { AppListsScreen(state.settings, model::setAllowlist, model::setBlockedPackages, model::setDeepFocus, navController::popBackStack) }
            composable("time_guard") { TimeGuardScreen(state.schedules, model::saveSchedule, model::toggleSchedule, model::deleteSchedule, navController::popBackStack) }
            composable("mindful") { MindfulScreen(state.settings.selectedSoundscape, state.settings.sound, state.settings.reducedMotion, model::setSoundscape, model::setSound, model::recordMindful, navController::popBackStack) }
            composable("achievements") { AchievementsScreen(state.sessions, state.plantedTrees, state.mindfulSessions, navController::popBackStack) }
            composable("impact") { ImpactScreen(state.balance, state.redemptions, model::requestRealTreePledge, navController::popBackStack) }
            composable("wallet") { WalletScreen(state.balance, state.walletEntries, navController::popBackStack) }
            composable("privacy") { PrivacyScreen(navController::popBackStack) }
        }
        UpdateDialog(
            state = updateState,
            onMaybeLater = model::dismissUpdate,
            onDownloadAndInstall = model::downloadAndInstall,
            onOpenInstallSettings = model::openInstallSettings,
        )
    }
}
