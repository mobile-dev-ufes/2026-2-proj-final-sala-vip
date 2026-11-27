package com.mobile.salavip.data.model

import com.google.firebase.firestore.DocumentId

/**
 * Perfil público de um usuário. Documento em `users/{uid}`.
 *
 * É a única fonte do nome mostrado nos clubes: editar o nome aqui
 * atualiza todos os clubes de uma vez.
 *
 * @property uid id do documento, igual ao uid do Firebase Auth.
 * @property displayName nome mostrado para os outros usuários.
 */
data class UserProfile(
    @DocumentId var uid: String = "",
    val displayName: String = "",
    val email: String? = ""
)