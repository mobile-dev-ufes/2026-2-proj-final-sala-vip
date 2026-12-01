package com.mobile.salavip.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.mobile.salavip.data.model.response.MovieDto

/**
 * Filme salvo no banco local, na tabela `movie`.
 *
 * @property id id do filme no TMDB.
 * @property title título do filme.
 * @property voting nota média no TMDB.
 * @property description sinopse.
 * @property releaseDate data de lançamento (`aaaa-mm-dd`), ou `null`.
 * @property genres ids dos gêneros no TMDB.
 * @property posterPath caminho do pôster no TMDB, ou `null`.
 * @property genreNames nomes dos gêneros já traduzidos, separados por vírgula.
 */
@Entity("movie")
data class MovieEntity(
    @PrimaryKey
    var id: Long,
    var title: String,
    var voting: Float,
    var description: String,
    var releaseDate: String?,
    var genres: List<Int>,
    var posterPath: String?,
    var genreNames: String?
)
/** Converte o filme da API para o formato do banco local. */
fun MovieDto.toEntity() = MovieEntity(id, title, voting, description, releaseDate,genres,posterPath, genreNames)

/** Converte o filme do banco local para o formato usado pelas telas. */
fun MovieEntity.toDto() = MovieDto(id = id, title = title, voting = voting, description = description, releaseDate = releaseDate,genres = genres,
    posterPath = posterPath, genreNames
)