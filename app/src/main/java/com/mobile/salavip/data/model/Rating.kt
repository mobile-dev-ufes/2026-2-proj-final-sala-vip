package com.mobile.salavip.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId

/**
 * Nota dada por um membro ao filme de uma sessão, usada no ranking do clube.
 * Documento em `clubs/{clubId}/ratings/{sessionId}_{uid}`.
 *
 * Todas as notas do clube ficam na mesma coleção para o ranking usar um único
 * listener; o id composto garante uma nota por pessoa por sessão.
 *
 * @property id id do documento (`sessionId_uid`).
 * @property uid uid de quem avaliou.
 * @property sessionId id da sessão avaliada.
 * @property movieId id do filme no TMDB.
 * @property title título do filme.
 * @property posterPath caminho do pôster no TMDB (pode ser nulo).
 * @property rating nota dada, de 1 a 5.
 * @property comment comentário opcional.
 * @property createdAt data da avaliação.
 */
data class Rating(
    @DocumentId var id: String = "",
    val uid: String = "",
    val sessionId: String = "",
    val movieId: Long = 0,
    val title: String = "",
    val posterPath: String? = null,
    val rating: Float = 0f,
    val comment: String? = null,
    val createdAt: Timestamp = Timestamp.now()
)