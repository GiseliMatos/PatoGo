package br.edu.utfpr.patogo.data.repository

import br.edu.utfpr.patogo.data.model.Group
import br.edu.utfpr.patogo.data.model.GroupSummary
import br.edu.utfpr.patogo.data.model.User
import kotlinx.coroutines.flow.Flow

interface GroupRepository {
    fun observeGroups(currentUserId: String, onlyMine: Boolean = false): Flow<List<GroupSummary>>

    suspend fun createGroup(name: String, owner: User): Result<Group>

    suspend fun joinByCode(code: String, user: User): Result<Group>

    suspend fun renameGroup(groupId: String, name: String, actor: User): Result<Unit>

    suspend fun updateGroupGoals(groupId: String, goalSteps: Int?, goalMonitoredMinutes: Int?, actor: User): Result<Unit>

    suspend fun deleteGroup(groupId: String, actor: User): Result<Unit>

    suspend fun leaveGroup(groupId: String, actor: User): Result<Unit>

    suspend fun removeMember(groupId: String, memberId: String, actor: User): Result<Unit>
}
