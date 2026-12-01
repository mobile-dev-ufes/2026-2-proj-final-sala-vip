package com.mobile.salavip.util

import com.mobile.salavip.data.model.RankingItem
import com.mobile.salavip.data.model.Rating

/**
 * Utilitário responsável por construir o ranking de filmes de um clube a partir
 * das avaliações registradas pelos membros.
 */
object RankingBuilder {

    /**
     * Agrupa uma lista de avaliações por filme, calcula a média e a contagem de votos
     * de cada título e ordena o resultado da maior para a menor nota média.
     *
     * @param ratings Lista de avaliações ([Rating]) registradas no clube.
     * @return Lista de [RankingItem] ordenada de forma decrescente pela média.
     */
    fun build(ratings: List<Rating>): List<RankingItem> {
        val byMovie = mutableMapOf<Long, MutableList<Rating>>()
        for (rating in ratings) {
            val list = byMovie.getOrPut(rating.movieId) { mutableListOf() }
            list.add(rating)
        }

        val result = mutableListOf<RankingItem>()
        for ((movieId, movieRatings) in byMovie) {
            var sum = 0f
            var posterPath: String? = null
            for (r in movieRatings) {
                sum += r.rating
                if (posterPath == null) posterPath = r.posterPath
            }
            val first = movieRatings[0]
            result.add(
                RankingItem(
                    movieId = movieId,
                    title = first.title,
                    posterPath = posterPath,
                    average = sum / movieRatings.size,
                    count = movieRatings.size
                )
            )
        }

        return result.sortedByDescending { it.average }
    }
}