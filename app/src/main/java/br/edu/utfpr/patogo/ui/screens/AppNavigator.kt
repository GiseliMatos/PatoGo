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
    MONITORING,
    RANKING,
    GROUPS,
    PROFILE
}
