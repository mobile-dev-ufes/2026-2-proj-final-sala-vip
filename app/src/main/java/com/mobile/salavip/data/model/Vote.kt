package com.mobile.salavip.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId

/**
 * Voto de um membro em uma sugestão.
 * Documento em `clubs/{clubId}/sessions/{sessionId}/votes/{uid}`.
 *
 * Cada membro tem no máximo um voto por sessão e votar de novo sobrescreve o anterior.
 *
 * @property uid id do documento, igual ao uid de quem votou.
 * @property suggestionId id da [Suggestion] escolhida.
 * @property createdAt data do voto.
 */
data class Vote(
    @DocumentId var uid: String = "",
    val suggestionId: String = "",
    val createdAt: Timestamp = Timestamp.now()
)