package br.edu.utfpr.patogo.data.repository

import android.app.Activity
import br.edu.utfpr.patogo.data.model.User

interface AuthRepository {
    fun currentUser(): User?
    suspend fun signInWithGoogle(activity: Activity): Result<User>
    suspend fun signOut()
}
