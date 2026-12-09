package br.edu.utfpr.patogo.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.edu.utfpr.patogo.data.model.GroupSummary
import br.edu.utfpr.patogo.data.model.User
import br.edu.utfpr.patogo.data.repository.GroupRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GroupsUiState(
    val groups: List<GroupSummary> = emptyList(),
    val isLoading: Boolean = true,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val notice: String? = null,
    val noticeIsError: Boolean = false,
    val successCount: Int = 0
)

class GroupsViewModel(
    private val repository: GroupRepository,
    private val currentUser: User
) : ViewModel() {
    private val _uiState = MutableStateFlow(GroupsUiState())
    val uiState: StateFlow<GroupsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeGroups(currentUser.id)
                .catch { error ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = error.message ?: "Não foi possível carregar os grupos")
                    }
                }
                .collect { groups ->
                    _uiState.update {
                        it.copy(groups = groups, isLoading = false, errorMessage = null)
                    }
                }
        }
    }

    fun createGroup(name: String) {
        if (_uiState.value.isSubmitting) return
        val cleanName = name.trim()
        if (cleanName.isEmpty()) {
            _uiState.update { it.copy(noticeIsError = true, notice = "Informe o nome do grupo") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, notice = null, noticeIsError = false) }
            repository.createGroup(cleanName, currentUser)
                .onSuccess { group ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            noticeIsError = false,
                            notice = "Grupo ${group.name} criado! Código: ${group.code}",
                            successCount = it.successCount + 1
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(isSubmitting = false, noticeIsError = true, notice = error.message ?: "Não foi possível criar o grupo")
                    }
                }
        }
    }

    fun joinGroup(code: String) {
        if (_uiState.value.isSubmitting) return
        val cleanCode = code.trim()
        if (cleanCode.isEmpty()) {
            _uiState.update { it.copy(noticeIsError = true, notice = "Informe o código do grupo") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, notice = null, noticeIsError = false) }
            repository.joinByCode(cleanCode, currentUser)
                .onSuccess { group ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            noticeIsError = false,
                            notice = "Você participa do grupo ${group.name}",
                            successCount = it.successCount + 1
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(isSubmitting = false, noticeIsError = true, notice = error.message ?: "Não foi possível entrar no grupo")
                    }
                }
        }
    }

    fun renameGroup(groupId: String, name: String) {
        submitChange("Nome do grupo atualizado", "Não foi possível editar o grupo") {
            repository.renameGroup(groupId, name, currentUser)
        }
    }

    fun updateGroupGoals(groupId: String, steps: Int?, monitoredMinutes: Int?) {
        submitChange("Metas do grupo atualizadas", "Não foi possível salvar as metas") {
            repository.updateGroupGoals(groupId, steps, monitoredMinutes, currentUser)
        }
    }

    fun deleteGroup(groupId: String) {
        submitChange("Grupo excluído", "Não foi possível excluir o grupo") {
            repository.deleteGroup(groupId, currentUser)
        }
    }

    fun leaveGroup(groupId: String) {
        submitChange("Você saiu do grupo", "Não foi possível sair do grupo") {
            repository.leaveGroup(groupId, currentUser)
        }
    }

    fun removeMember(groupId: String, memberId: String) {
        submitChange("Integrante removido", "Não foi possível remover o integrante") {
            repository.removeMember(groupId, memberId, currentUser)
        }
    }

    private fun submitChange(
        successMessage: String,
        failureMessage: String,
        operation: suspend () -> Result<Unit>
    ) {
        if (_uiState.value.isSubmitting) return
        _uiState.update { it.copy(isSubmitting = true, notice = null, noticeIsError = false) }
        viewModelScope.launch {
            operation()
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            noticeIsError = false,
                            notice = successMessage,
                            successCount = it.successCount + 1
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(isSubmitting = false, noticeIsError = true, notice = error.message ?: failureMessage)
                    }
                }
        }
    }

    fun clearNotice() {
        _uiState.update { it.copy(notice = null, noticeIsError = false) }
    }
}
