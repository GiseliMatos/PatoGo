package br.edu.utfpr.patogo.data.model

/** Usuário logado. O Dev 2 preenche a partir do login social (uid, nome, e-mail, foto). */
data class User(
    val id: String,
    val name: String,
    val email: String = "",
    val photoUrl: String? = null
)