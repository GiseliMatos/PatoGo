package br.edu.utfpr.patogo.data.repository

import br.edu.utfpr.patogo.data.model.User

interface UserProfileRepository {
    suspend fun save(user: User): Result<Unit>
}
