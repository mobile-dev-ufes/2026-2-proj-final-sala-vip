package com.mobile.salavip.data.model

import androidx.room.Entity
import java.time.LocalDate

/**
 * Avaliação pessoal que um usuário deu a um filme, guardada na tabela `review`.
 *
 * A chave é a combinação de [userId] e [movieId]: cada usuário tem no máximo uma
 * avaliação por filme, e avaliar de novo substitui a anterior.
 *
 * @property userId `uid` do usuário no Firebase, dono da avaliação.
 * @property movieId id do filme no TMDB.
 * @property rating nota de 0,5 a 5, em passos de 0,5.
 * @property comment comentário do usuário, ou `null` se ele não escreveu nada.
 * @property watchedAt data em que o usuário assistiu ao filme.
 */
@Entity(tableName = "review", primaryKeys = ["userId", "movieId"])
data class ReviewEntity(
    val userId: String,
    val movieId: Long,
    val rating: Float,
    val comment: String?,
    val watchedAt: LocalDate
)