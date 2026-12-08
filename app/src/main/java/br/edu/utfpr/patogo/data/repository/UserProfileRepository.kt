package br.edu.utfpr.patogo.data.repository

import br.edu.utfpr.patogo.data.model.User
import kotlinx.coroutines.flow.Flow

interface UserProfileRepository {
    suspend fun save(user: User): Result<Unit>
    fun observeNames(userIds: List<String>): Flow<Map<String, String>>
}
