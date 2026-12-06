package br.edu.utfpr.patogo.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import br.edu.utfpr.patogo.ui.viewmodel.MonitoringViewModel
import br.edu.utfpr.patogo.ui.components.AppBottomBar
import br.edu.utfpr.patogo.ui.components.AppTopBar
import br.edu.utfpr.patogo.ui.theme.AppBackground

@Composable
fun AppNavigation() {
    var currentDestination by rememberSaveable { mutableStateOf(AppDestination.LOGIN) }

    if (currentDestination == AppDestination.LOGIN) {
        LoginScreen(onLogin = { currentDestination = AppDestination.HOME })
        return
    }

    Scaffold(
        containerColor = AppBackground,
        topBar = {
            AppTopBar(
                title = "PatoGo",
                section = when (currentDestination) {
                    AppDestination.HOME -> "INÍCIO"
                    AppDestination.MONITORING -> "MONITORAR"
                    AppDestination.RANKING -> "RANKING"
                    AppDestination.GROUPS -> "GRUPOS"
                    AppDestination.LOGIN -> "LOGIN"
                }
            )
        },
        bottomBar = {
            AppBottomBar(
                selectedDestination = currentDestination,
                onDestinationSelected = { currentDestination = it }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentDestination) {
                AppDestination.HOME -> HomeScreen(
                    onStartMonitoring = { currentDestination = AppDestination.MONITORING }
                )

                AppDestination.MONITORING -> {
                    val monitoringViewModel: MonitoringViewModel = viewModel(factory = MonitoringViewModel.Factory)
                    MonitoringScreen(viewModel = monitoringViewModel)
                }
                AppDestination.RANKING -> RankingScreen(
                    onAccelerate = { currentDestination = AppDestination.MONITORING }
                )
                AppDestination.GROUPS -> GroupsScreen()
                AppDestination.LOGIN -> Unit
            }
        }
    }
}
