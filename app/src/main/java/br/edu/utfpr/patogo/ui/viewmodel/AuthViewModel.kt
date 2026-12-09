package br.edu.utfpr.patogo.ui.viewmodel

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import br.edu.utfpr.patogo.PatoGoApplication
import br.edu.utfpr.patogo.data.model.User
import br.edu.utfpr.patogo.data.repository.AuthRepository
import br.edu.utfpr.patogo.data.repository.UserProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.TimeoutCancellationException

data class AuthUiState(
    val isLoading: Boolean = false,
    val user: User? = null,
    val errorMessage: String? = null
)

class AuthViewModel(
    private val authRepository: AuthRepository,
    private val userProfileRepository: UserProfileRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(AuthUiState(user = authRepository.currentUser()))
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun signInWithGoogle(activity: Activity) {
        if (_uiState.value.isLoading) return
        _uiState.value = AuthUiState(isLoading = true)
        viewModelScope.launch {
            try {
                val user = withTimeout(60_000) {
                    authRepository.signInWithGoogle(activity).getOrThrow()
                }

                _uiState.value = AuthUiState(user = user)

                val profileResult = withTimeoutOrNull(15_000) {
                    userProfileRepository.save(user)
                }
                if (profileResult == null) {
                    _uiState.value = AuthUiState(
                        user = user,
                        errorMessage = "Login realizado, mas o perfil demorou para sincronizar."
                    )
                } else if (profileResult.isFailure) {
                    _uiState.value = AuthUiState(
                        user = user,
                        errorMessage = "Login realizado, mas não foi possível sincronizar o perfil."
                    )
                }
            } catch (error: TimeoutCancellationException) {
                _uiState.value = AuthUiState(
                    errorMessage = "O login demorou demais. Verifique a conexão e tente novamente."
                )
            } catch (error: Exception) {
                _uiState.value = AuthUiState(
                    errorMessage = error.localizedMessage ?: "Não foi possível realizar o login."
                )
            }
        }
    }

    fun signOut() {
        // Leave the authenticated UI immediately; clearing the Google credential
        // state can take an additional round trip and should not delay navigation.
        _uiState.value = AuthUiState()
        viewModelScope.launch {
            authRepository.signOut()
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = checkNotNull(this[APPLICATION_KEY]) as PatoGoApplication
                AuthViewModel(
                    authRepository = application.appContainer.authRepository,
                    userProfileRepository = application.appContainer.userProfileRepository
                )
            }
        }
    }
}
