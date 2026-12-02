package br.edu.utfpr.patogo.data.remote.mock

import br.edu.utfpr.patogo.data.model.Group
import br.edu.utfpr.patogo.data.model.GroupSummary
import br.edu.utfpr.patogo.data.model.User
import br.edu.utfpr.patogo.data.repository.GroupCodes
import br.edu.utfpr.patogo.data.repository.GroupRepository
import br.edu.utfpr.patogo.data.repository.ScoreAggregator
import java.util.UUID
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class MockGroupRepository(
    private val backend: InMemoryBackend,
    private val latencyMs: Long = 300
) : GroupRepository {

    override fun observeGroups(currentUserId: String, onlyMine: Boolean): Flow<List<GroupSummary>> =
        combine(backend.groups, backend.packets) { groups, packets ->
            val visible = if (onlyMine) groups.filter { currentUserId in it.memberIds } else groups
            ScoreAggregator.summarize(visible, ScoreAggregator.ranking(packets))
        }

    override suspend fun createGroup(name: String, owner: User): Result<Group> {
        delay(latencyMs)
        val cleanName = name.trim()
        if (cleanName.isEmpty()) {
            return Result.failure(IllegalArgumentException("Informe um nome para o grupo"))
        }
        var code: String
        do {
            code = GroupCodes.generate()
        } while (backend.groups.value.any { it.code == code })

        val group = Group(UUID.randomUUID().toString(), cleanName, code, owner.id, listOf(owner.id))
        backend.addGroup(group)
        return Result.success(group)
    }

    override suspend fun joinByCode(code: String, user: User): Result<Group> {
        delay(latencyMs)
        val normalized = GroupCodes.normalize(code)
        val group = backend.groups.value.firstOrNull { it.code == normalized }
            ?: return Result.failure(IllegalArgumentException("Código de grupo inválido"))
        if (user.id in group.memberIds) return Result.success(group)

        val updated = group.copy(memberIds = group.memberIds + user.id)
        backend.replaceGroup(updated)
        return Result.success(updated)
    }
}