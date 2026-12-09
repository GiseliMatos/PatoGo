package br.edu.utfpr.patogo.ui.screens

import android.content.res.Configuration
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import br.edu.utfpr.patogo.PatoGoApplication
import br.edu.utfpr.patogo.ui.components.AppBottomBar
import br.edu.utfpr.patogo.ui.components.AppNavigationRail
import br.edu.utfpr.patogo.ui.components.AppTopBar
import br.edu.utfpr.patogo.ui.theme.AppBackground
import br.edu.utfpr.patogo.ui.viewmodel.AuthViewModel
import br.edu.utfpr.patogo.ui.viewmodel.GroupsViewModel
import br.edu.utfpr.patogo.ui.viewmodel.MonitoringViewModel

private const val LOGIN_ROUTE = "login"

private fun AppDestination.route() = name.lowercase()
private fun String.toDestination() = AppDestination.entries.firstOrNull { it.route() == this }

@Composable
fun AppNavigation() {
    val activity = LocalActivity.current ?: return
    val activityViewModelStoreOwner = LocalViewModelStoreOwner.current ?: return
    val application = LocalContext.current.applicationContext as PatoGoApplication
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel(factory = AuthViewModel.Factory)
    val authState by authViewModel.uiState.collectAsState()
    val sessions by application.appContainer.activityRepository.observeSessions().collectAsState()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: LOGIN_ROUTE
    val currentDestination = currentRoute.toDestination()
    var topLevelNavigationRequest by remember { mutableIntStateOf(0) }
    val navigateTo: (AppDestination) -> Unit = { destination ->
        topLevelNavigationRequest++
        navController.navigate(destination.route()) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    LaunchedEffect(authState.user?.id) {
        if (authState.user == null) {
            navController.navigate(LOGIN_ROUTE) {
                popUpTo(navController.graph.id) { inclusive = true }
                launchSingleTop = true
            }
        } else if (currentRoute == LOGIN_ROUTE) {
            navController.navigate(AppDestination.RANKING.route()) {
                popUpTo(LOGIN_ROUTE) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    val user = authState.user
    val groupsViewModel: GroupsViewModel? = if (user != null) viewModel(
        viewModelStoreOwner = activityViewModelStoreOwner,
        key = "groups-${user.id}",
        factory = viewModelFactory {
            initializer { GroupsViewModel(application.appContainer.groupRepository, user) }
        }
    ) else null
    val groupState = groupsViewModel?.uiState?.collectAsState()?.value
    val myGroups = if (user != null) groupState?.groups.orEmpty().filter { user.id in it.group.memberIds } else emptyList()
    val userSessions = if (user != null) sessions.filter { it.userId == user.id } else emptyList()

    LaunchedEffect(user?.id, currentRoute) {
        if (user != null && currentRoute == AppDestination.PROFILE.route()) {
            application.appContainer.activityRepository.refreshSessions(user.id)
        }
    }

    Scaffold(
        containerColor = AppBackground,
        topBar = if (user != null && currentDestination != AppDestination.LOGIN) {{
            AppTopBar(
                title = "PatoGo",
                profilePhotoUrl = user.photoUrl,
                showProfileAction = currentDestination != AppDestination.PROFILE,
                section = when (currentDestination) {
                    AppDestination.MONITORING -> "MONITORAR"
                    AppDestination.RANKING -> "RANKING"
                    AppDestination.GROUPS -> "GRUPOS"
                    AppDestination.PROFILE -> "PERFIL"
                    AppDestination.LOGIN -> "LOGIN"
                    null -> ""
                },
                onProfileClick = { navigateTo(AppDestination.PROFILE) }
            )
        }} else { {} },
        bottomBar = {
            if (user != null && currentDestination != null && !isLandscape && currentDestination != AppDestination.PROFILE) {
                AppBottomBar(currentDestination!!, navigateTo)
            }
        }
    ) { innerPadding ->
        Row(Modifier.fillMaxSize().padding(innerPadding)) {
            if (isLandscape && currentDestination != AppDestination.PROFILE) {
                currentDestination?.let { AppNavigationRail(it, navigateTo) }
            }
            Box(Modifier.weight(1f).fillMaxSize()) {
                NavHost(navController = navController, startDestination = LOGIN_ROUTE) {
                    composable(LOGIN_ROUTE) {
                        LoginScreen(
                            onGoogleLogin = { authViewModel.signInWithGoogle(activity) },
                            isLoading = authState.isLoading,
                            errorMessage = authState.errorMessage
                        )
                    }
                    authenticatedDestinations(
                        navController = navController,
                        application = application,
                        activityViewModelStoreOwner = activityViewModelStoreOwner,
                        user = user,
                        userSessions = userSessions,
                        authViewModel = authViewModel,
                        myGroups = myGroups,
                        topLevelNavigationRequest = topLevelNavigationRequest
                    )
                }
            }
        }
    }
}

private fun androidx.navigation.NavGraphBuilder.authenticatedDestinations(
    navController: androidx.navigation.NavHostController,
    application: PatoGoApplication,
    activityViewModelStoreOwner: androidx.lifecycle.ViewModelStoreOwner,
    user: br.edu.utfpr.patogo.data.model.User?,
    userSessions: List<br.edu.utfpr.patogo.data.model.ActivitySession>,
    authViewModel: AuthViewModel,
    myGroups: List<br.edu.utfpr.patogo.data.model.GroupSummary>,
    topLevelNavigationRequest: Int
) {
    composable(AppDestination.MONITORING.route()) {
        val monitoringViewModel: MonitoringViewModel = viewModel(factory = MonitoringViewModel.Factory)
        MonitoringScreen(monitoringViewModel)
    }
    composable(AppDestination.RANKING.route()) {
        val currentUser = user ?: return@composable
        RankingScreen(currentUser, activityViewModelStoreOwner, myGroups) {
            navController.navigate(AppDestination.MONITORING.route())
        }
    }
    composable(AppDestination.GROUPS.route()) {
        val currentUser = user ?: return@composable
        GroupsScreen(currentUser, activityViewModelStoreOwner, topLevelNavigationRequest)
    }
    composable(AppDestination.PROFILE.route()) {
        val currentUser = user ?: return@composable
        ProfileScreen(
            user = currentUser,
            sessions = userSessions,
            onBack = { navController.navigate(AppDestination.RANKING.route()) { launchSingleTop = true } },
            onSignOut = { authViewModel.signOut() },
            onStartTraining = { navController.navigate(AppDestination.MONITORING.route()) }
        )
    }
}
