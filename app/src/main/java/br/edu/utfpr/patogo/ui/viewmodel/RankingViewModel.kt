package br.edu.utfpr.patogo.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.edu.utfpr.patogo.data.model.RankingEntry
import br.edu.utfpr.patogo.data.model.RankingFilter
import br.edu.utfpr.patogo.data.model.positionOf
import br.edu.utfpr.patogo.data.repository.RankingRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.launch

data class RankingUiState(
    val filter: RankingFilter = RankingFilter.GENERAL,
    val entries: List<RankingEntry> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
) {
    fun currentUserPosition(userId: String): Int? = entries.positionOf(userId)
    fun currentUserEntry(userId: String): RankingEntry? = entries.firstOrNull { it.userId == userId }
}

class RankingViewModel(
    private val repository: RankingRepository,
    private val currentUserId: String
) : ViewModel() {
    private val _uiState = MutableStateFlow(RankingUiState())
    val uiState: StateFlow<RankingUiState> = _uiState.asStateFlow()
    private var observeJob: Job? = null

    init {
        changeFilter(RankingFilter.GENERAL)
    }

    fun changeFilter(filter: RankingFilter) {
        observeJob?.cancel()
        _uiState.update {
            it.copy(filter = filter, entries = emptyList(), isLoading = true, errorMessage = null)
        }
        observeJob = viewModelScope.launch {
            repository.observeRanking(filter, currentUserId)
                .retryWhen { cause, attempt ->
                    // Firestore can briefly reject a listener while Firebase restores
                    // the authenticated user's token after a sign-in. Keep refreshing
                    // while this screen is active; a manual filter change used to be
                    // the only thing that recreated the failed listener.
                    val backoffMillis = (500L * (attempt + 1)).coerceAtMost(5_000L)
                    delay(backoffMillis)
                    true
                }
                .catch { error ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = error.message ?: "Não foi possível carregar o ranking")
                    }
                }
                .collect { entries ->
                    _uiState.update {
                        it.copy(entries = entries, isLoading = false, errorMessage = null)
                    }
                }
        }
    }
}
