package br.edu.utfpr.patogo.ui.screens

import android.content.res.Configuration
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import br.edu.utfpr.patogo.ui.components.AppBottomBar
import br.edu.utfpr.patogo.ui.components.AppNavigationRail
import br.edu.utfpr.patogo.ui.components.AppTopBar
import br.edu.utfpr.patogo.ui.theme.AppBackground
import br.edu.utfpr.patogo.ui.viewmodel.AuthViewModel
import br.edu.utfpr.patogo.ui.viewmodel.MonitoringViewModel
import br.edu.utfpr.patogo.ui.viewmodel.GroupsViewModel
import br.edu.utfpr.patogo.PatoGoApplication

@Composable
fun AppNavigation() {
    val activity = LocalActivity.current ?: return
    val activityViewModelStoreOwner = LocalViewModelStoreOwner.current ?: return
    val application = LocalContext.current.applicationContext as PatoGoApplication
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val authViewModel: AuthViewModel = viewModel(factory = AuthViewModel.Factory)
    val authState by authViewModel.uiState.collectAsState()
    val sessions by application.appContainer.activityRepository.observeSessions().collectAsState()
    var currentDestination by rememberSaveable { mutableStateOf(AppDestination.LOGIN) }
    var topLevelNavigationRequest by rememberSaveable { mutableStateOf(0) }

    fun navigateTo(destination: AppDestination) {
        topLevelNavigationRequest += 1
        currentDestination = destination
    }

    LaunchedEffect(authState.user?.id) {
        if (authState.user == null) {
            currentDestination = AppDestination.LOGIN
        } else if (currentDestination == AppDestination.LOGIN) {
            currentDestination = AppDestination.RANKING
        }
    }

    val user = authState.user
    if (user == null) {
        LoginScreen(
            onGoogleLogin = { authViewModel.signInWithGoogle(activity) },
            isLoading = authState.isLoading,
            errorMessage = authState.errorMessage
        )
        return
    }
    val userSessions = sessions.filter { it.userId == user.id }

    LaunchedEffect(user.id, currentDestination) {
        if (currentDestination == AppDestination.PROFILE) {
            application.appContainer.activityRepository.refreshSessions(user.id)
        }
    }

    val groupsViewModel: GroupsViewModel = viewModel(
        viewModelStoreOwner = activityViewModelStoreOwner,
        key = "groups-${user.id}",
        factory = viewModelFactory {
            initializer { GroupsViewModel(application.appContainer.groupRepository, user) }
        }
    )
    val groupState by groupsViewModel.uiState.collectAsState()
    val myGroups = groupState.groups.filter { user.id in it.group.memberIds }

    Scaffold(
        containerColor = AppBackground,
        topBar = {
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
                },
                onProfileClick = { navigateTo(AppDestination.PROFILE) }
            )
        },
        bottomBar = {
            if (!isLandscape && currentDestination != AppDestination.PROFILE) {
                AppBottomBar(
                    selectedDestination = currentDestination,
                    onDestinationSelected = { navigateTo(it) }
                )
            }
        }
    ) { innerPadding ->
        Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            if (isLandscape && currentDestination != AppDestination.PROFILE) {
                AppNavigationRail(
                    selectedDestination = currentDestination,
                    onDestinationSelected = { navigateTo(it) }
                )
            }
            Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                AnimatedContent(
                    targetState = currentDestination,
                    transitionSpec = {
                        (slideInHorizontally { it / 5 } + fadeIn()) togetherWith
                                (slideOutHorizontally { -it / 5 } + fadeOut())
                    },
                    label = "screen_transition"
                ) { destination ->
                    when (destination) {
                        AppDestination.MONITORING -> {
                            val monitoringViewModel: MonitoringViewModel = viewModel(factory = MonitoringViewModel.Factory)
                            MonitoringScreen(viewModel = monitoringViewModel)
                        }

                        AppDestination.RANKING -> RankingScreen(
                            currentUser = user,
                            viewModelStoreOwner = activityViewModelStoreOwner,
                            myGroups = myGroups,
                            onAccelerate = { navigateTo(AppDestination.MONITORING) }
                        )

                        AppDestination.GROUPS -> GroupsScreen(
                            currentUser = user,
                            viewModelStoreOwner = activityViewModelStoreOwner,
                            rootNavigationRequest = topLevelNavigationRequest
                        )
                        AppDestination.PROFILE -> ProfileScreen(
                            user = user,
                            sessions = userSessions,
                            onBack = { navigateTo(AppDestination.RANKING) },
                            onSignOut = { authViewModel.signOut() },
                            onStartTraining = { navigateTo(AppDestination.MONITORING) }
                        )
                        AppDestination.LOGIN -> Unit
                    }
                }
            }
        }
    }

}
