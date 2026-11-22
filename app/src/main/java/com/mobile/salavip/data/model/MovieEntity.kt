package com.mobile.salavip.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.mobile.salavip.data.model.response.MovieDto

@Entity("movie")
data class MovieEntity(
    @PrimaryKey
    var id: Long,
    var title: String,
    var voting: Float,
    var description: String,
    var releaseDate: String?,
    var genres: List<Int>,
    var posterPath: String?
)
fun MovieDto.toEntity() = MovieEntity(id, title, voting, description, releaseDate,genres,posterPath)
