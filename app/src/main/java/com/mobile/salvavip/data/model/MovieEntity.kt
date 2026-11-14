package com.mobile.salvavip.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.nio.file.Path


//SÓ PARA EU CONSEGUIR TESTAR ALGUMAS COISAS MAS DEPOIS MUDA PARA O QUE A MALU VAI FAZER

@Entity("movies")
data class MovieEntity(
    @PrimaryKey
    val id: Int,
    val title: String,
    val  posterPath: String?,
    val year: Int?,
    val voteAverage: Double,
    val genres: String
)
