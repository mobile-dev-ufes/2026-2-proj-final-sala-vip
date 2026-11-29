package com.mobile.salavip.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId

/**
 * Filme sugerido para uma sessão.
 * Documento em `clubs/{clubId}/sessions/{sessionId}/suggestions/{id}`.
 *
 * Titulo, ano e poster ficam guardados aqui para a tela de votacao
 * nao precisar chamar o TMDB.
 *
 * @property id id do documento.
 * @property movieId id do filme no TMDB.
 * @property title título do filme.
 * @property year ano de lançamento (pode ser nulo).
 * @property posterPath caminho do pôster no TMDB (pode ser nulo).
 * @property suggestedBy uid de quem sugeriu; o nome vem do [UserProfile].
 * @property createdAt data da sugestão.
 */
data class Suggestion(
    @DocumentId var id: String = "",
    val movieId: Long = 0,
    val title: String = "",
    val year: Int? = null,
    val posterPath: String? = null,
    val suggestedBy: String = "",
    val createdAt: Timestamp = Timestamp.now()
)