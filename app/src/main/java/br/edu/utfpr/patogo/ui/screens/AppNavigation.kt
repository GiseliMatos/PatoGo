package br.edu.utfpr.patogo.ui.screens

import android.app.Activity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import br.edu.utfpr.patogo.ui.components.AppBottomBar
import br.edu.utfpr.patogo.ui.components.AppTopBar
import br.edu.utfpr.patogo.ui.theme.AppBackground
import br.edu.utfpr.patogo.ui.viewmodel.AuthViewModel
import br.edu.utfpr.patogo.ui.viewmodel.MonitoringViewModel
import br.edu.utfpr.patogo.PatoGoApplication

@Composable
fun AppNavigation() {
    val activity = LocalContext.current as Activity
    val application = LocalContext.current.applicationContext as PatoGoApplication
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
        currentDestination = if (authState.user == null) {
            AppDestination.LOGIN
        } else {
            AppDestination.HOME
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

    Scaffold(
        containerColor = AppBackground,
        topBar = {
            AppTopBar(
                title = "PatoGo",
                profilePhotoUrl = user.photoUrl,
                showProfileAction = currentDestination != AppDestination.PROFILE,
                section = when (currentDestination) {
                    AppDestination.HOME -> "INÍCIO"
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
            if (currentDestination != AppDestination.PROFILE) {
                AppBottomBar(
                    selectedDestination = currentDestination,
                    onDestinationSelected = { navigateTo(it) }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = currentDestination,
                transitionSpec = {
                    (slideInHorizontally { it / 5 } + fadeIn()) togetherWith
                        (slideOutHorizontally { -it / 5 } + fadeOut())
                },
                label = "screen_transition"
            ) { destination ->
              when (destination) {
                AppDestination.HOME -> HomeScreen(
                    user = user,
                    sessions = sessions,
                    onStartMonitoring = { navigateTo(AppDestination.MONITORING) }
                )

                AppDestination.MONITORING -> {
                    val monitoringViewModel: MonitoringViewModel = viewModel(factory = MonitoringViewModel.Factory)
                    MonitoringScreen(viewModel = monitoringViewModel)
                }

                AppDestination.RANKING -> RankingScreen(
                    onAccelerate = { navigateTo(AppDestination.MONITORING) }
                )

                AppDestination.GROUPS -> GroupsScreen(
                    rootNavigationRequest = topLevelNavigationRequest
                )
                AppDestination.PROFILE -> ProfileScreen(
                    user = user,
                    sessions = sessions,
                    onBack = { navigateTo(AppDestination.HOME) },
                    onSignOut = { authViewModel.signOut() },
                    onStartTraining = { navigateTo(AppDestination.MONITORING) }
                )
                AppDestination.LOGIN -> Unit
              }
            }
        }
    }

}
