package br.edu.utfpr.patogo.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.edu.utfpr.patogo.data.model.RankingEntry
import br.edu.utfpr.patogo.data.model.RankingFilter
import br.edu.utfpr.patogo.data.model.positionOf
import br.edu.utfpr.patogo.data.repository.RankingRepository
import br.edu.utfpr.patogo.data.repository.ScoreAggregator
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

data class HomeUiState(
    val steps: Int? = null,
    val communityScore: Long? = null,
    val position: Int? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
) {
    companion object {
        fun fromRanking(entries: List<RankingEntry>, userId: String): HomeUiState = HomeUiState(
            steps = entries.firstOrNull { it.userId == userId }?.totalScore ?: 0,
            communityScore = entries.sumOf { it.totalScore.toLong() },
            position = entries.positionOf(userId),
            isLoading = false
        )
    }
}

class HomeViewModel(
    private val repository: RankingRepository,
    private val currentUserId: String
) : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    private var observeJob: Job? = null
    private var currentDay = ScoreAggregator.startOfToday()

    init {
        refresh()
        viewModelScope.launch {
            while (isActive) {
                delay(30_000L)
                if (currentDay != ScoreAggregator.startOfToday()) refresh()
            }
        }
    }

    fun refresh() {
        observeJob?.cancel()
        currentDay = ScoreAggregator.startOfToday()
        _uiState.value = HomeUiState()
        observeJob = viewModelScope.launch {
            repository.observeRanking(RankingFilter.TODAY, currentUserId)
                .catch {
                    _uiState.value = HomeUiState(
                        isLoading = false,
                        errorMessage = "Não foi possível carregar os dados de hoje."
                    )
                }
                .collect { entries ->
                    _uiState.value = HomeUiState.fromRanking(entries, currentUserId)
                }
        }
    }
}
