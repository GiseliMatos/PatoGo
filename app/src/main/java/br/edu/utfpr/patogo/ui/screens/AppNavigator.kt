package br.edu.utfpr.patogo.ui.screens

class AppNavigator {
    var currentDestination: AppDestination = AppDestination.LOGIN
        private set

    fun navigateTo(destination: AppDestination) {
        currentDestination = destination
    }
}

enum class AppDestination {
    LOGIN,
    HOME,
    MONITORING,
    RANKING,
    GROUPS,
    PROFILE
}
