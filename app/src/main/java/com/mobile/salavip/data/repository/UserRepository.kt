package com.mobile.salavip.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.mobile.salavip.data.model.UserProfile

class UserRepository {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    /**
     * Grava o nome do usuário logado em `users/{uid}`. Cria o documento se ele
     * não existir e atualiza se já existir (`SetOptions.merge()`).
     * Deve ser chamado logo após o cadastro e na edição do nome no Perfil.
     */
    fun saveDisplayName(displayName: String, result: (Result<Unit>) -> Unit) {
        TODO("")
    }

    /**
     * Observa em tempo real o perfil de um usuário (tela de Perfil).
     *
     * @param uid uid do usuário.
     * @param result devolve o perfil, ou `null` se o documento ainda não existe.
     * @return registro do listener, para remover quando a tela sair.
     */
    fun observeProfile(uid: String, result: (Result<UserProfile?>) -> Unit): ListenerRegistration {
        TODO("")
    }

    /**
     * Observa em tempo real os perfis de uma lista de usuários (membros de um clube).
     * O Firestore aceita no máximo 30 ids por consulta (`whereIn` no id do documento),
     * então listas maiores devem ser divididas em lotes.
     *
     * @param uids uids dos membros, vindos de `Club.memberIds`.
     * @param result devolve os perfis encontrados a cada mudança.
     * @return registro do listener.
     */
    fun observeProfiles(uids: List<String>, result: (Result<List<UserProfile>>) -> Unit): ListenerRegistration {
        TODO("")
    }
}