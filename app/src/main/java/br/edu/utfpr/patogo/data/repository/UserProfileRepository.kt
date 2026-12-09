package br.edu.utfpr.patogo.data.repository

import br.edu.utfpr.patogo.data.model.User
import kotlinx.coroutines.flow.Flow

data class PublicUserProfile(
    val name: String,
    val photoUrl: String?
)

interface UserProfileRepository {
    suspend fun save(user: User): Result<Unit>
    fun observeProfiles(userIds: List<String>): Flow<Map<String, PublicUserProfile>>
}
