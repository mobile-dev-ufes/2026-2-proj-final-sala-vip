package com.mobile.salavip.util

import android.content.Context
import com.mobile.salavip.R

/**
 * Traduz os ids de gênero do TMDB para nomes.
 */
object GenreNames {

    /**
     * Retorna o nome do gênero baseado no Id.
     *
     * @param context contexto usado para ler o texto do `strings.xml`.
     * @param genreId id do gênero no TMDB, por exemplo `28` para ação.
     * @return o nome do gênero, ou o texto de "outro" se o id não for conhecido.
     */
    fun getName(context: Context, genreId: Int): String {
        val resId = when (genreId) {
            28 -> R.string.genre_action
            12 -> R.string.genre_adventure
            16 -> R.string.genre_animation
            35 -> R.string.genre_comedy
            80 -> R.string.genre_crime
            99 -> R.string.genre_documentary
            18 -> R.string.genre_drama
            10751 -> R.string.genre_family
            14 -> R.string.genre_fantasy
            36 -> R.string.genre_history
            27 -> R.string.genre_horror
            10402 -> R.string.genre_music
            9648 -> R.string.genre_mystery
            10749 -> R.string.genre_romance
            878 -> R.string.genre_science_fiction
            10770 -> R.string.genre_tv_movie
            53 -> R.string.genre_thriller
            10752 -> R.string.genre_war
            37 -> R.string.genre_western
            else -> R.string.genre_other
        }
        return context.getString(resId)
    }
}