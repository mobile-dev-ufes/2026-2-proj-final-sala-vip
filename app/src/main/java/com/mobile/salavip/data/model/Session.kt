package com.mobile.salavip.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId

/**
 * Sessão de cinema do clube. Documento em `clubs/{clubId}/sessions/{sessionId}`.
 *
 * @property id id do documento.
 * @property title título da sessão.
 * @property date data e hora marcadas (obrigatório preencher ao criar a sessão).
 * @property status [SessionStatus.OPEN] ou [SessionStatus.CLOSED].
 * @property createdBy uid de quem criou a sessão.
 * @property winnerMovieId id TMDB do filme vencedor (só preenchido ao encerrar).
 * @property winnerTitle título do filme vencedor (só preenchido ao encerrar).
 * @property createdAt data de criação.
 */
data class Session(
    @DocumentId var id: String = "",
    val title: String = "",
    val date: Timestamp = Timestamp.now(),
    val status: String = SessionStatus.OPEN,
    val createdBy: String = "",
    val winnerMovieId: Long? = null,
    val winnerTitle: String? = null,
    val createdAt: Timestamp = Timestamp.now()
)

/** Valores possíveis do campo `status` de uma [Session]. */
object SessionStatus {
    const val OPEN = "open"
    const val CLOSED = "closed"
}