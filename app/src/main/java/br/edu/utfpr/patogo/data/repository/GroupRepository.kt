package br.edu.utfpr.patogo.data.repository

import br.edu.utfpr.patogo.data.model.Group
import br.edu.utfpr.patogo.data.model.GroupSummary
import br.edu.utfpr.patogo.data.model.User
import kotlinx.coroutines.flow.Flow

interface GroupRepository {
    /** Grupos ordenados pela média de pontos. onlyMine = true filtra pelos grupos do usuário. */
    fun observeGroups(currentUserId: String, onlyMine: Boolean = false): Flow<List<GroupSummary>>

    suspend fun createGroup(name: String, owner: User): Result<Group>

    /** Entra num grupo pelo código. Falha com IllegalArgumentException se o código não existir. */
    suspend fun joinByCode(code: String, user: User): Result<Group>
}