package br.edu.utfpr.patogo.data.repository

import android.app.Activity
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import br.edu.utfpr.patogo.data.model.User
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import com.google.android.gms.tasks.Task

class FirebaseAuthRepository : AuthRepository {
    private val auth: FirebaseAuth?
        get() = runCatching { FirebaseAuth.getInstance() }.getOrNull()

    override fun currentUser(): User? = auth?.currentUser?.toUser()

    override suspend fun signInWithGoogle(activity: Activity): Result<User> = runCatching {
        val firebaseAuth = auth
            ?: error("Firebase não configurado. Adicione o google-services.json ao módulo app.")
        val credentialManager = CredentialManager.create(activity)
        val clientIdResource = activity.resources.getIdentifier(
            "default_web_client_id",
            "string",
            activity.packageName
        )
        require(clientIdResource != 0) {
            "Configuração do Google incompleta. Ative o login Google no Firebase e baixe novamente o google-services.json."
        }
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(activity.getString(clientIdResource))
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        val result = credentialManager.getCredential(
            context = activity,
            request = request
        )
        val credential = result.credential

        require(
            credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) { "A credencial recebida não é um ID Token do Google." }

        val googleCredential = GoogleIdTokenCredential.createFrom(credential.data)
        val firebaseCredential = GoogleAuthProvider.getCredential(googleCredential.idToken, null)
        val authResult = firebaseAuth.signInWithCredential(firebaseCredential).awaitResult()
        requireNotNull(authResult.user).toUser()
    }

    override suspend fun signOut() {
        val firebaseAuth = auth ?: return
        firebaseAuth.signOut()
        runCatching {
            CredentialManager.create(firebaseAuth.app.applicationContext)
                .clearCredentialState(ClearCredentialStateRequest())
        }
    }

    private fun FirebaseUser.toUser(): User = User(
        id = uid,
        name = displayName.orEmpty().ifBlank { "Usuário" },
        email = email.orEmpty(),
        photoUrl = photoUrl?.toString()
    )
}

private suspend fun <T> Task<T>.awaitResult(): T = suspendCancellableCoroutine { continuation ->
    addOnCompleteListener { task ->
        if (task.isSuccessful) {
            continuation.resume(task.result)
        } else {
            continuation.resumeWithException(
                task.exception ?: IllegalStateException("A operação do Firebase falhou.")
            )
        }
    }
}
