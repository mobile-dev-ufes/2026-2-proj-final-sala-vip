package com.mobile.salavip.data.model.response

import com.google.gson.annotations.SerializedName

/**
 * Filme como chega da API do TMDB, também usado pelas telas.
 *
 * @property id id do filme no TMDB.
 * @property title título do filme.
 * @property voting nota média no TMDB.
 * @property description sinopse.
 * @property releaseDate data de lançamento (`aaaa-mm-dd`), ou `null`.
 * @property genres ids dos gêneros no TMDB.
 * @property posterPath caminho do pôster no TMDB, ou `null`.
 * @property genreNames nomes dos gêneros já traduzidos; preenchido pelo app, não pela API.
 */
data class MovieDto(
    @SerializedName("id")
    var id: Long,

    @SerializedName("title")
    var title: String,

    @SerializedName("vote_average")
    var voting: Float,

    @SerializedName("overview")
    var description: String,

    @SerializedName("release_date")
    var releaseDate: String?,

    @SerializedName("genre_ids")
    var genres: List<Int>,

    @SerializedName("poster_path")
    var posterPath: String?,

    @Transient
    val genreNames: String? = null

)

/**
 * Página de resultados de uma busca de filmes no TMDB.
 *
 * @property page número da página.
 * @property movies filmes da página.
 */
data class MovieResponse(
    @SerializedName("page")
    var page: Int,

    @SerializedName("results")
    var movies: List<MovieDto>
)
/**
 * Gênero de filme do TMDB.
 *
 * @property id id do gênero.
 * @property name nome do gênero.
 */
data class GenresDto(
    @SerializedName("id")
    var id: Long,
    @SerializedName("name")
    var name: String
)
/**
 * Lista de gêneros de filme devolvida pelo TMDB.
 *
 * @property genres todos os gêneros.
 */
data class Genres(
    @SerializedName("genres")
    var genres: List<GenresDto>
)

