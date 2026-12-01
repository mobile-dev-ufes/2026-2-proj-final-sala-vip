package com.mobile.salavip.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId

/**
 * Clube da turma.
 * Documento em `clubs/{clubId}`.
 *
 * O nome, o dono e o código de convite não mudam depois da criação;
 * o único campo que muda é [memberIds], quando alguém entra.
 *
 * @property id id do documento (preenchido pelo Firestore ao ler).
 * @property name nome do clube.
 * @property ownerId uid de quem criou o clube.
 * @property inviteCode código de convite usado para entrar no clube.
 * @property memberIds uids dos membros; usado na consulta "Meus clubes" e nas regras.
 * @property createdAt data de criação.
 */
data class Club(
    @DocumentId var id: String = "",
    val name: String = "",
    val ownerId: String = "",
    val inviteCode: String = "",
    val memberIds: List<String> = emptyList(),
    val createdAt: Timestamp = Timestamp.now()
)