package com.mobile.salavip.data.model.response

import com.google.gson.annotations.SerializedName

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

data class MovieResponse(
    @SerializedName("page")
    var page: Int,

    @SerializedName("results")
    var movies: List<MovieDto>
)
data class GenresDto(
    @SerializedName("id")
    var id: Long,
    @SerializedName("name")
    var name: String
)
data class Genres(
    @SerializedName("genres")
    var genres: List<GenresDto>
)

