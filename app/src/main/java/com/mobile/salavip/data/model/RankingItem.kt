package com.mobile.salavip.data.model

/**
 * Filme do ranking do clube.
 *
 * @property movieId id do filme no TMDB.
 * @property title título do filme.
 * @property posterPath caminho do pôster no TMDB, ou `null`.
 * @property average média das notas dos membros.
 * @property count quantas notas o filme recebeu.
 */
data class RankingItem(
    val movieId: Long,
    val title: String,
    val posterPath: String?,
    val average: Float,
    val count: Int
)
